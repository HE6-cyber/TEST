package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.NpsQuestionnaireStrategyService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.NpsQuestionnaireParam;
import com.jd.newnethp.diag.front.center.service.patient.scale.ScaleFrontService;
import com.jd.newnethp.diag.front.center.service.patient.scale.ScaleRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.jdsurvey.SurveyOpenApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.QuestionnaireUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * nps问卷IM页策略
 * author zhangshaodi
 *
 * @date 2022/12/28 10:45
 */
@Service("imPage")
public class NpsQuestionnaireImPageStrategyImpl implements NpsQuestionnaireStrategyService {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ScaleRuleService scaleRuleService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private SurveyOpenApiServiceRpc surveyOpenApiServiceRpc;
    @Autowired
    private ScaleFrontService scaleFrontService;

    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Autowired
    private VegaService vegaService;
    /**
     * nps问卷类型
     */
    private static final Integer  NPS_QUESTIONNAIRE_TYPE = 1;

    /**
     * 定向问诊单问卷类型
     */
    private static final Integer DIRECTIONAL_DIAGTYPE_QUESTIONNAIRE_TYPE = 2;

    /**
     * 非定向问诊单问卷类型（极速问诊单类型）
     */
    private static final Integer  NON_DIRECTIONAL_DIAGTYPE_QUESTIONNAIRE_TYPE = 3;


    @Override
    public Map<String, Object> runStrategy(NpsQuestionnaireParam npsQuestionnaireParam,QuestionnaireDTO questionnaireDTO) {
        Long diagId = npsQuestionnaireParam.getDiagId();
        Long operateType = npsQuestionnaireParam.getOperateType();
        String pageCoordinate = npsQuestionnaireParam.getPageCoordinate();
        Map<String,Object> map=new HashMap<String,Object>();
        String userPin = npsQuestionnaireParam.getUserPin();
        String businessKey = null;
        //校验黑名单用户
        Boolean isBlack = scaleRuleService.checkBlack(userPin, questionnaireDTO);
        if(isBlack){
            logger.info("NpsQuestionnaireImPageStrategyImpl-->runStrategy is isRiskUser userPin={}",userPin);
            map.put("haveQuestionnaire",false);
            return map;
        }
        DiagInfoDTO dto = diagDetailInfoRpc.queryDiagInfoByDiagId(userPin, diagId);
        if (dto == null){
            map.put("haveQuestionnaire", false);
            return map;
        }

        if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.IM_CHECK_RULE_QUESTIONNAIRE_SWITCH,true)) {
            //判断展示规则
            Boolean checkRule = scaleRuleService.checkRule(userPin, questionnaireDTO, "imShowQuestionnaireRule");
            if (!checkRule) {
                map.put("haveQuestionnaire", false);
                return map;
            }
        }
        //判断问诊单是否是需要关注的问诊类型
        Boolean checkDiag = scaleRuleService.checkDiag(dto);
        if (!checkDiag) {
            map.put("haveQuestionnaire", false);
            return map;
        }
        // newFlow桶，投放满意度问卷
        //2024-03-11 去除试金石逻辑，全量100%
//        if(pageCut(userPin)){
//            //开关是true 返回满意度问卷  开关是false时，不返回问卷
//            if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_SWITCH,false)){
//                //满意度问卷
//                 map = buildSatisfactionResult(npsQuestionnaireParam, questionnaireDTO);
//            }else {
//                logger.info("NpsQuestionnaireImPageStrategyImpl-->runStrategy 满意度问卷投放到期，不再投放满意度链接，{}",userPin);
//                map.put("haveQuestionnaire",false);
//            }
//        }else {
            //nps问卷
            questionnaireDTO.setDiagId(diagId);
            map = buildResult(npsQuestionnaireParam,questionnaireDTO,dto);
       // }

        Boolean haveQuestionnaire = (Boolean)map.get("haveQuestionnaire");
        if(haveQuestionnaire){
            businessKey = businessKeyBuild(userPin,(Integer) map.get("questionnaireType"));
            readAndMark(businessKey,diagId,operateType,"markRead",questionnaireDTO);

            if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_NEW_SWITCH,false)){
                //获取到问卷后上报
                QuestionnaireUtil.addQuestionnaireMonitor(userPin,"NpsQuestionnaireImPageStrategyImpl.runStrategy",pageCoordinate,questionnaireDTO);
            }
        }
        return map;
    }

    private String businessKeyBuild(String userPin,Integer type){
        return new StringBuilder().append(userPin).append(FrontConstant.UNDER_LINE).append(type).toString();
    }

    /**
     * 构建满意度result
     * @return
     */
    private Map<String,Object> buildSatisfactionResult(NpsQuestionnaireParam npsQuestionnaireParam,QuestionnaireDTO questionnaireDTO){
        Map<String,Object> map=new HashMap<String,Object>();
        String userPin = npsQuestionnaireParam.getUserPin();
        Long diagId = npsQuestionnaireParam.getDiagId();
        DiagInfoDTO dto = diagDetailInfoRpc.queryDiagInfoByDiagId(userPin, diagId);
        Integer diagType = dto.getDiagType();
        Long operateType = npsQuestionnaireParam.getOperateType();
        String businessKey = null;
        Boolean isRead = null;
        //定向问诊类型
        if (questionnaireDTO.getDirectionalDiagType().contains(diagType)){
            //是否弹过定向问卷
            businessKey = businessKeyBuild(userPin,DIRECTIONAL_DIAGTYPE_QUESTIONNAIRE_TYPE);
            isRead = readAndMark(businessKey,diagId,operateType,"isRead",questionnaireDTO);
            if(isRead){
                logger.info("NpsQuestionnaireImPageStrategyImpl-->runStrategy have read|定向 userPin={}",userPin);
                map.put("haveQuestionnaire",false);
                return map;
            }
            map.put("questionnaire",questionnaireDTO.getDirectionalDiagTypeQuestionnaireUrl());
            map.put("questionnaireType",DIRECTIONAL_DIAGTYPE_QUESTIONNAIRE_TYPE);
            //非定向问诊类型
        }else if(questionnaireDTO.getNonDirectionalDiagType().contains(diagType)){
            //是否弹过非定向问卷
            businessKey = businessKeyBuild(userPin,NON_DIRECTIONAL_DIAGTYPE_QUESTIONNAIRE_TYPE);
            isRead = readAndMark(businessKey,diagId,operateType,"isRead",questionnaireDTO);
            if(isRead){
                logger.info("NpsQuestionnaireImPageStrategyImpl-->runStrategy have read｜非定向 userPin={}",userPin);
                map.put("haveQuestionnaire",false);
                return map;
            }
            map.put("questionnaire",questionnaireDTO.getNonDirectionalDiagTypeQuestionnaireUrl());
            map.put("questionnaireType",NON_DIRECTIONAL_DIAGTYPE_QUESTIONNAIRE_TYPE);
        }else {
            //不算是定向或者非定向的不返回满意度问卷
            map.put("haveQuestionnaire",false);
            return map;
        }
        map.put("haveQuestionnaire",true);
        map.put("inquiryAndResearchUrl",questionnaireDTO.getInquiryAndResearchUrl());
        map.put("diagType",diagType);
        return map;
    }

    /**
     * 页面切量
     * @param userPin
     * @return
     */
    private Boolean pageCut (String userPin){
        try {
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPin(userPin);
            pageABTestDTO.setPageName("npsNewOld");
            //试金石判断走哪个页面
            PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTO);
            logger.info("NpsQuestionnaireImPageStrategyImpl pageCut userPin={},result={}",userPin,JsonUtil.toJSONString(result));
            return result.getGrayscaleResultBool();
        }catch (Exception e){
            logger.error("NpsQuestionnaireImPageStrategyImpl pageCut error ",e);
        }
        return true;
    }

    /**
     * 标记处理
     * @param userPin
     * @param diagId
     * @param operateType
     * @param type
     * @param questionnaireDTO
     * @return
     */
    public Boolean readAndMark(String userPin,Long diagId,Long operateType,String type,QuestionnaireDTO questionnaireDTO){
        Boolean result = false;
        try {
            // 为了便于测试 测试白名单里的userPin 不进行标记
            List<String> testPinList = questionnaireDTO.getTestPinList();
            if(CollectionUtil.isNotEmpty(testPinList) && testPinList.contains(userPin)){
                return false;
            }

            UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
            userOperateMarkDTO.setPin(userPin);
            userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
            userOperateMarkDTO.setOperateType(operateType);
            userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
            userOperateMarkDTO.setUserPin(userPin);
            userOperateMarkDTO.setDiagId(diagId);
            Long npsDefaultTime = questionnaireDTO.getNpsDefaultTime();
            if(npsDefaultTime == null){
                //默认30天
                npsDefaultTime = 60*60*24*30L;
            }
            userOperateMarkDTO.setTimeout(npsDefaultTime);
            if("isRead".equals(type)){
                result = userOperateMarkExportRpc.isRead(userOperateMarkDTO);
            }else {
                result = userOperateMarkExportRpc.markRead(userOperateMarkDTO);
            }
        }catch (Exception e){
            logger.error("NpsQuestionnaireImPageStrategyImpl-->questionnaire have exception",e);
        }
        return result;
    }

    public static void main(String[] args) {
        Long npsDefaultTime = 60*60*24*30L;
        System.out.println(npsDefaultTime);
    }

    /**
     * 构建返回结果
     * @param questionnaireDTO
     * @return
     */
    private Map<String,Object> buildResult(NpsQuestionnaireParam param,QuestionnaireDTO questionnaireDTO,DiagInfoDTO dto){
        Map<String,Object> map=new HashMap<String,Object>();
        String businessKey = businessKeyBuild(param.getUserPin(),NPS_QUESTIONNAIRE_TYPE);
        Boolean isRead = readAndMark(businessKey,param.getDiagId(),param.getOperateType(),"isRead",questionnaireDTO);
        if(isRead){
            logger.info("NpsQuestionnaireImPageStrategyImpl-->runStrategy have read|nps userPin={}",param.getUserPin());
            map.put("haveQuestionnaire",false);
            return map;
        }
        String questionnaire = "";
        try {
            Map paramMap = new HashMap();
            paramMap.put("diagInfoDTO",dto);
            paramMap.put("questionnaireDTO",questionnaireDTO);
            questionnaire = (String) vegaService.executeScript("QuestionnaireInfoBuildScript", paramMap);

        }catch (Exception e){
            logger.error("NpsQuestionnaireImPageStrategyImpl-buildResult-error",e);
            map.put("haveQuestionnaire",false);
            return map;
        }

        if(StringUtil.isBlank(questionnaire)){
            map.put("haveQuestionnaire",false);
            return map;
        }

        String pageCoordinate = param.getPageCoordinate();
        Map<String, String> extParam = questionnaireDTO.getExtParam();
        if(extParam != null && StringUtil.isNotBlank(extParam.get(pageCoordinate))){
            map.put("questionnaireType",NPS_QUESTIONNAIRE_TYPE);
            map.put("haveQuestionnaire",true);
            map.put("questionnaire",questionnaire+"&ext5="+questionnaireDTO.getDiagId()+extParam.get(pageCoordinate)+"&ext2="+dto.getOrderId());
            map.put("inquiryAndResearchUrl",questionnaireDTO.getInquiryAndResearchUrl());
        }else {
            logger.info("NpsQuestionnaireImPageStrategyImpl-->buildResult pageCoordinate={} error",pageCoordinate);
            map.put("haveQuestionnaire",false);
        }
        return map;
    }
}

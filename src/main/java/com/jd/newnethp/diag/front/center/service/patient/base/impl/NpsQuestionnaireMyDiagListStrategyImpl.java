package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.NpsQuestionnaireStrategyService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.NpsQuestionnaireParam;
import com.jd.newnethp.diag.front.center.service.patient.scale.ScaleRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.jdsurvey.SurveyOpenApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.utils.QuestionnaireUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * NPS问卷我的问诊单列表策略
 * author zhangshaodi
 *
 * @date 2022/12/28 10:29
 */
@Service("myDiagList")
public class NpsQuestionnaireMyDiagListStrategyImpl implements NpsQuestionnaireStrategyService {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ScaleRuleService scaleRuleService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private SurveyOpenApiServiceRpc surveyOpenApiServiceRpc;

    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Autowired
    private VegaService vegaService;

    @Override
    public Map<String, Object> runStrategy(NpsQuestionnaireParam npsQuestionnaireParam,QuestionnaireDTO questionnaireDTO) {

        String userPin = npsQuestionnaireParam.getUserPin();
        String pageCoordinate = npsQuestionnaireParam.getPageCoordinate();
        if(StringUtil.isBlank(pageCoordinate)){
            pageCoordinate = "myDiagListDefault";
        }

        Map<String,Object> map =new HashMap<String,Object>();
//2024-03-11 去除试金石逻辑  全量
//        //页面切量
//        if(!pageCut(userPin)){
//            map.put("haveQuestionnaire",false);
//            return map;
//        }

        //校验黑名单用户
        Boolean isBlack = scaleRuleService.checkBlack(userPin, questionnaireDTO);
        if(isBlack){
            logger.info("NpsQuestionnaireMyDiagListStrategyImpl-->runStrategy is isRiskUser userPin={}",userPin);
            map.put("haveQuestionnaire",false);
            return map;
        }

        //判断发送规则
        Boolean checkRule = scaleRuleService.checkRule(userPin, questionnaireDTO,"getQuestionnaire");
        if(!checkRule){
            map.put("haveQuestionnaire",false);
            return map;
        }
        DiagInfoDTO dto = diagDetailInfoRpc.queryDiagInfoByDiagId(userPin, questionnaireDTO.getDiagId());

        if (dto == null){
            map.put("haveQuestionnaire", false);
            return map;
        }

        //判断问诊单是否是需要关注的问诊类型
        Boolean checkDiag = scaleRuleService.checkDiag(dto);
        if (!checkDiag) {
            map.put("haveQuestionnaire", false);
            return map;
        }
        //构建返回结果
        map = buildResult(userPin,pageCoordinate,questionnaireDTO,dto);

        if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_NEW_SWITCH,false)){
            Boolean haveQuestionnaire = (Boolean)map.get("haveQuestionnaire");
            if(haveQuestionnaire){
                //获取到问卷后上报
                QuestionnaireUtil.addQuestionnaireMonitor(userPin,"NpsQuestionnaireMyDiagListStrategyImpl.runStrategy",pageCoordinate,questionnaireDTO);
            }
        }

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
            logger.info("NpsQuestionnaireMyDiagListStrategyImpl pageCut userPin={},result={}",userPin,JsonUtil.toJSONString(result));
            return result.getGrayscaleResultBool();
        }catch (Exception e){
            logger.error("NpsQuestionnaireMyDiagListStrategyImpl pageCut error ",e);
        }
        return true;
    }

    private Boolean judgeOutOrder(DiagInfoDTO diagInfoDTO){
        if (diagInfoDTO != null){
            String innerBusinessDataStr = diagInfoDTO.getInnerBusinessData();
            // 是否为外部订单
            if (StringUtil.isNotBlank(innerBusinessDataStr)) {
                JSONObject innerBusinessData = JsonUtil.parseObject(innerBusinessDataStr);
                if (Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getInteger("sceneModel"))) {
                    logger.info("ReceiveMqServiceImpl#judgeOutOrder -> 是站外订单");
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 构建返回结果
     * @param userPin
     * @param pageCoordinate
     * @param questionnaireDTO
     * @return
     */
    private Map<String,Object> buildResult(String userPin,String pageCoordinate,QuestionnaireDTO questionnaireDTO,DiagInfoDTO dto){
        Map<String,Object> map=new HashMap<String,Object>();
        String questionnaire = "";
        try {
            Map paramMap = new HashMap();
            paramMap.put("diagInfoDTO",dto);
            paramMap.put("questionnaireDTO",questionnaireDTO);
            questionnaire = (String) vegaService.executeScript("QuestionnaireInfoBuildScript", paramMap);

        }catch (Exception e){
            logger.error("NpsQuestionnaireMyDiagListStrategyImpl-->surveyOpenApiServiceRpc.getAutoSurveyInfo error",e);
            map.put("haveQuestionnaire",false);
            return map;
        }

        if(StringUtil.isBlank(questionnaire)){
            map.put("haveQuestionnaire",false);
            return map;
        }

        Map<String, String> extParam = questionnaireDTO.getExtParam();
        if(extParam != null && StringUtil.isNotBlank(extParam.get(pageCoordinate))){
            map.put("haveQuestionnaire",true);
            map.put("questionnaire",questionnaire+"&ext5="+questionnaireDTO.getDiagId()+extParam.get(pageCoordinate)+"&ext2="+dto.getOrderId());
            map.put("inquiryAndResearchUrl",questionnaireDTO.getInquiryAndResearchUrl());
        }else {
            logger.info("NpsQuestionnaireMyDiagListStrategyImpl-->buildResult pageCoordinate={} error",pageCoordinate);
            map.put("haveQuestionnaire",false);
        }
        return map;
    }

    private  boolean checkIsBlackItem(Integer value, String type){
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_MARK_BLACKLIST);
        if (StringUtil.isEmpty(stringConfig)){
            return true;
        }
        JSONObject jsonObject = JsonUtil.parseObject(stringConfig);
        if (jsonObject.containsKey(type)) {
            String config = jsonObject.getString(type);
            String[] uccValues = config.split(",");
            boolean result = ArrayUtils.contains(uccValues, value.toString());
            logger.info("ReceiveMqServiceImpl->checkIsBlackItem,config={},result={},type={},value={}",config,result,type,value);
            return result;
        }
        return false;
    }
}

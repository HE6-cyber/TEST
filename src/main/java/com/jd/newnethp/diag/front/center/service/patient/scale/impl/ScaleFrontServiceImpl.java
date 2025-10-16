package com.jd.newnethp.diag.front.center.service.patient.scale.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.crm.csms.facade.jsf.domain.CustomerLevelVo;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.StrategyEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.NpsQuestionnaireStrategyService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.NpsQuestionnaireParam;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.scale.ScaleFrontService;
import com.jd.newnethp.diag.front.center.service.patient.scale.ScaleRuleService;
import com.jd.newnethp.diag.front.center.service.rpc.datacenter.DataCenterRemoteServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.jdsurvey.SurveyOpenApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserLevelExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.Authentication;
import com.jd.newnethp.diag.patient.center.export.core.service.scale.ScaleExport;
import com.jd.newnethp.diag.review.center.export.dto.UserLevelDTO;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkRoleEnum;
import com.jd.newnethp.diag.review.center.export.enums.UserOperateMarkSpareEnum;
import com.jd.risk.riskservice.v2.vo.result.StrategyResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author zhangshaodi
 * @date 2020-11-23 13:16
 */
@Service
public class ScaleFrontServiceImpl implements ScaleFrontService {

    private String QUESTIONNAIRE_GRAY_SCALE = "questionnaireGrayScale";
    /**
     * 日志
     */
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private ScaleExport scaleExport;
    @Resource
    private DataCenterRemoteServiceRpc dataCenterRemoteServiceRpc;
    @Resource
    private UserLevelExportRpc userLevelExportRpc;
    @Autowired
    private DuccUtil duccUtil;
    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private Map<String, QuestionnaireCheckRuleService> questionnaireCheckRuleService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private SurveyOpenApiServiceRpc surveyOpenApiServiceRpc;
    @Autowired
    private ScaleRuleService scaleRuleService;
    @Autowired
    private Map<String, NpsQuestionnaireStrategyService> npsQuestionnaireStrategyService;

    @Override
    public Authentication authorityAnswerSheet(Long diagId, String userPin) {
        Result<Authentication> result = scaleExport.authorityAnswerSheet(diagId, userPin);
        logger.info("ScaleFrontServiceImpl authenticationDTO:{}", JsonUtil.toJSONString(result));
        if(result!=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            logger.info("ScaleFrontServiceImpl authenticationDTO:{}", JsonUtil.toJSONString(result.getData()));
            return result.getData();
        }
        return null;
    }

    @Override
    public Object tipsCard(Long diagId, String userPin) {
        logger.info("ScaleFrontServiceImpl-->tipsCard,diagId={},userPin={}", diagId,userPin);
        Result result = scaleExport.tipsCard(diagId, userPin);
        logger.info("ScaleFrontServiceImpl-->tipsCard,result={}", JsonUtil.toJSONString(result));
        if(result!=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }else{
            logger.info("ScaleFrontServiceImpl-->tipsCard is null");
            return null;
        }
    }

    @Override
    public String questionnaire(String userPin,Long diagId,Long operateType) {

        if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_SWITCH,false)){
            if(npsNewOldCut(userPin)){
                return null;
            }
        }
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(userPin);
        userOperateMarkDTO.setAppEnum(UserOperateMarkRoleEnum.PATIENT.getId());
        userOperateMarkDTO.setOperateType(operateType);
        userOperateMarkDTO.setSpare(UserOperateMarkSpareEnum.DEFAULT.getSpare());
        userOperateMarkDTO.setUserPin(userPin);
        userOperateMarkDTO.setDiagId(diagId);

        String timeout = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.NPS_DEFAULT_TIME, "2592000");
        JSONObject timeOutDefault = JSONObject.parseObject(timeout);
        userOperateMarkDTO.setTimeout(timeOutDefault.getLongValue("npsDefaultTime"));

        try{
            Boolean isRead = userOperateMarkExportRpc.isRead(userOperateMarkDTO);
            if(isRead){
                logger.info("ScaleFrontServiceImpl-->questionnaire have read userPin={}",userPin);
                return null;
            }
        }catch (Exception e){
            logger.error("ScaleFrontServiceImpl-->questionnaire have read exception");
        }

        // 取DUCC配置
        String userQuestionnaireV2 = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_QUESTIONNAIRE_V2,"");
        if(StringUtil.isBlank(userQuestionnaireV2)){
            logger.info("ScaleFrontServiceImpl-->questionnaire ducc conf is null userPin={}",userPin);
            return null;
        }
        QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(userQuestionnaireV2, QuestionnaireDTO.class);
        logger.info("ScaleFrontServiceImpl-->questionnaire questionnaireDTO={}",JsonUtil.toJSONString(questionnaireDTO));
        //校验黑名单用户
        Boolean isBlack = scaleRuleService.checkBlack(userPin, questionnaireDTO);
        if(isBlack){
            logger.info("ScaleFrontServiceImpl-->questionnaire is isRiskUser userPin={}",userPin);
            return null;
        }

       // 取DUCC配置
        String userQuestionnaire = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_QUESTIONNAIRE,"");
        if(StringUtil.isBlank(userQuestionnaire)){
            logger.info("ScaleFrontServiceImpl-->questionnaire ducc conf is null userPin={}",userPin);
            return null;
        }

        JSONObject jsonObject = JsonUtil.parseObject(userQuestionnaire);
        String questionnaire = jsonObject.getString(FrontDateUtil.getMonth() + "");
        if(StringUtil.isBlank(questionnaire)){
            logger.info("ScaleFrontServiceImpl-->questionnaire questionnaire is null userPin={}",userPin);
            return null;
        }

        try{
            userOperateMarkExportRpc.markRead(userOperateMarkDTO);
        }catch (Exception e){
            logger.error("ScaleFrontServiceImpl-->questionnaire markRead exception");
        }

        return questionnaire+"&ext5="+diagId;
    }

    @Override
    public Map<String,Object> questionnaireV3(String userPin,String pageFrom) {

        Map<String,Object> map =new HashMap<String,Object>();

        //新老入口切量
        if(!npsNewOldCut(userPin)){
            map.put("haveQuestionnaire",false);
            return map;
        }

        // 取DUCC配置
        String userQuestionnaire = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_QUESTIONNAIRE_V2,"");
        if(StringUtil.isBlank(userQuestionnaire)){
            logger.info("ScaleFrontServiceImpl-->questionnaireV2 ducc conf is null userPin={}",userPin);
            map.put("haveQuestionnaire",false);
            return map;
        }
        QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(userQuestionnaire, QuestionnaireDTO.class);
        logger.info("ScaleFrontServiceImpl-->questionnaireV2 questionnaireDTO={}",JsonUtil.toJSONString(questionnaireDTO));

        //校验黑名单用户
        Boolean isBlack = scaleRuleService.checkBlack(userPin, questionnaireDTO);
        if(isBlack){
            logger.info("ScaleFrontServiceImpl-->questionnaireV2 is isRiskUser userPin={}",userPin);
            map.put("haveQuestionnaire",false);
            return map;
        }

        //判断发送规则
        Boolean checkRule = scaleRuleService.checkRule(userPin, questionnaireDTO,"getQuestionnaire");
        if(!checkRule){
            map.put("haveQuestionnaire",false);
            return map;
        }

        //构建返回结果
        map =buildResult(userPin,pageFrom,map,questionnaireDTO);
        return map;
    }
    @Override
    public Map<String,Object> questionnaireV4(NpsQuestionnaireParam npsQuestionnaireParam) {

        String userPin = npsQuestionnaireParam.getUserPin();
        String pageFrom = npsQuestionnaireParam.getPageFrom();

        // 取DUCC配置
        String userQuestionnaire = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_QUESTIONNAIRE_V2,"");
        if(StringUtil.isBlank(userQuestionnaire)){
            Map<String,Object> map =new HashMap<String,Object>();
            logger.info("ScaleFrontServiceImpl-->questionnaireV4 ducc conf is null userPin={}",userPin);
            map.put("haveQuestionnaire",false);
            return map;
        }
        QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(userQuestionnaire, QuestionnaireDTO.class);
        logger.info("ScaleFrontServiceImpl-->questionnaireV4 questionnaireDTO={}",JsonUtil.toJSONString(questionnaireDTO));

        NpsQuestionnaireStrategyService npsQuestionnaireStrategyService = this.npsQuestionnaireStrategyService.get(pageFrom);
        if(npsQuestionnaireStrategyService == null){
            logger.info("ScaleFrontServiceImpl-->questionnaireV4 pageFrom={} error",pageFrom);
            Map<String,Object> map =new HashMap<String,Object>();
            map.put("haveQuestionnaire",false);
            return map;
        }
        Map<String, Object> map = npsQuestionnaireStrategyService.runStrategy(npsQuestionnaireParam,questionnaireDTO);
        return map;
    }

    /**
     * 新老入口切量
     * @param userPin
     * @return
     */
    private Boolean npsNewOldCut (String userPin){

        boolean simpleGrayscale = false;
        if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.NPS_NEW_OLD_CUT,false)){
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPin(userPin);
            pageABTestDTO.setPageName("npsNewOld");
            //试金石判断走新老页面
            PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTO);
            logger.info("npsNewOldCut userPin={},result={}",userPin,JsonUtil.toJSONString(result));
            simpleGrayscale = result.getGrayscaleResultBool();
        }else {
            simpleGrayscale = grayscaleService.simpleGrayscale(QUESTIONNAIRE_GRAY_SCALE, userPin, false);
        }
        return simpleGrayscale;
    }



    /**
     * 构建返回结果
     * @param userPin
     * @param pageFrom
     * @param map
     * @param questionnaireDTO
     * @return
     */
    private Map<String,Object> buildResult(String userPin,String pageFrom,Map<String,Object> map,QuestionnaireDTO questionnaireDTO){
        String questionnaire = "";
        try {
            questionnaire = surveyOpenApiServiceRpc.getAutoSurveyInfo(questionnaireDTO.getSurveyType(), questionnaireDTO.getSource());
        }catch (Exception e){
            logger.error("ScaleFrontServiceImpl-->surveyOpenApiServiceRpc.getAutoSurveyInfo error",e);
            map.put("haveQuestionnaire",false);
            return map;
        }

        if(StringUtil.isBlank(questionnaire)){
            map.put("haveQuestionnaire",false);
            return map;
        }

        Map<String, String> extParam = questionnaireDTO.getExtParam();
        if(extParam != null && StringUtil.isNotBlank(extParam.get(pageFrom))){
            map.put("haveQuestionnaire",true);
            map.put("questionnaire",questionnaire+"&ext5="+questionnaireDTO.getDiagId()+extParam.get(pageFrom));
            map.put("inquiryAndResearchUrl",questionnaireDTO.getInquiryAndResearchUrl());
        }else {
            logger.info("ScaleFrontServiceImpl-->buildResult pageFrom={} error",pageFrom);
            map.put("haveQuestionnaire",false);
        }
        return map;
    }


    private Boolean isRiskUser(String userPin){
        //RCS风险识别服务
        Boolean isRisk = queryStrategy(userPin);
        if(isRisk){
            logger.info("ScaleFrontServiceImpl-->questionnaire queryStrategy is null userPin={}",userPin);
            return true;
        }

        //通过用户pin和系统来源查询标签信息
        Boolean isCsmRisk = queryCsmsInfoByCustomerVo(userPin);
        if(isCsmRisk){
            logger.info("ScaleFrontServiceImpl-->questionnaire queryCsmsInfoByCustomerVo is null userPin={}",userPin);
            return true;
        }

        //查黑名单表
        Boolean isBlack = getUserLevel(userPin);
        if(isBlack){
            logger.info("ScaleFrontServiceImpl-->questionnaire getUserLevel is null userPin={}",userPin);
            return true;
        }
        return false;
    }


    private Boolean queryCsmsInfoByCustomerVo(String userPin) {

        try {
            //通过用户pin和系统来源查询用户tagDataCode
            CustomerLevelVo customerLevelVo = dataCenterRemoteServiceRpc.queryCsmsInfoByCustomerVo(userPin);
            if (customerLevelVo != null) {

                String tagDataCode = customerLevelVo.getTagDataCode();
                logger.info("ScaleFrontServiceImpl-->queryCsmsInfoByCustomerVo csms tagDataCode={}", tagDataCode);
                if (StringUtil.hasBlank(tagDataCode)) {
                    logger.info("ScaleFrontServiceImpl-->queryCsmsInfoByCustomerVo csms tagDataCode is null userPin={}", userPin);
                    return false;
                }
                String[] split = tagDataCode.split(";");

                //获取风险用户tagDataCode配置
                String csmsconf = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CSMS_USER_MARK, "");
                if (StringUtil.isBlank(csmsconf)) {
                    logger.info("ScaleFrontServiceImpl-->queryCsmsInfoByCustomerVo csms ducc conf is null userPin={}", userPin);
                    return false;
                }
                JSONObject jsonObject = JsonUtil.parseObject(csmsconf);

                //遍历判断 客服用户返回的用户tagDataCode  是否在风险用户tagDataCode配置中
                for (int i = 0; i < split.length; i++) {

                    String tagDataCodeconf = jsonObject.getString(split[i]);
                    logger.info("ScaleFrontServiceImpl-->queryCsmsInfoByCustomerVo csms tagDataCodeconf={}", tagDataCodeconf);
                    if (!StringUtil.hasBlank(tagDataCodeconf)) {
                        logger.info("ScaleFrontServiceImpl-->queryCsmsInfoByCustomerVo csms userPin={}", userPin);
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            logger.error("ScaleFrontServiceImpl-->queryCsmsInfoByCustomerVo csms exception");
            return false;
        }
    }
    private Boolean queryStrategy(String userPin) {

        try {
            StrategyResult strategyResult = dataCenterRemoteServiceRpc.queryStrategy(userPin);
            if (strategyResult != null) {
                //白名单:white  风险:risk 未识别:none
                String strategy = strategyResult.getStrategy();
                if (StrategyEnum.RISK.getType().equals(strategy)) {
                    logger.info("ScaleFrontServiceImpl-->queryStrategy risk userPin={}", userPin);
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            logger.error("ScaleFrontServiceImpl-->queryStrategy exception");
            return false;
        }

    }

    private Boolean getUserLevel(String userPin) {

        try {
            UserLevelDTO userLevel = userLevelExportRpc.getUserLevel(userPin, "black");
            logger.info("ScaleFrontServiceImpl-->getUserLevel userLevel={}", JsonUtil.toJSONString(userLevel));
            if (userLevel != null) {
                logger.info("ScaleFrontServiceImpl-->getUserLevel in black table userPin={}", userPin);
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.error("ScaleFrontServiceImpl-->getUserLevel exception");
            return false;
        }
    }

}

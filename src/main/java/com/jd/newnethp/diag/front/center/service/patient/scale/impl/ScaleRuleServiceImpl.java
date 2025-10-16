package com.jd.newnethp.diag.front.center.service.patient.scale.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.export.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckBlackService;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.scale.ScaleRuleService;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.apache.commons.lang3.ArrayUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/11/8 13:05
 */
@Service
public class ScaleRuleServiceImpl implements ScaleRuleService {
    private final Logger logger = LoggerFactory.getLogger(getClass());
    private static String QUESTIONNAIRE_SEND_RULE= "questionnaireSendRule";

    private static String IM_SHOW_RULE= "imShowQuestionnaireRule";

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private Map<String, QuestionnaireCheckRuleService> questionnaireCheckRuleService;
    @Autowired
    private Map<String, QuestionnaireCheckBlackService> questionnaireCheckBlackService;
    @Override
    public Boolean checkBlack(String userPin, QuestionnaireDTO questionnaireDTO) {
        if(questionnaireDTO.getCheckBlack() != null && questionnaireDTO.getCheckBlack()){
            List<String> whiteList = questionnaireDTO.getWhiteList();
            if(CollectionUtil.isNotEmpty(whiteList) && whiteList.contains(userPin)){
                //白名单用户  不走黑名单判断
            }else {
                //是否是风险用户
                List<String> blackRules = questionnaireDTO.getBlackRule();
                if(CollectionUtil.isNotEmpty(blackRules)){
                    for (String blackRule:blackRules){
                        QuestionnaireCheckBlackService questionnaireCheckBlackService = this.questionnaireCheckBlackService.get(blackRule);
                        Boolean checkBlack = questionnaireCheckBlackService.runCheckBlack(userPin);
                        logger.info("ScaleFrontServiceImpl-->checkBlack userPin={},blackRule={},checkBlack={}",userPin,blackRule,checkBlack);
                        if(checkBlack){
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    @Override
    public Boolean checkRule(String userPin, QuestionnaireDTO questionnaireDTO,String from) {
        if(!questionnaireDTO.getCheckRule()){
            logger.info("ScaleFrontServiceImpl-->checkRule not check showRules");
            return true;
        }
        List<String> showRules = questionnaireDTO.getShowRule();
        if(QUESTIONNAIRE_SEND_RULE.equals(from)){
            showRules= questionnaireDTO.getQuestionnaireSendShowRule();
        }else if (IM_SHOW_RULE.equals(from)){
            showRules= questionnaireDTO.getImShowRule();
        }
        logger.info("ScaleFrontServiceImpl-->checkRule questionnaireSendRule,from={},showRules={}",from,showRules);
        if(CollectionUtil.isNotEmpty(showRules)){
            for (String showRule:showRules){
                QuestionnaireCheckRuleService questionnaireCheckRuleService = this.questionnaireCheckRuleService.get(showRule);
                Boolean checkRule = questionnaireCheckRuleService.runCheckRule(userPin, questionnaireDTO);
                logger.info("ScaleFrontServiceImpl-->checkRule userPin={},showRule={},checkRule={}",userPin,showRule,checkRule);
                if(!checkRule){
                    return false;
                }
            }
        }else{
            logger.info("ScaleFrontServiceImpl-->checkRule showRules is null");
            return false;
        }
        return true;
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
            logger.info("ScaleFrontServiceImpl->checkIsBlackItem,config={},result={},type={},value={}",config,result,type,value);
            return result;
        }
        return false;
    }

    private Boolean judgeOutOrder(DiagInfoDTO diagInfoDTO){
        if (diagInfoDTO != null){
            String innerBusinessDataStr = diagInfoDTO.getInnerBusinessData();
            // 是否为外部订单
            if (StringUtil.isNotBlank(innerBusinessDataStr)) {
                JSONObject innerBusinessData = JsonUtil.parseObject(innerBusinessDataStr);
                if (Objects.nonNull(innerBusinessData) && Objects.nonNull(innerBusinessData.getInteger("sceneModel"))) {
                    logger.info("ScaleFrontServiceImpl#judgeOutOrder -> 是站外订单");
                    return true;
                }
            }
        }
        return false;
    }


    /**
     * 校验问诊单的问诊类型和业务场景 是否需要发nps问卷
     * true:需要发问卷
     * false:不需要发问卷
     * @param dto
     * @return
     */
    @Override
    public Boolean checkDiag(DiagInfoDTO dto) {
        //如果问诊单是诊中且不是是取消状态，则不推送nps问卷
//        if (DiagCheckUtil.checkDiagStatusInDiag(dto.getDiagnoseStatus(),dto.getCancelStatus())){
//            logger.info("ScaleRuleServiceImpl->checkDiag|订单处于问诊中状态，跳过，diagId={}",dto.getPlatformDiagId());
//            return false;
//        }
        if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_MARK_DIAG_TYPE_SWITCH,false)) {
            if(null != dto.getInnerBusinessData() ){
                InnerBusinessData innerBusinessData = JsonUtil.parseObject(dto.getInnerBusinessData(), InnerBusinessData.class);
    //            // 镁信的需求 没有调查问卷
    //            if(BusinessSceneEnum.MEI_XIN.getType().equals(innerBusinessData.getBusinessScene())){
    //                return false;
    //            }
                //如果问诊单在黑名单中，则不处理
                if(checkIsBlackItem(dto.getDiagType(),"diagType")){
                    logger.info("ScaleFrontServiceImpl->buildResult not appoint diagType(blackList) return");
                    return false;
                }
                if(checkIsBlackItem(innerBusinessData.getBusinessScene(),"businessScene")){
                    logger.info("ScaleFrontServiceImpl->buildResult not appoint businessScene(blackList) return");
                    return false;
                }
                //站外订单屏蔽
                if (judgeOutOrder(dto)){
                    logger.info("ScaleFrontServiceImpl->buildResult not appoint diagType（outOrder） return");
                    return false;
                }
            }
        }
        return  true;
    }
}

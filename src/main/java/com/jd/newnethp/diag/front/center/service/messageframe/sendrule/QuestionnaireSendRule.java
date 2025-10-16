package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.QuestionnaireCheckRuleService;
import com.jd.newnethp.diag.front.center.service.patient.scale.ScaleRuleService;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/11 15:02
 */
@Component("questionnaireSendRule")
public class QuestionnaireSendRule extends AbstractSendMsgRule{
    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private Map<String, QuestionnaireCheckRuleService> questionnaireCheckRuleService;
    @Autowired
    private ScaleRuleService scaleRuleService;
    @Override
    protected Boolean executing(MessageDataMap messageDataMap, SendMessageData sendMessageData, SendMsgConfig sendMsgConfig) {
        String userPin = sendMessageData.getParam().get("userPin")+"";
        logger.info("QuestionnaireSendRule-->userQuestionnaire userPin={}",userPin);
        // 取DUCC配置
        String userQuestionnaire = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_QUESTIONNAIRE_V2,"");
        if(StringUtil.isBlank(userQuestionnaire)){
            logger.info("QuestionnaireSendRule-->userQuestionnaire ducc conf is null userPin={}",userPin);
            return false;
        }

        QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(userQuestionnaire, QuestionnaireDTO.class);

        //校验黑名单用户
        Boolean checkBlack = scaleRuleService.checkBlack(userPin, questionnaireDTO);
        if(checkBlack){
            logger.info("QuestionnaireSendRule-->userQuestionnaire is isRiskUser userPin={}",userPin);
            return false;
        }

        if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_SWITCH_V2,false)){
            //判断发送规则
            Boolean checkRule = scaleRuleService.checkRule(userPin, questionnaireDTO,"questionnaireSendRule");
            return checkRule;
        }else {
            List<String> showRules = questionnaireDTO.getShowRule();
            if(CollectionUtil.isNotEmpty(showRules)){
                for (String showRule:showRules){
                    QuestionnaireCheckRuleService questionnaireCheckRuleService = this.questionnaireCheckRuleService.get(showRule);
                    Boolean checkRule = questionnaireCheckRuleService.runCheckRule(userPin, questionnaireDTO);
                    logger.info("QuestionnaireSendRule-->userQuestionnaire userPin={},showRule={},checkRule={}",userPin,showRule,checkRule);
                    if(!checkRule){
                        return checkRule;
                    }
                }
            }else {
                return false;
            }
        }

        logger.info("QuestionnaireSendRule-->userQuestionnaire userPin={} return true",userPin);
        return true;
    }
}

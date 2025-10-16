package com.jd.newnethp.diag.front.center.service.messageframe.paraminitcommon;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.QuestionnaireInitDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.MessageDataInitEnum;
import com.jd.newnethp.diag.front.center.service.rpc.jdsurvey.SurveyOpenApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.utils.QuestionnaireUtil;
import com.jdh.nethp.message.frame.MessageDataInit;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.exception.DataInitErrorCode;
import com.jdh.nethp.message.frame.exception.DataInitException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/11 11:23
 */
@Service
public class QuestionnaireDTOInit implements MessageDataInit {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private SurveyOpenApiServiceRpc surveyOpenApiServiceRpc;


    @Override
    public Object initData(MessageConfig messageConfig, SendMessageData sendMessageData, MessageDataMap messageDataMap) {
        QuestionnaireInitDTO questionnaireInitDTO = new QuestionnaireInitDTO();
        try {
            DiagInfoTransferDTO diagInfo = (DiagInfoTransferDTO) messageDataMap.get(MessageDataInitEnum.COMMON_DIAGINFO_OF_MESSAGE_DATA_INIT.getKey());
            if (Objects.isNull(diagInfo)) {
                logger.debug("QuestionnaireDTOInit#initData -> 上下文中不存在问诊单信息");
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            Long diagId = diagInfo.getPlatformDiagId();
            String userPin = diagInfo.getUserPin();
            Integer diagType = diagInfo.getDiagType();
            Integer businessScene = null;
            String innerBusinessData = diagInfo.getInnerBusinessData();
            if (StringUtil.isNotBlank(innerBusinessData)) {
                JSONObject innerBusinessDataJson = JsonUtil.parseObject(innerBusinessData);
                if (Objects.nonNull(innerBusinessDataJson)) {
                    businessScene = innerBusinessDataJson.getInteger("businessScene");
                }
            }
            String questionnaire;
            if (Objects.equals(diagType, 10004) || Objects.equals(businessScene, 684) || Objects.equals(businessScene, 757)) {
                questionnaire = surveyOpenApiServiceRpc.getAutoSurveyInfo("NPS_JDJK_HYKF", "NPS_JDJK_HYKF");
            } else {
                questionnaire = surveyOpenApiServiceRpc.getAutoSurveyInfo("APP_HY_HZD", "APP_HY_HZD");
            }
            if (StringUtil.isBlank(questionnaire)) {
                logger.error("QuestionnaireDTOInit#initData -> questionnaire is null userPin={}", userPin);
                throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
            }
            questionnaire = questionnaire + "&ext5=" + diagId;
            questionnaireInitDTO.setQuestionnaireUrl(questionnaire);
            questionnaireInitDTO.setTimestamp(System.currentTimeMillis());
            // 获取到问卷后上报
            if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUESTIONNAIRE_NEW_SWITCH, false)) {
                String userQuestionnaire = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.USER_QUESTIONNAIRE_V2, "");
                if (StringUtil.isNotBlank(userQuestionnaire)) {
                    QuestionnaireDTO questionnaireDTO = JsonUtil.parseObject(userQuestionnaire, QuestionnaireDTO.class);
                    questionnaireDTO.setDiagId(diagId);
                    QuestionnaireUtil.addQuestionnaireMonitor(userPin, "QuestionnaireDTOInit.initData", "remindWechat", questionnaireDTO);
                }
            }
        } catch (Exception e) {
            logger.error("QuestionnaireDTOInit#initData -> has error",e);
            throw new DataInitException(DataInitErrorCode.UNKNOWN_ERROR);
        }
        logger.info("QuestionnaireDTOInit#initData -> questionnaireInitDTO={}", JsonUtil.toJSONString(questionnaireInitDTO));
        return questionnaireInitDTO;
    }

    @Override
    public Integer executePriority() {
        return MessageDataInitEnum.COMMON_QUESTIONNAIRE_INITDTO_OF_MESSAGE_DATA_INIT.getOrder();
    }

    @Override
    public String getKey() {
        return MessageDataInitEnum.COMMON_QUESTIONNAIRE_INITDTO_OF_MESSAGE_DATA_INIT.getKey();
    }

}
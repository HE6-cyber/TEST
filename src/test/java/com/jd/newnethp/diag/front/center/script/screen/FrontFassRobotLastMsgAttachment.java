package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.AesUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;

/**
 * @author lijinzhao6
 * @description: 机器人获取用户最后一条消息附加内容
 * @date 2024/7/10 21:36
 */
public class FrontFassRobotLastMsgAttachment extends SingletonScript {


    @Autowired
    private JimRedisService jimRedisService;

    /**
     * 问卷调查地址 ext1流程id ext2入口渠道
     * https://answer.jd.com/jump/?shortCode=khcCMrKtXKCw&surveyId=2093165&ext1=144&&ext3=1479839&ext4=encryptPin
     */
    private static final String SURVEY_URL = "https://answer.jd.com/jump/?shortCode=huLYPXFcGKWZ&surveyId=2094609&ext1=%s&ext2=%s&ext3=%s&ext4=%s&ext5=%s";

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassRobotLastMsgAttachment -> run:{}", JsonUtil.toJSONString(binding));
        JSONObject jsonObject = new JSONObject();
        try {
            Object pinObj = binding.getVariable("pin");
            if (Objects.isNull(pinObj)) {
                logger.error("FrontFassRobotLastMsgAttachment pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object streamChatIdObj = binding.getVariable("streamChatId");
            if (Objects.isNull(streamChatIdObj)) {
                logger.error("FrontFassRobotLastMsgAttachment screenItemId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            if (Objects.isNull(screenRecordIdObj)) {
                logger.error("FrontFassRobotLastMsgAttachment screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object screenItemIdObj = binding.getVariable("screenItemId");
            if (Objects.isNull(screenItemIdObj)) {
                logger.error("FrontFassRobotLastMsgAttachment screenItemId is null");
                screenItemIdObj = "144";
//                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object attachmentTypeObj = binding.getVariable("attachmentType");
            if (Objects.isNull(attachmentTypeObj)) {
                logger.error("FrontFassRobotLastMsgAttachment attachmentType is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object platformObj = binding.getVariable("platform");

            String streamChatId = (String) streamChatIdObj;
            Long screenRecordId = (Long) screenRecordIdObj;
            String screenItemId = (String) screenItemIdObj;
            String pin = (String) pinObj;
            String attachmentType = (String) attachmentTypeObj;
            logger.info("FrontFassRobotLastMsgAttachment -> run | streamChatId:{},screenRecordId:{},pin:{},attachmentType:{}", streamChatId, screenRecordId, pin, attachmentType);

            if (Objects.equals(attachmentType, "survey")) {
                if (Objects.isNull(platformObj)) {
                    logger.error("FrontFassRobotLastMsgAttachment platformObj is null");
                    platformObj = "other";
                }
            }


            switch (attachmentType) {
                case "survey":
                    return getSurveyData(platformObj, screenRecordId, pin, screenItemId);
                case "sendGift":
                    return getSendGiftAdditionalInfo(streamChatId);
                case "addInformation":
                case "combinationMedication_btn":
                case "combinationMedication_guess":
                    return getAdditionalInformation(streamChatId);
                default:
                    logger.info("FrontFassRobotLastMsgAttachment -> run | no support attachment type：{}", attachmentType);
            }

        } catch (Throwable throwable) {
            logger.error("FrontFassRobotLastMsgAttachment -> run | error", throwable);
        }
        return jsonObject;
    }

    @NotNull
    private JSONObject getSurveyData(Object channelObj, Long screenRecordId, String pin, String screenItemId) {
        final String encrypt = AesUtil.encrypt(pin, ScreenRecordConstant.AES_KEY);
        final String[] strings = splitString(encrypt);
        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("text", "诚邀您对健康助手进行满意度评价");
        jsonObject1.put("buttonText", "去评价");
        jsonObject1.put("surveyUrl", String.format(SURVEY_URL, screenItemId, channelObj, screenRecordId, strings[0], strings[1]));
        return jsonObject1;
    }

    private JSONObject getAdditionalInformation(String streamChatId) {
        try {
            String addInfoRedisKey = "additional_information_" + streamChatId;
            if (jimRedisService.exsits(addInfoRedisKey)) {
                final String str = jimRedisService.get(addInfoRedisKey);
                logger.info("Robot4ShowEndUpdateMessageVega.getAdditionalInformation | str:{}", str);
                if (StringUtil.isNotBlank(str)) {
                    return JSON.parseObject(str);
                }
            }
        } catch (Throwable throwable) {
            logger.error("FrontFassRobotLastMsgAttachment -> getAdditionalInformation | throwable", throwable);
        }
        return null;
    }

    private JSONObject getSendGiftAdditionalInfo(String streamChatId) {

        try {
            String addInfoRedisKey = "additional_information_" + ChatbotBizCodeEnum.SEND_GIFT_TOOL.getCode() + "_" + streamChatId;
            if (jimRedisService.exsits(addInfoRedisKey)) {
                final String str = jimRedisService.get(addInfoRedisKey);
                logger.info("Robot4ShowEndUpdateMessageVega.getSendGiftAdditionalInfo | str:{}", str);
                if (StringUtil.isNotBlank(str)) {
                    return JSON.parseObject(str);
                }
            }
        } catch (Throwable throwable) {
            logger.error("FrontFassRobotLastMsgAttachment -> getSendGiftAdditionalInfo | throwable", throwable);
        }
        return null;
    }

    private String[] splitString(String input) {
        if (input == null || input.length() == 0) {
            return new String[]{};
        }

        int middleIndex = input.length() / 2;
        String firstHalf = input.substring(0, middleIndex);
        String secondHalf = input.substring(middleIndex);

        return new String[]{firstHalf, secondHalf};
    }

}

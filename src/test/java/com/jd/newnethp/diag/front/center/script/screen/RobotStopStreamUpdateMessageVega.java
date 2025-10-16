package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.Objects;

/**
 * @author lijinzhao6
 * @description: 停止流式消息后置回调
 * @date 2024/9/26 15:22
 */
public class RobotStopStreamUpdateMessageVega extends SingletonScript {


    @Override
    public Object run(Binding binding) {
        logger.info("RobotStopStreamUpdateMessageVega -> run:{}", JsonUtil.toJSONString(binding));
        JSONObject jsonObject = new JSONObject();
        try {
            Object streamChatIdObj = binding.getVariable("streamChatId");
            if (Objects.isNull(streamChatIdObj)) {
                logger.error("RobotStopStreamUpdateMessageVega screenItemId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object commonChatMessageObj = binding.getVariable("commonChatMessage");
            if (Objects.isNull(commonChatMessageObj)) {
                logger.error("RobotStopStreamUpdateMessageVega commonChatMessage is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object screenItemInfoObj = binding.getVariable("screenItemInfo");
            if (Objects.isNull(screenItemInfoObj)) {
                logger.error("RobotStopStreamUpdateMessageVega screenItemInfo is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            String streamChatId = (String) streamChatIdObj;
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) screenItemInfoObj;
            CommonChatMessage commonChatMessage = (CommonChatMessage) commonChatMessageObj;
            logger.info("RobotStopStreamUpdateMessageVega -> run | streamChatId:{}", streamChatId);

            processRobotSceneFlag(jsonObject, commonChatMessage, screenItemInfo);
            logger.info("Robot4ShowEndUpdateMessageVega -> run | jsonObject:{}", jsonObject.toJSONString());
        } catch (Throwable throwable) {
            logger.error("Robot4ShowEndUpdateMessageVega -> run | error", throwable);
        }
        return jsonObject;
    }

    private void processRobotSceneFlag(JSONObject jsonObject, CommonChatMessage commonChatMessage, ScreenItemInfo screenItemInfo) {
        final String customJsonData = commonChatMessage.getBody().getChatinfo().getCustomJsonData();
        if (StringUtil.isBlank(customJsonData)) {
            return;
        }
        final JSONObject jsonObject1 = JSON.parseObject(customJsonData);
        if (!jsonObject1.containsKey("robotSceneFlag")) {
            return;
        }
        //非心理，返回心理退出的标记
        if (!Objects.equals(screenItemInfo.getRobotSceneFlag(), ChatbotBizCodeEnum.MOOD_TREE_HOLE.getCode())) {
            jsonObject.put("robotSceneFlag", "moodTreeHoldExit");
        }
    }

}

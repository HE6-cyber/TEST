package com.jd.newnethp.diag.front.center.service.messageframe;

import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jdh.nethp.message.frame.AbstractMessageFrame;
import com.jdh.nethp.message.frame.MessageFrameService;
import com.jdh.nethp.message.frame.domain.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 配置化消息发送工具类
 *
 * @author chenweixu3
 * @date 2021-04-15
 */
@Slf4j
public class MessageFrameUtil extends AbstractMessageFrame {

    @Autowired
    private DuccUtil duccUtil;

    public MessageFrameUtil(MessageFrameService messageFrameService) {
        super(messageFrameService, null);
    }

    @Override
    protected MessageDataMap initParamData(MessageConfig messageConfig, SendMessageData sendMessageData) {
        MessageDataMap messageDataMap = new MessageDataMap();
        messageDataMap.putAll(sendMessageData.getParam());
        return messageDataMap;
    }

    @Override
    public Map<String, MessageSendResultData> sendMessageByEvent(SendMessageData sendMessageData) {
        try {
            sendMessageData.setElSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElSwitch", false));
            sendMessageData.setElCheckSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElCheckSwitch", false));
            sendMessageData.setTransferSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setTransferSwitch", false));
            return super.sendMessageByEvent(sendMessageData);
        } catch (Exception e) {
            log.error("MessageFrameUtil#sendMessageByEvent has error", e);
            throw e;
        }
    }

    @Override
    public Map<String, MessageSendResultData> senMsg(SendMessageData sendMessageData) {
        try {
            sendMessageData.setElSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElSwitch", false));
            sendMessageData.setElCheckSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElCheckSwitch", false));
            sendMessageData.setTransferSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setTransferSwitch", false));
            return super.senMsg(sendMessageData);
        } catch (Exception e) {
            log.error("MessageFrameUtil#senMsg has error", e);
            throw e;
        }
    }

    @Override
    public TestSendMessageResult testSendMessage(SendMessageData sendMessageData) {
        try {
            sendMessageData.setElSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElSwitch", false));
            sendMessageData.setElCheckSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElCheckSwitch", false));
            sendMessageData.setTransferSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setTransferSwitch", false));
            return super.testSendMessage(sendMessageData);
        } catch (Exception e) {
            log.error("MessageFrameUtil#testSendMessage has error", e);
            throw e;
        }
    }

    @Override
    public TestSendMessageByEventResult testSendMessageByEvent(SendMessageData sendMessageData) {
        try {
            sendMessageData.setElSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElSwitch", false));
            sendMessageData.setElCheckSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setElCheckSwitch", false));
            sendMessageData.setTransferSwitch(duccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "setTransferSwitch", false));
            return super.testSendMessageByEvent(sendMessageData);
        } catch (Exception e) {
            log.error("MessageFrameUtil#testSendMessage has error", e);
            throw e;
        }
    }

}
package com.jd.newnethp.diag.front.center.service.mq.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.mq.MobileStatusEventMqService;
import com.jd.newnethp.media.diag.export.media.entity.MobileStatusEvent;
import com.jd.newnethp.media.diag.export.media.enums.MobileStatusEventTypeEnum;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 中台电话事件处理接口实现
 *
 * @author chenweixu3
 * @date 2022/3/28 5:46 PM
 **/
@Service
public class MobileStatusEventMqServiceImpl implements MobileStatusEventMqService {

    /**
     * logger
     */
    private final static Logger logger = LogUtil.getLogger(MobileStatusEventMqServiceImpl.class);

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private MessageFrameUtil messageFrameUtil;

    @Override
    public Boolean dealMobileStatusEvent(MobileStatusEvent mobileStatusEvent) {
        logger.info("MobileStatusEventMqServiceImpl#dealMobileStatusEvent -> mobileStatusEvent={}", JsonUtil.toJSONString(mobileStatusEvent));
        boolean result = true;
        try {
            // 对消息的Scene进行过滤
            if (mobileStatusEvent.getScene() != null && duccUtil.hasUccConfigByValue(DuccResource.CORE_SYSTEM, DuccConstant.MOBILESTATUSEVENTLISTENER_DEAL_SCENE_COLLECTION, String.valueOf(mobileStatusEvent.getScene()))) {
                logger.info("MobileStatusEventMqServiceImpl#dealMobileStatusEvent -> 准备发送消息, diagId={}, event={}", mobileStatusEvent.getBusinessId(), mobileStatusEvent.getEventType());
                Map<String, Object> param = new HashMap<>();
                param.put("mobileStatusEvent", mobileStatusEvent);
                if (MobileStatusEventTypeEnum.IN_MEETING.getCode().equals(mobileStatusEvent.getEventType())) {
                    JSONObject callStartInfoJO = (JSONObject) mobileStatusEvent.getStatusInfo();
                    if (mobileStatusEvent.getOrganizerRole() != null) {
                        callStartInfoJO.put("organizerRole", mobileStatusEvent.getOrganizerRole());
                    }
                    callStartInfoJO.put("meetingStartTime", DateUtil.formatDate(callStartInfoJO.getDate("meetingStartTime"), "yyyy-MM-dd HH:mm:ss"));
                    param.put("callStartInfo", callStartInfoJO);
                } else if (MobileStatusEventTypeEnum.OUT_MEETING.getCode().equals(mobileStatusEvent.getEventType())) {
                    JSONObject callEndInfoJO = (JSONObject) mobileStatusEvent.getStatusInfo();
                    if (mobileStatusEvent.getOrganizerRole() != null) {
                        callEndInfoJO.put("organizerRole", mobileStatusEvent.getOrganizerRole());
                    }
                    callEndInfoJO.put("meetingStartTime", DateUtil.formatDate(callEndInfoJO.getDate("meetingStartTime"), "yyyy-MM-dd HH:mm:ss"));
                    callEndInfoJO.put("meetingEndTime", DateUtil.formatDate(callEndInfoJO.getDate("meetingEndTime"), "yyyy-MM-dd HH:mm:ss"));
                    param.put("callEndInfo", callEndInfoJO);
                } else if (MobileStatusEventTypeEnum.ERROR_MEETING.getCode().equals(mobileStatusEvent.getEventType())) {
                    JSONObject callExceptionInfoJO = (JSONObject) mobileStatusEvent.getStatusInfo();
                    if (mobileStatusEvent.getOrganizerRole() != null) {
                        callExceptionInfoJO.put("organizerRole", mobileStatusEvent.getOrganizerRole());
                    }
                    callExceptionInfoJO.put("meetingEndTime", DateUtil.formatDate(callExceptionInfoJO.getDate("meetingEndTime"), "yyyy-MM-dd HH:mm:ss"));
                    param.put("callExceptionInfo", callExceptionInfoJO);
                }
                param.put("diagId", mobileStatusEvent.getBusinessId());
                SendMessageData sendMessageData = new SendMessageData();
                sendMessageData.setEvent("mobileStatusEvent");
                sendMessageData.setEventType(mobileStatusEvent.getEventType());
                sendMessageData.setParam(param);
                logger.info("MobileStatusEventMqServiceImpl#dealMobileStatusEvent -> messageFrameUtil.sendMessageByEvent 入参 sendMessageData={}", JsonUtil.toJSONString(sendMessageData));
                Map<String, MessageSendResultData> sendResult = messageFrameUtil.sendMessageByEvent(sendMessageData);
                logger.info("MobileStatusEventMqServiceImpl#dealMobileStatusEvent -> messageFrameUtil.sendMessageByEvent 返回 result={}", JsonUtil.toJSONString(sendResult));
            } else {
                logger.info("MobileStatusEventMqServiceImpl#dealMobileStatusEvent -> 不需要处理的事件 mobileStatusEvent.Scene={}", mobileStatusEvent.getScene());
            }
        } catch (Throwable t) {
            logger.error("MobileStatusEventMqServiceImpl#dealMobileStatusEvent -> 消息发送失败, mobileStatusEvent={}", JsonUtil.toJSONString(mobileStatusEvent), t);
            result = false;
        }
        return result;
    }

}
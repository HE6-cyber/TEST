package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @Classname RobotAIMedicalRecordShowEndVega
 * @Description 检测工具-问诊结束脚本
 * @Date 2024/06/04
 * @Created by fengpeng
 */
public class RobotAIMedicalRecordShowEndVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    @Override
    public Object run(Binding binding) {
        JSONObject jsonObject = new JSONObject();
        try {
            Object pinObj = binding.getVariable("userPin");
            if (Objects.isNull(pinObj)) {
                logger.error("RobotAIMedicalRecordShowEndVega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object streamChatIdObj = binding.getVariable("streamChatId");
            if (Objects.isNull(streamChatIdObj)) {
                logger.error("RobotAIMedicalRecordShowEndVega screenItemId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            if (Objects.isNull(screenRecordIdObj)) {
                logger.error("RobotAIMedicalRecordShowEndVega screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            String streamChatId = (String) streamChatIdObj;
            Long screenRecordId = (Long) screenRecordIdObj;
            String pin = (String) pinObj;
            logger.info("RobotAIMedicalRecordShowEndVega -> run | streamChatId:{},screenRecordId:{},pin:{}", streamChatId, screenRecordId, pin);
            String key = ScreenItemInfo.getScreenItemInfoCacheKey(pin, screenRecordId.toString());
            String value = jimRedisService.get(key);
            logger.info("RobotAIMedicalRecordShowEndVega -> run | ScreenItemInfo:{}", value);
            if (StringUtil.isBlank(value)) {
                logger.error("RobotAIMedicalRecordShowEndVega screenItemInfo is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo screenItemInfo = JsonUtil.parseObject(value, ScreenItemInfo.class);;
            String redisKey = "robot4_attachment_business_signal_redis_key_" + streamChatId;
            String attachment = jimRedisService.get(redisKey);
            logger.info("RobotAIMedicalRecordShowEndVega -> run | attachment:{}", attachment);
            if(StringUtil.isNotBlank(attachment)){
                this.pushResultMsg(screenItemInfo);
                this.updateScreenRecord(screenItemInfo);
            }

        } catch (Throwable throwable) {
            logger.error("RobotAIMedicalRecordShowEndVega -> run | error", throwable);
        }
        return jsonObject;
    }

    private void pushResultMsg(ScreenItemInfo screenItemInfo) {
        //1-推送咚咚消息
        logger.info("RobotAIMedicalRecordShowEndVega.pushResultMsg.start,screenItemInfo={}", JSON.toJSONString(screenItemInfo));
        Map<String, Object> resultAddChat = new HashMap<>();
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", "信息收集完毕，请您及时找医生就诊");
        resultAddChat.put("tempShowInput", true);
        resultAddChat.put("render", "sys");
        resultAddChat.put("screenChatSort",screenItemInfo.getChatIndexByChatBackSource("RobotAIMedicalRecordChatVega"));
        JSONObject jsonObject = new JSONObject(resultAddChat);
        DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsgExt(dongDongMsgChannelDTO);
    }

    private void updateScreenRecord(ScreenItemInfo screenItemInfo){
        ScreenRecordParam screenRecordParam = new ScreenRecordParam();
        screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
        screenRecordParam.setScreenItemId(screenItemInfo.getScreenItemId());
        screenRecordParam.setUserPin(screenItemInfo.getPin());
        screenRecordParam.setScreenStatus(2);
        screenRecordParam.setEndTime(new Date());
        screenToolExportRpc.saveScreenRecord(screenRecordParam);
    }

}

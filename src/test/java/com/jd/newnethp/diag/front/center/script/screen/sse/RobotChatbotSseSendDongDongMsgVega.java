package com.jd.newnethp.diag.front.center.script.screen.sse;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 对话机器人 -sse结束后发送咚咚消息
 */

public class RobotChatbotSseSendDongDongMsgVega extends SingletonScript {

    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSseSendDongDongMsgVega-->binding={}", JsonUtil.toJSONString(binding));
        Object param = binding.getVariable("screenItemInfo");
        if (Objects.isNull(param)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String,Object>  map =new HashMap<>();
        map.put("success",false);
        try {
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            String streamChatId = binding.getVariable("streamChatId").toString();
            String userPin = binding.getVariable("userPin").toString();
            Long screenRecordId = (Long) binding.getVariable("screenRecordId");
            String text = binding.getVariable("text").toString();
            String msgBackSource =binding.getVariable("msgBackSource").toString();
            StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable("listener");
            Long diagId = null;
            Map<String, Object> customJsonDataFields= null;
            // 处理问诊单
            if (Objects.nonNull(listener)){
                ChatbotStreamRequestParam streamRequestParam = listener.getParam();
                ChatbotStreamQueryParam query = streamRequestParam.getQuery();
                String customJsonData = query.getCustomJsonData();
                if (StringUtil.isNotBlank(customJsonData)){
                    JSONObject customJsonDataJson = JsonUtil.parseObject(customJsonData);
                    diagId = customJsonDataJson.getLong("diagId");
                    logger.info("RobotChatbotSseSendDongDongMsgVega run listener.diagId={}",diagId);
                }
                customJsonDataFields = listener.getCustomJsonDataFields();
            }

            if (StringUtil.isBlank(msgBackSource)){
                msgBackSource = "Robot4SseChatVega";
            }
            boolean isError =false;
            if (binding.hasVariable("isError")){
                isError = (boolean) binding.getVariable("isError");
            }
            String msgOrigin = null;
            if (binding.hasVariable("msgOrigin")){
                msgOrigin = (String) binding.getVariable("msgOrigin");
            }
            if (Objects.equals(msgOrigin,"stop")){
                diagId = (Long) binding.getVariable("diagId");
                isError =true;
            }
            boolean evaluate = true;
            if (binding.hasVariable("evaluate")){
                evaluate = (boolean) binding.getVariable("evaluate");
            }

            Map<String,Object> customBizDataMap = new HashMap<>();
            if (binding.hasVariable("customBizData")){
                customBizDataMap = (Map<String, Object>) binding.getVariable("customBizData");
            }

            logger.info("RobotChatbotSseSendDongDongMsgVega run diagId={}",diagId);
            Object attachment = binding.getVariable("attachment");

            JSONObject jsonObject= new JSONObject();
            jsonObject.put("msgType", "text");
            jsonObject.put("text", text);
            jsonObject.put("streamChatId", streamChatId);
            jsonObject.put("screenRecordId", screenRecordId);
            if (isError || !evaluate){
                jsonObject.put("isEvaluation", false);
            }else {
                jsonObject.put("isEvaluation", true);
            }
            jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource(msgBackSource));
            jsonObject.put("attachment", attachment);
            jsonObject.put("isError",isError);
            jsonObject.put("msgSource","sse");
            jsonObject.put("customBizDataMap",customBizDataMap);
            jsonObject.put("diagId",diagId);
            if(customJsonDataFields != null &&!customJsonDataFields.isEmpty()){
                logger.info("RobotChatbotSseSendDongDongMsgVega run customJsonDataFields={}",JsonUtil.toJSONString(customJsonDataFields));
                jsonObject.putAll(customJsonDataFields);
            }

            String chatbotWriteDongDongCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STREAM_CHAT_ID_WRITE_DONG_DONG_KEY,userPin,screenRecordId,streamChatId);
            boolean exists = jimRedisService.exsits(chatbotWriteDongDongCacheKey);
            logger.info("RobotChatbotSseSendDongDongMsgVega run chatbotWriteDongDongCacheKey={},exists={}",chatbotWriteDongDongCacheKey,exists);
            if (exists){
                logger.info("RobotChatbotSseSendDongDongMsgVega run 已经发送过消息了 chatbotWriteDongDongCacheKey={}",chatbotWriteDongDongCacheKey);
                map.put("success",true);
                return map;
            }
            final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
            Boolean aBoolean = messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
            if (aBoolean){
                jimRedisService.setEx(chatbotWriteDongDongCacheKey,"OK",2, TimeUnit.DAYS);
            }
            map.put("success",true);
        }catch (Throwable ex){
            logger.error("RobotChatbotSseSendDongDongMsgVega run ex",ex);
        }
        return map;
    }
}

package com.jd.newnethp.diag.front.center.script.screen.sse._179;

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

public class RobotChatbotSseSendDongDongMsg_179Vega extends SingletonScript {
    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotSseSendDongDongMsg_179Vega-->binding={}", JsonUtil.toJSONString(binding));
        Object param = binding.getVariable("screenItemInfo");
        if (Objects.isNull(param)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String,Object> map =new HashMap<>();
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

                Boolean sendDongDongStop =listener.getVariable("sendDongDongStop",Boolean.class);
                logger.info("RobotChatbotSseSendDongDongMsg_179Vega-->sendDongDongStop={}", sendDongDongStop);
                if(sendDongDongStop!=null && sendDongDongStop){
                    map.put("success",true);
                    return map;
                }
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

            logger.info("RobotChatbotSseSendDongDongMsg_179Vega run diagId={}",diagId);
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

            String chatbotWriteDongDongCacheKey = String.format(ChatbotCacheKeyConstants.CHATBOT_SSE_STREAM_CHAT_ID_WRITE_DONG_DONG_KEY,userPin,screenRecordId,streamChatId);
            boolean exists = jimRedisService.exsits(chatbotWriteDongDongCacheKey);
            logger.info("RobotChatbotSseSendDongDongMsg_179Vega run chatbotWriteDongDongCacheKey={},exists={}",chatbotWriteDongDongCacheKey,exists);
            if (exists){
                logger.info("RobotChatbotSseSendDongDongMsg_179Vega run 已经发送过消息了 chatbotWriteDongDongCacheKey={}",chatbotWriteDongDongCacheKey);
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
            logger.error("RobotChatbotSseSendDongDongMsg_179Vega run ex",ex);
        }
        return map;
    }
}

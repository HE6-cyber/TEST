package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.jmq.client.producer.MessageProducer;
import com.jd.jmq.common.exception.JMQException;
import com.jd.jmq.common.message.Message;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.MqConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.*;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @Classname RobotAIMedicalRecordTriageVega
 * @Description 检测工具-意图识别脚本
 * 1、判断是否问诊意图
 * @Date 2024/05/27
 * @Created by fengpeng
 */
public class RobotAIMedicalRecordTriageVega extends SingletonScript {


    @Value('${jdh_model_gateway_url}')
    private String jdh_model_gateway_url;

    /**
     * 健康大模型网关地址
     */
    private final String JDH_MODEL_GATEWAY_URL = "/llm/rest";

    /**
     * APP_KEY
     */
    @Value('${jdh_model_gateway_appKey}')
    private String jdh_model_gateway_appKey;


    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private MessageCenterService messageCenterService;
    @Resource
    private MessageProducer messageProducerFrontCore;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotAIMedicalRecordTriageVega-->inter={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("RobotAIMedicalRecordTriageVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            Long screenRecordId = screenItemInfo.getScreenRecordId();
            String sceneCode = null;
            String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
            if (StringUtil.isNotBlank(config)) {
                Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
                sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
            }
            if (StringUtil.isBlank(sceneCode)) {
                return map;
            }

            ScreenRecordParam screenRecordParam = new ScreenRecordParam();
            screenRecordParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
            screenRecordParam.setUserPin(screenItemInfo.getPin());
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
            if (screenRecord == null) {
                logger.error("RobotAIMedicalRecordTriageVega -> run | screenRecord is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final String extInfo = screenRecord.getExtInfo();
            if (StringUtil.isBlank(extInfo)) {
                logger.error("RobotAIMedicalRecordTriageVega -> run | extInfo is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final JSONObject extIn = JSON.parseObject(extInfo);

            final Object chatCode = extIn.get("chatCode");
            if (Objects.isNull(chatCode)) {
                logger.error("RobotAIMedicalRecordTriageVega -> run | chatCode is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            //消息体
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }

            if (chatMessage != null) {
                String content = chatMessage.getBody().getContent();
                JSONObject current = (JSONObject) binding.getVariable("current");
                //状态finish 或者 意图识别为问诊，意图识别脚本结束
                map.put("chatStatus","finish");
                //先发咚咚消息
                String streamChatId = UuidUtils.getUUID();
                Map<String, Object> resultAddChat = buildStreamChat(streamChatId,screenItemInfo);
                resultAddChat.put("screenChatSort",screenItemInfo.getChatIndexByChatBackSource("RobotAIMedicalRecordTriageVega"));
                JSONObject dongDongMsg = new JSONObject(resultAddChat);
                DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(dongDongMsg);
                messageCenterService.sendDongDongMsgExt(dongDongMsgChannelDTO);
                //记录意图识别次数
                String redisIncKey = "robot_ai_medical_record_triage_redis_inc_prefix_" + screenRecordId;
                jimRedisService.inc(redisIncKey);
                jimRedisService.expire(redisIncKey, screenItemInfo.getRecordStrategyDurationSecond());
                //进入意图识别判断
                if(StringUtil.isNotBlank(content) && ("finish".equals(current.getString("chatStatus")) || isConsultation(chatCode,content,sceneCode))){
                    String redisKey = "robot_ai_medical_record_triage_redis_key_prefix_" + screenRecordId;
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("chatMessage",chatMessage);
                    jsonObject.put("streamChatId",streamChatId);
                    jimRedisService.setEx(redisKey, jsonObject.toJSONString(), screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
                }else{
                    //意图识别不通过，推送兜底话术
                    ChatStreamParam streamParam = buildStreamParam(streamChatId,sceneCode,screenItemInfo, chatMessage);
                    this.sendMessage(streamParam);
                }
            }

        } catch (Exception e) {
            logger.error("RobotAIMedicalRecordTriageVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENGUIDESHOPPINGVEGA_ERROR, String.format("RobotAIMedicalRecordTriageVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    /**
     * 判断是否为问诊
     * @param chatCode 聊天编码
     * @param content 内容
     * @param sceneCode 场景编码
     * @return 是否为咨询的布尔值
     */
    private Boolean isConsultation(Object chatCode,String content,String sceneCode){
        if(Objects.isNull(chatCode) ){
            return true;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("model", "Kwaiv9e3");
        jsonObject.put("app_key", jdh_model_gateway_appKey);
        jsonObject.put("method", "jdh.agent.hospital");
        jsonObject.put("scene_code", sceneCode);
        jsonObject.put("chat_code", chatCode);
        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.put("role","user");
        message.put("content",content);
        messages.add(message);
        jsonObject.put("messages", messages);
        String httpResult = sendPostReq(jdh_model_gateway_url + JDH_MODEL_GATEWAY_URL, jsonObject.toJSONString());
        logger.info("RobotAIMedicalRecordTriageVega -> 算法返回httpResult:{}", JSON.toJSONString(httpResult));
        return extractContent(httpResult);
    }


    private Boolean extractContent(String jsonResponse) {
        Boolean result = false;

        try {
            // 将字符串转换为JSONObject
            JSONObject jsonObject = JSON.parseObject(jsonResponse);

            // 获取choices数组
            JSONArray choices = jsonObject.getJSONArray("choices");

            // 遍历choices数组
            for (int i = 0; i < choices.size(); i++) {
                JSONObject choice = choices.getJSONObject(i);
                JSONObject message = choice.getJSONObject("message");
                JSONArray attachments = message.getJSONArray("attachment");

                // 遍历attachments数组
                for (int j = 0; j < attachments.size(); j++) {
                    JSONObject attachment = attachments.getJSONObject(j);
                    JSONObject commandJson = attachment.getJSONObject("content").getJSONObject("command");
                    String name = commandJson.getString("name");
                    //判断意图识别是不是问诊类型
                    if(StringUtil.isNotBlank(name) && "consult_symptom".equals(name)){
                        result = true;
                    }
                }
            }

        } catch (Exception throwable) {
            logger.info("RobotAIMedicalRecordTriageVega -> extractContent | error,throwable", throwable);
        }
        return result;
    }

    private String sendPostReq(String url, String jsonStr) {
        logger.info("RobotAIMedicalRecordTriageVega -> sendPostReq | url:{},jsonStr:{}", url, jsonStr);
        // 创建httpClient
        CloseableHttpClient httpClient = HttpClients.createDefault();
        // 创建post请求方式实例
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("Content-type", "application/json;charset=utf-8");

        // 设置参数---设置消息实体 也就是携带的数据
        StringEntity entity = new StringEntity(jsonStr, StandardCharsets.UTF_8);
        // 设置编码格式
        entity.setContentEncoding("UTF-8");
        // 发送Json格式的数据请求
        entity.setContentType("application/json");
        // 把请求消息实体塞进去
        httpPost.setEntity(entity);
        // 执行http的post请求
        CloseableHttpResponse httpResponse;
        String result = null;
        try {
            httpResponse = httpClient.execute(httpPost);
            result = EntityUtils.toString(httpResponse.getEntity(), "UTF-8");
            if (httpResponse.getStatusLine().getStatusCode() != 200) {
                logger.warn("RobotAIMedicalRecordTriageVega -> sendPostReq | error，result:{}", result);
            }
        } catch (Exception e) {
            logger.error("RobotAIMedicalRecordTriageVega -> sendPostReq | error", e);
            e.printStackTrace();
        }
        logger.info("RobotAIMedicalRecordTriageVega -> sendPostReq | result:{}", result);
        return result;
    }

    private ChatStreamParam buildStreamParam(String streamChatId,String sceneCode, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage) {
        final ChatStreamParam chatStreamParam = new ChatStreamParam();
        chatStreamParam.setSceneCode(sceneCode);
        chatStreamParam.setUserPin(screenItemInfo.getPin());
        chatStreamParam.setSessionId(screenItemInfo.getSid());
        chatStreamParam.setPreMessageId(chatMessage.getMid().toString());
        chatStreamParam.setInput(chatMessage.getBody().getContent());
        chatStreamParam.setChatBotPin(screenItemInfo.getChatBotPin());
        chatStreamParam.setBusinessTime(System.currentTimeMillis());
        chatStreamParam.setContent("患者您好，我需要更多地了解您的情况，您最近的睡眠和食欲怎么样？");
        chatStreamParam.setIsEnd(1);
        chatStreamParam.setBusinessId(screenItemInfo.getScreenRecordId().toString());
        chatStreamParam.setChatId(streamChatId);

        final HashMap<String, Object> infoMap = new HashMap<>();
        infoMap.put("streamChatId", streamChatId);
        infoMap.put("screenRecordId", screenItemInfo.getScreenRecordId().toString());
        infoMap.put("businessTime", chatStreamParam.getBusinessTime());
        chatStreamParam.setInfo(infoMap);

        logger.info("RobotAIMedicalRecordTriageVega -> convertChatStreamParam | chatStreamParam:{}", JSON.toJSONString(chatStreamParam));
        return chatStreamParam;
    }

    private void sendMessage(ChatStreamParam param) {
        //构建消息对象
        logger.info("RobotAIMedicalRecordTriageVega.sendMessage message : {}", JsonUtil.toJSONString(param));
        Message message = new Message();
        message.setTopic(MqConstant.DIAGFRONT_STREAM_CHAT_TOPIC);
        message.setBusinessId(param.getBusinessId());
        message.setText(JsonUtil.toJSONString(param));
        try {
            messageProducerFrontCore.send(message);
        } catch (JMQException e) {
            logger.error("RobotAIMedicalRecordTriageVega->sendMessage,error", e);
        }
    }

    private Map<String, Object> buildStreamChat(String streamChatId, ScreenItemInfo screenItemInfo) {
        Map<String, Object> resultAddChat = new HashMap();
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", "请稍后...");
        resultAddChat.put("streamChatId", streamChatId);
        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
        resultAddChat.put("isEvaluation", true);
        return resultAddChat;
    }

}

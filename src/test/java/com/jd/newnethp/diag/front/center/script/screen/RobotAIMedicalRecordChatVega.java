package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.jmq.client.producer.MessageProducer;
import com.jd.jmq.common.exception.JMQException;
import com.jd.jmq.common.message.Message;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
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
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Classname RobotAIMedicalRecordTriageVega
 * @Description 检测工具-问诊脚本
 * 1、机器人连续提问，生成病历
 * @Date 2024/05/27
 * @Created by fengpeng
 */
public class RobotAIMedicalRecordChatVega extends SingletonScript {

    @Value('${jdh_model_gateway_url}')
    private String jdh_model_gateway_url;
    @Value('${jdh_model_gateway_appKey}')
    private String jdh_model_gateway_appKey;
    private final String CHAT_URL = "/router/rest";

    private static final String ERROR_TEXT = "哎呀，不好意思，网络开小差了，请稍后再试试吧。";

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private ChatStreamResponseTool chatStreamResponseTool;
    @Autowired
    private MessageCenterService messageCenterService;
    @Resource
    private MessageProducer messageProducerFrontCore;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotAIMedicalRecordChatVega-->inter={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            JSONObject current = (JSONObject) binding.getVariable("current");
            if(!Objects.isNull(current) && "finish".equals(current.getString("chatStatus"))){
                map.put("chatStatus", "finish");
                return map;
            }
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("RobotAIMedicalRecordChatVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String streamChatFinish = "";
            if (binding.hasVariable("streamChatFinish")) {
                streamChatFinish = binding.getVariable("streamChatFinish").toString();
            }
            String streamChatShowEnd = "";
            if (binding.hasVariable("streamChatShowEnd")) {
                streamChatShowEnd = binding.getVariable("streamChatShowEnd").toString();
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
                logger.error("RobotAIMedicalRecordChatVega -> run | screenRecord is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final String extInfo = screenRecord.getExtInfo();
            if (StringUtil.isBlank(extInfo)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final JSONObject extIn = JSON.parseObject(extInfo);

            final Object chatCode = extIn.get("chatCode");
            if (Objects.isNull(chatCode)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            //消息体
            CommonChatMessage chatMessage = null;
            String streamChatId = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }
            if(chatMessage == null){
                String redisKey = "robot_ai_medical_record_triage_redis_key_prefix_" + screenRecordId;
                String chatMessageJson = jimRedisService.get(redisKey);
                if(StringUtil.isNotEmpty(chatMessageJson)) {
                    JSONObject jsonObject = JSON.parseObject(chatMessageJson);
                    chatMessage = jsonObject.getObject("chatMessage", CommonChatMessage.class);
                    streamChatId = jsonObject.getString("streamChatId");
                    jimRedisService.del(redisKey);
                }
            }
            logger.info("RobotAIMedicalRecordChatVega.CommonChatMessage chatMessage:{}",JSON.toJSONString(chatMessage));
            String redisKey = "robot_ai_medical_record_chat_redis_inc_prefix_" + screenRecordId;
            if (chatMessage != null) {
                //先发咚咚消息
                if(streamChatId == null) {
                    streamChatId = UuidUtils.getUUID();
                    Map<String, Object> resultAddChat = buildStreamChat(streamChatId, screenItemInfo);
                    resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("RobotAIMedicalRecordChatVega"));
                    JSONObject dongDongMsg = new JSONObject(resultAddChat);
                    DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(dongDongMsg);
                    messageCenterService.sendDongDongMsgExt(dongDongMsgChannelDTO);
                }
                Long count = jimRedisService.inc(redisKey);
                if(count > 8){
                    this.businessStreamChat(screenItemInfo,chatMessage,chatCode,sceneCode,UuidUtils.getUUID(),true);
                    ChatModelParam streamParam = buildStreamParam(streamChatId, chatCode,sceneCode,screenItemInfo, chatMessage);
                    ChatStreamParam chatStreamParam = this.convertChatStreamParam(streamParam);
                    this.sendMessage(chatStreamParam);
                    jimRedisService.setEx("robot4_attachment_business_signal_redis_key_" + streamParam.getStreamChatId(), "1", 3, TimeUnit.DAYS);
                    jimRedisService.del(redisKey);
                }else{
                    jimRedisService.expire(redisKey, screenItemInfo.getRecordStrategyDurationSecond());
                    this.businessStreamChat(screenItemInfo,chatMessage,chatCode,sceneCode,streamChatId,false);
                }
            } else if (StringUtil.isNotBlank(streamChatFinish)) {
                String mqContent = "";
                if (binding.hasVariable("mqContent")) {
                    mqContent = binding.getVariable("mqContent").toString();
                    JSONObject mqJson = JSON.parseObject(mqContent);
                    if(ERROR_TEXT.equals(mqJson.getString("content")) && jimRedisService.exsits(redisKey)){
                        jimRedisService.incBy(redisKey,-1);
                    }
                }
            }

        } catch (Exception e) {
            logger.error("RobotAIMedicalRecordChatVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_SCREENGUIDESHOPPINGVEGA_ERROR, String.format("RobotAIMedicalRecordTriageVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private void businessStreamChat(ScreenItemInfo screenItemInfo,CommonChatMessage chatMessage,Object chatCode,String sceneCode,String streamChatId,Boolean sync) {
        logger.info("RobotAIMedicalRecordTriageVega.businessStreamChat.start,pin={}", screenItemInfo.getPin());
        ChatModelParam streamParam = buildStreamParam(streamChatId, chatCode,sceneCode,screenItemInfo, chatMessage);
        if(sync){
            chatStreamResponseTool.llmSseChatCompletions(jdh_model_gateway_url + CHAT_URL, streamParam,chatMessage);
        }else {
            //线程池处理
            chatStreamResponseTool.sendChatStreamContentMessage(jdh_model_gateway_url + CHAT_URL, streamParam,chatMessage);
        }

    }

    private ChatModelParam buildStreamParam(String streamChatId,Object chatCode,String sceneCode, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage) {

        final ChatModelParam chatModelParam = new ChatModelParam();
        chatModelParam.setUserPin(screenItemInfo.getPin());
        chatModelParam.setChatBotPin(screenItemInfo.getChatBotPin());
        chatModelParam.setSessionId(screenItemInfo.getSid());
        chatModelParam.setStreamChatId(streamChatId);
        chatModelParam.setBusinessId(screenItemInfo.getScreenRecordId().toString());
        chatModelParam.setScreenItemId(screenItemInfo.getScreenItemId());
        chatModelParam.setModel("Kwaiv9e3");
        chatModelParam.setApp_key(jdh_model_gateway_appKey);
        chatModelParam.setMethod("jdh.inquiry.generate");
        chatModelParam.setScene_code(sceneCode);
        chatModelParam.setChat_code((String) chatCode);
        chatModelParam.setStream(true);
        chatModelParam.setConfigMessage("您的复诊情况我已基本了解，如需找医生进一步问诊，请进入“京东健康诊后服务”公众号，点击“问医生”按钮并选择您需要的服务，谢谢！");
        if (chatMessage != null) {
            chatModelParam.setPreMessageId(chatMessage.getMid().toString());
            ChatModelParam.Message message = new ChatModelParam.Message();
            message.setContent(chatMessage.getBody().getContent());
            chatModelParam.setMessages(Collections.singletonList(message));
        }
        ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();
        parameter.setSku_info_list(new ArrayList<>());
        chatModelParam.setParameter(parameter);
        return chatModelParam;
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

    private ChatStreamParam convertChatStreamParam(ChatModelParam streamParam) {

        final ChatStreamParam chatStreamParam = new ChatStreamParam();
        chatStreamParam.setSceneCode(streamParam.getScene_code());
        chatStreamParam.setUserPin(streamParam.getUserPin());
        chatStreamParam.setSessionId(streamParam.getSessionId());
        chatStreamParam.setPreMessageId(streamParam.getPreMessageId());
        chatStreamParam.setInput(streamParam.getMessages().get(0).getContent().toString());
        chatStreamParam.setChatBotPin(streamParam.getChatBotPin());

        if (CollectionUtil.isNotEmpty(streamParam.getParameter().getSku_info_list())) {
            chatStreamParam.setSkuIdList(streamParam.getParameter().getSku_info_list().stream().map(ChatModelParam.Sku::getSku_id).collect(Collectors.toList()));
        }

        chatStreamParam.setBusinessTime(System.currentTimeMillis());
        chatStreamParam.setContent(streamParam.getConfigMessage());
        chatStreamParam.setIsEnd(1);
        chatStreamParam.setBusinessId(streamParam.getBusinessId());
        chatStreamParam.setChatId(streamParam.getStreamChatId());

        final HashMap<String, Object> infoMap = new HashMap<>();
        infoMap.put("streamChatId", streamParam.getStreamChatId());
        infoMap.put("screenRecordId", streamParam.getBusinessId());
        infoMap.put("businessTime", chatStreamParam.getBusinessTime());
        chatStreamParam.setInfo(infoMap);

        logger.info("RobotAIMedicalRecordChatVega -> convertChatStreamParam | chatStreamParam:{}", JSON.toJSONString(chatStreamParam));
        return chatStreamParam;
    }

    private void sendMessage(ChatStreamParam param) {
        //构建消息对象
        logger.info("RobotAIMedicalRecordChatVega.sendMessage message : {}", JsonUtil.toJSONString(param));
        Message message = new Message();
        message.setTopic(MqConstant.DIAGFRONT_STREAM_CHAT_TOPIC);
        message.setBusinessId(param.getBusinessId());
        message.setText(JsonUtil.toJSONString(param));
        try {
            messageProducerFrontCore.send(message);
        } catch (JMQException e) {
            logger.error("RobotAIMedicalRecordChatVega->sendMessage,error", e);
        }
    }

}

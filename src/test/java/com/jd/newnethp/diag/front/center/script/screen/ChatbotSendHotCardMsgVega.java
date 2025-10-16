package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.dto.RumorAnsweredDTO;
import com.jd.cmp.soa.ugc.dto.RumorDTO;
import com.jd.cmp.soa.ugc.dto.RumorStatisticsDTO;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.content.RumorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.*;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ScreenRecordSessionParam;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class ChatbotSendHotCardMsgVega extends SingletonScript {

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private ScreenToolService screenToolService;

    @Autowired
    private RumorExportServiceRpc rumorExportServiceRpc;
    @Autowired
    private ScreenChatManageService screenChatManageService;
    @Autowired
    private RobotGenerateContentService robotGenerateContentService;
    @Autowired
    private ScreenItemInfoCacheService itemInfoCacheService;

    @Override
    public Object run(Binding binding) {
        logger.info("ChatbotSendHotCardMsgVega -> binding:{}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        try {
            //解析参数，包含itemId、recordId、pin、发送的内容
            Object screenRecordIdObj = binding.getVariable("screenRecordId");
            if (Objects.isNull(screenRecordIdObj)) {
                logger.error("ChatbotSendMsgVega screenRecordId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Object screenItemIdObj = binding.getVariable("screenItemId");
            if (Objects.isNull(screenItemIdObj)) {
                logger.error("ChatbotSendMsgVega screenItemId is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Object pinObj = binding.getVariable("pin");
            if (Objects.isNull(pinObj)) {
                logger.error("ChatbotSendMsgVega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Object contentObj = binding.getVariable("content");
            if (Objects.isNull(contentObj)) {
                logger.error("ChatbotSendMsgVega content is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Map<String, Object> contentMap = JsonUtil.parseObject(contentObj.toString(), Map.class);
            String itemCacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(pinObj.toString(), screenRecordIdObj.toString());
            String cacheItemJson = jimRedisService.get(itemCacheKey);
            if (StringUtil.isEmpty(cacheItemJson)) {
                logger.error("ChatbotSendMsgVega item cache is null,key:{}", itemCacheKey);
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            ScreenItemInfo itemInfo = JsonUtil.parseObject(cacheItemJson, ScreenItemInfo.class);
            itemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.JDH_CHATBOT.getCode());
            itemInfoCacheService.updateScreenItemInfoCache(itemInfo, itemInfo.getRobotSceneFlag(), "ChatbotSendHotCardMsgVega");
            List<JSONObject> msgs = new ArrayList<>();
            for (Map.Entry<String, Object> contentEntry : contentMap.entrySet()) {
                JSONArray cardArray = (JSONArray) contentEntry.getValue();
                if (CollectionUtil.isEmpty(cardArray)) {
                    logger.error("ChatbotSendMsgVega cardArray is null");
                    throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
                }
                if (contentEntry.getKey().equals("hotQuestions")) {
                    final JSONObject o = (JSONObject) cardArray.get(0);
                    o.put("isUser", false);
                    msgs.add(o);
                }
                //热门问题卡片消息
                if (contentEntry.getKey().equals("hotCards")) {
                    JSONObject msg = new JSONObject();
                    msg.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
                    msg.put("nativeId", "00010209");
                    msg.put("templateData", contentEntry);
                    msg.put("isUser", false);
                    msgs.add(msg);
                }
                //辟谣消息卡片
                if (contentEntry.getKey().equals("rumorCards")) {
                    JSONObject rumorCard = (JSONObject) cardArray.get(0);
                    if (!rumorCard.containsKey("userAnswer")) {
                        logger.error("ChatbotSendMsgVega rumor userAnswer is null");
                        throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
                    }
                    RumorAnsweredDTO answeredDTO = new RumorAnsweredDTO();
                    answeredDTO.setRumorId((Long) rumorCard.get("contentId"));
                    answeredDTO.setUserAnswer((Integer) rumorCard.get("userAnswer"));
                    answeredDTO.setUserPin(pinObj.toString());
                    rumorExportServiceRpc.saveRumorAnswerReturnDetail(answeredDTO);

                    JSONObject msg = new JSONObject();
                    msg.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
                    msg.put("nativeId", "00010211");
                    msg.put("templateData", rumorCard);
                    RumorStatisticsDTO rumorStatisticsDTO = rumorExportServiceRpc.queryStatistics(184, rumorCard.getLong("contentId"));
                    if (rumorStatisticsDTO != null && Objects.nonNull(rumorStatisticsDTO.getAnsweredCount()) && rumorStatisticsDTO.getAnsweredCount() > 0) {
                        long trueRate = rumorStatisticsDTO.getTrueAnsweredCount() * 100 / rumorStatisticsDTO.getAnsweredCount();
                        rumorCard.put("trueAnsweredRate", trueRate);
                        rumorCard.put("falseAnsweredRate", 100 - trueRate);
                    }
                    msg.put("isUser", true);
                    msgs.add(msg);
                    //辟谣答案卡片00010212
                    JSONObject msgAnswer = new JSONObject();
                    msgAnswer.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
                    msgAnswer.put("nativeId", "00010212");
                    Map<String, Object> answerContent = new HashMap<>();
                    if (rumorCard.getInteger("userAnswer").equals(rumorCard.getInteger("answer"))) {
                        answerContent.put("rightFlag", "回答正确");
                    } else {
                        answerContent.put("rightFlag", "回答错误");
                    }
                    answerContent.put("answer", rumorCard.get("answer"));
                    answerContent.put("content", rumorCard.get("content"));
                    answerContent.put("contentId", rumorCard.get("contentId"));
                    msgAnswer.put("templateData", answerContent);
                    msgAnswer.put("isUser", false);
                    msgAnswer.put("isEvaluation", true);

                    RumorDTO rumorDTO = new RumorDTO();
                    rumorDTO.setRumorId(rumorCard.getLong("contentId"));
                    List<String> followupQues = robotGenerateContentService.genRumorFollowupQuestion(rumorDTO);
                    logger.info("ChatbotSendMsgVega -> rumorCard:{},followupQues:{}", JsonUtil.toJSONString(rumorCard), JsonUtil.toJSONString(followupQues));
                    if (CollectionUtil.isNotEmpty(followupQues)) {
                        msgAnswer.put("guessTraceAsk", followupQues);
                    }
                    msgs.add(msgAnswer);
                }
                //小贴士消息卡片
                if (contentEntry.getKey().equals("healthTipCards")) {
                    JSONObject healthTipCard = (JSONObject) cardArray.get(0);
                    JSONObject msg = new JSONObject();
                    msg.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
                    msg.put("nativeId", "00010213");
                    msg.put("templateData", healthTipCard);
                    msg.put("isUser", true);
                    msgs.add(msg);

                    ContentDTO contentDTO = new ContentDTO();
                    contentDTO.setContentId(healthTipCard.getLong("contentId"));
                    List<String> followupQues = robotGenerateContentService.genContentFollowupQuestion(contentDTO);
                    if (CollectionUtil.isNotEmpty(followupQues)) {
//                        String redisKey = "guess_trace_ask_" + msgAnswer.get("streamChatId");
//                        jimRedisService.setEx(redisKey, JsonUtil.toJSONString(followupQues), 6000, TimeUnit.SECONDS);
                    }

                    JSONObject msgAnswer = new JSONObject();
                    String content = healthTipCard.get("contentTitle") + "\n" + healthTipCard.get("content");
                    msgAnswer.put("msgType", ImMsgTypeEnum.TEXT.getCode());
                    msgAnswer.put("text", content);
                    msgAnswer.put("guessTraceAsk", followupQues);
//                    msgAnswer.put("streamChatId", UuidUtils.getUUID());
                    msgAnswer.put("screenRecordId", itemInfo.getScreenRecordId());
                    msgAnswer.put("isUser", false);
                    msgAnswer.put("isEvaluation", false);
                    msgs.add(msgAnswer);
//                    cacheRealTimeMsg(content, msgAnswer.get("streamChatId").toString(), itemInfo);


                }

                //中医养生贴士
                if (contentEntry.getKey().equals("yangShengTipCard")) {
                    JSONObject healthTipCard = (JSONObject) cardArray.get(0);

                    ContentDTO contentDTO = new ContentDTO();
                    contentDTO.setContentId(healthTipCard.getLong("contentId"));
                    List<String> followupQues = robotGenerateContentService.genContentFollowupQuestion(contentDTO);
                    JSONObject msgAnswer = new JSONObject();
                    String content = healthTipCard.get("contentTitle") + "\n" + healthTipCard.get("content");
                    msgAnswer.put("msgType", ImMsgTypeEnum.TEXT.getCode());
                    msgAnswer.put("text", content);
                    msgAnswer.put("guessTraceAsk", followupQues);
                    msgAnswer.put("screenRecordId", itemInfo.getScreenRecordId());
                    msgAnswer.put("isUser", false);
                    msgAnswer.put("isEvaluation", true);
                    msgAnswer.put("showEnd", true);
                    msgs.add(msgAnswer);
                }
            }
            //判断record是否启动，执行record流程
            if (CollectionUtil.isNotEmpty(msgs)) {
                ScreenRecordSessionParam recordSessionParam = new ScreenRecordSessionParam();
                recordSessionParam.setScreenRecordId(Long.parseLong(screenRecordIdObj.toString()));
                recordSessionParam.setUserPin(pinObj.toString());
                recordSessionParam.setScreenItemId(itemInfo.getScreenItemId());
                recordSessionParam.setChatBotPin(itemInfo.getChatBotPin());
                screenToolService.startRecordSession(recordSessionParam);
                Integer screenSort = getScreenChatSort(itemInfo);
                for (JSONObject msg : msgs) {
                    msg.put("screenChatSort", screenSort);
                    DongDongMsgChannelDTO dongDongMsgChannelDTO = buildMsg(msg, itemInfo, msg.getBoolean("isUser"));
                    result.put("mid", messageCenterService.sendDongDongMsgExt(dongDongMsgChannelDTO));
                }
            }
        } catch (Exception e) {
            logger.error("ChatbotSendHotCardMsgVega#run error", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        }
        return result;
    }

    private Integer getScreenChatSort(ScreenItemInfo itemInfo) {
        String itemCacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(itemInfo.getPin(), itemInfo.getScreenRecordId().toString());
        String cacheItemJson = jimRedisService.get(itemCacheKey);
        logger.error("ChatbotSendHotCardMsgVega getScreenChatSort,cacheItemJson:{}", cacheItemJson);
        itemInfo = JsonUtil.parseObject(cacheItemJson, ScreenItemInfo.class);
        int result = 0;
        List<JSONObject> chatConfig = getChatList(itemInfo);
        //找到第一个不是finish状态的位置
        if (CollectionUtil.isNotEmpty(chatConfig)) {
            for (int i = 0; i < chatConfig.size(); i++) {
                if ("finish".equals(chatConfig.get(i).getString("chatStatus"))) {
                    result++;
                }
            }
            if (result > chatConfig.size()) {
                result = chatConfig.size();
            }
        }
        return result;
    }

    private List<JSONObject> getChatList(ScreenItemInfo itemInfo) {
        List<JSONObject> jsonObjects = new ArrayList<>();
        Map<String, Object> objectMap = itemInfo.getScreenDetailsExt().get("chatConfig");
        if (MapUtils.isNotEmpty(objectMap)) {
            Collection<Object> values = objectMap.values();
            if (CollectionUtil.isNotEmpty(values)) {
                for (Object obj : values) {
                    if (Objects.isNull(obj)) {
                        continue;
                    }
                    List<JSONObject> jsonObjects1 = (List<JSONObject>) obj;
                    if (CollectionUtil.isNotEmpty(jsonObjects1)) {
                        jsonObjects.addAll(jsonObjects1);
                    }
                }
            }
        }
        return jsonObjects;
    }

    private DongDongMsgChannelDTO buildMsg(JSONObject msg, ScreenItemInfo itemInfo, boolean isUser) {
        msg.remove("isUser");
        DongDongMsgChannelDTO dongDongMsgChannelDTO = itemInfo.buildTextMessage(msg);
        if (isUser && Objects.nonNull(dongDongMsgChannelDTO)) {
            dongDongMsgChannelDTO.setFromPin(itemInfo.getPin());
            dongDongMsgChannelDTO.setFromApp(DongDongAppEnum.fromTenant(itemInfo.getTenantType()).getPatientApp());
            dongDongMsgChannelDTO.setToApp(DongDongAppEnum.fromTenant(itemInfo.getTenantType()).getDoctorApp());
        }
        return dongDongMsgChannelDTO;
    }

    private void cacheRealTimeMsg(String content, String streamChatId, ScreenItemInfo itemInfo) {
        Map bodyMap = new HashMap();
        bodyMap.put("text", content);
        bodyMap.put("isfinish", true);
        bodyMap.put("isError", false);
        double score = System.currentTimeMillis();
        String realTimeMsgkey = ChatStreamResponseTool.getRealTimeMsgkey(itemInfo.getPin(), "screen", itemInfo.getScreenRecordId().toString(), streamChatId);
        logger.info("ChatbotSendHotCardMsgVega-->cacheRealTimeMsg msg={}", JsonUtil.toJSONString(bodyMap));
        screenChatManageService.cacheRealTimeMsg(realTimeMsgkey, score, JsonUtil.toJSONString(bodyMap));
    }
}

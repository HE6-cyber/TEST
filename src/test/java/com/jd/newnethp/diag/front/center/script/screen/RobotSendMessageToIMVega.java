package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.cmp.soa.ugc.dto.ContentDTO;
import com.jd.cmp.soa.ugc.dto.ContentParagraphDTO;
import com.jd.cmp.soa.ugc.param.ContentParam;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotGenerateContentService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenChatManageService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.UserTagNewsDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.in.diag.export.im.dto.SessionTenantParam;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 发送消息到IM
 * @date 2024/9/13 14:58
 */
public class RobotSendMessageToIMVega extends SingletonScript {

    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private RobotGenerateContentService robotGenerateContentService;

    @Autowired
    private ScreenChatManageService screenChatManageService;

    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private ScreenItemInfoCacheService screenItemInfoCacheService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotSendMessageToIMVega -> run | enter");

        if (!binding.hasVariable("screenItemInfo")) {
            logger.error("RobotSendMessageToIMVega screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        if (!binding.hasVariable("mid")) {
            logger.error("RobotSendMessageToIMVega mid is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        if (!binding.hasVariable("bizCode")) {
            logger.error("RobotSendMessageToIMVega bizCode is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        try {

            String bizCode = (String) binding.getVariable("bizCode");

            if (!Objects.equals(bizCode, ChatbotUrlBizEnum.JDH_APP_SEND_CONTENT.getCode())) {
                return null;
            }

            Long mid = (Long) binding.getVariable("mid");
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");

            String contentId = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_CONTENT_ID);
            logger.info("contentId:{}", contentId);
            String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, screenItemInfo.getPin(), screenItemInfo.getScreenItemId(), contentId);
            logger.info("popupKey:{}", popupKey);
            final String string = jimRedisService.get(popupKey);
            logger.info("RobotSendMessageToIMVega -> run | string:{}", string);
            final UserTagNewsDTO userTagNewsDTO = JSON.parseObject(string, UserTagNewsDTO.class);
            //发送个性化问答
            if (Objects.equals("personalQuery", userTagNewsDTO.getContentType())) {
                screenItemInfoCacheService.updateScreenItemInfoCache(screenItemInfo, ChatbotBizCodeEnum.JDH_CHATBOT.getCode(), "RobotSendMessageToIMVega");
                //用户点击后再更新为T+2
                Long secondsLeftToSometimeInADay = TimeUtil.getSecondsLeftToSometimeInADay(1, 0);
                final String jdhAppUserIsClickPopPersonalQueryKey = RobotRedisKeyUtil.getJDHAPPUserIsClickPopPersonalQueryKey(screenItemInfo.getScreenItemId(), screenItemInfo.getPin());
                jimRedisService.setEx(jdhAppUserIsClickPopPersonalQueryKey, "1", secondsLeftToSometimeInADay, TimeUnit.SECONDS);

                String text = userTagNewsDTO.getNewsContent();
                sendUserMessage(text, screenItemInfo, mid);
            }
            //发送热门问答
            if (Objects.equals("hotQuery", userTagNewsDTO.getContentType())) {
                screenItemInfoCacheService.updateScreenItemInfoCache(screenItemInfo, ChatbotBizCodeEnum.JDH_CHATBOT.getCode(), "RobotSendMessageToIMVega");
                String text = userTagNewsDTO.getNewsContent();
                sendUserMessage(text, screenItemInfo, mid);
            }
            //发送热门贴士
            if (Objects.equals("hotTip", userTagNewsDTO.getContentType())) {
                screenItemInfoCacheService.updateScreenItemInfoCache(screenItemInfo, ChatbotBizCodeEnum.JDH_CHATBOT.getCode(), "RobotSendMessageToIMVega");
                sendHotTipMessage(screenItemInfo, contentId);
            }
            //发送心情树洞
            if (Objects.equals("moodHole", userTagNewsDTO.getContentType())) {
                //用户点击后再更新为T+2
                final String jdhAppUserIsClickPopMoodHoleKey = RobotRedisKeyUtil.getJDHAPPUserIsClickPopMoodHoleKey(screenItemInfo.getScreenItemId(), screenItemInfo.getPin());
                jimRedisService.setEx(jdhAppUserIsClickPopMoodHoleKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(2, 0), TimeUnit.SECONDS);

                streamChatThreadPoolTaskExecutor.submit(() -> {
                    Map<String, Object> checkParam = Maps.newHashMap();
                    checkParam.put("screenItemInfo", screenItemInfo);
                    fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("FrontFassRobotMoodTreeHoldVega"));
                });
            }

        } catch (Throwable throwable) {
            logger.error("RobotSendMessageToIMVega -> run | throwable", throwable);
        }

        return null;
    }

    private void sendHotTipMessage(ScreenItemInfo screenItemInfo, String contentId) {
        List<JSONObject> msgs = new ArrayList<>();
        final JSONObject healthTipCard = buildHotTipCard(contentId);
        JSONObject msg1 = new JSONObject();
        msg1.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        msg1.put("nativeId", "00010213");
        msg1.put("templateData", healthTipCard);
        msg1.put("isUser", true);
        msg1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        msgs.add(msg1);

        JSONObject msgAnswer = new JSONObject();
        String content = healthTipCard.get("contentTitle") + "\n" + healthTipCard.get("content");
        msgAnswer.put("msgType", ImMsgTypeEnum.TEXT.getCode());
        msgAnswer.put("text", ScreenRecordConstant.CHATBOT_STREAM_MESSAGE_WAITING_TEXT);
        msgAnswer.put("streamChatId", UuidUtils.getUUID());
        msgAnswer.put("screenRecordId", screenItemInfo.getScreenRecordId());
        msgAnswer.put("isUser", false);
        msgAnswer.put("isEvaluation", true);
        msgAnswer.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));

        msgs.add(msgAnswer);
        cacheRealTimeMsg(content, msgAnswer.get("streamChatId").toString(), screenItemInfo);

        ContentDTO contentDTO = new ContentDTO();
        contentDTO.setContentId(healthTipCard.getLong("contentId"));
        List<String> followupQues = robotGenerateContentService.genContentFollowupQuestion(contentDTO);
        if (CollectionUtil.isNotEmpty(followupQues)) {
            String redisKey = "guess_trace_ask_" + msgAnswer.get("streamChatId");
            jimRedisService.setEx(redisKey, JsonUtil.toJSONString(followupQues), 6000, TimeUnit.SECONDS);
        }

        for (JSONObject msg : msgs) {
            DongDongMsgChannelDTO dongDongMsgChannelDTO = buildMsg(msg, screenItemInfo, msg.getBoolean("isUser"));
            messageCenterService.sendDongDongMsgExt(dongDongMsgChannelDTO);
        }
    }

    private JSONObject buildHotTipCard(String contentId) {
        if (StringUtil.isBlank(contentId)) {
            return null;
        }
        ContentParam contentParam = new ContentParam();
        contentParam.setContentId(Long.parseLong(contentId));
        ContentDTO contentDTO = contentExportServiceRpc.queryContentById(contentParam);
        //如果查询内容为空，直接返回
        if (Objects.isNull(contentDTO) || !contentDTO.getContentStatus().equals(1) || CollectionUtils.isEmpty(contentDTO.getContentParagraphs())) {
            return null;
        }
        //构建贴士内容放入
        JSONObject card = new JSONObject();
        card.put("title", "健康小贴士");
        card.put("contentTitle", contentDTO.getContentName());
        card.put("month", DateUtil.getMonth() + "月");
        card.put("day", DateUtil.getDay());
        card.put("weekDay", DateUtil.getWeek());
        if (StringUtil.isNotEmpty(contentDTO.getTitlePicUrl())) {
            if (contentDTO.getTitlePicUrl().contains("https")) {
                card.put("contentPic", contentDTO.getTitlePicUrl());
            } else {
                card.put("contentPic", "https://img10.360buyimg.com/imagetools/" + contentDTO.getTitlePicUrl());
            }
        } else {
            card.put("contentPic", "https://jkimg10.360buyimg.com/pop/jfs/t1/3039/38/22449/3351938/6687a5fbF5a3d256f/8a542285d9becdd4.png");
        }
        StringBuilder sb = new StringBuilder();
        for (ContentParagraphDTO contentParagraph : contentDTO.getContentParagraphs()) {
            if ("2".equals(contentParagraph.getParagraphCode())) {
                sb.append(contentParagraph.getParagraphContent());
            }
        }
        card.put("content", sb.toString());
        card.put("contentId", contentDTO.getContentId());
        card.put("nativeId", "00010213");
        //构造猜你追问
        List<String> questions = robotGenerateContentService.genContentFollowupQuestion(contentDTO);
        if (CollectionUtil.isNotEmpty(questions)) {
            card.put("guessTraceAsk", questions);
        }
        //构建算法需要的埋点上报参数
        Map<String, Object> reportInfo = new HashMap<>();
        reportInfo.put("timestamp", System.currentTimeMillis());
        reportInfo.put("senceCode", propertyUtil.getAiRecommendSceneCode());
        reportInfo.put("item_type", "tips");
        reportInfo.put("item_id", contentDTO.getContentId());
        card.put("aiReport", reportInfo);
        return card;
    }

    private void sendUserMessage(String text, ScreenItemInfo screenItemInfo, Long mid) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", text);
        jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject.put("isEvaluation", true);
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("isError", false);
        jsonObject.put("mid", mid);

        final DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildUserTextMessage(jsonObject);
        logger.info("RobotSendMessageToIMVega -> sendUserMessage | dongDongMsgChannelDTO:{}", JSON.toJSONString(dongDongMsgChannelDTO));
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
    }


    private void cacheRealTimeMsg(String content, String streamChatId, ScreenItemInfo itemInfo) {
        Map bodyMap = new HashMap();
        bodyMap.put("text", content);
        bodyMap.put("isfinish", true);
        bodyMap.put("isError", false);
        double score = System.currentTimeMillis();
        String realTimeMsgkey = ChatStreamResponseTool.getRealTimeMsgkey(itemInfo.getPin(), "screen", itemInfo.getScreenRecordId().toString(), streamChatId);
        logger.info("RobotSendMessageToIMVega-->cacheRealTimeMsg msg={}", JsonUtil.toJSONString(bodyMap));
        screenChatManageService.cacheRealTimeMsg(realTimeMsgkey, score, JsonUtil.toJSONString(bodyMap));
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
}

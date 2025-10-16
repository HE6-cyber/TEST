package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.enums.DongDongAppEnum;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenChatManageService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolService;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ScreenRecordSessionParam;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.ChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryMsgParam;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author lijinzhao6
 * @description: 智能营养师送礼神器脚本，快捷按钮点击
 * @date 2024/7/1 14:48
 */
public class FrontFassRobotNutritionistSendGiftVega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Autowired
    private ScreenToolService screenToolService;

    @Autowired
    private RedisLock redisLock;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private MessageCenterService messageCenterService;

    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private JdhChatLlmService jdhChatLlmService;
    @Autowired
    private ScreenChatManageService screenChatManageService;

    private final String JDH_MODEL_GATEWAY_URL = "/biz/rest";
    private static final String SEND_GIFT_TEXT = "Hi，欢迎来到【送礼神器】，营养品选品我最在行，一定送到TA的心趴上。请您先选择送礼对象吧~";
    private static final Map<String, List<String>> guessWantQuestionsMap = new HashMap<>();

    static {
        guessWantQuestionsMap.put("default", Arrays.asList("点此拆盲盒，享优惠大礼！", "天气渐暖，预防感冒小技巧", "初夏胃肠疾病如何预防?", "如何预防花粉过敏？", "运动后如何快速补充电解质？", "如何缓解季节性鼻炎？", "夏季减肥保健品如何选？"));
        guessWantQuestionsMap.put("148", Arrays.asList("运动后如何快速补充电解质？", "秋季呼吸道养护怎么选？", "提升免疫力的保健品有哪些？", "蛋白粉如何挑选？", "哪些保健品利于心血管健康？", "如何补充蛋白质？", "不同类型维生素的作用是？"));
    }


    private ChatMessage chatMessage;

    @Override
    public Object run(Binding binding) {
        JSONObject result = new JSONObject();
        logger.info("FrontFassRobotNutritionistSendGiftVega -> run:{}", JSON.toJSONString(binding));
        Object screenRecordIdObj = binding.getVariable("screenRecordId");
        if (Objects.isNull(screenRecordIdObj)) {
            logger.error("FrontFassRobotNutritionistSendGiftVega screenRecordId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 页面来源  开屏： openScreen   IM: im
        String sourcePage = (String) binding.getVariable("sourcePage");
        logger.info("FrontFassRobotNutritionistSendGiftVega -> run sourcePage:{}", sourcePage);
        Object pinObj = binding.getVariable("pin");
        if (Objects.isNull(pinObj)) {
            logger.error("FrontFassRobotNutritionistSendGiftVega pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String userPin = (String) pinObj;
        Long recordId = (Long) screenRecordIdObj;

        //加锁
        String lockKey = "front_fass_robot_nutritionist_send_gift_" + userPin;
        try {
            final boolean lock = redisLock.tryLock(lockKey, PfinderContext.getInstance().traceId(), 1, TimeUnit.MINUTES);
            if (!lock) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            final String cacheKey = ScreenItemInfo.getScreenItemInfoCacheKey(userPin, recordId.toString());
            final String str = jimRedisService.get(cacheKey);
            if (StringUtil.isBlank(str)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            final ScreenItemInfo screenItemInfo = JSON.parseObject(str, ScreenItemInfo.class);
            screenItemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode());
            ScreenRecordSessionParam recordSessionParam = new ScreenRecordSessionParam();
            recordSessionParam.setScreenRecordId(Long.parseLong(recordId.toString()));
            recordSessionParam.setUserPin(userPin);
            recordSessionParam.setScreenItemId(screenItemInfo.getScreenItemId());
            recordSessionParam.setChatBotPin(screenItemInfo.getChatBotPin());
            recordSessionParam.setRobotSceneFlag(screenItemInfo.getRobotSceneFlag());
            screenToolService.startRecordSession(recordSessionParam);

            //查询用户消息，判断最后一条消息是否是送礼神器卡片
            logger.info("FrontFassRobotNutritionistSendGiftVega -> run | chatMessage:{}", JSON.toJSONString(chatMessage));

            // 如果是开屏，则强制推送新的卡片
            if (Objects.equals(sourcePage, "openScreen")) {
                sendMessages(recordId, screenItemInfo);
            } else {
                final Boolean isSelfCheckCard = checkLastMsgIsGiftCard(screenItemInfo);
                logger.info("FrontFassRobotNutritionistSendGiftVega -> run | isGiftCard:{}", isSelfCheckCard);
                if (!isSelfCheckCard) {
                    sendMessages(recordId, screenItemInfo);
                }
            }

        } catch (Throwable throwable) {
            logger.error("FrontFassRobotNutritionistSendGiftVega -> run | throwable", throwable);
            result.put("isSuccess", Boolean.FALSE);
            return result;
        } finally {
            redisLock.unLock(lockKey, PfinderContext.getInstance().traceId());
        }

        return result;
    }

    private void sendMessages(Long recordId, ScreenItemInfo screenItemInfo) {
        //发送欢迎语
        sendGreetingMsg(recordId, screenItemInfo);
    }

    private Boolean checkLastMsgIsGiftCard(ScreenItemInfo itemInfo) {
        //判断最后一条是不是开启新话题系统消息，如果是，则直接返回false
        QueryMsgParam queryMsgParam = new QueryMsgParam();
        queryMsgParam.setAppId(DongDongAppEnum.JD_NETHP.getPatientApp());
        queryMsgParam.setPin(itemInfo.getPin());
        queryMsgParam.setSid(itemInfo.getSid());
        //30分钟
        long endTime = System.currentTimeMillis();
        long startTime = endTime - 60 * 30 * 1000;
        queryMsgParam.setStartTime(startTime);
        queryMsgParam.setEndTime(endTime);
        List<ChatMessage> chatMessages = dongDongMessageExportRpc.queryMsgDesc(queryMsgParam);
        if (CollectionUtil.isNotEmpty(chatMessages)) {
            //last message
            ChatMessage chatMessage = chatMessages.get(0);

            final String type = chatMessage.getBody().getType();
            if (!Objects.equals(type, ImMsgTypeEnum.TEXT.getCode())) {
                return false;
            }
            final String content = chatMessage.getBody().getContent();
            if (!Objects.equals(content, SEND_GIFT_TEXT)) {
                return false;
            }
            this.setChatMessage(chatMessage);
            return true;
        }
        return false;
    }

    private void sendGreetingMsg(Long recordId, ScreenItemInfo screenItemInfo) {
//        JSONObject jsonObject = new JSONObject();
//        jsonObject.put("msgType", "text");
//        jsonObject.put("text", SEND_GIFT_TEXT);
//        jsonObject.put("screenRecordId", recordId);
//        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
//        jsonObject.put("guessTraceAsk", guessQuestion(screenItemInfo));
//        jsonObject.put("traceSendGiftCard", buildChat());
//        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(jsonObject);
//        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);


        JSONObject msgAnswer = new JSONObject();
        msgAnswer.put("msgType", ImMsgTypeEnum.TEXT.getCode());
        msgAnswer.put("text", SEND_GIFT_TEXT);
        msgAnswer.put("streamChatId", UuidUtils.getUUID());
        msgAnswer.put("screenRecordId", screenItemInfo.getScreenRecordId());
        msgAnswer.put("guessTraceAsk", guessQuestion(screenItemInfo));
        msgAnswer.put("isUser", false);
        msgAnswer.put("isEvaluation", false);
        msgAnswer.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        msgAnswer.put("traceSendGiftCard", buildChat());
        cacheRealTimeMsg(SEND_GIFT_TEXT, msgAnswer.get("streamChatId").toString(), screenItemInfo);
        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(msgAnswer);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);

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


    private JSONObject buildChat() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        jsonObject.put("nativeId", "00010209");
        jsonObject.put("templateData", buildTemplate());
        return jsonObject;
    }


    private List<String> guessQuestion(ScreenItemInfo screenItemInfo) {

        String sceneCode = null;
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
        }
        if (StringUtil.isBlank(sceneCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        List<String> guessWantQuestions = guessWantQuestionsMap.get(screenItemInfo.getScreenItemId().toString());
        if (CollectionUtil.isEmpty(guessWantQuestions)) {
            guessWantQuestions = guessWantQuestionsMap.get("default");
        }
        List<JSONObject> configList = getBrowseHistoryConfig(screenItemInfo.getScreenItemId());
        Map<String, List<JSONObject>> skuCategoryMap = new HashMap<>();
        skuCategoryMap.put(sceneCode, configList);
        Map<String, List<String>> productIdBrowseHistory = screenToolService.getProductIdBrowseHistory(screenItemInfo.getPin(), skuCategoryMap, 10);
        List<String> skuList = new ArrayList<>();
        if (MapUtils.isNotEmpty(productIdBrowseHistory)) {
            skuList = productIdBrowseHistory.get(sceneCode);
        }
        logger.info("FrontFassRobotNutritionistSendGiftVega -> skuList:{}", JSON.toJSONString(skuList));
        List<String> content = new ArrayList<>(jdhChatLlmService.getAiGuessAskResult(screenItemInfo.getPin(), sceneCode, skuList, 500));
        logger.info("FrontFassRobotNutritionistSendGiftVega -> 组装完成后content:{}", JSON.toJSONString(content));

        if (CollectionUtil.isEmpty(content)) {
            content = guessWantQuestions;
        }

        return content.subList(0, 3);
    }

    private List<JSONObject> getBrowseHistoryConfig(Long screenItemId) {
        List<JSONObject> configList = new ArrayList<>();
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_BrowseHistory_config_" + screenItemId, "");
        if (StringUtil.isNotBlank(config)) {
            configList = JsonUtil.parseArray(config, JSONObject.class);
        }
        return configList;
    }


    private JSONObject buildTemplate() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("title", "营养送礼神器");
        jsonObject.put("subTitle", "营养品送礼怎么选？100%解救选择困难症");
        jsonObject.put("text", "请选择送礼对象");
        jsonObject.put("themeType", "sendGift");
        jsonObject.put("names", Arrays.asList("自己", "孕妇", "哺乳期", "孩子", "朋友", "爱侣", "长辈", "客户"));
        jsonObject.put("textTemplate", "给##送营养品");
        jsonObject.put("bizCode", "sendGift");
        jsonObject.put("round", "1");
        return jsonObject;
    }

    public ChatMessage getChatMessage() {
        return chatMessage;
    }

    public void setChatMessage(ChatMessage chatMessage) {
        this.chatMessage = chatMessage;
    }
}

package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.coupon.client.domain.*;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.mycoupon.client.result.DiscountInfo;
import com.jd.mycoupon.client.result.DiscountItem;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotRoleEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.DongDongMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenChatManageService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.RealtimeStreamMsgDto;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.in.diag.export.im.query.dto.QueryChatParam;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDetailInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 机器人4.0对话接口
 * @date 2024/4/22 20:16
 */
public class Robot4ChatVega extends SingletonScript {
    @Autowired
    private ChatStreamResponseTool chatStreamResponseTool;
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Autowired
    private DongDongMessageExportRpc dongDongMessageExportRpc;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;
    @Autowired
    private ScreenChatManageService screenChatManageService;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private ScreenItemInfoCacheService itemInfoCacheService;
    @Autowired
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private GrayscaleService grayscaleService;
    private static final Map<Long, String> screenItem_sku_coupon_map = new HashMap();
    private static final Map<Long, String> screenItem_sku_coupon_triggerText_map = new HashMap();
    /**
     * 监控提报
     */
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    static {
        screenItem_sku_coupon_triggerText_map.put(147L, "点此拆盲盒，享优惠大礼！");
        screenItem_sku_coupon_triggerText_map.put(144L, "点此拆盲盒，享优惠大礼！");
        screenItem_sku_coupon_triggerText_map.put(148L, "点此拆盲盒，享优惠大礼！");
        screenItem_sku_coupon_map.put(147L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1014182378\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoeDF2EN55vMSbYSQIt7AqLWpOdnjo\",\"textMsg\":\"终于等待您来了，送您一张20元大额神券，快来领取吧，一人只能领取一次哦，同时我也可以解答您的用药疑惑，为您推荐您需要的商品~\"}]");
        screenItem_sku_coupon_map.put(144L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1014182378\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoeDF2EN55vMSbYSQIt7AqLWpOdnjo\",\"textMsg\":\"终于等待您来了，送您一张20元大额神券，快来领取吧，一人只能领取一次哦，同时我也可以解答您的用药疑惑，为您推荐您需要的商品~\"}]");
        screenItem_sku_coupon_map.put(148L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1198029009\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoe2wy8SGBddB_jWSLITLyJl8i4zWg\",\"textMsg\":\"终于等待您来了，送您一张20元大额神券，快来领取吧，一人只能领取一次哦，同时我也可以解答您的用药疑惑，为您推荐您需要的商品~\"}]");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("Robot4ChatVega-->inter={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            map.put("chatStatus", "ing");
            Object param = binding.getVariable("param");
            if (Objects.isNull(param)) {
                logger.error("Robot4ChatVega paramObj is null");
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
            logger.info("Robot4ChatVega.run,streamChatFinish={},streamChatShowEnd={}", streamChatFinish, streamChatShowEnd);
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
            //消息体
            CommonChatMessage chatMessage = null;
            if (binding.hasVariable("chatMessage")) {
                Object chatMessage1 = binding.getVariable("chatMessage");
                chatMessage = (CommonChatMessage) chatMessage1;
            }
            logger.info("Robot4ChatVega.run | chatMessage:{}", JSON.toJSONString(chatMessage));
            Map<String, Object> monitorParams = new HashMap<>();
            String businessQuota = "";
            if (chatMessage != null) {
                //记录当前检测记录最后一条用户消息
                String screenRecordLastUserMsgKey = RobotRedisKeyUtil.getScreenRecordLastUserMsgKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin());
                if (StringUtil.isNotEmpty(chatMessage.getBody().getContent()) && "text".equals(chatMessage.getBody().getType())) {
                    logger.info("Robot4ChatVega.run | screenRecordLastUserMsgKey:{}", screenRecordLastUserMsgKey);
                    jimRedisService.setEx(screenRecordLastUserMsgKey, chatMessage.getBody().getContent(), screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
                    String lastChiefComplaintKey = RobotRedisKeyUtil.getScreenRecordLastChiefComplaintKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
                    jimRedisService.setEx(lastChiefComplaintKey, chatMessage.getBody().getContent(), screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
                }
                //判断是否推出满意度调查
                Map<String, Object> objectMap = screenItemInfo.getScreenDetailsExt().get("chatPreAsyncProcessFass");
                if (MapUtils.isNotEmpty(objectMap)) {
                    CommonChatMessage finalChatMessage = chatMessage;
                    streamChatThreadPoolTaskExecutor.submit(() -> {
                        Map<String, Object> checkParam = Maps.newHashMap();
                        checkParam.put("itemInfo", screenItemInfo);
                        checkParam.put("chatMessage", finalChatMessage);
                        fassExecuteService.executeFaasScriptList(checkParam, new ArrayList<>(objectMap.keySet()));
                    });
                }
                boolean isFinish = false;
                //重症重疾校验
                List<Map> msgList = interceptRiskWord(chatMessage, screenItemInfo);
                if (CollectionUtil.isNotEmpty(msgList)) {
                    map.put("resultAddChatList", msgList);
                    isFinish = true;
                }
                if (!isFinish) {
                    //彩蛋逻辑
                    final String text = screenItem_sku_coupon_triggerText_map.get(screenItemInfo.getScreenItemId());
                    if (Objects.equals(chatMessage.getBody().getContent(), text)) {
                        map.put("resultAddChatList", buildCouponMsg(screenItemInfo));
                        isFinish = true;
                    }
                }
                String streamChatId = UuidUtils.getUUID();
                ChatbotBizCodeEnum bizCodeEnum = null;
                if (!isFinish) {
                    //解析消息中的标记，执行配置的脚本
                    if (StringUtil.isNotBlank(chatMessage.getBody().getChatinfo().getCustomJsonData())) {
                        JSONObject customJsonData = JsonUtil.parseObject(chatMessage.getBody().getChatinfo().getCustomJsonData());
                        //获取业务标识
                        if (customJsonData.containsKey("bizCode")) {
                            String msgBizCode = customJsonData.getString("bizCode");
                            if (StringUtil.isNotEmpty(msgBizCode)) {
                                bizCodeEnum = ChatbotBizCodeEnum.fromCode(msgBizCode);
                            }
                        }
                    }
                    if (Objects.nonNull(bizCodeEnum)) {
                        businessQuota = "收到用户消息进入流程" + bizCodeEnum.getName();
                        Map<String, Object> checkParam = Maps.newHashMap();
                        checkParam.put("screenItemInfo", screenItemInfo);
                        checkParam.put("chatMessage", chatMessage);
                        checkParam.put("streamChatId", streamChatId);
                        //临时处理，148下线后删除代码
                        String msgHandlerScript = bizCodeEnum.getMsgHandlerScript();
                        if(screenItemInfo.getScreenItemId().equals(148L)) {
                            if (bizCodeEnum.getCode().equals(ChatbotBizCodeEnum.SEND_GIFT_TOOL.getCode())) {
                                msgHandlerScript = "RobotSendGiftVega";
                            }
                            if (bizCodeEnum.getCode().equals(ChatbotBizCodeEnum.OPEN_BLIND_BOX.getCode())) {
                                msgHandlerScript = "RobotOpenBlindBoxVega";
                            }
                        }
                        if (Objects.nonNull(msgHandlerScript)) {
                            Map msgResult = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList(msgHandlerScript));
                            if (MapUtils.isNotEmpty(msgResult) && msgResult.containsKey("isFinish")) {
                                if (msgResult.containsKey("resultAddChatList")) {
                                    map.put("resultAddChatList", msgResult.get("resultAddChatList"));
                                }
                                isFinish = (Boolean) msgResult.get("isFinish");
                            }
                        }
                    }
                }
                if (bizCodeEnum == null || !Arrays.asList("sendGift", "openBlindBox").contains(bizCodeEnum.getCode())) {
                    String turnNumKey = RobotRedisKeyUtil.getRobotRecordTurnNum(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
                    Long inc = jimRedisService.inc(turnNumKey);
                    logger.info("Robot4ChatVega->run,inc={}", inc);
                }

                if (!isFinish) {
                    Map<String, Object> resultAddChat = businessStreamChat(streamChatId, screenItemInfo, chatMessage);
                    map.put("resultAddChatList", Collections.singletonList(resultAddChat));
                    logger.info("Robot4ChatVega->run,resultAddChatList={}", JsonUtil.toJSONString(resultAddChat));
                    businessQuota = "收到用户消息进入模型回复";
                }

                monitorParams.put("chatMessage", chatMessage);
                monitorParams.put("resultAddChatList", map.get("resultAddChatList"));
            } else if (StringUtil.isNotBlank(streamChatFinish) || StringUtil.isNotBlank(streamChatShowEnd)) {
                monitorParams.put("streamChatFinish", streamChatFinish);
                monitorParams.put("streamChatShowEnd", streamChatShowEnd);
                businessQuota = "流式消息结束执行脚本";
                businessRecommend(screenItemInfo, streamChatFinish, streamChatShowEnd);
            } else {
                //发送猜你想问
                final List<Map> guessYouWantMsg = buildGuessYouWant(screenItemInfo);
                map.put("resultAddChatList", guessYouWantMsg);
            }
            if (MapUtils.isNotEmpty(monitorParams)) {
                monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                        .classMethods("Robot4ChatVega.run")
                        .businessData(monitorParams)
                        .orderId(screenItemInfo.getScreenRecordId().toString())
                        .diagId(screenItemInfo.getScreenItemId().toString())
                        .traceId(PfinderContext.getInstance().traceId())
                        .userPin(screenItemInfo.getPin())
                        .businessQuota(businessQuota).level("1").build());
            }
        } catch (Exception e) {
            logger.error("Robot4ChatVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_Robot4ChatVega_ERROR, String.format("Robot4ChatVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private List<Map> buildCouponMsg(ScreenItemInfo screenItemInfo) {
        List<Map> msgList = new ArrayList<>();

        String coupon = screenItem_sku_coupon_map.get(screenItemInfo.getScreenItemId());
        if (Objects.isNull(coupon)) {
            return msgList;
        }
        List<JSONObject> couponList = JsonUtil.parseArray(coupon, JSONObject.class);
        final JSONObject jsonObject = couponList.get(0);

        //发送彩蛋文案
        Map<String, Object> resultAddChat = new HashMap();
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", jsonObject.getString("textMsg"));
        resultAddChat.put("streamChatId", UuidUtils.getUUID());
        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
        resultAddChat.put("isEvaluation", true);
        msgList.add(resultAddChat);
        Map msg = buildRealTimeMsg(jsonObject.getString("textMsg"));
        double score = System.currentTimeMillis();
        String realTimeMsgkey = ChatStreamResponseTool.getRealTimeMsgkey(screenItemInfo.getPin(), "screen", screenItemInfo.getScreenRecordId().toString(), resultAddChat.get("streamChatId").toString());
        logger.info("Robot4ChatVega-->buildCouponMsg msg={}", JsonUtil.toJSONString(msg));
        screenChatManageService.cacheRealTimeMsg(realTimeMsgkey, score, JsonUtil.toJSONString(msg));

        //发送优惠券卡片
        Object o = buildCouponCardData(jsonObject, screenItemInfo);
        if (Objects.nonNull(o)) {
            Map<String, Object> couponCardMsg = new HashMap();
            couponCardMsg.put("msgType", "template2");
            couponCardMsg.put("nativeId", "00010183");
            couponCardMsg.put("templateData", o);
            couponCardMsg.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));

            msgList.add(couponCardMsg);
        }
        return msgList;
    }

    private void businessRecommend(ScreenItemInfo screenItemInfo, String streamChatFinish, String streamChatShowEnd) {
        //1-推送咚咚消息
        this.recommend(screenItemInfo, streamChatFinish, streamChatShowEnd);
        //afterA-FrontFassScreenGiftRecipienTabVega 送礼弹窗并发解锁
        this.unLockScreenGiftRecipienTab(screenItemInfo);
    }

    private void recommend(ScreenItemInfo screenItemInfo, String streamChatFinish, String streamChatShowEnd) {
        logger.info("Robot4ChatVega.recommend.start,pin={},streamChatFinish={},streamChatShowEnd={}", screenItemInfo.getPin(), streamChatFinish, streamChatShowEnd);
        List<JSONObject> recommend;
        if (StringUtil.isNotBlank(streamChatFinish)) {
            //构建推荐物料
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("streamChatFinish", streamChatFinish);
            checkParam.put("screenItemInfo", screenItemInfo);
            final Map map = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("Robot4BuildRecommendMaterialVega"));
            logger.info("Robot4ChatVega.recommend.start,recommend={}", JSON.toJSONString(map));
            if (MapUtils.isEmpty(map)) {
                return;
            }
            recommend = (List<JSONObject>) map.get("recommend");
            if (CollectionUtil.isEmpty(recommend)) {
                return;
            }
            //判断是否有showEnd标记，有->直接发送；无->暂存
            if (jimRedisService.exsits(RobotRedisKeyUtil.getCurrentMessageIsCallShowEnd(streamChatFinish))) {
                logger.info("Robot4ChatVega -> recommend | chatFinish complete push,streamId:{}", streamChatFinish);
                for (JSONObject jsonObject : recommend) {
                    DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
                    messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
                }
                return;
            }

            //设置该轮消息有卡片消息标识
            jimRedisService.setEx(RobotRedisKeyUtil.getCurrentDialogHasCardMessage(streamChatFinish), "1", 2, TimeUnit.MINUTES);
            //暂存
            jimRedisService.setEx(RobotRedisKeyUtil.getCurrentMessageStreamChatIdMaterialCardInfo(streamChatFinish), JsonUtil.toJSONString(recommend), 1, TimeUnit.DAYS);
        } else if (StringUtil.isNotBlank(streamChatShowEnd)) {
            jimRedisService.setEx(RobotRedisKeyUtil.getCurrentMessageIsCallShowEnd(streamChatShowEnd), "1", 2, TimeUnit.MINUTES);
            final String tempContent = jimRedisService.get(RobotRedisKeyUtil.getCurrentMessageStreamChatIdMaterialCardInfo(streamChatShowEnd));
            logger.info("Robot4ChatVega.recommend | tempContent:{}", tempContent);
            recommend = new ArrayList<>();
            if (StringUtil.isNotEmpty(tempContent)) {
                recommend.addAll(JsonUtil.parseArray(tempContent, JSONObject.class));
            }
            String bizCardCacheKey = String.format("chatbot_sendgift_giftplan_card_redis_key_%s", streamChatShowEnd);
            String bizCardMsgs = jimRedisService.get(bizCardCacheKey);
            if (StringUtil.isNotEmpty(bizCardMsgs)) {
                recommend.addAll(JsonUtil.parseArray(bizCardMsgs, JSONObject.class));
            }
            String attachmentCardCacheKey = String.format("chatbot_attachment_for_card_redis_key_%s", streamChatShowEnd);
            List<String> attachmentCardList = jimRedisService.lRange(attachmentCardCacheKey, 0L, -1L);
            List<JSONObject> attachmentCardListNew = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(attachmentCardList)){
                for (String s : attachmentCardList) {
                    JSONObject jsonObject = JsonUtil.parseObject(s);
                    attachmentCardListNew.add(jsonObject);
                }
            }
            if (CollectionUtil.isNotEmpty(attachmentCardListNew)){
                recommend.addAll(attachmentCardListNew);
            }
            if (CollectionUtil.isEmpty(recommend)) {
                return;
            }
            //发送
            for (JSONObject jsonObject : recommend) {
                DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
                messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);
            }

            jimRedisService.del(RobotRedisKeyUtil.getCurrentMessageStreamChatIdMaterialCardInfo(streamChatShowEnd));
            Map<String, Object> bizData = new HashMap<>();
            bizData.put("streamChatShowEnd", streamChatShowEnd);
            bizData.put("recommend", recommend);
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("Robot4ChatVega.recommend")
                    .businessData(bizData)
                    .orderId(screenItemInfo.getScreenRecordId().toString())
                    .diagId(screenItemInfo.getScreenItemId().toString())
                    .traceId(PfinderContext.getInstance().traceId())
                    .userPin(screenItemInfo.getPin())
                    .businessQuota("流式结束回调推送后续卡片").level("1").build());
        }
    }

    /**
     * 健康送礼中心-选择送礼对象弹窗并发锁
     * FrontFassScreenGiftRecipienTabVega
     */
    private void lockScreenGiftRecipienTab(ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody() == null ? null : chatMessage.getBody().getChatinfo() == null ? null : chatMessage.getBody().getChatinfo().getCustomJsonData();
        if (StringUtil.isEmpty(customJsonData)) {
            return;
        }
        JSONObject customJsonOBJ = JSON.parseObject(customJsonData);
        String customScreenBiz = customJsonOBJ.getString("customScreenBiz");
        if (StringUtil.isEmpty(customScreenBiz)) {
            return;
        }
        //并发锁定控制
        String giftRecipienLockKey = "CUSTOMSCREENBIZ_LOCK_" + customScreenBiz + "_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
        jimRedisService.setEx(giftRecipienLockKey, chatMessage.getBody().getChatinfo().getCustomJsonData(), 30, TimeUnit.MINUTES);
    }

    /**
     * 健康送礼中心-选择送礼对象弹窗并发锁-解锁
     * FrontFassScreenGiftRecipienTabVega
     */
    private void unLockScreenGiftRecipienTab(ScreenItemInfo screenItemInfo) {
        String customScreenBizValue = "giftRecipienTab";//送礼弹窗业务标识
        String giftRecipienLockKey = "CUSTOMSCREENBIZ_LOCK_" + customScreenBizValue + "_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
        jimRedisService.del(giftRecipienLockKey);
    }

    /**
     * 业务逻辑封装流式消息发送
     */
    private Map<String, Object> businessStreamChat(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage) {
        //preA-FrontFassScreenGiftRecipienTabVega 送礼弹窗并发锁
        this.lockScreenGiftRecipienTab(screenItemInfo, chatMessage);
        Map bizRound = new HashMap();
        final ChatModelParam chatModelParam = buildStreamParam(streamChatId, screenItemInfo, chatMessage, bizRound);
        String CHAT_URL = "/router/rest";
        chatStreamResponseTool.sendChatStreamContentMessage(propertyUtil.getJdh_model_gateway_url() + CHAT_URL, chatModelParam, chatMessage);
        return this.buildStreamChat(chatModelParam.getStreamChatId(), screenItemInfo, bizRound);
    }

    private ChatModelParam buildStreamParam(String streamChatId, ScreenItemInfo screenItemInfo, CommonChatMessage chatMessage, Map<String, Object> bizRound) {
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(screenItemInfo.getScreenRecordId());
        param.setUserPin(screenItemInfo.getPin());

        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (screenRecord == null) {
            logger.error("buildStreamParam -> run | screenRecord is null");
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
        String sceneCode = null;
        final String chatbotPin = extIn.getString("chatbotPin");
        if (Objects.isNull(chatbotPin)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        screenItemInfo.setChatBotPin(chatbotPin);
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
        }
        if (StringUtil.isBlank(sceneCode)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        final ChatModelParam chatModelParam = new ChatModelParam();
        chatModelParam.setUserPin(screenItemInfo.getPin());
        chatModelParam.setChatBotPin(screenItemInfo.getChatBotPin());
        chatModelParam.setSessionId(screenItemInfo.getSid());
        chatModelParam.setStreamChatId(streamChatId);
        chatModelParam.setBusinessId(screenItemInfo.getScreenRecordId().toString());
        chatModelParam.setScreenItemId(screenItemInfo.getScreenItemId());
        chatModelParam.setModel("Chatbot");
        chatModelParam.setApp_key(propertyUtil.getJdh_model_gateway_appKey());
        chatModelParam.setMethod("jdh.chatbot.conversational");
        chatModelParam.setScene_code(sceneCode);
        chatModelParam.setChat_code((String) chatCode);
        chatModelParam.setStream(true);
        String templateConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + screenItemInfo.getScreenItemId(), "");
        final ScreenItemInfo templateItemInfo = JSON.parseObject(templateConfig, ScreenItemInfo.class);
        //TODO 上线灰度验证使用，正式后删除
        if (Objects.equals(chatMessage.getBody().getContent(), "ABCDE")) {
            chatModelParam.setBiz_code("ABCDE");
        }

        ChatbotRoleEnum chatbotRoleEnum = ChatbotRoleEnum.getByChatbotPin(screenItemInfo.getChatBotPin());

        //图片ocr类型
        String classId;
        if (chatMessage != null) {
            chatModelParam.setPreMessageId(chatMessage.getMid().toString());
            boolean robotSceneFlagUpdate = false;
            String bizCode = null;
            int round = 1;
            Boolean preMsgIsError = false;
            String imgUrl = chatMessage.getBody().getUrl();

            ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();
            final Boolean markdown = templateItemInfo.getMarkdown();
            if (markdown) {
                parameter.setMarkdown_mode(true);
                parameter.setOutputFormat("1. 尽可能使用 markdown 格式化段落、列表、表格和引号。\n" +
                        " 2.回答时先以正文形式开始，过程中根据需要使用二级和三级标题分隔回答的分点内容，如\"## 标题\"，禁止以任何标题形式作为整个回答的开头。\n" +
                        " 3.对于分点描述中的标题请使用加粗文本。\n" +
                        " 4.对于分点描述中需要强调的关键词请使用加粗文本，关键词必选是疾病词、症状词、产品词。例如：**阿莫西林胶囊**\n" +
                        " 5.列表使用单个换行符，段落使用双换行符。\n" +
                        " 6.使用 markdown 渲染搜索结果中给出的图像。\n" +
                        " 7.永远不要写 URL 或链接。");
            }

            if (chatMessage.getBody().getContent().startsWith("请为我推荐适合")) {
                parameter.setCard_input(chatMessage.getBody().getContent());
            }

            String customJsonData1 = chatMessage.getBody().getChatinfo().getCustomJsonData();
            JSONObject customJsonData = new JSONObject();
            if (StringUtil.isNotBlank(customJsonData1)) {
                customJsonData = JsonUtil.parseObject(customJsonData1);
            }
            logger.info("Robot4ChatVega.buildStreamParam msg customJsonData：{}", customJsonData1);
            boolean isSelfCheck = false;
            //症状自查标识
            final Integer selfCheckFlag = customJsonData.getInteger(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode());
            logger.info("Robot4ChatVega.buildStreamParam selfCheckFlag：{}", selfCheckFlag);
            if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 1)) {
                ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
                procedureId.setLlm_response("144");
                procedureId.setAttachments(Collections.singletonList("145"));
                parameter.setProcedure_id(procedureId);
                parameter.setOperation_method("self_check");
                isSelfCheck = true;
                jimRedisService.del("additional_information_" + screenItemInfo.getPin() + screenItemInfo.getSid());
            }
            final boolean exsits = jimRedisService.exsits("additional_information_" + screenItemInfo.getPin() + screenItemInfo.getSid());
            if (exsits) {
                isSelfCheck = true;
                parameter.setOperation_method("self_check_second_input");
                jimRedisService.del("additional_information_" + screenItemInfo.getPin() + screenItemInfo.getSid());
            }
            if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 2)) {
                parameter.setOperation_method("label");
                isSelfCheck = true;
                parameter.setIntent("symptom_consult");
            }
            if (!isSelfCheck && ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode().equals(screenItemInfo.getRobotSceneFlag())) {
                screenItemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.JDH_CHATBOT.getCode());
                robotSceneFlagUpdate = true;
            }

            //获取业务标识
            if (customJsonData.containsKey("bizCode")) {
                bizCode = customJsonData.getString("bizCode");
                if (customJsonData.containsKey("round")) {
                    round = customJsonData.getInteger("round");
                }
            }
            //获取业务标识
            if (customJsonData.containsKey("robotSceneFlag")) {
                String robotSceneFlag = customJsonData.getString("robotSceneFlag");
                if (StringUtil.isNotEmpty(robotSceneFlag) && !robotSceneFlag.equals(screenItemInfo.getRobotSceneFlag())) {
                    screenItemInfo.setRobotSceneFlag(robotSceneFlag);
                    robotSceneFlagUpdate = true;
                }
            }
            parameter.setSwitch_role(false);
            classId = customJsonData.getString("classId");
            getOCRAllAnalyseUrl(imgUrl, classId, parameter, chatModelParam);
            CommonChatMessage chatMsgByMid = getChatMsgByMid(chatMessage);
            if (chatMsgByMid != null) {
                JSONObject jsonObject1 = JsonUtil.parseObject(chatMsgByMid.getBody().getChatinfo().getCustomJsonData());
                if (jsonObject1.containsKey("skuIdList")) {
                    Object skuIdList = jsonObject1.get("skuIdList");
                    List<String> stringList = JsonUtil.parseArray(JsonUtil.toJSONString(skuIdList), String.class);

                    List<ChatModelParam.Sku> skuList = new ArrayList<>();
                    for (String sku : stringList) {
                        ChatModelParam.Sku skuJson = new ChatModelParam.Sku();
                        skuJson.setSku_id(sku);
                        skuList.add(skuJson);
                    }
                    parameter.setSku_info_list(skuList);
                }
                //当前消息非首图，并且上一条消息异常，中断拍照流程
                if (StringUtil.isEmpty(bizCode) && StringUtil.isNotEmpty(chatMsgByMid.getBody().getChange())) {
                    JSONObject changObj = JsonUtil.parseObject(chatMsgByMid.getBody().getChange());
                    if (Objects.nonNull(changObj) && changObj.containsKey("isError")) {
                        preMsgIsError = changObj.getBoolean("isError");
                    }
                }
                logger.info("Robot4ChatVega.buildStreamParam premsg customJsonData：{}", chatMsgByMid.getBody().getChatinfo().getCustomJsonData());
                if (!preMsgIsError) {
                    if (StringUtil.isEmpty(bizCode) && jsonObject1.containsKey("bizCode")) {
                        bizCode = jsonObject1.getString("bizCode");
                        if (jsonObject1.containsKey("round")) {
                            round = jsonObject1.getInteger("round") + 1;
                        }
                    }
                }
            }
            if (!preMsgIsError && StringUtil.isNotEmpty(bizCode)) {
                ChatbotBizCodeEnum bizCodeEnum = ChatbotBizCodeEnum.fromCode(bizCode);
                if (Objects.nonNull(bizCodeEnum)) {
                    String chatbotLlmConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "chatbot_bizCode_llm_config", "");
                    if (StringUtil.isNotEmpty(chatbotLlmConfig)) {
                        Map llmConfig = JsonUtil.parseObject(chatbotLlmConfig, Map.class);
                        if (llmConfig.containsKey(bizCode)) {
                            JSONArray roundConfigs = (JSONArray) llmConfig.get(bizCode);
                            for (int i = 0; i < roundConfigs.size(); i++) {
                                JSONObject roundConfig = (JSONObject) roundConfigs.get(i);
                                if (roundConfig.getInteger("round").equals(round)) {
                                    List<String> strings = JsonUtil.parseArray(JsonUtil.toJSONString(roundConfig.get("shanheId")), String.class);
                                    ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
                                    procedureId.setLlm_response(strings.get(0));
                                    procedureId.setAttachments(Collections.singletonList(strings.get(1)));
                                    parameter.setProcedure_id(procedureId);
                                    parameter.setOperation_method(bizCodeEnum.getAiOperateMethod());
                                }
                            }
                        }
                    }
                }
                bizRound.put("bizCode", bizCode);
                bizRound.put("round", round);
            }

            ChatModelParam.Message message = getMessage(chatMessage, selfCheckFlag, bizRound);
            chatModelParam.setMessages(Collections.singletonList(message));
            if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 2)) {
                ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
                procedureId.setLlm_response("453");
                //有图146，无图453
                if(JsonUtil.toJSONString(message).contains("image_url")) {
                    procedureId.setLlm_response("146");
                }
                parameter.setProcedure_id(procedureId);
            }
            //带入消息参数
            Map internalParamters = new HashMap();
            internalParamters.putAll(bizRound);
            chatModelParam.setInternalParamters(internalParamters);
            if (preMsgIsError) {
                //错误消息则清空
                bizRound.clear();
            }
            if (customJsonData.containsKey("customScreenBiz") && Objects.equals("giftRecipienTab", customJsonData.getString("customScreenBiz"))) {
                screenItemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.RECOMMEND_GIFT.getCode());
                robotSceneFlagUpdate = true;
            }

            if (MapUtils.isEmpty(bizRound)) {
                //退出拍照提问
                if (ChatbotBizCodeEnum.PICTURE_QUESTION.getCode().equals(screenItemInfo.getRobotSceneFlag())) {
                    screenItemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.JDH_CHATBOT.getCode());
                    robotSceneFlagUpdate = true;
                }
            } else {
                if (!ChatbotBizCodeEnum.PICTURE_QUESTION.getCode().equals(screenItemInfo.getRobotSceneFlag())) {
                    screenItemInfo.setRobotSceneFlag(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode());
                    robotSceneFlagUpdate = true;
                }
            }
            if (ChatbotBizCodeEnum.MOOD_TREE_HOLE.getCode().equals(screenItemInfo.getRobotSceneFlag())) {
                parameter.setOperation_method(ChatbotBizCodeEnum.MOOD_TREE_HOLE.getAiOperateMethod());
                ChatModelParam.ProcedureId procedureId = new ChatModelParam.ProcedureId();
                procedureId.setLlm_response("274");
                parameter.setProcedure_id(procedureId);
            }
            setRouterCode(chatbotRoleEnum,screenRecord,chatModelParam, bizCode);
            String bizCodeFromUrl = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);
            logger.info("Robot4ChatVega.buildStreamParam bizCodeFromUrl：{}", bizCodeFromUrl);
            String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
            //营养师商详、器械商详，补充说明书和QA作为参数
            if (StringUtil.isNotEmpty(bizCodeFromUrl) && ("tcmSkuDetail".equals(bizCodeFromUrl) || ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode().equals(bizCodeFromUrl) || ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode().equals(bizCodeFromUrl))) {
                String lastSkuId = jimRedisService.get(skuRedisKey);
                String skuParamsCacheKey = RobotRedisKeyUtil.getStreamChatSkuParamsCacheKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin(), lastSkuId);
                if (StringUtil.isNotEmpty(lastSkuId)) {
                    String skuParams = jimRedisService.get(skuParamsCacheKey);
                    if (StringUtil.isNotEmpty(skuParams)) {
                        Map skuParamObj = JsonUtil.parseObject(skuParams, Map.class);
                        if (skuParamObj.containsKey("nutrition_instructions")) {
                            String skuInstructions = buildskuInstructions((Map) skuParamObj.get("nutrition_instructions"));
                            if (ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode().equals(bizCodeFromUrl)) {
                                parameter.setNutrition_instructions(skuInstructions);
                            } else {
                                parameter.setProduct_instructions(skuInstructions);
                            }
                        }else{
                            if(ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode().equals(bizCodeFromUrl)){
                                if (skuParamObj.containsKey("sku_raw_knowledge")) {
                                    parameter.setProduct_instructions(JsonUtil.toJSONString(skuParamObj.get("sku_raw_knowledge")));
                                }
                            }
                        }
                        if (skuParamObj.containsKey("similar_QA_knowledges")) {
                            parameter.setSimilar_QA_knowledges(skuParamObj.get("similar_QA_knowledges"));
                        }
                    }
                }
            }

            //药师的商详场景进入时，带入drugId
            if (StringUtil.isNotEmpty(bizCodeFromUrl) && (bizCodeFromUrl.equals(ChatbotUrlBizEnum.PAGE_DRUG_COMPREHENSIVE.getCode())) || bizCodeFromUrl.equals(ChatbotUrlBizEnum.PAGE_DRUG_DRUGDETAIL.getCode())) {
                String lastSkuId = jimRedisService.get(skuRedisKey);
                if (StringUtil.isNotEmpty(lastSkuId)) {
                    DrugDetailInfoDTO bpDrugDetailInfo = bpDrugInfoExportRpc.getBpDrugDetailInfo(Long.parseLong(lastSkuId));
                    if (Objects.nonNull(bpDrugDetailInfo) && MapUtils.isNotEmpty(bpDrugDetailInfo.getDrugInfoMap())) {
                        if (bpDrugDetailInfo.getDrugInfoMap().containsKey("drugId")) {
                            parameter.setDrug_id(Collections.singletonList(bpDrugDetailInfo.getDrugInfoMap().get("drugId")));
                        }
                    }
                }
            }

            chatModelParam.setParameter(parameter);
            if (robotSceneFlagUpdate) {
                itemInfoCacheService.updateScreenItemInfoCache(screenItemInfo, screenItemInfo.getRobotSceneFlag(), "Robot4ChatVega");
            }
        }
        logger.info("Robot4ChatVega -> buildStreamParam | chatModelParam:{}", JSON.toJSONString(chatModelParam));
        return chatModelParam;
    }

    @NotNull
    private ChatModelParam.Message getMessage(CommonChatMessage chatMessage, Integer selfCheckFlag, Map<String, Object> bizRound) {
        ChatModelParam.Message message = new ChatModelParam.Message();
        String type = chatMessage.getBody().getType();

        switch (type) {
            case "text":
                message.setContent(chatMessage.getBody().getContent());
                break;
            case "image":
                String imgUrl = chatMessage.getBody().getUrl();
                if (StringUtil.isNotBlank(imgUrl)) {
                    List<Map> msgList = new ArrayList<>();
                    Map imgMsg = new HashMap();
                    imgMsg.put("type", "image_url");
                    Map urlMap = new HashMap();
                    urlMap.put("url", imgUrl);
                    imgMsg.put("image_url", urlMap);
                    msgList.add(imgMsg);
                    message.setContent(msgList);
                }
                break;
            case "template2":
                if (Objects.nonNull(selfCheckFlag) && Objects.equals(selfCheckFlag, 2)) {
                    final String content = chatMessage.getBody().getContent();
                    final JSONObject jsonObject = JSON.parseObject(content);
                    final String text = jsonObject.getString("text");
                    final String imgUrl1 = jsonObject.getString("imgUrl");
                    if (StringUtil.isBlank(imgUrl1)) {
                        message.setContent(text);
                    } else {
                        List<Map> msgList = new ArrayList<>();
                        Map txtMsg = new HashMap();
                        txtMsg.put("type", "text");
                        txtMsg.put("text", text);

                        Map imgMsg = new HashMap();
                        imgMsg.put("type", "image_url");
                        Map urlMap = new HashMap();
                        urlMap.put("url", imgUrl1);
                        imgMsg.put("image_url", urlMap);
                        msgList.add(txtMsg);
                        msgList.add(imgMsg);
                        message.setContent(msgList);
                    }
                }
                if (MapUtils.isNotEmpty(bizRound) && "sendGift".equals(bizRound.get("bizCode"))) {
                    //送礼神器第二轮
                    if (bizRound.containsKey("round") && "2".equals(bizRound.get("round").toString())) {
                        if (StringUtil.isNotBlank(chatMessage.getBody().getChatinfo().getCustomJsonData())) {
                            JSONObject customJsonData = JsonUtil.parseObject(chatMessage.getBody().getChatinfo().getCustomJsonData());
                            if (customJsonData.containsKey("bizData")) {
                                String bizData = customJsonData.getString("bizData");
                                List<Map> bizDataObj = JsonUtil.parseArray(bizData, Map.class);
                                String gender = "";
                                String demand = "";
                                String role = "";
                                for (Map selected : bizDataObj) {
                                    if (selected.containsKey("title")) {
                                        String values = selected.get("values").toString();
                                        if ("无要求".equals(values)) {
                                            values = "";
                                        }
                                        switch (selected.get("title").toString()) {
                                            case "性别":
                                                gender = values;
                                                break;
                                            case "送礼对象":
                                                role = values;
                                                break;
                                            case "核心需求":
                                                demand = values;
                                                break;
                                        }
                                    }
                                }
                                List<Map> msgList = new ArrayList<>();
                                Map txtMsg = new HashMap();
                                txtMsg.put("type", "text");
                                txtMsg.put("text", "给" + gender + role + "送" + demand + "的营养品");
                                msgList.add(txtMsg);
                                message.setContent(msgList);
                                message.setContent(msgList);
                            }
                        }
                    }
                }
                break;
            default:
                break;
        }
        logger.info("Robot4ChatVega -> getMessage:{}", JSON.toJSONString(message));
        return message;
    }

    private void getOCRAllAnalyseUrl(String url, String class_id, ChatModelParam.Parameter parameter, ChatModelParam chatModelParam) {
        if (StringUtil.isAnyBlank(url, class_id)) {
            return;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scene", "info-extract");
        jsonObject.put("chainName", "extract.pillbox.v1");
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("imgurl", url);
        paramsMap.put("class_id", class_id);
        jsonObject.put("body", paramsMap);
        String jsonString = JsonUtil.toJSONString(jsonObject);
        final Object o = algorithmServiceRpc.inferByJsonString(jsonString);
        parameter.setOcr(o);

        if (Objects.nonNull(o)) {
            // 将字符串转换为JSONObject
            JSONObject obj = JSON.parseObject(JSON.toJSONString(o));

            // 访问exists_medicine数组
            JSONArray existsMedicineArray = obj.getJSONArray("exists_medicine");

            // 检查数组是否非空
            if (existsMedicineArray.size() > 0) {
                // 获取第一个元素
                JSONObject firstElement = existsMedicineArray.getJSONObject(0);

                // 提取drugname字段
                String drugname = firstElement.getString("drugname");
                logger.info("这里提取字段名drugname：{}", drugname);
                ChatModelParam.Message message = new ChatModelParam.Message();
                if (StringUtil.isNoneBlank(drugname)) {
                    message.setContent(drugname);
                } else {
                    message.setContent(url);
                }
                chatModelParam.setMessages(Collections.singletonList(message));
            }
        }
    }

    private Map<String, Object> buildStreamChat(String streamChatId, ScreenItemInfo screenItemInfo, Map bizRound) {
        logger.info("Robot4ChatVega -> buildStreamChat | bizRound:{}", JsonUtil.toJSONString(bizRound));
        Map<String, Object> resultAddChat = new HashMap();
        resultAddChat.put("msgType", "text");
        resultAddChat.put("text", "加速思考中，请稍等哦");
        resultAddChat.put("streamChatId", streamChatId);
        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
        resultAddChat.put("isEvaluation", true);
        if (StringUtil.isNotEmpty(screenItemInfo.getRobotSceneFlag())) {
            resultAddChat.put("robotSceneFlag", screenItemInfo.getRobotSceneFlag());
        }
        if (MapUtils.isNotEmpty(bizRound)) {
            resultAddChat.putAll(bizRound);
            Integer round = (Integer) bizRound.get("round");
            bizRound.put("round", round);
            if (bizRound.get("bizCode").equals(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode()) && round == 1) {
                resultAddChat.put("text", "图片分析时间较长，请稍等待");
            }
            if (bizRound.get("bizCode").equals(ChatbotBizCodeEnum.SEND_GIFT_TOOL.getCode()) && round == 2) {
                resultAddChat.put("text", "送礼方案生成中");
                resultAddChat.put("hideMessageTool", true);
            }
        }
        return resultAddChat;
    }

    private Object buildCouponCardData(JSONObject coupon, ScreenItemInfo screenItemInfo) {
        String batchId = null;
        String putKey = null;
        String couponTitle = null;
        if (Objects.nonNull(coupon)) {
            batchId = coupon.getString("batch_id");
            putKey = coupon.getString("putKey");
            couponTitle = coupon.getString("title");
        }

        //发券
        BatchGetCouponResult batchGetCouponResult = null;
        if (StringUtil.isNotBlank(putKey)) {
            batchGetCouponResult = sendCoupon(screenItemInfo, Arrays.asList(putKey));
        }
        //发失败，快速结束，不推消息。发成功，推红包卡片
        if (batchGetCouponResult == null || batchGetCouponResult.getBaseResult() == null || 100 != batchGetCouponResult.getBaseResult().getResultCode()) {
            return null;
        }
        CouponInfo couponInfo = null;
        Map<String, GetCouponResult> getCouponResults = batchGetCouponResult.getGetCouponResults();
        if (MapUtils.isNotEmpty(getCouponResults)) {
            Collection<GetCouponResult> values = getCouponResults.values();
            if (CollectionUtil.isNotEmpty(values)) {
                for (GetCouponResult value : values) {
                    BaseResult baseResult = value.getBaseResult();
                    if (baseResult != null && 999 == baseResult.getResultCode()) {
                        List<CouponInfo> couponInfoList = value.getCouponInfoList();
                        if (CollectionUtil.isNotEmpty(couponInfoList)) {
                            couponInfo = couponInfoList.stream().findFirst().orElse(null);
                        }
                    }
                }
            }
        }
        if (couponInfo == null) {
            return null;
        }
        String couponId = couponInfo.getCouponId();
        List<CouponGeneral> couponGenerals = null;
        if (StringUtil.isNotBlank(couponId)) {
            // 查询主站券信息里的状态
            CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
            couponGeneralParam.setCouponIdList(Arrays.asList(couponId));
            UserInfo userInfo = new UserInfo();
            userInfo.setPin(screenItemInfo.getPin());
            couponGeneralParam.setUserInfo(userInfo);
            couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
        }
        CouponGeneral couponGeneral = null;
        if (CollectionUtil.isNotEmpty(couponGenerals)) {
            couponGeneral = couponGenerals.stream().findFirst().orElse(null);
        }
        if (couponGeneral == null) {
            return null;
        }
        Map templateData = new HashMap();
        templateData.put("batchId", batchId);
        templateData.put("limitStr", couponGeneral.getLimitStr());
        int couponStyle = couponGeneral.getCouponStyle();
        String discountDesc = null;
        if (0 == couponStyle) {
            discountDesc = "满" + couponGeneral.getQuota().stripTrailingZeros().toPlainString() + "元可用";
            if (couponGeneral.getDiscount() != null) {
                templateData.put("discount", couponGeneral.getDiscount().stripTrailingZeros().toPlainString());
            }
        } else {
            Map<String, String> batchExtMap = couponGeneral.getExtInfo();
            discountDesc = getcoupondDiscountDesc(couponStyle, batchExtMap, couponGeneral.getDiscountInfo());
        }
        templateData.put("discountDesc", discountDesc);
        templateData.put("couponTitle", couponTitle);
        //优惠券聚合页面 https://so.m.jd.com/list/couponSearch.action?couponbatch=1004929258
        templateData.put("linkUrl", "https://so.m.jd.com/list/couponSearch.action?couponbatch=" + batchId);
        String appLinkUrl = "openApp.jdHealth://virtual?params={\"category\":\"jump\",\"des\":\"promotionList\",\"batchID\":%s}";
        appLinkUrl = String.format(appLinkUrl, batchId);
        templateData.put("appLinkUrl", appLinkUrl);
        return templateData;
    }

    private String getcoupondDiscountDesc(int couponStyle, Map<String, String> batchExtMap, DiscountInfo discountInfo) {
        String discountDesc = null;
        if (3 == couponStyle) {
            String s = batchExtMap.get("19");
            JSONObject jsonObject = JsonUtil.parseObject(s);
            if (Objects.nonNull(jsonObject)) {
                discountInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject), DiscountInfo.class);
            }
            if (discountInfo != null) {
                DiscountItem discountItem = discountInfo.getInfo().stream().findFirst().orElse(null);
                if (discountItem != null) {
                    discountDesc = "满" + discountItem.getQuota().stripTrailingZeros().toPlainString() + "享" + discountItem.getDiscount().multiply(new BigDecimal(10)).stripTrailingZeros().toPlainString() + "折";
                }
            }
        }
        if (28 == couponStyle) {
            String s = batchExtMap.get("54");
            JSONObject jsonObject = JsonUtil.parseObject(s);
            if (Objects.nonNull(jsonObject)) {
                discountInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject), DiscountInfo.class);
            }
            if (discountInfo != null) {
                DiscountItem discountItem = discountInfo.getInfo().stream().findFirst().orElse(null);
                if (discountItem != null) {
                    discountDesc = "每满" + discountItem.getQuota().stripTrailingZeros().toPlainString() + "减" + discountItem.getDiscount().stripTrailingZeros().toPlainString();
                }
            }
        }
        return discountDesc;
    }

    private BatchGetCouponResult sendCoupon(ScreenItemInfo screenItemInfo, List<String> putKey) {
        //发券
        BatchGetCouponResult batchGetCouponResult = null;
        try {
            String couponMap = screenItem_sku_coupon_map.get(screenItemInfo.getScreenItemId());
            if (CollectionUtil.isEmpty(putKey) && StringUtil.isNotBlank(couponMap)) {
                List<JSONObject> list = JsonUtil.parseArray(couponMap, JSONObject.class);
                putKey = list.stream().filter(a -> a.containsKey("putKey")).map(a -> a.getString("putKey")).collect(Collectors.toList());
            }
            String lockKey = "chatBot_sendCoupon_lock_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId() + "_" + JsonUtil.toJSONString(putKey);
            if (!jimRedisService.exsits(lockKey)) {
                BatchFindRuleResult couponRuleBatch = couponGeneralServiceRpc.findCouponRuleBatch(putKey);
                batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon(screenItemInfo.getPin(), couponRuleBatch);
                jimRedisService.setEx(lockKey, "1", 1, TimeUnit.DAYS);
            }
        } catch (Exception e) {
        }
        return batchGetCouponResult;
    }

    private CommonChatMessage getChatMsgByMid(CommonChatMessage chatMessage) {
        String customJsonData = chatMessage.getBody().getChatinfo().getCustomJsonData();
        Long questionMid = JsonUtil.parseObject(customJsonData).getLong("mid");
        String sid = chatMessage.getGid() != null ? chatMessage.getGid() : chatMessage.getBody().getChatinfo().getSid();
        QueryChatParam param = new QueryChatParam();
        param.setAppId(chatMessage.getFrom().getApp());
        param.setSid(sid);
        param.setMid(questionMid);
        param.setPin(chatMessage.getFrom().getPin());
        CommonChatMessage commonChatMessage = dongDongMessageExportRpc.queryMsgBymid(param);
        return commonChatMessage;
    }

    private List<Map> buildGuessYouWant(ScreenItemInfo screenItemInfo) {
        List<Map> msgList = new ArrayList<>();
        String redisKey = "robot4_guess_want_redis_key_prefix_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenItemId();
        List<String> questions = jimRedisService.lRange(redisKey, 0l, 4l);
        if (CollectionUtil.isNotEmpty(questions)) {
            Map<String, Object> resultAddChat = new HashMap<>();
            Map templateData = new HashMap();
            Map header = new HashMap();
            header.put("title", "首轮猜你想问");
            templateData.put("header", header);

            List healthList = new ArrayList();
            Collections.reverse(questions);
            for (String que : questions) {
                Map map = new HashMap();
                map.put("text", que);
                healthList.add(map);
            }
            Map content = new HashMap();
            content.put("healthList", healthList);
            templateData.put("content", content);
            resultAddChat.put("msgType", "template2");
            resultAddChat.put("nativeId", "00010161");
            resultAddChat.put("hide", true);
            resultAddChat.put("templateData", templateData);
            jimRedisService.del(redisKey);
            msgList.add(resultAddChat);
        }
        return msgList;
    }

    private Map buildRealTimeMsg(String content) {
        Map bodyMap = new HashMap();
        bodyMap.put("text", content);
        bodyMap.put("isfinish", true);
        boolean equals = "网络异常，请稍后重试...".equals(content);
        bodyMap.put("isError", equals);
        return bodyMap;
    }

    private List<Map> interceptRiskWord(CommonChatMessage chatMessage, ScreenItemInfo screenItemInfo) {
        ChatbotRoleEnum chatbotRoleEnum = ChatbotRoleEnum.getByChatbotPin(screenItemInfo.getChatBotPin());
        if (ChatbotRoleEnum.NUTRITIONIST_ROBOT == chatbotRoleEnum) {
            String seriousIllnessWords = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robot_serious_illness_words", "[]");
            List<String> illnessWords = JsonUtil.parseArray(seriousIllnessWords, String.class);
            if (CollectionUtil.isNotEmpty(illnessWords)) {
                if (StringUtil.isNotEmpty(chatMessage.getBody().getContent())) {
                    if (illnessWords.stream().anyMatch(w -> chatMessage.getBody().getContent().contains(w))) {
                        List<Map> msgList = new ArrayList<>();
                        Map<String, Object> resultAddChat = new HashMap();
                        resultAddChat.put("msgType", "text");
                        resultAddChat.put("text", "了解您的需求，为您推荐优选营养师服务，您可以点击咨询。");
                        resultAddChat.put("screenRecordId", screenItemInfo.getScreenRecordId());
                        resultAddChat.put("hideMessageTool", true);
                        msgList.add(resultAddChat);

                        String streamChatId = UuidUtils.getUUID();
                        RealtimeStreamMsgDto msg = new RealtimeStreamMsgDto();
                        msg.setText("了解您的需求，为您推荐优选营养师服务，您可以点击咨询。");
                        msg.setIsfinish(true);
                        msg.setIsError(false);
                        String realTimeMsgkey = ChatStreamResponseTool.getRealTimeMsgkey(screenItemInfo.getPin(), "screen", screenItemInfo.getScreenRecordId().toString(), streamChatId);
                        logger.info("Robot4ChatVega-->interceptRiskWord msg={}", JsonUtil.toJSONString(msg));
                        screenChatManageService.cacheRealTimeMsg(realTimeMsgkey, System.currentTimeMillis(), msg);
                        Map<String, Object> checkParam = Maps.newHashMap();
                        checkParam.put("screenItemInfo", screenItemInfo);
                        Map<String, Object> cardParams = new HashMap<>();
                        cardParams.put("streamChatId", streamChatId);
                        checkParam.put("cardParams", cardParams);
                        cardParams.put("chief_complaint", chatMessage.getBody().getContent());
                        checkParam.put("cardType", "1");
                        Map cardInfo = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
                        if (MapUtils.isNotEmpty(cardInfo)) {
                            msgList.add(cardInfo);
                        }
                        return msgList;
                    }
                }
            }
        }
        return null;
    }

    private String buildskuInstructions(Map skuProperty) {
        if (MapUtils.isEmpty(skuProperty)) {
            return null;
        }
        List<String> sortedProNames = Arrays.asList("产品名", "品牌名", "适宜人群", "不适宜人群", "产品功能", "功效", "营养成分", "产品卖点", "用法用量", "注意事项",
                "致敏提示", "主要原料", "辅料", "主要组成与结构", "包装规格", "规格/型号", "产地", "贮藏方法", "保质期", "批准文号");
        StringBuilder skuInfo = new StringBuilder();
        for (String proName : sortedProNames) {
            if (skuProperty.containsKey(proName)) {
                skuInfo.append(proName);
                skuInfo.append("：");
                skuInfo.append(skuProperty.get(proName));
                skuInfo.append("；");
            }
        }
        if (skuInfo.length() > 0) {
            skuInfo.deleteCharAt(skuInfo.length() - 1);
        }
        return skuInfo.toString();
    }

    private void setRouterCode(ChatbotRoleEnum chatbotRoleEnum,ScreenRecordDTO screenRecord, ChatModelParam chatModelParam,String bizCode){
        String bizCodeFromUrl = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);
        if (chatbotRoleEnum == ChatbotRoleEnum.NUTRITIONIST_ROBOT) {
            if (StringUtil.isNotEmpty(bizCodeFromUrl)) {
                if (bizCodeFromUrl.equals(ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode())) {
                    chatModelParam.setRouter_code("chatbot.nutritionist.sxy");
                    String drugskuId = ScreenRecordUtil.getStringValueFromExtInfo(screenRecord.getExtInfo(), "drugskuId");
                    String routerCode = getRouterCodeConfig(drugskuId,chatModelParam.getUserPin());
                    if(StringUtil.isNotEmpty(routerCode)){
                        chatModelParam.setRouter_code(routerCode);
                    }
                }
            } else {
                chatModelParam.setRouter_code("chatbot.nutritionist.general");
            }
            if (ChatbotBizCodeEnum.SEND_GIFT_TOOL.getCode().equals(bizCode)) {
                chatModelParam.setBiz_code("山河-352");
            }
        }
        if (chatbotRoleEnum == ChatbotRoleEnum.HEALTH_ROBOT) {
            if (StringUtil.isNotEmpty(bizCodeFromUrl)) {
                if (bizCodeFromUrl.equals(ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode())) {
                    chatModelParam.setRouter_code("chatbot.aidoctorassistant.qixiesxy");
                }
            }
        }

        if (chatbotRoleEnum != null && chatbotRoleEnum.getCode().equals("tcm")) {
            chatModelParam.setRouter_code("chatbot.tcm.general");
            if (StringUtil.isNotEmpty(bizCodeFromUrl)) {
                if (bizCodeFromUrl.equals("tcmSkuDetail")) {
                    chatModelParam.setRouter_code("chatbot.tcm.sxy.2");
                    String drugskuId = ScreenRecordUtil.getStringValueFromExtInfo(screenRecord.getExtInfo(), "drugskuId");
                    String routerCode = getRouterCodeConfig(drugskuId,chatModelParam.getUserPin());
                    if(StringUtil.isNotEmpty(routerCode)){
                        chatModelParam.setRouter_code(routerCode);
                    }
                }
            }
        }
    }

    private PageTouchstoneResult getAbTestResult(String userPin, String abTestId) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName(abTestId);
        pageABTestDTO.setPin(userPin);
        pageABTestDTO.setBoolDefaultValue(false);
        logger.info("Robot4ChatVega getAbTestResult, abtest param:{}", JsonUtil.toJSONString(pageABTestDTO));
        PageTouchstoneResult abFlag = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("Robot4ChatVega getAbTestResult result:{}", JsonUtil.toJSONString(abFlag));
        return abFlag;
    }

    private String getRouterCodeConfig(String drugskuId,String userPin){
        //根据skuId查询routerCode配置，支持3级和2级类目id配置
        if(StringUtil.isNotEmpty(drugskuId)) {
            List<String> skuList = new ArrayList<>();
            skuList.add(drugskuId);
            Map<String, ProductInfo> skuMap = browseHistoryApiRpc.getProductInfoBySkuId(skuList);
            if(!skuMap.isEmpty() && skuMap.containsKey(drugskuId)){
                ProductInfo skuInfo = skuMap.get(drugskuId);
                JSONObject skuCateAiRouterObj = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "robot_skuCate_routerCode_ab_mapping", JSONObject.class, null);
                boolean resetRouter = true;
                //判断试金石，如果为True，则返回试金石中配置的routerCode
                if(skuCateAiRouterObj.containsKey("ab_cid2")){
                    JSONObject abCid2Obj = JsonUtil.parseObject(skuCateAiRouterObj.getString("ab_cid2"),JSONObject.class);
                    if(Objects.nonNull(abCid2Obj) && abCid2Obj.containsKey(skuInfo.getCid2().toString())){
                        PageTouchstoneResult abTestResult = getAbTestResult(userPin, "JDHNethpPatient_71966");
                        if(abTestResult.getRunning() && abTestResult.getGrayscaleResultBool()) {
                            return abCid2Obj.getString(skuInfo.getCid2().toString());
                        }
                    }
                }
                //如果没有配置cid2验证abtest或者abtest是新桶，都按配置修改routerCode
                if(resetRouter) {
                    if (Objects.nonNull(skuCateAiRouterObj) && !skuCateAiRouterObj.isEmpty()) {
                        String routerCode = skuCateAiRouterObj.getString("cid3_" + skuInfo.getCatid());
                        if (StringUtil.isEmpty(routerCode)) {
                            routerCode = skuCateAiRouterObj.getString("cid2_" + skuInfo.getCid2());
                        }
                        return routerCode;
                    }
                }
            }
        }
        return null;
    }
}

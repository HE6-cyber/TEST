package com.jd.newnethp.diag.front.center.script.screen

import com.alibaba.fastjson.JSON
import com.alibaba.fastjson.JSONArray
import com.alibaba.fastjson.JSONObject
import com.google.common.collect.Maps
import com.jd.cmp.soa.ugc.dto.ContentAuthorDTO
import com.jd.cmp.soa.ugc.dto.ContentDTO
import com.jd.cmp.soa.ugc.dto.ContentLabelDTO
import com.jd.cmp.soa.ugc.param.ContentParam
import com.jd.coupon.client.domain.*
import com.jd.coupon.soa.business.client.result.component.CanUseCoupon
import com.jd.coupon.soa.business.client.result.component.ComponentCanUseCouponResult
import com.jd.coupon.soa.business.client.result.component.ComponentMatchCouponResult
import com.jd.coupon.soa.business.client.result.component.SkuCanUseCoupon
import com.jd.gms.GoodsTypeDiscerner
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.exception.BusinessErrorCode
import com.jd.medicine.base.common.exception.BusinessException
import com.jd.medicine.base.common.spring.service.JimRedisService
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.DateUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.mycoupon.client.param.CouponGeneralParam
import com.jd.mycoupon.client.param.UserInfo
import com.jd.mycoupon.client.result.CouponGeneral
import com.jd.mycoupon.client.result.DiscountInfo
import com.jd.mycoupon.client.result.DiscountItem
import com.jd.nethp.algorithm.engineering.search.export.domain.SearchResultDto
import com.jd.nethp.algorithm.engineering.search.export.dto.ContentAggregation
import com.jd.newnethp.diag.common.exchange.service.coupon.CouponService
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotRoleEnum
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc
import com.jd.newnethp.diag.front.center.service.rpc.content.ContentExportServiceRpc
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse
import com.jd.newnethp.diag.front.center.service.screenTool.RobotOrderStatusService
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.CallerInfo
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.collections.MapUtils
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

import javax.annotation.Resource
import java.util.concurrent.Callable
import java.util.concurrent.ExecutorService
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import java.util.function.Function
import java.util.stream.Collectors

/**
 * @description: TODO
 * @author lijinzhao6
 * @date 2024/10/17 21:09
 */
class Robot4BuildRecommendMaterialVega extends SingletonScript {
    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Autowired
    private CommentExportRpc commentExportRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private ContentExportServiceRpc contentExportServiceRpc;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private ScreenItemInfoCacheService itemInfoCacheService;
    @Resource
    private RobotOrderStatusService robotOrderStatusService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private CouponService couponService;
    @Autowired
    private DuccUtil duccUtil;
    private static final Map<Long, String> screenItem_sku_coupon_map = new HashMap();
    private static Map<String, List<Long>> intentItemIds = new HashMap();
    private static Map<String, List<Long>> intentDisableItemIds = new HashMap();

    private static final List<String> healthRobotServiceLinkIntents = Arrays.asList("合理用药-特殊人群", "合理用药-用药禁忌", "合理用药-药物相互作用", "合理用药-注意事项",
            "合理用药-长期用药安全性", "合理用药-不良反应", "合理用药-反弹性", "合理用药-多药咨询", "合理用药-有效性-效果不佳");
    static {
        screenItem_sku_coupon_map.put(147L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1014182378\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoeDF2EN55vMSbYSQIt7AqLWpOdnjo\",\"textMsg\":\"终于等待您来了，送您一张20元大额神券，快来领取吧，一人只能领取一次哦，同时我也可以解答您的用药疑惑，为您推荐您需要的商品~\"}]");
        intentItemIds.put("additional_information", Arrays.asList(144L, 159L, 160L));
        intentDisableItemIds.put("card_doctor", Arrays.asList(163L));
        intentDisableItemIds.put("skuCard", Arrays.asList(148L, 163L, 167L));
    }

    private static final Map<Long,List<String>>  pharmacistAttachments =new  HashMap<>();

    private static final Map<String,List<String>>  pharmacistAttachmentsAndSubcommand =new  HashMap<>();

    private static final Map<String,List<String>>  pharmacistAttachmentsAndSubcommandBlackList =new  HashMap<>();

    private static final List<Long> newGuessDataItemIds = Arrays.asList(147L);

    private static final List<String> combinationMedicationGuess = Arrays.asList("%s和什么药一起吃效果更好？","%s可以和哪些药物搭配使用，能够起到协同作用？","%s和哪些药物的联合使用可以增强疗效？");

    static {
         List<String>  attachments =Arrays.asList("shopAssistant");
         pharmacistAttachments.put(147L,attachments);
         List<String>  attachmentAndSubcommand =Arrays.asList("合理用药-用法用量","合理用药-适应症","合理用药-适用人群","合理用药-注意事项",
                 "合理用药-储存方法","合理用药-其他药品信息","合理用药-多药咨询","合理用药-有效性");
         pharmacistAttachmentsAndSubcommand.put("productInfoConsult",attachmentAndSubcommand);

         List<String>  attachmentAndSubcommandBlack =Arrays.asList("合理用药-多药咨询-联合用药");
         pharmacistAttachmentsAndSubcommandBlackList.put("productInfoConsultBlack",attachmentAndSubcommandBlack)
    }


    @Override
    public Object run(Binding binding) {
        Map map = new HashMap();
        CallerInfo callerInfo = UmpUtil.getInstance().start("Robot4BuildRecommendMaterialVega.run");
        try {
            logger.info("Robot4BuildRecommendMaterialVega -> run:{}", JsonUtil.toJSONString(binding));
            if (!binding.hasVariable("streamChatFinish")) {
                logger.error("Robot4BuildRecommendMaterialVega streamChatFinish is null");
                throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
            }
            String streamChatFinish = (String) binding.getVariable("streamChatFinish");

            if (!binding.hasVariable("screenItemInfo")) {
                logger.error("Robot4BuildRecommendMaterialVega screenItemInfo is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");

            final List<JSONObject> list = buildRecommendForChat(streamChatFinish, screenItemInfo);
            JSONObject send = this.couponSend(screenItemInfo)
            if (send != null) {
                list.add(send);
            }
            map.put("recommend", list);
        }catch (Exception ex){
            logger.error("Robot4BuildRecommendMaterialVega -> run ex",ex);
            UmpUtil.getInstance().error(callerInfo);
        }finally {
            UmpUtil.getInstance().end(callerInfo);
        }
        return map;

    }

    private JSONObject couponSend(ScreenItemInfo screenItemInfo) {
        try {

            logger.info("Robot4BuildRecommendMaterialVega->couponSend,screenItemInfo={}", JsonUtil.toJSONString(screenItemInfo));
            if (!Objects.equals(screenItemInfo.getScreenItemId(), 148L)) {
                logger.info("Robot4BuildRecommendMaterialVega->couponSend,非营养师");
                return;
            }
            String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(screenItemInfo.getPin(), "robotSessionCoupon", null, true);
            Boolean grayscaleResultBool = pageTouchstoneResult.getGrayscaleResultBool();
            if (!grayscaleResultBool) {
                logger.info("Robot4BuildRecommendMaterialVega->couponSend,该用户不在灰度中，不发送拆盲盒卡片");
                return;
            }

            String turnNumKey = RobotRedisKeyUtil.getRobotRecordTurnNum(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
            String inc = jimRedisService.get(turnNumKey);
            logger.info("Robot4BuildRecommendMaterialVega->couponSend,pin={},inc={}", screenItemInfo.getPin(), inc);
            if (!Objects.equals(inc, "3")) {
                return null;
            }

            JSONObject couponPutKeyConfig = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "coupon_put_key_config", JSONObject.class, new JSONObject());
            //营养师优惠卷相关配置
            String putKeyType = "1";
            JSONObject config = couponPutKeyConfig.getJSONObject(putKeyType);
            if (config == null) {
                logger.info("Robot4BuildRecommendMaterialVega->couponSend,未获取到配置");
                return null;
            }
            String putKey = config.getString("putKey");
            String batchId = config.getString("batchId");
            if (StringUtil.isBlank(putKey) || StringUtil.isBlank(batchId)) {
                logger.info("Robot4BuildRecommendMaterialVega->couponSend,未获取到配置");
                return null;
            }


            BatchFindRuleResult couponRuleBatch = couponGeneralServiceRpc.findCouponRuleBatch(Arrays.asList(putKey));
            if (couponRuleBatch == null) {
                logger.info("Robot4BuildRecommendMaterialVega->couponSend,未获取到优惠卷");
                return;
            }
            FindCouponRuleResult findCouponRuleResult = couponRuleBatch.getFindResultMap().get(putKey);
            if (findCouponRuleResult == null || findCouponRuleResult.getCouponRule() == null) {
                logger.info("Robot4BuildRecommendMaterialVega->couponSend,未获取到优惠卷");
                return;
            }
            CouponRule couponRule = findCouponRuleResult.getCouponRule();
            if (CollectionUtil.isEmpty(couponRule.getRuleExts())) {
                logger.info("Robot4BuildRecommendMaterialVega->couponSend,未获取到优惠卷");
                return;
            }
            //判断当前优惠价活动是否有效
            boolean effectiveDate = TimeUtil.isEffectiveDate(new Date(), couponRule.getBeginTime(), couponRule.getEndTime());
            if (!effectiveDate) {
                logger.info("Robot4BuildRecommendMaterialVega->couponSend,优惠卷已过期");
                return;
            }

            if (Arrays.asList("skuDetail","tcmSkuDetail").contains(bizCode)) {
                String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
                if (skuId == null) {
                    logger.info("Robot4BuildRecommendMaterialVega->couponSend,未获取到skuId");
                    return;
                }
                ComponentMatchCouponResult componentMatchCouponResult = couponService.queryMatchCouponInfo(Long.valueOf(skuId), batchId, screenItemInfo.getPin());
                if (componentMatchCouponResult == null) {
                    logger.info("Robot4BuildRecommendMaterialVega->couponSend,该sku不能使用此优惠卷");
                    return;
                }
            }


            String roleId = couponRule.getRuleExts().get(0).getRoleId();

            JSONObject testCouponIdJson = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "test_coupon_id", JSONObject.class, new JSONObject());
            String testCouponId = testCouponIdJson.getString(screenItemInfo.getPin());
            String couponId = testCouponId;
            CouponInfo couponInfo = null;
            if (StringUtil.isBlank(testCouponId)) {
                Boolean validateGetCoupon = couponGeneralServiceRpc.validateGetCoupon(couponRule.getEncryptedKey(), Long.valueOf(roleId), couponRule.getActiveType(), screenItemInfo.getPin());
                if (!validateGetCoupon) {
                    logger.info("Robot4BuildRecommendMaterialVega->couponSend,已领取过优惠卷");
                    return;
                }

                BatchGetCouponResult batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon(screenItemInfo.getPin(), couponRuleBatch);
                //发失败，快速结束，不推消息。发成功，推红包卡片
                if (batchGetCouponResult == null || batchGetCouponResult.getBaseResult() == null || 100 != batchGetCouponResult.getBaseResult().getResultCode()) {
                    logger.info("Robot4BuildRecommendMaterialVega->couponSend,发送优惠卷异常");
                    return;
                }
                couponInfo = null;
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
                    return;
                }
                couponId = couponInfo.getCouponId();
            }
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
                return;
            }

            JSONObject cardMsg = new JSONObject();
            cardMsg.put("couponTitle", couponGeneral.getCouponTitle());
            cardMsg.put("backGroundImage", "https://img13.360buyimg.com/imagetools/jfs/t1/304272/10/19628/222351/687dc14bF8071961c/0d8a0b35ba07c192.png");
            cardMsg.put("endTime", "有效期至" + DateUtil.formatDate(couponGeneral.getEndTime(), "yyyy-MM-dd"));
            cardMsg.put("limitStr", couponGeneral.getLimitStr());
            cardMsg.put("couponId", couponGeneral.getCouponId());
            //1、满减couponStyle=0，取quota(门槛)和discount(优惠金额)——例，满100元减30元
            //2、折扣couponStyle=3，取批次扩展字段，ext_type=19，discountInfo——例，满100享7折，最高减50元
            //3、每满减couponStyle=28，取批次扩展字段，ext_type=54，everyMoneyOff——例，每满100元减20元，最高减60元
            int couponStyle = couponGeneral.getCouponStyle();
            String discountDesc = null;
            if (0 == couponStyle) {
                discountDesc = "满" + couponGeneral.getQuota().stripTrailingZeros().toPlainString() + "元可用";
                if (couponGeneral.getDiscount() != null) {
                    cardMsg.put("discount", couponGeneral.getDiscount().stripTrailingZeros().toPlainString());
                }
                cardMsg.put("couponStyle", couponStyle);
            }
            if (3 == couponStyle) {
                Map<String, String> batchExtMap = couponGeneral.getExtInfo();
                DiscountInfo discountInfo = couponGeneral.getDiscountInfo();
                String s = batchExtMap.get("19");
                JSONObject jsonObject = JsonUtil.parseObject(s);
                if (Objects.nonNull(jsonObject)) {
                    discountInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject), DiscountInfo.class);
                }
                if (discountInfo != null) {
                    DiscountItem discountItem = discountInfo.getInfo().stream().findFirst().orElse(null);
                    if (discountItem != null) {
                        discountDesc = "满" + discountItem.getQuota().stripTrailingZeros().toPlainString() + "元可用";
                        cardMsg.put("discount", discountItem.getDiscount().multiply(new BigDecimal(10)).stripTrailingZeros().toPlainString());
                    }
                }
                cardMsg.put("couponStyle", couponStyle);
            }
            cardMsg.put("discountDesc", discountDesc);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("msgType", "template2");
            jsonObject.put("nativeId", "00010249");
            jsonObject.put("templateData", cardMsg);
            jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
            return jsonObject;
        } catch (Throwable e) {
            logger.error("Robot4BuildRecommendMaterialVega->couponSend,error", e);
            Profiler.businessAlarm("UMPCUSTOM_ROBOT4BUILDRECOMMENDMATERIALVEGA_COUPONSEND_ERROR", String.format("Robot4BuildRecommendMaterialVega couponSend error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }


    private List<JSONObject> buildRecommendForChat(String streamChatId, ScreenItemInfo screenItemInfo) {
        String redisKey = "robot4_attachment_redis_key_" + streamChatId;
        List<JSONObject> result = new ArrayList<>();

        try {
            if (!jimRedisService.exsits(redisKey)) {
                return result;
            }
            List<String> attachments = jimRedisService.lRange(redisKey, 0L, -1L);
            logger.info("buildRecommendForChat -> attachments:{}", JSON.toJSONString(attachments));
            if (CollectionUtil.isEmpty(attachments)) {
                return result;
            }
            List<ChatModelStreamingResponse.Attachment> attachmentList = new ArrayList<>();
            String chiefComplaint = null;
            for (String attachmentStr : attachments) {
                ChatModelStreamingResponse.Attachment attachment = JSON.parseObject(attachmentStr, ChatModelStreamingResponse.Attachment.class);
                attachmentList.add(attachment);
                //解析大模型返回，更新主诉缓存
                if (StringUtil.isEmpty(chiefComplaint)) {
                    chiefComplaint = getChiefComplaint(attachment);
                }
            }
            if (StringUtil.isEmpty(chiefComplaint)) {
                String screenRecordLastUserMsgKey = RobotRedisKeyUtil.getScreenRecordLastUserMsgKey(screenItemInfo.getScreenRecordId(), screenItemInfo.getPin());
                chiefComplaint = jimRedisService.get(screenRecordLastUserMsgKey);
            }
            String screenRecordLastChiefComplaintKey = RobotRedisKeyUtil.getScreenRecordLastChiefComplaintKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
            if (StringUtil.isNotEmpty(chiefComplaint)) {
                jimRedisService.setEx(screenRecordLastChiefComplaintKey, chiefComplaint, screenItemInfo.getRecordStrategyDurationSecond(), TimeUnit.SECONDS);
            } else {
                jimRedisService.del(screenRecordLastChiefComplaintKey);
            }
            logger.info("buildRecommendForChat -> attachments | 过滤前:{}", JSON.toJSONString(attachmentList));
            attachmentList = filterAndRewriteAttachments(attachmentList, screenItemInfo, streamChatId);
            logger.info("buildRecommendForChat -> attachments | 过滤后:{}", JSON.toJSONString(attachmentList));

            boolean  haveDrugUseIntent = false;
            List<Future<JSONObject>> futures = new ArrayList<>();
            for (ChatModelStreamingResponse.Attachment attachment : attachmentList) {
                // 判断下是不是药师的合理用药意图
                haveDrugUseIntent = handlerHaveDrugUseIntent(haveDrugUseIntent, attachment, screenItemInfo, streamChatId)
                final ChatModelStreamingResponse.Attachment attachment1 = attachment;
                Callable<JSONObject> task = new Callable<JSONObject>() {
                    @Override
                    JSONObject call() throws Exception {
                        JSONObject jsonObject = buildRecommendResultChat(attachment1, screenItemInfo, streamChatId, chiefComplaint);
                        return jsonObject;
                    }
                }
                futures.add(streamChatThreadPoolTaskExecutor.submit(task));
            }

            for (Future<JSONObject> future : futures) {
                try {
                    JSONObject jsonObject = future.get();
                    if (jsonObject != null && !jsonObject.isEmpty()) {
                        result.add(jsonObject);
                    }
                } catch (Exception e) {
                    logger.error("buildRecommendForChat multi thread error", e);
                }
            }
            logger.info("buildRecommendForChat  haveDrugUseIntent={}",haveDrugUseIntent)

            String guessRedisKey = "guess_trace_ask_" + streamChatId;
            final String str = jimRedisService.get(guessRedisKey);
            if (StringUtil.isNotBlank(str) && newGuessDataItemIds.contains(screenItemInfo.getScreenItemId())){
                List<Map<String, Object>> traceQues = buildCustomGuessData(str, streamChatId, screenItemInfo, haveDrugUseIntent)
                logger.info("buildRecommendForChat -> hasGuessAsk.traceQues={}",JsonUtil.toJSONString(traceQues))
                if (CollectionUtil.isNotEmpty(result)){
                    result.get(result.size() - 1).put("guessTraceAsk", traceQues);
                    jimRedisService.del(guessRedisKey);
                }else {
                    String guessRedisKeyNew = "guess_trace_ask_" + streamChatId;
                    jimRedisService.setEx(guessRedisKeyNew, JsonUtil.toJSONString(traceQues), 3, TimeUnit.DAYS);
                }
            }
            if (CollectionUtil.isEmpty(result)) {
                return result;
            }
            boolean havaCombinedCard = result.stream()
                    .anyMatch(obj -> Objects.equals("combinedCard",obj.getString("bizCodeFlag")));

            List<JSONObject> resultList = new ArrayList<>();

            // 遍历未过滤的列表
            for (JSONObject jsonObject : result) {
                // 如果存在 card1，则过滤掉 card2
                if (havaCombinedCard && Objects.equals("shopCard",jsonObject.getString("bizCodeFlag"))) {
                    continue; // 跳过当前对象
                }
                resultList.add(jsonObject);
            }
            result = resultList;
            if (CollectionUtil.isEmpty(result)) {
                return result;
            }
            if (StringUtil.isNotBlank(str) && !newGuessDataItemIds.contains(screenItemInfo.getScreenItemId())) {
                final List<String> strings = JSON.parseArray(str, String.class);
                logger.info("buildRecommendForChat -> hasGuessAsk:strings:{}", JSON.toJSONString(strings));
                if (CollectionUtil.isNotEmpty(strings)) {
                    result.get(result.size() - 1).put("guessTraceAsk", strings);
                }
                jimRedisService.del(guessRedisKey);
            }
            logger.info("Robot4BuildRecommendMaterialVega -> buildRecommendForChat | result:{}", JSON.toJSONString(result));
        } catch (Throwable e) {
            logger.error("Robot4BuildRecommendMaterialVega->buildRecommendForChat,error", e);
            Profiler.businessAlarm("UMPCUSTOM_ROBOT4BUILDRECOMMENDMATERIALVEGA_BUILDRECOMMENDFORCHAT_ERROR", String.format("Robot4BuildRecommendMaterialVega buildRecommendForChat error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return result;
    }

    private List<Map<String, Object>> buildCustomGuessData(String str, String streamChatId, ScreenItemInfo screenItemInfo, boolean haveDrugUseIntent) {
        List<String> strings = JSON.parseArray(str, String.class);
        List<Map<String, Object>> traceQues = new ArrayList<>();
        String drugInfosKey = "robot4_llm_return_qa_drug_names_" + streamChatId;
        String drugInfosValue = jimRedisService.get(drugInfosKey)
        logger.info("buildRecommendForChat -> drugInfosValue={}", drugInfosValue)
        // 同一个检测Id下只能流出3次
        String drugGuessShowKey = "robot4_llm_drug_guess_intent_show_key_" + screenItemInfo.getScreenRecordId();
        String drugGuessShowTimes = jimRedisService.get(drugGuessShowKey);
        logger.info("buildRecommendForChat -> drugInfosValue drugGuessShowKey={},drugGuessShowTimes={}", drugGuessShowKey, drugGuessShowTimes)
        Integer guessShowTimes = 0;
        if (StringUtil.isNotBlank(drugGuessShowTimes)) {
            guessShowTimes = Integer.valueOf(drugGuessShowTimes);
        }
        if (haveDrugUseIntent && StringUtil.isNotBlank(drugInfosValue) && guessShowTimes < 3) {
            List<String> drugNames = JsonUtil.parseArray(drugInfosValue, String.class);
            String drugName = drugNames.get(0);
            HashMap<String, Object> quesObj = buildGuessObjBizData(drugName)
            traceQues.add(quesObj);
            List<String> newGuessStrList = strings.stream().limit(2).collect(Collectors.toList());
            buildTextObjGuessData(newGuessStrList, traceQues)
            jimRedisService.incBy(drugGuessShowKey, 1);
            jimRedisService.expire(drugGuessShowKey, 18000);
        } else {
            buildTextObjGuessData(strings, traceQues)
        }
        traceQues
    }

    private boolean handlerHaveDrugUseIntent(boolean haveDrugUseIntent, ChatModelStreamingResponse.Attachment attachment, ScreenItemInfo screenItemInfo, String streamChatId) {
        if (!haveDrugUseIntent) {
            try {
                String attachmentType = attachment.getType();
                final JSONArray parseArray = JSON.parseArray(attachment.getContent());
                final JSONObject jsonObject2 = (JSONObject) parseArray.get(0);
                String subCommand = jsonObject2.getString("subcommand");
                final List<String> attachmentInfoList = pharmacistAttachments.getOrDefault(screenItemInfo.getScreenItemId(), new ArrayList<String>());
                final List<String> attachmentAndSubcommandList = pharmacistAttachmentsAndSubcommand.getOrDefault(attachment.getType(), new ArrayList<String>());
                final List<String> attachmentAndSubcommandBlackList = pharmacistAttachmentsAndSubcommandBlackList.getOrDefault(attachment.getType() + "Black", new ArrayList<String>());
                boolean startWith = false;
                if (StringUtil.isNotBlank(subCommand)) {
                    startWith = attachmentAndSubcommandList.stream()
                            .anyMatch(item -> subCommand.contains(item)) && !attachmentAndSubcommandBlackList.contains(subCommand);
                }
                if (attachmentInfoList.contains(attachmentType) || startWith) {
                    haveDrugUseIntent = true;
                    String helpChooseCardShowIntentKey = "robot4_llm_help_choose_intent_key_" + streamChatId;
                    jimRedisService.setEx(helpChooseCardShowIntentKey, "1", 1, TimeUnit.DAYS);
                }
            } catch (Throwable exx) {
                logger.error("buildRecommendForChat -> 判断 haveDrugUseIntent  ex", exx)
            }
        }
        return  haveDrugUseIntent;
    }


    private Map<String, Object> buildGuessObjBizData(String drugName) {
        Random random = new Random();
        // 生成随机索引
        int randomIndex = random.nextInt(combinationMedicationGuess.size());
        String text1 = combinationMedicationGuess.get(randomIndex);
        Map<String, Object> quesObj = new HashMap<>();
        quesObj.put("text", String.format(text1, drugName));
        quesObj.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/14090/37/36532/1490/669f80e8Fb4261ffa/def33f80a0363fa8.png");
        Map<String, Object> bizData1 = new HashMap<>();
        bizData1.put("bizCode", ChatbotBizCodeEnum.COMBINATION_MEDICATION_GUESS.getCode());
        Map<String, Object> bizParam = new HashMap<>();
        bizParam.put("genericName", drugName)
        bizData1.put("bizParam", bizParam);
        quesObj.put("customBiz", JsonUtil.toJSONString(bizData1));
        return  quesObj
    }

    private void buildTextObjGuessData(List<String> strings, ArrayList<Map<String, Object>> traceQues) {
        for (String text : strings) {
            Map<String, Object> quesObj = new HashMap<>();
            quesObj.put("text", text);
            quesObj.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/14090/37/36532/1490/669f80e8Fb4261ffa/def33f80a0363fa8.png");
            traceQues.add(quesObj);
        }
    }

    /**
     *
     * @param attachmentList
     * @param screenItemInfo
     * @param streamChatId
     * @return ：additional_information、convenientServiceCard、guess_trace_ask
     */
    private List<ChatModelStreamingResponse.Attachment> filterAndRewriteAttachments(List<ChatModelStreamingResponse.Attachment> attachmentList, ScreenItemInfo screenItemInfo, String streamChatId) {
        List<ChatModelStreamingResponse.Attachment> result = new ArrayList<>();

        //规则，additional_information > card_chief[symptom_consult,diagnosis_assistant,manual_service] > 其他
        final Map<String, ChatModelStreamingResponse.Attachment> attachmentMap = attachmentList.stream().collect(Collectors.toMap(ChatModelStreamingResponse.Attachment::getType, Function.identity()));
        if (attachmentMap.containsKey("additional_information")) {
            result.add(attachmentMap.get("additional_information"));
            return result;
        }
        if (attachmentMap.containsKey("card_chief")) {
            ChatModelStreamingResponse.Attachment card_chiefs = attachmentMap.get("card_chief");

            //144的推送便捷医生服务卡片的条件
            final Boolean pushServiceCardFlag = cardChiefPushFlag(card_chiefs, screenItemInfo, streamChatId);

            if (pushServiceCardFlag) {
                //重写意图key
                card_chiefs.setType("convenientServiceCard");
                result.add(card_chiefs);
                //补充猜你追问
                if (attachmentMap.containsKey("guess_trace_ask")) {
                    result.add(attachmentMap.get("guess_trace_ask"));
                }
                return result;
            }
            attachmentList = attachmentList.stream().filter(x -> !Objects.equals(x.getType(), "card_chief")).collect(Collectors.toList());

            attachmentList.addAll(rewriteIntentCardType(card_chiefs, screenItemInfo));
        }

        result.addAll(attachmentList);
        return result;
    }

    private List<ChatModelStreamingResponse.Attachment> rewriteIntentCardType(ChatModelStreamingResponse.Attachment card_chief, ScreenItemInfo screenItemInfo) {
        List<ChatModelStreamingResponse.Attachment> result = new ArrayList<>();
        JSONObject jsonObject = (JSONObject) JSON.parseArray(card_chief.getContent()).get(0);
        final String intent = (String) jsonObject.getJSONArray("intent").get(0);

        if (intentDisableItemIds.containsKey("skuCard") && !intentDisableItemIds.get("skuCard").contains(screenItemInfo.getScreenItemId())) {
            boolean isNotShopAssistantIntent = !Objects.equals(intent, "shop_assistant");
            boolean hasProductNamesOrSkuIdList = jsonObject.containsKey("product_names") || jsonObject.containsKey("sku_id_list");

            if (isNotShopAssistantIntent && hasProductNamesOrSkuIdList) {
                ChatModelStreamingResponse.Attachment attachment = new ChatModelStreamingResponse.Attachment();
                attachment.setType("skuCard");
                attachment.setContent(card_chief.getContent());
                result.add(attachment);
            }
        }

        switch (intent) {
            case "shop_assistant":
                card_chief.setType("shopAssistant");
                break;
            case "symptom_consult":
                card_chief.setType("symptomConsult");
                break;
            case "product_info_consult":
                card_chief.setType("productInfoConsult");
                break;
            case "manual_service":
                card_chief.setType("manualService");
                break;
        }
        result.add(card_chief);
        logger.info("Robot4BuildRecommendMaterialVega -> rewriteIntentCardType | result:{}", JSON.toJSONString(result));
        return result;
    }

    private static final List<String> keyList = Arrays.asList("hospital", "area", "department", "doctor", "is_inquiry");
    private static final List<Long> itemIdList = Arrays.asList(144L, 159L, 160L);

    private Boolean cardChiefPushFlag(ChatModelStreamingResponse.Attachment cardChief, ScreenItemInfo screenItemInfo, String streamChatId) {
        // 只有144，优先 card_chief 卡片推荐
        if (!itemIdList.contains(screenItemInfo.getScreenItemId())) {
            return false;
        }
        final JSONArray parseArray = JSON.parseArray(cardChief.getContent());
        final JSONObject jsonObject = (JSONObject) parseArray.get(0);
        List<String> intents = JSONArray.parseArray(JSON.toJSONString(jsonObject.get("intent")), String.class);

        if (CollectionUtil.isEmpty(intents)) {
            return false;
        }

        final String intent = intents.get(0);
        if (Objects.equals("symptom_consult", intent)) {
            List<String> queryType = JSONArray.parseArray(JSON.toJSONString(jsonObject.get("query_type")), String.class);
            if (CollectionUtil.isEmpty(queryType)) {
                return false;
            }
            final String s = queryType.get(0);
            if (!Objects.equals(s, "症状")) {
                return false;
            }

            //如果query_type==症状&&算法内容包含keyList这些信息才推便捷服务卡片
            for (String key : keyList) {
                if (jsonObject.containsKey(key)) {
                    return Boolean.TRUE;
                }
            }
            return Boolean.FALSE;
        }

        if (Objects.equals("diagnosis_assistant", intent)) {
            return Boolean.TRUE;
        }

        if (Objects.equals("manual_service", intent)) {
            List<String> personNames = JSONArray.parseArray(JSON.toJSONString(jsonObject.get("person_name")), String.class);
            if (CollectionUtil.isEmpty(personNames)) {
                return false;
            }
            if (Objects.equals(personNames.get(0), "医生")) {
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

    private JSONObject buildRecommendResultChat(ChatModelStreamingResponse.Attachment attachment, ScreenItemInfo screenItemInfo, String streamChatId, String chiefComplaint) {
        JSONObject resultAddChat = new JSONObject();
        try {
            final JSONArray parseArray = JSON.parseArray(attachment.getContent());
            final JSONObject jsonObject = (JSONObject) parseArray.get(0);
            String subCommand = jsonObject.getString("subcommand");
            // TODO
            JSONArray eqDrugGenericName = jsonObject.getJSONArray("eq_drug_generic_name");
            logger.info("Robot4BuildRecommendMaterialVega -> eq_drug_generic_name={}",JsonUtil.toJSONString(eqDrugGenericName))
            String  eqDrugGenericNameRedisKey = "robot4_llm_return_qa_drug_names_" + streamChatId;
            if (Objects.nonNull(eqDrugGenericName) && eqDrugGenericName.size()>0){
                if (!jimRedisService.exsits(eqDrugGenericNameRedisKey) ){
                    jimRedisService.setEx(eqDrugGenericNameRedisKey, JSON.toJSONString(eqDrugGenericName), 1L, TimeUnit.DAYS);
                }
            }
            ChatbotRoleEnum chatbotRoleEnum = ChatbotRoleEnum.getByChatbotPin(screenItemInfo.getChatBotPin());
            logger.info("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat, attachmentType:{},jsonObject:{}", attachment.getType(), JSON.toJSONString(jsonObject));
            switch (attachment.getType()) {
                case "convenientServiceCard":
                    Map<String, Object> checkParam = Maps.newHashMap();
                    checkParam.put("streamChatFinish", streamChatId);
                    checkParam.put("screenItemInfo", screenItemInfo);
                    checkParam.put("jsonObject", jsonObject);
                    checkParam.put("chiefComplaint", chiefComplaint);
                    final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("Robot4BuildConvenientServiceCardVega"));
                    if (MapUtils.isNotEmpty(resMap)) {
                        resultAddChat.putAll(resMap);
                    }
                    break;
                case "skuCard":
                    executeRecommendSkuCard(screenItemInfo, jsonObject, resultAddChat);
                    break;
                case "shopAssistant":
                    if (chatbotRoleEnum == ChatbotRoleEnum.NUTRITIONIST_ROBOT && "导购-商品对比".equals(subCommand)) {
                        Map cardInfo = buildServiceCard(screenItemInfo, streamChatId, chiefComplaint, "1");
                        if (MapUtils.isNotEmpty(cardInfo)) {
                            resultAddChat.putAll(cardInfo);
                        }
                    }else if(chatbotRoleEnum.getCode().equals("tcm") && "导购-商品对比".equals(subCommand)){
                            //什么都不推送
                    } else {
                        executeRecommendSkuCard(screenItemInfo, jsonObject, resultAddChat);
                    }
                    break;
                case "symptomConsult":
                    if (chatbotRoleEnum == ChatbotRoleEnum.NUTRITIONIST_ROBOT && "问诊咨询-效果不佳".equals(subCommand)) {
                        Map cardInfo = buildServiceCard(screenItemInfo, streamChatId, chiefComplaint, "1");
                        if (MapUtils.isNotEmpty(cardInfo)) {
                            resultAddChat.putAll(cardInfo);
                        }
                    }
                    if (chatbotRoleEnum.getCode().equals("tcm") && "问诊咨询-效果不佳".equals(subCommand)) {
                        Map cardInfo = buildServiceCard(screenItemInfo, streamChatId, chiefComplaint, "6");
                        if (MapUtils.isNotEmpty(cardInfo)) {
                            resultAddChat.putAll(cardInfo);
                        }
                    }
                    break;
                case "productInfoConsult":
                    if (StringUtil.isEmpty(subCommand)) {
                        break;
                    }
                    if ((chatbotRoleEnum == ChatbotRoleEnum.NUTRITIONIST_ROBOT || chatbotRoleEnum.getCode().equals("tcm"))) {
                        if (subCommand.indexOf("合理用药-特殊人群") == 0 || "合理用药-不良反应-表现".equals(subCommand)
                                || "合理用药-用药禁忌".equals(subCommand) || "合理用药-长期用药安全性".equals(subCommand)) {
                            JSONObject lineData = buildDoctorLineData(screenItemInfo);
                            if (Objects.nonNull(lineData)) {
                                jimRedisService.setEx("robot4_enter_sku_detail_" + streamChatId, JSON.toJSONString(lineData), 30L, TimeUnit.DAYS);
                            }
                        } else if (subCommand == "合理用药-不良反应-处理" || subCommand == "合理用药-药物相互作用"
                                || subCommand == "合理用药-有效性-效果不佳") {
                            if (chatbotRoleEnum.getCode().equals("tcm")) {
                                if (subCommand != "合理用药-药物相互作用") {
                                    Map cardInfo = buildServiceCard(screenItemInfo, streamChatId, chiefComplaint, "6");
                                    if (MapUtils.isNotEmpty(cardInfo)) {
                                        resultAddChat.putAll(cardInfo);
                                    }
                                }
                            } else {
                                //推人工卡片
                                Map cardInfo = buildServiceCard(screenItemInfo, streamChatId, chiefComplaint, "1");
                                if (MapUtils.isNotEmpty(cardInfo)) {
                                    resultAddChat.putAll(cardInfo);
                                }
                            }
                        }
                    }
                    if (chatbotRoleEnum == ChatbotRoleEnum.PHARMACIST_ROBOT) {

                        if (subCommand.indexOf("合理用药-不良反应") == 0 || subCommand.indexOf("合理用药-特殊人群") == 0
                                || subCommand.indexOf("合理用药-用药禁忌") == 0 || subCommand.indexOf("合理用药-药物相互作用") == 0) {
                            final JSONObject lineData = buildDoctorLineData(screenItemInfo);
                            if (Objects.nonNull(lineData)) {
                                jimRedisService.setEx("robot4_enter_sku_detail_" + streamChatId, JSON.toJSONString(lineData), 30L, TimeUnit.DAYS);
                            }
                        }else if(subCommand.indexOf("合理用药-多药咨询-联合用药")==0){
                            logger.info("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat  进入智能药师 联合用药意图")
                            JSONArray eqDrugGenericName2 = jsonObject.getJSONArray("eq_drug_generic_name");
                            Map cardMap = getCombinationMedicationCard(screenItemInfo,streamChatId,eqDrugGenericName2)
                            if (MapUtils.isNotEmpty(cardMap)) {
                                resultAddChat.put("bizCodeFlag","combinedCard");
                                resultAddChat.putAll(cardMap);
                            }
                        }
                    }
                    if (chatbotRoleEnum == ChatbotRoleEnum.HEALTH_ROBOT) {
                        logger.info("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat，HEALTH_ROBOT subCommand:{}", subCommand);
                        if (healthRobotServiceLinkIntents.stream().anyMatch(c -> subCommand.indexOf(c) == 0)) {
                            logger.info("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat，HEALTH_ROBOT healthRobotServiceLinkIntents:{}", JsonUtil.toJSONString(healthRobotServiceLinkIntents));
                            final JSONObject lineData = buildDoctorLineData(screenItemInfo);
                            if (Objects.nonNull(lineData)) {
                                jimRedisService.setEx("robot4_enter_sku_detail_" + streamChatId, JSON.toJSONString(lineData), 30L, TimeUnit.DAYS);
                            }
                        }
                    }
                    break;
                case "manualService":
                    //148接入的新意图
                    executeCardType(screenItemInfo, streamChatId, jsonObject, chiefComplaint, resultAddChat);
                    break;
                    //以上是重写后的类型，以下是算法原始类型
                case "card_doctor":
                    if (intentDisableItemIds.containsKey("card_doctor") && intentDisableItemIds.get("card_doctor").contains(screenItemInfo.getScreenItemId())) {
                        break;
                    }
                    //147、144流程使用，后续切换至manualService
                    List<JSONObject> doctorPictureMap = Collections.singletonList(jsonObject);
                    final Object o = buildDoctorPictureData(doctorPictureMap, screenItemInfo, streamChatId, chiefComplaint);
                    if (Objects.isNull(o)) {
                        break;
                    }
                    resultAddChat.put("msgType", "template2");
                    resultAddChat.put("nativeId", "00010169");
                    resultAddChat.put("templateData", o);
                    resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
                    break;
                case "card_content":
                    if (chatbotRoleEnum == ChatbotRoleEnum.NUTRITIONIST_ROBOT) {
                        break;
                    }
                    if(chatbotRoleEnum.getCode().equals("tcm")){
                        break
                    }
                    if (chatbotRoleEnum == ChatbotRoleEnum.PHARMACIST_ROBOT) {
                        break;
                    }
                    final Object search_input1 = jsonObject.get("search_input");
                    if (Objects.isNull(search_input1)) {
                        break;
                    }
                    List<String> strings = JSON.parseArray(JSON.toJSONString(search_input1), String.class);
                    if (CollectionUtil.isEmpty(strings)) {
                        break;
                    }
                    final SearchResultDto<ContentAggregation> chatBotArticle = algorithmServiceRpc.searchContentByKeyword(strings.get(0), "chatBotArticle", 1);
                    final List<Map<String, Object>> data = chatBotArticle.getData().getData();
                    if (CollectionUtil.isEmpty(data)) {
                        break;
                    }
                    final Map<String, Object> map = data.get(0);
                    logger.info("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat map:{}", JSON.toJSONString(map));
                    List<Map> contentList = buildContent(JSON.parseObject(JSON.toJSONString(map)), screenItemInfo);
                    logger.info("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat | contentDetail:{}", JSON.toJSONString(contentList));
                    String redisKey2 = "card_content_" + streamChatId;
                    jimRedisService.setEx(redisKey2, JsonUtil.toJSONString(contentList), 3, TimeUnit.DAYS);
                    break;
                case "card_quote":
                    Object quote = jsonObject.get("quote");
                    final List<JSONObject> quoteList = JSON.parseArray(JSON.toJSONString(quote), JSONObject.class);
                    logger.info("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat | quoteList:{}", JSON.toJSONString(quoteList));
                    String redisKey1 = "card_quote_" + streamChatId;
                    jimRedisService.setEx(redisKey1, JsonUtil.toJSONString(quoteList), 3, TimeUnit.DAYS);
                    break;
                case "guess_trace_ask":
                    Object questions = jsonObject.get("questions");
                    //这个地方要在更新咚咚消息里面取
                    String redisKey = "guess_trace_ask_" + streamChatId;
                    jimRedisService.setEx(redisKey, JsonUtil.toJSONString(questions), 3, TimeUnit.DAYS);
                    break;
                case "additional_information":
                    String llm_result = jsonObject.getString("llm_result");
                    if (StringUtil.isBlank(llm_result)) {
                        break;
                    }
                    if (!intentItemIds.containsKey("additional_information") || !intentItemIds.get("additional_information").contains(screenItemInfo.getScreenItemId())) {
                        break;
                    }
                    llm_result = llm_result.replace("```", "").replace("json", "").replace("\n", "").replace(" ", "");
                    logger.info("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat | 替换后的llm_result:{}", llm_result);
                    final JSONObject addInfo = buildAdditionInformationCard(llm_result, screenItemInfo);
                    jimRedisService.setEx("additional_information_" + streamChatId, addInfo.toJSONString(), 3, TimeUnit.DAYS);
                    jimRedisService.setEx("additional_information_" + screenItemInfo.getPin() + screenItemInfo.getSid(), addInfo.toJSONString(), 1, TimeUnit.DAYS);
                    itemInfoCacheService.updateScreenItemInfoCache(screenItemInfo, ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode(), "Robot4BuildRecommendMaterialVega");
                    break;
                default:
                    logger.error("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat | 不支持推荐此类型卡片 card:{}", JSON.toJSONString(attachment));
            }
        } catch (Throwable throwable) {
            logger.error("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat | error", throwable);
            throw throwable;
        }
        logger.info("Robot4BuildRecommendMaterialVega -> buildRecommendResultChat | attachmentType:{},resultAddChat:{}", attachment.getType(), JSON.toJSONString(resultAddChat));
        return resultAddChat;
    }

    /**
     * 获取联合用药卡片
     * @param screenItemInfo
     * @param streamChatId
     * @return
     */
    private Map getCombinationMedicationCard(ScreenItemInfo screenItemInfo, String streamChatId,JSONArray eqDrugGenericName){
        List<String> list =new ArrayList<>();
        if (!eqDrugGenericName.isEmpty()){
            list = eqDrugGenericName.toJavaList(String.class);
        }
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("streamChatId", streamChatId);
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("isCombinationMedicationIntent", true);
        checkParam.put("combinationMedicationIntentDrugNames", list);
        final Object resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotPharmacistCombinationMedicationCardBuildVega"))
        if (Objects.isNull(resMap)){
            return new HashMap();
        }
        return  resMap;
    }

    private void executeRecommendSkuCard(ScreenItemInfo screenItemInfo, JSONObject jsonObject, JSONObject resultAddChat) {
        List<String> searchInput = new ArrayList<>();
        Object product_names = jsonObject.get("product_names");
        Object sku_id_list = jsonObject.get("sku_id_list");
        //营养师导购，提取的槽位数据
        String sh_product_name = jsonObject.getString("sh_product_name");
        String target_user = jsonObject.getString("target_user");
        String product_benefits = jsonObject.getString("product_benefits");
        String indicated_symptoms = jsonObject.getString("indicated_symptoms");
        String indicated_conditions = jsonObject.getString("indicated_conditions");
        if (StringUtil.isNotEmpty(sh_product_name)) {
            int maxKeySize = 1;
            searchInput.addAll(JsonUtil.parseArray(sh_product_name, String.class));
            if (StringUtil.isNotEmpty(target_user)) {
                searchInput.addAll(JsonUtil.parseArray(target_user, String.class));
                maxKeySize--;
            }
            if (maxKeySize > 0 && StringUtil.isNotEmpty(product_benefits)) {
                searchInput.addAll(JsonUtil.parseArray(product_benefits, String.class));
                maxKeySize--;
            }
            if (maxKeySize > 0 && StringUtil.isNotEmpty(indicated_symptoms)) {
                searchInput.addAll(JsonUtil.parseArray(indicated_symptoms, String.class));
                maxKeySize--;
            }
            if (maxKeySize > 0 && StringUtil.isNotEmpty(indicated_conditions)) {
                searchInput.addAll(JsonUtil.parseArray(indicated_conditions, String.class));
            }
            String keywords = String.join("|", searchInput);
            searchInput.clear();
            searchInput.add(keywords);
        } else {
            searchInput = JsonUtil.parseArray(JsonUtil.toJSONString(product_names), String.class);
        }
        if (CollectionUtil.isEmpty(searchInput)) {
            return;
        }

        List<String> stringList;
        if (Objects.nonNull(sku_id_list)) {
            stringList = JsonUtil.parseArray(JsonUtil.toJSONString(sku_id_list), String.class);
        } else {
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("param", jsonObject);
            faasParam.put("screenItemInfo", screenItemInfo);
            faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");
            Map resultMap = fassExecuteService.executeFaasScript(faasParam);
            final List<Long> skuIdList = (List<Long>) resultMap.get("skuIdList");
            if (CollectionUtil.isEmpty(skuIdList)) {
                return;
            }
            stringList = skuIdList.stream().map(String::valueOf).collect(Collectors.toList());
        }
        if (CollectionUtil.isEmpty(stringList) || stringList.size() < 3) {
            return;
        }
        if (stringList.size() > 3) {
            stringList = stringList.subList(0, 3);
        }
        Object cardData = buildDrugListData(stringList, searchInput, screenItemInfo);
        if (Objects.nonNull(cardData)) {
            resultAddChat.put("msgType", "template2");
            resultAddChat.put("nativeId", "00010201");
            resultAddChat.put("bizCodeFlag", "shopCard");
            resultAddChat.put("templateData", cardData);
            resultAddChat.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        }
    }

    private void executeCardType(ScreenItemInfo screenItemInfo, String streamChatId, JSONObject attachmentItem, String chiefComplaint, JSONObject resultAddChat) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("streamChatId", streamChatId);
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("attachmentItem", attachmentItem);
        checkParam.put("chiefComplaint", chiefComplaint);
        final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotManualIntentMaterialVega"));
        if (MapUtils.isNotEmpty(resMap)) {
            resultAddChat.putAll(resMap);
        }
    }

    private static final String defaultAddInformation = "[{\"value\":[\"轻度\",\"中度\",\"重度\",\"不清楚\"],\"key\":\"严重程度\"},{\"value\":[\"高血压\",\"糖尿病\",\"慢性胃炎\",\"鼻炎\",\"关节炎\",\"都没有\"],\"key\":\"既往病史\"},{\"value\":[\"青霉素类\",\"磺胺类\",\"头孢类\",\"糖皮质激素类\",\"都没有\"],\"key\":\"药物过敏\"}]";
    private static final Map<String, Integer> Single_Multi_Map = new HashMap<>();
    static {
        Single_Multi_Map.put("严重程度", 1);
        Single_Multi_Map.put("既往病史", 2);
        Single_Multi_Map.put("药物过敏", 2);
        Single_Multi_Map.put("持续时间", 1);
        Single_Multi_Map.put("具体症状", 2);
        Single_Multi_Map.put("伴随症状", 2);
        Single_Multi_Map.put("症状图片", 3);
        Single_Multi_Map.put("症状部位", 2);
        Single_Multi_Map.put("可能诱因", 2);
        Single_Multi_Map.put("患者性别", 1);
        Single_Multi_Map.put("年龄范围", 1);
    }

    private JSONObject buildAdditionInformationCard(String llm_result, ScreenItemInfo screenItemInfo) {
        List<JSONObject> array;
        try {
            array = JSON.parseArray(llm_result, JSONObject.class);
        } catch (Throwable throwable) {
            logger.error("Robot4BuildRecommendMaterialVega -> buildAdditionInformationCard | throwable", throwable);
            array = JSON.parseArray(defaultAddInformation, JSONObject.class);
        }

        JSONObject jsonObject1 = buildChat(array);
        jsonObject1.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject1.put("chatbotMsg", true);
        logger.info("Robot4BuildRecommendMaterialVega -> buildAdditionInformationCard | jsonObject1:{}", jsonObject1.toJSONString());
        return jsonObject1;
    }

    private JSONObject buildChat(List<JSONObject> array) {
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010208");
        resultAddChat.put("templateData", buildTemplateData(array));
        return resultAddChat;
    }

    private Object buildTemplateData(List<JSONObject> array) {
        Map templateData = new HashMap();
        List<Object> content = new ArrayList<>();
        JSONObject imgObj = null;

        for (JSONObject jsonObject : array) {
            final String key = jsonObject.getString("key");
            final JSONArray value = jsonObject.getJSONArray("value");

            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("title", key);

            JSONObject jsonObjectC1 = new JSONObject();
            jsonObjectC1.put("type", Single_Multi_Map.get(key));
            jsonObject1.put("content", jsonObjectC1);
            if (Single_Multi_Map.get(key) == 3) {
                imgObj = jsonObject1;
            } else {
                List<JSONObject> val = new ArrayList<>();
                final List<String> strings = JSON.parseArray(JSON.toJSONString(value), String.class);
                for (String string : strings) {
                    final JSONObject jsonObject2 = new JSONObject();
                    jsonObject2.put("t", string);
                    if (Objects.equals("都没有", string)) {
                        jsonObject2.put("ex", true);
                    }
                    val.add(jsonObject2);
                }
                jsonObjectC1.put("values", val);
                content.add(jsonObject1);
            }
        }
        if (Objects.nonNull(imgObj)) content.add(imgObj);
        Map header = new HashMap();
        header.put("title", "病情补充");
        header.put("subTitle", "补充更多病情信息，以获取更准确的健康建议");
        templateData.put(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode(), 2);
        templateData.put("header", header);
        templateData.put("content", content);
        return templateData;
    }

    private Object buildDrugListData(List<String> stringList, List<String> searchInput, ScreenItemInfo screenItemInfo) {
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(stringList, screenItemInfo.getPin());
        if (Objects.isNull(productInfoBySkuIds) || productInfoBySkuIds.isEmpty()) {
            return null;
        }
        Map templateData = new HashMap();
        List skuList = new ArrayList();
        List<Long> collect = stringList.stream().map(Long::parseLong).collect(Collectors.toList());
        Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(collect);
        //获取商品可用优惠券
        List<ProductInfo> collect1 = productInfoBySkuIds.values().stream().collect(Collectors.toList());
        Map<String, CanUseCoupon> skuCanCouponMap = getSkuCanCouponMap(screenItemInfo, collect1);
        for (Long skuId in collect) {
            if (productInfoBySkuIds.containsKey(skuId.toString())) {
                Map map = new HashMap();
                ProductInfo productInfo = productInfoBySkuIds.get(skuId.toString());
                if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                    continue;
                }
                int goodsType = goodsTypeDiscerner.discern(skuId);
                // 返回结果就是识别出的商品类型   10：自营
                map.put("iconText", goodsType == 10 ? "自营" : null);
                CanUseCoupon canUseCoupon = skuCanCouponMap.get(productInfo.getSkuId());
                if (canUseCoupon != null) {
                    int couponStyle = canUseCoupon.getCouponStyle();
                    String discountDesc = null;
                    if (0 == couponStyle) {
                        discountDesc = "满" + canUseCoupon.getQuota().stripTrailingZeros().toPlainString() + "减" + canUseCoupon.getParValue().stripTrailingZeros().toPlainString();
                    } else {
                        Map<String, String> batchExtMap = canUseCoupon.getBatchExtMap();
                        String discountDesc1 = canUseCoupon.getDiscountDesc();
                        DiscountInfo discountInfo = null;
                        if (StringUtil.isNotBlank(discountDesc1)) {
                            try {
                                discountInfo = JsonUtil.parseObject(discountDesc1, DiscountInfo.class);
                            } catch (Exception e) {
                            }
                        }
                        discountDesc = getcoupondDiscountDesc(couponStyle, batchExtMap, discountInfo);
                    }
                    if (StringUtil.isNotBlank(discountDesc)) {
                        map.put("discountDesc", discountDesc);
                    }
                }
                if (map.containsKey("discountDesc")) {
                    map.put("couponType", "专享券");
                    String couponMap = screenItem_sku_coupon_map.get(screenItemInfo.getScreenItemId());
                    String batchId = null;
                    if (StringUtil.isNotBlank(couponMap)) {
                        List<JSONObject> list = JsonUtil.parseArray(couponMap, JSONObject.class);
                        batchId = list.stream().map(a -> a.getString("batchId")).findFirst().orElse(null);
                    }
                    map.put("batchId", batchId);
                }
                map.put("skuImg", productInfo.getImgDfsUrl());
                map.put("skuId", productInfo.getSkuId());
                map.put("skuName", productInfo.getSkuName());
                map.put("skuPrice", productInfo.getJdPrice());
                map.put("showPrice", productInfo.getShowPrice());
                map.put("linePrice", productInfo.getLinePrice());
                if (MapUtils.isNotEmpty(commentSummarys) && commentSummarys.containsKey(skuId)) {
                    Map map1 = commentSummarys.get(skuId);
                    String skuDesc = null;
                    Object commentCountStr = map1.get("commentCountStr");
                    Object goodRateShow = map1.get("goodRateShow");
                    if (!"0".equals(commentCountStr) && !(0 == (int) goodRateShow)) {
                        skuDesc = goodRateShow + "%好评率";
                    }
                    map.put("skuDesc", skuDesc);
                }
                String s = "https://item.jd.com/" + skuId+ ".html";
                map.put("linkUrl", s);
                if (map.containsKey("linkUrl")) {
                    map.put("clickType", "link");
                }
                skuList.add(map);
            }
        }
        List skuBtnList = new ArrayList();
        List quickBtnList = new ArrayList();
        Map btn = new HashMap();
        if (CollectionUtil.isNotEmpty(searchInput)) {
            btn.put("key", searchInput.get(0));
            btn.put("text", "查看更多商品");
            btn.put("clickType", "popUpEvent");
            btn.put("eventAction", "searchSku");
        }
        if (MapUtils.isNotEmpty(btn)) {
            skuBtnList.add(btn);
        }
        //送礼弹窗业务-重新选择送礼礼物按钮
        Map giftRecipienTabBtn = this.getGiftRecipienTabBtn(screenItemInfo);
        if (MapUtils.isNotEmpty(giftRecipienTabBtn)) {
            quickBtnList.add(giftRecipienTabBtn);
        }

        Map content = new HashMap();
        content.put("skuList", skuList);
        content.put("skuBtnList", skuBtnList);
        Map header = new HashMap();
        String title = this.getDrugListHeaderTitle(screenItemInfo);
        header.put("title", title);//可能适合您的商品
        String leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        header.put("leftIcon", leftIcon);

        templateData.put("header", header);
        templateData.put("content", content);
        String bgImg = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");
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

    private Map<String, CanUseCoupon> getSkuCanCouponMap(ScreenItemInfo screenItemInfo, List<ProductInfo> collect1) {
        Map<String, CanUseCoupon> skuCanCouponMap = new HashMap<>();
        try {

            ComponentCanUseCouponResult canUseCoupons = couponGeneralServiceRpc.findCanUseCoupons(screenItemInfo.getPin(), collect1);
            String couponMap = screenItem_sku_coupon_map.get(screenItemInfo.getScreenItemId());
            List<String> batchId = new ArrayList<>();
            if (StringUtil.isNotBlank(couponMap)) {
                List<JSONObject> list = JsonUtil.parseArray(couponMap, JSONObject.class);
                batchId = list.stream().filter(a -> a.containsKey("batchId")).map(a -> a.getString("batchId")).collect(Collectors.toList());
            }
            if (canUseCoupons != null) {
                for (SkuCanUseCoupon skuCanUseCoupon : canUseCoupons.getSkuCanUseCouponList()) {
                    List<String> finalBatchId = batchId;
                    CanUseCoupon canUseCoupon = skuCanUseCoupon.getComponentCouponList().stream().filter(v -> finalBatchId.contains(v.getBatchId() + "")).findFirst().orElse(null);
                    skuCanCouponMap.put(skuCanUseCoupon.getComponentSku().getSku(), canUseCoupon);
                }
            }
        } catch (Exception e) {
            logger.error("Robot4BuildRecommendMaterialVega -> getSkuCanCouponMap | exception,", e);
        }
        return skuCanCouponMap;
    }

    private JSONObject buildDoctorLineData(ScreenItemInfo screenItemInfo) {
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        logger.info("Robot4BuildRecommendMaterialVega -> buildDoctorLineData | bizCode:{}", bizCode);
        if (StringUtil.isEmpty(bizCode)) {
            return null;
        }
        if (!bizCode.equals("skuDetail") && !bizCode.equals("drugdetail") && !bizCode.equals("orderdetail") && !bizCode.equals("qxSkuDetail")) {
            return null;
        }
        String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        String lastSkuId = jimRedisService.get(skuRedisKey);
        logger.info("Robot4BuildRecommendMaterialVega -> buildDoctorLineData | lastSkuId:{}", lastSkuId);
        if (StringUtil.isBlank(lastSkuId)) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("interfaceFlag", "1");
        jsonObject.put("defaultText", "AI回答仅供参考，详细咨询可 ");
        //跳转地址
        //营养师商详入口
        if (bizCode.equals("skuDetail")) {
            jsonObject.put("linkText", "问人工营养师");
        } else if (bizCode.equals("qxSkuDetail")) {
            jsonObject.put("linkText", "问医生");
        } else {
            //药师商详、买后必看、复诊续方入口
            jsonObject.put("linkText", "问人工药师");
        }
        //实际链接从接口获取，减少占用咚咚的字符长度数
        String jump_url = "null";
        jsonObject.put("jumpUrl", jump_url);
        logger.info("Robot4BuildRecommendMaterialVega.buildDoctorLineData | buildDoctorLineData:{}", JSON.toJSONString(jsonObject));
        return jsonObject;
    }

    private List<Map> buildContent(JSONObject contentJsonObject, ScreenItemInfo screenItemInfo) {
        //contentNative 给前端页面卡片的正文封装，  queryContentDetail 内容中台
        Long tenantId = 287L;
        String contentId = contentJsonObject.getString("contentId");
        List<ContentDTO> contentDetailList = queryContentDetail(tenantId, Collections.singletonList(Long.valueOf(contentId)));
        if (CollectionUtil.isEmpty(contentDetailList)) {
            return null;
        }
        List<Map> contentList = new ArrayList<>();
        for (ContentDTO dto : contentDetailList) {
            Map<String, Object> contentDetail = new HashMap<>();
            contentDetail.put("contentId", dto.getContentId());
            contentDetail.put("desc", dto.getContentName());
            List<ContentLabelDTO> contentLabelDTOS = dto.getContentLabels();
            List<String> tags = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(contentLabelDTOS)) {
                contentLabelDTOS.stream().forEach(e -> tags.add("#" + e.getName()));
            }
            contentDetail.put("tags", tags);
            contentDetail.put("coverUrl", "http://image.healthjd.com/da/" + dto.getTitlePicUrl());
            if (CollectionUtil.isNotEmpty(dto.getAuthors())) {
                ContentAuthorDTO contentAuthorDTO = dto.getAuthors().get(0);
                contentDetail.put("doctorAvatar", "http://image.healthjd.com/da/" + contentAuthorDTO.getHeadPic());
                contentDetail.put("doctorName", contentAuthorDTO.getAuthorName());
                contentDetail.put("jobTitle", contentAuthorDTO.getTitleName());
            }
            contentDetail.put("jumpUrl", dto.getContentDetailUrl());
            contentList.add(contentDetail);
        }
        return contentList;
    }

    private List<ContentDTO> queryContentDetail(Long tenantId, List<Long> contentIds) {
        if (CollectionUtil.isEmpty(contentIds)) {
            return null;
        }
        ContentParam contentParam = new ContentParam();
        contentParam.setTenantId(tenantId);
        contentParam.setContentIds(contentIds);
        contentParam.setPageNo(1);
        contentParam.setPageSize(contentIds.size());
        List<ContentDTO> list = contentExportServiceRpc.queryContentByIds(contentParam);
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }
        //内容状态 1:上线 2:下线
        list.stream().filter(e -> e.getContentStatus() == 1).collect(Collectors.toList());
        return list;
    }

    private Object buildDoctorPictureData(List<JSONObject> doctorPictureMap, ScreenItemInfo screenItemInfo, String streamChatId, String chiefComplaint) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        final String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        final String lastSkuId = jimRedisService.get(skuRedisKey);
        for (JSONObject dto : doctorPictureMap) {
            Map map = new HashMap();
            map.put("clickType", "link");
            String jump_url = null;
            final String type = dto.getString("type");
            //真人药师卡片
            if (Objects.equals(type, "801")) {
                //药师
                map.put("backUrl", "https://img14.360buyimg.com/imagetools/jfs/t1/238342/36/11619/161707/65add39cFa957a950/6045d57a1ebd043d.png");
                String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                Integer channel = null;
                if (bizCode.equals("orderdetail")) {
                    channel = 17;
                }
                if (bizCode.equals("drugdetail")) {
                    channel = 1;
                }
                if (Objects.nonNull(channel)) {
                    if (StringUtil.isNotEmpty(lastSkuId)) {
                        jump_url = robotOrderStatusService.getDrugPreInquiryUrl(lastSkuId, channel, true);
                    }
                }
                if (StringUtil.isEmpty(jump_url)) {
                    jump_url = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1496807124567557&material=1496807124567557&configType=5&hy_entry=ChatBot_Nutritionist";
                    if (StringUtil.isNotBlank(lastSkuId)) {
                        jump_url = jump_url + "&drugskuId=" + lastSkuId;
                    }
                }
            } else if (Objects.equals(type, "802")) {
                //医生https://img10.360buyimg.com/imagetools/jfs/t1/249901/11/27329/91824/674fe7c6F7ad9b696/b603c2fd0c786ecd.png
                map.put("backUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/235744/14/683/94709/653880d2Ff813b3ae/d958f4e15ae45abf.png");
                jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=SXY_AItoManual";
            } else if (Objects.equals(type, "803")) {
                //营养师
                map.put("backUrl", "https://img14.360buyimg.com/imagetools/jfs/t1/314044/9/455/194098/6822fd58Fe534b07d/d2cf9ae0c0395004.png");
                jump_url = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1321319996967812&material=1321319996967812&configType=5&hy_entry=JD_Bjrobotlead";
                if (screenItemInfo.getUrl().contains("skuDetail") || screenItemInfo.getUrl().contains("tcmSkuDetail")) {
                    jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&sourceId=1&needRx=1&hy_entry=SXY_AItoManual";
                }
                if (StringUtil.isNotBlank(lastSkuId)) {
                    jump_url = jump_url + "&drugskuId=" + lastSkuId;
                }
            } else {
                return null;
            }
            if (StringUtil.isNotBlank(chiefComplaint)) {
                jump_url = jump_url + "&robotUuid=" + streamChatId;
                final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
                jimRedisService.setEx(redisKey, chiefComplaint, 30, TimeUnit.DAYS);
            }
            logger.info("buildDoctorPictureData 后jump_url:{}", jump_url);
            map.put("linkUrl", jump_url);
            map.put("type", type);
            healthList.add(map);
        }
        Map content = new HashMap();
        content.put("imageList", healthList);
        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        String leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        header.put("leftIcon", leftIcon);
        templateData.put("header", header);
        templateData.put("content", content);
        templateData.put("theme", "green");
        return templateData;
    }

    private Map getGiftRecipienTabBtn(ScreenItemInfo screenItemInfo) {
        Map btn = new HashMap();
        //1-判断送礼对象弹窗选中标题
        String customScreenBizValue = "giftRecipienTab";//送礼弹窗业务标识
        String giftRecipienLockKey = "CUSTOMSCREENBIZ_LOCK_" + customScreenBizValue + "_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
        String value = jimRedisService.get(giftRecipienLockKey);
        if (StringUtil.isEmpty(value)) {
            return null;
        }
        btn.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/170002/36/43047/924/65e6c920F5a37929e/6aee4b9ff315c40f.png");
        btn.put("type", "action");
        btn.put("target", "openGiftRecipients");
        btn.put("text", "重新选择送礼礼物");
        return btn;
    }

    private String getDrugListHeaderTitle(ScreenItemInfo screenItemInfo) {
        String defTitle = "可能适合您的商品";
        //1-判断送礼对象弹窗选中标题
        String customScreenBizValue = "giftRecipienTab";//送礼弹窗业务标识
        String giftRecipienLockKey = "CUSTOMSCREENBIZ_LOCK_" + customScreenBizValue + "_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
        String value = jimRedisService.get(giftRecipienLockKey);
        if (StringUtil.isNotEmpty(value)) {
            JSONObject customJsonOBJ = JSON.parseObject(value);
            String customScreenBiz = customJsonOBJ.getString("customScreenBiz");
            if (!StringUtil.equals(customScreenBiz, customScreenBizValue)) {
                return defTitle;
            }
            //提取选中送礼对象
            String labelNameStr = "";
            JSONArray items = customJsonOBJ.getJSONArray("list");
            if (CollectionUtil.isNotEmpty(items)) {
                for (int i = 0; i < items.size(); i++) {
                    JSONObject item = items.getJSONObject(i);
                    Boolean selected = item.getBoolean("selected");
                    if (selected != null && selected) {
                        labelNameStr = item.getString("labelNameStr");
                        break;
                    }
                }
            }
            if (StringUtil.isNotEmpty(labelNameStr)) {
                defTitle = "推荐送给" + labelNameStr + "的商品";
            }
        } else {
            List<Long> newTitleItemIds = Arrays.asList(147L,148L,159L,160L,163L,165L,167L);
            if (newTitleItemIds.contains(screenItemInfo.getScreenItemId())) {
                defTitle = "为您精选的商品";
            }
        }
        return defTitle;
    }

    private Map buildServiceCard(ScreenItemInfo screenItemInfo, String streamChatId, String chiefComplaint, String cardType) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        Map<String, Object> cardParams = new HashMap<>();
        cardParams.put("streamChatId", streamChatId);
        if (StringUtil.isNotEmpty(chiefComplaint)) {
            cardParams.put("chief_complaint", chiefComplaint);
        }
        checkParam.put("cardParams", cardParams);
        checkParam.put("cardType", cardType);
        Map cardInfo = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
        return cardInfo;
    }

    private String getChiefComplaint(ChatModelStreamingResponse.Attachment attachment) {
        Object attachContent = JSON.parseArray(attachment.getContent()).get(0);
        JSONObject attachmentContent = JSON.parseObject(JSON.toJSONString(attachContent));
        if (attachmentContent.containsKey("chief_complaint")) {
            if ("card_doctor".equals(attachment.getType())) {
                return attachmentContent.getString("chief_complaint");
            } else {
                JSONArray chiefComplaintArray = attachmentContent.getJSONArray("chief_complaint");
                if (CollectionUtil.isNotEmpty(chiefComplaintArray)) {
                    return chiefComplaintArray.getString(0);
                }
            }
        }
        return null;
    }
}

package com.jd.newnethp.diag.front.center.service.screenTool.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Maps;
import com.jd.coupon.soa.business.client.result.component.CanUseCoupon;
import com.jd.coupon.soa.business.client.result.component.ComponentCanUseCouponResult;
import com.jd.coupon.soa.business.client.result.component.SkuCanUseCoupon;
import com.jd.gms.crs.enums.MapIdType;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.mycoupon.client.result.DiscountInfo;
import com.jd.mycoupon.client.result.DiscountItem;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.callable.FrontCallable;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.*;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.MapRpcWrapperRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatStreamResponseTool;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenToolClientService;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.ScreenItemInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.JdSearchSkuInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.SkuKnowledgeBaseDto;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.SkuRecommendLlmMatchParam;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.UserTagNewsDTO;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.knowledge.base.client.shanheai.dto.OperaPoolInfoDTO;
import com.jdh.knowledge.base.client.shanheai.dto.SkuKnowledgeAndPoolInfoDTO;
import com.jdh.knowledge.base.client.shanheai.dto.nourishment.KnowledgeNourishmentResultClientDTO;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import com.jdh.knowledge.base.client.shanheai.param.SearchSkuKnowledgesParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.assertj.core.util.Lists;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ScreenToolClientServiceImpl implements ScreenToolClientService {

    @Autowired
    private FassExecuteService fassExecuteService;
    @Resource
    private JimRedisService jimRedisService;
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private ScreenItemInfoCacheService screenItemInfoCacheService;
    @Autowired
    @Qualifier("jimRedisAiRobotService")
    private JimRedisService jimRedisAiRobotService;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private MapRpcWrapperRpc mapRpcWrapperRpc;
    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;
    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private CommentExportRpc commentExportRpc;
    private static final String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public HealthAssistantOpenScreenDTO getOpenScreenInfo(HealthAssistantOpenScreenParam param) {

        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("deviceId", param.getDeviceId());
        faasParam.put("userPin", param.getPin());
        faasParam.put("source", param.getSource());

        Map<String, Object> map = null;
        if (Objects.equals(param.getSource(), "JDH_APP")) {
            map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("RobotHealthAssistantOpenScreenVega"));
        }
        if (Objects.isNull(map)) {
            log.info("ScreenToolClientServiceImpl.getOpenScreenInfo 脚本返回为空 ");
            return null;
        }
        String jsonStr = JsonUtil.toJSONString(map);
        log.info("ScreenToolClientServiceImpl.getOpenScreenInfo jsonResult={} ", jsonStr);

        return JsonUtil.parseObject(jsonStr, HealthAssistantOpenScreenDTO.class);
    }


    /**
     * 获取用户标签，按照分值从高到低排序
     *
     * @param pin
     * @return
     */
    @Override
    public List<String> getUserTagCode(String pin) {
        List<String> tags = new ArrayList<>();
        String tagKey = ChatbotCacheKeyConstants.CHATBOT_USER_TAG_PREFIX + pin;
        String tagString = jimRedisAiRobotService.get(tagKey);
        if (StringUtil.isNotEmpty(tagString)) {
            List<String> tagList = JsonUtil.parseArray(tagString, String.class);
            if (CollectionUtil.isNotEmpty(tagList)) {
                Map<String, Double> userTags = tagList.stream().map(item -> item.split("##")) // 将每个字符串分割为标签和分值
                        .collect(Collectors.toMap(parts -> parts[0], // 标签作为键
                                parts -> Double.parseDouble(parts[1]), // 分值作为值
                                (existing, replacement) -> replacement // 处理重复标签，后者覆盖前者
                        ));
                tags = userTags.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().reversed()).map(Map.Entry::getKey).collect(Collectors.toList());
            }
        }
        return tags;
    }

    /**
     * 健康APP每次弹窗会记录缓存，该方法用于根据参数获取弹窗内容缓存数据
     *
     * @param pin
     * @param popupId
     * @param screenItemId
     * @return
     */
    @Override
    public UserTagNewsDTO getPopupCardObj(String pin, Long screenItemId, String popupId) {
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, pin, screenItemId.toString(), popupId);
        String popupNewsCacheStr = jimRedisService.get(popupKey);
        if (StringUtil.isNotEmpty(popupNewsCacheStr)) {
            UserTagNewsDTO newsDTO = JsonUtil.parseObject(popupNewsCacheStr, UserTagNewsDTO.class);
            return newsDTO;
        }
        return null;
    }

    @Override
    public JSONObject getPopupCardJson(String pin, Long screenItemId, String popupId) {
        String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, pin, screenItemId.toString(), popupId);
        String popupNewsCacheStr = jimRedisService.get(popupKey);
        if (StringUtil.isNotEmpty(popupNewsCacheStr)) {
            return JsonUtil.parseObject(popupNewsCacheStr);
        }
        log.info("ScreenToolClientServiceImpl -> getPopupCardJson | result:{}", popupNewsCacheStr);
        return null;
    }

    @Override
    public List<Map<String, Object>> getRealTimeMsgContent(RobotRealTimeMsgQueryParam queryParam) {
        String userPin = queryParam.getUserPin();
        Long screenRecordId = queryParam.getScreenRecordId();
        String screenRecordIdStr = screenRecordId.toString();
        String streamChatId = queryParam.getStreamChatId();
        Long seqNumber = queryParam.getSeqNumber();

        String businessScene = queryParam.getBusinessScene();
        String key = ChatStreamResponseTool.getRealTimeSseMsgkey(userPin, businessScene, streamChatId);
//        ScreenRecordParam param = new ScreenRecordParam();
//        param.setScreenRecordId(screenRecordId);
//        param.setUserPin(userPin);
//        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
//        if (screenRecord == null) {
//            log.error("ScreenToolClientServiceImpl-->getRealTimeMsgContent 检测Id没有查询到数据={} 检测记录为空", key);
//            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
//        }
        Set<String> strings = jimRedisService.zRangeByScore(key, seqNumber, Long.MAX_VALUE);
        if (CollectionUtil.isEmpty(strings)) {
            log.error("ScreenToolClientServiceImpl-->getRealTimeMsgContent key={} msg为空", key);
            return new ArrayList<>();
        }
        List<Map<String, Object>> list = new ArrayList<>(512);
        log.debug("ScreenToolClientServiceImpl-->getRealTimeMsgContent-->key:{},newMsg:{}", key, JsonUtil.toJSONString(strings));
        for (String newMsg : strings) {
            Map map = JsonUtil.parseObject(newMsg, Map.class);
            list.add(map);
        }
        return list;
    }

    /**
     * 1，拼装基础参数数据
     * 2，异步调用主搜改写用户query
     * 3，查询当前咨询品
     * 4，查询咨询品同spu品
     * 5，大模型判断咨询品+运营品
     * 6，给运营品补充优惠描述
     * 7，给咨询品补充好评率
     * 8，组装返回数据（咨询品、运营品、主搜品）
     *
     * @param chatParam
     * @return
     */
    @Override
    public SkuRecommendInChatDto skuRecommendInChat(SkuRecommendInChatParam chatParam) {
        if (Objects.isNull(chatParam.getUserCurrentQuery())) {
            log.info("ScreenToolClientServiceImpl.skuRecommendInChat UserCurrentQuery is null!");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> monitorParams = new HashMap<>();
        monitorParams.put("chatParam", chatParam);
        monitorParams.put("streamChatId", chatParam.getStreamChatId());
        ScreenItemInfo itemInfo = screenItemInfoCacheService.getByRecordIdFromCache(chatParam.getPin(), chatParam.getScreenRecordId());
        if (Objects.isNull(itemInfo)) {
            log.info("ScreenToolClientServiceImpl.skuRecommendInChat ScreenItemInfo not found!");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(chatParam.getScreenRecordId());
        param.setUserPin(chatParam.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (Objects.isNull(screenRecord)) {
            log.info("ScreenToolClientServiceImpl.skuRecommendInChat screenRecord not found!");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            //声明返回结果
            SkuRecommendInChatDto resultDto = new SkuRecommendInChatDto();
            resultDto.setStreamChatId(chatParam.getStreamChatId());
            Map<String, String> nutrition_skudata = new HashMap<>();
            List<Map<String, Object>> nutritionParam = new ArrayList<>();
            List<String> resultSkuIds = new ArrayList<>();
            //1，异步调用大模型改写，并查询主搜
            long currentTimeMillis = System.currentTimeMillis();
            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            CallerInfo llmRewriteUserQueryCaller = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.screenTool.impl.ScreenToolClientServiceImpl.llmRewriteUserQuery");
            CompletableFuture<Void> rewriteFuture = CompletableFuture.supplyAsync(() -> {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                }
                llmRewriteUserQuery(chatParam, resultDto, monitorParams);
                UmpUtil.getInstance().end(llmRewriteUserQueryCaller);
                return null;
            }, PfinderContext.executorServiceWrapper(streamChatThreadPoolTaskExecutor));
            //2，商详场景，查询同品商品及说明书信息
            String bizCode = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);
            ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
            String querySkuId = null;
            Set<String> querySkuIds = new HashSet<>();
            List<String> sameSkuIds = new ArrayList<>();
            //先寄存除咨询品、运营品外的符合条件的商品数据
            List<SkuKnowledgeBaseDto> searchSkuKnowledges = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(chatParam.getSh_product_name())) {
                Future<List<SkuKnowledgeBaseDto>> querySkuFuture = null;
                //咨询品相关商品信息
                if (chatbotUrlBizEnum != null && ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode().equals(chatbotUrlBizEnum.getCode())) {
                    querySkuId = ScreenRecordUtil.getSkuIdFromUrl(screenRecord);
                    if (StringUtil.isNotEmpty(querySkuId)) {
                        //先查询同品组skuIds
                        KnowledgeBaseQueryParam groupQueryParam = new KnowledgeBaseQueryParam();
                        groupQueryParam.setScene("nourishment");
                        groupQueryParam.setSkuId(Long.valueOf(querySkuId));
                        List<String> groupSkuIds = knowledgeBaseInfoClientRpc.searchSameGroupSkuIds(groupQueryParam);
                        if (CollectionUtil.isNotEmpty(groupSkuIds)) {
                            sameSkuIds.addAll(groupSkuIds);
                            monitorParams.put("sameGroupSkuIds", sameSkuIds);
                            log.info("ScreenToolClientServiceImpl.getQuerySku 查询咨询品相关数据2，同品skuIds:{}", JsonUtil.toJSONString(sameSkuIds));
                        }
                        String skuId = querySkuId;
                        Callable<List<SkuKnowledgeBaseDto>> querySkuCallable = FrontCallable.get(() -> getQuerySku(skuId, querySkuIds));
                        querySkuFuture = streamChatThreadPoolTaskExecutor.submit(querySkuCallable);
                    }
                }
                //3 检索运营品 检索出3个sku，去除咨询品
                String userQuery = buildSkuValidateQuery(chatParam);
                List<SkuKnowledgeBaseDto> operationSkuKnowledges = getOperationSkuInfo(userQuery, chatParam, monitorParams);

                //4，组装咨询品和运营品，调用大模型选品
                //类目名称信息
                JSONObject cidInfoMap = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "robot_cid_info", JSONObject.class, null);
                log.info("ScreenToolClientServiceImpl.skuRecommendInChat cidInfoMap：{}", JsonUtil.toJSONString(cidInfoMap));
                List<SkuRecommendLlmMatchParam> skuRecommendLlmMatchParams = new ArrayList<>();
                List<SkuKnowledgeBaseDto> querySkuKnowledges = new ArrayList<>();
                if (StringUtil.isNotEmpty(querySkuId)) {
                    querySkuKnowledges.addAll(querySkuFuture.get());
                    if (CollectionUtil.isNotEmpty(querySkuKnowledges)) {
                        skuRecommendLlmMatchParams.addAll(assemblySkuRecommendLlmMatchParam(querySkuKnowledges, cidInfoMap));
                    }
                }
                if (CollectionUtil.isNotEmpty(operationSkuKnowledges)) {
                    //去掉同品数据
                    if (!sameSkuIds.isEmpty()) {
                        operationSkuKnowledges = operationSkuKnowledges.stream().filter(s -> !sameSkuIds.contains(s.getSkuId().toString())).collect(Collectors.toList());
                    }
                    //去掉咨询品
                    if (StringUtil.isNotEmpty(querySkuId)) {
                        String qSkuId = querySkuId;
                        operationSkuKnowledges = operationSkuKnowledges.stream().filter(s -> !qSkuId.equals(s.getSkuId().toString())).collect(Collectors.toList());
                    }
                    skuRecommendLlmMatchParams.addAll(assemblySkuRecommendLlmMatchParam(operationSkuKnowledges, cidInfoMap));
                }
                List<String> matchSkus = llmChooseMatchSkus(chatParam, skuRecommendLlmMatchParams, monitorParams);
                monitorParams.put("llmChooseMatchSkuIds", matchSkus);

                //5 组装咨询品、运营品数据
                //5.1咨询品数据
                String needsStr = getNeedsStr(chatParam);
                SkuKnowledgeBaseDto querySkuKnowledgeInfo = null;
                if (StringUtil.isNotEmpty(querySkuId) && matchSkus.contains(querySkuId)) {
                    Long querySkuIdLong = Long.parseLong(querySkuId);
                    Optional<SkuKnowledgeBaseDto> skuOpt = querySkuKnowledges.stream().filter(s -> s.getSkuId().equals(querySkuIdLong)).findFirst();
                    if (skuOpt.isPresent()) {
                        querySkuKnowledgeInfo = skuOpt.get();
                        String skuGoodRate = getSkuGoodRate(querySkuId);
                        querySkuKnowledgeInfo.setGoodRateShow(skuGoodRate);
                    }
                }
                if (Objects.nonNull(querySkuKnowledgeInfo)) {
                    resultSkuIds.add(querySkuKnowledgeInfo.getSkuId().toString());
                    matchSkus.remove(querySkuId);
                    Map<String, Object> querySkuContent = assemblyQuerySkuContext(querySkuKnowledgeInfo, needsStr);
                    if (Objects.nonNull(querySkuContent)) {
                        nutritionParam.add(querySkuContent);
                    }
                }
                log.info("ScreenToolClientServiceImpl.skuRecommendInChat 咨询品最终结果：{}", JsonUtil.toJSONString(querySkuKnowledgeInfo));
                //5.2 运营品数据
                SkuKnowledgeBaseDto operationSkuKnowledgeInfo = null;
                if (CollectionUtil.isNotEmpty(operationSkuKnowledges) && CollectionUtil.isNotEmpty(matchSkus)) {
                    Optional<SkuKnowledgeBaseDto> skuOpt = operationSkuKnowledges.stream().filter(s -> matchSkus.contains(s.getSkuId().toString())).findFirst();
                    if (skuOpt.isPresent()) {
                        operationSkuKnowledgeInfo = skuOpt.get();
                    }
                    log.info("ScreenToolClientServiceImpl.getOperationSkuInfo 查询运营品相关数据5，过滤后挑选结果：{}", JsonUtil.toJSONString(operationSkuKnowledgeInfo));
                    //如果运营品有值，补充至结果中，并将大模型选品结果中的数据移除，并补充到提示词参数中
                    if (Objects.nonNull(operationSkuKnowledgeInfo)) {
                        resultSkuIds.add(operationSkuKnowledgeInfo.getSkuId().toString());
                        matchSkus.remove(operationSkuKnowledgeInfo.getSkuId().toString());
                        //设置运营品标记缓存，给后续构建商卡埋点标记使用
                        final String markRedisKey = RobotRedisKeyUtil.getRobotShopGuideSkuMarkRedisKey(chatParam.getStreamChatId(), operationSkuKnowledgeInfo.getSkuId().toString());
                        jimRedisService.setEx(markRedisKey, "1", 10L, TimeUnit.MINUTES);
                        Map<String, Object> operationSkuContent = assemblyOperationSkuContext(operationSkuKnowledgeInfo);
                        if (Objects.nonNull(operationSkuContent)) {
                            nutritionParam.add(operationSkuContent);
                        }
                    }
                }
                log.info("ScreenToolClientServiceImpl.skuRecommendInChat 运营品最终结果：{}", JsonUtil.toJSONString(operationSkuKnowledgeInfo));
                //移除同屏数据
                matchSkus.forEach(sameSkuIds::remove);
                int searchSkuCount = 3 - resultSkuIds.size();
                //6 同页面品优先
                if (CollectionUtil.isNotEmpty(querySkuKnowledges) && CollectionUtil.isNotEmpty(matchSkus) && searchSkuCount > 0) {
                    //去除咨询品、同品以及运营品之后的同页面品数据
                    querySkuKnowledges = querySkuKnowledges.stream().filter(s -> matchSkus.contains(s.getSkuId().toString())).collect(Collectors.toList());
                    if (querySkuKnowledges.size() < searchSkuCount) {
                        searchSkuCount = querySkuKnowledges.size();
                    }
                    searchSkuKnowledges.addAll(querySkuKnowledges.subList(0, searchSkuCount));
                    resultSkuIds.addAll(searchSkuKnowledges.stream().map(s -> s.getSkuId().toString()).collect(Collectors.toList()));
                }
            }
            //如果以上结果不足3个
            if (resultSkuIds.size() < 3) {
                //7 主搜搜索品
                try {
                    long timeOutSec = 4000;
                    JSONObject skuRecommendInChatConfig = getSkuRecommendInChatConfig();
                    if (Objects.nonNull(skuRecommendInChatConfig) && skuRecommendInChatConfig.containsKey("llmRewriteTimeOutMilliSec")) {
                        timeOutSec = skuRecommendInChatConfig.getLong("llmRewriteTimeOutMilliSec");
                    }
                    long passedMill = System.currentTimeMillis() - currentTimeMillis;
                    if (timeOutSec > passedMill) {
                        timeOutSec = timeOutSec - passedMill;
                    }
                    rewriteFuture.get(timeOutSec, TimeUnit.MILLISECONDS);
                    List<SkuKnowledgeBaseDto> skuKnowledgeBaseDtos = searchAfterRewrite(chatParam, resultDto, monitorParams);
                    log.info("ScreenToolClientServiceImpl.skuRecommendInChat 搜索品最终结果：{}", JsonUtil.toJSONString(skuKnowledgeBaseDtos));
                    skuKnowledgeBaseDtos = skuKnowledgeBaseDtos.stream().filter(s -> !resultSkuIds.contains(s.getSkuId().toString())).collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(skuKnowledgeBaseDtos)) {
                        skuKnowledgeBaseDtos = skuKnowledgeBaseDtos.stream().filter(s -> !resultSkuIds.contains(s.getSkuId().toString()) && !sameSkuIds.contains(s.getSkuId().toString())).collect(Collectors.toList());
                        int searchSkuCount = 3 - resultSkuIds.size();
                        if (skuKnowledgeBaseDtos.size() < searchSkuCount) {
                            searchSkuCount = skuKnowledgeBaseDtos.size();
                        }
                        List<SkuKnowledgeBaseDto> rewriteSkus = skuKnowledgeBaseDtos.subList(0, searchSkuCount);
                        searchSkuKnowledges.addAll(rewriteSkus);
                        resultSkuIds.addAll(rewriteSkus.stream().map(s -> s.getSkuId().toString()).collect(Collectors.toList()));
                    }
                } catch (Exception e) {
                    log.error("ScreenToolClientServiceImpl.skuRecommendInChat llmRewriteUserQuery exception:", e);
                    UmpUtil.getInstance().error(llmRewriteUserQueryCaller);
                }
            }
            //构建主搜的needsStr
            Map<String, Object> searchSkuContent = assemblySearchSkuContext(searchSkuKnowledges, getNeedsStr(resultDto, chatParam));
            if (Objects.nonNull(searchSkuContent) && !searchSkuContent.isEmpty()) {
                nutritionParam.add(searchSkuContent);
            }
            String nutritionSkudataStr = JsonUtil.toJSONString(nutritionParam);
            nutritionSkudataStr = JSON.toJSONString(nutritionSkudataStr, SerializerFeature.WriteNonStringKeyAsString, SerializerFeature.BrowserSecure);
            log.info("ScreenToolClientServiceImpl.skuRecommendInChat nutritionSkudataStr：{}", JsonUtil.toJSONString(resultSkuIds));
            nutrition_skudata.put("nutrition_skudata", nutritionSkudataStr);
            resultDto.setPromptParams(nutrition_skudata);
            resultDto.setSku_id_list(resultSkuIds);
            monitorParams.put("recommendResult", resultDto);
            return resultDto;
        } catch (Exception e) {
            monitorParams.put("skuRecommendInChatError", true);
            monitorParams.put("skuRecommendInChatErrorMsg", e.getMessage());
            log.error("ScreenToolClientServiceImpl.skuRecommendInChat exception:", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        } finally {
            upLog(itemInfo, monitorParams);
        }
    }


    private static void upLog(ScreenItemInfo screenItemInfo, Map<String, Object> monitorParams) {
        monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                .classMethods("skuRecommendInChat")
                .businessData(monitorParams)
                .orderId(screenItemInfo.getScreenRecordId().toString())
                .diagId(screenItemInfo.getScreenItemId().toString())
                .traceId(PfinderContext.getInstance().traceId())
                .userPin(screenItemInfo.getPin())
                .businessQuota(ScreenRecordConstant.BUSITAGMONITOR_BUSINESSQUOTA_SKUDETAIL_ADDMESSAGE).level("1").build());
    }


    @Override
    public SkuRecommendInChatDto skuRecommendInChatQX(SkuRecommendInChatParam chatParam) {
        Map<String, Object> monitorParams = new HashMap<>();
        monitorParams.put("chatParam", chatParam);
        monitorParams.put("streamChatId", chatParam.getStreamChatId());
        //如果提取内容没有产品名，则返回空
        if (CollectionUtil.isEmpty(chatParam.getSh_product_name())) {
            log.info("ScreenToolClientServiceImpl.skuRecommendInChatQX chatParam sh_product_name is null!");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo itemInfo = screenItemInfoCacheService.getByRecordIdFromCache(chatParam.getPin(), chatParam.getScreenRecordId());
        if (Objects.isNull(itemInfo)) {
            log.info("ScreenToolClientServiceImpl.skuRecommendInChatQX ScreenItemInfo not found!");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(chatParam.getScreenRecordId());
        param.setUserPin(chatParam.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (Objects.isNull(screenRecord)) {
            log.info("ScreenToolClientServiceImpl.skuRecommendInChatQX screenRecord not found!");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            final JSONObject config = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "qixie_shop_assistant_config", JSONObject.class, null);
            if (CollectionUtil.isEmpty(config.getJSONArray("qixie_shop_assistant_knowledgeIds"))) {
                log.error("ScreenToolClientServiceImpl.skuRecommendInChatQX | 查询知识库ID为配置");
            }
            //拼接userQuery
            String bizCode = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);
            ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
            String querySkuId = null;

            Future<Map<String, Object>> querySameSkuFuture = null;
            //1 商详场景，查询同品商品及说明书信息，query词场景下不走这里
            if (chatbotUrlBizEnum != null && ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode().equals(chatbotUrlBizEnum.getCode())) {
                querySkuId = ScreenRecordUtil.getSkuIdFromUrl(screenRecord);
                if (StringUtil.isNotEmpty(querySkuId)) {
                    String skuId = querySkuId;
                    final FrontCallable<Map<String, Object>> querySkuCallable = FrontCallable.get(() -> getQuerySkuForQx(skuId));
                    querySameSkuFuture = streamChatThreadPoolTaskExecutor.submit(querySkuCallable);
                }
            }
            //2 检索运营品 检索出3个sku，去除咨询品
            String userQuery = buildSkuValidateQuery(chatParam);
            final List<Long> knowledgeIds = config.getJSONArray("qixie_shop_assistant_knowledgeIds").toJavaList(Long.class);
            final JSONObject searchKnowledgeParam = config.getJSONObject("search_knowledge_param");
            Callable<Map<String, Object>> opSkuCallable = FrontCallable.get(() -> getOperationSkuInfoForQX(userQuery, chatParam, knowledgeIds, searchKnowledgeParam, monitorParams));
            Future<Map<String, Object>> opSkuFuture = streamChatThreadPoolTaskExecutor.submit(opSkuCallable);
            //3 主搜搜索品
            Map<String, Object> searchedSkusForQX = searchSkusForQX(chatParam, config.getString("search_sku_filt_type"), monitorParams);
            log.info("ScreenToolClientServiceImpl.skuRecommendInChatQX searchedSkusForQX：{}", JsonUtil.toJSONString(searchedSkusForQX));

            //大模型选品参数
            List<SkuRecommendLlmMatchParam> skuRecommendLlmMatchParams = new ArrayList<>();

            Map<String, Object> sameAndSamePageSkuInfoMap = null;
            if (StringUtil.isNotEmpty(querySkuId) && Objects.nonNull(querySameSkuFuture)) {
                sameAndSamePageSkuInfoMap = querySameSkuFuture.get();
                if (MapUtils.isNotEmpty(sameAndSamePageSkuInfoMap)) {
                    //1.放入当前sku和同品sku
                    skuRecommendLlmMatchParams.addAll(assemblySkuRecommendLlmMatchParam3(sameAndSamePageSkuInfoMap));
                }
            }

            //将主搜品和同品同页面品去重
            if (MapUtils.isNotEmpty(searchedSkusForQX) && MapUtils.isNotEmpty(sameAndSamePageSkuInfoMap)) {
                final Set<String> strings1 = sameAndSamePageSkuInfoMap.keySet();
                for (String string : strings1) {
                    searchedSkusForQX.remove(string);
                }
                log.info("ScreenToolClientServiceImpl.skuRecommendInChatQX 查询主搜品相关数据3，排除同品及同页面品后结果：{}", JsonUtil.toJSONString(searchedSkusForQX));
                //2.放入主搜搜索sku
                skuRecommendLlmMatchParams.addAll(assemblySkuRecommendLlmMatchParam3(searchedSkusForQX));
            }


            final Map<String, Object> operationSkuKnowledge = opSkuFuture.get();
            log.info("ScreenToolClientServiceImpl.skuRecommendInChatQX 咨询品最终结果 | 查询运营品结果：{}", JSON.toJSONString(operationSkuKnowledge));
            if (MapUtils.isNotEmpty(operationSkuKnowledge)) {
                skuRecommendLlmMatchParams.addAll(assemblySkuRecommendLlmMatchParam3(operationSkuKnowledge));
            }

            //将当前商品、同品、主搜品，交给大模型选品
            List<String> matchSkus = llmChooseMatchSkus(userQuery, skuRecommendLlmMatchParams, config.getJSONObject("choose_sku_shanheConfig"), monitorParams);
            //如果选品为空，则兜底使用主搜商品
            final Set<String> mainSearchSkuIds = searchedSkusForQX.keySet();
            if (CollectionUtil.isEmpty(matchSkus)) {
                matchSkus = new ArrayList<>(mainSearchSkuIds);
                log.info("ScreenToolClientServiceImpl.skuRecommendInChatQX 大模型选品3，无数据，使用主搜数据,matchSkus：{}", JsonUtil.toJSONString(matchSkus));
            }

            List<JSONObject> qiXieParam = new ArrayList<>();
            Map<String, String> qiXieSkuData = new HashMap<>();

            String needsStr = getNeedsStr(chatParam);

            List<String> resultSkuIds = new ArrayList<>();
            //1.1整合数据，组装咨询品数据
            //如果模型选品包含用户咨询的SKU，补充SKU的好评率
            Object currentSku = null;
            if (StringUtil.isNotEmpty(querySkuId) && matchSkus.contains(querySkuId) && MapUtils.isNotEmpty(sameAndSamePageSkuInfoMap)) {
                currentSku = sameAndSamePageSkuInfoMap.get(querySkuId);
                if (Objects.nonNull(currentSku)) {
                    matchSkus.remove(querySkuId);
                    resultSkuIds.add(querySkuId);
                    qiXieParam.add(assemblyNoConstructSkuContext(currentSku, needsStr, "A类"));
                }
            }
            log.info("ScreenToolClientServiceImpl.skuRecommendInChatQX 咨询品最终结果：{}", JsonUtil.toJSONString(currentSku));

            //运营品数据
            for (String sku : matchSkus) {
                if (operationSkuKnowledge.containsKey(sku)) {
                    final Object object = operationSkuKnowledge.get(sku);
                    //1.2运营品数据
                    JSONObject operationSkuContent = assemblyNoConstructSkuContext(object, null, "B类");
                    matchSkus.remove(sku);
                    resultSkuIds.add(sku);
                    qiXieParam.add(operationSkuContent);
                    break;
                }
            }

            // 1.3 主搜品数据
            final List<String> list = new ArrayList<>(mainSearchSkuIds);
            list.removeAll(resultSkuIds);

            //确保resultSkuIds最终有3个SKU
            int remaining = 3 - resultSkuIds.size();
            if (remaining > 0 && !list.isEmpty()) {
                int toIndex = Math.min(remaining, list.size());
                final List<String> subMainSearchSkuIds = list.subList(0, toIndex);
                resultSkuIds.addAll(subMainSearchSkuIds);
                log.info("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX 搜索品最终结果：{}", JsonUtil.toJSONString(subMainSearchSkuIds));
                final JSONObject jsonObject = buildRecommendTextParam(subMainSearchSkuIds);
                if (Objects.nonNull(jsonObject)) {
                    qiXieParam.add(jsonObject);
                }
            }

            String qiXieSkudataStr = JSON.toJSONString(qiXieParam);
            qiXieSkudataStr = JSON.toJSONString(qiXieSkudataStr, SerializerFeature.WriteNonStringKeyAsString, SerializerFeature.BrowserSecure);
            qiXieSkuData.put("nutrition_skudata", qiXieSkudataStr);

            log.info("ScreenToolClientServiceImpl.skuRecommendInChatQX | resultSkuIds:{}", JSON.toJSONString(resultSkuIds));

            SkuRecommendInChatDto resultDto = new SkuRecommendInChatDto();
            resultDto.setStreamChatId(chatParam.getStreamChatId());
            resultDto.setPromptParams(qiXieSkuData);
            resultDto.setSku_id_list(resultSkuIds);
            monitorParams.put("recommendResult", resultDto);
            return resultDto;
        } catch (Exception e) {
            monitorParams.put("skuRecommendInChatError", true);
            monitorParams.put("skuRecommendInChatErrorMsg", e.getMessage());
            log.error("ScreenToolClientServiceImpl.skuRecommendInChatQX exception:", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        } finally {
            upLog(itemInfo, monitorParams);
        }
    }

    private JSONObject buildRecommendTextParam(List<String> searchSkus) {
        final Map<String, Object> skuIdKnowledge = getSkuIdKnowledge(searchSkus);

        JSONObject jsonObject1 = new JSONObject();

        List<Object> result = new ArrayList<>();
        for (String skus : searchSkus) {
            final Object o = skuIdKnowledge.get(skus);
            if (Objects.nonNull(o)) {
                result.add(o);
            }
        }
        log.info("ScreenToolClientServiceImpl -> buildRecommendTextParam | C类：{}", JsonUtil.toJSONString(result));
        if (CollectionUtil.isEmpty(result)) {
            return null;
        }
        jsonObject1.put("C类", result);
        return jsonObject1;
    }

    private List<JdSearchSkuInfo> searchSku(String key, String filt_type, String expression_key, String user_pin, String sort_type, String pagesize, Map<String, Object> monitorParams) {
        StringBuilder requestUrl = new StringBuilder(jdSearchUrlTemplate);
        if (StringUtil.isNotEmpty(key)) {
            requestUrl.append("&key=");
            requestUrl.append(key);
        }
        if (StringUtil.isNotEmpty(filt_type)) {
            requestUrl.append("&filt_type=");
            requestUrl.append(filt_type);
        }
        if (StringUtil.isNotEmpty(expression_key)) {
            requestUrl.append("&expression_key=");
            requestUrl.append(expression_key);
        }
        if (StringUtil.isNotEmpty(user_pin)) {
            requestUrl.append("&user_pin=");
            requestUrl.append(user_pin);
        }
        if (StringUtil.isNotEmpty(sort_type)) {
            requestUrl.append("&sort_type=");
            requestUrl.append(sort_type);
        }
        if (StringUtil.isNotEmpty(pagesize)) {
            requestUrl.append("&pagesize=");
            requestUrl.append(pagesize);
        }
        log.info("ScreenToolClientServiceImpl.searchSku requestUrl:{}", requestUrl);
        monitorParams.put("searchSkuUrl", requestUrl.toString());
        String searchResult = HttpUtil.getForEntity(requestUrl.toString(), null);
        log.info("ScreenToolClientServiceImpl.searchSku searchResult:{}", searchResult);
        if (StringUtil.isNotEmpty(searchResult)) {
            JSONObject jsonObject = JsonUtil.parseObject(searchResult);
            if (jsonObject.containsKey("Paragraph")) {
                List<JSONObject> paragraphs = JsonUtil.parseArray(jsonObject.getString("Paragraph"), JSONObject.class);
                if (CollectionUtil.isNotEmpty(paragraphs)) {
                    List<JdSearchSkuInfo> result = new ArrayList<>();
                    for (JSONObject paragraph : paragraphs) {
                        result.add(convertToJdSearchSkuInfo(paragraph));
                    }
                    monitorParams.put("searchSkuResult", result);
                    return result;
                }
            }
        }
        return Lists.emptyList();
    }

    private JdSearchSkuInfo convertToJdSearchSkuInfo(JSONObject paragraph) {
        JdSearchSkuInfo skuInfo = new JdSearchSkuInfo();
        JSONObject content = paragraph.getJSONObject("Content");
        if (content != null) {
            if (content.containsKey("imageurl")) {
                skuInfo.setImageurl(content.getString("imageurl"));
            }
            if (content.containsKey("warename")) {
                skuInfo.setWarename(content.getString("warename"));
            }
        }
        if (paragraph.containsKey("catid")) {
            skuInfo.setCatid(paragraph.getString("catid"));
        }
        if (paragraph.containsKey("cid1")) {
            skuInfo.setCid1(paragraph.getString("cid1"));
        }
        if (paragraph.containsKey("cid2")) {
            skuInfo.setCid1(paragraph.getString("cid2"));
        }
        JSONObject searchInfo = paragraph.getJSONObject("search_info");
        if (searchInfo != null) {
            skuInfo.setSkuid(searchInfo.getString("skuid"));
        }
        if (paragraph.containsKey("commentcount_fuzzy")) {
            skuInfo.setCommentcount_fuzzy(paragraph.getString("commentcount_fuzzy"));
        }
        if (paragraph.containsKey("good")) {
            skuInfo.setGood(paragraph.getString("good"));
        }
        return skuInfo;
    }

    private String buildSkuValidateQuery(SkuRecommendInChatParam chatParam) {
        StringBuilder query = new StringBuilder();
        if (CollectionUtil.isNotEmpty(chatParam.getSh_product_name())) {
            query.append("产品名：");
            query.append(String.join(",", chatParam.getSh_product_name()));
            query.append(";");
        }
        if (CollectionUtil.isNotEmpty(chatParam.getExcluded_product())) {
            query.append("否定产品：");
            query.append(String.join(",", chatParam.getExcluded_product()));
            query.append(";");
        }
        if (CollectionUtil.isNotEmpty(chatParam.getTarget_user())) {
            query.append("适用人群：");
            query.append(String.join(",", chatParam.getTarget_user()));
            query.append(";");
        }
        if (CollectionUtil.isNotEmpty(chatParam.getExcluded_user())) {
            query.append("否定人群：");
            query.append(String.join(",", chatParam.getExcluded_user()));
            query.append(";");
        }
        if (CollectionUtil.isNotEmpty(chatParam.getProduct_benefits())) {
            query.append("功效：");
            query.append(String.join(",", chatParam.getProduct_benefits()));
            query.append(";");
        }
        if (CollectionUtil.isNotEmpty(chatParam.getExcluded_benefits())) {
            query.append("否定功效：");
            query.append(String.join(",", chatParam.getExcluded_benefits()));
            query.append(";");
        }
        if (CollectionUtil.isNotEmpty(chatParam.getIndicated_conditions())) {
            query.append("适应症疾病：");
            query.append(String.join(",", chatParam.getIndicated_conditions()));
            query.append(";");
        }
        if (CollectionUtil.isNotEmpty(chatParam.getIndicated_symptoms())) {
            query.append("适应症症状：");
            query.append(String.join(",", chatParam.getIndicated_symptoms()));
            query.append(";");
        }
        if (CollectionUtil.isNotEmpty(chatParam.getProduct_brand())) {
            query.append("品牌：");
            query.append(String.join(",", chatParam.getProduct_brand()));
            query.append(";");
        }
        if (CollectionUtil.isNotEmpty(chatParam.getExcluded_brands())) {
            query.append("否定品牌：");
            query.append(String.join(",", chatParam.getExcluded_brands()));
            query.append(";");
        }
        return query.toString();
    }

    private List<SkuRecommendLlmMatchParam> assemblySkuRecommendLlmMatchParam(List<SkuKnowledgeBaseDto> skuInfos, JSONObject cidInfoMap) {
        List<SkuRecommendLlmMatchParam> skuMatchParams = new ArrayList<>();
        for (SkuKnowledgeBaseDto sku : skuInfos) {
            SkuRecommendLlmMatchParam skuMatchParam = new SkuRecommendLlmMatchParam();
            skuMatchParam.setSkuid(sku.getSkuId().toString());
            StringBuilder skuInfo = new StringBuilder();
            if (StringUtil.isNotEmpty(sku.getProductName())) {
                skuInfo.append("产品名：");
                skuInfo.append(sku.getProductName());
                skuInfo.append(";");
            }
            // 适宜人群
            if (StringUtil.isNotBlank(sku.getProductSuitablePeople())) {
                skuInfo.append("适用人群：");
                skuInfo.append(sku.getProductSuitablePeople());
                skuInfo.append(";");
            }
            // 功效
            if (StringUtil.isNotBlank(sku.getProductFunction())) {
                skuInfo.append("功效：");
                skuInfo.append(sku.getProductFunction());
                skuInfo.append(";");
            }
            if (Objects.nonNull(cidInfoMap) && !cidInfoMap.isEmpty()) {
                //二级类目
                if (StringUtil.isNotBlank(sku.getCid2()) && cidInfoMap.containsKey(sku.getCid2())) {
                    skuInfo.append("二级类目：");
                    skuInfo.append(cidInfoMap.getString(sku.getCid2()));

                    skuInfo.append(";");
                }
                //三级类目
                if (StringUtil.isNotBlank(sku.getCatid()) && cidInfoMap.containsKey(sku.getCatid())) {
                    skuInfo.append("三级类目：");
                    skuInfo.append(cidInfoMap.getString(sku.getCatid()));
                    skuInfo.append(";");
                }
            }
            if (StringUtil.isNotBlank(sku.getSkuName())) {
                skuInfo.append("商品名称：");
                skuInfo.append(sku.getSkuName());
                skuInfo.append(";");
            }
            skuMatchParam.setProductInformation(skuInfo.toString());
            skuMatchParams.add(skuMatchParam);
        }
        return skuMatchParams;
    }

    private List<SkuRecommendLlmMatchParam> assemblySkuRecommendLlmMatchParam2(JSONObject jsonObject) {
        List<SkuRecommendLlmMatchParam> skuMatchParams = new ArrayList<>();

        final Set<Map.Entry<String, Object>> entries = jsonObject.entrySet();
        for (Map.Entry<String, Object> entry : entries) {
            SkuRecommendLlmMatchParam skuMatchParam = new SkuRecommendLlmMatchParam();
            skuMatchParam.setSkuid(entry.getKey());
            skuMatchParam.setProductInformation(JSON.toJSONString(entry.getValue()));
            skuMatchParams.add(skuMatchParam);
        }
        return skuMatchParams;
    }

    private List<SkuRecommendLlmMatchParam> assemblySkuRecommendLlmMatchParam3(Map<String, Object> skuInfoMap) {
        List<SkuRecommendLlmMatchParam> skuMatchParams = new ArrayList<>();
        for (Map.Entry<String, Object> entry : skuInfoMap.entrySet()) {
            SkuRecommendLlmMatchParam skuMatchParam = new SkuRecommendLlmMatchParam();
            skuMatchParam.setSkuid(entry.getKey());
            skuMatchParam.setProductInformation(JSON.toJSONString(entry.getValue()));
            skuMatchParams.add(skuMatchParam);
        }
        return skuMatchParams;
    }

    private void convertToSkuKnowledgeBaseDto(Map<String, Object> knowledgeInfo, SkuKnowledgeBaseDto baseDto) {
        if (Objects.isNull(baseDto)) {
            baseDto = new SkuKnowledgeBaseDto();
        }
        baseDto.setSkuId(Long.valueOf(knowledgeInfo.getOrDefault("skuId", null).toString()));
        baseDto.setProductName((String) knowledgeInfo.getOrDefault("productName", ""));
        baseDto.setProductBrandName((String) knowledgeInfo.getOrDefault("productBrandName", ""));
        baseDto.setProductSpec((String) knowledgeInfo.getOrDefault("productSpec", ""));
        baseDto.setProductDomesticImported((String) knowledgeInfo.getOrDefault("productDomesticImported", ""));
        baseDto.setProductDosage((String) knowledgeInfo.getOrDefault("productDosage", ""));
        baseDto.setProductFunction((String) knowledgeInfo.getOrDefault("productFunction", ""));
        baseDto.setProductElement((String) knowledgeInfo.getOrDefault("productElement", ""));
        baseDto.setProductSuitablePeople((String) knowledgeInfo.getOrDefault("productSuitablePeople", ""));
        baseDto.setProductNotSuitablePeople((String) knowledgeInfo.getOrDefault("productNotSuitablePeople", ""));
        baseDto.setProductMaterials((String) knowledgeInfo.getOrDefault("productMaterials", ""));
        baseDto.setProductExcipients((String) knowledgeInfo.getOrDefault("productExcipients", ""));
        baseDto.setProductNotice((String) knowledgeInfo.getOrDefault("productNotice", ""));
        baseDto.setProductStorage((String) knowledgeInfo.getOrDefault("productStorage", ""));
        baseDto.setProductAllergy((String) knowledgeInfo.getOrDefault("productAllergy", ""));
        baseDto.setProductSelling((String) knowledgeInfo.getOrDefault("productSelling", ""));
        baseDto.setProductApprovalNo((String) knowledgeInfo.getOrDefault("productApprovalNo", ""));
        baseDto.setProductShelfLife((String) knowledgeInfo.getOrDefault("productShelfLife", ""));
        baseDto.setExtendsInfo((String) knowledgeInfo.getOrDefault("extendsInfo", ""));
        if (knowledgeInfo.containsKey("knowledgeSkuId")) {
            baseDto.setKnowledgeSkuId(Long.valueOf(knowledgeInfo.getOrDefault("knowledgeSkuId", null).toString())); // 默认值为0L
        }
        baseDto.setProductFeatures((String) knowledgeInfo.getOrDefault("productFeatures", ""));
        baseDto.setProductModel((String) knowledgeInfo.getOrDefault("productModel", ""));
        baseDto.setProductStructure((String) knowledgeInfo.getOrDefault("productStructure", ""));
    }

    private String buildCouponText(String pin, List<ProductInfo> skuInfos) {
        StringBuilder couponStr = new StringBuilder();
        ComponentCanUseCouponResult canUseCoupons = couponGeneralServiceRpc.findCanUseCoupons(pin, skuInfos);
        if (Objects.nonNull(canUseCoupons) && CollectionUtil.isNotEmpty(canUseCoupons.getSkuCanUseCouponList())) {
            SkuCanUseCoupon skuCanUseCoupon = canUseCoupons.getSkuCanUseCouponList().get(0);
            if (CollectionUtil.isNotEmpty(skuCanUseCoupon.getComponentCouponList())) {
                CanUseCoupon coupon = skuCanUseCoupon.getComponentCouponList().get(0);
                int couponStyle = coupon.getCouponStyle();
                if (0 == couponStyle) {
                    couponStr.append("满");
                    couponStr.append(coupon.getQuota().stripTrailingZeros().toPlainString());
                    couponStr.append("减");
                    couponStr.append(coupon.getParValue().stripTrailingZeros().toPlainString());
                }
                if (3 == couponStyle || 28 == couponStyle) {
                    Map<String, String> batchExtMap = coupon.getBatchExtMap();
                    String discountDesc1 = coupon.getDiscountDesc();
                    DiscountInfo discountInfo = null;
                    if (StringUtil.isNotBlank(discountDesc1)) {
                        try {
                            discountInfo = JsonUtil.parseObject(discountDesc1, DiscountInfo.class);
                        } catch (Exception e) {
                            log.error("ScreenToolClientServiceImpl[buildCouponText] error:", e);
                        }
                    }
                    if (3 == couponStyle) {
                        String s = batchExtMap.get("19");
                        JSONObject jsonObject = JsonUtil.parseObject(s);
                        if (Objects.nonNull(jsonObject)) {
                            discountInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject), DiscountInfo.class);
                        }
                        if (discountInfo != null) {
                            DiscountItem discountItem = discountInfo.getInfo().stream().findFirst().orElse(null);
                            if (discountItem != null) {
                                couponStr.append("满");
                                couponStr.append(discountItem.getQuota().stripTrailingZeros().toPlainString());
                                couponStr.append("享");
                                couponStr.append(discountItem.getDiscount().multiply(new BigDecimal(10)).stripTrailingZeros().toPlainString());
                                couponStr.append("折");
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
                                couponStr.append("每满");
                                couponStr.append(discountItem.getQuota().stripTrailingZeros().toPlainString());
                                couponStr.append("减");
                                couponStr.append(discountItem.getDiscount().multiply(new BigDecimal(10)).stripTrailingZeros().toPlainString());
                            }
                        }
                    }
                }
            }
        }
        log.info("ScreenToolClientServiceImpl.skuRecommendInChat 优惠券：{}", couponStr);
        return couponStr.toString();
    }

    private List<SkuKnowledgeBaseDto> getQuerySku(String querySkuId, Set<String> querySkuIds) {
        log.info("ScreenToolClientServiceImpl.getQuerySku 查询咨询品相关数据1，开始入参querySkuId:{}", querySkuId);
        querySkuIds.add(querySkuId);
        Map<String, List<String>> mapResult = mapRpcWrapperRpc.querySkuIdOnShelvesFromColorSize(RxClientUtil.getNhpClientInfo(), querySkuIds, MapIdType.CHILDREN_GET_ALL);
        log.info("ScreenToolClientServiceImpl.getQuerySku 查询咨询品相关数据3，同页面品接口原始返回结果：{}", JsonUtil.toJSONString(mapResult));
        if (Objects.nonNull(mapResult) && !mapResult.isEmpty()) {
            List<String> skuIds = mapResult.values().stream().filter(Objects::nonNull).flatMap(List::stream).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(skuIds)) {
                querySkuIds.addAll(skuIds);
            }
        }
        log.info("ScreenToolClientServiceImpl.getQuerySku 查询咨询品相关数据4，同页面品排重同品后skuIds：{}", JsonUtil.toJSONString(querySkuIds));
        List<SkuKnowledgeBaseDto> querySkus = new ArrayList<>();
        Map<String, ProductInfo> productInfoMap = browseHistoryApiRpc.getProductInfoBySkuId(new ArrayList<>(querySkuIds));
        log.info("ScreenToolClientServiceImpl.getQuerySku 查询咨询品相关数据5，查询商品数据结果：{}", JsonUtil.toJSONString(productInfoMap));
        if (Objects.nonNull(productInfoMap) && !productInfoMap.isEmpty()) {
            ProductInfo productInfo;
            for (String skuId : productInfoMap.keySet()) {
                productInfo = productInfoMap.get(skuId);
                //下架不返回
                if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                    continue;
                }
                KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
                queryParam.setScene("nourishment");
                queryParam.setSkuId(Long.parseLong(skuId));
                Map<String, Object> skuInfo = knowledgeBaseInfoClientRpc.searchFromBaseKnowledge(queryParam);
                if (Objects.nonNull(skuInfo) && !skuInfo.isEmpty()) {
                    SkuKnowledgeBaseDto baseDto = new SkuKnowledgeBaseDto();
                    baseDto.setSkuName(productInfo.getSkuName());
                    baseDto.setCid1(productInfo.getCid1().toString());
                    baseDto.setCid2(productInfo.getCid2().toString());
                    baseDto.setCatid(productInfo.getCatid().toString());
                    convertToSkuKnowledgeBaseDto(skuInfo, baseDto);
                    if (StringUtil.isEmpty(baseDto.getSkuName())) {
                        baseDto.setSkuName(productInfo.getSkuName());
                    }
                    querySkus.add(baseDto);
                }
            }
        }
        log.info("ScreenToolClientServiceImpl.getQuerySku 查询咨询品相关数据6，同页面品相关数据最终结果：{}", JsonUtil.toJSONString(querySkus));
        return querySkus;
    }


    private Map<String, Object> getQuerySkuForQx(String querySkuId) {
        log.info("ScreenToolClientServiceImpl.getQuerySkuForQx 查询咨询品相关数据1，开始入参querySkuId:{}", querySkuId);
        Set<String> allSkuIds = new HashSet<>();
        //加入咨询品
        allSkuIds.add(querySkuId);
        //先查询同品组skuIds
        KnowledgeBaseQueryParam groupQueryParam = new KnowledgeBaseQueryParam();
        groupQueryParam.setScene("nourishment");
        groupQueryParam.setSkuId(Long.valueOf(querySkuId));
        List<String> groupSkuIds = knowledgeBaseInfoClientRpc.searchSameGroupSkuIds(groupQueryParam);
        if (CollectionUtil.isNotEmpty(groupSkuIds)) {
            //加入同品
            allSkuIds.addAll(groupSkuIds);
        }
        log.info("ScreenToolClientServiceImpl.getQuerySkuForQx 查询咨询品相关数据2，同品skuIds:{}", JsonUtil.toJSONString(groupSkuIds));
        Map<String, List<String>> mapResult = mapRpcWrapperRpc.querySkuIdOnShelvesFromColorSize(RxClientUtil.getNhpClientInfo(), Collections.singleton(querySkuId), MapIdType.CHILDREN_GET_ALL);
        log.info("ScreenToolClientServiceImpl.getQuerySkuForQx 查询咨询品相关数据3，同页面品接口原始返回结果：{}", JsonUtil.toJSONString(mapResult));
        if (Objects.nonNull(mapResult) && !mapResult.isEmpty()) {
            List<String> skuIds = mapResult.values().stream().filter(Objects::nonNull).flatMap(List::stream).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(skuIds)) {
                //加入同页面品
                allSkuIds.addAll(skuIds);
            }
        }
        final Map<String, Object> skuIdKnowledge = getSkuIdKnowledge(new ArrayList<>(allSkuIds));

        log.info("ScreenToolClientServiceImpl.getQuerySkuForQx 查询咨询品相关数据6，同页面品相关数据最终结果skuIds：{}", JsonUtil.toJSONString(allSkuIds));
        log.info("ScreenToolClientServiceImpl.getQuerySkuForQx 查询咨询品相关数据6，同页面品相关数据最终结果：{}", JsonUtil.toJSONString(skuIdKnowledge));
        return skuIdKnowledge;
    }

    private Map<String, Object> searchSkusForQX(SkuRecommendInChatParam chatParam, String filt_type, Map<String, Object> monitorParams) {
        log.info("ScreenToolClientServiceImpl.searchSkusForQX 查询主搜品相关数据1");
        String pagesize = "10";
        JSONObject skuRecommendInChatConfig = getSkuRecommendInChatConfig();
        if (Objects.nonNull(skuRecommendInChatConfig) && skuRecommendInChatConfig.containsKey("jdSearchPageSize")) {
            pagesize = skuRecommendInChatConfig.getString("jdSearchPageSize");
        }
        //优先级：产品>人群>功效 > 症状 > 疾病，取2个字段，每个字段取1个值
        int maxKeySize = 1;
        List<String> keywords = new ArrayList<>();
        keywords.addAll(chatParam.getSh_product_name());
        if (CollectionUtil.isNotEmpty(chatParam.getTarget_user())) {
            keywords.addAll(chatParam.getTarget_user());
            maxKeySize--;
        }
        if (maxKeySize > 0 && CollectionUtil.isNotEmpty(chatParam.getProduct_benefits())) {
            keywords.addAll(chatParam.getProduct_benefits());
            maxKeySize--;
        }
        if (maxKeySize > 0 && CollectionUtil.isNotEmpty(chatParam.getIndicated_symptoms())) {
            keywords.addAll(chatParam.getIndicated_symptoms());
            maxKeySize--;
        }
        if (maxKeySize > 0 && CollectionUtil.isNotEmpty(chatParam.getIndicated_conditions())) {
            keywords.addAll(chatParam.getIndicated_conditions());
        }
        String sort_type = "sort_default";
        List<JdSearchSkuInfo> jdSearchSkuInfos = searchSku(String.join("|", keywords), filt_type, null, chatParam.getPin(), sort_type, pagesize, monitorParams);
        log.info("ScreenToolClientServiceImpl -> searchSkusForQX | jdSearchSkuInfos:{}", JSON.toJSONString(jdSearchSkuInfos));
        if (CollectionUtil.isEmpty(jdSearchSkuInfos)) {
            return new HashMap<>();
        }

        jdSearchSkuInfos = jdSearchSkuInfos.subList(0, Math.min(jdSearchSkuInfos.size(), 10));
        List<String> skuIds = jdSearchSkuInfos.stream().map(JdSearchSkuInfo::getSkuid).collect(Collectors.toList());
        final Map<String, Object> skuIdKnowledge = getSkuIdKnowledge(skuIds);
        log.info("ScreenToolClientServiceImpl.searchSkusForQX 查询主搜品相关数据2 skuIds，搜索结果：{}", JsonUtil.toJSONString(skuIds));
        log.info("ScreenToolClientServiceImpl.searchSkusForQX 查询主搜品相关数据2，搜索结果：{}", JsonUtil.toJSONString(skuIdKnowledge));
        return skuIdKnowledge;
    }

    private Map<String, Object> getSkuIdKnowledge(List<String> skuIds) {

        Map<String, ProductInfo> productInfoMap = browseHistoryApiRpc.getProductInfoBySkuId(skuIds);

        Map<String, Object> results = new HashMap<>();
        for (String skuId : skuIds) {
            if (!productInfoMap.containsKey(skuId)) {
                continue;
            }
            final ProductInfo productInfo = productInfoMap.get(skuId);
            //下架不返回
            if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                continue;
            }

            KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
            queryParam.setScene("nourishment");
            queryParam.setSkuId(Long.parseLong(skuId));
            Map<String, Object> skuInfo = knowledgeBaseInfoClientRpc.searchFromBaseKnowledge(queryParam);
            if (MapUtils.isNotEmpty(skuInfo)) {
                if (Objects.nonNull(skuInfo.get("skuId"))) {
                    results.put(String.valueOf(skuInfo.get("skuId")), skuInfo);
                    continue;
                }
            }
            //查询算法接口
            final KnowledgeBaseQueryParam knowledgeBaseQueryParam = new KnowledgeBaseQueryParam();
            knowledgeBaseQueryParam.setSkuId(Long.valueOf(skuId));
            final Map<String, Object> stringObjectMap = knowledgeBaseInfoClientRpc.searchSkuRawKnowledge(knowledgeBaseQueryParam);
            if (MapUtils.isNotEmpty(stringObjectMap)) {
                results.put(skuId, stringObjectMap);
                continue;
            }

            //如果前面两者都查不到，提取商品名作为参考信息
            results.put(skuId, productInfo.getSkuName());
        }
        return results;
    }


    public List<Long> filterMissingSkuIds(List<Long> skuIds, List<SkuKnowledgeBaseDto> knowledgeBaseBySkuIds) {
        // 将查询结果中的 SKU ID 提取到一个 Set 中
        Set<Long> foundSkuIds = knowledgeBaseBySkuIds.stream().map(SkuKnowledgeBaseDto::getSkuId) // 假设 SkuKnowledgeBaseDto 有一个 getSkuId() 方法
                .collect(Collectors.toSet());

        // 过滤出不在查询结果中的 SKU ID
        return skuIds.stream().filter(skuId -> !foundSkuIds.contains(skuId)).collect(Collectors.toList());
    }

    private List<String> llmChooseMatchSkus(String userQuery, List<SkuRecommendLlmMatchParam> skuRecommendLlmMatchParams, JSONObject shanHeConfig, Map<String, Object> monitorParams) {
        List<String> llmMatchSkuIds = new ArrayList<>();
        log.info("ScreenToolClientServiceImpl llmChooseMatchSkus 大模型选品1，入参userQuery:{},skuRecommendLlmMatchParams:{}", userQuery, JsonUtil.toJSONString(skuRecommendLlmMatchParams));
        try {
            JSONObject skuRecommendInChatConfig = getSkuRecommendInChatConfig();
            Integer timeOutSec = 2500;
            if (Objects.nonNull(skuRecommendInChatConfig) && skuRecommendInChatConfig.containsKey("llmChooseSkuTimeOutMilliSec")) {
                timeOutSec = skuRecommendInChatConfig.getInteger("llmChooseSkuTimeOutMilliSec");
            }
            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            streamChatThreadPoolTaskExecutor.submit(() -> {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                }
                //大模型找出符合商品
                ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
                completionsRequest.setAppId(488L);
                completionsRequest.setAppToken("BD8EACBAA64AE5FFA6074BD2556A77A0");
                if (Objects.nonNull(shanHeConfig)) {
                    completionsRequest.setAppId(shanHeConfig.getLong("appId"));
                    completionsRequest.setAppToken(shanHeConfig.getString("token"));
                }
                completionsRequest.setQuery(userQuery);
                Map<String, String> aiParams = new HashMap<>();
                aiParams.put("sku", JsonUtil.toJSONString(skuRecommendLlmMatchParams));
                completionsRequest.setUserInputs(aiParams);
                monitorParams.put("llmChooseMatchSkusParam", completionsRequest);
                ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
                monitorParams.put("llmChooseMatchSkusResult", completionsRequest);
                if (Objects.isNull(shanHeLlmCompletionsDto) || CollectionUtil.isEmpty(shanHeLlmCompletionsDto.getChoices())) {
                    log.info("ScreenToolClientServiceImpl llmChooseMatchSkus 大模型选品2，没返回结果");
                } else {
                    String msgContent = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                    Pattern pattern = Pattern.compile("```json\\s+(.*?)\\s+```", Pattern.DOTALL);
                    if (StringUtil.isNotEmpty(msgContent)) {
                        Matcher matcher = pattern.matcher(msgContent);
                        if (matcher.find()) {
                            // 提取JSON代码部分
                            msgContent = matcher.group(1);
                        }
                        JSONObject questionObj = JsonUtil.parseObject(msgContent);
                        if (questionObj.containsKey("skuid")) {
                            JSONArray questions = questionObj.getJSONArray("skuid");
                            for (Object question : questions) {
                                if (StringUtil.isNotBlank(question.toString()) && NumberUtil.isCreatable(question.toString())) {
                                    llmMatchSkuIds.add(question.toString());
                                }
                            }
                        }
                    }
                }
                monitorParams.put("llmChooseMatchSkuIds", llmMatchSkuIds);
                log.info("ScreenToolClientServiceImpl llmChooseMatchSkus 大模型选品2，选品结果：{}", JsonUtil.toJSONString(llmMatchSkuIds));
            }).get(timeOutSec, TimeUnit.MILLISECONDS);
        } catch (Exception ex) {
            monitorParams.put("isLlmChooseMatchSkusError", true);
            monitorParams.put("llmChooseMatchSkusError", ex.getMessage());
            log.info("ScreenToolClientServiceImpl llmChooseMatchSkus 大模型选品异常：", ex);
        }
        return llmMatchSkuIds;
    }

    private List<SkuKnowledgeBaseDto> getOperationSkuInfo(String searchContent, SkuRecommendInChatParam chatParam, Map<String, Object> monitorParams) {
        monitorParams.put("knowledgeSearchQuery", searchContent);
        List<SkuKnowledgeBaseDto> resultList = new ArrayList<>();
        if (StringUtil.isEmpty(searchContent)) {
            return resultList;
        }
        log.info("ScreenToolClientServiceImpl.getOperationSkuInfo 查询运营品相关数据1，searchContent：{}", searchContent);
        KnowledgeCellSearchParam searchParam = new KnowledgeCellSearchParam();
        searchParam.setMaxNums(5);
        searchParam.setMinScore(0.6);
        searchParam.setContent(searchContent);
        JSONObject skuRecommendInChatConfig = getSkuRecommendInChatConfig();
        if (Objects.nonNull(skuRecommendInChatConfig) && skuRecommendInChatConfig.containsKey("operationSkuSearchConfig")) {
            JSONObject skuSearchConfig = skuRecommendInChatConfig.getObject("operationSkuSearchConfig", JSONObject.class);
            if (Objects.nonNull(skuSearchConfig)) {
                if (skuSearchConfig.containsKey("skuCount")) {
                    searchParam.setMaxNums(skuSearchConfig.getInteger("skuCount"));
                }
                if (skuSearchConfig.containsKey("minScore")) {
                    searchParam.setMinScore(skuSearchConfig.getDouble("minScore"));
                }
            }
        }
        monitorParams.put("knowledgeSearchQuery", searchParam);
        List<SkuKnowledgeAndPoolInfoDTO> skuWithPoolInfoDTOS = knowledgeBaseInfoClientRpc.searchSkuKnowledgeAndOperaPoolInfo(searchParam);
        monitorParams.put("knowledgeSearchResult", skuWithPoolInfoDTOS);
        log.info("ScreenToolClientServiceImpl.getOperationSkuInfo 查询运营品相关数据2，知识库返回结果：{}", JsonUtil.toJSONString(skuWithPoolInfoDTOS));
        if (CollectionUtil.isNotEmpty(skuWithPoolInfoDTOS)) {
            skuWithPoolInfoDTOS = skuWithPoolInfoDTOS.stream().sorted(Comparator.comparing(k -> Optional.ofNullable(k.getOperaPoolInfoDTO()).map(OperaPoolInfoDTO::getPriority).orElse(Integer.MIN_VALUE), Comparator.reverseOrder())).collect(Collectors.toList());
            log.info("ScreenToolClientServiceImpl.getOperationSkuInfo 查询运营品相关数据3，运营池优先级排序后结果：{}", JsonUtil.toJSONString(skuWithPoolInfoDTOS));
            List<SkuKnowledgeBaseDto> knowledgeBaseBySkuIds = getKnowledgeBaseBySkuIds(skuWithPoolInfoDTOS.stream().map(SkuKnowledgeAndPoolInfoDTO::getSkuId).collect(Collectors.toList()));
            for (SkuKnowledgeAndPoolInfoDTO skuWithPoolInfoDTO : skuWithPoolInfoDTOS) {
                Optional<SkuKnowledgeBaseDto> baseDtoOpt = knowledgeBaseBySkuIds.stream().filter(k -> k.getSkuId().equals(skuWithPoolInfoDTO.getSkuId())).findFirst();
                if (!baseDtoOpt.isPresent()) {
                    continue;
                }
                SkuKnowledgeBaseDto baseDto = baseDtoOpt.get();
                baseDto.setLabel(skuWithPoolInfoDTO.getOperaPoolInfoDTO().getPoolLabel());
                String skuId = baseDto.getSkuId().toString();
                Map<String, ProductInfo> skuInfoMap = browseHistoryApiRpc.getProductInfoBySkuId(Collections.singletonList(skuId));
                if (Objects.nonNull(skuInfoMap) && skuInfoMap.containsKey(skuId)) {
                    if (StringUtil.isEmpty(baseDto.getSkuName())) {
                        baseDto.setSkuName(skuInfoMap.get(skuId).getSkuName());
                    }
                    ProductInfo productInfo = skuInfoMap.get(skuId);
                    //下架不返回
                    if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                        continue;
                    }
                    String operateSkuCouponStr = buildCouponText(chatParam.getPin(), Collections.singletonList(productInfo));
                    baseDto.setDiscountStr(operateSkuCouponStr);
                    resultList.add(baseDto);

                }
            }
        }
        log.info("ScreenToolClientServiceImpl.getOperationSkuInfo 查询运营品相关数据4，未过滤前结果：{}", JsonUtil.toJSONString(skuWithPoolInfoDTOS));
        return resultList;
    }


    private Map<String, Object> getOperationSkuInfoForQX(String searchContent, SkuRecommendInChatParam chatParam, List<Long> knowledgeIds, JSONObject searchKnowledgeParam, Map<String, Object> monitorParams) {
        log.info("ScreenToolClientServiceImpl.getOperationSkuInfoForQX 查询运营品相关数据1，searchContent：{}", searchContent);
        KnowledgeCellSearchParam searchParam = new KnowledgeCellSearchParam();
        searchParam.setMaxNums(5);
        searchParam.setMinScore(0.4);
        searchParam.setContent(searchContent);

        if (Objects.nonNull(searchKnowledgeParam)) {
            if (searchKnowledgeParam.containsKey("skuCount")) {
                searchParam.setMaxNums(searchKnowledgeParam.getInteger("skuCount"));
            }
            if (searchKnowledgeParam.containsKey("minScore")) {
                searchParam.setMinScore(searchKnowledgeParam.getDouble("minScore"));
            }
        }
        if (CollectionUtil.isNotEmpty(knowledgeIds)) {
            searchParam.setKnowledgeId(knowledgeIds.toArray(new Long[0]));
        }
        monitorParams.put("knowledgeSearchQuery", searchParam);
        List<SkuKnowledgeAndPoolInfoDTO> skuWithPoolInfoDTOS = knowledgeBaseInfoClientRpc.searchSkuKnowledgeAndOperaPoolInfo(searchParam);
        monitorParams.put("knowledgeSearchResult", skuWithPoolInfoDTOS);
        log.info("ScreenToolClientServiceImpl.getOperationSkuInfoForQX 查询运营品相关数据2，知识库返回结果：{}", JsonUtil.toJSONString(skuWithPoolInfoDTOS));

        if (CollectionUtil.isEmpty(skuWithPoolInfoDTOS)) {
            return new HashMap<>();
        }
        final List<String> collect = skuWithPoolInfoDTOS.stream().map(x -> String.valueOf(x.getSkuId())).collect(Collectors.toList());
        final Map<String, Object> skuIdKnowledge = getSkuIdKnowledge(collect);
        log.info("ScreenToolClientServiceImpl.getOperationSkuInfoForQX 查询运营品相关数据4，未过滤前结果：{}", JsonUtil.toJSONString(skuIdKnowledge));
        return skuIdKnowledge;
    }

    private String getSkuGoodRate(String querySkuId) {
        String goodRate = null;
        Long skuIdLong = Long.valueOf(querySkuId);
        Map<Long, Map> skuCommentSummarys = commentExportRpc.getCommentSummarys(Collections.singletonList(skuIdLong));
        if (Objects.nonNull(skuCommentSummarys) && skuCommentSummarys.containsKey(skuIdLong)) {
            Object goodRateObj = skuCommentSummarys.get(skuIdLong).get("goodRateShow");
            if (Objects.nonNull(goodRateObj)) {
                int goodRateShow = (int) goodRateObj;
                if (goodRateShow >= 99) {
                    goodRate = goodRateObj + "%";
                }
            }
        }
        log.info("ScreenToolClientServiceImpl.skuRecommendInChat skuId:{},好评率：{}", querySkuId, goodRate);
        return goodRate;
    }

    private String getNeedsStr(SkuRecommendInChatParam chatParam) {
        List<String> needsList = new ArrayList<>();
        needsList.addAll(chatParam.getSh_product_name());
        if (CollectionUtil.isNotEmpty(chatParam.getTarget_user())) {
            needsList.addAll(chatParam.getTarget_user());
        }
        if (CollectionUtil.isNotEmpty(chatParam.getProduct_benefits())) {
            needsList.addAll(chatParam.getProduct_benefits());
        }
        if (CollectionUtil.isNotEmpty(chatParam.getIndicated_symptoms())) {
            needsList.addAll(chatParam.getIndicated_symptoms());
        }
        if (CollectionUtil.isNotEmpty(chatParam.getIndicated_conditions())) {
            needsList.addAll(chatParam.getIndicated_conditions());
        }
        return String.join(",", needsList);
    }

    private String getNeedsStr(SkuRecommendInChatDto chatDto, SkuRecommendInChatParam chatParam) {
        List<String> needsList = new ArrayList<>();
        if (StringUtil.isNotEmpty(chatDto.getProductName())) {
            needsList.add(chatDto.getProductName());
        }
        if (StringUtil.isNotEmpty(chatDto.getTargetUser())) {
            needsList.add(chatDto.getTargetUser());
        }
        if (StringUtil.isNotEmpty(chatDto.getProductBenefits())) {
            needsList.add(chatDto.getProductBenefits());
        }
        if (CollectionUtil.isNotEmpty(needsList)) {
            return String.join(",", needsList);
        } else {
            return getNeedsStr(chatParam);
        }
    }

    private JSONObject assemblyNoConstructSkuContext(Object jsonObject, String needsStr, String type) {
        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put(type, jsonObject);
        log.info("ScreenToolClientServiceImpl -> assemblyNoConstructSkuContext | {}：{}", type, JSON.toJSONString(jsonObject1));
        return jsonObject1;
    }

    private Map<String, Object> assemblyQuerySkuContext(SkuKnowledgeBaseDto skuDto, String needsStr) {
        StringBuilder content = new StringBuilder();
        if (StringUtil.isNotEmpty(skuDto.getProductBrandName())) {
            content.append("brand_A：");
            content.append(skuDto.getProductBrandName());
            content.append(";");
        }
        if (StringUtil.isNotEmpty(skuDto.getProductName())) {
            content.append("productname_A：");
            content.append(skuDto.getProductName());
            content.append(";");
        } else {
            if (StringUtil.isNotEmpty(skuDto.getSkuName())) {
                content.append("productname_A：");
                content.append(skuDto.getSkuName());
                content.append(";");
            }
        }
        content.append("needs：");
        content.append(needsStr);
        content.append(";");
        if (StringUtil.isNotEmpty(skuDto.getProductFunction())) {
            content.append("efficacy_A：");
            content.append(skuDto.getProductFunction());
            content.append(";");
        }
        if (StringUtil.isNotEmpty(skuDto.getProductSelling())) {
            content.append("advantage_A：");
            content.append(skuDto.getProductSelling());
            content.append(";");
        }
        if (StringUtil.isNotEmpty(skuDto.getProductSuitablePeople())) {
            content.append("suitable_people_A：");
            content.append(skuDto.getProductSuitablePeople());
            content.append(";");
        }
        if (StringUtil.isNotEmpty(skuDto.getGoodRateShow())) {
            content.append("rating_A：");
            content.append(skuDto.getGoodRateShow());
            content.append(";");
        }
        if (content.length() > 0) {
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("A类", content.toString());
            return resultMap;
        }
        return null;
    }

    private Map<String, Object> assemblyOperationSkuContext(SkuKnowledgeBaseDto skuDto) {
        StringBuilder content = new StringBuilder();
        if (StringUtil.isNotEmpty(skuDto.getLabel())) {
            content.append("label_B：");
            content.append(skuDto.getLabel());
            content.append(";");
        }
        if (StringUtil.isNotEmpty(skuDto.getProductBrandName())) {
            content.append("brand_B：");
            content.append(skuDto.getProductBrandName());
            content.append(";");
        }
        if (StringUtil.isNotEmpty(skuDto.getProductName())) {
            content.append("productname_B：");
            content.append(skuDto.getProductName());
            content.append(";");
        } else {
            if (StringUtil.isNotEmpty(skuDto.getSkuName())) {
                content.append("productname_B：");
                content.append(skuDto.getSkuName());
                content.append(";");
            }
        }
        if (StringUtil.isNotEmpty(skuDto.getProductFunction())) {
            content.append("efficacy_B：");
            content.append(skuDto.getProductFunction());
            content.append(";");
        }
        if (StringUtil.isNotEmpty(skuDto.getProductSuitablePeople())) {
            content.append("suitable_people_B：");
            content.append(skuDto.getProductSuitablePeople());
            content.append(";");
        }
        if (StringUtil.isNotEmpty(skuDto.getProductSelling())) {
            content.append("advantage_B：");
            content.append(skuDto.getProductSelling());
            content.append(";");
        }
        if (StringUtil.isNotEmpty(skuDto.getDiscountStr())) {
            content.append("discount_B：");
            content.append(skuDto.getDiscountStr());
            content.append(";");
        }
        if (content.length() > 0) {
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("B类", content.toString());
            return resultMap;
        }
        return null;
    }

    private Map<String, Object> assemblySearchSkuContext(List<SkuKnowledgeBaseDto> skus, String needsStr) {
        if (CollectionUtil.isEmpty(skus)) {
            return null;
        }
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("needs", needsStr);
        List<Map<String, String>> skuMap = new ArrayList<>();
        paramsMap.put("sku_C", skuMap);
        //品牌: 白云山;产品名: 白云山赖氨酸耗牛软骨钙+VD;功效: 含钙，帮助骨骼健康、含维生素D3，促进钙吸收;适用人群: 青少年、成人、老年人"},{"skuid1": "品牌: 钙尔奇;产品名: 钙尔奇柠檬酸钙维生素D片;功效: 补充钙、维生素D,有助于骨骼健康，促进钙吸收。;适用人群:需要补充钙、维生素D3的孕妇、乳母
        for (int i = 0; i < skus.size(); i++) {
            SkuKnowledgeBaseDto baseDto = skus.get(i);
            Map<String, String> sku = new HashMap<>();
            StringBuilder skuText = new StringBuilder();
            if (StringUtil.isNotEmpty(baseDto.getProductBrandName())) {
                skuText.append("品牌：");
                skuText.append(baseDto.getProductBrandName());
                skuText.append(";");
            }
            if (StringUtil.isNotEmpty(baseDto.getProductName())) {
                skuText.append("产品名：");
                skuText.append(baseDto.getProductName());
                skuText.append(";");
            } else {
                if (StringUtil.isNotEmpty(baseDto.getSkuName())) {
                    skuText.append("产品名：");
                    skuText.append(baseDto.getSkuName());
                    skuText.append(";");
                }
            }
            if (StringUtil.isNotEmpty(baseDto.getProductFunction())) {
                skuText.append("功效：");
                skuText.append(baseDto.getProductFunction());
                skuText.append(";");
            }
            if (StringUtil.isNotEmpty(baseDto.getProductSuitablePeople())) {
                skuText.append("适用人群：");
                skuText.append(baseDto.getProductSuitablePeople());
                skuText.append(";");
            }
            sku.put("skuid" + (i + 1), skuText.toString());
            skuMap.add(sku);
        }
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("C类", paramsMap);
        return resultMap;
    }

    private SkuKnowledgeBaseDto convertToSkuKnowledgeBaseDto(KnowledgeNourishmentResultClientDTO clientDTO) {
        if (Objects.isNull(clientDTO)) {
            return null;
        }
        SkuKnowledgeBaseDto baseDto = new SkuKnowledgeBaseDto();
        BeanUtil.copyProperties(clientDTO, baseDto);
        return baseDto;
    }

    private List<SkuKnowledgeBaseDto> convertToSkuKnowledgeBaseDtos(List<KnowledgeNourishmentResultClientDTO> clientDTOs) {
        List<SkuKnowledgeBaseDto> resultList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(clientDTOs)) {
            for (KnowledgeNourishmentResultClientDTO clientDTO : clientDTOs) {
                SkuKnowledgeBaseDto baseDto = convertToSkuKnowledgeBaseDto(clientDTO);
                resultList.add(baseDto);
            }
        }
        return resultList;
    }

    private List<SkuKnowledgeBaseDto> getKnowledgeBaseBySkuIds(List<Long> skuIds) {
        SearchSkuKnowledgesParam knowledgesParam = new SearchSkuKnowledgesParam();
        knowledgesParam.setSkuIds(skuIds);
        knowledgesParam.setScene("nourishment");
        knowledgesParam.setSearchGroup(true);
        List<KnowledgeNourishmentResultClientDTO> knowledgeClientDTOS = knowledgeBaseInfoClientRpc.searchSkuKnowledges(knowledgesParam);
        return convertToSkuKnowledgeBaseDtos(knowledgeClientDTOS);
    }

    private JSONObject getSkuRecommendInChatConfig() {
        return duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "robot_skuRecommendInChat_config", JSONObject.class, null);
    }

    /**
     * {"ProductName": "鱼油", "TargetUser": "青少年", "ProductBenefits": "提高记忆力"}
     *
     * @param chatParam
     * @return
     */
    private void llmRewriteUserQuery(SkuRecommendInChatParam chatParam, SkuRecommendInChatDto resultDto, Map<String, Object> monitorParams) {
        log.info("ScreenToolClientServiceImpl llmRewriteUserQuery 大模型改写1，chatParam:{}", JsonUtil.toJSONString(chatParam));
        //大模型改写
        ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
        completionsRequest.setAppId(609L);
        completionsRequest.setAppToken("819E1582FE2868CFA2758B166C187218");
        //补充用户当轮query
        completionsRequest.setQuery(getUserMsg(chatParam.getChatHistoryMsgs(), chatParam));
        monitorParams.put("llmRewriteUserQuery", completionsRequest);
        ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
        monitorParams.put("llmRewriteUserQueryResult", shanHeLlmCompletionsDto);
        log.info("ScreenToolClientServiceImpl llmRewriteUserQuery 大模型改写2，shanHeLlmCompletionsDto:{}", JsonUtil.toJSONString(shanHeLlmCompletionsDto));
        if (Objects.isNull(shanHeLlmCompletionsDto) || CollectionUtil.isEmpty(shanHeLlmCompletionsDto.getChoices())) {
            log.info("ScreenToolClientServiceImpl llmChooseMatchSkus 大模型选品2，没返回结果");
        } else {
            String msgContent = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
            Pattern pattern = Pattern.compile("```json\\s+(.*?)\\s+```", Pattern.DOTALL);
            if (StringUtil.isNotEmpty(msgContent)) {
                Matcher matcher = pattern.matcher(msgContent);
                if (matcher.find()) {
                    // 提取JSON代码部分
                    msgContent = matcher.group(1);
                }
                JSONObject questionObj = JsonUtil.parseObject(msgContent);
                if (Objects.isNull(questionObj) || questionObj.isEmpty()) {
                    log.info("ScreenToolClientServiceImpl llmRewriteUserQuery 大模型改写3，改写为空", JsonUtil.toJSONString(shanHeLlmCompletionsDto));
                }
                if (questionObj.containsKey("ProductName")) {
                    resultDto.setProductName(questionObj.getString("ProductName"));
                }
                if (questionObj.containsKey("TargetUser")) {
                    resultDto.setTargetUser(questionObj.getString("TargetUser"));
                }
                if (questionObj.containsKey("ProductBenefits")) {
                    resultDto.setProductBenefits(questionObj.getString("ProductBenefits"));
                }
            }
        }
        log.info("ScreenToolClientServiceImpl llmRewriteUserQuery 大模型改写3，改写结果：{}", JsonUtil.toJSONString(shanHeLlmCompletionsDto));
    }

    private List<SkuKnowledgeBaseDto> searchAfterRewrite(SkuRecommendInChatParam chatParam, SkuRecommendInChatDto resultDto, Map<String, Object> monitorParams) {
        log.info("ScreenToolClientServiceImpl.SearchAfterRewrite 查询主搜品相关数据1");
        //类目白名单：cid1=27983 cid1=27546 cid2=9195 cid3=12178 cid3=12163
        String filt_type = "cid1,L27983M27983||L27546M27546[|]cid2,L9195M9195[|]catid,L12178M12178||L12163M12163";
        String pagesize = "10";
        JSONObject skuRecommendInChatConfig = getSkuRecommendInChatConfig();
        if (Objects.nonNull(skuRecommendInChatConfig) && skuRecommendInChatConfig.containsKey("jdSearchPageSize")) {
            pagesize = skuRecommendInChatConfig.getString("jdSearchPageSize");
        }

        StringBuilder keywords = new StringBuilder();
        if (StringUtil.isNotEmpty(resultDto.getProductName())) {
            keywords.append(resultDto.getProductName());
            keywords.append("|");
        }
        if (StringUtil.isNotEmpty(resultDto.getTargetUser())) {
            keywords.append(resultDto.getTargetUser());
            keywords.append("|");
        }
        if (StringUtil.isNotEmpty(resultDto.getProductBenefits())) {
            keywords.append(resultDto.getProductBenefits());
            keywords.append("|");
        }
        if (keywords.length() > 0) {
            keywords.deleteCharAt(keywords.length() - 1);
        }
        //使用算法兜底
        if (keywords.length() == 0) {
            //优先级：产品>人群>功效 > 症状 > 疾病，取2个字段，每个字段取1个值
            int maxKeySize = 1;
            List<String> keywordsList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(chatParam.getSh_product_name())) {
                keywordsList.addAll(chatParam.getSh_product_name());
            }
            if (CollectionUtil.isNotEmpty(chatParam.getTarget_user())) {
                keywordsList.addAll(chatParam.getTarget_user());
                maxKeySize--;
            }
            if (maxKeySize > 0 && CollectionUtil.isNotEmpty(chatParam.getProduct_benefits())) {
                keywordsList.addAll(chatParam.getProduct_benefits());
                maxKeySize--;
            }
            if (maxKeySize > 0 && CollectionUtil.isNotEmpty(chatParam.getIndicated_symptoms())) {
                keywordsList.addAll(chatParam.getIndicated_symptoms());
                maxKeySize--;
            }
            if (maxKeySize > 0 && CollectionUtil.isNotEmpty(chatParam.getIndicated_conditions())) {
                keywordsList.addAll(chatParam.getIndicated_conditions());
            }
            keywords = new StringBuilder(String.join("|", keywordsList));
        }
        List<SkuKnowledgeBaseDto> searchSkus = new ArrayList<>();
        if (keywords.length() == 0) {
            return searchSkus;
        }
        String sort_type = "sort_default";
        List<JdSearchSkuInfo> jdSearchSkuInfos = searchSku(keywords.toString(), filt_type, null, chatParam.getPin(), sort_type, pagesize, monitorParams);
        if (CollectionUtil.isNotEmpty(jdSearchSkuInfos)) {
            List<Long> skuIds = jdSearchSkuInfos.stream().map(s -> Long.valueOf(s.getSkuid())).collect(Collectors.toList());
            for (int i = 0; i < jdSearchSkuInfos.size(); i += 5) {
                // 计算当前批次的结束索引（防止越界）
                int end = Math.min(i + 5, jdSearchSkuInfos.size());
                List<Long> skuIdList = skuIds.subList(i, end); // 截取子列表
                List<SkuKnowledgeBaseDto> knowledgeBaseBySkuIds = getKnowledgeBaseBySkuIds(skuIdList);
                if (CollectionUtil.isEmpty(knowledgeBaseBySkuIds)) {
                    continue;
                }
                for (SkuKnowledgeBaseDto knowledgeBaseBySkuId : knowledgeBaseBySkuIds) {
                    Optional<JdSearchSkuInfo> jdSkuInfo = jdSearchSkuInfos.stream().filter(k -> k.getSkuid().equals(knowledgeBaseBySkuId.getSkuId().toString())).findFirst();
                    if (!jdSkuInfo.isPresent()) {
                        continue;
                    }
                    knowledgeBaseBySkuId.setSkuName(jdSkuInfo.get().getWarename());
                    knowledgeBaseBySkuId.setCid1(jdSkuInfo.get().getCid1());
                    knowledgeBaseBySkuId.setCid2(jdSkuInfo.get().getCid2());
                    knowledgeBaseBySkuId.setCatid(jdSkuInfo.get().getCatid());
                    searchSkus.add(knowledgeBaseBySkuId);
                    if (searchSkus.size() >= 3) {
                        break;
                    }
                }
                if (searchSkus.size() >= 3) {
                    break;
                }
            }
        }
        monitorParams.put("SearchAfterRewriteResult", searchSkus);
        log.info("ScreenToolClientServiceImpl.SearchAfterRewrite 查询主搜品相关数据2，搜索结果：{}", JsonUtil.toJSONString(searchSkus));
        return searchSkus;
    }

    /**
     * 获取用户历史
     *
     * @param round
     * @param msgs
     * @return
     */
    private String getHistoryMsg(int round, List<Object> msgs) {
        if (CollectionUtil.isEmpty(msgs)) {
            return null;
        }
        Collections.reverse(msgs);
        List<JSONObject> result = new ArrayList<>();
        for (int i = 0; i < msgs.size() - 1; i++) {
            if (result.size() >= round) {
                break;
            }
            Object msg = msgs.get(i);
            JSONObject msgJson = JsonUtil.parseObject(JsonUtil.toJSONString(msg), JSONObject.class);
            if ("assistant".equals(msgJson.getString("role"))) {
                msgJson.remove("additionalKwargs");
                result.add(msgJson);
                result.add(JsonUtil.parseObject(JsonUtil.toJSONString(msgs.get(i + 1)), JSONObject.class));
            }
        }
        Collections.reverse(result);
        StringBuilder resultStr = new StringBuilder();
        for (JSONObject jsonObject : result) {
            resultStr.append(jsonObject.getString("role"));
            resultStr.append("：");
            resultStr.append(jsonObject.getString("content"));
            resultStr.append("，");
        }
        if (resultStr.length() > 0) {
            resultStr.deleteCharAt(resultStr.length() - 1);
            resultStr.insert(0, "[");
            resultStr.append("]");
        }
        return resultStr.toString();
    }

    private List<String> llmChooseMatchSkus(SkuRecommendInChatParam chatParam, List<SkuRecommendLlmMatchParam> skuRecommendLlmMatchParams, Map<String, Object> monitorParams) {
        CallerInfo llmRewriteUserQueryCaller = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.screenTool.impl.ScreenToolClientServiceImpl.llmChooseMatchSkus");
        List<String> llmMatchSkuIds = new ArrayList<>();
        log.info("ScreenToolClientServiceImpl llmChooseMatchSkus 大模型选品1，skuRecommendLlmMatchParams:{}", JsonUtil.toJSONString(skuRecommendLlmMatchParams));
        try {
            JSONObject skuRecommendInChatConfig = getSkuRecommendInChatConfig();
            Integer timeOutSec = 3500;
            if (Objects.nonNull(skuRecommendInChatConfig) && skuRecommendInChatConfig.containsKey("llmChooseSkuTimeOutMilliSec")) {
                timeOutSec = skuRecommendInChatConfig.getInteger("llmChooseSkuTimeOutMilliSec");
            }
            String logId = MDC.get(SystemConstant.RX_LOGID);
            String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            streamChatThreadPoolTaskExecutor.submit(() -> {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, logId);
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                }
                //大模型找出符合商品
                ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
                completionsRequest.setAppId(611L);
                completionsRequest.setAppToken("7ABF190CF0AFAECF3FB0DBCF713C89AB");
                //补充用户当轮query
                JSONObject currentMsg = JsonUtil.parseObject(JsonUtil.toJSONString(chatParam.getUserCurrentQuery().get(0)), JSONObject.class);
                completionsRequest.setQuery(currentMsg.getString("content"));
                Map<String, String> aiParams = new HashMap<>();
                aiParams.put("sku", JsonUtil.toJSONString(skuRecommendLlmMatchParams));
                aiParams.put("history", getUserMsg(chatParam.getChatHistoryMsgs(), null));
                completionsRequest.setUserInputs(aiParams);
                monitorParams.put("llmChooseMatchSkusParam", completionsRequest);
                ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
                monitorParams.put("llmChooseMatchSkusResult", shanHeLlmCompletionsDto);
                log.info("ScreenToolClientServiceImpl llmChooseMatchSkus 大模型选品2，shanHeLlmCompletionsDto:{}", JsonUtil.toJSONString(shanHeLlmCompletionsDto));
                if (Objects.isNull(shanHeLlmCompletionsDto) || CollectionUtil.isEmpty(shanHeLlmCompletionsDto.getChoices())) {
                    log.info("ScreenToolClientServiceImpl llmChooseMatchSkus 大模型选品3，没返回结果");
                } else {
                    String msgContent = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
                    Pattern pattern = Pattern.compile("```json\\s+(.*?)\\s+```", Pattern.DOTALL);
                    if (StringUtil.isNotEmpty(msgContent)) {
                        Matcher matcher = pattern.matcher(msgContent);
                        if (matcher.find()) {
                            // 提取JSON代码部分
                            msgContent = matcher.group(1);
                        }
                        JSONObject questionObj = JsonUtil.parseObject(msgContent);
                        if (questionObj.containsKey("skuid")) {
                            JSONArray questions = questionObj.getJSONArray("skuid");
                            for (Object question : questions) {
                                if (StringUtil.isNotBlank(question.toString()) && NumberUtil.isCreatable(question.toString())) {
                                    llmMatchSkuIds.add(question.toString());
                                }
                            }
                        }
                    }
                }
                log.info("ScreenToolClientServiceImpl llmChooseMatchSkus 大模型选品3，选品结果：{}", JsonUtil.toJSONString(llmMatchSkuIds));
                UmpUtil.getInstance().end(llmRewriteUserQueryCaller);
            }).get(timeOutSec, TimeUnit.MILLISECONDS);
        } catch (Exception ex) {
            monitorParams.put("isLlmChooseMatchSkusError", true);
            monitorParams.put("llmChooseMatchSkusError", ex.getMessage());
            log.info("ScreenToolClientServiceImpl llmChooseMatchSkus 大模型选品异常：", ex);
            UmpUtil.getInstance().error(llmRewriteUserQueryCaller);
        }
        return llmMatchSkuIds;
    }

    private String getUserMsg(List<Object> msgs, SkuRecommendInChatParam chatParam) {
        StringBuilder msgResult = new StringBuilder();
        if (CollectionUtil.isNotEmpty(msgs)) {
            for (int i = 0; i < msgs.size() - 1; i++) {
                Object msg = msgs.get(i);
                JSONObject msgJson = JsonUtil.parseObject(JsonUtil.toJSONString(msg), JSONObject.class);
                if ("user".equals(msgJson.getString("role"))) {
                    msgResult.append("用户：");
                    msgResult.append(msgJson.getString("content"));
                    msgResult.append("，");
                }
            }
        }
        if (Objects.nonNull(chatParam) && Objects.nonNull(chatParam.getUserCurrentQuery())) {
            JSONObject currentMsg = JsonUtil.parseObject(JsonUtil.toJSONString(chatParam.getUserCurrentQuery().get(0)), JSONObject.class);
            msgResult.append("用户：");
            msgResult.append(currentMsg.getString("content"));
        }
        return msgResult.toString();
    }
}

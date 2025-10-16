package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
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
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.*;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.SkuRecommendInChatDto;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.SkuRecommendInChatParam;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.MapRpcWrapperRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.RobotShopGuideSearchExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.JdSearchSkuInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.SkuKnowledgeBaseDto;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.SkuRecommendLlmMatchParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import com.jdh.knowledge.base.client.shanheai.dto.OperaPoolInfoDTO;
import com.jdh.knowledge.base.client.shanheai.dto.SkuKnowledgeAndPoolInfoDTO;
import com.jdh.knowledge.base.client.shanheai.dto.nourishment.KnowledgeNourishmentResultClientDTO;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import com.jdh.knowledge.base.client.shanheai.param.SearchSkuKnowledgesParam;
import com.jdh.knowledge.base.client.shop.dto.OperationProductDTO;
import com.jdh.knowledge.base.client.shop.param.OperationSkuParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.assertj.core.util.Lists;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 营养师导购节点
 * @date 2025/7/23 11:08
 */
public class RobotChatbotShoppingGuideFlowNode_172Vega extends SingletonScript {


    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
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
    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;
    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;
    @Autowired
    private RobotShopGuideSearchExportRpc robotShopGuideSearchExportRpc;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private GrayscaleService grayscaleService;


    private static final String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();
    private static final List<String> skuRecommendTextConfigs = new ArrayList<>();
    private static final List<String> intentResultNeedKey = Arrays.asList(
            "chief_complaint", "sku_id_list", "area", "product_names", "eq_drug_generic_name",
            "sh_product_name", "target_user", "product_benefits", "indicated_symptoms", "indicated_conditions", "product_brand", "ProductName", "TargetUser", "ProductBenefits"
    );

    private static final List<String> SHOP_GUIDE_INTENT_LIST = new ArrayList<>();

    static {
        SHOP_GUIDE_INTENT_LIST.add("shop_assistant");

        skuRecommendTextConfigs.addAll(Arrays.asList("我已了解您的选品需求，结合您的购物偏好检索京东海量商品库，为您挑选最匹配的商品。\n",
                "已接收到您的需求，我正在分析并结合实时商品数据，为您甄选最匹配的商品推荐清单。\n",
                "我已开始为您定制专属推荐，根据您的需求，从海量商品库中匹配最适合您的优选好物。\n",
                "我正在结合您的需求进行智能商品匹配，从众多优质商品中精选最适合您的产品。\n",
                "嗯嗯，我了解您的商品挑选需求了，结合商品特点和偏好特征，为您定制商品推荐清单。\n",
                "已经启动个性化推荐引擎，正在结合商品特性，为您筛选最匹配的优质商品推荐。\n",
                "我明白您的需求啦，正在通过智能分析引擎，从海量商品库中为您精准匹配商品选择。\n",
                "正在为您进行全方位商品搜索，基于您的选品需求，从京东商品库中筛选最符合的精品。\n",
                "正在为您定制专属推荐方案，结合您的需求，从众多优质商品中精心挑选最适合您的产品。\n",
                "好的，我明白您的需求了，正在分析和检索，从京东海量商品库中为您精选最匹配的商品。\n"));

    }

    private static final String userQueryTemplate = "[{\"role\":\"user\",\"content\":\"%s\"}]";

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega-->enter");
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            final Map<String, Object> intentInfo = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);

            String intent = null;
            String subcommand = null;
            if (MapUtils.isNotEmpty(intentInfo)) {
                intent = (String) intentInfo.getOrDefault("intent", "");
                subcommand = (String) intentInfo.getOrDefault("subcommand", "");
            }

            Collections.shuffle(skuRecommendTextConfigs);
            listener.onLLmTextEvent(skuRecommendTextConfigs.get(0));

            final boolean userABGrayResult = getUserABGrayResult(screenItemInfo.getPin());
            final SkuRecommendInChatParam skuRecommendInChatParam = getSkuRecommendInChatParam(screenItemInfo, listener, intent, subcommand, processContext);


            try {
                final JSONObject skuRecommendInChatDto = skuRecommendInChat(skuRecommendInChatParam, screenItemInfo, listener, processContext, userABGrayResult);
                if (skuRecommendInChatDto == null || CollectionUtil.isEmpty(skuRecommendInChatDto.getJSONArray("sku_id_list"))) {
                    //调用流式回复
                    invokeStreamLlm(listener, processContext, "xxx", null);
                } else {
                    //营养师导购提槽数据
                    if (MapUtils.isNotEmpty(intentInfo)) {
                        for (String key : intentResultNeedKey) {
                            if (MapUtils.isNotEmpty(intentInfo) && intentInfo.containsKey(key)) {
                                processContext.putChatKeyWords(key, intentInfo.get(key));
                            }
                        }
                    }
                    processContext.putChatKeyWords("sku_id_list", skuRecommendInChatDto.getJSONArray("sku_id_list"));

                    Map<String, Object> userInputs = new HashMap<>();
                    userInputs.put("nutrition_skudata", skuRecommendInChatDto.getJSONArray("nutrition_skudata"));
                    //调用流式回复
                    invokeStreamLlm(listener, processContext, "导购", userInputs);

                }
            } catch (Exception e) {
                logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> skuRecommendInChat error", e);
                //调用流式回复
                invokeStreamLlm(listener, processContext, "xxx", null);
            }

        } catch (Exception e) {
            logger.error("RobotChatbotShoppingGuideFlowNode_172Vega#run error", e);
            Profiler.businessAlarm("UMPCUSTOM_ROBOTShoppingGuideVEGA_ERROR", String.format("RobotChatbotShoppingGuideFlowNode_172Vega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return resultMap;
    }


    public JSONObject skuRecommendInChat(SkuRecommendInChatParam chatParam, ScreenItemInfo itemInfo, StreamEventSourceListener listener, ChatbotFlowProcessContext processContext, boolean grayResult) {
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> skuRecommendInChat | chatParam:{}", JSON.toJSONString(chatParam));

        Map<String, Object> monitorParams = new HashMap<>();
        monitorParams.put("chatParam", chatParam);
        monitorParams.put("streamChatId", chatParam.getStreamChatId());

        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(chatParam.getScreenRecordId());
        param.setUserPin(itemInfo.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (Objects.isNull(screenRecord)) {
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat screenRecord not found!");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            //声明返回结果
            SkuRecommendInChatDto resultDto = new SkuRecommendInChatDto();
            resultDto.setStreamChatId(chatParam.getStreamChatId());

            List<Map<String, Object>> nutritionParam = new ArrayList<>();

            List<String> resultSkuIds = new ArrayList<>();

            //1，异步调用大模型改写，并查询主搜
            CompletableFuture<JSONObject> rewriteFuture = CompletableFuture.supplyAsync(() -> {
                JSONObject rewriteResult;
                if (grayResult) {
                    rewriteResult = llmRewriteUserQueryNew(listener, processContext, monitorParams);
                } else {
                    rewriteResult = llmRewriteUserQueryOld(chatParam, monitorParams);
                }
                return rewriteResult;
            }, streamChatThreadPoolTaskExecutor);

            //如果灰度新版，调用大模型抽词
            Future<OperationSkuParam> operationSkuParamFuture = null;
            if (grayResult) {
                FrontCallable<OperationSkuParam> getOperationSkuParamCallable = FrontCallable.get(() -> getOperationSkuParam(listener, processContext));
                operationSkuParamFuture = streamChatThreadPoolTaskExecutor.submit(getOperationSkuParamCallable);
            }

            //2，商详场景，查询同品商品及说明书信息
            String bizCode = ScreenRecordUtil.getBizCodeFromUrl(screenRecord);
            ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
            Set<String> querySkuIds = new HashSet<>();
            List<String> sameSkuIds = new ArrayList<>();
            //先寄存除咨询品、运营品外的符合条件的商品数据
            List<SkuKnowledgeBaseDto> searchSkuKnowledge = new ArrayList<>();
            String consultSkuId;
            Future<List<SkuKnowledgeBaseDto>> querySkuFuture = null;
            Future<List<String>> querySameSkuFuture = null;
            //咨询品相关商品信息
            if (chatbotUrlBizEnum != null && ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL.getCode().equals(chatbotUrlBizEnum.getCode())) {
                consultSkuId = ScreenRecordUtil.getSkuIdFromUrl(screenRecord);
                if (StringUtil.isNotEmpty(consultSkuId)) {
                    //先查询同品组skuIds
                    FrontCallable<List<String>> querySameSkuCallable = FrontCallable.get(() -> getSameSkuIds(consultSkuId, monitorParams));
                    querySameSkuFuture = streamChatThreadPoolTaskExecutor.submit(querySameSkuCallable);
                    Callable<List<SkuKnowledgeBaseDto>> querySkuCallable = FrontCallable.get(() -> getQuerySku(consultSkuId, querySkuIds));
                    querySkuFuture = streamChatThreadPoolTaskExecutor.submit(querySkuCallable);
                }
            } else {
                consultSkuId = null;
            }

            //3 检索运营品 检索出3个sku，去除咨询品
            List<SkuKnowledgeBaseDto> operationSkuKnowledges;
            if (grayResult) {
                final OperationSkuParam operationSkuParam = operationSkuParamFuture.get();
                operationSkuKnowledges = getOperationSkuNew(operationSkuParam, chatParam, monitorParams);
            } else {
                String userQuery = buildSkuValidateQuery(chatParam);
                operationSkuKnowledges = getOperationSkuInfo(userQuery, chatParam, monitorParams);
            }

            //4，组装咨询品和运营品，调用大模型选品
            //类目名称信息
            JSONObject cidInfoMap = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "robot_cid_info", JSONObject.class, null);
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat cidInfoMap：{}", JsonUtil.toJSONString(cidInfoMap));
            List<SkuRecommendLlmMatchParam> skuRecommendLlmMatchParams = new ArrayList<>();
            List<SkuKnowledgeBaseDto> querySkuKnowledges = new ArrayList<>();
            if (StringUtil.isNotEmpty(consultSkuId)) {
                querySkuKnowledges.addAll(querySkuFuture.get());
                if (CollectionUtil.isNotEmpty(querySkuKnowledges)) {
                    skuRecommendLlmMatchParams.addAll(assemblySkuRecommendLlmMatchParam(querySkuKnowledges, cidInfoMap));
                }
            }
            List<String> matchSkus = new ArrayList<>();

            if (CollectionUtil.isNotEmpty(operationSkuKnowledges)) {
                if (Objects.nonNull(querySameSkuFuture)) {
                    sameSkuIds = querySameSkuFuture.get();
                    //去掉同品数据
                    if (CollectionUtil.isNotEmpty(sameSkuIds)) {
                        List<String> finalSameSkuIds = sameSkuIds;
                        operationSkuKnowledges = operationSkuKnowledges.stream().filter(s -> !finalSameSkuIds.contains(s.getSkuId().toString())).collect(Collectors.toList());
                    }
                }
                //去掉咨询品
                if (StringUtil.isNotEmpty(consultSkuId)) {
                    operationSkuKnowledges = operationSkuKnowledges.stream().filter(s -> !consultSkuId.equals(s.getSkuId().toString())).collect(Collectors.toList());
                }
//                skuRecommendLlmMatchParams.addAll(assemblySkuRecommendLlmMatchParam(operationSkuKnowledges, cidInfoMap));
            }
            if (grayResult) {
                if (CollectionUtil.isNotEmpty(operationSkuKnowledges)) {
                    final List<Long> collect = operationSkuKnowledges.stream().map(SkuKnowledgeBaseDto::getSkuId).collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(collect)) {
                        matchSkus.add(String.valueOf(collect.get(0)));
                    }
                }
//                matchSkus = skuRecommendLlmMatchParams.stream().map(SkuRecommendLlmMatchParam::getSkuid).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(skuRecommendLlmMatchParams)) {
                    final List<String> strings = llmChooseMatchSkusNew(listener, processContext, skuRecommendLlmMatchParams, monitorParams);
                    if (CollectionUtil.isNotEmpty(strings)) {
                        matchSkus.addAll(strings);
                    }
                }
            } else {
                if (CollectionUtil.isNotEmpty(skuRecommendLlmMatchParams)) {
                    matchSkus = llmChooseMatchSkusOld(chatParam, skuRecommendLlmMatchParams, monitorParams);
                }
            }

            //5 组装咨询品、运营品数据
            //5.1咨询品数据
            String needsStr = getNeedsStr(chatParam);
            SkuKnowledgeBaseDto querySkuKnowledgeInfo = null;
            if (StringUtil.isNotEmpty(consultSkuId) && matchSkus.contains(consultSkuId)) {
                Long querySkuIdLong = Long.parseLong(consultSkuId);
                Optional<SkuKnowledgeBaseDto> skuOpt = querySkuKnowledges.stream().filter(s -> s.getSkuId().equals(querySkuIdLong)).findFirst();
                if (skuOpt.isPresent()) {
                    querySkuKnowledgeInfo = skuOpt.get();
                    String skuGoodRate = getSkuGoodRate(consultSkuId);
                    querySkuKnowledgeInfo.setGoodRateShow(skuGoodRate);
                }
            }
            if (Objects.nonNull(querySkuKnowledgeInfo)) {
                resultSkuIds.add(querySkuKnowledgeInfo.getSkuId().toString());
                matchSkus.remove(consultSkuId);
                Map<String, Object> querySkuContent = assemblyQuerySkuContext(querySkuKnowledgeInfo, needsStr);
                if (Objects.nonNull(querySkuContent)) {
                    nutritionParam.add(querySkuContent);
                }
            }
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat 咨询品最终结果：{}", JsonUtil.toJSONString(querySkuKnowledgeInfo));
            //5.2 运营品数据
            SkuKnowledgeBaseDto operationSkuKnowledgeInfo = null;
            if (CollectionUtil.isNotEmpty(operationSkuKnowledges) && CollectionUtil.isNotEmpty(matchSkus)) {
                List<String> finalMatchSkus1 = matchSkus;
                Optional<SkuKnowledgeBaseDto> skuOpt = operationSkuKnowledges.stream().filter(s -> finalMatchSkus1.contains(s.getSkuId().toString())).findFirst();
                if (skuOpt.isPresent()) {
                    operationSkuKnowledgeInfo = skuOpt.get();
                }
                logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.getOperationSkuInfo 查询运营品相关数据5，过滤后挑选结果：{}", JsonUtil.toJSONString(operationSkuKnowledgeInfo));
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
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat 运营品最终结果：{}", JsonUtil.toJSONString(operationSkuKnowledgeInfo));
            //移除同屏数据
            matchSkus.forEach(sameSkuIds::remove);
            int searchSkuCount = 3 - resultSkuIds.size();
            //6 同页面品优先
            if (CollectionUtil.isNotEmpty(querySkuKnowledges) && CollectionUtil.isNotEmpty(matchSkus) && searchSkuCount > 0) {
                //去除咨询品、同品以及运营品之后的同页面品数据
                List<String> finalMatchSkus = matchSkus;
                querySkuKnowledges = querySkuKnowledges.stream().filter(s -> finalMatchSkus.contains(s.getSkuId().toString())).collect(Collectors.toList());
                if (querySkuKnowledges.size() < searchSkuCount) {
                    searchSkuCount = querySkuKnowledges.size();
                }
                searchSkuKnowledge.addAll(querySkuKnowledges.subList(0, searchSkuCount));
                resultSkuIds.addAll(searchSkuKnowledge.stream().map(s -> s.getSkuId().toString()).collect(Collectors.toList()));
            }
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat 未调主搜前resultSkuIds:{}", JsonUtil.toJSONString(resultSkuIds));

            long timeOutSec = 4000;
            JSONObject skuRecommendInChatConfig = getSkuRecommendInChatConfig();
            if (Objects.nonNull(skuRecommendInChatConfig) && skuRecommendInChatConfig.containsKey("llmRewriteTimeOutMilliSec")) {
                timeOutSec = skuRecommendInChatConfig.getLong("llmRewriteTimeOutMilliSec");
            }
            final JSONObject rewriteResult = rewriteFuture.get(timeOutSec, TimeUnit.MILLISECONDS);
            if (Objects.nonNull(rewriteResult) && MapUtils.isNotEmpty(rewriteResult)) {
                processContext.putChatKeyWords("rewriteResult", rewriteResult);
            }
            //如果以上结果不足3个
            if (resultSkuIds.size() < 3) {
                //7 主搜搜索品
                try {
                    List<SkuKnowledgeBaseDto> skuKnowledgeBaseDtos = searchAfterRewrite(chatParam, rewriteResult, monitorParams);
                    logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat 搜索品最终结果：{}", JsonUtil.toJSONString(skuKnowledgeBaseDtos));
                    skuKnowledgeBaseDtos = skuKnowledgeBaseDtos.stream().filter(s -> !resultSkuIds.contains(s.getSkuId().toString())).collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(skuKnowledgeBaseDtos)) {
                        List<String> finalSameSkuIds1 = sameSkuIds;
                        skuKnowledgeBaseDtos = skuKnowledgeBaseDtos.stream().filter(s -> !resultSkuIds.contains(s.getSkuId().toString()) && !finalSameSkuIds1.contains(s.getSkuId().toString())).collect(Collectors.toList());
                        searchSkuCount = 3 - resultSkuIds.size();
                        if (skuKnowledgeBaseDtos.size() < searchSkuCount) {
                            searchSkuCount = skuKnowledgeBaseDtos.size();
                        }
                        List<SkuKnowledgeBaseDto> rewriteSkus = skuKnowledgeBaseDtos.subList(0, searchSkuCount);
                        searchSkuKnowledge.addAll(rewriteSkus);
                        resultSkuIds.addAll(rewriteSkus.stream().map(s -> s.getSkuId().toString()).collect(Collectors.toList()));
                    }

                    //构建主搜的needsStr
                    Map<String, Object> searchSkuContent = assemblySearchSkuContext(searchSkuKnowledge, getNeedsStr(rewriteResult, chatParam));
                    if (Objects.nonNull(searchSkuContent) && !searchSkuContent.isEmpty()) {
                        nutritionParam.add(searchSkuContent);
                    }
                } catch (Exception e) {
                    logger.error("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat llmRewriteUserQuery exception:", e);
                }
            }

            JSONObject result = new JSONObject();
            result.put("nutrition_skudata", nutritionParam);
            result.put("sku_id_list", resultSkuIds);
            monitorParams.put("recommendResult", result);
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat | result:{}", JsonUtil.toJSONString(result));
            return result;
        } catch (Exception e) {
            monitorParams.put("skuRecommendInChatError", true);
            monitorParams.put("skuRecommendInChatErrorMsg", e.getMessage());
            logger.error("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat exception:", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        } finally {
            upLog(itemInfo, monitorParams);
        }
    }


    private boolean getUserABGrayResult(String userPin) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName("JDHNethpPatient_100554");
        pageABTestDTO.setPin(userPin);
        pageABTestDTO.setBoolDefaultValue(false);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> getPageTouchstoneResult result:{}", JsonUtil.toJSONString(grayResult));
        return grayResult.getGrayscaleResultBool();
    }


    @NotNull
    private SkuRecommendInChatParam getSkuRecommendInChatParam(ScreenItemInfo screenItemInfo, StreamEventSourceListener listener, String intent, String subcommand, ChatbotFlowProcessContext processContext) {
        SkuRecommendInChatParam skuRecommendInChatParam = new SkuRecommendInChatParam();
        skuRecommendInChatParam.setScreenItemId(screenItemInfo.getScreenItemId());
        skuRecommendInChatParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
        skuRecommendInChatParam.setStreamChatId(listener.getStreamChatId());
        skuRecommendInChatParam.setPin(screenItemInfo.getPin());
        skuRecommendInChatParam.setIntent(intent);
        skuRecommendInChatParam.setSubcommand(subcommand);
        skuRecommendInChatParam.setUserCurrentQuery(JSON.parseArray(String.format(userQueryTemplate, listener.getParam().getQuery().getContent())));

        List<Object> chatHistoryMsgs = new ArrayList<>();
        chatHistoryMsgs.addAll(getAiChatSessionMessage(processContext, listener));
        skuRecommendInChatParam.setChatHistoryMsgs(chatHistoryMsgs);
        skuRecommendInChatParam.setIndicated_symptoms(processContext.getChatKeyWords("indicated_symptoms", List.class));
        skuRecommendInChatParam.setSh_product_name(processContext.getChatKeyWords("sh_product_name", List.class));
        skuRecommendInChatParam.setProduct_benefits(processContext.getChatKeyWords("product_benefits", List.class));
        skuRecommendInChatParam.setExcluded_user(processContext.getChatKeyWords("excluded_user", List.class));
        skuRecommendInChatParam.setExcluded_brands(processContext.getChatKeyWords("excluded_brands", List.class));
        skuRecommendInChatParam.setIndicated_conditions(processContext.getChatKeyWords("indicated_conditions", List.class));
        skuRecommendInChatParam.setExcluded_product(processContext.getChatKeyWords("excluded_product", List.class));
        skuRecommendInChatParam.setExcluded_benefits(processContext.getChatKeyWords("excluded_benefits", List.class));
        skuRecommendInChatParam.setTarget_user(processContext.getChatKeyWords("target_user", List.class));
        skuRecommendInChatParam.setProduct_brand(processContext.getChatKeyWords("product_brand", List.class));
        return skuRecommendInChatParam;
    }

    private List<ChatMessageDTO> getAiChatSessionMessage(ChatbotFlowProcessContext processContext, StreamEventSourceListener listener) {
        // 提取会话上下文
        Map<String, Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        if (Objects.isNull(environmentInfo)) {
            environmentInfo = new HashMap<>();
        }
        GetChatMessageParamDTO paramDTO = new GetChatMessageParamDTO();
        paramDTO.setMemoryId((String) environmentInfo.getOrDefault("sessionMemoryId", null));
        // 指的是消息的条数
        paramDTO.setMessageNums((Integer) environmentInfo.getOrDefault("sessionMemoryRounds", 20));
        paramDTO.setWithExtraMessage((boolean) environmentInfo.getOrDefault("withExtraMessage", false));
        String businessScene = (String) environmentInfo.getOrDefault("businessScene", RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);
        paramDTO.setBusinessScene(businessScene);
        paramDTO.setPin(listener.getScreenItemInfo().getPin());

        // 提取会话上下文
        return aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(paramDTO);
    }

    private Map<String, Object> invokeStreamLlm(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext, String bizCode, Map<String, Object> userInputs) {
        Map<String, Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);

        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
        if (StringUtil.isBlank(chatModelParam.getRouterCode())) {
            chatModelParam.setRouterCode("chatbot.nutritionist.general");
        }
        chatModelParam.setBizCode(bizCode);
        chatModelParam.setUserInputs(userInputs);
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
        if (StringUtil.isNotBlank((String) llmResult.get("textResponse"))) {
            processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, llmResult.get("textResponse"));
        }
        return llmResult;
    }

    @Nullable
    private OperationSkuParam getOperationSkuParam(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        Map<String, Object> userInputs = new HashMap<>();
        List<ChatMessageDTO> aiChatSessionMessage = getAiChatSessionMessage(processContext, listener);
        String dialogue_QQ = buildModelUserInputs(aiChatSessionMessage);
        userInputs.put("dialogue_QQ", dialogue_QQ);
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> getOperationSkuParam | 大模型选品抽词，userInputs:{}", JsonUtil.toJSONString(userInputs));
        final Map<String, Object> invoked = invokeShanHeModel(listener, "nutrition.product_Recs", "nutrition.product.promo.site", userInputs);
        String llmContent = (String) invoked.get("llmContent");
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> getOperationSkuParam | 大模型选品抽词，llmContent:{}", llmContent);
        if (StringUtil.isBlank(llmContent)) {
            return null;
        }
        return JSON.parseObject(llmContent, OperationSkuParam.class);
    }

    private List<String> getSameSkuIds(String consultSkuId, Map<String, Object> monitorParams) {
        KnowledgeBaseQueryParam groupQueryParam = new KnowledgeBaseQueryParam();
        groupQueryParam.setScene("nourishment");
        groupQueryParam.setSkuId(Long.valueOf(consultSkuId));
        List<String> groupSkuIds = knowledgeBaseInfoClientRpc.searchSameGroupSkuIds(groupQueryParam);
        monitorParams.put("sameGroupSkuIds", groupSkuIds);
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> getSameSkuIds | 同品skuIds:{}", JsonUtil.toJSONString(groupSkuIds));
        if (CollectionUtil.isEmpty(groupSkuIds)) {
            return new ArrayList<>();
        }
        return groupSkuIds;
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
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.searchSku requestUrl:{}", requestUrl);
        monitorParams.put("searchSkuUrl", requestUrl.toString());
        String searchResult = HttpUtil.getForEntity(requestUrl.toString(), null);
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.searchSku searchResult:{}", searchResult);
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
                            logger.error("RobotChatbotShoppingGuideFlowNode_172Vega[buildCouponText] error:", e);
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
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat 优惠券：{}", couponStr);
        return couponStr.toString();
    }

    private List<SkuKnowledgeBaseDto> getQuerySku(String querySkuId, Set<String> querySkuIds) {
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.getQuerySku 查询咨询品相关数据1，开始入参querySkuId:{}", querySkuId);
        querySkuIds.add(querySkuId);
        Map<String, List<String>> mapResult = mapRpcWrapperRpc.querySkuIdOnShelvesFromColorSize(RxClientUtil.getNhpClientInfo(), querySkuIds, MapIdType.CHILDREN_GET_ALL);
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.getQuerySku 查询咨询品相关数据3，同页面品接口原始返回结果：{}", JsonUtil.toJSONString(mapResult));
        if (Objects.nonNull(mapResult) && !mapResult.isEmpty()) {
            List<String> skuIds = mapResult.values().stream().filter(Objects::nonNull).flatMap(List::stream).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(skuIds)) {
                querySkuIds.addAll(skuIds);
            }
        }
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.getQuerySku 查询咨询品相关数据4，同页面品排重同品后skuIds：{}", JsonUtil.toJSONString(querySkuIds));
        List<SkuKnowledgeBaseDto> querySkus = new ArrayList<>();
        Map<String, ProductInfo> productInfoMap = browseHistoryApiRpc.getProductInfoBySkuId(new ArrayList<>(querySkuIds));
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.getQuerySku 查询咨询品相关数据5，查询商品数据结果：{}", JsonUtil.toJSONString(productInfoMap));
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
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.getQuerySku 查询咨询品相关数据6，同页面品相关数据最终结果：{}", JsonUtil.toJSONString(querySkus));
        return querySkus;
    }


    private List<SkuKnowledgeBaseDto> getOperationSkuInfo(String searchContent, SkuRecommendInChatParam chatParam, Map<String, Object> monitorParams) {
        monitorParams.put("knowledgeSearchQuery", searchContent);
        List<SkuKnowledgeBaseDto> resultList = new ArrayList<>();
        if (StringUtil.isEmpty(searchContent)) {
            return resultList;
        }
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.getOperationSkuInfo 查询运营品相关数据1，searchContent：{}", searchContent);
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
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.getOperationSkuInfo 查询运营品相关数据2，知识库返回结果：{}", JsonUtil.toJSONString(skuWithPoolInfoDTOS));
        if (CollectionUtil.isNotEmpty(skuWithPoolInfoDTOS)) {
            skuWithPoolInfoDTOS = skuWithPoolInfoDTOS.stream().sorted(Comparator.comparing(k -> Optional.ofNullable(k.getOperaPoolInfoDTO()).map(OperaPoolInfoDTO::getPriority).orElse(Integer.MIN_VALUE), Comparator.reverseOrder())).collect(Collectors.toList());
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.getOperationSkuInfo 查询运营品相关数据3，运营池优先级排序后结果：{}", JsonUtil.toJSONString(skuWithPoolInfoDTOS));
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
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.getOperationSkuInfo 查询运营品相关数据4，未过滤前结果：{}", JsonUtil.toJSONString(skuWithPoolInfoDTOS));
        return resultList;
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
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega.skuRecommendInChat skuId:{},好评率：{}", querySkuId, goodRate);
        return goodRate;
    }

    private String getNeedsStr(SkuRecommendInChatParam chatParam) {
        List<String> needsList = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(chatParam.getSh_product_name())) {
            needsList.addAll(chatParam.getSh_product_name());
        }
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

    private String getNeedsStr(JSONObject rewriteResult, SkuRecommendInChatParam chatParam) {
        List<String> needsList = new ArrayList<>();

        if (MapUtils.isNotEmpty(rewriteResult)) {
            final String productName = rewriteResult.getString("ProductName");
            final String targetUser = rewriteResult.getString("TargetUser");
            final String productBenefits = rewriteResult.getString("ProductBenefits");
            if (StringUtil.isNotEmpty(productName) && !Objects.equals("营养品", productName)) {
                needsList.add(productName);
            }
            if (StringUtil.isNotEmpty(targetUser)) {
                needsList.add(targetUser);
            }
            if (StringUtil.isNotEmpty(productBenefits)) {
                needsList.add(productBenefits);
            }
        }
        if (CollectionUtil.isNotEmpty(needsList)) {
            return String.join(",", needsList);
        } else {
            return getNeedsStr(chatParam);
        }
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


    //返回结果示例：{"ProductName": "鱼油", "TargetUser": "青少年", "ProductBenefits": "提高记忆力"}
    private JSONObject llmRewriteUserQueryOld(SkuRecommendInChatParam chatParam, Map<String, Object> monitorParams) {
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> llmRewriteUserQueryOld | chatParam:{}", JsonUtil.toJSONString(chatParam));
        //大模型改写
        ShanHeLlmCompletionsRequest completionsRequest = new ShanHeLlmCompletionsRequest();
        completionsRequest.setAppId(609L);
        completionsRequest.setAppToken("819E1582FE2868CFA2758B166C187218");
        //补充用户当轮query
        completionsRequest.setQuery(getUserMsg(chatParam.getChatHistoryMsgs(), chatParam));
        monitorParams.put("llmRewriteUserQuery", completionsRequest);
        ShanHeLlmCompletionsDto shanHeLlmCompletionsDto = shanHeLlmRpcService.llmCompletionsCall(completionsRequest);
        monitorParams.put("llmRewriteUserQueryResult", shanHeLlmCompletionsDto);
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> llmRewriteUserQueryOld | shanHeLlmCompletionsDto:{}", JsonUtil.toJSONString(shanHeLlmCompletionsDto));
        if (Objects.isNull(shanHeLlmCompletionsDto) || CollectionUtil.isEmpty(shanHeLlmCompletionsDto.getChoices())) {
            return null;
        }
        String msgContent = shanHeLlmCompletionsDto.getChoices().get(0).getMessage().getContent();
        if (StringUtil.isBlank(msgContent)) {
            return null;
        }
        Pattern pattern = Pattern.compile("```json\\s+(.*?)\\s+```", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(msgContent);
        if (matcher.find()) {
            msgContent = matcher.group(1);
        }
        JSONObject rewriteQuery = JsonUtil.parseObject(msgContent);
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> llmRewriteUserQueryOld | 改写结果：{}", JsonUtil.toJSONString(shanHeLlmCompletionsDto));
        return rewriteQuery;
    }


    //返回结果示例：{"ProductName": "鱼油", "TargetUser": "青少年", "ProductBenefits": "提高记忆力"}
    private JSONObject llmRewriteUserQueryNew(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext, Map<String, Object> monitorParams) {
        Map<String, Object> userInputs = new HashMap<>();
        List<ChatMessageDTO> aiChatSessionMessage = getAiChatSessionMessage(processContext, listener);
        String dialogue_QQ = buildModelUserInputs(aiChatSessionMessage);
        userInputs.put("dialogue_QQ", dialogue_QQ);
        monitorParams.put("llmRewriteUserQuery", dialogue_QQ);
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> llmRewriteUserQueryNew | userInputs:{}", JsonUtil.toJSONString(userInputs));
        final Map<String, Object> invoked = invokeShanHeModel(listener, "nutrition.product_Recs", "nutrition.product.search.site", userInputs);
        String llmContent = (String) invoked.get("llmContent");
        monitorParams.put("llmRewriteUserQueryResult", llmContent);
        if (StringUtil.isBlank(llmContent)) {
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> llmRewriteUserQueryNew | 没返回结果");
            return null;
        }
        llmContent = llmContent.replace("```json", "").replace("```", "");
        JSONObject rewriteResult = JsonUtil.parseObject(llmContent);
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> llmRewriteUserQueryNew | 改写结果：{}", JsonUtil.toJSONString(rewriteResult));
        return rewriteResult;
    }

    private List<SkuKnowledgeBaseDto> searchAfterRewrite(SkuRecommendInChatParam chatParam, JSONObject rewriteResult, Map<String, Object> monitorParams) {
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> searchAfterRewrite | rewriteResult:{}", JSON.toJSONString(rewriteResult));
        //类目白名单：cid1=27983 cid1=27546 cid2=9195 cid3=12178 cid3=12163
        String filt_type = "cid1,L27983M27983||L27546M27546[|]cid2,L9195M9195[|]catid,L12178M12178||L12163M12163";
        String pagesize = "10";
        JSONObject skuRecommendInChatConfig = getSkuRecommendInChatConfig();
        if (Objects.nonNull(skuRecommendInChatConfig) && skuRecommendInChatConfig.containsKey("jdSearchPageSize")) {
            pagesize = skuRecommendInChatConfig.getString("jdSearchPageSize");
        }

        StringBuilder keywords = new StringBuilder();
        if (MapUtils.isNotEmpty(rewriteResult)) {
            final String productName = rewriteResult.getString("ProductName");
            final String targetUser = rewriteResult.getString("TargetUser");
            final String productBenefits = rewriteResult.getString("ProductBenefits");
            final String tags = rewriteResult.getString("Tags");
            if (StringUtil.isNotEmpty(productName) && !Objects.equals("营养品", productName)) {
                keywords.append(productName);
                keywords.append(" ");
            }
            if (StringUtil.isNotEmpty(targetUser)) {
                keywords.append(targetUser);
                keywords.append(" ");
            }
            if (StringUtil.isNotEmpty(productBenefits)) {
                keywords.append(productBenefits);
                keywords.append(" ");
            }
            if (StringUtil.isNotEmpty(tags)) {
                try {
                    List<String> tag = JSON.parseArray(tags, String.class);
                    for (String string : tag) {
                        keywords.append(string);
                        keywords.append(" ");
                    }
                } catch (Exception e) {
                    keywords.append(tags);
                    keywords.append(" ");
                    logger.error("error", e);
                }

            }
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
            keywords = new StringBuilder(String.join(" ", keywordsList));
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
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> searchAfterRewrite | 搜索结果:{}", JSON.toJSONString(rewriteResult));
        return searchSkus;
    }

    private List<String> llmChooseMatchSkusOld(SkuRecommendInChatParam chatParam, List<SkuRecommendLlmMatchParam> skuRecommendLlmMatchParams, Map<String, Object> monitorParams) {
        CallerInfo llmRewriteUserQueryCaller = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.screenTool.impl.RobotChatbotShoppingGuideFlowNode_172Vega.llmChooseMatchSkus");
        List<String> llmMatchSkuIds = new ArrayList<>();
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品1，skuRecommendLlmMatchParams:{}", JsonUtil.toJSONString(skuRecommendLlmMatchParams));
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
                logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品2，shanHeLlmCompletionsDto:{}", JsonUtil.toJSONString(shanHeLlmCompletionsDto));
                if (Objects.isNull(shanHeLlmCompletionsDto) || CollectionUtil.isEmpty(shanHeLlmCompletionsDto.getChoices())) {
                    logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品3，没返回结果");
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
                logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品3，选品结果：{}", JsonUtil.toJSONString(llmMatchSkuIds));
                UmpUtil.getInstance().end(llmRewriteUserQueryCaller);
            }).get(timeOutSec, TimeUnit.MILLISECONDS);
        } catch (Exception ex) {
            monitorParams.put("isLlmChooseMatchSkusError", true);
            monitorParams.put("llmChooseMatchSkusError", ex.getMessage());
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品异常：", ex);
            UmpUtil.getInstance().error(llmRewriteUserQueryCaller);
        }
        return llmMatchSkuIds;
    }


    private List<String> llmChooseMatchSkusNew(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext, List<SkuRecommendLlmMatchParam> skuRecommendLlmMatchParams, Map<String, Object> monitorParams) {
        CallerInfo llmRewriteUserQueryCaller = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.screenTool.impl.RobotChatbotShoppingGuideFlowNode_172Vega.llmChooseMatchSkus");
        List<String> llmMatchSkuIds = new ArrayList<>();
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品1，skuRecommendLlmMatchParams:{}", JsonUtil.toJSONString(skuRecommendLlmMatchParams));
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

                Map<String, Object> userInputs = new HashMap<>();
                List<ChatMessageDTO> aiChatSessionMessage = getAiChatSessionMessage(processContext, listener);
                String query = listener.getParam().getQuery().getContent();
                //String dialogue_QQ = buildModelUserInputs(aiChatSessionMessage);
                userInputs.put("history", JSON.toJSONString(aiChatSessionMessage));
                userInputs.put("query", query);
                userInputs.put("sku", JsonUtil.toJSONString(skuRecommendLlmMatchParams));
                monitorParams.put("llmChooseMatchSkusParam", userInputs);
                logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmRewriteUserQuery 大模型选品2，userInputs:{}", JsonUtil.toJSONString(userInputs));
                final Map<String, Object> invoked = invokeShanHeModel(listener, "nutrition.product_Recs", "nutrition.product.select", userInputs);
                String llmContent = (String) invoked.get("llmContent");
                logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品3，invoked:{}", JsonUtil.toJSONString(invoked));
                if (StringUtil.isBlank(llmContent)) {
                    logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品4，没返回结果");
                } else {
                    Pattern pattern = Pattern.compile("```json\\s+(.*?)\\s+```", Pattern.DOTALL);
                    if (StringUtil.isNotEmpty(llmContent)) {
                        Matcher matcher = pattern.matcher(llmContent);
                        if (matcher.find()) {
                            // 提取JSON代码部分
                            llmContent = matcher.group(1);
                        }
                        monitorParams.put("llmChooseMatchSkusResult", llmContent);
                        JSONObject jsonObject = JsonUtil.parseObject(llmContent);
                        if (Objects.nonNull(jsonObject)) {
                            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品4，llmContent:{}", JsonUtil.toJSONString(llmContent));
                            if (jsonObject.containsKey("skuid")) {
                                JSONArray skuArray = jsonObject.getJSONArray("skuid");
                                for (Object skuArr : skuArray) {
                                    if (StringUtil.isNotBlank(skuArr.toString()) && NumberUtil.isCreatable(skuArr.toString())) {
                                        llmMatchSkuIds.add(skuArr.toString());
                                    }
                                }
                            }
                        }
                    }
                }
                monitorParams.put("llmChooseMatchSkuIds", llmMatchSkuIds);
                logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品5，选品结果：{}", JsonUtil.toJSONString(llmMatchSkuIds));
                UmpUtil.getInstance().end(llmRewriteUserQueryCaller);
            }).get(timeOutSec, TimeUnit.MILLISECONDS);
        } catch (Exception ex) {
            monitorParams.put("isLlmChooseMatchSkusError", true);
            monitorParams.put("llmChooseMatchSkusError", ex.getMessage());
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega llmChooseMatchSkus 大模型选品异常：", ex);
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

    private List<SkuKnowledgeBaseDto> getOperationSkuNew(OperationSkuParam operationSkuParam, SkuRecommendInChatParam chatParam, Map<String, Object> monitorParams) {
        monitorParams.put("knowledgeSearchQuery", operationSkuParam);
        List<SkuKnowledgeBaseDto> resultList = new ArrayList<>();
        if (Objects.isNull(operationSkuParam)) {
            return resultList;
        }
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> getOperationSkuNew | operationSkuParam：{}", operationSkuParam);
        monitorParams.put("knowledgeSearchQuery", operationSkuParam);
        List<OperationProductDTO> operationSkuList = robotShopGuideSearchExportRpc.getOperationSku(operationSkuParam);
        monitorParams.put("knowledgeSearchResult", operationSkuList);
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> getOperationSkuNew | 返回结果：{}", JsonUtil.toJSONString(operationSkuList));
        if (CollectionUtil.isEmpty(operationSkuList)) {
            return resultList;
        }
        final List<String> collect = operationSkuList.stream().map(OperationProductDTO::getSkuId).collect(Collectors.toList());
        Map<String, ProductInfo> skuInfoMap = browseHistoryApiRpc.getProductInfoBySkuId(collect);

        for (OperationProductDTO operationSku : operationSkuList) {
            SkuKnowledgeBaseDto baseDto = convertToSkuKnowledgeBaseDto(operationSku);
            String skuId = operationSku.getSkuId();
            if (MapUtils.isNotEmpty(skuInfoMap) && !skuInfoMap.containsKey(skuId)) {
                continue;
            }
            ProductInfo productInfo = skuInfoMap.get(skuId);
            if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                continue;
            }
            baseDto.setSkuName(productInfo.getSkuName());
            baseDto.setCid1(String.valueOf(productInfo.getCid1()));
            baseDto.setCid2(String.valueOf(productInfo.getCid2()));
            baseDto.setCatid(String.valueOf(productInfo.getCatid()));
//            String operateSkuCouponStr = buildCouponText(chatParam.getPin(), Collections.singletonList(productInfo));
//            baseDto.setDiscountStr(operateSkuCouponStr);
            resultList.add(baseDto);
        }
        logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> getOperationSkuNew | 查询运营品结果：{}", JsonUtil.toJSONString(resultList));
        return resultList;
    }

    private Map<String, Object> invokeShanHeModel(StreamEventSourceListener listener, String routerCode, String bizCode, Map<String, Object> userInput) {
        Map<String, Object> res = new HashMap<>();
        try {
            final Map<String, Object> environmentInfo = getEnvironmentInfo(listener);
            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setRouterCode(routerCode);
            chatModelParam.setBizCode(bizCode);
            chatModelParam.setUserInputs(userInput);
            chatModelParam.setTimeout(5000);
            Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
            if (StringUtil.isNotBlank((String) llmResult.get("llmContent"))) {
                res.put("llmContent", llmResult.get("llmContent"));
            }
            logger.info("RobotChatbotShoppingGuideFlowNode_172Vega -> invokeShanHeModel | 山河模型Response:{}", JsonUtil.toJSONString(res));

        } catch (Throwable ex) {
            logger.error("RobotChatbotShoppingGuideFlowNode_172Vega.invokeProductRecsModel ex", ex);
        }
        return res;
    }

    @NotNull
    private Map<String, Object> getEnvironmentInfo(StreamEventSourceListener listener) {
        Map<String, Object> environmentInfo = new HashMap<>();
        environmentInfo.put("shanHeApiUrl", propertyUtil.getShanHeApiDomain());
        environmentInfo.put("shanHeEnv", propertyUtil.getShanHeApiEnv());
        environmentInfo.put("shanHeAppToken", "E05CBC9EAE98F537B1940C08B6117C96");
        environmentInfo.put("shanHeSpaceId", 5L);
        environmentInfo.put("pin", listener.getScreenItemInfo().getPin());
        environmentInfo.put("streamChatId", listener.getStreamChatId());
        return environmentInfo;
    }

    private String buildModelUserInputs(List<ChatMessageDTO> aiChatSessionMessage) {
        List<JSONObject> result = new ArrayList<>();
        int size = aiChatSessionMessage == null ? 0 : aiChatSessionMessage.size();

        // 保留前两条
        for (int i = 0; i < size; i++) {
            ChatMessageDTO msg = aiChatSessionMessage.get(i);
            if (i < 2) {
                JSONObject obj = new JSONObject();
                obj.put("role", msg.getRole());
                obj.put("content", msg.getContent());
                result.add(obj);
            } else {
                if ("user".equalsIgnoreCase(msg.getRole())) {
                    JSONObject obj = new JSONObject();
                    obj.put("role", msg.getRole());
                    obj.put("content", msg.getContent());
                    result.add(obj);
                }
            }
        }
        return JSON.toJSONString(result);
    }

    /**
     * 将 OperationProductDTO 映射为 SkuKnowledgeBaseDto
     */
    private SkuKnowledgeBaseDto convertToSkuKnowledgeBaseDto(OperationProductDTO source) {
        if (source == null) {
            return null;
        }
        SkuKnowledgeBaseDto target = new SkuKnowledgeBaseDto();

        if (source.getSkuId() != null) {
            target.setSkuId(Long.valueOf(source.getSkuId()));
        }
        target.setProductName(source.getProduct_name());
        target.setProductBrandName(joinList(source.getProduct_brand_name()));
        target.setProductSpec(source.getProduct_spec());
        target.setProductDomesticImported(source.getProduct_domestic_imported());
        target.setProductDosage(source.getProduct_dosage());
        target.setProductFunction(source.getProduct_function());
        target.setProductElement(source.getProduct_element());
        target.setProductSuitablePeople(source.getProduct_suitable_people());
        target.setProductNotSuitablePeople(source.getProduct_not_suitable_people());
        target.setProductMaterials(joinList(source.getProduct_materials()));
        target.setProductExcipients(joinList(source.getProduct_excipients()));
        target.setProductNotice(source.getProduct_notice());
        target.setProductStorage(source.getProduct_storage());
        target.setProductAllergy(source.getProduct_allergy());
        target.setProductSelling(source.getProduct_selling());
        target.setProductApprovalNo(source.getProduct_approval_no());
        target.setProductShelfLife(source.getProduct_shelf_life());
        target.setProductFeatures(source.getIngredient_features());
        target.setProductStructure(source.getProduct_element());
        // 其它可能有用的字段可放在 extendsInfo 里
        StringBuilder extendsInfo = new StringBuilder();
        if (source.getProduct_type() != null) {
            extendsInfo.append("product_type:").append(source.getProduct_type()).append(";");
        }
        if (source.getSpec_type() != null) {
            extendsInfo.append("spec_type:").append(source.getSpec_type()).append(";");
        }
        if (source.getIngredient_source() != null) {
            extendsInfo.append("ingredient_source:").append(source.getIngredient_source()).append(";");
        }
        if (source.getIngredient_form() != null) {
            extendsInfo.append("ingredient_form:").append(source.getIngredient_form()).append(";");
        }
        if (source.getScene() != null) {
            extendsInfo.append("scene:").append(source.getScene()).append(";");
        }
        target.setExtendsInfo(extendsInfo.toString());


        return target;
    }

    /**
     * 工具方法：将 List<String> 拼接为逗号分隔的字符串
     */
    private static String joinList(List<String> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        return list.stream().filter(s -> s != null && !s.isEmpty()).collect(Collectors.joining(","));
    }
}

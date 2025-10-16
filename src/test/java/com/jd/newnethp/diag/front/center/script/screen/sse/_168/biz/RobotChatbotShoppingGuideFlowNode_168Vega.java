package com.jd.newnethp.diag.front.center.script.screen.sse._168.biz;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.jd.gms.crs.enums.MapIdType;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.*;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.callable.FrontCallable;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.*;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.MapRpcWrapperRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.JdSearchSkuInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.SkuRecommendLlmMatchParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.knowledge.base.client.shanheai.dto.SkuKnowledgeAndPoolInfoDTO;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.assertj.core.util.Lists;
import org.jetbrains.annotations.NotNull;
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
 * @description: 小微导购节点
 * @date 2025/9/9 21:42
 */
public class RobotChatbotShoppingGuideFlowNode_168Vega extends SingletonScript {


    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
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

    private static final String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega->enter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        String skuKeyword = (String) binding.getVariable("skuKeyword");
        final ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();

        Map<Integer, Integer> priceRange = null;
        if (binding.hasVariable("priceRange")) {
            priceRange = (Map<Integer, Integer>) binding.getVariable("priceRange");
        }


        final SkuRecommendInChatParam chatParam = getSkuRecommendInChatParam(screenItemInfo, listener, skuKeyword);

        final SkuRecommendInChatDto skuRecommendInChatDto = skuRecommendInChatQX(listener, chatParam, priceRange);

        resultMap.put("result", skuRecommendInChatDto);
        return resultMap;
    }

    @NotNull
    private static SkuRecommendInChatParam getSkuRecommendInChatParam(ScreenItemInfo screenItemInfo, StreamEventSourceListener listener, String skuKeyword) {
        SkuRecommendInChatParam chatParam = new SkuRecommendInChatParam();
        chatParam.setScreenItemId(screenItemInfo.getScreenItemId());
        chatParam.setScreenRecordId(screenItemInfo.getScreenRecordId());
        chatParam.setStreamChatId(listener.getStreamChatId());
        chatParam.setPin(screenItemInfo.getPin());
        chatParam.setIntent("shop_assistant");
        chatParam.setSubcommand("导购-医疗器械");
        chatParam.setUserCurrentQuery(null);
        chatParam.setChatHistoryMsgs(null);
        chatParam.setSh_product_name(Collections.singletonList(skuKeyword));
        return chatParam;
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


    public SkuRecommendInChatDto skuRecommendInChatQX(StreamEventSourceListener listener, SkuRecommendInChatParam chatParam, Map<Integer, Integer> priceRange) {
        Map<String, Object> monitorParams = new HashMap<>();
        monitorParams.put("chatParam", chatParam);
        monitorParams.put("streamChatId", chatParam.getStreamChatId());
        //如果提取内容没有产品名，则返回空
        if (CollectionUtil.isEmpty(chatParam.getSh_product_name())) {
            logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX chatParam sh_product_name is null!");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        ScreenRecordParam param = new ScreenRecordParam();
        param.setScreenRecordId(chatParam.getScreenRecordId());
        param.setUserPin(chatParam.getPin());
        ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
        if (Objects.isNull(screenRecord)) {
            logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX screenRecord not found!");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            final JSONObject config = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "qixie_shop_assistant_config", JSONObject.class, null);
            if (CollectionUtil.isEmpty(config.getJSONArray("qixie_shop_assistant_knowledgeIds"))) {
                logger.error("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX | 查询知识库ID为配置");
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
                    final FrontCallable<Map<String, Object>> querySkuCallable = FrontCallable.get(() -> getQuerySkuForQx(skuId, priceRange, chatParam.getPin()));
                    querySameSkuFuture = streamChatThreadPoolTaskExecutor.submit(querySkuCallable);
                }
            }
            //2 检索运营品 检索出3个sku，去除咨询品
            String userQuery = buildSkuValidateQuery(chatParam);
            final List<Long> knowledgeIds = config.getJSONArray("qixie_shop_assistant_knowledgeIds").toJavaList(Long.class);
            final JSONObject searchKnowledgeParam = config.getJSONObject("search_knowledge_param");
            Callable<Map<String, Object>> opSkuCallable = FrontCallable.get(() -> getOperationSkuInfoForQX(userQuery, priceRange, knowledgeIds, searchKnowledgeParam, monitorParams, chatParam.getPin()));
            Future<Map<String, Object>> opSkuFuture = streamChatThreadPoolTaskExecutor.submit(opSkuCallable);
            //3 主搜搜索品
            Map<String, Object> searchedSkusForQX = searchSkusForQX(chatParam, config.getString("search_sku_filt_type"), monitorParams, priceRange);
            logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX searchedSkusForQX：{}", JsonUtil.toJSONString(searchedSkusForQX));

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
                logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX 查询主搜品相关数据3，排除同品及同页面品后结果：{}", JsonUtil.toJSONString(searchedSkusForQX));
                //2.放入主搜搜索sku
                skuRecommendLlmMatchParams.addAll(assemblySkuRecommendLlmMatchParam3(searchedSkusForQX));
            }


            final Map<String, Object> operationSkuKnowledge = opSkuFuture.get();
            logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX 咨询品最终结果 | 查询运营品结果：{}", JSON.toJSONString(operationSkuKnowledge));
            if (MapUtils.isNotEmpty(operationSkuKnowledge)) {
                skuRecommendLlmMatchParams.addAll(assemblySkuRecommendLlmMatchParam3(operationSkuKnowledge));
            }

            //将当前商品、同品、主搜品，交给大模型选品
            List<String> matchSkus = llmChooseMatchSkus(userQuery, skuRecommendLlmMatchParams, config.getJSONObject("choose_sku_shanheConfig"), monitorParams);
            //如果选品为空，则兜底使用主搜商品
            final Set<String> mainSearchSkuIds = searchedSkusForQX.keySet();
            if (CollectionUtil.isEmpty(matchSkus)) {
                matchSkus = new ArrayList<>(mainSearchSkuIds);
                logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX 大模型选品3，无数据，使用主搜数据,matchSkus：{}", JsonUtil.toJSONString(matchSkus));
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
            logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX 咨询品最终结果：{}", JsonUtil.toJSONString(currentSku));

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
                logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX 搜索品最终结果：{}", JsonUtil.toJSONString(subMainSearchSkuIds));
                final JSONObject jsonObject = buildRecommendTextParam(subMainSearchSkuIds, priceRange, listener.getScreenItemInfo().getPin());
                if (Objects.nonNull(jsonObject)) {
                    qiXieParam.add(jsonObject);
                }
            }

            String qiXieSkudataStr = JSON.toJSONString(qiXieParam);
            qiXieSkudataStr = JSON.toJSONString(qiXieSkudataStr, SerializerFeature.WriteNonStringKeyAsString, SerializerFeature.BrowserSecure);
            qiXieSkuData.put("nutrition_skudata", qiXieSkudataStr);

            logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX | resultSkuIds:{}", JSON.toJSONString(resultSkuIds));

            SkuRecommendInChatDto resultDto = new SkuRecommendInChatDto();
            resultDto.setStreamChatId(chatParam.getStreamChatId());
            resultDto.setPromptParams(qiXieSkuData);
            resultDto.setSku_id_list(resultSkuIds);
            monitorParams.put("recommendResult", resultDto);
            return resultDto;
        } catch (Exception e) {
            monitorParams.put("skuRecommendInChatError", true);
            monitorParams.put("skuRecommendInChatErrorMsg", e.getMessage());
            logger.error("RobotChatbotShoppingGuideFlowNode_168Vega.skuRecommendInChatQX exception:", e);
            throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR);
        } finally {
            upLog(listener.getScreenItemInfo(), monitorParams);
        }
    }

    private JSONObject buildRecommendTextParam(List<String> searchSkus, Map<Integer, Integer> priceRange, String pin) {
        final Map<String, Object> skuIdKnowledge = getSkuIdKnowledge(searchSkus, priceRange, pin);

        JSONObject jsonObject1 = new JSONObject();

        List<Object> result = new ArrayList<>();
        for (String skus : searchSkus) {
            final Object o = skuIdKnowledge.get(skus);
            if (Objects.nonNull(o)) {
                result.add(o);
            }
        }
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega -> buildRecommendTextParam | C类：{}", JsonUtil.toJSONString(result));
        if (CollectionUtil.isEmpty(result)) {
            return null;
        }
        jsonObject1.put("C类", result);
        return jsonObject1;
    }

    private List<JdSearchSkuInfo> searchSku(String key, String filt_type, String expression_key, String user_pin, String sort_type, String pagesize, Map<String, Object> monitorParams, Map<Integer, Integer> priceRange) {
        StringBuilder requestUrl = new StringBuilder(jdSearchUrlTemplate);
        if (StringUtil.isNotEmpty(key)) {
            requestUrl.append("&key=");
            requestUrl.append(key);
        }
        if (StringUtil.isNotEmpty(filt_type)) {
            requestUrl.append("&filt_type=");
            requestUrl.append(filt_type);
            if (MapUtils.isNotEmpty(priceRange)) {
                final Optional<Map.Entry<Integer, Integer>> first = priceRange.entrySet().stream().findFirst();
                if (first.isPresent()) {
                    final Map.Entry<Integer, Integer> integerIntegerEntry = first.get();
                    final Integer lowerPrice = integerIntegerEntry.getKey();
                    final Integer upperPrice = integerIntegerEntry.getValue();
                    requestUrl.append(";");
                    requestUrl.append("dredisprice,L");
                    requestUrl.append(upperPrice);
                    requestUrl.append("M");
                    requestUrl.append(lowerPrice);
                }
            }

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


        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.searchSku requestUrl:{}", requestUrl);
        monitorParams.put("searchSkuUrl", requestUrl.toString());
        String searchResult = HttpUtil.getForEntity(requestUrl.toString(), null);
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.searchSku searchResult:{}", searchResult);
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


    private Map<String, Object> getQuerySkuForQx(String querySkuId, Map<Integer, Integer> priceRange, String pin) {
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.getQuerySkuForQx 查询咨询品相关数据1，开始入参querySkuId:{}", querySkuId);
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
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.getQuerySkuForQx 查询咨询品相关数据2，同品skuIds:{}", JsonUtil.toJSONString(groupSkuIds));
        Map<String, List<String>> mapResult = mapRpcWrapperRpc.querySkuIdOnShelvesFromColorSize(RxClientUtil.getNhpClientInfo(), Collections.singleton(querySkuId), MapIdType.CHILDREN_GET_ALL);
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.getQuerySkuForQx 查询咨询品相关数据3，同页面品接口原始返回结果：{}", JsonUtil.toJSONString(mapResult));
        if (Objects.nonNull(mapResult) && !mapResult.isEmpty()) {
            List<String> skuIds = mapResult.values().stream().filter(Objects::nonNull).flatMap(List::stream).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(skuIds)) {
                //加入同页面品
                allSkuIds.addAll(skuIds);
            }
        }
        final Map<String, Object> skuIdKnowledge = getSkuIdKnowledge(new ArrayList<>(allSkuIds), priceRange, pin);

        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.getQuerySkuForQx 查询咨询品相关数据6，同页面品相关数据最终结果skuIds：{}", JsonUtil.toJSONString(allSkuIds));
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.getQuerySkuForQx 查询咨询品相关数据6，同页面品相关数据最终结果：{}", JsonUtil.toJSONString(skuIdKnowledge));
        return skuIdKnowledge;
    }

    private Map<String, Object> searchSkusForQX(SkuRecommendInChatParam chatParam, String filt_type, Map<String, Object> monitorParams, Map<Integer, Integer> priceRange) {
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.searchSkusForQX 查询主搜品相关数据1");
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
        List<JdSearchSkuInfo> jdSearchSkuInfos = searchSku(String.join("|", keywords), filt_type, null, chatParam.getPin(), sort_type, pagesize, monitorParams, priceRange);
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega -> searchSkusForQX | jdSearchSkuInfos:{}", JSON.toJSONString(jdSearchSkuInfos));
        if (CollectionUtil.isEmpty(jdSearchSkuInfos)) {
            return new HashMap<>();
        }

        jdSearchSkuInfos = jdSearchSkuInfos.subList(0, Math.min(jdSearchSkuInfos.size(), 20));
        List<String> skuIds = jdSearchSkuInfos.stream().map(JdSearchSkuInfo::getSkuid).collect(Collectors.toList());
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.searchSkusForQX 查询主搜品相关数据2 skuIds，搜索结果：{}", JsonUtil.toJSONString(skuIds));
        final Map<String, Object> skuIdKnowledge = getSkuIdKnowledge(skuIds, priceRange, chatParam.getPin());
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.searchSkusForQX 查询主搜品相关数据2，搜索结果：{}", JsonUtil.toJSONString(skuIdKnowledge));
        return skuIdKnowledge;
    }

    private Map<String, Object> getSkuIdKnowledge(List<String> skuIds, Map<Integer, Integer> priceRange, String pin) {

        boolean hasPrice = false;
        Integer lower = null;
        Integer upper = null;
        if (MapUtils.isNotEmpty(priceRange)) {
            final Optional<Map.Entry<Integer, Integer>> first = priceRange.entrySet().stream().findFirst();
            if (first.isPresent()) {
                final Map.Entry<Integer, Integer> integerIntegerEntry = first.get();
                lower = integerIntegerEntry.getKey();
                upper = integerIntegerEntry.getValue();
                hasPrice = true;
            }
        }


        Map<String, ProductInfo> productInfoMap = browseHistoryApiRpc.getProductInfoIncludePrice(skuIds, pin);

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
            if (hasPrice) {
                final String price = getPrice(productInfo);
                if (Objects.isNull(price)) {
                    continue;
                }
                final BigDecimal jdbPrice = new BigDecimal(productInfo.getJdPrice());
                final BigDecimal lowPrice = new BigDecimal(lower);
                final BigDecimal upPrice = new BigDecimal(upper);

                final int i = lowPrice.compareTo(jdbPrice);
                final int i1 = jdbPrice.compareTo(upPrice);
                if (i > 0 || i1 > 0) {
                    continue;
                }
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

    public String getPrice(ProductInfo productInfo) {
        if (productInfo.getJdPrice() != null && !productInfo.getJdPrice().isEmpty()) {
            return productInfo.getJdPrice();
        }
        if (productInfo.getFinalPrice() != null && !productInfo.getFinalPrice().isEmpty()) {
            return productInfo.getFinalPrice();
        }
        if (productInfo.getShowPrice() != null && !productInfo.getShowPrice().isEmpty()) {
            return productInfo.getShowPrice();
        }
        if (productInfo.getLinePrice() != null && !productInfo.getLinePrice().isEmpty()) {
            return productInfo.getLinePrice();
        }
        return null;
    }


    private List<String> llmChooseMatchSkus(String userQuery, List<SkuRecommendLlmMatchParam> skuRecommendLlmMatchParams, JSONObject shanHeConfig, Map<String, Object> monitorParams) {
        List<String> llmMatchSkuIds = new ArrayList<>();
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega llmChooseMatchSkus 大模型选品1，入参userQuery:{},skuRecommendLlmMatchParams:{}", userQuery, JsonUtil.toJSONString(skuRecommendLlmMatchParams));
        try {
            JSONObject skuRecommendInChatConfig = getSkuRecommendInChatConfig();
            Integer timeOutSec = 2500;
            if (Objects.nonNull(skuRecommendInChatConfig) && skuRecommendInChatConfig.containsKey("llmChooseSkuTimeOutMilliSec")) {
                timeOutSec = skuRecommendInChatConfig.getInteger("llmChooseSkuTimeOutMilliSec");
            }
            String loggerId = MDC.get(SystemConstant.RX_LOGID);
            String traceloggerId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            streamChatThreadPoolTaskExecutor.submit(() -> {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.RX_LOGID, loggerId);
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceloggerId);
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
                    logger.info("RobotChatbotShoppingGuideFlowNode_168Vega llmChooseMatchSkus 大模型选品2，没返回结果");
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
                logger.info("RobotChatbotShoppingGuideFlowNode_168Vega llmChooseMatchSkus 大模型选品2，选品结果：{}", JsonUtil.toJSONString(llmMatchSkuIds));
            }).get(timeOutSec, TimeUnit.MILLISECONDS);
        } catch (Exception ex) {
            monitorParams.put("isLlmChooseMatchSkusError", true);
            monitorParams.put("llmChooseMatchSkusError", ex.getMessage());
            logger.info("RobotChatbotShoppingGuideFlowNode_168Vega llmChooseMatchSkus 大模型选品异常：", ex);
        }
        return llmMatchSkuIds;
    }


    private Map<String, Object> getOperationSkuInfoForQX(String searchContent, Map<Integer, Integer> priceRange, List<Long> knowledgeIds, JSONObject searchKnowledgeParam, Map<String, Object> monitorParams, String pin) {
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.getOperationSkuInfoForQX 查询运营品相关数据1，searchContent：{}", searchContent);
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
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.getOperationSkuInfoForQX 查询运营品相关数据2，知识库返回结果：{}", JsonUtil.toJSONString(skuWithPoolInfoDTOS));

        if (CollectionUtil.isEmpty(skuWithPoolInfoDTOS)) {
            return new HashMap<>();
        }
        final List<String> collect = skuWithPoolInfoDTOS.stream().map(x -> String.valueOf(x.getSkuId())).collect(Collectors.toList());
        final Map<String, Object> skuIdKnowledge = getSkuIdKnowledge(collect, priceRange, pin);
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega.getOperationSkuInfoForQX 查询运营品相关数据4，未过滤前结果：{}", JsonUtil.toJSONString(skuIdKnowledge));
        return skuIdKnowledge;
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


    private JSONObject assemblyNoConstructSkuContext(Object jsonObject, String needsStr, String type) {
        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put(type, jsonObject);
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega -> assemblyNoConstructSkuContext | {}：{}", type, JSON.toJSONString(jsonObject1));
        return jsonObject1;
    }


    private JSONObject getSkuRecommendInChatConfig() {
        return duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "robot_skuRecommendInChat_config", JSONObject.class, null);
    }

    private List<String> llmChooseMatchSkus(SkuRecommendInChatParam chatParam, List<SkuRecommendLlmMatchParam> skuRecommendLlmMatchParams, Map<String, Object> monitorParams) {
        CallerInfo llmRewriteUserQueryCaller = UmpUtil.getInstance().start("com.jd.newnethp.diag.front.center.service.screenTool.impl.RobotChatbotShoppingGuideFlowNode_168Vega.llmChooseMatchSkus");
        List<String> llmMatchSkuIds = new ArrayList<>();
        logger.info("RobotChatbotShoppingGuideFlowNode_168Vega llmChooseMatchSkus 大模型选品1，skuRecommendLlmMatchParams:{}", JsonUtil.toJSONString(skuRecommendLlmMatchParams));
        try {
            JSONObject skuRecommendInChatConfig = getSkuRecommendInChatConfig();
            Integer timeOutSec = 3500;
            if (Objects.nonNull(skuRecommendInChatConfig) && skuRecommendInChatConfig.containsKey("llmChooseSkuTimeOutMilliSec")) {
                timeOutSec = skuRecommendInChatConfig.getInteger("llmChooseSkuTimeOutMilliSec");
            }
            String loggerId = MDC.get(SystemConstant.RX_LOGID);
            String traceloggerId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
            streamChatThreadPoolTaskExecutor.submit(() -> {
                if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, loggerId);
                }
                if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, traceloggerId);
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
                logger.info("RobotChatbotShoppingGuideFlowNode_168Vega llmChooseMatchSkus 大模型选品2，shanHeLlmCompletionsDto:{}", JsonUtil.toJSONString(shanHeLlmCompletionsDto));
                if (Objects.isNull(shanHeLlmCompletionsDto) || CollectionUtil.isEmpty(shanHeLlmCompletionsDto.getChoices())) {
                    logger.info("RobotChatbotShoppingGuideFlowNode_168Vega llmChooseMatchSkus 大模型选品3，没返回结果");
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
                logger.info("RobotChatbotShoppingGuideFlowNode_168Vega llmChooseMatchSkus 大模型选品3，选品结果：{}", JsonUtil.toJSONString(llmMatchSkuIds));
                UmpUtil.getInstance().end(llmRewriteUserQueryCaller);
            }).get(timeOutSec, TimeUnit.MILLISECONDS);
        } catch (Exception ex) {
            monitorParams.put("isLlmChooseMatchSkusError", true);
            monitorParams.put("llmChooseMatchSkusError", ex.getMessage());
            logger.info("RobotChatbotShoppingGuideFlowNode_168Vega llmChooseMatchSkus 大模型选品异常：", ex);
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

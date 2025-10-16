package com.jd.newnethp.diag.front.center.script.screen.sse._168.biz;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.callable.FrontCallable;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.export.patient.screen.dto.SkuRecommendInChatDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.AbstractChatbotStreamListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import groovy.lang.Binding;
import org.apache.commons.collections4.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 小微怎么挑节点
 * @date 2025/9/8 17:39
 */
public class RobotChatbotHowSelectNode_168BizVega extends SingletonScript {

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    @Qualifier("jimRedisAiRobotService")
    private JimRedisService jimRedisAiRobotService;

    private static final List<String> skuRecommendTextConfigs = new ArrayList<>();
    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;
    @Autowired
    private VegaService vegaService;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;

    static {
        skuRecommendTextConfigs.addAll(Arrays.asList(
                "我已了解您的选品需求，结合您的购物偏好检索京东海量商品库，为您挑选最匹配的商品。<br>",
                "已接收到您的需求，我正在分析并结合实时商品数据，为您甄选最匹配的商品推荐清单。<br>",
                "我已开始为您定制专属推荐，根据您的需求，从海量商品库中匹配最适合您的优选好物。<br>",
                "我正在结合您的需求进行智能商品匹配，从众多优质商品中精选最适合您的产品。<br>",
                "嗯嗯，我了解您的商品挑选需求了，结合商品特点和偏好特征，为您定制商品推荐清单。<br>",
                "已经启动个性化推荐引擎，正在结合商品特性，为您筛选最匹配的优质商品推荐。<br>",
                "我明白您的需求啦，正在通过智能分析引擎，从海量商品库中为您精准匹配商品选择。<br>",
                "正在为您进行全方位商品搜索，基于您的选品需求，从京东商品库中筛选最符合的精品。<br>",
                "正在为您定制专属推荐方案，结合您的需求，从众多优质商品中精心挑选最适合您的产品。<br>",
                "好的，我明白您的需求了，正在分析和检索，从京东海量商品库中为您精选最匹配的商品。<br>"
        ));

    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotHowSelectNode_168BizVega-->enter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);

        JSONObject bizData = listener.getVariable("customBiz", JSONObject.class);
        if (MapUtils.isEmpty(bizData)) {
            return resultMap;
        }
        String bizCode = bizData.getString("bizCode");

        if (Objects.isNull(bizCode)) {
            return resultMap;
        }

        if (!Objects.equals(bizCode, "howSelect")) {
            return resultMap;
        }

        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();

        //获取业务标识
        String round = bizData.getString("round");

        if (StringUtil.isBlank(round)) {
            return resultMap;
        }

        final String consultSkuId = jimRedisService.get(RobotRedisKeyUtil.getLastConsultSkuRedisKey(screenItemInfo.getPin(), screenItemInfo.getSid()));
        if (StringUtil.isBlank(consultSkuId)) {
            return resultMap;
        }

        //第一轮，生成欢迎语，构造送礼对象卡片
        if (round.equals("0")) {
            executeRound0(resultMap, listener, consultSkuId);
        }
        //第二轮，发送补充信息卡片
        if (round.equals("1")) {
            executeRound1(resultMap, bizData, listener, consultSkuId);
        }
        //第三轮，推荐合适商品
        if (round.equals("2")) {
            executeRound2(resultMap, bizData, listener);
        }

        return resultMap;
    }

    private Map<String, Object> getSkuRawKnowledge(Long skuId, String scene) {
        KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
        queryParam.setSkuId(skuId);
        queryParam.setScene(scene);
        return this.knowledgeBaseInfoClientRpc.searchSkuRawKnowledge(queryParam);
    }

    private void executeRound2(Map<String, Object> resultMap, JSONObject customBizData, StreamEventSourceListener listener) {

        //随机导购文案输出
        Collections.shuffle(skuRecommendTextConfigs);
        listener.onLLmTextEvent(skuRecommendTextConfigs.get(0));

        //解析价格区间
        JSONObject contentJson = JsonUtil.parseObject(listener.getParam().getQuery().getContent());
        final String selectContent = contentJson.getString("text");
        logger.info("RobotChatbotHowSelectNode_168BizVega -> executeRound2 | selectContent:{}", selectContent);

        JSONObject customJsonData = JsonUtil.parseObject(listener.getParam().getQuery().getCustomJsonData());
        final List<String> history = addToHistory(customJsonData.getJSONObject("customBiz").getString("history"), selectContent);

        final Map<String, String> parseSelectCondition = parseSelectCondition(selectContent);
        logger.info("RobotChatbotHowSelectNode_168BizVega -> executeRound2 | parseSelectCondition:{}", JSON.toJSONString(parseSelectCondition));
        //检索导购商品
        String skuKeyword = customBizData.getString("skuKeyword");
        Map<String, Object> scriptParam = new HashMap<>();
        scriptParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
        scriptParam.put("priceRange", parseAmountRange(parseSelectCondition.get("预算区间")));
        String searchCondition = getSearchCondition(skuKeyword, parseSelectCondition);
        scriptParam.put("skuKeyword", searchCondition);
        Object vegaResult = vegaService.executeScript("RobotChatbotShoppingGuideFlowNode_168Vega", scriptParam);
        SkuRecommendInChatDto skuRecommendInChatDto;
        if (Objects.nonNull(vegaResult)) {
            Map map = (Map) vegaResult;
            skuRecommendInChatDto = (SkuRecommendInChatDto) map.get("result");
        } else {
            skuRecommendInChatDto = null;
        }

        if (CollectionUtil.isEmpty(skuRecommendInChatDto.getSku_id_list())) {
            logger.info("RobotChatbotHowSelectNode_168BizVega -> 导购选品为空");
            resultMap.put("isFinish", false);
            return;
        }

        FrontCallable<Void> buildGiftCardCallable = FrontCallable.get(() -> {
            Map<String, String> skuRecommendReason = new HashMap<>();
            try {
                skuRecommendReason = getSkuRecommendReason(listener, skuRecommendInChatDto, history);
            } catch (Exception e) {
                logger.error("RobotChatbotHowSelectNode_168BizVega -> executeRound2 | error", e);
            }
            //构造商品卡片（调用排行榜接口）
            buildGiftCard(listener, skuKeyword, skuRecommendInChatDto.getSku_id_list(), skuRecommendReason);
            return null;
        });
        final Future<Void> submit = streamChatThreadPoolTaskExecutor.submit(buildGiftCardCallable);

        //调用山河id输出导购描述话术
        final Map<String, Object> environmentContextKey = getEnvironmentInfo(listener);
        Map<String, Object> userInput = new HashMap<>();
        userInput.put("skuInfo", skuRecommendInChatDto.getPromptParams());
        userInput.put("history", history);
        invokeHowSelectStreamModel(listener, "2", resultMap, userInput, environmentContextKey);

        try {
            submit.get();
        } catch (Exception e) {
            logger.error("RobotChatbotHowSelectNode_168BizVega -> executeRound2 | 发送怎么挑卡片失败", e);
        }
        resultMap.put("isFinish", true);
    }

    private String getSearchCondition(String skuKeyword, Map<String, String> parseSelectCondition) {
        if (MapUtils.isEmpty(parseSelectCondition)) {
            return skuKeyword;
        }
        parseSelectCondition.remove("预算区间");

        final Collection<String> values = parseSelectCondition.values();

        String result = skuKeyword;
        if (CollectionUtil.isNotEmpty(values)) {
            StringBuilder builder = new StringBuilder(result);
            for (String value : values) {
                builder.append(" ").append(value);
            }
            result = builder.toString();
        }
        result = result.replace("无要求", "").replace("未补充", "").replace("未填写", "").trim();
        logger.info("RobotChatbotHowSelectNode_168BizVega -> getSearchCondition | getSearchCondition.result:{}", result);
        return result;
    }

    private Map<String, String> getSkuRecommendReason(StreamEventSourceListener listener, SkuRecommendInChatDto skuRecommendInChatDto, List<String> history) {
        List<CompletableFuture<Map.Entry<String, String>>> futures = new ArrayList<>();

        //异步调用山河id生成推荐理由
        for (String s : skuRecommendInChatDto.getSku_id_list()) {
            String skuId = s;
            CompletableFuture<Map.Entry<String, String>> future = CompletableFuture.supplyAsync(() -> {
                String reason = getSkuRecommendReason(listener, skuId, history);
                return new AbstractMap.SimpleEntry<>(skuId, reason);
            }, streamChatThreadPoolTaskExecutor);
            futures.add(future);
        }

        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );

        CompletableFuture<Map<String, String>> resultFuture = allFutures.thenApply(v -> futures.stream()
                .map(f -> {
                    try {
                        return f.get(); // 用get可以处理异常
                    } catch (Exception e) {
                        logger.error("获取SKU推荐理由失败", e);
                        return new AbstractMap.SimpleEntry<>("", "获取失败");
                    }
                })
                .filter(entry -> entry.getKey() != null && !entry.getKey().isEmpty())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));

        Map<String, String> skuRecommendReason = resultFuture.join();
        logger.info("RobotChatbotHowSelectNode_168BizVega -> executeRound2 | skuRecommendReason:{}", JSON.toJSONString(skuRecommendReason));
        return skuRecommendReason;
    }

    private String getSkuRecommendReason(StreamEventSourceListener listener, String skuId, Object history) {
        String llmContent = null;
        try {
            logger.info("RobotChatbotHowSelectNode_168BizVega -> getSkuRecommendReason | skuId:{}", skuId);
            final Map<String, Object> environmentInfo = getEnvironmentInfo(listener);
            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setTimeout(5000);
            chatModelParam.setRouterCode("chatbot.xiaowei.howSelect");
            chatModelParam.setBizCode("chatbot.xiaowei.howSelectRecReason");

            Object skuInfo = null;
            Map<String, Object> rawKnowledge = getSkuRawKnowledge(Long.valueOf(skuId), "jdhKnowledgeBaseQixieSearch");
            if (MapUtils.isNotEmpty(rawKnowledge)) {
                skuInfo = rawKnowledge;
            } else {
                final SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(skuId);
                skuInfo = skuInfoDTO.getSkuName();
            }

            Map<String, Object> userInputs = new HashMap<>();
            userInputs.put("skuInfo", skuInfo);
            userInputs.put("history", history);
            chatModelParam.setUserInputs(userInputs);
            Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
            llmContent = (String) llmResult.get("llmContent");
        } catch (Exception e) {
            logger.info("RobotChatbotHowSelectNode_168BizVega -> getSkuRecommendReason | error", e);
        }
        logger.info("RobotChatbotHowSelectNode_168BizVega -> getSkuRecommendReason | skuId:{},reason:{}", skuId, llmContent);
        return llmContent;
    }


    private void buildGiftCard(StreamEventSourceListener listener, String skuKeyword, List<String> skuIds, Map<String, String> skuRecommendReason) {

        Map<String, Object> param = new HashMap<>();
        param.put("screenItemInfo", listener.getScreenItemInfo());
        param.put("skuIdList", skuIds);
        param.put("product_names", Collections.singletonList(skuKeyword));
        param.put("skuRecommendReason", skuRecommendReason);

        final Object attachment = vegaService.executeScript("BuildHowSelectSkuCardAttachment", param);
        if (Objects.nonNull(attachment)) {
            listener.onTokenAfterAttachmentEvent(Collections.singletonList(attachment));
        }
        listener.putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName.hideMessageTool, true);
    }


    public static Map<String, String> parseSelectCondition(String input) {
        Map<String, String> map = new LinkedHashMap<>();

        input = input.replace(" ", ",").replace("\\n", ",").replace(":,", ":");
        // 按空格或换行分割
        String[] pairs = input.split(",");
        for (String pair : pairs) {
            // 按冒号分割
            String[] kv = pair.split(":", 2); // 最多分成两部分
            if (kv.length == 2) {
                String key = kv[0].trim();
                String value = kv[1].trim();
                map.put(key, value);
            }
        }
        return map;
    }


    private Map<Integer, Integer> parseAmountRange(String input) {
        logger.info("RobotChatbotHowSelectNode_168BizVega -> parseAmountRange | input:{}", input);
        Map<Integer, Integer> res = new HashMap<>();
        if (StringUtil.isBlank(input)) {
            return res;
        }
        input = input.replace("内", "下");
        if (input.endsWith("元以下")) {
            String numStr = input.replace("元以下", "");
            int upper = Integer.parseInt(numStr);
            res.put(0, upper);
        } else if (input.endsWith("元以上")) {
            String numStr = input.replace("元以上", "");
            int lower = Integer.parseInt(numStr);
            res.put(lower, 20000);
        } else if (input.contains("-") && input.endsWith("元")) {
            String rangeStr = input.replace("元", "");
            String[] parts = rangeStr.split("-");
            if (parts.length == 2) {
                int lower = Integer.parseInt(parts[0]);
                int upper = Integer.parseInt(parts[1]);
                res.put(lower, upper);
            }
        }
        logger.info("RobotChatbotHowSelectNode_168BizVega -> parseAmountRange | res:{}", JSON.toJSONString(res));
        return res;
    }

    private void executeRound0(Map<String, Object> resultMap, StreamEventSourceListener listener, String skuId) {

        // 山河相关
        final Map<String, Object> environmentContextKey = getEnvironmentInfo(listener);

        Map<String, Object> userInput = new HashMap<>();
        final SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(skuId);
        userInput.put("skuName", skuInfoDTO.getSkuName());
        final Map<String, Object> map = invokeHowSelectStreamModel(listener, "0", resultMap, userInput, environmentContextKey);
        listener.onLLmEvaluateTextEvent("", false);
        String skuKeyword = null;
        List<String> people = Arrays.asList("自己", "对象", "长辈", "朋友");
        if (MapUtils.isNotEmpty(map)) {
            skuKeyword = (String) map.get("skuKeyword");
            final JSONObject redisContent = getRedisContent(skuKeyword);
            if (redisContent != null) {
                people = JSON.parseArray(redisContent.getString("people"), String.class);
            }
        }
        List<String> history = new ArrayList<>();
        history.add("user:" + skuKeyword + "怎么挑");
        history.add("assistant:" + map.get("textResponse"));

        Map<String, Object> nextBizData = new HashMap<>();
        nextBizData.put("bizCode", "howSelect");
        nextBizData.put("round", "1");
        nextBizData.put("skuKeyword", skuKeyword);
        nextBizData.put("history", history);
        nextBizData.put("people", people);

        Map<String, Object> customBizMap = new HashMap<>();
        Map<String, Object> bizCode = new HashMap<>(nextBizData);
        customBizMap.put("customBiz", bizCode);

        JSONObject cardObj = new JSONObject();
        cardObj.put("data", buildTemplate(people, skuKeyword, history, nextBizData));
        cardObj.put("lastEnd", true);
        cardObj.put("position", "list");
        cardObj.put("code", "00010266");
        listener.onAttachmentEvent(Collections.singletonList(cardObj));
        listener.onCustomBizDataEvent(customBizMap);

        resultMap.put("isFinish", true);
    }

    private JSONObject getRedisContent(String skuKeyword) {
        final String skuKeywordKey = RobotRedisKeyUtil.getRobotChatbotXiaoWeiHowSelectSkuKeyword(skuKeyword);
        final String s = jimRedisAiRobotService.get(skuKeywordKey);
        logger.info("RobotChatbotHowSelectNode_168BizVega -> getRedisContent | redisKey:{},result:{}", skuKeywordKey, s);
        if (StringUtil.isNotBlank(s)) {
            return JSON.parseObject(s);
        }
        return null;
    }

    private JSONObject buildTemplate(List<String> people, String skuKeyword, List<String> history, Map<String, Object> nextBizData) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("subTitle", "若无合适选项（单选），也可以打字直接告诉我");
        jsonObject.put("isMultiSelect", false);
        jsonObject.put("showConfirm", false);
        jsonObject.put("buttonText", "确认");
        jsonObject.put("text", "请选择商品使用对象");
        List<JSONObject> itemList = new ArrayList<>();
        for (String person : people) {
            JSONObject jo = new JSONObject();
            jo.put("text", person);
            itemList.add(jo);
        }
        jsonObject.put("itemList", itemList);
        jsonObject.put("textPrefix", "给");
        jsonObject.put("textSuffix", "挑" + skuKeyword);
        jsonObject.put("customBiz", nextBizData);
        return jsonObject;
    }


    private Map<String, Object> invokeHowSelectStreamModel(StreamEventSourceListener listener, String round, Map<String, Object> resultMap, Map<String, Object> userInput, Map<String, Object> environmentInfo) {
        Map<String, Object> res = new HashMap<>();
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
        chatModelParam.setRouterCode("chatbot.xiaowei.howSelect");
        if (Objects.equals(round, "0")) {
            chatModelParam.setBizCode("chatbot.xiaowei.howSelectFirst");
        }
        if (Objects.equals(round, "1")) {
            chatModelParam.setBizCode("chatbot.xiaowei.howSelectSecond");
        }
        if (Objects.equals(round, "2")) {
            chatModelParam.setBizCode("chatbot.xiaowei.howSelectThird");
        }
        chatModelParam.setUserInputs(userInput);
        chatModelParam.setJsonPosition("end");
        chatModelParam.setJsonFlag("&&");
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
        if (StringUtil.isNotBlank((String) llmResult.get("textResponse"))) {
            res.put("textResponse", llmResult.get("textResponse"));
        }
        boolean success = (boolean) llmResult.getOrDefault("success", true);
        resultMap.put("success", success);
        if (!success) {
            resultMap.put("isFinish", true);
        }
        // 解析json
        try {
            String jsonResponse = (String) llmResult.get("jsonResponse");
            if (StringUtil.isNotBlank(jsonResponse)) {

                if (Objects.equals(round, "0")) {
                    res.put("skuKeyword", jsonResponse);
                    return res;
                }
                if (Objects.equals(round, "1")) {
                    res.put("json", jsonResponse);
                    return res;
                }
            }

        } catch (Throwable ex) {
            logger.error("RobotChatbotHowSelectNode_168BizVega.invokeHowSelectStreamModel ex", ex);
        }
        return res;
    }

    private static final String DEFAULT_OPTION = "[{\"values\":[\"男性\",\"女性\"],\"title\":\"性别\",\"type\":1},{\"values\":[\"无要求\",\"200元以下\",\"200-500元\",\"500-1000元\",\"1000元以上\"],\"title\":\"预算区间\",\"type\":1}]";

    private void executeRound1(Map<String, Object> resultMap, JSONObject bizDataObj, StreamEventSourceListener listener, String consultSkuId) {
        final List<String> history = addToHistory(bizDataObj.getString("history"), listener.getParam().getQuery().getContent());

        JSONArray option = JSON.parseArray(DEFAULT_OPTION);
        final List<String> people = JSON.parseArray(bizDataObj.getString("people"), String.class);
        final String content = listener.getParam().getQuery().getContent();
        logger.info("RobotChatbotHowSelectNode_168BizVega -> executeRound1 | content:{},people:{}", content, JSON.toJSONString(people));
        boolean flag = false;
        for (String person : people) {
            if (listener.getParam().getQuery().getContent().contains(person)) {
                flag = true;
                break;
            }
        }
        if (!flag) {
            return;
        }

        final String skuKeyword = bizDataObj.getString("skuKeyword");
        if (StringUtil.isNotBlank(skuKeyword)) {
            String resText = "您可以在下方选择预算、核心需求等信息，我会为您精心推荐最适合的" + skuKeyword;
            listener.onLLmTextEvent(resText);
            listener.onLLmEvaluateTextEvent("", false);
            final JSONObject redisContent = getRedisContent(skuKeyword);
            if (redisContent != null) {
                option = redisContent.getJSONArray("options");
            } else {
                try {
                    final Map<String, Object> environmentContextKey = getEnvironmentInfo(listener);

                    Map<String, Object> userInput = new HashMap<>();
                    final SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(consultSkuId);
                    userInput.put("skuName", skuInfoDTO.getSkuName());
                    ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentContextKey);
                    chatModelParam.setRouterCode("chatbot.xiaowei.howSelect");
                    chatModelParam.setBizCode("chatbot.xiaowei.howSelectSecond");
                    chatModelParam.setUserInputs(userInput);
                    chatModelParam.setTimeout(5000);
                    Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
                    String llmContent = (String) llmResult.get("llmContent");
                    llmContent = llmContent.replace("```json", "").replace("```", "");
                    logger.info("RobotChatbotHowSelectNode_168BizVega -> executeRound1 | llmContent:{}", llmContent);
                    option = JSON.parseArray(llmContent);
                    history.add("assistant:" + resText);
                } catch (Exception e) {
                    logger.error("RobotChatbotHowSelectNode_168BizVega -> executeRound1 | error", e);
                }
            }
        }
        //返回卡片消息内容
        final JSONObject jsonObject = buildConditionCard(option);
        JSONObject cardObj = new JSONObject();
        cardObj.put("data", jsonObject);
        cardObj.put("position", "suffix");
        cardObj.put("code", "addMoreInfoCard");
        cardObj.put("nativeId", "00010208");
        cardObj.put("lastEnd", true);
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "howSelect");
        bizData.put("round", "2");
        bizData.put("skuKeyword", bizDataObj.getString("skuKeyword"));
        bizData.put("history", history);
        cardObj.put("customBiz", bizData);
        listener.onAttachmentEvent(Collections.singletonList(cardObj));
        listener.putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName.hideMessageTool, true);
        resultMap.put("isFinish", true);
    }

    private List<String> addToHistory(String origin, String newContent) {
        final List<String> strings = JSON.parseArray(origin, String.class);
        strings.add("user" + ":" + newContent);
        return strings;
    }


    private JSONObject buildConditionCard(JSONArray option) {
        List<JSONObject> content = new ArrayList<>();

        JSONObject templateData = new JSONObject();
        Map header = new HashMap();
        header.put("title", "补充信息");
        header.put("subTitle", "补充更多诉求，帮您挑选最适合的健康好物");
        templateData.put("header", header);
        templateData.put("content", content);

        for (Object o : option) {
            JSONObject contentObj = new JSONObject();
            JSONObject item = (JSONObject) o;

            JSONObject subContent = new JSONObject();
            contentObj.put("title", item.getString("title"));
            contentObj.put("content", subContent);
            final List<String> strings = JSON.parseArray(item.getString("values"), String.class);
            List<JSONObject> values = new ArrayList<>();
            for (String string : strings) {
                JSONObject itemObj = new JSONObject();
                itemObj.put("t", string);
                values.add(itemObj);
            }
            subContent.put("type", item.getString("type"));
            subContent.put("values", values);

            content.add(contentObj);
        }

        JSONObject data = new JSONObject();
        data.put("msgType", "template2");
        data.put("nativeId", "00010208");
        data.put("templateData", templateData);

        logger.info("RobotChatbotHowSelectNode_168BizVega->buildConditionCard templateData={}", JsonUtil.toJSONString(templateData));
        return data;
    }

    @NotNull
    private Map<String, Object> getEnvironmentInfo(StreamEventSourceListener listener) {
        Map<String, Object> environmentInfo = new HashMap<>();
        environmentInfo.put("shanHeApiUrl", propertyUtil.getShanHeApiDomain());
        environmentInfo.put("shanHeEnv", propertyUtil.getShanHeApiEnv());
        environmentInfo.put("shanHeAppToken", "E05CBC9EAE98F537B1940C08B6117C96");
        environmentInfo.put("shanHeSpaceId", 15L);
        environmentInfo.put("pin", listener.getScreenItemInfo().getPin());
        environmentInfo.put("streamChatId", listener.getStreamChatId());
        return environmentInfo;
    }


}

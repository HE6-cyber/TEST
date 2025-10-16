package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.component;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.JdSearchSkuInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotAsyncTimeoutExecutorUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotLlmJsonRepairUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class RobotAdditionalRecommendFlowNode_172Vega extends SingletonScript {
    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;
    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private ChatbotAsyncTimeoutExecutorUtils chatbotAsyncTimeoutExecutorUtils;

    private static String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";

    @Override
    public Object run(Binding binding) {
        logger.info("RobotAdditionalRecommendFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        String routerPlanerResultType = processContext.getCompResult(RobotConstants.ROUTER_PLANER_RESULT, String.class);
        if (StringUtil.isNotEmpty(routerPlanerResultType)) {
            if (!"solution".equals(routerPlanerResultType) && !"productSuitable".equals(routerPlanerResultType) && !"productUnsuitable".equals(routerPlanerResultType)) {
                return result;
            }
            if ("solution".equals(routerPlanerResultType)) {
                JSONObject customBizData = listener.getCustomBizData();
                if (Objects.nonNull(customBizData)) {
                    logger.info("RobotAdditionalRecommendFlowNode_172Vega.run customBizData:{}", JSONObject.toJSONString(customBizData));
                    if (customBizData.getInteger("round") > 1) {
                        return result;
                    }
                }
            }
            if ("productSuitable".equals(routerPlanerResultType)) {
                List<String> customCardCodes = processContext.getCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY, List.class);
                //出过心智卡，不再出搭配购
                if (Objects.nonNull(customCardCodes) && customCardCodes.contains("biz_userRealFeedbackCard")) {
                    return result;
                }
            }
        } else {
            logger.info("RobotAdditionalRecommendFlowNode_172Vega.run routerPlanerResultType is empty");
            return result;
        }
        JSONObject additionalRecommendAgent = getAdditionalRecommendAgent(listener, processContext);
        if (Objects.nonNull(additionalRecommendAgent)) {
            JSONArray productTypeArr = new JSONArray();
            for (Map.Entry<String, Object> entry : additionalRecommendAgent.entrySet()) {
                String key = entry.getKey();
                if (key.matches("ProductType\\d+")) {
                    productTypeArr.add(entry.getValue());
                }
                if (key.equals("keywords")) {
                    processContext.putChatKeyWords("keywords", entry.getValue());
                }
                if (key.equals("subheading")) {
                    processContext.putChatKeyWords("subheading", entry.getValue());
                }
            }
            if (CollectionUtil.isNotEmpty(productTypeArr)) {
                processContext.putChatKeyWords("ProductType", productTypeArr);
            }
            if ("productSuitable".equals(routerPlanerResultType)) {
                buildSkuGroupCard(listener, processContext);
            }
            if ("productUnsuitable".equals(routerPlanerResultType)) {
                buildSkuCard(listener, processContext);
            }
        }
        return result;
    }

    private JSONObject getAdditionalRecommendAgent(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        Map<String, Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        if (!listener.getParam().getQuery().getType().equals("text")) {
            return null;
        }
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildStreamChatModelWithEnvironment(listener.getParam().getQuery().getContent(), environmentInfo);
        chatModelParam.setQuery(null);
        chatModelParam.setRouterCode("chatbot.nutritionist.additional_recommend");
        chatModelParam.setBizCode("nutrition_additional_recommend");
        chatModelParam.setTimeout(2000);
        GetChatMessageParamDTO param = new GetChatMessageParamDTO();
        param.setMessageNums(5);
        param.setMemoryId((String) environmentInfo.get("sessionMemoryId"));
        param.setWithExtraMessage(false);
        param.setPin(listener.getScreenItemInfo().getPin());
        List<ChatMessageDTO> chatMessage = aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(param);
        ChatMessageDTO userChatMessage = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
        Map<String, Object> userInputs = new HashMap<>();
        if (Objects.nonNull(userChatMessage)) {
            chatMessage.add(userChatMessage);
            ChatMessageDTO llmResultMessage = new ChatMessageDTO();
            llmResultMessage.setContent(processContext.getCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, String.class));
            llmResultMessage.setRole("assistant");
            chatMessage.add(llmResultMessage);
            userInputs.put("dialogue_QA", chatMessage);
        }
        chatModelParam.setUserInputs(userInputs);
        Map<String, Object> llmResultMap = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        if ((boolean) llmResultMap.getOrDefault("success", false)) {
            String llmContent = llmResultMap.getOrDefault("llmContent", "").toString();
            if (StringUtil.isEmpty(llmContent)) {
                return null;
            }
            logger.info("RobotAdditionalRecommendFlowNode_172Vega getAdditionalRecommendAgent llmContent={}", llmContent);
            return ChatbotLlmJsonRepairUtils.repairAndParse(llmContent, JSONObject.class);
        }
        return null;
    }

    private void buildSkuGroupCard(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        JSONArray productType = processContext.getChatKeyWords("ProductType", JSONArray.class);
        String keywords = processContext.getChatKeyWords("keywords", String.class);
        if (Objects.isNull(productType) || productType.size() == 0) {
            logger.info("RobotAdditionalRecommendFlowNode_172Vega buildSkuGroupCard productType is empty!");
            return;
        }
        logger.info("RobotAdditionalRecommendFlowNode_172Vega buildSkuGroupCard productType:{}", JsonUtil.toJSONString(productType));
        List<JSONObject> products = new ArrayList<>();
        List<CompletableFuture<List<JdSearchSkuInfo>>> searchFutures = new ArrayList<>();
        for (int i = 0; i < productType.size(); i++) {
            JSONObject product = new JSONObject();
            String pName = productType.getJSONObject(i).getString("name");
            product.put("pName", pName);
            product.put("pLabels", productType.getJSONObject(i).getJSONArray("tags"));
            String keyword = StringUtil.isNotEmpty(keywords) ? pName + "|" + keywords : pName;
            product.put("searchKey", keyword);
            searchFutures.add(chatbotAsyncTimeoutExecutorUtils.supplyAsyncWithTimeoutFuture(() -> searchSkus(keyword, listener.getScreenItemInfo().getPin(), product)));
            products.add(product);
        }
        if (CollectionUtil.isEmpty(searchFutures)) {
            return;
        }
        CompletableFuture<Void> allFuture = CompletableFuture.allOf(searchFutures.toArray(new CompletableFuture[0]));
        try {
            allFuture.get(1, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.error("RobotAdditionalRecommendFlowNode_172Vega buildSkuGroupCard 调用主搜超时", e);
        }
        logger.info("RobotAdditionalRecommendFlowNode_172Vega buildSkuGroupCard 调用主搜后结果:{}", JsonUtil.toJSONString(products));
        List<String> exitSkuIds = new ArrayList<>();
        List<JSONObject> exitProducts = new ArrayList<>();
        for (JSONObject product : products) {
            if (product.containsKey("skuIds")) {
                List<String> skuIds = product.getObject("skuIds", List.class);
                skuIds.removeAll(exitSkuIds);
                if (CollectionUtil.isNotEmpty(skuIds)) {
                    if (skuIds.size() > 3) {
                        skuIds = skuIds.subList(0, 3);
                    }
                    product.put("skuIds", skuIds);
                    exitSkuIds.addAll(skuIds);
                    exitProducts.add(product);
                }
            }
        }
        if (CollectionUtil.isEmpty(exitProducts)) {
            return;
        }
        if (exitProducts.size() > 1) {
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("cardTitle", "搭配使用效果更佳");
            faasParam.put("subTitle", processContext.getChatKeyWords("subheading", String.class));
            faasParam.put("products", exitProducts);
            faasParam.put("userPin", listener.getScreenItemInfo().getPin());
            Object map = vegaService.executeScript("BuildCommonSkuGroupCardVega", faasParam);
            if (Objects.nonNull(map)) {
                Map<String,Object> card = (Map<String,Object>)map;
                JSONObject trackData = new JSONObject();
                trackData.put("function_name", "营养师-搭配推荐-多产品类型");
                card.put("trackData", trackData);
                listener.onAttachmentEvent(Collections.singletonList(card));
            }
        } else {
            JSONObject productObj = exitProducts.get(0);
            Map<String, Object> faasParam2 = Maps.newHashMap();
            JSONObject bizData = new JSONObject();
            bizData.put("title","搭配使用效果更佳");
            faasParam2.put("bizData",bizData);
            faasParam2.put("product_names", Collections.singletonList(productObj.getString("searchKey")));
            faasParam2.put("skuIdList", productObj.getObject("skuIds",List.class));
            faasParam2.put("screenItemInfo", listener.getScreenItemInfo());
            Map productCard = (Map) vegaService.executeScript("RobotBuildSkuCardTemplateVega", faasParam2);
            if (Objects.nonNull(productCard) && MapUtils.isNotEmpty(productCard)) {
                JSONObject jsonObject1 = new JSONObject();
                jsonObject1.put("data", productCard);
                jsonObject1.put("position", "suffix");
                jsonObject1.put("code", "SkuCard");
                jsonObject1.put("nativeId", "00010201");
                JSONObject trackData = new JSONObject();
                trackData.put("function_name", "营养师-搭配推荐-单产品类型");
                jsonObject1.put("trackData", trackData);
                listener.onAttachmentEvent(Collections.singletonList(jsonObject1));
            }
        }
    }

    private List<JdSearchSkuInfo> searchSkus(String keyword, String userPin, JSONObject product) {
        StringBuilder requestUrl = new StringBuilder(jdSearchUrlTemplate);
        if (StringUtil.isNotEmpty(keyword)) {
            requestUrl.append("&key=");
            requestUrl.append(keyword);
        }
        String filt_type = "cid1,L27983M27983||L27546M27546[|]cid2,L9195M9195[|]catid,L12178M12178||L12163M12163";
        if (StringUtil.isNotEmpty(filt_type)) {
            requestUrl.append("&filt_type=");
            requestUrl.append(filt_type);
        }
        String expression_key = "";
        if (StringUtil.isNotEmpty(expression_key)) {
            requestUrl.append("&expression_key=");
            requestUrl.append(expression_key);
        }
        if (StringUtil.isNotEmpty(userPin)) {
            requestUrl.append("&user_pin=");
            requestUrl.append(userPin);
        }
        String sort_type = "sort_default";
        if (StringUtil.isNotEmpty(sort_type)) {
            requestUrl.append("&sort_type=");
            requestUrl.append(sort_type);
        }
        String pagesize = "5";
        if (StringUtil.isNotEmpty(pagesize)) {
            requestUrl.append("&pagesize=");
            requestUrl.append(pagesize);
        }
        logger.info("ScreenToolClientServiceImpl.searchSku requestUrl:{}", requestUrl.toString());
        String searchResult = HttpUtil.getForEntity(requestUrl.toString(), null);
        logger.info("ScreenToolClientServiceImpl.searchSku searchResult:{}", searchResult);
        if (StringUtil.isNotEmpty(searchResult)) {
            JSONObject jsonObject = JsonUtil.parseObject(searchResult);
            if (jsonObject.containsKey("Paragraph")) {
                List<JSONObject> paragraphs = JsonUtil.parseArray(jsonObject.getString("Paragraph"), JSONObject.class);
                if (CollectionUtil.isNotEmpty(paragraphs)) {
                    List<JdSearchSkuInfo> result = new ArrayList<>();
                    for (JSONObject paragraph : paragraphs) {
                        result.add(convertToJdSearchSkuInfo(paragraph));
                    }
                    if (CollectionUtil.isNotEmpty(result)) {
                        product.put("skuIds", result.stream().map(JdSearchSkuInfo::getSkuid).collect(Collectors.toList()));
                    }
                    return result;
                }
            }
        }
        return null;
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

    private void buildSkuCard(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        JSONArray productType = processContext.getChatKeyWords("ProductType", JSONArray.class);
        String keywords = processContext.getChatKeyWords("keywords", String.class);
        if (Objects.isNull(productType) || productType.size() == 0) {
            logger.info("RobotAdditionalRecommendFlowNode_172Vega buildSkuCard productType is empty!");
            return;
        }
        logger.info("RobotAdditionalRecommendFlowNode_172Vega buildSkuCard productType:{}", JsonUtil.toJSONString(productType));
        String searchKey = productType.getJSONObject(0).getString("name");
        if (StringUtil.isNotEmpty(keywords)) {
            searchKey = searchKey + "|" + keywords;
        }
        JSONObject jsonObject = executeProductNamesSkuCard(listener.getScreenItemInfo(), searchKey);
        if (Objects.nonNull(jsonObject)) {
            JSONObject trackData = new JSONObject();
            trackData.put("function_name", "营养师-不适合时推荐适合");
            jsonObject.put("trackData", trackData);
            listener.onAttachmentEvent(Collections.singletonList(jsonObject));
        }
    }

    private JSONObject executeProductNamesSkuCard(ScreenItemInfo screenItemInfo, String keyword) {
        if (StringUtil.isEmpty(keyword)) {
            logger.info("RobotAdditionalRecommendFlowNode_172Vega executeProductNamesSkuCard keyword is empty!");
            return null;
        }
        Map<String, Object> faasParam = Maps.newHashMap();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("product_names", Collections.singletonList(keyword));
        faasParam.put("param", jsonObject);
        faasParam.put("filterHaveShow", false);
        faasParam.put("screenItemInfo", screenItemInfo);
        Map resultMap = (Map) vegaService.executeScript(DuccConstant.FRONT_FASS_PREFIX + "RobotGetRecommendSkuVega", faasParam);
        List<String> skuIdList = (List<String>) resultMap.get("skuIdList");
        if (CollectionUtil.isEmpty(skuIdList) || skuIdList.size() < 3) {
            return null;
        }
        if (skuIdList.size() > 3) {
            skuIdList = skuIdList.subList(0, 3);
        }

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("product_names", Collections.singletonList(keyword));
        faasParam2.put("skuIdList", skuIdList);
        faasParam2.put("screenItemInfo", screenItemInfo);

        Map productCard = (Map) vegaService.executeScript("RobotBuildSkuCardTemplateVega", faasParam2);
        if (Objects.nonNull(productCard) && MapUtils.isNotEmpty(productCard)) {
            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("data", productCard);
            jsonObject1.put("position", "suffix");
            jsonObject1.put("code", "SkuCard");
            jsonObject1.put("nativeId", "00010201");
            return jsonObject1;
        }
        return null;
    }
}

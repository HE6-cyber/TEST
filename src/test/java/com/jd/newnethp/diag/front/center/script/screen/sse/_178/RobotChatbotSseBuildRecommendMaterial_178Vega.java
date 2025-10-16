package com.jd.newnethp.diag.front.center.script.screen.sse._178;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.service.coupon.CouponService;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse.Attachment;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description:器械AI医生-物料构建脚本
 * @date 2025/3/31 13:35
 */
public class RobotChatbotSseBuildRecommendMaterial_178Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private CouponService couponService;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Resource
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private CommentExportRpc commentExportRpc;

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega.run binding={}", JsonUtil.toJSONString(binding));
        ChatbotStreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (ChatbotStreamEventSourceListener) chatbotSseListener;
        }
        List<BusinessAttachment> cardAttachmentList = new ArrayList<>();
        if (binding.hasVariable("attachmentList")) {
            cardAttachmentList = (List<BusinessAttachment>) binding.getVariable("attachmentList");
        }
        List<ChatModelStreamingResponse.Attachment> originAttachmentList = new ArrayList<>();
        if (binding.hasVariable("originAttachmentList")) {
            originAttachmentList = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("originAttachmentList");
        }

        logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega.run attachmentList={}", JsonUtil.toJSONString(cardAttachmentList));
        Map<String, Object> chatKeyWords = new HashMap<>();
        if (binding.hasVariable("chatKeyWords")) {
            chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));

        //将主诉设置到缓存
        final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(listener.getScreenItemInfo().getPin(), listener.getStreamChatId());
        jimRedisService.setEx(redisKey, chatKeyWords.get("chief_complaint").toString(), 30, TimeUnit.DAYS);
        // 对传过来的意图按照type去重
        final Map<String, ChatModelStreamingResponse.Attachment> attachmentMap = originAttachmentList.stream()
                .collect(Collectors.toMap(
                        ChatModelStreamingResponse.Attachment::getType,
                        attachment -> attachment,
                        (k1, k2) -> k1));
        List<JSONObject> result = new ArrayList<>();

        // 开始处理卡片逻辑
        for (BusinessAttachment attachment : cardAttachmentList) {
            try {
                List<JSONObject> jsonObjectList = buildRecommendResultChatList(attachment, chatKeyWords, listener, attachmentMap);
                if (CollectionUtil.isNotEmpty(jsonObjectList)) {
                    listener.onAttachmentEvent(jsonObjectList);
                    result.addAll(jsonObjectList);
                }
            } catch (Throwable throwable) {
                logger.error("RobotChatbotSseBuildRecommendMaterial_178Vega -> buildRecommendResultChatList |attachment:{}, error:{},", attachment, throwable);
            }
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega -> buildRecommendResultChatList | result:{}", JSON.toJSONString(result));
        resultMap.put("recommend", result);
        return resultMap;
    }

    /**
     * 构建物料
     *
     * @param businessAttachment
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private List<JSONObject> buildRecommendResultChatList(BusinessAttachment businessAttachment, Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener, Map<String, ChatModelStreamingResponse.Attachment> attachmentMap) {
        if (Objects.isNull(businessAttachment)) {
            logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega -> buildRecommendResultChatList attachment为空");
            return new ArrayList<>();
        }
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        String streamChatId = listener.getStreamChatId();
        List<JSONObject> recommendResult = new ArrayList<>();
        String actionCode = businessAttachment.getActionCode();
        String chiefComplaint = "";
        if (chatKeyWords.containsKey("chief_complaint")) {
            chiefComplaint = (String) chatKeyWords.get("chief_complaint");
        }
        if (StringUtil.isEmpty(chiefComplaint)) {
            if (listener.getParam().getQuery().getType().equals("text")) {
                chiefComplaint = listener.getParam().getQuery().getContent();
            }
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega.run==>actionCode={}", actionCode);
        JSONObject bizCodeObj = listener.getCustomJsonDataVariable("customBiz", JSONObject.class);
        switch (actionCode) {
            case "guess_trace_ask":
                JSONObject traceAskCard = buildGuessTraceAsk(attachmentMap.get("guess_trace_ask"), chatKeyWords);
                if (Objects.nonNull(traceAskCard)) {
                    recommendResult.add(traceAskCard);
                }
                break;
            case "biz_realTcmCard":
                Map<String, Object> checkParam = Maps.newHashMap();
                checkParam.put("screenItemInfo", screenItemInfo);
                Map<String, Object> cardParams = new HashMap<>();
                cardParams.put("streamChatId", streamChatId);
                if (StringUtil.isNotEmpty(chiefComplaint)) {
                    cardParams.put("chief_complaint", chiefComplaint);
                }
                checkParam.put("cardParams", cardParams);
                checkParam.put("cardType", "6");
                logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega -> processItemIdRole | checkParam:{}", JsonUtil.toJSONString(checkParam));
                Map cardInfo = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
                if (Objects.nonNull(cardInfo)) {
                    JSONObject cardObj = new JSONObject();
                    cardObj.put("data", cardInfo);
                    cardObj.put("position", "suffix");
                    cardObj.put("code", "RealRoleCard");
                    cardObj.put("nativeId", "00010169");
                    recommendResult.add(cardObj);
                }
                listener.onLLmEvaluateTextEvent("", false);
                break;
            case "biz_productCard":
                JSONObject jsonObject = buildProductCard(screenItemInfo, chatKeyWords, bizCodeObj);
                if (Objects.nonNull(jsonObject)) {
                    recommendResult.add(jsonObject);
                }
                break;
            case "qa_add_infoCard":
                logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega -> buildRecommendResultChatList,chatKeyWords={},listener={},businessAttachment={}",
                        JsonUtil.toJSONString(chatKeyWords), JsonUtil.toJSONString(listener), JsonUtil.toJSONString(businessAttachment));
                //详细问诊卡片
                Attachment qaAddInfoAttachment = attachmentMap.get("qa_add_info");
                if (qaAddInfoAttachment == null) {
                    logger.error("RobotChatbotSseBuildRecommendMaterial_178Vega -> buildRecommendResultChatList,error，算法没有返回qa信息");
                }
                businessAttachment.setContent(qaAddInfoAttachment.getContent());
                JSONObject qaCardJsonObject = buildQaAddInfoCard(businessAttachment, listener, chatKeyWords, bizCodeObj);
                if (Objects.nonNull(qaCardJsonObject)) {
                    recommendResult.add(qaCardJsonObject);
                }
                break;
            case "tongue_img_resultCard":
                //构建舌诊推荐卡片和商卡
                List<JSONObject> productKeyList = new ArrayList<>();
                //舌诊结果卡
                JSONObject tongueResultCard = buildTongueResultCard(productKeyList, listener);
                if (Objects.nonNull(tongueResultCard)) {
                    //todo 构造完成直接发送，注意，recommendResult会用于上报日志
                    listener.onAttachmentEvent(Collections.singletonList(tongueResultCard));
                    //recommendResult.add(tongueResultCard);
                }
                //构造商卡发送
                JSONObject tongueResultSkuCard = buildTongueResultSkuCard(productKeyList, screenItemInfo.getPin());
                if (Objects.nonNull(tongueResultSkuCard)) {
                    recommendResult.add(tongueResultSkuCard);
                }
                break;
        }
        return recommendResult;
    }

    private JSONObject buildQaAddInfoCard(BusinessAttachment businessAttachment,
                                          ChatbotStreamEventSourceListener listener, Map<String, Object> chatKeyWords, JSONObject bizCodeObj) {
        logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega -> buildQaAddInfoCard,businessAttachment={},listener={},chatKeyWords={}",
                JsonUtil.toJSONString(businessAttachment), JsonUtil.toJSONString(listener), JsonUtil.toJSONString(chatKeyWords));
        String content = businessAttachment.getContent();
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("llm_result", content);
        faasParam.put("title_info", "{\"subTitle\":\"补充更多信息，我来帮您进一步分析（%s）\"}");
        faasParam.put("listener", listener);
        Object map = vegaService.executeScript("BuildDiagnosisInformationCollectionCardAttachment", faasParam);
        if (Objects.isNull(map)) {
            return null;
        }
        Integer round = 1;
        if (Objects.nonNull(bizCodeObj) && bizCodeObj.containsKey("round")) {
            round = bizCodeObj.getInteger("round");
            if (Objects.nonNull(round)) {
                round++;
            }
        }
        JSONObject cardData = (JSONObject) map;
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "detailed_qa_info");
        bizData.put("round", round);
        bizData.put("intent", chatKeyWords.get("intent"));
        bizData.put("subcommand", chatKeyWords.get("subcommand"));
        cardData.put("customBiz", bizData);

        //外层消息记录轮次数据
        Map<String, Object> msgCustomBiz = new HashMap<>();
        Map<String, Object> bizCode = new HashMap<>();
        bizCode.put("bizCode", "detailed_qa_info");
        bizCode.put("round", round);
        msgCustomBiz.put("customBiz", bizCode);
        listener.onCustomBizDataEvent(msgCustomBiz);
        return cardData;
    }

    private JSONObject buildProductCard(ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords, JSONObject bizCodeObj) {
        List<String> productNames = buildJdSearchKey(chatKeyWords);
        logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega->buildProductCard,productNames:{}", JsonUtil.toJSONString(productNames));
        if (chatKeyWords.containsKey("sku_id_list")) {
            List<String> skuIdList = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("sku_id_list")), String.class);
            JSONObject jsonObject = executeSkuIdListSkuCard(screenItemInfo, skuIdList, productNames);
            if (CollectionUtil.isNotEmpty(skuIdList) && Objects.isNull(jsonObject)) {
                return null;
            }
            if (Objects.nonNull(jsonObject)) {
                return jsonObject;
            }
        }
        if (CollectionUtil.isNotEmpty(productNames)) {
            JSONObject jsonObject = executeProductNamesSkuCard(screenItemInfo, productNames, chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                return jsonObject;
            }
        }
        return null;
    }

    private JSONObject buildGuessTraceAsk(ChatModelStreamingResponse.Attachment attachment, Map<String, Object> chatKeyWords) {
        if (Objects.isNull(attachment)) {
            return null;
        }
        String content = attachment.getContent();
        final JSONArray parseArray = JSON.parseArray(content);
        final JSONObject jsonObject = (JSONObject) parseArray.get(0);
        if (!jsonObject.containsKey("questions")) {
            return null;
        }
        List<String> quesList = JsonUtil.parseArray(jsonObject.getString("questions"), String.class);
        if (CollectionUtil.isEmpty(quesList)) {
            return null;
        }
        List<Map<String, Object>> traceQues = new ArrayList<>();
        for (String ques : quesList) {
            Map<String, Object> quesObj = new HashMap<>();
            quesObj.put("text", ques);
            quesObj.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/314318/36/17722/683/6878ca95Fc4087ad0/9511b7941cce22e4.png");
            traceQues.add(quesObj);
        }
        JSONObject dataObj = new JSONObject();
        dataObj.put("title", "您还可以这样问");
        dataObj.put("list", traceQues);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "guessTrackAsk");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", dataObj);
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }

    private JSONObject executeProductNamesSkuCard(ScreenItemInfo screenItemInfo, List<String> productNames, Map<String, Object> chatKeyWords) {
        if (CollectionUtil.isEmpty(productNames)) {
            return null;
        }
        List<String> stringList;
        Map<String, Object> faasParam = Maps.newHashMap();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("product_names", productNames);
        faasParam.put("param", jsonObject);
        faasParam.put("filterHaveShow", false);
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");
        Map resultMap = fassExecuteService.executeFaasScript(faasParam);
        final List<Long> skuIdList = (List<Long>) resultMap.get("skuIdList");
        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }
        stringList = skuIdList.stream().map(String::valueOf).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(stringList) || stringList.size() < 3) {
            return null;
        }
        if (stringList.size() > 3) {
            stringList = stringList.subList(0, 3);
        }

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("product_names", productNames);
        faasParam2.put("skuIdList", stringList);
        faasParam2.put("screenItemInfo", screenItemInfo);

        Map productCard = fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega"));
        if (Objects.nonNull(productCard) && MapUtils.isNotEmpty(productCard)) {
            //重置卡片标题
            if (chatKeyWords.containsKey("ProductName")) {
                StringBuilder cardTitle = new StringBuilder();
                if (chatKeyWords.containsKey("TargetUser")) {
                    cardTitle.append(chatKeyWords.get("TargetUser").toString());
                }
                if (chatKeyWords.containsKey("ProductBenefits")) {
                    cardTitle.append(chatKeyWords.get("ProductBenefits").toString());
                }
                if (chatKeyWords.containsKey("ProductBrand")) {
                    cardTitle.append(chatKeyWords.get("ProductBrand").toString());
                }
                cardTitle.append(chatKeyWords.get("ProductName").toString());
                if (chatKeyWords.containsKey("Tags")) {
                    cardTitle.append(chatKeyWords.get("Tags").toString());
                }
                Map header = (Map) productCard.get("header");
                header.put("title", cardTitle.toString());
            }
            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("data", productCard);
            jsonObject1.put("position", "suffix");
            jsonObject1.put("code", "SkuCard");
            jsonObject1.put("nativeId", "00010201");
            return jsonObject1;
        }
        return null;
    }

    private JSONObject executeSkuIdListSkuCard(ScreenItemInfo screenItemInfo, List<String> skuIdList, List<String> productNames) {
        if (CollectionUtil.isEmpty(skuIdList) || skuIdList.size() < 3) {
            return null;
        }
        if (skuIdList.size() > 3) {
            skuIdList = skuIdList.subList(0, 3);
        }
        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("product_names", productNames);
        faasParam2.put("skuIdList", skuIdList);
        faasParam2.put("screenItemInfo", screenItemInfo);

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega")));
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "SkuCard");
        jsonObject1.put("nativeId", "00010201");
        return jsonObject1;
    }

    private List<String> buildJdSearchKey(Map<String, Object> chatKeyWords) {
        if (MapUtils.isEmpty(chatKeyWords)) {
            return null;
        }
        if (!chatKeyWords.containsKey("product_names") && !chatKeyWords.containsKey("sh_product_name") && !chatKeyWords.containsKey("ProductName")) {
            return null;
        }
        List<String> keywords = new ArrayList<>();
        if (chatKeyWords.containsKey("ProductName")) {
            String ProductName = chatKeyWords.get("ProductName").toString();
            List<String> keyList = new ArrayList<>();
            keyList.add(ProductName);
            if (chatKeyWords.containsKey("TargetUser")) {
                keyList.add(chatKeyWords.get("TargetUser").toString());
            }
            if (chatKeyWords.containsKey("ProductBenefits")) {
                keyList.add(chatKeyWords.get("ProductBenefits").toString());
            }
            if (chatKeyWords.containsKey("ProductBrand")) {
                keyList.add(chatKeyWords.get("ProductBrand").toString());
            }
            if (chatKeyWords.containsKey("Tags")) {
                keyList.add(chatKeyWords.get("Tags").toString());
            }
            keywords.add(String.join("|", keyList));
        } else if (chatKeyWords.containsKey("sh_product_name")) {
            String sh_product_name = JsonUtil.toJSONString(chatKeyWords.get("sh_product_name"));
            String target_user = JsonUtil.toJSONString(chatKeyWords.get("target_user"));
            String product_benefits = JsonUtil.toJSONString(chatKeyWords.get("product_benefits"));
            String indicated_symptoms = JsonUtil.toJSONString(chatKeyWords.get("indicated_symptoms"));
            String indicated_conditions = JsonUtil.toJSONString(chatKeyWords.get("indicated_conditions"));
            String product_brand = JsonUtil.toJSONString(chatKeyWords.get("product_brand"));
            List<String> shProductNameList = JsonUtil.parseArray(sh_product_name, String.class);
            for (String pname : shProductNameList) {
                List<String> keyList = new ArrayList<>();
                keyList.add(pname);
                if (StringUtil.isNotEmpty(target_user)) {
                    keyList.addAll(JsonUtil.parseArray(target_user, String.class));
                }
                if (StringUtil.isNotEmpty(product_benefits)) {
                    keyList.addAll(JsonUtil.parseArray(product_benefits, String.class));
                }
                if (StringUtil.isNotEmpty(indicated_symptoms)) {
                    keyList.addAll(JsonUtil.parseArray(indicated_symptoms, String.class));
                }
                if (StringUtil.isNotEmpty(indicated_conditions)) {
                    keyList.addAll(JsonUtil.parseArray(indicated_conditions, String.class));
                }
                if (StringUtil.isNotEmpty(product_brand)) {
                    keyList.addAll(JsonUtil.parseArray(product_brand, String.class));
                }
                keywords.add(String.join("|", keyList));
            }
        } else {
            keywords = JsonUtil.parseArray(JsonUtil.toJSONString(chatKeyWords.get("product_names")), String.class);
        }
        return keywords;
    }

    //构建舌诊结果卡
    private JSONObject buildTongueResultCard(List<JSONObject> productKeyList, ChatbotStreamEventSourceListener listener) {
        //从listener中获取异步调用模型结果的变量，其中产品信息的做法从缓存获取（提前写入的运营库）；并将产品信息写入productKeyList，用于后续生成商卡
        String tongueTea = listener.getVariable("tongueTea", String.class);
        String tongueMedicine = listener.getVariable("tongueMedicine", String.class);
        String tonguePaste = listener.getVariable("tonguePaste", String.class);
        List<JSONObject> tabs = new ArrayList<>();
        if (StringUtil.isNotEmpty(tongueTea)) {
            tabs.add(JsonUtil.parseObject(tongueTea, JSONObject.class));
        }
        if (StringUtil.isNotEmpty(tongueMedicine)) {
            tabs.add(JsonUtil.parseObject(tongueMedicine, JSONObject.class));
        }
        if (StringUtil.isNotEmpty(tonguePaste)) {
            tabs.add(JsonUtil.parseObject(tonguePaste, JSONObject.class));
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_178Vega -> buildTongueResultCard | tabs:{}", JsonUtil.toJSONString(tabs));
        //模型结果中，没有产品推荐不展示，产品中产品名为空不展示；最多展示3个tab，每个tab最多展示2个产品
        String tongueDetectionSkusPoolKey = RobotRedisKeyUtil.getTongueDetectionSkusPoolKey();
        List<JSONObject> tabList = new ArrayList<>();
        for (JSONObject tab : tabs) {
            if (Objects.isNull(tab)) {
                continue;
            }
            JSONArray products = tab.getJSONArray("recommended_products");
            List<JSONObject> productDatas = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(products)) {
                JSONObject tabData = new JSONObject();
                for (int i = 0; i < products.size(); i++) {
                    JSONObject product = products.getJSONObject(i);
                    String productName = product.getString("product_name");
                    if (StringUtil.isEmpty(productName)) {
                        continue;
                    }
                    //构造结果tab数据
                    JSONObject productData = new JSONObject();
                    productData.put("name", productName);
                    List<String> textList = new ArrayList<>();
                    String effects = product.getString("effects");
                    if (StringUtil.isNotEmpty(effects)) {
                        effects = "功效：" + effects;
                        textList.add(effects);
                    }
                    String productOpCache = jimRedisService.hGet(tongueDetectionSkusPoolKey, productName);
                    if (StringUtil.isNotEmpty(productOpCache)) {
                        //用于接下来构造商卡的参数
                        JSONObject productCardKey = JsonUtil.parseObject(productOpCache, JSONObject.class);
                        productCardKey.put("effectsTags", product.getString("effects_tags"));
                        productKeyList.add(productCardKey);
                        if (productCardKey.containsKey("preparationMethod")) {
                            textList.add("做法：" + productCardKey.getString("preparationMethod"));
                        }
                    }
                    productData.put("data", textList);
                    productDatas.add(productData);

                    if (productDatas.size() == 2) {
                        break;
                    }
                }
                if (productDatas.size() > 0) {
                    tabData.put("products", productDatas);
                    tabData.put("title", tab.get("type"));
                    tabData.put("content", tab.get("selection_advice"));
                    tabList.add(tabData);
                }
            }
        }
        if (CollectionUtil.isEmpty(tabList)) {
            return null;
        }
        JSONObject tongueCard = new JSONObject();
        JSONObject header = new JSONObject();
        header.put("title", "体质改善建议");
        tongueCard.put("header", header);
        tongueCard.put("content", tabList);

        JSONObject cardObj = new JSONObject();
        cardObj.put("data", tongueCard);
        cardObj.put("position", "list");
        cardObj.put("code", "00010279");
        cardObj.put("nativeId", "00010279");
        return cardObj;
    }

    //构造舌诊结果下的商卡
    private JSONObject buildTongueResultSkuCard(List<JSONObject> productKeyList, String userPin) {
        //根据上文的productKeyList，通过产品名获取skuId数据（提前写入的缓存运营库），生成商卡
        if (CollectionUtil.isEmpty(productKeyList)) {
            return null;
        }
        Map<String, List<String>> productSkus = new HashMap<>();
        //查找skuId数据
        for (JSONObject jsonObject : productKeyList) {
            String skuIds = jsonObject.getString("skuId");
            if (StringUtil.isNotEmpty(skuIds)) {
                List<String> skuIdList = Arrays.stream(skuIds.split(","))
                        .collect(Collectors.toList());
                Collections.shuffle(skuIdList);
                if (skuIdList.size() > 2) {
                    skuIdList = skuIdList.subList(0, 2);
                }
                productSkus.put(jsonObject.getString("productName"), skuIdList);
            }
        }
        if (productSkus.isEmpty()) {
            return null;
        }
        List<String> allSkuIds = productSkus.values().stream().flatMap(List::stream).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(allSkuIds)) {
            return null;
        }
        Map<String, ProductInfo> productInfoBySkuIdsMap = browseHistoryApiRpc.getProductInfoIncludePrice(allSkuIds, userPin);
        Map<Long, Map> commentSummarysMap = commentExportRpc.getCommentSummarys(allSkuIds.stream()
                .map(Long::valueOf).collect(Collectors.toList()));
        //构建商卡
        List<JSONObject> contentDataList = new ArrayList<>();
        for (JSONObject productNameJson : productKeyList) {
            String genericName = productNameJson.getString("productName");
            if (!productSkus.containsKey(genericName)) {
                continue;
            }
            List<String> skuIdList = productSkus.get(genericName);
            List<JSONObject> skuList = new ArrayList<>();
            for (String skuId : skuIdList) {
                ProductInfo product = productInfoBySkuIdsMap.get(skuId);
                if (Objects.isNull(product)) {
                    break;
                }
                JSONObject skuMap = new JSONObject();
                skuMap.put("skuImg", product.getImgDfsUrl());
                skuMap.put("addCartIcon", "xxxx");
                skuMap.put("skuId", product.getSkuId());
                skuMap.put("skuName", product.getSkuName());
                skuMap.put("skuPrice", product.getJdPrice());
                skuMap.put("showPrice", product.getShowPrice());
                skuMap.put("linePrice", product.getLinePrice());
                String s = "https://item.jd.com/" + skuId + ".html";
                skuMap.put("linkUrl", s);
                if (skuMap.containsKey("linkUrl")) {
                    skuMap.put("clickType", "link");
                }
                if (MapUtils.isNotEmpty(commentSummarysMap) && commentSummarysMap.containsKey(Long.valueOf(skuId))) {
                    Map map1 = commentSummarysMap.get(Long.valueOf(skuId));
                    String skuDesc = null;
                    Object commentCountStr = map1.get("commentCountStr");
                    Object goodRateShow = map1.get("goodRateShow");
                    if (!"0".equals(commentCountStr) && !(0 == (int) goodRateShow)) {
                        skuDesc = goodRateShow + "%好评率";
                    }
                    skuMap.put("skuDesc", skuDesc);
                }
                //自营标识
                try {
                    int goodsType = goodsTypeDiscerner.discern(Long.parseLong(skuId));
                    // 返回结果就是识别出的商品类型   10：自营
                    skuMap.put("iconText", goodsType == 10 ? "自营" : null);
                } catch (NumberFormatException e) {
                }
                skuList.add(skuMap);

            }
            List skuBtnList = new ArrayList();
            Map btn = new HashMap();
            btn.put("key", genericName);
            btn.put("text", "查看更多商品");
            btn.put("clickType", "popUpEvent");
            btn.put("eventAction", "searchSku");
            if (MapUtils.isNotEmpty(btn)) {
                skuBtnList.add(btn);
            }
            JSONObject jsonObjectSku = new JSONObject();
            jsonObjectSku.put("skuList", skuList);
            jsonObjectSku.put("skuBtnList", skuBtnList);
            jsonObjectSku.put("genericName", genericName);
            if (productNameJson.containsKey("effectsTags")) {
                String[] diseaseInfoList = productNameJson.getString("effectsTags").split(",");
                jsonObjectSku.put("diseaseInfoList", diseaseInfoList);
            }
            contentDataList.add(jsonObjectSku);
        }

        if (CollectionUtils.isEmpty(contentDataList)) {
            logger.error("RobotBuildFeaturedProductCardAttachment.run contentDataList为空 ");
            return null;
        }

        JSONObject jsonObject = new JSONObject();
        JSONObject header = new JSONObject();
        header.put("title", "最匹配您体质的商品");
        header.put("subTitle", "");
        jsonObject.put("header", header);
        jsonObject.put("content", contentDataList);

        JSONObject cardObj = new JSONObject();
        cardObj.put("data", jsonObject);
        cardObj.put("position", "suffix");
        cardObj.put("code", "00010278");
        cardObj.put("nativeId", "00010278");
        return cardObj;
    }
}

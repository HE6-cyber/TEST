package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.coupon.client.domain.*;
import com.jd.coupon.soa.business.client.result.component.ComponentMatchCouponResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.mycoupon.client.result.DiscountInfo;
import com.jd.mycoupon.client.result.DiscountItem;
import com.jd.newnethp.diag.common.exchange.service.coupon.CouponService;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.AbstractChatbotStreamListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.message.center.export.constant.dongdong.ImMsgTypeEnum;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @ClassName RobotChatbotRecommendMaterialFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description 172 推卡逻辑节点
 * @Date 11:14 2025/7/23
 **/
public class RobotChatbotRecommendMaterialFlowNode_172Vega extends SingletonScript {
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
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    private static final Map<String, String> ADD_INFORMATION_DIGITAL_TYPE_MAP = new HashMap<>();
    private static final Map<String, Integer> ADD_INFORMATION_TYPE_MAP = new HashMap<>();
    private static final Set<String> EXCLUDE_OPTIONS_SET = new HashSet<>(Arrays.asList("不需要", "都没有", "不属于", "不包含", "无要求", "不选择", "无特殊习惯"));
    static {
        ADD_INFORMATION_DIGITAL_TYPE_MAP.put("身高", "厘米");
        ADD_INFORMATION_DIGITAL_TYPE_MAP.put("体重", "公斤");
        ADD_INFORMATION_DIGITAL_TYPE_MAP.put("年龄", "岁");
        ADD_INFORMATION_TYPE_MAP.put("单选", 1);
        ADD_INFORMATION_TYPE_MAP.put("多选", 2);
        ADD_INFORMATION_TYPE_MAP.put("自定义", 4);
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            Map<String,Object>  chatKeyWords = processContext.get(RobotConstants.CHAT_KEY_WORDS);
            if (chatKeyWords == null){
                chatKeyWords =new HashMap<>();
            }
            logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));
            // 获取过滤后的actionCodeList
            List<String> actionCodeList = processContext.getCompResult("actionCodeList",List.class);
            if (CollectionUtil.isEmpty(actionCodeList)){
                logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega.run actionCodeList为空，不处理推卡逻辑，直接结束");
                result.put("isFinish", true);
                return result;
            }
            logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega.run actionCodeList={}", JsonUtil.toJSONString(actionCodeList));
            // 根据actionCode构建对应的卡
            for (String actionCode : actionCodeList) {
                try {
                    List<JSONObject> jsonObjectList = buildRecommendResultChatList(actionCode,chatKeyWords, listener, processContext);
                    logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega -> buildRecommendResultChatList jsonObjectList={}", JsonUtil.toJSONString(jsonObjectList));
                } catch (Throwable throwable) {
                    logger.error("RobotChatbotRecommendMaterialFlowNode_172Vega -> buildRecommendResultChatList |actionCode:{}, error:{},", actionCode, throwable);
                }
            }
        } catch (Throwable ex) {
            logger.error("RobotChatbotRecommendMaterialFlowNode_172Vega.run ex", ex);
        }
        return result;
    }


    private List<JSONObject> buildRecommendResultChatList(String actionCode,Map<String, Object> chatKeyWords, StreamEventSourceListener listener,ChatbotFlowProcessContext processContext) {
        JSONObject bizCodeObj = listener.getCustomJsonDataVariable("customBiz", JSONObject.class);
        List<JSONObject> recommendResult = new ArrayList<>();
        String chiefComplaint = "";
        Map<String,Object> chiefComplaintMap = processContext.getCompResult(RobotConstants.CHIEF_COMPLAINT_KEY,Map.class);
        if (MapUtil.isNotEmpty(chiefComplaintMap)){
            chiefComplaint = (String) chatKeyWords.get("short_summary");
        }
        if(StringUtil.isEmpty(chiefComplaint)){
            if(listener.getParam().getQuery().getType().equals("text")) {
                chiefComplaint = listener.getParam().getQuery().getContent();
            }
        }
        switch (actionCode){
            case "guess_trace_ask":
                JSONObject traceAskCard = buildGuessTraceAsk(processContext);
                if (Objects.nonNull(traceAskCard)) {
                    recommendResult.add(traceAskCard);
                    listener.onTokenAfterAttachmentEvent(Collections.singletonList(traceAskCard));
                }
                break;
            case "biz_nutritionLineCard":
                JSONObject doctorLineEnterCard = buildDoctorLineEnterCard(listener,chiefComplaint);
                if (Objects.nonNull(doctorLineEnterCard)) {
                    recommendResult.add(doctorLineEnterCard);
                    listener.onAttachmentEvent(Collections.singletonList(doctorLineEnterCard));
                }
                break;
            case "biz_realNutritionCard":
                JSONObject realNutritionCard = buildRealNutritionCard(listener,chiefComplaint);
                if (Objects.nonNull(realNutritionCard)) {
                    recommendResult.add(realNutritionCard);
                    listener.onAttachmentEvent(Collections.singletonList(realNutritionCard));
                }
                listener.putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName.hideMessageTool,true);
                break;
            case "biz_productCard":
                JSONObject productCard = buildProductCard(listener, chatKeyWords, bizCodeObj);
                if (Objects.nonNull(productCard)) {
                    recommendResult.add(productCard);
                    listener.onAttachmentEvent(Collections.singletonList(productCard));
                }
                break;
            case "biz_couponCard":
                JSONObject couponCardData = couponSend(listener.getScreenItemInfo());
                if (Objects.nonNull(couponCardData)) {
                    JSONObject cardObj = new JSONObject();
                    cardObj.put("data", couponCardData);
                    cardObj.put("position", "list");
                    cardObj.put("code", "biz_couponCard");
                    cardObj.put("nativeId", "00010249");
                    recommendResult.add(cardObj);
                    listener.onAttachmentEvent(Collections.singletonList(cardObj));
                }
                break;
            case "biz_addInformationCard":
                //营养方案第一轮补充信息
                JSONObject addInformation = buildAddInformation(chatKeyWords, listener);
                if (Objects.nonNull(addInformation)) {
                    recommendResult.add(addInformation);
                    listener.onAttachmentEvent(Collections.singletonList(addInformation));
                }
                break;
            case "biz_giftSelectCueCard":
                JSONObject giftSelectCueCard = buildGiftSelectCueCard(chatKeyWords, bizCodeObj,listener);
                if (Objects.nonNull(giftSelectCueCard)) {
                    recommendResult.add(giftSelectCueCard);
                    listener.onAttachmentEvent(Collections.singletonList(giftSelectCueCard));
                }
                break;
//            case "biz_anticipationCard":
//                JSONObject anticipation = buildAnticipation(chatKeyWords, listener);
//                if (Objects.nonNull(anticipation)) {
//                    recommendResult.add(anticipation);
//                    listener.onAttachmentEvent(Collections.singletonList(anticipation));
//                }
//                break;
            case "biz_firstPlanProductCard":
                JSONObject firstPlanProductCard = buildNutrPlanProductCard(chatKeyWords, listener);
                if (Objects.nonNull(firstPlanProductCard)) {
                    JSONObject trackData = new JSONObject();
                    trackData.put("function_name", "营养方案-初版");
                    firstPlanProductCard.put("trackData", trackData);
                    recommendResult.add(firstPlanProductCard);
                    listener.onAttachmentEvent(Collections.singletonList(firstPlanProductCard));
                }
                break;
            case "biz_nutrPlanProductCard":
                JSONObject nutrPlanProductCard = buildNutrPlanProductCard(chatKeyWords, listener);
                if (Objects.nonNull(nutrPlanProductCard)) {
                    JSONObject trackData = new JSONObject();
                    trackData.put("function_name", "营养方案-深度");
                    nutrPlanProductCard.put("trackData", trackData);
                    recommendResult.add(nutrPlanProductCard);
                    listener.onAttachmentEvent(Collections.singletonList(nutrPlanProductCard));
                }
                break;
        }
        return recommendResult;
    }

    private JSONObject buildRealNutritionCard(StreamEventSourceListener listener,String chiefComplaint) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", listener.getScreenItemInfo());
        Map<String, Object> cardParams = new HashMap<>();
        cardParams.put("streamChatId", listener.getStreamChatId());
        if (StringUtil.isNotEmpty(chiefComplaint)) {
            cardParams.put("chief_complaint", chiefComplaint);
        }
        checkParam.put("cardParams", cardParams);
        checkParam.put("cardType", "172");
        logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega -> processItemIdRole | checkParam:{}", JsonUtil.toJSONString(checkParam));
        Map cardInfo = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
        if(Objects.nonNull(cardInfo)){
            JSONObject cardObj = new JSONObject();
            cardObj.put("data", cardInfo);
            cardObj.put("position", "list");
            cardObj.put("code", "RealRoleCard");
            cardObj.put("nativeId", "00010169");
            return cardObj;
        }
        return null;
    }


    private JSONObject buildDoctorLineEnterCard(StreamEventSourceListener listener, String chiefComplaint) {
        ScreenItemInfo screenItemInfo  = listener.getScreenItemInfo();
        String lastSkuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
        if (StringUtil.isEmpty(lastSkuId)) {
            //只有商详页场景露出
            return null;
        }
        String jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&sourceId=1&needRx=1&hy_entry=SXY_AItoManual";
        if (StringUtil.isNotEmpty(lastSkuId)) {
            jump_url += "&drugskuId=" + lastSkuId;
        }
        if (StringUtil.isNotEmpty(chiefComplaint)) {
            String robotUuid = UuidUtils.getUUID();
            String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), robotUuid);
            jimRedisService.setEx(redisKey, chiefComplaint, screenItemInfo.getSessionStrategyDurationSecond(), TimeUnit.SECONDS);
            jump_url += "&robotUuid=" + robotUuid;
        }
        JSONObject cardData = new JSONObject();
        cardData.put("defaultText", "AI回答仅供参考，详细咨询可 ");
        cardData.put("linkText", "问人工营养师");
        cardData.put("jumpUrl", jump_url);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", cardData);
        jsonObject.put("position", "suffix");
        jsonObject.put("code", "DoctorLineEnterCard");
        jsonObject.put("lastEnd", true);
        return jsonObject;
    }


    private JSONObject buildAnticipation(Map<String, Object> chatKeyWords, StreamEventSourceListener listener) {
        String group = null;
        if (chatKeyWords.containsKey("Group")) {
            group = chatKeyWords.get("Group").toString();
        }
        List<Object> anticipation = new ArrayList<>();
        if (chatKeyWords.containsKey("Anticipation")) {
            anticipation = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("Anticipation")), Object.class);
        }
        if (anticipation.isEmpty()) {
            return null;
        }
        List<Map<String, Object>> traceQues = new ArrayList<>();
        for (int i = 0; i < anticipation.size(); i++) {
            JSONObject questionJson = JSON.parseObject(JSON.toJSONString(anticipation.get(i)));
            JSONObject question = questionJson.getJSONObject("Question" + i);
            Map<String, Object> quesObj = new HashMap<>();
            quesObj.put("text", question.getString("Text"));
            quesObj.put("icon",
                    "https://img14.360buyimg.com/imagetools/jfs/t1/260485/10/24509/2727/67be8d51F7e5b43fe/175b43841f31b32b.png");
            Map<String, Object> bizData = new HashMap<>();
            bizData.put("bizCode", "personalNutritionPlan");
            bizData.put("node", "3");
            bizData.put("inputType", "label");
            bizData.put("group", group);
            // 1 + 2，后两个问题加入意图
            if (i > 0) {
                bizData.put("intent", "shop_assistant");
                bizData.put("subcommand", "导购");
                String productName = question.getString("ProductName");
                if (StringUtil.isNotBlank(productName)) {
                    bizData.put("nutrient", Collections.singletonList(productName));
                }
            } else {
                bizData.put("nutrient", chatKeyWords.get("nutrient"));
            }
            quesObj.put("customBiz", bizData);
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

    private JSONObject buildAddInformation( Map<String, Object> chatKeyWords, StreamEventSourceListener listener) {

        List<JSONObject> optionItems = new ArrayList<>();
        // 将自定义的选项添加到选项列表的末尾
        List<JSONObject> customOptionItems = new ArrayList<>();
        if (chatKeyWords.containsKey("situation")) {
            List<Object> situationList = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("situation")), Object.class);
            for (Object situation : situationList) {
                JSONObject optionItem = new JSONObject();
                JSONObject situationJson = JSON.parseObject(JSON.toJSONString(situation));
                String type = situationJson.getString("type");
                String title = situationJson.getString("title");
                optionItem.put("title", title);
                JSONObject contentItem = new JSONObject();
                contentItem.put("type", ADD_INFORMATION_TYPE_MAP.get(type));
                if (situationJson.containsKey("content")) {
                    List<JSONObject> values = situationJson.getJSONArray("content").stream().map(item -> {
                        JSONObject jsonObject = new JSONObject();
                        jsonObject.put("t", item);
                        if (EXCLUDE_OPTIONS_SET.contains(item.toString())) {
                            jsonObject.put("ex", true);
                        }
                        return jsonObject;
                    }).collect(Collectors.toList());
                    contentItem.put("values", values);
                } else {
                    contentItem.put("values", new ArrayList<>());
                }
                if ("自定义".equals(type)) {
                    contentItem.put("unit", ADD_INFORMATION_DIGITAL_TYPE_MAP.get(title));
                    contentItem.put("placeholder", "请输入" + title);
                    contentItem.put("values", new ArrayList<>());
                    optionItem.put("content", contentItem);
                    customOptionItems.add(optionItem);
                } else {
                    optionItem.put("content", contentItem);
                    optionItems.add(optionItem);
                }
            }
        }
        optionItems.addAll(customOptionItems);
        // 如果不包含补充信息卡片项，返回空
        if (CollectionUtil.isEmpty(optionItems)) {
            return null;
        }

        JSONObject bizCodeObj = listener.getCustomJsonDataVariable("customBiz", JSONObject.class);

        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "personalNutritionPlan");
        Integer node;
        if (Objects.nonNull(bizCodeObj) && bizCodeObj.containsKey("node")) {
            // 特殊处理
            if ("patientSelect".equals(bizCodeObj.getString("node"))) {
                node = 1;
            } else {
                node = bizCodeObj.getInteger("node");
            }
            node++;
        } else {
            node = 2;
        }
        bizData.put("node", node.toString());
        bizData.put("inputType", "label");
        bizData.put("cardType", "addMoreInfoCard");
        bizData.put("patientId", listener.getVariable("selectPatientId", Long.class));
        Map<String,Object> customBizMap = new HashMap<>();
        Map<String, Object> bizCode = new HashMap<>(bizData);
        bizCode.remove("inputType");
        customBizMap.put("customBiz", bizCode);
        listener.onCustomBizDataEvent(customBizMap);

        JSONObject dataObj = new JSONObject();
        JSONObject header = new JSONObject();
        header.put("title", "补充信息");
        header.put("subTitle", "补充更多信息，我帮您进一步定制私人营养方案");
        dataObj.put("header", header);
        dataObj.put("content", optionItems);
        dataObj.put("bizCode", "personalNutritionPlan");

        JSONObject templateDataObj = new JSONObject();
        templateDataObj.put("msgType", ImMsgTypeEnum.TEMPLATE2.getCode());
        templateDataObj.put("nativeId", "00010208");
        templateDataObj.put("templateData", dataObj);

        JSONObject trackData = new JSONObject();
        trackData.put("function_name", "营养定制方案");

        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "addMoreInfoCard");
        resultAddChat.put("nativeId", "00010208");
        resultAddChat.put("customBiz", bizData);
        resultAddChat.put("position", "suffix"); // list
        resultAddChat.put("data", templateDataObj);
        resultAddChat.put("trackData", trackData);
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }

    private JSONObject buildProductCard(StreamEventSourceListener listener, Map<String, Object> chatKeyWords, JSONObject bizCodeObj) {
        ScreenItemInfo screenItemInfo =listener.getScreenItemInfo();
        List<String> productNames = buildJdSearchKey(chatKeyWords);
        JSONObject trackData = null;
        if(Objects.nonNull(bizCodeObj) && "giftSelect".equals(bizCodeObj.getString("bizCode"))) {
            trackData = new JSONObject();
            trackData.put("function_name", "营养怎么挑");
            trackData.put("roundId", bizCodeObj.getInteger("node"));
        }
        logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->buildProductCard,productNames:{}", JsonUtil.toJSONString(productNames));
        if (chatKeyWords.containsKey("sku_id_list")) {
            List<String> skuIdList = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("sku_id_list")), String.class);
            JSONObject jsonObject = executeSkuIdListSkuCard(screenItemInfo, skuIdList, productNames, listener.getStreamChatId());
            if(CollectionUtil.isNotEmpty(skuIdList) && Objects.isNull(jsonObject)){
                return null;
            }
            if (Objects.nonNull(jsonObject)) {
                if(Objects.nonNull(trackData)) {
                    jsonObject.put("trackData", trackData);
                }
                return jsonObject;
            }
        }
        if (CollectionUtil.isNotEmpty(productNames)) {
            JSONObject jsonObject = executeProductNamesSkuCard(screenItemInfo, productNames, chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                if(Objects.nonNull(trackData)) {
                    jsonObject.put("trackData", trackData);
                }
                return jsonObject;
            }
        }
        return null;
    }

    private JSONObject executeSkuIdListSkuCard(ScreenItemInfo screenItemInfo, List<String> skuIdList, List<String> productNames, String streamChatId) {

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
        faasParam2.put("streamChatId", streamChatId);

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
        StringBuilder keyword = new StringBuilder();
        if (chatKeyWords.containsKey("rewriteResult")) {
            JSONObject rewriteResult = (JSONObject) chatKeyWords.get("rewriteResult");

            final String productName = rewriteResult.getString("ProductName");
            final String targetUser = rewriteResult.getString("TargetUser");
            final String productBenefits = rewriteResult.getString("ProductBenefits");
            final String tags = rewriteResult.getString("Tags");
            if (StringUtil.isNotEmpty(productName) && !Objects.equals("营养品", productName)) {
                keyword.append(productName);
                keyword.append(" ");
            }
            if (StringUtil.isNotEmpty(targetUser)) {
                keyword.append(targetUser);
                keyword.append(" ");
            }
            if (StringUtil.isNotEmpty(productBenefits)) {
                keyword.append(productBenefits);
                keyword.append(" ");
            }
            if (StringUtil.isNotEmpty(tags)) {
                try {
                    List<String> tag = JSON.parseArray(tags, String.class);
                    for (String string : tag) {
                        keyword.append(string);
                        keyword.append(" ");
                    }
                } catch (Exception e) {
                    keyword.append(tags);
                    keyword.append(" ");
                    logger.error("error", e);
                }

            }
        }
        if (StringUtil.isNotBlank(keyword.toString())) {
            return Collections.singletonList(keyword.toString());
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
        if(Objects.nonNull(productCard) && MapUtils.isNotEmpty(productCard)) {
            //重置卡片标题
            if(chatKeyWords.containsKey("ProductName")) {
                StringBuilder cardTitle = new StringBuilder();
                if (chatKeyWords.containsKey("TargetUser")){
                    cardTitle.append(chatKeyWords.get("TargetUser").toString());
                }
                if (chatKeyWords.containsKey("ProductBenefits")){
                    cardTitle.append(chatKeyWords.get("ProductBenefits").toString());
                }
                if (chatKeyWords.containsKey("ProductBrand")){
                    cardTitle.append(chatKeyWords.get("ProductBrand").toString());
                }
                cardTitle.append(chatKeyWords.get("ProductName").toString());
                if (chatKeyWords.containsKey("Tags")){
                    cardTitle.append(chatKeyWords.get("Tags").toString());
                }
                Map header = (Map) productCard.get("header");
                header.put("title",cardTitle.toString());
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

    private JSONObject buildGiftSelectCueCard(Map<String, Object> chatKeyWords, JSONObject bizCodeObj, StreamEventSourceListener listener) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->buildGiftSelectCueCard,chatKeyWords:{}", JsonUtil.toJSONString(chatKeyWords));
        if(MapUtils.isEmpty(chatKeyWords) || !chatKeyWords.containsKey("CueWords")){
            return null;
        }
        List<JSONObject> opList = new ArrayList<>();
        JSONObject option = new JSONObject();
        option.put("answer_type", "answer_single");
        option.put("answer_content", chatKeyWords.get("CueWords"));
        opList.add(option);
        String llm_result = JsonUtil.toJSONString(opList);
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("llm_result", llm_result);
        faasParam.put("bizCode", "giftSelect");
        Object map = vegaService.executeScript("BuildInformationCollectionCardAttachment", faasParam);
        if (Objects.isNull(map) ){
            return null;
        }
        JSONObject attachment = (JSONObject) map;
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "giftSelect");
        Integer node = bizCodeObj.getInteger("node");
        if(Objects.isNull(node)){
            return null;
        }else {
            node++;
        }
        bizData.put("node", node.toString());
        bizData.put("inputType", "label");
        bizData.put("keyword", bizCodeObj.getString("keyword"));
        attachment.put("customBiz", bizData);
        Map<String,Object> customBizMap = new HashMap<>();
        Map<String, Object> bizCode = new HashMap<>(bizData);
        bizCode.remove("inputType");
        customBizMap.put("customBiz", bizCode);
        listener.onCustomBizDataEvent(customBizMap);
        JSONObject trackData = new JSONObject();
        trackData.put("function_name","营养怎么挑");
        trackData.put("roundId",bizCodeObj.getInteger("node"));
        attachment.put("trackData",trackData);
        return attachment;
    }

    private JSONObject buildGuessTraceAsk(ChatbotFlowProcessContext processContext) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->buildGuessTraceAsk");
        List<String> quesList = processContext.getCompResult(RobotConstants.GUESS_TRACE_ASK_KEY, List.class);
        if (!CollectionUtil.isNotEmpty(quesList)) {
            return null;
        }
        List<Map<String, Object>> traceQues = new ArrayList<>();
        for (String ques : quesList) {
            Map<String, Object> quesObj = new HashMap<>();
            quesObj.put("text", ques);
            quesObj.put("icon", "https://img14.360buyimg.com/imagetools/jfs/t1/260485/10/24509/2727/67be8d51F7e5b43fe/175b43841f31b32b.png");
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

    private JSONObject couponSend(ScreenItemInfo screenItemInfo) {
        try {
            JSONObject couponPutKeyConfig = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "coupon_put_key_config", JSONObject.class, new JSONObject());
            //营养师优惠卷相关配置
            String putKeyType = "1";
            JSONObject config = couponPutKeyConfig.getJSONObject(putKeyType);
            if (config == null) {
                logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend,未获取到配置");
                return null;
            }
            String putKey = config.getString("putKey");
            String batchId = config.getString("batchId");
            if (StringUtil.isBlank(putKey) || StringUtil.isBlank(batchId)) {
                logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend,未获取到配置");
                return null;
            }
            BatchFindRuleResult couponRuleBatch = couponGeneralServiceRpc.findCouponRuleBatch(Arrays.asList(putKey));
            if (couponRuleBatch == null) {
                logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend,未获取到优惠卷");
                return null;
            }
            FindCouponRuleResult findCouponRuleResult = couponRuleBatch.getFindResultMap().get(putKey);
            if (findCouponRuleResult == null || findCouponRuleResult.getCouponRule() == null) {
                logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend,未获取到优惠卷");
                return null;
            }
            CouponRule couponRule = findCouponRuleResult.getCouponRule();
            if (CollectionUtil.isEmpty(couponRule.getRuleExts())) {
                logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend,未获取到优惠卷");
                return null;
            }
            //判断当前优惠价活动是否有效
            boolean effectiveDate = TimeUtil.isEffectiveDate(new Date(), couponRule.getBeginTime(), couponRule.getEndTime());
            if (!effectiveDate) {
                logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend,优惠卷已过期");
                return null;
            }
            String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend, url:{},bizCode:{}",screenItemInfo.getUrl(),bizCode);
            if ("skuDetail".equals(bizCode)) {
                String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
                if (skuId == null) {
                    logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend,未获取到skuId");
                    return null;
                }
                ComponentMatchCouponResult componentMatchCouponResult = couponService.queryMatchCouponInfo(Long.valueOf(skuId), batchId, screenItemInfo.getPin());
                if (componentMatchCouponResult == null) {
                    logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend,该sku不能使用此优惠卷");
                    return null;
                }
            }
            JSONObject testCouponIdJson = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "test_coupon_id", JSONObject.class, new JSONObject());
            String testCouponId = testCouponIdJson.getString(screenItemInfo.getPin());
            String couponId = testCouponId;
            CouponInfo couponInfo = null;
            if (StringUtil.isBlank(testCouponId)) {
                BatchGetCouponResult batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon(screenItemInfo.getPin(), couponRuleBatch);
                //发失败，快速结束，不推消息。发成功，推红包卡片
                if (batchGetCouponResult == null || batchGetCouponResult.getBaseResult() == null || 100 != batchGetCouponResult.getBaseResult().getResultCode()) {
                    logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend,发送优惠卷异常");
                    return null;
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
                    return null;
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
                return null;
            }

            JSONObject cardMsg = new JSONObject();
            cardMsg.put("couponTitle", couponGeneral.getCouponTitle());
            cardMsg.put("backGroundImage", "https://img12.360buyimg.com/imagetools/jfs/t1/232912/4/38461/157965/67bae32eFb76f8aab/8eff22cee5a312e3.png");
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
            return cardMsg;
        } catch (Throwable e) {
            logger.error("RobotChatbotRecommendMaterialFlowNode_172Vega->couponSend,error", e);
            Profiler.businessAlarm("UMPCUSTOM_ROBOT4BUILDRECOMMENDMATERIALVEGA_COUPONSEND_ERROR", String.format("RobotChatbotSseBuildRecommendMaterial_172Vega couponSend error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return null;
    }

    private JSONObject buildNutrPlanProductCard(Map<String, Object> chatKeyWords, StreamEventSourceListener listener) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->buildNutrPlanProductCard,chatKeyWords:{}", JsonUtil.toJSONString(chatKeyWords));
        if (!chatKeyWords.containsKey("ProductType")) {
            return null;
        }
        String group = chatKeyWords.containsKey("Group") ? chatKeyWords.get("Group").toString() : null;
        String sex = chatKeyWords.containsKey("Sex") ? chatKeyWords.get("Sex").toString() : null;
        List<JSONObject> productType = JsonUtil.parseArray(JsonUtil.toJSONString(chatKeyWords.get("ProductType")), JSONObject.class);

        String nutritionistOpSkuHKey = RobotRedisKeyUtil.getNutritionistOpSkuHKey();
        List<JSONObject> products = new ArrayList<>();
        for (JSONObject pType : productType) {
            String pTypeCacheStr = jimRedisService.hGet(nutritionistOpSkuHKey, pType.getString("name"));
            if (StringUtil.isEmpty(pTypeCacheStr)) {
                continue;
            }
            logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->buildNutrPlanProductCard,pTypeCacheStr:{}", pTypeCacheStr);
            List<JSONObject> skuObjs = JsonUtil.parseArray(pTypeCacheStr, JSONObject.class);
            List<String> skuIds = new ArrayList<>();
            for (JSONObject skuObj : skuObjs) {
                if (StringUtil.isNotEmpty(group) && skuObj.containsKey("group")) {
                    List<String> groups = skuObj.getObject("group", List.class);
                    logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->buildNutrPlanProductCard,groups:{}", JsonUtil.toJSONString(groups));
                    if (CollectionUtil.isNotEmpty(groups) && !groups.contains(group)) {
                        continue;
                    }
                }
                if (StringUtil.isNotEmpty(sex) && !"null".equals(sex) && skuObj.containsKey("sex")) {
                    List<String> sexs = skuObj.getObject("sex", List.class);
                    logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->buildNutrPlanProductCard,sexs:{}", JsonUtil.toJSONString(sexs));
                    if (CollectionUtil.isNotEmpty(sexs) && !sexs.contains(sex)) {
                        continue;
                    }
                }
                skuIds.add(skuObj.getString("skuid"));
            }
            if (CollectionUtil.isEmpty(skuIds)) {
                continue;
            }
            JSONObject product = new JSONObject();
            product.put("pName", pType.getString("name"));
            product.put("pLabels", pType.getJSONArray("tags"));
            String searchKey = pType.getString("name");
            if (StringUtil.isNotEmpty(group)) {
                searchKey = searchKey + "|" + group;
            }
            if (StringUtil.isNotEmpty(sex)) {
                searchKey = searchKey + "|" + sex;
            }
            product.put("searchKey", searchKey);
            product.put("skuIds", skuIds);
            products.add(product);
        }
        if (CollectionUtil.isEmpty(products)) {
            logger.info("RobotChatbotRecommendMaterialFlowNode_172Vega->buildNutrPlanProductCard,products is empty");
            return null;
        }
        String patientNameMask = null;
        // if (Objects.nonNull(listener.getScreenItemInfo().getPid())) { //这里取的不对
        if (Objects.nonNull(listener.getVariable("selectPatientId",Long.class))) {
            PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(listener.getScreenItemInfo().getPin(), listener.getVariable("selectPatientId",Long.class));
            if (Objects.nonNull(patientBaseInfoDTO)) {
                patientNameMask = patientBaseInfoDTO.getPatientNameMask();
            }
        }
        Map<String, Object> faasParam = Maps.newHashMap();
        if (StringUtil.isBlank(patientNameMask)) {
            faasParam.put("cardTitle", "为您精选的营养商品套装");
        } else {
            faasParam.put("cardTitle", patientNameMask + "营养专属推荐");
        }
        faasParam.put("products", products);
        faasParam.put("userPin", listener.getScreenItemInfo().getPin());
        Object map = vegaService.executeScript("BuildCommonSkuGroupCardVega", faasParam);
        if (Objects.isNull(map)) {
            return null;
        }
        return new JSONObject((Map<String, Object>) map);
    }

}

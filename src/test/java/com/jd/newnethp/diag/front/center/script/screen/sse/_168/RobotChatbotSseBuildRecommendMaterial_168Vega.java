package com.jd.newnethp.diag.front.center.script.screen.sse._168;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.dto.product.SkuInfoDTO;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.MainSearchProduct;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description:器械AI医生-物料构建脚本
 * @date 2025/3/31 13:35
 */
public class RobotChatbotSseBuildRecommendMaterial_168Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    @Qualifier("jimRedisAiRobotService")
    private JimRedisService jimRedisAiRobotService;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private ProductQueryRpc productQueryRpc;

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega.run binding={}", JsonUtil.toJSONString(binding));
        ChatbotStreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (ChatbotStreamEventSourceListener) chatbotSseListener;
        }
        String streamChatId = listener.getStreamChatId();
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        List<BusinessAttachment> cardAttachmentList = new ArrayList<>();
        if (binding.hasVariable("attachmentList")) {
            cardAttachmentList = (List<BusinessAttachment>) binding.getVariable("attachmentList");
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega.run attachmentList={}", JsonUtil.toJSONString(cardAttachmentList));
        Map<String, Object> chatKeyWords = new HashMap<>();
        if (binding.hasVariable("chatKeyWords")) {
            chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));

        List<JSONObject> result = new ArrayList<>();

        //将主诉设置到缓存
        final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
        jimRedisService.setEx(redisKey, chatKeyWords.get("chief_complaint").toString(), 30, TimeUnit.DAYS);

        // 开始处理卡片逻辑
        for (BusinessAttachment attachment : cardAttachmentList) {
            try {
                List<JSONObject> jsonObjectList = buildRecommendResultChatList(attachment, screenItemInfo, streamChatId, chatKeyWords, listener);
                if (CollectionUtil.isNotEmpty(jsonObjectList)) {
                    listener.onAttachmentEvent(jsonObjectList);
                    result.addAll(jsonObjectList);
                }
            } catch (Throwable throwable) {
                logger.error("RobotChatbotSseBuildRecommendMaterial_168Vega -> buildRecommendResultChatList |attachment:{}, error:{},", attachment, throwable);
            }
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega -> buildRecommendResultChatList | result:{}", JSON.toJSONString(result));
        resultMap.put("recommend", result);
        return resultMap;
    }

    /**
     * 构建物料
     *
     * @param businessAttachment
     * @param screenItemInfo
     * @param streamChatId
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private List<JSONObject> buildRecommendResultChatList(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo, String streamChatId, Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        if (Objects.isNull(businessAttachment)) {
            logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega -> buildRecommendResultChatList attachment为空");
            return new ArrayList<>();
        }
        List<JSONObject> recommendResult = new ArrayList<>();
        String actionCode = businessAttachment.getActionCode();
        logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega.run==>actionCode={}", actionCode);
        // 医生卡
        if (Objects.equals(actionCode, "biz_doctorCard")) {
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("chatKeyWords", chatKeyWords);
            checkParam.put("screenItemInfo", screenItemInfo);
            checkParam.put("streamChatId", streamChatId);
            checkParam.put("clickEvent", "withDiseaseDesc");
            final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildRecommendDoctorAttachment"));
            if (Objects.nonNull(resMap)) {
                JSONObject res = (JSONObject) resMap;
                recommendResult.add(res.getJSONObject("attachment"));
            }
        } else if (Objects.equals(actionCode, "biz_productCard")) {
            JSONObject jsonObject = buildProductCard(listener, screenItemInfo, chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_patientSelectCard")) {
            JSONObject jsonObject = buildPatientSelectCard(listener, chatKeyWords);
            recommendResult.add(jsonObject);
        } else if (Objects.equals(actionCode, "biz_realPeopleCard")) {
            String chiefComplaint = "";
            if (chatKeyWords.containsKey("chief_complaint")) {
                chiefComplaint = (String) chatKeyWords.get("chief_complaint");
            }
            final JSONArray parseArray = JSON.parseArray(businessAttachment.getContent());
            final JSONObject jsonObject = (JSONObject) parseArray.get(0);
            JSONObject resultAddChat = new JSONObject();
            executeCardType(screenItemInfo, streamChatId, jsonObject, chiefComplaint, resultAddChat);
            if (!resultAddChat.isEmpty()) {
                recommendResult.add(resultAddChat);
            }
        } else if (Objects.equals(actionCode, "additional_information")) {
            JSONObject jsonObject = buildAdditionInformationForCard(businessAttachment, screenItemInfo);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "guess_trace_ask")) {
            JSONObject jsonObject = buildGuessTraceAsk(businessAttachment, chatKeyWords, listener);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "card_quote")) {
            JSONObject jsonObject = buildReferencesCard(businessAttachment);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "card_content")) {
            JSONObject jsonObject = buildCardContent(businessAttachment);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }

        } else if (Objects.equals(actionCode, "biz_doctorLineCard")) {
            final JSONObject jsonObject = buildDoctorLineEnterCard(businessAttachment, screenItemInfo);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_mediaCard")) {
            final JSONObject jsonObject = buildMediaCard(businessAttachment, screenItemInfo);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_skuCouponCard")) {
            final JSONObject jsonObject = buildSkuCouponCard(businessAttachment, screenItemInfo);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else {
            logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega.run暂不支持的actionCode={}", actionCode);
        }
        return recommendResult;
    }

    private JSONObject buildSkuCouponCard(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo) {

        final String existKey = "robot_has_push_sku_coupon_card_" + screenItemInfo.getPin() + "_" + screenItemInfo.getScreenRecordId();
        if (jimRedisService.exsits(existKey)) {
            return null;
        }
        String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        String lastSkuId = jimRedisService.get(skuRedisKey);

        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("skuList", Collections.singletonList(lastSkuId));
        Map buildCouponAttachment = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildSkuConsultCouponAttachment"));
        if (MapUtils.isEmpty(buildCouponAttachment)) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", buildCouponAttachment);
        jsonObject.put("position", "suffix");
        jsonObject.put("code", "00010259");

        jimRedisService.setEx(existKey, "1", TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
        return jsonObject;
    }

    private JSONObject buildCardContent(BusinessAttachment businessAttachment) {

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("businessAttachment", businessAttachment);
        final Map map = fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("BuildArticleContentAttachment"));
        if (Objects.isNull(map) || MapUtils.isEmpty(map)) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", map);
        jsonObject.put("position", "list");
        jsonObject.put("code", "ArticleContentCard");

        return jsonObject;
    }

    private JSONObject buildDoctorLineEnterCard(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo) {

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("screenItemInfo", screenItemInfo);
        faasParam2.put("businessAttachment", businessAttachment);
        final Map map = fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("BuildDoctorLineEnterAttachment"));
        if (Objects.isNull(map) || MapUtils.isEmpty(map)) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", map);
        jsonObject.put("position", "suffix");
        jsonObject.put("code", "DoctorLineEnterCard");
        jsonObject.put("lastEnd", true);

        return jsonObject;
    }

    /**
     * 构造视频图片推荐卡片
     *
     * @param businessAttachment
     * @param screenItemInfo
     * @return
     */
    private JSONObject buildMediaCard(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo) {

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("screenItemInfo", screenItemInfo);
        faasParam2.put("businessAttachment", businessAttachment);
        final Map map = fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("BuildMediaCardAttachment"));
        if (Objects.isNull(map) || MapUtils.isEmpty(map)) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", map);
        jsonObject.put("position", "list");
        jsonObject.put("code", "00010271");
        jsonObject.put("nativeId", "00010271");

        return jsonObject;
    }


    /**
     * 参考来源卡
     *
     * @param businessAttachment
     * @return
     */
    private JSONObject buildReferencesCard(BusinessAttachment businessAttachment) {
        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("businessAttachment", businessAttachment);
        final Map map = fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildReferencesAttachment"));
        if (Objects.isNull(map)) {
            return null;
        }

        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "referencesCard");
        resultAddChat.put("position", "list");
        resultAddChat.put("data", map);
        resultAddChat.put("lastEnd", false);
        return resultAddChat;
    }

    private JSONObject buildProductCard(ChatbotStreamEventSourceListener listener, ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords) {
        if (chatKeyWords.containsKey("sku_id_list")) {
            final List<String> productNames = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("product_names")), String.class);
            final List<String> skuIdList = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("sku_id_list")), String.class);
            JSONObject jsonObject = executeSkuIdListSkuCard(screenItemInfo, skuIdList, productNames);
            if (Objects.nonNull(jsonObject)) {
                return jsonObject;
            }
        }
        if (chatKeyWords.containsKey("product_names")) {
            final List<String> productNames = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("product_names")), String.class);
            JSONObject jsonObject = executeProductNamesSkuCard(listener, screenItemInfo, productNames);
            if (Objects.nonNull(jsonObject)) {
                return jsonObject;
            }
        }
        return null;
    }


    private JSONObject buildPatientSelectCard(ChatbotStreamEventSourceListener listener, Map<String, Object> chatKeyWords) {
        JSONObject resultAddChat = new JSONObject();
        listener.onLLmTextEvent("\n请问您要为哪位患者咨询，正确的患者信息能帮助医生为您提供更有效的建议：");
        resultAddChat.put("code", "symptomConsult_patientSelect");
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "symptomConsult");
        bizData.put("node", "patientSelect");
        String userQuery = listener.getParam().getQuery().getContent();
        if (!chatKeyWords.containsKey("chief_complaint")) {
            chatKeyWords.put("chiefComplaint", userQuery);
        }
        bizData.put("chatKeyWords", chatKeyWords);

        resultAddChat.put("customBiz", bizData);
        resultAddChat.put("position", "list");
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }

    private JSONObject buildAdditionInformationForCard(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo) {
        String content = businessAttachment.getContent();
        final JSONArray parseArray = JSON.parseArray(content);
        final JSONObject jsonObject = (JSONObject) parseArray.get(0);
        String llm_result = jsonObject.getString("llm_result");
        if (StringUtil.isBlank(llm_result)) {
            return null;
        }
        llm_result = llm_result.replace("```", "").replace("json", "").replace("\n", "").replace(" ", "");
        logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega -> buildRecommendResultChat | 替换后的llm_result:{}", llm_result);
        final JSONObject addInfo = buildAdditionInformationCard(llm_result, screenItemInfo);
        return addInfo;
    }

    private JSONObject buildGuessTraceAsk(BusinessAttachment attachment, Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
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
        final String configTraceAsk = getConfigTraceAsk(chatKeyWords, listener);
        boolean flag = true;
        List<Map<String, Object>> traceQues = new ArrayList<>();
        for (String ques : quesList) {
            Map<String, Object> quesObj = new HashMap<>();
            if (StringUtil.isNotBlank(configTraceAsk) && flag) {
                quesObj.put("text", configTraceAsk);
                flag = false;
            } else {
                quesObj.put("text", ques);
            }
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

    private String getConfigTraceAsk(Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        String bizCode = HttpUtil.getParamFromUrl(listener.getScreenItemInfo().getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        if (!Objects.equals(ChatbotUrlBizEnum.PAGE_JDHEALTH_QXSKUDETAIL.getCode(), bizCode)) {
            return null;
        }
        if (!chatKeyWords.containsKey("subcommand")) {
            return null;
        }
        final String subcommand = (String) chatKeyWords.get("subcommand");
        if (!subcommand.startsWith("合理用药-用法用量")) {
            return null;
        }
        String lastSkuId = jimRedisService.get(RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(listener.getScreenItemInfo().getScreenRecordId().toString(), listener.getScreenItemInfo().getPin()));
        if (StringUtil.isBlank(lastSkuId)) {
            return null;
        }
        SkuInfoDTO skuInfoDTO = productQueryRpc.querySkuInfo(lastSkuId);
        if (Objects.isNull(skuInfoDTO)) {
            return null;
        }

        final String redisKey1 = RobotRedisKeyUtil.getOfflineGuessWantReplyTextRedisKey(listener.getScreenItemInfo().getScreenItemId(), skuInfoDTO.getCid().toString());
        final String cacheStr = jimRedisAiRobotService.get(redisKey1);
        logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega -> getConfigTraceAsk | cacheStr:{}", cacheStr);
        if (StringUtil.isBlank(cacheStr)) {
            return null;
        }

        final JSONObject configContent = JSON.parseObject(cacheStr, JSONObject.class);
        final String guessTraceAsk = configContent.getString("guessTraceAsk");
        if (StringUtil.isBlank(guessTraceAsk)) {
            return null;
        }
        return guessTraceAsk;
    }


    private JSONObject executeProductNamesSkuCard(ChatbotStreamEventSourceListener listener, ScreenItemInfo screenItemInfo, List<String> productNames) {

        if (CollectionUtil.isEmpty(productNames)) {
            return null;
        }
        List<String> stringList;
        Map<String, Object> faasParam = Maps.newHashMap();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("product_names", productNames);
        faasParam.put("param", jsonObject);
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put("chatbotSseListener", listener);
        faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSku_168Vega");
        Map resultMap = fassExecuteService.executeFaasScript(faasParam);
        final List<Long> skuIdList = (List<Long>) resultMap.get("skuIdList");
        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }

        final List<MainSearchProduct> skuProductList = (List<MainSearchProduct>) resultMap.get("skuProductList");
        logger.info("RobotChatbotSseBuildRecommendMaterial_168Vega -> executeProductNamesSkuCard | skuProductList:{}", JsonUtil.toJSONString(skuProductList));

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
        faasParam2.put("skuProductList", skuProductList);

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega")));
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "SkuCard");
        jsonObject1.put("nativeId", "00010201");

        return jsonObject1;
    }


    private JSONObject executeSkuIdListSkuCard(ScreenItemInfo screenItemInfo, List<String> skuIdList, List<String> productNames) {

        if (CollectionUtil.isEmpty(skuIdList)) {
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

    private void executeCardType(ScreenItemInfo screenItemInfo, String streamChatId, JSONObject attachmentItem, String chiefComplaint, JSONObject resultAddChat) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("streamChatId", streamChatId);
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("attachmentItem", attachmentItem);
        checkParam.put("chiefComplaint", chiefComplaint);
        final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotManualIntentMaterialVega"));
        if (MapUtils.isNotEmpty(resMap)) {
            resultAddChat.put("data", resMap);
            resultAddChat.put("position", "list");
            resultAddChat.put("code", "RealRoleCard");
            resultAddChat.put("nativeId", "00010169");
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
            logger.error("RobotChatbotSse165BuildRecommendMaterialVega -> buildAdditionInformationCard | throwable", throwable);
            array = JSON.parseArray(defaultAddInformation, JSONObject.class);
        }

        JSONObject jsonObject1 = buildChat(array);
        logger.info("RobotChatbotSse165BuildRecommendMaterialVega -> buildAdditionInformationCard | jsonObject1:{}", jsonObject1.toJSONString());

        JSONObject attachmentResult = new JSONObject();
        attachmentResult.put("code", "addMoreInfoCard");
        attachmentResult.put("nativeId", "00010208");
        attachmentResult.put("data", jsonObject1);
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "symptomConsult");
        bizData.put("node", "addInformation");
        bizData.put("bizParam", "selfCheck2");
        attachmentResult.put("customBiz", JsonUtil.toJSONString(bizData));
        attachmentResult.put("position", "list");
        attachmentResult.put("lastEnd", true);

        return attachmentResult;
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

}

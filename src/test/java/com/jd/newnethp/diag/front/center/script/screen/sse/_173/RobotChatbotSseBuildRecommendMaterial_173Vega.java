package com.jd.newnethp.diag.front.center.script.screen.sse._173;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.abtest.sdk.entity.UserInfo;
import com.jd.abtest.v2.api.domain.ExpLabel;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.grayscale.ABTestService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * sse 173物料构建脚本
 */
public class RobotChatbotSseBuildRecommendMaterial_173Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private ABTestService abTestService;
    private static BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Override
    public Object run(Binding binding) {
        List<JSONObject> result = new ArrayList<>();
        Map<String, Object> resultMap = new HashMap<>();
        ChatbotStreamEventSourceListener listener = null;
        String streamChatId;
        ScreenItemInfo screenItemInfo = null;
        Map<String, Object> chatKeyWords = new HashMap<>();
        Map<String, Object> monitorParams = new HashMap<>();
        try {
            logger.info("RobotChatbotSseBuildRecommendMaterial_173Vega.run binding={}", JsonUtil.toJSONString(binding));
            if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
                Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
                listener = (ChatbotStreamEventSourceListener) chatbotSseListener;
            }
            streamChatId = listener.getStreamChatId();
            screenItemInfo = listener.getScreenItemInfo();
            List<BusinessAttachment> cardAttachmentList = new ArrayList<>();
            if (binding.hasVariable("attachmentList")) {
                cardAttachmentList = (List<BusinessAttachment>) binding.getVariable("attachmentList");
            }
            logger.info("RobotChatbotSseBuildRecommendMaterial_173Vega.run attachmentList={}", JsonUtil.toJSONString(cardAttachmentList));

            if (binding.hasVariable("chatKeyWords")) {
                chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
            }
            logger.info("RobotChatbotSseBuildRecommendMaterial_173Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));

            monitorParams.put("streamChatId", streamChatId);

            //将主诉设置到缓存
            final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
            jimRedisService.setEx(redisKey, chatKeyWords.get("chief_complaint").toString(), 30, TimeUnit.DAYS);

            // 开始处理卡片逻辑
            for (BusinessAttachment attachment : cardAttachmentList) {
                try {
                    List<JSONObject> jsonObjectList = buildRecommendResultChatList(attachment, screenItemInfo, streamChatId, chatKeyWords, listener, monitorParams);
                    if (CollectionUtil.isNotEmpty(jsonObjectList)) {
                        listener.onAttachmentEvent(jsonObjectList);
                        result.addAll(jsonObjectList);
                    }
                } catch (Throwable throwable) {
                    logger.error("RobotChatbotSseBuildRecommendMaterial_173Vega -> buildRecommendResultChatList |attachment:{}, error:{},", attachment, throwable);
                }
            }
            logger.info("RobotChatbotSseBuildRecommendMaterial_173Vega -> buildRecommendResultChatList | result:{}", JSON.toJSONString(result));
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseBuildRecommendMaterial_173Vega -> buildRecommendResultChatList ex", ex);
        } finally {
            upLog(screenItemInfo, monitorParams);
            logger.info("RobotChatbotSseBuildRecommendMaterial_173Vega -> buildRecommendResultChatList finally");
        }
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
    private List<JSONObject> buildRecommendResultChatList(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo, String streamChatId, Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener, Map<String, Object> monitorParams) {
        if (Objects.isNull(businessAttachment)) {
            logger.info("RobotChatbotSseBuildRecommendMaterial_173Vega -> buildRecommendResultChatList attachment为空");
            return new ArrayList<>();
        }
        List<JSONObject> recommendResult = new ArrayList<>();
        String actionCode = businessAttachment.getActionCode();
        logger.info("RobotChatbotSseBuildRecommendMaterial_173Vega.run==>actionCode={}", actionCode);
        if (Objects.equals(actionCode, "biz_doctorCard")) {
            // 医生卡
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("chatKeyWords", chatKeyWords);
            checkParam.put("screenItemInfo", screenItemInfo);
            checkParam.put("streamChatId", streamChatId);
            checkParam.put("clickEvent", "withDiseaseDesc");
            Map<String, Object> singleIntentChatKeyWords = listener.getVariable("singleIntentChatKeyWords", Map.class);
            if (Objects.nonNull(singleIntentChatKeyWords) && singleIntentChatKeyWords.containsKey("patient_id")) {
                List<Long> patientIds = (List<Long>) singleIntentChatKeyWords.getOrDefault("patient_id", new ArrayList<>());
                if (CollectionUtil.isNotEmpty(patientIds)) {
                    Long patientId = patientIds.get(0);
                    checkParam.put("patientId", patientId);
                }
            }
            final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildRecommendDoctorAttachment"));
            if (Objects.nonNull(resMap)) {
                JSONObject res = (JSONObject) resMap;
                recommendResult.add(res.getJSONObject("attachment"));
            }
        } else if (Objects.equals(actionCode, "biz_productCard")) {
            JSONObject reportMap = new JSONObject();
            // 普通商卡
            JSONObject jsonObject = buildABProductCard(chatKeyWords, screenItemInfo, reportMap);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }

            reportMap.put("chatKeyWords", chatKeyWords);
            monitorParams.put("recommendResult", reportMap);

        } else if (Objects.equals(actionCode, "biz_realPeopleCard")) {
            // 真人卡片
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
            listener.onLLmEvaluateTextEvent("", false);
        } else if (Objects.equals(actionCode, "guess_trace_ask")) {
            // 猜你想问卡片
            JSONObject jsonObject = buildGuessTraceAsk(businessAttachment);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "card_quote")) {
            // 说明书卡片
            JSONObject jsonObject = buildReferencesCard(businessAttachment);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_doctorLineCard")) {
            final JSONObject jsonObject = buildDoctorLineEnterCard(businessAttachment, screenItemInfo);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else {
            logger.info("RobotChatbotSseBuildRecommendMaterial_173Vega.run暂不支持的actionCode={}", actionCode);
        }
        return recommendResult;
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

    private JSONObject buildDoctorLineEnterCard(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo) {

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("screenItemInfo", screenItemInfo);
        faasParam2.put("businessAttachment", businessAttachment);
        final Map map = buildDoctorLineData(screenItemInfo);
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


    private JSONObject buildFeaturedProductCard(Map<String, Object> chatKeyWords, ScreenItemInfo screenItemInfo, JSONObject reportMap) {
        boolean productNames = chatKeyWords.containsKey("product_names");
        if (!productNames) {
            return null;
        }
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put("product_names", chatKeyWords.get("product_names"));
        Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("RobotBuildFeaturedCommonProductCardAttachment"));
        JSONObject jsonObject = (JSONObject) map.get("data");
        if (Objects.isNull(jsonObject)) {
            return null;
        }
        reportMap.put("featuredProductSku", map);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "featuredProductCard");
        resultAddChat.put("nativeId", "00010261");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", jsonObject);
        resultAddChat.put("lastEnd", false);
        return resultAddChat;
    }

    private JSONObject buildABProductCard(Map<String, Object> chatKeyWords, ScreenItemInfo screenItemInfo, JSONObject reportMap) {
        UserInfo userInfo = new UserInfo();
        userInfo.setUserPin(screenItemInfo.getPin());
        final List<String> productNames = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("product_names")), String.class);
        final List<String> skuIdList = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("sku_id_list")), String.class);
        //导购场景走老卡片
        if (CollectionUtil.isNotEmpty(skuIdList)) {
            return buildProductCard(screenItemInfo, chatKeyWords, reportMap);
        }
        //只有一个关键词走老卡片
        if (CollectionUtil.isNotEmpty(productNames) && productNames.size() == 1) {
            return buildProductCard(screenItemInfo, chatKeyWords, reportMap);
        }
        //多个关键词走AB
        ExpLabel label = abTestService.getExpLabelInfo(userInfo, "JDHNethpPatient_82152", "base1");
        Boolean grayscaleResultBool = abTestService.getBooleanValue("JDHNethpPatient_82152", label.getLabel(), "result", false);
        if (!grayscaleResultBool) {
            return buildProductCard(screenItemInfo, chatKeyWords, reportMap);
        }
        return buildFeaturedProductCard(chatKeyWords, screenItemInfo, reportMap);
    }

    private JSONObject buildDoctorLineData(ScreenItemInfo screenItemInfo) {
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        logger.info("BuildDoctorLineEnterAttachment -> buildDoctorLineData | bizCode:{}", bizCode);
        if (StringUtil.isEmpty(bizCode)) {
            return null;
        }
        if (!Arrays.asList("skuDetail").contains(bizCode)) {
            return null;
        }
//        String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
//        String lastSkuId = jimRedisService.get(skuRedisKey);
//        logger.info("BuildDoctorLineEnterAttachment -> buildDoctorLineData | lastSkuId:{}", lastSkuId);
        String jump_url = "https://hospital.jd.com/pethospital/inquiry/im?jdreactkey=JDReactNewPetPreconsult&jdreactapp=JDReactNewPetPreconsult&transparentenable=true&disableReuse=true&needLogin=true&hy_entry=SXY_PetDocAppear";
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("defaultText", "AI回答仅供参考，详细咨询可 ");
        jsonObject.put("linkText", "问真人宠物医生");
//        if (StringUtil.isNotEmpty(lastSkuId)) {
//            jump_url = jump_url + "&drugskuId=" + lastSkuId;
//        }
        jsonObject.put("jumpUrl", jump_url);
        logger.info("BuildDoctorLineEnterAttachment.buildDoctorLineData | buildDoctorLineData:{}", JSON.toJSONString(jsonObject));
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
        if (Objects.isNull(map) || MapUtils.isEmpty(map)) {
            return null;
        }

        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "referencesCard");
        resultAddChat.put("position", "list");
        resultAddChat.put("data", map);
        resultAddChat.put("lastEnd", false);
        return resultAddChat;
    }

    private JSONObject buildProductCard(ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords, JSONObject reportMap) {
        if (chatKeyWords.containsKey("sku_id_list")) {
            final List<String> productNames = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("product_names")), String.class);
            final List<String> skuIdList = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("sku_id_list")), String.class);
            reportMap.put("sku_id_list", skuIdList);
            JSONObject jsonObject = executeSkuIdListSkuCard(screenItemInfo, skuIdList, productNames);
            if (Objects.nonNull(jsonObject)) {
                return jsonObject;
            }
        }
        if (chatKeyWords.containsKey("product_names")) {
            final List<String> productNames = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("product_names")), String.class);
            JSONObject jsonObject = executeProductNamesSkuCard(screenItemInfo, productNames, reportMap);
            if (Objects.nonNull(jsonObject)) {
                return jsonObject;
            }
        }
        return null;
    }

    private JSONObject buildGuessTraceAsk(BusinessAttachment attachment) {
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


    private JSONObject executeProductNamesSkuCard(ScreenItemInfo screenItemInfo, List<String> productNames, JSONObject reportMap) {

        if (CollectionUtil.isEmpty(productNames)) {
            return null;
        }
        List<String> stringList;
        Map<String, Object> faasParam = Maps.newHashMap();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("product_names", productNames);
        faasParam.put("param", jsonObject);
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

        reportMap.put("sku_id_list", stringList);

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
        final Map resMap = buildRealPeopleCardWithChief(screenItemInfo, streamChatId, chiefComplaint);
        if (MapUtils.isNotEmpty(resMap)) {
            resultAddChat.put("data", resMap);
            resultAddChat.put("position", "list");
            resultAddChat.put("code", "RealRoleCard");
            resultAddChat.put("nativeId", "00010169");
        }
    }


    private Map buildRealPeopleCardWithChief(ScreenItemInfo screenItemInfo, String streamChatId, String chiefComplaint) {

        Map templateData = new HashMap();
        List healthList = new ArrayList();

        Map map = new HashMap();
        map.put("clickType", "link");
        map.put("backUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/294988/34/8848/892810/683e5b44F3d6770aa/015620bede90ca4c.png");
        String jump_url = "https://hospital.jd.com/pethospital/inquiry/im?jdreactkey=JDReactNewPetPreconsult&jdreactapp=JDReactNewPetPreconsult&transparentenable=true&disableReuse=true&needLogin=true&hy_entry=SXY_PetDocAppear";
        if (StringUtil.isNotBlank(chiefComplaint)) {
            jump_url = jump_url + "&robotUuid=" + streamChatId;
        }
//        final String recordLastSkuIdKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
//        String skuId = jimRedisService.get(recordLastSkuIdKey);
//        if (StringUtil.isNotEmpty(skuId)) {
//            jump_url = jump_url + "&drugskuId=" + skuId;
//        }

        map.put("linkUrl", jump_url);

        healthList.add(map);
        Map content = new HashMap();
        content.put("imageList", healthList);

        String contenStr = "{\n" +
                "            \"avatar\":\n" +
                "        \"https://img10.360buyimg.com/imagetools/jfs/t1/339567/27/6921/21953/68b99de5Fbc9e3e26/e6c649403725c845.png\",\n" +
                "                    \"title\":\"咨询专业宠医\",\n" +
                "            \"description\":\"国家认证宠医 累计帮助百万宠物\",\n" +
                "                \"serviceInfo\":\"24h服务 10s接诊 好评超99%\",\n" +
                "                \"buttonText\":\"去咨询\",\n" +
                "                \"jumpUrl\":\"\",\n" +
                "                \"interfaceFlag\":\"\"\n" +
                "        }";
        JSONObject showInfo = JsonUtil.parseObject(contenStr);
        showInfo.put("linkUrl", jump_url);
        content.put("showInfo",showInfo);


        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        header.put("leftIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/311483/3/1179/1009/6825e6daFd26053f9/86afe06d04aa8e79.png");

        templateData.put("header", header);
        templateData.put("content", content);
        return templateData;
    }


}

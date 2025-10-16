package com.jd.newnethp.diag.front.center.script.screen.sse._165;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * sse 165物料构建脚本
 */
public class RobotChatbotSseBuildRecommendMaterial_165Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        List<JSONObject> result = new ArrayList<>();
        Map<String, Object> resultMap = new HashMap<>();
        ChatbotStreamEventSourceListener listener = null;
        String streamChatId;
        ScreenItemInfo screenItemInfo;
        Map<String, Object> chatKeyWords = new HashMap<>();
        try {
            logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega.run binding={}", JsonUtil.toJSONString(binding));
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
            logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega.run attachmentList={}", JsonUtil.toJSONString(cardAttachmentList));

            if (binding.hasVariable("chatKeyWords")) {
                chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
            }
            logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));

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
                    logger.error("RobotChatbotSseBuildRecommendMaterial_165Vega -> buildRecommendResultChatList |attachment:{}, error:{},", attachment, throwable);
                }
            }
            logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega -> buildRecommendResultChatList | result:{}", JSON.toJSONString(result));
        }catch (Throwable ex){
            logger.error("RobotChatbotSseBuildRecommendMaterial_165Vega -> buildRecommendResultChatList ex",ex);
        }finally {
            logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega -> buildRecommendResultChatList finally");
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
    private List<JSONObject> buildRecommendResultChatList(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo, String streamChatId, Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        if (Objects.isNull(businessAttachment)) {
            logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega -> buildRecommendResultChatList attachment为空");
            return new ArrayList<>();
        }
        List<JSONObject> recommendResult = new ArrayList<>();
        String actionCode = businessAttachment.getActionCode();
        logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega.run==>actionCode={}", actionCode);
        if (Objects.equals(actionCode, "biz_doctorCard")) {
            // 医生卡
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("chatKeyWords", chatKeyWords);
            checkParam.put("screenItemInfo", screenItemInfo);
            checkParam.put("streamChatId", streamChatId);
            checkParam.put("clickEvent", "withDiseaseDesc");
            Map<String,Object> singleIntentChatKeyWords= listener.getVariable("singleIntentChatKeyWords",Map.class);
            if (Objects.nonNull(singleIntentChatKeyWords) && singleIntentChatKeyWords.containsKey("patient_id")){
                List<Long>  patientIds = (List<Long>) singleIntentChatKeyWords.getOrDefault("patient_id",new ArrayList<>());
                if (CollectionUtil.isNotEmpty(patientIds)){
                    Long  patientId = patientIds.get(0);
                    checkParam.put("patientId",patientId);
                }
            }
            final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildRecommendDoctorAttachment"));
            if (Objects.nonNull(resMap)) {
                JSONObject res = (JSONObject) resMap;
                recommendResult.add(res.getJSONObject("attachment"));
            }
        } else if (Objects.equals(actionCode, "biz_productCard")) {
            // 普通商卡
            JSONObject jsonObject = buildProductCard(screenItemInfo, chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_patientSelectCard")) {
            // 患者列表卡
            JSONObject jsonObject = buildPatientSelectCard(listener, chatKeyWords);
            recommendResult.add(jsonObject);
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
        } else if (Objects.equals(actionCode, "additional_information")) {
            // 补充信息卡
            JSONObject jsonObject = buildAdditionInformationForCard(businessAttachment, screenItemInfo);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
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
        } else if (Objects.equals(actionCode, "biz_featuredDoctorQACard")) {
            // 精选医生答疑卡
            JSONObject jsonObject = buildSelectDoctorAnswerCard(chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_featuredProductCard")) {
            // 业务-优选商品卡
            JSONObject jsonObject = buildFeaturedProductCard(chatKeyWords, screenItemInfo);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode,"qa_add_info")){
            // 详细问诊过程中的信息补充卡
            JSONObject jsonObject = buildQaAddInfoCard(businessAttachment, screenItemInfo);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode,"biz_exitDetailedQaCard")){
            // 业务-退出详细问诊卡
            JSONObject jsonObject = buildExitDetailedQaCard(listener);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode,"biz_detailedQaEvaluationCard")){
            // 业务-详细问诊退出后的评价卡片
            JSONObject jsonObject = buildDetailedQaEvaluationCard(screenItemInfo,listener);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode,"biz_detailedQaProcessInfoCustomBiz")){
            // 业务- 详细问诊过程中底部数据变化customBiz
            buildDetailedQaProcessInfo(chatKeyWords,screenItemInfo, listener);
        }else if (Objects.equals(actionCode,"biz_exitDetailedQaCustomBizDataBiz")){
            // 业务-详细问诊结束后头部大为数据变化
            buildExitGreetingChangeInfoTextCustomBizData(chatKeyWords,listener);
        }else if (Objects.equals(actionCode,"biz_detailedQaInfoMonitor")){
            // 上报详细问诊数据到easyBi
            buildDetailedQaInfoMonitorData(chatKeyWords,listener);
        }else {
            logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega.run暂不支持的actionCode={}", actionCode);
        }
        return recommendResult;
    }



    private void buildDetailedQaInfoMonitorData(Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        ChatBotDetailQaInfo chatBotDetailQaInfo = listener.getVariable("chatBotDetailQaInfo",ChatBotDetailQaInfo.class);
        ScreenItemInfo screenItemInfo  =listener.getScreenItemInfo();
        Map<String,Object> fassMap =new HashMap<>();
        fassMap.put("chatBotDetailQaInfo",chatBotDetailQaInfo);
        fassMap.put("screenItemInfo",screenItemInfo);
        fassMap.put("listener",listener);
        Object object = vegaService.executeScript("RobotChatbotHandlerDetailedQaMonitorInfoVega", fassMap);
        logger.info("buildDetailedQaInfoMonitorData.RobotChatbotHandlerDetailedQaMonitorInfoVega run result={}",JsonUtil.toJSONString(object));
    }


    /**
     * 退出详细问诊前的变换的文案信息
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private  void buildExitGreetingChangeInfoTextCustomBizData(Map<String,Object> chatKeyWords,ChatbotStreamEventSourceListener listener){
        String  detailedAaStatus = (String) chatKeyWords.get("detailed_qa_status");
        if (StringUtil.isBlank(detailedAaStatus)){
            return ;
        }
        if (!Objects.equals(detailedAaStatus,"end")){
            logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega.buildExitGreetingChangeInfoTextCustomBizData detailedAaStatus不是end");
            return ;
        }
        Map<String, Object> map = buildGreetingChangeInfoTextCustomBiz(chatKeyWords, listener, "exit");
        if (Objects.nonNull(map)&& CollUtil.isNotEmpty(map)){
            listener.onCustomBizDataEvent(map);
        }
    }


    private  Map<String,Object>    buildGreetingChangeInfoTextCustomBiz(Map<String,Object> chatKeyWords,ChatbotStreamEventSourceListener listener,String dataFlag){
        PatientBaseInfoDTO patientBaseInfoDTO =  listener.getVariable("query_patientBaseInfoDTO",PatientBaseInfoDTO.class);
        if (Objects.isNull(patientBaseInfoDTO)){
            return null;
        }
        Map<String,Object> fassMapRes = new HashMap<>();
        fassMapRes.put("dataFlag",dataFlag);
        fassMapRes.put("patientBaseInfoDTO",patientBaseInfoDTO);
        fassMapRes.put("listener",listener);
        Object objectRes = vegaService.executeScript("BuildDetailedGreetingChangeInfoTextCustomBiz", fassMapRes);
        if (Objects.isNull(objectRes)){
            return null;
        }
        return (Map<String, Object>) objectRes;
    }





    /**
     * 构建详细问诊进度信息
     * @param chatKeyWords
     * @param screenItemInfo
     * @return
     */
    private  JSONObject  buildDetailedQaProcessInfo(Map<String,Object> chatKeyWords,ScreenItemInfo screenItemInfo,ChatbotStreamEventSourceListener listener){
        String  userPin = screenItemInfo.getPin();
        Long screenRecordId = screenItemInfo.getScreenRecordId();

        Map<String,Object> fassMap = new HashMap<>();
        fassMap.put("userPin",userPin);
        fassMap.put("screenRecordId",screenRecordId);
        fassMap.put("chatBotDetailQaInfo",listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class));
        Object object = vegaService.executeScript("BuildDetailedQaProcessInfoCustomBiz", fassMap);
        if (Objects.isNull(object)){
            return null;
        }

        JSONObject  jsonObject = (JSONObject) object;
        JSONObject  map =new JSONObject();
        map.put("detailedProcessInfo",jsonObject);
        listener.onCustomBizDataEvent(map);
        return map;
    }


    /**
     * 详细问诊退出卡片
     * @return
     */
    private JSONObject buildExitDetailedQaCard(StreamEventSourceListener listener){
        Map<String,Object> fassMap =new HashMap<>();
        fassMap.put("dataFlag","exit");
        fassMap.put("listener",listener);
        ChatBotDetailQaInfo chatBotDetailQaInfo = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        fassMap.put("chatBotDetailQaInfo",chatBotDetailQaInfo);
        Object object = vegaService.executeScript("BuildDetailedExitDataInfoAttachment", fassMap);
        if (Objects.isNull(object)){
            return null;
        }
        return (JSONObject) object;
    }


    private JSONObject buildDetailedQaEvaluationCard(ScreenItemInfo screenItemInfo, StreamEventSourceListener listener){
        String userPin = screenItemInfo.getPin();
        Long screenRecordId = screenItemInfo.getScreenRecordId();
        ChatBotDetailQaInfo detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecordId);
        logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega.buildDetailedQaEvaluationCard=>detailedQaInfoCache={}",JsonUtil.toJSONString(detailedQaInfoCache));
        if (Objects.isNull(detailedQaInfoCache) ){
            return null;
        }
        List<String>  detailedAaEndStatus =Arrays.asList("-1","end");
        String detailedAaStatus = detailedQaInfoCache.getDetailedAaStatus();
        if (!detailedAaEndStatus.contains(detailedAaStatus)){
            logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega.buildDetailedQaEvaluationCard 非end 状态 currentStatus={}",detailedAaStatus);
            return null;
        }
        Integer currentRounds = detailedQaInfoCache.getCurrentRounds();
        if (Objects.isNull(currentRounds)){
            currentRounds = 1;
        }
        if (currentRounds<=2){
            logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega.buildDetailedQaEvaluationCard 对话轮次不足 currentRounds={}",currentRounds);
            return null;
        }

        Map<String,Object> fassMap =new HashMap<>();
        fassMap.put("evaluateId",detailedQaInfoCache.getDetailedQaId());
        fassMap.put("screenRecordId",screenRecordId);
        fassMap.put("listener",listener);
        Object object = vegaService.executeScript("BuildDetailedMedicalEvaluationAttachment", fassMap);
        if (Objects.isNull(object)){
            return null;
        }
        // 将本次的详细问诊标记弄成无效
        detailedQaInfoCache.setDetailedAaStatus("-1");
        robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecordId,detailedQaInfoCache);
        return (JSONObject) object;
    }



    /**
     * 构建详细问诊过程中的信息补充卡
     * @param businessAttachment
     * @param screenItemInfo
     * @return
     */
    private JSONObject buildQaAddInfoCard(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo) {
        String content = businessAttachment.getContent();
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("llm_result", content);
        Object map = vegaService.executeScript("BuildInformationCollectionCardAttachment",faasParam);
        if (Objects.isNull(map) ){
            return null;
        }
        return (JSONObject) map;
    }


    private JSONObject buildFeaturedProductCard(Map<String, Object> chatKeyWords, ScreenItemInfo screenItemInfo) {
        boolean productNames = chatKeyWords.containsKey("product_names");
        if (!productNames) {
            return null;
        }
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put("product_names", chatKeyWords.get("product_names"));
        Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("RobotBuildFeaturedProductCardAttachment"));
        JSONObject jsonObject = (JSONObject) map.get("data");
        if (Objects.isNull(jsonObject)) {
            return null;
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "featuredProductCard");
        resultAddChat.put("nativeId", "00010261");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", jsonObject);
        resultAddChat.put("lastEnd", false);
        return resultAddChat;
    }

    /**
     * 精选医生答疑卡
     *
     * @param chatKeyWords
     * @return
     */
    private JSONObject buildSelectDoctorAnswerCard(Map<String, Object> chatKeyWords) {

        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("chatKeyWords", chatKeyWords);
        Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("RobotBuildFeaturedDoctorQACardAttachment"));
        JSONObject jsonObject = (JSONObject) map.get("data");
        if (Objects.isNull(jsonObject)) {
            return null;
        }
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

    private JSONObject buildProductCard(ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords) {
        if (chatKeyWords.containsKey("sku_id_list")) {
            final List<String> skuIdList = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("sku_id_list")), String.class);
            JSONObject jsonObject = executeSkuIdListSkuCard(screenItemInfo, skuIdList);
            if (Objects.nonNull(jsonObject)) {
                return jsonObject;
            }
        }
        if (chatKeyWords.containsKey("product_names")) {
            final List<String> productNames = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("product_names")), String.class);
            JSONObject jsonObject = executeProductNamesSkuCard(screenItemInfo, productNames);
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
        logger.info("RobotChatbotSseBuildRecommendMaterial_165Vega -> buildRecommendResultChat | 替换后的llm_result:{}", llm_result);
        final JSONObject addInfo = buildAdditionInformationCard(llm_result, screenItemInfo);
        return addInfo;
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


    private JSONObject executeProductNamesSkuCard(ScreenItemInfo screenItemInfo, List<String> productNames) {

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

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega")));
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "SkuCard");
        jsonObject1.put("nativeId","00010201");

        return jsonObject1;
    }


    private JSONObject executeSkuIdListSkuCard(ScreenItemInfo screenItemInfo, List<String> skuIdList) {

        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }

        if (skuIdList.size() > 3) {
            skuIdList = skuIdList.subList(0, 3);
        }

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("skuIdList", skuIdList);
        faasParam2.put("screenItemInfo", screenItemInfo);

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega")));
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "SkuCard");
        jsonObject1.put("nativeId","00010201");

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
            resultAddChat.put("nativeId","00010169");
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
        attachmentResult.put("nativeId","00010208");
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

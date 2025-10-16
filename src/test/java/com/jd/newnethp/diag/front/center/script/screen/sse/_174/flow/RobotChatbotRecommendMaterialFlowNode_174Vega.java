package com.jd.newnethp.diag.front.center.script.screen.sse._174.flow;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.order.AITriageService;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @ClassName RobotChatbotRecommendMaterialFlowNode_174Vega
 * @Author gaoyanguo3
 * @Description 172 推卡逻辑节点
 * @Date 11:14 2025/7/23
 **/
public class RobotChatbotRecommendMaterialFlowNode_174Vega extends SingletonScript {

    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;
    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;
    @Autowired
    private AITriageService aiTriageService;






    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            Map<String,Object>  chatKeyWords = processContext.get(RobotConstants.CHAT_KEY_WORDS);
            if (chatKeyWords == null){
                chatKeyWords =new HashMap<>();
            }
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));
            // 获取过滤后的actionCodeList
            List<String> actionCodeList = processContext.getCompResult("actionCodeList",List.class);
            if (CollectionUtil.isEmpty(actionCodeList)){
                logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.run actionCodeList为空，不处理推卡逻辑，直接结束");
                result.put("isFinish", true);
                return result;
            }
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.run actionCodeList={}", JsonUtil.toJSONString(actionCodeList));
            // 根据actionCode构建对应的卡
            for (String actionCode : actionCodeList) {
                try {
                    List<JSONObject> jsonObjectList = buildRecommendResultChatList(actionCode,chatKeyWords, listener, processContext);
                    logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega -> buildRecommendResultChatList jsonObjectList={}", JsonUtil.toJSONString(jsonObjectList));
                } catch (Throwable throwable) {
                    logger.error("RobotChatbotRecommendMaterialFlowNode_174Vega -> buildRecommendResultChatList |actionCode:{}, error:{},", actionCode, throwable);
                }
            }
        } catch (Throwable ex) {
            logger.error("RobotChatbotRecommendMaterialFlowNode_174Vega.run ex", ex);
        }
        return result;
    }


    private List<JSONObject> buildRecommendResultChatList(String actionCode,Map<String, Object> chatKeyWords, StreamEventSourceListener listener,ChatbotFlowProcessContext processContext) {
        JSONObject bizCodeObj = listener.getCustomJsonDataVariable("customBiz", JSONObject.class);
        String  drugSkuId = processContext.getCompResult("drugSkuId", String.class);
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
        // 开始构建各种卡
        if (Objects.equals(actionCode,"biz_productCard")){
            // 普通商卡
            JSONObject jsonObject = buildProductCard(listener.getScreenItemInfo(), chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode,"biz_realPeopleCard")) {
            // 真人卡
            JSONObject jsonObject = (JSONObject) chatKeyWords.get("person_name");
            if (Objects.nonNull(jsonObject)){
                JSONObject realPersonCard = executeCardType(listener,jsonObject, chiefComplaint, chatKeyWords);
                if (Objects.nonNull(realPersonCard)) {
                    listener.onAttachmentEvent(Collections.singletonList(realPersonCard));
                    recommendResult.add(realPersonCard);
                }
            }
        }else if (Objects.equals(actionCode,"guess_trace_ask")){
            // 追问
            JSONObject traceAskCard = buildGuessTraceAsk(processContext);
            if (Objects.nonNull(traceAskCard)) {
                recommendResult.add(traceAskCard);
                listener.onAttachmentEvent(Collections.singletonList(traceAskCard));
            }
        }else if (Objects.equals(actionCode,"biz_featuredDoctorQACard")){
            // 精选医生答疑卡
            JSONObject jsonObject = buildSelectDoctorAnswerCard(chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        // 业务-优选商品卡
        }else if (Objects.equals(actionCode,"biz_featuredProductCard")){
            JSONObject jsonObject = buildFeaturedProductCard(chatKeyWords,listener);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        // 详细问诊采集卡
        }else if (Objects.equals(actionCode,"biz_qa_add_info")){
            JSONObject jsonObject = buildQaAddInfoCard(listener,processContext);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        // 详细问诊退出
        }else if (Objects.equals(actionCode,"biz_exitDetailedQaCard")){
            JSONObject jsonObject = buildExitDetailedQaCard(listener);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        // 详细问诊评价
        }else if (Objects.equals(actionCode,"biz_detailedQaEvaluationCard")){
            JSONObject jsonObject = buildDetailedQaEvaluationCard(listener,chatKeyWords,processContext);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        // 详细问诊进度
        }else if (Objects.equals(actionCode,"biz_detailedQaProcessInfoCustomBiz")){
            buildDetailedQaProcessInfo(chatKeyWords, listener);
        // 详细问诊进度上报
        }else if (Objects.equals(actionCode,"biz_detailedQaInfoMonitor")){
            buildDetailedQaInfoMonitorData(chatKeyWords,listener);
        }else if (Objects.equals(actionCode,"biz_detailedCompositeCard")){
            // 业务-详细问诊结束后商卡和医生卡的处理 ,这里在其他内部方法listener
            List<JSONObject> jsonObjectList = buildDetailedCompositeCard( listener, chatKeyWords);
            if (CollectionUtil.isNotEmpty(jsonObjectList)){
                recommendResult.addAll(jsonObjectList);
            }
        // 详细问诊进入逻辑
        }else if (Objects.equals(actionCode,"biz_enterDetailedQaCard")){
            buildEnterDetailedQaCard(listener,processContext);
        } else {
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.run暂不支持的actionCode={}", actionCode);
        }
        return recommendResult;
    }


    /**
     * 详细问诊结束后的评价卡
     * @param listener
     * @param chatKeyWords
     * @param processContext
     * @return
     */
    private JSONObject buildDetailedQaEvaluationCard(StreamEventSourceListener listener, Map<String, Object> chatKeyWords, ChatbotFlowProcessContext processContext) {

        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        String userPin = screenItemInfo.getPin();
        Long screenRecordId = screenItemInfo.getScreenRecordId();
        ChatBotDetailQaInfo detailedQaInfoCache = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega"
                + ".buildDetailedQaEvaluationCard=>detailedQaInfoCache={}", JsonUtil.toJSONString(detailedQaInfoCache));
        if (Objects.isNull(detailedQaInfoCache)) {
            return null;
        }
        List<String> detailedAaEndStatus = Arrays.asList("-1", "end");
        String detailedAaStatus = detailedQaInfoCache.getDetailedAaStatus();
        if (!detailedAaEndStatus.contains(detailedAaStatus)) {
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.buildDetailedQaEvaluationCard 非end 状态 "
                    + "currentStatus={}", detailedAaStatus);
            return null;
        }

        Integer currentRounds = detailedQaInfoCache.getCurrentRounds();
        if (Objects.isNull(currentRounds)){
            currentRounds = 1;
        }
        if (currentRounds<=2){
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.buildDetailedQaEvaluationCard 对话轮次不足 currentRounds={}",currentRounds);
            return null;
        }

        Map<String, Object> fassMap = new HashMap<>();
        fassMap.put("evaluateId", detailedQaInfoCache.getDetailedQaId());
        fassMap.put("screenRecordId", screenRecordId);
        fassMap.put("listener", listener);
        Object object = vegaService.executeScript("BuildDetailedMedicalEvaluationAttachment", fassMap);
        if (Objects.isNull(object)) {
            return null;
        }
        JSONObject jsonObject = (JSONObject) object;
        try {
            PatientBaseInfoDTO queryPatientBaseInfoDTO = listener.getVariable("query_patientBaseInfoDTO", PatientBaseInfoDTO.class);
            String  chief_complaint = getChiefComplaint(chatKeyWords,listener, String.valueOf(detailedQaInfoCache.getDetailedQaId()));
            TriageDepartmentParam triageDepartmentParam = new TriageDepartmentParam();
            triageDepartmentParam.setUserPin(screenItemInfo.getPin());
            triageDepartmentParam.setDiseaseDesc(chief_complaint);
            if (Objects.nonNull(queryPatientBaseInfoDTO)){
                triageDepartmentParam.setPatientId(queryPatientBaseInfoDTO.getPatientId());
            }
            triageDepartmentParam.setTriageId(screenItemInfo.getScreenRecordId().toString());
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega -> | triageDepartmentParam={}", JsonUtil.toJSONString(triageDepartmentParam));
            TriageDepartmentDTO aiTriageResult = aiTriageService.getAITriageResult(triageDepartmentParam);
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega ->  | aiTriageResult={}", JsonUtil.toJSONString(aiTriageResult));
            Long secondDeptId = null;
            Long firstDeptId = null;
            if (Objects.nonNull(aiTriageResult)) {
                if (Objects.nonNull(aiTriageResult.getSecondDepartmentId())) {
                    secondDeptId = aiTriageResult.getSecondDepartmentId();
                    firstDeptId = aiTriageResult.getFirstDepartmentId();
                }
            }
            // 大为1.5评价卡中增加医生卡
            Map<String,Object> reqParam =new HashMap<>();
            reqParam.put("serviceTipPlus","抱歉，未能让您满意，您可继续向真人医生免费问诊");
            reqParam.put("serviceTipNormal","抱歉，未能让您满意，您可继续向真人医生问诊");
            reqParam.put("diseaseDesc",chief_complaint);
            reqParam.put("patientId",detailedQaInfoCache.getPatientId());
            reqParam.put("clickEvent", "withDiseaseDesc");
            reqParam.put("businessScene", 226);
            reqParam.put("secondDepartmentId", secondDeptId);
            reqParam.put("firstDepartmentId", firstDeptId);
            reqParam.put("robotUuid", listener.getStreamChatId());
            reqParam.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
            Boolean detailedIng=  listener.getVariable("detailed_ing",Boolean.class);
            String type = Objects.equals(detailedIng,true)?"1":"2";
            Map<String,Object> buriedPointParameter =new HashMap<>();

            buriedPointParameter.put("detailedIng", type);
            buriedPointParameter.put("screenRecordId",screenRecordId);
            try {
                String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                buriedPointParameter.put("biz",bizCode);
            }catch (Throwable ex){}

            reqParam.put("buriedPointParameter", buriedPointParameter);
            if (Objects.nonNull(detailedQaInfoCache.getPatientId()) && Objects.nonNull(secondDeptId)){
                reqParam.put("clickEvent", "submitOrder");
            }
            JSONObject dataObj = jsonObject.getJSONObject("data");
            dataObj.put("showPlusCard",true);
            dataObj.put("reqParam",reqParam);
        }catch (Throwable ex){
            logger.error("RobotChatbotRecommendMaterialFlowNode_174Vega.buildDetailedQaEvaluationCard ex",ex);
        }
        // 将本次的详细问诊标记弄成无效
        detailedQaInfoCache.setDetailedAaStatus("-1");
        robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecordId,detailedQaInfoCache);
        return (JSONObject) object;
    }


    /**
     * 详细问诊卡
     * @param listener
     * @param processContext
     * @return
     */
    private JSONObject buildQaAddInfoCard(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        ChatBotDetailQaInfo chatBotDetailQaInfo =
                listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        if (Objects.isNull(chatBotDetailQaInfo)){
            chatBotDetailQaInfo = robotDetailedQaCacheUtils.getDetailedQaInfoCache(listener.getScreenItemInfo().getPin(), listener.getScreenItemInfo().getScreenRecordId());
        }
        logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.buildQaAddInfoCard -> run chatBotDetailQaInfo={}", chatBotDetailQaInfo);
        Map<String, Object> bizData = JsonUtil.parseObject(JsonUtil.toJSONString(chatBotDetailQaInfo), new TypeReference<Map<String, Object>>() {});
        bizData.put("bizCode", "detailed_qa_info_biz_code");
        bizData.put("detailedQaIdStr", String.valueOf(chatBotDetailQaInfo.getDetailedQaId()));
        bizData.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
        bizData.put("isClickCard", "1");
        Map<String, Object> customBizMap = new HashMap<>();
        customBizMap.put("customBiz", bizData);
        listener.onCustomBizDataEvent(customBizMap);


        String  detailedQaAddInfo = processContext.getChatKeyWords("detailed_qa_add_info",String.class);

        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("llm_result", detailedQaAddInfo);
        faasParam.put("listener", listener);

        Object map = vegaService.executeScript("BuildDiagnosisInformationCollectionCardAttachment", faasParam);
        if (Objects.isNull(map)) {
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.run.buildQaAddInfoCard 构建的选项卡为空");
            return null;
        }

        JSONObject jsonObject = (JSONObject) map;
        Map<String, Object> bizDataNew = new HashMap<>(bizData);
        bizDataNew.put("isClickCard", "0");
        Boolean isPictureUpload = listener.getVariable("isPictureUpload", Boolean.class);
        logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.buildQaAddInfoCard isPictureUpload={}",isPictureUpload);
        if (isPictureUpload){
            bizDataNew.put("pictureBizCode", "commonImageUpload");
            bizDataNew.put("pictureAiType","commonType");
        }
        jsonObject.put("customBiz",bizDataNew);

        return  jsonObject;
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


    /**
     * 详细问诊进入逻辑
     * @return
     */
    private JSONObject buildEnterDetailedQaCard(StreamEventSourceListener listener,ChatbotFlowProcessContext context){
        Map<String,Object> fassMap =new HashMap<>();
        fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER,listener);
        fassMap.put(RobotConstants.CHAT_BOT_FLOW_CONTEXT,context);
        Object object = vegaService.executeScript("BuildDetailedInquiryEntryDataAttachment", fassMap);
        if (Objects.isNull(object)){
            return null;
        }
        return (JSONObject) object;
    }


    /**
     * 构建详细问诊进度信息
     * @param chatKeyWords
     * @return
     */
    private  JSONObject  buildDetailedQaProcessInfo(Map<String,Object> chatKeyWords, StreamEventSourceListener listener){
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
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


    private void buildDetailedQaInfoMonitorData(Map<String, Object> chatKeyWords, StreamEventSourceListener listener) {
        ChatBotDetailQaInfo chatBotDetailQaInfo = listener.getVariable("chatBotDetailQaInfo",ChatBotDetailQaInfo.class);
        ScreenItemInfo screenItemInfo  =listener.getScreenItemInfo();
        Map<String,Object> fassMap =new HashMap<>();
        fassMap.put("chatBotDetailQaInfo",chatBotDetailQaInfo);
        fassMap.put("screenItemInfo",screenItemInfo);
        fassMap.put("listener",listener);
        Object object = vegaService.executeScript("RobotChatbotHandlerDetailedQaMonitorInfoVega", fassMap);
        logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.run.buildDetailedQaInfoMonitorData run result={}",JsonUtil.toJSONString(object));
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
        jsonObject1.put("nativeId", "00010201");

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
        jsonObject1.put("nativeId", "00010201");

        return jsonObject1;
    }


    private JSONObject executeCardType(StreamEventSourceListener listener,JSONObject attachmentItem, String chiefComplaint, Map<String,Object> chatKeyWords) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("streamChatId", listener.getStreamChatId());
        checkParam.put("screenItemInfo", listener.getScreenItemInfo());
        checkParam.put("attachmentItem", attachmentItem);
        checkParam.put("chiefComplaint", chiefComplaint);
        final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotManualIntentMaterialVega"));
        if (MapUtils.isNotEmpty(resMap)) {
            JSONObject resultAddChat = new JSONObject();
            resultAddChat.put("data", resMap);
            resultAddChat.put("position", "list");
            resultAddChat.put("code", "RealRoleCard");
            resultAddChat.put("nativeId", "00010169");
            return resultAddChat;
        }
        return null;
    }


    /**
     * 追问
     * @param processContext
     * @return
     */
    private JSONObject buildGuessTraceAsk(ChatbotFlowProcessContext processContext) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega->buildGuessTraceAsk");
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

    private JSONObject buildFeaturedProductCard(Map<String, Object> chatKeyWords,StreamEventSourceListener listener) {
        boolean productNames = chatKeyWords.containsKey("product_names");
        if (!productNames) {
            return null;
        }
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put("product_names", chatKeyWords.get("product_names"));
        Boolean detailedIng=  listener.getVariable("detailed_ing",Boolean.class);
        Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("RobotBuildFeaturedProductCardAttachment"));
        JSONObject jsonObject = (JSONObject) map.get("data");
        if (Objects.isNull(jsonObject)) {
            return null;
        }

        String type = Objects.equals(detailedIng,true)?"1":"2";
        Map<String,Object> buriedPointParameter =new HashMap<>();

        buriedPointParameter.put("detailedIng", type);
        try {
            String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            buriedPointParameter.put("biz",bizCode);
        }catch (Throwable ex){}

        jsonObject.put("buriedPointParameter", buriedPointParameter);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "featuredProductCard");
        resultAddChat.put("nativeId", "00010261");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", jsonObject);
        resultAddChat.put("lastEnd", false);
        return resultAddChat;
    }



    private List<JSONObject> buildDetailedCompositeCard(StreamEventSourceListener listener, Map<String, Object> chatKeyWords) {
        List<JSONObject> result = new ArrayList<>();

        // 并行请求，每个请求3秒超时，并转换为JSONObject
        CompletableFuture<JSONObject> productFuture = CompletableFuture.supplyAsync(() ->
                {
                    JSONObject jsonObject = buildPlanProductCard(listener, chatKeyWords);
                    return jsonObject;
                },aiStreamChatBusinessTTLThreadPoolTaskExecutor
        ).exceptionally(ex -> {
            logger.error("RobotChatbotRecommendMaterialFlowNode_174Vega.productFuture 异常", ex);
            return null;
        });
        CompletableFuture<JSONObject> doctorFuture = CompletableFuture.supplyAsync(() ->
                {
                    JSONObject jsonObject = handlerDoctorCardFuture(listener, chatKeyWords);
                    return jsonObject;
                },aiStreamChatBusinessTTLThreadPoolTaskExecutor
        ).exceptionally(ex -> {
            logger.error("RobotChatbotRecommendMaterialFlowNode_174Vega.doctorFuture 异常", ex);
            return null;
        });

        JSONObject productJson = productFuture.join();
        if (productJson != null) {
            listener.onLLmTextEvent("如需购药，您可点击药品或加入购物车。处方药可以选择开方买药，专业医生将免费为您开具处方。");
            listener.onAttachmentEvent(Collections.singletonList(productJson));
            result.add(productJson);
        }

        JSONObject doctorJson = doctorFuture.join();
        if (doctorJson != null) {
            listener.onAttachmentEvent(Collections.singletonList(doctorJson));
            result.add(doctorJson);
        }

        return result;

    }



    private  JSONObject    handlerDoctorCardFuture(StreamEventSourceListener listener, Map<String, Object> chatKeyWords){
        String  content = (String) chatKeyWords.get("doctorConsultationJson");
        // 获取主诉，主诉兜底为禁入详细问诊的第一句话
        ChatBotDetailQaInfo detailQaInfo = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        if (Objects.isNull(detailQaInfo)){
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.handlerDoctorCardFuture 不属于详细问诊过程，不推医生卡");
            return null;
        }
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        // 主诉的获取逻辑，优先获取在详细问诊最大轮次=0或者达到最大轮次时候根据大模型生成的
        String  chief_complaint = getChiefComplaint(chatKeyWords,listener, String.valueOf(detailQaInfo.getDetailedQaId()));

        Map<String,Object> fassMap = new HashMap<>();
        fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER,listener);
        fassMap.put("chief_complaint",chief_complaint);
        fassMap.put("llmContent",content);
        Object object = vegaService.executeScript("RobotBuildNewDetailedDoctorCardAttachment",fassMap);
        if (Objects.isNull(object)){
            return null;
        }
        JSONObject res = (JSONObject) object;
        JSONObject attachment = res.getJSONObject("attachment");
        if (Objects.isNull(attachment)){
            return null;
        }
        JSONObject data= attachment.getJSONObject("data");
        Map<String, Object> buriedPointParameter = buildPointParameter(screenItemInfo, listener);

        data.put("buriedPointParameter", buriedPointParameter);


        return attachment;
    }

    private  JSONObject buildPlanProductCard(StreamEventSourceListener listener,Map<String,Object> chatKeyWords){
        Integer symptom_level = (Integer) chatKeyWords.getOrDefault("symptom_level", null);
        boolean isSevereLevel = Objects.equals(symptom_level, 2);
        if (isSevereLevel){
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.buildPlanProductCard 命中高风险逻辑，不推商卡");
            return null;
        }
        ChatBotDetailQaInfo detailQaInfo = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        if (Objects.isNull(detailQaInfo)){
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.buildPlanProductCard 不属于详细问诊过程，不推商卡");
            return null;
        }
        JSONPObject productJson = (JSONPObject) chatKeyWords.get("planListJson");
        boolean showOldProductCard = false;
        if (Objects.isNull(productJson)){
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.buildPlanProductCard content为空");
            showOldProductCard = true;
        }
        if (showOldProductCard){
            logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.buildPlanProductCard 需要展示老的商卡");
            return buildFeaturedProductCard(chatKeyWords,listener);
        }

        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        // 构建新的商卡
        Map<String,Object> fassMap = new HashMap<>();
        fassMap.put("diseaseGoodsData",productJson);
        fassMap.put("userPin",listener.getScreenItemInfo().getPin());
        fassMap.put("screenItemId",screenItemInfo.getScreenItemId());
        fassMap.put("id",String.valueOf(detailQaInfo.getDetailedQaId()));
        Object object = vegaService.executeScript("RobotBuildDiseaseDimensionProductCardAttachment", fassMap);
        if (Objects.isNull(object)){
            return buildFeaturedProductCard(chatKeyWords,listener);
        }
        JSONObject jsonObject = (JSONObject) object;
        JSONObject data = jsonObject.getJSONObject("data");
        if (Objects.isNull(data)){
            return buildFeaturedProductCard(chatKeyWords,listener);
        }
        Map<String, Object> buriedPointParameter = buildPointParameter(screenItemInfo, listener);

        jsonObject.put("buriedPointParameter", buriedPointParameter);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "00010286");
        resultAddChat.put("nativeId", "00010286");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", jsonObject);
        resultAddChat.put("lastEnd", false);
        return resultAddChat;
    }



    @NotNull
    private Map<String, Object> getHealthRecordUserInputs(StreamEventSourceListener listener, Long selectPatientId) {
        Map<String, Object> userInputs = new HashMap<>();
        try {
            PatientBaseInfoDTO patientBaseInfoDTO = listener.getVariable("query_patientBaseInfoDTO", PatientBaseInfoDTO.class);
            if (Objects.isNull(patientBaseInfoDTO)){
                patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(listener.getScreenItemInfo().getPin(), selectPatientId);
            }
            if (Objects.nonNull(patientBaseInfoDTO)){
                String sexStr = getSexStr(patientBaseInfoDTO);
                String healthRecord = "年龄:"+patientBaseInfoDTO.getAge()+";"+"性别:"+sexStr;
                userInputs.put("Health_Record",healthRecord);
                listener.putVariable("query_patientBaseInfoDTO",patientBaseInfoDTO);
            }
        }catch (Throwable ex){
            logger.error("RobotChatbotRecommendMaterialFlowNode_174Vega.getHealthRecordUserInputs ex",ex);
        }
        return userInputs;
    }

    @NotNull
    private static String getSexStr(PatientBaseInfoDTO patientBaseInfoDTO) {
        Integer sex = patientBaseInfoDTO.getSex();
        String sexStr = "";
        if (Objects.equals(sex,1)){
            sexStr = "男";
        }else if (Objects.equals(sex,2)){
            sexStr ="女";
        }
        return sexStr;
    }

    @NotNull
    private static Map<String, Object> buildPointParameter(ScreenItemInfo screenItemInfo, StreamEventSourceListener listener) {
        Boolean detailedIng=  listener.getVariable("detailed_ing",Boolean.class);
        String type = Objects.equals(detailedIng,true)?"1":"2";
        Map<String,Object> buriedPointParameter =new HashMap<>();

        buriedPointParameter.put("detailedIng", type);
        try {
            String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            buriedPointParameter.put("biz",bizCode);
        }catch (Throwable ex){}
        return buriedPointParameter;
    }



    private String getChiefComplaint(Map<String, Object> chatKeyWords, StreamEventSourceListener listener,String detailedId) {
        String chief_complaint = null;
        try {
            if (StringUtil.isNotBlank(detailedId)){
                String chiefComplaintInfoKey = RobotRedisKeyUtil.getDetailedQaChiefComplaintInfoKey(listener.getScreenItemInfo().getScreenItemId(), detailedId);
                String s = jimRedisService.get(chiefComplaintInfoKey);
                if (StringUtil.isNotBlank(s)){
                    logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.getChiefComplaint chief_complaint={}",s);
                    chief_complaint  =s;
                }
            }
            if (Objects.nonNull(listener) && StringUtil.isBlank(chief_complaint)){
                ChatBotDetailQaInfo detailedQaInfoCache = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
                if (Objects.nonNull(detailedQaInfoCache) ){
                    String query = detailedQaInfoCache.getQuery();
                    logger.info("RobotChatbotRecommendMaterialFlowNode_174Vega.getChiefComplaint query={}",query);
                    if (StringUtil.isNotBlank(query)){
                        ChatbotStreamQueryParam queryParam = JSON.parseObject(query, ChatbotStreamQueryParam.class);
                        String type = queryParam.getType();
                        if (Objects.equals(type,"text")){
                            chief_complaint = queryParam.getContent();
                        }else if (Objects.equals(type,"template2")){
                            String content = queryParam.getContent();
                            final JSONObject jsonObject = JSON.parseObject(content);
                            chief_complaint = jsonObject.getString("text");
                        }
                    }
                }
            }
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            if (StringUtil.isBlank(chief_complaint)){
                String lastChiefComplaintKey = RobotRedisKeyUtil.getScreenRecordLastChiefComplaintKey(screenItemInfo.getScreenRecordId().toString(),
                        screenItemInfo.getPin());
                chief_complaint = jimRedisService.get(lastChiefComplaintKey);
            }
        }catch (Throwable ex){
            logger.error("RobotChatbotRecommendMaterialFlowNode_174Vega.getChiefComplaint ex",ex);
        }

        if (StringUtil.isBlank(chief_complaint)){
            chief_complaint  = chatKeyWords.get("chief_complaint").toString();
        }
        PatientBaseInfoDTO queryPatientBaseInfoDTO = listener.getVariable("query_patientBaseInfoDTO", PatientBaseInfoDTO.class);
        if (Objects.nonNull(queryPatientBaseInfoDTO)){
            String sexStr = getSexStr(queryPatientBaseInfoDTO);
            String age = queryPatientBaseInfoDTO.getAge();
            chief_complaint = buildChiefComplaint(sexStr,age,chief_complaint);
        }
        final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(listener.getScreenItemInfo().getPin(), listener.getStreamChatId());
        jimRedisService.setEx(redisKey, chief_complaint, 30, TimeUnit.DAYS);
        return chief_complaint;
    }

    public static String buildChiefComplaint(String sex, String age, String chiefComplaint) {
        StringBuilder sb = new StringBuilder();
        if (StringUtil.isNotBlank(sex)) {
            sb.append(sex);
        }
        if (StringUtil.isNotBlank(age)) {
            if (sb.length() > 0) sb.append(",");
            sb.append(age);
        }
        if (StringUtil.isNotBlank(chiefComplaint)) {
            if (sb.length() > 0) sb.append(",");
            sb.append(chiefComplaint);
        }
        return sb.toString();
    }
}

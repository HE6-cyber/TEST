package com.jd.newnethp.diag.front.center.script.screen.sse._174;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.order.AITriageService;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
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
import com.jd.ump.profiler.CallerInfo;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * sse 174物料构建脚本
 */
public class RobotChatbotSseBuildRecommendMaterial_174Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Autowired
    private AITriageService aiTriageService;

    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Resource
    private ExecutorService aiStreamChatTTLThreadPoolTaskExecutor;

    @Autowired
    private AiChatMemoryServiceClientComponent  aiChatMemoryServiceClientComponent;


    @Override
    public Object run(Binding binding) {
        List<JSONObject> result = new ArrayList<>();
        Map<String, Object> resultMap = new HashMap<>();
        ChatbotStreamEventSourceListener listener = null;
        String streamChatId;
        ScreenItemInfo screenItemInfo;
        Map<String, Object> chatKeyWords = new HashMap<>();
        try {
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.run binding={}", JsonUtil.toJSONString(binding));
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
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.run attachmentList={}",
                    JsonUtil.toJSONString(cardAttachmentList));

            if (binding.hasVariable("chatKeyWords")) {
                chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
            }
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.run chatKeyWords={}",
                    JsonUtil.toJSONString(chatKeyWords));

            //将主诉设置到缓存
            final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
            jimRedisService.setEx(redisKey, chatKeyWords.get("chief_complaint").toString(), 30, TimeUnit.DAYS);

            // 开始处理卡片逻辑
            for (BusinessAttachment attachment : cardAttachmentList) {
                try {
                    List<JSONObject> jsonObjectList = buildRecommendResultChatList(attachment, screenItemInfo, streamChatId, chatKeyWords, listener);
                    if (CollectionUtil.isNotEmpty(jsonObjectList)) {
                        result.addAll(jsonObjectList);
                    }
                } catch (Throwable throwable) {
                    logger.error("RobotChatbotSseBuildRecommendMaterial_174Vega -> buildRecommendResultChatList "
                            + "|attachment:{}, error:{},", attachment, throwable);
                }
            }
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega -> buildRecommendResultChatList | result:{}",
                    JSON.toJSONString(result));
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseBuildRecommendMaterial_174Vega -> buildRecommendResultChatList ex", ex);
        } finally {
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega -> buildRecommendResultChatList finally");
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
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega -> buildRecommendResultChatList attachment为空");
            return new ArrayList<>();
        }
        List<JSONObject> recommendResult = new ArrayList<>();
        String actionCode = businessAttachment.getActionCode();
        logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.run==>actionCode={}", actionCode);
        if (Objects.equals(actionCode, "biz_doctorCard")) {
            // 医生卡
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("chatKeyWords", chatKeyWords);
            checkParam.put("screenItemInfo", screenItemInfo);
            checkParam.put("streamChatId", streamChatId);
            checkParam.put("clickEvent", "withDiseaseDesc");
            checkParam.put(RobotConstants.CHAT_BOT_SSE_LISTENER,listener);
            Map<String, Object> singleIntentChatKeyWords = listener.getVariable("singleIntentChatKeyWords", Map.class);
            if (Objects.nonNull(singleIntentChatKeyWords) && singleIntentChatKeyWords.containsKey("patient_id")) {
                List<Long> patientIds = (List<Long>) singleIntentChatKeyWords.getOrDefault("patient_id", new ArrayList<>());
                if (CollectionUtil.isNotEmpty(patientIds)) {
                    Long patientId = patientIds.get(0);
                    checkParam.put("patientId", patientId);
                }
            }
            Boolean detailedIng=  listener.getVariable("detailed_ing",Boolean.class);
            checkParam.put("detailedIng", detailedIng);
            final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildRecommendDoctorAttachment"));
            if (Objects.nonNull(resMap)) {
                JSONObject res = (JSONObject) resMap;
                JSONObject attachment = res.getJSONObject("attachment");
                listener.onAttachmentEvent(Collections.singletonList(attachment));
                recommendResult.add(attachment);
            }
        } else if (Objects.equals(actionCode, "biz_productCard")) {
            // 普通商卡
            JSONObject jsonObject = buildProductCard(screenItemInfo, chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_patientSelectCard")) {
            // 患者列表卡
            JSONObject jsonObject = buildPatientSelectCard(listener, chatKeyWords);
            listener.onAttachmentEvent(Collections.singletonList(jsonObject));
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
                listener.onAttachmentEvent(Collections.singletonList(resultAddChat));
                recommendResult.add(resultAddChat);
            }
        } else if (Objects.equals(actionCode, "additional_information")) {
            // 补充信息卡
            JSONObject jsonObject = buildAdditionInformationForCard(businessAttachment, screenItemInfo);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "guess_trace_ask")) {
            // 猜你想问卡片
            JSONObject jsonObject = buildGuessTraceAsk(businessAttachment);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "card_quote")) {
            // 说明书卡片
            JSONObject jsonObject = buildReferencesCard(businessAttachment);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_featuredDoctorQACard")) {
            // 精选医生答疑卡
            JSONObject jsonObject = buildSelectDoctorAnswerCard(chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_featuredProductCard")) {
            // 业务-优选商品卡
            JSONObject jsonObject = buildFeaturedProductCard(chatKeyWords, screenItemInfo,listener);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "qa_add_info")) {
            // 详细问诊过程中的信息补充卡
            JSONObject jsonObject = buildQaAddInfoCard(businessAttachment, listener);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode,"biz_exitDetailedQaCard")){
            // 业务-退出详细问诊卡
            JSONObject jsonObject = buildExitDetailedQaCard(listener);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_detailedQaEvaluationCard")) {
            // 业务-详细问诊退出后的评价卡片
            JSONObject jsonObject = buildDetailedQaEvaluationCard(screenItemInfo, listener,chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode,"biz_detailedQaProcessInfoCustomBiz")){
            // 业务- 详细问诊过程中底部数据变化customBiz
            buildDetailedQaProcessInfo(chatKeyWords,screenItemInfo, listener);
        }else if (Objects.equals(actionCode,"biz_detailedQaInfoMonitor")){
            // 上报详细问诊数据到easyBi
            buildDetailedQaInfoMonitorData(chatKeyWords,listener);
        }else if (Objects.equals(actionCode,"biz_detailedCompositeCard")){
            // 业务-详细问诊结束后商卡和医生卡的处理 ,这里在其他内部方法listener
            List<JSONObject> jsonObjectList = buildDetailedCompositeCard(screenItemInfo, listener, chatKeyWords);
            if (CollectionUtil.isNotEmpty(jsonObjectList)){
                recommendResult.addAll(jsonObjectList);
            }
        }else {
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.run暂不支持的actionCode={}", actionCode);
        }

        return recommendResult;
    }


    private List<JSONObject> buildDetailedCompositeCard(ScreenItemInfo screenItemInfo, StreamEventSourceListener listener, Map<String, Object> chatKeyWords) {

        String llmResult = listener.getVariable("llmTextResponse",String.class);

        String  httpUrl = propertyUtil.getShanHeApiDomain()+"/sse/agent/api/completions";

        Map<String,String> headerMap1 =new HashMap<>();
        headerMap1.put("Content-Type","application/json");
        headerMap1.put("X-Request-ID",listener.getStreamChatId());
        headerMap1.put("appToken","222006C551EF921DC3540C21D1AD71F7");

        Map<String,Object> bodyMap1 = new HashMap<>();
        Long  appId1 = 674L;
        bodyMap1.put("query",llmResult);
        bodyMap1.put("appId",appId1);
        bodyMap1.put("envType",1);


        Map<String, String> headerMap2 = new HashMap<>();
        headerMap2.put("Content-Type", "application/json");
        headerMap2.put("X-Request-ID", listener.getStreamChatId());
        headerMap2.put("appToken", "C965C0C7189930A2644928E01CA20FEE");


        ChatBotDetailQaInfo detailQaInfo = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        String query =llmResult;
        List<ChatMessageDTO> chatMessage =new ArrayList<>();
        if (Objects.nonNull(detailQaInfo)){
            try {
                GetChatMessageParamDTO paramDTO = new GetChatMessageParamDTO();
                paramDTO.setPin(listener.getScreenItemInfo().getPin());
                paramDTO.setMemoryId(String.valueOf(detailQaInfo.getDetailedQaId()));
                paramDTO.setMessageNums(detailQaInfo.getCurrentRounds()*2);
                chatMessage = aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(paramDTO);
                query  ="";
            }catch (Throwable ex){
                logger.error("RobotChatbotSseBuildRecommendMaterial_174Vega.buildDetailedCompositeCard ex",ex);
            }
        }
        Map<String, Object> bodyMap2 = new HashMap<>();
        Long appId2 = 698L;
        bodyMap2.put("query", query);
        bodyMap2.put("appId", appId2);
        bodyMap2.put("envType", 1);
        bodyMap2.put("historyMessages",chatMessage);
        Long selectPatientId = listener.getVariable("selectPatientId", Long.class);
        Map<String, Object> userInputs = getHealthRecordUserInputs(listener, selectPatientId);
        bodyMap2.put("userInputs",userInputs);


        // 并行请求，每个请求3秒超时，并转换为JSONObject
        CompletableFuture<JSONObject> productFuture = CompletableFuture.supplyAsync(() ->
                        fetchContent(httpUrl, headerMap1, bodyMap1,appId1),aiStreamChatTTLThreadPoolTaskExecutor
                ).thenApply(content -> {
                    return  handlerProductCardFuture(content,screenItemInfo,listener,chatKeyWords);
                }).exceptionally(ex -> {
                    logger.error("RobotChatbotSseBuildRecommendMaterial_174Vega.productFuture 超时或异常", ex);
                    return null;
                });

        CompletableFuture<JSONObject> doctorFuture = CompletableFuture.supplyAsync(() ->
                fetchContent(httpUrl, headerMap2, bodyMap2,appId2),aiStreamChatTTLThreadPoolTaskExecutor
        ).thenApply(content -> {
            return  handlerDoctorCardFuture(content,screenItemInfo,listener,chatKeyWords);
        }).exceptionally(ex -> {
            logger.error("RobotChatbotSseBuildRecommendMaterial_174Vega.doctorFuture 超时或异常", ex);
            return null;
        });


        List<JSONObject> result = new ArrayList<>();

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
            logger.error("RobotChatbotSseBuildRecommendMaterial_174Vega.getHealthRecordUserInputs ex",ex);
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


    /**
     * 处理构建商卡逻辑-这里是复杂的商卡
     * @param content
     * @param screenItemInfo
     * @param listener
     * @param chatKeyWords
     * @return
     */
    private  JSONObject    handlerProductCardFuture(String content,ScreenItemInfo screenItemInfo, StreamEventSourceListener listener, Map<String, Object> chatKeyWords){
        // 症状等级：0:轻症， 1. 轻中症，2.重症
        Integer symptom_level = (Integer) chatKeyWords.getOrDefault("symptom_level", null);
        boolean isSevereLevel = Objects.equals(symptom_level, 2);
        if (isSevereLevel){
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.handlerProductCardFuture 命中高风险逻辑，不推商卡");
            return null;
        }
        ChatBotDetailQaInfo detailQaInfo = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        if (Objects.isNull(detailQaInfo)){
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.handlerProductCardFuture 不属于详细问诊过程，不推商卡");
            return null;
        }
        boolean showOldProductCard = false;
        if (StringUtil.isBlank(content)){
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.handlerProductCardFuture content为空");
            showOldProductCard = true;
        }
        Map<String, List<String>> diseaseGoodsMap = new LinkedHashMap<>();
        try {
            JSONArray jsonArray = JsonUtil.parseObject(content,JSONArray.class);
            if (CollectionUtil.isEmpty(jsonArray)){
                logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.handlerProductCardFuture jsonArray为空");
                showOldProductCard = true;
            }else {
                for (int i = 0; i < jsonArray.size(); i++) {
                    JSONObject item = jsonArray.getJSONObject(i);
                    String disease = item.getString("Disease");
                    List<String> goods = item.getObject("Goods",List.class);
                    // 过滤条件
                    if (StringUtil.isBlank(disease) || goods == null || goods.isEmpty()) {
                        continue;
                    }
                    diseaseGoodsMap.put(disease, goods);
                }
            }
        }catch (Throwable ex){
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.handlerProductCardFuture json解析失败 ex",ex);
            showOldProductCard =true;
        }
        if (MapUtils.isEmpty(diseaseGoodsMap)){
            showOldProductCard =true;
        }
        if (showOldProductCard){
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.handlerProductCardFuture 需要展示老的商卡");
            return buildFeaturedProductCard(chatKeyWords, screenItemInfo,listener);
        }
        // 构建新的商卡
        Map<String,Object> fassMap = new HashMap<>();
        fassMap.put("diseaseGoodsData",diseaseGoodsMap);
        fassMap.put("userPin",listener.getScreenItemInfo().getPin());
        fassMap.put("screenItemId",screenItemInfo.getScreenItemId());
        fassMap.put("id",String.valueOf(detailQaInfo.getDetailedQaId()));
        Object object = vegaService.executeScript("RobotBuildDiseaseDimensionProductCardAttachment", fassMap);
        if (Objects.isNull(object)){
            return buildFeaturedProductCard(chatKeyWords, screenItemInfo,listener);
        }
        JSONObject jsonObject = (JSONObject) object;
        JSONObject data = jsonObject.getJSONObject("data");
        if (Objects.isNull(data)){
            return buildFeaturedProductCard(chatKeyWords, screenItemInfo,listener);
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


    private  JSONObject    handlerDoctorCardFuture(String content,ScreenItemInfo screenItemInfo, StreamEventSourceListener listener, Map<String, Object> chatKeyWords){
        // 获取主诉，主诉兜底为禁入详细问诊的第一句话
        ChatBotDetailQaInfo detailQaInfo = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        if (Objects.isNull(detailQaInfo)){
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.handlerDoctorCardFuture 不属于详细问诊过程，不推医生卡");
            return null;
        }
        if (Objects.nonNull(content)){
            listener.putVariable("doctorLlmContent",content);
        }
        // 主诉的获取逻辑，优先获取在详细问诊最大轮次=0或者达到最大轮次时候根据大模型生成的
        String  chief_complaint = getChiefComplaint(chatKeyWords,listener, String.valueOf(detailQaInfo.getDetailedQaId()),content);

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




    /**
     * 请求山河
     * @param httpUrl
     * @param headers
     * @param body
     * @return
     */
    private String fetchContent(String httpUrl, Map<String, String> headers, Map<String, Object> body,Long appId) {
        CallerInfo callerInfoAppId = UmpUtil.getInstance().start("RobotChatbotSseBuildRecommendMaterial_174Vega.fetchContent" + "_" + appId);
        try {
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.fetchContent reqBody={}", JsonUtil.toJSONString(body));
            HttpResponse httpResponse = HttpRequest.post(httpUrl)
                    .addHeaders(headers)
                    .timeout(4000)
                    .body(JsonUtil.toJSONString(body))
                    .execute();
            String  content = null;
            if (httpResponse.getStatus() == HttpStatus.HTTP_OK) {
                String responseBody = httpResponse.body();
                logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.fetchContent resultBody={}", responseBody);
                if (StringUtil.isNotBlank(responseBody)) {
                    JSONObject jsonObject = JSONObject.parseObject(responseBody);
                    String code = jsonObject.getString("code");
                    if (Objects.equals(code, "0000")) {
                        JSONObject data = jsonObject.getJSONObject("data");
                        if (data != null) {
                            JSONArray jsonArray = data.getJSONArray("choices");
                            if (jsonArray != null && !jsonArray.isEmpty()) {
                                JSONObject dataJsonObj = jsonArray.getJSONObject(0);
                                if (Objects.nonNull(dataJsonObj)) {
                                    JSONObject message = dataJsonObj.getJSONObject("message");
                                    if (message != null) {
                                        content = message.getString("content");
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (StringUtil.isNotBlank(content)){
                content = content.replace("```", "").replace("json", "").replace("\n", "").replace(" ", "");;
            }
            return content;
        } catch (Exception ex) {
            logger.error("RobotChatbotSseBuildRecommendMaterial_174Vega.fetchContent exception", ex);
            UmpUtil.getInstance().error(callerInfoAppId);
        }finally {
            UmpUtil.getInstance().end(callerInfoAppId);
        }
        return null;
    }



    private JSONObject buildDetailedQaEvaluationCard(ScreenItemInfo screenItemInfo, StreamEventSourceListener listener,Map<String,Object> chatKeyWords) {
        String userPin = screenItemInfo.getPin();
        Long screenRecordId = screenItemInfo.getScreenRecordId();
        ChatBotDetailQaInfo detailedQaInfoCache = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega"
                + ".buildDetailedQaEvaluationCard=>detailedQaInfoCache={}", JsonUtil.toJSONString(detailedQaInfoCache));
        if (Objects.isNull(detailedQaInfoCache)) {
            return null;
        }
        List<String> detailedAaEndStatus = Arrays.asList("-1", "end");
        String detailedAaStatus = detailedQaInfoCache.getDetailedAaStatus();
        if (!detailedAaEndStatus.contains(detailedAaStatus)) {
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.buildDetailedQaEvaluationCard 非end 状态 "
                    + "currentStatus={}", detailedAaStatus);
            return null;
        }
        Map<String, Object> bizData = JsonUtil.parseObject(JsonUtil.toJSONString(detailedQaInfoCache), new TypeReference<Map<String, Object>>() {});
        bizData.put("bizCode", "detailed_qa_info_biz_code");
        bizData.put("detailedQaIdStr", String.valueOf(detailedQaInfoCache.getDetailedQaId()));
        bizData.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
        Map<String, Object> customBizMap = new HashMap<>();
        customBizMap.put("customBiz", bizData);
        listener.onCustomBizDataEvent(customBizMap);

        Integer currentRounds = detailedQaInfoCache.getCurrentRounds();
        if (Objects.isNull(currentRounds)){
            currentRounds = 1;
        }
        if (currentRounds<=2){
            logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.buildDetailedQaEvaluationCard 对话轮次不足 currentRounds={}",currentRounds);
            return null;
        }

        String  doctorLlmContent = listener.getVariable("doctorLlmContent",String.class);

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
            String  chief_complaint = getChiefComplaint(chatKeyWords,listener, String.valueOf(detailedQaInfoCache.getDetailedQaId()),doctorLlmContent);
            TriageDepartmentParam triageDepartmentParam = new TriageDepartmentParam();
            triageDepartmentParam.setUserPin(screenItemInfo.getPin());
            triageDepartmentParam.setDiseaseDesc(chief_complaint);
            if (Objects.nonNull(queryPatientBaseInfoDTO)){
                triageDepartmentParam.setPatientId(queryPatientBaseInfoDTO.getPatientId());
            }
            triageDepartmentParam.setTriageId(screenItemInfo.getScreenRecordId().toString());
            logger.info("RobotChatbotSse174BuildRecommendMaterialVega -> | triageDepartmentParam={}", JsonUtil.toJSONString(triageDepartmentParam));
            TriageDepartmentDTO aiTriageResult = aiTriageService.getAITriageResult(triageDepartmentParam);
            logger.info("RobotChatbotSse174BuildRecommendMaterialVega ->  | aiTriageResult={}", JsonUtil.toJSONString(aiTriageResult));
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
            logger.error("RobotChatbotSse174BuildRecommendMaterialVega ex",ex);
        }

        // 将本次的详细问诊标记弄成无效
        detailedQaInfoCache.setDetailedAaStatus("-1");
        robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecordId,detailedQaInfoCache);
        return (JSONObject) object;
    }







    public static String buildKeyPhrase(Map<String, Object> llmContentMap) {
        if (llmContentMap == null || llmContentMap.isEmpty()) {
            return "";
        }
        List<String> areaList = (List<String>) llmContentMap.getOrDefault("Area",Collections.emptyList());
        List<String> hospitalList = (List<String>) llmContentMap.getOrDefault("Hospital",Collections.emptyList());

        StringBuilder hospitalAreaBuffer = new StringBuilder();
        if (!hospitalList.isEmpty()) {
            hospitalAreaBuffer.append(hospitalList.get(0));
        } else if (!areaList.isEmpty()) {
            hospitalAreaBuffer.append(areaList.get(0));
        }
        String  hospitalArea =hospitalAreaBuffer.toString();

        List<String> departmentList = (List<String>) llmContentMap.getOrDefault("Department",Collections.emptyList());
        String  department = null;
        if (!departmentList.isEmpty()) {
            department = departmentList.get(0);
        }
        List<String> doctorList = (List<String>) llmContentMap.getOrDefault("Doctor",Collections.emptyList());

        String  doctor = null;
        if (!doctorList.isEmpty()) {
            doctor = doctorList.get(0);
        }

        List<String> diseaseList = (List<String>) llmContentMap.getOrDefault("Disease",Collections.emptyList());
        List<String> symptomList = (List<String>) llmContentMap.getOrDefault("Symptom",Collections.emptyList());

        StringBuilder diseaseBuilder = new StringBuilder();
        if (!diseaseList.isEmpty()) {
            diseaseBuilder.append(diseaseList.get(0));
        } else if (!symptomList.isEmpty()) {
            diseaseBuilder.append(symptomList.get(0));
        }
        String  diseaseSymptom =diseaseBuilder.toString();

        // 按优先级排序并取前两个非空值
        List<String> result = new ArrayList<>();


        if (StringUtil.isNotBlank(doctor)) result.add(doctor);
        if (StringUtil.isNotBlank(diseaseSymptom)) result.add(diseaseSymptom);
        if (StringUtil.isNotBlank(department)) result.add(department);
        if (StringUtil.isNotBlank(hospitalArea)) result.add(hospitalArea);

        //  少了一层排序



        // 取前两个有效值并用逗号分隔
        return result.stream()
                .limit(2)
                .collect(Collectors.joining(" "));
    }


    private String getChiefComplaint(Map<String, Object> chatKeyWords, StreamEventSourceListener listener,String detailedId,String doctorLlmContent) {
        String chief_complaint = null;
        try {
            // 使用 大型模生成的主诉
            if (StringUtil.isNotBlank(detailedId)){
                String chiefComplaintInfoKey = RobotRedisKeyUtil.getDetailedQaChiefComplaintInfoKey(listener.getScreenItemInfo().getScreenItemId(), detailedId);
                String s = jimRedisService.get(chiefComplaintInfoKey);
                if (StringUtil.isNotBlank(s)){
                    logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.getChiefComplaint chief_complaint={}",s);
                    chief_complaint  =s;
                }
            }
            // 使用模型的抽词
            if (StringUtil.isBlank(chief_complaint)){
                if (StringUtil.isNotBlank(doctorLlmContent)){
                    try {
                        Map<String,Object>  llmContentMap = JsonUtil.parseObject(doctorLlmContent,Map.class);
                        chief_complaint = buildKeyPhrase(llmContentMap);
                        logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.getChiefComplaint llmContentMap chief_complaint={}",chief_complaint);
                    }catch (Throwable ex){
                        logger.error("RobotChatbotSseBuildRecommendMaterial_174Vega.getChiefComplaint llmContentMap ex",ex);
                    }
                }
            }

            // 使用算法抽词
            if (StringUtil.isBlank(chief_complaint)){
                chief_complaint  = (String) chatKeyWords.get("chief_complaint");
                logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.getChiefComplaint chief_complaint 使用主诉抽词 chief_complaint={}",chief_complaint);
            }

            // 使用详细问诊的第一句query
            if (StringUtil.isNotBlank(detailedId) && StringUtil.isBlank(chief_complaint)){
                String chiefComplaintInfoKey = RobotRedisKeyUtil.getDetailedQaFirstQueryInfoKey(listener.getScreenItemInfo().getScreenItemId(), detailedId);
                String s = jimRedisService.get(chiefComplaintInfoKey);
                if (StringUtil.isNotBlank(s)){
                    logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.getChiefComplaint firstQuery chief_complaint={}",s);
                    chief_complaint  =s;
                }
            }

            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            if (StringUtil.isBlank(chief_complaint)){
                String lastChiefComplaintKey = RobotRedisKeyUtil.getScreenRecordLastChiefComplaintKey(screenItemInfo.getScreenRecordId().toString(),
                        screenItemInfo.getPin());
                chief_complaint = jimRedisService.get(lastChiefComplaintKey);
                logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.getChiefComplaint 最后获取的主诉 chief_complaint={}",chief_complaint);
            }
        }catch (Throwable ex){
            logger.error("RobotChatbotSseBuildRecommendMaterial_174Vega.getChiefComplaint ex",ex);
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
     * 构建详细问诊过程中的信息补充卡
     *
     * @param businessAttachment
     * @param listener
     * @return
     */
    private JSONObject buildQaAddInfoCard(BusinessAttachment businessAttachment, ChatbotStreamEventSourceListener listener) {
        String content = businessAttachment.getContent();
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("llm_result", content);
        faasParam.put("listener", listener);
        ChatBotDetailQaInfo chatBotDetailQaInfo =
                listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
        if (Objects.isNull(chatBotDetailQaInfo)){
            chatBotDetailQaInfo = robotDetailedQaCacheUtils.getDetailedQaInfoCache(listener.getScreenItemInfo().getPin(), listener.getScreenItemInfo().getScreenRecordId());
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.buildQaAddInfoCard -> run chatBotDetailQaInfo={}", chatBotDetailQaInfo);
        Map<String, Object> bizData = JsonUtil.parseObject(JsonUtil.toJSONString(chatBotDetailQaInfo), new TypeReference<Map<String, Object>>() {});
        bizData.put("bizCode", "detailed_qa_info_biz_code");
        bizData.put("detailedQaIdStr", String.valueOf(chatBotDetailQaInfo.getDetailedQaId()));
        bizData.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
        Map<String, Object> customBizMap = new HashMap<>();
        customBizMap.put("customBiz", bizData);
        listener.onCustomBizDataEvent(customBizMap);


        Object map = vegaService.executeScript("BuildDiagnosisInformationCollectionCardAttachment", faasParam);
        if (Objects.isNull(map)) {
            return null;
        }
        JSONObject jsonObject = (JSONObject) map;
        Map<String, Object> bizDataNew = new HashMap<>();
        bizDataNew.putAll(bizData);
        Boolean isPictureUpload = listener.getVariable("isPictureUpload", Boolean.class);
        logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega.buildQaAddInfoCard isPictureUpload={}",isPictureUpload);
        if (isPictureUpload){
            bizDataNew.put("pictureBizCode", "commonImageUpload");
            bizDataNew.put("pictureAiType","commonType");
        }
        jsonObject.put("customBiz",bizDataNew);

        return  jsonObject;
    }


    private JSONObject buildFeaturedProductCard(Map<String, Object> chatKeyWords, ScreenItemInfo screenItemInfo,StreamEventSourceListener listener) {
        boolean productNames = chatKeyWords.containsKey("product_names");
        if (!productNames) {
            return null;
        }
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
        logger.info("RobotChatbotSseBuildRecommendMaterial_174Vega -> buildRecommendResultChat | 替换后的llm_result:{}",
                llm_result);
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
            logger.error("RobotChatbotSse174BuildRecommendMaterialVega -> buildAdditionInformationCard | throwable",
                    throwable);
            array = JSON.parseArray(defaultAddInformation, JSONObject.class);
        }

        JSONObject jsonObject1 = buildChat(array);
        logger.info("RobotChatbotSse174BuildRecommendMaterialVega -> buildAdditionInformationCard | jsonObject1:{}",
                jsonObject1.toJSONString());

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

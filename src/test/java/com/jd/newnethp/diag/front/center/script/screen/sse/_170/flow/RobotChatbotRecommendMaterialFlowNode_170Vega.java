package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * @ClassName RobotChatbotRecommendMaterialFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 172 推卡逻辑节点
 * @Date 11:14 2025/7/23
 **/
public class RobotChatbotRecommendMaterialFlowNode_170Vega extends SingletonScript {

    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    private static final List<String> combinationMedicationGuess = Arrays.asList("%s和什么药一起吃效果更好？", "%s可以和哪些药物搭配使用，能够起到协同作用？", "%s和哪些药物的联合使用可以增强疗效？");





    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            Map<String,Object>  chatKeyWords = processContext.get(RobotConstants.CHAT_KEY_WORDS);
            if (chatKeyWords == null){
                chatKeyWords =new HashMap<>();
            }
            logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));
            // 获取过滤后的actionCodeList
            List<String> actionCodeList = processContext.getCompResult("actionCodeList",List.class);
            if (CollectionUtil.isEmpty(actionCodeList)){
                logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega.run actionCodeList为空，不处理推卡逻辑，直接结束");
                result.put("isFinish", true);
                return result;
            }
            logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega.run actionCodeList={}", JsonUtil.toJSONString(actionCodeList));
            // 根据actionCode构建对应的卡
            for (String actionCode : actionCodeList) {
                try {
                    List<JSONObject> jsonObjectList = buildRecommendResultChatList(actionCode,chatKeyWords, listener, processContext);
                    logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega -> buildRecommendResultChatList jsonObjectList={}", JsonUtil.toJSONString(jsonObjectList));
                } catch (Throwable throwable) {
                    logger.error("RobotChatbotRecommendMaterialFlowNode_170Vega -> buildRecommendResultChatList |actionCode:{}, error:{},", actionCode, throwable);
                }
            }
        } catch (Throwable ex) {
            logger.error("RobotChatbotRecommendMaterialFlowNode_170Vega.run ex", ex);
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
        // 使用if 效率要比switch高很多
        if (Objects.equals(actionCode,"biz_realPeopleCard")){
            JSONObject jsonObject = (JSONObject) chatKeyWords.get("person_name");
            if (Objects.nonNull(jsonObject)){
                JSONObject realPersonCard = executeCardType(listener,jsonObject, chiefComplaint, chatKeyWords);
                if (Objects.nonNull(realPersonCard)) {
                    listener.onAttachmentEvent(Collections.singletonList(realPersonCard));
                    recommendResult.add(realPersonCard);
                }
            }
        }else if (Objects.equals(actionCode,"biz_realPeopleCard_model")){
            // 药师文字链
            JSONObject jsonObject = buildRealPeopleCardModel(listener.getScreenItemInfo(),chatKeyWords,listener,chiefComplaint);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode, "guess_trace_ask")) {
            // 追问
            JSONObject traceAskCard = buildGuessTraceAsk(processContext);
            if (Objects.nonNull(traceAskCard)) {
                recommendResult.add(traceAskCard);
                listener.onAttachmentEvent(Collections.singletonList(traceAskCard));
            }
        } else if (Objects.equals(actionCode, "biz_featuredDoctorQACard")) {
            // 精选医生答疑卡
            JSONObject jsonObject = buildSelectDoctorAnswerCard(chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode, "biz_productCard") ){
            // 业务-优选商品卡
            JSONObject jsonObject = buildProductCard(listener.getScreenItemInfo(), chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode, "biz_pharmacistProductCard") ){
            // 业务-优选商品卡
            JSONObject jsonObject = buildPharmacistProductCard(listener,processContext);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode, "biz_PharmacistLineData")) {
            // 药师文字链
            JSONObject jsonObject = buildPharmacistLineDataWithModel(listener,chatKeyWords, "问药师",chiefComplaint);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode, "biz_custom_choose_help_guide")){
            // 挑选指南
            JSONObject jsonObject = buildChooseHelpGuide(chatKeyWords, listener);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode, "biz_highRiskCardDoctor")){
            // 高危药品推医生卡
            JSONObject jsonObject = buildGaoWeiDoctorCard(listener, chatKeyWords, processContext);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_combinationMedicationCardNew")) {
            // 联合用药卡
            JSONObject jsonObject = buildJointConsultationCardNew(listener, chatKeyWords,drugSkuId);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode,"biz_infoCollectionCode")){
            // 信息采集卡
            JSONObject jsonObject = buildAdditionInformationCard(listener, chatKeyWords,processContext);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else if (Objects.equals(actionCode,"biz_healthTipsCard")){
            JSONObject jsonObject = buildHealthTipCard(chatKeyWords, listener,processContext);
            if (Objects.nonNull(jsonObject)) {
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                recommendResult.add(jsonObject);
            }
        }else {
            logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega.run暂不支持的actionCode={}", actionCode);
        }
        return recommendResult;
    }

    private JSONObject buildGaoWeiDoctorCard(StreamEventSourceListener listener, Map<String, Object> chatKeyWords, ChatbotFlowProcessContext processContext) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega-->buildGaoWeiDoctorCard start, listener={}, chatKeyWords={}, processContext={}", JsonUtil.toJSONString(listener), JsonUtil.toJSONString(chatKeyWords), JsonUtil.toJSONString(processContext));
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        String realPersonCardType = (String) chatKeyWords.get("RealpersonCard");
        // 如果模型推卡，则不推高危医生文字链
        if (StringUtil.isNotEmpty(realPersonCardType) && !Objects.equals(realPersonCardType, "0")){
            return null;
        }

        String streamChatId = listener.getStreamChatId();
        String chiefComplaint = (String) chatKeyWords.get("chief_complaint");
        String cardDoctor = (String) chatKeyWords.get("card_doctor");
        if (!Objects.equals(cardDoctor,"0")){
            return null;
        }
        String jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=SXY_AItoManual";
        if (StringUtil.isNotBlank(chiefComplaint)) {
            jump_url = jump_url + "&robotUuid=" + streamChatId;
        }
        logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega 后jump_url:{}", jump_url);
        return buildPharmacistLineData(screenItemInfo, "问医生", jump_url);
    }


    private JSONObject executeCardType(StreamEventSourceListener listener, JSONObject attachmentItem, String chiefComplaint, Map<String, Object> chatKeyWords) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("streamChatId", listener.getStreamChatId());
        checkParam.put("screenItemInfo", listener.getScreenItemInfo());
        checkParam.put("attachmentItem", attachmentItem);
        checkParam.put("chiefComplaint", chiefComplaint);
        final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotManualIntentMaterialVega"));
        if (MapUtils.isEmpty(resMap)) {
            return null;
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("data", resMap);
        resultAddChat.put("position", "list");
        resultAddChat.put("code", "RealRoleCard");
        resultAddChat.put("nativeId", "00010169");
        return resultAddChat;
    }

    private JSONObject buildHealthTipCard(Map<String, Object> chatKeyWords, StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {


        String  health_tips_content = (String) chatKeyWords.get("health_tips");
        if (StringUtil.isBlank(health_tips_content)){
            return null;
        }

        JSONObject dataObj = new JSONObject();
        JSONObject header =new JSONObject();
        header.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/333132/22/11618/3046/68c16461F44a030fd/867c3345a2c7743d.png");
        header.put("title","健康小贴士");
        dataObj.put("header",header);
        JSONObject content =new JSONObject();
        content.put("content",health_tips_content);
        dataObj.put("data",content);


        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "00010298");
        resultAddChat.put("nativeId", "00010298");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", dataObj);
        return resultAddChat;

    }

    private JSONObject buildChooseHelpGuide(Map<String, Object> chatKeyWords,StreamEventSourceListener listener) {
        //挑选指南和参考来源二选一   优先级：挑选指南 > 参考来源
        List<JSONObject> quotaList = new ArrayList<>();
        try {
            // 挑选指南
            Map<String, Object> faasParam1 = Maps.newHashMap();
            faasParam1.put("chatKeyWords", chatKeyWords);
            faasParam1.put("screenItemInfo", listener.getScreenItemInfo());
            final JSONObject chooseGuide = (JSONObject) fassExecuteService.executeFaasScriptList(faasParam1, Collections.singletonList("BuildChooseGuideAttachment"));
            logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega-->buildChooseHelpGuide end, chooseGuide={}", JsonUtil.toJSONString(chooseGuide));
            if (Objects.nonNull(chooseGuide) && MapUtils.isNotEmpty(chooseGuide)) {
                quotaList.add(chooseGuide);
            }
        } catch (Throwable throwable) {
            logger.error("RobotChatbotRecommendMaterialFlowNode_170Vega -> hasCardQuoteRedisKey | throwable", throwable);
        }
        logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega-->buildChooseHelpGuide end, quotaList={}", JsonUtil.toJSONString(quotaList));
        if (CollectionUtil.isEmpty(quotaList)) {
            return null;
        }
        JSONObject jsonObject = quotaList.get(0);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "referencesCard");
        resultAddChat.put("position", "list");
        resultAddChat.put("data", jsonObject);
        resultAddChat.put("lastEnd", false);
        return resultAddChat;
    }

    private JSONObject buildAdditionInformationCard(StreamEventSourceListener listener,Map<String,Object> chatKeyWords,ChatbotFlowProcessContext processContext) {
        List<JSONObject> rationalUseInfoOptions = (List<JSONObject>) chatKeyWords.get("rational_use_info_options");
        if (rationalUseInfoOptions.isEmpty()){
            logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega.buildAdditionInformationCard 信息采集卡为空");
            return null;
        }
        String remaining_round = (String) chatKeyWords.get("remaining_round");

        // 健康档案
        Map patientInfo = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
        Long selectPatientId = null;
        if (MapUtil.isNotEmpty(patientInfo)){
            selectPatientId = (Long) patientInfo.get("pid");
        }
        JSONObject attachmentResult;
        Integer isMultiAdditionInformationCard = 0;
        if (rationalUseInfoOptions.size() == 1) {
            attachmentResult = singleAdditionInformationCard(rationalUseInfoOptions, listener,processContext);
        }else {
            attachmentResult = multiAdditionInformationCard(rationalUseInfoOptions, listener);
            isMultiAdditionInformationCard =1;
        }
        if (attachmentResult == null) {
            logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega.buildAdditionInformationCard attachmentResult为空 ");
            return null;
        }
        Map<String, Object> bizData = new HashMap<>();

        // 计算当前已经进行轮次
        Integer currentRounds = null;
        String  infoCollectId = processContext.getChatKeyWords("infoCollectionId",String.class);
        JSONObject bizCodeObj = listener.getVariable("customBiz", JSONObject.class);
        if (Objects.nonNull(bizCodeObj)){
            currentRounds = bizCodeObj.getInteger("currentRounds");
            if (StringUtil.isBlank(infoCollectId)){
                infoCollectId = bizCodeObj.getString("infoCollectId");
            }
        }
        logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega.run currentRounds={}",currentRounds);
        if (Objects.isNull(currentRounds)){
            currentRounds = 0;
        }
        bizData.put("currentRounds", currentRounds+1);

        if (StringUtil.isNotEmpty(remaining_round)) {
            bizData.put("remainingRound", remaining_round);
        }
        bizData.put("infoCollectId",infoCollectId);
        bizData.put("bizCode", "pharmacistInfoCollectionNew");
        bizData.put("isMulti",isMultiAdditionInformationCard);
        // 0-表示给用户退信息补充卡后用户点击卡片回复，1-表示给用户推卡后用户选择自由回复
        bizData.put("isClickCard", "0");
        bizData.put("patientId", selectPatientId);
        // 设置下意图
        Map  intentMap = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
        String intent = (String) intentMap.get("originIntent");
        String subcommand = (String) intentMap.get("originSubcommand");
        if (StringUtil.isBlank(intent)){
            intent = (String) intentMap.get("intent");
        }
        if (StringUtil.isBlank(subcommand)){
            subcommand = (String) intentMap.get("subcommand");
        }
        bizData.put("intent_key", intent);
        bizData.put("subcommand_key", subcommand);

        attachmentResult.put("customBiz", JsonUtil.toJSONString(bizData));

        Map<String, Object> customBizMap = new HashMap<>();
        bizData.put("isClickCard", "1");
        customBizMap.put("customBiz", bizData);
        listener.onCustomBizDataEvent(customBizMap);

        String firstRoundsInfoCollectEnd = listener.getVariable("firstRoundsInfoCollectEnd", String.class);
        if (StringUtil.isNotBlank(infoCollectId) && Objects.equals(firstRoundsInfoCollectEnd,"1")){
            listener.putVariable("infoCollectId",infoCollectId);
            listener.putVariable("currentRounds",1);
            Map<String, Object> fassMap = new HashMap<>();
            fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
            fassMap.put(RobotConstants.CHAT_BOT_FLOW_CONTEXT, processContext);
            aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(() -> {
                vegaService.executeScript("RobotChatbotChiefComplaintSummaryComponent_Vega", fassMap);
            });

            buildCollectRoundMsgContext(processContext, rationalUseInfoOptions);

        }
        return attachmentResult;
    }

    private  void buildCollectRoundMsgContext(ChatbotFlowProcessContext processContext, List<JSONObject> rationalUseInfoOptions) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega.buildCollectRoundMsgContext 开始信息采集第一轮自定义上下文");
        JSONObject jsonObject = rationalUseInfoOptions.get(0);
        if (jsonObject==null || jsonObject.isEmpty()){
            return;
        }
        if (jsonObject.containsKey("title")){
            String title = (String) jsonObject.get("title");
            if (StringUtil.isNotBlank(title)){
                List<ChatMessageDTO> chatMessages =new ArrayList<>();
                ChatMessageDTO userMsg = new ChatMessageDTO();
                userMsg.setRole("user");
                userMsg.setContent("已收到你的回答");
                chatMessages.add(userMsg);
                ChatMessageDTO assistantMsg = new ChatMessageDTO();
                assistantMsg.setRole("assistant");
                assistantMsg.setContent(title);
                chatMessages.add(assistantMsg);
                processContext.putCompResult("customMessageContextList",chatMessages);
            }
        }
    }


    private JSONObject singleAdditionInformationCard(List<JSONObject> array, StreamEventSourceListener listener,ChatbotFlowProcessContext processContext) {
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("llm_result", JsonUtil.toJSONString(array));
        faasParam.put("listener", listener);
        Object map = vegaService.executeScript("BuildDiagnosisInformationCollectionCardAttachment", faasParam);
        if (Objects.isNull(map)) {
            return null;
        }
        String agentSource = processContext.getCompResult(RobotConstants.NODE_ENTER_SOURCE, String.class);

        JSONObject cardData = (JSONObject) map;
        if (Objects.equals("agent", agentSource)) {
            cardData.put("position", "suffix");
            cardData.put("lastEnd", false);
        }else {
            cardData.put("position", "list");
        }
        return cardData;
    }


    private JSONObject buildJointConsultationCardNew(StreamEventSourceListener listener, Map<String, Object> chatKeyWords,String drugSkuId) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega-->buildJointConsultationCardNew start, listener={}, chatKeyWords={}, drugSkuId={}", JsonUtil.toJSONString(listener), JsonUtil.toJSONString(chatKeyWords), JsonUtil.toJSONString(drugSkuId));
        String supplementaryInformation = (String) chatKeyWords.get("SupplementaryInformation");
        String drugCombination = (String) chatKeyWords.get("DrugCombination");
        String productCard = (String) chatKeyWords.get("ProductCard");
        List<String> drugs  = (List<String>) chatKeyWords.get("Drugs");

        // 推联合用药
        if (Objects.equals(drugCombination, "1")) {
            JSONObject promptCombinationObject = buildCombinationMedicationCard(listener, chatKeyWords, drugSkuId);
            if (Objects.nonNull(promptCombinationObject)) {
                return promptCombinationObject;
            }
        }
        // 处理互斥逻辑，有病情补充则不推商卡
        if (Objects.equals("1", supplementaryInformation)){
            return null;
        }
        // 推商卡
        if (Objects.equals(productCard, "1")) {
            JSONObject productCardObject = buildFeaturedProductCard(drugs, listener.getScreenItemInfo(), drugSkuId);
            logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega-->buildJointConsultationCardNew end, productCardObject={}", JsonUtil.toJSONString(productCardObject));
            if (Objects.nonNull(productCardObject)) {
                return productCardObject;
            }
        }
        return null;
    }

    private JSONObject buildCombinationMedicationCard(StreamEventSourceListener listener, Map<String, Object> chatKeyWords, String drugSkuId) {
        // 现有sku维度
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        PageTouchstoneResult combinationAbTest = grayscaleService.pageTouchstone(screenItemInfo.getPin(), "JDHNethpPatient_98621", null, false);
        Map<String, List<JSONObject>> drugDetailInfoMap = (Map<String, List<JSONObject>>)chatKeyWords.get("drug_combination_top3_match");
        boolean flag1 = Objects.nonNull(combinationAbTest) && combinationAbTest.getLabel().equals("new");
        if (!flag1) {
            return buildCombinationMedicationSkuCard(screenItemInfo, chatKeyWords, drugDetailInfoMap, drugSkuId);
        }else {
            //新增drug维度
            return buildCombinationMedicationDrugCard(screenItemInfo, chatKeyWords, drugDetailInfoMap, drugSkuId);
        }
    }

    private JSONObject buildCombinationMedicationDrugCard(ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords, Map<String, List<JSONObject>> drugDetailInfoMap, String drugSkuId) {
        // 获取drug维度联合用药卡
        String drugCombinationSource = (String) chatKeyWords.get("DrugCombinationSource");
        List<String> combinationList  = (List<String>) chatKeyWords.get("Combination");
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("drugSkuId", drugSkuId);
        checkParam.put("combinationMedicationIntentDrugNames", combinationList);
        checkParam.put("drugCombinationSource", drugCombinationSource);
        checkParam.put("drugDetailInfoMap", drugDetailInfoMap);
        Map map = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildCombinationMedicationDrugCardAttachment"));
        JSONObject drugCombinationObject = (JSONObject) map;
        return drugCombinationObject;
    }

    private JSONObject buildCombinationMedicationSkuCard(ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords, Map<String, List<JSONObject>> drugDetailInfoMap, String drugSkuId) {
        // 获取skuId维度联合用药卡
        String drugCombinationSource = (String) chatKeyWords.get("DrugCombinationSource");
        List<String> combinationList  = (List<String>) chatKeyWords.get("Combination");
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("drugSkuId", drugSkuId);
        checkParam.put("combinationMedicationIntentDrugNames", combinationList);
        checkParam.put("drugCombinationSource", drugCombinationSource);
        checkParam.put("drugDetailInfoMap", drugDetailInfoMap);
        Map map = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildCombinationMedicationSkuCardAttachment"));
        JSONObject drugCombinationObject = (JSONObject) map;
        return drugCombinationObject;
    }

    private JSONObject buildPromptCombinationMedicationCard(StreamEventSourceListener listener, Map<String, Object> chatKeyWords) {
        String drugCombinationSource = (String) chatKeyWords.get("DrugCombinationSource");
        List<String> combinationList  = (List<String>) chatKeyWords.get("Combination");
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", listener.getScreenItemInfo());
        checkParam.put("streamChatId", listener.getStreamChatId());
        checkParam.put("chatKeyWords", chatKeyWords);
        checkParam.put("isCombinationMedicationIntent", true);
        checkParam.put("combinationMedicationIntentDrugNames", combinationList);
        checkParam.put("drugCombinationSource", drugCombinationSource);

        Object object = vegaService.executeScript("BuildPromptCombinationMedicationCardAttachment", checkParam);
        JSONObject drugCombinationObject = (JSONObject) object;
        return drugCombinationObject;
    }


    private JSONObject buildPharmacistProductCard(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        Map<String, Object> chatKeyWords = processContext.get(RobotConstants.CHAT_KEY_WORDS);
        //模型说不出，则不出，如果模型说出则以模型为准。如果模型啥都不说，则出
        String supplementaryInformation = (String) chatKeyWords.get("SupplementaryInformation");
        String drugCombination = (String) chatKeyWords.get("DrugCombination");
        String productCard = (String) chatKeyWords.get("ProductCard");
        if (Objects.equals("1",supplementaryInformation) || Objects.equals("1",drugCombination) || Objects.equals("1",productCard)) {
            return null;
        }
        // 业务-药师优选商品卡
        boolean containProductNames = chatKeyWords.containsKey("product_names");
        if (!containProductNames) {
            return null;
        }
        String drugSkuId = processContext.getCompResult("drugSkuId",String.class);
        final List<String> productNames = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("product_names")), String.class);
        return buildFeaturedProductCard(productNames, listener.getScreenItemInfo(),drugSkuId);

    }


    private JSONObject buildFeaturedProductCard(List<String> productNames, ScreenItemInfo screenItemInfo,String drugSkuId) {
        if (CollectionUtil.isEmpty(productNames)) {
            return null;
        }
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put("product_names", productNames);
        faasParam.put("drugSkuId", drugSkuId);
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


    private JSONObject buildProductCard(ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords) {
        JSONObject jsonObject = null;
        if (chatKeyWords.containsKey("sku_id_list")) {
            final List<String> skuIdList = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("sku_id_list")), String.class);
            jsonObject = executeSkuIdListSkuCard(screenItemInfo, skuIdList);
        }
        if (chatKeyWords.containsKey("product_names")) {
            final List<String> productNames = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("product_names")), String.class);
            jsonObject = executeProductNamesSkuCard(screenItemInfo, productNames);
        }
        if (Objects.nonNull(jsonObject)) {
            return jsonObject;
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



    private JSONObject buildPharmacistLineDataWithModel(StreamEventSourceListener listener,Map<String,Object> chatKeyWords, String linkText,String chiefComplaint) {
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        // 优先以模型输出为准，模型不出时，输出文字链，兼容老流程
        JSONObject realPersonCardModel = buildRealPeopleCardModel(screenItemInfo, chatKeyWords,listener,chiefComplaint);
        if (realPersonCardModel != null){
            return realPersonCardModel;
        }
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        String jumpUrl = "";
        if (StringUtil.isEmpty(bizCode)){
            jumpUrl = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1496807124567557&material=1496807124567557&configType=5&hy_entry=ChatBot_Nutritionist";
        }
        return buildPharmacistLineData(screenItemInfo, linkText, jumpUrl);
    }




    private JSONObject buildRealPersonCard(Map<String, Object> checkParam) {
        Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
        if (MapUtils.isEmpty(resMap)) {
            return null;
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("data", resMap);
        resultAddChat.put("position", "suffix");
        resultAddChat.put("code", "RealRoleCard");
        resultAddChat.put("nativeId", "00010169");
        return resultAddChat;
    }


    private JSONObject buildRealPeopleCardModel(ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords,StreamEventSourceListener listener,String chiefComplaint) {
        if (MapUtil.isEmpty(chatKeyWords)){
            return null;
        }
        // 是否出病情补充卡
        String supplementaryInformation = (String) chatKeyWords.get("SupplementaryInformation");
        String realPersonCardType = (String) chatKeyWords.get("RealpersonCard");
        String text = (String) chatKeyWords.get("Text");
        if (Objects.equals("1", supplementaryInformation)){
            text = "";
        }
        // 如果真人卡类型为0，则不推送真人卡
        if (Objects.equals(realPersonCardType, "0")){
            return null;
        }
        // 如果没有带入sku，RealpersonCard=2|3时都执行3
        String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
        logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega.buildRealPeopleCardModel skuId={}",skuId);
        if (Arrays.asList("2", "3").contains(realPersonCardType)) {
            if (StringUtil.isBlank(skuId)) {
                realPersonCardType = "3";
            }
        }
        ChatbotBizCodeEnum bizCodeEnum = listener.getVariable("chatBotBizCodeEnum", ChatbotBizCodeEnum.class);
        String  bizCode = null;
        if (Objects.nonNull(bizCodeEnum)) {
            bizCode = bizCodeEnum.getCode();
        }
        //realPersonCard="1"代表展示真人药师链接，realPersonCard="2"代表展示店铺客服链接，realPersonCard="3"代表展示平台客服链接
        String jumpUrl = "";
        String backUrl = "";
        if (StringUtil.isEmpty(bizCode)){
            jumpUrl = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1496807124567557&material=1496807124567557&configType=5&hy_entry=ChatBot_Nutritionist";
        }
        String linkText = "问药师";
        JSONObject showInfo = null;
        if (Objects.equals(realPersonCardType, "2")) {
            linkText = "问店铺客服";
            jumpUrl = "https://jdcs2.m.jd.com/?entry=m-item";
            backUrl = "https://img13.360buyimg.com/imagetools/jfs/t1/326654/16/8764/66873/68a716faF7f3de2e4/44d1d387c2a222a6.png";
            String contenStr = "{\n" +
                    "            \"avatar\":\n" +
                    "        \"https://img10.360buyimg.com/imagetools/jfs/t1/347333/6/22/20888/68bab807F4cd944dd/7db22a93abf0f59c.png\",\n" +
                    "                    \"title\":\"商品店铺客服\",\n" +
                    "            \"description\":\"商品、优惠、快递、订单、售后等\",\n" +
                    "                \"serviceInfo\":\"相关问题，请咨询店铺客服\",\n" +
                    "                \"buttonText\":\"去咨询\",\n" +
                    "                \"jumpUrl\":\"\",\n" +
                    "                \"interfaceFlag\":\"\"\n" +
                    "        }";
            showInfo = JsonUtil.parseObject(contenStr);

        }
        if (Objects.equals(realPersonCardType, "3")) {
            linkText = "问平台客服";
            jumpUrl = "https://jdcs2.m.jd.com/?entry=m-item&venderId=1";
            backUrl = "https://img11.360buyimg.com/imagetools/jfs/t1/328939/19/8724/67744/68a717acFa7b65db6/a268bff779956a1b.png";
            String contenStr = "{\n" +
                    "            \"avatar\":\n" +
                    "        \"https://img10.360buyimg.com/imagetools/jfs/t1/347333/6/22/20888/68bab807F4cd944dd/7db22a93abf0f59c.png\",\n" +
                    "                    \"title\":\"京东平台客服\",\n" +
                    "            \"description\":\"账户、支付、订单、商家纠纷等\",\n" +
                    "                \"serviceInfo\":\"相关问题，请咨询平台客服\",\n" +
                    "                \"buttonText\":\"去咨询\",\n" +
                    "                \"jumpUrl\":\"\",\n" +
                    "                \"interfaceFlag\":\"\"\n" +
                    "        }";
            showInfo = JsonUtil.parseObject(contenStr);
        }
        if (StringUtil.isNotEmpty(jumpUrl) && StringUtil.isNotEmpty(skuId)) {
            jumpUrl = jumpUrl + "&pid=" + skuId;
        }
        if (Objects.nonNull(showInfo)){
            showInfo.put("linkUrl", jumpUrl);
        }
        // text为空，推送文字链，否则推送真人卡
        if (StringUtil.isBlank(text)){
            return buildPharmacistLineData(screenItemInfo, linkText, jumpUrl);
        }
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        Map<String, Object> cardParams = new HashMap<>();
        cardParams.put("text", text);
        cardParams.put("linkText", linkText);
        cardParams.put("jumpUrl", jumpUrl);
        cardParams.put("backUrl", backUrl);
        if(Objects.nonNull(showInfo)) {
            cardParams.put("showInfo", showInfo);
        }
        if (StringUtil.isNotEmpty(chiefComplaint)) {
            cardParams.put("chief_complaint", chiefComplaint);
        }
        checkParam.put("cardParams", cardParams);
        checkParam.put("cardType", "8");
        return buildRealPersonCard(checkParam);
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


    private JSONObject buildPharmacistLineData(ScreenItemInfo screenItemInfo, String linkText,String jumpUrl) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("linkText", linkText);
        checkParam.put("jumpUrl", jumpUrl);
        Map map = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildPharmacistLineEnterAttachment"));
        if (map==null || MapUtil.isEmpty(map)){
            return null;
        }
        JSONObject jsonObject = (JSONObject) map;
        if (Objects.isNull(jsonObject)) {
            return null;
        }
        return jsonObject;
    }

    /**
     * 追问
     * @param processContext
     * @return
     */
    private JSONObject buildGuessTraceAsk(ChatbotFlowProcessContext processContext) {
        logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega->buildGuessTraceAsk");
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


    private JSONObject multiAdditionInformationCard(List<JSONObject> array, StreamEventSourceListener listener) {
        JSONObject jsonObject1 = buildChat(array);
        logger.info("RobotChatbotRecommendMaterialFlowNode_170Vega -> buildAdditionInformationCard | jsonObject1:{}", jsonObject1.toJSONString());
        JSONObject attachmentResult = new JSONObject();
        attachmentResult.put("code", "addMoreInfoCard");
        attachmentResult.put("nativeId", "00010208");
        attachmentResult.put("data", jsonObject1);
        attachmentResult.put("position", "suffix");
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
            Integer type = Single_Multi_Map.get(key);
            if (type == null) {
                type = 1;
            }
            jsonObjectC1.put("type", type);
            jsonObject1.put("content", jsonObjectC1);
            if (type == 3) {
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
        header.put("title", "请补充病情信息");
        header.put("subTitle", "补充更多信息，以获取更准确的健康建议");
        templateData.put(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode(), 2);
        templateData.put("header", header);
        templateData.put("content", content);
        return templateData;
    }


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
        Single_Multi_Map.put("症状疾病", 1);
    }

}

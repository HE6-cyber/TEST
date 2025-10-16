package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.biz;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatPatientInfoForSelectComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.AbstractChatbotStreamListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class RobotSolutionFollowUpFlowNode_172BizVega extends SingletonScript {

    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;
    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;
    @Autowired
    private VegaService vegaService;

    @Autowired
    private AiChatPatientInfoForSelectComponent aiChatPatientInfoForSelectComponent;
    @Override
    public Object run(Binding binding) {
        logger.info("RobotSolutionFollowUpFlowNode_172BizVega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        String routerPlanerResultType = processContext.getCompResult(RobotConstants.ROUTER_PLANER_RESULT, String.class);
        if (StringUtil.isEmpty(routerPlanerResultType)) {
            JSONObject customBizData = listener.getCustomBizData();
            if (Objects.nonNull(customBizData) && "solutionFollowUp".equals(customBizData.getString("bizCode"))) {
                routerPlanerResultType = "solution";
            }
        }
        if (StringUtil.isEmpty(routerPlanerResultType)) {
            logger.info("RobotSolutionFollowUpFlowNode_172BizVega.run routerPlanerResultType is null");
            return result;
        }
        String entranceSource = processContext.getCompResult(RobotConstants.NODE_ENTER_SOURCE, String.class);
        switch (routerPlanerResultType) {
            case "solution":
                //补充信息
                boolean dealFlag = solutionFollowUp(listener, processContext);
                if (dealFlag) {
                    //不出追问
                    processContext.putCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY, new ArrayList<String>());
                } else {
                    result.put("success", false);
                }
                break;
            case "productSuitable":
                //新商卡
                Map<String, Object> cardParams = new HashMap<>();
                cardParams.put("screenItemInfo", listener.getScreenItemInfo());
                Object cardMap = vegaService.executeScript("BuildUserRealFeedbackCardAttachment", cardParams);
                if (Objects.isNull(cardMap)) {
                    logger.info("RobotSolutionFollowUpFlowNode_172BizVega.run productSuitable UserRealFeedbackCard is null");
                    return result;
                }
                JSONObject attachment = (JSONObject) cardMap;
                JSONObject resultAddChat = new JSONObject();
                String nativeId = attachment.getString("nativeId");
                JSONObject trackData = new JSONObject();
                if(Objects.equals(nativeId, "00010292")){
                    trackData.put("function_name", "买家真实反馈");
                }
                if(Objects.equals(nativeId, "00010293")){
                    trackData.put("function_name", "不满意包退换");
                }
                resultAddChat.put("trackData", trackData);
                resultAddChat.put("code", nativeId);
                resultAddChat.put("position", "suffix");
                resultAddChat.put("data", attachment);
                resultAddChat.put("lastEnd", false);
                listener.onTokenAfterAttachmentEvent(Collections.singletonList(resultAddChat));
                processContext.putCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY, Arrays.asList("biz_userRealFeedbackCard", "guess_trace_ask"));
                //调用抽词，输出搭配购卡片
                break;
            case "productUnsuitable":
                //调用抽词，输出商卡
                break;
            default:
                break;
        }
        return result;
    }

    private boolean solutionFollowUp(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        JSONObject llmResultMap = null;
        JSONObject customBizData = listener.getCustomBizData();
        Integer round = 0;
        if (Objects.nonNull(customBizData) && customBizData.containsKey("round")) {
            round = customBizData.getInteger("round");
        }
        if (round > 0) {
            llmResultMap = streamMultiTurnAgent(listener, processContext);
            listener.putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName.hideMessageTool,true);
        }else{
            llmResultMap = completeMultiTurnAgent(listener, processContext);
        }
        if (Objects.isNull(llmResultMap) || llmResultMap.isEmpty()) {
            logger.info("RobotSolutionFollowUpFlowNode_172BizVega solutionFollowUp llmResultMap is null");
            return false;
        }
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "solutionFollowUp");
        bizData.put("round", round + 1);
        bizData.put("inputType", "label");
        if(Objects.nonNull(customBizData) && customBizData.containsKey("patientId")){
            bizData.put("patientId", customBizData.getLong("pid"));
        }else {
            Map patientSelectResult = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
            if (MapUtils.isNotEmpty(patientSelectResult)) {
                bizData.put("patientId", patientSelectResult.get("pid"));
            }
        }
        if (llmResultMap.containsKey("questionOption")) {
            if (round > 0) {
                listener.onLLmEvaluateTextEvent(llmResultMap.getOrDefault("content", "").toString(), false);
                listener.putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName.hideMessageTool,true);
            }
            String llm_result = JsonUtil.toJSONString(llmResultMap.get("questionOption"));
            Map<String, Object> faasParam = Maps.newHashMap();
            faasParam.put("llm_result", llm_result);
            faasParam.put("customBiz", bizData);
            faasParam.put("listener", listener);
            if (round == 0) {
                faasParam.put("mainText", llmResultMap.get("content"));
            }
            Object map = vegaService.executeScript("BuildDiagnosisInformationCollectionCardAttachment", faasParam);
            if (Objects.isNull(map)) {
                return false;
            }
            JSONObject attachment = (JSONObject) map;
            if(round == 0) {
                attachment.put("position", "suffix");
            }
            attachment.put("lastEnd", false);
            JSONObject trackData = new JSONObject();
            trackData.put("function_name", "Nutritionist_Consultation");
            trackData.put("roundId",String.valueOf(round + 1));
            attachment.put("trackData", trackData);

            if(attachment.containsKey("data")){
                JSONObject data = attachment.getJSONObject("data");
                if(data.containsKey("skipTips")) {
                    Map<String, Object> skipTips = data.getObject("skipTips", Map.class);
                    skipTips.put("trackExpoId", "HealthInquiryChatbot_IM_ClaimNutritionPlan_Expo");
                    skipTips.put("trackClickId", "HealthInquiryChatbot_IM_ClaimNutritionPlan_Click");
                }
            }
            logger.info("RobotSolutionFollowUpFlowNode_172BizVega solutionFollowUp map={}", JsonUtil.toJSONString(map));
            if (round <= 3) {
                attachment.put("customBiz", bizData);
                Map<String, Object> customBizMap = new HashMap<>();
                Map<String, Object> bizCode = new HashMap<>(bizData);
                bizCode.remove("inputType");
                customBizMap.put("customBiz", bizCode);
                listener.onCustomBizDataEvent(customBizMap);
            }
            listener.onAttachmentEvent(Collections.singletonList(attachment));
            return true;
        }
        return false;
    }

    //
    private JSONObject completeMultiTurnAgent(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        Map<String, Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        if (!listener.getParam().getQuery().getType().equals("text")) {
            return null;
        }
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildStreamChatModelWithEnvironment(listener.getParam().getQuery().getContent(), environmentInfo);
        chatModelParam.setRouterCode("chatbot.nutritionist.multi_turn");
        chatModelParam.setBizCode("nutrition_multi_turn");
        chatModelParam.setTimeout(20000);
        GetChatMessageParamDTO param = new GetChatMessageParamDTO();
        param.setMessageNums(10);
        param.setMemoryId((String) environmentInfo.get("sessionMemoryId"));
        param.setWithExtraMessage(false);
        param.setPin(listener.getScreenItemInfo().getPin());
        List<ChatMessageDTO> chatMessage = aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(param);
        ChatMessageDTO userChatMessage = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
        Map<String, Object> userInputs = new HashMap<>();
        if (Objects.nonNull(userChatMessage)) {
            chatMessage.add(userChatMessage);
            userInputs.put("dialogue", chatMessage);
        }
        // 档案选择结果
        Map patientSelectResult = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
        if(MapUtils.isNotEmpty(patientSelectResult)){
            userInputs.put("Health_Record",patientSelectResult);
        }
        userInputs.put("nutrition_instructions", processContext.getShanHeLLmVariable("nutrition_instructions"));
        chatModelParam.setUserInputs(userInputs);
        Map<String, Object> llmResultMap = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        if ((boolean) llmResultMap.getOrDefault("success", false)) {
            String llmContent = llmResultMap.getOrDefault("llmContent", "").toString();
            if (StringUtil.isEmpty(llmContent)) {
                return null;
            }
            logger.info("RobotSolutionFollowUpFlowNode_172BizVega completeMultiTurnAgent llmContent={}", llmContent);
            String jsonFlag = "`,```,```json,{";
            // 构建正则表达式，转义特殊字符
            String pattern = Arrays.stream(jsonFlag.split(","))
                    .map(Pattern::quote)
                    .collect(Collectors.joining("|"));

            Matcher matcher = Pattern.compile(pattern).matcher(llmContent);
            if (matcher.find()) {
                int jsonCharIndex = matcher.start();
                String jsonContent = llmContent.substring(jsonCharIndex);
                JSONObject contentJsonObj = ChatbotLlmJsonRepairUtils.repairAndParse(jsonContent,JSONObject.class);
                if(Objects.isNull(contentJsonObj)){
                    logger.info("RobotSolutionFollowUpFlowNode_172BizVega completeMultiTurnAgent parseJson error, jsonContent:{}", jsonContent);
                    return null;
                }
                contentJsonObj.put("content",llmContent.substring(0, jsonCharIndex));
                logger.info("RobotSolutionFollowUpFlowNode_172BizVega completeMultiTurnAgent contentJsonObj={}", contentJsonObj.toJSONString());
                return contentJsonObj;
            }
        }
        return null;
    }

    private JSONObject streamMultiTurnAgent(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext){
        Map<String, Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
        chatModelParam.setRouterCode("chatbot.nutritionist.multi_turn");
        chatModelParam.setBizCode("nutrition_multi_turn");
        GetChatMessageParamDTO param = new GetChatMessageParamDTO();
        param.setMessageNums(10);

        // 山河模型的变量信息
        Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
        if (MapUtils.isEmpty(shanHeVariable)){
            shanHeVariable =new HashMap<>();
        }
        param.setMemoryId((String) environmentInfo.get("sessionMemoryId"));
        param.setWithExtraMessage(false);
        param.setPin(listener.getScreenItemInfo().getPin());
        List<ChatMessageDTO> chatMessage = aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(param);
        ChatMessageDTO userChatMessage = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
        Map<String, Object> userInputs = new HashMap<>();
        if (Objects.nonNull(userChatMessage)) {
            chatMessage.add(userChatMessage);
            userInputs.put("dialogue", chatMessage);
        }
        // 档案选择结果
        JSONObject customBizData = listener.getCustomBizData();
        if(Objects.nonNull(customBizData) && customBizData.containsKey("patientId")) {
            Long patientId = customBizData.getLong("patientId");
            Map<String, Object> patientSelectResult = aiChatPatientInfoForSelectComponent.buildSelectPatientInfo(listener.getScreenItemInfo().getPin(), patientId);
            if (MapUtils.isNotEmpty(patientSelectResult)) {
                userInputs.put("Health_Record", patientSelectResult);
            }
        }
        userInputs.put("nutrition_instructions", shanHeVariable.get("nutrition_instructions"));
        chatModelParam.setUserInputs(userInputs);
        chatModelParam.setUserInputs(shanHeVariable);
        chatModelParam.setJsonFlag("`,```,```json,{");
        chatModelParam.setJsonPosition("end");
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
        Boolean success = (Boolean) llmResult.getOrDefault("success", false);
        if (success) {
            String textResponse = (String) llmResult.get("textResponse");
            processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, textResponse);
            String jsonResponse = (String)llmResult.get("jsonResponse");
            return ChatbotLlmJsonRepairUtils.repairAndParse(jsonResponse,JSONObject.class);
        }
        return null;
    }
}

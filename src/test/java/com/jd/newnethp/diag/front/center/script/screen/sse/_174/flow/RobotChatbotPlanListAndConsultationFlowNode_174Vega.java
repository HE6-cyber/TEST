package com.jd.newnethp.diag.front.center.script.screen.sse._174.flow;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotLlmJsonRepairUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotPlanListAndConsultationFlowNode_174Vega
 * @Author gaoyanguo3
 * @Description 大为方案清单和 导诊抽词组件，并行调用
 * @Date 17:43 2025/9/16
 **/
public class RobotChatbotPlanListAndConsultationFlowNode_174Vega  extends SingletonScript {

    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;
    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;
    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotPlanListAndConsultationFlowNode_174Vega run binding:{}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            String streamText = processContext.getCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, String.class);
            if (StringUtil.isBlank(streamText)){
                logger.info("RobotChatbotPlanListAndConsultationFlowNode_174Vega run 模型返回文本为空");
                return resultMap;
            }
            List<ChatMessageDTO> aiChatSessionMessage = getAiChatSessionMessage(processContext, listener);
            if (CollectionUtil.isEmpty(aiChatSessionMessage)){
                aiChatSessionMessage = new ArrayList<>();
            }
            ChatMessageDTO chatMessageDTO =new ChatMessageDTO();
            chatMessageDTO.setRole("assistant");
            chatMessageDTO.setContent(streamText);
            aiChatSessionMessage.add(chatMessageDTO);

            Map<String,Object> shanHeVariableMap =new HashMap<>();
            // 并行请求，每个请求3秒超时，并转换为JSONObject
            List<ChatMessageDTO> finalAiChatSessionMessage = aiChatSessionMessage;

            CompletableFuture<JSONObject> productFuture = CompletableFuture.supplyAsync(() ->
                    fetProductContent(listener,processContext,shanHeVariableMap, finalAiChatSessionMessage),aiStreamChatBusinessTTLThreadPoolTaskExecutor
            ).thenApply(content -> handlerProductJson(content,listener,processContext)).exceptionally(ex -> {
                logger.error("RobotChatbotPlanListAndConsultationFlowNode_174Vega.productFuture 超时或异常", ex);
                return null;
            });

            CompletableFuture<String> doctorFuture = CompletableFuture.supplyAsync(() ->
                    fetDoctorContent(listener,processContext,shanHeVariableMap,finalAiChatSessionMessage),aiStreamChatBusinessTTLThreadPoolTaskExecutor
            ).thenApply(content -> handlerDoctorJson(content,listener,processContext)).exceptionally(ex -> {
                logger.error("RobotChatbotPlanListAndConsultationFlowNode_174Vega.doctorFuture 超时或异常", ex);
                return null;
            });
            CompletableFuture.allOf(productFuture,doctorFuture).join();
            JSONObject productJson = productFuture.get();
            String doctorJson =  doctorFuture.get();
            if (Objects.nonNull(productJson)){
                processContext.putChatKeyWords("planListJson",productJson);
            }
            // 兼容历史线上逻辑，不转json了
            if (StringUtil.isBlank(doctorJson)){
                processContext.putChatKeyWords("doctorConsultationJson",doctorJson);
            }
        }catch (Throwable ex){
            logger.error("RobotChatbotPlanListAndConsultationFlowNode_174Vega run ex",ex);
            resultMap.put("success",false);
        }
        return resultMap;
    }

    /**
     * 调用商卡
     * @param listener
     * @param processContext
     * @return
     */
    private  String   fetProductContent(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext,Map<String,Object> shanHeVariableMap,List<ChatMessageDTO> aiChatSessionMessage){
        Map<String,Object> environmentInfo = processContext.getCompResult(RobotConstants.ENVIRONMENT_CONTEXT_KEY,Map.class);
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
        chatModelParam.setHistoryMessages(aiChatSessionMessage);
        chatModelParam.setRouterCode("");
        chatModelParam.setBizCode("");
        chatModelParam.setTimeout(4000);
        chatModelParam.setUserInputs(shanHeVariableMap);
        Map<String, Object> resultMap = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        if (MapUtil.isEmpty(resultMap)){
            return null;
        }
        boolean success = (boolean) resultMap.getOrDefault("success",false);
        String llmContent = null;
        if (success){
            llmContent = (String) resultMap.get("llmContent");
        }
        return  llmContent;
    }
    /**
     * 调用医生卡模型
     * @param listener
     * @param processContext
     * @return
     */
    private  String   fetDoctorContent(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext,Map<String,Object> shanHeVariableMap,List<ChatMessageDTO> aiChatSessionMessage){
        Map<String,Object> environmentInfo = processContext.getCompResult(RobotConstants.ENVIRONMENT_CONTEXT_KEY,Map.class);
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
        chatModelParam.setHistoryMessages(aiChatSessionMessage);
        chatModelParam.setRouterCode("");
        chatModelParam.setBizCode("");
        chatModelParam.setTimeout(4000);
        chatModelParam.setUserInputs(shanHeVariableMap);
        Map<String, Object> resultMap = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        if (MapUtil.isEmpty(resultMap)){
            return null;
        }
        boolean success = (boolean) resultMap.getOrDefault("success",false);
        String llmContent = null;
        if (success){
            llmContent = (String) resultMap.get("llmContent");
        }
        return  llmContent;
    }

    private JSONObject handlerProductJson(String jsonResponse,StreamEventSourceListener listener,ChatbotFlowProcessContext processContext){
        if (StringUtil.isBlank(jsonResponse)){
            return null;
        }
        String json = ChatbotLlmJsonRepairUtils.repairJson(jsonResponse);
        JSONObject diseaseGoodsMap =new JSONObject();
        try {
            JSONArray jsonArray = JsonUtil.parseObject(json,JSONArray.class);
            if (CollectionUtil.isNotEmpty(jsonArray)){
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
            logger.error("RobotChatbotPlanListAndConsultationFlowNode_174Vega.handlerProductJson ex",ex);
        }
        if (diseaseGoodsMap.isEmpty()){
            return null;
        }
        return diseaseGoodsMap;
    }

    private String handlerDoctorJson(String jsonResponse,StreamEventSourceListener listener,ChatbotFlowProcessContext processContext){
        if (StringUtil.isBlank(jsonResponse)){
            return null;
        }
        String json = ChatbotLlmJsonRepairUtils.repairJson(jsonResponse);
        if (StringUtil.isBlank(json)){
            return null;
        }
        return json;
    }

    /**
     * 提取上下文
     * @param processContext
     * @param listener
     * @return
     */
    private List<ChatMessageDTO> getAiChatSessionMessage(ChatbotFlowProcessContext processContext, StreamEventSourceListener listener) {
        // 提取会话上下文
        Map<String,Object>  environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        if (Objects.isNull(environmentInfo)){
            environmentInfo =new HashMap<>();
        }
        GetChatMessageParamDTO paramDTO = new GetChatMessageParamDTO();
        paramDTO.setMemoryId((String) environmentInfo.getOrDefault("sessionMemoryId",null));
        // 指的是消息的条数
        paramDTO.setMessageNums((Integer) environmentInfo.getOrDefault("sessionMemoryRounds",20));
        paramDTO.setWithExtraMessage((boolean) environmentInfo.getOrDefault("withExtraMessage",false));
        paramDTO.setPin(listener.getScreenItemInfo().getPin());

        // 提取会话上下文
        return aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(paramDTO);
    }


}

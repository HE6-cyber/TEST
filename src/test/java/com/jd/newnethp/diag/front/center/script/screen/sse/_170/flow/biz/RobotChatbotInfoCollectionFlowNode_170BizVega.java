package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow.biz;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotLlmJsonRepairUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotInfoCollectionFlowNode_170BizVega
 * @Author gaoyanguo3
 * @Description 药师信息采集流程节点-信息采集agent节点 包含多信息的和单信息的
 * @Date 21:07 2025/8/13
 **/
public class RobotChatbotInfoCollectionFlowNode_170BizVega extends SingletonScript {


    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;
    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotInfoCollectionFlowNode_170BizVega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> resultMap =new HashMap<>();
        resultMap.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
            // 选择的档案信息π
            Map<String, Object> patientInfoMap = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
            // 山河模型的变量信息
            if (MapUtil.isEmpty(shanHeVariable)){
                shanHeVariable = new HashMap<>();
            }
            Map<String, Object> shanHeVariableMap = new HashMap<>(shanHeVariable);
            if (!shanHeVariableMap.containsKey("Health_Record")){
                shanHeVariableMap.put("Health_Record",patientInfoMap);
            }
            buildShanHeVariable(shanHeVariableMap,listener);
            JSONObject bizCodeObj = listener.getVariable("customBiz", JSONObject.class);
            String infoCollectId  = null;
            Integer currentRounds = 0;
            if (Objects.nonNull(bizCodeObj)){
                String remainingRound = bizCodeObj.getString("remainingRound");
                shanHeVariableMap.put("remaining_round",remainingRound);
                infoCollectId = bizCodeObj.getString("infoCollectId");
                currentRounds = bizCodeObj.getInteger("currentRounds");
            }
            logger.info("RobotChatbotInfoCollectionFlowNode_170BizVega.run infoCollectId={},currentRounds={}",infoCollectId,currentRounds);
            if (StringUtil.isNotBlank(infoCollectId)){
                listener.putVariable("infoCollectId",infoCollectId);
                listener.putVariable("currentRounds",currentRounds);

                Map<String, Object> fassMap = new HashMap<>();
                fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
                fassMap.put(RobotConstants.CHAT_BOT_FLOW_CONTEXT, processContext);
                aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(() -> {
                    vegaService.executeScript("RobotChatbotChiefComplaintSummaryComponent_Vega", fassMap);
                });
            }

            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(),environmentInfo);
            chatModelParam.setBizCode("collecting_information");
            chatModelParam.setUserInputs(shanHeVariableMap);
            chatModelParam.setJsonPosition("end");
            chatModelParam.setJsonFlag("&&,```,```json,{");
            Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
            if (StringUtil.isNotBlank((String)llmResult.get("textResponse"))){
                processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT,llmResult.get("textResponse"));
            }
            boolean success = (boolean) llmResult.getOrDefault("success",true);
            resultMap.put("success",success);
            if (!success){
                resultMap.put("isFinish",true);
                return resultMap;
            }
            // 解析json
            try {
                String jsonResponse = (String) llmResult.get("jsonResponse");
                if (StringUtil.isNotBlank(jsonResponse)){
                    String  repairJson = ChatbotLlmJsonRepairUtils.repairJson(jsonResponse);
                    JSONObject jsonObject =JsonUtil.parseObject(repairJson);
                    // 解析json,设置到chatKeywordsMap
                    parseInfoCollectionJson(jsonObject,processContext);
                }
            }catch (Throwable ex){
                logger.error("RobotChatbotInfoCollectionFlowNode_170BizVega.llmStreamingRequest.json ex",ex);
            }
        }catch (Throwable ex){
            logger.info("RobotChatbotInfoCollectionFlowNode_170BizVega.run ex",ex);
            resultMap.put("success",false);
        }
        return resultMap;
    }




    private   void   parseInfoCollectionJson(JSONObject jsonObject, ChatbotFlowProcessContext processContext){
        String  SupplementaryInformation = jsonObject.getString("SupplementaryInformation");
        if (StringUtil.isNotBlank(SupplementaryInformation)){
            processContext.putChatKeyWords("SupplementaryInformation",SupplementaryInformation);
        }
        JSONArray jsonArray = jsonObject.getJSONArray("Options");
        if (jsonArray!=null && !jsonArray.isEmpty()){
            processContext.putChatKeyWords("rational_use_info_options",jsonArray);
        }
        JSONArray  remainingRound = jsonObject.getJSONArray("remaining_round");
        if (remainingRound!=null && !remainingRound.isEmpty()){
            processContext.putChatKeyWords("remaining_round",remainingRound.get(0));
        }
        if (Objects.equals(SupplementaryInformation,"1")){
            List<String>  actionCodeList = new ArrayList<>();
            actionCodeList.add("biz_infoCollectionCode");
            processContext.putCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY,actionCodeList);
        }
    }


    private void buildShanHeVariable(Map<String, Object> shanHeVariable, StreamEventSourceListener listener) {
        String streamChatId = listener.getStreamChatId();

        // 用 LinkedHashMap 保持顺序
        Map<String, String> keyNameMap = new LinkedHashMap<>();
        keyNameMap.put("drug_contents", RobotRedisKeyUtil.getRobotDrugContentSlotKey(streamChatId));
        keyNameMap.put("drug_qa_contents", RobotRedisKeyUtil.getRobotDrugQAContentSlotKey(streamChatId));
        String[] keysArray = keyNameMap.values().toArray(new String[0]);
        List<String> values = jimRedisService.getJimClient().mGet(keysArray);

        int idx = 0;
        for (String variableName : keyNameMap.keySet()) {
            shanHeVariable.put(variableName, values.get(idx));
            idx++;
        }
    }
}

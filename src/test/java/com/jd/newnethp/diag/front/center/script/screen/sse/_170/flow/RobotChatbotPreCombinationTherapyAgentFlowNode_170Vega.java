package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

import cn.hutool.core.map.MapUtil;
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
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName RobotChatbotAgentParallelRouterFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 170 联合用药 副agent 的前置agent
 * 逻辑： 从
 * @Date 23:57 2025/7/15
 **/
public class RobotChatbotPreCombinationTherapyAgentFlowNode_170Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;


    private static final List<String>  CAN_INVOKE_INTENT_PREFIX_LIST = new ArrayList<>();

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;



    static {
        CAN_INVOKE_INTENT_PREFIX_LIST.add("product_info_consult_合理用药");
        CAN_INVOKE_INTENT_PREFIX_LIST.add("health_edu_健康科普咨询");
        CAN_INVOKE_INTENT_PREFIX_LIST.add("symptom_consult");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotPreCombinationTherapyAgentFlowNode_170Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            Map<String,Object> intentMap = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
            String  intentSubcommand;
            String  intent;
            String subcommand;
            String userOriginIntent = listener.getVariable("userOriginIntent", String.class);
            if (Objects.equals(userOriginIntent,"1")){
                intent = listener.getVariable("chatBotIntent",String.class);
                subcommand = listener.getVariable("chatBotSubcommand",String.class);
            } else {
                intent = (String) intentMap.getOrDefault("intent",null);
                subcommand = (String) intentMap.getOrDefault("subcommand",null);
            }
            if (!StringUtil.hasBlank(intent,subcommand)){
                intentSubcommand = intent+"_"+subcommand;
            } else {
                intentSubcommand = null;
            }
            if (StringUtil.isBlank(intentSubcommand)){
                result.put("success",false);
                return result;
            }
            boolean prefixMatch = CAN_INVOKE_INTENT_PREFIX_LIST.stream()
                    .anyMatch(intentSubcommand::startsWith);

            logger.info("RobotChatbotPreCombinationTherapyAgentFlowNode_170Vega.run intentSubcommand={},canInvoke={} ",intentSubcommand,prefixMatch);
            if (!prefixMatch){
                result.put("success",true);
                result.put("skip",true);
                return result;
            }

            Map<String, Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
            if (MapUtil.isEmpty(shanHeVariable)){
                shanHeVariable = new HashMap<>();
            }
            // 选择的档案信息π
            Map<String, Object> patientInfoMap = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
            Map<String, Object> shanHeVariableMap = new HashMap<>(shanHeVariable);
            if (!shanHeVariableMap.containsKey("Health_Record")){
                shanHeVariableMap.put("Health_Record",patientInfoMap);
            }
            buildShanHeVariable(shanHeVariableMap,listener);

            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setBizCode("drug_combination_label");
            chatModelParam.setUserInputs(shanHeVariableMap);
            chatModelParam.setTimeout(10000);

            Map<String, Object> map = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
            boolean success = (boolean) map.getOrDefault("success",false);
            // 信息采集JSON
            if (success) {
                String jsonResponse = (String) map.get("llmContent");
                if (StringUtil.isBlank(jsonResponse)) {
                    return result;
                }
                String json = ChatbotLlmJsonRepairUtils.repairJson(jsonResponse);
                List<JSONObject> jsonObjectList = JsonUtil.parseArray(json, JSONObject.class);
                processContext.putCompResult("drugCombinationLabelResult",jsonObjectList);
            }
        }catch (Throwable e) {
            logger.error("RobotChatbotPreCombinationTherapyAgentFlowNode_170Vega.run  ex",e);
            result.put("success",false);
        }
        return result;
    }


    private void buildShanHeVariable(Map<String, Object> shanHeVariable, StreamEventSourceListener listener) {
        String streamChatId = listener.getStreamChatId();

        // 用 LinkedHashMap 保持顺序
        Map<String, String> keyNameMap = new LinkedHashMap<>();
        keyNameMap.put("drug_contents", RobotRedisKeyUtil.getRobotDrugContentSlotKey(streamChatId));
        keyNameMap.put("drug_qa_contents", RobotRedisKeyUtil.getRobotDrugQAContentSlotKey(streamChatId));
        keyNameMap.put("websearch_contents", RobotRedisKeyUtil.getRobotWebSearchContentSlotKey(streamChatId));
        keyNameMap.put("Drugcombination", RobotRedisKeyUtil.getRobotDrugCombinationContentSlotKey(streamChatId));
        keyNameMap.put("drug_combination_label", RobotRedisKeyUtil.getRobotDrugCombinationLabelContentSlotKey(streamChatId));

        String[] keysArray = keyNameMap.values().toArray(new String[0]);
        List<String> values = jimRedisService.getJimClient().mGet(keysArray);

        int idx = 0;
        for (String variableName : keyNameMap.keySet()) {
            shanHeVariable.put(variableName, values.get(idx));
            idx++;
        }
    }
}

package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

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
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName RobotChatbotAgentParallelRouterFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 170 商卡 副agent
 * @Date 23:57 2025/7/15
 **/
public class RobotChatbotProductCardAgentFlowNode_170Vega extends SingletonScript {


    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private JimRedisService jimRedisService;


    private static final List<String> CAN_INVOKE_INTENT_LIST = new ArrayList<>();

    private static final List<String>  CAN_INVOKE_INTENT_PREFIX_LIST = new ArrayList<>();

    static {
        CAN_INVOKE_INTENT_LIST.add("diagnosis_assistant_导诊");
        CAN_INVOKE_INTENT_LIST.add("service_consult_客服服务");
        CAN_INVOKE_INTENT_LIST.add("health_edu_健康科普咨询");
        CAN_INVOKE_INTENT_LIST.add("small_talk_其他");
        CAN_INVOKE_INTENT_LIST.add("report_parse_报告解读");
    }

    static {
        CAN_INVOKE_INTENT_PREFIX_LIST.add("product_info_consult_合理用药");
        CAN_INVOKE_INTENT_PREFIX_LIST.add("shop_assistant");
        CAN_INVOKE_INTENT_PREFIX_LIST.add("symptom_consult");
    }




    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotProductCardAgentFlowNode_170Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            Map<String, Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            Map<String, Object> patientInfoMap = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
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
            boolean canInvoke = prefixMatch || CAN_INVOKE_INTENT_LIST.contains(intentSubcommand);

            logger.info("RobotChatbotProductCardAgentFlowNode_170Vega.run intentSubcommand={},canInvoke={} ",intentSubcommand,canInvoke);
            if (!canInvoke){
                result.put("success",true);
                result.put("skip",true);
                return result;
            }

            String streamTextResult = processContext.getCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, String.class);
            if (StringUtil.isBlank(streamTextResult)){
                result.put("success",true);
                result.put("skip",true);
                return result;
            }

            String firstRoundsInfoCollectEnd = listener.getVariable("firstRoundsInfoCollectEnd", String.class);
            if (Objects.equals(firstRoundsInfoCollectEnd,"1")){
                logger.info("RobotChatbotProductCardAgentFlowNode_170Vega.run 信息采集首轮次结束,拦截该节点执行");
                result.put("success",true);
                result.put("skip",true);
                return result;
            }

            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setBizCode("general_merchandise_card");
            Map<String,Object> shanHeVariable =new HashMap<>();
            buildShanHeVariable(shanHeVariable,listener);
            shanHeVariable.put("last_answer",streamTextResult);
            if (!shanHeVariable.containsKey("Health_Record")){
                shanHeVariable.put("Health_Record",patientInfoMap);
            }

            chatModelParam.setUserInputs(shanHeVariable);
            chatModelParam.setTimeout(5000);

            Map<String, Object> map = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
            boolean success = (boolean) map.getOrDefault("success",false);
            // 信息采集JSON
            if (success) {
                String jsonResponse = (String) map.get("llmContent");
                if (StringUtil.isBlank(jsonResponse)) {
                    return result;
                }
                String json = ChatbotLlmJsonRepairUtils.repairJson(jsonResponse);
                JSONObject jsonObject = JsonUtil.parseObject(json);
                String productCard = jsonObject.getString("ProductCard");
                if (StringUtil.isNotBlank(productCard)){
                    processContext.putChatKeyWords("ProductCard",productCard);
                }
                JSONArray jsonArray = jsonObject.getJSONArray("Drugs");
                if (jsonArray!=null && !jsonArray.isEmpty()){
                    processContext.putChatKeyWords("Drugs",jsonArray);
                }
                JSONArray searchDrugs = jsonObject.getJSONArray("search_drugs");
                if (searchDrugs!=null && !searchDrugs.isEmpty()){
                    processContext.putChatKeyWords("search_drugs",searchDrugs);
                    Map<String, Object> chatKeyWords = new HashMap<>();
                    chatKeyWords.put("search_drugs",searchDrugs);
                    listener.putVariable("chatKeyWords", chatKeyWords);
                }
            }
        }catch (Throwable e) {
            logger.error("RobotChatbotProductCardAgentFlowNode_170Vega.run  ex",e);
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

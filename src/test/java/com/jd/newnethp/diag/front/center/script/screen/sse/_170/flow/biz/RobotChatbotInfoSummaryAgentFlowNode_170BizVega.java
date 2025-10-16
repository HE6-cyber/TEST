package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow.biz;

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
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotInfoSummaryAgentFlowNode_170BizVega
 * @Author gaoyanguo3
 * @Description 药师信息采集流程节点- 总结节点
 * @Date 21:07 2025/8/13
 **/
public class RobotChatbotInfoSummaryAgentFlowNode_170BizVega extends SingletonScript {


    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    @Autowired
    private VegaService vegaService;


    /**
     * 这个是根据一级意图映射 对应的bizCode，这里只关注一级意图，能进入这个节点的前面已经路由好了
     */
    private static final Map<String,String>  intentBizCodeMap = new HashMap<>();
    static {
        intentBizCodeMap.put("symptom_consult", "consultation_summary");
        intentBizCodeMap.put("health_edu", "health_education_summary");
        intentBizCodeMap.put("product_info_consult","rational_drug_use_summary");
    }

    private static final List<String>  CAN_INVOKE_HEALTH_TIPS_PREFIX_LIST = new ArrayList<>();

    static {
        CAN_INVOKE_HEALTH_TIPS_PREFIX_LIST.add("product_info_consult_合理用药");
        CAN_INVOKE_HEALTH_TIPS_PREFIX_LIST.add("symptom_consult");
        CAN_INVOKE_HEALTH_TIPS_PREFIX_LIST.add("health_edu_健康科普咨询");
    }

    private static final List<String>  CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST = new ArrayList<>();
    static {
        CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.add("product_info_consult_合理用药");
        CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.add("symptom_consult");
        CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.add("health_edu_健康科普咨询");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotInfoSummaryAgentFlowNode_170BizVega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            // 环境信息上下文
            Map<String, Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            // 意图map
            Map<String,Object> intentMap = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
            String  intent  = (String) intentMap.get("originIntent");
            String  intentSubCommand  = (String) intentMap.get("originIntentSubcommand");
            if (StringUtil.isBlank(intent)){
                intent = (String) intentMap.get("intent");
            }
            if (StringUtil.isBlank(intentSubCommand)){
                intentSubCommand = (String) intentMap.get("originIntentSubcommand");
            }

            String bizCode = intentBizCodeMap.get(intent);
            if (StringUtil.isBlank(bizCode)){
                logger.info("RobotChatbotInfoSummaryAgentFlowNode_170BizVega.run 没有获取到bizCode intent={}",intent);
                result.put("success",false);
                return result;
            }
            listener.putVariable("userOriginIntent","1");

            // 选择的档案信息π
            Map<String, Object> patientInfoMap = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
            // 山河模型的变量信息
            Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
            if (MapUtil.isEmpty(shanHeVariable)){
                shanHeVariable = new HashMap<>();
            }
            Map<String, Object> shanHeVariableMap = new HashMap<>(shanHeVariable);
            if (!shanHeVariableMap.containsKey("Health_Record")){
                shanHeVariableMap.put("Health_Record",patientInfoMap);
            }
            buildShanHeVariable(shanHeVariableMap,listener);
            // 异步小帖士
            boolean canInvokeHealthTips = CAN_INVOKE_HEALTH_TIPS_PREFIX_LIST.stream()
                    .anyMatch(intentSubCommand::startsWith);
            if (canInvokeHealthTips){
                logger.info("RobotChatbotInfoSummaryAgentFlowNode_170BizVega.run 开始异步用药小帖士");
                handlerHealthyTips(listener,processContext,environmentInfo,shanHeVariableMap);
                preDrugCombinationExecute(listener,processContext);
            }

            // 健康档案条的露出
            boolean canShowHealthRecordCard = CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.stream()
                    .anyMatch(intentSubCommand::startsWith);
            if (canShowHealthRecordCard && MapUtils.isNotEmpty(patientInfoMap)){
                List<String> actionCodeList =new ArrayList<>();
                actionCodeList.add("biz_healthyRecordLoadingCard");
                actionCodeList.add("biz_healthyRecordCard");
                Map<String,Object>  fassMap = new HashMap<>();
                fassMap.put("selectPatientInfoMap",patientInfoMap);
                fassMap.put("actionCodeList",actionCodeList);
                fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER,listener);
                Object object =vegaService.executeScript("BuildPatientHealthyRecordCardAttachment",fassMap);
                logger.info("RobotChatbotInfoSummaryAgentFlowNode_170BizVega.run 健康档案卡输出结果 result={}",JsonUtil.toJSONString(object));
            }

            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setBizCode(bizCode);
            chatModelParam.setUserInputs(shanHeVariableMap);

            Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
            Boolean success = (Boolean) llmResult.getOrDefault("success", false);
            if (!success){
                logger.error("RobotChatbotInfoSummaryAgentFlowNode_170BizVega.run 病情总结异常 ");
                result.put("isFinish",true);
                return result;
            }
            String textResponse = (String) llmResult.get("textResponse");
            processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, textResponse);

        }catch (Throwable ex){
            logger.info("RobotChatbotInfoSummaryAgentFlowNode_170BizVega.run ex",ex);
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


    private  void  handlerHealthyTips(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext,Map<String, Object> environmentInfo,Map<String,Object> shanHeVariable){
        aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(() -> {
            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setBizCode("health_tips");
            chatModelParam.setUserInputs(shanHeVariable);
            chatModelParam.setTimeout(30000);

            Map<String, Object> map = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
            boolean success = (boolean) map.getOrDefault("success",false);
            // 用药小帖士
            if (success) {
                String jsonResponse = (String) map.get("llmContent");
                if (StringUtil.isBlank(jsonResponse)) {
                    return ;
                }
                String json = ChatbotLlmJsonRepairUtils.repairJson(jsonResponse);
                JSONObject jsonObject = JsonUtil.parseObject(json);
                String health_tips = jsonObject.getString("health_tips");
                if (StringUtil.isNotBlank(health_tips)){
                    processContext.putChatKeyWords("health_tips",health_tips);
                }
            }
        });
    }


    private void preDrugCombinationExecute(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        logger.info("RobotChatbotInfoSummaryAgentFlowNode_170BizVega.preDrugCombinationExecute 开始执行");
        // 异步调用脚本,生成前置猜你想问
        Map<String, Object> fassMap = new HashMap<>();
        fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
        fassMap.put(RobotConstants.CHAT_BOT_FLOW_CONTEXT, processContext);
        aiStreamChatBusinessTTLThreadPoolTaskExecutor.execute(() -> {
            vegaService.executeScript("RobotChatbotPreCombinationTherapyAgentFlowNode_170Vega", fassMap);
        });
    }



}

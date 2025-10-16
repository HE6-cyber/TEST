package com.jd.newnethp.diag.front.center.script.screen.sse._174.flow.biz;

import cn.hutool.core.map.MapUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotInfoSummaryAgentFlowNode_170BizVega
 * @Author gaoyanguo3
 * @Description 大为详细问诊总结节点
 * @Date 21:07 2025/8/13
 **/
public class RobotChatbotDetailInquirySummaryAgentFlowNode_170BizVega extends SingletonScript {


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



    private static final List<String>  CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST = new ArrayList<>();
    static {
        CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.add("product_info_consult_合理用药");
        CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.add("symptom_consult");
        CAN_INVOKE_HEALTH_RECORD_PREFIX_LIST.add("health_edu_健康科普咨询");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotDetailInquirySummaryAgentFlowNode_170BizVega.run binding={}", JsonUtil.toJSONString(binding));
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
                logger.info("RobotChatbotDetailInquirySummaryAgentFlowNode_170BizVega.run 没有获取到bizCode intent={}",intent);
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
                logger.info("RobotChatbotDetailInquirySummaryAgentFlowNode_170BizVega.run 健康档案卡输出结果 result={}",JsonUtil.toJSONString(object));
            }

            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setBizCode(bizCode);
            chatModelParam.setUserInputs(shanHeVariableMap);

            Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
            Boolean success = (Boolean) llmResult.getOrDefault("success", false);
            if (!success){
                logger.error("RobotChatbotDetailInquirySummaryAgentFlowNode_170BizVega.run 病情总结异常 ");
                result.put("isFinish",true);
                return result;
            }
            String textResponse = (String) llmResult.get("textResponse");
            processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, textResponse);

        }catch (Throwable ex){
            logger.info("RobotChatbotDetailInquirySummaryAgentFlowNode_170BizVega.run ex",ex);
            result.put("success",false);
        }
        return result;
    }






}

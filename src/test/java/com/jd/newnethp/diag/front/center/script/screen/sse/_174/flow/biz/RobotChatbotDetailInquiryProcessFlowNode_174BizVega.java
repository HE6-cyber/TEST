package com.jd.newnethp.diag.front.center.script.screen.sse._174.flow.biz;

import cn.hutool.core.map.MapUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotDetailInquiryProcessFlowNode_174BizVega
 * @Author gaoyanguo3
 * @Description 大为详细问诊过程节点
 * @Date 21:07 2025/8/13
 **/
public class RobotChatbotDetailInquiryProcessFlowNode_174BizVega extends SingletonScript {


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
        logger.info("RobotChatbotDetailInquiryProcessFlowNode_174BizVega.run binding={}", JsonUtil.toJSONString(binding));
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

        }catch (Throwable ex){
            logger.info("RobotChatbotDetailInquiryProcessFlowNode_174BizVega.run ex",ex);
            resultMap.put("success",false);
        }
        return resultMap;
    }





}

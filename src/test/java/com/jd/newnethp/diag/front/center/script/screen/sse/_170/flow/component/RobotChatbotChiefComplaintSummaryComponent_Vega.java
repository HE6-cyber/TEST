package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow.component;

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
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName RobotChatbotChiefComplaintSummaryComponent_Vega
 * @Author gaoyanguo3
 * @Description 药师信息采集过程中的的主诉总结功能
 * @Date 10:45 2025/9/11
 **/
public class RobotChatbotChiefComplaintSummaryComponent_Vega extends SingletonScript {

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private JimRedisService jimRedisService;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotChiefComplaintSummaryComponent_Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("success",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {

            String query = ChatbotSseQuery2MsgParamObjUtils.getTextQuery(listener.getParam());
            if (StringUtil.isBlank(query)){
                logger.info("RobotChatbotChiefComplaintSummaryComponent_Vega.run 没有提取到文本信息");
                return result;
            }
            String  infoCollectId = listener.getVariable("infoCollectId",String.class);
            if (StringUtil.isBlank(infoCollectId)){
                logger.info("RobotChatbotChiefComplaintSummaryComponent_Vega.run 没有提取到文本信息");
                return result;
            }


            Map<String,Object>  shanHeVariableMap =new HashMap<>();

            Map<String, Object> invokeResult = invokeChiefSummaryLlm(listener, processContext, shanHeVariableMap);

            boolean success = (boolean) invokeResult.getOrDefault("success",false);
            if (success){
                String llmContent = (String) invokeResult.get("llmContent");
                if (StringUtil.isNotBlank(llmContent)){
                    String content = ChatbotLlmJsonRepairUtils.repairJson(llmContent);
                    JSONObject jsonObject = JsonUtil.parseObject(content);
                    String chief = jsonObject.getString("chief_complaint_summary");
                    logger.info("RobotChatbotChiefComplaintSummaryComponent_Vega.run chief={}",chief);
                    if (StringUtil.isNotBlank(chief)){
                        String chiefSummaryKey = RobotRedisKeyUtil.getRobotDrugInfoCollectChiefSummaryKey(infoCollectId);
                        jimRedisService.setEx(chiefSummaryKey,chief,2, TimeUnit.DAYS);
                    }
                }
            }
            result.put("success",false);
        }catch (Throwable ex){
            logger.error("RobotChatbotChiefComplaintSummaryComponent_Vega run ex",ex);
        }
        return result;
    }


    /** 请求山河模型
     * @param listener
     * @param processContext
     * @return
     */
    private Map<String,Object> invokeChiefSummaryLlm(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext,Map<String,Object> shanHeVariableMap){

        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildByEnvironment(environmentInfo);
        chatModelParam.setRouterCode("C_pharmaist_gen_general");
        chatModelParam.setBizCode("chief_complaint_summary");
        chatModelParam.setTimeout(10000);

        // 最后一轮QA
        List<ChatMessageDTO> chatMessage = new ArrayList<>();
        ChatMessageDTO userChatMessage = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
        if (Objects.nonNull(userChatMessage)){
            chatMessage.add(userChatMessage);
        }
        // 上下文
        String streamLLmResult = processContext.getCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, String.class);
        if (StringUtil.isNotBlank(streamLLmResult)) {
            ChatMessageDTO llmResultMessage = new ChatMessageDTO();
            llmResultMessage.setContent(streamLLmResult);
            llmResultMessage.setRole("assistant");
            chatMessage.add(llmResultMessage);
        }
        shanHeVariableMap.put("last_round", chatMessage);
        chatModelParam.setUserInputs(shanHeVariableMap);



        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        return llmResult;
    }




}

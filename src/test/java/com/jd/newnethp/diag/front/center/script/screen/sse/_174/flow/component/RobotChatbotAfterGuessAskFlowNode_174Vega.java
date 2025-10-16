package com.jd.newnethp.diag.front.center.script.screen.sse._174.flow.component;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.CallerInfo;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @ClassName RobotChatbotAfterGuessAskFlowNode_174Vega
 * @Author gaoyanguo3
 * @Description  后置-大为追问： 历史+用户输入+模型的回复
 * @Date 20:10 2025/7/17
 **/
public class RobotChatbotAfterGuessAskFlowNode_174Vega extends SingletonScript {

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotAfterGuessAskFlowNode_174Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        CallerInfo callerInfo = UmpUtil.getInstance().start( "screenTool.after.guess.ask_MONITOR"+ "_" + listener.getScreenItemInfo().getScreenItemId());
        boolean success =false;
        try {
            Map<String, Object> patientInfoMap = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
            Map<String,Object>  variableMap =new HashMap<>();
            if (MapUtil.isNotEmpty(patientInfoMap)) {
                variableMap.put("Health_Record", patientInfoMap);
            }
            List<String> guessTraceAsk = new ArrayList<>();
            Map<String, Object> llmResult = invokeGuessLlm(listener, processContext, variableMap);
            String llmContent = (String) llmResult.get("llmContent");
            if (StringUtil.isNotBlank(llmContent)){
                llmContent = llmContent.replace("```json","").replace("```","");
                JSONObject jsonObject = JSONObject.parseObject(llmContent);
                JSONArray jsonArray = jsonObject.getJSONArray("questions");
                for (int i = 0; i < jsonArray.size(); i++) {
                    guessTraceAsk.add(jsonArray.getString(i));
                }
            }
            logger.info("RobotChatbotAfterGuessAskFlowNode_174Vega.run guessTraceAsk={}", JsonUtil.toJSONString(guessTraceAsk));
            if (CollectionUtil.isNotEmpty(guessTraceAsk)){
                processContext.putCompResult(RobotConstants.GUESS_TRACE_ASK_KEY,guessTraceAsk);
                success = true;
            }
        }catch (Throwable ex){
            logger.info("RobotChatbotAfterGuessAskFlowNode_174Vega.run ex",ex);
            result.put("success",false);
        }finally {
            if (!success){
                UmpUtil.getInstance().error(callerInfo);
            }
            UmpUtil.getInstance().end(callerInfo);
        }
        return result;
    }


    /**
     * 请求山河模型
     * @param listener
     * @param processContext
     * @return
     */
    private Map<String,Object> invokeGuessLlm(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext, Map<String, Object> extraParam) {
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        String streamLLmResult = processContext.getCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, String.class);

        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildByEnvironment(environmentInfo);
        chatModelParam.setRouterCode("C_pharmaist_gen_general");
        chatModelParam.setBizCode("guess_trace_ask");
        chatModelParam.setTimeout(4000);

        // 最后一轮QA
        List<ChatMessageDTO> chatMessage = new ArrayList<>();
        ChatMessageDTO userChatMessage = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
        if (Objects.nonNull(userChatMessage)){
            chatMessage.add(userChatMessage);
        }
        if (StringUtil.isNotBlank(streamLLmResult)) {
            ChatMessageDTO llmResultMessage = new ChatMessageDTO();
            llmResultMessage.setContent(streamLLmResult);
            llmResultMessage.setRole("assistant");
            chatMessage.add(llmResultMessage);
        }

        Map<String,Object> userInputs =new HashMap<>();
        userInputs.put("last_round", chatMessage);
        userInputs.putAll(extraParam);

        chatModelParam.setUserInputs(userInputs);
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        return llmResult;
    }


}

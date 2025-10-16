package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow.component;

import cn.hutool.core.map.MapUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicAtomicInterfaceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotBusinessLogMonitorUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @ClassName RobotChatbotIntentRecognitionFlowNode_Vega
 * @Author gaoyanguo3
 * @Description 意图识别节点
 * @Date 09:55 2025/9/2
 **/
public class RobotChatbotIntentRecognitionFlowNode_Vega extends SingletonScript {


    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;
    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotIntentRecognitionFlowNode_Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        Map<String,Object>  intentRecognitionMap =new HashMap<>();
        String currentNodeId = (String) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_NODE_ID);
        boolean success = false;
        Map<String,Object> intentResultMonitor = new HashMap<>();
        intentResultMonitor.put("useDefaultIntent",false);
        intentResultMonitor.put("nodeDesc","意图识别");
        // 意图识别-带入意图的
        String chatBotIntent = listener.getVariable("chatBotIntent", String.class);
        String chatBotSubcommand = listener.getVariable("chatBotSubcommand", String.class);
        try {
            // 用户输入转为openAi消息对象
            ChatMessageDTO userMessages = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
            // 上下文
            List<ChatMessageDTO> chatMessageDTOS = getAiChatSessionMessage(processContext, listener);


            // 这里的逻辑是虽然前端回传了意图，但是现在目前来看后面可能跳出，为了后续性能，这里每次都进行识别
            Map<String,Object>  environmentContext = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);

            String gatewayUrl = (String) environmentContext.get("gatewayUrl");
            // 将sse的query转为标准的openAi协议的message对象
            List<ChatMessageDTO> messages =new ArrayList<>();
            messages.add(userMessages);

            Map<String,Object> parameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                    messages,chatMessageDTOS);
            logger.info("RobotChatbotIntentRecognitionFlowNode_Vega.intentRecognition.run parameters={}",JsonUtil.toJSONString(parameters));
            intentRecognitionMap = algorithmicAtomicInterfaceComponent.intentRecognition(parameters, 3000, gatewayUrl);
            if (!MapUtil.isEmpty(intentRecognitionMap)){
                 success = true;
            }else {
                 intentRecognitionMap = new HashMap<>();
            }
        }catch (Throwable e) {
            logger.error("RobotChatbotIntentRecognitionFlowNode_Vega.run  ex",e);
            result.put("success",false);
        }finally {
            result.put("success",success);
            if (!success){
                intentRecognitionMap.put("intent", "symptom_consult");
                intentRecognitionMap.put("subcommand", "问诊咨询");
                intentRecognitionMap.put("intentSubcommand", "symptom_consult_问诊咨询");
                intentResultMonitor.put("useDefaultIntent",true);
            }
            intentRecognitionMap.put("originIntent",chatBotIntent);
            intentRecognitionMap.put("originSubcommand",chatBotSubcommand);
            if (StringUtil.isNotBlank(chatBotIntent)){
                intentRecognitionMap.put("originIntentSubcommand",chatBotIntent+"_"+chatBotSubcommand);
            }
            intentResultMonitor.put("intentResult",intentRecognitionMap);
            ChatbotBusinessLogMonitorUtils.businessMonitorWithNode(listener,intentResultMonitor,currentNodeId);
        }
        processContext.putCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, intentRecognitionMap);
        result.put("data",intentRecognitionMap);
        return result;
    }



    /**
     * 提取上下文
     * @param processContext
     * @param listener
     * @return
     */
    private List<ChatMessageDTO> getAiChatSessionMessage(ChatbotFlowProcessContext processContext,StreamEventSourceListener listener) {
        // 提取会话上下文
        Map<String,Object>  environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        if (Objects.isNull(environmentInfo)){
            environmentInfo =new HashMap<>();
        }
        GetChatMessageParamDTO paramDTO = new GetChatMessageParamDTO();
        paramDTO.setMemoryId((String) environmentInfo.getOrDefault("sessionMemoryId",null));
        // 指的是消息的条数
        paramDTO.setMessageNums((Integer) environmentInfo.getOrDefault("intentSessionMemoryRounds",20));
        paramDTO.setWithExtraMessage((boolean) environmentInfo.getOrDefault("withExtraMessage",false));
        String businessScene = (String) environmentInfo.getOrDefault("businessScene",RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);
        paramDTO.setBusinessScene(businessScene);
        paramDTO.setPin(listener.getScreenItemInfo().getPin());

        // 提取会话上下文
        return aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(paramDTO);
    }
}

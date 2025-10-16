package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.component;

import cn.hutool.core.map.MapUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicAtomicInterfaceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName RobotChatbotExtractWordsFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description  营养师后置提词组件
 * @Date 14:31 2025/7/29
 **/
public class RobotChatbotExtractWordsFlowNode_172Vega extends SingletonScript {

    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;

    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotExtractWordsFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            Map<String,Object>  environmentContext = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            String gatewayUrl = (String) environmentContext.get("gatewayUrl");
            // 将sse的query转为标准的openAi协议的message对象
            ChatMessageDTO userMessages = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());

            String llmResult = processContext.getCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, String.class);
            if (StringUtil.isBlank(llmResult)){
                logger.info("RobotChatbotExtractWordsFlowNode_172Vega.run llmResult为空");
                result.put("success",false);
                return result;
            }

            GetChatMessageParamDTO param =new GetChatMessageParamDTO();
            param.setMessageNums((Integer) environmentContext.get("guessSessionMemoryRounds"));
            param.setMemoryId((String) environmentContext.get("sessionMemoryId"));
            param.setWithExtraMessage(false);
            param.setPin(listener.getScreenItemInfo().getPin());


            List<ChatMessageDTO> chatMessage = aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(param);
            chatMessage.add(userMessages);

            List<ChatMessageDTO> messagesList =new ArrayList<>();
            ChatMessageDTO llmResultMessage =new ChatMessageDTO();
            llmResultMessage.setContent(llmResult);
            llmResultMessage.setRole("user");
            messagesList.add(llmResultMessage);



            Map<String,Object> parameters= ChatbotModelParameterBuildUtils.buildExtractDataParameterWithEnvironment(environmentContext,
                    messagesList,chatMessage,null);
            logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega.nutritionExtractWords.run parameters={}",JsonUtil.toJSONString(parameters));
            // 调用算法提取意图
            Map<String, Object> extractWords = algorithmicAtomicInterfaceComponent.getExtractWords(parameters, 2000, gatewayUrl);
            if (MapUtil.isNotEmpty(extractWords)){
                Map<String, Object> notEmptyMap = extractWords.entrySet().stream()
                        .filter(e -> {
                            Object v = e.getValue();
                            if (v == null) return false;
                            if (v instanceof Collection) return !((Collection<?>) v).isEmpty();
                            if (v instanceof Object[]) return ((Object[]) v).length > 0;
                            return true;
                        })
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
                logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega.nutritionExtractWords notEmptyMap={}",JsonUtil.toJSONString(notEmptyMap));
                processContext.putChatKeyWords(notEmptyMap);
            }
        }catch (Throwable ex){
            logger.info("RobotChatbotExtractWordsFlowNode_172Vega.run ex",ex);
            result.put("success",false);
        }
        return result;
    }


}

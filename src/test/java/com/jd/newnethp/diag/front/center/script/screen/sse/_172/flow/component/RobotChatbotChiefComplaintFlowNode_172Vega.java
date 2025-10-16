package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.component;

import com.jd.medicine.base.common.util.JsonUtil;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName RobotChatbotChiefComplaintFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description  营养师主诉提取节点
 * @Date 13:36 2025/7/24
 **/
public class RobotChatbotChiefComplaintFlowNode_172Vega extends SingletonScript {

    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;
    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotChiefComplaintFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            // 环境上下文
            Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);

            // 提取会话上下文
            GetChatMessageParamDTO paramDTO = new GetChatMessageParamDTO();
            paramDTO.setMemoryId((String) environmentInfo.getOrDefault("sessionMemoryId",null));
            // 指的是消息的条数
            paramDTO.setMessageNums((Integer) environmentInfo.getOrDefault("sessionMemoryRounds",20));
            paramDTO.setWithExtraMessage((boolean) environmentInfo.getOrDefault("withExtraMessage",false));
            paramDTO.setPin(listener.getScreenItemInfo().getPin());

            List<ChatMessageDTO> chatMessageDTOS = aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(paramDTO);

            ChatMessageDTO messageDTO = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
            List<ChatMessageDTO> messages =new ArrayList<>();
            messages.add(messageDTO);

            Map<String,Object> parameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentInfo,
                    messages,chatMessageDTOS);

            logger.info("RobotChatbotChiefComplaintFlowNode_172Vega.run parameters={}",JsonUtil.toJSONString(parameters));
            String gatewayUrl = (String) environmentInfo.getOrDefault("gatewayUrl",null);
            // 调用算法提取主诉数据
            Map<String,Object> chiefComplaint = algorithmicAtomicInterfaceComponent.getChiefComplaint(parameters, 4000,gatewayUrl);
            logger.info("RobotChatbotChiefComplaintFlowNode_172Vega.run 主诉数据服务接口返回的数据为={}",JsonUtil.toJSONString(chiefComplaint));
            // 主诉设置到上下文中
            processContext.putCompResult(RobotConstants.CHIEF_COMPLAINT_KEY,chiefComplaint);

        }catch (Throwable ex){
            logger.error("RobotChatbotChiefComplaintFlowNode_172Vega.run ex",ex);
            result.put("success",false);
        }
        return result;
    }
}

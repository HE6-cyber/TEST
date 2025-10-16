package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName RobotChatbotAgentParallelRouterFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 170 agent 路由前置节点，目前没有实际的业务含义，主要用于挂载并行执行的节点
 * @Date 23:57 2025/7/15
 **/
public class RobotChatbotAgentParallelRouterFlowNode_170Vega extends SingletonScript {



    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotAgentParallelRouterFlowNode_170Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            



        }catch (Throwable e) {
            logger.error("RobotChatbotAgentParallelRouterFlowNode_170Vega.run  ex",e);
            result.put("success",false);
        }
        return result;
    }
}

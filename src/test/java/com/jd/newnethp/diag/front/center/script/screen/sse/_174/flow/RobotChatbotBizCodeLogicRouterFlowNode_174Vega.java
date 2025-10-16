package com.jd.newnethp.diag.front.center.script.screen.sse._174.flow;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotChatbotBizCodeLogicRouterFlowNode_174Vega
 * @Author gaoyanguo3
 * @Description  174 业务逻辑路由节点- 主要功能是将：详细问诊和拍照提问
 * @Date 14:55 2025/7/15
 **/
public class RobotChatbotBizCodeLogicRouterFlowNode_174Vega extends SingletonScript {


    private static final Map<String,String>   logic_flow_map = new HashMap<>();
    static {
        // 详细问诊
        logic_flow_map.put(ChatbotBizCodeEnum.DETAILED_QA_INFO_BIZ.getCode(), "detailedInquiry_flow");
        // 拍照提问
        logic_flow_map.put(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode(), "pictureQuestion_flow");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotBizCodeLogicRouterFlowNode_174Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            ChatbotBizCodeEnum bizCodeEnum = listener.getVariable("chatBotBizCodeEnum", ChatbotBizCodeEnum.class);
            String  bizCode = null;
            if (Objects.nonNull(bizCodeEnum)) {
                bizCode = bizCodeEnum.getCode();
            }
            String routerFlowKey = logic_flow_map.get(bizCode);
            result.put("condition_key",routerFlowKey);
        }catch (Throwable e) {
            logger.error("RobotChatbotBizCodeLogicRouterFlowNode_174Vega.run  ex",e);
            result.put("success",false);
            result.put("isFinish",true);
        }
        return result;
    }
}

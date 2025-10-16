package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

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
 * @ClassName RobotChatbotBizCodeLogicRouterFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description  170 业务逻辑路由节点- 主要功能是将：联合用药和信息采集流程
 * @Date 14:55 2025/7/15
 **/
public class RobotChatbotBizCodeLogicRouterFlowNode_170Vega extends SingletonScript {


    private static final Map<String,String>   logic_flow_map = new HashMap<>();
    static {
        logic_flow_map.put(ChatbotBizCodeEnum.COMBINATION_MEDICATION_GUESS_SSE.getCode(), "combinationMedication_flow");
        logic_flow_map.put(ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN_SSE.getCode(), "combinationMedication_flow");
        // 这个在新流程修改下吧，没必要走一遍那个脚本,信息采集流程
        logic_flow_map.put(ChatbotBizCodeEnum.PHARMACIST_INFO_COLLECTION_NEW.getCode(), "infoCollection_new_flow");
        logic_flow_map.put(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode(), "pictureQuestion_flow");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotBizCodeLogicRouterFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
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
            logger.error("RobotChatbotBizCodeLogicRouterFlowNode_172Vega.run  ex",e);
            result.put("success",false);
            result.put("isFinish",true);
        }
        return result;
    }
}

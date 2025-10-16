package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotBizCodeLogicRouterFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description  172 业务逻辑路由节点- 主要功能是将： 划分送礼、帮你挑、点击营养方案、暂时区分不出来的路由
 * @Date 14:55 2025/7/15
 **/
public class RobotChatbotBizCodeLogicRouterFlowNode_172Vega extends SingletonScript {

    @Resource
    private ExecutorService aiStreamChatTTLThreadPoolTaskExecutor;

    @Autowired
    private VegaService vegaService;

    private static final Map<String,String>   logic_flow_map = new HashMap<>();
    static {
        logic_flow_map.put(ChatbotBizCodeEnum.SEND_GIFT_TOOL.getCode(), "sendGift_flow");
        logic_flow_map.put(ChatbotBizCodeEnum.PERSONAL_NUTRITION_PLAN.getCode(), "personalNutritionPlan_flow");
        logic_flow_map.put(ChatbotBizCodeEnum.GIFT_SELECT.getCode(), "giftSelect_flow");
        logic_flow_map.put(ChatbotBizCodeEnum.OPEN_BLIND_BOX.getCode(), "openBlindBox_flow");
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
            // 前置的猜你想问
            preGuessWhatExecute(listener, processContext);

            ChatbotBizCodeEnum bizCodeEnum = listener.getVariable("chatBotBizCodeEnum", ChatbotBizCodeEnum.class);
            String  bizCode = null;
            if (Objects.nonNull(bizCodeEnum)) {
                bizCode = bizCodeEnum.getCode();
            }
            JSONObject customBizData = listener.getCustomBizData();
            if (ObjectUtil.isNotNull(customBizData) && "solutionFollowUp".equals(customBizData.getString("bizCode"))) {
                if (Objects.equals(listener.getParam().getQuery().getType(), "text")) {
                    //“直接领取我的定制营养方案”，进入深度方案提示词
                    if ("直接领取我的定制营养方案".equals(listener.getParam().getQuery().getContent())) {
                        //todo 进入深度方案流程
                        listener.putVariable("originalCustomBiz", customBizData);
                        JSONObject newBizData = new JSONObject();
                        newBizData.put("bizCode","personalNutritionPlan");
                        newBizData.put("node","2");
                        newBizData.put("agentBizCode","nutrition_plan_Depth_Direct");
                        listener.putVariable("customBiz", newBizData);
                        result.put("condition_key", "personalNutritionPlan_flow");
                        return result;
                    }
                }
                if (customBizData.containsKey("round") && customBizData.getInteger("round") >= 3) {
                    //round==3，进入深度方案提示词
                    //todo 进入深度方案流程
                    listener.putVariable("originalCustomBiz", customBizData);
                    JSONObject newBizData = new JSONObject();
                    newBizData.put("bizCode","personalNutritionPlan");
                    newBizData.put("node","2");
                    newBizData.put("agentBizCode","nutrition_plan_Depth_Direct");
                    listener.putVariable("customBiz", newBizData);
                    result.put("condition_key", "personalNutritionPlan_flow");
                    return result;
                }
                if ("label".equals(customBizData.getString("inputType"))) {
                    //定制方案，inputType=label 进入直接进入solution
                    result.put("condition_key", "solutionFollowUpNode");
                    return result;
                } else {
                    result.put("condition_key", "agent_router_flow");
                    return result;
                }
            }
            String routerFlowKey = logic_flow_map.get(bizCode);
            if(StringUtil.isEmpty(routerFlowKey)){
                result.put("condition_key", "agent_router_flow");
            }else {
                result.put("condition_key", routerFlowKey);
            }
        }catch (Throwable e) {
            logger.error("RobotChatbotBizCodeLogicRouterFlowNode_172Vega.run  ex",e);
            result.put("success",false);
            result.put("isFinish",true);
        }
        return result;
    }

    private void preGuessWhatExecute(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        // 异步调用脚本,生成前置猜你想问
        Map<String, Object> fassMap = new HashMap<>();
        fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER, listener);
        fassMap.put(RobotConstants.CHAT_BOT_FLOW_CONTEXT, processContext);
        aiStreamChatTTLThreadPoolTaskExecutor.execute(() -> {
            vegaService.executeScript("RobotChatbotPreGuessAskFlowNode_172Vega", fassMap);
        });
    }

}

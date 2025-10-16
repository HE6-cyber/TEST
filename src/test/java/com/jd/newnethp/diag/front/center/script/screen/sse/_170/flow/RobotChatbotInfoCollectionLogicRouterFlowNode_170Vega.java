package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotChatbotInfoCollectionLogicRouterFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 智能药师信息采集流程条件Router 目前分为三个路由：
 *    1、退出信息采集流程，重新走agent识别  intentAgentNode
 *    2、还有剩余轮次，走信息采集agent     infoCollectionAgentNode
 *    3、剩余轮次到上限，走总结的agent     infoSummaryAgentNode
 *
 * @Date 18:24 2025/8/14
 **/
public class RobotChatbotInfoCollectionLogicRouterFlowNode_170Vega  extends SingletonScript {

    /**
     * 最大的信息收集轮次
     */
    private static final Integer MAX_INFO_COLLECTION_ROUNDS = 5;


    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;




    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotInfoCollectionLogicRouterFlowNode_170Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            String conditionKey;
            JSONObject customBizData = listener.getVariable("customBiz",JSONObject.class);
            // 判断是否点击了卡片 用户自由回复：1  点击了卡片：0，自由回复需要走模型重新判断在不在流程里
            String  userInputType = customBizData.getString("isClickCard");
            if (Objects.equals(userInputType,"1")){
                boolean judgeFlow= judgeInfoCollectionFlow(listener,processContext);
                if (judgeFlow){
                    logger.info("RobotChatbotInfoCollectionLogicRouterFlowNode_170Vega.run 跳出信息采集流程");
                    conditionKey = "intentAgentNode";
                }else {
                    conditionKey = "infoCollectionAgentNode";
                }
            }else {
                //  如果是用户点击卡，则需要判断剩余轮次，如果剩余轮次为0，则走总结的agent，否则走信息采集的agent
                //  当前已经进行的轮次
                Integer currentRounds  = customBizData.getInteger("currentRounds");
                boolean isMaxRounds = Objects.nonNull(currentRounds) && currentRounds >= MAX_INFO_COLLECTION_ROUNDS;
                String remainingRoundStr = customBizData.getString("remainingRound");
                logger.info("RobotChatbotInfoCollectionLogicRouterFlowNode_170Vega.run currentRounds={},remainingRound={}",currentRounds,remainingRoundStr);
                Integer remainingRound  =  null;
                if (StringUtil.isNotBlank(remainingRoundStr)){
                    remainingRound = Integer.valueOf(remainingRoundStr);
                }
                boolean isMinRemainingRound = Objects.nonNull(remainingRound) && remainingRound <= 0;
                if (isMinRemainingRound || isMaxRounds){
                    conditionKey = "infoSummaryAgentNode";
                }else {
                    conditionKey = "infoCollectionAgentNode";
                }
            }
            result.put("condition_key",conditionKey);
        }catch (Throwable ex){
            logger.error("RobotChatbotInfoCollectionLogicRouterFlowNode_170Vega.run ex", ex);
            result.put("isSuccess",false);
            result.put("isFinish",true);
        }
        return result;
    }


    /**
     * {skip=0}/其他任何内容：代表不跳出病情收集流程
     * {skip=1}：只要包含，则代表跳出病情收集流程
     * 最大等待时间2s，如果超过最大等待时间，则不跳出病情收集流程
     * @param listener
     * @param context
     * @return
     */
    private   boolean  judgeInfoCollectionFlow(StreamEventSourceListener listener,ChatbotFlowProcessContext context){
        try {
            Map<String, Object> llmResult = judgeInfoCollectionFlowExit(listener,context);
            String content = (String) llmResult.get("llmContent");
            if (StringUtil.isBlank(content)){
                return false;
            }
            JSONObject  jsonObject = JSONObject.parseObject(content);
            String skip = jsonObject.getString("skip");
            if (Objects.equals(skip,"1")){
                return true;
            }
        }catch (Throwable e) {
            logger.error("RobotChatbotInfoCollectionLogicRouterFlowNode_170Vega.continueInfoCollectionFlow error", e);
        }
        return false;
    }


    /**
     * 用户输入的时候 判断用户的输入是否跳出信息采集流程
     * @param listener
     * @param processContext
     * @return
     */
    private  Map<String,Object>  judgeInfoCollectionFlowExit(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        String query = ChatbotModelParameterBuildUtils.getTextQuery(listener.getParam());
        if (StringUtil.isBlank(query)){
            return new HashMap<>();
        }
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildStreamChatModelWithEnvironment(query,environmentInfo);
        chatModelParam.setBizCode("process_judgment");
        chatModelParam.setTimeout(2000);
        Map<String,Object> userInputs =new HashMap<>();
        chatModelParam.setUserInputs(userInputs);
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        return llmResult;
    }


}

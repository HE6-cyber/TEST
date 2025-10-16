package com.jd.newnethp.diag.front.center.script.screen.sse._174.flow;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @ClassName RobotChatbotDetailInquiryLogicRouterFlowNode_174Vega
 * @Author gaoyanguo3
 * @Description 大为详细问诊流程条件Router 目前分为如下路由：
 *  详细问诊总结：detailInquirySummaryAgentNode
 *  跳出：intentAgentNode
 *  继续收集病情：detailInquiryAgentNode
 * @Date 18:24 2025/8/14
 **/
public class RobotChatbotDetailInquiryLogicRouterFlowNode_174Vega extends SingletonScript {



    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private DuccUtil duccUtil;




    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotDetailInquiryLogicRouterFlowNode_174Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            String conditionKey;
            ChatBotDetailQaInfo customBizData = listener.getVariable("chatBotDetailQaInfo",ChatBotDetailQaInfo.class);
            // 判断是否点击了卡片 用户自由回复：1  点击了卡片：0，自由回复需要走模型重新判断在不在流程里
            String  userInputType = customBizData.getIsClickCard();
            String  pictureAiType = customBizData.getPictureAiType();
            boolean isUserInputType = StringUtil.isBlank(pictureAiType) && Objects.equals(userInputType,"1");
            if (isUserInputType){
                String enterStage= enterStageFlow(listener,processContext);
                logger.info("RobotChatbotDetailInquiryLogicRouterFlowNode_174Vega.run ");
                if (Objects.equals(enterStage,"0")){
                    conditionKey = "detailInquiryAgentNode";
                }else {
                    logger.info("RobotChatbotDetailInquiryLogicRouterFlowNode_174Vega.run 跳出信息采集流程");
                    conditionKey = "detailInquirySummaryAgentNode";
                }
            }else {
                //  如果是用户点击卡，则需要判断剩余轮次，如果剩余轮次为0，则走总结的agent，否则走信息采集的agent
                //  当前已经进行的轮次
                int configMaxRound = getConfigMaxRound(listener);
                Integer currentRounds  = customBizData.getCurrentRounds();
                boolean isMaxRounds = Objects.nonNull(currentRounds) && currentRounds >= configMaxRound;
                Integer remainingRound = customBizData.getRemainingRound();
                logger.info("RobotChatbotDetailInquiryLogicRouterFlowNode_174Vega.run currentRounds={},remainingRound={}",currentRounds,remainingRound);
                boolean isMinRemainingRound = Objects.nonNull(remainingRound) && remainingRound <= 0;
                if (isMinRemainingRound || isMaxRounds){
                    conditionKey = "detailInquirySummaryAgentNode";
                }else {
                    conditionKey = "detailInquiryAgentNode";
                }
            }
            result.put("condition_key",conditionKey);
        }catch (Throwable ex){
            logger.error("RobotChatbotDetailInquiryLogicRouterFlowNode_174Vega.run ex", ex);
            result.put("isSuccess",false);
            result.put("isFinish",true);
        }
        return result;
    }

    private int getConfigMaxRound(StreamEventSourceListener listener) {
        String duccConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemId_" + listener.getScreenItemInfo().getScreenItemId(), "");
        ScreenItemInfo templateItemInfo = JsonUtil.parseObject(duccConfig,ScreenItemInfo.class);
        int configMaxRound = Integer.parseInt(templateItemInfo.getExtInfo().get("maxRound").toString());
        String biz = CreateServiceUtil.getValueFromUrl(listener.getScreenItemInfo().getUrl(), "biz");
        Map<String,Object> maxRoundsConfig = (Map<String, Object>) templateItemInfo.getExtInfo().getOrDefault("detailedQaMaxRoundsConfig",new HashMap<>());
        if (maxRoundsConfig.containsKey(biz)){
            configMaxRound = Integer.parseInt(maxRoundsConfig.get(biz).toString());
        }
        return configMaxRound;
    }


    /**
     * {skip=0}/其他任何内容：代表不跳出病情收集流程
     * {skip=1}：只要包含，则代表跳出病情收集流程
     * 最大等待时间2s，如果超过最大等待时间，则不跳出病情收集流程
     * @param listener
     * @param context
     * @return
     */
    private   String  enterStageFlow(StreamEventSourceListener listener,ChatbotFlowProcessContext context){
        String  enterStage = "0";
        try {
            Map<String, Object> llmResult = judgeInfoCollectionFlowExit(listener,context);
            String content = (String) llmResult.get("llmContent");
            if (StringUtil.isBlank(content)){
                return enterStage;
            }
            JSONObject  jsonObject = JSONObject.parseObject(content);
            String skip = jsonObject.getString("enterStage");
            if (StringUtil.isBlank(skip)){
                return enterStage;
            }
            return skip;
        }catch (Throwable e) {
            logger.error("RobotChatbotDetailInquiryLogicRouterFlowNode_174Vega.continueInfoCollectionFlow error", e);
            return enterStage;
        }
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

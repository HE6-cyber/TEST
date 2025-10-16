package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.biz;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.AbstractChatbotStreamListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotGiftSelectFlowNode_172BizVega
 * @Author gaoyanguo3
 * @Description 怎么挑节点
 * @Date 15:29 2025/7/15
 **/
public class RobotChatbotGiftSelectFlowNode_172BizVega extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;
    @Autowired
    private VegaService vegaService;
    @Resource
    private ExecutorService aiStreamChatTTLThreadPoolTaskExecutor;



    private static final List<String> guessWantQuestionsMap = new ArrayList<>();
    static {
        guessWantQuestionsMap.add("运动后如何快速补充电解质？");
        guessWantQuestionsMap.add("提升免疫力的保健品有哪些？");
        guessWantQuestionsMap.add("哪些保健品利于心血管健康？");
        guessWantQuestionsMap.add("如何补充蛋白质？");
        guessWantQuestionsMap.add("不同类型维生素的作用是？");
    }



    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotGiftSelectFlowNode_172BizVega-->inter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        resultMap.put("success",true);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            // customBiz 自定义业务参数
            JSONObject bizCodeObj = listener.getVariable("customBiz",JSONObject.class);
            logger.info("RobotChatbotGiftSelectFlowNode_172BizVega-->run bizCodeObj={}", JsonUtil.toJSONString(bizCodeObj));
            //获取业务标识
            String node = bizCodeObj.getString("node");
            // 前置的猜你想问
            preGuessWhatExecute(listener,processContext);

            if (Objects.equals(node,"1")){
                String keyword = bizCodeObj.getString("keyword");
                if(StringUtil.isEmpty(keyword)){
                    if(listener.getParam().getQuery().getType().equals("text")) {
                        keyword = listener.getParam().getQuery().getContent();
                    }
                }
                boolean isSelect;
                List<String> robotGiftSelectWord = duccUtil.getListConfig(DuccResource.SCREENTOOL_CONFIG, "robot_gift_select_word", String.class);
                if (CollectionUtil.isNotEmpty(robotGiftSelectWord) && robotGiftSelectWord.contains(keyword)) {
                    isSelect = true;
                } else {
                    isSelect = checkInGiftSelect(keyword,listener,processContext);
                }
                if (isSelect){
                    logger.info("RobotChatbotGiftSelectFlowNode_172BizVega checkInGiftSelect isSelect =true");
                } else {
                    //推欢迎语和卡片
                    listener.onLLmEvaluateTextEvent("您好，我是AI营养师小晶，随时为您提供营养品咨询、营养方案定制~",false);
                    listener.putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName.hideMessageTool,true);
                    JSONObject cardObj = new JSONObject();
                    cardObj.put("data", hotQuestionCardContent(keyword));
                    cardObj.put("position", "list");
                    cardObj.put("code", "00010216");
                    cardObj.put("nativeId", "00010216");
                    logger.info("RobotChatbotGiftSelectFlowNode_172BizVega checkInGiftSelect cardObj:{}", JsonUtil.toJSONString(cardObj));
                    listener.onAttachmentEvent(Collections.singletonList(cardObj));
                    resultMap.put("isFinish", true);
                }
            }
            boolean isFinish = (boolean) resultMap.getOrDefault("isFinish", false);
            if (!isFinish){
                logger.info("RobotChatbotGiftSelectFlowNode_172BizVega#run 请求怎么挑模型");
                // 流式模型
                boolean success = invokeGiftSelectStreamModel(listener,processContext,resultMap,bizCodeObj);
                if (success){
                    resultMap.put("isFinish", false);
                }else {
                    resultMap.put("isFinish", true);
                    resultMap.put("success", false);
                }
            }
        } catch (Exception e) {
            logger.error("RobotChatbotGiftSelectFlowNode_172BizVega#run error", e);
            resultMap.put("success", false);
        }finally {
            if (!resultMap.containsKey("condition_key")){
                resultMap.put("condition_key", "guessTrackAsk_any");
            }
        }
        return resultMap;
    }



    /**
     * 判断是否在礼品选择列表中
     * @param keyword
     * @return
     */
    private boolean checkInGiftSelect(String keyword,StreamEventSourceListener listener, ChatbotFlowProcessContext processContext) {
        try {
            Map<String, Object> llmResult = invokeGiftSelectInLlm(listener, processContext, keyword);
            String content = (String) llmResult.get("llmContent");
            if (StringUtil.isNotEmpty(content) && "1".equals(content)) {
                return true;
            }
        }catch (Throwable e) {
            logger.error("RobotChatbotGiftSelectFlowNode_172BizVega.checkInGiftSelect error", e);
        }
        return false;
    }


    private void  preGuessWhatExecute(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext){
        // 异步调用脚本,生成前置猜你想问
        Map<String,Object>  fassMap =new HashMap<>();
        fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER,listener);
        fassMap.put(RobotConstants.CHAT_BOT_FLOW_CONTEXT,processContext);
        aiStreamChatTTLThreadPoolTaskExecutor.execute(()->{
            vegaService.executeScript("RobotChatbotAfterGuessAskFlowNode_172Vega",fassMap);
        });
    }


    private  Map<String,Object>  invokeGiftSelectInLlm(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext,String keyword) {
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildStreamChatModelWithEnvironment(keyword,environmentInfo);
        chatModelParam.setBizCode("enter_nutrition_pick");
        chatModelParam.setTimeout(3000);
        Map<String,Object> userInputs =new HashMap<>();
        chatModelParam.setUserInputs(userInputs);
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmCompletionsRequest(listener, chatModelParam);
        return llmResult;
    }


    /**
     * 送礼选择 流式模型
     * @param listener
     * @param processContext
     * @return
     */
    private boolean  invokeGiftSelectStreamModel(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext,Map<String,Object> resultMap,JSONObject bizData) {
        boolean result = true;
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(),environmentInfo);
        chatModelParam.setBizCode("nutrition_pick");
        chatModelParam.setJsonPosition("end");
        chatModelParam.setJsonFlag("`,```,```json,{");
        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
        if (StringUtil.isNotBlank((String)llmResult.get("textResponse"))){
            processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT,llmResult.get("textResponse"));
        }
        result = (boolean) llmResult.getOrDefault("success",true);
        // 解析json
        try {
            String jsonResponse = (String) llmResult.get("jsonResponse");
            if (StringUtil.isNotBlank(jsonResponse)){
                Map<String, Object> mapObj = buildJsonChatKeyWords(jsonResponse);
                processContext.putChatKeyWords(mapObj);
                String proceed = (String) mapObj.get("Proceed");
                if (Objects.equals(proceed,"N")){// 删除bizData
                    // 这里直接在调用到IntentAgent节点
                    if (Objects.nonNull(bizData)){
                        bizData.remove("node");
                        bizData.remove("bizCode");
                    }
                    Map<String, Object> map = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
                    if (map.containsKey("sourceRouterCode")){
                        processContext.putEnvironment("routerCode",map.get("sourceRouterCode"));
                    }
                    resultMap.put("condition_key","intentAgentNode");
                    resultMap.put("success",true);
                    resultMap.put("isFinish",false);
                    result =  true;
                }
            }
        }catch (Throwable ex){
            logger.error("RobotChatbotGiftSelectFlowNode_172BizVega.invokeGiftSelectStreamModel ex",ex);
        }
        return  result;
    }

    @NotNull
    private static Map<String, Object> buildJsonChatKeyWords(String jsonResponse) {
        Map<String, Object> mapObj = JsonUtil.parseObject(jsonResponse, new TypeReference<Map<String, Object>>() {});
        if (mapObj.containsKey("keywords")){
            JSONObject keywords = (JSONObject) mapObj.get("keywords");
            if (Objects.nonNull(keywords)){
                if (keywords.containsKey("ProductName")){
                    JSONArray ProductName = keywords.getJSONArray("ProductName");
                    if (CollectionUtil.isNotEmpty(ProductName)){
                        mapObj.put("ProductName",ProductName.get(0));
                    }
                }
                if (keywords.containsKey("TargetUser")){
                    JSONArray TargetUser = keywords.getJSONArray("TargetUser");
                    if (CollectionUtil.isNotEmpty(TargetUser)){
                        mapObj.put("TargetUser",TargetUser.get(0));
                    }
                }
                if (keywords.containsKey("ProductBenefits")){
                    JSONArray ProductBenefits = keywords.getJSONArray("ProductBenefits");
                    if (CollectionUtil.isNotEmpty(ProductBenefits)){
                        mapObj.put("ProductBenefits",ProductBenefits.get(0));
                    }
                }
                if (keywords.containsKey("ProductBrand")){
                    JSONArray ProductBrand = keywords.getJSONArray("ProductBrand");
                    if (CollectionUtil.isNotEmpty(ProductBrand)){
                        mapObj.put("ProductBrand",ProductBrand.get(0));
                    }
                }
                if (keywords.containsKey("Tags")){
                    JSONArray Tags = keywords.getJSONArray("Tags");
                    if (CollectionUtil.isNotEmpty(Tags)){
                        mapObj.put("Tags",Tags.get(0));
                    }
                }
            }
        }
        return mapObj;
    }


    /**
     * 获取热门问题
     * @param keyword
     * @return
     */
    private Map hotQuestionCardContent(String keyword) {
        List<String> queList = new ArrayList<>();
        if (StringUtil.isNotEmpty(keyword)) {
            String cacheKey = ChatbotCacheKeyConstants.CHATBOT_JDSEARCH_FOLLOWUP_QUESTION_PREFIX + keyword.toLowerCase();
            String queStr = jimRedisService.get(cacheKey);
            if (StringUtil.isNotEmpty(queStr)) {
                queList = JsonUtil.parseArray(queStr, String.class);
            }
        }
        if (CollectionUtil.isEmpty(queList)) {
            queList.addAll(guessWantQuestionsMap);
            Collections.shuffle(queList);
        } else {
            if (queList.size() < 5) {
                queList.addAll(guessWantQuestionsMap.subList(0, 5 - queList.size()));
                Collections.shuffle(queList);
            } else {
                Collections.shuffle(queList);
                queList = queList.subList(0, 5);
            }
        }
        logger.info("RobotChatbotGiftSelectFlowNode_172BizVega --> hotQuestionCardContent, keyword:{},queList:{}", keyword, JsonUtil.toJSONString(queList));
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        for (String que : queList) {
            Map map = new HashMap();
            String clickType = "event";
            String rightIcon = "https://img11.360buyimg.com/imagetools/jfs/t1/112043/17/42617/948/6548b2e6Fb83b05e4/ec1f8d9a318d0a2a.png";
            map.put("rightIcon", rightIcon);
            map.put("text", que);
            map.put("clickType", clickType);
            healthList.add(map);
        }
        Map content = new HashMap();
        content.put("healthList", healthList);
        content.put("jdSearchWord", keyword);
        Map header = new HashMap();
        header.put("title", "热门问题");
        header.put("leftIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
        templateData.put("header", header);
        templateData.put("theme", "green");
        templateData.put("content", content);
        return templateData;
    }







}

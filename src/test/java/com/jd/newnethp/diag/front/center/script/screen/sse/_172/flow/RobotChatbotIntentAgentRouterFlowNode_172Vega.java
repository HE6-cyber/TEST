package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicAtomicInterfaceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.*;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * @ClassName RobotChatbotIntentAgentRouterFlowNode_172Vega
 * @Author gaoyanguo3
 * @Description 172 agent 路由节点 包含复杂的并行处理逻辑
 * @Date 23:57 2025/7/15
 **/
public class RobotChatbotIntentAgentRouterFlowNode_172Vega extends SingletonScript {
    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;

    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private GrayscaleService grayscaleService;

    //定制化流程的意图集合
    private static final List<String> CUSTOM_NODE_INTENT_LIST = new ArrayList<>();

    private static final List<String> PLANER_EXCLUDE_INTENT_LIST = new ArrayList<>();
    //选档意图
    private static final List<String> PATIENT_SELECT_INTENT_LIST = new ArrayList<>();
    static {
        CUSTOM_NODE_INTENT_LIST.add("shop_assistant_导购-营养品");

        PATIENT_SELECT_INTENT_LIST.add("symptom_consult_问诊咨询-症状");
        PATIENT_SELECT_INTENT_LIST.add("symptom_consult_问诊咨询-疾病");
        PATIENT_SELECT_INTENT_LIST.add("health_edu_健康科普咨询");
        PATIENT_SELECT_INTENT_LIST.add("product_info_consult_合理用药-用法用量");
        PATIENT_SELECT_INTENT_LIST.add("product_info_consult_合理用药-用法用量-剂量频次");
        PATIENT_SELECT_INTENT_LIST.add("product_info_consult_合理用药-用法用量-疗程");
        PATIENT_SELECT_INTENT_LIST.add("product_info_consult_合理用药-用法用量-给药时机");
        PATIENT_SELECT_INTENT_LIST.add("product_info_consult_合理用药-用法用量-给药方法");
        PATIENT_SELECT_INTENT_LIST.add("product_info_consult_合理用药-用法用量-儿童用药");

        PLANER_EXCLUDE_INTENT_LIST.add("shop_assistant_导购-营养品");
        PLANER_EXCLUDE_INTENT_LIST.add("shop_assistant_导购-药品");
        PLANER_EXCLUDE_INTENT_LIST.add("shop_assistant_导购-商品对比");
        PLANER_EXCLUDE_INTENT_LIST.add("shop_assistant_导购-医疗器械");
        PLANER_EXCLUDE_INTENT_LIST.add("shop_assistant_导购-宠物健康");
        PLANER_EXCLUDE_INTENT_LIST.add("shop_assistant_导购-NULL");
        PLANER_EXCLUDE_INTENT_LIST.add("shop_assistant_导购-其他");
        PLANER_EXCLUDE_INTENT_LIST.add("shop_assistant_导购-商品搭配");
        PLANER_EXCLUDE_INTENT_LIST.add("diagnosis_assistant_导诊");
        PLANER_EXCLUDE_INTENT_LIST.add("service_consult_客服服务");
        PLANER_EXCLUDE_INTENT_LIST.add("manual_service_真人卡片-医生");
        PLANER_EXCLUDE_INTENT_LIST.add("manual_service_真人卡片-药师");
        PLANER_EXCLUDE_INTENT_LIST.add("manual_service_真人卡片-营养师");
        PLANER_EXCLUDE_INTENT_LIST.add("manual_service_真人卡片-人工");
        PLANER_EXCLUDE_INTENT_LIST.add("manual_service_真人卡片-客服");
        PLANER_EXCLUDE_INTENT_LIST.add("small_talk_其他");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> result = new HashMap<>();
        result.put("isFinish", false);
        StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        String currentNodeId = (String) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_NODE_ID);
        Map<String, Object> intentResultMonitor = new HashMap<>();
        intentResultMonitor.put("useDefaultIntent", false);
        intentResultMonitor.put("nodeDesc", "意图识别");
        try {
            // 用户输入转为openAi消息对象
            ChatMessageDTO messageDTO = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
            // 上下文
            List<ChatMessageDTO> chatMessageDTOS = getAiChatSessionMessage(processContext, listener);
            //异步获取意图
            CompletableFuture<Map<String, Object>> intentFuture = intentRecognition(processContext, listener, messageDTO, chatMessageDTOS);

            // 营养方案进入模型判断
            CompletableFuture<String> nutritionPlanLlmSelectFuture = nutritionPlanLlmSelect(listener, processContext);

            // 档案选择
            CompletableFuture<Map<String, Object>> patientSelectFuture = modelSelectPatientInfo(listener, processContext);

            // 提词
            CompletableFuture<Map<String, Object>> nutritionExtractWordsFuture = nutritionExtractWords(processContext, listener, messageDTO, chatMessageDTOS);
            //智能引擎，商详场第一轮非点击猜你想问问题时调用
            JSONObject customBizData = listener.getCustomBizData();
            String bizCode = HttpUtil.getParamFromUrl(listener.getScreenItemInfo().getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            ChatbotUrlBizEnum chatbotUrlBizEnum = ChatbotUrlBizEnum.fromCode(bizCode);
            CompletableFuture<String> routerPlannerFuture = null;
            PageTouchstoneResult pageTouchstoneResult = getPageTouchstoneResult(listener.getScreenItemInfo().getPin(), "JDHNethpPatient_98576");
            boolean isNewBucket = false;
            if(Objects.nonNull(pageTouchstoneResult) && pageTouchstoneResult.getRunning()){
                if (pageTouchstoneResult.getLabel().equals("new")) {
                    isNewBucket = true;
                }
            }
            if (isNewBucket && chatbotUrlBizEnum != null && Objects.isNull(customBizData) && chatbotUrlBizEnum.equals(ChatbotUrlBizEnum.PAGE_NUTRITION_SKUDETAIL)) {
                String turnNumKey = RobotRedisKeyUtil.getRobotRecordTurnNumGlobal(listener.getScreenItemInfo().getScreenRecordId().toString(), listener.getScreenItemInfo().getPin());
                String queryRound = jimRedisService.get(turnNumKey);
                if ("1".equals(queryRound)) {
                    //调用智能引擎
                    logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 智能引擎启动");
                    routerPlannerFuture = nutritionRouterPlanner(listener, processContext);
                }
            }

            int loopCount = 40;
            //方案流程中，用户输入的话，需要调用模型判断是否延续话题，是的话进入方案节点；否则走agent流程
            if (Objects.nonNull(customBizData)) {
                if ("solutionFollowUp".equals(customBizData.getString("bizCode"))) {
                    if (!customBizData.containsKey("inputType")) {
                        CompletableFuture<String> nutritionBizContinueFuture = nutritionBizContinue(listener, processContext);
                        if (Objects.nonNull(nutritionBizContinueFuture)) {
                            while (loopCount > 10) {
                                if (nutritionBizContinueFuture.isDone()) {
                                    JSONObject jsonObject = ChatbotJsonUtils.parseLLMContent(nutritionBizContinueFuture.get());
                                    if (Objects.nonNull(jsonObject)) {
                                        if ("Y".equals(jsonObject.getString("Proceed"))) {
                                            result.put("condition_key", "solutionFollowUpMultiTurnNode");
                                            return result;
                                        }
                                    }
                                }
                                Thread.sleep(100);
                                loopCount--;
                            }
                        }
                    }
                }
            }
            Map<String, Object> intentMap = new HashMap<>();
            boolean intentDone = false;
            boolean nutritionPlanLlmSelectDone = Objects.isNull(nutritionPlanLlmSelectFuture);
            boolean patientSelectDone = false;
            boolean nutritionExtractWordsDone = false;
            boolean routerPlannerDone = Objects.isNull(routerPlannerFuture);
            String intentCode = null;
            String intent = null;
            boolean nutritionPlanFlag = false;
            String routerPlanerType = null;
            while (loopCount > 0) {
                Thread.sleep(100);
                loopCount--;
                if (!intentDone && intentFuture.isDone()) {
                    logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 意图识别完成");
                    intentDone = true;
                    intentMap.putAll(intentFuture.get());
                    if (!intentMap.isEmpty()) {
                        intent = (String) intentMap.getOrDefault("intent", "");
                        String subcommand = (String) intentMap.getOrDefault("subcommand", "");
                        intentCode = intent + "_" + subcommand;
                    }
                }
                // 档案选择
                if (!patientSelectDone && patientSelectFuture.isDone()) {
                    logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 档案选择完成");
                    patientSelectDone = true;
                }
                //定制方案
                if (!nutritionPlanLlmSelectDone && nutritionPlanLlmSelectFuture.isDone()) {
                    logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 营养方案判断完成");
                    String llmSelectStr = nutritionPlanLlmSelectFuture.get();
                    if(Objects.nonNull(llmSelectStr)) {
                        llmSelectStr = llmSelectStr.replaceAll("“","\"");
                        JSONObject jsonObject = ChatbotJsonUtils.parseLLMContent(llmSelectStr);
                        if (Objects.nonNull(jsonObject) && "1".equals(jsonObject.getString("Result"))) {
                            nutritionPlanFlag = true;
                        }
                    }
                    nutritionPlanLlmSelectDone = true;
                }
                //进入导购：导购意图+抽词
                if (!nutritionExtractWordsDone && nutritionExtractWordsFuture.isDone()) {
                    logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 营养师提词完成");
                    nutritionExtractWordsDone = true;
                }
                //智能引擎判断
                if (!routerPlannerDone && routerPlannerFuture.isDone()) {
                    logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 智能引擎完成");
                    String routerPlannerResult = routerPlannerFuture.get();
                    if (StringUtil.isNotEmpty(routerPlannerResult)) {
                        JSONObject jsonObject = ChatbotJsonUtils.parseLLMContent(routerPlannerResult);
                        logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 智能引擎完成，routerPlannerResult:{}", routerPlannerResult);
                        if(Objects.nonNull(jsonObject)) {
                            routerPlanerType = jsonObject.getString("type");
                        }
                    }
                    routerPlannerDone = true;
                }
                //如果意图未完成，持续等待
                if (!intentDone) {
                    continue;
                }
                //定制方案判断
                List<String> nutrPlanIntentCodes = new ArrayList<>();
                nutrPlanIntentCodes.add("symptom_consult_问诊咨询-症状");
                nutrPlanIntentCodes.add("symptom_consult_问诊咨询-疾病");
                nutrPlanIntentCodes.add("health_edu_健康科普咨询");
                if(nutrPlanIntentCodes.contains(intentCode)) {
                    if (!nutritionPlanLlmSelectDone) {
                        continue;
                    }
                }else{
                    nutritionPlanLlmSelectDone = true;
                    nutritionPlanFlag = false;
                }
                //如果命中了选档意图或者定制方案，等待选档
                if (nutritionPlanFlag || PATIENT_SELECT_INTENT_LIST.contains(intentCode)) {
                    if (!patientSelectDone) {
                        continue;
                    } else {
                        processContext.putCompResult(RobotConstants.PATIENT_SELECT_RESULT, patientSelectFuture.get());
                    }
                }
                //命中定制方案流程：问诊咨询-症状+nutritionPlanFlag=true
                if (nutritionPlanFlag) {
                    logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 进入定制方案");
                    //添加定制方案标记
                    processContext.putCompResult(RobotConstants.NODE_ENTER_SOURCE, "agent");
                    result.put("condition_key", "nutritionPlanNode");
                    break;
                }
                //命中导购意图
                if (CUSTOM_NODE_INTENT_LIST.contains(intentCode)) {
                    // 导购流程判断
                    if (Objects.equals(intent, "shop_assistant")) {
                        logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 命中导购意图");
                        result.put("condition_key", "ShoppingGuideNode");
                        if (nutritionExtractWordsDone) {
                            logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 命中导购意图，抽词完成跳出");
                            // 将提词结果放入上下文
                            processContext.putChatKeyWords(nutritionExtractWordsFuture.get());
                            break;
                        } else {
                            //等待抽槽
                            continue;
                        }
                    }
                }
                if (PLANER_EXCLUDE_INTENT_LIST.contains(intentCode)) {
                    result.put("condition_key", "intentTextGenerator");
                    logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 非导购意图、定制方案意图、非选档意图，直接跳出");
                    break;
                } else {
                    //等待智能引擎完成
                    if (!routerPlannerDone) {
                        continue;
                    }
                    if (StringUtil.isNotEmpty(routerPlanerType)) {
                        processContext.putCompResult(RobotConstants.ROUTER_PLANER_RESULT, routerPlanerType);
                        processContext.putCompResult(RobotConstants.NODE_ENTER_SOURCE, "routerPlanner");
                        switch (routerPlanerType) {
                            case "solution":
                                //补充信息，不出追问，不评价，
                                result.put("condition_key", "solutionFollowUpNode");
                                break;
                            case "productSuitable":
                                result.put("condition_key", "solutionFollowUpNode");
                                //新商卡
                                break;
                            case "productUnsuitable":
                                result.put("condition_key", "solutionFollowUpNode");
                                //新商卡
                                break;
                            case "productInfo":
                                break;
                            case "other":
                                break;
                            default:
                                break;
                        }
                    }
                }
            }
            //兜底意图
            if (intentMap.isEmpty() || !intentMap.containsKey("intent") || StringUtil.isEmpty(intentMap.get("intent").toString())) {
                logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 兜底意图");
                intentMap.put("intent", "symptom_consult");
                intentMap.put("subcommand", "问诊咨询");
                intentResultMonitor.put("useDefaultIntent", true);
            }
            // 将意图结果设置到上下文中
            processContext.putCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, intentMap);
            intentResultMonitor.put("intentResult", intentMap);

        } catch (Throwable e) {
            logger.error("RobotChatbotIntentAgentRouterFlowNode_172Vega.run  ex", e);
            result.put("success", false);
        } finally {
            logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega.run finished");
            ChatbotBusinessLogMonitorUtils.businessMonitorWithNode(listener, intentResultMonitor, currentNodeId);
        }
        //兜底流程
        if (!result.containsKey("condition_key")) {
            logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega 兜底进入文本生成");
            result.put("condition_key", "intentTextGenerator");
        }
        return result;
    }

    /**
     * 意图识别
     * @param processContext
     * @param listener
     * @return
     */
    private  CompletableFuture<Map<String,Object>> intentRecognition(ChatbotFlowProcessContext processContext,StreamEventSourceListener listener,ChatMessageDTO userMessages,List<ChatMessageDTO> chatMessageDTOS){
        // 意图识别-带入意图的
        JSONObject customBizData = listener.getCustomBizData();
        if (Objects.nonNull(customBizData) && customBizData.containsKey("intent") && customBizData.containsKey("subcommand")){
            logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega.intentRecognition customBiz intentSubcommand={}",JsonUtil.toJSONString(customBizData));
            Map<String,Object>  intentRecognitionMap =new HashMap<>();
            intentRecognitionMap.put("intent",customBizData.getString("intent"));
            intentRecognitionMap.put("subcommand",customBizData.getString("subcommand"));
            return CompletableFuture.completedFuture(intentRecognitionMap);
        }
        Map<String,Object>  environmentContext = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);

        String gatewayUrl = (String) environmentContext.get("gatewayUrl");
        // 将sse的query转为标准的openAi协议的message对象
        List<ChatMessageDTO> messages =new ArrayList<>();
        messages.add(userMessages);

        Map<String,Object> parameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                messages,chatMessageDTOS);
        //ab处理
        PageTouchstoneResult versionAb = getPageTouchstoneResult(listener.getScreenItemInfo().getPin(), "JDHNethpPatient_99504");
        if(versionAb.getRunning() && Objects.equals("new",versionAb.getLabel())) {
            Map<String,Object> parameter = (Map<String,Object>)parameters.get("parameter");
            if(MapUtils.isNotEmpty(parameter)) {
                Map<String,Object> input = (Map<String,Object>)parameter.get("input");
                if(MapUtils.isNotEmpty(input)) {
                    input.put("version", "nutrition_2.0");
                }
            }
        }
        logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega.intentRecognition.run parameters={}",JsonUtil.toJSONString(parameters));
        // 调用算法提取意图
        return  algorithmicAtomicInterfaceComponent.intentRecognition(parameters, gatewayUrl);
    }


    /**
     * 档案选择
     * @param listener
     * @param context
     * @return
     */
    private CompletableFuture<Map<String,Object>> modelSelectPatientInfo(StreamEventSourceListener listener,ChatbotFlowProcessContext context){
        Map<String,Object>   faasMap =new HashMap<>();
        faasMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER,listener);
        faasMap.put(RobotConstants.CHAT_BOT_FLOW_CONTEXT,context);
        // 用supplyAsync异步执行，不阻塞当前线程
        return CompletableFuture.supplyAsync(() -> {
            Object object = vegaService.executeScript("RobotChatbotPatientSelectComponent_172Vega", faasMap);
            // 这里假设executeScript返回的是Map<String, Object>，否则你需要做类型转换
            if (object instanceof Map) {
                return (Map<String, Object>) object;
            } else {
                // 如果不是Map，返回空map或抛出异常
                return new HashMap<>();
            }
        },aiStreamChatBusinessTTLThreadPoolTaskExecutor);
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
        paramDTO.setMessageNums((Integer) environmentInfo.getOrDefault("sessionMemoryRounds",20));
        paramDTO.setWithExtraMessage((boolean) environmentInfo.getOrDefault("withExtraMessage",false));
        String businessScene = (String) environmentInfo.getOrDefault("businessScene",RobotConstants.DEFAULT_MEMORY_BUSINESS_SCENE);
        paramDTO.setBusinessScene(businessScene);
        paramDTO.setPin(listener.getScreenItemInfo().getPin());

        // 提取会话上下文
        return aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(paramDTO);
    }


    private CompletableFuture<String> nutritionPlanLlmSelect(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext){
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        if(!listener.getParam().getQuery().getType().equals("text")){
            return null;
        }
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildStreamChatModelWithEnvironment(listener.getParam().getQuery().getContent(),environmentInfo);
        chatModelParam.setRouterCode("chatbot.nutritionist.plan");
        chatModelParam.setBizCode("enter_nutrition_plan");
        chatModelParam.setTimeout(3000);
        Map<String,Object> userInputs = new HashMap<>();
        chatModelParam.setUserInputs(userInputs);
        return aiShanHeBigModelServiceComponent.llmCompletionsRequestFuture(listener, chatModelParam);
    }

    private  CompletableFuture<Map<String,Object>> nutritionExtractWords(ChatbotFlowProcessContext processContext,StreamEventSourceListener listener,ChatMessageDTO userMessages,List<ChatMessageDTO> chatMessageDTOS){

        Map<String,Object>  environmentContext = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        String gatewayUrl = (String) environmentContext.get("gatewayUrl");
        // 将sse的query转为标准的openAi协议的message对象
        List<ChatMessageDTO> messages =new ArrayList<>();
        messages.add(userMessages);
        Map<String,Object> parameters= ChatbotModelParameterBuildUtils.buildExtractDataParameterWithEnvironment(environmentContext,
                messages,chatMessageDTOS,null);
        logger.info("RobotChatbotIntentAgentRouterFlowNode_172Vega.nutritionExtractWords.run parameters={}",JsonUtil.toJSONString(parameters));
        // 调用算法提取意图
        return  algorithmicAtomicInterfaceComponent.asyncExtractWords(parameters, gatewayUrl);
    }

    private CompletableFuture<String> nutritionRouterPlanner(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext){
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        if(!listener.getParam().getQuery().getType().equals("text")){
            return null;
        }
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildStreamChatModelWithEnvironment(listener.getParam().getQuery().getContent(),environmentInfo);
        chatModelParam.setQuery(null);
        chatModelParam.setRouterCode("chatbot.nutritionist.Engine");
        chatModelParam.setBizCode("nutrition_Engine_Classifier");
        chatModelParam.setTimeout(3000);
        GetChatMessageParamDTO param = new GetChatMessageParamDTO();
        param.setMessageNums(10);
        param.setMemoryId((String) environmentInfo.get("sessionMemoryId"));
        param.setWithExtraMessage(false);
        param.setPin(listener.getScreenItemInfo().getPin());
        List<ChatMessageDTO> chatMessage = aiChatMemoryServiceClientComponent.getSessionMemoryChatMessage(param);
        ChatMessageDTO userChatMessage = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
        Map<String,Object> userInputs = new HashMap<>();
        if (Objects.nonNull(userChatMessage)){
            chatMessage.add(userChatMessage);
            userInputs.put("dialogue",chatMessage);
        }
        userInputs.put("nutrition_instructions",processContext.getShanHeLLmVariable("nutrition_instructions"));
        chatModelParam.setUserInputs(userInputs);
        return aiShanHeBigModelServiceComponent.llmCompletionsRequestFuture(listener, chatModelParam);
    }

    private CompletableFuture<String> nutritionBizContinue(StreamEventSourceListener listener,ChatbotFlowProcessContext processContext){
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        if(!listener.getParam().getQuery().getType().equals("text")){
            return null;
        }
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildStreamChatModelWithEnvironment(listener.getParam().getQuery().getContent(),environmentInfo);
        chatModelParam.setRouterCode("chatbot.nutritionist.Engine");
        chatModelParam.setBizCode("nutrition_Engine_Proceed");
        chatModelParam.setTimeout(2000);
        return aiShanHeBigModelServiceComponent.llmCompletionsRequestFuture(listener, chatModelParam);
    }

    private PageTouchstoneResult getPageTouchstoneResult(String userPin, String abTestId) {
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName(abTestId);
        pageABTestDTO.setPin(userPin);
        pageABTestDTO.setBoolDefaultValue(false);
        logger.info("RobotPageConfigBuildSseVega setPageConfig, abtest param:{}", JsonUtil.toJSONString(pageABTestDTO));
        PageTouchstoneResult digitalHumanFlag = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("RobotPageConfigBuildSseVega getPageTouchstoneResult result:{}", JsonUtil.toJSONString(digitalHumanFlag));
        return digitalHumanFlag;
    }
}

package com.jd.newnethp.diag.front.center.script.screen.sse._172.flow.biz;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.callable.FrontCallable;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatPatientInfoForSelectComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.AbstractChatbotStreamListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryDocument;
import com.jd.newnethp.diag.review.center.export.dto.HistoryMsgSummaryQueryParam;
import com.jd.newnethp.vega.core.utils.UuidUtils;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeCellVectorSearchDto;
import com.jdh.knowledge.base.client.shanheai.dto.nourishment.KnowledgeNourishmentResultClientDTO;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import com.jdh.knowledge.base.client.shanheai.param.SearchSkuKnowledgesParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @ClassName RobotChatbotPersonalNutritionPlanFlowNode_172BizVega
 * @Author gaoyanguo3
 * @Description 营养方案
 * @Date 15:29 2025/7/15
 **/
public class RobotChatbotPersonalNutritionPlanFlowNode_172BizVega extends SingletonScript {

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;
    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private VegaService vegaService;

    @Autowired
    private AiChatPatientInfoForSelectComponent aiChatPatientInfoForSelectComponent;

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;


    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->inter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);

        // 需要获取判断标记，判断是点击进入还是模型判断进入的 agent是模型意图判断进入的
        String enterSource = processContext.getCompResult(RobotConstants.NODE_ENTER_SOURCE, String.class);
        boolean isAgentEnter = Objects.equals("agent",enterSource);
        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega.run isAgentEnter={}",isAgentEnter);
        String node =null;
        String userPin = listener.getScreenItemInfo().getPin();
        // 设置下营养方案的routerCode
        JSONObject bizData = listener.getVariable("customBiz",JSONObject.class);
        if(Objects.nonNull(bizData) && bizData.containsKey("eventSource")) {
            String eventSource = bizData.getString("eventSource");
            if (Objects.equals(eventSource, "btnAboveInput")) {
                logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega.run eventSource={}",eventSource);
                Map<String, Object> scriptParam = new HashMap<>();
                scriptParam.put("screenRecordId", listener.getScreenItemInfo().getScreenRecordId());
                scriptParam.put("pin", userPin);
//                vegaService.executeScript("FrontFassPersonalNutritionPlanSendDongDongMsgVega", scriptParam);
                String content = "作为您的私人营养师，我将为您提供贴合个人需求的营养补充建议，帮助改善身体健康。看到您已关联健康档案，马上开始为您提供私人营养定制方案~";
                listener.onLLmEvaluateTextEvent(content,false);

                ChatbotStreamQueryParam queryParam = new ChatbotStreamQueryParam();
                queryParam.setContent("定制方案");
                queryParam.setType("text");
                JSONObject customJson = new JSONObject();
                JSONObject bizData1 = new JSONObject();
                bizData1.put("node", "1");
                bizData1.put("bizCode", "personalNutritionPlan");
                customJson.put("customBiz", bizData1);
                queryParam.setCustomJsonData(JsonUtil.toJSONString(customJson));
                Map<String,Object> cde = new HashMap<>();
                cde.put("streamQuery",queryParam);
                listener.putToCustomJsonDataFields(AbstractChatbotStreamListener.CustomJsonDataFieldsName.streamQuery, queryParam);
                resultMap.put("isFinish", true);
                resultMap.put("success", true);
                return resultMap;
            }
        }
        boolean isShoppingIntent =false;
        if (Objects.nonNull(bizData)){
            node = bizData.getString("node");
            isShoppingIntent =  bizData.containsKey("intent") && bizData.containsKey("subcommand");
        }
        try {
            // 档案选择结果(意图节点过模型选档)
            Map patientSelectResult = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);

            // 处理PID的逻辑
            // 默认逻辑
            Long pid = null;
            if (MapUtil.isNotEmpty(patientSelectResult)) { // 优先判断模型选档
                pid = Long.parseLong(patientSelectResult.get("pid").toString());
                // 从模型选档中带档案
                logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega.run 从模型选档中获取档案信息");
            } else if (Objects.nonNull(bizData)) { // 其次看customBiz
                if (bizData.containsKey("patientId")) {
                    pid = Long.valueOf(bizData.getString("patientId"));
                    if (node.equals("2")) {
                        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega.run 从customBiz中获取档案信息(终版方案--继承初版方案选档)");
                    } else {
                        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega.run 从customBiz中获取档案信息(非终版方案)");
                    }
                } else if (node.equals("2")) { //实际不做任何逻辑，只是为了方便排查问题
                    logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega.run 从customBiz中获取档案信息(初版方案无选档)");
                }
            }
            // 统一查询一次最终健康档案
            if (MapUtil.isEmpty(patientSelectResult) && Objects.nonNull(pid) && !isShoppingIntent) {
                patientSelectResult = aiChatPatientInfoForSelectComponent
                        .buildSelectPatientInfo(listener.getScreenItemInfo().getPin(),pid);
            }

            // 命中导购逻辑
            if (!isShoppingIntent){
                List<String> actionCodeList =new ArrayList<>();
                actionCodeList.add("biz_healthyRecordLoadingCard");
                if (!Objects.equals(node,"3")){
                    boolean haveMemoryData = handlerHistoryMemory(userPin, listener, pid, processContext);
                    logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega.run haveMemoryData={}",haveMemoryData);
                    if (haveMemoryData){
                        actionCodeList.add("biz_chatHistoryLoadingCard");
                    }
                }
                actionCodeList.add("biz_healthyRecordCard");

                Map<String,Object>  fassMap = new HashMap<>();
                fassMap.put("selectPatientInfoMap",patientSelectResult);
                fassMap.put(RobotConstants.CHAT_BOT_SSE_LISTENER,listener);
                fassMap.put("actionCodeList",actionCodeList);
                if (Objects.equals(node,"2")){
                    fassMap.put("emitOutPut",false);
                }
                vegaService.executeScript("BuildPatientHealthyRecordCardAttachment",fassMap);
                if (MapUtil.isNotEmpty(patientSelectResult)) {
                    processContext.putShanHeLLmVariable("Health_Record",patientSelectResult);
                }
            }


            // 如果是意图进入的，则需要并行调用两个模型，一个营养方案欢迎语 一个初版营养方案
            if (isAgentEnter) {
                String pin = listener.getScreenItemInfo().getPin();
                PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(pin, pid);
                if (Objects.nonNull(patientBaseInfoDTO)) {
                    listener.putVariable("selectPatientId", pid);
                }
                boolean result = invokeNutritionPlanAgentEnterStreamModel(listener,processContext,resultMap);
                resultMap.put("success",result);
                processContext.putCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY,Arrays.asList("biz_firstPlanProductCard","biz_addInformationCard"));
                return resultMap;
            } else {
                ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();

                logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega node={}",node);
                //识别是第一轮 推送补充信息卡片
                if (node.equals("1")) {
                    String pin = listener.getScreenItemInfo().getPin();
                    PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(pin, pid);
                    if (Objects.nonNull(patientBaseInfoDTO)) {
                        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
                        listener.putVariable("customBiz",customBiz);
                        listener.putVariable("selectPatientId", pid);
                    }
                    processContext.putCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY,Arrays.asList("biz_firstPlanProductCard","biz_addInformationCard"));
                } else if (node.equals("2")) {
                    // 调用大模型生成深度方案
                    JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
                    processContext.putCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY,Arrays.asList("biz_nutrPlanProductCard","guess_trace_ask"));
                    listener.putVariable("customBiz",customBiz);
                } else if (node.equals("3")) {
                    // 推送产品卡片
                    List<List<KnowledgeCellVectorSearchDto>> totalOperationKnowledgeList = new ArrayList<>();
                    ChatModelParam chatModelParam = new ChatModelParam();
                    ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();
                    chatModelParam.setParameter(parameter);
                    resultMap.put("chatModelParam", chatModelParam);
                    Map<String, Object> paramMap = new HashMap<>();
                    String group = null;
                    boolean searchKnowledge;
                    if (bizData.containsKey("group")) {
                        group = bizData.getString("group");
                        paramMap.put("target_user", Collections.singletonList(group));
                        processContext.putChatKeyWords("target_user",Collections.singletonList(group));
                    }
                    List<String> nutrientList = new ArrayList<>();
                    if (bizData.containsKey("nutrient")) {
                        nutrientList = bizData.getJSONArray("nutrient").toJavaList(String.class);
                        paramMap.put("sh_product_name", nutrientList);
                        processContext.putChatKeyWords("sh_product_name",nutrientList);
                    }
                    StringBuilder content = new StringBuilder();
                    String nutrient = String.join("，", nutrientList);
                    content.append("营养素：").append(nutrient).append("；").append("人群：").append(group);
                    List<String> productName = Collections.singletonList(content.toString());
                    chatModelParam.getParameter().set__proxy_simple_param(paramMap);
                    if (bizData.containsKey("intent") && bizData.containsKey("subcommand")) {
                        chatModelParam.getParameter().setIntent(bizData.getString("intent"));
                        chatModelParam.getParameter().setSubcommand(bizData.getString("subcommand"));
                        // 删除bizData
                        bizData.remove("node");
                        bizData.remove("bizCode");
                        String intent =bizData.getString("intent");
                        String subcommand= bizData.getString("subcommand");
                        Map<String,Object> intentSubcommand = new HashMap<>();
                        intentSubcommand.put("intent",intent);
                        intentSubcommand.put("subcommand",subcommand);
                        intentSubcommand.put("intentSubcommand",intent+"_"+subcommand);
                        processContext.putCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY,intentSubcommand);
                        // 增加一个条件节点
                        resultMap.put("condition_key","ShoppingGuideNode");

                        return resultMap;
                    } else {
                        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
                        customBiz.put("customCardActionCodeList",Arrays.asList("guess_trace_ask"));
                        listener.putVariable("customBiz", customBiz);
                    }
                    List<String> searchKeys = buildJdSearchKey(nutrientList, group);
                    if (CollectionUtil.isEmpty(searchKeys)) {
                        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega searchKeys is empty");
                        return resultMap;
                    }
                    Callable<Map<String, List<String>>> searchJdProductCallable = FrontCallable.get(()-> searchJDProduct(searchKeys, screenItemInfo));
                    Future<Map<String, List<String>>> searchJdProductResult = streamChatThreadPoolTaskExecutor.submit(searchJdProductCallable);

                    // 并行搜索运营池
                    try {
                        List<Future<List<KnowledgeCellVectorSearchDto>>> allFutures = new ArrayList<>();
                        Callable<List<KnowledgeCellVectorSearchDto>> searchTotalNutrientOperationKnowledgeCallable = FrontCallable.get(()-> searchOperationSkuKnowledge(content.toString()));
                        Future<List<KnowledgeCellVectorSearchDto>> searchTotalNutrientOperationKnowledgeFuture = streamChatThreadPoolTaskExecutor.submit(searchTotalNutrientOperationKnowledgeCallable);
                        allFutures.add(searchTotalNutrientOperationKnowledgeFuture);
                        for (String nutrientItem : nutrientList) {
                            final String finalSearchContent = "营养素：" + nutrientItem + "；人群：" + group;
                            Callable<List<KnowledgeCellVectorSearchDto>> searchNutrientOperationKnowledgeCallable = FrontCallable.get(()-> searchOperationSkuKnowledge(finalSearchContent));
                            Future<List<KnowledgeCellVectorSearchDto>> searchNutrientOperationKnowledgeFuture = streamChatThreadPoolTaskExecutor.submit(searchNutrientOperationKnowledgeCallable);
                            allFutures.add(searchNutrientOperationKnowledgeFuture);
                        }
                        // 统一获取结果（带超时控制）
                        for (Future<List<KnowledgeCellVectorSearchDto>> future : allFutures) {
                            try {
                                // 设置合理超时时间（单位：秒）
                                List<KnowledgeCellVectorSearchDto> partialResult = future.get(1, TimeUnit.SECONDS);
                                totalOperationKnowledgeList.add(partialResult);
                            } catch (TimeoutException e) {
                                logger.warn("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->run searchOperationSkuKnowledge Async task timeout, canceling...");
                                future.cancel(true);  // 中断长时间阻塞的任务
                            } catch (ExecutionException e) {
                                logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->run searchOperationSkuKnowledge Task execution failed: {}", e.getCause().getMessage());
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();  // 保持中断状态
                                logger.warn("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->run searchOperationSkuKnowledge Main thread interrupted while waiting");
                            }
                        }
                    } catch (Exception e) {
                        logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->run searchOperationSkuKnowledge error", e);
                    }
                    List<KnowledgeCellVectorSearchDto> knowledgeCellVectorSearchDtos = reRankOperationSkuKnowledgeList(totalOperationKnowledgeList);
                    List<String> selectedSkuList = getNutrientsSkus(knowledgeCellVectorSearchDtos, bizData);
                    List<String> skuList = getValidSkuList(selectedSkuList);
                    logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->run skuList={}", JsonUtil.toJSONString(skuList));
                    // 兜底逻辑
                    if (skuList.size() < 3) {
                        searchKnowledge = false;
                        productName = searchKeys;
                        try {
                            Map<String, List<String>> searchJdProductMap = searchJdProductResult.get();
                            if (Objects.nonNull(searchJdProductMap)) {
                                skuList = searchJdProductMap.getOrDefault("skuIdList", new ArrayList<>());
                            }
                            logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->run searchJdProductResult={} skuList={} isDone={}", JsonUtil.toJSONString(searchJdProductMap), skuList, searchJdProductResult.isDone());
                            // 如果兜底也没找到商品，直接返回，不输出商卡
                            if (skuList.size() < 3) {
                                return resultMap;
                            }
                            chatModelParam.getParameter().setNutrition_skudata(searchJdProductMap.get("nutrition_skudata").get(0));
                        } catch (InterruptedException | ExecutionException e) {
                            logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->run searchJdProductResult error", e);
                        }
                    } else {
                        searchKnowledge = true;
                        Map<String, List<String>> nutritionSkuData = getNutritionSkuData(skuList, chatModelParam);
                        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->run nutritionSkuData={}", JsonUtil.toJSONString(nutritionSkuData));
                        skuList = nutritionSkuData.get("skuIdList");
                    }
                    String nutritionSkuData = chatModelParam.getParameter().getNutrition_skudata();
                    processContext.putShanHeLLmVariable("nutrition_skudata",nutritionSkuData);
                    List<String> finalSkuList = skuList;
                    List<String> finalProductName = productName;
                    streamChatThreadPoolTaskExecutor.submit(() -> buildProductCard(listener, screenItemInfo, finalSkuList, finalProductName, searchKnowledge));
                }
            }
        } catch (Exception e) {
            logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega#run error", e);
        }finally {
            // 调用营养方案模型
            if (!resultMap.containsKey("condition_key")){
                resultMap.put("condition_key","guessTrackAsk_any");
            }
            String  conditionKey = (String) resultMap.get("condition_key");
            boolean needInvokeNutritionPlanStreamModel = !isAgentEnter && !"ShoppingGuideNode".equals(conditionKey);
            if (needInvokeNutritionPlanStreamModel){
                invokeNutritionPlanStreamModel(listener,processContext,node,resultMap,bizData);
                logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega run finished");
            }
        }
        return resultMap;
    }

    private boolean handlerHistoryMemory(String userPin, StreamEventSourceListener listener, Long pid,ChatbotFlowProcessContext processContext) {
        boolean haveHistory = false;
        // 查询历史-回顾历史用
        try {
            HistoryMsgSummaryQueryParam historyMsgSummaryQueryParam =new HistoryMsgSummaryQueryParam();
            historyMsgSummaryQueryParam.setUserPin(userPin);
            historyMsgSummaryQueryParam.setScreenItemId(listener.getScreenItemInfo().getScreenItemId());
            historyMsgSummaryQueryParam.setPid(pid);
            historyMsgSummaryQueryParam.setPageNo(1);
            historyMsgSummaryQueryParam.setPageSize(10);
            Pagination<HistoryMsgSummaryDocument> historyMsgSummaryDocumentPagination = screenToolExportRpc.queryChatHistoryMsgSumByES(historyMsgSummaryQueryParam);
            if (Objects.nonNull(historyMsgSummaryDocumentPagination) && !CollectionUtils.isEmpty(historyMsgSummaryDocumentPagination.getData())) {
                List<HistoryMsgSummaryDocument> data = historyMsgSummaryDocumentPagination.getData();
                List<Map<String, Object>> historyDataList = new ArrayList<>();
                for (HistoryMsgSummaryDocument datum : data) {
                    Map<String, Object> map =new HashMap<>();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日");
                    String startTime = sdf.format(datum.getStartTime());
                    map.put("咨询时间", startTime);
                    map.put("咨询内容", datum.getSummaryContent());
                    historyDataList.add(map);
                }
                if (CollectionUtil.isNotEmpty(historyDataList)){
                    haveHistory = true;
                    processContext.putShanHeLLmVariable("memory",historyDataList);
                }
            }
        }catch (Throwable ex){
            logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega 查询历史失败 ex",ex);
        }
        return haveHistory;
    }


    private boolean  invokeNutritionPlanAgentEnterStreamModel(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext,Map<String, Object> resultMap) {
        try {
            Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
            // 欢迎语的请求
            String  routerCode = "chatbot.nutritionist.plan";

            ShanHeAgentStreamChatModelParam chatModelParamWelcome = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(),environmentInfo);
            chatModelParamWelcome.setUserInputs(shanHeVariable);
            chatModelParamWelcome.setRouterCode(routerCode);
            chatModelParamWelcome.setBizCode("nutrition_plan_welcome");
            // 初步方案的请求
            ShanHeAgentStreamChatModelParam chatModelParamFirstPlan = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(),environmentInfo);
            if (MapUtil.isNotEmpty(shanHeVariable)){
                Map<String,Object> shanHeVariableFirstPlan =new HashMap<>(shanHeVariable);
                chatModelParamFirstPlan.setUserInputs(shanHeVariableFirstPlan);
            }
            chatModelParamFirstPlan.setRouterCode(routerCode);
            chatModelParamFirstPlan.setBizCode("nutrition_plan_First");
            chatModelParamFirstPlan.setJsonPosition("end");
            chatModelParamFirstPlan.setJsonFlag("`,```,```json,{");
            // 参数列表
            List<ShanHeAgentStreamChatModelParam> params = Arrays.asList(chatModelParamWelcome, chatModelParamFirstPlan);

            int requestCount = params.size();
            // 启用多路流buffer
            listener.enableMultiBuffer(requestCount);

            List<CompletableFuture<Map<String, Object>>> futures = new ArrayList<>();
            for (int i = 0; i < requestCount; i++) {
                int index = i;
                CompletableFuture<Map<String, Object>> future = CompletableFuture.supplyAsync(() -> {
                    // 关键：将index传递给流式请求方法，并在回调中带上index
                    Map<String,Object> result = aiShanHeBigModelServiceComponent.multiBufferLlmStreamingRequest(
                            listener, params.get(index), index
                    );
                    // 业务返回值
                    listener.onLLmTextEvent("\n");
                    listener.onLLmTextEvent("\n");
                    listener.markFinished(index);

                    return result;
                }, aiStreamChatBusinessTTLThreadPoolTaskExecutor);
                futures.add(future);
            }

            List<Map<String, Object>> resultList = new ArrayList<>();
            for (CompletableFuture<Map<String, Object>> future : futures) {
                resultList.add(future.get());
            }


            Map<String,Object> welcomeResult = resultList.get(0);
            String welcomeLlmResult = (String) welcomeResult.get("textResponse");

            Map<String,Object> firstPlanResult = resultList.get(1);
            String firstPlanLlmResult = (String) firstPlanResult.get("textResponse");
            String jsonResponse = (String) firstPlanResult.get("jsonResponse");
            StringBuilder finalTextResponse = new StringBuilder();
            if (StringUtil.isNotBlank(welcomeLlmResult)){
                finalTextResponse.append(welcomeLlmResult);
            }
            if (StringUtil.isNotBlank(firstPlanLlmResult)){
                finalTextResponse.append(firstPlanLlmResult);
            }
            String finalTextResponseStr = finalTextResponse.toString();
            if (StringUtil.isNotBlank(finalTextResponseStr)){
                processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT,finalTextResponseStr);
            }else {
                resultMap.put("isFinish",true);
            }
            try {
                if (StringUtil.isNotBlank(jsonResponse)){
                    Map<String, Object> mapObj = JsonUtil.parseObject(jsonResponse, new TypeReference<Map<String, Object>>() {});
                    parseNutritionPlanSituationJson(mapObj,processContext);
                }
            }catch (Throwable ex){
                logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega.invokeNutritionPlanAgentEnterStreamModel parseJson ex",ex);
            }
        }catch (Throwable ex){
            logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega.invokeNutritionPlanAgentEnterStreamModel=>ex",ex);
        }
        return true;
    }



    private  void  invokeNutritionPlanStreamModel(StreamEventSourceListener listener, ChatbotFlowProcessContext processContext,String node,Map<String, Object> resultMap,JSONObject bizData) {
        Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
        Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
        ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(),environmentInfo);
        if (Objects.equals(node,"1")){
            chatModelParam.setBizCode("nutrition_plan_First");
        }
        if (Objects.equals(node,"2")){
            //solution流程中进入营养方案
            if(bizData.containsKey("agentBizCode")){
                chatModelParam.setBizCode(bizData.getString("agentBizCode"));
                chatModelParam.setRouterCode("chatbot.nutritionist.plan");
            }
            if(StringUtil.isEmpty(chatModelParam.getBizCode())) {
                chatModelParam.setBizCode("nutrition_plan_Depth");
            }
        }
        if (Objects.equals(node,"3")){
            chatModelParam.setBizCode("nutrition_plan_productDesc");
        }
        chatModelParam.setUserInputs(shanHeVariable);
        chatModelParam.setJsonPosition("end");
        chatModelParam.setJsonFlag("`,```,```json,{");

        Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
        if (StringUtil.isNotBlank((String)llmResult.get("textResponse"))){
            processContext.putCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT,llmResult.get("textResponse"));
        }
        boolean success = (boolean) llmResult.getOrDefault("success",true);
        resultMap.put("success",success);
        if (!success){
            resultMap.put("isFinish",true);
        }
        // 解析json
        try {
            String jsonResponse = (String) llmResult.get("jsonResponse");
            if (StringUtil.isNotBlank(jsonResponse)){
                Map<String, Object> mapObj = JsonUtil.parseObject(jsonResponse, new TypeReference<Map<String, Object>>() {});
                if (Objects.equals(node,"1")){
                    parseNutritionPlanSituationJson(mapObj,processContext);
                    // 设置节点应该出的卡片
                }else if (Objects.equals(node,"2")){
                    // 如果模型直接返回退出
                    String proceed = (String) mapObj.get("Proceed");
                    if (Objects.equals(proceed,"N")){// 删除bizData
                        if (Objects.nonNull(bizData)){
                            bizData.remove("node");
                            bizData.remove("bizCode");
                        }
                        processContext.putCompResult(RobotConstants.CUSTOM_CARD_ACTION_CODE_KEY,null);
                        listener.clearWaitAttachmentCache();
                        Map<String, Object> map = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
                        if (map.containsKey("sourceRouterCode")){
                            processContext.putEnvironment("routerCode",map.get("sourceRouterCode"));
                        }
                        // 这里直接在调用到IntentAgent节点
                        resultMap.put("condition_key","intentAgentNode");
                        resultMap.put("success",true);
                        resultMap.put("isFinish",false);
                    }
//                    parseNutritionPlanDeepThJson(mapObj,processContext);
                    parseNutritionPlanSituationJson(mapObj,processContext);
                }
            }
        }catch (Throwable ex){
            logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega.invokeNutritionPlanStreamModel ex",ex);
        }
    }


    /**
     * 解析营养方案json
     * @param jsonMap
     * @param processContext
     */
    private void   parseNutritionPlanDeepThJson(Map<String,Object>  jsonMap,ChatbotFlowProcessContext processContext) {
        if (MapUtil.isEmpty(jsonMap)){
            return;
        }
        processContext.putChatKeyWords(jsonMap);
        if (jsonMap.containsKey("Nutrient")) {
            Object nutrientObj = jsonMap.get("Nutrient");
            JSONArray nutrientArray = new JSONArray();
            if (nutrientObj instanceof JSONObject) {
                JSONObject nutrientJson = (JSONObject) nutrientObj;
                int numOfNutrients = nutrientJson.size();
                for (int i = 0; i < numOfNutrients; i++) {
                    String nutrientName = "Nutrient" + i;
                    String nutrientValue = nutrientJson.getString(nutrientName);
                    nutrientArray.add(nutrientValue);
                }
            } else {
                JSONArray jsonArray = (JSONArray)nutrientObj;
                for (int i = 0; i < jsonArray.size(); i++) {
                    JSONObject nutrientJson = jsonArray.getJSONObject(i);
                    String value = nutrientJson.get(nutrientJson.keySet().iterator().next()).toString();
                    nutrientArray.add(value);
                }
            }
            processContext.putChatKeyWords("nutrient", nutrientArray);
        }

    }

    private void   parseNutritionPlanSituationJson(Map<String,Object>  jsonMap,ChatbotFlowProcessContext processContext) {
        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega parseNutritionPlanSituationJson jsonMap={}",JsonUtil.toJSONString(jsonMap));
        JSONArray situationArray = new JSONArray();
        JSONArray productTypeArr = new JSONArray();
        for (Map.Entry<String, Object> entry : jsonMap.entrySet()) {
            String key = entry.getKey();
            if (key.matches("ProductType\\d+")){
                productTypeArr.add(entry.getValue());
            }
            if (key.equals("Group")){
                processContext.putChatKeyWords("Group", entry.getValue());
            }
            if (key.equals("Sex")){
                processContext.putChatKeyWords("Sex", entry.getValue());
            }
            if (key.matches("Situation\\d+")) {
                JSONObject situation = (JSONObject) jsonMap.get(key);
                String rawData = situation.getString("data");
                if (!rawData.isEmpty()) {
                    JSONObject newSituation = new JSONObject();
                    try {
                        String cleaned = rawData;

                        // 1. 选择性去除方括号
                        boolean startsWithBracket = rawData.startsWith("[");
                        boolean endsWithBracket = rawData.endsWith("]");
                        if (startsWithBracket && endsWithBracket) {
                            // 开头和结尾都有方括号
                            cleaned = rawData.substring(1, rawData.length() - 1);
                        } else if (startsWithBracket) {
                            // 只有开头有方括号
                            cleaned = rawData.substring(1);
                        } else if (endsWithBracket) {
                            // 只有结尾有方括号
                            cleaned = rawData.substring(0, rawData.length() - 1);
                        }

                        // 2. 分割标题和选项
                        // 可能只有标题，因此判断是否存在splitIndex
                        int splitIndex = cleaned.indexOf('(');
                        if (splitIndex == -1) {
                            newSituation.put("title", cleaned);
                        } else {
                            String option = cleaned.substring(0, splitIndex);
                            String optionsStr = cleaned.substring(splitIndex + 1, cleaned.length() - 1); // 去掉末尾的)

                            // 3. 分割选项
                            List<String> options = Arrays.stream(optionsStr.split(","))
                                    .map(String::trim)
                                    .filter(s -> !s.isEmpty())
                                    .collect(Collectors.toList());
                            newSituation.put("title", option);
                            newSituation.put("content", options);
                        }
                        newSituation.put("type", situation.getString("type"));
                        situationArray.add(newSituation);
                    } catch (Exception e) {
                        logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega -> filterAndRewriteAttachments situation: {} ex", situation, e);
                    }
                }
            }
        }
        if (CollectionUtil.isNotEmpty(situationArray)) {
            processContext.putChatKeyWords("situation", situationArray);
        }
        if(CollectionUtil.isNotEmpty(productTypeArr)){
            processContext.putChatKeyWords("ProductType", productTypeArr);
        }
    }


    private void buildProductCard(StreamEventSourceListener listener, ScreenItemInfo screenItemInfo,
                                  List<String> skuIdList, List<String> productNames, boolean searchKnowledge) {
        try {
            Long pid = listener.getScreenItemInfo().getPid();
            String pin = listener.getScreenItemInfo().getPin();
            String patientNameMask = null;
            if (Objects.nonNull(pid)) {
                PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(pin, pid);
                if (Objects.nonNull(patientBaseInfoDTO)) {
                    patientNameMask = patientBaseInfoDTO.getPatientNameMask();
                }
            }
            Map<String, Object> faasParam = Maps.newHashMap();
            JSONObject bizData = new JSONObject();
            if (searchKnowledge) {
                bizData.put("knowledgeId", JSON.toJSONString(Collections.singletonList(95L)));
            }
            String title;
            if (StringUtil.isBlank(patientNameMask)) {
                title = "为您精选的营养商品套装";
            } else {
                title = patientNameMask + "营养专属推荐";
            }
            bizData.put("title", title);
            faasParam.put("product_names", productNames);
            faasParam.put("skuIdList", skuIdList);
            faasParam.put("bizData", bizData);
            faasParam.put("screenItemInfo", screenItemInfo);

            JSONObject trackData = new JSONObject();
            trackData.put("function_name", "营养定制方案");

            JSONObject jsonObject = new JSONObject();
            jsonObject.put("data", fassExecuteService.executeFaasScriptList(faasParam,
                    Collections.singletonList("RobotBuildSkuCardTemplateVega")));
            jsonObject.put("position", "suffix");
            jsonObject.put("code", "SkuCard");
            jsonObject.put("trackData", trackData);
            jsonObject.put("nativeId", "00010201");
            logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->buildProductCard jsonObject={}", jsonObject);
            listener.onTokenAfterAttachmentEvent(Collections.singletonList(jsonObject));
        } catch (Exception e) {
            logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->buildProductCard error", e);
        }
    }

    private List<KnowledgeCellVectorSearchDto> searchOperationSkuKnowledge(String content) {
        List<KnowledgeCellVectorSearchDto> knowledgeCellVectorSearchDtos = new ArrayList<>();
        try {
            KnowledgeCellSearchParam knowledgeCellSearchParam = new KnowledgeCellSearchParam();
            Long[] kbIds = new Long[1];
            kbIds[0] = 95L;
            knowledgeCellSearchParam.setKnowledgeId(kbIds);
            knowledgeCellSearchParam.setContent(content);
            knowledgeCellSearchParam.setMinScore(0.0);
            knowledgeCellSearchParam.setMaxNums(10);
            knowledgeCellSearchParam.setTopK(10);
            knowledgeCellVectorSearchDtos = knowledgeBaseInfoClientRpc.searchKnowledgeInfo(knowledgeCellSearchParam);
        } catch (Exception e) {
            logger.error("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->searchOperationSkuKnowledge error", e);
        }
        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->searchOperationSkuKnowledge knowledgeCellVectorSearchDtos={}", JsonUtil.toJSONString(knowledgeCellVectorSearchDtos));
        return knowledgeCellVectorSearchDtos;
    }

    // 重排若干个list，返回一个list
    private List<KnowledgeCellVectorSearchDto> reRankOperationSkuKnowledgeList(List<List<KnowledgeCellVectorSearchDto>> totalOperationKnowledgeList) {
        List<Iterator<KnowledgeCellVectorSearchDto>> iterators = totalOperationKnowledgeList.stream()
                .filter(list -> list != null && !list.isEmpty())
                .map(List::iterator)
                .collect(Collectors.toList());

        List<KnowledgeCellVectorSearchDto> result = new ArrayList<>();
        while (!iterators.isEmpty()) {
            Iterator<Iterator<KnowledgeCellVectorSearchDto>> metaIterator = iterators.iterator();
            while (metaIterator.hasNext()) {
                Iterator<KnowledgeCellVectorSearchDto> it = metaIterator.next();
                if (it.hasNext()) {
                    result.add(it.next());
                } else {
                    metaIterator.remove(); // 移除空迭代器
                }
            }
        }
        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->reRankOperationSkuKnowledgeList result={}", result);
        return result;
    }

    private List<String> getNutrientsSkus(List<KnowledgeCellVectorSearchDto> knowledgeCellVectorSearchDtos, JSONObject bizData) {
        String group = bizData.getString("group");
        List<String> nutrientList = bizData.getJSONArray("nutrient").toJavaList(String.class);
        // 这个map的key包含的营养素越多，说明这个sku越符合要求
        Map<String, List<String>> skuIdSelectMap = new HashMap<>();
        // 记录遍历过的skuId
        Set<String> skuIdSet = new HashSet<>();
        if (CollectionUtil.isNotEmpty(knowledgeCellVectorSearchDtos)) {
            for (KnowledgeCellVectorSearchDto knowledgeCellSearchDto : knowledgeCellVectorSearchDtos) {
                String knowledgeExtend = knowledgeCellSearchDto.getExtend();
                JSONObject knowledgeExtendJson = JSONObject.parseObject(knowledgeExtend);
                String nutrientStr = knowledgeExtendJson.getString("营养素");
                String skuId = knowledgeExtendJson.getString("skuid");
                String groupStr = knowledgeExtendJson.getString("人群");
                if (!skuIdSet.contains(skuId) && groupStr.contains(group)) {
                    StringBuilder nutrientMapKey = new StringBuilder();
                    // 放入以营养素为key的map中
                    for (String nutrient : nutrientList) {
                        if (nutrientStr.contains(nutrient)) {
                            nutrientMapKey.append(nutrient);
                        }
                    }
                    if (nutrientMapKey.length() > 0) {
                        skuIdSelectMap.computeIfAbsent(nutrientMapKey.toString(), k -> new ArrayList<>()).add(skuId);
                    }
                }
                skuIdSet.add(skuId);
            }
            logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->searchOperationSkuKnowledge skuIdSelectMap={}", JsonUtil.toJSONString(skuIdSelectMap));
        }
        return getTopMatchSku(skuIdSelectMap, nutrientList, 10);
    }

    private List<String> getTopMatchSku(Map<String, List<String>> skuIdSelectMap, List<String> nutrientList, int topN) {
        // 选出包含所有营养素的sku
        List<String> topMatchSkuList = new ArrayList<>(skuIdSelectMap.getOrDefault(String.join("", nutrientList), Collections.emptyList()));
        // 只有一个营养素
        if (nutrientList.size() == 1 || topMatchSkuList.size() >= topN) {
            return topMatchSkuList;
        }
        // 根据优先级选出N-1个营养素
        topN = topN - topMatchSkuList.size();
        List<String> priorityNutrient = getPriorityNutrient(skuIdSelectMap, nutrientList);
        for (int i = 0; i < topN; i++) {
            for (String key : priorityNutrient) {
                if (topMatchSkuList.size() >= topN) {
                    return topMatchSkuList;
                }
                List<String> skuIdList = skuIdSelectMap.get(key);
                if (skuIdList.size() > i) {
                    topMatchSkuList.add(skuIdList.get(i));
                }
            }
        }
        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->getTopMatchSku topMatchSkuList={}", topMatchSkuList);
        return topMatchSkuList;
    }

    // 根据map动态获取排除三个营养素的list的优先级，[A,B,C]->[AB,AC,BC,C,B,A]，思路：先找出所有组合，然后找出补集，补集顺序同组合顺序，如[BC,C,B,A]->[BC,A,B,C]
    private List<String> getPriorityNutrient(Map<String, List<String>> skuIdSelectMap, List<String> nutrientList) {
        List<String> priorityNutrientList = new ArrayList<>();
        Set<String> addedNutrients = new HashSet<>();
        // 临时存储所有组合的补集
        List<String> remainingNutrients = new ArrayList<>();
        for (int i = 0; i < nutrientList.size(); i++) {
            for (int j = i + 1; j < nutrientList.size(); j++) {
                String key = nutrientList.get(i) + nutrientList.get(j);
                if (skuIdSelectMap.containsKey(key)) {
                    // 找出补集并添加到结果
                    for (String nutrient : nutrientList) {
                        if (!key.contains(nutrient)) {
                            remainingNutrients.add(nutrient);
                        }
                    }
                    priorityNutrientList.add(key);
                }
            }
        }

        // 优先添加补集
        for (String nutrient : remainingNutrients) {
            if (!addedNutrients.contains(nutrient) && skuIdSelectMap.containsKey(nutrient)) {
                priorityNutrientList.add(nutrient);
                addedNutrients.add(nutrient);
            }
        }

        // 添加剩余的单个营养素
        for (String nutrient : nutrientList) {
            if (!addedNutrients.contains(nutrient) && skuIdSelectMap.containsKey(nutrient)) {
                priorityNutrientList.add(nutrient);
            }
        }
        return priorityNutrientList;
    }

    private Map<String, List<String>> getNutritionSkuData(List<String> skuIdList, ChatModelParam chatModelParam) {
        Map<String, List<String>> resultMap = new HashMap<>();
        List<String> newSkuIdList = new ArrayList<>();
        List<Long> skuIds = skuIdList.stream().map(Long::parseLong).collect(Collectors.toList());
        SearchSkuKnowledgesParam knowledgesParam = new SearchSkuKnowledgesParam();
        knowledgesParam.setSkuIds(skuIds);
        knowledgesParam.setScene("nourishment");
        knowledgesParam.setSearchGroup(true);
        List<KnowledgeNourishmentResultClientDTO> knowledgeClientDTOS =
                knowledgeBaseInfoClientRpc.searchSkuKnowledges(knowledgesParam);
        // 只选3个返回
        if (knowledgeClientDTOS.size() > 3) {
            knowledgeClientDTOS = knowledgeClientDTOS.subList(0, 3);
        }
        JSONArray knowledgeData = new JSONArray();
        knowledgeClientDTOS.forEach(knowledgeClientDTO -> {
            StringBuilder skuData = new StringBuilder();
            skuData.append("品牌: ").append(knowledgeClientDTO.getProductBrandName()).append(";");
            skuData.append("产品名: ").append(knowledgeClientDTO.getProductName()).append(";");
            skuData.append("功效: ").append(knowledgeClientDTO.getProductFunction()).append(";");
            // 适用人群可能为空
            String productSuitablePeople = knowledgeClientDTO.getProductSuitablePeople();
            skuData.append("适用人群: ").append(StringUtil.isBlank(productSuitablePeople) ? "" : productSuitablePeople).append(";");
            JSONObject knowledgeDataJson = new JSONObject();
            knowledgeDataJson.put(String.valueOf(knowledgeClientDTO.getSkuId()), skuData);
            knowledgeData.add(knowledgeDataJson);
            newSkuIdList.add(String.valueOf(knowledgeClientDTO.getSkuId()));
        });
        if (Objects.isNull(chatModelParam.getParameter())) {
            ChatModelParam.Parameter parameter = new ChatModelParam.Parameter();
            chatModelParam.setParameter(parameter);
        }
        chatModelParam.getParameter().setNutrition_skudata(knowledgeData.toJSONString());
        resultMap.put("skuIdList", newSkuIdList);
        return resultMap;
    }

    private List<String> buildJdSearchKey(List<String> nutrientList, String group) {
        if (CollectionUtil.isEmpty(nutrientList)) {
            return null;
        }
        List<String> keywords = new ArrayList<>();
        for (String nutrientItem : nutrientList) {
            List<String> keyList = new ArrayList<>();
            keyList.add(group);
            keyList.add(nutrientItem);
            keywords.add(String.join("|", keyList));
        }
        return keywords;
    }

    private Map<String, List<String>> searchJDProduct(List<String> searchKeys, ScreenItemInfo screenItemInfo) {
        Map<String, List<String>> resultMap = new HashMap<>();
        List<String> skuList;
        if (CollectionUtil.isEmpty(searchKeys)) {
            return resultMap;
        }
        Map<String, Object> faasParam2 = Maps.newHashMap();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("product_names", searchKeys);
        faasParam2.put("param", jsonObject);
        faasParam2.put("filterHaveShow", false);
        faasParam2.put("screenItemInfo", screenItemInfo);
        faasParam2.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");
        Map faasResultMap = fassExecuteService.executeFaasScript(faasParam2);
        List<Long> skuIds = (List<Long>)faasResultMap.get("skuIdList");
        final List<String> productNameList = (List<String>)faasResultMap.get("productNameList");
        if (CollectionUtil.isEmpty(skuIds) || skuIds.size() < 3) {
            return resultMap;
        }
        if (skuIds.size() > 3) {
            skuIds = skuIds.subList(0, 3);
        }
        skuList = skuIds.stream().map(String::valueOf).collect(Collectors.toList());
        JSONArray nutritionSkuData = new JSONArray();

        SearchSkuKnowledgesParam knowledgesParam = new SearchSkuKnowledgesParam();
        skuIds = skuList.stream().map(Long::parseLong).collect(Collectors.toList());
        knowledgesParam.setSkuIds(skuIds);
        knowledgesParam.setScene("nourishment");
        knowledgesParam.setSearchGroup(true);
        List<KnowledgeNourishmentResultClientDTO> knowledgeClientDTOS =
                knowledgeBaseInfoClientRpc.searchSkuKnowledges(knowledgesParam);
        for (int i = 0; i < 3; i++) {
            JSONObject skuDataJson = new JSONObject();
            KnowledgeNourishmentResultClientDTO matchedKnowledge = null;
            for (KnowledgeNourishmentResultClientDTO knowledgeClientDTO : knowledgeClientDTOS) {
                if (skuIds.get(i).equals(knowledgeClientDTO.getSkuId())) {
                    matchedKnowledge = knowledgeClientDTO;
                }
            }
            if (Objects.isNull(matchedKnowledge)) {
                skuDataJson.put(String.valueOf(skuIds.get(i)), productNameList.get(i));
            } else {
                StringBuilder skuData = new StringBuilder();
                skuData.append("品牌: ").append(matchedKnowledge.getProductBrandName()).append(";");
                skuData.append("产品名: ").append(matchedKnowledge.getProductName()).append(";");
                skuData.append("功效: ").append(matchedKnowledge.getProductFunction()).append(";");
                // 适用人群可能为空
                String productSuitablePeople = matchedKnowledge.getProductSuitablePeople();
                skuData.append("适用人群: ").append(StringUtil.isBlank(productSuitablePeople) ? "" : productSuitablePeople).append(";");
                skuDataJson.put(String.valueOf(matchedKnowledge.getSkuId()), skuData);
            }
            nutritionSkuData.add(skuDataJson);
        }
        resultMap.put("skuIdList", skuList);
        resultMap.put("nutrition_skudata", Collections.singletonList(nutritionSkuData.toJSONString()));
        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->searchJDProduct resultMap={}", JsonUtil.toJSONString(resultMap));
        return resultMap;
    }

    private List<String> getValidSkuList(List<String> selectedSkuList) {
        Map<String, ProductInfo> productIdsBySkuIds = browseHistoryApiRpc.getProductInfoBySkuIds(selectedSkuList);
        logger.info("RobotChatbotPersonalNutritionPlanFlowNode_172BizVega-->getValidSkuList productIdsBySkuIds={}", JsonUtil.toJSONString(productIdsBySkuIds));
        List<String> skuList = new ArrayList<>();
        if (MapUtils.isEmpty(productIdsBySkuIds)) {
            return skuList;
        }
        for (String skuId : selectedSkuList) {
            ProductInfo skuInfo = productIdsBySkuIds.get(skuId);
            //如果sku有效，加入List
            if (Objects.nonNull(skuInfo) && Integer.valueOf(1).equals(skuInfo.getSkuStatus())) {
                skuList.add(skuId);
            }
        }
        return skuList;
    }
}
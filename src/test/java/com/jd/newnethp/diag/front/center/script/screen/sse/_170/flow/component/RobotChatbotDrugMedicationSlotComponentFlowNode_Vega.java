package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow.component;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicAtomicInterfaceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSameReqIdUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import com.jdh.application.front.dto.memory.GetChatMessageParamDTO;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @ClassName RobotChatbotDrugMedicationSlotComponentFlowNode_Vega
 * @Author gaoyanguo3
 * @Description  主搜推荐药品以及 专家推荐药品槽位数据
 * @Date 09:55 2025/9/2
 **/
public class RobotChatbotDrugMedicationSlotComponentFlowNode_Vega extends SingletonScript {


    private static final String  new_query_format = "您的这个问题我的回复是“%s”；我之前问题是%s";


    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;
    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;
    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;
    @Autowired
    private JimRedisService jimRedisService;




    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotDrugMedicationSlotComponentFlowNode_Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            Map<String,Object>  environmentContext = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            String gatewayUrl = (String) environmentContext.get("gatewayUrl");
            String infoCollectId = listener.getVariable("infoCollectId", String.class);
            ChatbotStreamQueryParam sseQuery = listener.getParam().getQuery();
            String  type = sseQuery.getType();


            String  userPin = listener.getScreenItemInfo().getPin();
            String  streamChatId = listener.getStreamChatId();
            Map<String, CompletableFuture<?>> interfaceFutureMap = new ConcurrentHashMap<>();

            String query = ChatbotSseQuery2MsgParamObjUtils.getTextQuery(listener.getParam());
            // 用户输入转为openAi消息对象
            ChatMessageDTO userMessages = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
            if (Objects.equals("text",type) &&  StringUtil.isNotBlank(infoCollectId)){
                String chiefSummaryKey = RobotRedisKeyUtil.getRobotDrugInfoCollectChiefSummaryKey(infoCollectId);
                String chiefSummary= jimRedisService.get(chiefSummaryKey);
                if (StringUtil.isNotBlank(chiefSummary)){
                    String newQuery = String.format(new_query_format,userMessages.getContent(),chiefSummary);
                    userMessages.setContent(newQuery);
                    query = newQuery;
                }
            }

            List<ChatMessageDTO> messages =new ArrayList<>();
            messages.add(userMessages);



            // 上下文
            List<ChatMessageDTO> chatMessageDTOS = getAiChatSessionMessage(processContext, listener);



            // 查询相似病类 001
            CompletableFuture<Map<String, Object>> getDoctorConsultationFuture = getDoctorConsultationQA(userPin,streamChatId,query,interfaceFutureMap);
            // 根据query疾病症状直接抽词 004
            Map<String,Object> parameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                    messages,new ArrayList<>());
            CompletableFuture<Map<String,Object>> getExtractDiseaseSymptomFuture =
                    getOrCall("getExtractDiseaseSymptomFuture",()->algorithmicAtomicInterfaceComponent.getExtractDiseaseSymptom(parameters,3000, gatewayUrl),interfaceFutureMap);



            // 构建专家推荐药品槽位（1、查询相似病类001   2、分别抽药品词002  3、拿药品词调用说明书接口 003 拿到标准的药品通用名列表）
            CompletableFuture<Map<String,Object>> expertDrugSlot =
                    getDoctorConsultationFuture.thenCompose(result001 -> {
                        logger.info("RobotChatbotDrugMedicationSlotComponentFlowNode_Vega.run result001={}",JsonUtil.toJSONString(result001));
                        return callGetDrugNameFutureCompletionStage(result001, processContext,environmentContext);
                    }).thenCompose(result002 -> {
                        return getGenDrugNameFuture(listener,result002, environmentContext, messages, chatMessageDTOS, gatewayUrl);
                    });


            // 构建主搜推荐药品槽位（1、根据query疾病症状直接抽词 004  2、根据1的抽词结果，调用药品说明书接口 003）
            CompletableFuture<Map<String,Object>> mainDrugSlot = getExtractDiseaseSymptomFuture.thenCompose(result002 -> {
                        if (Objects.isNull(result002)){
                            return CompletableFuture.completedFuture(null);
                        }
                        List<String> symptomWords = (List<String>) result002.getOrDefault("symptom_words", new ArrayList<>());
                        List<String> diseaseWords = (List<String>) result002.getOrDefault("disease_words", new ArrayList<>());
                        Set<String>  drugNamesSet =new HashSet<>();
                        if (CollectionUtil.isNotEmpty(symptomWords)){
                            drugNamesSet.addAll(symptomWords);
                        }
                        if (CollectionUtil.isNotEmpty(diseaseWords)){
                            drugNamesSet.addAll(diseaseWords);
                        }
                        List<String> drugNamesList = new ArrayList<>(drugNamesSet);

                        Map<String,Object>  paramMap =new HashMap<>();
                        paramMap.put("drugNameList",drugNamesList);
                return getGenDrugNameFuture(listener,paramMap, environmentContext, messages, chatMessageDTOS, gatewayUrl);
                    });

            Map<String, CompletableFuture<?>> slotFutureMap = new HashMap<>();
            slotFutureMap.put("expertDrug", expertDrugSlot);
            slotFutureMap.put("mainDrug", mainDrugSlot);

            // 3. 并发执行所有槽位
            CompletableFuture<Void> allRequired = CompletableFuture.allOf(
                    slotFutureMap.values().toArray(new CompletableFuture[0])
            );
            allRequired.get(); // 等待所有完成

            Map<String,Object> expertDrugResult = (Map<String, Object>) slotFutureMap.get("expertDrug").get();
            Map<String,Object> mainDrugResult = (Map<String, Object>) slotFutureMap.get("mainDrug").get();
            if (MapUtil.isNotEmpty(expertDrugResult)){
                processContext.putShanHeLLmVariable("SameCase_Medication",expertDrugResult.getOrDefault("genDrugNamesList",new ArrayList<>()));
            }
            if (MapUtil.isNotEmpty(mainDrugResult)){
                processContext.putShanHeLLmVariable("Searched_Medication",mainDrugResult.getOrDefault("genDrugNamesList",new ArrayList<>()));
            }

            logger.info("RobotChatbotDrugMedicationSlotComponentFlowNode_Vega.run expertDrugResult={}",JsonUtil.toJSONString(expertDrugResult));

            logger.info("RobotChatbotDrugMedicationSlotComponentFlowNode_Vega.run mainDrugResult={}",JsonUtil.toJSONString(mainDrugResult));


        }catch (Throwable ex){
            logger.info("RobotChatbotDrugMedicationSlotComponentFlowNode_Vega.run ex",ex);
            result.put("success",false);
        }
        return result;
    }

    @NotNull
    private CompletableFuture<Map<String, Object>> getGenDrugNameFuture(StreamEventSourceListener listener,Map<String, Object> result002, Map<String, Object> environmentContext, List<ChatMessageDTO> messages, List<ChatMessageDTO> chatMessageDTOS, String gatewayUrl) {
        if (Objects.isNull(result002)){
            return CompletableFuture.completedFuture(null);
        }
        List<String> drugNameList = (List<String>) result002.getOrDefault("drugNameList", new ArrayList<>());
        if (CollectionUtil.isEmpty(drugNameList)){
            return CompletableFuture.completedFuture(null);
        }
        String  getDrugSameRequestId = ChatbotSameReqIdUtils.genSameReqId(listener.getStreamChatId(),drugNameList);

        Map<String, Object> getDrugParameters = ChatbotModelParameterBuildUtils.buildDrugInstructionsParameterWithEnvironment(
                environmentContext, messages, chatMessageDTOS,drugNameList,new ArrayList<>(),new ArrayList<>());
        Map<String, Object> drugInstructions = algorithmicAtomicInterfaceComponent.getDrugInstructions(getDrugParameters, 2000, gatewayUrl,getDrugSameRequestId);
        if (Objects.isNull(drugInstructions)){
            return CompletableFuture.completedFuture(null);
        }
        JSONArray knowledge = (JSONArray) drugInstructions.get("knowledge");
        if (knowledge==null || knowledge.isEmpty()){
            return CompletableFuture.completedFuture(null);
        }

        Set<String> genDrugNames = IntStream.range(0, knowledge.size())
                .mapToObj(knowledge::getJSONObject)
                .filter(Objects::nonNull)
                .map(obj -> obj.getJSONArray("drugs"))
                .filter(drugsArray -> drugsArray != null && !drugsArray.isEmpty())
                .flatMap(drugsArray -> IntStream.range(0, drugsArray.size())
                        .mapToObj(drugsArray::getJSONObject)
                        .filter(Objects::nonNull)
                        .map(drugObj -> {
                            JSONObject insObj = drugObj.getJSONObject("ins");
                            return insObj != null ? insObj.getString("通用名称") : null;
                        })
                        .filter(StringUtil::isNotBlank)
                )
                .collect(Collectors.toSet());

        // 构造最终结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("genDrugNamesList", genDrugNames);
        return CompletableFuture.completedFuture(resultMap);
    }


    private CompletionStage<Map<String,Object>> callGetDrugNameFutureCompletionStage(Map<String, Object> result001, ChatbotFlowProcessContext processContext,Map<String,Object>  environmentContext) {
        if (Objects.isNull(result001)){
            return CompletableFuture.completedFuture(null);
        }
        List<Map<String,Object>> searchList= (List<Map<String, Object>>) result001.getOrDefault("searchList",new ArrayList<>());
        if (CollectionUtil.isEmpty(searchList)){
            return CompletableFuture.completedFuture(null);
        }
        List<String>  diagIdList =new ArrayList<>();
        List<String>  suggestionList =new ArrayList<>();
        for (Map<String, Object> map : searchList) {
            String diagId= (String) map.getOrDefault("diagId",null);
            String suggestion= (String) map.getOrDefault("suggestion",null);
            if (StringUtil.isNotBlank(diagId)){
                diagIdList.add(diagId);
            }
            if (StringUtil.isNotBlank(suggestion)){
                suggestionList.add(suggestion);
            }
        }
        if(CollectionUtil.isNotEmpty(diagIdList)){
            processContext.putChatKeyWords("consultation_ids",diagIdList);
        }
        if (CollectionUtil.isEmpty(suggestionList)){
            return CompletableFuture.completedFuture(null);
        }
        logger.info("RobotChatbotDrugMedicationSlotComponentFlowNode_Vega.run suggestionList={}",JsonUtil.toJSONString(suggestionList));
        return callGetDrugNameFuture(suggestionList,environmentContext);
    }



    private CompletableFuture<Map<String, Object>> callGetDrugNameFuture(List<String> suggestionList,Map<String,Object>  environmentContext) {
         if (CollectionUtil.isEmpty(suggestionList)){
             return CompletableFuture.completedFuture(null);
         }
         String gatewayUrl = (String) environmentContext.get("gatewayUrl");
         List<CompletableFuture<Map<String, Object>>> futures = new ArrayList<>();
         for (String s : suggestionList) {
             ChatMessageDTO userMessages = new ChatMessageDTO();
             userMessages.setRole("user");
             userMessages.setContent(s);
             Map<String, Object> getDrugNamesParameters = ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(
                     environmentContext, Collections.singletonList(userMessages), new ArrayList<>());
            CompletableFuture<Map<String, Object>> future = CompletableFuture.supplyAsync(() -> {
                return algorithmicAtomicInterfaceComponent.extractDrugNameList(getDrugNamesParameters, 2000, gatewayUrl,null);
            },aiStreamChatBusinessTTLThreadPoolTaskExecutor);
            futures.add(future);
         }
         return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .thenApply(v -> {
                    Set<String> resultList = new HashSet<>();
                    for (CompletableFuture<Map<String, Object>> future : futures) {
                        try {
                            Map<String, Object> map = future.get();
                            if (MapUtil.isEmpty(map)){
                                continue;
                            }
                            List<String> drugNameList = (List<String>) map.getOrDefault("drug_name_list", new ArrayList<>());
                            if (CollectionUtil.isEmpty(drugNameList)){
                                continue;
                            }
                            resultList.addAll(drugNameList);
                        } catch (Exception e) {
                            logger.error("RobotChatbotDrugMedicationSlotComponentFlowNode_Vega.callGetDrugNameFuture ex",e);
                        }
                    }

                    return Collections.singletonMap("drugNameList", new ArrayList<>(resultList));
                });
    }


    /**
     * 获取名医问答QA
     * @param userPin
     * @param streamChatId
     * @param query
     * @return
     */
    private  CompletableFuture<Map<String, Object>> getDoctorConsultationQA(String userPin, String streamChatId,String query,Map<String, CompletableFuture<?>> interfaceFutureMap) {
        if (StringUtil.isBlank(query)){
            return  CompletableFuture.completedFuture(null);
        }
        Map<String,Object> authParam =new HashMap<>();
        authParam.put("querySentence", query);
        authParam.put("pageNo", 1);
        authParam.put("pageSize", 3);
        authParam.put("pin", userPin);
        authParam.put("logId", streamChatId);

        CompletableFuture<Map<String,Object>> diagChatDwFuture =
                getOrCall("getDoctorConsultationFuture",()->algorithmicAtomicInterfaceComponent.getDoctorConsultationQAListData("diag_chat_dw", authParam),interfaceFutureMap);
        // 如果你确定返回的是Map<String, Object>，可以强转或泛型
        return diagChatDwFuture;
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



    public <T> CompletableFuture<T> getOrCall(String code, Supplier<T> supplier,Map<String, CompletableFuture<?>> interfaceFutureMap) {
        return (CompletableFuture<T>) interfaceFutureMap.computeIfAbsent(code, k -> asyncCall(supplier));
    }


    public <T> CompletableFuture<T> asyncCall(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, aiStreamChatBusinessTTLThreadPoolTaskExecutor);
    }

}

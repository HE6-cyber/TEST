package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow.component;

import cn.hutool.core.map.MapUtil;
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
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * @ClassName RobotChatbotDrugContentsInfoSlotComponentFlowNode_Vega
 * @Author gaoyanguo3
 * @Description  药品QA 说明书槽位
 * @Date 09:55 2025/9/2
 **/
public class RobotChatbotDrugQAContentsInfoSlotComponentFlowNode_Vega extends SingletonScript {



    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;
    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;
    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;
    @Autowired
    private JimRedisService jimRedisService;

    private static final String  new_query_format = "您的这个问题我的回复是“%s”；我之前问题是%s";





    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotDrugQAContentsInfoSlotComponentFlowNode_Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            JSONObject customBizData = listener.getVariable("customBiz",JSONObject.class);
            String  intent = listener.getVariable("chatBotIntent",String.class);
            String  subcommand = listener.getVariable("chatBotSubcommand",String.class);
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


            // 构建drug_qa_contents

            // query+history抽词 005
            Map<String,Object> getDrugNamesParameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                    messages,chatMessageDTOS);
            String  sameRequestId = ChatbotSameReqIdUtils.genSameReqId(streamChatId,"extractDrugName");

            CompletableFuture<Map<String,Object>> getDrugNamesFuture =
                    getOrCall("getDrugNamesFuture",()->algorithmicAtomicInterfaceComponent.extractDrugNameList(getDrugNamesParameters,2000, gatewayUrl,sameRequestId),interfaceFutureMap);

            // 调用药学意图 007
            Map<String,Object> getDrugIntentParameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                    messages,chatMessageDTOS);
            String  getDrugIntentSameRequestId = ChatbotSameReqIdUtils.genSameReqId(streamChatId,"drugIntent");
            CompletableFuture<Map<String,Object>> getDrugIntentFuture =
                    getOrCall("getDrugIntentFuture",()->algorithmicAtomicInterfaceComponent.getDrugIntent(getDrugIntentParameters,2000, gatewayUrl,getDrugIntentSameRequestId),interfaceFutureMap);

            // query改写
            Map<String,Object> getRewriteParameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                    messages,chatMessageDTOS);
            String finalQuery = query;
            CompletableFuture<Map<String,Object>> getRewriteFuture =
                    getOrCall("getRewriteFuture",()->{
                        if (StringUtil.isBlank(finalQuery)){
                            return new HashMap<>();
                        }
                        return algorithmicAtomicInterfaceComponent.getQueryRewriteList(getRewriteParameters,2000, gatewayUrl);
                    },interfaceFutureMap);


            Map<String, CompletableFuture<?>> slotFutureMap = new HashMap<>();
            slotFutureMap.put("getDrugNamesFuture", getDrugNamesFuture);
            slotFutureMap.put("getDrugIntentFuture", getDrugIntentFuture);
            slotFutureMap.put("getRewriteFuture", getRewriteFuture);



            // 3. 并发执行所有槽位
            CompletableFuture<Void> allRequired = CompletableFuture.allOf(
                    slotFutureMap.values().toArray(new CompletableFuture[0])
            );
            allRequired.get(); // 等待所有完成
            Map<String,Object> getDrugNamesMap = (Map<String, Object>) slotFutureMap.get("getDrugNamesFuture").get();
            Map<String,Object> getDrugIntentMap = (Map<String, Object>) slotFutureMap.get("getDrugIntentFuture").get();
            Map<String,Object> getRewriteMap = (Map<String, Object>) slotFutureMap.get("getRewriteFuture").get();



            List<String> drugNames = (List<String>) getDrugNamesMap.getOrDefault("drug_name_list",new ArrayList<>());
            String  drugIntent = (String) getDrugIntentMap.getOrDefault("intent",new ArrayList<>());
            List<String> rewriteQueryList = (List<String>) getRewriteMap.getOrDefault("query_rewrite_list",new ArrayList<>());
            String rewriteQuery = null;
            if (CollectionUtil.isNotEmpty(rewriteQueryList)){
                rewriteQuery = rewriteQueryList.get(0);
            }
            if (CollectionUtil.isEmpty(drugNames)){
                logger.info("RobotChatbotDrugQAContentsInfoSlotComponentFlowNode_Vega.run drugNames为空");
                return result;
            }

            String  getDrugSameRequestId = ChatbotSameReqIdUtils.genSameReqId(listener.getStreamChatId(),drugNames);
            // 检索药品
            Map<String, Object> getDrugParameters = ChatbotModelParameterBuildUtils.buildDrugInstructionsParameterWithEnvironment(
                    environmentContext, messages, chatMessageDTOS,drugNames,new ArrayList<>(),new ArrayList<>());
            Map<String, Object> drugInstructions = algorithmicAtomicInterfaceComponent.getDrugInstructions(getDrugParameters, 2000, gatewayUrl,getDrugSameRequestId);

           String drugQAQuery = StringUtil.isBlank(rewriteQuery)?query:rewriteQuery;
            if (MapUtil.isEmpty(drugInstructions)){
                logger.info("RobotChatbotDrugQAContentsInfoSlotComponentFlowNode_Vega.run drugInstructions为空");
                return result;
            }

            // 查询drugQA
            Map<String, Object> getDrugQaParameters = ChatbotModelParameterBuildUtils.buildDrugQAParameterWithEnvironment(
                    environmentContext, messages, chatMessageDTOS,drugNames,Collections.singletonList(drugIntent),drugInstructions,drugQAQuery);
            Map<String, Object>  drugQa = algorithmicAtomicInterfaceComponent.getDrugQaList(getDrugQaParameters, 2000, gatewayUrl);

            List<Map<String,Object>> l_drug_qa_resultMap = (List<Map<String, Object>>) drugQa.getOrDefault("l_drug_qa_result",new ArrayList<>());
            // 拼接drugQa
            Map<String, Object> getDrugQaKnowledgeParameters = ChatbotModelParameterBuildUtils.buildDrugQAKnowledgeParameterWithEnvironment(
                    environmentContext, messages, chatMessageDTOS,l_drug_qa_resultMap);

            Map<String, Object>  drugQaKnowledge = algorithmicAtomicInterfaceComponent.getRetrievalDrugQAKnowledge(getDrugQaKnowledgeParameters, 2000, gatewayUrl);



            if (MapUtil.isEmpty(drugQaKnowledge)){
                return result;
            }

            List<JSONObject> knowledgeList = (List<JSONObject>) drugQaKnowledge.getOrDefault("knowledge_list", new ArrayList<>());
            if (CollectionUtil.isEmpty(knowledgeList)){
                return result;
            }


            StringBuilder builder =new StringBuilder();
            for (int i = 0; i < knowledgeList.size(); i++) {
                JSONObject jsonObject = knowledgeList.get(i);
                builder.append("[").append(i+1).append("]");
                String  knowledgeBody = jsonObject.getString("body");
                builder.append(knowledgeBody);
            }

            String drugQaKnowledgeContent = builder.toString();

            logger.info("RobotChatbotDrugQAContentsInfoSlotComponentFlowNode_Vega.run drugQaKnowledgeContent={}",drugQaKnowledgeContent);

            if (StringUtil.isNotBlank(drugQaKnowledgeContent)){
                String robotDrugQAContentSlotKey = RobotRedisKeyUtil.getRobotDrugQAContentSlotKey(listener.getStreamChatId());
                jimRedisService.setEx(robotDrugQAContentSlotKey,drugQaKnowledgeContent,30, TimeUnit.MINUTES);
            }

        }catch (Throwable ex){
            logger.info("RobotChatbotDrugQAContentsInfoSlotComponentFlowNode_Vega.run ex",ex);
            result.put("success",false);
        }
        return result;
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

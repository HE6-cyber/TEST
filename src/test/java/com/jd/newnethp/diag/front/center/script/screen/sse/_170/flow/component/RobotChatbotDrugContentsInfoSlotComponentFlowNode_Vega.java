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
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @ClassName RobotChatbotDrugContentsInfoSlotComponentFlowNode_Vega
 * @Author gaoyanguo3
 * @Description  药品说明书槽位
 * @Date 09:55 2025/9/2
 **/
public class RobotChatbotDrugContentsInfoSlotComponentFlowNode_Vega extends SingletonScript {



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
        logger.info("RobotChatbotDrugContentsInfoSlotComponentFlowNode_Vega.run binding={}", JsonUtil.toJSONString(binding));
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

            ChatbotStreamQueryParam query = listener.getParam().getQuery();
            String  type = query.getType();

            String  userPin = listener.getScreenItemInfo().getPin();
            String  streamChatId = listener.getStreamChatId();
            Map<String, CompletableFuture<?>> interfaceFutureMap = new ConcurrentHashMap<>();

            // 用户输入转为openAi消息对象
            ChatMessageDTO userMessages = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
            if (Objects.equals("text",type) &&  StringUtil.isNotBlank(infoCollectId)){
                String chiefSummaryKey = RobotRedisKeyUtil.getRobotDrugInfoCollectChiefSummaryKey(infoCollectId);
                String chiefSummary= jimRedisService.get(chiefSummaryKey);
                if (StringUtil.isNotBlank(chiefSummary)){
                    String newQuery = String.format(new_query_format,userMessages.getContent(),chiefSummary);
                    userMessages.setContent(newQuery);
                }
            }

            List<ChatMessageDTO> messages =new ArrayList<>();
            messages.add(userMessages);

            // 上下文
            List<ChatMessageDTO> chatMessageDTOS = getAiChatSessionMessage(processContext, listener);


            // 构建drug_contents 药学知识槽位 (0: 调用药学意图 007。1、query+history抽词 005  2、根据1的抽词结果，调用药品说明书接口 003  3、调用知识拼接接口获取说明书 006  备注：步骤0和1可以并行)


            // query+history抽词 005
            String  getDrugNameSameRequestId = ChatbotSameReqIdUtils.genSameReqId(streamChatId,"extractDrugName");
            Map<String,Object> getDrugNamesParameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                    messages,chatMessageDTOS);

            CompletableFuture<Map<String,Object>> getDrugNamesFuture =
                    getOrCall("getDrugNamesFuture",()->algorithmicAtomicInterfaceComponent.extractDrugNameList(getDrugNamesParameters,3000, gatewayUrl,getDrugNameSameRequestId),interfaceFutureMap);

            // 调用药学意图 007
            String  getDrugIntentSameRequestId = ChatbotSameReqIdUtils.genSameReqId(streamChatId,"drugIntent");
            Map<String,Object> getDrugIntentParameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                    messages,chatMessageDTOS);
            CompletableFuture<Map<String,Object>> getDrugIntentFuture =
                    getOrCall("getDrugIntentFuture",()->algorithmicAtomicInterfaceComponent.getDrugIntent(getDrugIntentParameters,3000, gatewayUrl,getDrugIntentSameRequestId),interfaceFutureMap);

            // 商品抽词
            Map<String,Object> getProductParameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                    messages,new ArrayList<>());
            CompletableFuture<Map<String,Object>> getProductFuture =
                    getOrCall("getProductFuture",()->algorithmicAtomicInterfaceComponent.getExtractProduct(getProductParameters,2000, gatewayUrl),interfaceFutureMap);


            Map<String, CompletableFuture<?>> slotFutureMap = new HashMap<>();
            slotFutureMap.put("getDrugNamesFuture", getDrugNamesFuture);
            slotFutureMap.put("getDrugIntentFuture", getDrugIntentFuture);
            slotFutureMap.put("getProductFuture", getProductFuture);


            // 3. 并发执行所有槽位
            CompletableFuture<Void> allRequired = CompletableFuture.allOf(
                    slotFutureMap.values().toArray(new CompletableFuture[0])
            );
            allRequired.get(); // 等待所有完成
            Map<String,Object> getDrugNamesMap = (Map<String, Object>) slotFutureMap.get("getDrugNamesFuture").get();

            Map<String,Object> getDrugIntentMap = (Map<String, Object>) slotFutureMap.get("getDrugIntentFuture").get();

            Map<String,Object> getProductMap = (Map<String, Object>) slotFutureMap.get("getProductFuture").get();

            List<String> drugNames = (List<String>) getDrugNamesMap.getOrDefault("drug_name_list",new ArrayList<>());


            List<String> health_products = (List<String>) getProductMap.getOrDefault("health_products",new ArrayList<>());
            if (CollectionUtil.isNotEmpty(health_products)){
                processContext.putChatKeyWords("health_products",health_products);
            }

            String  drugIntent = (String) getDrugIntentMap.getOrDefault("intent",new ArrayList<>());
            if (CollectionUtil.isEmpty(drugNames)){
                logger.info("RobotChatbotDrugContentsInfoSlotComponentFlowNode_Vega.run drugNames为空");
                return result;
            }

            // 检索药品
            String  drugSkuId = processContext.getCompResult("drugSkuId", String.class);
            List<String> uniqDrugNames =new ArrayList<>(drugNames);
            List<String> skuIdList =new ArrayList<>();
            if (StringUtil.isNotBlank(drugSkuId)){
                skuIdList.add(drugSkuId);
                uniqDrugNames.add(drugSkuId);
            }

            String  getDrugSameRequestId = ChatbotSameReqIdUtils.genSameReqId(streamChatId,uniqDrugNames);
            Map<String, Object> getDrugParameters = ChatbotModelParameterBuildUtils.buildDrugInstructionsParameterWithEnvironment(
                    environmentContext, messages, chatMessageDTOS,drugNames,new ArrayList<>(),skuIdList);
            Map<String, Object> drugInstructions = algorithmicAtomicInterfaceComponent.getDrugInstructions(getDrugParameters, 3000, gatewayUrl,getDrugSameRequestId);




            Map<String,Object> tagsMap =new HashMap<>();
            tagsMap.put("tag",drugIntent);
            tagsMap.put("drug_ins_co",new ArrayList<>());

            List<Map<String,Object>> knowledge = (List<Map<String, Object>>) drugInstructions.getOrDefault("knowledge", new ArrayList<>());
            if (CollectionUtil.isEmpty(knowledge)){
                logger.info("RobotChatbotDrugContentsInfoSlotComponentFlowNode_Vega.run knowledge为空");
                return result;
            }
            JSONArray knowledgeInfoList = (JSONArray) drugInstructions.get("knowledge");

            Set<String> genDrugNames = IntStream.range(0, knowledgeInfoList.size())
                    .mapToObj(knowledgeInfoList::getJSONObject)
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
            if (CollectionUtil.isNotEmpty(genDrugNames)){
                List<String>  genDrugNamesList = new ArrayList<>(genDrugNames);
                processContext.putChatKeyWords("eq_drug_generic_name",genDrugNamesList);
            }


            Map<String,Object>   prompt_config =new HashMap<>();
            prompt_config.put("tag_recall_num",5);
            prompt_config.put("support_gn_cnt",5);
            prompt_config.put("support_knonw_type",Arrays.asList("tag_ins_ans","tag_ans"));

            Map<String, Object> getDrugKnowledgeParameters = ChatbotModelParameterBuildUtils.buildDrugKnowledgeParameterWithEnvironment(
                    environmentContext, messages, chatMessageDTOS,drugNames,Collections.singletonList(tagsMap),knowledge,prompt_config);

            Map<String, Object> drugKnowledge = algorithmicAtomicInterfaceComponent.getRetrievalDrugKnowledge(getDrugKnowledgeParameters, 2000, gatewayUrl);

            if (MapUtil.isEmpty(drugKnowledge)){
                logger.info("RobotChatbotDrugContentsInfoSlotComponentFlowNode_Vega.run drugKnowledge为空");
                return result;
            }

            List<JSONObject> knowledgeList = (List<JSONObject>) drugKnowledge.getOrDefault("knowledge_list", new ArrayList<>());
            if (CollectionUtil.isEmpty(knowledgeList)){
                logger.info("RobotChatbotDrugContentsInfoSlotComponentFlowNode_Vega.run knowledgeList为空");
                return result;
            }

            StringBuilder builder =new StringBuilder();
            int size = knowledgeList.size();
            for (int i = 0; i <size ; i++) {
                JSONObject jsonObject = knowledgeList.get(i);
                if (size>1){
                    builder.append("[").append(i+1).append("]").append("\n\n");
                }else {
                    builder.append("\n\n");
                }
                String  knowledgeBody = jsonObject.getString("body");
                builder.append(knowledgeBody);
            }

            String drugKnowledgeContent = builder.toString();

            logger.info("RobotChatbotDrugContentsInfoSlotComponentFlowNode_Vega.run drugKnowledgeContent={}",drugKnowledgeContent);
            if (StringUtil.isNotBlank(drugKnowledgeContent)){
                String robotDrugCombinationContentSlotKey = RobotRedisKeyUtil.getRobotDrugContentSlotKey(listener.getStreamChatId());
                jimRedisService.setEx(robotDrugCombinationContentSlotKey,drugKnowledgeContent,30, TimeUnit.MINUTES);
            }
        }catch (Throwable ex){
            logger.info("RobotChatbotDrugContentsInfoSlotComponentFlowNode_Vega.run ex",ex);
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

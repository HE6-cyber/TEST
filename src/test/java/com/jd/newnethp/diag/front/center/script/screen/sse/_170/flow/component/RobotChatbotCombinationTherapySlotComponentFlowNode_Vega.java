package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow.component;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.product.export.dto.DpgInfoDetailDTO;
import com.jd.medicine.product.export.param.DpgDetailInfoQueryParam;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicAtomicInterfaceComponent;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @ClassName RobotChatbotCombinationTherapySlotComponentFlowNode_Vega
 * @Author gaoyanguo3
 * @Description 联合用药槽位数据-query+history抽药品词，拿药品词查询药品说明书换取标准的通用名， 用通用名查询药品库
 *
 * 槽位：{{Drugcombination}}，将药品抽词到的所有药品词分别当作主品，查询药品库接口，返回联合用药数据list后，
 * 将【主品+疾病标签】分别传进槽位。例如“感冒灵颗粒的联合用药疾病标签：感冒、发热；阿莫西林的联合用药疾病标签：消炎、呼吸道感染”
 * @Date 09:55 2025/9/2
 **/
public class RobotChatbotCombinationTherapySlotComponentFlowNode_Vega extends SingletonScript {


    private static final String  drugCombinationLabelPrefix = "可以和%s联合使用的药品的症状或疾病标签为“%s”。";


    private static final String  drugCombinationPrefix = "%s的联合用药：%s和%s可以联合使用的症状或疾病标签为“%s”，作用效果或联用理由是“%s”。";


    @Autowired
    private AiChatMemoryServiceClientComponent aiChatMemoryServiceClientComponent;
    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;
    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;
    @Autowired
    private SkuStockServiceRpc skuStockServiceRpc;
    @Autowired
    private JimRedisService jimRedisService;



    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotCombinationTherapySlotComponentFlowNode_Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            Map<String,Object>  environmentContext = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            String gatewayUrl = (String) environmentContext.get("gatewayUrl");

            String  userPin = listener.getScreenItemInfo().getPin();
            String  streamChatId = listener.getStreamChatId();

            // 用户输入转为openAi消息对象
            ChatMessageDTO userMessages = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());
            List<ChatMessageDTO> messages =new ArrayList<>();
            messages.add(userMessages);

            // 上下文
            List<ChatMessageDTO> chatMessageDTOS = getAiChatSessionMessage(processContext, listener);


            // query+history抽词 005
            Map<String,Object> getDrugNamesParameters= ChatbotModelParameterBuildUtils.buildModelParameterWithEnvironment(environmentContext,
                    messages,chatMessageDTOS);

            String  sameRequestId = ChatbotSameReqIdUtils.genSameReqId(streamChatId,"extractDrugName");

            Map<String, Object> getDrugNamesMap = algorithmicAtomicInterfaceComponent.extractDrugNameList(getDrugNamesParameters, 3000, gatewayUrl,sameRequestId);
            List<String> drugNameList = (List<String>) getDrugNamesMap.getOrDefault("drug_name_list", new ArrayList<>());
            if (CollectionUtil.isEmpty(drugNameList)){
                logger.info("RobotChatbotCombinationTherapySlotComponentFlowNode_Vega.run  没有提取到药品信息");
                return result;
            }
            String  getDrugSameRequestId = ChatbotSameReqIdUtils.genSameReqId(streamChatId,drugNameList);
            // 检索药品
            Map<String, Object> getDrugParameters = ChatbotModelParameterBuildUtils.buildDrugInstructionsParameterWithEnvironment(
                    environmentContext, messages, chatMessageDTOS,drugNameList,new ArrayList<>(),new ArrayList<>());
            Map<String, Object> drugInstructions = algorithmicAtomicInterfaceComponent.getDrugInstructions(getDrugParameters, 3000, gatewayUrl,getDrugSameRequestId);

            JSONArray knowledge = (JSONArray) drugInstructions.get("knowledge");
            if (knowledge==null || knowledge.isEmpty()){
                logger.info("RobotChatbotCombinationTherapySlotComponentFlowNode_Vega.run  没有提取到药品通用名信息 knowledge为空");
                return result;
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
            if (CollectionUtil.isEmpty(genDrugNames)){
                logger.info("RobotChatbotCombinationTherapySlotComponentFlowNode_Vega.run  没有提取到药品通用名信息 药品通用名为空");
                return result;
            }

            logger.info("RobotChatbotCombinationTherapySlotComponentFlowNode_Vega.run genDrugNames={}",JsonUtil.toJSONString(genDrugNames));

            // 使用 Map 保存药品名和对应的 Future
            Map<String, CompletableFuture<List<DpgInfoDetailDTO>>> futureMap = new HashMap<>();

            for (String s : genDrugNames) {
                final String drugName = s; // 局部 final 变量
                CompletableFuture<List<DpgInfoDetailDTO>> future = CompletableFuture.supplyAsync(() -> {
                    return getDpgInfoDetailDTOS(drugName);
                }, aiStreamChatBusinessTTLThreadPoolTaskExecutor);
                futureMap.put(s, future);
            }
            // Drugcombination 槽位
            //
            StringBuilder joiner =new StringBuilder();
            // drug_combination_label 槽位
            StringBuilder drug_combination_label =new StringBuilder();


            // 等待所有任务完成，并收集结果
            int i = 1;
            int label_i =1;
            int drug_combination_max =3;
            String  diseaseFinalTags = "";
            for (Map.Entry<String, CompletableFuture<List<DpgInfoDetailDTO>>> entry : futureMap.entrySet()) {
                // 可以加异常处理
                try {
                    String genDrugName = entry.getKey();
                    List<DpgInfoDetailDTO> dpgInfoDetailDTOS = entry.getValue().get(1, TimeUnit.SECONDS);
                    if (CollectionUtil.isEmpty(dpgInfoDetailDTOS)){
                        continue;
                    }
                    Set<String> unionSet =new HashSet<>();
                    int localLabel_i = 1; // 每个主品内部的计数器
                    for (DpgInfoDetailDTO a : dpgInfoDetailDTOS) {
                        if (!Objects.equals(a.getMainGenericName(),genDrugName)){
                            continue;
                        }
                        // 副品的通用名
                        String matchGenericName = a.getMatchGenericName();

                        String diseaseName = a.getDiseaseName();

                        String tags = "";
                        if (StringUtil.isNotBlank(diseaseName)){
                            Set<String> diseaseSet = Arrays.stream(diseaseName.split("[,，;；]")).map(String::trim).collect(Collectors.toSet());
                            if (CollectionUtil.isNotEmpty(diseaseSet)){
                                tags = diseaseSet.stream().collect(Collectors.joining("、"));
                                unionSet.addAll(diseaseSet);
                            }
                        }

                        if (localLabel_i<=drug_combination_max){
                            // 药师点评价
                            String pharmacistReview = a.getPharmacistReview();
                            if (StringUtil.isBlank(diseaseName) && StringUtil.isBlank(pharmacistReview)){
                                continue;
                            }
                            String  pharmacistReviewTags ="";
                            if (StringUtil.isNotBlank(pharmacistReview)){
                                Set<String> pharmacistReviewSet = Arrays.stream(pharmacistReview.split("[,，;；]")).map(String::trim).collect(Collectors.toSet());
                                if (CollectionUtil.isNotEmpty(pharmacistReviewSet)){
                                    pharmacistReviewTags = pharmacistReviewSet.stream().collect(Collectors.joining(","));
                                }
                            }
                            String  diseaseTagsInfo  = String.format(drugCombinationPrefix,genDrugName,genDrugName,matchGenericName,tags,pharmacistReviewTags);
                            joiner.append("[").append(label_i).append("]").append(diseaseTagsInfo).append("\n\n");
                            label_i++;
                            localLabel_i++;
                        }
                    }
                    if (CollectionUtil.isNotEmpty(unionSet)){
                        diseaseFinalTags = unionSet.stream().collect(Collectors.joining(","));
                        String  diseaseTags  = String.format(drugCombinationLabelPrefix,genDrugName,diseaseFinalTags);
                        drug_combination_label.append("[").append(i).append("]").append(diseaseTags).append("\n\n");
                        i++;
                    }
                } catch (Exception e) {
                   logger.error("RobotChatbotCombinationTherapySlotComponentFlowNode_Vega.run handler ex",e);
                }
            }
            String  drugCombinationSlot = joiner.toString();

            String  drugCombinationLabelSlot = drug_combination_label.toString();

            logger.info("RobotChatbotCombinationTherapySlotComponentFlowNode_Vega.run drugCombinationSlot={}",drugCombinationSlot);
            if (StringUtil.isNotBlank(drugCombinationSlot)){
                String robotDrugCombinationContentSlotKey = RobotRedisKeyUtil.getRobotDrugCombinationContentSlotKey(listener.getStreamChatId());
                jimRedisService.setEx(robotDrugCombinationContentSlotKey,drugCombinationSlot,30,TimeUnit.MINUTES);
            }

            logger.info("RobotChatbotCombinationTherapySlotComponentFlowNode_Vega.run drugCombinationLabelSlot={}",drugCombinationLabelSlot);
            if (StringUtil.isNotBlank(drugCombinationLabelSlot)){
                String robotDrugCombinationLabelContentSlotKey = RobotRedisKeyUtil.getRobotDrugCombinationLabelContentSlotKey(listener.getStreamChatId());
                jimRedisService.setEx(robotDrugCombinationLabelContentSlotKey,drugCombinationLabelSlot,30,TimeUnit.MINUTES);
            }

        }catch (Throwable ex){
            logger.info("RobotChatbotCombinationTherapySlotComponentFlowNode_Vega.run ex",ex);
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


    /**
     * 查询联合用药
     * @param drugGenericName
     * @return
     */
    @NotNull
    private List<DpgInfoDetailDTO> getDpgInfoDetailDTOS(String drugGenericName) {
        // 查询联合用药
        DpgDetailInfoQueryParam dpgDetailInfoQueryParam = new DpgDetailInfoQueryParam();
        dpgDetailInfoQueryParam.setGenericName(drugGenericName);
        List<DpgInfoDetailDTO> dpgInfoDetailDTOS = skuStockServiceRpc.queryDpgDetailInfo(dpgDetailInfoQueryParam);
        if (CollectionUtil.isEmpty(dpgInfoDetailDTOS)){
            dpgInfoDetailDTOS =new ArrayList<>();
        }
        return dpgInfoDetailDTOS;
    }



    public <T> CompletableFuture<T> getOrCall(String code, Supplier<T> supplier,Map<String, CompletableFuture<?>> interfaceFutureMap) {
        return (CompletableFuture<T>) interfaceFutureMap.computeIfAbsent(code, k -> asyncCall(supplier));
    }


    public <T> CompletableFuture<T> asyncCall(Supplier<T> supplier) {
        return CompletableFuture.supplyAsync(supplier, aiStreamChatBusinessTTLThreadPoolTaskExecutor);
    }

}

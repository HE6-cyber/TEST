package com.jd.newnethp.diag.front.center.script.screen.sse._170.flow;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.product.export.dto.DpgInfoDetailDTO;
import com.jd.medicine.product.export.param.DpgDetailInfoQueryParam;
import com.jd.newnethp.cps.center.export.dto.recommend.CombineDrugQueryDTO;
import com.jd.newnethp.cps.center.export.dto.recommend.RecommendDpgDrugAggregationDTO;
import com.jd.newnethp.cps.center.export.dto.recommend.RecommendDpgDrugDTO;
import com.jd.newnethp.cps.center.export.dto.recommend.RecommendDrugPharmacistDTO;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.PharmacistDrugSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ShanHeAgentStreamChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiShanHeBigModelServiceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotLlmJsonRepairUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotModelParameterBuildUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/**
 * @ClassName RobotChatbotAgentParallelRouterFlowNode_170Vega
 * @Author gaoyanguo3
 * @Description 170 联合用药 副agent
 * 逻辑： 从
 * @Date 23:57 2025/7/15
 **/
public class RobotChatbotCombinationTherapyAgentFlowNode_170Vega extends SingletonScript {

    @Autowired
    private AiShanHeBigModelServiceComponent aiShanHeBigModelServiceComponent;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private PharmacistDrugSearchRpc pharmacistDrugSearchRpc;

    /**
     * 联合用药套组
     */
    @Autowired
    private SkuStockServiceRpc skuStockServiceRpc;

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    private static final List<String> CAN_INVOKE_INTENT_LIST = new ArrayList<>();

    private static final List<String>  CAN_INVOKE_INTENT_PREFIX_LIST = new ArrayList<>();

    private static final String  drugCombinationContentsPrefix = "[%s]%s的联合用药：%s和%s可以联合使用的症状或疾病标签为“%s”，作用效果或联用理由是“%s”\n\n";

    static {
        CAN_INVOKE_INTENT_PREFIX_LIST.add("product_info_consult_合理用药");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        result.put("isFinish",false);
        StreamEventSourceListener listener= (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            Map<String,Object> environmentInfo = processContext.get(RobotConstants.ENVIRONMENT_CONTEXT_KEY);
            Map<String, Object> shanHeVariable = processContext.get(RobotConstants.SHAN_HE_VARIABLE);
            Map<String,Object> intentMap = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
            String  intentSubcommand;
            String  intent;
            String subcommand;
            String userOriginIntent = listener.getVariable("userOriginIntent", String.class);
            if (Objects.equals(userOriginIntent,"1")){
                intent = listener.getVariable("chatBotIntent",String.class);
                subcommand = listener.getVariable("chatBotSubcommand",String.class);
            } else {
                intent = (String) intentMap.getOrDefault("intent",null);
                subcommand = (String) intentMap.getOrDefault("subcommand",null);
            }
            if (!StringUtil.hasBlank(intent,subcommand)){
                intentSubcommand = intent+"_"+subcommand;
            } else {
                intentSubcommand = null;
            }
            if (StringUtil.isBlank(intentSubcommand)){
                result.put("success",false);
                return result;
            }
            boolean prefixMatch = CAN_INVOKE_INTENT_PREFIX_LIST.stream()
                    .anyMatch(intentSubcommand::startsWith);
            boolean canInvoke = prefixMatch || CAN_INVOKE_INTENT_LIST.contains(intentSubcommand);

            logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega.run intentSubcommand={},canInvoke={} ",intentSubcommand,canInvoke);
            if (!canInvoke){
                result.put("success",true);
                result.put("skip",true);
                return result;
            }
            String streamTextResult = processContext.getCompResult(RobotConstants.STREAM_MODEL_TEXT_RESULT, String.class);
            if (StringUtil.isBlank(streamTextResult)){
                result.put("success",true);
                result.put("skip",true);
                return result;
            }

            String firstRoundsInfoCollectEnd = listener.getVariable("firstRoundsInfoCollectEnd", String.class);
            if (Objects.equals(firstRoundsInfoCollectEnd,"1")){
                logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega.run 信息采集首轮次结束,拦截该节点执行");
                result.put("success",true);
                result.put("skip",true);
                return result;
            }


            // 获取联合用药前一agent输出的药品和疾病
            List<JSONObject> drugCombinationSlotList = processContext.getCompResult("drugCombinationLabelResult", List.class);
            // 根据药品通用名和疾病获取top3的子品
//            Map<String, List<JSONObject>> drugDetailInfoMap = getTop3DrugDetailInfo(drugCombinationSlotList, screenItemInfo.getPin());
            Map<String, List<JSONObject>> drugDetailInfoMap = getTop3DrugDetailInfoTemp(drugCombinationSlotList, screenItemInfo.getPin());
            logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->run drugDetailInfoMap={}", JsonUtil.toJSONString(drugDetailInfoMap));
            String drugCombinationContents = null;
            if (MapUtils.isNotEmpty(drugDetailInfoMap)) {
                Map<String, Object> map = new HashMap<>();
                map.put("drug_combination_top3_match", drugDetailInfoMap);
                processContext.putChatKeyWords(map);
                StringBuilder joiner =new StringBuilder();
                int index = 1;
                for (Map.Entry<String, List<JSONObject>> entry : drugDetailInfoMap.entrySet()) {
                    String genDrugName = entry.getKey();
                    List<JSONObject> matchDrugInfoList = entry.getValue();
                    if (CollectionUtil.isNotEmpty(matchDrugInfoList)){
                        for (JSONObject matchDrugInfo : matchDrugInfoList) {
                            String matchGenericName = matchDrugInfo.getString("genericName");
                            String pharmacistReview = matchDrugInfo.getString("pharmacistReview");
                            String diseaseName = matchDrugInfo.getString("diseaseName");
                            String drugCombinationContent = String.format(drugCombinationContentsPrefix,index++, genDrugName, genDrugName, matchGenericName,diseaseName,pharmacistReview);
                            joiner.append(drugCombinationContent);
                        }
                    }
                }
                drugCombinationContents = joiner.toString();
            }
            if (MapUtils.isEmpty(shanHeVariable)){
                shanHeVariable = new HashMap<>();
            }
            Map<String,Object>  shanHeVariableMap = new HashMap<>(shanHeVariable);
            buildShanHeVariable(shanHeVariableMap,listener);
            // 封装参数调用模型，获取流式文案和json对象
            ShanHeAgentStreamChatModelParam chatModelParam = ChatbotModelParameterBuildUtils.buildBasicStreamChatModelParamWithEnvironment(listener.getParam(), environmentInfo);
            chatModelParam.setBizCode("drug_combination_merchandise_card");
            shanHeVariableMap.put("drug_combination_contents",drugCombinationContents);
            chatModelParam.setUserInputs(shanHeVariableMap);
            chatModelParam.setJsonPosition("end");
            chatModelParam.setJsonFlag("&&,```,```json,{");
            chatModelParam.setTimeout(10000);
            Map<String, Object> llmResult = aiShanHeBigModelServiceComponent.llmStreamingRequest(listener, chatModelParam);
            logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->run end, 调用联合用药卡模型，返回结果llmResult={}", JsonUtil.toJSONString(llmResult));
            String jsonResponse = (String) llmResult.get("jsonResponse");
            if (StringUtil.isBlank(jsonResponse)) {
                logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega.run 获取模型返回的json失败");
                result.put("success",true);
                return result;
            }
            jsonResponse = ChatbotLlmJsonRepairUtils.repairJson(jsonResponse);
            Map<String, Object> mapObj = JsonUtil.parseObject(jsonResponse, new TypeReference<Map<String, Object>>() {});
            processContext.putChatKeyWords(mapObj);
            result.put("success",true);

        }catch (Throwable e) {
            logger.error("RobotChatbotCombinationTherapyAgentFlowNode_170Vega.run  ex",e);
            result.put("success",false);
        }
        return result;
    }

    private Map<String, List<JSONObject>> getTop3DrugDetailInfoTemp(List<JSONObject> drugCombinationSlotList, String pin) {
        Map<String, List<JSONObject>> genericNameDpgDrugsMap = new HashMap<>();
        if (CollectionUtil.isEmpty(drugCombinationSlotList)) {
            return genericNameDpgDrugsMap;
        }
        List<Map<String, List<DpgInfoDetailDTO>>> recommendList = new ArrayList<>();
        for (JSONObject jsonObject : drugCombinationSlotList) {
            recommendList.add(buildGenericNameDpgDetalList(jsonObject, pin));
        }
        for (Map<String, List<DpgInfoDetailDTO>> map : recommendList) {
            try {
                if (MapUtils.isNotEmpty(map)) {
                    for (Map.Entry<String, List<DpgInfoDetailDTO>> entry : map.entrySet()) {
                        List<JSONObject> list = buildDpgDetalList(entry.getValue());
                        if (CollectionUtil.isNotEmpty(list)) {
                            genericNameDpgDrugsMap.put(entry.getKey(), list);
                        }
                    }
                }
            } catch (Exception e) {
                logger.error("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->getTop3DrugDetailInfo exception:", e);
            }
        }
        logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->getTop3DrugDetailInfoTemp end, genericNameDpgDrugsMap={}", JsonUtil.toJSONString(genericNameDpgDrugsMap));
        return genericNameDpgDrugsMap;
    }

    private Map<String, List<JSONObject>> getTop3DrugDetailInfo(List<JSONObject> drugCombinationSlotList, String pin) {
        Map<String, List<JSONObject>> genericNameDpgDrugsMap = new HashMap<>();
        try {
            if (CollectionUtil.isEmpty(drugCombinationSlotList)) {
                return genericNameDpgDrugsMap;
            }
            // 获取药品通用名
//            List<Future<Map<String, List<RecommendDpgDrugDTO>>>> futureList = new ArrayList<>();
            List<Map<String, List<RecommendDpgDrugDTO>>> recommendList = new ArrayList<>();
            for (JSONObject jsonObject : drugCombinationSlotList) {
//                Future<Map<String, List<RecommendDpgDrugDTO>>> future = aiStreamChatBusinessTTLThreadPoolTaskExecutor.submit(() -> {
                recommendList.add(buildGenericNameDrugList(jsonObject, pin));
//                });
//                futureList.add(future);
            }
            for (Map<String, List<RecommendDpgDrugDTO>> map : recommendList) {
                try {
//                    Map<String, List<RecommendDpgDrugDTO>> map = future.get();
                    if (MapUtils.isNotEmpty(map)) {
                        for (Map.Entry<String, List<RecommendDpgDrugDTO>> entry : map.entrySet()) {
                            List<JSONObject> list = buildDrugList(entry.getValue());
                            if (CollectionUtil.isNotEmpty(list)) {
                                genericNameDpgDrugsMap.put(entry.getKey(), list);
                            }
                        }
                    }
                } catch (Exception e) {
                    logger.error("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->getTop3DrugDetailInfo exception:", e);
                }
            }
        }catch (Exception e){
            logger.error("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->getTop3DrugDetailInfo exception:", e);
        }
        return genericNameDpgDrugsMap;
    }

    private Map<String, List<DpgInfoDetailDTO>> buildGenericNameDpgDetalList(JSONObject jsonObject, String pin) {
        Map<String, List<DpgInfoDetailDTO>> genericNameDpgDrugsMap = new HashMap<>();
        try {
            String genericName = jsonObject.getString("drug");
            List<String> diseaseTagList = JsonUtil.parseArray(jsonObject.getString("labels"), String.class);
            if (StringUtil.isBlank(genericName)) {
                return genericNameDpgDrugsMap;
            }
            DpgDetailInfoQueryParam dpgDetailInfoQueryParam = new DpgDetailInfoQueryParam();
            dpgDetailInfoQueryParam.setGenericName(genericName);
            // https://joyspace.jd.com/pages/VPePKAmqkKx7YAiGzsBt
            List<DpgInfoDetailDTO> dpgInfoDetailDTOS = skuStockServiceRpc.queryDpgDetailInfo(dpgDetailInfoQueryParam);
            if (CollectionUtil.isEmpty(dpgInfoDetailDTOS)) {
                return genericNameDpgDrugsMap;
            }
            // 优先根据疾病标签匹配3个，如果不足3个，从全部里补充
            List<DpgInfoDetailDTO> dpgInfoDetailDTOList = new ArrayList<>();
            for (DpgInfoDetailDTO dpgInfoDetailDTO : dpgInfoDetailDTOS) {
                if (dpgInfoDetailDTOList.size() >= 3) {
                    break;
                }
                if (Objects.equals(dpgInfoDetailDTO.getMatchGenericName(), dpgInfoDetailDTO.getMainGenericName())){
                    continue;
                }
                if (!Objects.equals(genericName, dpgInfoDetailDTO.getMainGenericName())){
                    continue;
                }
                if (diseaseTagList.contains(dpgInfoDetailDTO.getDiseaseName())){
                    dpgInfoDetailDTOList.add(dpgInfoDetailDTO);
                }
            }
            if (dpgInfoDetailDTOList.size() < 3) {
                for (DpgInfoDetailDTO dpgInfoDetailDTO : dpgInfoDetailDTOS) {
                    if (dpgInfoDetailDTOList.size() >= 3) {
                        break;
                    }
                    if (Objects.equals(dpgInfoDetailDTO.getMatchGenericName(), dpgInfoDetailDTO.getMainGenericName())){
                        continue;
                    }
                    if (Objects.equals(genericName, dpgInfoDetailDTO.getMainGenericName())){
                        dpgInfoDetailDTOList.add(dpgInfoDetailDTO);
                    }
                }
            }
            if (CollectionUtil.isNotEmpty(dpgInfoDetailDTOList)) {
                genericNameDpgDrugsMap.put(genericName, dpgInfoDetailDTOList);
            }
        }catch (Exception e){
            logger.error("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->buildGenericNameDpgDetalList exception:", e);
        }
        logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->buildGenericNameDpgDetalList end, genericNameDpgDrugsMap={}", JsonUtil.toJSONString(genericNameDpgDrugsMap));
        return genericNameDpgDrugsMap;
    }

    /**
     * 构建通用名与子品集合的映射关系
     * @param jsonObject
     * @param pin
     * @return
     */
    private Map<String, List<RecommendDpgDrugDTO>> buildGenericNameDrugList(JSONObject jsonObject, String pin) {
        logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->buildGenericNameDrugList start, jsonObject={}, pin={}", JsonUtil.toJSONString(jsonObject), JsonUtil.toJSONString(pin));
        Map<String, List<RecommendDpgDrugDTO>> genericNameDpgDrugsMap = new HashMap<>();
        try {
            String genericName = jsonObject.getString("drug");
            if (StringUtil.isBlank(genericName)) {
                return genericNameDpgDrugsMap;
            }
            List<String> diseaseTagList = JsonUtil.parseArray(jsonObject.getString("labels"), String.class);
            CombineDrugQueryDTO combineDrugQueryDTO = new CombineDrugQueryDTO();
            combineDrugQueryDTO.setUserPin(pin);
            combineDrugQueryDTO.setGenericName(genericName);
            RecommendDpgDrugAggregationDTO recommendDpgDrugAggregationDTO = pharmacistDrugSearchRpc.queryDpgDetailInfoNewJSF(combineDrugQueryDTO);
            if (recommendDpgDrugAggregationDTO == null) {
                return genericNameDpgDrugsMap;
            }
            Map<String, List<List<RecommendDpgDrugDTO>>> labelIdDpgDrugsMap = recommendDpgDrugAggregationDTO.getLabelIdDpgDrugsMap();
            if (MapUtils.isEmpty(labelIdDpgDrugsMap)) {
                return genericNameDpgDrugsMap;
            }
            // 匹配疾病标签，匹配到则取该标签下的销量前三，匹配不到取全部的销量前三
            List<RecommendDpgDrugDTO> list = new ArrayList<>();
            for (String diseaseTag : diseaseTagList) {
                if (labelIdDpgDrugsMap.containsKey(diseaseTag)) {
                    List<List<RecommendDpgDrugDTO>> dpgLists = labelIdDpgDrugsMap.get(diseaseTag);
                    if (CollectionUtil.isNotEmpty(dpgLists)) {
                        for (List<RecommendDpgDrugDTO> dpgList : dpgLists) {
                            if (CollectionUtil.isNotEmpty(dpgList)) {
                                list.addAll(dpgList);
                            }
                        }
                    }
                }
            }
            if (CollectionUtil.isEmpty(list) || list.size() <3) {
                List<RecommendDpgDrugDTO> allList = new ArrayList<>();
                for (Map.Entry<String, List<List<RecommendDpgDrugDTO>>> listEntry : labelIdDpgDrugsMap.entrySet()) {
                    List<List<RecommendDpgDrugDTO>> dpgLists = listEntry.getValue();
                    if (CollectionUtil.isNotEmpty(dpgLists)) {
                        for (List<RecommendDpgDrugDTO> dpgList : dpgLists) {
                            if (CollectionUtil.isNotEmpty(dpgList)) {
                                allList.addAll(dpgList);
                            }
                        }
                    }
                }
                if (CollectionUtil.isNotEmpty(allList)) {
                    sortListBySalesNum(allList);
                    list.addAll(allList.subList(0, Math.min(allList.size(), 3)));
                }
            }

            if (CollectionUtil.isNotEmpty(list)) {
                genericNameDpgDrugsMap.put(genericName, list.subList(0, Math.min(list.size(), 3)));
            }
        }catch (Exception e){
            logger.error("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->buildGenericNameDrugList exception:", e);
        }
        logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->buildGenericNameDrugList end, genericNameDpgDrugsMap={}", JsonUtil.toJSONString(genericNameDpgDrugsMap));
        return genericNameDpgDrugsMap;
    }

    private List<JSONObject> buildDpgDetalList(List<DpgInfoDetailDTO> dpgInfoDetailDTOList) {
        logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->buildDpgDetalList start, dpgInfoDetailDTOList={}", JsonUtil.toJSONString(dpgInfoDetailDTOList));
        List<JSONObject> list = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(dpgInfoDetailDTOList)) {
            for (DpgInfoDetailDTO dpgInfoDetailDTO : dpgInfoDetailDTOList) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("genericName", dpgInfoDetailDTO.getMatchGenericName());
                jsonObject.put("pharmacistReview", StringUtil.isEmpty(dpgInfoDetailDTO.getPharmacistReview()) ? "" : dpgInfoDetailDTO.getPharmacistReview());
                jsonObject.put("diseaseName", StringUtil.isEmpty(dpgInfoDetailDTO.getDiseaseName()) ? "" : dpgInfoDetailDTO.getDiseaseName());
                list.add(jsonObject);
            }
        }
        logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->buildDpgDetalList end, list={}", JsonUtil.toJSONString(list));
        return list;
    }

    private List<JSONObject> buildDrugList(List<RecommendDpgDrugDTO> recommendDpgDrugDTOList) {
        logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->buildDrugList start, recommendDpgDrugDTOList={}", JsonUtil.toJSONString(recommendDpgDrugDTOList));
        List<JSONObject> list = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(recommendDpgDrugDTOList)) {
            for (RecommendDpgDrugDTO recommendDpgDrugDTO : recommendDpgDrugDTOList) {
                JSONObject jsonObject = new JSONObject();
                List<RecommendDrugPharmacistDTO> drugList = recommendDpgDrugDTO.getDrugList();
                if (CollectionUtil.isEmpty(drugList)){
                    continue;
                }
                RecommendDrugPharmacistDTO recommendDrugPharmacistDTO = drugList.get(0);
                jsonObject.put("drugId", recommendDrugPharmacistDTO.getDrugId());
                jsonObject.put("skuId", recommendDrugPharmacistDTO.getSkuId());
                jsonObject.put("genericName", recommendDrugPharmacistDTO.getGenericName());
                jsonObject.put("pharmacistReview", recommendDrugPharmacistDTO.getPharmacistReview());
                jsonObject.put("diseaseName", recommendDrugPharmacistDTO.getDiseaseName());
                jsonObject.put("tradeName", recommendDrugPharmacistDTO.getTradeName());
                jsonObject.put("mainImgUrl", recommendDrugPharmacistDTO.getMainImgUrl());
                jsonObject.put("specification", recommendDrugPharmacistDTO.getSpecification());
                jsonObject.put("indications", recommendDrugPharmacistDTO.getIndications());
                jsonObject.put("selfOperatedPrice", recommendDrugPharmacistDTO.getSelfOperatedPrice());
                list.add(jsonObject);
            }
        }
        logger.info("RobotChatbotCombinationTherapyAgentFlowNode_170Vega-->buildDrugList end, list={}", JsonUtil.toJSONString(list));
        return list;
    }

    private void sortListBySalesNum(List<RecommendDpgDrugDTO> list) {
        if (CollectionUtil.isNotEmpty(list)) {
            list.sort((o1, o2) -> {
                Long sortWeights1 = o1.getMatchTotalSalesNum() != null ? o1.getMatchTotalSalesNum().longValue() : 0L;
                Long sortWeights2 = o2.getMatchTotalSalesNum() != null ? o2.getMatchTotalSalesNum().longValue() : 0L;
                return sortWeights2.equals(sortWeights1) ? 0 : sortWeights2 > sortWeights1 ? 1 : -1;
            });
        }
    }


    private void buildShanHeVariable(Map<String, Object> shanHeVariable, StreamEventSourceListener listener) {
        String streamChatId = listener.getStreamChatId();

        // 用 LinkedHashMap 保持顺序
        Map<String, String> keyNameMap = new LinkedHashMap<>();
        keyNameMap.put("drug_contents", RobotRedisKeyUtil.getRobotDrugContentSlotKey(streamChatId));
        keyNameMap.put("drug_qa_contents", RobotRedisKeyUtil.getRobotDrugQAContentSlotKey(streamChatId));
        keyNameMap.put("websearch_contents", RobotRedisKeyUtil.getRobotWebSearchContentSlotKey(streamChatId));

        String[] keysArray = keyNameMap.values().toArray(new String[0]);
        List<String> values = jimRedisService.getJimClient().mGet(keysArray);

        int idx = 0;
        for (String variableName : keyNameMap.keySet()) {
            shanHeVariable.put(variableName, values.get(idx));
            idx++;
        }
    }
}

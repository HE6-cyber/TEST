package com.jd.newnethp.diag.front.center.script.screen.biz;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.callable.FrontCallable;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelParam;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotMsgParseUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.in.diag.export.im.dto.dongdong.common.CommonChatMessage;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeCellVectorSearchDto;
import com.jdh.knowledge.base.client.shanheai.dto.nourishment.KnowledgeNourishmentResultClientDTO;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import com.jdh.knowledge.base.client.shanheai.param.SearchSkuKnowledgesParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class RobotSsePersonalNutritionPlanVega  extends SingletonScript {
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
    @Override
    public Object run(Binding binding) {
        logger.info("RobotSsePersonalNutritionPlanVega-->inter={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("isFinish", false);
        //消息体
        if (!binding.hasVariable("chatMessage") || !binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        CommonChatMessage chatMessage = (CommonChatMessage) binding.getVariable("chatMessage");
        String streamChatId = null;
        if (binding.hasVariable("streamChatId")) {
            streamChatId = binding.getVariable("streamChatId").toString();
        }
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        logger.info("RobotSsePersonalNutritionPlanVega-->run customJsonData={}", chatMessage.getBody().getChatinfo().getCustomJsonData());
        //获取业务标识
        JSONObject bizData = RobotMsgParseUtil.parseBizDataObj(chatMessage);
        String node = bizData.getString("node");
        //识别是第一轮 推送补充信息卡片
        if (node.equals("1")) {
            Long pid = listener.getScreenItemInfo().getPid();
            if (bizData.containsKey("patientId")) {
                pid = Long.valueOf(bizData.getString("patientId"));
            }
            String pin = listener.getScreenItemInfo().getPin();
            PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(pin, pid);
            if (Objects.nonNull(patientBaseInfoDTO)) {
                JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
                customBiz.put("customCardActionCodeList",Arrays.asList("biz_addInformationCard"));
                listener.putVariable("customBiz",customBiz);
            }
        } else if (node.equals("2")) {
            // 调用大模型生成深度方案
            JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
            customBiz.put("customCardActionCodeList",Arrays.asList("biz_anticipationCard"));
            listener.putVariable("customBiz",customBiz);
        } else if (node.equals("3")) {
            // 推送产品卡片
            if (Objects.nonNull(bizData)) {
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
                }
                List<String> nutrientList = new ArrayList<>();
                if (bizData.containsKey("nutrient")) {
                    nutrientList = bizData.getJSONArray("nutrient").toJavaList(String.class);
                    paramMap.put("sh_product_name", nutrientList);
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
                    return resultMap;
                } else {
                    JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
                    customBiz.put("customCardActionCodeList",Arrays.asList("guess_trace_ask"));
                    listener.putVariable("customBiz", customBiz);
                }
                List<String> searchKeys = buildJdSearchKey(nutrientList, group);
                if (CollectionUtil.isEmpty(searchKeys)) {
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
                            logger.warn("RobotSsePersonalNutritionPlanVega-->run searchOperationSkuKnowledge Async task timeout, canceling...");
                            future.cancel(true);  // 中断长时间阻塞的任务
                        } catch (ExecutionException e) {
                            logger.error("RobotSsePersonalNutritionPlanVega-->run searchOperationSkuKnowledge Task execution failed: {}", e.getCause().getMessage());
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();  // 保持中断状态
                            logger.warn("RobotSsePersonalNutritionPlanVega-->run searchOperationSkuKnowledge Main thread interrupted while waiting");
                        }
                    }
                } catch (Exception e) {
                    logger.error("RobotSsePersonalNutritionPlanVega-->run searchOperationSkuKnowledge error", e);
                }
                List<KnowledgeCellVectorSearchDto> knowledgeCellVectorSearchDtos = reRankOperationSkuKnowledgeList(totalOperationKnowledgeList);
                List<String> selectedSkuList = getNutrientsSkus(knowledgeCellVectorSearchDtos, bizData);
                List<String> skuList = getValidSkuList(selectedSkuList);
                logger.info("RobotSsePersonalNutritionPlanVega-->run skuList={}", JsonUtil.toJSONString(skuList));
                // 兜底逻辑
                if (skuList.size() < 3) {
                    searchKnowledge = false;
                    productName = searchKeys;
                    try {
                        Map<String, List<String>> searchJdProductMap = searchJdProductResult.get();
                        if (Objects.nonNull(searchJdProductMap)) {
                            skuList = searchJdProductMap.getOrDefault("skuIdList", new ArrayList<>());
                        }
                        logger.info("RobotSsePersonalNutritionPlanVega-->run searchJdProductResult={} skuList={} isDone={}", JsonUtil.toJSONString(searchJdProductMap), skuList, searchJdProductResult.isDone());
                        // 如果兜底也没找到商品，直接返回，不输出商卡
                        if (skuList.size() < 3) {
                            return resultMap;
                        }
                        chatModelParam.getParameter().setNutrition_skudata(searchJdProductMap.get("nutrition_skudata").get(0));
                    } catch (InterruptedException | ExecutionException e) {
                        logger.error("RobotSsePersonalNutritionPlanVega-->run searchJdProductResult error", e);
                    }
                } else {
                    searchKnowledge = true;
                    Map<String, List<String>> nutritionSkuData = getNutritionSkuData(skuList, chatModelParam);
                    logger.info("RobotSsePersonalNutritionPlanVega-->run nutritionSkuData={}", JsonUtil.toJSONString(nutritionSkuData));
                    skuList = nutritionSkuData.get("skuIdList");
                }
                List<String> finalSkuList = skuList;
                List<String> finalProductName = productName;
                streamChatThreadPoolTaskExecutor.submit(() -> buildProductCard(listener, screenItemInfo, finalSkuList, finalProductName, searchKnowledge));
            }
        }

        return resultMap;
    }

    private void buildProductCard(ChatbotStreamEventSourceListener listener, ScreenItemInfo screenItemInfo,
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
            logger.info("RobotSsePersonalNutritionPlanVega-->buildProductCard jsonObject={}", jsonObject);
            listener.onTokenAfterAttachmentEvent(Collections.singletonList(jsonObject));
        } catch (Exception e) {
            logger.error("RobotSsePersonalNutritionPlanVega-->buildProductCard error", e);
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
            logger.error("RobotSsePersonalNutritionPlanVega-->searchOperationSkuKnowledge error", e);
        }
        logger.info("RobotSsePersonalNutritionPlanVega-->searchOperationSkuKnowledge knowledgeCellVectorSearchDtos={}", JsonUtil.toJSONString(knowledgeCellVectorSearchDtos));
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
        logger.info("RobotSsePersonalNutritionPlanVega-->reRankOperationSkuKnowledgeList result={}", result);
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
            logger.info("RobotSsePersonalNutritionPlanVega-->searchOperationSkuKnowledge skuIdSelectMap={}", JsonUtil.toJSONString(skuIdSelectMap));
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
        logger.info("RobotSsePersonalNutritionPlanVega-->getTopMatchSku topMatchSkuList={}", topMatchSkuList);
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
        logger.info("RobotSsePersonalNutritionPlanVega-->searchJDProduct resultMap={}", JsonUtil.toJSONString(resultMap));
        return resultMap;
    }

    private List<String> getValidSkuList(List<String> selectedSkuList) {
        Map<String, ProductInfo> productIdsBySkuIds = browseHistoryApiRpc.getProductInfoBySkuIds(selectedSkuList);
        logger.info("RobotSsePersonalNutritionPlanVega-->getValidSkuList productIdsBySkuIds={}", JsonUtil.toJSONString(productIdsBySkuIds));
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
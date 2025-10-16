package com.jd.newnethp.diag.front.center.script.prediagguide.guessask;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.recommend.RecommendService;
import com.jd.newnethp.diag.front.center.service.rpc.review.AdviceConfigQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ShanHeLlmRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.ShanHeLlmCompletionsRequest;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceMaterialDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceParamDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * 猜你想问脚本
 * 从functionId: BNHPGetGuessAsk迁移而来，暂时用不上了，下次用注意对比一下，本类内的功能有可能已过时，荆一上了一个功能，本类是没有的
 * @author liliting1
 * @date 2024-03-15 14:57
 */
public class FrontFassOnlyGuessAskScript extends SingletonScript {

    private Logger logger = LoggerFactory.getLogger(getClass());


    @Autowired
    private AdviceConfigQueryExportRpc adviceConfigQueryExportRpc;
    @Resource
    private RecommendService recommendService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private ShanHeLlmRpcService shanHeLlmRpcService;
    @Autowired
    private ExecutorService commonThreadPoolTaskExecutor;

    private static final Boolean switch_desc = false;

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassOnlyGuessAskScript param:{}", binding.getVariables());
//        Integer queryType = (Integer) binding.getVariable("queryType");
//        Long configId = (Long) binding.getVariable("configId");
//        Integer configType = (Integer) binding.getVariable("configType");
//        String material = (String) binding.getVariable("material");
//        Long drugSkuId = (Long) binding.getVariable("drugSkuId");
//        Integer firstCatalogId = (Integer) binding.getVariable("firstCatalogId");
//        Integer askRole = (Integer) binding.getVariable("askRole");
//        Integer professionId = (Integer) binding.getVariable("professionId");
//        String quickAnswerScene = (String) binding.getVariable("quickAnswerScene");
//        String businessModule = (String) binding.getVariable("businessModule");
//        String pageSourceHomePageNewUser = (String) binding.getVariable("pageSourceHomePageNewUser");
//        String pin = (String) binding.getVariable("pin");

        JSONObject variableJson = JsonUtil.parseObject(JsonUtil.toJSONString(binding.getVariables()));
        Integer queryType = variableJson.getInteger("queryType");
        Integer inquiryGuideScene = variableJson.getInteger("inquiryGuideScene");
        Long configId = variableJson.getLong("configId");
        Integer configType = variableJson.getInteger("configType");
        String material = variableJson.getString("material");
        Long drugSkuId = variableJson.getLong("drugSkuId");
        Integer firstCatalogId = variableJson.getInteger("firstCatalogId");
        Integer askRole = variableJson.getInteger("askRole");
        Integer professionId = variableJson.getInteger("professionId");
        String quickAnswerScene = variableJson.getString("quickAnswerScene");
        String businessModule = variableJson.getString("businessModule");
        String pageSourceHomePageNewUser = variableJson.getString("pageSourceHomePageNewUser");
        String pin = variableJson.getString("pin");

        Map<String, Object> resultMap = getGuessAsk(queryType, configId, configType, material, drugSkuId, firstCatalogId, askRole, professionId, quickAnswerScene, pageSourceHomePageNewUser, pin);
        // 处理猜你想问模块文案(主标题等)
        getText(resultMap, pin, inquiryGuideScene, drugSkuId, configType);

        return resultMap;
    }

    private Map<String, Object> getGuessAsk(Integer queryType, Long configId, Integer configType, String material, Long drugSkuId, Integer firstCatalogId, Integer askRole, Integer professionId, String quickAnswerScene, String pageSourceHomePageNewUser, String pin) {
        CompletableFuture<Map<String, List<Map<String, Object>>>> aiGuessAskFuture = CompletableFuture.supplyAsync(() -> getAiGuessAsk(queryType, material, drugSkuId, firstCatalogId, professionId, pin), commonThreadPoolTaskExecutor);
        CompletableFuture<Map<String, List<Map<String, Object>>>> manGuessAskFuture = CompletableFuture.supplyAsync(() -> getManGuessAsk(configId, configType, material, drugSkuId, askRole, professionId, quickAnswerScene, pageSourceHomePageNewUser, pin), commonThreadPoolTaskExecutor);

        Map<String, Object> resultMap = new HashMap();
        Map<String, List<Map<String, Object>>> aiGuessAsk = null;
        Map<String, List<Map<String, Object>>> manGuessAsk = null;
        try {
            aiGuessAsk = aiGuessAskFuture.get(1000, TimeUnit.MILLISECONDS);
//            processByLLM(pin, aiGuessAsk, resultMap);
            manGuessAsk = manGuessAskFuture.get(1000, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            throw new RuntimeException(e);
        } catch (TimeoutException e) {
            throw new RuntimeException(e);
        }

        if (MapUtils.isNotEmpty(aiGuessAsk)) {
            resultMap.put("aiGuessAsk", aiGuessAsk);
        }
        if (MapUtils.isNotEmpty(manGuessAsk)) {
            resultMap.put("manGuessAsk", manGuessAsk);
        }
        return resultMap;
    }

    private Map<String, List<Map<String, Object>>> getAiGuessAsk(Integer queryType, String material, Long drugSkuId, Integer firstCatalogId, Integer professionId, String pin) {
        logger.info("FrontFassOnlyGuessAskScript->getAiGuessAsk->queryType:{}, material:{}, drugSkuId:{}, firstCatalogId:{}, professionId:{}", queryType, material, drugSkuId, firstCatalogId, professionId);
        boolean ruleChecked = (!Objects.equals(queryType, NumberUtil.INTEGER_ONE) || (StringUtil.isBlank(material) && Objects.isNull(drugSkuId)));
        if (ruleChecked) {
            logger.info("FrontFassOnlyGuessAskScript->getAiGuessAsk->返回null");
            return null;
        }

        List<Map<String, Object>> rpcRecommendsResult = null;
        if (StringUtil.isBlank(material) && Objects.isNull(drugSkuId)) {
            rpcRecommendsResult = recommendService.guessAskRecommend("guessAskNoTopic", null);
        } else {
            Map param = new HashMap();
            param.put("pin", pin);
            param.put("recommendCount", 20);
            param.put("useScene", "guessAsk");
            param.put("deviceNo", "");
            param.put("scrollNum", 2);
            param.put("skuId", drugSkuId);
            param.put("query", material);
            param.put("firstCatalogId", firstCatalogId);
            param.put("professionId", professionId);
            if (StringUtil.isNotBlank(material)) {
                param.put("sceneSource", "drugSkuId");
            } else if (Objects.nonNull(drugSkuId)) {
                param.put("sceneSource", "query");
            } else {
                param.put("sceneSource", "other");
            }
            rpcRecommendsResult = recommendService.guessAskRecommend("guessAsk", param);
        }
        // 处理rpc出参
        if (CollectionUtil.isNotEmpty(rpcRecommendsResult)) {
            List<Map<String, Object>> recommends = new ArrayList<>();
            for (Map<String, Object> recommendMap : rpcRecommendsResult) {
                if (recommendMap.containsKey("recommendKey")) {
                    Map<String, Object> buildMap = new HashMap<>();
                    JSONObject recommendKeyJson = JsonUtil.parseObject((String) recommendMap.get("recommendKey"));
                    String relativeMaterial = recommendKeyJson.getString("corpus");
                    buildMap.put("relativeMaterial", relativeMaterial);
                    buildMap.put("sentence", recommendKeyJson.getString("sentence"));
                    JSONArray materialArray = recommendKeyJson.getJSONArray("material");
                    if (CollectionUtil.isNotEmpty(materialArray)) {
                        List<String> materialListInJson = new ArrayList<>();
                        for (int i = 0; i < materialArray.size(); i++) {
                            String materialInJson = (String) materialArray.get(i);
                            if (StringUtil.isNotBlank(materialInJson)) {
                                materialListInJson.add(materialInJson);
                            }
                        }
                        buildMap.put("material", materialListInJson);
                    }
                    recommends.add(buildMap);
                }
            }
            Map resMap = new HashMap();
            resMap.put("materialList", recommends);
            return resMap;
        }

        return null;
    }

    private Map<String, List<Map<String, Object>>> getManGuessAsk(Long configId, Integer configType, String material, Long drugSkuId, Integer askRole, Integer professionId, String quickAnswerScene, String pageSourceHomePageNewUser, String pin) {
        logger.info("FrontFassOnlyGuessAskScript->getManGuessAsk->configId:{}, configType:{}, material:{}, drugSkuId:{}, askRole:{}, professionId:{}, quickAnswerScene:{}, pageSourceHomePageNewUser:{}, pin:{}", configId, configType, material, drugSkuId, askRole, professionId, quickAnswerScene, pageSourceHomePageNewUser, pin);
        if (Objects.equals(quickAnswerScene, "WechatSearch")) {
            String str = "{\"materialList\":[{\"relativeMaterial\":\"皮肤有小红点\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤有灼烧感\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"起疙瘩\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"长红斑\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤硬块\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"脱皮\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"瘙痒\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤凹陷\",\"material\":[\"noMaterial\"]},{\"relativeMaterial\":\"皮肤溃烂\",\"material\":[\"noMaterial\"]}]}";
            return JsonUtil.parseObject(str, new TypeReference<Map<String, List<Map<String, Object>>>>() {
            });
        }

        AdviceAssociateDTO dto = null;
        boolean ruleChecked = Objects.nonNull(configId) || Objects.nonNull(configType) || StringUtil.isNotBlank(material);
        String type = null;
        if (ruleChecked) {
            type = "queryByConfigAndMaterial";
            dto = queryByConfigAndMaterial(configId, configType, material, askRole);
        } else if (Objects.isNull(configId)) {
            type = "queryNoMaterialNoChannel";
            dto = queryNoMaterialNoChannel(configType, pageSourceHomePageNewUser, pin);
        }

        return getAdviceAssociateRes(type, dto, configType, material, drugSkuId, professionId);
    }

    private AdviceAssociateDTO queryByConfigAndMaterial(Long configId, Integer configType, String material, Integer askRole) {
        if (Objects.isNull(configId) || Objects.isNull(configType) || StringUtil.isBlank(material)) {
            return null;
        }

        AdviceParamDTO paramDTO = new AdviceParamDTO();
        paramDTO.setConfigId(configId);
        paramDTO.setConfigType(configType);
        paramDTO.setMaterial(material);
        paramDTO.setTenantId("JD8888");
        if (Objects.equals(configType, Integer.valueOf(4))) {
            // 只有4类型才入参role字段
            paramDTO.setRole(askRole);
        }

        AdviceAssociateDTO dto = adviceConfigQueryExportRpc.queryByConfigAndMaterial(paramDTO);

        return dto;
    }

    private AdviceAssociateDTO queryNoMaterialNoChannel(Integer configType, String pageSourceHomePageNewUser, String pin) {
        AdviceParamDTO paramDTO = new AdviceParamDTO();
        if (Objects.nonNull(configType)) {
            paramDTO.setConfigType(configType);
        } else {
            paramDTO.setConfigType(6);
        }
        paramDTO.setTenantId("JD8888");
        paramDTO.setPageSourceHomePageNewUser(pageSourceHomePageNewUser);
        paramDTO.setPin(pin);
        AdviceAssociateDTO dto = adviceConfigQueryExportRpc.queryNoMaterialNoChannel(paramDTO);
        return dto;
    }

    private Map<String, List<Map<String, Object>>> getAdviceAssociateRes(String type, AdviceAssociateDTO dto, Integer configType, String material, Long drugSkuId, Integer professionId) {
        logger.info("FrontFassOnlyGuessAskScript->getAdviceAssociateRes->dto:{}, configType:{}, material:{}, drugSkuId:{}, professionId:{}", JsonUtil.toJSONString(dto), configType, material, drugSkuId, professionId);
        if (Objects.isNull(dto)) {
            return null;
        }
        // size == 1 表示秒问京医，直接返回null（也就是不用运营端配置的猜你想问）
        if (CollectionUtil.isNotEmpty(dto.getMaterialList()) && dto.getMaterialList().size() == 1
                && !Objects.equals(configType, Integer.valueOf(4)) && !Objects.equals(configType, Integer.valueOf(7))) {
            logger.info("FrontFassOnlyGuessAskScript->getAdviceAssociateRes->返回空1");
            return null;
        }
        // 秒问京医的第二种判定，直接返回null（也就是不用运营端配置的猜你想问）
        if (Objects.equals(type, "queryByConfigAndMaterial") && Objects.nonNull(dto) && !Objects.equals(configType, Integer.valueOf(4)) && !Objects.equals(configType, Integer.valueOf(7))
                && Objects.equals(professionId, NumberUtil.INTEGER_ONE)) {
            logger.info("FrontFassOnlyGuessAskScript->getAdviceAssociateRes->返回空2");
            return null;
        }
        // 入参有skuId，就直接返回null（也就是不用运营端配置的猜你想问）
        if (Objects.equals(type, "queryNoMaterialNoChannel") && Objects.nonNull(dto) && Objects.nonNull(drugSkuId) && Objects.equals(professionId, NumberUtil.INTEGER_ONE)) {
            logger.info("FrontFassOnlyGuessAskScript->getAdviceAssociateRes->返回空3");
            return null;
        }

        Map<String, List<Map<String, Object>>> map = new HashMap<>();
        if (CollectionUtil.isNotEmpty(dto.getMaterialList())) {
            List<Map<String, Object>> materialList = new ArrayList<>();
            for (AdviceMaterialDTO adviceMaterialDTO : dto.getMaterialList()) {
                Map<String, Object> materialMap = new HashMap();
                materialMap.put("material", StringUtil.isNotBlank(adviceMaterialDTO.getMaterial()) ? adviceMaterialDTO.getMaterial() : material);
                materialMap.put("relativeMaterial", StringUtil.isNotBlank(adviceMaterialDTO.getRelativeMaterial()) ? adviceMaterialDTO.getRelativeMaterial() : material);
                materialList.add(materialMap);
            }
            map.put("materialList", materialList);
        }

        return map;
    }

    private void processByLLM(String pin, Map<String, List<Map<String, Object>>> aiGuessAsk, Map resultMap) {
        logger.info("FrontFassOnlyGuessAskScript->processByLLM->pin:{}, aiGuessAsk:{}, resultMap:{}", pin, JsonUtil.toJSONString(aiGuessAsk), JsonUtil.toJSONString(resultMap));
        long start = System.currentTimeMillis();
        logger.info("FrontFassOnlyGuessAskScript->processByLLM->start,pin:{}, time:{}", pin, start);
        try {
            // 进行实验，通过实验判定要不要通过大模型进行加工
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pin, "guessAskByLLMProcess", null, true);
            logger.info("FrontFassOnlyGuessAskScript->processByLLM->pageTouchstoneResult:{}", JsonUtil.toJSONString(pageTouchstoneResult));
//            PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
            pageTouchstoneResult.setGrayscaleResultBool(true);
            resultMap.put("guessAskByLLMBuriedStr", pageTouchstoneResult.getBuriedStr());
            if (pageTouchstoneResult.getGrayscaleResultBool()) {

                // 将ai猜你想问通过大模型进行二次加工
                // 首先提取出原始的ai猜你想问
                if (MapUtils.isNotEmpty(aiGuessAsk)) {
                    if (aiGuessAsk.containsKey("materialList")) {
                        List<Map<String, Object>> materialList = (List<Map<String, Object>>) aiGuessAsk.get("materialList");
                        List<String> sentenceList = materialList.stream().map(e -> {
                            String sentence = (String) e.get("sentence");
                            return sentence;
                        }).collect(Collectors.toList());

                        if (CollectionUtil.isNotEmpty(sentenceList)) {
                            resultMap.put("guessAskByLLMFlag", "basicProcess");
                            ShanHeLlmCompletionsRequest request = new ShanHeLlmCompletionsRequest();
                            request.setAppId(249L);
                            request.setAppToken("5CE1CDDB81DB12F48FA63864B9629BF2");
                            request.setQuery(JsonUtil.toJSONString(sentenceList));
                            logger.info("FrontFassOnlyGuessAskScript->processByLLM->request:{}", JsonUtil.toJSONString(request));
                            ShanHeLlmCompletionsDto dto = shanHeLlmRpcService.llmCompletionsCall(request);
                            logger.info("FrontFassOnlyGuessAskScript->processByLLM->dto:{}", JsonUtil.toJSONString(dto));
                            if (Objects.nonNull(dto) || CollectionUtil.isNotEmpty(dto.getChoices())) {
                                String msgContent = dto.getChoices().get(0).getMessage().getContent();
                                if (StringUtil.isNotEmpty(msgContent)) {
                                    logger.info("FrontFassOnlyGuessAskScript->processByLLM->msgContent:{}", msgContent);
//                                    int startIdx = msgContent.indexOf("[");
//                                    int endIdx = msgContent.indexOf("]") + 1;
//                                    String substring = msgContent.substring(startIdx, endIdx);
//                                    logger.info("FrontFassOnlyGuessAskScript->processByLLM->substring:{}", substring);
//                                    List<String> wrappedList = JsonUtil.parseArray(substring, String.class);
                                    Map<String, String> llmMap = JsonUtil.parseObject(msgContent, new TypeReference<Map<String, String>>() {});
                                    // 再次循环，替换为大模型处理的结果
                                    for (int i = 0; i < materialList.size(); i++) {
                                        Map<String, Object> materialMap = materialList.get(i);
                                        // 放入大模型处理的结果
                                        materialMap.put("sentence", llmMap.get(materialMap.get("sentence")) + "ByLLM");
                                        materialMap.put("llmMsgContent", msgContent);
//                                        materialMap.put("coast", System.currentTimeMillis() - start);
//                                        // 重新放回对象中
//                                        materialMap.put("recommendKey", jsonObject.toJSONString());
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("FrontFassOnlyGuessAskScript->processByLLM->业务异常, pin:{}", pin, e);
        }
        long end = System.currentTimeMillis();
        resultMap.put("llmCoast", end - start);
        logger.info("FrontFassOnlyGuessAskScript->processByLLM->end,pin:{}, time:{}, coast:{}", pin, end, end - start);
    }

    /**
     * 获取猜你想问模块的文案，是这个模块的标题、副标题等，不含猜你想问的具体内容
     * @return
     */
    private void getText(Map<String, Object> resultMap, String pin, Integer inquiryGuideScene, Long skuId, Integer configType) {
        logger.info("FrontFassOnlyGuessAskScript->getText->pin:{}, inquiryGuideScene:{}, skuId:{}, configType:{}", JsonUtil.toJSONString(pin), inquiryGuideScene, skuId, configType);
        Map textMap = new HashMap();
        // 默认文案，也是老文案
        textMap.put("title", "猜你想问[老]");
        resultMap.put("text", textMap);
        if (!Objects.equals(Integer.valueOf(12), inquiryGuideScene)) {
            // 本期只做12，不是12直接返回默认的
            return;
        }

        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pin, "guessAskModuleText", null, true);
        resultMap.put("testBuriedStr", pageTouchstoneResult.getBuriedStr());
        if (pageTouchstoneResult.getGrayscaleResultBool()) {
            textMap.put("title", "猜你想问[新]");
        }
    }

}
package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.DrugInfoCacheService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.query.BatchDrugQueryDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugInformationDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * 优选商卡卡片构建
 */
public class RobotBuildFeaturedProductCardAttachment extends SingletonScript {

    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;

    @Resource
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private DrugInfoCacheService drugInfoCacheService;

    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;

    @Autowired
    private CommentExportRpc  commentExportRpc;

    private static Map<Long, String> titleMap = new HashMap();
    private static Map<Long, String> subTitleMap = new HashMap();

    static {
        titleMap.put(170L, "为您优选的药品");
        subTitleMap.put(170L, "请根据需要，选择价格合适的药品购买");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildFeaturedProductCardAttachment.run ==>binding={}", JsonUtil.toJSONString(binding));
        if (!binding.hasVariable("product_names")){
            logger.error("RobotBuildFeaturedProductCardAttachment.run product_names为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String,Object>  resultMap =new HashMap<>();
        List<String> productNames= (List<String>) binding.getVariable("product_names");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String drugSkuId = (String) binding.getVariable("drugSkuId");
        String  userPin = screenItemInfo.getPin();

        // 根据算法提供的productionNames查询sku
        Map<String,List<Long>>  productNameSkuIdListMap = getSkuIdsByProductNames(productNames,screenItemInfo);
        logger.info("RobotBuildFeaturedProductCardAttachment.run productNameSkuIdListMap={}",JsonUtil.toJSONString(productNameSkuIdListMap));
        if (CollectionUtils.isEmpty(productNameSkuIdListMap)){
            logger.error("RobotBuildFeaturedProductCardAttachment.run productNameSkuIdListMap为空");
            return resultMap;
        }
        JSONObject jsonObject = buildTemplateData(productNameSkuIdListMap, userPin, drugSkuId, screenItemInfo);
        resultMap.put("data",jsonObject);
        return resultMap;
    }


    private JSONObject   buildTemplateData(Map<String,List<Long>>  productNameSkuIdListMap, String userPin, String drugSkuId, ScreenItemInfo screenItemInfo){
        List<Long> productSkuIdList = productNameSkuIdListMap.values().stream()
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .distinct()
                .collect(Collectors.toList());
        logger.info("RobotBuildFeaturedProductCardAttachment.run productSkuIdList={}",JsonUtil.toJSONString(productSkuIdList));

        // 如果有drugSkuId，优先展示传入的drugSkuId，保证drugSkuId在productSkuIdList中首位
        if (StringUtil.isNotEmpty(drugSkuId)){
            productSkuIdList.remove(Long.valueOf(drugSkuId));
            productSkuIdList.add(0, Long.valueOf(drugSkuId));
        }

        Map<Long, String> drugGenericNameList = getDrugGenericName(productSkuIdList);
        logger.info("RobotBuildFeaturedProductCardAttachment.run drugGenericNameList={}",JsonUtil.toJSONString(drugGenericNameList));
        if (CollectionUtils.isEmpty(drugGenericNameList)){
            logger.error("RobotBuildFeaturedProductCardAttachment.run drugGenericNameList为空");
            return null;
        }

        // 并行执行两个任务
        CompletableFuture<Map<Long, String>> drugGenericNameFuture = CompletableFuture.supplyAsync(() ->
                getDrugGenericName(productSkuIdList), PfinderContext.executorServiceWrapper(streamChatThreadPoolTaskExecutor));

        CompletableFuture<Map<String, List<String>>> skuDiseaseInfoFuture = CompletableFuture.supplyAsync(() ->
                getDrugDiseaseInfo(productSkuIdList),PfinderContext.executorServiceWrapper(streamChatThreadPoolTaskExecutor));

        // skuId查询sku信息以及价格
        List<String> productSkuIdStrList= productSkuIdList.stream().map(String::valueOf).collect(Collectors.toList());

        CompletableFuture<Map<String, ProductInfo>> productInfoFuture = CompletableFuture.supplyAsync(() ->
                browseHistoryApiRpc.getProductInfoIncludePrice(productSkuIdStrList, userPin),PfinderContext.executorServiceWrapper(streamChatThreadPoolTaskExecutor));


        CompletableFuture<Map<Long, Map>> commentSummarysFuture = CompletableFuture.supplyAsync(() ->
                commentExportRpc.getCommentSummarys(productSkuIdList), PfinderContext.executorServiceWrapper(streamChatThreadPoolTaskExecutor));

        Map<String, List<String>> skuDiscountLabelMap = getSkuDiscountLabelMap(screenItemInfo, productSkuIdList);

        Map<Long, String> drugGenericNameListMap = new HashMap<>();
        Map<String, ProductInfo> productInfoBySkuIdsMap =new HashMap<>();
        Map<String,List<String>> skuDiseaseInfoListMap = new HashMap<>();
        Map<Long,Map> commentSummarysMap = new HashMap<>();
        try {
            drugGenericNameListMap = drugGenericNameFuture.get();
            productInfoBySkuIdsMap = productInfoFuture.get();
            skuDiseaseInfoListMap = skuDiseaseInfoFuture.get();
            commentSummarysMap =  commentSummarysFuture.get();
        }catch (Throwable ex){
            logger.error("RobotBuildFeaturedProductCardAttachment.run ex",ex);
            return null;
        }
        if (CollectionUtils.isEmpty(drugGenericNameListMap) || CollectionUtils.isEmpty(productInfoBySkuIdsMap)){
            logger.error("RobotBuildFeaturedProductCardAttachment.run drugGenericNameListMap或productInfoBySkuIdsMap为空");
            return null;
        }
        //  4. 按照通用名分组，且每组至少包含2个sku
        Map<String, List<Long>> groupedByGenericNameMap = productSkuIdList.stream()
                .filter(drugGenericNameList::containsKey)
                .collect(Collectors.groupingBy(
                        drugGenericNameList::get, // 按通用名分组
                        Collectors.toList()
                ))
                .entrySet().stream()
                .filter(entry -> entry.getValue().size() >= 2) // 只保留至少有2个sku的分组
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
        logger.info("RobotBuildFeaturedProductCardAttachment.run groupedByGenericNameMap={}",groupedByGenericNameMap);
        if (CollectionUtils.isEmpty(groupedByGenericNameMap)){
            logger.error("RobotBuildFeaturedProductCardAttachment.run groupedByGenericNameMap为空");
            return null;
        }
        List<JSONObject>  contentDataList =new ArrayList<>();
        for (Map.Entry<String, List<Long>> map : groupedByGenericNameMap.entrySet()) {
            String  genericName  = map.getKey();
            List<Long> skuIdList = map.getValue();
            List<JSONObject> skuList = new ArrayList<>();
            for (Long skuId : skuIdList) {
                String skuIdStr =String.valueOf(skuId);
                ProductInfo product = productInfoBySkuIdsMap.get(skuIdStr);
                if (Objects.isNull(product)){
                    break;
                }
                JSONObject skuMap =new JSONObject();
                skuMap.put("skuImg", product.getImgDfsUrl());
                skuMap.put("addCartIcon", "xxxx");
                skuMap.put("couponList", skuDiscountLabelMap.get(product.getSkuId()));
                skuMap.put("skuId", product.getSkuId());
                skuMap.put("skuName", product.getSkuName());
                skuMap.put("skuPrice", product.getJdPrice());
                skuMap.put("showPrice", product.getShowPrice());
                skuMap.put("linePrice", product.getLinePrice());
                String s = "https://item.jd.com/" + skuId + ".html";
                skuMap.put("linkUrl", s);
                if (skuMap.containsKey("linkUrl")) {
                    skuMap.put("clickType", "link");
                }
                if (MapUtils.isNotEmpty(commentSummarysMap) && commentSummarysMap.containsKey(skuId)) {
                    Map map1 = commentSummarysMap.get(skuId);
                    String skuDesc = null;
                    Object commentCountStr = map1.get("commentCountStr");
                    Object goodRateShow = map1.get("goodRateShow");
                    if (!"0".equals(commentCountStr) && !(0 == (int) goodRateShow)) {
                        skuDesc = goodRateShow + "%好评率";
                    }
                    skuMap.put("skuDesc", skuDesc);
                }
                //自营标识
                try {
                    int goodsType = goodsTypeDiscerner.discern(skuId);
                    // 返回结果就是识别出的商品类型   10：自营
                    skuMap.put("iconText", goodsType == 10 ? "自营" : null);
                } catch (NumberFormatException e) {
                }
                skuList.add(skuMap);

            }
            List skuBtnList = new ArrayList();
            Map btn = new HashMap();
            btn.put("key", genericName);
            btn.put("text", "查看更多商品");
            btn.put("clickType", "popUpEvent");
            btn.put("eventAction", "searchSku");
            if (MapUtils.isNotEmpty(btn)) {
                skuBtnList.add(btn);
            }
            JSONObject jsonObjectSku =new JSONObject();
            jsonObjectSku.put("skuList", skuList);
            jsonObjectSku.put("skuBtnList", skuBtnList);
            jsonObjectSku.put("genericName",genericName);
            List<String> diseaseInfoList  = skuDiseaseInfoListMap.getOrDefault(genericName, new ArrayList<>());
            jsonObjectSku.put("diseaseInfoList",diseaseInfoList);
            if (skuList.size()>=2){
                contentDataList.add(jsonObjectSku);
            }
        }
        if (CollectionUtils.isEmpty(contentDataList)){
            logger.error("RobotBuildFeaturedProductCardAttachment.run contentDataList为空 ");
            return null;
        }

        JSONObject jsonObject = new JSONObject();
        JSONObject header =new JSONObject();
        String title = "为您优选的商品";
        String subTitle = "依据您的情况，为您定制的解决方案";
        if (titleMap.containsKey(screenItemInfo.getScreenItemId())){
            title = titleMap.get(screenItemInfo.getScreenItemId());
        }
        if (subTitleMap.containsKey(screenItemInfo.getScreenItemId())){
            subTitle = subTitleMap.get(screenItemInfo.getScreenItemId());
        }
        header.put("title",title);
        header.put("backgroundImage", "https://img12.360buyimg.com/imagetools/jfs/t1/277171/3/2893/49553/67d38fb5Fb5848643/e760537eadad0f6f.png");
        header.put("subTitle", subTitle);
        jsonObject.put("header",header);
        jsonObject.put("content",contentDataList);
        jsonObject.put("bgImg", "xxx");
        jsonObject.put("theme", "green");
        return jsonObject;

    }


    /**
     * skuId查询药品通用名
     * @param skuIds
     * @return
     */
    private Map<Long, String> getDrugGenericName(List<Long> skuIds) {
        if (CollectionUtils.isEmpty(skuIds)) {
            return new HashMap<>();
        }
        // 使用并行流处理
        return skuIds.parallelStream()
                .map(skuId -> {
                    Map<String, String> drugInfoFromCache = drugInfoCacheService.getDrugInfoFromCache(skuId);
                    String genericName = Optional.ofNullable(drugInfoFromCache)
                            .map(map -> map.get("genericName"))
                            .orElse(null);
                    return genericName != null ? new AbstractMap.SimpleEntry<>(skuId, genericName) : null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toConcurrentMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (existing, replacement) -> existing
                ));
    }


    /**
     * 根据skuId查询 药品的疾病信息
     * @param skuIds
     * @return
     */
    private Map<String,List<String>>   getDrugDiseaseInfo(List<Long> skuIds){
        //判断是否购后
        BatchDrugQueryDTO queryDTO = new BatchDrugQueryDTO();
        queryDTO.setSkuIdSet(new HashSet<>(skuIds));
        queryDTO.setQueryTextField(false);
        queryDTO.setPipelineGet(true);
        List<DrugInformationDTO> informationDTOS = this.bpDrugInfoExportRpc.batchQueryDrugInfo(queryDTO);
        if (CollectionUtils.isEmpty(informationDTOS)){
            return new HashMap<>();
        }
        Map<String,List<String>>   resMap =new HashMap<>(informationDTOS.size());
        for (DrugInformationDTO informationDTO : informationDTOS) {
            String genericName = informationDTO.getGenericName();
            Map<String, String> extInfoMap = informationDTO.getExtInfoMap();
            if (CollectionUtils.isEmpty(extInfoMap)){
                continue;
            }
            String drugDiseaseRelationList = extInfoMap.get("drugDiseaseRelationList");
            if (StringUtil.isBlank(drugDiseaseRelationList)){
                continue;
            }
            List<JSONObject>   diseaseInfoMap = JsonUtil.parseArray(drugDiseaseRelationList,JSONObject.class);
            if (CollectionUtils.isEmpty(diseaseInfoMap)){
                continue;
            }
            List<String> diseaseName = diseaseInfoMap.stream().map(a -> a.getString("diseaseName")).collect(Collectors.toList());
            resMap.put(genericName,diseaseName);
        }
        logger.info("RobotBuildFeaturedProductCardAttachment.getDrugDiseaseInfo==>result={}",JsonUtil.toJSONString(resMap));
        return resMap;
    }

    /**
     * 根据商品词查询主搜-查询skuIds
     * @param productNames
     * @param screenItemInfo
     * @return
     */
    private Map<String, List<Long>> getSkuIdsByProductNames(List<String> productNames, Object screenItemInfo) {
        // 并行处理每个productName
        Map<String, List<Long>> resultMap = productNames.parallelStream()
                .collect(Collectors.toConcurrentMap(
                        productName -> productName, // key保持不变
                        productName -> {
                            try {
                                // 为每个productName构建参数
                                Map<String, Object> faasParam = Maps.newHashMap();
                                JSONObject jsonObject = new JSONObject();
                                jsonObject.put("product_names", Collections.singletonList(productName)); // 单个productName
                                faasParam.put("param", jsonObject);
                                faasParam.put("screenItemInfo", screenItemInfo);
                                faasParam.put("filterHaveShow",false);
                                faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");

                                // 执行调用
                                Map<String, Object> response = fassExecuteService.executeFaasScript(faasParam);
                                List<String> skuIdList = (List<String>) response.get("skuIdList");
                                if (CollectionUtils.isEmpty(skuIdList)){
                                    skuIdList =new ArrayList<>();
                                }
                                List<Long> collect = skuIdList.stream().map(Long::valueOf).collect(Collectors.toList());
                                return collect;
                            } catch (Exception e) {
                                logger.error("RobotBuildFeaturedProductCardAttachment.getSkuIdsByProductNames: {}", productName, e);
                                return Collections.emptyList();
                            }
                        },
                        // 合并函数（理论上不会冲突，因为每个productName唯一）
                        (existing, replacement) -> existing
                ));

        // 过滤掉空结果
        return resultMap.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }


    private Map<String, List<String>> getSkuDiscountLabelMap(ScreenItemInfo screenItemInfo, List<Long> skuIdList) {
        Map<String, List<String>> skuDiscountLabelMap = new HashMap<>();
        if (CollectionUtil.isEmpty(skuIdList)) {
            return skuDiscountLabelMap;
        }
        Long screenItemId = screenItemInfo.getScreenItemId();
        if (!Objects.equals(170L, screenItemId)) {
            return skuDiscountLabelMap;
        }
        for (Long skuId : skuIdList) {
            List<String> skuIds = new ArrayList<>();
            skuIds.add(String.valueOf(skuId));
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("screenItemInfo", screenItemInfo);
            checkParam.put("skuList", skuIds);
            logger.info("RobotBuildFeaturedProductCardAttachment-->getSkuDiscountLabelMap,checkParam:{}", JsonUtil.toJSONString(checkParam));
            Map buildCouponAttachment = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildSkuConsultCouponAttachment"));
            logger.info("RobotBuildFeaturedProductCardAttachment-->getSkuDiscountLabelMap:{}", JsonUtil.toJSONString(buildCouponAttachment));
            List<String> skuDiscountLabelList = new ArrayList<>();
            if (MapUtils.isNotEmpty(buildCouponAttachment) && buildCouponAttachment.get("templateData") != null) {
                JSONObject object = (JSONObject)buildCouponAttachment.get("templateData");
                if (StringUtil.isNotEmpty(object.getString("discountDesc"))) {
                    String discountLabelName = object.getString("discountDesc");
                    skuDiscountLabelList.add(discountLabelName);
                    skuDiscountLabelMap.put(String.valueOf(skuId), skuDiscountLabelList);
                }
            }
        }
        logger.info("RobotBuildFeaturedProductCardAttachment-->getSkuDiscountLabelMap end, skuDiscountLabelMap={}", JsonUtil.toJSONString(skuDiscountLabelMap));
        return skuDiscountLabelMap;
    }
}

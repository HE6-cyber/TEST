package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.DrugInfoCacheService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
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
public class RobotBuildFeaturedCommonProductCardAttachment extends SingletonScript {

    @Autowired
    private FassExecuteService fassExecuteService;

    @Resource
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Resource
    private ExecutorService streamChatThreadPoolTaskExecutor;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;

    @Autowired
    private CommentExportRpc commentExportRpc;
    @Autowired
    private DrugInfoCacheService drugInfoCacheService;

    private static final Map<Long, String> LEF_ICON_MAP = Maps.newHashMap();

    static {
        LEF_ICON_MAP.put(173L, "https://img13.360buyimg.com/img/jfs/t1/297941/11/22933/616/68750ca7F64163853/ab380db18bff0409.png");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildFeaturedCommonProductCardAttachment.run ==>binding={}", JsonUtil.toJSONString(binding));
        if (!binding.hasVariable("product_names")) {
            logger.error("RobotBuildFeaturedCommonProductCardAttachment.run product_names为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        Map<String, Object> resultMap = new HashMap<>();
        List<String> productNames = (List<String>) binding.getVariable("product_names");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String userPin = screenItemInfo.getPin();

        // 根据算法提供的productionNames查询sku
        Map<String, List<Long>> productNameSkuIdListMap = getSkuIdsByProductNames(productNames, screenItemInfo);
        logger.info("RobotBuildFeaturedCommonProductCardAttachment.run productNameSkuIdListMap={}", JsonUtil.toJSONString(productNameSkuIdListMap));
        if (CollectionUtils.isEmpty(productNameSkuIdListMap)) {
            logger.error("RobotBuildFeaturedCommonProductCardAttachment.run productNameSkuIdListMap为空");
            return resultMap;
        }
        JSONObject jsonObject = buildTemplateData(productNameSkuIdListMap, userPin, screenItemInfo);
        resultMap.put("data", jsonObject);
        return resultMap;
    }


    private Map<String, List<Long>> reBuildGroup(Map<String, List<Long>> productNameSkuIdListMap, Map<String, List<Long>> groupedByGenericName) {
        Map<String, List<Long>> result = new HashMap<>();

        if (MapUtils.isEmpty(groupedByGenericName)) {
            return productNameSkuIdListMap;
        }


        for (Map.Entry<String, List<Long>> stringListEntry : groupedByGenericName.entrySet()) {
            //如果有通用名大于2的采用
            if (stringListEntry.getValue().size() >= 2) {
                result.put(stringListEntry.getKey(), stringListEntry.getValue());

                //将已经有分组的sku从其他分组中移除
                for (Long skuId : stringListEntry.getValue()) {
                    for (Map.Entry<String, List<Long>> listEntry : productNameSkuIdListMap.entrySet()) {
                        final List<Long> longs = listEntry.getValue();
                        if (longs.contains(skuId)) {
                            longs.remove(skuId);
                            listEntry.setValue(longs);
                        }
                    }
                }
            }
        }
        if (MapUtils.isEmpty(result)) {
            result.putAll(productNameSkuIdListMap);
        }
        logger.info("RobotBuildFeaturedCommonProductCardAttachment -> reBuildGroup | productNameSkuIdListMap:{}", JsonUtil.toJSONString(result));
        return result;
    }


    private JSONObject buildTemplateData(Map<String, List<Long>> productNameSkuIdListMap, String userPin, ScreenItemInfo screenItemInfo) {
        List<Long> productSkuIdList = productNameSkuIdListMap.values().stream()
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .distinct()
                .collect(Collectors.toList());
        logger.info("RobotBuildFeaturedCommonProductCardAttachment.run productSkuIdList={}", JsonUtil.toJSONString(productSkuIdList));

        Map<Long, String> drugGenericNameList = getDrugGenericName(productSkuIdList);

        // skuId查询sku信息以及价格
        List<String> productSkuIdStrList = productSkuIdList.stream().map(String::valueOf).collect(Collectors.toList());

        CompletableFuture<Map<String, ProductInfo>> productInfoFuture = CompletableFuture.supplyAsync(() ->
                browseHistoryApiRpc.getProductInfoIncludePrice(productSkuIdStrList, userPin), PfinderContext.executorServiceWrapper(streamChatThreadPoolTaskExecutor));


        CompletableFuture<Map<Long, Map>> commentSummarysFuture = CompletableFuture.supplyAsync(() ->
                commentExportRpc.getCommentSummarys(productSkuIdList), PfinderContext.executorServiceWrapper(streamChatThreadPoolTaskExecutor));


        Map<String, ProductInfo> productInfoBySkuIdsMap = new HashMap<>();
        Map<Long, Map> commentSummarysMap = new HashMap<>();
        try {
            productInfoBySkuIdsMap = productInfoFuture.get();
            commentSummarysMap = commentSummarysFuture.get();
        } catch (Throwable ex) {
            logger.error("RobotBuildFeaturedCommonProductCardAttachment.run ex", ex);
            return null;
        }
        if (CollectionUtils.isEmpty(productInfoBySkuIdsMap)) {
            logger.error("RobotBuildFeaturedCommonProductCardAttachment.run drugGenericNameListMap或productInfoBySkuIdsMap为空");
            return null;
        }

        Map<String, List<Long>> groupedByGenericName = drugGenericNameList.entrySet().stream()
                .collect(Collectors.groupingBy(
                        Map.Entry::getValue, // 以value分组
                        Collectors.mapping(Map.Entry::getKey, Collectors.toList()) // key组成List
                ));

        logger.info("RobotBuildFeaturedCommonProductCardAttachment -> buildTemplateData | groupedByGenericName:{}", JsonUtil.toJSONString(groupedByGenericName));
        final Map<String, List<Long>> stringListMap = reBuildGroup(productNameSkuIdListMap, groupedByGenericName);

        List<JSONObject> contentDataList = new ArrayList<>();
        for (Map.Entry<String, List<Long>> map : stringListMap.entrySet()) {
            String genericName = map.getKey();
            List<Long> skuIdList = map.getValue();
            List<JSONObject> skuList = new ArrayList<>();
            for (Long skuId : skuIdList) {
                String skuIdStr = String.valueOf(skuId);
                ProductInfo product = productInfoBySkuIdsMap.get(skuIdStr);
                if (Objects.isNull(product)) {
                    break;
                }
                JSONObject skuMap = new JSONObject();
                skuMap.put("skuImg", product.getImgDfsUrl());
                skuMap.put("addCartIcon", "xxxx");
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
            JSONObject jsonObjectSku = new JSONObject();
            jsonObjectSku.put("skuList", skuList);
            jsonObjectSku.put("skuBtnList", skuBtnList);
            jsonObjectSku.put("genericName", genericName);
            if (skuList.size() >= 2) {
                contentDataList.add(jsonObjectSku);
            }
        }
        if (CollectionUtils.isEmpty(contentDataList)) {
            logger.error("RobotBuildFeaturedCommonProductCardAttachment.run contentDataList为空 ");
            return null;
        }

        JSONObject jsonObject = new JSONObject();
        JSONObject header = new JSONObject();
        header.put("title", "为您优选的商品");
        //header.put("leftIcon", LEF_ICON_MAP.get(screenItemInfo.getScreenItemId()));
        header.put("subTitle", "依据您的情况，为您定制的解决方案");
        jsonObject.put("header", header);
        jsonObject.put("content", contentDataList);
        jsonObject.put("bgImg", "xxx");
        jsonObject.put("theme", "green");
        return jsonObject;

    }

    /**
     * 根据商品词查询主搜-查询skuIds
     *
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
                                faasParam.put("filterHaveShow", false);
                                faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");

                                // 执行调用
                                Map<String, Object> response = fassExecuteService.executeFaasScript(faasParam);
                                List<String> skuIdList = (List<String>) response.get("skuIdList");
                                if (CollectionUtils.isEmpty(skuIdList)) {
                                    skuIdList = new ArrayList<>();
                                }
                                List<Long> collect = skuIdList.stream().map(Long::valueOf).collect(Collectors.toList());
                                return collect;
                            } catch (Exception e) {
                                logger.error("RobotBuildFeaturedCommonProductCardAttachment.getSkuIdsByProductNames: {}", productName, e);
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

    /**
     * skuId查询药品通用名
     *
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

}

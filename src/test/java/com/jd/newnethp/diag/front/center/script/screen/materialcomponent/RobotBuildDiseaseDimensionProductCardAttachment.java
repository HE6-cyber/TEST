package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.bds.ms.domain.good_material.Parameter;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.o2o.StationReadExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.GoodMaterialApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.StoreInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.StoreBaseInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.MainSearchProduct;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.b2c.export.dto.address.AddressInfoDTO;
import com.jdh.o2oservice.export.angel.dto.JdhStationDto;
import com.jdh.o2oservice.export.angel.query.AddressDetail;
import com.jdh.o2oservice.export.angel.query.StationGeoForManQuery;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @ClassName RobotBuildDiseaseDimensionProductCardAttachment
 * @Author gaoyanguo3
 * @Description 大为场景下的疾病维度的商卡
 * @Date 20:40 2025/8/5
 **/
public class RobotBuildDiseaseDimensionProductCardAttachment extends SingletonScript {


    @Resource
    private ExecutorService aiStreamChatTTLThreadPoolTaskExecutor;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;

    @Autowired
    private CommentExportRpc commentExportRpc;

    @Resource
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private GoodMaterialApiServiceRpc goodMaterialApiServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private AddressInfoExportRpc addressInfoExportRpc;
    @Autowired
    private StoreInfoRpc storeInfoRpc;
    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private StationReadExportServiceRpc stationReadExportServiceRpc;

    private static String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";
    private final static Map<Long, String> jdSearchCategoryMap = new HashMap<>();
    private final static Map<Long, String> jdSearchNoCategoryMap = new HashMap<>();

    private final static Map<String, List<Object>> buttonList = new HashMap<>();

    static {

        Map<String, Object> addCartBtn = new HashMap<>();
        addCartBtn.put("title", "一键加购");
        addCartBtn.put("event", "addCart");


        Map<String, Object> buyBtn = new HashMap<>();
        buyBtn.put("title", "立即购买");
        buyBtn.put("event", "buyNow");

        List<Object> noRxBtnList = new ArrayList<>();

        noRxBtnList.add(addCartBtn);
        noRxBtnList.add(buyBtn);
        buttonList.put("1", noRxBtnList);


        List<Object> haveRxBtnList = new ArrayList<>();
        haveRxBtnList.add(addCartBtn);

        buttonList.put("2", haveRxBtnList);

    }


    private final static List<Map<String, String>> filterMapList = new ArrayList<>();

    static {
        Map<String, String> complexSort = new HashMap<>();
        complexSort.put("value", "sort_default");
        complexSort.put("name", "综合推荐");
        complexSort.put("type", "sort");
        // 是不是默认
        complexSort.put("isDefault", "1");
        filterMapList.add(complexSort);

        Map<String, String> o2oSort = new HashMap<>();
        o2oSort.put("value", "o2o_coordinates");
        o2oSort.put("name", "配送更快");
        o2oSort.put("type", "sort");
        filterMapList.add(o2oSort);

        Map<String, String> priceSort = new HashMap<>();
        priceSort.put("value", "sort_dredisprice_asc");
        priceSort.put("name", "价格最低");
        priceSort.put("type", "sort");
        filterMapList.add(priceSort);

        Map<String, String> goodEvaluateSort = new HashMap<>();
        goodEvaluateSort.put("value", "sort_good_desc");
        goodEvaluateSort.put("name", "好评最多");
        goodEvaluateSort.put("type", "sort");
        filterMapList.add(goodEvaluateSort);

        Map<String, String> salesSort = new HashMap<>();
        salesSort.put("value", "sort_totalsales15_desc");
        salesSort.put("name", "销量最多");
        salesSort.put("type", "sort");
        filterMapList.add(salesSort);

    }

    static {
        // 白名单
        jdSearchCategoryMap.put(174L, "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]");
        // 黑名单
        jdSearchNoCategoryMap.put(174L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildDiseaseDimensionProductCardAttachment.run binding={}", JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("success", false);

        Map<String, List<String>> diseaseGoodsMap = new HashMap<>();
        try {
            if (binding.hasVariable("diseaseGoodsData")) {
                diseaseGoodsMap = (Map<String, List<String>>) binding.getVariable("diseaseGoodsData");
            }
            if (MapUtil.isEmpty(diseaseGoodsMap)) {
                logger.info("RobotBuildDiseaseDimensionProductCardAttachment.run diseaseGoodsMap is empty");
                return resultMap;
            }
            // 排序规则
            List<Map<String, String>> sortFilterMapList = new ArrayList<>();
            if (binding.hasVariable("sortFilterReqList")) {
                sortFilterMapList = (List<Map<String, String>>) binding.getVariable("sortFilterReqList");
            }
            if (CollectionUtil.isEmpty(sortFilterMapList)) {
                sortFilterMapList = filterMapList.stream()
                        .filter(map -> "1".equals(map.get("isDefault")))
                        .collect(Collectors.toList());
            }
            Map<String, String> sortFilterMap = sortFilterMapList.get(0);

            String sort = sortFilterMap.get("value");

            Long screenItemId = (Long) binding.getVariable("screenItemId");
            String userPin = (String) binding.getVariable("userPin");
            String id = (String) binding.getVariable("id");
            //有tabcode，则是前端点击请求接口进入,默认值：drug
            String tabCode = (String) binding.getVariable("tabCode");
            //坐标，格式：纬度,经度
            String coordinates = null;
            if (binding.hasVariable("coordinates")) {
                coordinates = (String) binding.getVariable("coordinates");
            }
            AddressInfoDTO userAddress;
            if (StringUtil.isBlank(coordinates)) {
                userAddress = getUserAddress(userPin);
                if (Objects.nonNull(userAddress) && Objects.nonNull(userAddress.getGcLat()) && Objects.nonNull(userAddress.getGcLng())) {
                    //添加经纬度查询
                    coordinates = userAddress.getGcLat() + "," + userAddress.getGcLng();
                }
            } else {
                userAddress = null;
            }

            //添加一个上门检查的tab
            List<String> diseases = new ArrayList<>();
            if (StringUtil.isEmpty(tabCode)) {
                //构建商卡时进入，非点击
                diseases.addAll(diseaseGoodsMap.keySet());
            } else if (Objects.equals(tabCode, "homeMedicalTest")) {
                //homeMedicalTest数据，单独设置了key：diseases
                diseases.addAll(diseaseGoodsMap.remove("diseases"));
            }
            CompletableFuture<JSONObject> homeMedicalTestTabFuture = CompletableFuture.supplyAsync(() ->
                    buildHomeMedicalTestTab(diseases, userPin, id, userAddress), aiStreamChatTTLThreadPoolTaskExecutor);
            List<JSONObject> contentDataList = new ArrayList<>();
            if (MapUtil.isNotEmpty(diseaseGoodsMap)) {
                //格式：key=疾病，value={商品词，主搜结果}
                Map<String, Map<String, MainSearchProduct>> result = getDiseaseProductGoodsMap(diseaseGoodsMap, screenItemId, sort, userPin, coordinates);
                logger.info("RobotBuildDiseaseDimensionProductCardAttachment.run result={}", JsonUtil.toJSONString(result));

                // 处方药三级类目配置
                Set<Integer> rxDrugCid3List = new HashSet<>();
                String rxDrugCidConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG_NEW, "chabot_rx_drug_cid3_config");
                if (StringUtil.isNotBlank(rxDrugCidConfig)) {
                    List<Integer> list = JSON.parseArray(rxDrugCidConfig, Integer.class);
                    rxDrugCid3List.addAll(list);
                }
                if (MapUtil.isNotEmpty(result)) {
                    for (Map.Entry<String, Map<String, MainSearchProduct>> mapEntry : result.entrySet()) {
                        // 疾病
                        String diseaseName = mapEntry.getKey();
                        Map<String, MainSearchProduct> keywordSkus = mapEntry.getValue();
                        List<String> skuIdList = keywordSkus.values().stream().map(p -> p.getSkuid())
                                .collect(Collectors.toList());
                        //全部skuId
                        List<Long> skuIdLongList = keywordSkus.values().stream().map(p -> Long.valueOf(p.getSkuid()))
                                .collect(Collectors.toList());
                        List<MainSearchProduct> o2oSkuList = keywordSkus.values().stream().filter(p -> !StringUtil.isEmpty(p.getStore_id())).collect(Collectors.toList());
                        List<String> o2oSkuIdList = new ArrayList<>();
                        if (CollectionUtil.isNotEmpty(o2oSkuList)) {
                            o2oSkuIdList = o2oSkuList.stream().map(MainSearchProduct::getSkuid).collect(Collectors.toList());
                        }
                        //非o2o skuId集合
                        List<String> notO2oSkuIds = keywordSkus.values().stream().filter(p -> StringUtil.isEmpty(p.getStore_id())).map(MainSearchProduct::getSkuid).collect(Collectors.toList());

                        // 商品信息-包含价格
                        CompletableFuture<Map<String, ProductInfo>> productInfoFuture = null;
                        if (CollectionUtil.isNotEmpty(notO2oSkuIds)) {
                            productInfoFuture = CompletableFuture.supplyAsync(() ->
                                    browseHistoryApiRpc.getProductInfoIncludePrice(notO2oSkuIds, userPin), aiStreamChatTTLThreadPoolTaskExecutor);
                        }
                        CompletableFuture<Map<String, ProductInfo>> o2oProductInfoFuture = null;
                        if (CollectionUtil.isNotEmpty(o2oSkuIdList)) {
                            o2oProductInfoFuture = CompletableFuture.supplyAsync(() ->
                                    browseHistoryApiRpc.getProductInfoIncludePriceForO2O(o2oSkuList, skuIdList, userPin), aiStreamChatTTLThreadPoolTaskExecutor);
                        }

                        // sku 卖点
                        CompletableFuture<Map<String, List<String>>> goodMaterialSellPointFuture = CompletableFuture.supplyAsync(() ->
                                getGoodMaterialSellPoint(skuIdList, userPin), aiStreamChatTTLThreadPoolTaskExecutor);

                        // 评价信息
                        CompletableFuture<Map<Long, Map>> commentSummaryFuture = CompletableFuture.supplyAsync(() ->
                                commentExportRpc.getCommentSummarys(skuIdLongList), aiStreamChatTTLThreadPoolTaskExecutor);

                        // 自营标记
                        CompletableFuture<Map<Long, Integer>> skuIdToGoodsTypeFuture = CompletableFuture.supplyAsync(() ->
                                        skuIdLongList.parallelStream()
                                                .map(skuId -> {
                                                    Integer goodsType = null;
                                                    try {
                                                        goodsType = goodsTypeDiscerner.discern(skuId);
                                                    } catch (Exception e) {
                                                    }
                                                    return goodsType != null ? new AbstractMap.SimpleEntry<>(skuId, goodsType) : null;
                                                })
                                                .filter(Objects::nonNull)
                                                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)),
                                aiStreamChatTTLThreadPoolTaskExecutor
                        );

                        Map<String, ProductInfo> productInfoBySkuIdsMap = new HashMap<>();
                        Map<Long, Map> commentSummarysMap = new HashMap<>();
                        Map<String, List<String>> goodMaterialSellPointMap = new HashMap<>();
                        Map<Long, Integer> skuIdToGoodsTypeMap = new HashMap<>();
                        try {
                            if (Objects.nonNull(productInfoFuture)) {
                                productInfoBySkuIdsMap.putAll(productInfoFuture.get());
                            }
                            if (Objects.nonNull(o2oProductInfoFuture)) {
                                productInfoBySkuIdsMap.putAll(o2oProductInfoFuture.get());
                            }
                            commentSummarysMap = commentSummaryFuture.get(2, TimeUnit.SECONDS);
                            goodMaterialSellPointMap = goodMaterialSellPointFuture.get(2, TimeUnit.SECONDS);
                            skuIdToGoodsTypeMap = skuIdToGoodsTypeFuture.get(2, TimeUnit.SECONDS);
                        } catch (Throwable ex) {
                            logger.error("RobotBuildDiseaseDimensionProductCardAttachment.run.run ex", ex);
                        }
                        if (MapUtil.isEmpty(productInfoBySkuIdsMap)) {
                            continue;
                        }


                        // 每一个tab的数据
                        JSONObject jsonObject = new JSONObject();
                        JSONObject paramInfo = new JSONObject();
                        Map<String, Object> diseaseGoodsData = new HashMap<>();
                        diseaseGoodsData.put(diseaseName, diseaseGoodsMap.get(diseaseName));
                        paramInfo.put("diseaseGoodsData", diseaseGoodsData);
                        paramInfo.put("id", id);
                        paramInfo.put("tabCode", "drug");
                        jsonObject.put("paramReq", paramInfo);
                        List<JSONObject> skuList = new ArrayList<>();
                        boolean haveRxDrug = false;
                        for (Map.Entry<String, MainSearchProduct> keywordSku : keywordSkus.entrySet()) {
                            String skuIdStr = keywordSku.getValue().getSkuid();
                            ProductInfo product = productInfoBySkuIdsMap.get(skuIdStr);
                            if (Objects.isNull(product)) {
                                continue;
                            }
                            JSONObject skuMap = new JSONObject();
                            skuMap.put("skuImg", product.getImgDfsUrl());
                            skuMap.put("skuId", product.getSkuId());
                            skuMap.put("skuName", product.getSkuName());
                            skuMap.put("skuPrice", product.getJdPrice());
                            skuMap.put("skuShowTitle", keywordSku.getKey());
                            skuMap.put("showPrice", product.getShowPrice());
                            skuMap.put("linePrice", product.getLinePrice());
                            skuMap.put("finalPrice", product.getFinalPrice());
                            String s = "https://item.jd.com/" + skuIdStr + ".html";
                            skuMap.put("linkUrl", s);
                            if (skuMap.containsKey("linkUrl")) {
                                skuMap.put("clickType", "link");
                            }
                            Long skuId = Long.valueOf(skuIdStr);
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
                            if (StringUtil.isNotEmpty(keywordSku.getValue().getStore_id())) {
                                skuMap.put("agingtext", keywordSku.getValue().getAgingtext());
                                skuMap.put("store_timeliness", keywordSku.getValue().getStore_timeliness());
                                skuMap.put("iconText2", "秒送");
                                //放入商家id
                                skuMap.put("store_id", keywordSku.getValue().getStore_id());
                                //根据商家id获取商家名称
                                StoreBaseInfo storeBaseInfo = storeInfoRpc.queryStoreInfo(Long.parseLong(keywordSku.getValue().getStore_id()));
                                if (storeBaseInfo != null) {
                                    Map<String, String> storeTagInfo = storeBaseInfo.getStoreTagInfo();
                                    if (MapUtil.isNotEmpty(storeTagInfo)) {
                                        String storeNature = storeTagInfo.get("store_nature");
                                        if (StringUtil.isNotBlank(storeNature) && "1".equals(storeNature)) {
                                            skuMap.put("iconText", "自营");
                                        }
                                    }
                                }
                                skuMap.put("vender_id", keywordSku.getValue().getVender_id());
                                //放入门店的跳转地址
                                String storeUrl = "openapp.jdmobile://virtual?params={\"category\":\"jump\",\"des\":\"jdmp\",\"appId\":\"B594E1702946F919D4B3B9C0DA5B4985\",\"vapptype\":\"1\",\"path\":\"pages/index/index.html\",\"mpMode\":\"1\",\"scene\":\"idyde0\",\"param\":{\"storeId\":\"{storeId}\", \"venderId\":\"{venderId}\",\"source\":\"medi_channel_feeds_jump_storehome\",\"bizType\":1,\"skuId\":\"{skuId}\"}}";
                                skuMap.put("store_url", storeUrl.replace("{storeId}", keywordSku.getValue().getStore_id()).replace("{venderId}", keywordSku.getValue().getVender_id()).replace("{skuId}", skuIdStr));
                                haveRxDrug = true;
                            } else {
                                //自营标识
                                try {
                                    Integer goodsType = skuIdToGoodsTypeMap.get(skuId);
                                    if (Objects.nonNull(goodsType)) {
                                        // 返回结果就是识别出的商品类型   10：自营
                                        skuMap.put("iconText", goodsType == 10 ? "自营" : null);
                                    }
                                } catch (NumberFormatException e) {
                                }
                                Integer catId3 = product.getCatid();
                                // 判断是否是处方药
                                if (Objects.nonNull(catId3) && rxDrugCid3List.contains(catId3)) {
                                    haveRxDrug = true;
                                }
                            }
                            // sku 卖点信息
                            List<String> sellPointList = goodMaterialSellPointMap.get(skuIdStr);
                            skuMap.put("skuSellPoint", sellPointList);
                            skuList.add(skuMap);
                        }
                        if (CollectionUtil.isEmpty(skuList)) {
                            continue;
                        }
                        jsonObject.put("skuList", skuList);
                        String haveRx = "1";
                        if (haveRxDrug) {
                            haveRx = "2";
                        }
                        jsonObject.put("haveRxSku", haveRx);
                        jsonObject.put("disease", diseaseName);
                        jsonObject.put("skuBtnList", buttonList.get(haveRx));
                        jsonObject.put("totalSkuInfo", "共" + skuIdList.size() + "个商品");
                        contentDataList.add(jsonObject);
                    }
                }
            }
            JSONObject homeMedicalTestTab = homeMedicalTestTabFuture.get(3, TimeUnit.SECONDS);
            if (Objects.nonNull(homeMedicalTestTab) && !homeMedicalTestTab.isEmpty()) {
                contentDataList.add(homeMedicalTestTab);
            }
            if (CollectionUtil.isEmpty(contentDataList) && StringUtil.isEmpty(tabCode)) {
                logger.info("RobotBuildDiseaseDimensionProductCardAttachment.run 处理后的contentList为空");
                return resultMap;
            }
            JSONObject jsonObject = new JSONObject();
            JSONObject header = new JSONObject();
            header.put("title", "推荐方案");
            header.put("leftIcon", "https://img10.360buyimg.com/img/jfs/t1/311937/8/24028/705/68956b46F0ac11cdc/f3859c330db8b1d1.png");
            header.put("filterInfo", filterMapList);
            header.put("filterIcon", "xxxx");
            jsonObject.put("header", header);
            jsonObject.put("content", contentDataList);
            resultMap.put("data", jsonObject);
            resultMap.put("success", true);
        } catch (Throwable ex) {
            logger.error("RobotBuildDiseaseDimensionProductCardAttachment.run ex", ex);
        }
        return resultMap;
    }


    /**
     * 调用主搜
     *
     * @param diseaseGoodsMap
     * @param screenItemId
     * @return
     */
    @NotNull
    private Map<String, Map<String, MainSearchProduct>> getDiseaseProductGoodsMap(Map<String, List<String>> diseaseGoodsMap, Long screenItemId, String sort, String userPin, String coordinates) {
        Map<String, Map<String, MainSearchProduct>> result = diseaseGoodsMap.entrySet().parallelStream()
                .map(entry -> {
                    String disease = entry.getKey();
                    Map<String, MainSearchProduct> skuProductMap = null;
                    List<String> goodsList = entry.getValue();
                    // goodsList也可用并行流，聚合到一个Map<skuId, ProductJson>
                    skuProductMap = goodsList.parallelStream()
                            .map(keyword -> {
                                String url = processRequestUrl(screenItemId, keyword, sort, userPin, coordinates);
                                List<MainSearchProduct> mainSearchProducts = jdSearchRequest(url);
                                if (Objects.equals(sort, "o2o_coordinates") && (Objects.isNull(mainSearchProducts) || mainSearchProducts.isEmpty())) {
                                    Optional<Map<String, String>> defaultFilt = filterMapList.stream().filter(map -> "1".equals(map.get("isDefault"))).findFirst();
                                    if (!defaultFilt.isPresent()) {
                                        return null;
                                    }
                                    String sortDefault = defaultFilt.get().get("value");
                                    url = processRequestUrl(screenItemId, keyword, sortDefault, userPin, coordinates);
                                    mainSearchProducts = jdSearchRequest(url);
                                }
                                // 只要第一个商品
                                if (mainSearchProducts != null && !mainSearchProducts.isEmpty()) {
                                    MainSearchProduct product = mainSearchProducts.get(0); // 这里只取第一个，你可以改成for循环全部处理
                                    if (StringUtil.isNotBlank(product.getSkuid())) {
                                        // Product对象转为json字符串存
                                        return new AbstractMap.SimpleEntry<>(keyword, product);
                                    }
                                }
                                return null;
                            })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));
                    return new AbstractMap.SimpleEntry<>(disease, skuProductMap);
                })
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        return result;
    }


    private String processRequestUrl(Long itemId, String searchKeyword, String sortPreference, String userPin, String coordinates) {
        StringBuilder requestUrl = new StringBuilder(jdSearchUrlTemplate);
        Map<String, Object> paramsMap = new HashMap<>();
        final String noCategoryStr = jdSearchNoCategoryMap.get(itemId);
        String filtTypeStr = "";
        if (StringUtil.isNotBlank(noCategoryStr)) {
            filtTypeStr = noCategoryStr;
        }
        //排序
        if (StringUtil.isNotBlank(sortPreference)) {
            if (Objects.equals("o2o_coordinates", sortPreference) && StringUtil.isNotBlank(coordinates)) {
                String o2oParams = "&ignore_filt_type=lbs_exclude,8&pack_by_store=yes&store_sku_num=10&recall_source=os&jddj=2";
                requestUrl.append(o2oParams);
                paramsMap.put("o2o_coordinates", coordinates);
            } else {
                paramsMap.put("sort_type", sortPreference);
            }
        }

        if (StringUtil.isNotBlank(filtTypeStr)) {
            paramsMap.put("filt_type", filtTypeStr);
        }
        paramsMap.put("key", searchKeyword);
        paramsMap.put("pagesize", 1);
        paramsMap.put("user_pin", userPin);
        paramsMap.put("page", 1);

        for (Map.Entry<String, Object> param : paramsMap.entrySet()) {
            requestUrl.append("&");
            requestUrl.append(param.getKey());
            requestUrl.append("=");
            requestUrl.append(param.getValue());
        }
        if (StringUtil.isNotEmpty(jdSearchCategoryMap.get(itemId))) {
            requestUrl.append("&expression_key=");
            requestUrl.append(jdSearchCategoryMap.get(itemId));
        }
        logger.info("RobotBuildDiseaseDimensionProductCardAttachment -> processRequestUrl | requestUrl:{}", requestUrl.toString());
        return requestUrl.toString();
    }

    /**
     * sku- 卖点
     *
     * @param skuIds
     * @param pin
     * @return
     */
    private Map<String, List<String>> getGoodMaterialSellPoint(List<String> skuIds, String pin) {
        if (CollectionUtil.isEmpty(skuIds)) {
            return new HashMap<>();
        }
        Parameter parameter = new Parameter();
        parameter.setSkuid(skuIds);
        parameter.setPin(pin);
        parameter.setProject_id(Arrays.asList("sellpoint"));
        parameter.setTag(Arrays.asList("00000"));
        parameter.setPageIdx(1);
        parameter.setSid(6);
        parameter.setToken("800daf47-bc18-4a10-a31e-91718c7280f5jdos1021590prod");
        parameter.setExt("智能药师");
        Map<String, List<String>> resultMap = new HashMap<>();
        Map<String, Object> result = goodMaterialApiServiceRpc.query(parameter);
        if (!CollectionUtils.isEmpty(result)) {
            List<JSONObject> resultList = (List<JSONObject>) result.getOrDefault("result", new ArrayList<>());
            for (JSONObject jsonObject : resultList) {
                String skuId = jsonObject.getString("skuid");
                JSONObject contentJsonObj = jsonObject.getJSONObject("content");
                if (!contentJsonObj.isEmpty()) {
                    JSONArray jsonArray = contentJsonObj.getJSONArray("sellpoint");
                    if (!CollectionUtil.isEmpty(jsonArray)) {
                        List<String> sellPointList = jsonArray.toJavaList(String.class);
                        resultMap.put(skuId, sellPointList);
                    }
                }
            }
        }
        return resultMap;
    }


    /**
     * 获取用户默认收货地址的经纬度信息
     *
     * @param userPin
     * @return
     */
    private AddressInfoDTO getUserAddress(String userPin) {
        if (Objects.isNull(userPin)) {
            return null;
        }
        //默认收货地址取三级地址
        List<AddressInfoDTO> addressInfoDTOS = addressInfoExportRpc.queryAddressList(userPin);
        AddressInfoDTO addressInfoDTO = null;
        if (CollectionUtil.isNotEmpty(addressInfoDTOS)) {
            addressInfoDTO = addressInfoDTOS.stream().filter(AddressInfoDTO::isAddressDefault).findFirst().orElse(null);
        }
        return addressInfoDTO;
    }

    private List<MainSearchProduct> jdSearchRequest(String requestUrl) {
        String searchResult = HttpUtil.getForEntity(requestUrl, null);
        if (StringUtil.isNotEmpty(searchResult)) {
            JSONObject jsonObject = JsonUtil.parseObject(searchResult);
            if (jsonObject.containsKey("Paragraph")) {
                List<Map> paragraphs = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("Paragraph")), Map.class);
                if (CollectionUtil.isNotEmpty(paragraphs)) {
                    List<MainSearchProduct> result = new ArrayList<>();
                    for (Map paragraph : paragraphs) {
                        result.add(new MainSearchProduct(JSON.parseObject(JSON.toJSONString(paragraph))));
                    }
                    logger.info("RobotBuildDiseaseDimensionProductCardAttachment-->jdSearchRequest，result={}", JsonUtil.toJSONString(result));
                    return result;
                }
            }
        }
        return null;
    }

    private JSONObject buildHomeMedicalTestTab(List<String> diseases, String userPin, String id, AddressInfoDTO userAddress) {
        logger.info("RobotBuildDiseaseDimensionProductCardAttachment-->buildHomeMedicalTestTab，diseases={}", JsonUtil.toJSONString(diseases));
        if (CollectionUtil.isEmpty(diseases) || Objects.isNull(userAddress) || StringUtil.isEmpty(userAddress.getFullAddress())) {
            logger.info("RobotBuildDiseaseDimensionProductCardAttachment-->buildHomeMedicalTestTab，userAddress is null");
            return null;
        }
        StationGeoForManQuery manQuery = new StationGeoForManQuery();
        List<AddressDetail> addressDetails = new ArrayList<>();
        AddressDetail addressDetail = new AddressDetail();
        addressDetail.setAddressId(String.valueOf(userAddress.getId()));
        addressDetail.setFullAddress(userAddress.getFullAddress());
        addressDetails.add(addressDetail);
        manQuery.setAddressDetailList(addressDetails);
        String doctorDiseaseTestItemSkuPoolKey = RobotRedisKeyUtil.getRobotDoctorDiseaseTestItemSkuPoolKey();
        Map<Long, JSONObject> skuTestItemMap = new HashMap<>();
        Long firstSkuId = null;
        List<CompletableFuture<Long>> promiseFutures = new ArrayList<>();
        for (String dise : diseases) {
            String diseSkuCache = jimRedisService.hGet(doctorDiseaseTestItemSkuPoolKey, dise);
            if (StringUtil.isNotEmpty(diseSkuCache)) {
                JSONObject diseSku = JsonUtil.parseObject(diseSkuCache);
                long skuId = diseSku.getLongValue("skuId");
                if (!skuTestItemMap.containsKey(skuId)) {
                    skuTestItemMap.put(skuId, diseSku);
                    promiseFutures.add(CompletableFuture.supplyAsync(() -> {
                        Set<Long> skuNos = new HashSet<>();
                        skuNos.add(skuId);
                        manQuery.setSkuNos(skuNos);
                        List<JdhStationDto> jdhStationDtos = stationReadExportServiceRpc.queryJdhStationGeoForMan(manQuery);
                        if(CollectionUtil.isNotEmpty(jdhStationDtos)) {
                            return skuId;
                        }
                        return null;
                    }, aiStreamChatTTLThreadPoolTaskExecutor));
                }
            }
        }
        if(CollectionUtil.isEmpty(promiseFutures)){
            logger.info("RobotBuildDiseaseDimensionProductCardAttachment-->buildHomeMedicalTestTab diseases have no sku config");
            return null;
        }
        for (CompletableFuture<Long> promiseFuture : promiseFutures) {
            try {
                firstSkuId = promiseFuture.get(1, TimeUnit.SECONDS);
                if(Objects.nonNull(firstSkuId)){
                    break;
                }
            } catch (Exception e) {
                logger.warn("RobotBuildDiseaseDimensionProductCardAttachment-->buildHomeMedicalTestTab queryJdhStationGeoForMan timeout");
            }
        }
        if (Objects.isNull(firstSkuId)) {
            logger.warn("RobotBuildDiseaseDimensionProductCardAttachment-->buildHomeMedicalTestTab firstSkuId is null");
            return null;
        }

        List<String> skuIdsStr = Collections.singletonList(firstSkuId.toString());
        List<Long> skuIdLong = Collections.singletonList(firstSkuId);
        Map<String, ProductInfo> productInfos = browseHistoryApiRpc.getProductInfoIncludePrice(skuIdsStr, userPin);

        // sku 卖点
        Map<String, List<String>> goodMaterialSellPoints = getGoodMaterialSellPoint(skuIdsStr, userPin);

        // 评价信息
        Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(skuIdLong);

        // 每一个tab的数据
        JSONObject jsonObject = new JSONObject();
        JSONObject paramInfo = new JSONObject();
        Map<String, Object> diseaseGoodsData = new HashMap<>();
        diseaseGoodsData.put("diseases", diseases);
        paramInfo.put("diseaseGoodsData", diseaseGoodsData);
        paramInfo.put("tabCode", "homeMedicalTest");
        paramInfo.put("id", id);
        jsonObject.put("paramReq", paramInfo);
        List<JSONObject> skuList = new ArrayList<>();
        for (Long skuId : skuIdLong) {
            ProductInfo product = productInfos.get(skuId.toString());
            if (Objects.isNull(product)) {
                continue;
            }
            JSONObject skuMap = new JSONObject();
            skuMap.put("skuImg", product.getImgDfsUrl());
            skuMap.put("skuId", product.getSkuId());
            skuMap.put("skuName", product.getSkuName());
            skuMap.put("skuPrice", product.getJdPrice());
            skuMap.put("skuShowTitle", skuTestItemMap.get(skuId).getString("skuName"));
            skuMap.put("showPrice", product.getShowPrice());
            skuMap.put("linePrice", product.getLinePrice());
            skuMap.put("finalPrice", product.getFinalPrice());
            String s = "https://item.jd.com/" + skuId + ".html";
            skuMap.put("linkUrl", s);
            if (skuMap.containsKey("linkUrl")) {
                skuMap.put("clickType", "link");
            }
            if (MapUtils.isNotEmpty(commentSummarys) && commentSummarys.containsKey(skuId)) {
                Map map1 = commentSummarys.get(skuId);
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
                logger.warn("RobotBuildDiseaseDimensionProductCardAttachment-->buildHomeMedicalTestTa discern error", e);
            }

            // sku 卖点信息
            List<String> sellPointList = goodMaterialSellPoints.get(skuId.toString());
            skuMap.put("skuSellPoint", sellPointList);
            skuList.add(skuMap);
        }
        if (CollectionUtil.isEmpty(skuList)) {
            return null;
        }
        jsonObject.put("skuList", skuList);
        jsonObject.put("disease", "到家快检(上门服务)");
        jsonObject.put("skuBtnList", new ArrayList<>());
        jsonObject.put("totalSkuInfo", "共" + skuIdLong.size() + "个商品");
        return jsonObject;
    }
}

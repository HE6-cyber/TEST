package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.bds.ms.domain.good_material.Parameter;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.product.export.dto.DpgInfoDetailDTO;
import com.jd.medicine.product.export.param.DpgDetailInfoQueryParam;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.GoodMaterialApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.DrugInfoCacheService;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.diag.front.center.service.utils.ScreenItemInfoUtil;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * 模型返回的联合用药--skuId维度
 */

public class BuildCombinationMedicationSkuCardAttachment extends SingletonScript {



    @Autowired
    private VegaService vegaService;

    @Resource
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    /**
     * 联合用药套组
     */
    @Autowired
    private SkuStockServiceRpc skuStockServiceRpc;

    @Autowired
    private GoodMaterialApiServiceRpc goodMaterialApiServiceRpc;

    @Autowired
    private FassExecuteService fassExecuteService;

    @Autowired
    private DrugInfoCacheService drugInfoCacheService;

    @Autowired
    private ExecutorService aiStreamChatBusinessTTLThreadPoolTaskExecutor;

    /**
     * 联合用药卡片构建
     *
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("BuildCombinationMedicationSkuCardAttachment-->run={}", JsonUtil.toJSONString(binding));
        try {
            if (!binding.hasVariable("screenItemInfo")) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            List<JSONObject> drugNameList= (List<JSONObject>) binding.getVariable("combinationMedicationIntentDrugNames");
            if (CollectionUtils.isEmpty(drugNameList)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            String drugCombinationSource = (String) binding.getVariable("drugCombinationSource");
            Map<String, List<JSONObject>> drugDetailInfoMap = (Map<String, List<JSONObject>>) binding.getVariable("drugDetailInfoMap");
            Long drugSkuId = null;
            if (binding.hasVariable("drugSkuId") && Objects.nonNull(binding.getVariable("drugSkuId"))) {
                drugSkuId = Long.valueOf(binding.getVariable("drugSkuId").toString());
            }
            String  userPin = screenItemInfo.getPin();
            logger.info("BuildCombinationMedicationSkuCardAttachment drugNameList={}, userPin={}, drugSkuId={}",JsonUtil.toJSONString(drugNameList), userPin,drugSkuId);

            List<DpgInfoDetailDTO> filtersList = buildFiltersList(drugNameList, drugCombinationSource);
            logger.info("BuildCombinationMedicationSkuCardAttachment filtersList={}", ChatbotJsonUtils.toJSONString(filtersList));
            JSONObject jsonObject = buildCombinationMedicationCard(userPin, filtersList, drugSkuId, screenItemInfo, drugDetailInfoMap);
            if (jsonObject != null) {
                JSONObject cardTemplate = getCardTemplate(jsonObject, screenItemInfo);
                return cardTemplate;
            }
            return null;
        }catch (Throwable ex){
            logger.error("BuildCombinationMedicationSkuCardAttachment ex",ex);
        }
        return null;
    }

    private List<DpgInfoDetailDTO> buildFiltersList(List<JSONObject> drugNameList, String drugCombinationSource) {
        // 查询药品信息，获取药品类目，过滤药品类目，并且只取满足条件的三个数组
        List<DpgInfoDetailDTO> filtersList = new ArrayList<>();
        for (JSONObject drugInfo : drugNameList) {
            DpgInfoDetailDTO dpgInfoDetailDTO = new DpgInfoDetailDTO();
            dpgInfoDetailDTO.setMainGenericName(drugInfo.getString("Drug1"));
            dpgInfoDetailDTO.setMatchGenericName(drugInfo.getString("Drug2"));
            DpgInfoDetailDTO dto = getDpgInfoDetailDTO(drugInfo, drugCombinationSource);
            if (Objects.nonNull(dto)){
                dpgInfoDetailDTO.setPharmacistReview(dto.getPharmacistReview());
                dpgInfoDetailDTO.setSaleTags(dto.getSaleTags());
            }
            filtersList.add(dpgInfoDetailDTO);
        }
        filtersList = filtersList.stream().limit(3).collect(Collectors.toList());
        return filtersList;
    }

    private DpgInfoDetailDTO getDpgInfoDetailDTO(JSONObject drugInfo, String drugCombinationSource) {
        DpgInfoDetailDTO result = null;
        if (StringUtil.isNotBlank(drugCombinationSource) && Objects.equals("1", drugCombinationSource)) {
            String drugGenericName = drugInfo.getString("Drug1");
            String matchGenericName = drugInfo.getString("Drug2");
            List<DpgInfoDetailDTO> dpgInfoDetailDTOS = getDpgInfoDetailDTOS(drugGenericName);
            if (CollectionUtil.isNotEmpty(dpgInfoDetailDTOS)){
                result = dpgInfoDetailDTOS.stream().filter(dpgInfoDetailDTO1 -> Objects.equals(dpgInfoDetailDTO1.getMainGenericName(), drugGenericName) && Objects.equals(dpgInfoDetailDTO1.getMatchGenericName(), matchGenericName)).findFirst().orElse(null);
            }
        }else {
            result = new DpgInfoDetailDTO();
            List<String> labelList = (List<String>)drugInfo.get("Label");
            StringBuilder builder = new StringBuilder();
            for (String label : labelList) {
                String trim = label.trim();
                if (StringUtil.isNotBlank(trim)){
                    builder.append(trim).append(",");
                }
            }
            String saleTags = builder.toString();
            result.setSaleTags(saleTags);
            result.setPharmacistReview(drugInfo.getString("Function"));
        }
        return result;
    }

    @NotNull
    private static JSONObject getCardTemplate(JSONObject jsonObject, ScreenItemInfo screenItemInfo) {
        Map cardData = new HashMap();
        cardData.put("msgType", "template2");
        cardData.put("nativeId", "00010257");
        cardData.put("templateData", jsonObject);
        cardData.put("screenChatSort", ScreenItemInfoUtil.getScreenChatSort(screenItemInfo));

        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "00010257");
        resultAddChat.put("nativeId", "00010257");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", cardData);
        return resultAddChat;
    }


    /**
     * 构建联合用药卡片
     *
     * @param userPin
     * @param filtersList
     * @param screenItemInfo
     * @param drugDetailInfoMap
     * @return
     */
    private JSONObject buildCombinationMedicationCard(String userPin, List<DpgInfoDetailDTO> filtersList, Long drugSkuId, ScreenItemInfo screenItemInfo, Map<String, List<JSONObject>> drugDetailInfoMap) {
        if (CollectionUtil.isEmpty(filtersList)){
            return null;
        }
        String drugGenericName = "";
        if (Objects.nonNull(drugSkuId)) {
            Map<String, String> drugInfoFromCache = drugInfoCacheService.getDrugInfoFromCache(drugSkuId);
            drugGenericName = drugInfoFromCache.get("genericName");
        }
        // 药品通用名查询sku
        Map<String,String>  drugGenericNameSkuIdMaps = getSkuIdInfo(filtersList, screenItemInfo, drugGenericName, drugSkuId, drugDetailInfoMap);
        List<String> drugGenericNameList = new ArrayList<>();
        for (DpgInfoDetailDTO dpgInfoDetailDTO : filtersList) {
            if (drugGenericNameList.contains(dpgInfoDetailDTO.getMainGenericName())){
                continue;
            }
            drugGenericNameList.add(dpgInfoDetailDTO.getMainGenericName());
        }
        // 提取 Map 的 value，转换为 List<Long>
        List<String> skuIds = new ArrayList<>(drugGenericNameSkuIdMaps.values());
        Map<String,List<String>>  goodMaterialSellPoint =getGoodMaterialSellPoint(skuIds,userPin);
        // skuId查优惠券信息
        Map<String, List<String>> skuDiscountLabelMap = getSkuDiscountLabelMap(screenItemInfo, skuIds);
        // skuId查询sku信息以及价格
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(skuIds, userPin);

        List<JSONObject> contentList= new ArrayList<>();
        Set<String>  existSkuInfo =new HashSet<>();
        for (DpgInfoDetailDTO dpgInfoDetailDTO : filtersList) {
            String mainGenericName = dpgInfoDetailDTO.getMainGenericName();
            String matchGenericName = dpgInfoDetailDTO.getMatchGenericName();
            String skuId = drugGenericNameSkuIdMaps.get(mainGenericName);

            String matchSkuId = drugGenericNameSkuIdMaps.get(matchGenericName);
            if (StringUtil.hasBlank(skuId,matchSkuId)){
                continue;
            }
            String existKey = skuId+":"+matchSkuId;
            if (existSkuInfo.contains(existKey)){
                continue;
            }
            ProductInfo productInfo = productInfoBySkuIds.get(skuId);
            ProductInfo matchProductInfo = productInfoBySkuIds.get(matchSkuId);
            if (Objects.isNull(productInfo) || Objects.isNull(matchProductInfo)){
                continue;
            }
            List<ProductInfo> products =new ArrayList<>();
            products.add(productInfo);
            products.add(matchProductInfo);
            JSONObject jsonObjectSku =new JSONObject();
            String saleTags = dpgInfoDetailDTO.getSaleTags();
            List<String> saleTagList = new ArrayList<>();
            if (StringUtil.isNotBlank(saleTags)){
                saleTagList = Arrays.stream(saleTags.split("[,，]")).map(String::trim).limit(3).collect(Collectors.toList());
            }
            jsonObjectSku.put("saleTags",saleTagList);
            if (StringUtil.isNotBlank(dpgInfoDetailDTO.getPharmacistReview())){
                jsonObjectSku.put("pharmacistReviewTitle","药师点评");
                jsonObjectSku.put("pharmacistReview",dpgInfoDetailDTO.getPharmacistReview());
            }


            List<JSONObject> skuList = new ArrayList<>();
            for (ProductInfo product : products) {
                String productSkuId = product.getSkuId();
                List<String> sellPointList = goodMaterialSellPoint.get(productSkuId);
                JSONObject skuMap =new JSONObject();
                skuMap.put("skuSellPoint", sellPointList);
                skuMap.put("skuImg", product.getImgDfsUrl());
                skuMap.put("skuId", product.getSkuId());
                skuMap.put("couponList", skuDiscountLabelMap.get(product.getSkuId()));
                skuMap.put("skuName", product.getSkuName());
                skuMap.put("skuPrice", product.getJdPrice());
                skuMap.put("showPrice", product.getShowPrice());
                skuMap.put("linePrice", product.getLinePrice());
                String s = "https://item.jd.com/" + productSkuId + ".html";
                skuMap.put("linkUrl", s);
                if (skuMap.containsKey("linkUrl")) {
                    skuMap.put("clickType", "link");
                }
                //自营标识
                try {
                    int goodsType = goodsTypeDiscerner.discern(Long.parseLong(skuId));
                    // 返回结果就是识别出的商品类型   10：自营
                    skuMap.put("iconText", goodsType == 10 ? "自营" : null);
                } catch (NumberFormatException e) {
                }
                skuList.add(skuMap);
            }
            jsonObjectSku.put("skuList", skuList);
            //如果没有按钮则不显示底部按钮
            if (CollectionUtil.isNotEmpty(skuIds)) {
                //底部按钮
                List skuBtnList = new ArrayList();
                Map btn2 = new HashMap();
                btn2.put("text", "立即购买");
                btn2.put("linkUrl", "");
                btn2.put("clickType", "toBuy");
                skuBtnList.add(btn2);
                jsonObjectSku.put("skuBtnList", skuBtnList);
            }
            existSkuInfo.add(existKey);
            contentList.add(jsonObjectSku);
        }

        if (CollectionUtil.isEmpty(contentList)){
            logger.error("BuildCombinationMedicationSkuCardAttachment.buildCombinationMedicationCard 卡片内容构建为空");
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        JSONObject header =new JSONObject();
        String title = "联合用药搭配方案";
        if (drugGenericNameList.size() == 1){
            title = drugGenericNameList.get(0) + "联合用药搭配方案";
        }
        header.put("title", title);
        header.put("backgroundImage", "https://img12.360buyimg.com/imagetools/jfs/t1/277171/3/2893/49553/67d38fb5Fb5848643/e760537eadad0f6f.png");
        header.put("subTitle", "请根据需要，选择价格合适的药品购买");
        jsonObject.put("header",header);
        jsonObject.put("content",contentList);
        jsonObject.put("bgImg", "xxx");
        jsonObject.put("theme", "green");
        logger.info("BuildCombinationMedicationSkuCardAttachment-->buildCombinationMedicationCard end, jsonObject={}", JsonUtil.toJSONString(jsonObject));
        return jsonObject;
    }

    private Map<String, List<String>> getSkuDiscountLabelMap(ScreenItemInfo screenItemInfo, List<String> skuIdList) {
        Map<String, List<String>> skuDiscountLabelMap = new HashMap<>();
        if (CollectionUtil.isEmpty(skuIdList)) {
            return skuDiscountLabelMap;
        }
        for (String skuId : skuIdList) {
            List<String> skuIds = new ArrayList<>();
            skuIds.add(skuId);
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("screenItemInfo", screenItemInfo);
            checkParam.put("skuList", skuIds);
            logger.info("BuildCombinationMedicationSkuCardAttachment-->getSkuDiscountLabelMap,checkParam:{}", JsonUtil.toJSONString(checkParam));
            Map buildCouponAttachment = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildSkuConsultCouponAttachment"));
            logger.info("BuildCombinationMedicationSkuCardAttachment-->getSkuDiscountLabelMap:{}", JsonUtil.toJSONString(buildCouponAttachment));
            List<String> skuDiscountLabelList = new ArrayList<>();
            if (MapUtils.isNotEmpty(buildCouponAttachment) && buildCouponAttachment.get("templateData") != null) {
                JSONObject object = (JSONObject)buildCouponAttachment.get("templateData");
                if (StringUtil.isNotEmpty(object.getString("discountDesc"))) {
                    String discountLabelName = object.getString("discountDesc");
                    skuDiscountLabelList.add(discountLabelName);
                    skuDiscountLabelMap.put(skuId, skuDiscountLabelList);
                }
            }
        }
        logger.info("BuildCombinationMedicationSkuCardAttachment-->getSkuDiscountLabelMap end, skuDiscountLabelMap={}", JsonUtil.toJSONString(skuDiscountLabelMap));
        return skuDiscountLabelMap;
    }

    /**
     * 构建通用名和skuId映射关系
     *
     * @param filtersList
     * @param screenItemInfo
     * @param drugSkuId
     * @param drugDetailInfoMap
     * @return
     */
    private Map<String,String>  getSkuIdInfo(List<DpgInfoDetailDTO> filtersList, ScreenItemInfo screenItemInfo, String drugGenericName, Long drugSkuId, Map<String, List<JSONObject>> drugDetailInfoMap){
        Map<String,String> skuInfos = new HashMap<>();
        if (CollectionUtil.isEmpty(filtersList)){
            return skuInfos;
        }

        String traceId = TraceUtils.getTraceId();
        for (DpgInfoDetailDTO dpgInfo : filtersList) {
            String mainGenericName = dpgInfo.getMainGenericName();
            String matchGenericName = dpgInfo.getMatchGenericName();
            // 主品通用名相同的，优先咨询的sku，其次再是调用主搜+pin检索返回sku
            String mainSkuId;
            String matchSkuId;
            if (Objects.equals(mainGenericName, drugGenericName) && Objects.nonNull(drugSkuId)){
                mainSkuId = drugSkuId.toString();
            }else {
                mainSkuId = searchSkuIdByDrugGenericNameV2(mainGenericName, traceId, screenItemInfo);
            }
            // 子品优先取销量高的top1子品的【品牌+通用名】，其次调用主搜+pin检索返回sku
            if (MapUtils.isNotEmpty(drugDetailInfoMap) && drugDetailInfoMap.containsKey(matchGenericName) && drugDetailInfoMap.get(matchGenericName).get(0).containsKey("skuId")){
                matchSkuId = drugDetailInfoMap.get(matchGenericName).get(0).getString("skuId");
            }else {
                matchSkuId = searchSkuIdByDrugGenericNameV2(matchGenericName, traceId, screenItemInfo);
            }
            if (StringUtil.isNotBlank(mainSkuId)) {
                skuInfos.put(mainGenericName, mainSkuId);
            }
            if (StringUtil.isNotBlank(matchSkuId)) {
                skuInfos.put(matchGenericName, matchSkuId);
            }
        }
        logger.info("BuildCombinationMedicationSkuCardAttachment-->getSkuIdInfo end, skuInfos={}", JsonUtil.toJSONString(skuInfos));
        return skuInfos;

    }


    /**
     * 药品通用名查询sku信息-调用主搜
     *
     * @param drugGenericName
     * @param traceId
     * @param screenItemInfo
     * @return
     */
    private String searchSkuIdByDrugGenericNameV2(String drugGenericName, String traceId, ScreenItemInfo screenItemInfo) {
        try {
            Map<String, Object> faasParam = Maps.newHashMap();
            JSONObject skuParam = new JSONObject();
            skuParam.put("product_names", Collections.singletonList(drugGenericName));
            faasParam.put("param", skuParam);
            faasParam.put("screenItemInfo", screenItemInfo);
            faasParam.put("filterHaveShow", false);
            faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");
            Map resultMap = fassExecuteService.executeFaasScript(faasParam);
            List<String> skuIdList = (List<String>) resultMap.get("skuIdList");
            if (CollectionUtil.isEmpty(skuIdList)){
                logger.info("BuildCombinationMedicationSkuCardAttachment -> searchSkuIdByDrugGenericNameV2 | 通用名:{},traceId={},skus未查询到有效商品",drugGenericName,traceId);
                return null;
            }
            String  skuId = skuIdList.get(0);
            logger.info("BuildCombinationMedicationSkuCardAttachment -> searchSkuIdByDrugGenericNameV2 | skuId:{},traceId={}",skuId,traceId);
            return skuId;
        }catch (Throwable ex){
            logger.info("BuildCombinationMedicationSkuCardAttachment -> searchSkuIdByDrugGenericNameV2 异常 | 通用名:{},traceId={},ex",drugGenericName,traceId,ex);
            return null;
        }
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


    /**
     * sku- 卖点
     * @param skuIds
     * @param pin
     * @return
     */
    private Map<String,List<String>>    getGoodMaterialSellPoint(List<String> skuIds,String pin){
        if (CollectionUtil.isEmpty(skuIds)){
            return new HashMap<>();
        }
        Parameter parameter =new Parameter();
        parameter.setSkuid(skuIds);
        parameter.setPin(pin);
        parameter.setProject_id(Arrays.asList("sellpoint"));
        parameter.setTag(Arrays.asList("00000"));
        parameter.setPageIdx(1);
        parameter.setSid(6);
        parameter.setToken("800daf47-bc18-4a10-a31e-91718c7280f5jdos1021590prod");
        parameter.setExt("智能药师");
        Map<String,List<String>>  resultMap =new HashMap<>();
        Map<String, Object> result = goodMaterialApiServiceRpc.query(parameter);
        if (!CollectionUtils.isEmpty(result)){
            List<JSONObject>  resultList = (List<JSONObject>) result.getOrDefault("result",new ArrayList<>());
            for (JSONObject jsonObject : resultList) {
                String skuId = jsonObject.getString("skuid");
                JSONObject  contentJsonObj =jsonObject.getJSONObject("content");
                if (!contentJsonObj.isEmpty()){
                    JSONArray  jsonArray  =contentJsonObj.getJSONArray("sellpoint");
                    if (!CollectionUtil.isEmpty(jsonArray)){
                        List<String> sellPointList= jsonArray.toJavaList(String.class);
                        resultMap.put(skuId,sellPointList);
                     }
                }
            }
        }
        return resultMap;
    }
}

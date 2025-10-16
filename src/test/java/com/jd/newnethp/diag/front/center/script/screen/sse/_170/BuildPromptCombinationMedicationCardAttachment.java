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
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.GoodMaterialApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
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
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 模型返回的联合用药
 */

public class BuildPromptCombinationMedicationCardAttachment extends SingletonScript {



    @Autowired
    private VegaService vegaService;

    @Resource
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;

    @Resource
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    /**
     * 联合用药套组
     */
    @Autowired
    private SkuStockServiceRpc skuStockServiceRpc;

    @Autowired
    private GoodMaterialApiServiceRpc goodMaterialApiServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private FassExecuteService fassExecuteService;

    /**
     * 联合用药卡片构建
     *
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("BuildPromptCombinationMedicationCardAttachment-->inter={}", JsonUtil.toJSONString(binding));
        try {
            if (!binding.hasVariable("screenItemInfo")) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            List<String> drugNameList= (List<String>) binding.getVariable("combinationMedicationIntentDrugNames");
            if (CollectionUtils.isEmpty(drugNameList)) {
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String drugGenericName = JsonUtil.parseObject(drugNameList.get(0)).getString("Drug1");

            String  userPin = binding.getVariable("userPin").toString();
            String  bizCode = null;
            String  drugSkuId = null;
            if (binding.hasVariable("bizCode")) {
                bizCode = binding.getVariable("bizCode").toString();
            }
            if (binding.hasVariable("drugSkuId")) {
                drugSkuId = binding.getVariable("drugSkuId").toString();
            }
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            String drugCombinationSource = (String) binding.getVariable("drugCombinationSource");
            logger.info("BuildPromptCombinationMedicationCardAttachment userPin={}, bizCode={},drugSkuId={}",userPin,bizCode,drugSkuId);
            List<DpgInfoDetailDTO> filtersList = buildFiltersList(drugGenericName, drugNameList, drugCombinationSource);
            logger.info("BuildPromptCombinationMedicationCardAttachment filtersList={}", ChatbotJsonUtils.toJSONString(filtersList));
            JSONObject jsonObject = buildCombinationMedicationCard(userPin, drugGenericName, filtersList,bizCode,drugSkuId,screenItemInfo);
            if (jsonObject != null) {
                JSONObject cardTemplate = getCardTemplate(jsonObject, screenItemInfo);
                return cardTemplate;
            }
            return null;
        }catch (Throwable ex){
            logger.error("BuildPromptCombinationMedicationCardAttachment ex",ex);
        }
        return null;
    }

    private List<DpgInfoDetailDTO> buildFiltersList(String drugGenericName, List<String> drugNameList, String drugCombinationSource) {
        // 查询药品信息，获取药品类目，过滤药品类目，并且只取满足条件的三个数组
        List<DpgInfoDetailDTO> dpgInfoDetailDTOS;
        if (StringUtil.isNotBlank(drugCombinationSource) && Objects.equals("1", drugCombinationSource)) {
            dpgInfoDetailDTOS = getDpgInfoDetailDTOS(drugGenericName);
        } else {
            dpgInfoDetailDTOS = null;
        }
        List<DpgInfoDetailDTO> filtersList = new ArrayList<>();
        List<DpgInfoDetailDTO> finalFiltersList = filtersList;
        drugNameList.forEach(drugInfoStr -> {
            JSONObject drugInfo = JsonUtil.parseObject(drugInfoStr);
            List<String> labelList = (List<String>)drugInfo.get("Label");
            StringBuilder builder = new StringBuilder();
            for (String label : labelList) {
                String trim = label.trim();
                if (StringUtil.isNotBlank(trim)){
                    builder.append(trim).append(",");
                }
            }
            String saleTags = builder.toString();
            DpgInfoDetailDTO dpgInfoDetailDTO = new DpgInfoDetailDTO();
            dpgInfoDetailDTO.setMainGenericName(drugInfo.getString("Drug1"));
            dpgInfoDetailDTO.setMatchGenericName(drugInfo.getString("Drug2"));
            DpgInfoDetailDTO dto = getDpgInfoDetailDTO(dpgInfoDetailDTOS, dpgInfoDetailDTO);
            if (dto != null) {
                dpgInfoDetailDTO.setPharmacistReview(dto.getPharmacistReview());
                dpgInfoDetailDTO.setSaleTags(dto.getSaleTags());
            }
            if (StringUtil.isNotBlank(saleTags)) {
                dpgInfoDetailDTO.setSaleTags(saleTags);
            }
            if (StringUtil.isNotBlank(drugInfo.getString("Function"))) {
                dpgInfoDetailDTO.setPharmacistReview(drugInfo.getString("Function"));
            }
            finalFiltersList.add(dpgInfoDetailDTO);
        });
        filtersList = filtersList.stream().limit(3).collect(Collectors.toList());
        return filtersList;
    }

    private DpgInfoDetailDTO getDpgInfoDetailDTO(List<DpgInfoDetailDTO> dpgInfoDetailDTOS, DpgInfoDetailDTO dpgInfoDetailDTO) {
        if (CollectionUtil.isEmpty(dpgInfoDetailDTOS)){
            return null;
        }
        return dpgInfoDetailDTOS.stream().filter(dpgInfoDetailDTO1 -> Objects.equals(dpgInfoDetailDTO1.getMainGenericName(), dpgInfoDetailDTO.getMainGenericName()) && Objects.equals(dpgInfoDetailDTO1.getMatchGenericName(), dpgInfoDetailDTO.getMatchGenericName())).findFirst().orElse(null);
    }


    /**
     * 判断联合用药套组是否在配置集中
     * @param configName
     * @return
     */
    private  boolean    checkIfDpgRecommendConfig(String configName){
        if (StringUtil.isBlank(configName)){
            return false;
        }
        String configData = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "chatbot_pharmacist_dpg_config_data");
        List<String>  dataList = new ArrayList<>();
        if (StringUtil.isNotBlank(configData)){
            dataList= JsonUtil.parseArray(configData,String.class);
        }
        logger.debug("BuildPromptCombinationMedicationCardAttachment.getCombinationMedicationConfigData dataListSize={}",dataList.size());
        return  dataList.contains(configName);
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
     * @param drugGenericName
     * @param filtersList
     * @param screenItemInfo
     * @return
     */
    private JSONObject buildCombinationMedicationCard(String userPin, String drugGenericName, List<DpgInfoDetailDTO> filtersList, String bizCode, String drugSkuId, ScreenItemInfo screenItemInfo) {
        if (CollectionUtil.isEmpty(filtersList)){
            return null;
        }
        Set<String> drugNames = new HashSet<>();
        for (DpgInfoDetailDTO dpgInfoDetailDTO : filtersList) {
            drugNames.add(dpgInfoDetailDTO.getMainGenericName());
            drugNames.add(dpgInfoDetailDTO.getMatchGenericName());
        }
        // 药品通用名查询sku
//        Map<String,String>  drugGenericNameSkuIdMaps = getSkuIdInfo(new ArrayList<>(drugNames), screenItemInfo);
        Map<String,String>  drugGenericNameSkuIdMaps = getSkuIdInfoV2(new ArrayList<>(drugNames), screenItemInfo);

        // 提取 Map 的 value，转换为 List<Long>
        List<String> skuIds = new ArrayList<>(drugGenericNameSkuIdMaps.values());

        if (Objects.equals(bizCode, ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN_SSE.getCode()) &&StringUtil.isNotBlank(drugSkuId)){
            skuIds.add(drugSkuId);
        }

        Map<String,List<String>>  goodMaterialSellPoint =getGoodMaterialSellPoint(skuIds,userPin);

        // skuId查询sku信息以及价格
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(skuIds, userPin);
        Map<String, List<String>> skuDiscountLabelMap = getSkuDiscountLabelMap(screenItemInfo, skuIds);

        List<JSONObject> contentList= new ArrayList<>();
        Set<String>  existSkuInfo =new HashSet<>();
        for (DpgInfoDetailDTO dpgInfoDetailDTO : filtersList) {
            String mainGenericName = dpgInfoDetailDTO.getMainGenericName();
            String matchGenericName = dpgInfoDetailDTO.getMatchGenericName();
            String skuId = drugGenericNameSkuIdMaps.get(mainGenericName);
            // 如果是点击联合用药按钮，则联合用药主品skuId为商详进入的drugSkuId
            if (Objects.equals(bizCode, ChatbotBizCodeEnum.COMBINATION_MEDICATION_BTN_SSE.getCode()) &&StringUtil.isNotBlank(drugSkuId)){
                skuId = drugSkuId;
            }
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
                //获取优惠券标记
//                ComponentCanUseCouponResult canUseCoupons = couponGeneralServiceRpc.findCanUseCoupons(userPin, products);
//                if (Objects.nonNull(canUseCoupons)) {
//                    btn2.put("couponLabel", "惊喜神券");
//                }
                skuBtnList.add(btn2);
                jsonObjectSku.put("skuBtnList", skuBtnList);
            }
            existSkuInfo.add(existKey);
            contentList.add(jsonObjectSku);
        }

        if (CollectionUtil.isEmpty(contentList)){
            logger.error("BuildPromptCombinationMedicationCardAttachment.buildCombinationMedicationCard 卡片内容构建为空");
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        JSONObject header =new JSONObject();
        header.put("title", drugGenericName +"联合用药搭配方案");
        header.put("backgroundImage", "https://img12.360buyimg.com/imagetools/jfs/t1/277171/3/2893/49553/67d38fb5Fb5848643/e760537eadad0f6f.png");
        header.put("subTitle", "请根据需要，选择价格合适的药品购买");
        jsonObject.put("header",header);
        jsonObject.put("content",contentList);
        jsonObject.put("bgImg", "xxx");
        jsonObject.put("theme", "green");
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
            logger.info("BuildPromptCombinationMedicationCardAttachment-->getSkuDiscountLabelMap,checkParam:{}", JsonUtil.toJSONString(checkParam));
            Map buildCouponAttachment = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildSkuConsultCouponAttachment"));
            logger.info("BuildPromptCombinationMedicationCardAttachment-->getSkuDiscountLabelMap:{}", JsonUtil.toJSONString(buildCouponAttachment));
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
        return skuDiscountLabelMap;
    }


    /**
     * 药品通用名查询sku信息-调用主搜
     * @param drugGenericName
     * @param traceId
     * @return
     */
    private Map<String,JSONObject> searchSkuIdByDrugGenericName(String drugGenericName,String traceId) {
        try {
            Map<String,JSONObject>  skuMap = new HashMap<>();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("key", drugGenericName);
            jsonObject.put("pageSize", "1");
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("jsonObject", jsonObject);
            Map<String,Object> searchResult = (Map<String, Object>) vegaService.executeScript("RobotJDSearchSkuVega", checkParam);
            if (MapUtils.isEmpty(searchResult)) {
                logger.info("BuildPromptCombinationMedicationCardAttachment -> searchSkuIdByDrugGenericName | 通用名:{},traceId={},未查询到有效商品",drugGenericName,traceId);
                return null;
            }
            List<JSONObject> skus = (List<JSONObject>) searchResult.getOrDefault("data",new ArrayList<>());
            if (CollectionUtil.isEmpty(skus)){
                logger.info("BuildPromptCombinationMedicationCardAttachment -> searchSkuIdByDrugGenericName | 通用名:{},traceId={},skus未查询到有效商品",drugGenericName,traceId);
                return null;
            }
            JSONObject  sku = skus.get(0);

            skuMap.put(drugGenericName,sku);
            logger.info("BuildPromptCombinationMedicationCardAttachment -> searchSkuIdByDrugGenericName | skuMap:{},traceId={}",JsonUtil.toJSONString(skuMap),traceId);
            return skuMap;
        }catch (Throwable ex){
            logger.info("BuildPromptCombinationMedicationCardAttachment -> searchSkuIdByDrugGenericName 异常 | 通用名:{},traceId={},ex",drugGenericName,traceId,ex);
            return null;
        }

    }

    /**
     * 构建通用名和skuId映射关系
     * @param drugNames
     * @return
     */
    private Map<String,String>  getSkuIdInfo(List<String> drugNames){
        Map<String,String> skuInfos = new HashMap<>();
        if (CollectionUtil.isEmpty(drugNames)){
            return skuInfos;
        }
        String traceId = TraceUtils.getTraceId();
        List<CompletableFuture<Map<String,JSONObject>>> futures = drugNames.stream()
                .map(drugName -> CompletableFuture.supplyAsync(() ->searchSkuIdByDrugGenericName(drugName,traceId) ))
                .collect(Collectors.toList());

        List<Map<String,JSONObject>> resultList = futures.stream()
                .map(CompletableFuture::join)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        for (Map<String, JSONObject> map : resultList) {
            String drugGenericName = map.keySet().iterator().next();
            JSONObject sku = map.get(drugGenericName);
            if (sku != null) {
                skuInfos.put(drugGenericName,sku.getString("skuId"));
            }
        }
        return skuInfos;

    }


    /**
     * 构建通用名和skuId映射关系
     *
     * @param drugNames
     * @param screenItemInfo
     * @return
     */
    private Map<String,String>  getSkuIdInfoV2(List<String> drugNames, ScreenItemInfo screenItemInfo){
        Map<String,String> skuInfos = new HashMap<>();
        if (CollectionUtil.isEmpty(drugNames)){
            return skuInfos;
        }
        String traceId = TraceUtils.getTraceId();
        for (String drugName : drugNames) {
            String skuId = searchSkuIdByDrugGenericNameV2(drugName, traceId, screenItemInfo);
            if (StringUtil.isNotBlank(skuId)) {
                skuInfos.put(drugName, skuId);
            }
        }
        logger.info("BuildPromptCombinationMedicationCardAttachment-->getSkuIdInfoV2 end, skuInfos={}", JsonUtil.toJSONString(skuInfos));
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
                logger.info("BuildPromptCombinationMedicationCardAttachment -> searchSkuIdByDrugGenericNameV2 | 通用名:{},traceId={},skus未查询到有效商品",drugGenericName,traceId);
                return null;
            }
            String  skuId = skuIdList.get(0);
            logger.info("BuildPromptCombinationMedicationCardAttachment -> searchSkuIdByDrugGenericNameV2 | skuId:{},traceId={}",skuId,traceId);
            return skuId;
        }catch (Throwable ex){
            logger.info("BuildPromptCombinationMedicationCardAttachment -> searchSkuIdByDrugGenericNameV2 异常 | 通用名:{},traceId={},ex",drugGenericName,traceId,ex);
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

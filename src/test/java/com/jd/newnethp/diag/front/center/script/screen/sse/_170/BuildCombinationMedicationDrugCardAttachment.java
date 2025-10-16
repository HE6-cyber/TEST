package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.bds.ms.domain.good_material.Parameter;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.product.export.dto.DpgInfoDetailDTO;
import com.jd.medicine.product.export.param.DpgDetailInfoQueryParam;
import com.jd.nethp.log.core.utils.TraceUtils;
import com.jd.newnethp.cps.center.export.dto.recommend.RecommendImMsgParam;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.BpDrugDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.inspection.rpc.PharmacistDrugSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.drug.BpDrugInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.medicine.SkuStockServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.GoodMaterialApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.cache.DrugInfoCacheService;
import com.jd.newnethp.diag.front.center.service.utils.ScreenItemInfoUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDTO;
import com.jdh.medicine.instrument.platform.export.medicine.dto.drug.reponse.DrugDetailInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 模型返回的联合用药--drugId维度
 */

public class BuildCombinationMedicationDrugCardAttachment extends SingletonScript {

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
    private PharmacistDrugSearchRpc pharmacistDrugSearchRpc;

    @Autowired
    private BpDrugDetailInfoRpc bpDrugDetailInfoRpc;

    @Autowired
    private BpDrugInfoExportRpc bpDrugInfoExportRpc;

    /**
     * 联合用药卡片构建
     *
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("BuildCombinationMedicationDrugCardAttachment-->run={}", JsonUtil.toJSONString(binding));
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
            logger.info("BuildCombinationMedicationDrugCardAttachment drugNameList={}, userPin={}, drugSkuId={}",JsonUtil.toJSONString(drugNameList), userPin,drugSkuId);
            JSONObject jsonObject = buildCombinationMedicationCard(userPin, drugNameList, drugCombinationSource, drugSkuId, screenItemInfo, drugDetailInfoMap);
            if (jsonObject != null) {
                JSONObject cardTemplate = getCardTemplate(jsonObject, screenItemInfo);
                return cardTemplate;
            }
            return null;
        }catch (Throwable ex){
            logger.error("BuildCombinationMedicationDrugCardAttachment ex",ex);
        }
        return null;
    }

    private DpgInfoDetailDTO getDpgInfoDetailDTO(JSONObject drugInfo, String drugCombinationSource) {
        logger.info("BuildCombinationMedicationDrugCardAttachment-->getDpgInfoDetailDTO start, drugInfo={}, drugCombinationSource={}", JsonUtil.toJSONString(drugInfo), JsonUtil.toJSONString(drugCombinationSource));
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
        logger.info("BuildCombinationMedicationDrugCardAttachment-->getDpgInfoDetailDTO end, result={}", JsonUtil.toJSONString(result));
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
     * @param drugNameList
     * @param drugCombinationSource
     * @param screenItemInfo
     * @param drugDetailInfoMap
     * @return
     */
    private JSONObject buildCombinationMedicationCard(String userPin, List<JSONObject> drugNameList, String drugCombinationSource, Long drugSkuId, ScreenItemInfo screenItemInfo, Map<String, List<JSONObject>> drugDetailInfoMap) {
        if (CollectionUtil.isEmpty(drugNameList)){
            return null;
        }
        Map<String, String> drugInfoFromCache = null;
        if (Objects.nonNull(drugSkuId)) {
            drugInfoFromCache = drugInfoCacheService.getDrugInfoFromCache(drugSkuId);
        }
        // 药品通用名查询sku
        List<DpgInfoDetailDTO> filtersList = new ArrayList<>();
        Map<String,JSONObject>  drugGenericNameDrugInfoMaps = getGenericNameDrugInfo(filtersList, screenItemInfo, drugInfoFromCache, drugDetailInfoMap, drugNameList, drugCombinationSource);
        logger.info("BuildCombinationMedicationDrugCardAttachment-->buildCombinationMedicationCard, filtersList={}, drugGenericNameDrugInfoMaps={}", JsonUtil.toJSONString(filtersList), JsonUtil.toJSONString(drugGenericNameDrugInfoMaps));
        if (CollectionUtil.isEmpty(filtersList)){
            return null;
        }
        List<String> drugGenericNameList = new ArrayList<>();
        for (DpgInfoDetailDTO dpgInfoDetailDTO : filtersList) {
            if (drugGenericNameList.contains(dpgInfoDetailDTO.getMainGenericName())){
                continue;
            }
            drugGenericNameList.add(dpgInfoDetailDTO.getMainGenericName());
         }
        List<String> combinationJumpUrlList = getCombinationJumpUrl(filtersList, userPin, drugGenericNameDrugInfoMaps);
        if (CollectionUtil.isEmpty(combinationJumpUrlList)){
             return null;
        }
        List<JSONObject> contentList= new ArrayList<>();
        Set<String>  existSkuInfo =new HashSet<>();
        int index = 0;
        for (DpgInfoDetailDTO dpgInfoDetailDTO : filtersList) {
            String mainGenericName = dpgInfoDetailDTO.getMainGenericName();
            String matchGenericName = dpgInfoDetailDTO.getMatchGenericName();
            JSONObject mainDrugInfo = drugGenericNameDrugInfoMaps.get(mainGenericName);
            JSONObject matchDrugInfo = drugGenericNameDrugInfoMaps.get(matchGenericName);
            if (Objects.isNull(mainDrugInfo) || Objects.isNull(matchDrugInfo)) {
                continue;
            }
            String drugId = mainDrugInfo.getString("drugId");
            String matchDrugId = matchDrugInfo.getString("drugId");
            if (StringUtil.hasBlank(drugId,matchDrugId)){
                continue;
            }
            String existKey = drugId+":"+matchDrugId;
            if (existSkuInfo.contains(existKey)){
                continue;
            }
            List<JSONObject> products =new ArrayList<>();
            products.add(mainDrugInfo);
            products.add(matchDrugInfo);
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

            String linkUrl = combinationJumpUrlList.get(index++);
            if (StringUtil.isBlank(linkUrl)){
                continue;
            }
            List<JSONObject> skuList = new ArrayList<>();
            for (JSONObject product : products) {
                JSONObject skuMap =new JSONObject();
                String img = product.getString("mainImgUrl");
                if (StringUtil.isBlank(img)){
                    img = "https://img14.360buyimg.com/imagetools/jfs/t1/348800/6/6132/4961/68d14805Fd58ca286/b42b204419d92c0a.png";
                }
                skuMap.put("skuImg", img);
                skuMap.put("skuId", product.getString("skuId"));
                skuMap.put("drugId", product.getString("drugId"));
                StringBuilder builder = new StringBuilder();
                if (StringUtil.isNotEmpty(product.getString("tradeName"))){
                    builder.append(product.getString("tradeName")).append(" ");
                }
                builder.append(product.getString("genericName"));
                String skuName = builder.toString();
                skuMap.put("skuName", skuName);
                skuMap.put("specification", product.getString("specification"));
                // showPrice为空时，前端兜底取showPriceDefault
//                skuMap.put("showPrice", product.getString("selfOperatedPrice"));
//                skuMap.put("showPriceDefault", "待定");
//                List<String> sellPointList = goodMaterialSellPoint.get(productSkuId);
//                skuMap.put("skuSellPoint", sellPointList);
//                skuMap.put("skuLabelList", skuDiscountLabelMap.get(product.getSkuId()));
//                skuMap.put("skuPrice", product.getJdPrice());
//                skuMap.put("linePrice", product.getLinePrice());
//                String s = "https://item.jd.com/" + productSkuId + ".html";
                skuMap.put("linkUrl", linkUrl);
                if (skuMap.containsKey("linkUrl")) {
                    skuMap.put("clickType", "link");
                }
                skuList.add(skuMap);
            }
            jsonObjectSku.put("skuList", skuList);
            //如果没有按钮则不显示底部按钮
            if (CollectionUtil.isNotEmpty(skuList)) {
                //底部按钮
                List skuBtnList = new ArrayList();
                Map btn2 = new HashMap();
                btn2.put("text", "立即购买");
                btn2.put("linkUrl", linkUrl);
                btn2.put("clickType", "toBuy");
                skuBtnList.add(btn2);
                jsonObjectSku.put("skuBtnList", skuBtnList);
            }
            existSkuInfo.add(existKey);
            contentList.add(jsonObjectSku);
        }

        if (CollectionUtil.isEmpty(contentList)){
            logger.error("BuildCombinationMedicationDrugCardAttachment.buildCombinationMedicationCard 卡片内容构建为空");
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
        //"comtyp":"0：sku维度；1：drug维度"
        jsonObject.put("comtyp",1);
        jsonObject.put("content",contentList);
        jsonObject.put("bgImg", "xxx");
        jsonObject.put("theme", "green");
        logger.info("BuildCombinationMedicationDrugCardAttachment-->buildCombinationMedicationCard end, result={}", JsonUtil.toJSONString(jsonObject));
        return jsonObject;
    }

    private List<String> getCombinationJumpUrl(List<DpgInfoDetailDTO> filtersList, String userPin, Map<String, JSONObject> drugGenericNameDrugInfoMaps){
        if (CollectionUtil.isEmpty(filtersList)){
            return null;
        }
        List<RecommendImMsgParam> paramList = new ArrayList<>();
        for (DpgInfoDetailDTO dpgInfoDetailDTO : filtersList) {
            RecommendImMsgParam param = new RecommendImMsgParam();
            param.setUserPin(userPin);
            param.setSceneType(2);
            List<RecommendImMsgParam.DrugInfo> drugInfos = buildDrugInfoList(drugGenericNameDrugInfoMaps, dpgInfoDetailDTO);
            param.setDrugInfos(drugInfos);
            paramList.add(param);
        }
        return pharmacistDrugSearchRpc.batchBuildSendCombineDrugRecord(paramList);
    }

    private List<RecommendImMsgParam.DrugInfo> buildDrugInfoList(Map<String, JSONObject> drugGenericNameDrugInfoMaps, DpgInfoDetailDTO dpgInfoDetailDTO) {
        List<RecommendImMsgParam.DrugInfo> drugInfos = new ArrayList<>();
        JSONObject mainDrug = drugGenericNameDrugInfoMaps.get(dpgInfoDetailDTO.getMainGenericName());
        JSONObject matchDrug = drugGenericNameDrugInfoMaps.get(dpgInfoDetailDTO.getMatchGenericName());
        drugInfos.add(buildRecommendDrugInfo(mainDrug));
        drugInfos.add(buildRecommendDrugInfo(matchDrug));
        return drugInfos;
    }

    private RecommendImMsgParam.DrugInfo buildRecommendDrugInfo(JSONObject drugInfo) {
        RecommendImMsgParam.DrugInfo recommendDrugInfo = new RecommendImMsgParam.DrugInfo();
        recommendDrugInfo.setDrugId(drugInfo.getLong("drugId"));
        recommendDrugInfo.setSkuId(drugInfo.getLong("skuId"));
        recommendDrugInfo.setGenericName(drugInfo.getString("genericName"));
        recommendDrugInfo.setTradeName(drugInfo.getString("tradeName"));
        recommendDrugInfo.setSpecification(drugInfo.getString("specification"));
        recommendDrugInfo.setMainImgUrl(drugInfo.getString("mainImgUrl"));
        recommendDrugInfo.setIndications(drugInfo.getString("indications"));
        return recommendDrugInfo;
    }

    /**
     * 构建通用名和drug映射关系
     *
     * @param filtersList
     * @param screenItemInfo
     * @param drugDetailInfoMap
     * @param drugNameList
     * @param drugCombinationSource
     * @return
     */
    private Map<String,JSONObject>  getGenericNameDrugInfo(List<DpgInfoDetailDTO> filtersList, ScreenItemInfo screenItemInfo, Map<String, String> drugInfo, Map<String, List<JSONObject>> drugDetailInfoMap, List<JSONObject> drugNameList, String drugCombinationSource){
        Map<String,JSONObject> genericNameDrugInfo = new HashMap<>();
        String traceId = TraceUtils.getTraceId();
        for (JSONObject drug : drugNameList) {
            String mainGenericName = drug.getString("Drug1");
            String matchGenericName = drug.getString("Drug2");
            // 主品通用名相同的，优先咨询的sku，其次再是调用主搜+pin检索返回sku
            JSONObject mainDrugInfo;
            JSONObject matchDrugInfo = null;
            if (Objects.nonNull(drugInfo) && Objects.equals(mainGenericName, drugInfo.get("genericName"))){
                mainDrugInfo = buildDrugInfo(drugInfo);
                if (StringUtil.isEmpty(mainDrugInfo.getString("mainImgUrl"))){
                    try {
                        DrugDTO drugDTO = bpDrugDetailInfoRpc.queryDrugDetailById(mainDrugInfo.getLong("drugId"));
                        mainDrugInfo.put("mainImgUrl",drugDTO.getMainImgUrl());
                    }catch (Exception e){
                        logger.info("BuildCombinationMedicationDrugCardAttachment -> getGenericNameDrugInfo | 通用名:{},traceId={},查询药品详情失败",mainGenericName,traceId,e);
                    }
                }
            }else {
                Map<String, String> drugByDrugGenericName = searchDrugByDrugGenericName(mainGenericName, traceId, screenItemInfo);
                mainDrugInfo = buildDrugInfo(drugByDrugGenericName);
            }
            // 子品优先取销量高的top1子品的drug，其次再是调用主搜+pin检索返回sku
            if (MapUtils.isNotEmpty(drugDetailInfoMap) && drugDetailInfoMap.containsKey(matchGenericName) && drugDetailInfoMap.get(matchGenericName).get(0).containsKey("drugId")) {
                matchDrugInfo = drugDetailInfoMap.get(matchGenericName).get(0);
            }else {
                Map<String, String> drugByDrugGenericName = searchDrugByDrugGenericName(matchGenericName, traceId, screenItemInfo);
                matchDrugInfo = buildDrugInfo(drugByDrugGenericName);
            }
            if (matchDrugInfo == null || mainDrugInfo == null) {
                continue;
            }
            DpgInfoDetailDTO dpgInfoDetailDTO = new DpgInfoDetailDTO();
            dpgInfoDetailDTO.setMainGenericName(mainGenericName);
            dpgInfoDetailDTO.setMatchGenericName(matchGenericName);
            DpgInfoDetailDTO dto = getDpgInfoDetailDTO(drug, drugCombinationSource);
            if (dto != null) {
                dpgInfoDetailDTO.setPharmacistReview(dto.getPharmacistReview());
                dpgInfoDetailDTO.setSaleTags(dto.getSaleTags());
            }
            filtersList.add(dpgInfoDetailDTO);
            genericNameDrugInfo.put(mainGenericName, mainDrugInfo);
            genericNameDrugInfo.put(matchGenericName, matchDrugInfo);
        }
        logger.info("BuildCombinationMedicationDrugCardAttachment-->getGenericNameDrugInfo end, genericNameDrugInfo={}", JsonUtil.toJSONString(genericNameDrugInfo));
        return genericNameDrugInfo;

    }

    private JSONObject buildDrugInfo(Map<String, String> drugInfo) {
        if (MapUtils.isEmpty(drugInfo) || Objects.isNull(drugInfo.get("drugId"))) {
            return null;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("drugId", drugInfo.get("drugId"));
        jsonObject.put("genericName", drugInfo.get("genericName"));
        jsonObject.put("skuId", drugInfo.get("skuId"));
        jsonObject.put("tradeName", drugInfo.get("tradeName"));
        jsonObject.put("specification", drugInfo.get("specification"));
        jsonObject.put("indications", drugInfo.get("indications"));
        jsonObject.put("mainImgUrl", drugInfo.get("mainImgUrl"));
        jsonObject.put("selfOperatedPrice", drugInfo.get("selfOperatedPrice"));
        return jsonObject;
    }


    /**
     * 药品通用名查询sku信息-调用主搜
     *
     * @param drugGenericName
     * @param traceId
     * @param screenItemInfo
     * @return
     */
    private Map<String, String> searchDrugByDrugGenericName(String drugGenericName, String traceId, ScreenItemInfo screenItemInfo) {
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
            logger.info("BuildCombinationMedicationDrugCardAttachment-->searchDrugByDrugGenericName end, 通用名:{}, skuIdList={}", drugGenericName, JsonUtil.toJSONString(skuIdList));
            if (CollectionUtil.isEmpty(skuIdList)){
                logger.info("BuildCombinationMedicationDrugCardAttachment -> searchDrugByDrugGenericName | 通用名:{},traceId={},skus未查询到有效商品",drugGenericName,traceId);
                return null;
            }
            Map<String, String> drugInfoFromCache = null;
            for (String skuId : skuIdList) {
                DrugDetailInfoDTO bpDrugDetailInfo = bpDrugInfoExportRpc.getBpDrugDetailInfo(Long.parseLong(skuId));
                logger.info("BuildCombinationMedicationDrugCardAttachment-->searchDrugByDrugGenericName end, 通用名:{}, bpDrugDetailInfo={}", drugGenericName, JsonUtil.toJSONString(bpDrugDetailInfo));
                drugInfoFromCache = bpDrugDetailInfo == null ? null : bpDrugDetailInfo.getDrugInfoMap();
                if (MapUtils.isNotEmpty(drugInfoFromCache) && drugInfoFromCache.containsKey("yn") && Objects.equals(drugInfoFromCache.get("yn"), "1")){
                    drugInfoFromCache.put("skuId",skuId);
                    break;
                }
            }
            try {
                DrugDTO drugDTO = bpDrugDetailInfoRpc.queryDrugDetailById(Long.valueOf(drugInfoFromCache.get("drugId")));
                drugInfoFromCache.put("mainImgUrl",drugDTO.getMainImgUrl());
            }catch (Exception e){
                logger.info("BuildCombinationMedicationDrugCardAttachment -> searchDrugByDrugGenericName | 通用名:{},traceId={},查询药品详情失败",drugGenericName,traceId,e);
            }
            logger.info("BuildCombinationMedicationDrugCardAttachment -> searchDrugByDrugGenericName | 通用名:{},drugInfoFromCache={},traceId={}",drugGenericName,JsonUtil.toJSONString(drugInfoFromCache), traceId);
            return drugInfoFromCache;
        }catch (Throwable ex){
            logger.info("BuildCombinationMedicationDrugCardAttachment -> searchDrugByDrugGenericName 异常 | 通用名:{},traceId={},ex",drugGenericName,traceId,ex);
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

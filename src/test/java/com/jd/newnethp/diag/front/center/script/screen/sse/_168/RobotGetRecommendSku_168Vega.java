package com.jd.newnethp.diag.front.center.script.screen.sse._168;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.MainSearchProduct;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.b2c.export.dto.address.AddressInfoDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 机器人获取推荐商品
 * @date 2024/5/30 14:51
 */
public class RobotGetRecommendSku_168Vega extends SingletonScript {
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private AddressInfoExportRpc addressInfoExportRpc;

    private static String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";

    //o2o查询参数
    private static String O2O_QUERY_PARAM = "&ignore_filt_type=lbs_exclude,8&pack_by_store=yes&store_sku_num=10&recall_source=os&jddj=2";
    private final static Map<Long, String> jdSearchCategoryMap = new HashMap<>();

    static {
        jdSearchCategoryMap.put(144L, "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]");
        jdSearchCategoryMap.put(159L, "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]");
        jdSearchCategoryMap.put(160L, "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]");
        jdSearchCategoryMap.put(147L, "catid_str,,13314");
        jdSearchCategoryMap.put(148L, "[(]catid_str,,27983[|]catid_str,,12178[|]catid_str,,12163[)]");
        jdSearchCategoryMap.put(163L, "catid_str,,9192");
        jdSearchCategoryMap.put(165L, "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]");
        jdSearchCategoryMap.put(167L, "[(]catid_str,,27983[|]catid_str,,12178[|]catid_str,,12163[)]");
        jdSearchCategoryMap.put(168L, "catid_str,,9192");
        jdSearchCategoryMap.put(169L, "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]");
        jdSearchCategoryMap.put(170L, "catid_str,,13314");
        jdSearchCategoryMap.put(172L, "[(]catid_str,,27983[|]catid_str,,12178[|]catid_str,,12163[)]");
    }

    private final static Map<Long, String> jdSearchNoCategoryMap = new HashMap<>();

    static {
        jdSearchNoCategoryMap.put(144L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(159L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(160L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(165L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(169L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(170L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotGetRecommendSku_168Vega -> run,param:{}",JsonUtil.toJSONString(binding));

        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        logger.info("RobotGetRecommendSku_168Vega -> run | pin:{}", screenItemInfo.getPin());

        //card_medicine 算法返回内容 {"search_iput":["桂林西瓜霜喷剂", "桂林西瓜霜"], "sort_preferences":["price","sales"], "intent": ["shop_assistant"]}
        JSONObject param = (JSONObject) binding.getVariable("param");
        logger.info("RobotGetRecommendSku_168Vega -> run | param:{}", param.toJSONString());

        /**
         * 获取会话位置等信息使用
         */
        ChatbotStreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (ChatbotStreamEventSourceListener) chatbotSseListener;
        }

        String sortPreference = null;
        Object sort_preferences = param.get("sort_preferences");
        if (Objects.nonNull(sort_preferences)) {
            List<String> sortPreferences = JsonUtil.parseArray(JsonUtil.toJSONString(sort_preferences), String.class);
            if (CollectionUtil.isNotEmpty(sortPreferences)) {
                sortPreference = sortPreferences.get(0);
            }
        }

        String queryType = null;
        Object queryTypeObj = param.get("query_type");
        if (Objects.nonNull(queryTypeObj)) {
            List<String> intents = JsonUtil.parseArray(JsonUtil.toJSONString(queryTypeObj), String.class);
            if (CollectionUtil.isNotEmpty(intents)) {
                queryType = intents.get(0);
            }
        }

        boolean filterHaveShow = true;
        if (binding.hasVariable("filterHaveShow")){
            filterHaveShow = (boolean) binding.getVariable("filterHaveShow");
        }
        logger.info("RobotGetRecommendSku_168Vega -> run  filterHaveShow={}",filterHaveShow);

        Object search_input = param.get("product_names");
        List<String> searchInput = JsonUtil.parseArray(JsonUtil.toJSONString(search_input), String.class);
        //过滤1小时内已推荐keyword,如果是问诊-疾病咨询意图则不过滤
        boolean shouldSkipProcess = Objects.equals(queryType, "疾病") || !filterHaveShow;
        if (!shouldSkipProcess) {
            searchInput = processHasRecommendSkuKeyword(searchInput, screenItemInfo);
        }

        final Map<String, List<MainSearchProduct>> productsMap = new HashMap<>();
        //如果只有一个商品词,调用主搜两次
        if (searchInput.size() == 1 ) {
            String productName = searchInput.get(0);
            logger.info("RobotGetRecommendSku_168Vega -> run | productName:{}", productName);
            //非o2o搜索
            final String requestUrl = processRequestUrl(screenItemInfo.getScreenItemId(), productName, sortPreference, screenItemInfo);
            final List<MainSearchProduct> list = processRequest(requestUrl);
            //从ducc获取需要查询地址的商品词
            boolean containsO2O = containsAny(productName);
            logger.info("RobotGetRecommendSku_168Vega -> run | containsO2O:{}", containsO2O);
            if (containsO2O) {
                //获取经纬度信息
                String userAddress = getUserAddress(listener);
                //o2o搜索
                final String requestO2OUrl = processRequestUrl(userAddress,screenItemInfo.getScreenItemId(), productName, sortPreference, screenItemInfo);
                final List<MainSearchProduct> listO2O = processRequest(requestO2OUrl);
                //如果o2o搜索有商品,在设置到map中的list第三位
                if (CollectionUtil.isNotEmpty(listO2O) && CollectionUtil.isNotEmpty(list) &&  list.size() >= 2) {
                    //设置到第三个槽位
                    list.set(1,listO2O.get(0));
                    logger.info("RobotGetRecommendSku_168Vega -> run | listO2O:{}", JsonUtil.toJSONString(list));
                }
            }

            productsMap.put(productName, list);
        }else if(searchInput.size() == 2 ){
            for (String key : searchInput) {
                final String requestUrl = processRequestUrl(screenItemInfo.getScreenItemId(), key, sortPreference, screenItemInfo);
                final List<MainSearchProduct> list = processRequest(requestUrl);
                boolean containsO2O = containsAny(key);
                if (containsO2O) {
                    String userAddress = getUserAddress(listener);
                    //o2o搜索
                    final String requestO2OUrl = processRequestUrl(userAddress,screenItemInfo.getScreenItemId(), key, sortPreference, screenItemInfo);
                    final List<MainSearchProduct> listO2O = processRequest(requestO2OUrl);
                    //如果o2o搜索有商品,在设置到map中的list第三位
                    if (CollectionUtil.isNotEmpty(listO2O) && CollectionUtil.isNotEmpty(list)) {
                        //设置到第2个槽位
                        list.set(0,listO2O.get(0));
                    }
                }
                productsMap.put(key, list);
            }
        }else{
            for (String key : searchInput) {
                final String requestUrl = processRequestUrl(screenItemInfo.getScreenItemId(), key, sortPreference, screenItemInfo);
                final List<MainSearchProduct> list = processRequest(requestUrl);
                productsMap.put(key, list);
            }
        }

        final List<MainSearchProduct> list = processFilterSkuRule(productsMap, screenItemInfo, filterHaveShow);
        final List<String> skuIdList = list.stream().map(MainSearchProduct::getSkuid).collect(Collectors.toList());
        final List<String> productNames = list.stream().map(MainSearchProduct::getWarename).collect(Collectors.toList());

        //保存推荐过的sku
        saveSkuId2Redis(skuIdList, searchInput, screenItemInfo);

        Map<String, Object> map = new HashMap<>();
        map.put("skuIdList", skuIdList);
        map.put("productNameList", productNames);
        map.put("skuProductList", list);
        logger.info("RobotGetRecommendSku_168Vega -> run | result:{}", JSON.toJSONString(map));
        return map;
    }

    /**
     * 获取用户经纬度,先根据传参设置,没有的话取用户地址经纬度
     * @param listener
     * @return
     */
    String getUserAddress(ChatbotStreamEventSourceListener listener) {
        if(Objects.isNull(listener)){
            logger.info("RobotGetRecommendSku_168Vega -> getUserAddress | listener is null");
            return null;
        }
        //获取用户纬度,样例   o2o_coordinates=39.727038,116.340647
        String lat = listener.getCustomJsonDataVariable("lat", String.class);
        String lng = listener.getCustomJsonDataVariable("lng", String.class);
        if (StringUtil.isNotBlank(lat) && StringUtil.isNotBlank(lng)) {
            logger.info("RobotGetRecommendSku_168Vega -> processRequestUrl | 获取用户纬度信息为:{},{}", lat,  lng);
            //添加经纬度查询
            return  lat + "," + lng;
        }else {
            //查询用户默认收货地址
            AddressInfoDTO addressInfoDTO = getUserAddress(listener.getScreenItemInfo().getPin());
            if(Objects.nonNull(addressInfoDTO) && Objects.nonNull(addressInfoDTO.getGcLat()) && Objects.nonNull(addressInfoDTO.getGcLng())){
//                    //默认四级地址查询
//                    int provinceId = addressInfoDTO.getProvinceId();
//                    int cityId = addressInfoDTO.getCityId();
//                    int countyId = addressInfoDTO.getCountyId();
//                    int townId = addressInfoDTO.getTownId();
//                    logger.info("RobotGetRecommendSku_168Vega -> processRequestUrl | 获取用户默认收货地址为:{}", JSON.toJSONString(addressInfoDTO));
//                    //拼接o2o查询参数
//                    requestUrl.append(O2O_QUERY_PARAM);
//                    //添加默认收货地址查询
//                    paramsMap.put("o2o_area_ids", provinceId + "," + cityId + "," + countyId + "," + townId);
                //添加经纬度查询
                return  addressInfoDTO.getGcLat() + "," + addressInfoDTO.getGcLng();
            }
        }
        return null;
    }


    /**
     * 判断字符串中是否包含任意一个关键词
     *
     * @param input       输入字符串
     * @return 是否包含任意一个关键词
     */
    public  boolean containsAny(String input) {
        //获取o2o商品词列表
        String o2oAreaSearchList = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "o2o_area_search_list","");
        if(StringUtil.isEmpty(o2oAreaSearchList)){
            return false;
        }
        String[] o2oAreaSearchListArray = o2oAreaSearchList.split(",");
        for (String keyword : o2oAreaSearchListArray) {
            if (input.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private void saveSkuId2Redis(List<String> skuIdList, List<String> searchInput, ScreenItemInfo screenItemInfo) {
        final String hasRecommendSkuRedisKey = getHasRecommendSkuRedisKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        jimRedisService.lPush(hasRecommendSkuRedisKey, skuIdList.toArray(new String[0]));
        jimRedisService.expire(hasRecommendSkuRedisKey, 60 * 60);

        final String hasRecommendSkuKeywordRedisKey = getHasRecommendSkuKeywordRedisKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        jimRedisService.lPush(hasRecommendSkuKeywordRedisKey, searchInput.toArray(new String[0]));
        jimRedisService.expire(hasRecommendSkuKeywordRedisKey, 60 * 60);
    }


    private String processRequestUrl(String userAddress,Long itemId, String searchInput, String sortPreference, ScreenItemInfo screenItemInfo) {
        Map<String, Object> paramsMap = new HashMap<>();
        final String noCategoryStr = jdSearchNoCategoryMap.get(screenItemInfo.getScreenItemId());
        String filtTypeStr = "";
        if (StringUtil.isNotBlank(noCategoryStr)) {
            filtTypeStr = noCategoryStr;
        }
        //高销
        if (sortPreference != null && Objects.equals("sales", sortPreference)) {
            paramsMap.put("sort_type", "sort_redissale_desc");
        }

        if (StringUtil.isNotBlank(filtTypeStr)) {
            paramsMap.put("filt_type", filtTypeStr);
        }
        paramsMap.put("key", searchInput);
        paramsMap.put("pagesize", 50);
        paramsMap.put("page", 1);

        //基础查询参数
        StringBuilder requestUrl = new StringBuilder(jdSearchUrlTemplate);

        if (StringUtil.isNotBlank(userAddress)) {
            requestUrl.append(O2O_QUERY_PARAM);
            paramsMap.put("o2o_coordinates", userAddress.split(",")[0] + "," + userAddress.split(",")[1]);
        }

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
        logger.info("RobotGetRecommendSku_168Vega -> processRequestUrl | requestUrl:{}", requestUrl.toString());
        return requestUrl.toString();
    }

    /**
     * 非o2o查询
     * @param itemId
     * @param searchInput
     * @param sortPreference
     * @param screenItemInfo
     * @return
     */
    private String processRequestUrl(Long itemId, String searchInput, String sortPreference, ScreenItemInfo screenItemInfo) {
        Map<String, Object> paramsMap = new HashMap<>();
        final String noCategoryStr = jdSearchNoCategoryMap.get(screenItemInfo.getScreenItemId());
        String filtTypeStr = "";
        if (StringUtil.isNotBlank(noCategoryStr)) {
            filtTypeStr = noCategoryStr;
        }
        //高销
        if (sortPreference != null && Objects.equals("sales", sortPreference)) {
            paramsMap.put("sort_type", "sort_redissale_desc");
        }

        if (StringUtil.isNotBlank(filtTypeStr)) {
            paramsMap.put("filt_type", filtTypeStr);
        }
        paramsMap.put("key", searchInput);
        paramsMap.put("pagesize", 50);
        paramsMap.put("page", 1);

        //基础查询参数
        StringBuilder requestUrl = new StringBuilder(jdSearchUrlTemplate);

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
        logger.info("RobotGetRecommendSku_168Vega -> processRequestUrl,非o2o查询 | requestUrl:{}", requestUrl.toString());
        return requestUrl.toString();
    }


    /**
     * 查询用户默认的收货地址
     * @param userPin
     * @return
     */
    public AddressInfoDTO getUserAddress(String userPin) {
        //默认收货地址取三级地址
        List<AddressInfoDTO> addressInfoDTOS = addressInfoExportRpc.queryAddressList(userPin);
        AddressInfoDTO addressInfoDTO = null;
        if (CollectionUtil.isNotEmpty(addressInfoDTOS)){
            addressInfoDTO = addressInfoDTOS.stream().filter(AddressInfoDTO::isAddressDefault).findFirst().orElse(null);
        }
        return addressInfoDTO;
    }

    private String getHasRecommendSkuRedisKey(String recordId, String pin) {
        return "has_recommend_sku_redis_key_" + pin + "_" + recordId;
    }

    private String getHasRecommendSkuKeywordRedisKey(String recordId, String pin) {
        return "has_recommend_sku_keyword_redis_key_" + pin + "_" + recordId;
    }

    private List<MainSearchProduct> processRequest(String requestUrl) {
        String searchResult = HttpUtil.getForEntity(requestUrl, null);
//        logger.info("RobotGetRecommendSkuVega-->searchJDSku，searchResult={}", JsonUtil.toJSONString(searchResult));
        if (StringUtil.isNotEmpty(searchResult)) {
            JSONObject jsonObject = JsonUtil.parseObject(searchResult);
            if (jsonObject.containsKey("Paragraph")) {
                List<Map> paragraphs = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("Paragraph")), Map.class);
//                logger.info("RobotGetRecommendSkuVega-->searchJDSku，paragraphs={}", JsonUtil.toJSONString(paragraphs));
                if (CollectionUtil.isNotEmpty(paragraphs)) {
                    List<MainSearchProduct> result = new ArrayList<>();
                    for (Map paragraph : paragraphs) {
//                        logger.info("RobotGetRecommendSkuVega-->searchJDSku，paragraph={}", JsonUtil.toJSONString(paragraph));
                        result.add(new MainSearchProduct(JSON.parseObject(JSON.toJSONString(paragraph))));
                    }
                    logger.info("RobotGetRecommendSku_168Vega-->searchJDSku，result={}", JsonUtil.toJSONString(result));
                    return result;
                }
            }
        }
        return null;
    }

    private List<MainSearchProduct> processFilterSkuRule(Map<String, List<MainSearchProduct>> productsMap, ScreenItemInfo screenItemInfo, boolean filterHaveShow) {
        if(filterHaveShow) {
            //过滤已推荐商品
            productsMap = processHasRecommendSku(productsMap, screenItemInfo);

    //        logger.info("过滤已推荐商品:{}", JSON.toJSONString(productsMap));
            //过滤违禁药和处方药
            productsMap = processForbiddenDrug(productsMap);
    //        logger.info("过滤违禁药和处方药:{}", JSON.toJSONString(productsMap));
        }
        final List<MainSearchProduct> products = mergeProducts(productsMap);
        //小于3个返回空
        if (products.size() < 3) {
            return new ArrayList<>();
        } else {
            return products.subList(0, 3);
        }
    }

    private List<String> processHasRecommendSkuKeyword(List<String> searchInput, ScreenItemInfo screenItemInfo) {
        logger.info("RobotGetRecommendSku_168Vega.processHasRecommendSkuKeyword | searchInput:{}", JSON.toJSONString(searchInput));
        List<String> result = new ArrayList<>();
        final String hasRecommendSkuKeywordRedisKey = getHasRecommendSkuKeywordRedisKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        final List<String> skuKeywords = jimRedisService.lRange(hasRecommendSkuKeywordRedisKey, 0L, -1L);
        logger.info("RobotGetRecommendSku_168Vega.processHasRecommendSkuKeyword | skuKeywords:{}", JSON.toJSONString(skuKeywords));
        if (CollectionUtil.isEmpty(skuKeywords)) {
            return searchInput;
        }

        for (String key : searchInput) {
            if (!skuKeywords.contains(key)) {
                result.add(key);
            }
        }
        logger.info("RobotGetRecommendSku_168Vega.processHasRecommendSkuKeyword | result:{}", JSON.toJSONString(result));
        return result;
    }


    private Map<String, List<MainSearchProduct>> processHasRecommendSku(Map<String, List<MainSearchProduct>> productsMap, ScreenItemInfo screenItemInfo) {
        Map<String, List<MainSearchProduct>> map = new HashMap<>();

        final String hasRecommendSkuRedisKey = getHasRecommendSkuRedisKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        final List<String> skuIds = jimRedisService.lRange(hasRecommendSkuRedisKey, 0L, -1L);

        if (CollectionUtil.isEmpty(skuIds)) {
            map = productsMap;
            return map;
        }

        for (Map.Entry<String, List<MainSearchProduct>> entry : productsMap.entrySet()) {
            final List<MainSearchProduct> collect = entry.getValue().stream().filter(x -> (!skuIds.contains(x.getSkuid()))).collect(Collectors.toList());
            logger.info("getKeywordLowestPriceRedisKey size:{}", collect.size());
            map.put(entry.getKey(), collect);
        }
        return map;
    }


    private Map<String, List<MainSearchProduct>> processForbiddenDrug(Map<String, List<MainSearchProduct>> productsMap) {

        String forbiddenDrugNamesStr = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robotRecommendPrescriptionDrugNames", "[]");
        final List<String> forbiddenDrugNames = JSON.parseArray(forbiddenDrugNamesStr, String.class);
        String prescriptionDrugNamesStr = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robotRecommendForbiddenDrugNames", "[]");
        final List<String> prescriptionDrugNames = JSON.parseArray(prescriptionDrugNamesStr, String.class);


        Map<String, List<MainSearchProduct>> map = new HashMap<>();
        for (Map.Entry<String, List<MainSearchProduct>> entry : productsMap.entrySet()) {
            final List<MainSearchProduct> collect = entry.getValue().stream().filter(x -> !prescriptionDrugNames.contains(x.getWarename())).filter(x -> !forbiddenDrugNames.contains(x.getWarename())).collect(Collectors.toList());
            logger.info("processForbiddenDrug size:{}", collect.size());

            map.put(entry.getKey(), collect);
        }

        return map;
    }

    private List<MainSearchProduct> mergeProducts(Map<String, List<MainSearchProduct>> productMap) {
        Set<String> skuIds = new HashSet<>();
        List<MainSearchProduct> result = new ArrayList<>();
        List<Iterator<MainSearchProduct>> iterators = new ArrayList<>();

        for (List<MainSearchProduct> productList : productMap.values()) {
            iterators.add(productList.iterator());
        }

        boolean hasNext = true;
        while (hasNext) {
            hasNext = false;
            for (Iterator<MainSearchProduct> iterator : iterators) {
                if (iterator.hasNext()) {
                    final MainSearchProduct next = iterator.next();
                    if (!skuIds.contains(next.getSkuid())) {
                        result.add(next);
                    }
                    skuIds.add(next.getSkuid());
                    hasNext = true;
                }
            }
        }
        logger.info("RobotGetRecommendSku_168Vega -> mergeProducts | result:{}", JSON.toJSONString(result));
        return result;
    }


}



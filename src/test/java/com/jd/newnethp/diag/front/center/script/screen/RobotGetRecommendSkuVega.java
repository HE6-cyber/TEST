package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 机器人获取推荐商品
 * @date 2024/5/30 14:51
 */
public class RobotGetRecommendSkuVega extends SingletonScript {
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private DuccUtil duccUtil;

    private static String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";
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
        jdSearchCategoryMap.put(173L, "[(]catid_str,,31443[|]catid_str,,6994[)]");
        jdSearchCategoryMap.put(174L, "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]");

    }

    private final static Map<Long, String> jdSearchNoCategoryMap = new HashMap<>();

    static {
        jdSearchNoCategoryMap.put(144L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(159L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(160L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(165L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(169L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(170L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(173L, "not_cid2,31463;not_cid2,14374;");
        jdSearchNoCategoryMap.put(174L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotGetRecommendSkuVega -> run");

        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        logger.info("RobotGetRecommendSkuVega -> run | pin:{}", screenItemInfo.getPin());

        //card_medicine 算法返回内容 {"search_iput":["桂林西瓜霜喷剂", "桂林西瓜霜"], "sort_preferences":["price","sales"], "intent": ["shop_assistant"]}
        JSONObject param = (JSONObject) binding.getVariable("param");
        logger.info("RobotGetRecommendSkuVega -> run | param:{}", param.toJSONString());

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
        logger.info("RobotGetRecommendSkuVega -> run  filterHaveShow={}",filterHaveShow);

        // 获取返回数量参数
        Integer returnCount = null;
        if (binding.hasVariable("returnCount")){
            returnCount = (Integer) binding.getVariable("returnCount");
        }
        logger.info("RobotGetRecommendSkuVega -> run  returnCount={}",returnCount);

        Object search_input = param.get("product_names");
        List<String> searchInput = JsonUtil.parseArray(JsonUtil.toJSONString(search_input), String.class);
        //过滤1小时内已推荐keyword,如果是问诊-疾病咨询意图则不过滤
        boolean shouldSkipProcess = Objects.equals(queryType, "疾病") || !filterHaveShow;
        if (!shouldSkipProcess) {
            searchInput = processHasRecommendSkuKeyword(searchInput, screenItemInfo);
        }
        logger.info("RobotGetRecommendSkuVega -> run | searchInput:{}, size:{}", searchInput, searchInput.size());


        final Map<String, List<Product>> productsMap = new HashMap<>();

        // 获取pin参数
        String userPin = null;
        Object pinObj = param.get("pin");
        if (Objects.nonNull(pinObj)) {
            userPin = pinObj.toString();
        }

        // 只有当userPin不为空时才打印日志和进行pin召回
        if (StringUtil.isNotEmpty(userPin)) {
            logger.info("RobotGetRecommendSkuVega -> run | using pin recall with pin:{}", userPin);
        }

        for (String key : searchInput) {
            final String requestUrl = processRequestUrl(screenItemInfo.getScreenItemId(), key, sortPreference, screenItemInfo, userPin);
            final List<Product> list = processRequest(requestUrl);
            productsMap.put(key, list);
        }
        List<Product> list = new ArrayList<>();
        list = processFilterSkuRule(productsMap, screenItemInfo, filterHaveShow, returnCount);
        final List<String> skuIdList = list.stream().map(Product::getSkuid).collect(Collectors.toList());
        final List<String> productNames = list.stream().map(Product::getWarename).collect(Collectors.toList());
        //保存推荐过的sku
        saveSkuId2Redis(skuIdList, searchInput, screenItemInfo);

        Map<String, Object> map = new HashMap<>();
        map.put("skuIdList", skuIdList);
        map.put("productNameList", productNames);
        logger.info("RobotGetRecommendSkuVega -> skuIdList:{}", JSON.toJSONString(skuIdList));
        logger.info("RobotGetRecommendSkuVega -> productNameList:{}", JSON.toJSONString(productNames));
        logger.info("RobotGetRecommendSkuVega -> run | result:{}", JSON.toJSONString(map));
        return map;
    }

    private void saveSkuId2Redis(List<String> skuIdList, List<String> searchInput, ScreenItemInfo screenItemInfo) {
        final String hasRecommendSkuRedisKey = getHasRecommendSkuRedisKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        jimRedisService.lPush(hasRecommendSkuRedisKey, skuIdList.toArray(new String[0]));
        jimRedisService.expire(hasRecommendSkuRedisKey, 60 * 60);

        final String hasRecommendSkuKeywordRedisKey = getHasRecommendSkuKeywordRedisKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        jimRedisService.lPush(hasRecommendSkuKeywordRedisKey, searchInput.toArray(new String[0]));
        jimRedisService.expire(hasRecommendSkuKeywordRedisKey, 60 * 60);
    }


    private String processRequestUrl(Long itemId, String searchInput, String sortPreference, ScreenItemInfo screenItemInfo, String userPin) {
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
        paramsMap.put("user_pin", screenItemInfo.getPin());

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
        logger.info("RobotGetRecommendSkuVega -> processRequestUrl | requestUrl:{}", requestUrl.toString());
        return requestUrl.toString();
    }

    private String getHasRecommendSkuRedisKey(String recordId, String pin) {
        return "has_recommend_sku_redis_key_" + pin + "_" + recordId;
    }

    private String getHasRecommendSkuKeywordRedisKey(String recordId, String pin) {
        return "has_recommend_sku_keyword_redis_key_" + pin + "_" + recordId;
    }

    private List<Product> processRequest(String requestUrl) {
        String searchResult = HttpUtil.getForEntity(requestUrl, null);
//        logger.info("RobotGetRecommendSkuVega-->searchJDSku，searchResult={}", JsonUtil.toJSONString(searchResult));
        if (StringUtil.isNotEmpty(searchResult)) {
            JSONObject jsonObject = JsonUtil.parseObject(searchResult);
            if (jsonObject.containsKey("Paragraph")) {
                List<Map> paragraphs = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("Paragraph")), Map.class);
//                logger.info("RobotGetRecommendSkuVega-->searchJDSku，paragraphs={}", JsonUtil.toJSONString(paragraphs));
                if (CollectionUtil.isNotEmpty(paragraphs)) {
                    List<Product> result = new ArrayList<>();
                    for (Map paragraph : paragraphs) {
//                        logger.info("RobotGetRecommendSkuVega-->searchJDSku，paragraph={}", JsonUtil.toJSONString(paragraph));
                        result.add(new Product(JSON.parseObject(JSON.toJSONString(paragraph))));
                    }
                    logger.info("RobotGetRecommendSkuVega-->searchJDSku，result={}", JsonUtil.toJSONString(result));
                    return result;
                }
            }
        }
        return null;
    }


    private List<Product> processFilterSkuRule(Map<String, List<Product>> productsMap, ScreenItemInfo screenItemInfo, boolean filterHaveShow, Integer returnCount) {
        if(filterHaveShow) {
            //过滤已推荐商品
            productsMap = processHasRecommendSku(productsMap, screenItemInfo);

//        logger.info("过滤已推荐商品:{}", JSON.toJSONString(productsMap));
            //过滤违禁药和处方药
            productsMap = processForbiddenDrug(productsMap);
        }
//        logger.info("过滤违禁药和处方药:{}", JSON.toJSONString(productsMap));

        final List<Product> products = mergeProducts(productsMap);
        if (Objects.nonNull(returnCount)){
            if (products.size() < returnCount) {
                return products;
            } else {
                return products.subList(0, returnCount);
            }
        }else {
            if (products.size() < 3) {
                return new ArrayList<>();
            } else {
                return products.subList(0, 3);
            }
        }

    }

    private List<String> processHasRecommendSkuKeyword(List<String> searchInput, ScreenItemInfo screenItemInfo) {
        logger.info("RobotGetRecommendSkuVega.processHasRecommendSkuKeyword | searchInput:{}", JSON.toJSONString(searchInput));
        List<String> result = new ArrayList<>();
        final String hasRecommendSkuKeywordRedisKey = getHasRecommendSkuKeywordRedisKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        final List<String> skuKeywords = jimRedisService.lRange(hasRecommendSkuKeywordRedisKey, 0L, -1L);
        logger.info("RobotGetRecommendSkuVega.processHasRecommendSkuKeyword | skuKeywords:{}", JSON.toJSONString(skuKeywords));
        if (CollectionUtil.isEmpty(skuKeywords)) {
            return searchInput;
        }

        for (String key : searchInput) {
            if (!skuKeywords.contains(key)) {
                result.add(key);
            }
        }
        logger.info("RobotGetRecommendSkuVega.processHasRecommendSkuKeyword | result:{}", JSON.toJSONString(result));
        return result;
    }


    private Map<String, List<Product>> processHasRecommendSku(Map<String, List<Product>> productsMap, ScreenItemInfo screenItemInfo) {
        Map<String, List<Product>> map = new HashMap<>();

        final String hasRecommendSkuRedisKey = getHasRecommendSkuRedisKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        final List<String> skuIds = jimRedisService.lRange(hasRecommendSkuRedisKey, 0L, -1L);

        if (CollectionUtil.isEmpty(skuIds)) {
            map = productsMap;
            return map;
        }

        for (Map.Entry<String, List<Product>> entry : productsMap.entrySet()) {
            final List<Product> collect = entry.getValue().stream().filter(x -> (!skuIds.contains(x.getSkuid()))).collect(Collectors.toList());
            logger.info("getKeywordLowestPriceRedisKey size:{}", collect.size());
            map.put(entry.getKey(), collect);
        }
        return map;
    }


    private Map<String, List<Product>> processForbiddenDrug(Map<String, List<Product>> productsMap) {

        String forbiddenDrugNamesStr = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robotRecommendPrescriptionDrugNames", "[]");
        final List<String> forbiddenDrugNames = JSON.parseArray(forbiddenDrugNamesStr, String.class);
        String prescriptionDrugNamesStr = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "robotRecommendForbiddenDrugNames", "[]");
        final List<String> prescriptionDrugNames = JSON.parseArray(prescriptionDrugNamesStr, String.class);


        Map<String, List<Product>> map = new HashMap<>();
        for (Map.Entry<String, List<Product>> entry : productsMap.entrySet()) {
            final List<Product> collect = entry.getValue().stream().filter(x -> !prescriptionDrugNames.contains(x.getWarename())).filter(x -> !forbiddenDrugNames.contains(x.getWarename())).collect(Collectors.toList());
            logger.info("processForbiddenDrug size:{}", collect.size());

            map.put(entry.getKey(), collect);
        }

        return map;
    }

    private List<Product> mergeProducts(Map<String, List<Product>> productMap) {
        Set<String> skuIds = new HashSet<>();
        List<Product> result = new ArrayList<>();
        List<Iterator<Product>> iterators = new ArrayList<>();

        for (List<Product> productList : productMap.values()) {
            iterators.add(productList.iterator());
        }

        boolean hasNext = true;
        while (hasNext) {
            hasNext = false;
            for (Iterator<Product> iterator : iterators) {
                if (iterator.hasNext()) {
                    final Product next = iterator.next();
                    if (!skuIds.contains(next.getSkuid())) {
                        result.add(next);
                    }
                    skuIds.add(next.getSkuid());
                    hasNext = true;
                }
            }
        }
        logger.info("RobotGetRecommendSkuVega -> mergeProducts | result:{}", JSON.toJSONString(result));
        return result;
    }


}

class Product {
    private String extname;
    private String warename;
    private String WareExtendList;
    private String color;
    private String brand_id;
    private String skuid;
    private String comment_num;
    private String comment_good_rate;
    private String shop_name;
    private int rank;
    private Double price;

    public Product(JSONObject jsonObject) {
        JSONObject content = jsonObject.getJSONObject("Content");
        if (content != null) {
            this.extname = content.getString("extname") != null ? content.getString("extname") : "";
            this.warename = content.getString("warename") != null ? content.getString("warename") : "";
            this.WareExtendList = content.getString("WareExtendList") != null ? content.getString("WareExtendList") : "";
            this.color = content.getString("color") != null ? content.getString("color") : "";
        } else {
            this.extname = "";
            this.warename = "";
            this.WareExtendList = "";
            this.color = "";
        }

        this.brand_id = jsonObject.getString("brand_id") != null ? jsonObject.getString("brand_id") : "";

        JSONObject searchInfo = jsonObject.getJSONObject("search_info");
        if (searchInfo != null) {
            this.skuid = searchInfo.getString("skuid");
            this.price = searchInfo.getDouble("dredisprice");
        } else {
            this.skuid = null;
            this.price = null;
        }

        this.comment_num = jsonObject.getString("commentcount_fuzzy") != null ? jsonObject.getString("commentcount_fuzzy") : "";
        this.comment_good_rate = jsonObject.getString("good") != null ? jsonObject.getString("good") : "";
        this.shop_name = jsonObject.getString("shop_name") != null ? jsonObject.getString("shop_name") : "";

        JSONObject bSearch = jsonObject.getJSONObject("b_search");
        if (bSearch != null) {
            this.rank = bSearch.getInteger("pos_after_rank") != null ? bSearch.getInteger("pos_after_rank") : 100;
        } else {
            this.rank = 100;
        }
    }


    public String getExtname() {
        return extname;
    }

    public void setExtname(String extname) {
        this.extname = extname;
    }

    public String getWarename() {
        return warename;
    }

    public void setWarename(String warename) {
        this.warename = warename;
    }

    public String getWareExtendList() {
        return WareExtendList;
    }

    public void setWareExtendList(String wareExtendList) {
        WareExtendList = wareExtendList;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getBrand_id() {
        return brand_id;
    }

    public void setBrand_id(String brand_id) {
        this.brand_id = brand_id;
    }

    public String getSkuid() {
        return skuid;
    }

    public void setSkuid(String skuid) {
        this.skuid = skuid;
    }

    public String getComment_num() {
        return comment_num;
    }

    public void setComment_num(String comment_num) {
        this.comment_num = comment_num;
    }

    public String getComment_good_rate() {
        return comment_good_rate;
    }

    public void setComment_good_rate(String comment_good_rate) {
        this.comment_good_rate = comment_good_rate;
    }

    public String getShop_name() {
        return shop_name;
    }

    public void setShop_name(String shop_name) {
        this.shop_name = shop_name;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}


package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;

import java.util.*;


/**
 * @Classname ScreenJDSearchVega
 * @Description 京东搜索
 * @Date 2023/12/7 3:56 下午
 * @Created by xuheng
 */
public class RobotJDSearchSkuVega extends SingletonScript {

    private static String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";
    private final static String jdSearchExpressionKey = "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]";
    private static Map<Long, String> screenItem_sku_coupon_map = new HashMap();

    static {
        screenItem_sku_coupon_map.put(129L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1007949154\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoenR9_MabTVfsYSpid723k8mku-P0\"}]");
        screenItem_sku_coupon_map.put(134L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1007949154\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoenR9_MabTVfsYSpid723k8mku-P0\"}]");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("RobotJDSearchSkuVega-->inter，binding={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            if (!binding.hasVariable("jsonObject")) {
                logger.error("RobotJDSearchSkuVega jsonObject is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }

            final JSONObject jsonObject = (JSONObject) binding.getVariable("jsonObject");

            String key = jsonObject.containsKey("key") ? jsonObject.getString("key") : "";
            String pageSize = jsonObject.containsKey("pageSize") ? jsonObject.getString("pageSize") : "20";
            String page = jsonObject.containsKey("page") ? jsonObject.getString("page") : "1";
            String sort_type = jsonObject.containsKey("sortType") ? jsonObject.getString("sortType") : "sort_default";


            Map<String, Object> paramsMap = new HashMap<>();
            //综合推荐（默认值）：sort_default
            //评论数从高到低：sort_commentcount_desc
            //销量从高到低（默认值）：sort_totalsales15_desc
            paramsMap.put("sort_type", sort_type);
            paramsMap.put("key", key);
            paramsMap.put("filt_type", "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;");
            paramsMap.put("pagesize", pageSize);
            paramsMap.put("page", page);

            List<JSONObject> skus = searchJDSku(paramsMap);
            if (CollectionUtil.isNotEmpty(skus)) {
                map.put("data", skus);
            }
        } catch (Exception e) {
            logger.error("RobotJDSearchSkuVega#run error", e);
        }
        return map;
    }

    private List<JSONObject> searchJDSku(Map<String, Object> paramsMap) {
        StringBuilder requestUrl = new StringBuilder(jdSearchUrlTemplate);
        for (Map.Entry<String, Object> param : paramsMap.entrySet()) {
            requestUrl.append("&");
            requestUrl.append(param.getKey());
            requestUrl.append("=");
            requestUrl.append(param.getValue());
        }
        if (StringUtil.isNotEmpty(jdSearchExpressionKey)) {
            requestUrl.append("&expression_key=");
            requestUrl.append(jdSearchExpressionKey);
        }
        logger.info("RobotJDSearchSkuVega-->searchJDSku，requestUrl={}", requestUrl.toString());
        String searchResult = HttpUtil.getForEntity(requestUrl.toString(), null);
        logger.info("RobotJDSearchSkuVega-->searchJDSku，searchResult={}", JsonUtil.toJSONString(searchResult));
        if (StringUtil.isNotEmpty(searchResult)) {
            JSONObject jsonObject = JsonUtil.parseObject(searchResult);
            if (jsonObject.containsKey("Paragraph")) {
                List<Map> paragraphs = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("Paragraph")), Map.class);
                logger.info("RobotJDSearchSkuVega-->searchJDSku，paragraphs={}", JsonUtil.toJSONString(paragraphs));
                if (CollectionUtil.isNotEmpty(paragraphs)) {
                    List<JSONObject> result = new ArrayList<>();
                    for (Map paragraph : paragraphs) {
                        if (paragraph.containsKey("search_info")) {
                            logger.info("RobotJDSearchSkuVega-->searchJDSku，search_info={}", JsonUtil.toJSONString(paragraph.get("search_info")));
                            JSONObject skuObj = (JSONObject) paragraph.get("search_info");
                            if (Objects.isNull(skuObj)) {
                                continue;
                            }
                            JSONObject sku = new JSONObject();
                            sku.put("skuId", skuObj.get("skuid"));
                            sku.put("commentcount_fuzzy", paragraph.get("commentcount_fuzzy"));
                            sku.put("good", paragraph.get("good"));
                            result.add(sku);
                        }
                    }
                    logger.info("RobotJDSearchSkuVega-->searchJDSku，result={}", JsonUtil.toJSONString(result));
                    return result;
                }
            }
        }
        return null;
    }
}

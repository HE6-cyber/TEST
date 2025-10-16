package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.coupon.soa.business.client.result.component.CanUseCoupon;
import com.jd.coupon.soa.business.client.result.component.ComponentCanUseCouponResult;
import com.jd.coupon.soa.business.client.result.component.SkuCanUseCoupon;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.mycoupon.client.result.DiscountInfo;
import com.jd.mycoupon.client.result.DiscountItem;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.knowledge.base.client.shanheai.dto.KnowledgeCellVectorSearchDto;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeCellSearchParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Classname ScreenJDSearchVega
 * @Description 京东搜索
 * @Date 2023/12/7 3:56 下午
 * @Created by xuheng
 */
public class FrontFassScreenJDSearchVega extends SingletonScript {
    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;

    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;

    @Autowired
    private CommentExportRpc commentExportRpc;

    private final static Map<Long, String> jdSearchCategoryMap = new HashMap<>();

    static {
        jdSearchCategoryMap.put(165L, "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]");
        jdSearchCategoryMap.put(167L, "[(]catid_str,,27983[|]catid_str,,12178[|]catid_str,,12163[)]");
        jdSearchCategoryMap.put(168L, "catid_str,,9192");
        jdSearchCategoryMap.put(169L, "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]");
        jdSearchCategoryMap.put(170L, "catid_str,,13314");
        jdSearchCategoryMap.put(172L, "[(]catid_str,,27983[|]catid_str,,12178[|]catid_str,,12163[)]");
        jdSearchCategoryMap.put(173L, "[(]catid_str,,31443[|]catid_str,,6994[)]");

    }

    private final static Map<Long, String> jdSearchNoCategoryMap = new HashMap<>();

    static {
        jdSearchNoCategoryMap.put(165L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(169L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(170L, "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;not_cid2,22333;not_cid2,27991;");
        jdSearchNoCategoryMap.put(173L, "not_cid2,31463;not_cid2,14374;");
    }

    private static String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";
    private final static String jdSearchExpressionKey = "[(]catid_str,,13314[|]catid_str,,9192[|]catid_str,,27983[|]catid_str,,27546[)]";
    private static Map<Long, String> screenItem_sku_coupon_map = new HashMap();

    static {
        screenItem_sku_coupon_map.put(129L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1007949154\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoenR9_MabTVfsYSpid723k8mku-P0\"}]");
        screenItem_sku_coupon_map.put(134L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1007949154\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoenR9_MabTVfsYSpid723k8mku-P0\"}]");
        screenItem_sku_coupon_map.put(170L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"ALL\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoenR9_MabTVfsYSpid723k8mku-P0\"}]");
    }

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassScreenJDSearchVega-->inter，binding={}", JsonUtil.toJSONString(binding));
        Map map = new HashMap();
        try {
            if (!binding.hasVariable("pin")) {
                logger.error("FrontFassScreenSkuConsultVega pin is null");
                throw new BusinessException(BusinessErrorCode.PIN_IS_NULL);
            }
            if (!binding.hasVariable("screenRecordId")) {
                return map;
            }
            Long screenRecordId = (Long) binding.getVariable("screenRecordId");
            String pin = (String) binding.getVariable("pin");

            ScreenRecordParam screenRecordParam = new ScreenRecordParam();
            screenRecordParam.setScreenRecordId(screenRecordId);
            screenRecordParam.setUserPin(pin);
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(screenRecordParam);
            if (screenRecord == null) {
                return map;
            }
            String key = binding.hasVariable("key") ? (String) binding.getVariable("key") : "";
            String pageSize = binding.hasVariable("pageSize") ? (String) binding.getVariable("pageSize") : "20";
            String page = binding.hasVariable("page") ? (String) binding.getVariable("page") : "1";
            String sort_type = binding.hasVariable("sortType") ? (String) binding.getVariable("sortType") : "sort_default";
            String knowledgeId = binding.hasVariable("knowledgeId") ? (String) binding.getVariable("knowledgeId") : "";

            List<Map> skus = new ArrayList<>();
            if (StringUtil.isNotBlank(knowledgeId)) {
                int pageNum = Integer.parseInt(page);
                int pageSizeNum = Integer.parseInt(pageSize);
                int totalCount = pageNum * pageSizeNum;
                Long[] knowledgeIds = JSON.parseArray(knowledgeId, Long.class).toArray(new Long[0]);
                KnowledgeCellSearchParam knowledgeCellSearchParam = new KnowledgeCellSearchParam();
                knowledgeCellSearchParam.setKnowledgeId(knowledgeIds);
                knowledgeCellSearchParam.setContent(key);
                knowledgeCellSearchParam.setMinScore(0.0);
                knowledgeCellSearchParam.setMaxNums(totalCount);
                knowledgeCellSearchParam.setTopK(totalCount);
                List<KnowledgeCellVectorSearchDto> knowledgeCellVectorSearchDtos =
                        knowledgeBaseInfoClientRpc.searchKnowledgeInfo(knowledgeCellSearchParam);
                knowledgeCellVectorSearchDtos = knowledgeCellVectorSearchDtos.subList((pageNum - 1) * pageSizeNum, totalCount);
                Set<String> skuIdSet = new HashSet<>();
                List<Long> skuIdList = new ArrayList<>();
                for (KnowledgeCellVectorSearchDto dto : knowledgeCellVectorSearchDtos) {
                    String knowledgeExtend = dto.getExtend();
                    JSONObject knowledgeExtendJson = JSONObject.parseObject(knowledgeExtend);
                    String skuId = knowledgeExtendJson.getString("skuid");
                    if (StringUtil.isNotBlank(skuId) && !skuIdSet.contains(skuId)) {
                        skuIdList.add(Long.valueOf(skuId));
                        skuIdSet.add(skuId);
                    }
                }
                Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(skuIdList);
                logger.info("FrontFassScreenJDSearchVega-->run commentSummarys={}", JsonUtil.toJSONString(commentSummarys));
                List<Map> finalSkus = new ArrayList<>();
                for (Long skuId : skuIdList) {
                    if(commentSummarys.containsKey(skuId)) {
                        Map skuMap = new HashMap();
                        skuMap.put("skuid", skuId);
                        skuMap.put("commentcount_fuzzy", commentSummarys.get(skuId).get("commentCountStr"));
                        skuMap.put("good", commentSummarys.get(skuId).get("goodRateShow"));
                        finalSkus.add(skuMap);
                    }
                }
                skus.addAll(finalSkus);
                logger.info("FrontFassScreenJDSearchVega-->run，skus={}", skus);
            } else {
                Map<String, Object> paramsMap = new HashMap<>();
                //综合推荐（默认值）：sort_default
                //评论数从高到低：sort_commentcount_desc
                //销量从高到低（默认值）：sort_totalsales15_desc
                paramsMap.put("sort_type", sort_type);
                paramsMap.put("key", key);
                if (MapUtils.isNotEmpty(jdSearchNoCategoryMap)) {
                    final String s = jdSearchNoCategoryMap.get(screenRecord.getScreenItemId());
                    if (StringUtil.isNotBlank(s)) {
                        paramsMap.put("filt_type", s);
                    } else {
                        paramsMap.put("filt_type", "not_cid2,15056;not_cid2,20076;not_cid2,34065;not_cid2,14203;");
                    }
                }
                if (MapUtils.isNotEmpty(jdSearchCategoryMap)) {
                    final String s = jdSearchCategoryMap.get(screenRecord.getScreenItemId());
                    if (StringUtil.isNotBlank(s)) {
                        paramsMap.put("expression_key", s);
                    } else {
                        paramsMap.put("expression_key", jdSearchExpressionKey);
                    }
                }
                paramsMap.put("user_pin",pin);
                paramsMap.put("pagesize", pageSize);
                paramsMap.put("page", page);

                skus = searchJDSku(paramsMap);
            }

            if (CollectionUtil.isNotEmpty(skus)) {
                List<Map> date = buildList(skus, screenRecord);
                Pagination<Map> result = new Pagination<>();
                result.setPageNo(Integer.valueOf(page));
                result.setPageSize(Integer.valueOf(pageSize));
                result.setTotalCount(999);
                result.setData(date);
                map.put("code", BusinessErrorCode.SUCCESS.getCode());
                map.put("msg", BusinessErrorCode.SUCCESS.getDescription());
                map.put("data", result);
            }
        } catch (Exception e) {
            logger.error("FrontFassScreenJDSearchVega#run error", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FRONTFASSSCREENJDSEARCHVEGA_ERROR, String.format("FrontFassScreenJDSearchVega error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), e.getMessage()));
        }
        return map;
    }

    private List<Map> buildList(List<Map> list, ScreenRecordDTO screenRecordDTO) {
        logger.info("FrontFassScreenJDSearchVega.buildList,listSize={}", list.size());
        List<Map> result = new ArrayList<>();
        if (CollectionUtil.isEmpty(list)) {
            return result;
        }
        List<String> skuid = list.stream().filter(v -> v.containsKey("skuid")).map(v -> (String) v.get("skuid")).collect(Collectors.toList());
        logger.info("FrontFassScreenJDSearchVega.buildList,skuid={}", JsonUtil.toJSONString(skuid));
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(skuid, screenRecordDTO.getUserPin());
        if (MapUtils.isEmpty(productInfoBySkuIds)) {
            return result;
        }
        Map<String, Map> skuMap = list.stream().filter(v -> v.containsKey("skuid")).collect(Collectors.toMap(v -> (String) v.get("skuid"), Function.identity()));
        List<ProductInfo> collect1 = productInfoBySkuIds.values().stream().collect(Collectors.toList());
        Map<String, CanUseCoupon> skuCanCouponMap = getSkuCanCouponMap(screenRecordDTO, collect1);
        for (String s : skuid) {
            ProductInfo productInfo = productInfoBySkuIds.get(s);
            if (productInfo == null) {
                continue;
            }
            Map map1 = skuMap.get(s);
            if (MapUtils.isEmpty(map1)) {
                continue;
            }
            Map map = JsonUtil.parseObject(JsonUtil.toJSONString(productInfo), Map.class);
            CanUseCoupon canUseCoupon = skuCanCouponMap.get(productInfo.getSkuId());
            if (canUseCoupon != null) {
                int couponStyle = canUseCoupon.getCouponStyle();
                //1、满减couponStyle=0，取quota(门槛)和discount(优惠金额)——例，满100元减30元
                //2、折扣couponStyle=3，取批次扩展字段，ext_type=19，discountInfo——例，满100享7折，最高减50元
                //3、每满减couponStyle=28，取批次扩展字段，ext_type=54，everyMoneyOff——例，每满100元减20元，最高减60元
                //https://joyspace.jd.com/sheets/3MVWtL8b1MvmnDj5JR4W
                String discountDesc = null;
                if (0 == couponStyle) {
                    discountDesc = "满" + canUseCoupon.getQuota().stripTrailingZeros().toPlainString() + "减" + canUseCoupon.getParValue().stripTrailingZeros().toPlainString();
                } else {
                    Map<String, String> batchExtMap = canUseCoupon.getBatchExtMap();
                    String discountDesc1 = canUseCoupon.getDiscountDesc();
                    DiscountInfo discountInfo = null;
                    if (StringUtil.isNotBlank(discountDesc1)) {
                        try {
                            discountInfo = JsonUtil.parseObject(discountDesc1, DiscountInfo.class);
                        } catch (Exception e) {
                        }
                    }
                    discountDesc = getcoupondDiscountDesc(couponStyle, batchExtMap, discountInfo);
                }
                if (StringUtil.isNotBlank(discountDesc)) {
                    map.put("discountDesc", discountDesc);
                }
            }
            if (map.containsKey("discountDesc")) {
                map.put("couponType", "专享券");
            }
            Object commentCountStr = map1.get("commentcount_fuzzy");
            Object goodRateShow = map1.get("good");
            String skuDesc = null;
            if (!"0".equals(commentCountStr) && !"0".equals(goodRateShow)) {
                skuDesc = commentCountStr + "条评价·" + goodRateShow + "%好评率";
            }
            map.put("skuDesc", skuDesc);
            Long aLong = null;
            try {
                aLong = Long.valueOf(s);
                int goodsType = goodsTypeDiscerner.discern(aLong);
                // 返回结果就是识别出的商品类型   10：自营
                map.put("iconText", goodsType == 10 ? "自营" : null);
            } catch (NumberFormatException e) {

            }
            String url = "https://item.jd.com/" + s + ".html";
            map.put("linkUrl", url);

            result.add(map);
        }
        return result;
    }

    private String getcoupondDiscountDesc(int couponStyle, Map<String, String> batchExtMap, DiscountInfo discountInfo) {
        String discountDesc = null;
        if (3 == couponStyle) {
            String s = batchExtMap.get("19");
            JSONObject jsonObject = JsonUtil.parseObject(s);
            if (Objects.nonNull(jsonObject)) {
                discountInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject), DiscountInfo.class);
            }
            if (discountInfo != null) {
                DiscountItem discountItem = discountInfo.getInfo().stream().findFirst().orElse(null);
                if (discountItem != null) {
                    discountDesc = "满" + discountItem.getQuota().stripTrailingZeros().toPlainString() + "享" + discountItem.getDiscount().multiply(new BigDecimal(10)).stripTrailingZeros().toPlainString() + "折";
                }
            }
        }
        if (28 == couponStyle) {
            String s = batchExtMap.get("54");
            JSONObject jsonObject = JsonUtil.parseObject(s);
            if (Objects.nonNull(jsonObject)) {
                discountInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject), DiscountInfo.class);
            }
            if (discountInfo != null) {
                DiscountItem discountItem = discountInfo.getInfo().stream().findFirst().orElse(null);
                if (discountItem != null) {
                    discountDesc = "每满" + discountItem.getQuota().stripTrailingZeros().toPlainString() + "减" + discountItem.getDiscount().stripTrailingZeros().toPlainString();
                }
            }
        }
        return discountDesc;
    }

    private Map<String, CanUseCoupon> getSkuCanCouponMap(ScreenRecordDTO screenRecordDTO, List<ProductInfo> collect1) {
        Map<String, CanUseCoupon> skuCanCouponMap = new HashMap<>();
        try {

            ComponentCanUseCouponResult canUseCoupons = couponGeneralServiceRpc.findCanUseCoupons(screenRecordDTO.getUserPin(), collect1);
            String couponMap = screenItem_sku_coupon_map.get(screenRecordDTO.getScreenItemId());
            List<String> batchId = new ArrayList<>();
            if (StringUtil.isNotBlank(couponMap)) {
                List<JSONObject> list = JsonUtil.parseArray(couponMap, JSONObject.class);
                batchId = list.stream().filter(a -> a.containsKey("batchId")).map(a -> a.getString("batchId")).collect(Collectors.toList());
            }
            if (canUseCoupons != null) {
                for (SkuCanUseCoupon skuCanUseCoupon : canUseCoupons.getSkuCanUseCouponList()) {
                    List<String> finalBatchId = batchId;
                    CanUseCoupon canUseCoupon = skuCanUseCoupon.getComponentCouponList().stream().filter(v -> finalBatchId.contains(v.getBatchId() + "") || finalBatchId.contains("ALL")).findFirst().orElse(null);
                    skuCanCouponMap.put(skuCanUseCoupon.getComponentSku().getSku(), canUseCoupon);
                }
            }
        } catch (Exception e) {
        }
        logger.info("FrontFassScreenJDSearchVega-->getSkuCanCouponMap end, skuCanCouponMap={}", JsonUtil.toJSONString(skuCanCouponMap));
        return skuCanCouponMap;
    }

    private List<Map> searchJDSku(Map<String, Object> paramsMap) {
        StringBuilder requestUrl = new StringBuilder(jdSearchUrlTemplate);
        for (Map.Entry<String, Object> param : paramsMap.entrySet()) {
            requestUrl.append("&");
            requestUrl.append(param.getKey());
            requestUrl.append("=");
            requestUrl.append(param.getValue());
        }
        logger.info("FrontFassScreenJDSearchVega-->searchJDSku，requestUrl={}", requestUrl);
        String searchResult = HttpUtil.getForEntity(requestUrl.toString(), null);
        logger.info("FrontFassScreenJDSearchVega-->searchJDSku，searchResult={}", JsonUtil.toJSONString(searchResult));
        if (StringUtil.isNotEmpty(searchResult)) {
            JSONObject jsonObject = JsonUtil.parseObject(searchResult);
            if (jsonObject.containsKey("Paragraph")) {
                List<Map> paragraphs = JsonUtil.parseArray(JsonUtil.toJSONString(jsonObject.get("Paragraph")), Map.class);
                logger.info("FrontFassScreenJDSearchVega-->searchJDSku，paragraphs={}", JsonUtil.toJSONString(paragraphs));
                if (CollectionUtil.isNotEmpty(paragraphs)) {
                    List<Map> result = new ArrayList<>();
                    for (Map paragraph : paragraphs) {
                        if (paragraph.containsKey("search_info")) {
                            logger.info("FrontFassScreenJDSearchVega-->searchJDSku，search_info={}", JsonUtil.toJSONString(paragraph.get("search_info")));
                            JSONObject skuObj = (JSONObject) paragraph.get("search_info");
                            if (Objects.isNull(skuObj)) {
                                continue;
                            }
                            JSONObject sku = new JSONObject();
                            sku.put("skuid", skuObj.get("skuid"));
                            sku.put("commentcount_fuzzy", paragraph.get("commentcount_fuzzy"));
                            sku.put("good", paragraph.get("good"));
                            result.add(sku);
                        }
                    }
                    logger.info("FrontFassScreenJDSearchVega-->searchJDSku，result={}", JsonUtil.toJSONString(result));
                    return result;
                }
            }
        }
        return null;
    }
}

package com.jd.newnethp.diag.front.center.script.screen;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.coupon.soa.business.client.result.component.CanUseCoupon;
import com.jd.coupon.soa.business.client.result.component.ComponentCanUseCouponResult;
import com.jd.coupon.soa.business.client.result.component.SkuCanUseCoupon;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.mycoupon.client.result.DiscountInfo;
import com.jd.mycoupon.client.result.DiscountItem;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.StoreInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.StoreBaseInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.MainSearchProduct;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 单独构建商品卡片
 * @date 2025/3/20 17:17
 */
public class RobotBuildSkuCardTemplateVega extends SingletonScript {

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Autowired
    private CommentExportRpc commentExportRpc;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Autowired
    private StoreInfoRpc storeInfoRpc;
    @Autowired
    private JimRedisService jimRedisService;

    private static final Map<Long, String> screenItem_sku_coupon_map = new HashMap();

    private static final Map<Long, String> LEFT_ICON_MAP = new HashMap();


    static {
        screenItem_sku_coupon_map.put(147L, "[{\"couponTitle\":\"kasjhfkjh\",\"batchId\":\"1014182378\",\"putKey\":\"AAROH_xIpeffAs_-naABEFoeDF2EN55vMSbYSQIt7AqLWpOdnjo\",\"textMsg\":\"终于等待您来了，送您一张20元大额神券，快来领取吧，一人只能领取一次哦，同时我也可以解答您的用药疑惑，为您推荐您需要的商品~\"}]");
        LEFT_ICON_MAP.put(173L, "https://img10.360buyimg.com/imagetools/jfs/t1/311483/3/1179/1009/6825e6daFd26053f9/86afe06d04aa8e79.png");
    }


    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildSkuCardTemplateVega -> run | binding:{}", JSONObject.toJSONString(binding));
        if (!binding.hasVariable("screenItemInfo")) {
            logger.error("RobotBuildSkuCardTemplateVega screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");

        List<String> productNames = null;
        if (!binding.hasVariable("product_names")) {
            logger.error("RobotBuildSkuCardTemplateVega product_names is null");
        }
        productNames = (List<String>) binding.getVariable("product_names");

        List<String> skuIdList = null;
        if (!binding.hasVariable("skuIdList")) {
            logger.error("RobotBuildSkuCardTemplateVega skuIdList is null");
        }
        skuIdList = (List<String>) binding.getVariable("skuIdList");

        JSONObject bizData = new JSONObject();
        if (binding.hasVariable("bizData")) {
            bizData = (JSONObject) binding.getVariable("bizData");
        }

        List<MainSearchProduct> skuProductList = null;
        if (binding.hasVariable("skuProductList")) {
            skuProductList = (List<MainSearchProduct>) binding.getVariable("skuProductList");
        }
        String streamChatId = null;
        if (binding.hasVariable("streamChatId")) {
            streamChatId = (String) binding.getVariable("streamChatId");
        }

        logger.info("RobotBuildSkuCardTemplateVega -> run | skuProductList:{}", JSONObject.toJSONString(skuProductList));

        Integer returnCount = null;
        if (binding.hasVariable("returnCount")) {
            returnCount = (Integer) binding.getVariable("returnCount");
        }
        logger.info("RobotBuildSkuCardTemplateVega -> run returnCount:{}", returnCount);

        return buildDrugListData(skuProductList, skuIdList, productNames, bizData, screenItemInfo, streamChatId, returnCount);
    }

    private Object buildDrugListData(List<MainSearchProduct> skuProductList, List<String> stringList, List<String> searchInput, JSONObject bizData, ScreenItemInfo screenItemInfo, String streamChatId,Integer returnCount) {
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePriceForO2O(skuProductList, stringList, screenItemInfo.getPin());
        //把map按照ProductInfo里有store_id的排在最后,形成有序LinkedHashMap

        Map templateData = new HashMap();
        List<Map> skuList = new ArrayList();
        List<Long> collect = stringList.stream().map(Long::parseLong).collect(Collectors.toList());
        Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(collect);
        //获取商品可用优惠券
        List<ProductInfo> collect1 = productInfoBySkuIds.values().stream().collect(Collectors.toList());
        Map<String, CanUseCoupon> skuCanCouponMap = getSkuCanCouponMap(screenItemInfo, collect1);

        for (Long skuId : collect) {
            if (!productInfoBySkuIds.containsKey(skuId.toString())) {
                continue;
            }
            Map map = new HashMap();
            ProductInfo productInfo = productInfoBySkuIds.get(skuId.toString());
            if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                continue;
            }
            try {
                int goodsType = goodsTypeDiscerner.discern(skuId);
                // 返回结果就是识别出的商品类型   10：自营
                map.put("iconText", goodsType == 10 ? "自营" : null);
            } catch (NumberFormatException e) {
            }
            CanUseCoupon canUseCoupon = skuCanCouponMap.get(productInfo.getSkuId());
            if (canUseCoupon != null) {
                int couponStyle = canUseCoupon.getCouponStyle();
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
                String couponMap = screenItem_sku_coupon_map.get(screenItemInfo.getScreenItemId());
                String batchId = null;
                if (StringUtil.isNotBlank(couponMap)) {
                    List<JSONObject> list = JsonUtil.parseArray(couponMap, JSONObject.class);
                    batchId = list.stream().map(a -> a.getString("batchId")).findFirst().orElse(null);
                }
                map.put("batchId", batchId);
            }

            //放入时效等信息,根据skuProductList获取当前key对应的时效信息
            if (CollectionUtil.isNotEmpty(skuProductList)) {
                MainSearchProduct product = skuProductList.stream().filter(a -> skuId.toString().equals(a.getSkuid())).findFirst().orElse(null);
                //如果有店铺id,设置秒送信息
                if (product != null && StringUtil.isNotBlank(product.getStore_id())) {
                    map.put("agingtext", product.getAgingtext());
                    map.put("store_timeliness", product.getStore_timeliness());
                    map.put("iconText2", "秒送");
                    //放入商家id
                    map.put("store_id", product.getStore_id());
                    //根据商家id获取商家名称
                    StoreBaseInfo storeBaseInfo = storeInfoRpc.queryStoreInfo(Long.parseLong(product.getStore_id()));
                    if (storeBaseInfo != null) {
                        Map<String, String> storeTagInfo = storeBaseInfo.getStoreTagInfo();
                        if (MapUtil.isNotEmpty(storeTagInfo)) {
                            String storeNature = storeTagInfo.get("store_nature");
                            if (StringUtil.isNotBlank(storeNature) && "1".equals(storeNature)) {
                                map.put("iconText", "自营");
                            }
                        }
                    }
                    map.put("vender_id", product.getVender_id());
                    //放入门店的跳转地址
                    String storeUrl = "openapp.jdmobile://virtual?params={\"category\":\"jump\",\"des\":\"jdmp\",\"appId\":\"B594E1702946F919D4B3B9C0DA5B4985\",\"vapptype\":\"1\",\"path\":\"pages/index/index.html\",\"mpMode\":\"1\",\"scene\":\"idyde0\",\"param\":{\"storeId\":\"{storeId}\", \"venderId\":\"{venderId}\",\"source\":\"medi_channel_feeds_jump_storehome\",\"bizType\":1,\"skuId\":\"{skuId}\"}}";
                    map.put("store_url", storeUrl.replace("{storeId}", product.getStore_id()).replace("{venderId}", product.getVender_id()).replace("{skuId}", product.getSkuid()));
                }
            }
            //设置运营品标记缓存，给后续构建商卡埋点标记使用
            if (StringUtil.isNotBlank(streamChatId)) {
                final String markRedisKey = RobotRedisKeyUtil.getRobotShopGuideSkuMarkRedisKey(streamChatId, String.valueOf(skuId));
                final boolean isOperationalSku = jimRedisService.exsits(markRedisKey);
                if (isOperationalSku) {
                    map.put("skuSource", "operation");
                }
            }
            map.put("skuImg", productInfo.getImgDfsUrl());
            map.put("skuId", productInfo.getSkuId());
            map.put("skuName", productInfo.getSkuName());
            map.put("skuPrice", productInfo.getJdPrice());
            map.put("showPrice", productInfo.getShowPrice());
            map.put("linePrice", productInfo.getLinePrice());
            if (MapUtils.isNotEmpty(commentSummarys) && commentSummarys.containsKey(skuId)) {
                Map map1 = commentSummarys.get(skuId);
                String skuDesc = null;
                Object commentCountStr = map1.get("commentCountStr");
                Object goodRateShow = map1.get("goodRateShow");
                if (!"0".equals(commentCountStr) && !(0 == (int) goodRateShow)) {
                    skuDesc = goodRateShow + "%好评率";
                }
                map.put("skuDesc", skuDesc);
            }
            String s = "https://item.jd.com/" + skuId + ".html";
            map.put("linkUrl", s);
            if (map.containsKey("linkUrl")) {
                map.put("clickType", "link");
            }
            skuList.add(map);
        }
        if (Objects.nonNull(returnCount)) {
            skuList = skuList.subList(0, Math.min(skuList.size(), returnCount));
        } else {
            skuList = skuList.subList(0, Math.min(skuList.size(), 3));
        }
        //把skuList中map中有store_id排在最后
        List<Map> sortedList = skuList.stream()
                .sorted(Comparator.comparing(map -> Objects.isNull(map.get("store_id")) ? 0 : 1))
                .collect(Collectors.toList());
        logger.info("排序后的skuList:{}", JsonUtil.toJSONString(sortedList));
        List skuBtnList = new ArrayList();
        Map btn = new HashMap();
        if (CollectionUtil.isNotEmpty(searchInput)) {
            btn.put("key", searchInput.get(0));
            if (bizData.containsKey("knowledgeId")) {
                btn.put("knowledgeId", bizData.get("knowledgeId"));
                btn.put("showTabs", false);
            }
            btn.put("text", "查看更多商品");
            btn.put("clickType", "popUpEvent");
            btn.put("eventAction", "searchSku");
        }
        if (MapUtils.isNotEmpty(btn)) {
            skuBtnList.add(btn);
        }

        Map content = new HashMap();
        content.put("skuList", sortedList);
        content.put("skuBtnList", skuBtnList);
        Map header = new HashMap();
        header.put("title", "为您精选的商品");
        if (bizData.containsKey("title")) {
            header.put("title", bizData.get("title"));
        }

        // 添加高亮显示支持
        if (bizData.containsKey("titleTextList")) {
            header.put("titleTextList", bizData.get("titleTextList"));
        }

        templateData.put("header", header);
        templateData.put("content", content);
        String bgImg = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");
        templateData.put("nativeId", "00010201");

        return templateData;
    }


    private Map<String, CanUseCoupon> getSkuCanCouponMap(ScreenItemInfo screenItemInfo, List<ProductInfo> collect1) {
        Map<String, CanUseCoupon> skuCanCouponMap = new HashMap<>();
        try {

            ComponentCanUseCouponResult canUseCoupons = couponGeneralServiceRpc.findCanUseCoupons(screenItemInfo.getPin(), collect1);
            String couponMap = screenItem_sku_coupon_map.get(screenItemInfo.getScreenItemId());
            List<String> batchId = new ArrayList<>();
            if (StringUtil.isNotBlank(couponMap)) {
                List<JSONObject> list = JsonUtil.parseArray(couponMap, JSONObject.class);
                batchId = list.stream().filter(a -> a.containsKey("batchId")).map(a -> a.getString("batchId")).collect(Collectors.toList());
            }
            if (canUseCoupons != null) {
                for (SkuCanUseCoupon skuCanUseCoupon : canUseCoupons.getSkuCanUseCouponList()) {
                    List<String> finalBatchId = batchId;
                    CanUseCoupon canUseCoupon = skuCanUseCoupon.getComponentCouponList().stream().filter(v -> finalBatchId.contains(v.getBatchId() + "")).findFirst().orElse(null);
                    skuCanCouponMap.put(skuCanUseCoupon.getComponentSku().getSku(), canUseCoupon);
                }
            }
        } catch (Exception e) {
            logger.error("Robot4BuildRecommendMaterialVega -> getSkuCanCouponMap | exception,", e);
        }
        return skuCanCouponMap;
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

}

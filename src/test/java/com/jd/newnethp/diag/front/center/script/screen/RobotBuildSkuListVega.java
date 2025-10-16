package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.coupon.soa.business.client.result.component.CanUseCoupon;
import com.jd.coupon.soa.business.client.result.component.ComponentCanUseCouponResult;
import com.jd.coupon.soa.business.client.result.component.SkuCanUseCoupon;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.mycoupon.client.result.DiscountInfo;
import com.jd.mycoupon.client.result.DiscountItem;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 构造sku列表
 * @date 2024/12/24 20:17
 */
public class RobotBuildSkuListVega extends SingletonScript {

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Autowired
    private CommentExportRpc commentExportRpc;
    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Override
    public Object run(Binding binding) {
        JSONObject result = new JSONObject();
        logger.info("RobotBuildSkuListVega -> run | binding:{}", JSON.toJSONString(binding));
        if (!binding.hasVariable("skuList")) {
            logger.info("RobotBuildSkuListVega skuList isEmpty");
            return null;
        }
        if (!binding.hasVariable("pin")) {
            logger.info("RobotBuildSkuListVega pin isEmpty");
            return null;
        }
        List<String> skuList = (List<String>) binding.getVariable("skuList");
        String pin = (String) binding.getVariable("pin");

        List<Map<String, Object>> skuListResult = new ArrayList<>();

        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(skuList, pin);
        List<Long> collect = skuList.stream().map(Long::parseLong).collect(Collectors.toList());
        Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(collect);
        //获取商品可用优惠券
        Map<String, CanUseCoupon> skuCanCouponMap = getSkuCanCouponMap(pin, new ArrayList<>(productInfoBySkuIds.values()));
        for (Map.Entry<String, ProductInfo> entry : productInfoBySkuIds.entrySet()) {
            Map map = new HashMap();
            ProductInfo productInfo = entry.getValue();
            if (!Integer.valueOf(1).equals(productInfo.getSkuStatus())) {
                continue;
            }
            String key = entry.getKey();
            Long skuIdLong = null;
            try {
                skuIdLong = Long.valueOf(key);
                int goodsType = goodsTypeDiscerner.discern(skuIdLong);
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
            }
            map.put("skuImg", productInfo.getImgDfsUrl());
            map.put("skuId", productInfo.getSkuId());
            map.put("skuName", productInfo.getSkuName());
            map.put("skuPrice", productInfo.getJdPrice());
            map.put("showPrice", productInfo.getShowPrice());
            map.put("linePrice", productInfo.getLinePrice());
            if (MapUtils.isNotEmpty(commentSummarys) && commentSummarys.containsKey(skuIdLong)) {
                Map map1 = commentSummarys.get(skuIdLong);
                String skuDesc = null;
                Object commentCountStr = map1.get("commentCountStr");
                Object goodRateShow = map1.get("goodRateShow");
                if (!"0".equals(commentCountStr) && !(0 == (int) goodRateShow)) {
                    skuDesc = goodRateShow + "%好评率";
                }
                map.put("skuDesc", skuDesc);
            }
            String s = "https://item.jd.com/" + entry.getKey() + ".html";
            map.put("linkUrl", s);
            map.put("clickType", "link");
            skuListResult.add(map);
        }

        result.put("skuList", skuListResult);
        return result;
    }


    private Map<String, CanUseCoupon> getSkuCanCouponMap(String pin, List<ProductInfo> collect1) {
        Map<String, CanUseCoupon> skuCanCouponMap = new HashMap<>();
        try {
            ComponentCanUseCouponResult canUseCoupons = couponGeneralServiceRpc.findCanUseCoupons(pin, collect1);
            List<String> batchId = new ArrayList<>();
            if (canUseCoupons != null) {
                for (SkuCanUseCoupon skuCanUseCoupon : canUseCoupons.getSkuCanUseCouponList()) {
                    CanUseCoupon canUseCoupon = skuCanUseCoupon.getComponentCouponList().stream().filter(v -> batchId.contains(v.getBatchId() + "")).findFirst().orElse(null);
                    skuCanCouponMap.put(skuCanUseCoupon.getComponentSku().getSku(), canUseCoupon);
                }
            }
        } catch (Exception e) {
            logger.error("RobotBuildSkuListVega -> getSkuCanCouponMap | exception,", e);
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

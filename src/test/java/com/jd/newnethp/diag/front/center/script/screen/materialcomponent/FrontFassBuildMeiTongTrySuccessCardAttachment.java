package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.gms.crs.model.Image;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.MaterialRpcService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;


/**
 * @author houkaifan.1
 * @description: 试戴成功页商卡信息构造
 * @date 2025/09/11 17:05
 */

public class FrontFassBuildMeiTongTrySuccessCardAttachment extends SingletonScript {

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Autowired
    private MaterialRpcService materialRpcService;


    @Override
    public Object run(Binding binding) {
        logger.info("BuildMeiTongTrySuccessCardAttachment -> run | binding:{}", JSONObject.toJSONString(binding));
        if (!binding.hasVariable("pin")) {
            logger.error("BuildMeiTongTrySuccessCardAttachment pin is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String userPin = (String) binding.getVariable("pin");

        if (!binding.hasVariable("skuId")) {
            logger.error("BuildMeiTongTrySuccessCardAttachment skuId is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String skuId = (String) binding.getVariable("skuId");

        return buildMeiTongTrySuccessCard(skuId, userPin);
    }

    private Object buildMeiTongTrySuccessCard(String skuId, String userPin) {

        Map templateData = new HashMap();
        Map map = new HashMap();
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(Collections.singletonList(skuId), userPin);
        if (org.apache.commons.collections.MapUtils.isEmpty(productInfoBySkuIds) || !productInfoBySkuIds.containsKey(skuId)) {
            logger.error("BuildMeiTongTrySuccessCardAttachment productInfoBySkuIds is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        logger.info("BuildMeiTongTrySuccessCardAttachment -> run|productInfoBySkuIds:{}", JSON.toJSONString(productInfoBySkuIds));

        //自营标签 返回结果就是识别出的商品类型   10：自营
        int goodsType = goodsTypeDiscerner.discern(Long.parseLong(skuId));

        String color = "";
        color = productQueryRpc.querySkuInfo(skuId).getColor();
        if (StringUtil.isEmpty(color)) {
            logger.error("BuildMeiTongTrySuccessCardAttachment productInfoBySkuIds is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        // 批量查图片
        Set<String> skuIdSet = new HashSet<>();
        skuIdSet.add(skuId);
        List<Image> images = materialRpcService.queryImage(skuIdSet).get(skuId);
        List<Map<String, String>> intelligentImages = materialRpcService.queryIntelligentImage(skuIdSet).get(skuId);

        map.put("iconText", goodsType == 10 ? "自营" : null);
        map.put("skuImg", productInfoBySkuIds.get(skuId).getImgDfsUrl());
        map.put("skuId", productInfoBySkuIds.get(skuId).getSkuId());
        map.put("skuName",productInfoBySkuIds.get(skuId).getSkuName());
        map.put("skuPrice", productInfoBySkuIds.get(skuId).getJdPrice());
        map.put("showPrice", productInfoBySkuIds.get(skuId).getShowPrice());
        map.put("linePrice", productInfoBySkuIds.get(skuId).getLinePrice());
        map.put("finalPrice", productInfoBySkuIds.get(skuId).getFinalPrice());
        map.put("finalPriceText", "到手价");

        map.put("color", color);

        // 只取第一个 businessImageType 为 hc 的图片 path
//        String imagePath = images.stream()
//                .filter(img -> "hc".equals(img.getBusinessImageType()))
//                .map(Image::getPath)
//                .findFirst()
//                .orElse(null); // 如果没有则为 null
//
//        map.put("images", imagePath);
        map.put("intelligentImage",intelligentImages.get(0).get("imageUrl"));
        map.put("imagesPath",
                images.stream()
                        .filter(img -> img.getType() != null && img.getType() == 0
                                && img.getIsPrimary() != null && img.getIsPrimary() == 0)
                        .map(Image::getPath)
                        .findFirst()
                        .orElse(null));
        map.put("buttonText","立即购买");
        map.put("buttonIcon","https://img12.360buyimg.com/imagetools/jfs/t1/348497/7/1984/660/68c299faF713105ca/ad2aaa1873b6b75b.png");
        map.put("buttonUrl","https://p.m.jd.com/cart/cart.action?fromnav=1&sceneval=2&jxsid=17550631866107085949&appCode=ms0ca95114");

        map.put("leftUpIcon","https://img13.360buyimg.com/imagetools/jfs/t1/340904/16/9586/264/68c29aebFee7590f6/48875a37ca18e307.png");

        String s = "https://item.jd.com/" + skuId + ".html";
        map.put("linkUrl", s);
        if (map.containsKey("linkUrl")) {
            map.put("clickType", "link");
        }

        Map content = new HashMap();
        content.put("skuList", Arrays.asList(map));
        Map header = new HashMap();
        String title = "当前试戴美瞳";
        header.put("title", title);

        templateData.put("header", header);
        templateData.put("content", content);
        templateData.put("code", "meiTongTrySuccessCard");
        templateData.put("nativeId", "");

        return templateData;
    }
}

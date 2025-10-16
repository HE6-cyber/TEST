package com.jd.newnethp.diag.front.center.script.screen.common;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 通用构建分组商卡
 */
public class BuildCommonSkuGroupCardVega extends SingletonScript {

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Resource
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private CommentExportRpc commentExportRpc;
    @Override
    public Object run(Binding binding) {
        logger.info("BuildCommonSkuGroupCardVega run binding:{}", JsonUtil.toJSONString(binding));
        if (!binding.hasVariable("products") || !binding.hasVariable("userPin")) {
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<JSONObject> products = (List<JSONObject>)binding.getVariable("products");
        String userPin = binding.getVariable("userPin").toString();
        String cardTitle = binding.getVariable("cardTitle").toString();
        String subTitle = "";
        if(binding.hasVariable("subTitle")){
            subTitle = binding.getVariable("subTitle").toString();
        }
        if (CollectionUtil.isEmpty(products)) {
            return null;
        }
        List<String> allSkuIds = products.stream().map(p -> (List<String>)p.getObject("skuIds", new TypeReference<List<String>>() {
        })).flatMap(List::stream).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(allSkuIds)) {
            return null;
        }
        Map<String, ProductInfo> productInfoBySkuIdsMap = browseHistoryApiRpc.getProductInfoIncludePrice(allSkuIds, userPin);
        Map<Long, Map> commentSummarysMap = commentExportRpc.getCommentSummarys(allSkuIds.stream()
                .map(Long::valueOf).collect(Collectors.toList()));
        //构建商卡
        List<JSONObject> contentDataList = new ArrayList<>();
        for (JSONObject productObj : products) {
            String genericName = productObj.getString("pName");
            List<String> skuIdList = productObj.getObject("skuIds", new TypeReference<List<String>>() {
            });
            if(Objects.isNull(skuIdList)){
                continue;
            }
            if (skuIdList.size() > 2) {
                skuIdList = skuIdList.subList(0, 2);
            }
            List<JSONObject> skuList = new ArrayList<>();
            for (String skuId : skuIdList) {
                ProductInfo product = productInfoBySkuIdsMap.get(skuId);
                if (Objects.isNull(product)) {
                    break;
                }
                JSONObject skuMap = new JSONObject();
                skuMap.put("skuImg", product.getImgDfsUrl());
                skuMap.put("addCartIcon", "xxxx");
                skuMap.put("skuId", product.getSkuId());
                skuMap.put("skuName", product.getSkuName());
                skuMap.put("skuPrice", product.getJdPrice());
                skuMap.put("showPrice", product.getShowPrice());
                skuMap.put("linePrice", product.getLinePrice());
                String s = "https://item.jd.com/" + skuId + ".html";
                skuMap.put("linkUrl", s);
                if (skuMap.containsKey("linkUrl")) {
                    skuMap.put("clickType", "link");
                }
                if (MapUtils.isNotEmpty(commentSummarysMap) && commentSummarysMap.containsKey(Long.valueOf(skuId))) {
                    Map map1 = commentSummarysMap.get(Long.valueOf(skuId));
                    String skuDesc = null;
                    Object commentCountStr = map1.get("commentCountStr");
                    Object goodRateShow = map1.get("goodRateShow");
                    if (!"0".equals(commentCountStr) && !(0 == (int) goodRateShow)) {
                        skuDesc = goodRateShow + "%好评率";
                    }
                    skuMap.put("skuDesc", skuDesc);
                }
                //自营标识
                try {
                    int goodsType = goodsTypeDiscerner.discern(Long.parseLong(skuId));
                    // 返回结果就是识别出的商品类型   10：自营
                    skuMap.put("iconText", goodsType == 10 ? "自营" : null);
                } catch (NumberFormatException e) {
                    logger.error("");
                }
                skuList.add(skuMap);

            }
            List skuBtnList = new ArrayList();
            Map btn = new HashMap();
            if(productObj.containsKey("searchKey")){
                btn.put("key", productObj.getString("searchKey"));
            }else {
                btn.put("key", genericName);
            }
            btn.put("text", "查看更多商品");
            btn.put("clickType", "popUpEvent");
            btn.put("eventAction", "searchSku");
            if (MapUtils.isNotEmpty(btn)) {
                skuBtnList.add(btn);
            }
            JSONObject jsonObjectSku = new JSONObject();
            jsonObjectSku.put("skuList", skuList);
            jsonObjectSku.put("skuBtnList", skuBtnList);
            jsonObjectSku.put("genericName", genericName);
            if (productObj.containsKey("pLabels")) {
                jsonObjectSku.put("diseaseInfoList", productObj.getJSONArray("pLabels"));
            }
            contentDataList.add(jsonObjectSku);
        }

        if (CollectionUtils.isEmpty(contentDataList)) {
            logger.error("RobotBuildFeaturedProductCardAttachment.run contentDataList为空 ");
            return null;
        }

        JSONObject jsonObject = new JSONObject();
        JSONObject header = new JSONObject();
        header.put("title", cardTitle);
        if(StringUtil.isEmpty(subTitle)) {
            subTitle = "";
        }
        header.put("subTitle", subTitle);
        jsonObject.put("header", header);
        jsonObject.put("content", contentDataList);

        Map<String,Object> cardObj = new HashMap<>();
        cardObj.put("data", jsonObject);
        cardObj.put("position", "suffix");
        cardObj.put("code", "00010278");
        cardObj.put("nativeId", "00010278");
        logger.info("BuildCommonSkuGroupCardVega run result:{}", JsonUtil.toJSONString(cardObj));
        return cardObj;
    }
}

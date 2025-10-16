package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSONObject;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.m.core.rank.client.dto.gather.revert.RevertItem;
import com.jd.m.core.rank.client.dto.gather.revert.RevertParam;
import com.jd.m.core.rank.client.dto.gather.revert.RevertQuery;
import com.jd.m.core.rank.client.dto.gather.revert.RevertRank;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.RankInfoGatherServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 构建竖型sku商卡
 * @date 2025/9/10 13:50
 */
public class BuildHowSelectSkuCardAttachment extends SingletonScript {

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;
    @Autowired
    private CommentExportRpc commentExportRpc;
    @Autowired
    private RankInfoGatherServiceRpc rankInfoGatherServiceRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("BuildHowSelectSkuCardAttachment -> run | binding:{}", JSONObject.toJSONString(binding));
        if (!binding.hasVariable("screenItemInfo")) {
            logger.error("BuildHowSelectSkuCardAttachment screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");

        List<String> productNames = null;
        if (!binding.hasVariable("product_names")) {
            logger.error("BuildHowSelectSkuCardAttachment product_names is null");
        }
        productNames = (List<String>) binding.getVariable("product_names");

        List<String> skuIdList = null;
        if (!binding.hasVariable("skuIdList")) {
            logger.error("BuildHowSelectSkuCardAttachment skuIdList is null");
        }
        skuIdList = (List<String>) binding.getVariable("skuIdList");

        Map<String, Object> skuRecommendReason = null;
        if (!binding.hasVariable("skuRecommendReason")) {
            logger.error("BuildHowSelectSkuCardAttachment skuRecommendReason is null");
        }
        skuRecommendReason = (Map<String, Object>) binding.getVariable("skuRecommendReason");

        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }
        JSONObject cardObj = new JSONObject();
        cardObj.put("data", buildSkuListData(skuIdList, productNames, screenItemInfo, skuRecommendReason));
        cardObj.put("position", "suffix");
        cardObj.put("code", "00010299");
        cardObj.put("nativeId", "00010299");

        return cardObj;
    }

    private Object buildSkuListData(List<String> skuIdList, List<String> productNames, ScreenItemInfo screenItemInfo, Map<String, Object> skuRecommendReason) {
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(skuIdList, screenItemInfo.getPin());

        Map templateData = new HashMap();
        List<Map> skuList = new ArrayList();
        List<Long> collect = skuIdList.stream().map(Long::valueOf).collect(Collectors.toList());
        Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(collect);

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

            //调用排行榜信息
            RevertParam revertParam = buildRevertParam(productInfoBySkuIds, skuId.toString());
            RevertRank revertRank = rankInfoGatherServiceRpc.batchGetReverts(revertParam);

            if (Objects.nonNull(revertRank) && MapUtils.isNotEmpty(revertRank.getItemMap())) {

                final List<RevertItem> revertItems = revertRank.getItemMap().get(String.valueOf(skuId));

                if (CollectionUtil.isNotEmpty(revertItems)) {
                    final RevertItem revertItem = revertItems.get(0);
                    map.put("revertRankName", revertItem.getName());
                    map.put("revertRankTitle", revertItem.getTitle());
                    map.put("revertRankH5JumpUrl", revertItem.getH5JumpUrl());
                    map.put("revertRankJumpUrl", revertItem.getJump());
                }
            }

            if (MapUtils.isNotEmpty(skuRecommendReason)) {
                map.put("skuRecommendReason", skuRecommendReason.get(skuId.toString()));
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
        if (skuList.size() > 3) {
            skuList = skuList.subList(0, 3);
        }

        Map content = new HashMap();
        content.put("skuList", skuList);
        Map header = new HashMap();
        String title = "优选推荐";
        if (CollectionUtil.isNotEmpty(productNames)) {
            title = productNames.get(0) + " " + title;
        }
        header.put("title", title);

        templateData.put("header", header);
        templateData.put("content", content);

        return templateData;
    }


    private RevertParam buildRevertParam(Map<String, ProductInfo> productInfoBySkuIds, String skuId) {
        RevertParam param = new RevertParam();
        List<RevertQuery> queries = new ArrayList<>();

        RevertQuery query = new RevertQuery();
        query.setSkuId(skuId);
        query.setCid1(String.valueOf(productInfoBySkuIds.get(skuId).getCid1()));
        query.setCid2(String.valueOf(productInfoBySkuIds.get(skuId).getCid2()));
        query.setCid3(String.valueOf(productInfoBySkuIds.get(skuId).getCatid()));
        queries.add(query);

        param.setQuerys(queries);
        return param;
    }


}

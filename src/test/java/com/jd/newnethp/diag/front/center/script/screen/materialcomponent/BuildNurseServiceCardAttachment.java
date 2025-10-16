package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description: 构造护士上门服务卡片
 * @date 2025/9/17 13:46
 */
public class BuildNurseServiceCardAttachment extends SingletonScript {


    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Autowired
    private CommentExportRpc commentExportRpc;

    @Override
    public Object run(Binding binding) {
        logger.info("BuildNurseServiceCardAttachment -> run | enter");
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);

        final List<String> skuIdList = (List<String>) binding.getVariable("skuIdList");

        final JSONObject jsonObject = buildNurseCard(skuIdList, listener);
        logger.info("BuildNurseServiceCardAttachment -> run | result:{}", JSONObject.toJSONString(jsonObject));

        return jsonObject;
    }


    private JSONObject buildNurseCard(List<String> skuIdList, ChatbotStreamEventSourceListener listener) {
        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }
        List<Long> collect = skuIdList.stream().map(Long::parseLong).collect(Collectors.toList());
        Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(collect);

        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(skuIdList, listener.getScreenItemInfo().getPin());

        List<JSONObject> list = new ArrayList<>();
        for (String skuId : skuIdList) {

            final ProductInfo productInfo = productInfoBySkuIds.get(skuId);
            if (Objects.isNull(productInfo)) {
                continue;
            }

            JSONObject sku = new JSONObject();
            sku.put("skuId", productInfo.getSkuId());
            sku.put("skuName", productInfo.getSkuName());
            sku.put("unit", "起/次");
            sku.put("url", "https://item.jd.com/" + productInfo.getSkuId() + ".html");
            sku.put("image", productInfo.getImgDfsUrl());
            sku.put("skuPrice", productInfo.getJdPrice());
            sku.put("showPrice", productInfo.getShowPrice());
            sku.put("linePrice", productInfo.getLinePrice());
            if (MapUtils.isNotEmpty(commentSummarys) && commentSummarys.containsKey(Long.valueOf(skuId))) {
                Map map1 = commentSummarys.get(Long.valueOf(skuId));
                String skuDesc = null;
                Object commentCountStr = map1.get("commentCountStr");
                Object goodRateShow = map1.get("goodRateShow");
                if (!"0".equals(commentCountStr) && !(0 == (int) goodRateShow)) {
                    skuDesc = goodRateShow + "%好评率";
                }
                sku.put("skuDesc", skuDesc);
            }
            list.add(sku);
        }
        JSONObject templateData = new JSONObject();
        JSONObject head = new JSONObject();
        head.put("title", "专业护士服务");
        templateData.put("head", head);
        JSONObject content = new JSONObject();
        content.put("list", list);
        templateData.put("content", content);

        JSONObject cardObj = new JSONObject();
        cardObj.put("data", templateData);
        cardObj.put("position", "suffix");
        cardObj.put("code", "00010300");
        cardObj.put("nativeId", "00010300");
        return cardObj;
    }

}

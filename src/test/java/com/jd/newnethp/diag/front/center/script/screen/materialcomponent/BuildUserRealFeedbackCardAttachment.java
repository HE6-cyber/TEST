package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.gms.GoodsTypeDiscerner;
import com.jd.lme.client.api.domain.read.response.LabelIcon;
import com.jd.lme.client.api.domain.read.response.LabelResult;
import com.jd.m.core.rank.client.dto.gather.revert.RevertItem;
import com.jd.m.core.rank.client.dto.gather.revert.RevertParam;
import com.jd.m.core.rank.client.dto.gather.revert.RevertQuery;
import com.jd.m.core.rank.client.dto.gather.revert.RevertRank;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.utils.ChatbotConfigPropertyUtil;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.comment.CommentExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.LmeLabelReadApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.KnowledgeBaseInfoClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.RankInfoGatherServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AlgorithmicAtomicInterfaceComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.knowledge.base.client.shanheai.param.KnowledgeBaseQueryParam;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author lijinzhao6
 * @description: 商品评价卡片
 * @date 2025/8/14 20:13
 */
public class BuildUserRealFeedbackCardAttachment extends SingletonScript {

    @Autowired
    private KnowledgeBaseInfoClientRpc knowledgeBaseInfoClientRpc;

    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    @Autowired
    private GoodsTypeDiscerner goodsTypeDiscerner;

    @Autowired
    private RankInfoGatherServiceRpc rankInfoGatherServiceRpc;

    @Autowired
    private CommentExportRpc commentExportRpc;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private AlgorithmicAtomicInterfaceComponent algorithmicAtomicInterfaceComponent;
    @Autowired
    private ChatbotConfigPropertyUtil propertyUtil;

    @Autowired
    private LmeLabelReadApiRpc lmeLabelReadApiRpc;

    private final static String BUILDUSERREALFEEDBACKCARD_VALUE = "1";

    private final static Map<Integer,String> RANK_INFO_MAP = new HashMap<>();

    private final static Map<Integer,String> RANK_ICON_MAP = new HashMap<>();
    static {
        RANK_INFO_MAP.put(10,"热卖榜");
        RANK_INFO_MAP.put(8,"数据趋势榜");
        RANK_INFO_MAP.put(13,"金榜");
        RANK_INFO_MAP.put(16,"折扣榜");
        RANK_INFO_MAP.put(19,"好评榜");
        RANK_INFO_MAP.put(22,"回购榜");

        RANK_ICON_MAP.put(10,"https://img11.360buyimg.com/imagetools/jfs/t1/333232/19/7410/2509/68b5386aF8a0008cd/8f39549fb7ccceb6.png");
        RANK_ICON_MAP.put(8,"https://img12.360buyimg.com/imagetools/jfs/t1/343145/25/2079/3996/68c24360F47f3f131/9314ab86ae7ac32c.png");
        RANK_ICON_MAP.put(13,"https://img10.360buyimg.com/imagetools/jfs/t1/325943/20/18715/1603/68c24360Fdb8144a9/acb1c1e306ed0853.png");
        RANK_ICON_MAP.put(16,"https://img14.360buyimg.com/imagetools/jfs/t1/329110/6/11995/2107/68c24360Fc0236f0b/58ed634a0d39d5c1.png");
        RANK_ICON_MAP.put(19,"https://img12.360buyimg.com/imagetools/jfs/t1/351153/19/2079/2300/68c24360Fa06346d1/ded9754712e1b9b4.png");
        RANK_ICON_MAP.put(22,"https://img10.360buyimg.com/imagetools/jfs/t1/344669/20/2010/1958/68c24360F7d71adeb/d48161d390562c45.png");
    }

    @Override
    public Object run(Binding binding) {

        logger.info("BuildUserRealFeedbackCardAttachment -> run | binding:{}", JSON.toJSONString(binding));
        Object param = binding.getVariable("screenItemInfo");
        if (Objects.isNull(param)) {
            logger.error("BuildUserRealFeedbackCardAttachment screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) param;
        try {
            String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
            //算法评价总结有值：skuId = "100000381997";
            //大数据评价结果有值：100049573188
            //权益有值: 100043764184
            //查询商品通用名和sku名称
            if (StringUtil.isEmpty(skuId)) {
                logger.error("BuildUserRealFeedbackCardAttachment -> run | 无skuId");
                return null;
            }
            if(screenItemInfo.getScreenItemId().equals(172L)) {
                JSONObject skuEvaluationCard = buildEvaluateCard(skuId, screenItemInfo.getPin(), "aiSummary");
                if (Objects.nonNull(skuEvaluationCard)) {
                    return skuEvaluationCard;
                } else {
                    JSONObject skuRightsCard = buildSkuRightsCard(skuId, screenItemInfo.getPin());
                    if (Objects.nonNull(skuRightsCard)) {
                        return skuRightsCard;
                    }
                }
            }
            return null;
        }
        catch (Throwable throwable) {
            logger.error("BuildUserRealFeedbackCardAttachment -> run | error", throwable);
        }
        return null;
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
        // 可选额外参数
//        Map<String, Object> params = new HashMap<>();
//        params.put("extraField", "value");
//        param.setParams(params);
        return param;
    }

    private JSONObject buildSkuRightsCard(String skuId, String userPin) {
        Map<String, LabelResult> labelResultMap = lmeLabelReadApiRpc.listLabel(skuId, userPin);
        if (Objects.isNull(labelResultMap) || labelResultMap.isEmpty()) {
            return null;
        }
        if (labelResultMap.containsKey("tsfw")) {
            LabelResult tsfw = labelResultMap.get("tsfw");
            Optional<LabelIcon> labelOp = tsfw.getIcons().stream().filter(t -> t.getCode().equals("s203") || t.getCode().equals("p181")).findFirst();
            if (labelOp.isPresent()) {
                JSONObject cardObj = new JSONObject();
                JSONObject header = new JSONObject();
                header.put("title", labelOp.get().getName());
                header.put("tipsContent", labelOp.get().getDesc());
                header.put("tipsIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/328317/23/14001/1266/68b53869Fc524134f/b39fc8f26bb6d775.png");
                header.put("leftIcon", "https://img13.360buyimg.com/imagetools/jfs/t1/330737/38/7256/4984/68b53869F01e0a5c6/291ed84cfb4f1c7b.png");
                cardObj.put("header", header);
                JSONObject content = new JSONObject();
                JSONObject jsonObject = buildSkuInfo(skuId, userPin);

                List<JSONObject> evaContents = new ArrayList<>();
                JSONObject eva1 = new JSONObject();
                eva1.put("text","您咨询的这款商品享有");
                evaContents.add(eva1);
                JSONObject eva2 = new JSONObject();
                eva2.put("text","“"+labelOp.get().getName()+"”");
                eva2.put("highlight", "rgba(235,173,124,0.16)");
                evaContents.add(eva2);
                JSONObject eva3 = new JSONObject();
                eva3.put("text","权益，可以放心选购哦！");
                evaContents.add(eva3);

                jsonObject.put("contentText", evaContents);
                content.put("skuList", Arrays.asList(jsonObject));
                cardObj.put("content", content);
                //外层依赖此字段判断卡片类型
                cardObj.put("nativeId", "00010293");
                return cardObj;
            }
        }
        return null;
    }

    private JSONObject buildEvaluateCard(String skuId, String userPin, String evaluateSource){
        //调用商品印象标签
        //调用大模型总结sku内容
        KnowledgeBaseQueryParam queryParam = new KnowledgeBaseQueryParam();
        queryParam.setSkuId(Long.valueOf(skuId));
        //queryParam.setSkuId(100011000572L);
        Map<String, Object> skuRelevantKnowledge = knowledgeBaseInfoClientRpc.searchSkuRelevantKnowledge(queryParam);
        String evaluateContent = null;
        List<JSONObject> topEvaluateTags = new ArrayList<>();
        if (Objects.isNull(skuRelevantKnowledge) || skuRelevantKnowledge.isEmpty()) {
            logger.info("BuildUserRealFeedbackCardAttachment skuRelevantKnowledge is null");
        }else {
            logger.info("BuildUserRealFeedbackCardAttachment -> run| skuRelevantKnowledge:{}", JsonUtil.toJSONString(skuRelevantKnowledge));
            if (evaluateSource.equals("bigData") && skuRelevantKnowledge.containsKey("evaluateContent")) {
                String content = (String) skuRelevantKnowledge.get("evaluateContent");
                JSONObject evaluateContentJson = JSON.parseObject(content);
                evaluateContent = evaluateContentJson.getString("content");
            }
            if (skuRelevantKnowledge.containsKey("evaluateTagInfo")) {
                String evaluateTagInfo = (String) skuRelevantKnowledge.get("evaluateTagInfo");
                JSONArray evaluateTagInfoJson = JSON.parseArray(evaluateTagInfo);
                topEvaluateTags = IntStream.range(0, Math.min(5, evaluateTagInfoJson.size()))
                        .mapToObj(evaluateTagInfoJson::getJSONObject)
                        .collect(Collectors.toList());
                logger.info("BuildUserRealFeedbackCardAttachment -> run| topEvaluateTags:{}", JSON.toJSONString(topEvaluateTags));
            }
        }

        if(evaluateSource.equals("aiSummary")) {
            String x_request_id = UUID.randomUUID().toString();
            Map<String, Object> modelParameter = new HashMap<>();
            modelParameter.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
            modelParameter.put("method", "jdh.component.summary.comment_summary");
            Map<String, Object> parameter1 = new HashMap<>();
            Map<String, Object> input = new HashMap<>();
            Map<String, Object> message_communicate = new HashMap<>();
            message_communicate.put("app_key", propertyUtil.getJdh_model_gateway_appKey());
            message_communicate.put("x_request_id", x_request_id);
            JSONObject parameter2 = new JSONObject();
            input.put("message_communicate", message_communicate);
            List<JSONObject> sku_info_list = new ArrayList<>();
            JSONObject skuO = new JSONObject();
            skuO.put("sku_id", skuId);
            //skuO.put("sku_id","100000381997");
            sku_info_list.add(skuO);
            parameter2.put("sku_info_list", sku_info_list);
            message_communicate.put("parameter", parameter2);
            parameter1.put("input", input);
            modelParameter.put("parameter", parameter1);
            modelParameter.put("x_request_id", x_request_id);

            List<JSONObject> skuCommentSummary = algorithmicAtomicInterfaceComponent.getSkuCommentSummary(modelParameter, propertyUtil.getJdh_model_gateway_url() + "/biz/router");
            if (CollectionUtil.isNotEmpty(skuCommentSummary)) {
                Optional<JSONObject> skuSummary = skuCommentSummary.stream().filter(s ->Objects.nonNull(s) && !s.isEmpty() && s.containsKey("商品口碑")).findFirst();
                if(skuSummary.isPresent()) {
                    evaluateContent = skuSummary.get().getString("商品口碑");
                }
            }
        }
        if(StringUtil.isEmpty(evaluateContent)){
            return null;
        }
        List<JSONObject> evaContents = new ArrayList<>();
        if(evaluateSource.equals("aiSummary")){
            JSONObject eva1 = new JSONObject();
            eva1.put("text","您咨询的这款商品");
            evaContents.add(eva1);
            JSONObject eva2 = new JSONObject();
            eva2.put("text",evaluateContent);
            eva2.put("highlight", "rgba(241,98,127,0.16)");
            evaContents.add(eva2);
        }else {
            JSONObject eva1 = new JSONObject();
            eva1.put("text",evaluateContent);
            evaContents.add(eva1);
        }
        JSONObject cardObj = new JSONObject();
        JSONObject header = new JSONObject();
        header.put("title","买家真实反馈");
        header.put("leftIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/335027/26/7251/942/68b5386aF17970403/7708a7e49b6cb415.png");
        cardObj.put("header",header);
        JSONObject content = new JSONObject();
        JSONObject jsonObject = buildSkuInfo(skuId, userPin);
        if(CollectionUtil.isNotEmpty(topEvaluateTags)) {
            List<String> collect = topEvaluateTags.stream().map(e -> e.getString("keyword") + " " + e.get("freq")).collect(Collectors.toList());
            jsonObject.put("tags", collect);
        }
        jsonObject.put("contentText", evaContents);
        content.put("skuList",Arrays.asList(jsonObject));
        cardObj.put("content",content);
        //外层依赖此字段判断卡片类型
        cardObj.put("nativeId", "00010292");
        return cardObj;
    }

    private JSONObject buildSkuInfo(String skuId,String userPin){
        // skuId = "100049573188";
        //查询商详信息
        Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoIncludePrice(Collections.singletonList(skuId), userPin);
        if (org.apache.commons.collections.MapUtils.isEmpty(productInfoBySkuIds) || !productInfoBySkuIds.containsKey(skuId)) {
            logger.error("BuildUserRealFeedbackCardAttachment productInfoBySkuIds is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        logger.info("BuildUserRealFeedbackCardAttachment -> run|productInfoBySkuIds:{}", JSON.toJSONString(productInfoBySkuIds));

        //自营标签 返回结果就是识别出的商品类型   10：自营
        int goodsType = goodsTypeDiscerner.discern(Long.parseLong(skuId));
        //调用排行榜信息
        RevertParam revertParam = buildRevertParam(productInfoBySkuIds, skuId);
        RevertRank revertRank = rankInfoGatherServiceRpc.batchGetReverts(revertParam);
        boolean haveRank = false;
        //组装卡片
        JSONObject jsonObject = new JSONObject();
        if (Objects.nonNull(revertRank) && Objects.nonNull(revertRank.getItemMap())) {
            RevertItem minRankItem = revertRank.getItemMap().getOrDefault(skuId, Collections.emptyList()).stream()
                    .min(Comparator.comparingInt(RevertItem::getRankNum))
                    .orElse(null);
            if(Objects.nonNull(minRankItem)) {
                haveRank = true;
                jsonObject.put("rankName", minRankItem.getName());
                jsonObject.put("rankTitle", RANK_INFO_MAP.get(minRankItem.getRankTypeInt()));
                jsonObject.put("rankIcon", RANK_ICON_MAP.get(minRankItem.getRankTypeInt()));
                jsonObject.put("rankH5JumpUrl", minRankItem.getH5JumpUrl());
                jsonObject.put("rankJumpUrl", minRankItem.getJump());
            }
        }
        if(!haveRank) {
            Map<Long, Map> commentSummarys = commentExportRpc.getCommentSummarys(Collections.singletonList(Long.valueOf(skuId)));
            if (MapUtils.isNotEmpty(commentSummarys) && commentSummarys.containsKey(Long.parseLong(skuId))) {
                Map map = commentSummarys.get(Long.parseLong(skuId));
                String skuDesc = null;
                Object commentCountStr = map.get("commentCountStr");
                Object goodRateShow = map.get("goodRateShow");
                if (!"0".equals(commentCountStr) && !(0 == (int) goodRateShow)) {
                    skuDesc = goodRateShow + "%好评率";
                }
                jsonObject.put("skuDesc", skuDesc);
            }
        }
        jsonObject.put("skuImg", productInfoBySkuIds.get(skuId).getImgDfsUrl());
        jsonObject.put("skuName", productInfoBySkuIds.get(skuId).getSkuName());
        jsonObject.put("skuId",skuId);
        jsonObject.put("showPrice", productInfoBySkuIds.get(skuId).getShowPrice());
        jsonObject.put("linePrice", productInfoBySkuIds.get(skuId).getLinePrice());
        jsonObject.put("skuPrice", productInfoBySkuIds.get(skuId).getJdPrice());
        String s = "https://item.jd.com/" + skuId + ".html";
        jsonObject.put("linkUrl", s);
        if (jsonObject.containsKey("linkUrl")) {
            jsonObject.put("clickType", "link");
        }
        jsonObject.put("iconText",  goodsType == 10 ? "自营" : null);
        return jsonObject;
    }
}

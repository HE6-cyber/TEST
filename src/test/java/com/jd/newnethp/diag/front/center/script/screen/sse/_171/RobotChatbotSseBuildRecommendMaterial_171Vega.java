package com.jd.newnethp.diag.front.center.script.screen.sse._171;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.gms.crs.rpc.ProductRpc;
import com.jd.jdbc.common.util.CollectionUtils;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * sse 171物料构建脚本
 */
public class RobotChatbotSseBuildRecommendMaterial_171Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private FassExecuteService fassExecuteService;

    @Resource
    private ProductRpc productRpc;

    @Resource
    private BrowseHistoryApiRpc browseHistoryApiRpc;

    private static String jdSearchUrlTemplate = "http://mproxy-search.jd.local/?charset=utf8&urlencode=no&channel=0&scene=0&client=1661333737202&force_merge_sku_all=yes&wordsearch=no&requery=no";

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        logger.info("RobotChatbotSseBuildRecommendMaterial_171Vega.run binding={}", JsonUtil.toJSONString(binding));
        StreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (StreamEventSourceListener) chatbotSseListener;
        }
        String streamChatId = listener.getStreamChatId();
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        List<BusinessAttachment> cardAttachmentList = new ArrayList<>();
        if (binding.hasVariable("attachmentList")) {
            cardAttachmentList = (List<BusinessAttachment>) binding.getVariable("attachmentList");
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_171Vega.run attachmentList={}", JsonUtil.toJSONString(cardAttachmentList));
        Map<String, Object> chatKeyWords = new HashMap<>();
        if (binding.hasVariable("chatKeyWords")) {
            chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_171Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));

        List<JSONObject> result = new ArrayList<>();

        //将主诉设置到缓存
        final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
        jimRedisService.setEx(redisKey, chatKeyWords.get("chief_complaint").toString(), 30, TimeUnit.DAYS);

        // 开始处理卡片逻辑
        for (BusinessAttachment attachment : cardAttachmentList) {
            try {
                List<JSONObject> jsonObjectList = buildRecommendResultChatList(attachment, screenItemInfo, streamChatId, chatKeyWords, listener);
                if (CollectionUtil.isNotEmpty(jsonObjectList)) {
                    listener.onAttachmentEvent(jsonObjectList);
                    result.addAll(jsonObjectList);
                }
            } catch (Throwable throwable) {
                logger.error("RobotChatbotSseBuildRecommendMaterial_171Vega -> buildRecommendResultChatList |attachment:{}, error:{},", attachment, throwable);
            }
        }

        logger.info("RobotChatbotSseBuildRecommendMaterial_171Vega -> buildRecommendResultChatList | result:{}", JSON.toJSONString(result));
        resultMap.put("recommend", result);
        return resultMap;
    }


    /**
     * 构建物料
     *
     * @param businessAttachment
     * @param screenItemInfo
     * @param streamChatId
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private List<JSONObject> buildRecommendResultChatList(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo,
                                                          String streamChatId, Map<String, Object> chatKeyWords,
                                                          StreamEventSourceListener listener) {
        List<JSONObject> recommendResult = new ArrayList<>();

        if (Objects.isNull(businessAttachment)) {
            logger.info("RobotChatbotSseBuildRecommendMaterial_171Vega -> buildRecommendResultChatList attachment为空");
            return recommendResult;
        }
        String actionCode = businessAttachment.getActionCode();
        logger.info("RobotChatbotSseBuildRecommendMaterial_171Vega.run==>actionCode={}", actionCode);
        if (Objects.equals(actionCode, "biz_mini_program_card")) {
            // 商品卡片
            final JSONArray contents = JSON.parseArray(businessAttachment.getContent());
            final JSONObject content = (JSONObject) contents.get(0);

//            Map<String, Object> faasParam = Maps.newHashMap();
//            JSONObject jsonObject = new JSONObject();
//            jsonObject.put("product_names", Collections.singletonList(productName)); // 单个productName
//            faasParam.put("param", jsonObject);
//            faasParam.put("screenItemInfo", screenItemInfo);
//            faasParam.put("filterHaveShow",false);
//            faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");
//

//            List<String> eqDrugGenericName = content.getJSONArray("eq_drug_generic_name").toJavaList(String.class);
            List<String> eqDrugGenericName = content.getJSONArray("product_names").toJavaList(String.class);
            Boolean sendGoodsCard = true;
            List<String> blackGenericNameList = new ArrayList<>();
            List<String> whiteGenericNameList = new ArrayList<>();
            List<String> whiteSkuIdList = new ArrayList<>();
            Map<String, Object> businessData = listener.getParam().getBusinessData();
            if (MapUtils.isNotEmpty(businessData) && Objects.nonNull(businessData.get("aiConfig"))) {
                JSONObject aiConfig = JSONObject.parseObject(JSON.toJSONString(businessData.get("aiConfig")));
                if (Objects.nonNull(aiConfig)) {
                    if (Objects.nonNull(aiConfig.getBoolean("sendGoodsCard"))){
                        sendGoodsCard =  aiConfig.getBoolean("sendGoodsCard");
                    }
                    blackGenericNameList = Optional.ofNullable(aiConfig.getJSONArray("blackGenericNameList")).orElse(new JSONArray()).toJavaList(String.class);
                    whiteGenericNameList = Optional.ofNullable(aiConfig.getJSONArray("whiteGenericNameList")).orElse(new JSONArray()).toJavaList(String.class);
                    whiteSkuIdList = Optional.ofNullable(aiConfig.getJSONArray("whiteSkuIdList")).orElse(new JSONArray()).toJavaList(String.class);
                }
            }

            if (CollectionUtil.isEmpty(eqDrugGenericName)) {
                logger.info("RobotChatbotSseBuildRecommendMaterial_171Vega.buildRecommendResultChatList, eqDrugGenericName is empty");
                return null;
            }

            if (!Objects.equals(sendGoodsCard, true)) {
                logger.info("RobotChatbotSseBuildRecommendMaterial_171Vega.buildRecommendResultChatList, sendGoodsCard is false");
                return null;
            }
            // 开启推商卡+大模型通用名不为空

            List<String> notInBlackGenericNameList = new ArrayList<>();
            List<String> inWhiteGenericNameList = new ArrayList<>();

            // 黑白名单校验
            if (CollectionUtil.isNotEmpty(blackGenericNameList)) {
                // 不在黑名单的
                List<String> finalBlackGenericNameList = blackGenericNameList;
                notInBlackGenericNameList = eqDrugGenericName.stream().filter(ele -> !finalBlackGenericNameList.contains(ele)).collect(Collectors.toList());
            }else{
                //如果黑名单为空，则所有数据都应该放到不在黑名单里面
                notInBlackGenericNameList.addAll(eqDrugGenericName);
            }
            if (CollectionUtil.isNotEmpty(whiteGenericNameList)) {
                // 在白名单的
                List<String> finalWhiteGenericNameList = whiteGenericNameList;
                inWhiteGenericNameList = eqDrugGenericName.stream().filter(ele -> finalWhiteGenericNameList.contains(ele)).collect(Collectors.toList());
            }

            if (CollectionUtil.isEmpty(notInBlackGenericNameList) && CollectionUtil.isEmpty(inWhiteGenericNameList)) {
                logger.info("RobotChatbotSseBuildRecommendMaterial_171Vega.buildRecommendResultChatList, notInBlackGenericNameList/inWhiteGenericNameList is empty, notInBlackGenericNameList: {}, inWhiteGenericNameList: {}",
                        JSON.toJSONString(notInBlackGenericNameList),  JSON.toJSONString(inWhiteGenericNameList));
                return null;
            }

            if (CollectionUtil.isNotEmpty(inWhiteGenericNameList)) {
                // 白名单存在，查询skuId

                ProductInfo productInfo = null;
                if (CollectionUtil.isNotEmpty(whiteSkuIdList)) {
                    // 白名单SKU ID存在，优先判断skuId
                     productInfo = querySkuBySkuIds(whiteSkuIdList, inWhiteGenericNameList);
                }

                JSONObject jsonObject = new JSONObject();
                jsonObject.put("actionCode", actionCode);
                if (productInfo != null) {
                    // 白名单sku ID命中
                    jsonObject.put("skuId", productInfo.getSkuId());
                    jsonObject.put("skuName", productInfo.getSkuName());
                } else {
                    // 白名单sku ID位命，取搜索结果sku
                    JSONObject skuInfo = querySkuByNames(inWhiteGenericNameList);
                    if (skuInfo != null) {
                        jsonObject.put("skuId", skuInfo.getJSONObject("search_info").getString("skuid"));
                        jsonObject.put("skuName", skuInfo.getJSONObject("Content").getString("warename"));
                    } else {
                        jsonObject.put("productNames", inWhiteGenericNameList);
                        jsonObject.put("genericNames", inWhiteGenericNameList);
                    }
                }
                recommendResult.add(jsonObject);

            }
            if (CollectionUtil.isNotEmpty(notInBlackGenericNameList)) {
                // 白名单不存在，取不在黑名单的数据
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("actionCode", actionCode);
                jsonObject.put("productNames", notInBlackGenericNameList);
                jsonObject.put("genericNames", notInBlackGenericNameList);
                recommendResult.add(jsonObject);
            }

        } else if (Objects.equals(actionCode, "biz_at_pharmacist")) {
            // @药师
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("actionCode", actionCode);
            jsonObject.put("needAt", true);
            recommendResult.add(jsonObject);
        } else if (Objects.equals(actionCode, "biz_at_real_pharmacist")) {
            // @药师
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("actionCode", actionCode);
            jsonObject.put("needAt", true);
            recommendResult.add(jsonObject);
        }
        return recommendResult;
    }

    private ProductInfo querySkuBySkuIds(List<String> whiteSkuIdList, List<String> inWhiteGenericNameList) {
        Map<String, ProductInfo> productInfoMap = browseHistoryApiRpc.getProductInfoBySkuId(whiteSkuIdList);
        if (MapUtils.isEmpty(productInfoMap)) {
            return null;
        }
        for (String skuId : whiteSkuIdList) {
            ProductInfo productInfo = productInfoMap.get(skuId);
            if (productInfo != null
                    && inWhiteGenericNameList.stream().anyMatch(ele -> productInfo.getSkuName().contains(ele))) {
                return productInfo;
            }
        }
        return null;
    }

    private JSONObject querySkuByNames(List<String> inWhiteGenericNameList) {
       for (String genericName : inWhiteGenericNameList) {
            StringBuilder requestUrl = new StringBuilder(jdSearchUrlTemplate);
           requestUrl.append("&key=" + genericName);
           String searchResult = HttpUtil.getForEntity(requestUrl.toString(), null);
           if (StringUtil.isNotEmpty(searchResult)) {
               JSONObject jsonObject = JsonUtil.parseObject(searchResult);
               if (jsonObject.containsKey("Paragraph")) {
                   List<JSONObject> paragraphs = jsonObject.getJSONArray("Paragraph").toJavaList(JSONObject.class);
                   if (CollectionUtil.isNotEmpty(paragraphs)) {
                       return paragraphs.get(0);
                   }
               }
           }
       }
       return null;
    }

}

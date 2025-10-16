package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.product.export.dto.DpgInfoDetailDTO;
import com.jd.newnethp.diag.front.center.common.constants.ChatbotCacheKeyConstants;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotUrlBizEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.msgcenter.MessageCenterService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.dto.UserTagNewsDTO;
import com.jd.newnethp.diag.message.center.export.dto.msgchannel.DongDongMsgChannelDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author lijinzhao6
 * @description: 发送消息到IM
 * @date 2024/9/13 14:58
 */
public class RobotSendKBMYMessageToIMVega extends SingletonScript {

    @Autowired
    private MessageCenterService messageCenterService;
    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private JimRedisService jimRedisService;

    private static final List<String> CONFIG_QUESTION_TEMPLATES = Arrays.asList("购买%s需要关注哪些点？", "帮我推荐一款%s", "不同品牌的%s有什么区别？");

    @Override
    public Object run(Binding binding) {
        logger.info("RobotSendKBMYMessageToIMVega -> run | enter， binding={}", JsonUtil.toJSONString(binding));

        if (!binding.hasVariable("screenItemInfo")) {
            logger.error("RobotSendKBMYMessageToIMVega screenItemInfo is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        if (!binding.hasVariable("mid")) {
            logger.error("RobotSendKBMYMessageToIMVega mid is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        if (!binding.hasVariable("bizCode")) {
            logger.error("RobotSendKBMYMessageToIMVega bizCode is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }

        try {

            String bizCode = (String) binding.getVariable("bizCode");

            if (!Objects.equals(bizCode, ChatbotUrlBizEnum.KBMY_SEND_CONTENT.getCode())) {
                return null;
            }

            Long mid = (Long) binding.getVariable("mid");
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            String contentId = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_CONTENT_ID);
            logger.info("RobotSendKBMYMessageToIMVega -> run | contentId:{}", contentId);
            String popupKey = String.format(ChatbotCacheKeyConstants.CHATBOT_JDHAPP_POPUP_OBJ_KEY, screenItemInfo.getPin(), screenItemInfo.getScreenItemId(), contentId);
            final String string = jimRedisService.get(popupKey);
            logger.info("RobotSendKBMYMessageToIMVega -> run | popupKey:{},cacheString:{}", popupKey, string);
            if (StringUtil.isBlank(string)) {
                return null;
            }
            final JSONObject jsonObject = JSON.parseObject(string);
            if (!jsonObject.containsKey("contentType")) {
                return null;
            }
            //弹窗类型
            final String contentType = jsonObject.getString("contentType");
            //IM需要的卡片内容
            final JSONObject cardInfo = JSON.parseObject(jsonObject.getString("cardInfo"));
            //发送搭配购内容
            if (Objects.equals("dpg", contentType)) {
                sendDPGMessage(cardInfo, screenItemInfo, mid);
            }
            //发送sku券内容
            if (Objects.equals("skuBestCoupon", contentType)) {
                //推送欢迎语
                //推送优惠券内容
                sendSkuCouponMessage(cardInfo, screenItemInfo, mid);
            }
            //发送类目券内容
            if (Objects.equals("bestCoupon", contentType)) {
                sendCouponMessage(cardInfo, screenItemInfo, mid);
            }

        } catch (Throwable throwable) {
            logger.error("RobotSendKBMYMessageToIMVega -> run | throwable", throwable);
        }

        return null;
    }

    private void sendSkuCouponMessage(JSONObject cardInfo, ScreenItemInfo screenItemInfo, Long mid) {
        String skuId = cardInfo.getString("skuId");
        String skuName = cardInfo.getString("skuName");
        final JSONObject couponInfo = cardInfo.getJSONObject("couponInfo");

        final Map skuMap = getSkuDetailListMap(screenItemInfo, Collections.singletonList(skuId));
        if (MapUtils.isEmpty(skuMap)) {
            return;
        }

        //发送文本消息
        String text = "您关注的" + skuName + "有限时优惠啦 ，点击下方卡片立即使用吧~";
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", text);
        jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("textMarkdown", true);
        jsonObject.put("mid", mid);

        final DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);


        //发送卡片消息
        JSONObject card = new JSONObject();
        card.put("msgType", "template2");
        card.put("nativeId", "00010251");
        card.put("templateData", buildSkuCouponTemplate(skuName, couponInfo, skuMap, skuId));
        card.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        card.put("guessTraceAsk", getCouponTraceAsk(skuName));

        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(card);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }

    @Nullable
    private Map getSkuDetailListMap(ScreenItemInfo screenItemInfo, List<String> skuIds) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("skuList", skuIds);
        checkParam.put("pin", screenItemInfo.getPin());
        final Map skuMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildSkuListVega"));
        logger.info("RobotSendKBMYMessageToIMVega -> getSkuDetailListMap | skuMap:{}", JSON.toJSONString(skuMap));
        if (MapUtils.isEmpty(skuMap)) {
            logger.info("RobotSendKBMYMessageToIMVega -> getSkuDetailListMap | 未查询到有效商品");
            return null;
        }
        return skuMap;
    }

    private void sendCouponMessage(JSONObject cardInfo, ScreenItemInfo screenItemInfo, Long mid) {

        final JSONObject userTagObj = cardInfo.getJSONObject("userTag");
        final UserTagNewsDTO userTagNewsDTO = userTagObj.toJavaObject(UserTagNewsDTO.class);
        final JSONObject couponInfo = cardInfo.getJSONObject("couponInfo");

        //发送文本消息
        String text = "## " + userTagNewsDTO.getQuery() + "\n\n" + userTagNewsDTO.getQueryResponse();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", text);
        jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("textMarkdown", true);
        jsonObject.put("mid", mid);

        final DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);

        JSONObject skuParam = new JSONObject();
        skuParam.put("thirdCategory", Arrays.asList(userTagNewsDTO.getThirdCategoryIds().split(",")));
        skuParam.put("pageSize", "3");
        skuParam.put("couponBatchId", couponInfo.getString("batchId"));
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("itemId", screenItemInfo.getScreenItemId());
        checkParam.put("pin", screenItemInfo.getPin());
        checkParam.put("jsonObject", skuParam);
        final Map skuMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotJDCouponSearchSkuVega"));

        if (MapUtils.isEmpty(skuMap)) {
            logger.info("RobotSendKBMYMessageToIMVega -> sendCouponMessage | 未查询到有效商品");
            return;
        }

        List<String> skuIdList = new ArrayList<>();
        List<JSONObject> mapList = (List<JSONObject>) skuMap.get("data");
        for (JSONObject map : mapList) {
            skuIdList.add(map.getString("skuId"));
        }
        final Map skuDetailListMap = getSkuDetailListMap(screenItemInfo, skuIdList);
        if (MapUtils.isEmpty(skuDetailListMap)) {
            return;
        }

        //发送卡片消息
        JSONObject card = new JSONObject();
        card.put("msgType", "template2");
        card.put("nativeId", "00010251");
        card.put("templateData", buildCouponTemplate(userTagNewsDTO, couponInfo, skuDetailListMap));
        card.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));

        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(card);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }


    private JSONObject buildCouponTemplate(UserTagNewsDTO userTagNewsDTO, JSONObject couponInfo, Map skuMap) {
        JSONObject jsonObject = new JSONObject();

        String textTemplate = "[{\"icon\":\"https://img10.360buyimg.com/imagetools/jfs/t1/260912/2/2643/2864/676aaaf4F18ea767b/280f4e60b669ecb7.png\"},{\"light\":\"#FA341E\",\"text\":\"惊喜\",\"fontWeight\":500},{\"light\":\"#FA341E\",\"text\":\"福利：\",\"fontWeight\":500},{\"light\":\"#0C0D0D\",\"text\":\"限时优惠来啦！快来挑选心仪的\"},{\"light\":\"#FA341E\",\"text\":\"「%s」\"},{\"light\":\"#0C0D0D\",\"text\":\"健康好物！\"}]";
        final String format = String.format(textTemplate, userTagNewsDTO.getTagName());
        JSONObject title = new JSONObject();
        title.put("text", format);

        final JSONObject coupon = getCouponTemplate(couponInfo, null);

        jsonObject.put("title", title);
        jsonObject.put("coupon", coupon);
        jsonObject.put("skuList", skuMap.get("skuList"));

        return jsonObject;
    }

    @NotNull
    private JSONObject getCouponTemplate(JSONObject couponInfo, String skuId) {
        JSONObject coupon = new JSONObject();

        Instant instant = Instant.ofEpochSecond(couponInfo.getLongValue("activityEndDate"));
        LocalDate date = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String endDate = date.format(formatter);
        final Integer couponStyle = couponInfo.getInteger("couponStyle");


        //折扣券
        if (Objects.equals(couponStyle, 3)) {

            final JSONObject discountDesc = couponInfo.getJSONObject("discountDesc");
            final JSONArray info = discountDesc.getJSONArray("info");
            final JSONObject desc = (JSONObject) info.get(0);
            BigDecimal z = new BigDecimal(desc.getString("discount")).multiply(BigDecimal.valueOf(10)).stripTrailingZeros();

            coupon.put("discount", z);
            coupon.put("discountStr", z + "折");
            coupon.put("couponType", couponStyle);
            coupon.put("couponTypeStr", "折扣券");
            coupon.put("couponDesc", "满" + desc.get("quota") + "元可用");
            coupon.put("expireTime", "有效期至" + endDate);
            coupon.put("buttonName", "立即使用");
            coupon.put("buttonUrl", getNativeJumpUrl(couponInfo));
            coupon.put("couponId", couponInfo.getString("couponId"));
            if (StringUtil.isNotBlank(skuId)) {
                coupon.put("buttonUrl", "https://item.jd.com/" + skuId + ".html");
            }
            coupon.put("batchId", couponInfo.getString("batchId"));
        }
        //东券-满减券
        if (Objects.equals(couponStyle, 0)) {
            coupon.put("discount", couponInfo.get("discount"));
            coupon.put("discountStr", couponInfo.get("discount"));
            coupon.put("couponType", couponStyle);
            coupon.put("couponTypeStr", "满减券");
            coupon.put("couponDesc", "满" + couponInfo.getInteger("quota") + "元可用");
            coupon.put("expireTime", "有效期至" + endDate);
            coupon.put("buttonName", "立即使用");
            coupon.put("buttonUrl", getNativeJumpUrl(couponInfo));
            if (StringUtil.isNotBlank(skuId)) {
                coupon.put("buttonUrl", "https://item.jd.com/" + skuId + ".html");
            }
            coupon.put("couponId", couponInfo.getString("couponId"));
            coupon.put("batchId", couponInfo.getString("batchId"));
        }
        return coupon;
    }

    private JSONObject buildSkuCouponTemplate(String skuName, JSONObject couponInfo, Map skuMap, String skuId) {
        JSONObject jsonObject = new JSONObject();

        String textTemplate = "[{\"icon\":\"https://img10.360buyimg.com/imagetools/jfs/t1/260912/2/2643/2864/676aaaf4F18ea767b/280f4e60b669ecb7.png\"},{\"light\":\"#FA341E\",\"text\":\"惊喜\",\"fontWeight\":500},{\"light\":\"#FA341E\",\"text\":\"福利：\",\"fontWeight\":500},{\"light\":\"#0C0D0D\",\"text\":\"为您提供一张\"},{\"light\":\"#FA341E\",\"text\":\"「%s」\"},{\"light\":\"#0C0D0D\",\"text\":\"限时优惠券！\"}]";

        final String format = String.format(textTemplate, skuName);
        JSONObject title = new JSONObject();
        title.put("text", format);

        final JSONObject coupon = getCouponTemplate(couponInfo, skuId);

        jsonObject.put("title", title);
        jsonObject.put("coupon", coupon);
        jsonObject.put("skuList", skuMap.get("skuList"));

        return jsonObject;
    }

    /**
     * 原生跳转url
     */
    public String getNativeJumpUrl(JSONObject couponInfo) {
        try {
            String nativeUrl = "openApp.jdMobile://virtual?params=";
            //naive跳转链接
            StringBuilder jdhNativeWatchUrl = new StringBuilder(nativeUrl);
            Map<String, String> map = new HashMap<>();
            map.put("category", "jump");
            map.put("des", "productList");
            map.put("inlet", "234");
            map.put("from", "couponBatch");
            map.put("couponId", couponInfo.getString("batchId"));
            String maps = JsonUtil.toJSONString(map);
            return jdhNativeWatchUrl.append(maps).toString();
        } catch (Throwable t) {
            return null;
        }
    }


    private void sendDPGMessage(JSONObject cardMsg, ScreenItemInfo screenItemInfo, Long mid) {

        final DpgInfoDetailDTO dpgInfoDetailDTO = JSON.parseObject(cardMsg.getString("dpgInfoDetail"), DpgInfoDetailDTO.class);
        final Map skuInfo = (Map) cardMsg.get("skuInfo");

        //发送文本消息
        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder
                .append("## ")
                .append(dpgInfoDetailDTO.getMatchGenericName())
                .append("搭配什么药？使用效果更好！")
                .append("\n\n")
                .append("金牌药师推荐：")
                .append(dpgInfoDetailDTO.getMatchGenericName())
                .append("+")
                .append(dpgInfoDetailDTO.getMainGenericName())
                .append("用药组合，")
                .append(dpgInfoDetailDTO.getPharmacistReview());

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "text");
        jsonObject.put("text", stringBuilder.toString());
        jsonObject.put("screenRecordId", screenItemInfo.getScreenRecordId());
        jsonObject.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        jsonObject.put("isfinish", true);
        jsonObject.put("textMarkdown", true);
        jsonObject.put("mid", mid);

        final DongDongMsgChannelDTO dongDongMsgChannelDTO = screenItemInfo.buildTextMessage(jsonObject);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO);

        List<String> skuIdList = new ArrayList<>();
        List<Map> mapList = (List<Map>) skuInfo.get("data");
        for (Map map : mapList) {
            skuIdList.add((String) map.get("skuId"));
        }
        final Map skuDetailListMap = getSkuDetailListMap(screenItemInfo, skuIdList);
        if (MapUtils.isEmpty(skuDetailListMap)) {
            return;
        }

        //发送卡片消息
        JSONObject card = new JSONObject();
        card.put("msgType", "template2");
        card.put("nativeId", "00010201");
        card.put("templateData", buildSkuListData(skuDetailListMap, dpgInfoDetailDTO.getMatchGenericName(), screenItemInfo));
        card.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        card.put("guessTraceAsk", getTraceAsk(dpgInfoDetailDTO));

        final DongDongMsgChannelDTO dongDongMsgChannelDTO1 = screenItemInfo.buildTextMessage(card);
        messageCenterService.sendDongDongMsg(dongDongMsgChannelDTO1);
    }


    private List<String> getCouponTraceAsk(String skuName) {
        List<String> questions = new ArrayList<>();

        for (String string : CONFIG_QUESTION_TEMPLATES) {
            questions.add(String.format(string, skuName));
        }

        return questions;
    }

    private List<String> getTraceAsk(DpgInfoDetailDTO dpgInfoDetailDTO) {

        if (StringUtil.isAnyBlank(dpgInfoDetailDTO.getMainGenericName(), dpgInfoDetailDTO.getMatchGenericName(), dpgInfoDetailDTO.getDiseaseName())) {
            return null;
        }

        List<String> questions = new ArrayList<>();

        String q1 = dpgInfoDetailDTO.getMatchGenericName() + "和" + dpgInfoDetailDTO.getMainGenericName() + "搭配有哪些好处？";

        String diseaseName = dpgInfoDetailDTO.getDiseaseName();
        if (StringUtil.isNotBlank(diseaseName) && diseaseName.contains(";")) {
            diseaseName = diseaseName.split(";")[0];
        }

        String q2 = diseaseName + "，" + dpgInfoDetailDTO.getMatchGenericName() + "还可以搭配哪些药使用？";
        String q3 = diseaseName + "，平时需要注意什么？";

        questions.add(q1);
        questions.add(q2);
        questions.add(q3);

        return questions;
    }


    private Object buildSkuListData(Map skuInfo, String searchInput, ScreenItemInfo screenItemInfo) {

        final List<Map> skuList = (List<Map>) skuInfo.get("skuList");

        Map templateData = new HashMap();
        List skuBtnList = new ArrayList();
        Map btn = new HashMap();
        if (StringUtil.isNotBlank(searchInput)) {
            btn.put("key", searchInput);
            btn.put("text", "查看更多商品");
            btn.put("clickType", "popUpEvent");
            btn.put("eventAction", "searchSku");
        }
        if (MapUtils.isNotEmpty(btn)) {
            skuBtnList.add(btn);
        }

        Map content = new HashMap();
        content.put("skuList", skuList);
        content.put("skuBtnList", skuBtnList);
        Map header = new HashMap();
        header.put("title", "优选健康好物");//可能适合您的商品
        String leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        header.put("leftIcon", leftIcon);

        templateData.put("header", header);
        templateData.put("content", content);
        String bgImg = "https://img10.360buyimg.com/imagetools/jfs/t1/223469/40/25224/145935/657fbad7F64cc02ba/5463cd6be2f178b5.png";
        templateData.put("bgImg", bgImg);
        templateData.put("theme", "green");
        return templateData;
    }
}

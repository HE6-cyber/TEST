package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotRoleEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.RobotOrderStatusService;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

public class RobotBuildCardUtilVega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private RobotOrderStatusService robotOrderStatusService;

    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildCardUtilVega binding:{}", JsonUtil.toJSONString(binding));
        if (!binding.hasVariable("screenItemInfo") || !binding.hasVariable("cardParams")) {
            logger.error("RobotBuildCardUtilVega params is null");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        Map result = new HashMap();
        String cardType = "1";
        if (binding.hasVariable("cardType")) {
            cardType = binding.getVariable("cardType").toString();
        }
        //营养师卡片
        if (cardType.equals("1")) {
            result = buildNutritionCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        //营养师卡片
        if (cardType.equals("172")) {
            result = buildNutritionCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        //医生卡片
        if (cardType.equals("2")) {
            result = buildDoctorServiceCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        //165-药师卡片
        if (cardType.equals("3")) {
            result = buildPharmacistCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        //165-营养师卡片
        if (cardType.equals("4")) {
            result = build165NutritionCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        //165-医生卡片
        if (cardType.equals("5")) {
            result = build165DoctorCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        //167-中医卡片
        if (cardType.equals("6")) {
            result = build167DoctorCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        //168-医生卡片带主诉
        if (cardType.equals("7")) {
            result = build168DoctorCardWithChief((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        //170-药师卡片带skuid
        if (cardType.equals("8")) {
            result = build170PharmacistCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        if (cardType.equals("9")) {
            result = build168QueryDoctorCardWithChief((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }


        //177-营养师卡片
        if (cardType.equals("1771")) {
            result = build165NutritionCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        //177-医生卡片
        if (cardType.equals("1772")) {
            result = build165DoctorCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }
        //165-药师卡片
        if (cardType.equals("1773")) {
            result = buildPharmacistCard((Map<String, Object>) binding.getVariable("cardParams"), screenItemInfo);
        }

        logger.info("RobotBuildCardUtilVega result:{}", JsonUtil.toJSONString(result));
        return result;
    }

    private Map build170PharmacistCard(Map<String, Object> cardParams, ScreenItemInfo screenItemInfo) {
        logger.info("RobotBuildCardUtilVega-->build170PharmacistCard start, cardParams={}, screenItemInfo={}", JsonUtil.toJSONString(cardParams), JsonUtil.toJSONString(screenItemInfo));
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        String streamChatId = (String) cardParams.get("streamChatId");
        String chiefComplaint = (String) cardParams.get("chief_complaint");
        String text = (String) cardParams.get("text");
        String linkText = (String) cardParams.get("linkText");
        String jumpUrl = (String) cardParams.get("jumpUrl");
        String backUrl = (String) cardParams.get("backUrl");
        final String skuRedisKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        final String lastSkuId = jimRedisService.get(skuRedisKey);
        Map map = new HashMap();
        map.put("clickType", "link");
        map.put("height", 186);
        String jump_url = null;
        //真人药师卡片
        if (StringUtil.isEmpty(backUrl)){
            backUrl = "https://img10.360buyimg.com/imagetools/jfs/t1/287589/32/18619/61569/687de037Fac7f1ae0/6ad246be9c5b5c9d.png";
        }
        map.put("backUrl", backUrl);
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        Integer channel = null;
        if (bizCode.equals("orderdetail")) {
            channel = 17;
        }
        if (bizCode.equals("drugdetail")) {
            channel = 1;
        }
        if (Objects.nonNull(channel)) {
            if (StringUtil.isNotEmpty(lastSkuId)) {
                jump_url = robotOrderStatusService.getDrugPreInquiryUrl(lastSkuId, channel, true);
            }
        }
        if (StringUtil.isEmpty(jump_url)) {
            jump_url = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1496807124567557&material=1496807124567557&configType=5&hy_entry=ChatBot_Nutritionist";
            if (StringUtil.isNotBlank(lastSkuId)) {
                jump_url = jump_url + "&drugskuId=" + lastSkuId;
            }
        }

        if (StringUtil.isNotBlank(chiefComplaint)) {
            jump_url = jump_url + "&robotUuid=" + streamChatId;
            final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
            jimRedisService.setEx(redisKey, chiefComplaint, 30, TimeUnit.DAYS);
        }
        if (StringUtil.isNotBlank(jumpUrl)) {
            jump_url = jumpUrl;
        }
        String title = "为您推荐以下咨询服务";
        logger.info("RobotBuildCardUtilVega 后jump_url:{}", jump_url);
        map.put("linkUrl", jump_url);
        healthList.add(map);
        Map<String,Object> content = new HashMap<>();
        content.put("imageList", healthList);

        if(cardParams.containsKey("showInfo")){
            content.put("showInfo",cardParams.get("showInfo"));
        }else{
            String contenStr = "{\n" +
                    "            \"avatar\":\n" +
                    "        \"https://img13.360buyimg.com/imagetools/jfs/t1/329912/22/9060/19385/68b9687eF15d0acee/457cd7f48ee7317f.png\",\n" +
                    "                    \"title\":\"人工药师服务\",\n" +
                    "\"titleTagList\":[\n" +
                    "{\"text\":\"免费咨询\"}\n" +
                    "],"+
                    "            \"description\":\"对症指导，专业用药咨询\",\n" +
                    "                \"serviceInfo\":\"执业药师，7X24小时在线\",\n" +
                    "                \"buttonText\":\"去咨询\",\n" +
                    "                \"jumpUrl\":\"\",\n" +
                    "                \"interfaceFlag\":\"\"\n" +
                    "        }";
            JSONObject showInfo = JsonUtil.parseObject(contenStr);
            showInfo.put("linkUrl", jump_url);
            content.put("showInfo",showInfo);
        }
        Map header = new HashMap();
        header.put("title", title);
        String leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        header.put("leftIcon", leftIcon);
        templateData.put("header", header);
        templateData.put("content", content);
        if (StringUtil.isNotBlank(text)) {
            templateData.put("title", text);
        }
        templateData.put("theme", "green");
        logger.info("RobotBuildCardUtilVega-->build170PharmacistCard end, result={}", JsonUtil.toJSONString(templateData));
        return templateData;
    }


    private Map build168DoctorCardWithChief(Map<String, Object> cardParams, ScreenItemInfo screenItemInfo) {

        String streamChatId = (String) cardParams.get("streamChatId");
        String chiefComplaint = (String) cardParams.get("chief_complaint");


        Map templateData = new HashMap();
        List healthList = new ArrayList();

        Map map = new HashMap();
        map.put("clickType", "link");
        map.put("height", 186);
        map.put("backUrl", "https://img10.360buyimg.com/imagetools/jfs/t1/312343/8/18718/51217/687de037Ff1730ae2/64f7df921c32b2ba.png");
        String jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=QXSXY_AskDoc&pageFrom=AiInstrument";
        if (StringUtil.isNotBlank(chiefComplaint)) {
            jump_url = jump_url + "&robotUuid=" + streamChatId;
        }
        final String recordLastSkuIdKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        String skuId = jimRedisService.get(recordLastSkuIdKey);
        if (StringUtil.isNotEmpty(skuId)) {
            jump_url = jump_url + "&drugskuId=" + skuId;
        }

        map.put("linkUrl", jump_url);

        healthList.add(map);
        Map content = new HashMap();
        content.put("imageList", healthList);

        String contenStr = "{\n" +
                "            \"avatar\":\n" +
                "        \"https://img11.360buyimg.com/imagetools/jfs/t1/330259/14/9399/19575/68b99de6F4109138a/3098e6c95cdcf730.png\",\n" +
                "                    \"title\":\"优选医生\",\n" +
                "            \"description\":\"解答专业健康问题\",\n" +
                "                \"serviceInfo\":\"30分钟1V1在线问答\",\n" +
                "\"titleTagList\":[{\"text\":\"可开处方\"}],"+
                "                \"buttonText\":\"去咨询\",\n" +
                "                \"jumpUrl\":\"\",\n" +
                "                \"interfaceFlag\":\"\"\n" +
                "        }";
        JSONObject showInfo = JsonUtil.parseObject(contenStr);
        showInfo.put("linkUrl", "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=QXSXY_AskDoc&pageFrom=AiInstrument");
        content.put("showInfo",showInfo);
        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        header.put("leftIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");

        templateData.put("header", header);
        templateData.put("content", content);
        return templateData;
    }


    private Map build168QueryDoctorCardWithChief(Map<String, Object> cardParams, ScreenItemInfo screenItemInfo) {

        String streamChatId = (String) cardParams.get("streamChatId");
        String chiefComplaint = (String) cardParams.get("chief_complaint");


        Map templateData = new HashMap();
        List healthList = new ArrayList();

        Map map = new HashMap();
        map.put("clickType", "link");
        map.put("height", 186);
        map.put("backUrl", "https://img10.360buyimg.com/imagetools/jfs/t1/312343/8/18718/51217/687de037Ff1730ae2/64f7df921c32b2ba.png");
        String jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=QX_AskDoc&pageFrom=AiInstrument";
        if (StringUtil.isNotBlank(chiefComplaint)) {
            jump_url = jump_url + "&robotUuid=" + streamChatId;
        }

        map.put("linkUrl", jump_url);

        healthList.add(map);
        Map content = new HashMap();
        content.put("imageList", healthList);
        String contenStr = "{\n" +
                "            \"avatar\":\n" +
                "        \"https://img11.360buyimg.com/imagetools/jfs/t1/330259/14/9399/19575/68b99de6F4109138a/3098e6c95cdcf730.png\",\n" +
                "                    \"title\":\"优选医生\",\n" +
                "            \"description\":\"解答专业健康问题\",\n" +
                "                \"serviceInfo\":\"30分钟1V1在线问答\",\n" +
                "\"titleTagList\":[{\"text\":\"可开处方\"}],"+
                "                \"buttonText\":\"去咨询\",\n" +
                "                \"jumpUrl\":\"\",\n" +
                "                \"interfaceFlag\":\"\"\n" +
                "        }";
        JSONObject showInfo = JsonUtil.parseObject(contenStr);
        showInfo.put("linkUrl", jump_url);
        content.put("showInfo",showInfo);
        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        header.put("leftIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");

        templateData.put("header", header);
        templateData.put("content", content);
        return templateData;
    }

    /**
     * 当前仅支持营养师服务卡片构造
     *
     * @param cardParams
     * @param screenItemInfo
     * @return
     */
    private Map buildNutritionCard(Map<String, Object> cardParams, ScreenItemInfo screenItemInfo) {
        if (!cardParams.containsKey("streamChatId")) {
            return null;
        }
        ChatbotRoleEnum chatbotRoleEnum = ChatbotRoleEnum.getByChatbotPin(screenItemInfo.getChatBotPin());
        if (chatbotRoleEnum != ChatbotRoleEnum.NUTRITIONIST_ROBOT) {
            return null;
        }
        String streamChatId = (String) cardParams.get("streamChatId");
        String chiefComplaint = (String) cardParams.get("chief_complaint");
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        Map map = new HashMap();
        map.put("clickType", "link");
        map.put("height", 186);
        map.put("backUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/287741/14/24200/55810/687de037F2ff73b02/4efd8b15b5540f6b.png");
        String jump_url = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1321319996967812&material=1321319996967812&configType=5&hy_entry=JD_Bjrobotlead";
        //商详进入，新链接，带主诉，带sku
        if (screenItemInfo.getUrl().contains("skuDetail")) {
            jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&sourceId=1&needRx=1&hy_entry=SXY_AItoManual";
        }
        if (StringUtil.isNotBlank(chiefComplaint)) {
            jump_url = jump_url + "&robotUuid=" + streamChatId;
            final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
            jimRedisService.setEx(redisKey, chiefComplaint, 30, TimeUnit.DAYS);
        }
        final String recordLastSkuIdKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        String skuId = jimRedisService.get(recordLastSkuIdKey);
        if (StringUtil.isNotEmpty(skuId)) {
            jump_url = jump_url + "&drugskuId=" + skuId;
        }
        map.put("linkUrl", jump_url);
        healthList.add(map);

        Map content = new HashMap();
        content.put("imageList", healthList);

        String contenStr = "{\n" +
                "            \"avatar\":\n" +
                "        \"https://img13.360buyimg.com/imagetools/jfs/t1/336705/20/6703/21322/68b9687eF5e4a762c/a94fdf7be3d5f3ca.png\",\n" +
                "                    \"title\":\"人工营养师服务\",\n" +
                "            \"description\":\"个性化营养指导\",\n" +
                "                \"serviceInfo\":\"免费，99%用户好评\",\n" +
                "                \"buttonText\":\"去咨询\",\n" +
                "                \"jumpUrl\":\"\",\n" +
                "                \"interfaceFlag\":\"\"\n" +
                "        }";
        JSONObject showInfo = JsonUtil.parseObject(contenStr);
        showInfo.put("linkUrl", jump_url);
        content.put("showInfo",showInfo);

        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        String leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        header.put("leftIcon", leftIcon);
        templateData.put("header", header);
        templateData.put("content", content);
        templateData.put("theme", "green");

        if (screenItemInfo.getScreenItemId().equals(148L)) {
            JSONObject cardJson = new JSONObject();
            cardJson.put("msgType", "template2");
            cardJson.put("nativeId", "00010169");
            cardJson.put("templateData", templateData);
            cardJson.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
            return cardJson;
        } else {
            return templateData;
        }
    }

    /**
     * 构建医生服务卡片
     */
    private Map buildDoctorServiceCard(Map<String, Object> cardParams, ScreenItemInfo screenItemInfo) {
        logger.info("RobotBuildCardUtilVega buildDoctorServiceCard, cardParams:{}", JsonUtil.toJSONString(cardParams));
        Map map = new HashMap();
        map.put("clickType", "link");
        map.put("backUrl", "https://img11.360buyimg.com/imagetools/jfs/t1/232645/34/30285/174155/675ab88fFe44862dc/7bdb798dbd7c7868.png");
        String jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=QXSXY_AskDoc&pageFrom=AiInstrument";

        String streamChatId = (String) cardParams.get("streamChatId");
        String chiefComplaint = (String) cardParams.get("chief_complaint");
        if (StringUtil.isNotEmpty(chiefComplaint)) {
            jump_url = jump_url + "&robotUuid=" + streamChatId;
            final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
            jimRedisService.setEx(redisKey, chiefComplaint, 30, TimeUnit.DAYS);
        }
        final String recordLastSkuIdKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        String skuId = jimRedisService.get(recordLastSkuIdKey);
        if (StringUtil.isNotEmpty(skuId)) {
            jump_url = jump_url + "&drugskuId=" + skuId;
        }
        map.put("linkUrl", jump_url);

        List healthList = new ArrayList();
        healthList.add(map);
        Map content = new HashMap();
        content.put("imageList", healthList);
        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        String leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        header.put("leftIcon", leftIcon);
        Map templateData = new HashMap();
        templateData.put("header", header);
        templateData.put("content", content);
        templateData.put("theme", "green");

        Map result = new HashMap();
        result.put("msgType", "template2");
        result.put("nativeId", "00010169");
        result.put("templateData", templateData);
        result.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        return result;
    }

    /**
     * 构建药师卡片
     *
     * @param screenItemInfo
     * @return
     */
    private Map buildPharmacistCard(Map<String, Object> cardParams, ScreenItemInfo screenItemInfo) {
        String streamChatId = (String) cardParams.get("streamChatId");
        String chiefComplaint = (String) cardParams.get("chief_complaint");

        Map templateData = new HashMap();
        List healthList = new ArrayList();
        Map map = new HashMap();
        map.put("backUrl", "https://img10.360buyimg.com/imagetools/jfs/t1/287589/32/18619/61569/687de037Fac7f1ae0/6ad246be9c5b5c9d.png");
        String jumpUrl = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1496807124567557&material=1496807124567557&configType=5";

        if (StringUtil.isNotBlank(chiefComplaint)) {
            jumpUrl = jumpUrl + "&robotUuid=" + streamChatId;
        }
        map.put("linkUrl", jumpUrl);

        map.put("clickType", "link");
        map.put("height", 186);
        healthList.add(map);

        Map content = new HashMap();
        content.put("imageList", healthList);
        String contenStr = "{\n" +
                "            \"avatar\":\n" +
                "        \"https://img13.360buyimg.com/imagetools/jfs/t1/329912/22/9060/19385/68b9687eF15d0acee/457cd7f48ee7317f.png\",\n" +
                "                    \"title\":\"人工药师服务\",\n" +

                "\"titleTagList\":[\n" +
                "{\"text\":\"免费咨询\"}\n" +
                "],"+
                "            \"description\":\"对症指导，专业用药咨询\",\n" +
                "                \"serviceInfo\":\"执业药师，7X24小时在线\",\n" +
                "                \"buttonText\":\"去咨询\",\n" +
                "                \"jumpUrl\":\"\",\n" +
                "                \"interfaceFlag\":\"\"\n" +
                "        }";
        JSONObject showInfo = JsonUtil.parseObject(contenStr);
        showInfo.put("linkUrl", jumpUrl);
        content.put("showInfo",showInfo);
        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        header.put("leftIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
        templateData.put("header", header);
        templateData.put("content", content);

        JSONObject cardJson = new JSONObject();
        cardJson.put("msgType", "template2");
        cardJson.put("nativeId", "00010169");
        cardJson.put("templateData", templateData);

        return templateData;
    }

    private Map build165NutritionCard(Map<String, Object> cardParams, ScreenItemInfo screenItemInfo) {

        String streamChatId = (String) cardParams.get("streamChatId");
        String chiefComplaint = (String) cardParams.get("chief_complaint");

        Map templateData = new HashMap();
        List healthList = new ArrayList();
        Map map = new HashMap();
        map.put("backUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/287741/14/24200/55810/687de037F2ff73b02/4efd8b15b5540f6b.png");

        String jumpUrl = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1321319996967812&material=1321319996967812&configType=5";
        if (StringUtil.isNotBlank(chiefComplaint)) {
            jumpUrl = jumpUrl + "&robotUuid=" + streamChatId;
        }
        map.put("linkUrl", jumpUrl);
        map.put("clickType", "link");
        map.put("height", 186);
        healthList.add(map);

        Map content = new HashMap();
        content.put("imageList", healthList);

        String contenStr = "{\n" +
                "            \"avatar\":\n" +
                "        \"https://img13.360buyimg.com/imagetools/jfs/t1/336705/20/6703/21322/68b9687eF5e4a762c/a94fdf7be3d5f3ca.png\",\n" +
                "                    \"title\":\"人工营养师服务\",\n" +
                "            \"description\":\"个性化营养指导\",\n" +
                "                \"serviceInfo\":\"免费，99%用户好评\",\n" +
                "                \"buttonText\":\"去咨询\",\n" +
                "                \"jumpUrl\":\"\",\n" +
                "                \"interfaceFlag\":\"\"\n" +
                "        }";
        JSONObject showInfo = JsonUtil.parseObject(contenStr);
        showInfo.put("linkUrl", jumpUrl);
        content.put("showInfo",showInfo);
        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        header.put("leftIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
        templateData.put("header", header);
        templateData.put("content", content);

        JSONObject cardJson = new JSONObject();
        cardJson.put("msgType", "template2");
        cardJson.put("nativeId", "00010169");
        cardJson.put("templateData", templateData);

        return templateData;
    }


    private Map build165DoctorCard(Map<String, Object> cardParams, ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        Map map = new HashMap();
        map.put("backUrl", "https://img10.360buyimg.com/imagetools/jfs/t1/312343/8/18718/51217/687de037Ff1730ae2/64f7df921c32b2ba.png");
        map.put("linkUrl", "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=QXSXY_AskDoc&pageFrom=AiInstrument");
        map.put("clickType", "link");
        map.put("height", 186);
        healthList.add(map);

        Map content = new HashMap();
        content.put("imageList", healthList);
        String contenStr = "{\n" +
                "            \"avatar\":\n" +
                "        \"https://img11.360buyimg.com/imagetools/jfs/t1/330259/14/9399/19575/68b99de6F4109138a/3098e6c95cdcf730.png\",\n" +
                "                    \"title\":\"优选医生\",\n" +
                "            \"description\":\"解答专业健康问题\",\n" +
                "                \"serviceInfo\":\"30分钟1V1在线问答\",\n" +
                "\"titleTagList\":[{\"text\":\"可开处方\"}],"+
                "                \"buttonText\":\"去咨询\",\n" +
                "                \"jumpUrl\":\"\",\n" +
                "                \"interfaceFlag\":\"\"\n" +
                "        }";
        JSONObject showInfo = JsonUtil.parseObject(contenStr);
        showInfo.put("linkUrl", "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=QXSXY_AskDoc&pageFrom=AiInstrument");
        content.put("showInfo",showInfo);
        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        header.put("leftIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
        templateData.put("header", header);
        templateData.put("content", content);

        JSONObject cardJson = new JSONObject();
        cardJson.put("msgType", "template2");
        cardJson.put("nativeId", "00010169");
        cardJson.put("templateData", templateData);

        return templateData;
    }


    private Map build167DoctorCard(Map<String, Object> cardParams, ScreenItemInfo screenItemInfo) {
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        String streamChatId = (String) cardParams.get("streamChatId");
        String chiefComplaint = (String) cardParams.get("chief_complaint");
        Map map = new HashMap();
        map.put("backUrl", "https://img12.360buyimg.com/imagetools/jfs/t1/301761/17/25282/52268/68830e87F35217e9c/dd88eebf8b9bdb7e.png");

        String jump_url = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1649108330775945&material=1649108330775945&configType=5&hy_entry=JD_Bjrobotlead";
        //商详进入，新链接，带主诉，带sku
        if (screenItemInfo.getUrl().contains("skuDetail")) {
            jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=SXY_AItoManual";
        }
        if (StringUtil.isNotBlank(chiefComplaint)) {
            jump_url = jump_url + "&robotUuid=" + streamChatId;
            final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
            jimRedisService.setEx(redisKey, chiefComplaint, 30, TimeUnit.DAYS);
        }
        final String recordLastSkuIdKey = RobotRedisKeyUtil.getScreenRecordLastSkuIdKey(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
        String skuId = jimRedisService.get(recordLastSkuIdKey);
        if (StringUtil.isNotEmpty(skuId)) {
            jump_url = jump_url + "&drugskuId=" + skuId;
        }
        map.put("linkUrl", jump_url);
        map.put("clickType", "link");
        map.put("height", 186);
        healthList.add(map);

        Map content = new HashMap();
        content.put("imageList", healthList);

        String contenStr = "{\n" +
                "            \"avatar\":\n" +
                "        \"https://img10.360buyimg.com/imagetools/jfs/t1/339191/29/6815/17976/68b968b7F9cbaa99c/565467b35b1af170.png\",\n" +
                "                    \"title\":\"人工中医服务\",\n" +
                "            \"description\":\"滋补品科学服用指导\",\n" +
                "                \"serviceInfo\":\"辨体质养生调理指导\",\n" +
                "                \"buttonText\":\"去咨询\",\n" +
                "                \"jumpUrl\":\"\",\n" +
                "                \"interfaceFlag\":\"\"\n" +
                "        }";
        JSONObject showInfo = JsonUtil.parseObject(contenStr);
        showInfo.put("linkUrl", jump_url);
        content.put("showInfo",showInfo);

        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        header.put("leftIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png");
        templateData.put("header", header);
        templateData.put("content", content);
        templateData.put("theme", "green");

        if (screenItemInfo.getScreenItemId().equals(167L)) {
            JSONObject cardJson = new JSONObject();
            cardJson.put("msgType", "template2");
            cardJson.put("nativeId", "00010169");
            cardJson.put("templateData", templateData);
            cardJson.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
            return cardJson;
        } else {
            return templateData;
        }
    }

}

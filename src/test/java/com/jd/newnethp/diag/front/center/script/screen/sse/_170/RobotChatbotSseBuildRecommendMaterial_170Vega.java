package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.JdhChatLlmService;
import com.jd.newnethp.diag.front.center.service.rpc.screen.ScreenToolExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmBaseReqDto;
import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.JdhChatLlmMessageDto;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ScreenRecordUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.screen.ScreenRecordDTO;
import com.jd.newnethp.diag.review.center.export.param.ScreenRecordParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * sse 170物料构建脚本
 */
public class RobotChatbotSseBuildRecommendMaterial_170Vega extends SingletonScript {

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private FassExecuteService fassExecuteService;
    @Autowired
    private AddressInfoExportRpc addressInfoExportRpc;

    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Autowired
    private VegaService vegaService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JdhChatLlmService jdhChatLlmService;

    @Autowired
    private ScreenToolExportRpc screenToolExportRpc;

    private static final String PHARMACIST_GUESS_QUESTION = "pharmacist_guess_question_key";

    private static final List<String> combinationMedicationGuess = Arrays.asList("%s和什么药一起吃效果更好？", "%s可以和哪些药物搭配使用，能够起到协同作用？", "%s和哪些药物的联合使用可以增强疗效？");


    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega.run binding={}", JsonUtil.toJSONString(binding));
        ChatbotStreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            Object chatbotSseListener = binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            listener = (ChatbotStreamEventSourceListener) chatbotSseListener;
        }
        String streamChatId = listener.getStreamChatId();
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        List<BusinessAttachment> cardAttachmentList = new ArrayList<>();
        if (binding.hasVariable("attachmentList")) {
            cardAttachmentList = (List<BusinessAttachment>) binding.getVariable("attachmentList");
        }
        List<ChatModelStreamingResponse.Attachment> originAttachmentList = new ArrayList<>();
        if (binding.hasVariable("originAttachmentList")) {
            originAttachmentList = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("originAttachmentList");
        }
        Map<String, ChatModelStreamingResponse.Attachment> originAttachmentMap = originAttachmentList.stream()
                .collect(Collectors.toMap(
                        ChatModelStreamingResponse.Attachment::getType, // key 提取器
                        attachment -> attachment, // value 提取器
                        (k1, k2) -> k1 //
                ));


        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega.run attachmentList={}", JsonUtil.toJSONString(cardAttachmentList));
        Map<String, Object> chatKeyWords = new HashMap<>();
        if (binding.hasVariable("chatKeyWords")) {
            chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));

        List<JSONObject> result = new ArrayList<>();

        //将主诉设置到缓存
        final String redisKey = RobotRedisKeyUtil.getMsgUuidChiefComplaintKey(screenItemInfo.getPin(), streamChatId);
        jimRedisService.setEx(redisKey, chatKeyWords.get("chief_complaint").toString(), 30, TimeUnit.DAYS);

        // 开始处理卡片逻辑
        for (BusinessAttachment attachment : cardAttachmentList) {
            try {
                List<JSONObject> jsonObjectList = buildRecommendResultChatList(attachment, screenItemInfo, streamChatId, chatKeyWords, listener, originAttachmentMap);
                if (CollectionUtil.isNotEmpty(jsonObjectList)) {
                    listener.onAttachmentEvent(jsonObjectList);
                    result.addAll(jsonObjectList);
                }
            } catch (Throwable throwable) {
                logger.error("RobotChatbotSseBuildRecommendMaterial_170Vega -> buildRecommendResultChatList |attachment:{}, error:{},", attachment, throwable);
            }
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega -> buildRecommendResultChatList | result:{}", JSON.toJSONString(result));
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
    private List<JSONObject> buildRecommendResultChatList(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo, String streamChatId,
                                                          Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener, Map<String, ChatModelStreamingResponse.Attachment> originAttachmentMap) {
        if (Objects.isNull(businessAttachment)) {
            logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega -> buildRecommendResultChatList attachment为空");
            return new ArrayList<>();
        }
        List<JSONObject> recommendResult = new ArrayList<>();
        String actionCode = businessAttachment.getActionCode();
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega.run==>actionCode={}", actionCode);
        // 医生卡
        if (Objects.equals(actionCode, "biz_doctorCard")) {
            Map<String, Object> checkParam = Maps.newHashMap();
            checkParam.put("chatKeyWords", chatKeyWords);
            checkParam.put("screenItemInfo", screenItemInfo);
            checkParam.put("streamChatId", streamChatId);
            checkParam.put("clickEvent", "withDiseaseDesc");
            final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildRecommendDoctorAttachment"));
            if (Objects.nonNull(resMap)) {
                JSONObject res = (JSONObject) resMap;
                recommendResult.add(res.getJSONObject("attachment"));
            }
        } else if (Objects.equals(actionCode, "biz_patientSelectCard")) {
            JSONObject jsonObject = buildPatientSelectCard(listener, chatKeyWords);
            recommendResult.add(jsonObject);
        } else if (Objects.equals(actionCode, "biz_realPeopleCard")) {
            String chiefComplaint = "";
            if (chatKeyWords.containsKey("chief_complaint")) {
                chiefComplaint = (String) chatKeyWords.get("chief_complaint");
            }
            final JSONArray parseArray = JSON.parseArray(businessAttachment.getContent());
            final JSONObject jsonObject = (JSONObject) parseArray.get(0);
            JSONObject realPersonCard = executeCardType(screenItemInfo, streamChatId, jsonObject, chiefComplaint, chatKeyWords);
            if (Objects.nonNull(realPersonCard)) {
                recommendResult.add(realPersonCard);
            }
        } else if (Objects.equals(actionCode, "biz_realPeopleCard_model")) {
            // 根据模型结果生成真人卡片
            JSONObject realPersonCardModel = buildRealPeopleCardModel(screenItemInfo, chatKeyWords);
            if (Objects.nonNull(realPersonCardModel)) {
                recommendResult.add(realPersonCardModel);
            }
        } else if (Objects.equals(actionCode, "additional_information")) {
            // 病情补充
            JSONObject jsonObject = buildAdditionInformationForCard(businessAttachment, screenItemInfo, listener);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "guess_trace_ask")) {
            JSONObject jsonObject = buildGuessTraceAsk(businessAttachment, listener);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "card_quote")) {
            JSONObject jsonObject = buildReferencesCard(businessAttachment);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_featuredDoctorQACard")) {
            // 精选医生答疑卡
            JSONObject jsonObject = buildSelectDoctorAnswerCard(chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_productCard")) {
            // 业务-优选商品卡
            JSONObject jsonObject = buildProductCard(screenItemInfo, chatKeyWords);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_pharmacistProductCard")) {
            // 业务-优选商品卡
            JSONObject jsonObject = buildPharmacistProductCard(chatKeyWords, screenItemInfo);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_combinationMedicationCard")) {
            // 联合用药卡
            JSONObject jsonObject = buildJointConsultationCard(screenItemInfo, streamChatId, chatKeyWords, listener);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_PharmacistLineData")) {
            // 药师文字链
            JSONObject jsonObject = buildPharmacistLineDataWithModel(screenItemInfo,chatKeyWords, "问药师");
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_custom_guess_trace_ask")) {
            // 猜你想问
            JSONObject jsonObject = buildCustomGuessTraceAsk(chatKeyWords, businessAttachment, screenItemInfo, originAttachmentMap, listener);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_custom_choose_help_guide")) {
            // 挑选指南
            JSONObject jsonObject = buildChooseHelpGuide(chatKeyWords, screenItemInfo, businessAttachment);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "card_doctor")) {
            // 高危药品推医生卡
            JSONObject jsonObject = buildGaoWeiDoctorCard(chatKeyWords, businessAttachment, streamChatId);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else if (Objects.equals(actionCode, "biz_combinationMedicationCardNew")) {
            // 联合用药卡
            JSONObject jsonObject = buildJointConsultationCardNew(screenItemInfo, streamChatId, chatKeyWords, listener);
            if (Objects.nonNull(jsonObject)) {
                recommendResult.add(jsonObject);
            }
        } else {
            logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega.run暂不支持的actionCode={}", actionCode);
        }
        return recommendResult;
    }

    private JSONObject buildPharmacistLineDataWithModel(ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords, String linkText) {
        // 优先以模型输出为准，模型不出时，输出文字链，兼容老流程
        JSONObject realPersonCardModel = buildRealPeopleCardModel(screenItemInfo, chatKeyWords);
        if (realPersonCardModel != null){
            return realPersonCardModel;
        }
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        String jumpUrl = "";
        if (StringUtil.isEmpty(bizCode)){
            jumpUrl = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1496807124567557&material=1496807124567557&configType=5&hy_entry=ChatBot_Nutritionist";
        }
        return buildPharmacistLineData(screenItemInfo, linkText, jumpUrl);
    }

    private JSONObject buildRealPeopleCardModel(ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords) {
        JSONArray realPersonCardInfo = (JSONArray) chatKeyWords.get("real_person_info");
        JSONArray add_disease_info = (JSONArray) chatKeyWords.get("add_disease_info");
        JSONArray rational_use_info = (JSONArray) chatKeyWords.get("rational_use_info");
        if (CollectionUtil.isEmpty(realPersonCardInfo)) {
            return null;
        }
        JSONObject jsonObject = realPersonCardInfo.getJSONObject(0);
        String realPersonCardType = jsonObject.getString("RealpersonCard");
        String text = jsonObject.getString("Text");
        // 发病情补充时，不发真人卡转成发文字链
        if (CollectionUtil.isNotEmpty(add_disease_info)) {
            JSONObject addDiseaseInfo = add_disease_info.getJSONObject(0);
            String supplementaryInformation = addDiseaseInfo.getString("SupplementaryInformation");
            if (Objects.equals("1", supplementaryInformation)){
                text = "";
            }
        }
        if (CollectionUtil.isNotEmpty(rational_use_info)) {
            JSONObject rationalUseInfo = rational_use_info.getJSONObject(0);
            String supplementaryInformation = rationalUseInfo.getString("SupplementaryInformation");
            if (Objects.equals("1", supplementaryInformation)){
                text = "";
            }
        }
        // 如果真人卡类型为0，则不推送真人卡
        if (Objects.equals(realPersonCardType, "0")){
            return null;
        }
        // 如果没有带入sku，RealpersonCard=2|3时都执行3
        String skuId = ScreenRecordUtil.getStringValueFromExtInfo(screenItemInfo.getRecordExtInfo(), "drugskuId");
        if (Arrays.asList("2", "3").contains(realPersonCardType)) {
            if (StringUtil.isBlank(skuId)) {
                realPersonCardType = "3";
            }
        }
        //realPersonCard="1"代表展示真人药师链接，realPersonCard="2"代表展示店铺客服链接，realPersonCard="3"代表展示平台客服链接
        String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
        String jumpUrl = "";
        String backUrl = "";
        if (StringUtil.isEmpty(bizCode)){
            jumpUrl = "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=12&configId=1496807124567557&material=1496807124567557&configType=5&hy_entry=ChatBot_Nutritionist";
        }
        String linkText = "问药师";

        JSONObject showInfo = null;
        if (Objects.equals(realPersonCardType, "2")) {
            linkText = "问店铺客服";
            jumpUrl = "https://jdcs2.m.jd.com/?entry=m-item";
            backUrl = "https://img13.360buyimg.com/imagetools/jfs/t1/326654/16/8764/66873/68a716faF7f3de2e4/44d1d387c2a222a6.png";
            String contenStr = "{\n" +
                    "            \"avatar\":\n" +
                    "        \"https://img10.360buyimg.com/imagetools/jfs/t1/347333/6/22/20888/68bab807F4cd944dd/7db22a93abf0f59c.png\",\n" +
                    "                    \"title\":\"商品店铺客服\",\n" +
                    "            \"description\":\"商品、优惠、快递、订单、售后等\",\n" +
                    "                \"serviceInfo\":\"相关问题，请咨询店铺客服\",\n" +
                    "                \"buttonText\":\"去咨询\",\n" +
                    "                \"jumpUrl\":\"\",\n" +
                    "                \"interfaceFlag\":\"\"\n" +
                    "        }";
            showInfo = JsonUtil.parseObject(contenStr);
            showInfo.put("linkUrl", jumpUrl);
        }
        if (Objects.equals(realPersonCardType, "3")) {
            linkText = "问平台客服";
            jumpUrl = "https://jdcs2.m.jd.com/?entry=m-item&venderId=1";
            backUrl = "https://img11.360buyimg.com/imagetools/jfs/t1/328939/19/8724/67744/68a717acFa7b65db6/a268bff779956a1b.png";
            String contenStr = "{\n" +
                    "            \"avatar\":\n" +
                    "        \"https://img10.360buyimg.com/imagetools/jfs/t1/347333/6/22/20888/68bab807F4cd944dd/7db22a93abf0f59c.png\",\n" +
                    "                    \"title\":\"京东平台客服\",\n" +
                    "            \"description\":\"账户、支付、订单、商家纠纷等\",\n" +
                    "                \"serviceInfo\":\"相关问题，请咨询平台客服\",\n" +
                    "                \"buttonText\":\"去咨询\",\n" +
                    "                \"jumpUrl\":\"\",\n" +
                    "                \"interfaceFlag\":\"\"\n" +
                    "        }";
            showInfo = JsonUtil.parseObject(contenStr);
            showInfo.put("linkUrl", jumpUrl);
        }
        if (StringUtil.isNotEmpty(jumpUrl) && StringUtil.isNotEmpty(skuId)) {
            jumpUrl = jumpUrl + "&pid=" + skuId;
        }
        // text为空，推送文字链，否则推送真人卡
        if (StringUtil.isBlank(text)){
            return buildPharmacistLineData(screenItemInfo, linkText, jumpUrl);
        }
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        Map<String, Object> cardParams = new HashMap<>();
        cardParams.put("text", text);
        cardParams.put("linkText", linkText);
        cardParams.put("jumpUrl", jumpUrl);
        cardParams.put("backUrl", backUrl);
        if(Objects.nonNull(showInfo)) {
            cardParams.put("showInfo", showInfo);
        }
        String chiefComplaint = "";
        if (chatKeyWords.containsKey("chief_complaint")) {
            chiefComplaint = (String) chatKeyWords.get("chief_complaint");
        }
        if (StringUtil.isNotEmpty(chiefComplaint)) {
            cardParams.put("chief_complaint", chiefComplaint);
        }
        checkParam.put("cardParams", cardParams);
        checkParam.put("cardType", "8");
        return buildRealPersonCard(checkParam);
    }

    private JSONObject buildRealPersonCard(Map<String, Object> checkParam) {
        Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotBuildCardUtilVega"));
        if (MapUtils.isEmpty(resMap)) {
            return null;
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("data", resMap);
        resultAddChat.put("position", "suffix");
        resultAddChat.put("code", "RealRoleCard");
        resultAddChat.put("nativeId", "00010169");
        return resultAddChat;
    }

    private JSONObject buildGaoWeiDoctorCard(Map<String, Object> chatKeyWords, BusinessAttachment businessAttachment, String streamChatId) {
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildGaoWeiDoctorCard start, chatKeyWords={}, businessAttachment={}, streamChatId={}", JsonUtil.toJSONString(chatKeyWords), JsonUtil.toJSONString(businessAttachment), JsonUtil.toJSONString(streamChatId));
        Map templateData = new HashMap();
        List healthList = new ArrayList();
        String chiefComplaint = (String) chatKeyWords.get("chief_complaint");
        final JSONArray parseArray = JSON.parseArray(businessAttachment.getContent());
        final JSONObject jsonObject = (JSONObject) parseArray.get(0);
        final String type = jsonObject.getString("type");
        if (!Objects.equals(type, "802")) {
            return null;
        }
        Map map = new HashMap();
        map.put("clickType", "link");
        //医生https://img10.360buyimg.com/imagetools/jfs/t1/249901/11/27329/91824/674fe7c6F7ad9b696/b603c2fd0c786ecd.png
        map.put("backUrl", "https://img13.360buyimg.com/imagetools/jfs/t1/235744/14/683/94709/653880d2Ff813b3ae/d958f4e15ae45abf.png");
        String jump_url = "https://m.healthjd.com/s/preInquiryNew?quickAnswer=true&inquiryGuideScene=111&sourceId=1&needRx=1&hy_entry=SXY_AItoManual";

        if (StringUtil.isNotBlank(chiefComplaint)) {
            jump_url = jump_url + "&robotUuid=" + streamChatId;
        }
        logger.info("buildDoctorPictureData 后jump_url:{}", jump_url);
        map.put("linkUrl", jump_url);
        map.put("type", type);
        healthList.add(map);
        Map content = new HashMap();
        content.put("imageList", healthList);
        Map header = new HashMap();
        header.put("title", "为您推荐以下咨询服务");
        String leftIcon = "https://img10.360buyimg.com/imagetools/jfs/t1/234911/21/8795/2590/657fbad7F7040e9fc/2a679942cbb6c20d.png";
        header.put("leftIcon", leftIcon);
        templateData.put("header", header);
        templateData.put("content", content);
        templateData.put("theme", "green");
        if (MapUtils.isEmpty(templateData)) {
            return null;
        }
        JSONObject result = new JSONObject();
        result.put("data", templateData);
        result.put("position", "list");
        result.put("code", "RealRoleCard");
        result.put("nativeId", "00010169");
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildGaoWeiDoctorCard end, result={}", JsonUtil.toJSONString(result));
        return result;
    }

    private JSONObject buildCustomGuessTraceAsk(Map<String, Object> chatKeyWords, BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo, Map<String, ChatModelStreamingResponse.Attachment> originAttachmentMap, ChatbotStreamEventSourceListener listener) {

        Boolean noSendGuessTraceAsk = listener.getVariable("noSendGuessTraceAsk", Boolean.class);
        if (Objects.nonNull(noSendGuessTraceAsk) && noSendGuessTraceAsk) {
            return null;
        }
        ChatModelStreamingResponse.Attachment guessTraceAsk = originAttachmentMap.get("guess_trace_ask");
        if (Objects.isNull(guessTraceAsk)) {
            logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildCustomGuessTraceAsk , guessTraceAsk为空");
            return null;
        }
        // 同一个检测Id下只能流出3次
        final JSONArray parseArray = JSON.parseArray(guessTraceAsk.getContent());
        final JSONObject jsonObject = (JSONObject) parseArray.get(0);
        Object questions = jsonObject.get("questions");
        List<String> strings = JSON.parseArray(JsonUtil.toJSONString(questions), String.class);
        if (CollectionUtil.isEmpty(strings)) {
            logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildCustomGuessTraceAsk end, questions={}", JsonUtil.toJSONString(questions));
            return null;
        }
        List<String> drugNames = (List<String>) chatKeyWords.get("eq_drug_generic_name");
        List<Map<String, Object>> traceQues = new ArrayList<>();
        String drugGuessShowKey = "robot4_llm_drug_guess_intent_show_key_" + screenItemInfo.getScreenRecordId();
        String drugGuessShowTimes = jimRedisService.get(drugGuessShowKey);
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega -> drugInfosValue drugGuessShowKey={},drugGuessShowTimes={}", drugGuessShowKey, drugGuessShowTimes);
        Integer guessShowTimes = 0;
        if (StringUtil.isNotBlank(drugGuessShowTimes)) {
            guessShowTimes = Integer.valueOf(drugGuessShowTimes);
        }

        if (CollectionUtil.isNotEmpty(drugNames) && guessShowTimes < 3) {
            String drugName = drugNames.get(0);
            Map<String, Object> quesObj = buildGuessObjBizData(drugName);
            traceQues.add(quesObj);
            List<String> newGuessStrList = strings.stream().limit(2).collect(Collectors.toList());
            buildTextObjGuessData(newGuessStrList, traceQues);
            jimRedisService.incBy(drugGuessShowKey, 1);
            jimRedisService.expire(drugGuessShowKey, 18000);
        } else {
            buildTextObjGuessData(strings, traceQues);
        }

        JSONObject dataObj = new JSONObject();
        dataObj.put("title", "您还可以这样问");
        dataObj.put("list", traceQues);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "guessTrackAsk");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", dataObj);
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }

    private Map<String, Object> buildGuessObjBizData(String drugName) {
        Random random = new Random();
        // 生成随机索引
        int randomIndex = random.nextInt(combinationMedicationGuess.size());
        String text1 = combinationMedicationGuess.get(randomIndex);
        Map<String, Object> quesObj = new HashMap<>();
        quesObj.put("text", String.format(text1, drugName));
        quesObj.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/314318/36/17722/683/6878ca95Fc4087ad0/9511b7941cce22e4.png");
        Map<String, Object> bizData1 = new HashMap<>();
        bizData1.put("bizCode", ChatbotBizCodeEnum.COMBINATION_MEDICATION_GUESS_SSE.getCode());
        Map<String, Object> bizParam = new HashMap<>();
        bizParam.put("genericName", drugName);
        bizData1.put("bizParam", bizParam);
        quesObj.put("customBiz", JsonUtil.toJSONString(bizData1));
        return quesObj;
    }

    private void buildTextObjGuessData(List<String> newGuessStrList, List<Map<String, Object>> traceQues) {
        for (String text : newGuessStrList) {
            Map<String, Object> quesObj = new HashMap<>();
            quesObj.put("text", text);
            quesObj.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/314318/36/17722/683/6878ca95Fc4087ad0/9511b7941cce22e4.png");
            traceQues.add(quesObj);
        }
    }

    private JSONObject buildPharmacistProductCard(Map<String, Object> chatKeyWords, ScreenItemInfo screenItemInfo) {
        //模型说不出，则不出，如果模型说出则以模型为准。如果模型啥都不说，则出
        JSONArray rational_use_info = (JSONArray) chatKeyWords.get("rational_use_info");
        if (CollectionUtil.isNotEmpty(rational_use_info)) {
            return null;
        }
        // 业务-药师优选商品卡
        boolean containProductNames = chatKeyWords.containsKey("product_names");
        if (!containProductNames) {
            return null;
        }
        final List<String> productNames = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("product_names")), String.class);
        return buildFeaturedProductCard(productNames, screenItemInfo);
    }

    private JSONObject buildChooseHelpGuide(Map<String, Object> chatKeyWords, ScreenItemInfo screenItemInfo, BusinessAttachment businessAttachment) {
        //挑选指南和参考来源二选一   优先级：挑选指南 > 参考来源
        List<JSONObject> quotaList = new ArrayList<>();
        try {
            // 挑选指南
            Map<String, Object> faasParam1 = Maps.newHashMap();
            faasParam1.put("chatKeyWords", chatKeyWords);
            faasParam1.put("screenItemInfo", screenItemInfo);
            final JSONObject chooseGuide = (JSONObject) fassExecuteService.executeFaasScriptList(faasParam1, Collections.singletonList("BuildChooseGuideAttachment"));
            logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildChooseHelpGuide end, chooseGuide={}", JsonUtil.toJSONString(chooseGuide));

            if (Objects.nonNull(chooseGuide) && MapUtils.isNotEmpty(chooseGuide)) {
                quotaList.add(chooseGuide);
            }
            if (!quotaList.isEmpty()) {
                // 参考来源
                Map<String, Object> faasParam2 = Maps.newHashMap();
                faasParam2.put("businessAttachment", businessAttachment);
                final JSONObject references = (JSONObject) fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildReferencesAttachment"));
                logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildChooseHelpGuide end, references={}", JsonUtil.toJSONString(references));
                if (Objects.nonNull(references) && MapUtils.isNotEmpty(references)) {
                    quotaList.add(references);
                }
            }

        } catch (Throwable throwable) {
            logger.error("RobotChatbotSseBuildRecommendMaterial_170Vega -> hasCardQuoteRedisKey | throwable", throwable);
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildChooseHelpGuide end, quotaList={}", JsonUtil.toJSONString(quotaList));
        if (CollectionUtil.isEmpty(quotaList)) {
            return null;
        }
        JSONObject jsonObject = quotaList.get(0);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "referencesCard");
        resultAddChat.put("position", "list");
        resultAddChat.put("data", jsonObject);
        resultAddChat.put("lastEnd", false);
        return resultAddChat;
    }

    private JSONObject buildPharmacistLineData(ScreenItemInfo screenItemInfo, String linkText,String jumpUrl) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("linkText", linkText);
        checkParam.put("jumpUrl", jumpUrl);
        Map map = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildPharmacistLineEnterAttachment"));
        JSONObject jsonObject = (JSONObject) map;
        if (Objects.isNull(jsonObject)) {
            return null;
        }
        return jsonObject;
    }

    private JSONObject buildJointConsultationCard(ScreenItemInfo screenItemInfo, String streamChatId, Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        List<String> list = (List<String>) chatKeyWords.get("eq_drug_generic_name");
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("streamChatId", streamChatId);
        checkParam.put("chatKeyWords", chatKeyWords);
        checkParam.put("isCombinationMedicationIntent", true);
        checkParam.put("combinationMedicationIntentDrugNames", list);
        Map map = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildCombinationMedicationCardAttachment"));
        JSONObject jsonObject = (JSONObject) map;
        if (MapUtils.isEmpty(jsonObject)) {
            jsonObject = buildJointConsultationCardNew(screenItemInfo, streamChatId, chatKeyWords, listener);
            if (Objects.isNull(jsonObject)) {
                // 联合用药卡为空的时候，推商品卡
                return buildPharmacistProductCard(chatKeyWords, screenItemInfo);
            }
        }
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildJointConsultationCard end, result={}", JsonUtil.toJSONString(jsonObject));
        return jsonObject;
    }

    /**
     * 原商卡逻辑根据routeCode改为联合用药+病情补充+商卡
     *
     * @param screenItemInfo
     * @param streamChatId
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private JSONObject buildJointConsultationCardNew(ScreenItemInfo screenItemInfo, String streamChatId, Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildJointConsultationCardNew start, screenItemInfo={}, streamChatId={}, chatKeyWords={}, listener={}", JsonUtil.toJSONString(screenItemInfo), JsonUtil.toJSONString(streamChatId), JsonUtil.toJSONString(chatKeyWords), JsonUtil.toJSONString(listener));
        // 获取模型返回的结果
        JSONArray rational_use_info = (JSONArray) chatKeyWords.get("rational_use_info");
        JSONArray add_disease_info = (JSONArray) chatKeyWords.get("add_disease_info");
        // 新逻辑联合用药+病情补充+商卡
        JSONObject jsonObject = null;
        if (CollectionUtil.isNotEmpty(rational_use_info)) {
            jsonObject = rational_use_info.getJSONObject(0);
        }
        if (CollectionUtil.isNotEmpty(add_disease_info)) {
            JSONObject addDiseaseInfo = add_disease_info.getJSONObject(0);
            if (Objects.isNull(jsonObject)){
                jsonObject = addDiseaseInfo;
            }else {
                for (Map.Entry<String, Object> entry : addDiseaseInfo.entrySet()) {
                    jsonObject.put(entry.getKey(), entry.getValue());
                }
            }
        }
        if (Objects.isNull(jsonObject)) {
            return null;
        }

        String supplementaryInformation = jsonObject.getString("SupplementaryInformation");
        String drugCombination = jsonObject.getString("DrugCombination");
        String productCard = jsonObject.getString("ProductCard");
        String drugCombinationSource = jsonObject.getString("DrugCombinationSource");
        String position = jsonObject.getString("position");

        if (StringUtil.isBlank(supplementaryInformation)) {
            supplementaryInformation = "0";
        }
        if (StringUtil.isBlank(drugCombination) || Objects.equals("1", supplementaryInformation)) {
            drugCombination = "0";
        }
        if (StringUtil.isBlank(productCard) || Objects.equals("1", supplementaryInformation)) {
            productCard = "0";
        }
        // 推病情描述
        if (Objects.equals(supplementaryInformation, "1")) {
            String options = jsonObject.getString("Options");
            final JSONObject addInfoObject = buildAdditionInformationCard(options, screenItemInfo, listener, jsonObject, position);
            logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildJointConsultationCardNew end, addInfoObject={}", JsonUtil.toJSONString(addInfoObject));
            if (Objects.nonNull(addInfoObject)) {
                listener.putVariable("noSendGuessTraceAsk", true);
                return addInfoObject;
            }
        }
        // 推联合用药
        if (Objects.equals(drugCombination, "1")) {
            final List<String> combinationList = JSON.parseArray(JSON.toJSONString(jsonObject.get("Combination")), String.class);
            JSONObject promptCombinationObject = buildPromptCombinationMedicationCard(screenItemInfo, streamChatId, chatKeyWords, combinationList, drugCombinationSource);
            if (Objects.nonNull(promptCombinationObject)) {
                return promptCombinationObject;
            }
        }
        // 推商卡
        if (Objects.equals(productCard, "1")) {
            final List<String> productNames = JSON.parseArray(JSON.toJSONString(jsonObject.get("Drugs")), String.class);
            JSONObject productCardObject = buildFeaturedProductCard(productNames, screenItemInfo);
            logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega-->buildJointConsultationCardNew end, productCardObject={}", JsonUtil.toJSONString(productCardObject));
            if (Objects.nonNull(productCardObject)) {
                return productCardObject;
            }
        }
        return null;
    }

    private JSONObject buildPromptCombinationMedicationCard(ScreenItemInfo screenItemInfo, String streamChatId, Map<String, Object> chatKeyWords, List<String> combinationList, String drugCombinationSource) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("streamChatId", streamChatId);
        checkParam.put("chatKeyWords", chatKeyWords);
        checkParam.put("isCombinationMedicationIntent", true);
        checkParam.put("combinationMedicationIntentDrugNames", combinationList);
        checkParam.put("drugCombinationSource", drugCombinationSource);
        Map map = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("BuildPromptCombinationMedicationCardAttachment"));
        JSONObject drugCombinationObject = (JSONObject) map;
        return drugCombinationObject;
    }


    private JSONObject buildFeaturedProductCard(List<String> productNames, ScreenItemInfo screenItemInfo) {
        if (CollectionUtil.isEmpty(productNames)) {
            return null;
        }
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put("product_names", productNames);
        Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("RobotBuildFeaturedProductCardAttachment"));
        JSONObject jsonObject = (JSONObject) map.get("data");
        if (Objects.isNull(jsonObject)) {
            return null;
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "featuredProductCard");
        resultAddChat.put("nativeId", "00010261");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", jsonObject);
        resultAddChat.put("lastEnd", false);
        return resultAddChat;
    }

    /**
     * 精选医生答疑卡
     *
     * @param chatKeyWords
     * @return
     */
    private JSONObject buildSelectDoctorAnswerCard(Map<String, Object> chatKeyWords) {

        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("chatKeyWords", chatKeyWords);
        Map map = fassExecuteService.executeFaasScriptList(faasParam, Arrays.asList("RobotBuildFeaturedDoctorQACardAttachment"));
        JSONObject jsonObject = (JSONObject) map.get("data");
        if (Objects.isNull(jsonObject)) {
            return null;
        }
        return jsonObject;
    }


    /**
     * 参考来源卡
     *
     * @param businessAttachment
     * @return
     */
    private JSONObject buildReferencesCard(BusinessAttachment businessAttachment) {

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("businessAttachment", businessAttachment);
        final Map map = fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildReferencesAttachment"));
        if (Objects.isNull(map) || MapUtils.isEmpty(map)) {
            return null;
        }

        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "referencesCard");
        resultAddChat.put("position", "list");
        resultAddChat.put("data", map);
        resultAddChat.put("lastEnd", false);
        return resultAddChat;
    }

    private JSONObject buildProductCard(ScreenItemInfo screenItemInfo, Map<String, Object> chatKeyWords) {
        JSONObject jsonObject = null;
        if (chatKeyWords.containsKey("sku_id_list")) {
            final List<String> skuIdList = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("sku_id_list")), String.class);
            jsonObject = executeSkuIdListSkuCard(screenItemInfo, skuIdList);
        }
        if (chatKeyWords.containsKey("product_names")) {
            final List<String> productNames = JSON.parseArray(JSON.toJSONString(chatKeyWords.get("product_names")), String.class);
            jsonObject = executeProductNamesSkuCard(screenItemInfo, productNames);
        }
        if (Objects.nonNull(jsonObject)) {
            return jsonObject;
        }
        return null;
    }


    private JSONObject buildPatientSelectCard(ChatbotStreamEventSourceListener listener, Map<String, Object> chatKeyWords) {
        JSONObject resultAddChat = new JSONObject();
        listener.onLLmTextEvent("\n请问您要为哪位患者咨询，正确的患者信息能帮助医生为您提供更有效的建议：");
        resultAddChat.put("code", "symptomConsult_patientSelect");
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "symptomConsult");
        bizData.put("node", "patientSelect");
        String userQuery = listener.getParam().getQuery().getContent();
        if (!chatKeyWords.containsKey("chief_complaint")) {
            chatKeyWords.put("chiefComplaint", userQuery);
        }
        bizData.put("chatKeyWords", chatKeyWords);

        resultAddChat.put("customBiz", bizData);
        resultAddChat.put("position", "list");
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }

    private JSONObject buildAdditionInformationForCard(BusinessAttachment businessAttachment, ScreenItemInfo screenItemInfo, StreamEventSourceListener listener) {
        String content = businessAttachment.getContent();
        final JSONArray parseArray = JSON.parseArray(content);
        final JSONObject jsonObject = (JSONObject) parseArray.get(0);
        String llm_result = jsonObject.getString("llm_result");
        if (StringUtil.isBlank(llm_result)) {
            return null;
        }
        llm_result = llm_result.replace("```", "").replace("json", "").replace("\n", "").replace(" ", "");
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega -> buildRecommendResultChat | 替换后的llm_result:{}", llm_result);
        final JSONObject addInfo = buildAdditionInformationCard(llm_result, screenItemInfo, listener, null, null);
        return addInfo;
    }

    private JSONObject buildGuessTraceAsk(BusinessAttachment attachment, ChatbotStreamEventSourceListener listener) {
        String content = attachment.getContent();
        final JSONArray parseArray = JSON.parseArray(content);
        final JSONObject jsonObject = (JSONObject) parseArray.get(0);
        Boolean noSendGuessTraceAsk = listener.getVariable("noSendGuessTraceAsk", Boolean.class);
        if (Objects.nonNull(noSendGuessTraceAsk) && noSendGuessTraceAsk) {
            return null;
        }
        if (!jsonObject.containsKey("questions")) {
            return null;
        }
        List<String> quesList = JsonUtil.parseArray(jsonObject.getString("questions"), String.class);
        if (CollectionUtil.isEmpty(quesList)) {
            return null;
        }
        List<Map<String, Object>> traceQues = new ArrayList<>();
        for (String ques : quesList) {
            Map<String, Object> quesObj = new HashMap<>();
            quesObj.put("text", ques);
            quesObj.put("icon", "https://img10.360buyimg.com/imagetools/jfs/t1/314318/36/17722/683/6878ca95Fc4087ad0/9511b7941cce22e4.png");
            traceQues.add(quesObj);
        }
        JSONObject dataObj = new JSONObject();
        dataObj.put("title", "您还可以这样问");
        dataObj.put("list", traceQues);
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("code", "guessTrackAsk");
        resultAddChat.put("position", "suffix");
        resultAddChat.put("data", dataObj);
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }

    private JSONObject executeProductNamesSkuCard(ScreenItemInfo screenItemInfo, List<String> productNames) {

        if (CollectionUtil.isEmpty(productNames)) {
            return null;
        }
        List<String> stringList;
        Map<String, Object> faasParam = Maps.newHashMap();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("product_names", productNames);
        faasParam.put("param", jsonObject);
        faasParam.put("screenItemInfo", screenItemInfo);
        faasParam.put(FassExecuteService.SCRIPT_SCENE, "RobotGetRecommendSkuVega");
        Map resultMap = fassExecuteService.executeFaasScript(faasParam);
        final List<Long> skuIdList = (List<Long>) resultMap.get("skuIdList");
        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }
        stringList = skuIdList.stream().map(String::valueOf).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(stringList) || stringList.size() < 3) {
            return null;
        }
        if (stringList.size() > 3) {
            stringList = stringList.subList(0, 3);
        }

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("product_names", productNames);
        faasParam2.put("skuIdList", stringList);
        faasParam2.put("screenItemInfo", screenItemInfo);

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega")));
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "SkuCard");
        jsonObject1.put("nativeId", "00010201");

        return jsonObject1;
    }


    private JSONObject executeSkuIdListSkuCard(ScreenItemInfo screenItemInfo, List<String> skuIdList) {

        if (CollectionUtil.isEmpty(skuIdList)) {
            return null;
        }

        if (skuIdList.size() > 3) {
            skuIdList = skuIdList.subList(0, 3);
        }

        Map<String, Object> faasParam2 = Maps.newHashMap();
        faasParam2.put("skuIdList", skuIdList);
        faasParam2.put("screenItemInfo", screenItemInfo);

        JSONObject jsonObject1 = new JSONObject();
        jsonObject1.put("data", fassExecuteService.executeFaasScriptList(faasParam2, Collections.singletonList("RobotBuildSkuCardTemplateVega")));
        jsonObject1.put("position", "suffix");
        jsonObject1.put("code", "SkuCard");
        jsonObject1.put("nativeId", "00010201");

        return jsonObject1;
    }

    private JSONObject executeCardType(ScreenItemInfo screenItemInfo, String streamChatId, JSONObject attachmentItem, String chiefComplaint, Map<String, Object> chatKeyWords) {
        Map<String, Object> checkParam = Maps.newHashMap();
        checkParam.put("streamChatId", streamChatId);
        checkParam.put("screenItemInfo", screenItemInfo);
        checkParam.put("attachmentItem", attachmentItem);
        checkParam.put("chiefComplaint", chiefComplaint);
        final Map resMap = fassExecuteService.executeFaasScriptList(checkParam, Collections.singletonList("RobotManualIntentMaterialVega"));
        if (MapUtils.isEmpty(resMap)) {
            return null;
        }
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("data", resMap);
        resultAddChat.put("position", "list");
        resultAddChat.put("code", "RealRoleCard");
        resultAddChat.put("nativeId", "00010169");
        return resultAddChat;
    }

    private static final String defaultAddInformation = "[{\"value\":[\"轻度\",\"中度\",\"重度\",\"不清楚\"],\"key\":\"严重程度\"},{\"value\":[\"高血压\",\"糖尿病\",\"慢性胃炎\",\"鼻炎\",\"关节炎\",\"都没有\"],\"key\":\"既往病史\"},{\"value\":[\"青霉素类\",\"磺胺类\",\"头孢类\",\"糖皮质激素类\",\"都没有\"],\"key\":\"药物过敏\"}]";
    private static final Map<String, Integer> Single_Multi_Map = new HashMap<>();

    static {
        Single_Multi_Map.put("严重程度", 1);
        Single_Multi_Map.put("既往病史", 2);
        Single_Multi_Map.put("药物过敏", 2);
        Single_Multi_Map.put("持续时间", 1);
        Single_Multi_Map.put("具体症状", 2);
        Single_Multi_Map.put("伴随症状", 2);
        Single_Multi_Map.put("症状图片", 3);
        Single_Multi_Map.put("症状部位", 2);
        Single_Multi_Map.put("可能诱因", 2);
        Single_Multi_Map.put("患者性别", 1);
        Single_Multi_Map.put("年龄范围", 1);
        Single_Multi_Map.put("症状疾病", 1);
    }

    private JSONObject buildAdditionInformationCard(String llm_result, ScreenItemInfo screenItemInfo, StreamEventSourceListener listener, JSONObject jsonObject, String position) {
        List<JSONObject> array;
        try {
            array = JSON.parseArray(llm_result, JSONObject.class);
        } catch (Throwable throwable) {
            logger.error("RobotChatbotSseBuildRecommendMaterial_170Vega -> buildAdditionInformationCard | throwable", throwable);
            array = JSON.parseArray(defaultAddInformation, JSONObject.class);
        }

        Long selectPatientId = listener.getVariable("selectPatientId", Long.class);
        JSONObject attachmentResult;
        if (array.size() == 1) {
            attachmentResult = singleAdditionInformationCard(array, listener, position,screenItemInfo);
        }else {
            attachmentResult = multiAdditionInformationCard(array, listener);
        }

        if (attachmentResult == null) {
            return null;
        }

        Integer realRemianingRound = null;
        JSONArray remainingRoundArray = null;
        if (Objects.nonNull(jsonObject)) {
            realRemianingRound = jsonObject.getInteger("realRemianingRound");
            remainingRoundArray = jsonObject.getJSONArray("remaining_round");
        }
        String remainingRound = null;
        if (CollectionUtil.isNotEmpty(remainingRoundArray)) {
            remainingRound = remainingRoundArray.getString(0);
        }
        Map singleIntentChatKeyWords = listener.getVariable("singleIntentChatKeyWords", Map.class);
        Map<String, Object> bizData = new HashMap<>();
        Integer defaultMaxRound = 5;
        bizData.put("realRemianingRound", defaultMaxRound);
        if (realRemianingRound != null) {
            bizData.put("realRemianingRound", realRemianingRound);
        }
        if (StringUtil.isNotEmpty(remainingRound)) {
            bizData.put("remainingRound", remainingRound);
        }
        bizData.put("bizCode", "symptomConsult");
        bizData.put("node", "addInformation");
        bizData.put("bizParam", "selfCheck2");
        // 0-表示给用户退信息补充卡后用户点击卡片回复，1-表示给用户推卡后用户选择自由回复
        bizData.put("isClickCard", "0");
        bizData.put("selectPatientId", selectPatientId);
        if (MapUtil.isNotEmpty(singleIntentChatKeyWords)) {
            bizData.put("intent_key", singleIntentChatKeyWords.getOrDefault("intent_key", null));
            bizData.put("subcommand_key", singleIntentChatKeyWords.getOrDefault("subcommand_key", null));
        }
        attachmentResult.put("customBiz", JsonUtil.toJSONString(bizData));

        Map<String, Object> customBizMap = new HashMap<>();
        bizData.put("isClickCard", "1");
        customBizMap.put("customBiz", bizData);
        listener.onCustomBizDataEvent(customBizMap);

        return attachmentResult;
    }

    private JSONObject multiAdditionInformationCard(List<JSONObject> array, StreamEventSourceListener listener) {
        JSONObject jsonObject1 = buildChat(array);
        logger.info("RobotChatbotSseBuildRecommendMaterial_170Vega -> buildAdditionInformationCard | jsonObject1:{}", jsonObject1.toJSONString());
        JSONObject attachmentResult = new JSONObject();
        attachmentResult.put("code", "addMoreInfoCard");
        attachmentResult.put("nativeId", "00010208");
        attachmentResult.put("data", jsonObject1);
        attachmentResult.put("position", "suffix");
        attachmentResult.put("lastEnd", true);
        return attachmentResult;
    }

    private JSONObject singleAdditionInformationCard(List<JSONObject> array, StreamEventSourceListener listener, String position, ScreenItemInfo screenItemInfo) {
        Map<String, Object> faasParam = Maps.newHashMap();
        faasParam.put("llm_result", JsonUtil.toJSONString(array));
        faasParam.put("listener", listener);
        Object map = vegaService.executeScript("BuildDiagnosisInformationCollectionCardAttachment", faasParam);
        if (Objects.isNull(map)) {
            return null;
        }
        JSONObject cardData = (JSONObject) map;
        cardData.put("position", "suffix");
        if (StringUtil.isNotEmpty(position)) {
            cardData.put("position", position);
            if (Objects.equals("suffix", position)) {
                cardData.put("lastEnd", false);
                addChatLlmBaseReqDto(cardData, screenItemInfo);
            }
        }
        return cardData;
    }

    private void addChatLlmBaseReqDto(JSONObject cardData, ScreenItemInfo screenItemInfo) {
        try{
            JSONObject jsonObject = cardData.getJSONObject("data");
            String title = jsonObject.getString("title");
            ScreenRecordParam param = new ScreenRecordParam();
            param.setScreenRecordId(screenItemInfo.getScreenRecordId());
            param.setUserPin(screenItemInfo.getPin());
            ScreenRecordDTO screenRecord = screenToolExportRpc.getScreenRecord(param);
            if (screenRecord == null || StringUtil.isBlank(screenRecord.getExtInfo())) {
                return;
            }
            final JSONObject extIn = JSON.parseObject(screenRecord.getExtInfo());
            String chatCode = extIn.getString("chatCode");
            if (StringUtil.isNotEmpty(title) && StringUtil.isNotEmpty(chatCode)) {
                JdhChatLlmBaseReqDto chatLlmBaseReqDto = buildJdhChatLlmBaseReqDto(screenItemInfo, title, chatCode);
                if (chatLlmBaseReqDto != null){
                    jdhChatLlmService.addChatMessages(chatLlmBaseReqDto);
                }
            }
        }catch (Exception e){
            logger.error("RobotChatbotSseBuildRecommendMaterial_170Vega-->addChatLlmBaseReqDto exception:", e);
        }
    }

    private JdhChatLlmBaseReqDto buildJdhChatLlmBaseReqDto(ScreenItemInfo screenItemInfo, String keyword, String chatCode) {
        String sceneCode = null;
        String config = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screenTool_itemIdToAIsceneCode_config", "{}");
        if (StringUtil.isNotBlank(config)) {
            Map<String, String> sceneMap = (Map<String, String>) JsonUtil.parseObject(config).get(screenItemInfo.getScreenItemId().toString());
            sceneCode = sceneMap.get(screenItemInfo.getChatBotPin());
        }
        if (StringUtil.isBlank(sceneCode)) {
            return null;
        }

        JdhChatLlmBaseReqDto reqDto = new JdhChatLlmBaseReqDto();
        reqDto.setPin(screenItemInfo.getPin());
        reqDto.setScene_code(sceneCode);
        reqDto.setChat_code(chatCode);
        reqDto.setKeep_first_round(false);
        //默认用户回复：“已收到你的回答”
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.user, "已收到你的回答"));
        reqDto.getMessage_list().add(new JdhChatLlmMessageDto(JdhChatLlmMessageDto.RoleEnum.assistant, keyword));
        return reqDto;
    }

    private JSONObject buildChat(List<JSONObject> array) {
        JSONObject resultAddChat = new JSONObject();
        resultAddChat.put("msgType", "template2");
        resultAddChat.put("nativeId", "00010208");
        resultAddChat.put("templateData", buildTemplateData(array));
        return resultAddChat;
    }

    private Object buildTemplateData(List<JSONObject> array) {
        Map templateData = new HashMap();
        List<Object> content = new ArrayList<>();
        JSONObject imgObj = null;

        for (JSONObject jsonObject : array) {
            final String key = jsonObject.getString("key");
            final JSONArray value = jsonObject.getJSONArray("value");

            JSONObject jsonObject1 = new JSONObject();
            jsonObject1.put("title", key);

            JSONObject jsonObjectC1 = new JSONObject();
            Integer type = Single_Multi_Map.get(key);
            if (type == null) {
                type = 1;
            }
            jsonObjectC1.put("type", type);
            jsonObject1.put("content", jsonObjectC1);
            if (type == 3) {
                imgObj = jsonObject1;
            } else {
                List<JSONObject> val = new ArrayList<>();
                final List<String> strings = JSON.parseArray(JSON.toJSONString(value), String.class);
                for (String string : strings) {
                    final JSONObject jsonObject2 = new JSONObject();
                    jsonObject2.put("t", string);
                    if (Objects.equals("都没有", string)) {
                        jsonObject2.put("ex", true);
                    }
                    val.add(jsonObject2);
                }
                jsonObjectC1.put("values", val);
                content.add(jsonObject1);
            }
        }
        if (Objects.nonNull(imgObj)) content.add(imgObj);
        Map header = new HashMap();
        header.put("title", "请补充病情信息");
        header.put("subTitle", "补充更多信息，以获取更准确的健康建议");
        templateData.put(ChatbotBizCodeEnum.SELF_CHECK_FLAG.getCode(), 2);
        templateData.put("header", header);
        templateData.put("content", content);
        return templateData;
    }

}

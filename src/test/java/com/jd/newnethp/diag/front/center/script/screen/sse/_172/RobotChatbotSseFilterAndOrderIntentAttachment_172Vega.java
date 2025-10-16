package com.jd.newnethp.diag.front.center.script.screen.sse._172;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description:器械AI医生意图、推荐过滤和排序
 * @date 2025/3/31 13:35
 */
public class RobotChatbotSseFilterAndOrderIntentAttachment_172Vega extends SingletonScript {

    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private JimRedisService jimRedisService;
    /**
     * card_chief中的intent_subcommand映射配置
     */
    private static final Map<String, List<String>> INTENT_ACTION_CODE_MAP = new HashMap<>();
    /**
     * 其他attachmentType的映射
     */
    private static final Map<String, List<String>> OTHER_INTENT_ACTION_CODE_MAP = new HashMap<>();
    /**
     * 根据customBiz中的bizCode配置
     */
    private static final Map<String, List<String>> BIZ_CODE_ACTION_CODE_MAP = new HashMap<>();

    static {
        //意图对应的卡片，type=card_chief
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-商品对比", Arrays.asList("biz_realNutritionCard"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant", Arrays.asList("biz_productCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-效果不佳", Arrays.asList("biz_realNutritionCard"));

        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-肾功能不全者用药（肝肾功能不全者用药）", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-儿童患者用药", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-老年患者用药", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-孕哺用药", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-过敏人群用药", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-蚕豆病", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-其他", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-不良反应-表现", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用药禁忌", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-长期用药安全性", Arrays.asList("biz_nutritionLineCard", "guess_trace_ask"));

        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-不良反应-处理", Arrays.asList("biz_realNutritionCard"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-有效性-效果不佳", Arrays.asList("biz_realNutritionCard"));

        //意图对应的卡片，type=card_chief
        OTHER_INTENT_ACTION_CODE_MAP.put("guess_trace_ask", Collections.singletonList("guess_trace_ask"));
        BIZ_CODE_ACTION_CODE_MAP.put(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode(), Arrays.asList("guess_trace_ask", "biz_productCard"));
        BIZ_CODE_ACTION_CODE_MAP.put(ChatbotBizCodeEnum.SEND_GIFT_TOOL.getCode(), Arrays.asList("guess_trace_ask"));
    }

    private final static String BIZ_COUPON_CARD_NAME = "biz_couponCard";

    //营养方案第一轮
    private final static String CUSTOM_FUNC_ADD_HEALTH_INFO = "add_health_info";
    private final String CUSTOM_FUNC_GIFTSELECT = ChatbotBizCodeEnum.GIFT_SELECT.getCode();
    private final String CUSTOM_FUNC_PERSONAL_NUTRITION_PLAN = ChatbotBizCodeEnum.PERSONAL_NUTRITION_PLAN.getCode();

    /**
     * [
     * {
     * "type": "card_chief",
     * "intent": "product_info_consult",
     * "actionCode": "sku_card",
     * "order": 1,
     * "subcommand": "合理用药-适应症-功效/原理/药理作用",
     * "content": "[]"
     * }
     * ]
     *
     * @param binding
     * @return
     */

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>(32);
        logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run binding={}", JsonUtil.toJSONString(binding));
        try {
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            List<ChatModelStreamingResponse.Attachment> attachmentList = new ArrayList<>();
            if (binding.hasVariable("attachmentList")) {
                attachmentList = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachmentList");
            }
            Map<String, Object> chatKeyWords = new HashMap<>();
            if (binding.hasVariable("chatKeyWords")) {
                chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(attachmentList)) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run attachmentList==>为空");
                return resultMap;
            }
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            // 对传过来的意图按照type去重
            final Map<String, ChatModelStreamingResponse.Attachment> attachmentMap = attachmentList.stream()
                    .collect(Collectors.toMap(
                            ChatModelStreamingResponse.Attachment::getType,
                            attachment -> attachment,
                            (k1, k2) -> k1 //
                    ));

            List<String> otherIntentActionCodeList = new ArrayList<>();
            String bizCode = "";
            JSONObject bizCodeObj = listener.getCustomJsonDataVariable("customBiz", JSONObject.class);
            if (Objects.nonNull(bizCodeObj) && bizCodeObj.containsKey("bizCode")) {
                bizCode = bizCodeObj.getString("bizCode");
            }
            if (StringUtil.isEmpty(bizCode)) {
                bizCode = listener.getCustomJsonDataVariable("bizCode", String.class);
            }
            JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run customBiz:{}", JsonUtil.toJSONString(customBiz));
            List<BusinessAttachment> businessAttachmentList = new ArrayList<>();
            boolean isFinish = false;
            if (CUSTOM_FUNC_GIFTSELECT.equals(bizCode)) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run 怎么挑定制流程");
                List<String> customCardCodes = new ArrayList<>();
                if (Objects.nonNull(chatKeyWords)) {
                    if ("Y".equals(chatKeyWords.get("Proceed"))) {
                        //在流程中时，不出追问
                        if ("N".equals(chatKeyWords.get("LastRound"))) {
                            customCardCodes.add("biz_giftSelectCueCard");
                            customCardCodes.add("biz_productCard");
                            isFinish = true;
                        } else {
                            customCardCodes.add("biz_productCard");
                            customCardCodes.add("guess_trace_ask");
                            isFinish = true;
                        }
                        Integer node = bizCodeObj.getInteger("node");
                        if (Objects.nonNull(node) && node == 1) {
                            customCardCodes.remove("biz_productCard");
                        }
                    } else {
                        customCardCodes.add("guess_trace_ask");
                        isFinish = false;
                    }
                }
                businessAttachmentList.addAll(buildActionCodes(customCardCodes));
            }
//            if (CUSTOM_FUNC_PERSONAL_NUTRITION_PLAN.equals(bizCode)) {
//                if (Objects.nonNull(chatKeyWords)) {
//                    if ("N".equals(chatKeyWords.get("Proceed"))) {
//                        // 不走设置的卡片
//                        customBiz.remove("customCardActionCodeList");
//                    }
//                }
//            }
            // 拦截自定义type卡片
            if (attachmentMap.containsKey(CUSTOM_FUNC_ADD_HEALTH_INFO)) {
                businessAttachmentList.addAll(buildActionCodes(Collections.singletonList("biz_addInformationCard")));
                isFinish = true;
            }
            if (!isFinish && Objects.nonNull(customBiz) && customBiz.containsKey("customCardActionCodeList")) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run 自定义传入actionCode流程");
                List<String> customCardCodes = customBiz.getObject("customCardActionCodeList", new TypeReference<List<String>>() {
                });
                if (Objects.nonNull(customCardCodes) && CollectionUtil.isNotEmpty(customCardCodes)) {
                    businessAttachmentList.addAll(buildActionCodes(customCardCodes));
                    isFinish = true;
                }
            }
            if (!isFinish) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run bizCode流程");
                //如果有bizcode，并且配置中包含key=bizCode的配置，则返回对应的actionCode配置
                if (StringUtil.isNotEmpty(bizCode) && BIZ_CODE_ACTION_CODE_MAP.containsKey(bizCode)) {
                    List<String> bizCodeActionCodeList = BIZ_CODE_ACTION_CODE_MAP.get(bizCode);
                    if (CollectionUtil.isNotEmpty(bizCodeActionCodeList)) {
                        businessAttachmentList.addAll(buildActionCodes(bizCodeActionCodeList));
                        isFinish = true;
                    }
                }
            }
            //如果有意图，并且配置中包含key=subcommand的配置，则返回intent对应的actionCode配置
            if (!isFinish && attachmentMap.containsKey("card_chief")) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run card_chief意图流程");
                ChatModelStreamingResponse.Attachment card_chiefs = attachmentMap.get("card_chief");
                JSONObject jsonObject = (JSONObject) JSON.parseArray(card_chiefs.getContent()).get(0);
                String intent = (String) jsonObject.getJSONArray("intent").get(0);
                String subcommand = jsonObject.getString("subcommand");
                //重写意图，结构打平
                String newIntentWithCommand = intent + "_" + subcommand;
                if (INTENT_ACTION_CODE_MAP.containsKey(newIntentWithCommand) || INTENT_ACTION_CODE_MAP.containsKey(intent)) {
                    isFinish = true;
                    List<String> actionCodes = INTENT_ACTION_CODE_MAP.getOrDefault(newIntentWithCommand, new ArrayList<>());
                    if (CollectionUtils.isEmpty(actionCodes)) {
                        newIntentWithCommand = intent;
                        actionCodes = INTENT_ACTION_CODE_MAP.getOrDefault(newIntentWithCommand, new ArrayList<>());
                    }
                    if (CollectionUtil.isNotEmpty(actionCodes)) {
                        businessAttachmentList.addAll(buildActionCodes(actionCodes));
                    }
                }
                logger.info("Robot4BuildRecommendMaterialVega->card_chief:{}，intent:{},subcommand:{}", JsonUtil.toJSONString(card_chiefs), intent, subcommand);
                if (intent.equals("manual_service")) {
                    logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run manual_service意图流程");
                    List<String> actionCodes = new ArrayList<>();
                    String urlBiz = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                    logger.info("Robot4BuildRecommendMaterialVega->urlBiz:{}", urlBiz);
                    if ("skuDetail".equals(urlBiz)) {
                        actionCodes.add("biz_realNutritionCard");
                    }else {
                        if (subcommand.equals("真人卡片-营养师") || subcommand.equals("真人卡片-人工")) {
                            actionCodes.add("biz_realNutritionCard");
                        }
                    }
                    logger.info("Robot4BuildRecommendMaterialVega->manual_service actionCodes:{}", JsonUtil.toJSONString(actionCodes));
                    businessAttachmentList.addAll(buildActionCodes(actionCodes));
                }
            }
            if (!isFinish) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run 其他type意图流程");
                //如果没有bizCode也没有意图，则遍历其他type附件并返回actionCode配置
                for (Map.Entry<String, ChatModelStreamingResponse.Attachment> attachment : attachmentMap.entrySet()) {
                    String key = attachment.getKey();
                    List<String> actionCodes = OTHER_INTENT_ACTION_CODE_MAP.getOrDefault(key, new ArrayList<>());
                    if (CollectionUtil.isNotEmpty(actionCodes)) {
                        otherIntentActionCodeList.addAll(actionCodes);
                    }
                }
                if (CollectionUtil.isNotEmpty(otherIntentActionCodeList)) {
                    businessAttachmentList.addAll(buildActionCodes(otherIntentActionCodeList));
                }
            }
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(screenItemInfo.getPin(), "robotSessionCoupon", null, true);
            Boolean grayscaleResultBool = pageTouchstoneResult.getGrayscaleResultBool();
            if (!grayscaleResultBool) {
                logger.info("Robot4BuildRecommendMaterialVega->couponSend,该用户不在灰度中，不发送拆盲盒卡片");
            }
            String turnNumKey = RobotRedisKeyUtil.getRobotRecordTurnNum(screenItemInfo.getScreenRecordId().toString(), screenItemInfo.getPin());
            String inc = jimRedisService.get(turnNumKey);
            logger.info("Robot4BuildRecommendMaterialVega->couponSend,pin={},inc={}", screenItemInfo.getPin(), inc);
            if (Objects.equals(inc, "3")) {
                logger.info("Robot4BuildRecommendMaterialVega->couponSend，命中优惠券,pin={}", screenItemInfo.getPin());
                BusinessAttachment couponAttachment = new BusinessAttachment();
                couponAttachment.setOrder(businessAttachmentList.size() + 1);
                couponAttachment.setActionCode(BIZ_COUPON_CARD_NAME);
                businessAttachmentList.add(couponAttachment);
            }
            resultMap.put("attachmentList", distinctData(businessAttachmentList));
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_172Vega.run ex", ex);
        }
        return resultMap;
    }

    private List<BusinessAttachment> buildActionCodes(List<String> actionCodes) {
        List<BusinessAttachment> attachments = new ArrayList<>();
        if (CollectionUtil.isEmpty(actionCodes)) {
            return attachments;
        }
        for (int i = 0; i < actionCodes.size(); i++) {
            BusinessAttachment attachment = new BusinessAttachment();
            attachment.setOrder(i + 1);
            attachment.setActionCode(actionCodes.get(i));
            attachments.add(attachment);
        }
        return attachments;
    }

    private List<BusinessAttachment> distinctData(List<BusinessAttachment> businessAttachments) {
        if (CollectionUtil.isEmpty(businessAttachments)) {
            return new ArrayList<>();
        }
        List<BusinessAttachment> result = new ArrayList<>();
        for (BusinessAttachment businessAttachment : businessAttachments) {
            if (result.stream().anyMatch(r -> r.getActionCode().equals(businessAttachment.getActionCode()))) {
                continue;
            }
            result.add(businessAttachment);
        }
        return result;
    }
}

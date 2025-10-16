package com.jd.newnethp.diag.front.center.script.screen.sse._178;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lijinzhao6
 * @description:器械AI医生意图、推荐过滤和排序
 * @date 2025/3/31 13:35
 */
public class RobotChatbotSseFilterAndOrderIntentAttachment_178Vega extends SingletonScript {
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

    /**
     * 匹配attachmentType，直接返回配置code，不再获取其他配置
     */
    private static final Map<String, List<String>> CUSTOM_ATTACHMENTTYPE_ACTION_CODE_MAP = new HashMap<>();

    static {
        //意图对应的卡片，type=card_chief
        //营养师出人工卡，中医不出
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-商品对比", Arrays.asList("guess_trace_ask"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant", Arrays.asList("biz_productCard", "guess_trace_ask"));

        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-效果不佳", Arrays.asList("biz_realTcmCard"));

        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-不良反应-处理", Arrays.asList("biz_realTcmCard"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-有效性-效果不佳", Arrays.asList("biz_realTcmCard"));

        //意图对应的卡片，type=card_chief
        OTHER_INTENT_ACTION_CODE_MAP.put("guess_trace_ask", Collections.singletonList("guess_trace_ask"));
        BIZ_CODE_ACTION_CODE_MAP.put("tongueImgDetection",Arrays.asList("tongue_img_resultCard","guess_trace_ask"));

        CUSTOM_ATTACHMENTTYPE_ACTION_CODE_MAP.put("qa_add_info",Collections.singletonList("qa_add_infoCard"));
    }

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
        logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega.run binding={}", JsonUtil.toJSONString(binding));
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
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(attachmentList)) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega.run attachmentList==>为空");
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
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega.run customBiz:{}", JsonUtil.toJSONString(customBiz));
            List<BusinessAttachment> businessAttachmentList = new ArrayList<>();
            boolean isFinish = false;
            if (!isFinish) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega.run bizCode流程");
                //如果有bizcode，并且配置中包含key=bizCode的配置，则返回对应的actionCode配置
                if (StringUtil.isNotEmpty(bizCode) && BIZ_CODE_ACTION_CODE_MAP.containsKey(bizCode)) {
                    List<String> bizCodeActionCodeList = BIZ_CODE_ACTION_CODE_MAP.get(bizCode);
                    if (CollectionUtil.isNotEmpty(bizCodeActionCodeList)) {
                        businessAttachmentList.addAll(buildActionCodes(bizCodeActionCodeList));
                        isFinish = true;
                    }
                }
            }
            if(!isFinish) {
                for (Map.Entry<String, ChatModelStreamingResponse.Attachment> attachment : attachmentMap.entrySet()) {
                    String key = attachment.getKey();
                    List<String> actionCodes = CUSTOM_ATTACHMENTTYPE_ACTION_CODE_MAP.getOrDefault(key, new ArrayList<>());
                    if (CollectionUtil.isNotEmpty(actionCodes)) {
                        businessAttachmentList.addAll(buildActionCodes(actionCodes));
                        isFinish = true;
                    }
                }
            }
            //如果有意图，并且配置中包含key=subcommand的配置，则返回intent对应的actionCode配置
            if (!isFinish && attachmentMap.containsKey("card_chief")) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega.run card_chief意图流程");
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
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega->card_chief:{}，intent:{},subcommand:{}", JsonUtil.toJSONString(card_chiefs), intent, subcommand);
                if (intent.equals("manual_service")) {
                    logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega.run manual_service意图流程");
                    List<String> actionCodes = new ArrayList<>();
                    String urlBiz = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
                    logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega->urlBiz:{}", urlBiz);
                    if ("tcmSkuDetail".equals(urlBiz)) {
                        actionCodes.add("biz_realTcmCard");
                    }else {
                        if (subcommand.equals("真人卡片-医生") || subcommand.equals("真人卡片-人工") || subcommand.equals("真人卡片-营养师")) {
                            actionCodes.add("biz_realTcmCard");
                        }
                    }
                    logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega->manual_service actionCodes:{}", JsonUtil.toJSONString(actionCodes));
                    businessAttachmentList.addAll(buildActionCodes(actionCodes));
                }
            }
            if (!isFinish) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega.run 其他type意图流程");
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

            //部分流程不出追问，当前详细问诊非最后一轮不出
            if(chatKeyWords.containsKey("entrance_source") && CollectionUtil.isNotEmpty(businessAttachmentList)) {
                if ("7".equals(chatKeyWords.get("entrance_source").toString())) {
                    if (!chatKeyWords.containsKey("remaining_round") || !"-1".equals(chatKeyWords.get("remaining_round").toString())) {
                        businessAttachmentList = businessAttachmentList.stream().filter(b -> !b.getActionCode().equals("guess_trace_ask")).collect(Collectors.toList());
                    }
                }
            }

            resultMap.put("attachmentList", distinctData(businessAttachmentList));
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega.run ex", ex);
        }
        logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega -> run,resultMap={}", JsonUtil.toJSONString(resultMap));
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
        logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_178Vega -> distinctData,businessAttachments={}", JsonUtil.toJSONString(businessAttachments));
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

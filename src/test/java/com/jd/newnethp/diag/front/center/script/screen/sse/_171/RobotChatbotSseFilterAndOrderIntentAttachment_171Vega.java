package com.jd.newnethp.diag.front.center.script.screen.sse._171;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 171 - 意图过滤和排序-转化为新的可处理的actionCode列表
 */
public class RobotChatbotSseFilterAndOrderIntentAttachment_171Vega extends SingletonScript {


    /**
     * 意图映射
     */
    private static final Map<String, List<String>> INTENT_ACTION_CODE_MAP = new HashMap<>();
    /**
     * 其他attachmentType的映射
     */
    private static final Map<String, List<String>> OTHER_INTENT_ACTION_CODE_MAP = new HashMap<>();

    /**
     * 自定义map
     */
    private static final Map<String, List<String>> CUSTOM_BUSINESS_MAP = new HashMap<>();

    /**
     * 信息补充code
     */
    private static final String additionalInformationAttachment = "additional_information";
    /**
     * 商卡code
     */
    private static final String bizProductCard = "biz_productCard";

    /**
     * 业务actionCode的固定前缀
     */
    private static final String BIZ_ACTION_CODE_PREFIX = "biz_";
    /**
     * 业务自定义的猜你想问code前缀，用于自定义猜你想问或者修改特定猜你想问的场景
     */
    private static final String BIZ_GUESS_CODE_PREFIX = "biz_guess";


    static {


        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-效果不佳", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-症状", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-疾病", Arrays.asList("biz_mini_program_card:1"));

        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-药品", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-营养品", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-医疗器械", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-宠物健康", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-商品对比", Arrays.asList("biz_mini_program_card:1"));

        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用法用量", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-适应症", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-适用人群", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用药禁忌", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-药物相互作用", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-注意事项", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-长期用药安全性", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-不良反应", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-储存方法", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-其他药品信息", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-反弹性", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-多药咨询", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-有效性-效果不佳", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用法用量-剂量频次", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用法用量-疗程", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用法用量-给药时机", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用法用量-给药方法", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用法用量-儿童用药", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-适应症-疾病", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-适应症-功效/原理/药理作用", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-适应症-起效时间/维持时间", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-肝肾功能不全者用药", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-儿童患者用药", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-老年患者用药", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-孕哺用药", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-过敏人群用药", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-蚕豆病", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群-其他", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-注意事项-生活指导", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-不良反应-表现", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-不良反应-处理", Arrays.asList("biz_mini_program_card:1", "biz_at_pharmacist:2"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-储存方法-开封前储存", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-储存方法-开封后储存", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-其他药品信息-成分", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-其他药品信息-性状", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-其他药品信息-中药药性", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-多药咨询-治疗方法比较", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-多药咨询-药品比较", Arrays.asList("biz_mini_program_card:1"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-多药咨询-联合用药", Arrays.asList("biz_mini_program_card:1"));

        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-医生", Arrays.asList("biz_at_real_pharmacist:1"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-药师", Arrays.asList("biz_at_real_pharmacist:1"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-营养师", Arrays.asList("biz_at_real_pharmacist:1"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-人工", Arrays.asList("biz_at_real_pharmacist:1"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-客服", Arrays.asList("biz_at_real_pharmacist:1"));

        INTENT_ACTION_CODE_MAP.put("health_edu_健康科普咨询", Arrays.asList("biz_mini_program_card:1"));

        INTENT_ACTION_CODE_MAP.put("report_parse_报告解读", Arrays.asList("biz_mini_program_card:1"));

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
        logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run binding={}", JsonUtil.toJSONString(binding));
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
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run chatKeyWords={}", JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(attachmentList)) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run attachmentList==>为空");
                return resultMap;
            }


            List<BusinessAttachment> businessAttachmentList = new ArrayList<>();

            // 对传过来的意图按照type去重
            final Map<String, ChatModelStreamingResponse.Attachment> attachmentMap = attachmentList.stream()
                    .collect(Collectors.toMap(
                            ChatModelStreamingResponse.Attachment::getType,
                            attachment -> attachment,
                            (k1, k2) -> k1 //
                    ));

            Map<String, BusinessAttachment> businessAttachmentMap = new HashMap<>();
            List<String> cardChiefCodeList = new ArrayList<>();
            List<String> otherChiefCodeList = new ArrayList<>();

            boolean haveAdditionalInformationAttachment = false;
            for (Map.Entry<String, ChatModelStreamingResponse.Attachment> attachment : attachmentMap.entrySet()) {
                String key = attachment.getKey();
                ChatModelStreamingResponse.Attachment card_chiefs = attachment.getValue();
                List<String> actionCodes;
                BusinessAttachment businessAttachment = new BusinessAttachment();
                businessAttachment.setType(key);
                businessAttachment.setContent(card_chiefs.getContent());
                if (Objects.equals(key, "card_chief")) {
                    //重写意图
                    JSONObject jsonObject = (JSONObject) JSON.parseArray(card_chiefs.getContent()).get(0);
                    String intent = (String) jsonObject.getJSONArray("intent").get(0);
                    String subcommand = jsonObject.getString("subcommand");
                    //重写意图，结构打平
                    String newIntentWithCommand = intent + "_" + subcommand;
                    businessAttachment.setNewIntentWithCommand(newIntentWithCommand);
                    actionCodes = INTENT_ACTION_CODE_MAP.getOrDefault(newIntentWithCommand, new ArrayList<>());
                    if (CollectionUtils.isEmpty(actionCodes)) {
                        newIntentWithCommand = intent;
                        actionCodes = INTENT_ACTION_CODE_MAP.getOrDefault(newIntentWithCommand, new ArrayList<>());
                    }
                    if (CollectionUtil.isNotEmpty(actionCodes)) {
                        cardChiefCodeList.addAll(actionCodes);
                    }
                    businessAttachment.setSubcommand(subcommand);
                    businessAttachment.setIntent(intent);
                    businessAttachmentMap.put("card_chief_key", businessAttachment);
                } else {
                    if (Objects.equals(key, additionalInformationAttachment)) {
                        haveAdditionalInformationAttachment = true;
                    }
                    actionCodes = OTHER_INTENT_ACTION_CODE_MAP.getOrDefault(key, new ArrayList<>());
                    businessAttachmentMap.put(key, businessAttachment);
                    if (CollectionUtil.isNotEmpty(actionCodes)) {
                        otherChiefCodeList.addAll(actionCodes);
                    }
                }
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run businessAttachmentMap={}", JsonUtil.toJSONString(businessAttachmentMap));
            // 这里可以插入一些自定义的映射拦截逻辑，将要执行的codes 设置到cardChiefCodeList上

            // 症状等级：0:轻症， 1. 轻中症，2.重症
            Integer symptom_level = (Integer) chatKeyWords.getOrDefault("symptom_level",null);
            boolean isSevereLevel = Objects.equals(symptom_level,2);
            if (isSevereLevel && !cardChiefCodeList.contains("biz_at_pharmacist:2")) {
                cardChiefCodeList.add("biz_at_pharmacist:2");
            }

            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run cardChiefCodeList={},otherChiefCodeList={}", JsonUtil.toJSONString(cardChiefCodeList), JsonUtil.toJSONString(otherChiefCodeList));
            if (CollectionUtil.isEmpty(cardChiefCodeList) && CollectionUtil.isEmpty(otherChiefCodeList)) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run cardChiefCodeList和otherChiefCodeList==>为空");
                return resultMap;
            }
            List<String> filteredCardChiefCodeList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(cardChiefCodeList)) {
                for (String actionCode : cardChiefCodeList) {
                    String[] parts = actionCode.split(":");
                    String code = parts[0]; // 提取 code 部分
                    if (code.startsWith(BIZ_ACTION_CODE_PREFIX)) {
                        filteredCardChiefCodeList.add(actionCode);
                    } else {
                        List<String> otherCodes = new ArrayList<>();
                        for (String otherChiefCode : otherChiefCodeList) {
                            String[] otherParts = otherChiefCode.split(":");
                            String otherCode = otherParts[0]; // 提取 code 部分
                            otherCodes.add(otherCode);
                        }
                        if (otherCodes.contains(code)) {
                            filteredCardChiefCodeList.add(actionCode);
                        }
                    }
                }
            } else {
                filteredCardChiefCodeList = otherChiefCodeList;
            }
            String bizCode = listener.getCustomJsonDataVariable("bizCode", String.class);
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run bizCode={}", bizCode);
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run filteredCardChiefCodeList={}", JsonUtil.toJSONString(filteredCardChiefCodeList));
            boolean haveHandlerSkuCard = chatKeyWords.containsKey("product_names") || chatKeyWords.containsKey("sku_id_list");
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run haveHandlerSkuCard={},haveAdditionalInformationAttachment={}", haveHandlerSkuCard, haveAdditionalInformationAttachment);
            List<String> bizCodeMappingCodeList = CUSTOM_BUSINESS_MAP.get(bizCode);

            for (String actionCode : filteredCardChiefCodeList) {
                String[] parts = actionCode.split(":");
                String code = parts[0];
                String orderPart = parts[1];
                if (StringUtil.isBlank(orderPart)) {
                    orderPart = "0";
                }
                // 如果是拍照提问的，则只保留猜你想问
                int order = Integer.parseInt(orderPart);
                // 按照自定义code 过滤
                if (CollectionUtil.isNotEmpty(bizCodeMappingCodeList) && !bizCodeMappingCodeList.contains(code)) {
                    continue;
                }
                // 如果 haveHandlerSkuCard 为 false，则过滤掉 code 为 biz_skuCard 的项
                if (!haveHandlerSkuCard && bizProductCard.equals(code)) {
                    continue;
                }
                // 如果 haveAdditionalInformationAttachment 为 true，则只保留 code 为 addInformation 的项
                if (haveAdditionalInformationAttachment && !additionalInformationAttachment.equals(code)) {
                    continue;
                }
                BusinessAttachment businessAttachment = null;
                if (code.startsWith(BIZ_ACTION_CODE_PREFIX)) {
                    businessAttachment = businessAttachmentMap.get("card_chief_key");
                } else if (code.startsWith(BIZ_GUESS_CODE_PREFIX)) {
                    businessAttachment = businessAttachmentMap.get(code.replace(BIZ_ACTION_CODE_PREFIX, ""));
                } else {
                    businessAttachment = businessAttachmentMap.get(code);
                }
                if (Objects.isNull(businessAttachment)) {
                    businessAttachment = new BusinessAttachment();
                }
                BusinessAttachment attachment = new BusinessAttachment();
                attachment.setOrder(order);
                attachment.setActionCode(code);
                attachment.setSubcommand(businessAttachment.getSubcommand());
                attachment.setIntent(businessAttachment.getIntent());
                attachment.setType(businessAttachment.getType());
                attachment.setContent(businessAttachment.getContent());
                attachment.setNewIntentWithCommand(businessAttachment.getNewIntentWithCommand());
                businessAttachmentList.add(attachment);
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run businessAttachmentList={}", JsonUtil.toJSONString(businessAttachmentList));
            // 去重：同一个 code 只保留一个
            businessAttachmentList = businessAttachmentList.stream()
                    .collect(Collectors.toMap(
                            BusinessAttachment::getActionCode,
                            businessAttachment -> businessAttachment,
                            (k1, k2) -> k1
                    ))
                    .values()
                    .stream()
                    .sorted(Comparator.comparingInt(BusinessAttachment::getOrder))
                    .collect(Collectors.toList());
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run finalBusinessAttachmentList={}", JsonUtil.toJSONString(businessAttachmentList));
            resultMap.put("attachmentList", businessAttachmentList);
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_171Vega.run ex", ex);
        }
        return resultMap;
    }


}

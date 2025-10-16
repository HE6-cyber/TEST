package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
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
 * 170 - 意图过滤和排序-转化为新的可处理的actionCode列表
 */
public class RobotChatbotSseFilterAndOrderIntentAttachment_170Vega extends SingletonScript {


    /**
     * 意图映射
     */
    private static final NavigableMap<String, List<String>> INTENT_ACTION_CODE_MAP = new TreeMap<>();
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
    private static final String  additionalInformationAttachment = "additional_information";
    /**
     * 商卡code
     */
    private static final String  bizProductCard = "biz_pharmacistProductCard";

    /**
     * 业务actionCode的固定前缀
     */
    private static final String  BIZ_ACTION_CODE_PREFIX = "biz_";



    static {
        INTENT_ACTION_CODE_MAP.put("product_info_consult",Arrays.asList("card_quote:-1","card_doctor:0","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-多药咨询-联合用药",Arrays.asList("biz_combinationMedicationCard:1","biz_realPeopleCard_model:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-特殊人群",Arrays.asList("card_quote:-1","biz_combinationMedicationCardNew:2","biz_PharmacistLineData:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用药禁忌",Arrays.asList("card_quote:-1","biz_combinationMedicationCardNew:2","biz_PharmacistLineData:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-药物相互作用",Arrays.asList("card_quote:-1","biz_combinationMedicationCardNew:2","biz_PharmacistLineData:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-不良反应",Arrays.asList("card_quote:-1","biz_combinationMedicationCardNew:2","biz_PharmacistLineData:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-长期用药安全性",Arrays.asList("card_quote:-1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-反弹性",Arrays.asList("card_quote:-1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-用法用量",Arrays.asList("biz_custom_choose_help_guide:-1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","biz_custom_guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-适应症",Arrays.asList("biz_custom_choose_help_guide:-1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","biz_custom_guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-适用人群",Arrays.asList("biz_custom_choose_help_guide:-1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","biz_custom_guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-注意事项",Arrays.asList("biz_custom_choose_help_guide:-1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","biz_custom_guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-储存方法",Arrays.asList("biz_custom_choose_help_guide:-1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","biz_custom_guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-其他药品信息",Arrays.asList("biz_custom_choose_help_guide:-1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","biz_custom_guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-多药咨询",Arrays.asList("biz_custom_choose_help_guide:-1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","biz_custom_guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药-有效性",Arrays.asList("biz_custom_choose_help_guide:-1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","biz_custom_guess_trace_ask:999"));

        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-药师",Arrays.asList("biz_realPeopleCard:1"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-医生",Arrays.asList("biz_realPeopleCard:1"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-人工",Arrays.asList("biz_realPeopleCard_model:3"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-客服",Arrays.asList("biz_realPeopleCard_model:3"));

        INTENT_ACTION_CODE_MAP.put("report_parse_报告解读",Arrays.asList("biz_pharmacistProductCard:1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));

        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-症状",Arrays.asList("card_quote:-1","additional_information:0","biz_pharmacistProductCard:1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult",Arrays.asList("card_quote:-1","biz_pharmacistProductCard:1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-疾病",Arrays.asList("card_quote:-1","biz_pharmacistProductCard:1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询",Arrays.asList("card_quote:-1","biz_pharmacistProductCard:1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));

        INTENT_ACTION_CODE_MAP.put("diagnosis_assistant_导诊",Arrays.asList("biz_pharmacistProductCard:1","biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","biz_custom_guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant",Arrays.asList("biz_pharmacistProductCard:1","biz_combinationMedicationCardNew:2","biz_custom_choose_help_guide:2","biz_realPeopleCard_model:3","biz_custom_guess_trace_ask:999"));

        INTENT_ACTION_CODE_MAP.put("health_edu_健康科普咨询",Arrays.asList("biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("service_consult_客服服务",Arrays.asList("biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("small_talk_其他",Arrays.asList("biz_combinationMedicationCardNew:2","biz_realPeopleCard_model:3","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("psychological_counseling_心理健康",Arrays.asList("biz_realPeopleCard_model:3","guess_trace_ask:999"));

    }

    static {
        // 猜你想问
        OTHER_INTENT_ACTION_CODE_MAP.put("guess_trace_ask", Arrays.asList("guess_trace_ask:999"));
        // 信息采集
        OTHER_INTENT_ACTION_CODE_MAP.put("additional_information", Arrays.asList("additional_information:0"));
        // 说明书
        OTHER_INTENT_ACTION_CODE_MAP.put("card_quote",Arrays.asList("card_quote:-1"));
        // 高危药品医生卡
        OTHER_INTENT_ACTION_CODE_MAP.put("card_doctor",Arrays.asList("card_doctor:0"));
        OTHER_INTENT_ACTION_CODE_MAP.put("rational_use_info",Arrays.asList("biz_combinationMedicationCardNew:2"));
        OTHER_INTENT_ACTION_CODE_MAP.put("add_disease_info",Arrays.asList("biz_combinationMedicationCardNew:2"));
        OTHER_INTENT_ACTION_CODE_MAP.put("real_person_info",Arrays.asList("biz_realPeopleCard_model:3"));
    }

    static {
        CUSTOM_BUSINESS_MAP.put(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode(),Arrays.asList("guess_trace_ask","biz_pharmacistProductCard","biz_productCard"));
    }





    /**
     * [
     *     {
     *         "type": "card_chief",
     *         "intent": "product_info_consult",
     *         "actionCode": "sku_card",
     *         "order": 1,
     *         "subcommand": "合理用药-适应症-功效/原理/药理作用",
     *         "content": "[]"
     *     }
     * ]
     * @param binding
     * @return
     */

    @Override
    public Object run(Binding binding) {
        Map<String,Object>  resultMap = new HashMap<>(32);
        logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run binding={}", JsonUtil.toJSONString(binding));
        try {
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            List<ChatModelStreamingResponse.Attachment> attachmentList = new ArrayList<>();
            if (binding.hasVariable("attachmentList")) {
                attachmentList = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachmentList");
            }
            Map<String, Object> chatKeyWords = new HashMap<>();
            String remaining_round_String = null;
            if (binding.hasVariable("chatKeyWords")) {
                chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run chatKeyWords={}",JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(attachmentList)){
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run attachmentList==>为空");
                return resultMap;
            }


            List<BusinessAttachment>  businessAttachmentList =new ArrayList<>();

            // 对传过来的意图按照type去重
            final  Map<String, ChatModelStreamingResponse.Attachment> attachmentMap = attachmentList.stream()
                    .collect(Collectors.toMap(
                            ChatModelStreamingResponse.Attachment::getType,
                            attachment -> attachment,
                            (k1, k2) -> k1 //
                    ));

            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega-->run end, attachmentMap={}", JsonUtil.toJSONString(attachmentMap));

            Map<String,BusinessAttachment>  businessAttachmentMap =new HashMap<>();
            List<String>  cardChiefCodeList = new ArrayList<>();
            List<String>  otherChiefCodeList =new ArrayList<>();

            boolean haveAdditionalInformationAttachment = false;
            for (Map.Entry<String, ChatModelStreamingResponse.Attachment> attachment : attachmentMap.entrySet()) {
                String key = attachment.getKey();
                ChatModelStreamingResponse.Attachment card_chiefs = attachment.getValue();
                List<String> actionCodes;
                BusinessAttachment businessAttachment =new BusinessAttachment();
                businessAttachment.setType(key);
                businessAttachment.setContent(card_chiefs.getContent());
                if (Objects.equals(key,"card_chief")){
                    //重写意图
                    JSONObject jsonObject = (JSONObject) JSON.parseArray(card_chiefs.getContent()).get(0);
                    if(jsonObject.containsKey("remaining_round")){
                        //获取轮次
                        remaining_round_String = (String)jsonObject.getJSONArray("remaining_round").get(0);
                    }
                    String intent = (String) jsonObject.getJSONArray("intent").get(0);
                    String subcommand = jsonObject.getString("subcommand");
                    //重写意图，结构打平
                    String newIntentWithCommand = intent + "_" + subcommand;
                    businessAttachment.setNewIntentWithCommand(newIntentWithCommand);
                    actionCodes = INTENT_ACTION_CODE_MAP.getOrDefault(newIntentWithCommand,new ArrayList<>());
                    if (CollectionUtils.isEmpty(actionCodes)){
                        actionCodes = getValuesForPrefix(newIntentWithCommand);
                        if (CollectionUtil.isEmpty(actionCodes)){
                            newIntentWithCommand = intent;
                            actionCodes = INTENT_ACTION_CODE_MAP.getOrDefault(newIntentWithCommand,new ArrayList<>());
                        }
                    }
                    if (CollectionUtil.isNotEmpty(actionCodes)){
                        cardChiefCodeList.addAll(actionCodes);
                    }
                    businessAttachment.setSubcommand(subcommand);
                    businessAttachment.setIntent(intent);
                    businessAttachmentMap.put("card_chief_key",businessAttachment);
                }else {
                    // 算法返回的首意图可能在首token之后，所以需要在这里判断下是否在listener里面已经放过首意图，如果没有放过首意图，需要在这里放一下
                    if (Objects.equals(key,"single_intent")){
                        Map singleIntentChatKeyWords = listener.getVariable("singleIntentChatKeyWords", Map.class);
                        if (MapUtil.isEmpty(singleIntentChatKeyWords)){
                            Map<String,Object> singleIntentMap =new HashMap<>();
                            JSONObject jsonObject = (JSONObject) JSON.parseArray(card_chiefs.getContent()).get(0);
                            if (jsonObject.containsKey("patient_id")){
                                final JSONArray patient_ids = jsonObject.getJSONArray("patient_id");
                                if (CollectionUtil.isNotEmpty(patient_ids)) {
                                    singleIntentMap.put("patient_id", patient_ids);
                                }
                            }
                            final JSONArray intentArray = jsonObject.getJSONArray("intent");
                            if (CollectionUtil.isNotEmpty(intentArray)) {
                                String intent = (String) intentArray.get(0);
                                singleIntentMap.put("intent_key",intent);
                                String subcommand = jsonObject.getString("subcommand");
                                singleIntentMap.put("subcommand_key",subcommand);
                            }
                            if (!CollectionUtils.isEmpty(singleIntentMap)){
                                listener.putVariable("singleIntentChatKeyWords",singleIntentMap);
                            }
                        }
                    }
                    if (Objects.equals(key,additionalInformationAttachment)){
                        haveAdditionalInformationAttachment =true;
                    }
                    actionCodes = OTHER_INTENT_ACTION_CODE_MAP.getOrDefault(key, new ArrayList<>());
                    businessAttachmentMap.put(key,businessAttachment);
                    if (CollectionUtil.isNotEmpty(actionCodes)){
                        otherChiefCodeList.addAll(actionCodes);
                    }
                }
                if (Objects.equals(key, "rational_use_info")){
                    JSONArray rational_use_info = JSON.parseArray(attachment.getValue().getContent());
                    if (CollectionUtil.isNotEmpty(rational_use_info)) {
                        chatKeyWords.put("rational_use_info", rational_use_info);
                        JSONObject jsonObject = (JSONObject)rational_use_info.get(0);
                        if(jsonObject.containsKey("remaining_round")){
                            //获取轮次
                            remaining_round_String = (String)jsonObject.getJSONArray("remaining_round").get(0);
                        }
                    }
                }
                if (Objects.equals(key, "real_person_info")){
                    JSONArray real_person_info = JSON.parseArray(attachment.getValue().getContent());
                    if (CollectionUtil.isNotEmpty(real_person_info)) {
                        chatKeyWords.put("real_person_info", real_person_info);
                    }
                }
                if (Objects.equals(key, "add_disease_info")){
                    JSONArray real_person_info = JSON.parseArray(attachment.getValue().getContent());
                    if (CollectionUtil.isNotEmpty(real_person_info)) {
                        chatKeyWords.put("add_disease_info", real_person_info);
                    }
                }
            }
            String  detailedQaStatus = (String) chatKeyWords.getOrDefault("detailed_qa_status", null);
            //有轮次通过轮次判断状态
            if(StringUtil.isNumeric(remaining_round_String)) {
                Integer remaining_round = Integer.parseInt(remaining_round_String);
                if(remaining_round<=0){
                    detailedQaStatus = "end";
                }
            }
            // 防止死循环，用户主动点击的，都强制结束
            if (Objects.equals(detailedQaStatus,"stop")){
                detailedQaStatus = "end";
            }
            if (Objects.equals(detailedQaStatus,"-1")){
                detailedQaStatus = null;
            }
            chatKeyWords.put("detailedAaStatus",detailedQaStatus);

            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run businessAttachmentMap={},chatKeyWords={}",JsonUtil.toJSONString(businessAttachmentMap),JsonUtil.toJSONString(chatKeyWords));
            // 这里可以插入一些自定义的映射拦截逻辑，将要执行的codes 设置到cardChiefCodeList上

            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run cardChiefCodeList={},otherChiefCodeList={}",JsonUtil.toJSONString(cardChiefCodeList),JsonUtil.toJSONString(otherChiefCodeList));
            if (CollectionUtil.isEmpty(cardChiefCodeList) && CollectionUtil.isEmpty(otherChiefCodeList)){
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run cardChiefCodeList和otherChiefCodeList==>为空");
                return resultMap;
            }
            List<String> filteredCardChiefCodeList =new ArrayList<>();
            if (CollectionUtil.isNotEmpty(cardChiefCodeList)){
                for (String actionCode : cardChiefCodeList) {
                    String[] parts = actionCode.split(":");
                    String code = parts[0]; // 提取 code 部分
                    if (code.startsWith(BIZ_ACTION_CODE_PREFIX)){
                        filteredCardChiefCodeList.add(actionCode);
                    }else {
                        List<String>  otherCodes =new ArrayList<>();
                        for (String otherChiefCode : otherChiefCodeList) {
                            String[] otherParts = otherChiefCode.split(":");
                            String   otherCode = otherParts[0]; // 提取 code 部分
                            otherCodes.add(otherCode);
                        }
                        if (otherCodes.contains(code)){
                            filteredCardChiefCodeList.add(actionCode);
                        }
                    }
                }
            }else {
                filteredCardChiefCodeList = otherChiefCodeList;
            }
            String  bizCode = listener.getCustomJsonDataVariable("bizCode",String.class);
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run bizCode={}",bizCode);
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run filteredCardChiefCodeList={}",JsonUtil.toJSONString(filteredCardChiefCodeList));
            boolean  haveHandlerSkuCard = chatKeyWords.containsKey("product_names") || chatKeyWords.containsKey("sku_id_list");
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run haveHandlerSkuCard={},haveAdditionalInformationAttachment={}",haveHandlerSkuCard,haveAdditionalInformationAttachment);
            List<String>  bizCodeMappingCodeList = CUSTOM_BUSINESS_MAP.get(bizCode);

            for (String actionCode : filteredCardChiefCodeList) {
                String[] parts = actionCode.split(":");
                String code = parts[0];
                String orderPart = parts[1];
                if (StringUtil.isBlank(orderPart)){
                    orderPart = "0";
                }
                // 如果是拍照提问的，则只保留猜你想问
                int order = Integer.parseInt(orderPart);
                // 按照自定义code 过滤
                if (CollectionUtil.isNotEmpty(bizCodeMappingCodeList)&&!bizCodeMappingCodeList.contains(code)) {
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
                BusinessAttachment businessAttachment =null;
                if (code.startsWith(BIZ_ACTION_CODE_PREFIX)){
                    businessAttachment = businessAttachmentMap.get("card_chief_key");
                }else {
                    businessAttachment = businessAttachmentMap.get(code);
                }
                if (Objects.isNull(businessAttachment)){
                    businessAttachment =new BusinessAttachment();
                }
                BusinessAttachment attachment  =new BusinessAttachment();
                attachment.setOrder(order);
                attachment.setActionCode(code);
                attachment.setSubcommand(businessAttachment.getSubcommand());
                attachment.setIntent(businessAttachment.getIntent());
                attachment.setType(businessAttachment.getType());
                attachment.setContent(businessAttachment.getContent());
                attachment.setNewIntentWithCommand(businessAttachment.getNewIntentWithCommand());
                businessAttachmentList.add(attachment);
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run businessAttachmentList={}",JsonUtil.toJSONString(businessAttachmentList));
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
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run finalBusinessAttachmentList={}",JsonUtil.toJSONString(businessAttachmentList));

            resultMap.put("attachmentList",businessAttachmentList);
        }catch (Throwable ex){
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_170Vega.run ex",ex);
        }
        return resultMap;
    }



    public static List<String> getValuesForPrefix(String prefix) {
        // 获取小于或等于 prefix 的最大键
        String longestMatch = null;

        // 遍历所有键，寻找最长的前缀匹配
        for (String key : INTENT_ACTION_CODE_MAP.keySet()) {
            if (prefix.startsWith(key)) {
                if (longestMatch == null || key.length() > longestMatch.length()) {
                    longestMatch = key;
                }
            }
        }

        if (longestMatch != null) {
            return INTENT_ACTION_CODE_MAP.get(longestMatch);
        }

        return Collections.emptyList();
    }



}

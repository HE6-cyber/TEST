package com.jd.newnethp.diag.front.center.script.screen.sse._177;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 177 - 意图过滤和排序-转化为新的可处理的actionCode列表
 */
public class RobotChatbotSseFilterAndOrderIntentAttachment_177Vega extends SingletonScript {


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
    private static final String  additionalInformationAttachment = "additional_information";
    /**
     * 商卡code
     */
    private static final String  bizProductCard = "biz_productCard";

    /**
     * 业务actionCode的固定前缀
     */
    private static final String  BIZ_ACTION_CODE_PREFIX = "biz_";
    /**
     * 业务自定义的猜你想问code前缀，用于自定义猜你想问或者修改特定猜你想问的场景
     */
    private static final String  BIZ_GUESS_CODE_PREFIX = "biz_guess";
    /**
     * 商卡的code
     */
    private static final List<String>  product_card_list =Arrays.asList("biz_productCard","biz_featuredProductCard");





    static {
        INTENT_ACTION_CODE_MAP.put("product_info_consult",Arrays.asList("card_quote:-1","biz_productCard:2","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("product_info_consult_合理用药",Arrays.asList("card_quote:-1","biz_productCard:2","guess_trace_ask:999"));

        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-药师",Arrays.asList("biz_realPeopleCard:1"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-营养师",Arrays.asList("biz_realPeopleCard:1"));
        INTENT_ACTION_CODE_MAP.put("report_parse_报告解读",Arrays.asList("biz_productCard:1","guess_trace_ask:999"));

        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-症状",Arrays.asList("card_quote:-1","additional_information:0","biz_featuredDoctorQACard:1","biz_doctorCard:8","biz_productCard:9","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult",Arrays.asList("card_quote:-1","biz_doctorCard:1","biz_productCard:2","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-疾病",Arrays.asList("card_quote:-1","biz_featuredDoctorQACard:1","biz_featuredProductCard:2","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询",Arrays.asList("card_quote:-1","biz_productCard:2","guess_trace_ask:999"));


        INTENT_ACTION_CODE_MAP.put("diagnosis_assistant_导诊",Arrays.asList("card_quote:1"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购",Arrays.asList("biz_productCard:1","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-药品",Arrays.asList("biz_productCard:1","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-营养品",Arrays.asList("biz_productCard:1","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-医疗器械",Arrays.asList("biz_productCard:1","guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("health_edu_健康科普咨询",Arrays.asList("biz_productCard:1","biz_postImage:2","guess_trace_ask:999"));

    }

    static {
        // 猜你想问
        OTHER_INTENT_ACTION_CODE_MAP.put("guess_trace_ask", Arrays.asList("guess_trace_ask:999"));
        // 信息采集
        OTHER_INTENT_ACTION_CODE_MAP.put("additional_information", Arrays.asList("additional_information:0"));
        // 说明书
        OTHER_INTENT_ACTION_CODE_MAP.put("card_quote",Arrays.asList("card_quote:-1"));
        // 详细问诊的信息采集
        OTHER_INTENT_ACTION_CODE_MAP.put("qa_add_info",Collections.singletonList("qa_add_info:1"));
        // 就医规划
        OTHER_INTENT_ACTION_CODE_MAP.put("medical_planning",Arrays.asList("medical_planning:1"));
        OTHER_INTENT_ACTION_CODE_MAP.put("medicine_recommend_reasons",Arrays.asList("medicine_recommend_reasons:1"));

    }

    static {
        CUSTOM_BUSINESS_MAP.put(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode(),Arrays.asList("guess_trace_ask:999","biz_productCard:1"));
        CUSTOM_BUSINESS_MAP.put("detailed_qa_end_biz",Arrays.asList("biz_exitDetailedQaCustomBizDataBiz:-1","biz_detailedQaProcessInfoCustomBiz:0","biz_featuredDoctorQACard:1","biz_doctorCard:12","biz_featuredProductCard:18","biz_exitDetailedQaCard:20","biz_detailedQaInfoMonitor:32","biz_detailedQaEvaluationCard:999"));
        CUSTOM_BUSINESS_MAP.put("detailed_qa_running_biz",Arrays.asList("qa_add_info:1","biz_detailedQaProcessInfoCustomBiz:22","biz_detailedQaInfoMonitor:44"));

        CUSTOM_BUSINESS_MAP.put("detailed_medical_planning_end_biz",Arrays.asList("biz_loading_planning_cards:2","medicine_recommend_reasons:3","biz_planning_cards:99"));
        CUSTOM_BUSINESS_MAP.put("detailed_medical_planning_running_biz",Arrays.asList("medical_planning:1"));

    }


    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;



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
        logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run binding={}", JsonUtil.toJSONString(binding));
        ChatBotDetailQaInfo chatBotDetailQaInfo = null;
        Map<String,Object>  resultMap = new HashMap<>(32);
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        Map<String, Object> chatKeyWords = new HashMap<>();
        String remaining_round_String = null;
        try {
            List<ChatModelStreamingResponse.Attachment> attachmentList = new ArrayList<>();
            if (binding.hasVariable("attachmentList")) {
                attachmentList = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachmentList");
            }

            if (binding.hasVariable("chatKeyWords")) {
                chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run chatKeyWords={}",JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(attachmentList)){
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run attachmentList==>为空");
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
                    String intent = (String) jsonObject.getJSONArray("intent").get(0);
                    String subcommand = jsonObject.getString("subcommand");
                    if(jsonObject.containsKey("remaining_round")){
                        //获取轮次
                        remaining_round_String = (String)jsonObject.getJSONArray("remaining_round").get(0);
                    }

                    chatKeyWords.put("intent",intent);
                    chatKeyWords.put("subcommand",subcommand);
                    //重写意图，结构打平
                    String newIntentWithCommand = intent + "_" + subcommand;
                    businessAttachment.setNewIntentWithCommand(newIntentWithCommand);
                    actionCodes = INTENT_ACTION_CODE_MAP.getOrDefault(newIntentWithCommand,new ArrayList<>());
                    if (CollectionUtils.isEmpty(actionCodes)){
                        actionCodes = INTENT_ACTION_CODE_MAP.getOrDefault(intent,new ArrayList<>());
                    }
                    if (CollectionUtil.isNotEmpty(actionCodes)){
                        cardChiefCodeList.addAll(actionCodes);
                    }
                    businessAttachment.setSubcommand(subcommand);
                    businessAttachment.setIntent(intent);
                    businessAttachmentMap.put("card_chief_key",businessAttachment);
                } else if(Objects.equals(key,"medical_planning")){
                    JSONObject jsonObject = (JSONObject) JSON.parseArray(card_chiefs.getContent()).get(0);
                    if(jsonObject.containsKey("remaining_round")){
                        //获取轮次
                        remaining_round_String = (String)jsonObject.getJSONArray("remaining_round").get(0);
                    }
                    actionCodes = OTHER_INTENT_ACTION_CODE_MAP.getOrDefault(key, new ArrayList<>());
                    businessAttachmentMap.put(key,businessAttachment);
                    if (CollectionUtil.isNotEmpty(actionCodes)){
                        otherChiefCodeList.addAll(actionCodes);
                    }
                } else {
                    if (Objects.equals(key,additionalInformationAttachment)){
                        haveAdditionalInformationAttachment =true;
                    }
                    actionCodes = OTHER_INTENT_ACTION_CODE_MAP.getOrDefault(key, new ArrayList<>());
                    businessAttachmentMap.put(key,businessAttachment);
                    if (CollectionUtil.isNotEmpty(actionCodes)){
                        otherChiefCodeList.addAll(actionCodes);
                    }
                }
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run businessAttachmentMap={}",JsonUtil.toJSONString(businessAttachmentMap));
            // 这里可以插入一些自定义的映射拦截逻辑，将要执行的codes 设置到cardChiefCodeList上
            // 详细问诊处理
            String userPin = listener.getScreenItemInfo().getPin();
            Long screenRecordId = listener.getScreenItemInfo().getScreenRecordId();


            String  detailedQaStatus = (String) chatKeyWords.getOrDefault("detailed_qa_status", null);
            //有轮次通过轮次判断状态
            if(StringUtil.isNumeric(remaining_round_String)) {
                Integer remaining_round = Integer.parseInt(remaining_round_String);
                String intent = chatKeyWords.get("intent").toString();
                String subcommand =  chatKeyWords.get("subcommand").toString();
                //重写意图，结构打平
                String newIntentWithCommand = intent + "_" + subcommand;
                if("diagnosis_assistant_导诊".equals(newIntentWithCommand)){
                    //导诊的轮次是0就强制结束
                    if(remaining_round<=0){
                        detailedQaStatus = "end";
                    }
                }
            }
            chatKeyWords.put("detailedAaStatus",detailedQaStatus);
            // 防止死循环，用户主动点击的，都强制结束
            if (Objects.equals(detailedQaStatus,"stop")){
                detailedQaStatus = "end";
            }
            if (Objects.equals(detailedQaStatus,"-1")){
                detailedQaStatus = null;
            }

            chatBotDetailQaInfo = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecordId);
            if (StringUtil.isBlank(detailedQaStatus) ){
                if (Objects.nonNull(chatBotDetailQaInfo)){
                    detailedQaStatus = chatBotDetailQaInfo.getDetailedAaStatus();
                }
            }

            String  bizCode = listener.getCustomJsonDataVariable("bizCode",String.class);

            // 强制转biz的逻辑
            if (StringUtil.isNotBlank(detailedQaStatus)){
                BusinessAttachment attachment =  businessAttachmentMap.get("card_chief_key");
                if (Objects.nonNull(attachment)){
                    String newIntentWithCommand = attachment.getNewIntentWithCommand();
                    switch (newIntentWithCommand){
                        case "diagnosis_assistant_导诊":
//                        case "symptom_consult_问诊咨询-其他":
                            if (Objects.equals(detailedQaStatus,"end")){
                                bizCode ="detailed_medical_planning_end_biz";
                            }else {
                                bizCode ="detailed_medical_planning_running_biz";
                            }
                            break;
                        case "manual_service_真人卡片-营养师":
                        case "manual_service_真人卡片-药师":
                        case "manual_service_真人卡片-医生":
                            break;
                        default:
                            if (Objects.equals(detailedQaStatus, "end")) {
                                bizCode = "detailed_qa_end_biz";
                            } else {
                                bizCode = "detailed_qa_running_biz";
                            }
                    }
                }
            }
            

            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run bizCode={}",bizCode);
            List<String>  bizCodeMappingActionCodeList = CUSTOM_BUSINESS_MAP.get(bizCode);
            if (CollectionUtil.isNotEmpty(bizCodeMappingActionCodeList)){
                haveAdditionalInformationAttachment =false;
                cardChiefCodeList = bizCodeMappingActionCodeList;
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run cardChiefCodeList={},otherChiefCodeList={}",JsonUtil.toJSONString(cardChiefCodeList),JsonUtil.toJSONString(otherChiefCodeList));
            if (CollectionUtil.isEmpty(cardChiefCodeList) && CollectionUtil.isEmpty(otherChiefCodeList)){
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run cardChiefCodeList和otherChiefCodeList==>为空");
                return resultMap;
            }
            // 缓存处理
            processDetailedQaInfo(chatBotDetailQaInfo,listener,chatKeyWords);
            if (Objects.nonNull(chatBotDetailQaInfo)){
                listener.putVariable("chatBotDetailQaInfo",chatBotDetailQaInfo);
            }

            List<String> filteredCardChiefCodeList =new ArrayList<>();
            if (CollectionUtil.isNotEmpty(cardChiefCodeList)){
                for (String actionCode : cardChiefCodeList) {
                    String[] parts = actionCode.split(":");
                    String code = parts[0]; // 提取 code 部分
                    if (code.startsWith(BIZ_ACTION_CODE_PREFIX) || Objects.equals("qa_add_info", code)){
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
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run filteredCardChiefCodeList={}",JsonUtil.toJSONString(filteredCardChiefCodeList));
            boolean  haveHandlerSkuCard = chatKeyWords.containsKey("product_names") || chatKeyWords.containsKey("sku_id_list");
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run haveHandlerSkuCard={},haveAdditionalInformationAttachment={}",haveHandlerSkuCard,haveAdditionalInformationAttachment);
            // 症状等级：0:轻症， 1. 轻中症，2.重症
            Integer symptom_level = (Integer) chatKeyWords.getOrDefault("symptom_level",null);
            boolean isSevereLevel = Objects.equals(symptom_level,2);

            for (String actionCode : filteredCardChiefCodeList) {
                String[] parts = actionCode.split(":");
                String code = parts[0];
                String orderPart = parts[1];
                if (StringUtil.isBlank(orderPart)){
                    orderPart = "0";
                }
                // 如果是拍照提问的，则只保留猜你想问
                int order = Integer.parseInt(orderPart);
                // 如果是重症，则过滤掉商卡
                if (isSevereLevel && product_card_list.contains(code)){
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
                }else if (code.startsWith(BIZ_GUESS_CODE_PREFIX)){
                    businessAttachment = businessAttachmentMap.get(code.replace(BIZ_ACTION_CODE_PREFIX,""));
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
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run businessAttachmentList={}",JsonUtil.toJSONString(businessAttachmentList));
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
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run finalBusinessAttachmentList={}",JsonUtil.toJSONString(businessAttachmentList));

            resultMap.put("attachmentList",businessAttachmentList);
        }catch (Throwable ex){
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run ex",ex);
        }finally {
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.run finished");
        }
        return resultMap;
    }


    /**
     * 处理详细问诊
     * @param listener
     * @param chatKeyWords
     * @return
     */
    private void processDetailedQaInfo(ChatBotDetailQaInfo chatBotDetailQaInfo,ChatbotStreamEventSourceListener listener, Map<String, Object> chatKeyWords) {
        try {
            String userPin = listener.getScreenItemInfo().getPin();
            Long screenRecordId = listener.getScreenItemInfo().getScreenRecordId();

            if (Objects.nonNull(chatBotDetailQaInfo)){
                chatBotDetailQaInfo.setCurrentRounds(chatBotDetailQaInfo.getCurrentRounds()+1);
                String  detailedQaStatus = (String) chatKeyWords.getOrDefault("detailed_qa_status", null);
                if (Objects.equals(detailedQaStatus,"-1")){
                    return;
                }
                if (Objects.equals(detailedQaStatus,"start")){
                    detailedQaStatus =null;
                }
                Object  remainingRound= chatKeyWords.getOrDefault("remaining_round", null);
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.remainingRound=>{}",remainingRound);
                if (Objects.isNull(detailedQaStatus)){
                    detailedQaStatus =chatBotDetailQaInfo.getDetailedAaStatus();
                    if (Objects.equals(detailedQaStatus,"stop")){
                        detailedQaStatus = "end";
                    }
                }
                Integer remainingRounds = null;
                try {
                    if (Objects.isNull(remainingRound)){
                        remainingRounds = chatBotDetailQaInfo.getRemainingRound();
                        if (remainingRounds != null) {
                            remainingRounds = Math.max(remainingRounds - 1, 1); // 确保最小值为 1
                        }
                    }else {
                        remainingRounds = Math.max(Integer.parseInt(remainingRound.toString()), 1);
                    }
                }catch (Throwable ex){
                    logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.processDetailedQaInfo ex",ex);
                }
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega remainingRounds={}",remainingRounds);
                // 结束后强制修改成-1
                if (Objects.equals(detailedQaStatus,"end")){
                    detailedQaStatus ="-1";
                }
                chatBotDetailQaInfo.setDetailedAaStatus(detailedQaStatus);
                chatBotDetailQaInfo.setRemainingRound(remainingRounds);
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.processDetailedQaInfo={}",JsonUtil.toJSONString(chatBotDetailQaInfo));
                robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecordId,chatBotDetailQaInfo);

            }
        }catch (Throwable ex){
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_177Vega.processDetailedQaInfo ex");
        }

    }


}

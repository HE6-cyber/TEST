package com.jd.newnethp.diag.front.center.script.screen.sse._174;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.robot.ChatbotBizCodeEnum;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.component.AiChatMemoryServiceClientComponent;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotSseQuery2MsgParamObjUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.application.front.dto.memory.AddChatMessageParamDTO;
import com.jdh.application.front.dto.memory.ChatMessageDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * 174 - 意图过滤和排序-转化为新的可处理的actionCode列表
 */
public class RobotChatbotSseFilterAndOrderIntentAttachment_174Vega extends SingletonScript {


    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Autowired
    private AiChatMemoryServiceClientComponent  aiChatMemoryServiceClientComponent;
    @Resource
    private ExecutorService aiStreamChatTTLThreadPoolTaskExecutor;

    @Autowired
    private VegaService vegaService;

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
    /**
     * 商卡的code
     */
    private static final List<String> product_card_list = Arrays.asList("biz_productCard", "biz_featuredProductCard");


    static {
        INTENT_ACTION_CODE_MAP.put("product_info_consult", Arrays.asList("card_quote:-1", "biz_productCard:2", "guess_trace_ask:999"));

        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-药师", Arrays.asList("biz_realPeopleCard:1"));
        INTENT_ACTION_CODE_MAP.put("manual_service_真人卡片-营养师", Arrays.asList("biz_realPeopleCard:1"));
        INTENT_ACTION_CODE_MAP.put("report_parse_报告解读", Arrays.asList("biz_productCard:1", "guess_trace_ask:999"));

        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-症状", Arrays.asList("card_quote:-1", "additional_information:0", "biz_featuredDoctorQACard:1", "biz_doctorCard:8", "biz_productCard:9", "guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult", Arrays.asList("card_quote:-1", "biz_doctorCard:1", "biz_productCard:2", "guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询-疾病", Arrays.asList("card_quote:-1", "biz_featuredDoctorQACard:1", "biz_featuredProductCard:2", "guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("symptom_consult_问诊咨询", Arrays.asList("card_quote:-1", "biz_productCard:2", "guess_trace_ask:999"));


        INTENT_ACTION_CODE_MAP.put("diagnosis_assistant_导诊", Arrays.asList("biz_patientSelectCard:1"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购", Arrays.asList("biz_productCard:1", "guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-药品", Arrays.asList("biz_productCard:1", "guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-营养品", Arrays.asList("biz_productCard:1", "guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("shop_assistant_导购-医疗器械", Arrays.asList("biz_productCard:1", "guess_trace_ask:999"));
        INTENT_ACTION_CODE_MAP.put("health_edu_健康科普咨询", Arrays.asList("biz_productCard:1", "guess_trace_ask:999"));


    }

    static {
        // 猜你想问
        OTHER_INTENT_ACTION_CODE_MAP.put("guess_trace_ask", Arrays.asList("guess_trace_ask:999"));
        // 信息采集
        OTHER_INTENT_ACTION_CODE_MAP.put("additional_information", Arrays.asList("additional_information:0"));
        // 说明书
        OTHER_INTENT_ACTION_CODE_MAP.put("card_quote", Arrays.asList("card_quote:-1"));
        // 详细问诊的信息采集
        OTHER_INTENT_ACTION_CODE_MAP.put("qa_add_info", Collections.singletonList("qa_add_info:1"));
    }

    static {
        CUSTOM_BUSINESS_MAP.put(ChatbotBizCodeEnum.PICTURE_QUESTION.getCode(), Arrays.asList("guess_trace_ask:999", "biz_productCard:1"));
        // biz_detailedCompositeCard  详细问诊结束后的复合卡 这个卡有复杂的逻辑， 并行调用山河 667和674，超时时间为3s,
        // 商卡逻辑：优先调用山河抽词.按照疾病维度抽词构建新商卡，如果超时或者没有抽到词，则兜底现在的优选商卡
        // 医生卡逻辑：https://joyspace.jd.com/pages/qATCVDgGHPlLLYXz2hpz
        CUSTOM_BUSINESS_MAP.put("detailed_qa_end_biz",Arrays.asList("biz_detailedQaProcessInfoCustomBiz:0","biz_featuredDoctorQACard:1","biz_detailedCompositeCard:12","biz_exitDetailedQaCard:20","biz_detailedQaInfoMonitor:32","biz_detailedQaEvaluationCard:999"));
        CUSTOM_BUSINESS_MAP.put("detailed_qa_running_biz",Arrays.asList("qa_add_info:1","biz_detailedQaProcessInfoCustomBiz:22","biz_detailedQaInfoMonitor:44"));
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
        logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run binding={}",
                JsonUtil.toJSONString(binding));
        Map<String, Object> resultMap = new HashMap<>(32);
        ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        Map<String, Object> chatKeyWords = new HashMap<>();

        try {
            List<ChatModelStreamingResponse.Attachment> attachmentList = new ArrayList<>();
            if (binding.hasVariable("attachmentList")) {
                attachmentList = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachmentList");
            }

            if (binding.hasVariable("chatKeyWords")) {
                chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run chatKeyWords={}",
                    JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(attachmentList)) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run attachmentList==>为空");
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
            boolean haveQaAddInfo = false;
            for (Map.Entry<String, ChatModelStreamingResponse.Attachment> attachment : attachmentMap.entrySet()) {
                String key = attachment.getKey();
                ChatModelStreamingResponse.Attachment card_chiefs = attachment.getValue();
                List<String> actionCodes;
                BusinessAttachment businessAttachment = new BusinessAttachment();
                businessAttachment.setType(key);
                String content = card_chiefs.getContent();
                businessAttachment.setContent(content);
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
                    boolean qaAddInfoHaveContent = StringUtil.isNotBlank(content) && !Objects.equals(content,"[{}]");
                    if (Objects.equals(key, "qa_add_info") && qaAddInfoHaveContent) {
                        haveQaAddInfo = true;
                    }
                    actionCodes = OTHER_INTENT_ACTION_CODE_MAP.getOrDefault(key, new ArrayList<>());
                    businessAttachmentMap.put(key, businessAttachment);
                    if (CollectionUtil.isNotEmpty(actionCodes)) {
                        otherChiefCodeList.addAll(actionCodes);
                    }
                }
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run businessAttachmentMap={}",
                    JsonUtil.toJSONString(businessAttachmentMap));
            // 这里可以插入一些自定义的映射拦截逻辑，将要执行的codes 设置到cardChiefCodeList上
            // 详细问诊处理
            String userPin = listener.getScreenItemInfo().getPin();
            Long screenRecordId = listener.getScreenItemInfo().getScreenRecordId();
            String detailedQaStatus = (String) chatKeyWords.getOrDefault("detailed_qa_status", null);
            String remainingRound = (String) chatKeyWords.getOrDefault("remaining_round", null);
            ChatBotDetailQaInfo detailedQaInfoCache = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
            if (Objects.isNull(detailedQaInfoCache)){
                detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecordId);
            }
            if (Objects.nonNull(detailedQaInfoCache)) {
                handlerDetailedExecuteMemoryAndLlm(listener,remainingRound, String.valueOf(detailedQaInfoCache.getDetailedQaId()),detailedQaInfoCache.getCurrentRounds());
            }
            if (StringUtil.isBlank(detailedQaStatus)) {
                if (Objects.nonNull(detailedQaInfoCache)) {
                    detailedQaStatus = detailedQaInfoCache.getDetailedAaStatus();
                }
            }
            // 防止死循环，用户主动点击的，都强制结束
            if (Objects.equals(detailedQaStatus, "stop")) {
                detailedQaStatus = "end";
            }
            if (Objects.equals(detailedQaStatus, "-1")) {
                detailedQaStatus = null;
            }
            String bizCode = listener.getCustomJsonDataVariable("bizCode", String.class);

            boolean  forcedTransferQaDetailedBiz = false;
            // 强制转biz的逻辑
            if (StringUtil.isNotBlank(detailedQaStatus)) {
                listener.putVariable("detailed_ing", true);
                if (Objects.equals(detailedQaStatus, "end") && !haveQaAddInfo) {
                    bizCode = "detailed_qa_end_biz";
                // 做一个兜底,如果是详细问诊结束，但是还是返回信息采集，则强制转biz
                } else if (Objects.equals(detailedQaStatus, "end") && haveQaAddInfo) {
                    bizCode = "detailed_qa_running_biz";
                    forcedTransferQaDetailedBiz = true;
                } else {
                    bizCode = "detailed_qa_running_biz";
                }
            }

            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run bizCode={}", bizCode);
            List<String> bizCodeMappingActionCodeList = CUSTOM_BUSINESS_MAP.get(bizCode);
            if (CollectionUtil.isNotEmpty(bizCodeMappingActionCodeList)) {
                haveAdditionalInformationAttachment = false;
                cardChiefCodeList = bizCodeMappingActionCodeList;
            }
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run cardChiefCodeList={},"
                    + "otherChiefCodeList={}", JsonUtil.toJSONString(cardChiefCodeList), JsonUtil.toJSONString(otherChiefCodeList));
            if (CollectionUtil.isEmpty(cardChiefCodeList) && CollectionUtil.isEmpty(otherChiefCodeList)) {
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run "
                        + "cardChiefCodeList和otherChiefCodeList==>为空");
                return resultMap;
            }
            // 处理
            processDetailedQaInfo(detailedQaInfoCache, listener, chatKeyWords,forcedTransferQaDetailedBiz);
            if (Objects.nonNull(detailedQaInfoCache)) {
                listener.putVariable("chatBotDetailQaInfo", detailedQaInfoCache);
            }

            List<String> filteredCardChiefCodeList = new ArrayList<>();
            if (CollectionUtil.isNotEmpty(cardChiefCodeList)) {
                for (String actionCode : cardChiefCodeList) {
                    String[] parts = actionCode.split(":");
                    String code = parts[0]; // 提取 code 部分
                    if (code.startsWith(BIZ_ACTION_CODE_PREFIX) || Objects.equals("qa_add_info", code)) {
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
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run filteredCardChiefCodeList={}",
                    JsonUtil.toJSONString(filteredCardChiefCodeList));
            boolean haveHandlerSkuCard = chatKeyWords.containsKey("product_names") || chatKeyWords.containsKey("sku_id_list");
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run haveHandlerSkuCard={},"
                    + "haveAdditionalInformationAttachment={}", haveHandlerSkuCard, haveAdditionalInformationAttachment);
            // 症状等级：0:轻症， 1. 轻中症，2.重症
            Integer symptom_level = (Integer) chatKeyWords.getOrDefault("symptom_level", null);
            boolean isSevereLevel = Objects.equals(symptom_level, 2);

            for (String actionCode : filteredCardChiefCodeList) {
                String[] parts = actionCode.split(":");
                String code = parts[0];
                String orderPart = parts[1];
                if (StringUtil.isBlank(orderPart)) {
                    orderPart = "0";
                }
                // 如果是拍照提问的，则只保留猜你想问
                int order = Integer.parseInt(orderPart);
                // 如果是重症，则过滤掉商卡
                if (isSevereLevel && product_card_list.contains(code)) {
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
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run businessAttachmentList={}",
                    JsonUtil.toJSONString(businessAttachmentList));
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
            logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run finalBusinessAttachmentList={}",
                    JsonUtil.toJSONString(businessAttachmentList));

            resultMap.put("attachmentList", businessAttachmentList);
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run ex", ex);
        } finally {
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.run finished");
        }
        return resultMap;
    }


    /**
     * 处理详细问诊
     *
     * @param listener
     * @param chatKeyWords
     * @return
     */
    private void processDetailedQaInfo(ChatBotDetailQaInfo chatBotDetailQaInfo, ChatbotStreamEventSourceListener listener, Map<String, Object> chatKeyWords,boolean  forcedTransferQaDetailedBiz) {
        try {
            String userPin = listener.getScreenItemInfo().getPin();
            Long screenRecordId = listener.getScreenItemInfo().getScreenRecordId();
            if (Objects.nonNull(chatBotDetailQaInfo)) {
                chatBotDetailQaInfo.setCurrentRounds(chatBotDetailQaInfo.getCurrentRounds() + 1);
                String detailedQaStatus = (String) chatKeyWords.getOrDefault("detailed_qa_status", null);
                if (Objects.equals(detailedQaStatus, "-1")) {
                    return;
                }
                if (Objects.equals(detailedQaStatus, "start")) {
                    detailedQaStatus = null;
                }
                Object remainingRound = chatKeyWords.getOrDefault("remaining_round", null);
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.remainingRound=>{}", remainingRound);
                if (Objects.isNull(detailedQaStatus)) {
                    detailedQaStatus = chatBotDetailQaInfo.getDetailedAaStatus();
                    if (Objects.equals(detailedQaStatus, "stop")) {
                        detailedQaStatus = "end";
                    }
                }
                Integer remainingRounds = null;
                try {
                    if (Objects.isNull(remainingRound)) {
                        remainingRounds = chatBotDetailQaInfo.getRemainingRound();
                        if (remainingRounds != null) {
                            remainingRounds = Math.max(remainingRounds - 1, 1); // 确保最小值为 1
                        }
                    } else {
                        remainingRounds = Math.max(Integer.parseInt(remainingRound.toString()), 1);
                    }
                } catch (Throwable ex) {
                    logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.processDetailedQaInfo ex", ex);
                }
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega remainingRounds={}", remainingRounds);
                // 结束后强制修改成-1
                if (Objects.equals(detailedQaStatus, "end")) {
                    detailedQaStatus = "-1";
                }
                if (forcedTransferQaDetailedBiz){
                    detailedQaStatus = "running";
                }
                chatBotDetailQaInfo.setDetailedAaStatus(detailedQaStatus);
                chatBotDetailQaInfo.setRemainingRound(remainingRounds);
                robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecordId,chatBotDetailQaInfo);
                logger.info("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.processDetailedQaInfo={}",
                        JsonUtil.toJSONString(chatBotDetailQaInfo));
            }
        } catch (Throwable ex) {
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.processDetailedQaInfo ex");
        }

    }


    /**
     * 调用模型记录记忆上下文 &llm
     * @param listener
     * @param remainingRound
     */
    private  void  handlerDetailedExecuteMemoryAndLlm(StreamEventSourceListener listener,String remainingRound,String detailedId,Integer currentRounds){
        try {
            // 写一下会话上下文
            AddChatMessageParamDTO paramDTO = new AddChatMessageParamDTO();
            paramDTO.setMemoryId(detailedId);
            paramDTO.setPin(listener.getScreenItemInfo().getPin());
            List<ChatMessageDTO> chatMessages = new ArrayList<>();

            ChatMessageDTO userMessage = ChatbotSseQuery2MsgParamObjUtils.query2ChatMessageObj(listener.getParam());

            ChatMessageDTO assistant = ChatbotSseQuery2MsgParamObjUtils.buildAssistantChatMessageObj(listener.getVariable("llmTextResponse", String.class));

            if (Objects.nonNull(userMessage)){
                chatMessages.add(userMessage);
            }
            chatMessages.add(assistant);
            paramDTO.setChatMessages(chatMessages);
            aiChatMemoryServiceClientComponent.addChatMessages(paramDTO);
            if (Objects.equals(remainingRound, "0") || Objects.equals(remainingRound, "1")) {
                // 这个需要发起异步，调用山河 669 进行主诉的生成
                Map<String,Object> faasMap =new HashMap<>();
                faasMap.put("screenItemId",listener.getScreenItemInfo().getScreenItemId());
                faasMap.put("screenRecordId",listener.getScreenItemInfo().getScreenRecordId());
                faasMap.put("userPin",listener.getScreenItemInfo().getPin());
                faasMap.put("patientId",listener.getVariable("selectPatientId",String.class));
                faasMap.put("detailedId",detailedId);
                faasMap.put("currentRounds",currentRounds);
                faasMap.put("streamChatId",listener.getStreamChatId());
                aiStreamChatTTLThreadPoolTaskExecutor.execute(()->{
                    vegaService.executeScript("RobotChatbotGetDetailedChiefComplaint_174Vega",faasMap);
                });
            }
        }catch (Throwable ex){
            logger.error("RobotChatbotSseFilterAndOrderIntentAttachment_174Vega.handlerDetailedExecuteMemoryAndLlm ex",ex);
        }
    }


}

package com.jd.newnethp.diag.front.center.script.screen.sse._179;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.global.id.SnowFlakeGenerator;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 177- 首意图业务逻辑处理
 */
public class RobotChatBotSseSingleIntentBusiness_179Vega extends SingletonScript {


    private final BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Autowired
    private VegaService vegaService;
    @Autowired
    private JimRedisService jimRedisService;


    private static final Map<String, List<String>> intentActionCodeMap = new HashMap<>();

    static {
        intentActionCodeMap.put("symptom_consult_问诊咨询", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-症状", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-疾病", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-疾病-doctorHomeAgentBottomGraphicService", Collections.singletonList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-效果不佳", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-其他", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("shop_assistant_导购-药品", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("shop_assistant_导购-商品对比", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("report_parse_报告解读", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("manual_service_真人卡片-医生", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("manual_service_真人卡片-营养师", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("manual_service_真人卡片-药师", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));

        intentActionCodeMap.put("product_info_consult", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("diagnosis_assistant_导诊", Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("small_talk_开屏欢迎语", Arrays.asList("biz_doctorServiceOpeningWelcomeMessage"));

    }

    @Override
    public Object run(Binding binding) {
        Map<String, Object> resultMap = new HashMap<>();
        String screenRecordId = null;
        String screenItemId = null;
        String userPin = null;
        String streamChatId = null;
        List<ChatModelStreamingResponse.Attachment> attachment = new ArrayList<>();
        Map<String, Object> chatKeyWords = new HashMap<>();
        List<JSONObject> resList = new ArrayList<>();
        try {
            logger.info("RobotChatBotSseSingleIntentBusiness_179Vega.run binding={}", JsonUtil.toJSONString(binding));
            resultMap.put("success", false);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            if (!binding.hasVariable("attachment")) {
                logger.error("RobotChatBotSseSingleIntentBusiness_179Vega attachment is null");
                return resultMap;
            }
            screenRecordId = String.valueOf(listener.getScreenItemInfo().getScreenRecordId());
            screenItemId = String.valueOf(listener.getScreenItemInfo().getScreenItemId());
            userPin = listener.getScreenItemInfo().getPin();
            streamChatId = listener.getStreamChatId();
            attachment = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachment");
            logger.info("RobotChatBotSseSingleIntentBusiness_179Vega attachment ==>{}", JsonUtil.toJSONString(attachment));
            if (CollectionUtil.isEmpty(attachment)) {
                return resultMap;
            }
            JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);

            // 获取意图
            ChatModelStreamingResponse.Attachment attachment0 = attachment.get(0);

            List<BusinessAttachment> intentAttachmentList = getIntentAttachmentList(attachment0, chatKeyWords,customBiz);
            if (!CollectionUtils.isEmpty(chatKeyWords)) {
                listener.putVariable("singleIntentChatKeyWords", chatKeyWords);
            }
            logger.info("RobotChatBotSseSingleIntentBusiness_179Vega intentAttachmentList ==>{}", JsonUtil.toJSONString(intentAttachmentList));
            logger.info("RobotChatBotSseSingleIntentBusiness_179Vega chatKeyWords ==>{}", JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(intentAttachmentList)) {
                return resultMap;
            }
            for (BusinessAttachment businessAttachment : intentAttachmentList) {
                // 处理逻辑
                try {
                    Boolean result = handlerIntentAttachmentBusiness(listener, businessAttachment, chatKeyWords, resList);
                    if (!result) {
                        resultMap.put("isFinish", true);
                    }
                } catch (Throwable ex) {
                    logger.error("RobotChatBotSseSingleIntentBusiness_179Vega handlerBusiness", ex);
                }
            }

            resultMap.put("success", true);
            return resultMap;
        } catch (Throwable ex) {
            logger.error("RobotChatBotSseSingleIntentBusiness_179Vega ex", ex);
            return resultMap;
        } finally {
            Map<String, Object> monitorParams = new HashMap<>();
            monitorParams.put("result", resList);
            monitorParams.put("attachmentList", attachment);
            monitorParams.put("chatKeyWords", chatKeyWords);
            monitorParams.put("streamChatId", streamChatId);
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("RobotChatBotSseSingleIntentBusiness_179Vega.run")
                    .businessData(monitorParams)
                    .orderId(screenRecordId)
                    .diagId(screenItemId)
                    .traceId(PfinderContext.getInstance().traceId())
                    .userPin(userPin)
                    .businessQuota("模型首意图逻辑处理返回").level("1").build());
        }
    }


    private Boolean handlerIntentAttachmentBusiness(ChatbotStreamEventSourceListener listener, BusinessAttachment businessAttachment, Map<String, Object> chatKeyWords, List<JSONObject> resList) {
        String actionCode = businessAttachment.getActionCode();
        String streamChatId = listener.getStreamChatId();

        logger.info("RobotChatBotSseSingleIntentBusiness_179Vega.handlerIntentAttachmentBusiness==>streamChatId={},actionCode={}", streamChatId, actionCode);
        if (Objects.equals(actionCode, "biz_healthyRecordLoadingCard")) {
            // 健康档案选择患者卡
            JSONObject jsonObject = buildHealthyRecordLoadingCard(chatKeyWords, listener);
            if (Objects.nonNull(jsonObject)) {
                resList.add(jsonObject);
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
            }
        } else if (Objects.equals(actionCode, "biz_entryDetailedQaCard")) {
            // 进入详细问诊
            List<JSONObject> jsonObjectList = handlerDetailedQaProcessData(chatKeyWords, listener);
            if (CollectionUtil.isNotEmpty(jsonObjectList)) {
                resList.addAll(jsonObjectList);
            }
        } else if (Objects.equals(actionCode, "biz_healthyRecordCard")) {
            boolean havePatientIds = chatKeyWords.containsKey("patient_id");
            if (havePatientIds) {
                return true;
            }

            JSONObject jsonObject = buildPatientSelectCard(listener);
            if (Objects.nonNull(jsonObject)) {
                resList.add(jsonObject);
                listener.onAttachmentEvent(Collections.singletonList(jsonObject));
                return false;
            }


        }else if (Objects.equals(actionCode, "biz_doctorServiceOpeningWelcomeMessage")) {
            // 医生欢迎开屏语
            List<JSONObject> jsonObjectList = handlerDoctorServiceOpeningWelcomeMessage(chatKeyWords, listener);
            if (CollectionUtil.isNotEmpty(jsonObjectList)) {
                resList.addAll(jsonObjectList);
            }
        }

        else {
            logger.info("RobotChatBotSseSingleIntentBusiness_179Vega.handlerIntentAttachmentBusiness不支持的actionCode==>streamChatId={},actionCode={}", streamChatId, actionCode);
        }
        return true;
    }


    /**
     * 构建健康档案选择卡
     *
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private JSONObject buildHealthyRecordLoadingCard(Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        String userPin = listener.getScreenItemInfo().getPin();
        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
        Long patientId = null;
        if(MapUtils.isNotEmpty(customBiz)
                && (Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentGraphicService") ||
                Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentBottomGraphicServicePatientSelect"))
                && Objects.equals(customBiz.getString("action"),"pushPatientAndService")){
            List<Long> patientIds = (List<Long>) chatKeyWords.getOrDefault("patient_id", new ArrayList<>());
            if (CollectionUtil.isEmpty(patientIds)) {
                List<PatientBaseInfoDTO> graphicServicePatientList = listener.getVariable("graphicServicePatientList",List.class);
                if(CollectionUtil.isEmpty(graphicServicePatientList)){
                    return null;
                }else{
                    patientId = graphicServicePatientList.get(0).getPatientId();
                }
            }else{
                patientId = patientIds.get(0);
            }
        }else{
            boolean havePatientIds = chatKeyWords.containsKey("patient_id");
            if (!havePatientIds) {
                return null;
            }
            List<Long> patientIds = (List<Long>) chatKeyWords.getOrDefault("patient_id", new ArrayList<>());
            if (CollectionUtil.isEmpty(patientIds)) {
                return null;
            }
            patientId = patientIds.get(0);
        }



        Map<String, Object> fassMap = new HashMap<>();
        fassMap.put("patient_id", patientId);
        fassMap.put("userPin", userPin);
        fassMap.put("chatKeyWords", chatKeyWords);
        fassMap.put("listener", listener);
        Object object = vegaService.executeScript("RobotBuildHealthyRecordLoadingAttachment", fassMap);

        if (Objects.isNull(object)) {
            return null;
        }
        return (JSONObject) object;

    }

    /**
     * 处理医生开屏欢迎语
     *
     * @param chatKeyWords
     * @return
     */
    private List<JSONObject> handlerDoctorServiceOpeningWelcomeMessage(Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        logger.info("RobotChatBotSseSingleIntentBusiness_179Vega.handlerDoctorServiceOpeningWelcomeMessage chatKeyWords={}，listener：{}", JsonUtil.toJSONString(chatKeyWords),JsonUtil.toJSONString(listener));
        ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
        Map extInfo = screenItemInfo.getExtInfo();

        Map<String,Object>  resultMap = new HashMap<>();
        resultMap.put("eventType","sseRequest");
        resultMap.put("immediately","0");
        if(extInfo.containsKey("querySentence")){
            resultMap.put("content",extInfo.get("querySentence"));
        }else{
            resultMap.put("content","医生你的擅长和简介是什么");
        }
        Map<String,Object>  eventParam = new HashMap<>();
        Map<String,Object>  customBiz = new HashMap<>();
        eventParam.put("customBiz",customBiz);
        customBiz.put("bizCode","doctorProfileText");

        resultMap.put("eventParam",eventParam);
        listener.putVariable("sendDongDongStop",true);
        listener.onCallBackEvent(resultMap);

        return null;
    }



    /**
     * 构建详细问诊剩余轮次的的卡片以及处理逻辑
     *
     * @param chatKeyWords
     * @return
     */
    private List<JSONObject> handlerDetailedQaProcessData(Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        logger.info("RobotChatBotSseSingleIntentBusiness_179Vega.run chatKeyWords={}，listener：{}", JsonUtil.toJSONString(chatKeyWords),JsonUtil.toJSONString(listener));

        List<JSONObject> resList = new ArrayList<>();
        String detailedAaStatus = (String) chatKeyWords.get("detailed_qa_status");
        if (StringUtil.isBlank(detailedAaStatus)) {
            return null;
        }
        if (!Objects.equals(detailedAaStatus, "start")) {
            logger.info("RobotChatBotSseSingleIntentBusiness_174Vega.buildDetailedQaProcessData "
                    + "detailedAaStatus不是start");
            return null;
        }
        listener.putVariable("singleIntentChatKeyWords", chatKeyWords);
        Long patientId = (Long) chatKeyWords.getOrDefault("patientId", null);

        long detailedId = SnowFlakeGenerator.getInstance().nextId();
        ChatBotDetailQaInfo chatBotDetailQaInfo = new ChatBotDetailQaInfo();
        chatBotDetailQaInfo.setDetailedQaId(detailedId);
        chatBotDetailQaInfo.setDetailedAaStatus("start");
        chatBotDetailQaInfo.setPatientId(patientId);
        ChatbotStreamQueryParam query = listener.getParam().getQuery();
        chatBotDetailQaInfo.setQuery(ChatbotJsonUtils.toJSONString(query));
        String intentKey = (String) chatKeyWords.getOrDefault("intent_key", null);
        chatBotDetailQaInfo.setIntent(intentKey);
        String subcommandKey = (String) chatKeyWords.getOrDefault("subcommand_key", null);
        chatBotDetailQaInfo.setSubcommand(subcommandKey);

        listener.putVariable("chatBotDetailQaInfo", chatBotDetailQaInfo);

        return resList;
    }


    private List<BusinessAttachment> getIntentAttachmentList(ChatModelStreamingResponse.Attachment attachment, Map<String, Object> chatKeyWords,JSONObject customBiz) {
        if (StringUtil.isBlank(attachment.getContent())) {
            return new ArrayList<>();
        }
        if (!Objects.equals("single_intent", attachment.getType())) {
            return new ArrayList<>();
        }
        JSONObject jsonObject = (JSONObject) JSON.parseArray(attachment.getContent()).get(0);
        extractedKeywords(chatKeyWords, jsonObject);
        final JSONArray intentArray = jsonObject.getJSONArray("intent");
        if (CollectionUtil.isEmpty(intentArray)) {
            return null;
        }
        String intent = (String) intentArray.get(0);
        chatKeyWords.put("intent_key", intent);
        String subcommand = jsonObject.getString("subcommand");
        chatKeyWords.put("subcommand_key", subcommand);
        String newIntentAttachment = intent + "_" + subcommand;
        if(MapUtils.isNotEmpty(customBiz)
                && (Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentGraphicService") || Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentBottomGraphicServicePatientSelect"))
                && Objects.equals(customBiz.getString("action"),"pushPatientAndService")
                && (Objects.equals(newIntentAttachment,"symptom_consult_问诊咨询-疾病"))){
            newIntentAttachment += "-doctorHomeAgentBottomGraphicService";
        }
        List<String> actionCodes = intentActionCodeMap.getOrDefault(newIntentAttachment, new ArrayList<>());
        if (CollectionUtils.isEmpty(actionCodes)) {
            actionCodes = intentActionCodeMap.getOrDefault(intent, new ArrayList<>());
        }
        if (CollectionUtil.isEmpty(actionCodes)) {
            return new ArrayList<>();
        }
        List<BusinessAttachment> attachmentList = new ArrayList<>();
        for (String actionCode : actionCodes) {
            BusinessAttachment businessAttachment = new BusinessAttachment();
            businessAttachment.setType(attachment.getType());
            businessAttachment.setNewIntentWithCommand(newIntentAttachment);
            businessAttachment.setIntent(intent);
            businessAttachment.setSubcommand(subcommand);
            businessAttachment.setActionCode(actionCode);
            businessAttachment.setContent(attachment.getContent());
            attachmentList.add(businessAttachment);
        }
        return attachmentList;
    }


    private void extractedKeywords(Map<String, Object> chatKeyWords, JSONObject jsonObject) {
        if (Objects.isNull(jsonObject)) {
            return;
        }
        // 问诊记录Id
        if (jsonObject.containsKey("patient_id")) {
            final JSONArray patient_ids = jsonObject.getJSONArray("patient_id");
            if (CollectionUtil.isNotEmpty(patient_ids)) {
                chatKeyWords.put("patient_id", patient_ids);
                chatKeyWords.put("patientId", patient_ids.get(0));
            }
        }
        // 详细问诊状态
        if (jsonObject.containsKey("detailed_qa_status")) {
            final JSONArray jsonArray = jsonObject.getJSONArray("detailed_qa_status");
            if (CollectionUtil.isNotEmpty(jsonArray)) {
                chatKeyWords.put("detailed_qa_status", jsonArray.get(0));
            }
        }
    }



    private JSONObject buildPatientSelectCard(ChatbotStreamEventSourceListener listener) {
//        Long patientId = (Long) chatKeyWords.getOrDefault("patientId",null);

        JSONObject resultAddChat = new JSONObject();
        listener.onLLmTextEvent("\n请问您要为哪位患者咨询，正确的患者信息能帮助医生为您提供更有效的建议：");
        resultAddChat.put("code", "symptomConsult_patientSelect");
        Map<String, Object> bizData = new HashMap<>();
        bizData.put("bizCode", "healthyRecordSelect");
        bizData.put("node", "patientSelect");
        String userQuery = listener.getParam().getQuery().getContent();
        bizData.put("lastQuery", userQuery);

        resultAddChat.put("customBiz", bizData);
        resultAddChat.put("position", "list");
        resultAddChat.put("lastEnd", true);
        return resultAddChat;
    }


}

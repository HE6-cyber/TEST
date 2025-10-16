package com.jd.newnethp.diag.front.center.script.screen.sse._177;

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
public class RobotChatBotSseSingleIntentBusiness_177Vega extends SingletonScript {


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
        intentActionCodeMap.put("symptom_consult_问诊咨询-效果不佳", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-其他", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("shop_assistant_导购-药品", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("shop_assistant_导购-商品对比", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("report_parse_报告解读", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("manual_service_真人卡片-医生", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("manual_service_真人卡片-营养师", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
        intentActionCodeMap.put("manual_service_真人卡片-药师", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));

        intentActionCodeMap.put("diagnosis_assistant_导诊", Arrays.asList("biz_healthyRecordLoadingCard", "biz_entryDetailedQaCard"));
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
            logger.info("RobotChatBotSseSingleIntentBusiness_177Vega.run binding={}", JsonUtil.toJSONString(binding));
            resultMap.put("success", false);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            if (!binding.hasVariable("attachment")) {
                logger.error("RobotChatBotSseSingleIntentBusiness_177Vega attachment is null");
                return resultMap;
            }
            screenRecordId = String.valueOf(listener.getScreenItemInfo().getScreenRecordId());
            screenItemId = String.valueOf(listener.getScreenItemInfo().getScreenItemId());
            userPin = listener.getScreenItemInfo().getPin();
            streamChatId = listener.getStreamChatId();
            attachment = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachment");
            logger.info("RobotChatBotSseSingleIntentBusiness_177Vega attachment ==>{}", JsonUtil.toJSONString(attachment));
            if (CollectionUtil.isEmpty(attachment)) {
                return resultMap;
            }

            // 获取意图
            ChatModelStreamingResponse.Attachment attachment0 = attachment.get(0);

            List<BusinessAttachment> intentAttachmentList = getIntentAttachmentList(attachment0, chatKeyWords);
            if (!CollectionUtils.isEmpty(chatKeyWords)) {
                listener.putVariable("singleIntentChatKeyWords", chatKeyWords);
            }
            logger.info("RobotChatBotSseSingleIntentBusiness_177Vega intentAttachmentList ==>{}", JsonUtil.toJSONString(intentAttachmentList));
            logger.info("RobotChatBotSseSingleIntentBusiness_177Vega chatKeyWords ==>{}", JsonUtil.toJSONString(chatKeyWords));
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
                    logger.error("RobotChatBotSseSingleIntentBusiness_177Vega handlerBusiness", ex);
                }
            }

            resultMap.put("success", true);
            return resultMap;
        } catch (Throwable ex) {
            logger.error("RobotChatBotSseSingleIntentBusiness_177Vega ex", ex);
            return resultMap;
        } finally {
            Map<String, Object> monitorParams = new HashMap<>();
            monitorParams.put("result", resList);
            monitorParams.put("attachmentList", attachment);
            monitorParams.put("chatKeyWords", chatKeyWords);
            monitorParams.put("streamChatId", streamChatId);
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("RobotChatBotSseSingleIntentBusiness_177Vega.run")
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

        logger.info("RobotChatBotSseSingleIntentBusiness_177Vega.handlerIntentAttachmentBusiness==>streamChatId={},actionCode={}", streamChatId, actionCode);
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


        } else {
            logger.info("RobotChatBotSseSingleIntentBusiness_177Vega.handlerIntentAttachmentBusiness不支持的actionCode==>streamChatId={},actionCode={}", streamChatId, actionCode);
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
        boolean havePatientIds = chatKeyWords.containsKey("patient_id");
        if (!havePatientIds) {
            return null;
        }
        List<Long> patientIds = (List<Long>) chatKeyWords.getOrDefault("patient_id", new ArrayList<>());
        if (CollectionUtil.isEmpty(patientIds)) {
            return null;
        }
        Long patientId = patientIds.get(0);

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
     * 构建详细问诊剩余轮次的的卡片以及处理逻辑
     *
     * @param chatKeyWords
     * @return
     */
    private List<JSONObject> handlerDetailedQaProcessData(Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {

//        List<JSONObject> resList = new ArrayList<>();
//        String userPin = listener.getScreenItemInfo().getPin();
//        Long screenRecord = listener.getScreenItemInfo().getScreenRecordId();
//        String detailedAaStatus = (String) chatKeyWords.get("detailed_qa_status");
//        logger.info("RobotChatBotSseSingleIntentBusiness_177Vega.buildDetailedQaProcessData detailedAaStatus:{}", detailedAaStatus);
//
//        if (StringUtil.isBlank(detailedAaStatus)) {
//            return null;
//        }
//        if (!Objects.equals(detailedAaStatus, "start")) {
//            logger.info("RobotChatBotSseSingleIntentBusiness_177Vega.buildDetailedQaProcessData detailedAaStatus不是start");
//            return null;
//        }
//        listener.putVariable("singleIntentChatKeyWords", chatKeyWords);
//        boolean havePatientIds = chatKeyWords.containsKey("patient_id");
//        if (havePatientIds) {
//            return null;
//        }
//        List<Long> patientIds = (List<Long>) chatKeyWords.getOrDefault("patient_id", new ArrayList<>());
//        if (CollectionUtil.isEmpty(patientIds)) {
//            return null;
//        }
//        Long patientId = patientIds.get(0);
//
//        Map<String, Object> fassMap = new HashMap<>();
//        fassMap.put("dataFlag", "entry");
//        fassMap.put("listener", listener);
//        Object object = vegaService.executeScript("BuildDetailedEntryDataInfoAttachment", fassMap);
//        if (Objects.isNull(object)) {
//            return null;
//        }
//        listener.onAttachmentEvent(Collections.singletonList((JSONObject) object));
//        resList.add((JSONObject) object);
//
//        Map<String, Object> fassMapRes = new HashMap<>();
//        fassMapRes.put("userPin", userPin);
//        fassMapRes.put("screenRecordId", screenRecord);
//
//        long detailedId = SnowFlakeGenerator.getInstance().nextId();
//        ChatBotDetailQaInfo chatBotDetailQaInfo = new ChatBotDetailQaInfo();
//        chatBotDetailQaInfo.setDetailedQaId(detailedId);
//        chatBotDetailQaInfo.setDetailedAaStatus("start");
//        chatBotDetailQaInfo.setPatientId(patientId);
//        ChatbotStreamQueryParam query = listener.getParam().getQuery();
//        chatBotDetailQaInfo.setQuery(ChatbotJsonUtils.toJSONString(query));
//        String intentKey = (String) chatKeyWords.getOrDefault("intent_key", null);
//        chatBotDetailQaInfo.setIntent(intentKey);
//        String subcommandKey = (String) chatKeyWords.getOrDefault("subcommand_key", null);
//        chatBotDetailQaInfo.setSubcommand(subcommandKey);
//
//        listener.putVariable("chatBotDetailQaInfo", chatBotDetailQaInfo);
//
//        fassMapRes.put("chatBotDetailQaInfo", listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class));
//        fassMapRes.put("listener", listener);
//        Object objectRes = vegaService.executeScript("BuildDetailedQaProcessInfoCustomBiz", fassMapRes);
//        if (Objects.nonNull(objectRes)) {
//            JSONObject map = new JSONObject();
//            map.put("detailedProcessInfo", objectRes);
//            listener.onCustomBizDataEvent(map);
//            resList.add(map);
//        }
//        Map<String, Object> objectMap = buildGreetingChangeInfoTextCustomBiz(chatKeyWords, listener, "entry");
//
//        if (Objects.nonNull(objectMap) && MapUtils.isNotEmpty(objectMap)) {
//            listener.onCustomBizDataEvent(objectMap);
//        }

        List<JSONObject>  resList = new ArrayList<>();
        String  userPin  = listener.getScreenItemInfo().getPin();
        Long screenRecord = listener.getScreenItemInfo().getScreenRecordId();
        String  detailedAaStatus = (String) chatKeyWords.get("detailed_qa_status");
        if (StringUtil.isBlank(detailedAaStatus)){
            return null;
        }
        if (!Objects.equals(detailedAaStatus,"start")){
            logger.info("RobotChatBotSseSingleIntentBusiness_165Vega.buildDetailedQaProcessData detailedAaStatus不是start");
            return null;
        }
        listener.putVariable("singleIntentChatKeyWords",chatKeyWords);


        Map<String,Object> fassMap =new HashMap<>();
        fassMap.put("dataFlag","entry");
        fassMap.put("listener",listener);
        Object object = vegaService.executeScript("BuildDetailedEntryDataInfoAttachment",fassMap);
        if (Objects.isNull(object)){
            return null;
        }
        listener.onAttachmentEvent(Collections.singletonList((JSONObject) object));
        resList.add((JSONObject) object);

        Map<String,Object> fassMapRes = new HashMap<>();
        fassMapRes.put("userPin",userPin);
        fassMapRes.put("screenRecordId",screenRecord);
        fassMapRes.put("chatBotDetailQaInfo",listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class));
        fassMapRes.put("listener",listener);
        Object objectRes = vegaService.executeScript("BuildDetailedQaProcessInfoCustomBiz", fassMapRes);
        if (Objects.nonNull(objectRes)){
            JSONObject  map =new JSONObject();
            map.put("detailedProcessInfo",objectRes);
            listener.onCustomBizDataEvent(map);
            resList.add(map);
        }
        Map<String, Object> objectMap = buildGreetingChangeInfoTextCustomBiz(chatKeyWords, listener,"entry");

        if (Objects.nonNull(objectMap)&&MapUtils.isNotEmpty(objectMap)){
            listener.onCustomBizDataEvent(objectMap);
        }

        return resList;
    }


    private Map<String, Object> buildGreetingChangeInfoTextCustomBiz(Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener, String dataFlag) {
        PatientBaseInfoDTO patientBaseInfoDTO = listener.getVariable("query_patientBaseInfoDTO", PatientBaseInfoDTO.class);
        if (Objects.isNull(patientBaseInfoDTO)) {
            logger.info("RobotChatBotSseSingleIntentBusiness_177Vega.buildGreetingChangeInfoTextCustomBiz 档案信息为空");
            return null;
        }
        Map<String, Object> fassMapRes = new HashMap<>();
        fassMapRes.put("dataFlag", dataFlag);
        fassMapRes.put("patientBaseInfoDTO", patientBaseInfoDTO);
        fassMapRes.put("listener", listener);
        Object objectRes = vegaService.executeScript("BuildDetailedGreetingChangeInfoTextCustomBiz", fassMapRes);
        if (Objects.isNull(objectRes)) {
            return null;
        }
        return (Map<String, Object>) objectRes;
    }


    private List<BusinessAttachment> getIntentAttachmentList(ChatModelStreamingResponse.Attachment attachment, Map<String, Object> chatKeyWords) {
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

    /**
     * 构建健康档案选择卡
     *
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private JSONObject buildHealthyRecordCard(Map<String, Object> chatKeyWords, ChatbotStreamEventSourceListener listener) {
        String userPin = listener.getScreenItemInfo().getPin();
        Long screenRecordId = listener.getScreenItemInfo().getScreenRecordId();
        boolean havePatientIds = chatKeyWords.containsKey("patient_id");
        if (!havePatientIds) {
            return null;
        }
        List<Long> patientIds = (List<Long>) chatKeyWords.getOrDefault("patient_id", new ArrayList<>());
        if (CollectionUtil.isEmpty(patientIds)) {
            return null;
        }
        Long patientId = patientIds.get(0);
        PatientBaseInfoDTO patientBaseInfoDTO = listener.getVariable("query_patientBaseInfoDTO", PatientBaseInfoDTO.class);


        String bizCode = listener.getVariable("bizCode", String.class);
        String lastQuery = null;
        if (Objects.equals(bizCode, "healthyRecordPatientSelect")) {
            lastQuery = listener.getVariable("lastQuery", String.class);
        }
//        // 如果是详细问诊，则取进入详细问诊进入时候的query  // 后面抽出一个公共方法
//        if (Objects.nonNull(detailedQaInfoCache)){
//            String query = detailedQaInfoCache.getQuery();
//            if (StringUtil.isNotBlank(query)){
//                ChatbotStreamQueryParam queryParam = JsonUtil.parseObject(query,ChatbotStreamQueryParam.class);
//                String type = queryParam.getType();
//                if (Objects.equals(type,"text")){
//                    lastQuery = queryParam.getContent();
//                }else if (Objects.equals(type,"template2")){
//                    final JSONObject jsonObject = JSON.parseObject(queryParam.getContent());
//                    lastQuery = jsonObject.getString("text");
//                }
//            }
//        }
        if (StringUtil.isBlank(lastQuery)) {
            String screenRecordLastUserMsgKey = RobotRedisKeyUtil.getScreenRecordLastUserMsgKey(screenRecordId, userPin);
            lastQuery = jimRedisService.get(screenRecordLastUserMsgKey);
        }
        Map<String, Object> fassMap = new HashMap<>();
        fassMap.put("patientId", patientId);
        fassMap.put("lastQuery", lastQuery);
        fassMap.put("patientName", patientBaseInfoDTO.getPatientNameMask());
        fassMap.put("listener", listener);
        Object object = vegaService.executeScript("RobotBuildHealthyRecordCardAttachment", fassMap);

        if (Objects.isNull(object)) {
            return null;
        }
        return (JSONObject) object;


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

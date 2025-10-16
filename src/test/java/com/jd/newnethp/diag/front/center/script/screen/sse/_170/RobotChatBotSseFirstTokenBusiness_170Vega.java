package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 170- 首token 业务逻辑处理
 */
public class RobotChatBotSseFirstTokenBusiness_170Vega extends SingletonScript {

    private final BusinessMonitor monitor = BusiLoggerFactory.getLogger();
    @Autowired
    private PatientInfoQueryExportServiceRpc  patientInfoQueryExportServiceRpc;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private VegaService vegaService;

    private static final List<String>  INTENT_TYPE = Arrays.asList("single_intent","card_chief");

    private static final Map<String,List<String>>    intentActionCodeMap =new HashMap<>();
    static {

        intentActionCodeMap.put("symptom_consult_问诊咨询-症状",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-疾病",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-效果不佳",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-其他",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("health_edu_健康科普咨询",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("product_info_consult_合理用药",Arrays.asList("biz_healthyRecordCard"));
    }

    @Override
    public Object run(Binding binding) {
        Map<String,Object>  resultMap =new HashMap<>();
        String  screenRecordId = null;
        String  screenItemId = null;
        String  userPin = null;
        String  streamChatId = null;
        List<ChatModelStreamingResponse.Attachment> attachment = new ArrayList<>();
        Map<String,Object> chatKeyWords =new HashMap<>();
        List<JSONObject>   resList =new ArrayList<>();
        try {
            logger.info("RobotChatBotSseFirstTokenBusiness_170Vega.run binding={}", JsonUtil.toJSONString(binding));
            resultMap.put("success",false);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            if (!binding.hasVariable("attachment")) {
                logger.error("RobotChatBotSseFirstTokenBusiness_170Vega attachment is null");
                return resultMap;
            }
            screenRecordId = String.valueOf(listener.getScreenItemInfo().getScreenRecordId());
            screenItemId = String.valueOf(listener.getScreenItemInfo().getScreenItemId());
            userPin = listener.getScreenItemInfo().getPin();
            streamChatId = listener.getStreamChatId();

            attachment = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachment");
            logger.info("RobotChatBotSseFirstTokenBusiness_170Vega attachment ==>{}",JsonUtil.toJSONString(attachment));
            if (CollectionUtil.isEmpty(attachment)){
                return resultMap;
            }



            List<BusinessAttachment> intentAttachmentList = getIntentAttachmentList(attachment,chatKeyWords);
            logger.info("RobotChatBotSseFirstTokenBusiness_170Vega intentAttachmentList ==>{}",JsonUtil.toJSONString(intentAttachmentList));
            logger.info("RobotChatBotSseFirstTokenBusiness_170Vega chatKeyWords ==>{}",JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(intentAttachmentList)){
                return resultMap;
            }
            for (BusinessAttachment businessAttachment : intentAttachmentList) {
                // 处理逻辑
                handlerFirstTokenAttachmentBusiness(listener,businessAttachment,chatKeyWords,resList);
            }

            resultMap.put("success",true);
            return resultMap;
        }catch (Throwable ex){
            logger.error("RobotChatBotSseFirstTokenBusiness_170Vega ex",ex);
            return resultMap;
        }finally {
            Map<String,Object> monitorParams =new HashMap<>();
            monitorParams.put("result",resList);
            monitorParams.put("attachmentList",attachment);
            monitorParams.put("chatKeyWords",chatKeyWords);
            monitorParams.put("streamChatId",streamChatId);
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("RobotChatBotSseFirstTokenBusiness_170Vega.run")
                    .businessData(monitorParams)
                    .orderId(screenRecordId)
                    .diagId(screenItemId)
                    .traceId(PfinderContext.getInstance().traceId())
                    .userPin(userPin)
                    .businessQuota("模型首token逻辑处理返回").level("1").build());
        }
    }




    private void  handlerFirstTokenAttachmentBusiness(ChatbotStreamEventSourceListener listener,BusinessAttachment businessAttachment,Map<String,Object> chatKeyWords,List<JSONObject> resList){
          String  actionCode = businessAttachment.getActionCode();
          String  streamChatId = listener.getStreamChatId();

          logger.info("RobotChatBotSseFirstTokenBusiness_170Vega.handlerIntentAttachmentBusiness==>streamChatId={},actionCode={}",streamChatId,actionCode);
          // 将康档案选择患者卡
          if (Objects.equals(actionCode,"biz_healthyRecordCard")){
              JSONObject jsonObject = buildHealthyRecordCard(chatKeyWords, listener);
              if (Objects.nonNull(jsonObject)){
                  resList.add(jsonObject);
                  listener.onAttachmentEvent(Collections.singletonList(jsonObject));
              }
          }else if (Objects.equals(actionCode,"sxx")) {

          }else {
              logger.info("RobotChatBotSseFirstTokenBusiness_170Vega.handlerIntentAttachmentBusiness不支持的actionCode==>streamChatId={},actionCode={}",streamChatId,actionCode);
          }
    }


    /**
     * 构建健康档案选择卡
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private JSONObject   buildHealthyRecordCard(Map<String,Object> chatKeyWords,ChatbotStreamEventSourceListener listener){
        String  userPin  = listener.getScreenItemInfo().getPin();
        Long  screenRecordId = listener.getScreenItemInfo().getScreenRecordId();
        boolean havePatientIds = chatKeyWords.containsKey("patient_id");
        if (!havePatientIds){
            return null;
        }
        List<Long>  patientIds = (List<Long>) chatKeyWords.getOrDefault("patient_id",new ArrayList<>());
        if (CollectionUtil.isEmpty(patientIds)){
            return null;
        }
        Long  patientId = patientIds.get(0);
        PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(userPin, patientId);
        if (Objects.isNull(patientBaseInfoDTO)){
            logger.info("RobotChatBotSseFirstTokenBusiness_170Vega.buildHealthyRecordCard 查询患者为空 userPin={},pid={}",userPin,patientId);
            return null;
        }
        listener.putVariable("selectPatientId",patientId);
        String bizCode = listener.getVariable("bizCode", String.class);
        String lastQuery = null;
        if (Objects.equals(bizCode,"healthyRecordPatientSelect")){
            lastQuery= listener.getVariable("lastQuery",String.class);
        }
        if (StringUtil.isBlank(lastQuery)){
            String screenRecordLastUserMsgKey = RobotRedisKeyUtil.getScreenRecordLastUserMsgKey(screenRecordId, userPin);
            lastQuery = jimRedisService.get(screenRecordLastUserMsgKey);
        }
        Map<String,Object> fassMap =new HashMap<>();
        fassMap.put("patientId",patientId);
        fassMap.put("lastQuery",lastQuery);
        fassMap.put("patientName",patientBaseInfoDTO.getPatientNameMask());
        Object object = vegaService.executeScript("RobotBuildHealthyRecordCardAttachment", fassMap);

        if (Objects.isNull(object)){
            return null;
        }
        return (JSONObject) object;
    }


    private  List<BusinessAttachment> getIntentAttachmentList(List<ChatModelStreamingResponse.Attachment> attachmentList,Map<String,Object> chatKeyWords) {
        if (CollectionUtil.isEmpty(attachmentList)) {
            return new ArrayList<>();
        }
        // 对传过来的意图按照type去重
        final  Map<String, ChatModelStreamingResponse.Attachment> attachmentMap = attachmentList.stream()
                .collect(Collectors.toMap(
                        ChatModelStreamingResponse.Attachment::getType,
                        attachment -> attachment,
                        (k1, k2) -> k1 //
                ));
        Map<String,BusinessAttachment>  businessAttachmentMap =new HashMap<>();
        List<String>  cardChiefCodeList = new ArrayList<>();
        for (Map.Entry<String, ChatModelStreamingResponse.Attachment> attachment : attachmentMap.entrySet()) {
            String key = attachment.getKey();
            ChatModelStreamingResponse.Attachment card_chiefs = attachment.getValue();
            String content = card_chiefs.getContent();
            if (StringUtil.isBlank(content)){
                continue;
            }
            BusinessAttachment businessAttachment =new BusinessAttachment();
            businessAttachment.setType(key);
            businessAttachment.setContent(card_chiefs.getContent());
            //重写意图
            JSONObject jsonObject = (JSONObject) JSON.parseArray(content).get(0);
            extractedKeywords(chatKeyWords,jsonObject);
            final JSONArray intentArray = jsonObject.getJSONArray("intent");
            if (CollectionUtil.isEmpty(intentArray)) {
                continue;
            }
            String intent = (String) intentArray.get(0);
            String subcommand = jsonObject.getString("subcommand");
            String newIntentAttachment = intent+"_"+subcommand;
            businessAttachment.setSubcommand(subcommand);
            businessAttachment.setIntent(intent);
            businessAttachment.setNewIntentWithCommand(newIntentAttachment);

            List<String> actionCodes = intentActionCodeMap.getOrDefault(newIntentAttachment,new ArrayList<>());
            if (CollectionUtils.isEmpty(actionCodes)){
                actionCodes = getValuesForPrefix(newIntentAttachment);
            }
            cardChiefCodeList.addAll(actionCodes);
            businessAttachmentMap.put(key,businessAttachment);
        }
        List<BusinessAttachment> attachmentResList =new ArrayList<>();
        for (String code : cardChiefCodeList) {
            BusinessAttachment businessAttachment = INTENT_TYPE.stream()
                    .map(businessAttachmentMap::get)
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse(new BusinessAttachment());
            BusinessAttachment attachment  =new BusinessAttachment();
            attachment.setActionCode(code);
            attachment.setNewIntentWithCommand(businessAttachment.getNewIntentWithCommand());
            attachment.setIntent(businessAttachment.getIntent());
            attachment.setType(businessAttachment.getType());
            attachment.setContent(businessAttachment.getContent());
            attachmentResList.add(attachment);
        }
        return attachmentResList;
    }



    private void extractedKeywords(Map<String, Object> chatKeyWords, JSONObject jsonObject) {
        if (Objects.isNull(jsonObject)){
            return;
        }
        // 患者Id
        if (jsonObject.containsKey("patient_id")){
            final JSONArray patient_ids = jsonObject.getJSONArray("patient_id");
            if (CollectionUtil.isNotEmpty(patient_ids)) {
                chatKeyWords.put("patient_id", patient_ids);
            }
        }
    }


    public static List<String> getValuesForPrefix(String prefix) {
        // 获取小于或等于 prefix 的最大键
        String longestMatch = null;

        // 遍历所有键，寻找最长的前缀匹配
        for (String key : intentActionCodeMap.keySet()) {
            if (prefix.startsWith(key)) {
                if (longestMatch == null || key.length() > longestMatch.length()) {
                    longestMatch = key;
                }
            }
        }

        if (longestMatch != null) {
            return intentActionCodeMap.get(longestMatch);
        }

        return Collections.emptyList();
    }





}

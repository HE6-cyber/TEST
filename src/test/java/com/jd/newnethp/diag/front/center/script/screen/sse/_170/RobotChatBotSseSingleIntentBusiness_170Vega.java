package com.jd.newnethp.diag.front.center.script.screen.sse._170;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.log.core.busilog.BusinessMonitor;
import com.jd.nethp.log.core.domain.BusiTagMonitor;
import com.jd.nethp.log.core.factory.BusiLoggerFactory;
import com.jd.newnethp.diag.front.center.service.screenTool.ChatModelStreamingResponse;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.BusinessAttachment;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 170- 首意图业务逻辑处理
 */
public class RobotChatBotSseSingleIntentBusiness_170Vega extends SingletonScript {


    private final BusinessMonitor monitor = BusiLoggerFactory.getLogger();

    @Autowired
    private VegaService vegaService;

    private static final Map<String,List<String>>    intentActionCodeMap =new HashMap<>();
    static {
        intentActionCodeMap.put("symptom_consult_问诊咨询-症状",Arrays.asList("biz_healthyRecordLoadingCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-疾病",Arrays.asList("biz_healthyRecordLoadingCard"));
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
            logger.info("RobotChatBotSseSingleIntentBusiness_170Vega.run binding={}", JsonUtil.toJSONString(binding));
            resultMap.put("success",false);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            if (!binding.hasVariable("attachment")) {
                logger.error("RobotChatBotSseSingleIntentBusiness_170Vega attachment is null");
                return resultMap;
            }
            screenRecordId = String.valueOf(listener.getScreenItemInfo().getScreenRecordId());
            screenItemId = String.valueOf(listener.getScreenItemInfo().getScreenItemId());
            userPin = listener.getScreenItemInfo().getPin();
            streamChatId = listener.getStreamChatId();
            attachment = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachment");
            logger.info("RobotChatBotSseSingleIntentBusiness_170Vega attachment ==>{}",JsonUtil.toJSONString(attachment));
            if (CollectionUtil.isEmpty(attachment)){
                return resultMap;
            }



            List<BusinessAttachment> intentAttachmentList = getIntentAttachmentList(attachment.get(0),chatKeyWords);
            if (!CollectionUtils.isEmpty(chatKeyWords)){
                listener.putVariable("singleIntentChatKeyWords",chatKeyWords);
            }
            logger.info("RobotChatBotSseSingleIntentBusiness_170Vega intentAttachmentList ==>{}",JsonUtil.toJSONString(intentAttachmentList));
            logger.info("RobotChatBotSseSingleIntentBusiness_170Vega chatKeyWords ==>{}",JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(intentAttachmentList)){
                return resultMap;
            }


            for (BusinessAttachment businessAttachment : intentAttachmentList) {
                // 处理逻辑
                handlerIntentAttachmentBusiness(listener,businessAttachment,chatKeyWords,resList);
            }

            resultMap.put("success",true);
            return resultMap;
        }catch (Throwable ex){
            logger.error("RobotChatBotSseSingleIntentBusiness_170Vega ex",ex);
            return resultMap;
        }finally {
            Map<String,Object> monitorParams =new HashMap<>();
            monitorParams.put("result",resList);
            monitorParams.put("attachmentList",attachment);
            monitorParams.put("chatKeyWords",chatKeyWords);
            monitorParams.put("streamChatId",streamChatId);
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("RobotChatBotSseSingleIntentBusiness_170Vega.run")
                    .businessData(monitorParams)
                    .orderId(screenRecordId)
                    .diagId(screenItemId)
                    .traceId(PfinderContext.getInstance().traceId())
                    .userPin(userPin)
                    .businessQuota("模型首意图逻辑处理返回").level("1").build());
        }
    }




    private void  handlerIntentAttachmentBusiness(ChatbotStreamEventSourceListener listener,BusinessAttachment businessAttachment,Map<String,Object> chatKeyWords,List<JSONObject> resList){
          String  actionCode = businessAttachment.getActionCode();
          String  streamChatId = listener.getStreamChatId();

          logger.info("RobotChatBotSseSingleIntentBusiness_170Vega.handlerIntentAttachmentBusiness==>streamChatId={},actionCode={}",streamChatId,actionCode);
          // 将康档案选择患者卡
          if (Objects.equals(actionCode,"biz_healthyRecordLoadingCard")){
              JSONObject jsonObject = buildHealthyRecordLoadingCard(chatKeyWords, listener);
              if (Objects.nonNull(jsonObject)){
                  resList.add(jsonObject);
                  listener.onAttachmentEvent(Collections.singletonList(jsonObject));
              }
          }else if (Objects.equals(actionCode,"sxx")) {

          }else {
              logger.info("RobotChatBotSseSingleIntentBusiness_170Vega.handlerIntentAttachmentBusiness不支持的actionCode==>streamChatId={},actionCode={}",streamChatId,actionCode);
          }
    }


    /**
     * 构建健康档案选择卡
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private JSONObject   buildHealthyRecordLoadingCard(Map<String,Object> chatKeyWords,ChatbotStreamEventSourceListener listener){
        String  userPin  = listener.getScreenItemInfo().getPin();
        boolean havePatientIds = chatKeyWords.containsKey("patient_id");
        if (!havePatientIds){
            return null;
        }
        List<Long>  patientIds = (List<Long>) chatKeyWords.getOrDefault("patient_id",new ArrayList<>());
        if (CollectionUtil.isEmpty(patientIds)){
            return null;
        }
        Long  patientId = patientIds.get(0);
        Map<String,Object> fassMap =new HashMap<>();
        fassMap.put("patient_id",patientId);
        fassMap.put("userPin",userPin);
        Object object = vegaService.executeScript("RobotBuildHealthyRecordLoadingAttachment",fassMap);

        if (Objects.isNull(object)){
            return null;
        }
        return (JSONObject) object;

    }








    private  List<BusinessAttachment> getIntentAttachmentList(ChatModelStreamingResponse.Attachment attachment,Map<String,Object> chatKeyWords) {
        if (StringUtil.isBlank(attachment.getContent())) {
            return new ArrayList<>();
        }
        if (!Objects.equals("single_intent",attachment.getType())){
            return new ArrayList<>();
        }
        JSONObject jsonObject = (JSONObject) JSON.parseArray(attachment.getContent()).get(0);
        extractedKeywords(chatKeyWords,jsonObject);
        final JSONArray intentArray = jsonObject.getJSONArray("intent");
        if (CollectionUtil.isEmpty(intentArray)) {
            return null;
        }
        String intent = (String) intentArray.get(0);
        chatKeyWords.put("intent_key",intent);
        String subcommand = jsonObject.getString("subcommand");
        chatKeyWords.put("subcommand_key",subcommand);
        String newIntentAttachment = intent+"_"+subcommand;

        List<String> actionCodes = intentActionCodeMap.getOrDefault(newIntentAttachment,new ArrayList<>());
        if (CollectionUtils.isEmpty(actionCodes)){
            actionCodes = intentActionCodeMap.getOrDefault(intent,new ArrayList<>());
        }
        if (CollectionUtil.isEmpty(actionCodes)){
            return new ArrayList<>();
        }
        List<BusinessAttachment> attachmentList =new ArrayList<>();
        for (String actionCode : actionCodes) {
            BusinessAttachment businessAttachment =new BusinessAttachment();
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
        if (Objects.isNull(jsonObject)){
            return;
        }
        // 问诊记录Id
        if (jsonObject.containsKey("patient_id")){
            final JSONArray patient_ids = jsonObject.getJSONArray("patient_id");
            if (CollectionUtil.isNotEmpty(patient_ids)) {
                chatKeyWords.put("patient_id", patient_ids);
            }
        }
    }





}

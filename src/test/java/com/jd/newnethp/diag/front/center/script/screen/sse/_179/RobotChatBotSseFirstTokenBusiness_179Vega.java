package com.jd.newnethp.diag.front.center.script.screen.sse._179;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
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
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.impl.ChatbotStreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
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
import java.util.stream.Collectors;

/**
 * 177- 首token 业务逻辑处理
 */
public class RobotChatBotSseFirstTokenBusiness_179Vega extends SingletonScript {

    private final BusinessMonitor monitor = BusiLoggerFactory.getLogger();
    @Autowired
    private PatientInfoQueryExportServiceRpc  patientInfoQueryExportServiceRpc;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;


    @Autowired
    private VegaService vegaService;

    private static final List<String>  INTENT_TYPE = Arrays.asList("single_intent","card_chief");

    private static final Map<String,List<String>>    intentActionCodeMap =new HashMap<>();
    static {
        intentActionCodeMap.put("symptom_consult_问诊咨询",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-症状",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-疾病",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-效果不佳",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("symptom_consult_问诊咨询-其他",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("shop_assistant_导购-药品",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("shop_assistant_导购-商品对比",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("report_parse_报告解读",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("manual_service_真人卡片-医生",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("manual_service_真人卡片-营养师", Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("manual_service_真人卡片-药师", Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("diagnosis_assistant_导诊",Arrays.asList("biz_healthyRecordCard"));
        intentActionCodeMap.put("product_info_consult",Arrays.asList("biz_healthyRecordCard"));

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
            logger.info("RobotChatBotSseFirstTokenBusiness_179Vega.run binding={}", JsonUtil.toJSONString(binding));
            resultMap.put("success",false);
            ChatbotStreamEventSourceListener listener = (ChatbotStreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            if (!binding.hasVariable("attachment")) {
                logger.error("RobotChatBotSseFirstTokenBusiness_179Vega attachment is null");
                return resultMap;
            }
            screenRecordId = String.valueOf(listener.getScreenItemInfo().getScreenRecordId());
            screenItemId = String.valueOf(listener.getScreenItemInfo().getScreenItemId());
            userPin = listener.getScreenItemInfo().getPin();
            streamChatId = listener.getStreamChatId();


            attachment = (List<ChatModelStreamingResponse.Attachment>) binding.getVariable("attachment");
            logger.info("RobotChatBotSseFirstTokenBusiness_179Vega attachment ==>{}",JsonUtil.toJSONString(attachment));
            if (CollectionUtil.isEmpty(attachment)){
                return resultMap;
            }

            List<BusinessAttachment> intentAttachmentList = getIntentAttachmentList(attachment,chatKeyWords);
            logger.info("RobotChatBotSseFirstTokenBusiness_179Vega intentAttachmentList ==>{}",JsonUtil.toJSONString(intentAttachmentList));
            logger.info("RobotChatBotSseFirstTokenBusiness_179Vega chatKeyWords ==>{}",JsonUtil.toJSONString(chatKeyWords));
            if (CollectionUtil.isEmpty(intentAttachmentList)){
                return resultMap;
            }
            ChatBotDetailQaInfo detailedQaInfoCache = listener.getVariable("chatBotDetailQaInfo",ChatBotDetailQaInfo.class);
            boolean detailedQaRunning = isDetailedQaRunning(detailedQaInfoCache);
            logger.info("RobotChatBotSseFirstTokenBusiness_179Vega detailedQaRunning ==>{},detailedQaInfoCache={}",detailedQaRunning,JsonUtil.toJSONString(detailedQaInfoCache));
            for (BusinessAttachment businessAttachment : intentAttachmentList) {
                // 处理逻辑
                if (detailedQaRunning && Objects.equals(businessAttachment.getActionCode(),"biz_healthyRecordCard")){
                    continue;
                }
                try {
                    handlerFirstTokenAttachmentBusiness(listener,businessAttachment,chatKeyWords,resList,detailedQaInfoCache);
                }catch (Throwable ex){
                    logger.error("RobotChatBotSseFirstTokenBusiness_179Vega actionCode ex",ex);
                }
            }
            resultMap.put("success",true);
            return resultMap;
        }catch (Throwable ex){
            logger.error("RobotChatBotSseFirstTokenBusiness_179Vega ex",ex);
            return resultMap;
        }finally {
            Map<String,Object> monitorParams =new HashMap<>();
            monitorParams.put("result",resList);
            monitorParams.put("attachmentList",attachment);
            monitorParams.put("chatKeyWords",chatKeyWords);
            monitorParams.put("streamChatId",streamChatId);
            monitor.infoBusiness(BusiTagMonitor.builder().businessTime(System.currentTimeMillis())
                    .classMethods("RobotChatBotSseFirstTokenBusiness_179Vega.run")
                    .businessData(monitorParams)
                    .orderId(screenRecordId)
                    .diagId(screenItemId)
                    .traceId(PfinderContext.getInstance().traceId())
                    .userPin(userPin)
                    .businessQuota("模型首token逻辑处理返回").level("1").build());
        }
    }

    private static boolean isDetailedQaRunning(ChatBotDetailQaInfo detailedQaInfoCache) {
        boolean detailedQaRunning = false;
        List<String>  inDetailedQaStatus = Arrays.asList("running");
        if (Objects.nonNull(detailedQaInfoCache) ){
            Integer remainRounds = detailedQaInfoCache.getRemainingRound();
            boolean isRemainRounds =Objects.nonNull(remainRounds) && remainRounds>1;
            if (isRemainRounds && inDetailedQaStatus.contains(detailedQaInfoCache.getDetailedAaStatus())){
                detailedQaRunning =true;
            }
        }
        return detailedQaRunning;
    }


    private void  handlerFirstTokenAttachmentBusiness(ChatbotStreamEventSourceListener listener,BusinessAttachment businessAttachment,Map<String,Object> chatKeyWords,List<JSONObject> resList,ChatBotDetailQaInfo detailedQaInfoCache){
          String  actionCode = businessAttachment.getActionCode();
          String  streamChatId = listener.getStreamChatId();

          logger.info("RobotChatBotSseFirstTokenBusiness_179Vega.handlerIntentAttachmentBusiness==>streamChatId={},actionCode={}",streamChatId,actionCode);
          // 将康档案选择患者卡
          if (Objects.equals(actionCode,"biz_healthyRecordCard")){
              List<JSONObject> jsonObject = buildHealthyRecordCard(chatKeyWords, listener,detailedQaInfoCache);
              if (Objects.nonNull(jsonObject)){
                  resList.addAll(jsonObject);
                  listener.onAttachmentEvent(jsonObject);
              }
          }else {
              logger.info("RobotChatBotSseFirstTokenBusiness_179Vega.handlerIntentAttachmentBusiness不支持的actionCode==>streamChatId={},actionCode={}",streamChatId,actionCode);
          }
    }


    /**
     * 构建健康档案选择卡
     * @param chatKeyWords
     * @param listener
     * @return
     */
    private List<JSONObject>  buildHealthyRecordCard(Map<String,Object> chatKeyWords,ChatbotStreamEventSourceListener listener,ChatBotDetailQaInfo detailedQaInfoCache){
        String  userPin  = listener.getScreenItemInfo().getPin();
        Long  screenRecordId = listener.getScreenItemInfo().getScreenRecordId();
        JSONObject customBiz = listener.getVariable("customBiz", JSONObject.class);
        if(MapUtils.isNotEmpty(customBiz) && (Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentGraphicService") ||
                Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentBottomGraphicServicePatientSelect"))
                && Objects.equals(customBiz.getString("action"),"pushPatientAndService")){
            if(Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentGraphicService")){
                List<PatientBaseInfoDTO> graphicServicePatientList = listener.getVariable("graphicServicePatientList",List.class);
                if(CollectionUtil.isEmpty(graphicServicePatientList)){
                    return null;
                }else{
                    chatKeyWords.put("patient_id",Lists.newArrayList(graphicServicePatientList.get(0).getPatientId()));
                }
            }else if(Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentBottomGraphicServicePatientSelect")){
                chatKeyWords.put("patient_id",Lists.newArrayList(customBiz.get("patientId")));
            }

        }
        boolean havePatientIds = chatKeyWords.containsKey("patient_id");
        String doctorId = null;
        if (!havePatientIds){
            return null;
        }
        List<Long>  patientIds = (List<Long>) chatKeyWords.getOrDefault("patient_id",new ArrayList<>());
        if (CollectionUtil.isEmpty(patientIds)){
            return null;
        }
        Long patientId = patientIds.get(0);

        PatientBaseInfoDTO patientBaseInfoDTO = listener.getVariable("query_patientBaseInfoDTO",PatientBaseInfoDTO.class);
        if(listener.getScreenItemInfo().getExtInfo()!=null && listener.getScreenItemInfo().getExtInfo().containsKey("doctorId")){
            doctorId =listener.getScreenItemInfo().getExtInfo().get("doctorId").toString();
        }

        String bizCode = listener.getVariable("bizCode", String.class);
        String lastQuery = null;
        if (Objects.equals(bizCode,"healthyRecordPatientSelect")){
            lastQuery= listener.getVariable("lastQuery",String.class);
        }
        // 如果是详细问诊，则取进入详细问诊进入时候的query  // 后面抽出一个公共方法
        if (Objects.nonNull(detailedQaInfoCache)){
            String query = detailedQaInfoCache.getQuery();
            if (StringUtil.isNotBlank(query)){
                ChatbotStreamQueryParam queryParam = JsonUtil.parseObject(query,ChatbotStreamQueryParam.class);
                String type = queryParam.getType();
                if (Objects.equals(type,"text")){
                    lastQuery = queryParam.getContent();
                }else if (Objects.equals(type,"template2")){
                    final JSONObject jsonObject = JSON.parseObject(queryParam.getContent());
                    lastQuery = jsonObject.getString("text");
                }
            }
        }
        if (StringUtil.isBlank(lastQuery)){
            String screenRecordLastUserMsgKey = RobotRedisKeyUtil.getScreenRecordLastUserMsgKey(screenRecordId, userPin);
            lastQuery = jimRedisService.get(screenRecordLastUserMsgKey);
        }
        Map<String,Object> fassMap =new HashMap<>();
        fassMap.put("patientId",patientId);
        fassMap.put("lastQuery",lastQuery);
        fassMap.put("patientName",patientBaseInfoDTO.getPatientNameMask());
        fassMap.put("listener",listener);

        List<JSONObject> list = Lists.newArrayList();
        Object object = null;
        if(MapUtils.isNotEmpty(customBiz)
                && (Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentGraphicService") ||
                Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentBottomGraphicServicePatientSelect"))
                && Objects.equals(customBiz.getString("action"),"pushPatientAndService")){
            if(Objects.equals(customBiz.getString("bizCode"),"doctorHomeAgentBottomGraphicServicePatientSelect")){
                fassMap.put("patientId",customBiz.get("patientId"));
                fassMap.put("patientName",customBiz.get("patientName"));
            }
            object = vegaService.executeScript("RobotBuildDoctorHomeBottomGraphicServiceHealthyRecordBizVega", fassMap);
            if (Objects.isNull(object)){
                return null;
            }
            return (List<JSONObject>) object;
        }else{
            object = vegaService.executeScript("RobotBuildHealthyRecordCardAttachment", fassMap);
            if (Objects.isNull(object)){
                return null;
            }

            list.add((JSONObject) object);
        }
        return list;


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
                actionCodes = intentActionCodeMap.getOrDefault(intent,new ArrayList<>());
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





}

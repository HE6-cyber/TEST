package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.global.id.SnowFlakeGenerator;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.service.patient.order.AITriageService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.SubmitDiagExportRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamRequestParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.context.ChatbotFlowProcessContext;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ImgUrlExtractUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.trade.center.export.core.dto.submit.DiagOrderSubmitDTO;
import com.jd.newnethp.trade.center.export.core.param.submit.param.DiagOrderParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @ClassName BuildDetailedEntryDataInfoAttachment
 * @Author gaoyanguo3
 * @Description 详细问诊 进入逻辑处理
 * @Date 14:39 2025/4/17
 **/
public class BuildDetailedInquiryEntryDataAttachment extends SingletonScript {




    @Autowired
    private RobotDetailedQaCacheUtils robotDetailedQaCacheUtils;

    @Autowired
    private SubmitDiagExportRpc submitDiagExportRpc;

    @Autowired
    private AITriageService aiTriageService;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JimRedisService jimRedisService;


    private static final List<String>  detailed_end_list = Arrays.asList("-1","end");




    @Override
    public Object run(Binding binding) {
        boolean isSuccess = false;
        StreamEventSourceListener  listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        ChatbotFlowProcessContext processContext = (ChatbotFlowProcessContext) binding.getVariable(RobotConstants.CHAT_BOT_FLOW_CONTEXT);
        try {
            logger.info("BuildDetailedInquiryEntryDataAttachment.run binding={}", JsonUtil.toJSONString(binding));

            String detailedAaStatus = processContext.getChatKeyWords("detailed_qa_status", String.class);
            if (StringUtil.isBlank(detailedAaStatus)){
                logger.error("BuildDetailedInquiryEntryDataAttachment.run  detailedAaStatus为空");
                return null;
            }
            if (!Objects.equals(detailedAaStatus,"start")){
                logger.error("BuildDetailedInquiryEntryDataAttachment.run  detailedAaStatus不是start");
                return null;
            }
            String  userPin = listener.getScreenItemInfo().getPin();
            Long screenRecord = listener.getScreenItemInfo().getScreenRecordId();
            // 这里需要拦截下，如果已经在详细问诊中了，但是模型还是返回start,则直接按照返回
            ChatBotDetailQaInfo detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecord);
            logger.info("BuildDetailedInquiryEntryDataAttachment.run  curr_detailedQaInfoCache={}",JsonUtil.toJSONString(detailedQaInfoCache));
            if (Objects.nonNull(detailedQaInfoCache) && !detailed_end_list.contains(detailedQaInfoCache.getDetailedAaStatus())){
                logger.info("BuildDetailedInquiryEntryDataAttachment.run  curr_detailedQaInfoCache={}",JsonUtil.toJSONString(detailedQaInfoCache));
                return null;
            }
            Long patientId = null;
            Map patientInfo = processContext.getCompResult(RobotConstants.PATIENT_SELECT_RESULT, Map.class);
            if (MapUtil.isNotEmpty(patientInfo)){
                patientId = (Long) patientInfo.getOrDefault("pid", null);
            }
            long detailedId = SnowFlakeGenerator.getInstance().nextId();
            ChatBotDetailQaInfo chatBotDetailQaInfo =new ChatBotDetailQaInfo();
            chatBotDetailQaInfo.setDetailedQaId(detailedId);
            chatBotDetailQaInfo.setDetailedAaStatus("start");
            chatBotDetailQaInfo.setPatientId(patientId);


            Map intentMap = processContext.getCompResult(RobotConstants.INTENT_IDENTITY_RESULT_KEY, Map.class);
            String intentKey = null;
            String  subcommandKey = null;
            if (MapUtil.isNotEmpty(intentMap)){
                 intentKey = (String) intentMap.get("intent");
                 subcommandKey = (String) intentMap.get("subcommand");
            }
            chatBotDetailQaInfo.setIntent(intentKey);
            chatBotDetailQaInfo.setSubcommand(subcommandKey);
            listener.putVariable("isDetailedQaStart",true);

            // 调用订单接口创建问诊单
            try {
                String detailedDiagVDoctorConfig = duccUtil.getStringConfig(DuccResource.SCREENTOOL_CONFIG, "screen_chatbot_detailed_diag_v_doctor_config");
                Map<String,Object>  doctorConfig  = JsonUtil.parseObject(detailedDiagVDoctorConfig,Map.class);
                // 提取主诉
                Map<String, String> submitDiseaseInfo = getSubmitDiseaseInfo(listener);
                String entryQuery= submitDiseaseInfo.getOrDefault("diseaseDesc","");
                if (StringUtil.isNotBlank(entryQuery)){
                    String chiefComplaintInfoKey = RobotRedisKeyUtil.getDetailedQaFirstQueryInfoKey(listener.getScreenItemInfo().getScreenItemId(), String.valueOf(detailedId));
                    jimRedisService.setEx(chiefComplaintInfoKey,entryQuery,7, TimeUnit.DAYS);
                }
                DiagOrderSubmitDTO diagOrderSubmitDTO = getDiagOrderSubmitDTO(patientId, listener, detailedId,submitDiseaseInfo, doctorConfig);
                chatBotDetailQaInfo.setDiagId(diagOrderSubmitDTO.getDiagId());
                chatBotDetailQaInfo.setOrderId(diagOrderSubmitDTO.getOrderId());
                chatBotDetailQaInfo.setDiagCreateTime(System.currentTimeMillis());

                ChatbotStreamQueryParam userQuery = listener.getParam().getQuery();
                String customJsonData = userQuery.getCustomJsonData();
                JSONObject  customJsonDataObj =new JSONObject();
                if (StringUtil.isNotBlank(customJsonData)){
                    customJsonDataObj =JsonUtil.parseObject(customJsonData);
                }
                customJsonDataObj.put("diagId",diagOrderSubmitDTO.getDiagId());
                userQuery.setCustomJsonData(ChatbotJsonUtils.toJSONString(customJsonDataObj));


                Map triageResult=  getAITriageResult(submitDiseaseInfo, listener,diagOrderSubmitDTO.getDiagId(),patientId);
                Map<String,Object>  triageResultForDetailedDiag =new HashMap<>();
                triageResultForDetailedDiag.put("detailedDiagTriageResult",triageResult);
                listener.onCustomBizDataEvent(triageResultForDetailedDiag);
                listener.putVariable("detailedDiagTriageResult",triageResult);

            }catch (Throwable ex){
                logger.error("BuildDetailedInquiryEntryDataAttachment.run submitOrder error",ex);
                Profiler.businessAlarm("UmpCustom_detailed_submitOrder_Error", String.format("UmpCustom_detailed_submitOrder_Error error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), ex.getMessage()));
            }
            chatBotDetailQaInfo.setDetailedStartTime(System.currentTimeMillis());
            robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecord,chatBotDetailQaInfo);
            listener.putVariable("chatBotDetailQaInfo",chatBotDetailQaInfo);



            JSONObject jsonObject = new JSONObject();
            jsonObject.put("success",true);
            return jsonObject;
        }catch (Throwable ex){
            logger.error("BuildDetailedInquiryEntryDataAttachment.run ex",ex);
            return  null;
        }finally {
            logger.info("BuildDetailedInquiryEntryDataAttachment.run finished isSuccess={}",isSuccess);
        }

    }

    /**
     * 进入详细问诊设置分针科室
     *
     * @param submitDiseaseInfo
     * @param listener
     * @return
     */
    private Map getAITriageResult(Map<String, String> submitDiseaseInfo, StreamEventSourceListener listener,Long diagId,Long patientId) {
        TriageDepartmentDTO defaultTriageDepartment = new TriageDepartmentDTO();
        defaultTriageDepartment.setFirstDepartmentId(85L);
        defaultTriageDepartment.setFirstDepartmentName("全科");
        defaultTriageDepartment.setSecondDepartmentId(7300230L);
        defaultTriageDepartment.setSecondDepartmentName("全科");
        try {
            String diseaseDesc = submitDiseaseInfo.get("diseaseDesc");
            if (StringUtil.isNotBlank(diseaseDesc)){
                TriageDepartmentParam triageDepartmentParam = new TriageDepartmentParam();
                triageDepartmentParam.setUserPin(listener.getScreenItemInfo().getPin());
                triageDepartmentParam.setDiseaseDesc(diseaseDesc);
                triageDepartmentParam.setPatientId(patientId);
                String triageId = listener.getScreenItemInfo().getScreenRecordId()+"_"+diagId;
                triageDepartmentParam.setTriageId(triageId);
                TriageDepartmentDTO result = aiTriageService.getAITriageResult(triageDepartmentParam);
                logger.info("BuildDetailedInquiryEntryDataAttachment.run  getAITriageResult result={}",JsonUtil.toJSONString(result));
                if (Objects.nonNull(result)){
                    defaultTriageDepartment = result;
                }
            }
        }catch (Throwable ex){
            logger.error("BuildDetailedInquiryEntryDataAttachment.run  getAITriageResult ex",ex);
        }
        return JsonUtil.parseObject(JsonUtil.toJSONString(defaultTriageDepartment),Map.class);
    }


    private Map<String,String>   getSubmitDiseaseInfo(StreamEventSourceListener listener){
        Map<String,String>   diseaseMap =new HashMap<>();
        ChatbotStreamRequestParam streamRequestParam = listener.getParam();
        ChatbotStreamQueryParam query = streamRequestParam.getQuery();
        if (Objects.equals(query.getType(),"text")){
            diseaseMap.put("diseaseDesc",query.getContent());
        }else if (Objects.equals(query.getType(),"image")){
            String imgUrl = ImgUrlExtractUtils.extractImagePaths(query.getUrl());
            diseaseMap.put("diseasePic",imgUrl);
        }else if (Objects.equals(query.getType(),"template2")){
            JSONObject jsonObject = JSON.parseObject(query.getContent());
            String text = jsonObject.getString("text");
            diseaseMap.put("diseaseDesc",text);
            String url = jsonObject.getString("imgUrl");
            String imgUrl = ImgUrlExtractUtils.extractImagePaths(url);
            diseaseMap.put("diseasePic",imgUrl);
        }
        return diseaseMap;
    }






    /**
     * 提单
     * @param patientId
     * @param listener
     * @param detailedId
     * @return
     */
    private DiagOrderSubmitDTO getDiagOrderSubmitDTO(Long patientId, StreamEventSourceListener listener, long detailedId,Map<String, String> submitDiseaseInfo,Map<String,Object> doctorConfig) {
        DiagOrderParam diagOrderParam =new DiagOrderParam();
        diagOrderParam.setBusinessScene("843");
        diagOrderParam.setChannel(2);
        diagOrderParam.setPatientId(patientId);
        diagOrderParam.setPayType(4);
        diagOrderParam.setSource(1);
        diagOrderParam.setTenantType("JD8888");
        diagOrderParam.setUserPin(listener.getScreenItemInfo().getPin());
        Long productId  = (Long) doctorConfig.get("skuId");
        diagOrderParam.setProductId(productId);


        diagOrderParam.setDiseasePic(submitDiseaseInfo.getOrDefault("diseasePic",""));
        diagOrderParam.setDiseaseDesc(submitDiseaseInfo.getOrDefault("diseaseDesc",""));
        Map<String,Object>  paramExtendData =new HashMap<>();
        paramExtendData.put("gid", listener.getScreenItemInfo().getSid());
        paramExtendData.put("userPhone","-1");
        paramExtendData.put("businessId",String.valueOf(detailedId));
        diagOrderParam.setParamExtendData(ChatbotJsonUtils.toJSONString(paramExtendData));

        Map<String,Object> businessExtendData =new HashMap<>();
        businessExtendData.put("aiBusinessId",listener.getScreenItemInfo().getScreenRecordId());
        try {
            ScreenItemInfo screenItemInfo = listener.getScreenItemInfo();
            String url = screenItemInfo.getUrl();
            String currentBizCode = CreateServiceUtil.getValueFromUrl(url, ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            if (Objects.equals(currentBizCode,"HYTask")){
                String encodeId = CreateServiceUtil.getValueFromUrl(url, "encodeId");
                businessExtendData.put("encodeId",encodeId);
            }
        }catch (Throwable ex){
            logger.error("BuildDetailedInquiryEntryDataAttachment.getDiagOrderSubmitDTO ex",ex);
        }


        diagOrderParam.setBusinessExtendData(ChatbotJsonUtils.toJSONString(businessExtendData));
        DiagOrderSubmitDTO diagOrderSubmitDTO = submitDiagExportRpc.submitOrder(diagOrderParam);
        return diagOrderSubmitDTO;
    }










}

package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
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
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.strategy.util.CreateServiceUtil;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ChatbotJsonUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.ImgUrlExtractUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotDetailedQaCacheUtils;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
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
 * @Description 详细问诊 进入卡片
 * @Date 14:39 2025/4/17
 **/
public class BuildDetailedEntryDataInfoAttachment extends SingletonScript {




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

    private static final Map<String,String>   TEXT_FLAG_MAP = new HashMap<>();

    private static final List<String>  detailed_end_list = Arrays.asList("-1","end");

    static {
        TEXT_FLAG_MAP.put("entry","已进入详细问答");
    }

    private static final List<Long>  showDetailedEntryItemIds  = Arrays.asList(165L,177L);


    @Override
    public Object run(Binding binding) {
        boolean isSuccess = false;
        String dataFlag = (String) binding.getVariable("dataFlag");
        StreamEventSourceListener  listener = (StreamEventSourceListener) binding.getVariable("listener");
        Map<String,Object> chatKeyWords =new HashMap<>();
        try {
            logger.info("BuildDetailedEntryDataInfoAttachment.run binding={}", JsonUtil.toJSONString(binding));

            if (!binding.hasVariable("dataFlag")){
                logger.error("BuildDetailedEntryDataInfoAttachment.run  dataFlag为空");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (!TEXT_FLAG_MAP.containsKey(dataFlag)){
                logger.error("BuildDetailedEntryDataInfoAttachment.run  dataFlag值不正确");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (Objects.isNull(listener)){
                logger.error("BuildDetailedEntryDataInfoAttachment.run  listener为空");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            chatKeyWords = listener.getVariable("singleIntentChatKeyWords",Map.class);

            String  detailedAaStatus = (String) chatKeyWords.get("detailed_qa_status");
            if (StringUtil.isBlank(detailedAaStatus)){
                logger.error("BuildDetailedEntryDataInfoAttachment.run  detailedAaStatus为空");
                return null;
            }
            if (!Objects.equals(detailedAaStatus,"start")){
                logger.error("BuildDetailedEntryDataInfoAttachment.run  detailedAaStatus不是start");
                return null;
            }
            String  userPin = listener.getScreenItemInfo().getPin();
            Long screenRecord = listener.getScreenItemInfo().getScreenRecordId();
            // 这里需要拦截下，如果已经在详细问诊中了，但是模型还是返回start,则直接按照返回
            ChatBotDetailQaInfo detailedQaInfoCache = robotDetailedQaCacheUtils.getDetailedQaInfoCache(userPin, screenRecord);
            logger.info("BuildDetailedEntryDataInfoAttachment.run  curr_detailedQaInfoCache={}",JsonUtil.toJSONString(detailedQaInfoCache));
            if (Objects.nonNull(detailedQaInfoCache) && !detailed_end_list.contains(detailedQaInfoCache.getDetailedAaStatus())){
                logger.info("BuildDetailedEntryDataInfoAttachment.run  curr_detailedQaInfoCache={}",JsonUtil.toJSONString(detailedQaInfoCache));
                return null;
            }

            Long patientId = (Long) chatKeyWords.getOrDefault("patientId",null);
            long detailedId = SnowFlakeGenerator.getInstance().nextId();
            ChatBotDetailQaInfo chatBotDetailQaInfo =new ChatBotDetailQaInfo();
            chatBotDetailQaInfo.setDetailedQaId(detailedId);
            chatBotDetailQaInfo.setDetailedAaStatus("start");
            chatBotDetailQaInfo.setPatientId(patientId);
            ChatbotStreamQueryParam query  = listener.getParam().getQuery();
            chatBotDetailQaInfo.setQuery(ChatbotJsonUtils.toJSONString(query));
            String intentKey = (String) chatKeyWords.getOrDefault("intent_key", null);
            chatBotDetailQaInfo.setIntent(intentKey);
            String subcommandKey = (String) chatKeyWords.getOrDefault("subcommand_key", null);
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
                logger.error("BuildDetailedEntryDataInfoAttachment.run submitOrder error",ex);
                Profiler.businessAlarm("UmpCustom_detailed_submitOrder_Error", String.format("UmpCustom_detailed_submitOrder_Error error, logId=%s, error=%s", MDC.get(SystemConstant.RX_LOGID), ex.getMessage()));
            }
            chatBotDetailQaInfo.setDetailedStartTime(System.currentTimeMillis());
            robotDetailedQaCacheUtils.updateDetailedQaInfoCache(userPin,screenRecord,chatBotDetailQaInfo);
            listener.putVariable("chatBotDetailQaInfo",chatBotDetailQaInfo);

            Long screenItemId = listener.getScreenItemInfo().getScreenItemId();
            if (!showDetailedEntryItemIds.contains(screenItemId)){
                logger.info("BuildDetailedEntryDataInfoAttachment.run 该流程不需要展示详细问诊进入卡片 itemId={}",screenItemId);
                return null;
            }


            JSONObject jsonObject = new JSONObject();
            jsonObject.put("data",buildEntryOrExitDetailedQaCard(dataFlag));
            jsonObject.put("code", "00010264");
            jsonObject.put("position", "prefix");
            jsonObject.put("breaked",true);
            isSuccess =true;
            return jsonObject;
        }catch (Throwable ex){
            logger.error("BuildDetailedEntryDataInfoAttachment.run ex",ex);
            return  null;
        }finally {
            logger.info("BuildDetailedEntryDataInfoAttachment.run finished isSuccess={}",isSuccess);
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
                logger.info("BuildDetailedEntryDataInfoAttachment.run  getAITriageResult result={}",JsonUtil.toJSONString(result));
                if (Objects.nonNull(result)){
                    defaultTriageDepartment = result;
                }
            }
        }catch (Throwable ex){
            logger.error("BuildDetailedEntryDataInfoAttachment.run  getAITriageResult ex",ex);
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
            logger.error("BuildDetailedEntryDataInfoAttachment.getDiagOrderSubmitDTO ex",ex);
        }


        diagOrderParam.setBusinessExtendData(ChatbotJsonUtils.toJSONString(businessExtendData));
        DiagOrderSubmitDTO diagOrderSubmitDTO = submitDiagExportRpc.submitOrder(diagOrderParam);
        return diagOrderSubmitDTO;
    }


    private JSONObject  buildEntryOrExitDetailedQaCard(String dataFlag){
        String text = TEXT_FLAG_MAP.get(dataFlag);
        JSONObject  jsonObject =new JSONObject();
        jsonObject.put("text",text);
        jsonObject.put("dataFlag",dataFlag);
        return jsonObject;
    }







}

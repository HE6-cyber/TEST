package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.ScreenRecordConstant;
import com.jd.newnethp.diag.front.center.common.utils.HttpUtil;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.service.patient.order.AITriageService;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.RecommendDoctorServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.ChatBotDetailQaInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.param.ChatbotStreamQueryParam;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.screenTool.util.RobotRedisKeyUtil;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jdh.user.front.jsf.export.dto.DoctorListResultDTO;
import com.jdh.user.front.jsf.export.dto.GetDoctorListBySearchParamDTO;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @author lijinzhao6
 * @description: 构建推荐医生卡片附件
 * @date 2025/3/26 13:35
 */
public class RobotBuildRecommendDoctorAttachment extends SingletonScript {

    @Autowired
    private RecommendDoctorServiceRpc recommendDoctorServiceRpc;
    @Autowired
    private AITriageService aiTriageService;

    @Autowired
    private JimRedisService jimRedisService;

    private static final List<String>   SUBMIT_ORDER_BIZ_LIST = Arrays.asList("inquiryGuide_default","HYJump","selectPatientHealthyRecord","DJJump");

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;



    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildRecommendDoctorAttachment -> run | binding:{}", JSON.toJSONString(binding));
        Map<String, Object> chatKeyWords = (Map<String, Object>) binding.getVariable("chatKeyWords");
        ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
        String streamChatId = (String) binding.getVariable("streamChatId");
        String clickEvent = (String) binding.getVariable("clickEvent");
        StreamEventSourceListener listener = null;
        if (binding.hasVariable(RobotConstants.CHAT_BOT_SSE_LISTENER)) {
            listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
        }
        Boolean detailedIng = false;
        if (binding.hasVariable("detailedIng")) {
            detailedIng = (Boolean) binding.getVariable("detailedIng");
        }
        JSONObject bizResultObj = null;
        if (binding.hasVariable("bizResultObj")) {
            bizResultObj = (JSONObject) binding.getVariable("bizResultObj");
        }
        // 用户切换或者模型选择的pid
        Long patientId = null;
        if (binding.hasVariable("patientId")){
            patientId = (Long) binding.getVariable("patientId");
        }

        final JSONObject jsonObject = executeRecommendDoctor(chatKeyWords, screenItemInfo, streamChatId, clickEvent,
                bizResultObj,patientId,detailedIng,listener);
        logger.info("RobotBuildRecommendDoctorAttachment -> run | jsonObject:{}", JSON.toJSONString(jsonObject));
        return jsonObject;
    }


    private JSONObject executeRecommendDoctor(Map<String, Object> chatKeyWords, ScreenItemInfo screenItemInfo, String streamChatId, String clickEvent,
                                              JSONObject bizResultObj,Long patientId,Boolean detailedIng,StreamEventSourceListener listener) {
        JSONObject attachment = new JSONObject();
        String querySentence = null;
        Long secondDeptId = null;
        TriageDepartmentDTO aiTriageResult = null;

        String chief_complaint = getChiefComplaint(chatKeyWords, screenItemInfo, listener);
        logger.info("RobotBuildRecommendDoctorAttachment -> run chief_complaint={}",chief_complaint);

        //优先医生姓名>医院>科室>地区
        if (chatKeyWords.containsKey("doctor")) {
            querySentence = chatKeyWords.get("doctor").toString();
        } else if (chatKeyWords.containsKey("hospital")) {
            querySentence = chatKeyWords.get("hospital").toString();
        } else if (chatKeyWords.containsKey("department")) {
            querySentence = chatKeyWords.get("department").toString();
        } else if (chatKeyWords.containsKey("area")) {
            querySentence = chatKeyWords.get("area").toString();
        } else {
            TriageDepartmentParam triageDepartmentParam = new TriageDepartmentParam();
            triageDepartmentParam.setUserPin(screenItemInfo.getPin());
            triageDepartmentParam.setDiseaseDesc(chief_complaint);
            triageDepartmentParam.setTriageId(screenItemInfo.getScreenRecordId().toString());
            logger.info("RobotChatbotSse165BuildRecommendMaterialVega -> executeRecommendDoctor | triageDepartmentParam={}", JsonUtil.toJSONString(triageDepartmentParam));
            aiTriageResult = aiTriageService.getAITriageResult(triageDepartmentParam);
            logger.info("RobotChatbotSse165BuildRecommendMaterialVega -> executeRecommendDoctor | aiTriageResult={}", JsonUtil.toJSONString(aiTriageResult));
            if (Objects.nonNull(aiTriageResult)) {
                if (Objects.nonNull(aiTriageResult.getSecondDepartmentId())) {
                    secondDeptId = aiTriageResult.getSecondDepartmentId();
                    querySentence = aiTriageResult.getSecondDepartmentName();
                }
            }
            //最终兜底全科
            if (StringUtil.isBlank(querySentence)) {
                querySentence = "全科";
            }
        }
        logger.info("RobotChatbotSse165BuildRecommendMaterialVega -> executeRecommendDoctor | querySentence:{}", querySentence);
        List<JSONObject> tabList = new ArrayList<>();

        //出推荐医生卡片
        JSONObject data = new JSONObject();
        data.put("tabsList", tabList);
        data.put("nativeId", "00010255");
        data.put("title", "根据您的情况，为您推荐以下医生服务：");
        String type = Objects.equals(detailedIng,true)?"1":"2";
        Map<String,Object> buriedPointParameter =new HashMap<>();
        try {
            String bizCode = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            buriedPointParameter.put("biz",bizCode);
        }catch (Throwable ex){}
        buriedPointParameter.put("detailedIng", type);
        data.put("buriedPointParameter",buriedPointParameter);


        attachment.put("code", "RecommendDoctorCard2");
        attachment.put("nativeId","00010214");
        attachment.put("data", data);
        attachment.put("position", "suffix");



        JSONObject res = new JSONObject();
        res.put("attachment", attachment);
        if (Objects.nonNull(aiTriageResult)) {
            res.put("aiTriageResult", aiTriageResult);
        }

        //极速+定向
        final JSONObject tab1 = getJiSuAndDingXiangCardCondition(streamChatId, querySentence, secondDeptId, clickEvent, bizResultObj,
                chatKeyWords,screenItemInfo,patientId,chief_complaint);

        tabList.add(tab1);
        //挂号单独的条件
        if (chatKeyWords.containsKey("guahaoSummaryQuery")) {
            querySentence = chatKeyWords.get("guahaoSummaryQuery").toString();
        }
        final boolean hasGuaHaoDoctor = isHasGuaHaoDoctor(screenItemInfo, querySentence);
        if (!hasGuaHaoDoctor) {
            return res;
        }

        //挂号
        final JSONObject tab2 = getGuaHaoCardCondition(querySentence);
        tabList.add(tab2);

        return res;
    }

    private String getChiefComplaint(Map<String, Object> chatKeyWords, ScreenItemInfo screenItemInfo, StreamEventSourceListener listener) {
        String chief_complaint = null;
        try {
            if (Objects.nonNull(listener)){
                ChatBotDetailQaInfo detailedQaInfoCache = listener.getVariable("chatBotDetailQaInfo", ChatBotDetailQaInfo.class);
                if (Objects.nonNull(detailedQaInfoCache) ){
                    String query = detailedQaInfoCache.getQuery();
                    if (StringUtil.isNotBlank(query)){
                        ChatbotStreamQueryParam  queryParam = JSON.parseObject(query, ChatbotStreamQueryParam.class);
                        String type = queryParam.getType();
                        if (Objects.equals(type,"text")){
                            chief_complaint = queryParam.getContent();
                        }else if (Objects.equals(type,"template2")){
                            String content = queryParam.getContent();
                            final JSONObject jsonObject = JSON.parseObject(content);
                            chief_complaint = jsonObject.getString("text");
                        }
                    }
                }
            }
            if (StringUtil.isBlank(chief_complaint)){
                String lastChiefComplaintKey = RobotRedisKeyUtil.getScreenRecordLastChiefComplaintKey(screenItemInfo.getScreenRecordId().toString(),
                        screenItemInfo.getPin());
                chief_complaint = jimRedisService.get(lastChiefComplaintKey);
            }
        }catch (Throwable ex){
            logger.error("RobotBuildRecommendDoctorAttachment.getChiefComplaint ex",ex);
        }

        if (StringUtil.isBlank(chief_complaint)){
            chief_complaint  = chatKeyWords.get("chief_complaint").toString();
        }
        return chief_complaint;
    }

    @NotNull
    private JSONObject getGuaHaoCardCondition(String querySentence) {
        JSONObject reqParam2 = new JSONObject();
        reqParam2.put("pageIndex", 1);
        reqParam2.put("pageSize", 2);
        JSONObject keywords2 = new JSONObject();
        keywords2.put("querySentence", querySentence);
        keywords2.put("tenantId", "JD8888");
        //1-综合排序 3-好评排序 5-接诊时效排序
        keywords2.put("sortItem", 1);
        keywords2.put("doctorServiceTypeIds", Collections.singletonList(19));
        reqParam2.put("keyWords", keywords2);

        JSONObject tab2 = new JSONObject();
        tab2.put("pageName", "线下专家问诊加号");
        tab2.put("key", "RecommendDoctorCard");
        tab2.put("reqParam", reqParam2);
        return tab2;
    }

    @NotNull
    private JSONObject getJiSuAndDingXiangCardCondition(String streamChatId, String querySentence, Long secondDeptId, String clickEvent,
                                                        JSONObject bizResultObj, Map<String, Object> chatKeyWords,ScreenItemInfo screenItemInfo,
                                                        Long selectPatientId,String chief_complaint) {
        JSONObject keywords = new JSONObject();
        keywords.put("querySentence", querySentence);
        keywords.put("tenantId", "JD8888");
        //1-综合排序 3-好评排序 5-接诊时效排序
        keywords.put("sortItem", 1);
        keywords.put("doctorServiceTypeIds", Arrays.asList(1, 1009));

        JSONObject reqParam = new JSONObject();
        reqParam.put("keyWords", keywords);
        reqParam.put("businessScene", 208);
        reqParam.put("secondDepartmentId", secondDeptId);
        reqParam.put("robotUuid", streamChatId);
        reqParam.put("clickEvent", clickEvent);
        Long  patientId= null;
        String biz = null;
        if (Objects.nonNull(selectPatientId)){
            patientId = selectPatientId;
            biz = "selectPatientHealthyRecord";
        }else {
            biz = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(), ScreenRecordConstant.CHATBOT_BIZ_CODE_KEY);
            String patientIdStr = HttpUtil.getParamFromUrl(screenItemInfo.getUrl(),"patientId");
            if (StringUtil.isNotBlank(patientIdStr)){
                patientId =Long.valueOf(patientIdStr);
            }
        }

        if (Objects.nonNull(biz) && SUBMIT_ORDER_BIZ_LIST.contains(biz) && Objects.nonNull(patientId)){
            buildBizSubmitOrderReqInfo("submitOrder", chatKeyWords, screenItemInfo, reqParam, patientId,chief_complaint);
        }else {
            if (Objects.equals(clickEvent, "submitOrder")) {
                reqParam.put("diseaseDesc", chief_complaint);
                reqParam.put("patientId", bizResultObj.getLong("patientId"));
                reqParam.put("patientName", bizResultObj.getString("patientName"));
                reqParam.put("patientSex", bizResultObj.getLong("sex"));
                reqParam.put("patienAge", bizResultObj.getString("age"));
            }
        }
        JSONObject tab1 = new JSONObject();
        tab1.put("pageName", "线上问诊服务");
        tab1.put("key", "doctorCard_submitOrder");
        tab1.put("reqParam", reqParam);
        return tab1;
    }

    private void buildBizSubmitOrderReqInfo(String clickEvent, Map<String, Object> chatKeyWords, ScreenItemInfo screenItemInfo, JSONObject reqParam, Long patientId,String chief_complaint) {
        reqParam.put("clickEvent", clickEvent);
        reqParam.put("diseaseDesc", chief_complaint);
        reqParam.put("patientId", patientId);
        String  userPin = screenItemInfo.getPin();
        PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(userPin, patientId);
        if (Objects.nonNull(patientBaseInfoDTO)){
            reqParam.put("patientName",patientBaseInfoDTO.getPatientName());
            Integer sex = patientBaseInfoDTO.getSex();
            String  sexStr = "";
            if (Objects.equals(sex,1)){
                sexStr = "男";
            }else {
                sexStr ="女";
            }
            reqParam.put("patientSex", sexStr);
            reqParam.put("patienAge", patientBaseInfoDTO.getAge());
        }
    }

    private boolean isHasGuaHaoDoctor(ScreenItemInfo screenItemInfo, String querySentence) {
        boolean hasGuaHaoDoctor = false;

        GetDoctorListBySearchParamDTO paramDTO = new GetDoctorListBySearchParamDTO();
        paramDTO.setTenantId("JD8888");
        paramDTO.setUserPin(screenItemInfo.getPin());
        paramDTO.setSci("SearchDoctorList");
        paramDTO.setQuerySentence(querySentence);
        paramDTO.setPageIndex(1);
        paramDTO.setPageSize(10);
        paramDTO.setSortItem(1);
        paramDTO.setPageId("digitalHuman");

        //查挂号医生
        Map<String, Object> keyWords = new HashMap<>();
        keyWords.put("querySentence", querySentence);
        keyWords.put("tenantId", "JD8888");
        keyWords.put("sortItem", "1");
        keyWords.put("doctorServiceTypeIds", Collections.singletonList(19));
        paramDTO.setKeyWords(keyWords);

        final DoctorListResultDTO resultDTO2 = recommendDoctorServiceRpc.getDoctorListForAIDoctor(paramDTO);

        if (Objects.nonNull(resultDTO2) && CollectionUtil.isNotEmpty(resultDTO2.getDoctorList())) {
            hasGuaHaoDoctor = true;
        }
        return hasGuaHaoDoctor;
    }


}

package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.service.patient.order.AITriageService;
import com.jd.newnethp.diag.front.center.service.rpc.doctorList.RecommendDoctorServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.sse.listener.StreamEventSourceListener;
import com.jd.newnethp.diag.front.center.service.utils.RobotConstants;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jdh.user.front.jsf.export.dto.DoctorListResultDTO;
import com.jdh.user.front.jsf.export.dto.GetDoctorListBySearchParamDTO;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName RobotBuildNewDetailedDoctorCardAttachment
 * @Author gaoyanguo3
 * @Description 大为场景下详细问诊结束后的医生卡
 * @Date 20:40 2025/8/5
 **/
public class RobotBuildNewDetailedDoctorCardAttachment extends SingletonScript {

    @Autowired
    private RecommendDoctorServiceRpc recommendDoctorServiceRpc;

    @Autowired
    private AITriageService aiTriageService;




    @Override
    public Object run(Binding binding) {
        logger.info("RobotBuildNewDetailedDoctorCardAttachment.run binding={}", JsonUtil.toJSONString(binding));
        Map<String,Object> result =new HashMap<>();
        try {
            StreamEventSourceListener listener = (StreamEventSourceListener) binding.getVariable(RobotConstants.CHAT_BOT_SSE_LISTENER);
            // 主诉
            String chief_complaint = (String) binding.getVariable("chief_complaint");
            // 大模型提取的信息
            String llmContent = (String) binding.getVariable("llmContent");
            Map<String,Object> llmContentMap =new HashMap<>();
            try {
                if (StringUtil.isNotBlank(llmContent)){
                    llmContentMap = JsonUtil.parseObject(llmContent,Map.class);
                }
            }catch (Throwable ex){
                logger.error("RobotBuildNewDetailedDoctorCardAttachment.run ex",ex);
            }

            String clickEvent  = "withDiseaseDesc";

            PatientBaseInfoDTO patientBaseInfoDTO = listener.getVariable("query_patientBaseInfoDTO", PatientBaseInfoDTO.class);
            TriageDepartmentParam triageDepartmentParam = new TriageDepartmentParam();
            triageDepartmentParam.setUserPin(listener.getScreenItemInfo().getPin());
            triageDepartmentParam.setDiseaseDesc(chief_complaint);
            triageDepartmentParam.setTriageId(listener.getScreenItemInfo().getScreenRecordId().toString());
            if (Objects.nonNull(patientBaseInfoDTO)){
                triageDepartmentParam.setPatientId(patientBaseInfoDTO.getPatientId());
                clickEvent = "submitOrder";
            }

            logger.info("RobotBuildNewDetailedDoctorCardAttachment.run | triageDepartmentParam={}", JsonUtil.toJSONString(triageDepartmentParam));
            TriageDepartmentDTO triageResult = aiTriageService.getAITriageResult(triageDepartmentParam);
            logger.info("RobotBuildNewDetailedDoctorCardAttachment.run | triageDepartmentParam | aiTriageResult={}", JsonUtil.toJSONString(triageResult));
            Long secondDeptId = null;
            Long firstDeptId = null;
            String departmentName = null;
            if (Objects.nonNull(triageResult)) {
                if (Objects.nonNull(triageResult.getSecondDepartmentId())) {
                    secondDeptId = triageResult.getSecondDepartmentId();
                    departmentName = triageResult.getSecondDepartmentName();
                    firstDeptId = triageResult.getFirstDepartmentId();
                }
            }
            if (MapUtil.isEmpty(llmContentMap)){
                if (StringUtil.isBlank(departmentName)){
                    departmentName = "全科";
                }
                if (!llmContentMap.containsKey("Department")){
                    llmContentMap.put("Department", Collections.singletonList(departmentName));
                }
            }
            String querySentence = buildKeyPhrase(llmContentMap);
            logger.info("RobotBuildNewDetailedDoctorCardAttachment.run -> executeRecommendDoctor | querySentence:{}", querySentence);
            final JSONObject jsonObject = executeRecommendDoctor(listener.getScreenItemInfo(), listener.getStreamChatId(), clickEvent,listener,chief_complaint,
                    querySentence,secondDeptId,firstDeptId,patientBaseInfoDTO);
            logger.info("RobotBuildNewDetailedDoctorCardAttachment -> run | jsonObject:{}", JSON.toJSONString(jsonObject));
            return jsonObject;
        }catch (Throwable ex){
            logger.error("RobotBuildNewDetailedDoctorCardAttachment.run ex",ex);
        }
        return result;
    }



    public static String buildKeyPhrase(Map<String, Object> llmContentMap) {
        if (llmContentMap == null || llmContentMap.isEmpty()) {
            return "";
        }
        List<String> areaList = (List<String>) llmContentMap.getOrDefault("Area",Collections.emptyList());
        List<String> hospitalList = (List<String>) llmContentMap.getOrDefault("Hospital",Collections.emptyList());

        StringBuilder hospitalAreaBuffer = new StringBuilder();
        if (!hospitalList.isEmpty()) {
            hospitalAreaBuffer.append(hospitalList.get(0));
        } else if (!areaList.isEmpty()) {
            hospitalAreaBuffer.append(areaList.get(0));
        }
        String  hospitalArea =hospitalAreaBuffer.toString();

        List<String> departmentList = (List<String>) llmContentMap.getOrDefault("Department",Collections.emptyList());
        String  department = null;
        if (!departmentList.isEmpty()) {
            department = departmentList.get(0);
        }
        List<String> doctorList = (List<String>) llmContentMap.getOrDefault("Doctor",Collections.emptyList());

        String  doctor = null;
        if (!doctorList.isEmpty()) {
            doctor = doctorList.get(0);
        }

        List<String> diseaseList = (List<String>) llmContentMap.getOrDefault("Disease",Collections.emptyList());
        List<String> symptomList = (List<String>) llmContentMap.getOrDefault("Symptom",Collections.emptyList());

        StringBuilder diseaseBuilder = new StringBuilder();
        if (!diseaseList.isEmpty()) {
            diseaseBuilder.append(diseaseList.get(0));
        } else if (!symptomList.isEmpty()) {
            diseaseBuilder.append(symptomList.get(0));
        }
        String  diseaseSymptom =diseaseBuilder.toString();

        // 按优先级排序并取前两个非空值
        List<String> result = new ArrayList<>();


        if (StringUtil.isNotBlank(doctor)) result.add(doctor);
        if (StringUtil.isNotBlank(diseaseSymptom)) result.add(diseaseSymptom);
        if (StringUtil.isNotBlank(department)) result.add(department);
        if (StringUtil.isNotBlank(hospitalArea)) result.add(hospitalArea);

        //  少了一层排序



        // 取前两个有效值并用逗号分隔
        return result.stream()
                .limit(2)
                .collect(Collectors.joining(" "));
    }


    private JSONObject executeRecommendDoctor(ScreenItemInfo screenItemInfo, String streamChatId, String clickEvent,
                                              StreamEventSourceListener listener,String chiefComplaint,String querySentence,Long secondDeptId,Long firstDeptId,PatientBaseInfoDTO patientBaseInfoDTO) {
        JSONObject result = new JSONObject();
        result.put("success", true);
        result.put("code", 200);
        result.put("message", "success");
        JSONObject attachment = new JSONObject();

        List<JSONObject> tabList = new ArrayList<>();

        //出推荐医生卡片
        JSONObject data = new JSONObject();
        data.put("tabsList", tabList);
        data.put("nativeId", "00010255");
        data.put("title", "根据您的情况，为您推荐以下医生服务：");

        attachment.put("code", "RecommendDoctorCard2");
        attachment.put("nativeId","00010214");
        attachment.put("data", data);
        attachment.put("position", "suffix");



        JSONObject res = new JSONObject();
        res.put("attachment", attachment);

        //极速+定向
        final JSONObject tab1 = getJiSuAndDingXiangCardCondition(streamChatId, querySentence, secondDeptId, clickEvent,patientBaseInfoDTO,chiefComplaint
                ,firstDeptId);

        tabList.add(tab1);

        final boolean hasGuaHaoDoctor = isHasGuaHaoDoctor(screenItemInfo, querySentence);
        if (!hasGuaHaoDoctor) {
            return res;
        }

        //挂号
        final JSONObject tab2 = getGuaHaoCardCondition(querySentence);
        tabList.add(tab2);

        return res;
    }



    @NotNull
    private JSONObject getJiSuAndDingXiangCardCondition(String streamChatId, String querySentence, Long secondDeptId, String clickEvent,
                                                        PatientBaseInfoDTO patientBaseInfoDTO, String chief_complaint,Long firstDeptId) {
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
        reqParam.put("firstDepartmentId", firstDeptId);
        reqParam.put("robotUuid", streamChatId);
        reqParam.put("clickEvent", clickEvent);
        if (Objects.equals(clickEvent, "submitOrder")) {
            reqParam.put("diseaseDesc", chief_complaint);
            reqParam.put("patientId", patientBaseInfoDTO.getPatientId());
            reqParam.put("patientName", patientBaseInfoDTO.getPatientNameMask());
            reqParam.put("patientSex", patientBaseInfoDTO.getSex());
            reqParam.put("patienAge", patientBaseInfoDTO.getAge());
        }
        JSONObject tab1 = new JSONObject();
        tab1.put("pageName", "线上问诊服务");
        tab1.put("key", "doctorCard_submitOrder");
        tab1.put("reqParam", reqParam);
        return tab1;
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

    /**
     * 是不是挂号医生
     * @param screenItemInfo
     * @param querySentence
     * @return
     */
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

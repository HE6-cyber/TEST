package com.jd.newnethp.diag.front.center.service.screenTool.component;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientHistoryQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.pop.patient.client.domain.history.*;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName AiChatPatientInfoForSelectComponent
 * @Author gaoyanguo3
 * @Description
 * @Date 15:53 2025/7/18
 **/
@Component
public class AiChatPatientInfoForSelectComponent {

    /**
     * 健康史类型
     */
    private static final List<Integer>  QUERY_TYPES = Arrays.asList(1,2,3,5,6,7,13,14);

    /**
     * 档案关系
     */
    private static final JSONObject RELATION_JSON =new JSONObject();
    static {
        RELATION_JSON.put("1","本人");
        RELATION_JSON.put("2","家庭成员");
        RELATION_JSON.put("3","亲戚");
        RELATION_JSON.put("4","朋友");
        RELATION_JSON.put("5","其他");
        RELATION_JSON.put("21","父母");
        RELATION_JSON.put("22","配偶");
        RELATION_JSON.put("23","子女");
    }

    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Autowired
    private PatientHistoryQueryExportServiceRpc patientHistoryQueryExportServiceRpc;


    /**
     * 转化为能给模型的基础信息map
     * @param patientBaseInfoDTO
     * @param patientHistoryDTO
     * @return
     */
    private Map<String,Object> convertPatientBaseInfoAndHistoryInfoToBaseMap(PatientBaseInfoDTO patientBaseInfoDTO, PatientHistoryDTO patientHistoryDTO){
        if (Objects.isNull(patientBaseInfoDTO)){
            return new HashMap<>();
        }
        Map<String,Object> history = new HashMap<>();
        history.put("pid", patientBaseInfoDTO.getPatientId());
        history.put("patientNameMask",patientBaseInfoDTO.getPatientNameMask());
        history.put("姓名",patientBaseInfoDTO.getPatientNameMask());
        history.put("relation", patientBaseInfoDTO.getRelation());
        // 与本人关系详情 21父母 22配偶 23 子女
        history.put(
                "与本人关系", RELATION_JSON.getString(
                        String.valueOf(
                                patientBaseInfoDTO.getRelationDetail() == null ? patientBaseInfoDTO.getRelation() : patientBaseInfoDTO.getRelationDetail()
                        )
                )
        );
        history.put("性别", patientBaseInfoDTO.getSex() == 1 ? "男" : "女");
        history.put("年龄", patientBaseInfoDTO.getAge());
        history.put("身高", patientBaseInfoDTO.getHeight());
        history.put("体重", patientBaseInfoDTO.getWeight());
        history.put("妊娠哺乳情况", patientBaseInfoDTO.getPregnancyLactationName());

        // 过敏史
        List<AllergyHistoryDTO> allergyHistoryDTOS = patientHistoryDTO.getAllergyHistoryDTOS();
        List<String> allergyHistories = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(allergyHistoryDTOS)) {
            for (AllergyHistoryDTO allergyHistoryDTO : allergyHistoryDTOS) {
                allergyHistories.add(allergyHistoryDTO.getAllergyName());
            }
        }
        history.put("过敏史", allergyHistories);

        // 过往病史
        List<DiseaseHistoryDTO> diseaseHistoryDTOS = patientHistoryDTO.getDiseaseHistoryDTOS();
        List<String> diseaseHistory = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(diseaseHistoryDTOS)) {
            for (DiseaseHistoryDTO diseaseHistoryDTO : diseaseHistoryDTOS) {
                String disease = diseaseHistoryDTO.getBodyParts() + diseaseHistoryDTO.getDiseaseName() +
                        (diseaseHistoryDTO.getHasCure() == null ? "" : diseaseHistoryDTO.getHasCure() == 1 ? "已治愈" : "未治愈");
                diseaseHistory.add(disease);
            }
        }
        history.put("过往病史", diseaseHistory);

        // 手术史
        List<OperationHistoryDTO> operationHistoryDTOS = patientHistoryDTO.getOperationHistoryDTOS();
        List<String> operationHistory = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(operationHistoryDTOS)) {
            for (OperationHistoryDTO operationHistoryDTO : operationHistoryDTOS) {
                String operation = operationHistoryDTO.getOperationName() + ", 手术时间:" + operationHistoryDTO.getOperationTime();
                operationHistory.add(operation);
            }
        }
        history.put("手术史", operationHistory);

        // 用药史
        List<MedicationHistoryDTO> medicationHistoryDTOS = patientHistoryDTO.getMedicationHistoryDTOS();
        List<String> medicationHistory = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(medicationHistoryDTOS)) {
            // 获取当前时间
            Calendar current = Calendar.getInstance();
            // 获取一个月前的时间
            Calendar oneMonthAgo = Calendar.getInstance();
            oneMonthAgo.add(Calendar.MONTH, -1);

            for (MedicationHistoryDTO medicationHistoryDTO : medicationHistoryDTOS) {
                Date endMedicationTime = medicationHistoryDTO.getEndMedicationTime();
                // 判断是否在一个月内
                if (endMedicationTime.after(oneMonthAgo.getTime()) && endMedicationTime.before(current.getTime())) {
                    String medication = medicationHistoryDTO.getMedicationName() + ", 开始用药时间:" + medicationHistoryDTO.getStartMedicationTime()
                            + ", 结束用药时间:" + medicationHistoryDTO.getEndMedicationTime();
                    medicationHistory.add(medication);
                }
            }
        }
        history.put("用药史", medicationHistory);

        // 家族史
        List<FamilyHistoryDTO> familyHistoryDTOS = patientHistoryDTO.getFamilyHistoryDTOS();
        List<String> familyHistory = new ArrayList<>();
        if (ObjectUtil.isNotEmpty(familyHistoryDTOS)) {
            for (FamilyHistoryDTO familyHistoryDTO : familyHistoryDTOS) {
                String family = familyHistoryDTO.getKinship() + "患有" + familyHistoryDTO.getFamilyHistoryName();
                familyHistory.add(family);
            }
        }
        history.put("家庭病史", familyHistory);

        // 生育史
        List<ChildbirthHistoryDTO> childbirthHistoryDTOS = patientHistoryDTO.getChildbirthHistoryDTOS();
        String childbirth = "";
        if (ObjectUtil.isNotEmpty(childbirthHistoryDTOS)) {
            Optional<ChildbirthHistoryDTO> latestChildbirthHistory = childbirthHistoryDTOS.stream()
                    .max(Comparator.comparing(ChildbirthHistoryDTO::getCreateTime));
            ChildbirthHistoryDTO childbirthHistoryDTO = latestChildbirthHistory.get();
            childbirth = "妊娠次数:" + childbirthHistoryDTO.getPregnanciesNum() + ", 分娩次数:" + childbirthHistoryDTO.getHaveAbortion()
                    + ", 生育子女数:" + ((childbirthHistoryDTO.getBoyNum() == null ? 0 : childbirthHistoryDTO.getBoyNum()) + (childbirthHistoryDTO.getGirlNum() == null ? 0 : childbirthHistoryDTO.getGirlNum()))
                    + ", 人流次数:" + childbirthHistoryDTO.getInducedAbortionsNum();
        }
        history.put("生育史", childbirth);

        List<PatientHistoryTagDTO> patientHistoryTags = patientHistoryDTO.getPatientHistoryTags();
        String historyOfLiverFunction = "";
        String historyOfRenalFunction = "";
        if (ObjectUtil.isNotEmpty(patientHistoryTags)) {
            for (PatientHistoryTagDTO patientHistoryTag : patientHistoryTags) {
                if (patientHistoryTag.getHistoryType() == null) {
                    continue;
                }
                if (patientHistoryTag.getHistoryType() == 13) {
                    historyOfLiverFunction = (patientHistoryTag.getValue() != null && patientHistoryTag.getValue() == 0) ? "有" : "无";
                } else if (patientHistoryTag.getHistoryType() == 14) {
                    historyOfRenalFunction = (patientHistoryTag.getValue() != null && patientHistoryTag.getValue() == 0) ? "有" : "无";
                }
                if (StringUtils.isNotBlank(historyOfLiverFunction) && StringUtils.isNotBlank(historyOfRenalFunction)) {
                    break;
                }
            }
        }
        history.put("肝功能史", historyOfLiverFunction);
        history.put("肾功能史", historyOfRenalFunction);

        return history;
    }


    /**
     * 构建pin下所有的患者基础信息以及健康史信息
     * @param pin
     * @return
     */
    public  List<Map<String,Object>>  buildAllPatientInfoForModelSelect(String pin){
        List<PatientBaseInfoDTO> patientBaseInfoDTOS = patientInfoQueryExportServiceRpc.queryPatientInfoList(pin);
        if (CollUtil.isEmpty(patientBaseInfoDTOS)){
            return new ArrayList<>();
        }

        // 使用并行流来处理每个患者信息
        return patientBaseInfoDTOS.parallelStream()
                .map(patientBaseInfoDTO -> {
                    // 避免在循环中创建新的 PatientHistoryParam 对象
                    PatientHistoryParam param = new PatientHistoryParam();
                    param.setTenantId("8888");
                    param.setUserPin(pin);
                    param.setQueryTypes(QUERY_TYPES);
                    param.setPatientId(patientBaseInfoDTO.getPatientId());

                    // 查询患者历史记录
                    PatientHistoryDTO patientHistoryDTO = patientHistoryQueryExportServiceRpc.queryPatientHistory(param);

                    // 转换为 Map
                    return convertPatientBaseInfoAndHistoryInfoToBaseMap(patientBaseInfoDTO, patientHistoryDTO);
                })
                .filter(MapUtil::isNotEmpty) // 过滤掉空的 Map
                .collect(Collectors.toList()); // 收集结果到 List
    }

    /**
     * 已经选择的pid进行转换
     * @param pin
     * @param patientId
     * @return
     */
    public  Map<String,Object>   buildSelectPatientInfo(String pin,Long patientId) {
        PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(pin, patientId);
        if (Objects.isNull(patientBaseInfoDTO)){
            return null;
        }
        PatientHistoryParam param = new PatientHistoryParam();
        param.setTenantId("8888");
        param.setUserPin(pin);
        param.setQueryTypes(QUERY_TYPES);
        param.setPatientId(patientBaseInfoDTO.getPatientId());
        PatientHistoryDTO patientHistoryDTO = patientHistoryQueryExportServiceRpc.queryPatientHistory(param);
        // 转换为 Map
        return convertPatientBaseInfoAndHistoryInfoToBaseMap(patientBaseInfoDTO, patientHistoryDTO);
    }
}

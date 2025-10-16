package com.jd.newnethp.diag.front.center.service.patient.subsequentvisitdata.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.AgeUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.subsequentvisitdata.JudgeDiseaseHighRiskDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.subsequentvisitdata.JudgePatientDiagRecordUploadDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.subsequentvisitdata.SubsequentVisitDataDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.subsequentvisitdata.PatientDiagRecordInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoCommandExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantDepartDiseaseClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartTagDTO;
import com.jdh.nethp.doctor.base.client.param.depart.DepartTagQueryParam;
import com.jdh.nethp.doctor.base.client.param.depart.TenantDepartDiseaseQueryParam;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 患者复诊资料相关实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class PatientDiagRecordInfoServiceImpl implements PatientDiagRecordInfoService {

    @Autowired
    PatientDiagRecordInfoCommandExportServiceRpc patientDiagRecordInfoCommandExportServiceRpc;
    @Autowired
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;
    @Autowired
    private DepartmentRpc departmentRpc;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public List<SubsequentVisitDataDTO> addOrUpdatePatientDiagRecord(List<PatientDiagRecordInfoDTO> param) {
        if (CollectionUtil.isEmpty(param)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        List<PatientDiagRecordInfoDTO> patientDiagRecordInfos = patientDiagRecordInfoCommandExportServiceRpc.addOrUpdatePatientDiagRecord(param);
        List<SubsequentVisitDataDTO> result = Lists.newArrayListWithCapacity(patientDiagRecordInfos.size());
        patientDiagRecordInfos.forEach(patientDiagRecordInfo -> {
            SubsequentVisitDataDTO subsequentVisitData = new SubsequentVisitDataDTO();
            BeanUtil.copyProperties(patientDiagRecordInfo, subsequentVisitData);
            result.add(subsequentVisitData);
        });
        return result;
    }

    @Override
    public Boolean judgePatientDiagRecordUpload(JudgePatientDiagRecordUploadDTO param) {

        // 降级处理 true 不需要校验 false 需要检验
        Boolean degradationSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.JUDGE_PATIENT_DIAG_RECORD_UPLOAD_SWITCH, false);
        if (degradationSwitch) {
            return false;
        }

        // 判断是否有精神科
        boolean riskDepartment = false;
        List<Long> departmentIds = new ArrayList<>();
        // 如果在没有传科室id的场景下需要通过疾病id去查一下科室信息获取科室id
        if (Objects.isNull(param.getDepartmentId())) {
            TenantDepartDiseaseQueryParam queryParam = new TenantDepartDiseaseQueryParam();
            queryParam.setTenantCode(StringUtil.isBlank(param.getTenantCode()) ? "JD8888" : param.getTenantCode());
            queryParam.setTenantLineId(FrontConstant.COMMON_DISEASE_TENANT_LINE_ID);
            queryParam.setDiseaseIds(Sets.newHashSet(param.getDiseaseId()));
            List<TenantDepartDiseaseClientDTO> tenantDepartDiseases = departmentRpc.queryTenantLineDepartDiseaseByDiseaseParam(queryParam);
            if (CollectionUtil.isEmpty(tenantDepartDiseases)) {
                Profiler.businessAlarm(UmpCustomKeyConstant.SUBSEQUENT_VISIT_DATA_UPLOAD_QUERY_DEPARTMENT_ERROR, String.format("判断复诊资料图片必传，通过疾病id查科室信息异常，logId=%s", MDC.get(SystemConstant.RX_LOGID)));
                return false;
            }
            departmentIds = tenantDepartDiseases.stream().map(TenantDepartDiseaseClientDTO::getDepartId).collect(Collectors.toList());
        } else {
            departmentIds.add(param.getDepartmentId());
        }

        // 查询高风险科室
        DepartTagQueryParam departTagQueryParam = new DepartTagQueryParam();
        departTagQueryParam.setTagCode("high");
        departTagQueryParam.setTagType("riskLevel");
        departTagQueryParam.setTenantCode(StringUtil.isBlank(param.getTenantCode()) ? "JD8888" : param.getTenantCode());
        List<TenantLineDepartTagDTO> departTags = patientDiagRecordInfoCommandExportServiceRpc.queryTenantLineDepartTagList(departTagQueryParam);
        if (CollectionUtil.isNotEmpty(departTags)) {
            List<Long> departIds = departTags.stream().map(TenantLineDepartTagDTO::getBaseDepartId).collect(Collectors.toList());
            for (Long id : departmentIds) {
                if (departIds.contains(id)) {
                    riskDepartment = true;
                    log.info("PatientDiagRecordInfoServiceImpl->judgePatientDiagRecordUpload->userPin={}, departmentId={}, is riskDepartment", param.getUserPin(), id);
                    break;
                }
            }
        }

        if (param.getJudgeAge()) {
            // 判断患者年龄是否小于等于6岁
            Integer ageConfig = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.JUDGE_PATIENT_DIAG_RECORD_UPLOAD_AGE, 6);
            boolean lessSixAge = false;
            PatientInfoParam patientInfoParam = new PatientInfoParam();
            patientInfoParam.setPatientId(param.getPatientId());
            patientInfoParam.setUserPin(param.getUserPin());
            patientInfoParam.setTenantId(Objects.isNull(param.getTenantId()) ? "8888" : param.getTenantId());
            PatientInfoDTO patientInfo = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
            if (Objects.nonNull(patientInfo) && Objects.nonNull(patientInfo.getBirthday())) {
                Integer age = AgeUtil.getAge(patientInfo.getBirthday());
                if (Objects.nonNull(age) && age <= ageConfig) {
                    lessSixAge = true;
                    log.info("PatientDiagRecordInfoServiceImpl->judgePatientDiagRecordUpload->userPin={}, patientId={}, is lessSixOld", param.getUserPin(), param.getPatientId());
                }
            }
            return riskDepartment || lessSixAge;
        }
        return riskDepartment;
    }

    @Override
    public Boolean judgePatientAge(JudgePatientDiagRecordUploadDTO param) {
        log.info("PatientDiagRecordInfoServiceImpl->judgePatientAge->patientId={}, userPin={}", param.getPatientId(), param.getUserPin());
        // 判断患者年龄是否小于等于6岁
        Integer ageConfig = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.JUDGE_PATIENT_DIAG_RECORD_UPLOAD_AGE, 6);
        PatientInfoParam patientInfoParam = new PatientInfoParam();
        patientInfoParam.setPatientId(param.getPatientId());
        patientInfoParam.setUserPin(param.getUserPin());
        patientInfoParam.setTenantId(Objects.isNull(param.getTenantId()) ? "8888" : param.getTenantId());
        PatientInfoDTO patientInfo = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
        if (Objects.nonNull(patientInfo) && Objects.nonNull(patientInfo.getBirthday())) {
            Integer age = AgeUtil.getAge(patientInfo.getBirthday());
            if (Objects.nonNull(age) && age <= ageConfig) {
                log.info("PatientDiagRecordInfoServiceImpl->judgePatientDiagRecordUpload->userPin={}, patientId={}, is lessSixOld", param.getUserPin(), param.getPatientId());
                return true;
            }
        }
        return false;
    }

    @Override
    public Boolean judgeDiseaseHighRisk(JudgeDiseaseHighRiskDTO param) {
        log.info("PatientDiagRecordInfoServiceImpl->judgeDiseaseHighRisk->diseaseId={}, userPin={}", param.getDiseaseId(), param.getUserPin());
        if (Objects.isNull(param.getDiseaseId())) {
            return false;
        }
        TenantDepartDiseaseQueryParam queryParam = new TenantDepartDiseaseQueryParam();
        queryParam.setTenantCode(StringUtil.isBlank(param.getTenantCode()) ? "JD8888" : param.getTenantCode());
        queryParam.setTenantLineId(FrontConstant.COMMON_DISEASE_TENANT_LINE_ID);
        queryParam.setDiseaseIds(Sets.newHashSet(param.getDiseaseId()));
        queryParam.setRiskLevel("high");
        List<TenantDepartDiseaseClientDTO> tenantDepartDiseases = departmentRpc.queryTenantLineDepartDiseaseByDiseaseParam(queryParam);
        if (CollectionUtil.isNotEmpty(tenantDepartDiseases)) {
            return true;
        }
        return false;
    }

}

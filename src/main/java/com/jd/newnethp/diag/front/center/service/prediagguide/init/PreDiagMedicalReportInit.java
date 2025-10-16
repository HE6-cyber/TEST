package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.NumberUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DepartmentInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientMedicalReportServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jdh.healthy.inspect.bridge.api.third.hy.result.NethpDiagInfoResponse;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartSimpleDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author liliting1
 * @Date 2023/8/23 20:37
 * @Description:  查询患者体检报告信息
 * @Version 1.0
 */
@Component("preDiagMedicalReportInit")
public class PreDiagMedicalReportInit extends AbstractPreDiagGuideCodeInitComponent{

    private static final Logger logger = LoggerFactory.getLogger(PreDiagAdviceConfigInit.class);

    @Resource
    private PatientMedicalReportServiceRpc patientMedicalReportServiceRpc;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Resource
    private DepartmentRpc departmentRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PATIENT_MEDICAL_REPORT_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object diagRecordId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DIAG_RECORD_ID,Object.class);
        logger.info("PreDiagMedicalReportInit->getPreDiagExecuteInitData|diagRecordId={},preDiagGuideBaseParam={}", JsonUtil.toJSONString(diagRecordId), JsonUtil.toJSONString(preDiagGuideBaseParam));
        if (Objects.isNull(diagRecordId)){
            return null;
        }
        if(StringUtil.isBlank(preDiagGuideBaseParam.getUserPin())){
            return null;
        }
        ConcurrentMap<String, Object> map = Maps.newConcurrentMap();
        NethpDiagInfoResponse nethpDiagInfoResponse = patientMedicalReportServiceRpc.getMedicalReportDiagInfoBydiagRecordId(preDiagGuideBaseParam.getUserPin(),Long.valueOf(diagRecordId.toString()));
        if (Objects.nonNull(nethpDiagInfoResponse)){
            map.put(PreDiagGuideConstant.MEDICAL_REPORT_DIAG_NEED_INFO,nethpDiagInfoResponse);
                //  默认患者
            if (Objects.nonNull(nethpDiagInfoResponse.getPatientId())){
                List<IntHosPatientInfoDTO> patientInfoList = patientHealthRecordRpc.getPatientInfoList(preDiagGuideBaseParam.getUserPin());
                Optional<IntHosPatientInfoDTO> first = patientInfoList.stream().filter(e -> Objects.equals(e.getPatientId(), nethpDiagInfoResponse.getPatientId())).findFirst();
                if (first.isPresent()){
                    map.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT,first.get());
                }
            }
            // 获取医生根据体检报告分诊的科室
            DepartParam departParam = new DepartParam();
            if (NumberUtil.isDigits(nethpDiagInfoResponse.getSecondDepartCode())){
                departParam.setDepartId(Long.valueOf(nethpDiagInfoResponse.getSecondDepartCode()));
                departParam.setTenantCode(TenantTypeEnum.JD_JD.getCode());
                DepartmentInfoDTO dto = departmentRpc.queryParentDepartBySecondDepartmentCode(departParam);
                if (Objects.nonNull(dto)){
                    map.put(PreDiagGuideConstant.MEDICAL_REPORT_TRIAGE_DEPARTMENT_INFO,dto);
                }
            }
        }
        return map;
    }

}

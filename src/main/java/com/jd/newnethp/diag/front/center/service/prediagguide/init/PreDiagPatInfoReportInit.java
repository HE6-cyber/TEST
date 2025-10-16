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
import com.jd.newnethp.diag.front.center.service.rpc.report.ReportExportApiServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jdh.healthy.inspect.bridge.api.third.hy.result.NethpDiagInfoResponse;
import com.jdh.nethp.doctor.base.client.dto.depart.query.DepartParam;
import com.jdh.healthy.inspect.bridge.api.report.dto.PatientInquiryDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentMap;

/**
 * 检后接互医极速问诊
 */
@Component("preDiagPatInfoReportInit")
public class PreDiagPatInfoReportInit extends AbstractPreDiagGuideCodeInitComponent{

    private static final Logger logger = LoggerFactory.getLogger(PreDiagAdviceConfigInit.class);

    @Resource
    private PatientMedicalReportServiceRpc patientMedicalReportServiceRpc;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Resource
    private DepartmentRpc departmentRpc;

    @Resource
    private ReportExportApiServiceRpc reportExportApiServiceRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PAT_INFO_REPORT_INFO;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object inquiryReportId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.INQUIRY_REPORT_ID,Object.class);
        logger.info("PreDiagPatInfoReportInit->getPreDiagExecuteInitData|inquiryReportId={},preDiagGuideBaseParam={}", JsonUtil.toJSONString(inquiryReportId), JsonUtil.toJSONString(preDiagGuideBaseParam));
        if (Objects.isNull(inquiryReportId)){
            return null;
        }
        if(StringUtil.isBlank(preDiagGuideBaseParam.getUserPin())){
            return null;
        }
        ConcurrentMap<String, Object> map = Maps.newConcurrentMap();
        PatientInquiryDTO patientInquiryDTO = reportExportApiServiceRpc.queryInquiryInfo(preDiagGuideBaseParam.getUserPin(),Long.valueOf(inquiryReportId.toString()));
        NethpDiagInfoResponse nethpDiagInfoResponse = new NethpDiagInfoResponse();
        if(patientInquiryDTO != null){
            map.put(PreDiagGuideConstant.PRE_DIAG_DISEASE_DESC,patientInquiryDTO.getDiseaseDesc());
            nethpDiagInfoResponse.setReportId(patientInquiryDTO.getReportId());
            nethpDiagInfoResponse.setPatientId(patientInquiryDTO.getPatientId());
            nethpDiagInfoResponse.setDiseaseDesc(patientInquiryDTO.getDiseaseDesc());
            nethpDiagInfoResponse.setSecondDepartCode(patientInquiryDTO.getSecondDepartCode());
            map.put(PreDiagGuideConstant.MEDICAL_REPORT_DIAG_NEED_INFO,nethpDiagInfoResponse);
        }
        if (patientInquiryDTO != null && Objects.nonNull(patientInquiryDTO)){
            //  默认患者
            if (Objects.nonNull(patientInquiryDTO.getPatientId())){
                List<IntHosPatientInfoDTO> patientInfoList = patientHealthRecordRpc.getPatientInfoList(preDiagGuideBaseParam.getUserPin());
                if(patientInfoList != null){
                    Optional<IntHosPatientInfoDTO> first = patientInfoList.stream().filter(e -> Objects.equals(e.getPatientId(), patientInquiryDTO.getPatientId())).findFirst();
                    if (first.isPresent()){
                        map.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT,first.get());
                    }
                }
            }
            // 获取医生根据体检报告分诊的科室
            DepartParam departParam = new DepartParam();
            if (NumberUtil.isDigits(patientInquiryDTO.getSecondDepartCode())){
                departParam.setDepartId(Long.valueOf(patientInquiryDTO.getSecondDepartCode()));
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

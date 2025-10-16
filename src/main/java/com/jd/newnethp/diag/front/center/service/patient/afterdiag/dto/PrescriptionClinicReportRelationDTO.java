package com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto;

import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;

/**
 * 判断开药门诊报到关系返回对象
 *
 * @author pengdeman
 */
public class PrescriptionClinicReportRelationDTO {

    /**
     * 问诊单信息
     */
    private DiagInfoDTO diagInfoDTO;

    /**
     * 患者信息
     */
    private PatientInfoDTO patientInfoDTO;

    public DiagInfoDTO getDiagInfoDTO() {
        return diagInfoDTO;
    }

    public void setDiagInfoDTO(DiagInfoDTO diagInfoDTO) {
        this.diagInfoDTO = diagInfoDTO;
    }

    public PatientInfoDTO getPatientInfoDTO() {
        return patientInfoDTO;
    }

    public void setPatientInfoDTO(PatientInfoDTO patientInfoDTO) {
        this.patientInfoDTO = patientInfoDTO;
    }

    @Override
    public String toString() {
        return "PrescriptionClinicReportRelationDTO{" +
                "diagInfoDTO=" + diagInfoDTO +
                ", patientInfoDTO=" + patientInfoDTO +
                '}';
    }
}

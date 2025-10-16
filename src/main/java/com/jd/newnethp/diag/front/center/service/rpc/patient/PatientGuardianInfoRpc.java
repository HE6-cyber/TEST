package com.jd.newnethp.diag.front.center.service.rpc.patient;

import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientGuardianDTO;

/**
 * @Author yinqikuo
 * @create 2022/12/6
 * @description: 患者监护人信息
 */
public interface PatientGuardianInfoRpc {
    /**
     * 查询患者监护人信息
     *
     * @param userPin
     * @param patientId
     * @return
     */
    PatientGuardianDTO queryPatientGuardianInfo(String userPin, Long patientId);

    /**
     * 新增/修改患者信息
     *
     * @param patientGuardianDTO
     * @return
     */
    Boolean addOrUpdatePatientGuardianInfo(PatientGuardianDTO patientGuardianDTO);
}

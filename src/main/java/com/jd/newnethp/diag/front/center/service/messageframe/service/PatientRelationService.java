package com.jd.newnethp.diag.front.center.service.messageframe.service;

import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;

/**
 * 医患关系service
 *
 * @author liujiangshan1
 * @date 2021-11-03 18:34
 */
public interface PatientRelationService {

    /**
     * 获取最新的会话
     * @param doctorPin
     * @param patientId
     * @return
     */
    PatientRelationBaseDTO getLatestPatientByPatientId(String doctorPin,Long patientId);
}

package com.jd.newnethp.diag.front.center.service.rpc.patienthealth;

import com.jd.health.patient.dto.PatientExaminationDTO;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/8/10 20:11
 */
public interface PatientExaminationExportServiceRpc {

    List<PatientExaminationDTO> queryPatientExamination(String userPin,String tenantId,Integer type,Long examineDataId);

}

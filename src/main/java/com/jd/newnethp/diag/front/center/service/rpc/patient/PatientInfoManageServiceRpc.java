package com.jd.newnethp.diag.front.center.service.rpc.patient;

import com.jd.pop.patient.client.domain.BasePatientInfoDTO;

/**
 * 健康档案-患者管理接口
 */
public interface PatientInfoManageServiceRpc {

    BasePatientInfoDTO updatePatientInfoByPatientId(BasePatientInfoDTO basePatientInfoDTO);

}
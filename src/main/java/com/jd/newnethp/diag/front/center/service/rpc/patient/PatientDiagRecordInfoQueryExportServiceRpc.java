package com.jd.newnethp.diag.front.center.service.rpc.patient;

import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoClientParam;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoParam;

import java.util.List;

/**
 * 患者复诊资料RPC
 *
 * @author zhaobaolin1
 * @date 2022-07-05 11:04 上午
 **/
public interface PatientDiagRecordInfoQueryExportServiceRpc {

    /**
     * 查询患者首诊记录
     * @param param
     * @return
     */
    List<PatientDiagRecordInfoDTO> queryPatientDiagRecordInfoList(PatientDiagRecordInfoParam param);


    /**
     * 根据记录ID获取信息
     * @param param
     * @return
     */
    List<PatientDiagRecordInfoDTO> queryPatientDiagRecordInfo(PatientDiagRecordInfoClientParam param);
}

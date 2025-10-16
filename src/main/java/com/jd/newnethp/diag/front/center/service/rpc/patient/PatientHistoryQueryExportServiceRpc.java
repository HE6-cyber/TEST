package com.jd.newnethp.diag.front.center.service.rpc.patient;

import com.jd.pop.patient.client.domain.history.PatientHistoryDTO;
import com.jd.pop.patient.client.domain.history.PatientHistoryParam;

/**
 * @ClassName PatientHistoryQueryExportServiceRpc
 * @Author gaoyanguo3
 * @Description 健康档案 健康史
 * @Date 20:46 2025/6/17
 **/
public interface PatientHistoryQueryExportServiceRpc {
    /**
     * 查询pid下的健康史信息
     * @param patientHistoryParam
     * @return
     */
    PatientHistoryDTO queryPatientHistory(PatientHistoryParam patientHistoryParam);
}

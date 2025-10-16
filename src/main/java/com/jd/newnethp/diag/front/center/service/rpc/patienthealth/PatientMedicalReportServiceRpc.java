package com.jd.newnethp.diag.front.center.service.rpc.patienthealth;

import com.jdh.healthy.inspect.bridge.api.third.hy.result.NethpDiagInfoResponse;

/**
 * @Author liliting1
 * @Date 2023/8/23
 * @Description: 患者体检报告信息
 * @Version 1.0
 */
public interface PatientMedicalReportServiceRpc {

    /**
     * 根据报告ID和pin查询报告id、二级科室、主诉等数据
     * @param userPin
     * @param diagRecordId
     * @return
     */
    NethpDiagInfoResponse getMedicalReportDiagInfoBydiagRecordId(String userPin,Long diagRecordId);

}

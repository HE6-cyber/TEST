package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jd.newnethp.diag.front.center.export.message.dto.PatientInfoChangeParam;

/**
 * 线下就诊操作
 *
 * @author
 * @date 2022-03-28 3:48 PM
 **/
public interface OfflineMedicalOperateExportRpc {

    /**
     * 根据患者id最新信息更改线下就诊记录
     * @param param
     * @return
     */
    Boolean updateOfflineRecordsByPatientId(PatientInfoChangeParam param);
}

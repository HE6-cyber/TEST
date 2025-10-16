package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.MedicalRecordInformationDTO;

/**
 * 诊后病历审核,线下就诊记录
 * @author zhangkai317
 * @date 2023年07月17日
 */
public interface MedicalRecordReviewExportRpc {

    /**
     * 根据医生id和userPin查询资料
     * @param userPin
     * @param doctorId
     * @return
     */
    MedicalRecordInformationDTO queryMedicalRecordInformationByUserPinAndDoctorId(String userPin,Long doctorId,String tenantType);

}

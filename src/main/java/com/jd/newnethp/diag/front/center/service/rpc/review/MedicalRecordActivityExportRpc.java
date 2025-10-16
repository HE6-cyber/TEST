package com.jd.newnethp.diag.front.center.service.rpc.review;

import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.DoctorActivityDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.DoctorActivityParam;

/**
 * 诊后医生活动（药企合作）
 * @author lvzefeng
 * @date 2025年07月02日
 */
public interface MedicalRecordActivityExportRpc {

    /**
     * 医生活动
     * @param doctorActivityParam
     * @return
     */
    DoctorActivityDTO queryDoctorActivityByDoc(DoctorActivityParam doctorActivityParam);

}

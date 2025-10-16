package com.jd.newnethp.diag.front.center.service.patient.color;

import com.jd.newnethp.diag.front.center.export.dto.ElectricMedicalRecordDetailDTO;

/**
 * 电子病例
 * author zhangshaodi
 *
 * @date 2022/1/12 20:00
 */
public interface PatientHealthRecordFrontService {
    /**
     * 查询电子病例详情
     * @param electricMedicalRecordId
     * @return
     */
    ElectricMedicalRecordDetailDTO queryElectricMedicalRecordDetail(Long electricMedicalRecordId,String userPin);
}

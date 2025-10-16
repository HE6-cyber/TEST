package com.jd.newnethp.diag.front.center.service.doctor.base;

import java.util.List;

public interface DoctorCardsExportService {
    /**
     * 根据医生id和医生服务场景类型查询医生二维码
     * @param doctorId
     * @param serviceType
     * @param businessType
     * @param tenantType
     * @return
     */
    List queryDoctorQRCodeList(Long doctorId, Integer serviceType, Integer businessType, String tenantType);
}

package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.newnethp.diag.export.doctor.dto.workbench.StewardInfoDTO;

/**
 * 管家服务
 */
public interface DoctorStewardService {
    /**
     * 根据管家pin查管家信息
     * @param stewardPin
     * @return
     */
    StewardInfoDTO getStewardInfoByPin(String stewardPin);
}

package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jd.nethp.corporate.marketing.c.export.marketing.doctorboard.dto.DoctorTwReceptDiagDurationDTO;

/**
 * @Author liliting1
 * @Date 2024/3/5
 * @Description:  医生待接诊等待时间
 * @Version 1.0
 */
public interface DoctorDiagAvgDurationExportServiceRpc {

    /**
     * 查询医生接诊等待时间和同级别大盘医生等待时间
     * @param doctorId
     * @return
     */
    DoctorTwReceptDiagDurationDTO queryPersonTwReceptDuration(Long doctorId);

}

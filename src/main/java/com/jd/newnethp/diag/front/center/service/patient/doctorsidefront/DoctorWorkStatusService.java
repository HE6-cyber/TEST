package com.jd.newnethp.diag.front.center.service.patient.doctorsidefront;
/**
 * 用户（医生）状态相关接口
 *
 * @author dupenglun
 * @date 2020-10-27 10:22
 */
public interface DoctorWorkStatusService {

    /**
     * 查询医生工作状态
     * @param doctorPin
     * @return
     */
    Integer queryDoctorWorkStatus(String doctorPin);
}
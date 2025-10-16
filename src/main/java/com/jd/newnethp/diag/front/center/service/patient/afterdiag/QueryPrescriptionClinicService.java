package com.jd.newnethp.diag.front.center.service.patient.afterdiag;

import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;

import java.util.Map;
import java.util.concurrent.Future;

/**
 * 查询开药门诊服务
 *
 * @author pengdeman
 */
public interface QueryPrescriptionClinicService {

    /**
     * 判断开通服务
     *
     * @param patientPin 患者pin
     * @param doctorInfo 医生信息
     * @return 结果集
     */
    Future<Map<Long, Boolean>> judgeOpenService(String patientPin, DoctorInfoClientDTO doctorInfo);

    /**
     * 判断开通开药门诊服务新逻辑-只判断付费开药门诊
     *
     * @param patientPin
     * @param doctorInfo
     * @return
     */
    Future<Map<Long, Boolean>> judgeOpenServiceNew(String patientPin, DoctorInfoClientDTO doctorInfo);
}

package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;

/**
 * 医生反馈信息处理
 *
 * @author pengdeman
 */
public interface DoctorFeedbackInfoService {

    /**
     * 好评率展示规则处理
     *
     * @param patientEvaluationRate 好评率原值
     * @return 处理后的好评率
     */
    String patientEvaluationRateProcess(Double patientEvaluationRate);

    /**
     * 接诊人数展示规则处理
     *
     * @param receivePatientNum 接诊人数原值
     * @return 处理后的接诊人数
     */
    String receivePatientNumProcess(Long receivePatientNum);

    /**
     * 平均接诊时长规则处理
     *
     * @param doctorId 医生id
     * @return 处理后的接诊时长
     */
    DoctorAverageResponseTimeDTO averageResponseTimeProcess(Long doctorId);

}

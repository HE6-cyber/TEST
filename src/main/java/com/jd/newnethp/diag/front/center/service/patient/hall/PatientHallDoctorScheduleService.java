package com.jd.newnethp.diag.front.center.service.patient.hall;

import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.DoctorActiveBO;

import java.util.List;
import java.util.Map;

/**
 * 门诊大厅医生排班服务
 *
 * @author liujiangshan1
 * @date 2022-05-25 11:17
 */
public interface PatientHallDoctorScheduleService {

    /**
     * 当前医生是否参加活动
     * @param doctorId
     * @return
     */
    boolean isDoctorInActivityNow(Long doctorId);

    /**
     * 医生并发度是否已满
     * @param doctorId
     * @param upper
     * @return
     */
    boolean isConcurrencyFull(Long doctorId,Integer upper);

    /**
     * 返回并发满的医生id集合
     * @param doctorIds
     * @param upper
     * @return
     */
    List<Long> concurrencyFull(List<Long> doctorIds, Integer upper);


    /**
     * 当前医生是否参加活动,额外返回别的结果
     * @param doctorId
     * @return
     */
    DoctorActiveBO doctorInActivityNow(Long doctorId);

    /**
     * 获取当前时间 是否有门诊大厅 参加活动 ，1是有医生，0是没有医生参加
     * @return
     */
    Map<Long,Integer> getCurrentTextDotorCount(List<Long> deptIds);
}

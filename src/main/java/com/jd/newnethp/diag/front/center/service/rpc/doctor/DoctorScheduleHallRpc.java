package com.jd.newnethp.diag.front.center.service.rpc.doctor;

import com.jd.medicine.reservation.center.export.domain.SchedulePlanDTO;
import com.jd.medicine.reservation.center.export.domain.ScheduleQueryDTO;
import com.jd.medicine.reservation.center.export.domain.gw.plus.PlusScheduleDTO;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.medicine.reservation.center.export.outpatienthall.param.TimeSlotScheduleDoctorParam;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 门诊大厅医生排班
 *
 * @author liujiangshan1
 * @date 2022-05-24 21:38
 */
public interface DoctorScheduleHallRpc {

    /**
     * 查询医生可用排班
     */
    List<DoctorScheduleDetailDto> getDoctorScheduleList(Long doctorId, Date startTime, Date endTime);

    /**
     * 获取医生活动数
     */
    int getActivityDoctorCount(TimeSlotScheduleDoctorParam param);

    /**
     * 批量获取-查询医生可用排班
     */
    Map<Long, List<DoctorScheduleDetailDto>> mapDoctorScheduleListForDoctorIdList(List<Long> doctorIds, Date startTime, Date endTime);

    /**
     * 查询 门诊大厅图文某一科室 某天 最近的排班
     */
    DoctorScheduleDetailDto getLatestScheduleByDeptAndDay(Date scheduleData,Long firstDepartmentId);

    /**
     * 查询 门诊大厅图文某一科室 某天卡死hi 最近7天的排班,这个接口走的是缓存
     */
    DoctorScheduleDetailDto getLatestScheduleByDeptAndSevenDay(Date scheduleData,Long firstDepartmentId);

    /**
     * 获取医生活动数-查询多个科室id
     */
    Map<Long,Integer> getDeptActivityDoctorCount(TimeSlotScheduleDoctorParam param);

    /**
     * 某时间段排班医生id集合
     */
    List<Long> scheduleTimeSlotDoctorNum(TimeSlotScheduleDoctorParam timeSlotScheduleDoctorParam);

    /**
     * 根据医生id查询医生排班计划
     * @param scheduleQueryDTO
     * @return
     */
    List<SchedulePlanDTO> getSchedulePlanByDoctorId(ScheduleQueryDTO scheduleQueryDTO);

    /**
     * 患者根据医生id查询当前医生号源情况
     * @param scheduleQueryDTO
     * @return
     */
    List<PlusScheduleDTO> getSchedulePlanListByDoctorId(ScheduleQueryDTO scheduleQueryDTO);

}
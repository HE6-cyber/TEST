package com.jd.newnethp.diag.front.center.service.patient.hospital;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.hospital.dto.DoctorVenderDTO;
import com.jd.newnethp.diag.front.center.export.patient.hospital.dto.VisitPeriodResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.hospital.dto.VisitScheduleResultDTO;

import java.util.Map;

/**
 * 私域医生相关信息Service
 *
 * @author madekai
 * @date 2020-02-13 14:43
 */
public interface PrivateDoctorInfoService {

    /**
     * 根据DoctorId和venderId查询医生信息
     *
     * @param doctorId 医生信息
     * @param venderId 商家ID
     * @return 医生详情
     */
    DoctorDetailDTO getDoctorHospitalDoctorByVender(Long doctorId, Long venderId);

    /**
     * 查询挂号信息
     *
     * @param doctorId 医生id
     * @param secondDepartmentId 二级科室id
     * @return Map
     */
    Map queryRegistration(Long doctorId, Long secondDepartmentId);

    /**
     * 查询医生排班信息
     *
     * @param venderId 商家id
     * @param doctorId 医生id
     * @param deptId 科室id
     * @return VisitScheduleResultDTO
     */
    VisitScheduleResultDTO getVisitSchedule(Long venderId, Long doctorId, Long deptId);

    /**
     * 查询医生排班时间段
     *
     * @param venderId  商家id
     * @param visitCode 排班号
     * @param visitDate 排班日期
     * @return VisitPeriodResultDTO
     */
    VisitPeriodResultDTO getVisitPeriod(Long venderId, String visitCode, String visitDate);

    /**
     * 根据skuId获取医生信息
     *
     * @param skuId skuId
     * @return DoctorVenderDTO
     */
    DoctorVenderDTO getDoctorVenderBySkuId(Long skuId);
}

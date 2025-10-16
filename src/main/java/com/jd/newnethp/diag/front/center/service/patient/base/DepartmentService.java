package com.jd.newnethp.diag.front.center.service.patient.base;


import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;

import java.util.List;

/**
 * 患者端首页service接口
 *
 * @author jinxin25
 * @date 2018-11-13 10:45:15
 */
public interface DepartmentService {

    /**
     * 获取互联网医院所有科室
     *
     * @return List<AllDepartmentDTO>
     */
    List<AllDepartmentDTO> getAllDepartment();

    /**
     * 根据医院id查询该医院有医生的一级科室
     * @param hospitalId
     * @return
     */
    List<AllDepartmentDTO> getHasDoctorDepartmentByHospitalId(Long hospitalId);
}

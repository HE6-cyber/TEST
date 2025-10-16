package com.jd.newnethp.diag.front.center.service.patient.hall;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDepartmentParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDoctorParam;

import java.util.List;

/**
 * 门诊大厅图文服务
 *
 * @author liujiangshan1
 * @date 2022-05-26 20:30
 */
public interface PatientHallTextService {
    /**
     * 查询图文科室列表
     * @param hallDepartmentParam
     * @return
     */
    List<HallDepartmentDTO> queryImageTextDepartmentList(HallDepartmentParam hallDepartmentParam);

    /**
     * 查询图文医生
     * @param hallDepartmentParam
     * @return
     */
    List<HallDoctorDTO> queryTextDoctorList(HallDepartmentParam hallDepartmentParam);

    /**
     * 判断医生 并发度 和活动时间
     * @param doctorParam
     * @return
     */
    Boolean verifyDoctorActive(HallDoctorParam doctorParam);
}

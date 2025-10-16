package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorScheduleQueryParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorServiceParam;

import java.util.List;

public interface DoctorDiagnoseService {

    /**
     * 获取医生服务列表
     * @param param
     * @return
     */
    List<DoctorPhoneDiagDTO> getDoctorService(DoctorServiceParam param);

    /**
     * 获取医生排班
     * @param param
     * @return
     */
    List getDoctorSchedulePlanList(DoctorScheduleQueryParam param);
}

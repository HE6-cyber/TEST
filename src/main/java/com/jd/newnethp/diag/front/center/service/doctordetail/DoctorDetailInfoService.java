package com.jd.newnethp.diag.front.center.service.doctordetail;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;

/**
 * 医生详情服务
 * @author pengdeman
 */
public interface DoctorDetailInfoService {

    /**
     * 获取医生主页详情
     * @param queryDoctorDetailParam 入参
     * @return 医生详情信息
     */
    DoctorDetailConfigDTO getDoctorMainDetail(QueryDoctorDetailParam queryDoctorDetailParam);

}

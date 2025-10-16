package com.jd.newnethp.diag.front.center.service.docotrlist;

import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.CommonQueryDoctorListParam;
import com.jd.newnethp.diag.front.center.service.docotrlist.dto.DoctorListInfoDTO;

/**
 * 获取医生信息集合接口
 *
 * @author pengdeman
 */
public interface GetDoctorListInfoService {

    /**
     * 获取医生id集合
     *
     * @param param 入参
     * @return 医生列表信息
     */
    DoctorListInfoDTO getDoctorListInfo(CommonQueryDoctorListParam param);
}

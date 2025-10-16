package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;

import java.util.concurrent.Future;

/**
 * 批量查医生信息
 * author zhangshaodi
 *
 * @date 2023/4/8 14:23
 */
public interface RecommendedDoctorAsyncService {
    /**
     *
     * @param queryDoctorDetailParam
     * @param logId
     * @param traceId
     * @return
     */
    Future<DoctorDetailConfigDTO>  getDoctorDetailData(QueryDoctorDetailParam queryDoctorDetailParam, String logId, String traceId);
}

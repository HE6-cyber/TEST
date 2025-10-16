package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import java.util.List;
import java.util.concurrent.Future;

/**
 * 本地生活异步服务
 * author zhangshaodi
 *
 * @date 2022/7/12 15:18
 */
public interface LocalLifeAsyncService {
    /**
     * 查医生服务
     * @param doctorDetailResponses
     * @param queryDoctorDetailParam
     * @return
     */
    Future<Boolean> queryDoctorDataForLocalLife(List<DoctorDetailConfigDTO> doctorDetailResponses, QueryDoctorDetailParam queryDoctorDetailParam);
}

package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorRecommendResultDTO;

import java.util.List;
import java.util.Map;

/**
 * 京医速诊落地页,医生列表信息查询服务
 * @author jianyuxia
 * @date 2022/3/28 2:43 下午
 */
public interface JdDoctorRecommendService {
    /**
     * 京医速诊落地页,医生列表信息
     */
    List<DoctorRecommendResultDTO> queryJdDoctorRecommendList(Map map);
}

package com.jd.newnethp.diag.front.center.service.doctor.base.rpc;

import com.jd.health.recommend.export.domain.DepartmentDoctorRecommend;
import com.jd.health.recommend.export.domain.DepartmentDoctorRecommendQuery;

/**
 * 推荐系统接口
 *
 * @author dupenglun
 * @date 2020-09-21 14:10
 */
public interface DoctorRecommendRpc {

    /**
     * 楼层找医生推荐科室和推荐医生信息
     * @param departmentDoctorRecommendQuery
     * @return
     */
    DepartmentDoctorRecommend getDepartmentDoctorRecommend(DepartmentDoctorRecommendQuery departmentDoctorRecommendQuery);
}
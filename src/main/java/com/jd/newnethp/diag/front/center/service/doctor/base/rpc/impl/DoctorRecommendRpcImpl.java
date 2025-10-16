package com.jd.newnethp.diag.front.center.service.doctor.base.rpc.impl;

import com.jd.health.recommend.export.common.JsfResult;
import com.jd.health.recommend.export.domain.DepartmentDoctorRecommend;
import com.jd.health.recommend.export.domain.DepartmentDoctorRecommendQuery;
import com.jd.health.recommend.export.service.DoctorRecommendService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorRecommendRpc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 推荐系统接口
 *
 * @author dupenglun
 * @date 2020-09-21 14:17
 */
@Service
public class DoctorRecommendRpcImpl implements DoctorRecommendRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 医生推荐接口
     */
    @Autowired
    private DoctorRecommendService doctorRecommendService;

    @Override
    public DepartmentDoctorRecommend getDepartmentDoctorRecommend(DepartmentDoctorRecommendQuery departmentDoctorRecommendQuery) {
        logger.info("DoctorRecommendRpcImpl-->getDepartmentDoctorRecommend, departmentDoctorRecommendQuery:{}", JsonUtil.toJSONString(departmentDoctorRecommendQuery));
        DepartmentDoctorRecommend departmentDoctorRecommend = null;
        try {
            JsfResult<DepartmentDoctorRecommend> result = doctorRecommendService.getDepartmentDoctorRecommend(departmentDoctorRecommendQuery);
            logger.info("DoctorRecommendRpcImpl-->getDepartmentDoctorRecommend, result:{}", JsonUtil.toJSONString(result));
            if (result != null && result.getSuccess()) {
                departmentDoctorRecommend = result.getData();
            }
        } catch (Throwable e) {
            logger.error("DoctorRecommendRpcImpl-->getDepartmentDoctorRecommend,error", e);
        }
        logger.info("DoctorRecommendRpcImpl-->getDepartmentDoctorRecommend is end, departmentDoctorRecommend:{}", JsonUtil.toJSONString(departmentDoctorRecommend));
        return departmentDoctorRecommend;
    }
}
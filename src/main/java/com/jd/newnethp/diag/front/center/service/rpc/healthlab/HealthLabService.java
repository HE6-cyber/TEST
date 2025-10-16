package com.jd.newnethp.diag.front.center.service.rpc.healthlab;

import com.jd.ais.health.domain.dto.GrantAuthForPatientDataDto;
import com.jd.ais.health.domain.param.GrantAuthForPatientDataParam;

/**
 * 血糖仪体检报告
 * @author zhangkai317
 */
public interface HealthLabService {

    /**
     * 查询血糖仪url
     * @param param
     * @return
     */
    GrantAuthForPatientDataDto grantAuthForPatientData(GrantAuthForPatientDataParam param);


}

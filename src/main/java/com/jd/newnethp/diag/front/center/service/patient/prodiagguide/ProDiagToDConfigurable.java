package com.jd.newnethp.diag.front.center.service.patient.prodiagguide;

import com.jd.newnethp.diag.front.center.common.domain.GreetingConfig;

import java.util.Map;

public interface ProDiagToDConfigurable {

    /**
     * 获取导诊语配置明细
     * @param duccKey
     * @return
     */
    GreetingConfig getGuideDetail(String toDScene,Map<String,Object> env);
}

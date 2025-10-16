package com.jd.newnethp.diag.front.center.service.script.fastdiagfloor;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * 皮肤医院极速问诊楼层场景
 *
 * @author pengdeman
 */
public class FrontFassFastDiagFloorSkinHospitals extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 极速问诊楼层皮肤科医院配置key
     */
    private static final String FAST_DIAG_FLOOR_SKIN_HOSPITALS_CONFIG_KEY = "fast_diag_floor_skin_hospitals";

    @Override
    public Object run(Binding binding) {
        logger.info("FastDiagFloorSkinHospitals->入参为={}", JsonUtil.toJSONString(binding));
        Map<String, Object> fastDiagFloorSkinHospitalsConfig = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, FAST_DIAG_FLOOR_SKIN_HOSPITALS_CONFIG_KEY, Map.class, null);
        logger.info("FastDiagFloorSkinHospitals->返回为={}", JsonUtil.toJSONString(fastDiagFloorSkinHospitalsConfig));
        return fastDiagFloorSkinHospitalsConfig;
    }
}

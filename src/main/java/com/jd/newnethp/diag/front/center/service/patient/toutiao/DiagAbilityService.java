package com.jd.newnethp.diag.front.center.service.patient.toutiao;

/**
 * 头条-问诊能力service
 *
 * @author madekai
 * @date 2020-01-29 15:48
 */
public interface DiagAbilityService {

    /**
     * 接诊挤压状态接口
     *
     * @return Integer 0-正常 1-接诊繁忙
     */
    Integer getDiagAbilityStatus();
}

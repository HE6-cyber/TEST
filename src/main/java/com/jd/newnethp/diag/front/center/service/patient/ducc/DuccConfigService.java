package com.jd.newnethp.diag.front.center.service.patient.ducc;

import com.jd.medicine.b2c.base.export.domain.Result;

/**
 * ducc配置相关
 *
 * @author pengdeman
 */
public interface DuccConfigService {

    /**
     * 获取ducc配置
     *
     * @param duccKey ducc key
     * @param userPin 用户pin
     * @return ducc配置
     */
    Result<String> getDuccConfig(String duccKey, String userPin);

    /**
     * 获取ducc配置+租户
     *
     * @param duccKey ducc key
     * @param userPin 用户pin
     * @return ducc配置
     */
    Result<String> getDuccConfig(String duccKey, String userPin,String tenantId);
}

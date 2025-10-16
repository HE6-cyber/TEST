package com.jd.newnethp.diag.front.center.service.patient.lrj;

import java.util.Map;

/**
 * 老人机权限服务
 *
 * @author liudehui1
 * @date 2019-11-19 17:16
 */
public interface LrjAuthService {

    /**
     * 根据token获取pin
     *
     * @param token 老人机token
     * @return 用户pin
     */
    String getPinByToken(String token);

    /**
     * 从网关参数中 获取token。再进行登录鉴权
     *
     * @param gwParam 网关参数
     * @return 登录用户pin
     */
    String getPin(Map gwParam);

    /**
     * 获取父母的pin
     * body中需要存在父母的手机号
     * lrj_patient_phone   密文
     *
     * @param gwParam 网关参数
     * @return 父母的pin
     * 越权会抛出异常
     */
    String getPatientPin(Map gwParam);

    /**
     * 根据openId获取pin
     *
     * @param openId openId
     * @return 用户pin
     */
    String getPinByOpenId(String openId);
}

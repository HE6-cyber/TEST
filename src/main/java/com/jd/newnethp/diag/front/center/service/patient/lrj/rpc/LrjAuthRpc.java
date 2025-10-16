package com.jd.newnethp.diag.front.center.service.patient.lrj.rpc;

import com.jd.open.user.export.domain.PinResult;

/**
 * 老人机 鉴权类rpc
 *
 * @author liudehui1
 * @date 2019-11-20 16:13
 */
public interface LrjAuthRpc {
    /**
     * 无线登陆侧，根据 appId 和 openId 查询 用户信息
     *
     * @param openId
     * @return
     */
    PinResult getPinByOpenid(String openId);

    /**
     * 根据token 获取openId
     */
    String getOpenIdByToken(String token);

    /**
     * 通过手机号查询用户PIN
     * @param mobile
     * @return
     */
    String getPinByMobile(String mobile);
}

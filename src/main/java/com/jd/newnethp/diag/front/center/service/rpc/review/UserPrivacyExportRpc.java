package com.jd.newnethp.diag.front.center.service.rpc.review;

/**
 * Created with JD.com
 * Description:用户隐私配置RPC
 *
 * @author: zhaohuimiao1
 * @date: 2021/10/12
 * @time: 11:13
 */
public interface UserPrivacyExportRpc {
    /**
     * 设置用户隐私
     *
     * @param userPin
     * @return
     */
    Boolean setUserPrivacy(String userPin, Integer type);

    /**
     * 获取用户隐私状态
     *
     * @param userPin
     * @return
     */
    Boolean getUserPrivacy(String userPin);
}

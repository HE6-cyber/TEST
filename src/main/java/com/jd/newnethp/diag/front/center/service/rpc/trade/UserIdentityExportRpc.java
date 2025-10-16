package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.newnethp.diag.review.center.export.dto.UserIdentityDTO;

/**
 * @author : dpy
 * @version V1.0
 * @Description: 用户身份判断rpc接口
 * @date Date : 2024年08月29日 4:16 下午
 */
public interface UserIdentityExportRpc {
    /**
     *  查询用户身份
     * @param pin
     * @return
     */
    UserIdentityDTO queryUserIdentity(String pin);
}
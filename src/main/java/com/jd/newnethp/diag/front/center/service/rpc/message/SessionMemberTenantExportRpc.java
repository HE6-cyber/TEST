package com.jd.newnethp.diag.front.center.service.rpc.message;

import com.jdh.trade.person.biz.sdk.dto.im.UserInfo;

import java.util.List;

/**
 * 获取群聊内的pin
 * @author chengang69
 * @date 2020-09-09 11:44
 */
public interface SessionMemberTenantExportRpc {

    /**
     * 获取群聊内的pin
     * @param sid
     * @return
     */
    List<UserInfo> queryGroupMembers(String sid);
}

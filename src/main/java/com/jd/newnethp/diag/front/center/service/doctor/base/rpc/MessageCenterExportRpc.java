package com.jd.newnethp.diag.front.center.service.doctor.base.rpc;

import com.jd.newnethp.diag.message.center.export.dto.msgcenter.StandardJdPushMessageDTO;


/**
 * 消息中心接口
 *
 * @author zhangna12
 * @date 2020-06-02
 */
public interface MessageCenterExportRpc {

    /**
     * 推送push消息
     * @param messageDTO
     * @return
     */
    Boolean sendJdPushMessage(StandardJdPushMessageDTO messageDTO);

}
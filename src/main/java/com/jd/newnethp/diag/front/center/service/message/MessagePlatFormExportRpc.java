package com.jd.newnethp.diag.front.center.service.message;

import com.jd.newnethp.diag.message.platform.trigger.dto.RequestMessage;
import com.jd.newnethp.diag.message.platform.trigger.dto.ResponseMessage;

/**
 * 消息平台export接口
 * @author ：zhangna12
 * @date ：2024/4/15 2:39 下午
 */
public interface MessagePlatFormExportRpc {

    /**
     * 发送消息
     * 使用场景：待接诊页AI收集患者病情，发送消息
     */
    ResponseMessage sendMessage(RequestMessage requestMessage);
}
package com.jd.newnethp.diag.front.center.service.rpc.review;

/**
 * 消息发送结果情况服务
 *
 * @author zhaobaolin1
 * @date 2021-12-09 11:35 上午
 **/
public interface MessageSendExportRpc {


    /**
     * 获取医生端发送消息时间，如果没有表明没发送或者缓存已经过期，处理逻辑也是一样的
     * @param diagId
     * @return
     */
    Long getSupplementButtonSentTime(Long diagId);
}

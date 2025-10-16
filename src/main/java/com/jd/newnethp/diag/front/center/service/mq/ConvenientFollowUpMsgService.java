package com.jd.newnethp.diag.front.center.service.mq;

/**
 * 便捷复诊消息处理类
 */
public interface ConvenientFollowUpMsgService {

    /**
     * 便捷复诊消息发送
     * @param message
     * @param listener
     * @return
     */
    Boolean sendConvenientFollowUpMsg(String message, String listener);

}
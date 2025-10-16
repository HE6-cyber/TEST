package com.jd.newnethp.diag.front.center.service.mq;

/**
 * 医生新动态提醒消息处理
 * @author chenweixu3
 * @date 2022/8/29 5:53 PM
 **/
public interface HealthCmsContentChangeService {

    /**
     * 消息发送
     */
    Boolean sendMessage(String text);

}
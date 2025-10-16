package com.jd.newnethp.diag.front.center.service.mq;


import com.jd.newnethp.media.diag.export.media.entity.MobileStatusEvent;

/**
 * 中台电话事件处理接口
 *
 * @author chenweixu3
 * @date 2022/3/28 5:45 PM
 **/
public interface MobileStatusEventMqService {

    /**
     * 处理电话事件
     * @param mobileStatusEvent
     * @return
     */
    Boolean dealMobileStatusEvent(MobileStatusEvent mobileStatusEvent);

}
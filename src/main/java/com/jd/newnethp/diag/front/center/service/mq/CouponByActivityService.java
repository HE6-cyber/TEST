package com.jd.newnethp.diag.front.center.service.mq;

import com.jd.newnethp.diag.front.center.service.patient.rights.param.CouponByActivityDTO;

/**
 * 根据活动发送优惠券接口
 *
 * @author chenweixu3
 * @date 2022/3/28 5:45 PM
 **/
public interface CouponByActivityService {

    /**
     * 根据活动发送优惠券
     * @param
     * @return
     */
    Boolean sendCouponByActivityType(CouponByActivityDTO couponByActivityDTO);

}
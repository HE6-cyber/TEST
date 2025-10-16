package com.jd.newnethp.diag.front.center.service.patient.ordercbd;

import com.jd.order.sdk.domain.result.OrderInfoQueryResult;

/**
 * Interface OrderMiddlewareRemoteService
 * 订单中台
 *
 * @author jinxin25
 * @date 2019-12-24
 */
public interface OrderMiddlewareRemoteService {

    /**
     * Method getOrderData
     *
     * @param orderId of type Long
     * @return OrderCBDDetail
     */
    OrderInfoQueryResult getOrderData(String pin, Long orderId);
}

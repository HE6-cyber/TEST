package com.jd.newnethp.diag.front.center.service.patient.ordercbd.impl;

import com.jd.newnethp.diag.front.center.service.patient.ordercbd.OrderMiddlewareRemoteService;
import com.jd.order.sdk.domain.result.OrderInfoQueryResult;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;

public class LoadOrderDataTask implements Callable<OrderInfoQueryResult> {

    private String pin;

    private Long orderId;

    private OrderMiddlewareRemoteService orderMiddlewareRemoteService;

    private CountDownLatch countDownLatch;

    public LoadOrderDataTask(String pin, Long orderId, OrderMiddlewareRemoteService orderMiddlewareRemoteService, CountDownLatch countDownLatch) {
        this.pin = pin;
        this.orderId = orderId;
        this.orderMiddlewareRemoteService = orderMiddlewareRemoteService;
        this.countDownLatch = countDownLatch;
    }

    @Override
    public OrderInfoQueryResult call() throws Exception {

        OrderInfoQueryResult orderData = null;
        try {
            orderData = orderMiddlewareRemoteService.getOrderData(pin, orderId);
        } catch (Exception e) {
        } finally {
            countDownLatch.countDown();
        }
        return orderData;
    }
}

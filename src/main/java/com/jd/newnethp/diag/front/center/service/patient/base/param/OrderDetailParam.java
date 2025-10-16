package com.jd.newnethp.diag.front.center.service.patient.base.param;

/**
 * 描述
 * @author zhangshaodi
 *
 * @date 2022/12/27 16:24
 */
public class OrderDetailParam {

    /**
     * 用户pin
     */
    private String userPin;

    /**
     * 订单ID
     */
    private Long orderId;
    /**
     * 业务来源
     */
    private String businessSource;

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getBusinessSource() {
        return businessSource;
    }

    public void setBusinessSource(String businessSource) {
        this.businessSource = businessSource;
    }
}

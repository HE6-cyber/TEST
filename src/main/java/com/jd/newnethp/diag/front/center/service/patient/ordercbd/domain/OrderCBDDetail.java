package com.jd.newnethp.diag.front.center.service.patient.ordercbd.domain;


public class OrderCBDDetail {

    /**
     * orderId
     */
    private Long orderId;
    /**
     *
     * 机构号
     */
    private Integer orgId;
    /**
     * 订单类型
     */
    private Integer orderType;
    /**
     * 订单标记
     */
    private String sendPay;
    /**
     * 是否取消
     */
    private Integer yn;
    /**
     * 发票状态
     */
    private Integer idInvoicePutType;
    /**
     * 发票类型
     */
    private Integer idInvoiceType;
    /**
     * 下单时间
     */
    private String orderDate;
    /**
     * 商家编号
     */
    private String venderId;
    /**
     *
     */
    private Integer orderState;

    public Long getOrderId() {
        return orderId;
    }

    public OrderCBDDetail setOrderId(Long orderId) {
        this.orderId = orderId;
        return this;
    }

    public Integer getOrgId() {
        return orgId;
    }

    public OrderCBDDetail setOrgId(Integer orgId) {
        this.orgId = orgId;
        return this;
    }

    public Integer getOrderType() {
        return orderType;
    }

    public OrderCBDDetail setOrderType(Integer orderType) {
        this.orderType = orderType;
        return this;
    }

    public String getSendPay() {
        return sendPay;
    }

    public OrderCBDDetail setSendPay(String sendPay) {
        this.sendPay = sendPay;
        return this;
    }

    public Integer getYn() {
        return yn;
    }

    public OrderCBDDetail setYn(Integer yn) {
        this.yn = yn;
        return this;
    }

    public Integer getIdInvoicePutType() {
        return idInvoicePutType;
    }

    public OrderCBDDetail setIdInvoicePutType(Integer idInvoicePutType) {
        this.idInvoicePutType = idInvoicePutType;
        return this;
    }

    public Integer getIdInvoiceType() {
        return idInvoiceType;
    }

    public OrderCBDDetail setIdInvoiceType(Integer idInvoiceType) {
        this.idInvoiceType = idInvoiceType;
        return this;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public OrderCBDDetail setOrderDate(String orderDate) {
        this.orderDate = orderDate;
        return this;
    }

    public String getVenderId() {
        return venderId;
    }

    public OrderCBDDetail setVenderId(String venderId) {
        this.venderId = venderId;
        return this;
    }

    public Integer getOrderState() {
        return orderState;
    }

    public OrderCBDDetail setOrderState(Integer orderState) {
        this.orderState = orderState;
        return this;
    }

    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("OrderCBDDetail{");
        sb.append("orderId=").append(orderId);
        sb.append(", orgId=").append(orgId);
        sb.append(", orderType=").append(orderType);
        sb.append(", sendPay='").append(sendPay).append('\'');
        sb.append(", yn=").append(yn);
        sb.append(", idInvoicePutType=").append(idInvoicePutType);
        sb.append(", idInvoiceType=").append(idInvoiceType);
        sb.append(", orderDate='").append(orderDate).append('\'');
        sb.append(", venderId='").append(venderId).append('\'');
        sb.append(", orderState=").append(orderState);
        sb.append('}');
        return sb.toString();
    }
}

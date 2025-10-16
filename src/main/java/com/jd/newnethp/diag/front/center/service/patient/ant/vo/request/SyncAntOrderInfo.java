package com.jd.newnethp.diag.front.center.service.patient.ant.vo.request;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author wangmeng247
 * @date 2019/12/19 10:11:26
 */
public class SyncAntOrderInfo {
    /**
     * 订单id
     */
    private String orderId;
    /**
     * 订单完成时间
     */
    private Date orderFinishTime;
    /**
     * 下单设备 1:pc，2:无线
     */
    private Integer orderEmt;
    /**
     * 订单金额
     */
    private BigDecimal price;
    /**
     * 订单状态
     */
    private Integer orderStatus;
    /**
     * 下单时间
     */
    private Date orderTime;
    /**
     * sku总数
     */
    private Integer skuNum;
    /**
     * 微信openId
     */
    private String openId;
    /**
     * 订单创建时间
     */
    private Date created;

    /**
     * 渠道商id
     */
    private String facilitatorId;

    /**
     * 子联盟ID(获取链接时传的自定义参数)
     */
    private String subUnionId;

    /**
     * sku信息
     */
    private List<SyncAntSkuInfo> skuInfoList;

    public String getOrderId() {
        return orderId;
    }

    public SyncAntOrderInfo setOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public Date getOrderFinishTime() {
        return orderFinishTime;
    }

    public SyncAntOrderInfo setOrderFinishTime(Date orderFinishTime) {
        this.orderFinishTime = orderFinishTime;
        return this;
    }

    public Integer getOrderEmt() {
        return orderEmt;
    }

    public SyncAntOrderInfo setOrderEmt(Integer orderEmt) {
        this.orderEmt = orderEmt;
        return this;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public SyncAntOrderInfo setPrice(BigDecimal price) {
        this.price = price;
        return this;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public SyncAntOrderInfo setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
        return this;
    }

    public Date getOrderTime() {
        return orderTime;
    }

    public SyncAntOrderInfo setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
        return this;
    }

    public Integer getSkuNum() {
        return skuNum;
    }

    public SyncAntOrderInfo setSkuNum(Integer skuNum) {
        this.skuNum = skuNum;
        return this;
    }

    public String getOpenId() {
        return openId;
    }

    public SyncAntOrderInfo setOpenId(String openId) {
        this.openId = openId;
        return this;
    }

    public Date getCreated() {
        return created;
    }

    public SyncAntOrderInfo setCreated(Date created) {
        this.created = created;
        return this;
    }

    public String getFacilitatorId() {
        return facilitatorId;
    }

    public SyncAntOrderInfo setFacilitatorId(String facilitatorId) {
        this.facilitatorId = facilitatorId;
        return this;
    }

    public String getSubUnionId() {
        return subUnionId;
    }

    public SyncAntOrderInfo setSubUnionId(String subUnionId) {
        this.subUnionId = subUnionId;
        return this;
    }

    public List<SyncAntSkuInfo> getSkuInfoList() {
        return skuInfoList;
    }

    public SyncAntOrderInfo setSkuInfoList(List<SyncAntSkuInfo> skuInfoList) {
        this.skuInfoList = skuInfoList;
        return this;
    }
}

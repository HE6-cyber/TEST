package com.jd.newnethp.diag.front.center.service.patient.ant.vo;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author wangmeng247
 * @date 2019/12/19 09:48:37
 */
public class AntOrderInfo<T> {
    /**
     * 订单id
     */
    private Long orderId;
    /**
     * ‘逆向订单 1是 2否’
     */
    private Integer reverseOrder;

    /**
     * 订单完结时间
     */
    private Date orderFinishTime;

    /**
     * 预估结算时间
     */
    private String prospectPayTime;

    /**
     * 下单设备 1:pc，2:无线
     */
    private Integer orderEmt;

    /**
     * 下单时间
     */
    private Date orderTime;

    /**
     * 子联盟ID(获取链接时传的自定义参数)
     */
    private String subUnionId;
    /**
     * 订单金额
     */
    private BigDecimal price;

    /**
     * 订单状态:-1：未知,2.无效-拆单,3.无效-取消,4.无效-京东帮帮主订单,5.无效-账号异常,6.无效-赠品类目不返佣,7.无效-校园订单,
     * 8.无效-企业订单,9.无效-团购订单,10.无效-开增值税专用发票订单,11.无效-乡村推广员下单,12.无效-自己推广自己下单,
     * 13.无效-违规订单,14.无效-来源与备案网址不符,15.待付款,16.已付款,17.已完成,18.已结算
     */
    private Integer orderStatus;
    /**
     * 推客获得的实际佣金
     */
    private BigDecimal actualFee;
    /**
     * 实际计佣金额
     */
    private BigDecimal actualCosPrice;
    /**
     * 推客的预估佣金
     */
    private BigDecimal estimateFee;
    /**
     * 预估记俑金额
     */
    private BigDecimal estimateCosPrice;
    /**
     * 父单ID（京东真实订单号）
     */
    private Long parentId;

    /**
     * 创建时间
     */
    private Date created;

    /**
     * 修改时间
     */
    private Date modified;

    /**
     * 扩展信息
     */
    private String extra_data;

    /**
     * sku信息
     */
    private T skuInfoList;

    public Long getOrderId() {
        return orderId;
    }

    public AntOrderInfo<T> setOrderId(Long orderId) {
        this.orderId = orderId;
        return this;
    }

    public Integer getReverseOrder() {
        return reverseOrder;
    }

    public AntOrderInfo<T> setReverseOrder(Integer reverseOrder) {
        this.reverseOrder = reverseOrder;
        return this;
    }

    public Date getOrderFinishTime() {
        return orderFinishTime;
    }

    public AntOrderInfo<T> setOrderFinishTime(Date orderFinishTime) {
        this.orderFinishTime = orderFinishTime;
        return this;
    }

    public String getProspectPayTime() {
        return prospectPayTime;
    }

    public AntOrderInfo<T> setProspectPayTime(String prospectPayTime) {
        this.prospectPayTime = prospectPayTime;
        return this;
    }

    public Integer getOrderEmt() {
        return orderEmt;
    }

    public AntOrderInfo<T> setOrderEmt(Integer orderEmt) {
        this.orderEmt = orderEmt;
        return this;
    }

    public Date getOrderTime() {
        return orderTime;
    }

    public AntOrderInfo<T> setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
        return this;
    }

    public String getSubUnionId() {
        return subUnionId;
    }

    public AntOrderInfo<T> setSubUnionId(String subUnionId) {
        this.subUnionId = subUnionId;
        return this;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public AntOrderInfo<T> setPrice(BigDecimal price) {
        this.price = price;
        return this;
    }

    public Integer getOrderStatus() {
        return orderStatus;
    }

    public AntOrderInfo<T> setOrderStatus(Integer orderStatus) {
        this.orderStatus = orderStatus;
        return this;
    }

    public BigDecimal getActualFee() {
        return actualFee;
    }

    public AntOrderInfo<T> setActualFee(BigDecimal actualFee) {
        this.actualFee = actualFee;
        return this;
    }

    public BigDecimal getActualCosPrice() {
        return actualCosPrice;
    }

    public AntOrderInfo<T> setActualCosPrice(BigDecimal actualCosPrice) {
        this.actualCosPrice = actualCosPrice;
        return this;
    }

    public BigDecimal getEstimateFee() {
        return estimateFee;
    }

    public AntOrderInfo<T> setEstimateFee(BigDecimal estimateFee) {
        this.estimateFee = estimateFee;
        return this;
    }

    public BigDecimal getEstimateCosPrice() {
        return estimateCosPrice;
    }

    public AntOrderInfo<T> setEstimateCosPrice(BigDecimal estimateCosPrice) {
        this.estimateCosPrice = estimateCosPrice;
        return this;
    }

    public Long getParentId() {
        return parentId;
    }

    public AntOrderInfo<T> setParentId(Long parentId) {
        this.parentId = parentId;
        return this;
    }

    public Date getCreated() {
        return created;
    }

    public AntOrderInfo<T> setCreated(Date created) {
        this.created = created;
        return this;
    }

    public Date getModified() {
        return modified;
    }

    public AntOrderInfo<T> setModified(Date modified) {
        this.modified = modified;
        return this;
    }

    public String getExtra_data() {
        return extra_data;
    }

    public AntOrderInfo<T> setExtra_data(String extra_data) {
        this.extra_data = extra_data;
        return this;
    }

    public T getSkuInfoList() {
        return skuInfoList;
    }

    public AntOrderInfo<T> setSkuInfoList(T skuInfoList) {
        this.skuInfoList = skuInfoList;
        return this;
    }
}

package com.jd.newnethp.diag.front.center.service.patient.coupon.domain;

/**
 * 活动券信息
 *
 * @author pengdeman
 */
public class CouponTemplateVO {
    private String putKey;
    /**
     * 批次id
     */
    private Long batchId;
    /**
     * 优惠券标题
     */
    private String couponTitle;
    /**
     * 优惠金额
     */
    private Double discount;
    /**
     * 限额
     */
    private Double quota;
    /**
     * 券类型 0满减 3满折
     */
    private Integer couponStyle;

    private Integer couponCount;
    /**
     * 优惠券类型字典：0京券 1东券
     */
    private Integer couponType;
    /**
     * 用券范围类型字典：0全品类 1限品类 2限店铺 3限店铺商品
     */
    private Integer couponKind;
    private String activityKey;
    /**
     * 券有效期描述
     */
    private String couponValidityDesc;
    /**
     * 限品类说明
     */
    private String limitStr;

    /**
     * 优惠券前端状态
     * 1、已到账&未使用
     * 按钮文案：【立即使用】，点击跳转至商品凑单页
     * 右上角戳：已到账
     * 2、未生效
     * 按钮文案：【即将生效】，不可跳转，toast提示“该优惠券尚未生效”
     * 右上角戳：未生效
     * 3、已使用
     * 按钮文案：【已使用】，不可跳转，toast提示“该优惠券已使用”
     * 右上角戳：已使用
     * 4、已过期
     * 按钮文案：【立即使用】，toast提示“该优惠券已过期”
     * 右上角戳：已过期
     */
    private Integer couponStatus;

    /**
     * 开始时间
     */
    private Long beginTime;

    /**
     * 结束时间
     */
    private Long endTime;

    /**
     * 折扣值
     */
    private Double discountFactor;

    public String getPutKey() {
        return putKey;
    }

    public void setPutKey(String putKey) {
        this.putKey = putKey;
    }

    public Long getBatchId() {
        return batchId;
    }

    public void setBatchId(Long batchId) {
        this.batchId = batchId;
    }

    public String getCouponTitle() {
        return couponTitle;
    }

    public void setCouponTitle(String couponTitle) {
        this.couponTitle = couponTitle;
    }

    public Double getDiscount() {
        return discount;
    }

    public void setDiscount(Double discount) {
        this.discount = discount;
    }

    public Double getQuota() {
        return quota;
    }

    public void setQuota(Double quota) {
        this.quota = quota;
    }

    public Integer getCouponStyle() {
        return couponStyle;
    }

    public void setCouponStyle(Integer couponStyle) {
        this.couponStyle = couponStyle;
    }

    public Integer getCouponCount() {
        return couponCount;
    }

    public void setCouponCount(Integer couponCount) {
        this.couponCount = couponCount;
    }

    public Integer getCouponType() {
        return couponType;
    }

    public void setCouponType(Integer couponType) {
        this.couponType = couponType;
    }

    public Integer getCouponKind() {
        return couponKind;
    }

    public void setCouponKind(Integer couponKind) {
        this.couponKind = couponKind;
    }

    public String getActivityKey() {
        return activityKey;
    }

    public void setActivityKey(String activityKey) {
        this.activityKey = activityKey;
    }

    public String getCouponValidityDesc() {
        return couponValidityDesc;
    }

    public void setCouponValidityDesc(String couponValidityDesc) {
        this.couponValidityDesc = couponValidityDesc;
    }

    public String getLimitStr() {
        return limitStr;
    }

    public void setLimitStr(String limitStr) {
        this.limitStr = limitStr;
    }

    public Integer getCouponStatus() {
        return couponStatus;
    }

    public void setCouponStatus(Integer couponStatus) {
        this.couponStatus = couponStatus;
    }

    public Long getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(Long beginTime) {
        this.beginTime = beginTime;
    }

    public Long getEndTime() {
        return endTime;
    }

    public void setEndTime(Long endTime) {
        this.endTime = endTime;
    }

    public Double getDiscountFactor() {
        return discountFactor;
    }

    public void setDiscountFactor(Double discountFactor) {
        this.discountFactor = discountFactor;
    }

    @Override
    public String toString() {
        return "CouponTemplateVO{" +
                "putKey='" + putKey + '\'' +
                ", batchId=" + batchId +
                ", couponTitle='" + couponTitle + '\'' +
                ", discount=" + discount +
                ", quota=" + quota +
                ", couponStyle=" + couponStyle +
                ", couponCount=" + couponCount +
                ", couponType=" + couponType +
                ", couponKind=" + couponKind +
                ", activityKey='" + activityKey + '\'' +
                ", couponValidityDesc='" + couponValidityDesc + '\'' +
                ", limitStr='" + limitStr + '\'' +
                ", couponStatus=" + couponStatus +
                ", beginTime=" + beginTime +
                ", endTime=" + endTime +
                ", discountFactor=" + discountFactor +
                '}';
    }
}

package com.jd.newnethp.diag.front.center.service.patient.base.param;

import java.math.BigDecimal;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/29 19:03
 */
public class DoctorSkuInfo {

    private Long activityId;
    private Integer activityType;
    private Long effectiveTime;
    private Long deadTime;
    private Long skuId;
    private BigDecimal activityPrice;
    private BigDecimal originalPrice;
    private Integer remainingNum;
    private String doctorActivityScope;
    private Long relationSku;
    private String activityName;
    private Integer roundTimes;

    public Long getActivityId() {
        return activityId;
    }

    public void setActivityId(Long activityId) {
        this.activityId = activityId;
    }

    public Integer getActivityType() {
        return activityType;
    }

    public void setActivityType(Integer activityType) {
        this.activityType = activityType;
    }

    public Long getEffectiveTime() {
        return effectiveTime;
    }

    public void setEffectiveTime(Long effectiveTime) {
        this.effectiveTime = effectiveTime;
    }

    public Long getDeadTime() {
        return deadTime;
    }

    public void setDeadTime(Long deadTime) {
        this.deadTime = deadTime;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public BigDecimal getActivityPrice() {
        return activityPrice;
    }

    public void setActivityPrice(BigDecimal activityPrice) {
        this.activityPrice = activityPrice;
    }

    public BigDecimal getOriginalPrice() {
        return originalPrice;
    }

    public void setOriginalPrice(BigDecimal originalPrice) {
        this.originalPrice = originalPrice;
    }

    public Integer getRemainingNum() {
        return remainingNum;
    }

    public void setRemainingNum(Integer remainingNum) {
        this.remainingNum = remainingNum;
    }

    public String getDoctorActivityScope() {
        return doctorActivityScope;
    }

    public void setDoctorActivityScope(String doctorActivityScope) {
        this.doctorActivityScope = doctorActivityScope;
    }

    public Long getRelationSku() {
        return relationSku;
    }

    public void setRelationSku(Long relationSku) {
        this.relationSku = relationSku;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public Integer getRoundTimes() {
        return roundTimes;
    }

    public void setRoundTimes(Integer roundTimes) {
        this.roundTimes = roundTimes;
    }
}

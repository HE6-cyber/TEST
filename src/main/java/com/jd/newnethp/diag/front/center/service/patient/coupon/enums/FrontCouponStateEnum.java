package com.jd.newnethp.diag.front.center.service.patient.coupon.enums;


/**
 * 新人活动优惠券通天塔券状态枚举
 *
 * @author pengdeman
 */
public enum FrontCouponStateEnum {

    IMMEDIATE_USE(1, "已到账未使用，按钮文案【立即使用】标签【已到账】"),
    NOT_TAKE_EFFECT(2, "未生效，按钮文案【即将生效】标签【未生效】"),
    HAVE_BEEN_USE(3, "已使用，按钮文案【已使用】标签【已使用】"),
    EXPIRED(4, "已过期，按钮文案【立即使用】标签【已过期】"),
    ;

    private Integer state;
    private String desc;


    FrontCouponStateEnum(Integer state, String desc) {
        this.state = state;
        this.desc = desc;
    }

    public Integer getState() {
        return state;
    }

    public void setState(Integer state) {
        this.state = state;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}

package com.jd.newnethp.diag.front.center.service.patient.rights.param;

/**
 * 根据活动发送优惠券实体
 * @author chenweixu3
 * @date 2022/4/2 4:57 PM
 **/
public class CouponByActivityDTO {

    /**
     * 用户pin
     */
    private String userPin;
    /**
     * 问诊单id
     */
    private Long platformDiagId;
    /**
     * 活动type
     */
    private Integer activityType;
    /**
     * 是否防重（0：否；1：是；）
     * 【注】默认不防重
     */
    private Short needPrevent;
    /**
     * 防重过期时间，单位秒（对应复诊接口的timeOut）
     */
    private Long preventTimeOut;

    public CouponByActivityDTO() {
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public Long getPlatformDiagId() {
        return platformDiagId;
    }

    public void setPlatformDiagId(Long platformDiagId) {
        this.platformDiagId = platformDiagId;
    }

    public Integer getActivityType() {
        return activityType;
    }

    public void setActivityType(Integer activityType) {
        this.activityType = activityType;
    }

    public Short getNeedPrevent() {
        return needPrevent;
    }

    public void setNeedPrevent(Short needPrevent) {
        this.needPrevent = needPrevent;
    }

    public Long getPreventTimeOut() {
        return preventTimeOut;
    }

    public void setPreventTimeOut(Long preventTimeOut) {
        this.preventTimeOut = preventTimeOut;
    }

}
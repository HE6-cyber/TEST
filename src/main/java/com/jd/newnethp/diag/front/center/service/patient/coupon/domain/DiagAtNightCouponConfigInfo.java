package com.jd.newnethp.diag.front.center.service.patient.coupon.domain;

import lombok.Data;

/**
 * @Description:
 * @Author liliting1
 * @Date 2022/7/5 4:24 下午
 */
@Data
public class DiagAtNightCouponConfigInfo {

    /**
     * 用户身份类型
     */
    private Integer type;
    /**
     * 活动类型
     */
    private Integer activityType;
    /**
     * 活动id
     */
    private Long activityId;
    /**
     * 租户类型
     */
    private String tenantType;
    /**
     * 背景图片地址
     */
    private String backGroundImageUrl;


}
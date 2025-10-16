package com.jd.newnethp.diag.front.center.service.patient.coupon.domain;

import java.util.List;
import java.util.Map;

/**
 * CouponTagConfigInfo
 *
 * @author niutieliang
 * @date 2022-05-09 16:07
 */
public class CouponTagConfigInfo {
    /**
     * 是否获取开关
     */
    private Boolean isSearch;
    /**
     * 活动类型
     */
    private Integer activityType;
    /**
     * 租户类型
     */
    private String tenantType;
    /**
     * 用户标签与优惠券标识映射
     */
    private Map<String,String> labelTag;

    /**
     * 活动类型list
     */
    private List<Integer> activityTypeList;

    public Boolean getSearch() {
        return isSearch;
    }

    public void setSearch(Boolean search) {
        isSearch = search;
    }

    public Integer getActivityType() {
        return activityType;
    }

    public void setActivityType(Integer activityType) {
        this.activityType = activityType;
    }

    public String getTenantType() {
        return tenantType;
    }

    public void setTenantType(String tenantType) {
        this.tenantType = tenantType;
    }

    public Map<String, String> getLabelTag() {
        return labelTag;
    }

    public void setLabelTag(Map<String, String> labelTag) {
        this.labelTag = labelTag;
    }

    public List<Integer> getActivityTypeList() {
        return activityTypeList;
    }

    public void setActivityTypeList(List<Integer> activityTypeList) {
        this.activityTypeList = activityTypeList;
    }
}

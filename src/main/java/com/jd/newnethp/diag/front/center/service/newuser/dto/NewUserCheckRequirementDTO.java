package com.jd.newnethp.diag.front.center.service.newuser.dto;

import java.util.List;
import java.util.Map;

/**
 * 新用户的条件对象
 *
 * @author liuxiaoye9
 */
public class NewUserCheckRequirementDTO {

    /**
     * 问诊类型
     */
    private List<Integer> diagTypeLimit;

    /**
     * 问诊单状态
     */
    private List<Integer> diagNoseStatusLimit;

    /**
     * 问诊场景值
     */
    private List<Integer> businessSceneLimit;

    /**
     * 自动灌券对象
     */
    private Map<String,Object> autoSendCoupon;

    /**
     * 活动类型 非必填
     */
    private Integer activityType;

    /**
     * 脚本名称
     */
    private String sceneCode;

    /**
     * 活动类型集合 非必填
     */
    private List<Integer> activityTypeList;

    public List<Integer> getActivityTypeList() {
        return activityTypeList;
    }

    public void setActivityTypeList(List<Integer> activityTypeList) {
        this.activityTypeList = activityTypeList;
    }

    public Integer getActivityType() {
        return activityType;
    }

    public void setActivityType(Integer activityType) {
        this.activityType = activityType;
    }

    public List<Integer> getDiagTypeLimit() {
        return diagTypeLimit;
    }

    public void setDiagTypeLimit(List<Integer> diagTypeLimit) {
        this.diagTypeLimit = diagTypeLimit;
    }

    public List<Integer> getDiagNoseStatusLimit() {
        return diagNoseStatusLimit;
    }

    public void setDiagNoseStatusLimit(List<Integer> diagNoseStatusLimit) {
        this.diagNoseStatusLimit = diagNoseStatusLimit;
    }

    public List<Integer> getBusinessSceneLimit() {
        return businessSceneLimit;
    }

    public void setBusinessSceneLimit(List<Integer> businessSceneLimit) {
        this.businessSceneLimit = businessSceneLimit;
    }

    public Map<String, Object> getAutoSendCoupon() {
        return autoSendCoupon;
    }

    public void setAutoSendCoupon(Map<String, Object> autoSendCoupon) {
        this.autoSendCoupon = autoSendCoupon;
    }

    public String getSceneCode() {
        return sceneCode;
    }

    public void setSceneCode(String sceneCode) {
        this.sceneCode = sceneCode;
    }

    @Override
    public String toString() {
        return "NewUserCheckRequirementDTO{" +
                "diagTypeLimit=" + diagTypeLimit +
                ", diagNoseStatusLimit=" + diagNoseStatusLimit +
                ", businessSceneLimit=" + businessSceneLimit +
                '}';
    }
}

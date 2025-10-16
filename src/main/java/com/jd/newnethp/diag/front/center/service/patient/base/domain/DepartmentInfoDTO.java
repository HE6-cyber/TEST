package com.jd.newnethp.diag.front.center.service.patient.base.domain;

import java.io.Serializable;

/**
 * 二级科室基本信息
 * @author liliting1
 * @date 2023-08-24 20:54
 */
public class DepartmentInfoDTO implements Serializable {


    /**
     * 一级科室id
     */
    private Long firstDepartmentId;
    /**
     * 一级科室名称
     */
    private String firstDepartmentName;
    /**
     * 二级科室id
     * 可空
     */
    private Long secondDepartmentId;
    /**
     * 二级科室名称
     * 可空
     */
    private String secondDepartmentName;

    public Long getFirstDepartmentId() {
        return firstDepartmentId;
    }

    public void setFirstDepartmentId(Long firstDepartmentId) {
        this.firstDepartmentId = firstDepartmentId;
    }

    public String getFirstDepartmentName() {
        return firstDepartmentName;
    }

    public void setFirstDepartmentName(String firstDepartmentName) {
        this.firstDepartmentName = firstDepartmentName;
    }

    public Long getSecondDepartmentId() {
        return secondDepartmentId;
    }

    public void setSecondDepartmentId(Long secondDepartmentId) {
        this.secondDepartmentId = secondDepartmentId;
    }

    public String getSecondDepartmentName() {
        return secondDepartmentName;
    }

    public void setSecondDepartmentName(String secondDepartmentName) {
        this.secondDepartmentName = secondDepartmentName;
    }

    @Override
    public String toString() {
        return "DepartmentInfoDTO{" +
                "firstDepartmentId=" + firstDepartmentId +
                ", firstDepartmentName='" + firstDepartmentName + '\'' +
                ", secondDepartmentId=" + secondDepartmentId +
                ", secondDepartmentName='" + secondDepartmentName + '\'' +
                '}';
    }
}

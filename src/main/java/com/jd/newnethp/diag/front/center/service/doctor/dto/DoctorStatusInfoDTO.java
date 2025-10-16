package com.jd.newnethp.diag.front.center.service.doctor.dto;

import java.io.Serializable;

/**
 * @Description: 医生基础数据
 * @author xuheng
 * @date 2019-03-12
 */
public class DoctorStatusInfoDTO implements Serializable {
    /**
     * 名称
     */
    private String doctorName;

    /**
     * 执业审核状态
     */
    private Short practiceStatus;

    /**
     *资质审核状态
     */
    private Short qualificationStatus;

    /**
     * 开通服务状态 0-未开通；1-开通
     */
    private Short openServiceStatus;

    /**
     * 是否可开方 0-不可开方；1-可开方
     */
    private Short rxAuth;

    public Short getQualificationStatus() {
        return qualificationStatus;
    }

    public void setQualificationStatus(Short qualificationStatus) {
        this.qualificationStatus = qualificationStatus;
    }

    public Short getPracticeStatus() {
        return practiceStatus;
    }

    public void setPracticeStatus(Short practiceStatus) {
        this.practiceStatus = practiceStatus;
    }

    public Short getOpenServiceStatus() {
        return openServiceStatus;
    }

    public void setOpenServiceStatus(Short openServiceStatus) {
        this.openServiceStatus = openServiceStatus;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Short getRxAuth() {
        return rxAuth;
    }

    public void setRxAuth(Short rxAuth) {
        this.rxAuth = rxAuth;
    }

    /**
     * 构造函数
     */
    public DoctorStatusInfoDTO() {
    }

    /**
     * 构造函数
     * @param doctorName
     * @param practiceStatus
     * @param qualificationStatus
     * @param openServiceStatus
     * @param rxAuth
     */
    public DoctorStatusInfoDTO(String doctorName, Short practiceStatus, Short qualificationStatus, Short openServiceStatus, Short rxAuth) {
        this.doctorName = doctorName;
        this.practiceStatus = practiceStatus;
        this.qualificationStatus = qualificationStatus;
        this.openServiceStatus = openServiceStatus;
        this.rxAuth = rxAuth;
    }

    @Override
    public String toString() {
        return "DoctorStatusInfoDTO{" +
                "doctorName='" + doctorName + '\'' +
                ", practiceStatus=" + practiceStatus +
                ", qualificationStatus=" + qualificationStatus +
                ", openServiceStatus=" + openServiceStatus +
                ", rxAuth=" + rxAuth +
                '}';
    }
}
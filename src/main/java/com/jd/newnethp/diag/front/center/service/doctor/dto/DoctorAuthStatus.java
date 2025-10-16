package com.jd.newnethp.diag.front.center.service.doctor.dto;

/**
 * 医生认证状态实体
 *
 * @author madekai
 * @date 2019-12-30 23:02
 */
public class DoctorAuthStatus {

    /**
     * 资质认证状态（同步蚂蚁使用）
     */
    private Integer qualificationStatus;

    /**
     * 执医认证状态（同步蚂蚁使用）
     */
    private Integer practiceStatus;

    public Integer getQualificationStatus() {
        return qualificationStatus;
    }

    public void setQualificationStatus(Integer qualificationStatus) {
        this.qualificationStatus = qualificationStatus;
    }

    public Integer getPracticeStatus() {
        return practiceStatus;
    }

    public void setPracticeStatus(Integer practiceStatus) {
        this.practiceStatus = practiceStatus;
    }

    @Override
    public String toString() {
        return "DoctorAuthStatus{" +
                "qualificationStatus=" + qualificationStatus +
                ", practiceStatus=" + practiceStatus +
                '}';
    }
}

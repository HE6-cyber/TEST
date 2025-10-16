package com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain;

/**
 * @Author liliting1
 * @Date 2024/1/30
 * @Description:
 * @Version 1.0
 */
public class AlgorithmRecommendDoctorDTO {
    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生pin
     */
    private String doctorPin;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getDoctorPin() {
        return doctorPin;
    }

    public void setDoctorPin(String doctorPin) {
        this.doctorPin = doctorPin;
    }
}

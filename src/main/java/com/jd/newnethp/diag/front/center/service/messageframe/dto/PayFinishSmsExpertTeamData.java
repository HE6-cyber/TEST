package com.jd.newnethp.diag.front.center.service.messageframe.dto;


/**
 * 健管-服务包履约成功消息触达参数实体
 *
 * @author chenweixu3
 * @date 2021-06-28 21:29
 */
public class PayFinishSmsExpertTeamData {

    private String doctorName;
    private String patientName;
    private String phone;

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

}
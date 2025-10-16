package com.jd.newnethp.diag.front.center.service.patient.baidu.dto;

/**
 * 通用提单服务DTO
 */
public class BuildDiagOrderParam {
    /**
     * 用户pin
     */
    private String userPin;
    /**
     * 通道
     */
    private int channel;
    /**
     * 患者Id
     */
    private Long patientId;

    /**
     * 图片描述
     */
    private String diseasePic;

    /**
     * 患者电话
     */
    private String phone;
    /**
     * 患者生日
     */
    private String birthday;
    /**
     * 患者性别，1-男 2-女
     */
    private Integer sex;
    /**
     * 分诊UUID
     */
    private String triageUUID;
    /**
     * 分诊科室code
     */
    private String triageDepCode;

    /**
     * 预约手机号
     */
    private String appointmentPhone;
    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public int getChannel() {
        return channel;
    }

    public void setChannel(int channel) {
        this.channel = channel;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getDiseasePic() {
        return diseasePic;
    }

    public void setDiseasePic(String diseasePic) {
        this.diseasePic = diseasePic;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getTriageUUID() {
        return triageUUID;
    }

    public void setTriageUUID(String triageUUID) {
        this.triageUUID = triageUUID;
    }

    public String getTriageDepCode() {
        return triageDepCode;
    }

    public void setTriageDepCode(String triageDepCode) {
        this.triageDepCode = triageDepCode;
    }

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    public String getAppointmentPhone() {
        return appointmentPhone;
    }

    public void setAppointmentPhone(String appointmentPhone) {
        this.appointmentPhone = appointmentPhone;
    }
}

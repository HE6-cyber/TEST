package com.jd.newnethp.diag.front.center.service.patient.ant.vo;

import java.util.Date;

/**
 * 蚂蚁患者信息
 *
 * @author liudehui1
 * @date 2020-04-29 15:35
 */
public class AntPatientVo {

    /**
     * 蚂蚁的患者ID
     */
    private String patientId;
    /**
     * 患者姓名
     */
    private String patientName;
    /**
     * 医生openId
     */
    private String doctorOpenId;


    /**
     * 1否  2是
     */
    private Integer vip;

    /**
     * vip截止 时间
     */
    private Date vipInvalidDate;



    /**
     * 血糖仪IMEI号
     */
    private String imei;
    /**
     * 0未知性别，1男，2女，9未说明性别
     */
    private String sex;
    /**
     * 出生日期
     */
    private String dateOfBirth;
    /**
     * 手机号
     */
    private String telephone;
    /**
     * 10未婚，20已婚
     */
    private String maritalStatus;
    /**
     * 血型（O、AB、A、B）
     */
    private String bloodType;
    /**
     * 身高（CM）
     */
    private String height;
    /**
     * 体重(KG)
     */
    private String weight;

    public String getDoctorOpenId() {
        return doctorOpenId;
    }

    public void setDoctorOpenId(String doctorOpenId) {
        this.doctorOpenId = doctorOpenId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getImei() {
        return imei;
    }

    public void setImei(String imei) {
        this.imei = imei;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getMaritalStatus() {
        return maritalStatus;
    }

    public void setMaritalStatus(String maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public String getBloodType() {
        return bloodType;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public String getHeight() {
        return height;
    }

    public void setHeight(String height) {
        this.height = height;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public Integer getVip() {
        return vip;
    }

    public void setVip(Integer vip) {
        this.vip = vip;
    }

    public Date getVipInvalidDate() {
        return vipInvalidDate;
    }

    public void setVipInvalidDate(Date vipInvalidDate) {
        this.vipInvalidDate = vipInvalidDate;
    }
}

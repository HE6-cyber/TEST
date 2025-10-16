package com.jd.newnethp.diag.front.center.service.messageframe.dto;

/**
 * Class DoctorInfoVO
 *
 * @author jinxin25
 * @date 2019-09-04
 */
public class DoctorInfoVO {

    /**
     * Field doctorName
     */
    private String doctorName;

    /**
     * Field phone
     */
    private String phone;

    /**
     * Field firstDeptName
     */
    private String firstDeptName;

    /**
     * Field secondDeptName
     */
    private String secondDeptName;

    /**
     *  医院名称
     */
    private String hospitalName;

    /**
     * Method getDoctorName returns the doctorName of this DoctorInfoVO object.
     *
     * @return the doctorName (type String) of this DoctorInfoVO object.
     */
    public String getDoctorName() {
        return doctorName;
    }

    /**
     * Method setDoctorName sets the doctorName of this DoctorInfoVO object.
     *
     * @param doctorName the doctorName of this DoctorInfoVO object.
     *
     * @return DoctorInfoVO
     */
    public DoctorInfoVO setDoctorName(String doctorName) {
        this.doctorName = doctorName;
        return this;
    }

    /**
     * Method getPhone returns the phone of this DoctorInfoVO object.
     *
     * @return the phone (type String) of this DoctorInfoVO object.
     */
    public String getPhone() {
        return phone;
    }

    /**
     * Method setPhone sets the phone of this DoctorInfoVO object.
     *
     * @param phone the phone of this DoctorInfoVO object.
     *
     * @return DoctorInfoVO
     */
    public DoctorInfoVO setPhone(String phone) {
        this.phone = phone;
        return this;
    }

    /**
     * Method getFirstDeptName returns the firstDeptName of this DoctorInfoVO object.
     *
     * @return the firstDeptName (type String) of this DoctorInfoVO object.
     */
    public String getFirstDeptName() {
        return firstDeptName;
    }

    /**
     * Method setFirstDeptName sets the firstDeptName of this DoctorInfoVO object.
     *
     * @param firstDeptName the firstDeptName of this DoctorInfoVO object.
     *
     * @return DoctorInfoVO
     */
    public DoctorInfoVO setFirstDeptName(String firstDeptName) {
        this.firstDeptName = firstDeptName;
        return this;
    }

    /**
     * Method getSecondDeptName returns the secondDeptName of this DoctorInfoVO object.
     *
     * @return the secondDeptName (type String) of this DoctorInfoVO object.
     */
    public String getSecondDeptName() {
        return secondDeptName;
    }

    /**
     * Method setSecondDeptName sets the secondDeptName of this DoctorInfoVO object.
     *
     * @param secondDeptName the secondDeptName of this DoctorInfoVO object.
     *
     * @return DoctorInfoVO
     */
    public DoctorInfoVO setSecondDeptName(String secondDeptName) {
        this.secondDeptName = secondDeptName;
        return this;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public DoctorInfoVO setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
        return this;
    }

    /**
     * Method toString
     *
     * @return String
     */
    @Override
    public String toString() {
        final StringBuffer sb = new StringBuffer("DoctorInfoVO{");
        sb.append("doctorName='").append(doctorName).append('\'');
        sb.append(", phone='").append(phone).append('\'');
        sb.append(", firstDeptName='").append(firstDeptName).append('\'');
        sb.append(", secondDeptName='").append(secondDeptName).append('\'');
        sb.append(", hospitalName='").append(hospitalName).append('\'');
        sb.append('}');
        return sb.toString();
    }
}

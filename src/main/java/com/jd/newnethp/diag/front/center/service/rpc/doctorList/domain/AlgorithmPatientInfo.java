package com.jd.newnethp.diag.front.center.service.rpc.doctorList.domain;

/**
 * @Author liliting1
 * @Date 2024/2/1
 * @Description:
 * @Version 1.0
 */
public class AlgorithmPatientInfo {
    private Long patientId;

    private Integer age;


    private Integer sex;

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }
}

package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import java.util.Map;

/**
 * 黄页医生枚举配置
 *
 * @author dupenglun
 * @date 2021-08-10 12:19
 */
public class YellowPageDoctorEnumConfig {

    /**
     * 医生职称枚举转换配置
     */
    private Map<String, String> doctorTitleConfig;

    /**
     * 医院等级枚举转换配置
     */
    private Map<String, String> hospitalGradeConfig;

    public Map<String, String> getDoctorTitleConfig() {
        return doctorTitleConfig;
    }

    public void setDoctorTitleConfig(Map<String, String> doctorTitleConfig) {
        this.doctorTitleConfig = doctorTitleConfig;
    }

    public Map<String, String> getHospitalGradeConfig() {
        return hospitalGradeConfig;
    }

    public void setHospitalGradeConfig(Map<String, String> hospitalGradeConfig) {
        this.hospitalGradeConfig = hospitalGradeConfig;
    }
}

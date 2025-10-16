package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import lombok.Data;

/**
 * 预问诊推荐医生快筛接口返回数据对象医生信息
 *
 * @author pengdeman
 */
@Data
public class DoctorQuickRecommendDoctorInfo {

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生pin
     */
    private String doctorPin;

    /**
     * 链路ID
     */
    private String traceId;
}
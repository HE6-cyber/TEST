package com.jd.newnethp.diag.front.center.service.patient.base.domain;

import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;

import java.util.List;

/**
 * 自定义服务返回的医生列表构建参数类
 * @author songyuntong1
 * @date 2022-10-16 17:39
 */
public class CustomDoctorListInfoDTO {
    /**
     * 医生列表展示配置
     */
    private String config;
    /**
     * 医生ID集合
     */
    private List<Long> doctorIds;
    /**
     * 医生列表查询补充DTO
     */
    private DoctorListSearchSupportDTO doctorListSearchSupport;


    public String getConfig() {
        return config;
    }

    public void setConfig(String config) {
        this.config = config;
    }

    public List<Long> getDoctorIds() {
        return doctorIds;
    }

    public void setDoctorIds(List<Long> doctorIds) {
        this.doctorIds = doctorIds;
    }

    public DoctorListSearchSupportDTO getDoctorListSearchSupport() {
        return doctorListSearchSupport;
    }

    public void setDoctorListSearchSupport(DoctorListSearchSupportDTO doctorListSearchSupport) {
        this.doctorListSearchSupport = doctorListSearchSupport;
    }

    public CustomDoctorListInfoDTO() {
    }

    public CustomDoctorListInfoDTO(String config, List<Long> doctorIds, DoctorListSearchSupportDTO doctorListSearchSupport) {
        this.config = config;
        this.doctorIds = doctorIds;
        this.doctorListSearchSupport = doctorListSearchSupport;
    }
}

package com.jd.newnethp.diag.front.center.service.patient.base.param;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/7/29 19:04
 */
public class ActivitySkuInfo {

    private Long doctorId;
    List<DoctorSkuInfo> doctorSkuLists;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public List<DoctorSkuInfo> getDoctorSkuLists() {
        return doctorSkuLists;
    }

    public void setDoctorSkuLists(List<DoctorSkuInfo> doctorSkuLists) {
        this.doctorSkuLists = doctorSkuLists;
    }
}

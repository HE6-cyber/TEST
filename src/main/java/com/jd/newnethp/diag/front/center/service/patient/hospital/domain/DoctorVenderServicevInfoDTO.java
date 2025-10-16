package com.jd.newnethp.diag.front.center.service.patient.hospital.domain;

import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorServiceInfoDTO;

/**
 * 扩展医生服务类字段，给前端的
 *
 * @author chaijin12
 * @date 2020-03-20 11:06
 */
public class DoctorVenderServicevInfoDTO extends DoctorServiceInfoDTO {
    /**
     *  服务名称
     */
    private String serviceName;

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }
}

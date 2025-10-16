package com.jd.newnethp.diag.front.center.service.patient.base.domain;

import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;

public class CheckDoctorOpenServiceDTO {
    /**
     * 医生ID
     */
    private Long doctorId;

    private Long secondDepartId;//二级科室ID

    private DoctorServiceInfoClientDTO doctorServiceInfoClientDTO;

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getSecondDepartId() {
        return secondDepartId;
    }

    public void setSecondDepartId(Long secondDepartId) {
        this.secondDepartId = secondDepartId;
    }

    public DoctorServiceInfoClientDTO getDoctorServiceInfoClientDTO() {
        return doctorServiceInfoClientDTO;
    }

    public void setDoctorServiceInfoClientDTO(DoctorServiceInfoClientDTO doctorServiceInfoClientDTO) {
        this.doctorServiceInfoClientDTO = doctorServiceInfoClientDTO;
    }
}

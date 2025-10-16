package com.jd.newnethp.diag.front.center.service.patient.evaluation.domain;

public class InsureTypeParam {
    /**
     * 医院标示
     */
    private Long venderId;

    /**
     * 排班号
     */
    private String visitCode;

    /**
     * 科室id
     */
    private Long deptId;

    /**
     * 患者id
     */
    private Long patientId;

    public Long getVenderId() {
        return venderId;
    }

    public void setVenderId(Long venderId) {
        this.venderId = venderId;
    }

    public String getVisitCode() {
        return visitCode;
    }

    public void setVisitCode(String visitCode) {
        this.visitCode = visitCode;
    }

    public Long getPatientId() {
        return patientId;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }
}

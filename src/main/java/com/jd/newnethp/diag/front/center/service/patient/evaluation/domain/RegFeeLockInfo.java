package com.jd.newnethp.diag.front.center.service.patient.evaluation.domain;

public class RegFeeLockInfo {
    /**
     * 用户pin
     */
    private String userPin;

    /**
     * 医院标示
     */
    private Long venderId;
    /**
     * 医生标示
     */
    private Long doctorId;
    /**
     * 排班号
     */
    private String visitCode;
    /**
     * 上下午
     */
    private String apw;
    /**
     * 时间段id
     */
    private Long visitPeriodId;
    /**
     * 出诊时间
     */
    private String visitDate;
    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 缴费类型
     */
    private String insureTypeCode;
    /**
     * 门特类型
     */
    private String insureTypeOption;

    /**
     * 科室id
     */
    private Long deptId;
    /**
     * 构建操作唯一标示
     */
    public String createActionNo() {
        return (venderId.toString() + doctorId.toString() + visitCode + apw
                + (visitPeriodId == null ? "" : visitPeriodId.toString()) + visitDate + patientId.toString()).hashCode()
                + Long.toString(System.currentTimeMillis()) + "#" + userPin;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public Long getVenderId() {
        return venderId;
    }

    public void setVenderId(Long venderId) {
        this.venderId = venderId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public String getVisitCode() {
        return visitCode;
    }

    public void setVisitCode(String visitCode) {
        this.visitCode = visitCode;
    }

    public String getApw() {
        return apw;
    }

    public void setApw(String apw) {
        this.apw = apw;
    }

    public Long getVisitPeriodId() {
        return visitPeriodId;
    }

    public void setVisitPeriodId(Long visitPeriodId) {
        this.visitPeriodId = visitPeriodId;
    }

    public String getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(String visitDate) {
        this.visitDate = visitDate;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getInsureTypeCode() {
        return insureTypeCode;
    }

    public void setInsureTypeCode(String insureTypeCode) {
        this.insureTypeCode = insureTypeCode;
    }

    public String getInsureTypeOption() {
        return insureTypeOption;
    }

    public void setInsureTypeOption(String insureTypeOption) {
        this.insureTypeOption = insureTypeOption;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }
}

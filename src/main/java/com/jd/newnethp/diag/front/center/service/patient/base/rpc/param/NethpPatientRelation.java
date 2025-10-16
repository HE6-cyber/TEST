package com.jd.newnethp.diag.front.center.service.patient.base.rpc.param;


import java.util.Date;

/**
 * 患者端
 * 医患关系
 *
 * @author xuehgn21
 * @date 2019-03-16 15:47
 */
public class NethpPatientRelation {

    /**
     * 用户pin
     */
    private String userPin;
    /**
     * 医患业务id
     */
    private Long relationId;

    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 会话id
     */
    private String sid;
    /**
     * 患者姓名
     */
    private String patientName;
    /**
     * 患者性别
     * 1-男；2-女；3-保密
     */
    private Integer patientSex;
    /**
     * 患者生日
     */
    private Date patientBirthday;
    /**
     * 平台医生id
     */
    private Long platformDoctorId;
    /**
     * 医生pin
     */
    private String doctorPin;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 医生职级
     */
    private String doctorTitle;
    /**
     * 医生头像
     */
    private String doctorPic;
    /**
     * 部门code
     */
    private String departmentCode;
    /**
     * 部门名称
     */
    private String departmentName;
    /**
     * 医院code
     */
    private String hospitalCode;
    /**
     * 医院名称
     */
    private String hospitalName;
    /**
     * 关联问诊单id
     * 实时问诊单id（时间最新的问诊单id）
     */
    private Long diagId;
    /**
     * 是否已报到
     */
    @Deprecated
    private Integer isCheckedIn;
    /**
     * 删标 1为正常 0为删除
     */
    private Integer status;
    /**
     * id
     */
    private Long id;
    /**
     * 创建时间
     */
    private Date created;
    /**
     * 修改时间
     */
    private Date modified;
    /**
     * 关联问诊单id
     * 图文最新的问诊单id
     */
    private Long textDiagId;
    /**
     * 关联问诊单id
     * 电话最新的问诊单id
     */
    private Long phoneDiagId;
    /**
     * 最新视频问诊单id
     */
    private Long videoDiagId;
    /**
     * 患者端：删除时间
     */
    private Date delTimePatient;
    /**
     * 删除的操作人
     */
    private String delPin;
    /**
     * 医生端删除的时间
     */
    private Date delTimeDoctor;
    /**
     * 删除的操作人
     */
    private String delDpin;
    /**
     * 患者端：删除状态
     */
    private Integer delpStatus;
    /**
     * 租户
     */
    private String tenantType;
    /**
     * 商家id
     */
    private Long venderId;

    /**
     * sid风格
     * 1 = DongDongSIdUtil.genSid()
     * 2 = DongDongSIdUtil.genNewSid()
     * 3 = null (无会话)
     */
    private Integer sidStyle;

    /**
     * 业务数据（内部使用）json
     */
    private String innerBusinessData;

    /**
     * 患者备注
     */
    private String patientRemarkName;

    /**
     * 构造函数
     */
    public NethpPatientRelation() {
    }


    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Integer getPatientSex() {
        return patientSex;
    }

    public void setPatientSex(Integer patientSex) {
        this.patientSex = patientSex;
    }

    public Date getPatientBirthday() {
        return patientBirthday;
    }

    public void setPatientBirthday(Date patientBirthday) {
        this.patientBirthday = patientBirthday;
    }

    public Long getPlatformDoctorId() {
        return platformDoctorId;
    }

    public void setPlatformDoctorId(Long platformDoctorId) {
        this.platformDoctorId = platformDoctorId;
    }

    public String getDoctorPin() {
        return doctorPin;
    }

    public void setDoctorPin(String doctorPin) {
        this.doctorPin = doctorPin;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getDoctorTitle() {
        return doctorTitle;
    }

    public void setDoctorTitle(String doctorTitle) {
        this.doctorTitle = doctorTitle;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getHospitalCode() {
        return hospitalCode;
    }

    public void setHospitalCode(String hospitalCode) {
        this.hospitalCode = hospitalCode;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getTenantType() {
        return tenantType;
    }

    public void setTenantType(String tenantType) {
        this.tenantType = tenantType;
    }

    public String getSid() {
        return sid;
    }

    public void setSid(String sid) {
        this.sid = sid;
    }

    @Deprecated
    public Integer getIsCheckedIn() {
        return isCheckedIn;
    }

    @Deprecated
    public void setIsCheckedIn(Integer isCheckedIn) {
        this.isCheckedIn = isCheckedIn;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getModified() {
        return modified;
    }

    public void setModified(Date modified) {
        this.modified = modified;
    }

    @Override
    public String toString() {
        return "NethpPatientRelation{" +
                "userPin='" + userPin + '\'' +
                ", relationId=" + relationId +
                ", patientId=" + patientId +
                ", patientName='" + patientName + '\'' +
                ", patientSex=" + patientSex +
                ", patientBirthday=" + patientBirthday +
                ", platformDoctorId=" + platformDoctorId +
                ", doctorPin='" + doctorPin + '\'' +
                ", doctorName='" + doctorName + '\'' +
                ", doctorTitle='" + doctorTitle + '\'' +
                ", doctorPic='" + doctorPic + '\'' +
                ", departmentCode='" + departmentCode + '\'' +
                ", departmentName='" + departmentName + '\'' +
                ", hospitalCode='" + hospitalCode + '\'' +
                ", hospitalName='" + hospitalName + '\'' +
                ", diagId=" + diagId +
                ", isCheckedIn=" + isCheckedIn +
                ", status=" + status +
                ", id=" + id +
                ", created=" + created +
                ", modified=" + modified +
                ", textDiagId=" + textDiagId +
                ", phoneDiagId=" + phoneDiagId +
                ", delTimePatient=" + delTimePatient +
                ", delPin='" + delPin + '\'' +
                ", delTimeDoctor=" + delTimeDoctor +
                ", delDpin='" + delDpin + '\'' +
                ", delpStatus=" + delpStatus +
                ", venderId=" + venderId +
                ", sidStyle=" + sidStyle +
                ", innerBusinessData=" + innerBusinessData +
                '}';
    }

    public String getDoctorPic() {
        return doctorPic;
    }

    public void setDoctorPic(String doctorPic) {
        this.doctorPic = doctorPic;
    }

    public Long getDiagId() {
        return diagId;
    }

    public void setDiagId(Long diagId) {
        this.diagId = diagId;
    }

    public Long getTextDiagId() {
        return textDiagId;
    }

    public void setTextDiagId(Long textDiagId) {
        this.textDiagId = textDiagId;
    }

    public Long getPhoneDiagId() {
        return phoneDiagId;
    }

    public void setPhoneDiagId(Long phoneDiagId) {
        this.phoneDiagId = phoneDiagId;
    }

    public Date getDelTimePatient() {
        return delTimePatient;
    }

    public void setDelTimePatient(Date delTimePatient) {
        this.delTimePatient = delTimePatient;
    }

    public String getDelPin() {
        return delPin;
    }

    public void setDelPin(String delPin) {
        this.delPin = delPin;
    }

    public Date getDelTimeDoctor() {
        return delTimeDoctor;
    }

    public void setDelTimeDoctor(Date delTimeDoctor) {
        this.delTimeDoctor = delTimeDoctor;
    }

    public String getDelDpin() {
        return delDpin;
    }

    public void setDelDpin(String delDpin) {
        this.delDpin = delDpin;
    }

    public Integer getDelpStatus() {
        return delpStatus;
    }

    public void setDelpStatus(Integer delpStatus) {
        this.delpStatus = delpStatus;
    }

    public Long getRelationId() {
        return relationId;
    }

    public void setRelationId(Long relationId) {
        this.relationId = relationId;
    }

    public Integer getSidStyle() {
        return sidStyle;
    }

    public void setSidStyle(Integer sidStyle) {
        this.sidStyle = sidStyle;
    }

    public Long getVideoDiagId() {
        return videoDiagId;
    }

    public void setVideoDiagId(Long videoDiagId) {
        this.videoDiagId = videoDiagId;
    }

    public Long getVenderId() {
        return venderId;
    }

    public void setVenderId(Long venderId) {
        this.venderId = venderId;
    }

    public String getInnerBusinessData() {
        return innerBusinessData;
    }

    public void setInnerBusinessData(String innerBusinessData) {
        this.innerBusinessData = innerBusinessData;
    }

    public String getPatientRemarkName() {
        return patientRemarkName;
    }

    public void setPatientRemarkName(String patientRemarkName) {
        this.patientRemarkName = patientRemarkName;
    }
}

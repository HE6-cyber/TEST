package com.jd.newnethp.diag.front.center.service.doctor.dto;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.yellowpagesdoctor.YellowPagesDoctorDescDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.yellowpagesdoctor.YellowPagesDoctorDutyListDTO;
import com.jd.pop.nethp.base.export.dto.YellowPagesDoctorPeriodDTO;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 黄页医生详情信息
 *
 * @author dupenglun
 * @date 2020-10-20 17:24
 */
public class YellowPagesDoctorInfoDTO {

    /**
     * 系统生成的黄页医生身份唯一标识
     */
    private Long yellowpagesDocId;

    /**
     * 医生姓名
     */
    private String docName;

    /**
     *  1 男 2 女 3未知
     */
    private Integer docSex;

    /**
     * 医生头像图片文件
     */
    private String docHeadPic;
    /**
     * 医生职称枚举（1 主任医师 2 副主任医师 3主治医师 4住院医师）
     */
    private Integer docTitle;
    /**
     * 医生所属医院
     */
    private String hospitalName;

    /**
     * 医生所属医院id
     */
    private Long hospitalId;

    /**
     * 医生所属医院等级
     */
    private Integer hospitalGrade;

    /**
     * 所属科室id，关联京东科室表
     */
    private Long departId;

    /**
     * 医生所属京东科室名称
     */
    private String departName;

    /**
     * 二级科室Id
     */
    private Long secondDepartId;

    /**
     * 二级科室名称
     */
    private String secondDepartName;

    /**
     * 医生擅长领域介绍
     */
    private String docGoodat;

    /**
     * 医生介绍
     */
    private String docIntro;

    /**
     * 省ID
     */
    private Integer provinceId;

    /**
     * 医生所在省
     */
    private String province;

    /**
     * 城市ID
     */
    private Integer cityId;

    /**
     * 医生所在城市
     */
    private String city;

    /**
     * 职业类型（1:兼职 2：全职）
     */
    private Integer jobType;

    /**
     * 是否是测试医生，0 否 1 是
     */
    private Integer isTest;

    /**
     * 是否可见 1：可见  2：不可见
     */
    private Integer visibleStatus;

    /**
     * 是否正式医生 0 否 1 是
     */
    private Integer isFormal;

    /**
     * 正式医生id
     */
    private Long formalDocId;

    /**
     * 电话号码
     */
    private String phone;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 加密身份证号码
     */
    private String idCardEncrypted;

    /**
     * 身份证号索引
     */
    private String idCardIndex;

    /**
     * 职业类型 1医生 2护士 3西药师 4公共营养师 5康复师 6心理咨询师 7健康管理师
     */
    private Integer professionType;

    /**
     * 医师执业证书编码
     */
    private String practiceCode;

    /**
     * 执业类别id
     */
    private Integer practiceTypeId;

    /**
     * 执业类别名称
     */
    private String practiceTypeName;

    /**
     * 执业范围id
     */
    private Integer practiceRangeId;

    /**
     * 执业范围名称
     */
    private String practiceRangeName;

    /**
     * 执业地点
     */
    private String practicePlace;

    /**
     * 执医信息提交时间
     */
    private Date practiceCommitTime;

    /**
     * 执业证书取得时间
     */
    private Date practiceTime;

    /**
     * 资格证书编号
     */
    private String qualificationsCode;

    /**
     * 资格证书取得时间
     */
    private Date qualificationsTime;

    /***
     * 排班
     */
    private List<YellowPagesDoctorPeriodDTO> yellowPagesDoctorPeriodDTOS;

    /**
     * 原始医生所属京东科室名称
     */
    private String originalDepartName;
    /**
     * 原始二级科室名称
     */
    private String originalSecondDepartName;

    /**
     * 医生出诊地点及对应时间
     */
    private Map<String, List<String>> diagAddressTimeMap;

    /**
     * 医生职称
     */
    private String doctorTitleName;

    /**
     * 医院等级
     */
    private String hospitalGradeName;

    /**
     * 专业擅长、个人简介
     */
    private List<YellowPagesDoctorDescDTO> yellowPagesDoctorDescDTOS;

    /**
     * 黄页医生值班信息
     */
    private YellowPagesDoctorDutyListDTO yellowPagesDoctorDutyListDTO;

    /**
     * 医生职称
     */
    private String teacherTitle;

    /**
     * 邀请医生开通服务状态（true：已邀请，false：未邀请）
     */
    private Boolean serviceInviteStatus;

    /**
     * 是否医生职业
     */
    private Boolean doctorProfession;
    /**
     * 特殊医生标签，不是主数据的标签，而是在接口上给医生打的特殊标签
     * 如：罕见病医生
     */
    private List<String> spicalDoctorFlagList;

    public Long getYellowpagesDocId() {
        return yellowpagesDocId;
    }

    public void setYellowpagesDocId(Long yellowpagesDocId) {
        this.yellowpagesDocId = yellowpagesDocId;
    }

    public String getDocName() {
        return docName;
    }

    public void setDocName(String docName) {
        this.docName = docName;
    }

    public Integer getDocSex() {
        return docSex;
    }

    public void setDocSex(Integer docSex) {
        this.docSex = docSex;
    }

    public String getDocHeadPic() {
        return docHeadPic;
    }

    public void setDocHeadPic(String docHeadPic) {
        this.docHeadPic = docHeadPic;
    }

    public Integer getDocTitle() {
        return docTitle;
    }

    public void setDocTitle(Integer docTitle) {
        this.docTitle = docTitle;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public Long getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(Long hospitalId) {
        this.hospitalId = hospitalId;
    }

    public Integer getHospitalGrade() {
        return hospitalGrade;
    }

    public void setHospitalGrade(Integer hospitalGrade) {
        this.hospitalGrade = hospitalGrade;
    }

    public Long getDepartId() {
        return departId;
    }

    public void setDepartId(Long departId) {
        this.departId = departId;
    }

    public String getDepartName() {
        return departName;
    }

    public void setDepartName(String departName) {
        this.departName = departName;
    }

    public Long getSecondDepartId() {
        return secondDepartId;
    }

    public void setSecondDepartId(Long secondDepartId) {
        this.secondDepartId = secondDepartId;
    }

    public String getSecondDepartName() {
        return secondDepartName;
    }

    public void setSecondDepartName(String secondDepartName) {
        this.secondDepartName = secondDepartName;
    }

    public String getDocGoodat() {
        return docGoodat;
    }

    public void setDocGoodat(String docGoodat) {
        this.docGoodat = docGoodat;
    }

    public String getDocIntro() {
        return docIntro;
    }

    public void setDocIntro(String docIntro) {
        this.docIntro = docIntro;
    }

    public Integer getProvinceId() {
        return provinceId;
    }

    public void setProvinceId(Integer provinceId) {
        this.provinceId = provinceId;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public Integer getCityId() {
        return cityId;
    }

    public void setCityId(Integer cityId) {
        this.cityId = cityId;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Integer getJobType() {
        return jobType;
    }

    public void setJobType(Integer jobType) {
        this.jobType = jobType;
    }

    public Integer getIsTest() {
        return isTest;
    }

    public void setIsTest(Integer isTest) {
        this.isTest = isTest;
    }

    public Integer getVisibleStatus() {
        return visibleStatus;
    }

    public void setVisibleStatus(Integer visibleStatus) {
        this.visibleStatus = visibleStatus;
    }

    public Integer getIsFormal() {
        return isFormal;
    }

    public void setIsFormal(Integer isFormal) {
        this.isFormal = isFormal;
    }

    public Long getFormalDocId() {
        return formalDocId;
    }

    public void setFormalDocId(Long formalDocId) {
        this.formalDocId = formalDocId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getIdCard() {
        return idCard;
    }

    public void setIdCard(String idCard) {
        this.idCard = idCard;
    }

    public String getIdCardEncrypted() {
        return idCardEncrypted;
    }

    public void setIdCardEncrypted(String idCardEncrypted) {
        this.idCardEncrypted = idCardEncrypted;
    }

    public String getIdCardIndex() {
        return idCardIndex;
    }

    public void setIdCardIndex(String idCardIndex) {
        this.idCardIndex = idCardIndex;
    }

    public Integer getProfessionType() {
        return professionType;
    }

    public void setProfessionType(Integer professionType) {
        this.professionType = professionType;
    }

    public String getPracticeCode() {
        return practiceCode;
    }

    public void setPracticeCode(String practiceCode) {
        this.practiceCode = practiceCode;
    }

    public Integer getPracticeTypeId() {
        return practiceTypeId;
    }

    public void setPracticeTypeId(Integer practiceTypeId) {
        this.practiceTypeId = practiceTypeId;
    }

    public String getPracticeTypeName() {
        return practiceTypeName;
    }

    public void setPracticeTypeName(String practiceTypeName) {
        this.practiceTypeName = practiceTypeName;
    }

    public Integer getPracticeRangeId() {
        return practiceRangeId;
    }

    public void setPracticeRangeId(Integer practiceRangeId) {
        this.practiceRangeId = practiceRangeId;
    }

    public String getPracticeRangeName() {
        return practiceRangeName;
    }

    public void setPracticeRangeName(String practiceRangeName) {
        this.practiceRangeName = practiceRangeName;
    }

    public String getPracticePlace() {
        return practicePlace;
    }

    public void setPracticePlace(String practicePlace) {
        this.practicePlace = practicePlace;
    }

    public Date getPracticeCommitTime() {
        return practiceCommitTime;
    }

    public void setPracticeCommitTime(Date practiceCommitTime) {
        this.practiceCommitTime = practiceCommitTime;
    }

    public Date getPracticeTime() {
        return practiceTime;
    }

    public void setPracticeTime(Date practiceTime) {
        this.practiceTime = practiceTime;
    }

    public String getQualificationsCode() {
        return qualificationsCode;
    }

    public void setQualificationsCode(String qualificationsCode) {
        this.qualificationsCode = qualificationsCode;
    }

    public Date getQualificationsTime() {
        return qualificationsTime;
    }

    public void setQualificationsTime(Date qualificationsTime) {
        this.qualificationsTime = qualificationsTime;
    }

    public List<YellowPagesDoctorPeriodDTO> getYellowPagesDoctorPeriodDTOS() {
        return yellowPagesDoctorPeriodDTOS;
    }

    public void setYellowPagesDoctorPeriodDTOS(List<YellowPagesDoctorPeriodDTO> yellowPagesDoctorPeriodDTOS) {
        this.yellowPagesDoctorPeriodDTOS = yellowPagesDoctorPeriodDTOS;
    }

    public String getOriginalDepartName() {
        return originalDepartName;
    }

    public void setOriginalDepartName(String originalDepartName) {
        this.originalDepartName = originalDepartName;
    }

    public String getOriginalSecondDepartName() {
        return originalSecondDepartName;
    }

    public void setOriginalSecondDepartName(String originalSecondDepartName) {
        this.originalSecondDepartName = originalSecondDepartName;
    }

    public Map<String, List<String>> getDiagAddressTimeMap() {
        return diagAddressTimeMap;
    }

    public void setDiagAddressTimeMap(Map<String, List<String>> diagAddressTimeMap) {
        this.diagAddressTimeMap = diagAddressTimeMap;
    }

    public String getDoctorTitleName() {
        return doctorTitleName;
    }

    public void setDoctorTitleName(String doctorTitleName) {
        this.doctorTitleName = doctorTitleName;
    }

    public String getHospitalGradeName() {
        return hospitalGradeName;
    }

    public void setHospitalGradeName(String hospitalGradeName) {
        this.hospitalGradeName = hospitalGradeName;
    }

    public List<YellowPagesDoctorDescDTO> getYellowPagesDoctorDescDTOS() {
        return yellowPagesDoctorDescDTOS;
    }

    public void setYellowPagesDoctorDescDTOS(List<YellowPagesDoctorDescDTO> yellowPagesDoctorDescDTOS) {
        this.yellowPagesDoctorDescDTOS = yellowPagesDoctorDescDTOS;
    }

    public YellowPagesDoctorDutyListDTO getYellowPagesDoctorDutyListDTO() {
        return yellowPagesDoctorDutyListDTO;
    }

    public void setYellowPagesDoctorDutyListDTO(YellowPagesDoctorDutyListDTO yellowPagesDoctorDutyListDTO) {
        this.yellowPagesDoctorDutyListDTO = yellowPagesDoctorDutyListDTO;
    }

    public String getTeacherTitle() {
        return teacherTitle;
    }

    public void setTeacherTitle(String teacherTitle) {
        this.teacherTitle = teacherTitle;
    }

    public Boolean getServiceInviteStatus() {
        return serviceInviteStatus;
    }

    public void setServiceInviteStatus(Boolean serviceInviteStatus) {
        this.serviceInviteStatus = serviceInviteStatus;
    }

    public Boolean getDoctorProfession() {
        return doctorProfession;
    }

    public void setDoctorProfession(Boolean doctorProfession) {
        this.doctorProfession = doctorProfession;
    }

    public List<String> getSpicalDoctorFlagList() {
        return spicalDoctorFlagList;
    }

    public void setSpicalDoctorFlagList(List<String> spicalDoctorFlagList) {
        this.spicalDoctorFlagList = spicalDoctorFlagList;
    }
}

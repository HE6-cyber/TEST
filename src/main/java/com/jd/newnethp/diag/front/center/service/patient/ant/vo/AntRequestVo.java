package com.jd.newnethp.diag.front.center.service.patient.ant.vo;

/**
 * @author wangmeng247
 * @date 2019/12/13 13:58:16
 */
public class AntRequestVo {
    /**
     *
     */
    private String userPin;
    /**
     *
     */
    private String keyWord;
    /**
     * 渠道商id
     */
    private Long facilitatorId;
    /**
     * skuId
     */
    private Long skuId;
    /**
     * subUnionId
     */
    private String subUnionId;
    /**
     * 获取患者血糖记录
     * 最近天数
     */
    private Integer days;

    /**
     * openId
     */
    private String openId;

    /**
     * 姓名
     */
    private String name;
    /**
     * 电话
     */
    private String phone;
    /**
     * 医院
     */
    private String hospital;
    /**
     * 科室
     */
    private String department;
    /**
     * 职业
     */
    private String job;
    /**
     * 职称
     */
    private String jobtype;

    public String getUserPin() {
        return userPin;
    }

    public AntRequestVo setUserPin(String userPin) {
        this.userPin = userPin;
        return this;
    }

    public String getKeyWord() {
        return keyWord;
    }

    public AntRequestVo setKeyWord(String keyWord) {
        this.keyWord = keyWord;
        return this;
    }

    public Long getFacilitatorId() {
        return facilitatorId;
    }

    public AntRequestVo setFacilitatorId(Long facilitatorId) {
        this.facilitatorId = facilitatorId;
        return this;
    }

    public Long getSkuId() {
        return skuId;
    }

    public AntRequestVo setSkuId(Long skuId) {
        this.skuId = skuId;
        return this;
    }

    public String getSubUnionId() {
        return subUnionId;
    }

    public AntRequestVo setSubUnionId(String subUnionId) {
        this.subUnionId = subUnionId;
        return this;
    }

    public Integer getDays() {
        return days;
    }

    public AntRequestVo setDays(Integer days) {
        this.days = days;
        return this;
    }

    public String getOpenId() {
        return openId;
    }

    public AntRequestVo setOpenId(String openId) {
        this.openId = openId;
        return this;
    }

    public String getName() {
        return name;
    }

    public AntRequestVo setName(String name) {
        this.name = name;
        return this;
    }

    public String getPhone() {
        return phone;
    }

    public AntRequestVo setPhone(String phone) {
        this.phone = phone;
        return this;
    }

    public String getHospital() {
        return hospital;
    }

    public AntRequestVo setHospital(String hospital) {
        this.hospital = hospital;
        return this;
    }

    public String getDepartment() {
        return department;
    }

    public AntRequestVo setDepartment(String department) {
        this.department = department;
        return this;
    }

    public String getJob() {
        return job;
    }

    public AntRequestVo setJob(String job) {
        this.job = job;
        return this;
    }

    public String getJobtype() {
        return jobtype;
    }

    public AntRequestVo setJobtype(String jobtype) {
        this.jobtype = jobtype;
        return this;
    }
}

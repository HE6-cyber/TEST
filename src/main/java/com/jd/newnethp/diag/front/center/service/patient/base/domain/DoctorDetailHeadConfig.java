package com.jd.newnethp.diag.front.center.service.patient.base.domain;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2021-04-19 14:50
 */
@Data
public class DoctorDetailHeadConfig {

    /**
     * 医生详情普通标签配置
     */
    @Deprecated
    private List<DoctorDetailTagConfig> tag;

    /**
     * 医生详情名医标签配置
     */
    @Deprecated
    private List<DoctorDetailTagConfig> famousTag;

    /**
     * 医生认证信息配置
     */
    private List<DoctorAuthenticationConfig> authentications;

    /**
     * 医生粉丝数标签
     */
    @Deprecated
    private DoctorDetailTagConfig doctorFansTag;

    /**
     * 医院标签标签
     */
    @Deprecated
    private Map<String,DoctorDetailTagConfig> hospitalTags;

    /**
     * 医生服务数据统计信息配置
     */
    private DoctorServiceDataConfig doctorServiceDataConfig;

    /**
     * 医生关注状态配置
     */
    private DoctorFollowStatusConfig doctorFollowStatusConfig;

    /**
     * 医生工作状态配置
     */
    private DoctorWorkStatusConfig doctorWorkStatusConfig;

    /**
     * 截取规则
     * <标签类型，截取个数>
     */
    @Deprecated
    private Map<String,Integer> topN;

    public List<DoctorDetailTagConfig> getTag() {
        return tag;
    }

    public void setTag(List<DoctorDetailTagConfig> tag) {
        this.tag = tag;
    }

    public List<DoctorDetailTagConfig> getFamousTag() {
        return famousTag;
    }

    public void setFamousTag(List<DoctorDetailTagConfig> famousTag) {
        this.famousTag = famousTag;
    }

    public DoctorServiceDataConfig getDoctorServiceDataConfig() {
        return doctorServiceDataConfig;
    }

    public void setDoctorServiceDataConfig(DoctorServiceDataConfig doctorServiceDataConfig) {
        this.doctorServiceDataConfig = doctorServiceDataConfig;
    }

    public DoctorFollowStatusConfig getDoctorFollowStatusConfig() {
        return doctorFollowStatusConfig;
    }

    public void setDoctorFollowStatusConfig(DoctorFollowStatusConfig doctorFollowStatusConfig) {
        this.doctorFollowStatusConfig = doctorFollowStatusConfig;
    }

    public DoctorWorkStatusConfig getDoctorWorkStatusConfig() {
        return doctorWorkStatusConfig;
    }

    public void setDoctorWorkStatusConfig(DoctorWorkStatusConfig doctorWorkStatusConfig) {
        this.doctorWorkStatusConfig = doctorWorkStatusConfig;
    }

    public List<DoctorAuthenticationConfig> getAuthentications() {
        return authentications;
    }

    public void setAuthentications(List<DoctorAuthenticationConfig> authentications) {
        this.authentications = authentications;
    }

    public DoctorDetailTagConfig getDoctorFansTag() {
        return doctorFansTag;
    }

    public void setDoctorFansTag(DoctorDetailTagConfig doctorFansTag) {
        this.doctorFansTag = doctorFansTag;
    }

    public Map<String, DoctorDetailTagConfig> getHospitalTags() {
        return hospitalTags;
    }

    public void setHospitalTags(Map<String, DoctorDetailTagConfig> hospitalTags) {
        this.hospitalTags = hospitalTags;
    }
}

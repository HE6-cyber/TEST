package com.jd.newnethp.diag.front.center.service.patient.ant.vo.response;

import com.jd.newnethp.diag.patient.center.export.core.dto.mydiag.PatientDoctorDetailDTO;

/**
 * 蚂蚁医生数据
 *
 * @author liudehui1
 * @date 2020-05-09 18:06
 */
public class AntPatientDoctorDetailDTO extends PatientDoctorDetailDTO {
    /**
     * vipFlag  2 是会员
     */
    private Integer vipFlag;
    /**
     * vipTime
     */
    private Long vipTime;
    /**
     * 权益id
     */
    private Long beneficialId;
    /**
     * beneficialFlag  2 是权益
     */
    private Integer beneficialFlag;
    /**
     * 权益截止时间
     */
    private Long beneficialLimitTime;
    /**
     * 权益skuid
     */
    private Long skuId;
    /**
     * userPin
     */
    private String userPin;
    /**
     * appId
     */
    private String appId;

    public Integer getVipFlag() {
        return vipFlag;
    }

    public void setVipFlag(Integer vipFlag) {
        this.vipFlag = vipFlag;
    }

    public Long getVipTime() {
        return vipTime;
    }

    public void setVipTime(Long vipTime) {
        this.vipTime = vipTime;
    }

    @Override
    public Long getBeneficialId() {
        return beneficialId;
    }

    @Override
    public void setBeneficialId(Long beneficialId) {
        this.beneficialId = beneficialId;
    }

    public Integer getBeneficialFlag() {
        return beneficialFlag;
    }

    public void setBeneficialFlag(Integer beneficialFlag) {
        this.beneficialFlag = beneficialFlag;
    }

    public Long getBeneficialLimitTime() {
        return beneficialLimitTime;
    }

    public void setBeneficialLimitTime(Long beneficialLimitTime) {
        this.beneficialLimitTime = beneficialLimitTime;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }
}

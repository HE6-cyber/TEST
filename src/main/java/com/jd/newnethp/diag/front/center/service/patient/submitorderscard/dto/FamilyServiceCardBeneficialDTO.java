package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import java.util.Date;
import java.util.List;

/**
 * 家庭服务卡权益实体，增加卡片title属性
 *
 * @author pengdeman
 */
public class FamilyServiceCardBeneficialDTO {

    /**
     * 权益id
     */
    private Long beneficialId;
    /**
     * 权益名称
     */
    private String beneficialName;
    /**
     * 优势
     */
    private List<String> advantageDescriptions;
    /**
     * 总次数
     */
    private Integer totalCount;
    /**
     * 剩余次数
     */
    private Integer residueCount;
    /**
     * 生效时间
     */
    private Date effectiveDate;
    /**
     * 失效时间
     */
    private Date expiryDate;
    /**
     * 权益当前状态 1:待生效、2:已生效、3:已过期、4:已用完、5:已退款
     */
    private Integer currentStatus;
    /**
     * 权益允许的医院等级
     */
    private List<Integer> hospitalGrades;
    /**
     * 权益允许的医生职称
     */
    private List<Integer> doctorTitles;
    /**
     * 权益允许的科室
     */
    private List<Long> departments;
    /**
     * 权益允许的问诊类型
     */
    private List<String> diagTypes;
    /**
     * 是否能开方 1:开方 2:不开方
     */
    private Integer openRx;
    /**
     * 卡片标志
     * 1：无标志权益卡 2：金牌权益卡
     */
    private Integer cardSign;
    /**
     * 服务说明
     */
    private List<String> serviceIntroduces;
    /**
     * skuId
     */
    private Long skuId;
    /**
     * 权益使用标志
     * 0：未使用
     * 1：已使用过
     */
    private Integer useFlag;

    /**
     * 业务场景
     * @see com.jd.medicine.settlement.purse.export.enums.BeneficialTypeEnum
     */
    private Integer beneficialType;
    /**
     * 服务提供方
     */
    private Integer beneficialProvider;
    /**
     * 权益允许的医生pin
     */
    private List<String> doctorPins;
    /**
     * 加价码列表
     */
    private List<Long> settleAddPriceCodes;
    /**
     * 权益包id
     * 	可以为空，当权益不挂在权益包下时，这个值为空，如主站直接购买家庭服务包权益就不挂在权益包下
     */
    private Long packageId;
    /**
     * 权益类别
     * @see com.jd.medicine.settlement.purse.export.enums.BeneficialCategoryEnum
     */
    private Integer beneficialCategory;
    /**
     * 权益业务场景 细分
     * @see com.jd.medicine.settlement.purse.export.enums.BeneficialAttributeEnum
     */
    private Integer beneficialAttribute;
    /**
     * 权益分发渠道
     * @see com.jd.medicine.settlement.purse.export.enums.BeneficialDistributionChannelEnum
     */
    private Integer distributionChannel;

    /**
     * 权益图标url
     */
    private String iconUrl;

    /**
     * 绑定的医生id
     */
    private Long relationId;

    /**
     * 适用的问诊类型
     */
    private Integer diagType;
    /**
     * 特殊标志
     */
    private Integer specialMark;

    /**
     * 下单场景 0-通用下单 1-定制化下单
     */
    private Integer orderScene;

    /**
     * 是否绑定医生标识 0-未绑定，1-已绑定
     */
    private Integer relationFlag;

    /**
     * 权益包名称
     */
    private String packageName;

    /**
     * 用户服务包ID
     */
    private Long servicePackageRecordId;

    /**
     * 服务包配置ID
     */
    private Long servicePackageConfigId;

    /**
     * 卡片title
     */
    private String diagCardTitle;

    public Long getBeneficialId() {
        return beneficialId;
    }

    public void setBeneficialId(Long beneficialId) {
        this.beneficialId = beneficialId;
    }

    public String getBeneficialName() {
        return beneficialName;
    }

    public void setBeneficialName(String beneficialName) {
        this.beneficialName = beneficialName;
    }

    public List<String> getAdvantageDescriptions() {
        return advantageDescriptions;
    }

    public void setAdvantageDescriptions(List<String> advantageDescriptions) {
        this.advantageDescriptions = advantageDescriptions;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public Integer getResidueCount() {
        return residueCount;
    }

    public void setResidueCount(Integer residueCount) {
        this.residueCount = residueCount;
    }

    public Date getEffectiveDate() {
        return effectiveDate;
    }

    public void setEffectiveDate(Date effectiveDate) {
        this.effectiveDate = effectiveDate;
    }

    public Date getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Integer getCurrentStatus() {
        return currentStatus;
    }

    public void setCurrentStatus(Integer currentStatus) {
        this.currentStatus = currentStatus;
    }

    public List<Integer> getHospitalGrades() {
        return hospitalGrades;
    }

    public void setHospitalGrades(List<Integer> hospitalGrades) {
        this.hospitalGrades = hospitalGrades;
    }

    public List<Integer> getDoctorTitles() {
        return doctorTitles;
    }

    public void setDoctorTitles(List<Integer> doctorTitles) {
        this.doctorTitles = doctorTitles;
    }

    public List<Long> getDepartments() {
        return departments;
    }

    public void setDepartments(List<Long> departments) {
        this.departments = departments;
    }

    public List<String> getDiagTypes() {
        return diagTypes;
    }

    public void setDiagTypes(List<String> diagTypes) {
        this.diagTypes = diagTypes;
    }

    public Integer getOpenRx() {
        return openRx;
    }

    public void setOpenRx(Integer openRx) {
        this.openRx = openRx;
    }

    public Integer getCardSign() {
        return cardSign;
    }

    public void setCardSign(Integer cardSign) {
        this.cardSign = cardSign;
    }

    public List<String> getServiceIntroduces() {
        return serviceIntroduces;
    }

    public void setServiceIntroduces(List<String> serviceIntroduces) {
        this.serviceIntroduces = serviceIntroduces;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public Integer getUseFlag() {
        return useFlag;
    }

    public void setUseFlag(Integer useFlag) {
        this.useFlag = useFlag;
    }

    public Integer getBeneficialType() {
        return beneficialType;
    }

    public void setBeneficialType(Integer beneficialType) {
        this.beneficialType = beneficialType;
    }

    public Integer getBeneficialProvider() {
        return beneficialProvider;
    }

    public void setBeneficialProvider(Integer beneficialProvider) {
        this.beneficialProvider = beneficialProvider;
    }

    public List<String> getDoctorPins() {
        return doctorPins;
    }

    public void setDoctorPins(List<String> doctorPins) {
        this.doctorPins = doctorPins;
    }

    public List<Long> getSettleAddPriceCodes() {
        return settleAddPriceCodes;
    }

    public void setSettleAddPriceCodes(List<Long> settleAddPriceCodes) {
        this.settleAddPriceCodes = settleAddPriceCodes;
    }

    public Long getPackageId() {
        return packageId;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public Integer getBeneficialCategory() {
        return beneficialCategory;
    }

    public void setBeneficialCategory(Integer beneficialCategory) {
        this.beneficialCategory = beneficialCategory;
    }

    public Integer getBeneficialAttribute() {
        return beneficialAttribute;
    }

    public void setBeneficialAttribute(Integer beneficialAttribute) {
        this.beneficialAttribute = beneficialAttribute;
    }

    public Integer getDistributionChannel() {
        return distributionChannel;
    }

    public void setDistributionChannel(Integer distributionChannel) {
        this.distributionChannel = distributionChannel;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public Long getRelationId() {
        return relationId;
    }

    public void setRelationId(Long relationId) {
        this.relationId = relationId;
    }

    public Integer getDiagType() {
        return diagType;
    }

    public void setDiagType(Integer diagType) {
        this.diagType = diagType;
    }

    public Integer getSpecialMark() {
        return specialMark;
    }

    public void setSpecialMark(Integer specialMark) {
        this.specialMark = specialMark;
    }

    public Integer getOrderScene() {
        return orderScene;
    }

    public void setOrderScene(Integer orderScene) {
        this.orderScene = orderScene;
    }

    public Integer getRelationFlag() {
        return relationFlag;
    }

    public void setRelationFlag(Integer relationFlag) {
        this.relationFlag = relationFlag;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public Long getServicePackageRecordId() {
        return servicePackageRecordId;
    }

    public void setServicePackageRecordId(Long servicePackageRecordId) {
        this.servicePackageRecordId = servicePackageRecordId;
    }

    public Long getServicePackageConfigId() {
        return servicePackageConfigId;
    }

    public void setServicePackageConfigId(Long servicePackageConfigId) {
        this.servicePackageConfigId = servicePackageConfigId;
    }

    public String getDiagCardTitle() {
        return diagCardTitle;
    }

    public void setDiagCardTitle(String diagCardTitle) {
        this.diagCardTitle = diagCardTitle;
    }
}

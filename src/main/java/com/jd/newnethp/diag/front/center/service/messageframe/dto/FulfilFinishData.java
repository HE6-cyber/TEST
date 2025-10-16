package com.jd.newnethp.diag.front.center.service.messageframe.dto;

import com.jd.health.management.platform.employee.export.dto.UserServiceInfoDTO;
import com.jd.newnethp.diag.front.center.service.mq.dto.FulfilFinishRuleConfig;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 健管-服务包履约成功消息触达参数实体
 *
 * @author chenweixu3
 * @date 2021-06-03 21:29
 */
public class FulfilFinishData {

    private Long afterDayInMinutes;
    private Long beforeDayInMinutes;
    private Long packageId;
    private Long equityPackageId;
    private String equityPackageName;
    private Integer beneficialProvider;
    private Long skuId;
    private Long orderId;
    private BigDecimal orderSum;
    private String payTime;
    private DiagInfoDTO diagInfoDTO;
    private String ownerPin;
    private String userPhone;
    private List<UserServiceInfoDTO> userServiceInfoDTOList;
    private FulfilFinishRuleConfig fulfilFinishRuleConfig;
    private Date effectiveDate;
    private Date expiryDate;
    private Integer lastDays;
    private String newAppletShortUrl;

    public String getNewAppletShortUrl() {
        return newAppletShortUrl;
    }

    public void setNewAppletShortUrl(String newAppletShortUrl) {
        this.newAppletShortUrl = newAppletShortUrl;
    }

    public Long getAfterDayInMinutes() {
        return afterDayInMinutes;
    }

    public void setAfterDayInMinutes(Long afterDayInMinutes) {
        this.afterDayInMinutes = afterDayInMinutes;
    }

    public Long getBeforeDayInMinutes() {
        return beforeDayInMinutes;
    }

    public void setBeforeDayInMinutes(Long beforeDayInMinutes) {
        this.beforeDayInMinutes = beforeDayInMinutes;
    }

    public Long getPackageId() {
        return packageId;
    }

    public void setPackageId(Long packageId) {
        this.packageId = packageId;
    }

    public Long getEquityPackageId() {
        return equityPackageId;
    }

    public void setEquityPackageId(Long equityPackageId) {
        this.equityPackageId = equityPackageId;
    }

    public String getEquityPackageName() {
        return equityPackageName;
    }

    public void setEquityPackageName(String equityPackageName) {
        this.equityPackageName = equityPackageName;
    }

    public Integer getBeneficialProvider() {
        return beneficialProvider;
    }

    public void setBeneficialProvider(Integer beneficialProvider) {
        this.beneficialProvider = beneficialProvider;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getOrderSum() {
        return orderSum;
    }

    public void setOrderSum(BigDecimal orderSum) {
        this.orderSum = orderSum;
    }

    public String getPayTime() {
        return payTime;
    }

    public void setPayTime(String payTime) {
        this.payTime = payTime;
    }

    public DiagInfoDTO getDiagInfoDTO() {
        return diagInfoDTO;
    }

    public void setDiagInfoDTO(DiagInfoDTO diagInfoDTO) {
        this.diagInfoDTO = diagInfoDTO;
    }

    public String getOwnerPin() {
        return ownerPin;
    }

    public void setOwnerPin(String ownerPin) {
        this.ownerPin = ownerPin;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    public List<UserServiceInfoDTO> getUserServiceInfoDTOList() {
        return userServiceInfoDTOList;
    }

    public void setUserServiceInfoDTOList(List<UserServiceInfoDTO> userServiceInfoDTOList) {
        this.userServiceInfoDTOList = userServiceInfoDTOList;
    }

    public FulfilFinishRuleConfig getFulfilFinishRuleConfig() {
        return fulfilFinishRuleConfig;
    }

    public void setFulfilFinishRuleConfig(FulfilFinishRuleConfig fulfilFinishRuleConfig) {
        this.fulfilFinishRuleConfig = fulfilFinishRuleConfig;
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

    public Integer getLastDays() {
        return lastDays;
    }

    public void setLastDays(Integer lastDays) {
        this.lastDays = lastDays;
    }

}
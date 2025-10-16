package com.jd.newnethp.diag.front.center.service.doctor.dto;

import java.util.List;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/8/25 17:10
 */
public class RemindDrugSkuConfigDTO {
    /**
     * 是否校验场景值
     */
    private Boolean checkAppointBusinessScene;
    /**
     * 是否校验商品是否是合作商品
     */
    private Boolean checkCooperateProduct;
    /**
     * 是否查默认地址
     */
    private Boolean checkUserDefaultAddress;
    /**
     * 是否校验购药意图
     */
    private Boolean checkBuyDrugIntent;
    /**
     * 是否校验能否开处方
     */
    private Boolean checkCanOpenRx;
    /**
     * 校验规则
     */
    private List<String> checkRules;
    private String drugSkuName;
    private String productName;
    private List<Integer> appointBusinessScene;
    private Map<String,String> unavailableReason;

    public Boolean getCheckAppointBusinessScene() {
        return checkAppointBusinessScene;
    }

    public void setCheckAppointBusinessScene(Boolean checkAppointBusinessScene) {
        this.checkAppointBusinessScene = checkAppointBusinessScene;
    }

    public Boolean getCheckCooperateProduct() {
        return checkCooperateProduct;
    }

    public void setCheckCooperateProduct(Boolean checkCooperateProduct) {
        this.checkCooperateProduct = checkCooperateProduct;
    }

    public Boolean getCheckUserDefaultAddress() {
        return checkUserDefaultAddress;
    }

    public void setCheckUserDefaultAddress(Boolean checkUserDefaultAddress) {
        this.checkUserDefaultAddress = checkUserDefaultAddress;
    }

    public Boolean getCheckBuyDrugIntent() {
        return checkBuyDrugIntent;
    }

    public void setCheckBuyDrugIntent(Boolean checkBuyDrugIntent) {
        this.checkBuyDrugIntent = checkBuyDrugIntent;
    }

    public Boolean getCheckCanOpenRx() {
        return checkCanOpenRx;
    }

    public void setCheckCanOpenRx(Boolean checkCanOpenRx) {
        this.checkCanOpenRx = checkCanOpenRx;
    }

    public List<String> getCheckRules() {
        return checkRules;
    }

    public void setCheckRules(List<String> checkRules) {
        this.checkRules = checkRules;
    }

    public String getDrugSkuName() {
        return drugSkuName;
    }

    public void setDrugSkuName(String drugSkuName) {
        this.drugSkuName = drugSkuName;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public List<Integer> getAppointBusinessScene() {
        return appointBusinessScene;
    }

    public void setAppointBusinessScene(List<Integer> appointBusinessScene) {
        this.appointBusinessScene = appointBusinessScene;
    }

    public Map<String, String> getUnavailableReason() {
        return unavailableReason;
    }

    public void setUnavailableReason(Map<String, String> unavailableReason) {
        this.unavailableReason = unavailableReason;
    }
}

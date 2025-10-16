package com.jd.newnethp.diag.front.center.service.pagesupport.impl.domain;

import java.util.List;

/**
 * @author zhaobaolin1
 * @date 2022-11-08 4:36 下午
 **/
public class PageSupportStudioInfo {

    /**
     * 业务ID
     */
    private String businessId;

    /**
     * 按钮名称
     */
    private String name;
    /**
     * 按钮名称
     */
    private String text;

    /**
     * 问诊单类型
     */
    private String diagType;
    /**
     * 展示的场景值
     */
    private String businessScene;
    /**
     * 屏蔽的场景值
     */
    private String notBusinessScene;
    /**
     * 支付状态
     */
    private List<String> payStatusList;
    /**
     * 问诊单状态
     */
    private List<String> diagnoseStatusList;
    /**
     * 取消状态
     */
    private List<String> cancelStatusList;
    /**
     * 跳转地址
     */
    private String jumpUrl;
    /**
     * 按钮图片地址
     */
    private String iconUrl;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDiagType() {
        return diagType;
    }

    public void setDiagType(String diagType) {
        this.diagType = diagType;
    }

    public String getBusinessScene() {
        return businessScene;
    }

    public void setBusinessScene(String businessScene) {
        this.businessScene = businessScene;
    }

    public String getNotBusinessScene() {
        return notBusinessScene;
    }

    public void setNotBusinessScene(String notBusinessScene) {
        this.notBusinessScene = notBusinessScene;
    }

    public List<String> getPayStatusList() {
        return payStatusList;
    }

    public void setPayStatusList(List<String> payStatusList) {
        this.payStatusList = payStatusList;
    }

    public List<String> getDiagnoseStatusList() {
        return diagnoseStatusList;
    }

    public void setDiagnoseStatusList(List<String> diagnoseStatusList) {
        this.diagnoseStatusList = diagnoseStatusList;
    }

    public List<String> getCancelStatusList() {
        return cancelStatusList;
    }

    public void setCancelStatusList(List<String> cancelStatusList) {
        this.cancelStatusList = cancelStatusList;
    }

    public String getJumpUrl() {
        return jumpUrl;
    }

    public void setJumpUrl(String jumpUrl) {
        this.jumpUrl = jumpUrl;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }
}

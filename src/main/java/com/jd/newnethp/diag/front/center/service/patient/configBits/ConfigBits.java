package com.jd.newnethp.diag.front.center.service.patient.configBits;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/5/8 17:26
 */
public class ConfigBits implements Serializable {

    /**
     * 配上位id
     */
    private Integer configBitId;

    /**
     * 导诊语配置
     */
    private Integer inquiryGuideScene;
    /**
     * 职业id
     */
    private Integer professionId;
    /**
     * 标题
     */
    private String title;
    /**
     * 二级标题
     */
    private String subtitle;
    /**
     * 利益点
     */
    private String benefitPoint;

    /**
     * sku价格
     */
    private BigDecimal price;
    /**
     * 初始价格
     */
    private BigDecimal initialPrice;

    /**
     * 按钮
     */
    private String button;

    /**
     * 配置位链接
     */
    private String configBitImage;

    /**
     * 卡片标签
     */
    private String cardLabel;

    /**
     * 卡片标签规则
     */
    private List<String> cardLabelRule;
    /**
     * 提单场景值
     */
    private Integer businessScene;

    public Integer getConfigBitId() {
        return configBitId;
    }

    public void setConfigBitId(Integer configBitId) {
        this.configBitId = configBitId;
    }

    public Integer getInquiryGuideScene() {
        return inquiryGuideScene;
    }

    public void setInquiryGuideScene(Integer inquiryGuideScene) {
        this.inquiryGuideScene = inquiryGuideScene;
    }

    public Integer getProfessionId() {
        return professionId;
    }

    public void setProfessionId(Integer professionId) {
        this.professionId = professionId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getBenefitPoint() {
        return benefitPoint;
    }

    public void setBenefitPoint(String benefitPoint) {
        this.benefitPoint = benefitPoint;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getInitialPrice() {
        return initialPrice;
    }

    public void setInitialPrice(BigDecimal initialPrice) {
        this.initialPrice = initialPrice;
    }

    public String getButton() {
        return button;
    }

    public void setButton(String button) {
        this.button = button;
    }

    public String getConfigBitImage() {
        return configBitImage;
    }

    public void setConfigBitImage(String configBitImage) {
        this.configBitImage = configBitImage;
    }

    public String getCardLabel() {
        return cardLabel;
    }

    public void setCardLabel(String cardLabel) {
        this.cardLabel = cardLabel;
    }

    public List<String> getCardLabelRule() {
        return cardLabelRule;
    }

    public void setCardLabelRule(List<String> cardLabelRule) {
        this.cardLabelRule = cardLabelRule;
    }

    public Integer getBusinessScene() {
        return businessScene;
    }

    public void setBusinessScene(Integer businessScene) {
        this.businessScene = businessScene;
    }
}

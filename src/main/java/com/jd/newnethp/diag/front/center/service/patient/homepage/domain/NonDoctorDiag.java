package com.jd.newnethp.diag.front.center.service.patient.homepage.domain;

import java.util.List;

/**
 * 非医问诊楼层
 * @Author suman6
 * @DATE 2022/5/17 2:44 下午
 *
 */
public class NonDoctorDiag {
    /**
     * 非医咨询标题
     */
    private String nonDoctorDiagTitle;

    /**
     * 非医咨询副标题
     */
    private String nonDoctorDiagSubTitle;

    /**
     * 非医咨询副标题
     */
    private String nonDoctorDiagSubTitle2;

    /**
     * 医生咨询标题
     */
    private String doctorDiagTitle;

    /**
     * 医生咨询副标题
     */
    private String doctorDiagSubTitle;
    /**
     * 医生咨询副标题
     */
    private String doctorDiagSubTitle2;

    /**
     * 非医问诊原价
     */
    private String nonDoctorDiagOriginalPrice;

    /**
     * 非医问诊 实际价格
     */
    private String nonDoctorDiagRealPrice;

    /**
     * 非医问诊是否免费
     */
    private Integer nonDoctorDiagFree;

    /**
     * 非医问诊跳转URL
     */
    private String nonDoctorJumpUrl;

    /**
     * 非医默认问诊跳转地址
     */
    private String defaultNonDoctorJumpUrl;

    /**
     * 服务建议
     */
    private List<String> serviceSuggestions;

    /**
     * 服务建议高亮词
     */
    private String serviceSuggestionHighlightWord;

    /**
     * 医生问诊价格原价
     */
    private String doctorDiagOriginalPrice;
    /**
     * 医生问诊价格实际价格
     */
    private String doctorDiagRealPrice;

    /**
     * 医生问诊跳转地址
     */
    private String doctorDiagJumpUrl;

    /**
     * plus标
     */
    private Integer doctorDiagPlusFlag;

    /**
     * rx标
     */
    private Integer doctorDiagRxFlag;

    /**
     * 用户极速问诊权益
     */
    private QuickDiagUserBeneficial quickDiagUserBeneficial;

    private Integer configLocation;

    public String getNonDoctorDiagTitle() {
        return nonDoctorDiagTitle;
    }

    public void setNonDoctorDiagTitle(String nonDoctorDiagTitle) {
        this.nonDoctorDiagTitle = nonDoctorDiagTitle;
    }

    public String getNonDoctorDiagSubTitle() {
        return nonDoctorDiagSubTitle;
    }

    public void setNonDoctorDiagSubTitle(String nonDoctorDiagSubTitle) {
        this.nonDoctorDiagSubTitle = nonDoctorDiagSubTitle;
    }

    public String getDoctorDiagTitle() {
        return doctorDiagTitle;
    }

    public void setDoctorDiagTitle(String doctorDiagTitle) {
        this.doctorDiagTitle = doctorDiagTitle;
    }

    public String getDoctorDiagSubTitle() {
        return doctorDiagSubTitle;
    }

    public void setDoctorDiagSubTitle(String doctorDiagSubTitle) {
        this.doctorDiagSubTitle = doctorDiagSubTitle;
    }

    public QuickDiagUserBeneficial getQuickDiagUserBeneficial() {
        return quickDiagUserBeneficial;
    }

    public void setQuickDiagUserBeneficial(QuickDiagUserBeneficial quickDiagUserBeneficial) {
        this.quickDiagUserBeneficial = quickDiagUserBeneficial;
    }

    public String getNonDoctorDiagOriginalPrice() {
        return nonDoctorDiagOriginalPrice;
    }

    public void setNonDoctorDiagOriginalPrice(String nonDoctorDiagOriginalPrice) {
        this.nonDoctorDiagOriginalPrice = nonDoctorDiagOriginalPrice;
    }

    public Integer getNonDoctorDiagFree() {
        return nonDoctorDiagFree;
    }

    public void setNonDoctorDiagFree(Integer nonDoctorDiagFree) {
        this.nonDoctorDiagFree = nonDoctorDiagFree;
    }

    public String getNonDoctorJumpUrl() {
        return nonDoctorJumpUrl;
    }

    public void setNonDoctorJumpUrl(String nonDoctorJumpUrl) {
        this.nonDoctorJumpUrl = nonDoctorJumpUrl;
    }

    public List<String> getServiceSuggestions() {
        return serviceSuggestions;
    }

    public void setServiceSuggestions(List<String> serviceSuggestions) {
        this.serviceSuggestions = serviceSuggestions;
    }

    public String getServiceSuggestionHighlightWord() {
        return serviceSuggestionHighlightWord;
    }

    public void setServiceSuggestionHighlightWord(String serviceSuggestionHighlightWord) {
        this.serviceSuggestionHighlightWord = serviceSuggestionHighlightWord;
    }

    public String getDoctorDiagJumpUrl() {
        return doctorDiagJumpUrl;
    }

    public void setDoctorDiagJumpUrl(String doctorDiagJumpUrl) {
        this.doctorDiagJumpUrl = doctorDiagJumpUrl;
    }

    public Integer getDoctorDiagPlusFlag() {
        return doctorDiagPlusFlag;
    }

    public void setDoctorDiagPlusFlag(Integer doctorDiagPlusFlag) {
        this.doctorDiagPlusFlag = doctorDiagPlusFlag;
    }

    public Integer getDoctorDiagRxFlag() {
        return doctorDiagRxFlag;
    }

    public void setDoctorDiagRxFlag(Integer doctorDiagRxFlag) {
        this.doctorDiagRxFlag = doctorDiagRxFlag;
    }

    public String getNonDoctorDiagRealPrice() {
        return nonDoctorDiagRealPrice;
    }

    public void setNonDoctorDiagRealPrice(String nonDoctorDiagRealPrice) {
        this.nonDoctorDiagRealPrice = nonDoctorDiagRealPrice;
    }

    public String getDoctorDiagOriginalPrice() {
        return doctorDiagOriginalPrice;
    }

    public void setDoctorDiagOriginalPrice(String doctorDiagOriginalPrice) {
        this.doctorDiagOriginalPrice = doctorDiagOriginalPrice;
    }

    public String getDoctorDiagRealPrice() {
        return doctorDiagRealPrice;
    }

    public void setDoctorDiagRealPrice(String doctorDiagRealPrice) {
        this.doctorDiagRealPrice = doctorDiagRealPrice;
    }

    public String getNonDoctorDiagSubTitle2() {
        return nonDoctorDiagSubTitle2;
    }

    public void setNonDoctorDiagSubTitle2(String nonDoctorDiagSubTitle2) {
        this.nonDoctorDiagSubTitle2 = nonDoctorDiagSubTitle2;
    }

    public String getDoctorDiagSubTitle2() {
        return doctorDiagSubTitle2;
    }

    public void setDoctorDiagSubTitle2(String doctorDiagSubTitle2) {
        this.doctorDiagSubTitle2 = doctorDiagSubTitle2;
    }

    public String getDefaultNonDoctorJumpUrl() {
        return defaultNonDoctorJumpUrl;
    }

    public void setDefaultNonDoctorJumpUrl(String defaultNonDoctorJumpUrl) {
        this.defaultNonDoctorJumpUrl = defaultNonDoctorJumpUrl;
    }

    public Integer getConfigLocation() {
        return configLocation;
    }

    public void setConfigLocation(Integer configLocation) {
        this.configLocation = configLocation;
    }
}

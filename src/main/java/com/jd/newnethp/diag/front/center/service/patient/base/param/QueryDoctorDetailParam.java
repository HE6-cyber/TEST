package com.jd.newnethp.diag.front.center.service.patient.base.param;

import com.alibaba.fastjson.JSONArray;

import java.util.Arrays;
import java.util.List;

/**
 * 查询医生详情参数
 *
 * @author dupenglun
 * @date 2021-08-03 14:50
 */
public class QueryDoctorDetailParam {

    /**
     * 用户pin
     */
    private String pin;

    /**
     * 渠道
     */
    private Integer channel;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 来源
     */
    private Integer sourceId;


    private Long serialNumber;

    private Integer caller;

    private Integer[] affiliationList;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     * 查券sku集合
     */
    private JSONArray componentSkuList;

    /**
     * 服务包上线渠道
     */
    private String onLineChannelName;

    /**
     * inquiryGuideScene
     */
    private Integer inquiryGuideScene;

    /**
     * 0 注销     1: 正常
     */
    private Integer status;

    /**
     * 医生活动信息（本地生活用）
     */
    private List<ActivitySkuInfo> doctorActivity;

    /**
     * 权益id
     */
    private Long benefitId;

    /**
     * 医生详情查询场景，入参必传，禁止复用其他场景的code，用于按场景降级限流
     */
    private String doctorDetailScence;
    /**
     * 业务来源
     */
    private String businessSource;
    /**
     * 关键词
     */
    private String keyWord;
    /**
     * 外部参数
     */
    private String outKey;

    /**
     * 从垂搜带过来的搜索词
     */
    private String querySentence;
    /**
     * 从主搜带过来的搜索词
     */
    private String queryWord;    /**
     * 用户主诉
     */
    private String userChiefComplaint;

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public Integer getChannel() {
        return channel;
    }

    public void setChannel(Integer channel) {
        this.channel = channel;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Integer getSourceId() {
        return sourceId;
    }

    public void setSourceId(Integer sourceId) {
        this.sourceId = sourceId;
    }

    public Long getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(Long serialNumber) {
        this.serialNumber = serialNumber;
    }

    public Integer getCaller() {
        return caller;
    }

    public void setCaller(Integer caller) {
        this.caller = caller;
    }

    public Integer[] getAffiliationList() {
        return affiliationList;
    }

    public void setAffiliationList(Integer[] affiliationList) {
        this.affiliationList = affiliationList;
    }

    public JSONArray getComponentSkuList() {
        return componentSkuList;
    }

    public void setComponentSkuList(JSONArray componentSkuList) {
        this.componentSkuList = componentSkuList;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getOnLineChannelName() {
        return onLineChannelName;
    }

    public void setOnLineChannelName(String onLineChannelName) {
        this.onLineChannelName = onLineChannelName;
    }

    public Integer getInquiryGuideScene() {
        return inquiryGuideScene;
    }

    public void setInquiryGuideScene(Integer inquiryGuideScene) {
        this.inquiryGuideScene = inquiryGuideScene;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<ActivitySkuInfo> getDoctorActivity() {
        return doctorActivity;
    }

    public void setDoctorActivity(List<ActivitySkuInfo> doctorActivity) {
        this.doctorActivity = doctorActivity;
    }

    public Long getBenefitId() {
        return benefitId;
    }

    public void setBenefitId(Long benefitId) {
        this.benefitId = benefitId;
    }

    public String getDoctorDetailScence() {
        return doctorDetailScence;
    }

    public void setDoctorDetailScence(String doctorDetailScence) {
        this.doctorDetailScence = doctorDetailScence;
    }

    public String getBusinessSource() {
        return businessSource;
    }

    public void setBusinessSource(String businessSource) {
        this.businessSource = businessSource;
    }

    @Override
    public String toString() {
        return "QueryDoctorDetailParam{" +
                "pin='" + pin + '\'' +
                ", channel=" + channel +
                ", doctorId=" + doctorId +
                ", sourceId=" + sourceId +
                ", serialNumber=" + serialNumber +
                ", caller=" + caller +
                ", affiliationList=" + Arrays.toString(affiliationList) +
                ", tenantId='" + tenantId + '\'' +
                ", componentSkuList=" + componentSkuList +
                ", onLineChannelName='" + onLineChannelName + '\'' +
                ", inquiryGuideScene=" + inquiryGuideScene +
                ", status=" + status +
                ", doctorActivity=" + doctorActivity +
                ", benefitId=" + benefitId +
                ", doctorDetailScence='" + doctorDetailScence + '\'' +
                ", businessSource='" + businessSource + '\'' +
                ", keyWord='" + keyWord + '\'' +
                ", outKey='" + outKey + '\'' +
                ", querySentence='" + querySentence + '\'' +
                '}';
    }

    public String getKeyWord() {
        return keyWord;
    }

    public void setKeyWord(String keyWord) {
        this.keyWord = keyWord;
    }

    public String getOutKey() {
        return outKey;
    }

    public void setOutKey(String outKey) {
        this.outKey = outKey;
    }

    public String getQuerySentence() {
        return querySentence;
    }

    public void setQuerySentence(String querySentence) {
        this.querySentence = querySentence;
    }

    public String getQueryWord() {
        return queryWord;
    }

    public void setQueryWord(String queryWord) {
        this.queryWord = queryWord;
    }

    public String getUserChiefComplaint() {
        return userChiefComplaint;
    }

    public void setUserChiefComplaint(String userChiefComplaint) {
        this.userChiefComplaint = userChiefComplaint;
    }
}
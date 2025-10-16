package com.jd.newnethp.diag.front.center.service.mq.dto;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 春晚祝福语消息体
 *
 * @author chenweixu3
 * @date 2022/1/18 1:03 PM
 **/
public class SpringWishParam implements Serializable {

    /**
     * 事件
     */
    private String event;
    /**
     * 事件时间
     */
    private Date eventTime;
    /**
     * 用户pin
     */
    private String userPin;
    /**
     * 欢迎语
     */
    private String words;
    /**
     * 需发送的问诊单单号列表
     */
    private List<Long> diagIdList;
    /**
     * 租户-固定值 JD888
     */
    private String tenantType;
    /**
     * 患者姓名-固定值 患者姓名
     */
    private String patientName;

    public SpringWishParam() {
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public Date getEventTime() {
        return eventTime;
    }

    public void setEventTime(Date eventTime) {
        this.eventTime = eventTime;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getWords() {
        return words;
    }

    public void setWords(String words) {
        this.words = words;
    }

    public List<Long> getDiagIdList() {
        return diagIdList;
    }

    public void setDiagIdList(List<Long> diagIdList) {
        this.diagIdList = diagIdList;
    }

    public String getTenantType() {
        return tenantType;
    }

    public void setTenantType(String tenantType) {
        this.tenantType = tenantType;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

}
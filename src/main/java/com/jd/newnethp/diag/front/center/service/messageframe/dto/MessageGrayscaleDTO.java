package com.jd.newnethp.diag.front.center.service.messageframe.dto;

import java.io.Serializable;

/**
 * 配置化消息灰度实体
 * @author chenweixu3
 * @date 2022/8/2 4:56 PM
 **/
public class MessageGrayscaleDTO implements Serializable {

    /**
     * 是否开启灰度模式
     */
    private Boolean isGrayscale;
    /**
     * userPin（配置上为获取userPin的jsonpath）
     */
    private String userPin;
    /**
     * 开启时-需要执行的实验ID
     */
    private String expId;
    /**
     * 开启时-该实验对应的默认实验版本
     */
    private String defaultExpLabel;
    /**
     * 返回key
     */
    private String resultKey;
    /**
     * 试金石默认返回
     */
    private Boolean defaultResult;
    /**
     * 当前消息判断标准（含义是：当试金石返回true时需要发送，则该值为true；否则false；）
     */
    private Boolean messageJudge;

    public MessageGrayscaleDTO() {
    }

    public Boolean getGrayscale() {
        return isGrayscale;
    }

    public void setGrayscale(Boolean grayscale) {
        isGrayscale = grayscale;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getExpId() {
        return expId;
    }

    public void setExpId(String expId) {
        this.expId = expId;
    }

    public String getDefaultExpLabel() {
        return defaultExpLabel;
    }

    public void setDefaultExpLabel(String defaultExpLabel) {
        this.defaultExpLabel = defaultExpLabel;
    }

    public String getResultKey() {
        return resultKey;
    }

    public void setResultKey(String resultKey) {
        this.resultKey = resultKey;
    }

    public Boolean getDefaultResult() {
        return defaultResult;
    }

    public void setDefaultResult(Boolean defaultResult) {
        this.defaultResult = defaultResult;
    }

    public Boolean getMessageJudge() {
        return messageJudge;
    }

    public void setMessageJudge(Boolean messageJudge) {
        this.messageJudge = messageJudge;
    }
}
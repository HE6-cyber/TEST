package com.jd.newnethp.diag.front.center.service.rpc.screen.dto;

import java.util.List;
import java.util.Map;

public class ShanHeLlmCompletionsRequest {

    private Long appId;

    private String userPin;

    private String tenantId;

    private String query;

    private String appToken;

    private Integer timeout = 30000;

    private Map<String,String> userInputs;

    private List<Object> historyMessages;

    public Long getAppId() {
        return appId;
    }

    public void setAppId(Long appId) {
        this.appId = appId;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public Map<String, String> getUserInputs() {
        return userInputs;
    }

    public void setUserInputs(Map<String, String> userInputs) {
        this.userInputs = userInputs;
    }

    public String getAppToken() {
        return appToken;
    }

    public void setAppToken(String appToken) {
        this.appToken = appToken;
    }

    public Integer getTimeout() {
        return timeout;
    }

    public void setTimeout(Integer timeout) {
        this.timeout = timeout;
    }

    public List<Object> getHistoryMessages() {
        return historyMessages;
    }

    public void setHistoryMessages(List<Object> historyMessages) {
        this.historyMessages = historyMessages;
    }
}

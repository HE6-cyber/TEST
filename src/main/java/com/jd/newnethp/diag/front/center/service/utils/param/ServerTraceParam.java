package com.jd.newnethp.diag.front.center.service.utils.param;

import java.util.Map;

/**
 * @Author liliting1
 * @Date 2024/8/21
 * @Description:
 * @Version 1.0
 */
public class ServerTraceParam {


    /**
     * 站点编号
     */
    private String  stationId;


    /**
     * 事件id
     */
    private String  eventId;

    /**
     * 设备号
     */
    private String  deviceId;

    /**
     * 用户pin
     */
    private String  userPin;

    /**
     * 请求id
     */
    private String requestId;



    private Map<String,Object> params;

    private Map<String,Object> comms;

    public String getStationId() {
        return stationId;
    }

    public void setStationId(String stationId) {
        this.stationId = stationId;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
    }

    public Map<String, Object> getComms() {
        return comms;
    }

    public void setComms(Map<String, Object> comms) {
        this.comms = comms;
    }

    public String getEventId() {
        return eventId;
    }

    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
}

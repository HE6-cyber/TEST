package com.jd.newnethp.diag.front.center.service.doctor.dto;

import com.alibaba.fastjson.JSONArray;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 医生详情组件执行支持容器
 */
public class DoctorDetailModuleDTO {

    /**
     * 渠道
     */
    private Integer channel;

    /**
     * pin码
     */
    private String pin;

    /**
     * 查券sku集合
     */
    private JSONArray componentSkuList;

    /**
     * 医生详情要展示的模块配置集合
     */
    private List<String> doctorModuleList;

    /**
     * 医生详情配置信息
     */
    private Map<String, Object> doctorDetailConfig;

    private String logId;

    /**
     * 医生详情后置处理组件模型
     */
    private List<String> doctorAfterComponentList;

    /**
     * 医生详情前置处理组件模型
     */
    private List<String> doctorBeforeComponentList;

    /**
     * 中间对象，临时存放数据，前置处理组件中间数据存放
     */
    private Map<String, Object> middleObject = new ConcurrentHashMap<>();

    public Integer getChannel() {
        return channel;
    }

    public void setChannel(Integer channel) {
        this.channel = channel;
    }

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public JSONArray getComponentSkuList() {
        return componentSkuList;
    }

    public void setComponentSkuList(JSONArray componentSkuList) {
        this.componentSkuList = componentSkuList;
    }

    public List<String> getDoctorModuleList() {
        return doctorModuleList;
    }

    public void setDoctorModuleList(List<String> doctorModuleList) {
        this.doctorModuleList = doctorModuleList;
    }

    public Map<String, Object> getDoctorDetailConfig() {
        return doctorDetailConfig;
    }

    public void setDoctorDetailConfig(Map<String, Object> doctorDetailConfig) {
        this.doctorDetailConfig = doctorDetailConfig;
    }

    public String getLogId() {
        return logId;
    }

    public void setLogId(String logId) {
        this.logId = logId;
    }

    public List<String> getDoctorAfterComponentList() {
        return doctorAfterComponentList;
    }

    public void setDoctorAfterComponentList(List<String> doctorAfterComponentList) {
        this.doctorAfterComponentList = doctorAfterComponentList;
    }

    public List<String> getDoctorBeforeComponentList() {
        return doctorBeforeComponentList;
    }

    public void setDoctorBeforeComponentList(List<String> doctorBeforeComponentList) {
        this.doctorBeforeComponentList = doctorBeforeComponentList;
    }

    public Map<String, Object> getMiddleObject() {
        return middleObject;
    }

    public void setMiddleObject(Map<String, Object> middleObject) {
        this.middleObject = middleObject;
    }

    public Object getMiddle(@Nonnull String key) {
        return middleObject.get(key);
    }

    public void addMiddle(@Nonnull String key, @Nonnull Object value) {
        middleObject.put(key, value);
    }

    public void addMiddleAll(@Nonnull Map map) {
        middleObject.putAll(map);
    }

    @Override
    public String toString() {
        return "DoctorDetailModuleDTO{" +
                "channel=" + channel +
                ", pin='" + pin + '\'' +
                ", componentSkuList=" + componentSkuList +
                ", doctorModuleList=" + doctorModuleList +
                ", doctorDetailConfig=" + doctorDetailConfig +
                ", logId='" + logId + '\'' +
                ", doctorAfterComponentList=" + doctorAfterComponentList +
                ", doctorBeforeComponentList=" + doctorBeforeComponentList +
                ", middleObject=" + middleObject +
                '}';
    }
}

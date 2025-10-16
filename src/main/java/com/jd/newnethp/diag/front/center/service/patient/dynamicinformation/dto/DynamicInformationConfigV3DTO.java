package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto;

import java.util.List;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/2/26 22:14
 */
public class DynamicInformationConfigV3DTO {

    /**
     * 默认昵称
     */
    private String defaultNickName;
    /**
     * 用户pin
     */
    private List<String> userPins;
    /**
     * 服务类型集合
     */
    private Map<String,String> serviceType;

    /**
     * 动态数据
     */
    private Map<String,List<String>> dynamicParam;

    public String getDefaultNickName() {
        return defaultNickName;
    }

    public void setDefaultNickName(String defaultNickName) {
        this.defaultNickName = defaultNickName;
    }

    public List<String> getUserPins() {
        return userPins;
    }

    public void setUserPins(List<String> userPins) {
        this.userPins = userPins;
    }

    public Map<String, String> getServiceType() {
        return serviceType;
    }

    public void setServiceType(Map<String, String> serviceType) {
        this.serviceType = serviceType;
    }

    public Map<String, List<String>> getDynamicParam() {
        return dynamicParam;
    }

    public void setDynamicParam(Map<String, List<String>> dynamicParam) {
        this.dynamicParam = dynamicParam;
    }
}

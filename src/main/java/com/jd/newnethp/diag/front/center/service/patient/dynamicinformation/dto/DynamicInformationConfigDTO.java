package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto;

import com.jd.newnethp.diag.front.center.common.domain.MaskDTO;


import java.util.List;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/6/12 21:08
 */

public class DynamicInformationConfigDTO {


    /**
     * 页面来源
     */
    private Map<String,List<String>> pageFromMap;

    private Map<String,InformationDTO> informationMap;

    /**
     * 好评信息
     */
    private String favorableInformation;
    /**
     * 好评信息条数
     */
    private Integer favorableInformationSize;
    /**
     * 健康服务信息
     */
    private String healthServiceInformation;
    /**
     * 健康服务信息条数
     */
    private Integer healthServiceInformationSize;
    /**
     * 实物购买信息
     */
    private  String physicalPurchaseInformation;
    /**
     * 实物购买信息条数
     */
    private Integer physicalPurchaseInformationSize;

    /**
     * userPin集合
     */
    private List<String> userPins;
    /**
     * 医生姓名集合
     */
    private List<String> doctorNames;

    /**
     * 实物购买信息集合
     */
    private  List<String> physicalPurchaseData;
    /**
     * 服务类型集合
     */
    private Map<String,String> serviceTypes;

    private MaskDTO userPinMaskIndex;
    private MaskDTO doctorNameMaskIndex;

    private MaskDTO physicalPurchaseInformationMaskIndex;
    /**
     * 好评信息
     */
    private String favorableInformationWithNickName;
    /**
     * 昵称 实物购买信息条数
     */
    private String physicalPurchaseInformationWithNickName;

    /**
     * NickName的健康服务信息
     */
    private String healthServiceInformationWithNickName;
    /**
     * 用户昵称 MaskDTO
     */
    private MaskDTO userNickNameMaskIndex;
    /**
     * 动态信息开关
     */
    private Boolean dynamicInformationSwitch;

    /**
     * 默认昵称
     */
    private String defaultNickName;


    public Map<String, List<String>> getPageFromMap() {
        return pageFromMap;
    }

    public void setPageFromMap(Map<String, List<String>> pageFromMap) {
        this.pageFromMap = pageFromMap;
    }

    public Map<String, InformationDTO> getInformationMap() {
        return informationMap;
    }

    public void setInformationMap(Map<String, InformationDTO> informationMap) {
        this.informationMap = informationMap;
    }

    public MaskDTO getPhysicalPurchaseInformationMaskIndex() {
        return physicalPurchaseInformationMaskIndex;
    }

    public void setPhysicalPurchaseInformationMaskIndex(MaskDTO physicalPurchaseInformationMaskIndex) {
        this.physicalPurchaseInformationMaskIndex = physicalPurchaseInformationMaskIndex;
    }

    public String getFavorableInformation() {
        return favorableInformation;
    }

    public void setFavorableInformation(String favorableInformation) {
        this.favorableInformation = favorableInformation;
    }

    public Integer getFavorableInformationSize() {
        return favorableInformationSize;
    }

    public String getPhysicalPurchaseInformation() {
        return physicalPurchaseInformation;
    }

    public void setPhysicalPurchaseInformation(String physicalPurchaseInformation) {
        this.physicalPurchaseInformation = physicalPurchaseInformation;
    }

    public Integer getPhysicalPurchaseInformationSize() {
        return physicalPurchaseInformationSize;
    }

    public void setPhysicalPurchaseInformationSize(Integer physicalPurchaseInformationSize) {
        this.physicalPurchaseInformationSize = physicalPurchaseInformationSize;
    }

    public List<String> getPhysicalPurchaseData() {
        return physicalPurchaseData;
    }

    public void setPhysicalPurchaseData(List<String> physicalPurchaseData) {
        this.physicalPurchaseData = physicalPurchaseData;
    }

    public void setFavorableInformationSize(Integer favorableInformationSize) {
        this.favorableInformationSize = favorableInformationSize;
    }

    public String getHealthServiceInformation() {
        return healthServiceInformation;
    }

    public void setHealthServiceInformation(String healthServiceInformation) {
        this.healthServiceInformation = healthServiceInformation;
    }

    public Integer getHealthServiceInformationSize() {
        return healthServiceInformationSize;
    }

    public void setHealthServiceInformationSize(Integer healthServiceInformationSize) {
        this.healthServiceInformationSize = healthServiceInformationSize;
    }

    public List<String> getUserPins() {
        return userPins;
    }

    public void setUserPins(List<String> userPins) {
        this.userPins = userPins;
    }

    public List<String> getDoctorNames() {
        return doctorNames;
    }

    public void setDoctorNames(List<String> doctorNames) {
        this.doctorNames = doctorNames;
    }

    public Map<String, String> getServiceTypes() {
        return serviceTypes;
    }

    public void setServiceTypes(Map<String, String> serviceTypes) {
        this.serviceTypes = serviceTypes;
    }

    public MaskDTO getUserPinMaskIndex() {
        return userPinMaskIndex;
    }

    public void setUserPinMaskIndex(MaskDTO userPinMaskIndex) {
        this.userPinMaskIndex = userPinMaskIndex;
    }

    public MaskDTO getDoctorNameMaskIndex() {
        return doctorNameMaskIndex;
    }

    public void setDoctorNameMaskIndex(MaskDTO doctorNameMaskIndex) {
        this.doctorNameMaskIndex = doctorNameMaskIndex;
    }

    @Override
    public String toString() {
        return "DynamicInformationConfigDTO{" +
                "favorableInformation='" + favorableInformation + '\'' +
                ", favorableInformationSize=" + favorableInformationSize +
                ", healthServiceInformation='" + healthServiceInformation + '\'' +
                ", healthServiceInformationSize=" + healthServiceInformationSize +
                ", physicalPurchaseInformation='" + physicalPurchaseInformation + '\'' +
                ", physicalPurchaseInformationSize=" + physicalPurchaseInformationSize +
                ", userPins=" + userPins +
                ", doctorNames=" + doctorNames +
                ", physicalPurchaseData=" + physicalPurchaseData +
                ", serviceTypes=" + serviceTypes +
                ", userPinMaskIndex=" + userPinMaskIndex +
                ", doctorNameMaskIndex=" + doctorNameMaskIndex +
                ", physicalPurchaseInformationMaskIndex=" + physicalPurchaseInformationMaskIndex +
                '}';
    }

    public String getFavorableInformationWithNickName() {
        return favorableInformationWithNickName;
    }

    public void setFavorableInformationWithNickName(String favorableInformationWithNickName) {
        this.favorableInformationWithNickName = favorableInformationWithNickName;
    }

    public String getPhysicalPurchaseInformationWithNickName() {
        return physicalPurchaseInformationWithNickName;
    }

    public void setPhysicalPurchaseInformationWithNickName(String physicalPurchaseInformationWithNickName) {
        this.physicalPurchaseInformationWithNickName = physicalPurchaseInformationWithNickName;
    }

    public String getHealthServiceInformationWithNickName() {
        return healthServiceInformationWithNickName;
    }

    public void setHealthServiceInformationWithNickName(String healthServiceInformationWithNickName) {
        this.healthServiceInformationWithNickName = healthServiceInformationWithNickName;
    }

    public MaskDTO getUserNickNameMaskIndex() {
        return userNickNameMaskIndex;
    }

    public void setUserNickNameMaskIndex(MaskDTO userNickNameMaskIndex) {
        this.userNickNameMaskIndex = userNickNameMaskIndex;
    }

    public Boolean getDynamicInformationSwitch() {
        return dynamicInformationSwitch;
    }

    public void setDynamicInformationSwitch(Boolean dynamicInformationSwitch) {
        this.dynamicInformationSwitch = dynamicInformationSwitch;
    }

    public String getDefaultNickName() {
        return defaultNickName;
    }

    public void setDefaultNickName(String defaultNickName) {
        this.defaultNickName = defaultNickName;
    }
}

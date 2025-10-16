package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto;

import com.jd.newnethp.diag.front.center.common.domain.MaskDTO;

import java.util.List;
import java.util.Map;

/**
 * 页面组件配置实体类
 * author zhangshaodi
 *
 * @date 2023/2/26 22:17
 */
public class PageComponentV3DTO {
    /**
     * 组件名称
     */
    private String componentName;

    /**
     * 组件文案信息
     */
    private String information;

    /**
     * 信息条数
     */
    private Integer informationSize;
    /**
     * 展示起步条数
     */
    private Integer startShowNum;

    private List<String> key;

    private Map<String, MaskDTO> maskMap;

    public String getComponentName() {
        return componentName;
    }

    public void setComponentName(String componentName) {
        this.componentName = componentName;
    }

    public String getInformation() {
        return information;
    }

    public void setInformation(String information) {
        this.information = information;
    }

    public Integer getInformationSize() {
        return informationSize;
    }

    public void setInformationSize(Integer informationSize) {
        this.informationSize = informationSize;
    }

    public Integer getStartShowNum() {
        return startShowNum;
    }

    public void setStartShowNum(Integer startShowNum) {
        this.startShowNum = startShowNum;
    }

    public List<String> getKey() {
        return key;
    }

    public void setKey(List<String> key) {
        this.key = key;
    }

    public Map<String, MaskDTO> getMaskMap() {
        return maskMap;
    }

    public void setMaskMap(Map<String, MaskDTO> maskMap) {
        this.maskMap = maskMap;
    }
}

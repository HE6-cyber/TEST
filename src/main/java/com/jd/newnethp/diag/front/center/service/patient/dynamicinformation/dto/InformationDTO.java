package com.jd.newnethp.diag.front.center.service.patient.dynamicinformation.dto;

import com.jd.newnethp.diag.front.center.common.domain.MaskDTO;

/**
 * 描述信息详情
 * author zhangshaodi
 *
 * @date 2022/9/19 20:49
 */
public class InformationDTO {
    /**
     * 信息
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

    /**
     * 掩码方式
     */
    private MaskDTO maskDTO;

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

    public MaskDTO getMaskDTO() {
        return maskDTO;
    }

    public void setMaskDTO(MaskDTO maskDTO) {
        this.maskDTO = maskDTO;
    }
}

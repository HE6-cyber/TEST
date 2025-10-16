package com.jd.newnethp.diag.front.center.service.patient.configBits;

import java.io.Serializable;
import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/5/8 15:26
 */
public class ConfigBitsContext implements Serializable {


    private String userPin;
    private Long skuId ;
    private List<Integer> professionIds ;

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public List<Integer> getProfessionIds() {
        return professionIds;
    }

    public void setProfessionIds(List<Integer> professionIds) {
        this.professionIds = professionIds;
    }

    @Override
    public String toString() {
        return "ConfigBitsContext{" +
                "userPin='" + userPin + '\'' +
                ", skuId=" + skuId +
                ", professionIds=" + professionIds +
                '}';
    }
}

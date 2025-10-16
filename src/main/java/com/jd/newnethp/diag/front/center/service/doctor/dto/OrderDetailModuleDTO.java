package com.jd.newnethp.diag.front.center.service.doctor.dto;

import java.util.List;
import java.util.Map;

/**
 * 订单详情页配置DTO
 * author zhangshaodi
 *
 * @date 2022/12/27 16:08
 */
public class OrderDetailModuleDTO {

    /**
     * pin
     */
    private String pin;

    /**
     * 订单详情页模块集合
     */
    private List<String> orderDetailModuleList;

    /**
     * 订单详情页配置信息
     */
    private Map<String, Object> orderDetailConfig;

    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public List<String> getOrderDetailModuleList() {
        return orderDetailModuleList;
    }

    public void setOrderDetailModuleList(List<String> orderDetailModuleList) {
        this.orderDetailModuleList = orderDetailModuleList;
    }

    public Map<String, Object> getOrderDetailConfig() {
        return orderDetailConfig;
    }

    public void setOrderDetailConfig(Map<String, Object> orderDetailConfig) {
        this.orderDetailConfig = orderDetailConfig;
    }
}

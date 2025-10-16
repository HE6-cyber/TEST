package com.jd.newnethp.diag.front.center.service.patient.base.param;

import com.alibaba.fastjson.JSONArray;

import java.util.Arrays;

/**
 * 根据订单ID查询医生详情参数
 *
 * @author dupenglun
 * @date 2021-12-08 14:50
 */
public class QueryDiagDoctorDetailParam extends QueryDoctorDetailParam{

    /**
     * 用户pin
     */
    private String pin;


    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 问诊单ID
     */
    private Long diagId;


    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getDiagId() {
        return diagId;
    }

    public void setDiagId(Long diagId) {
        this.diagId = diagId;
    }

    @Override
    public String toString() {
        return "QueryDiagDoctorDetailParam{" +
                "pin='" + pin + '\'' +
                ", orderId=" + orderId +
                ", diagId=" + diagId +
                '}';
    }
}
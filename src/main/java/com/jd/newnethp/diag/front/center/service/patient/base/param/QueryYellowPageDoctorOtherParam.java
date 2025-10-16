package com.jd.newnethp.diag.front.center.service.patient.base.param;

import com.alibaba.fastjson.JSONArray;

import java.util.Arrays;

/**
 * 查询医生详情参数
 *
 * @author dupenglun
 * @date 2021-08-03 14:50
 */
public class QueryYellowPageDoctorOtherParam {

    /**
     * 用户pin
     */
    private String pin;


    /**
     * 医生ID
     */
    private Long yellowpagesDocId;


    public String getPin() {
        return pin;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public Long getYellowpagesDocId() {
        return yellowpagesDocId;
    }

    public void setYellowpagesDocId(Long yellowpagesDocId) {
        this.yellowpagesDocId = yellowpagesDocId;
    }



    @Override
    public String toString() {
        return "QueryYellowPageDoctorOtherlParam{" +
                "pin='" + pin + '\'' +
                ", yellowpagesDocId=" + yellowpagesDocId +
                '}';
    }
}
package com.jd.newnethp.diag.front.center.service.patient.base.param;

import lombok.Data;

/**
 * 通用查询医生详情接口入参
 *
 * @author pengdeman
 */
@Data
public class GeneralQueryDoctorDetailParam {
    /**
     * 用户pin
     */
    private String pin;

    /**
     * 渠道
     */
    private Integer channel;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 租户ID
     */
    private String tenantId;

    /**
     *商家ID
     */
    private Long venderId;
}

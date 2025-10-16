package com.jd.newnethp.diag.front.center.service.patient.doctor.po;

import lombok.Data;

import java.io.Serializable;

/**
 * @author : dpy
 * @version V1.0
 * @date Date : 2022年09月28日 下午5:25
 */
@Data
public class PersonalDoctorDiagInfo implements Serializable,Comparable<PersonalDoctorDiagInfo> {

    /**
     * serialVersionUID
     */
    private static final long serialVersionUID = 8118539607039862402L;
    /**
     * diagId
     */
    private Long diagId;

    /**
     * doctorId 医生id
     */
    private Long doctorId;

    /**
     * doctorPin 医生pin
     */
    private String doctorPin;

    /**
     * userPin
     */
    private String userPin;

    /**
     * patientId 患者id
     */
    private Long patientId;

    /**
     * patientName 患者名称
     */
    private String patientName;

    /**
     * createTime 下单时间
     */
    private Long payTime;

    /**
     * expiredAt 过期时间
     */
    private Long expiredAt;

    /**
     * status 状态 0:无效；1：有效
     */
    private Integer status;

    /**
     * 商家id
     */
    private Long venderId;

    /**
     * cancelStatus 取消状态
     */
    private Integer cancelStatus;

    /**
     * 租户类型 {@link com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum}
     */
    private String tenantType;
    @Override
    public int compareTo(PersonalDoctorDiagInfo o) {
        if(this.payTime == o.getPayTime()){
            return 0;
        }
        if(this.payTime==null || o.getPayTime()==null){
            return this.diagId.compareTo(o.getDiagId());

        }        //支付时间倒序排序
        return this.payTime > o.getPayTime() ? -1 : 1;
    }
}
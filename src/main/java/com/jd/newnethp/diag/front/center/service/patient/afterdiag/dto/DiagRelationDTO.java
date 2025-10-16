package com.jd.newnethp.diag.front.center.service.patient.afterdiag.dto;

import com.jd.medicine.base.common.logging.LogUtil;
import lombok.Data;
import org.slf4j.Logger;

import java.util.Date;

/**
 * @author yangqijie
 * @date 2022/9/16 5:20 下午
 **/
@Data
public class DiagRelationDTO {

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 医生pin
     */
    private String doctorPin;

    /**
     * 医生Id
     */
    private Long doctorId;

    /**
     * 患者pin(可能为空)
     */
    private String userPin;

    /**
     * 订单租户code
     */
    private String tenantType;

    /**
     * diagId 问诊单号
     * /1000000001 扫码没有报道的
     * /10001 报道的
     */
    private Long diagId;

    /**
     * 问诊类型
     * /1000000001 扫码没有报道的
     * /10001 报道的
     */
    private Integer diagType;
    private Date created;
    private String openId;
    /**
     * 报道状态 （
     1：报到未完成（已登陆）
     2：报到未完成（已授权）
     3：报到成功
     ）
     */
    private Integer reportStatus;
    /**
     * 医生资料审核状态
     * @see com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.MedicalRecordExamineStatusEnum
     */
    private Integer doctorAuditStatus;
    /**
     * 运营资料审核状态
     * @see com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.MedicalRecordExamineStatusEnum
     */
    private Integer operatorAuditStatus;
}

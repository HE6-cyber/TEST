package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FrontNethpPlatformDiagFeeDTO {
    /**
     * 医生服务类型：
     * 定向图文-image
     * 极速图文-fastImage
     * 京医速诊-fullJob
     */
    private String extraType;

    /**
     * 用户身份:
     * 普通用户-user
     * plus会员-plus
     */
    private String userIdentity;

    /**
     * 费用类型
     * 平台服务费-platformFee
     * 定向图文加价-imageFee
     */
    private String feeType;

    /**
     * 加价金额
     */
    private BigDecimal price;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 唯一Id
     */
    private String uniqueId;
}

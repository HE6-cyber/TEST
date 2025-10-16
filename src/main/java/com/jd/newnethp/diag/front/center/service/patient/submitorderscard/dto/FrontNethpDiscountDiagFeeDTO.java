package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class FrontNethpDiscountDiagFeeDTO {
    /**
     * 医生服务类型：
     * 定向图文-image
     * 极速图文-fastImage
     * 京医速诊-fullJob
     */
    private String sceneType;

    /**
     * 优惠金额
     */
    private BigDecimal price;

    /**
     * 医生ID
     */
    private Long doctorId;

    private String uniqueId;

    /**
     * 平台服务费
     */
    private BigDecimal feePrice;
}

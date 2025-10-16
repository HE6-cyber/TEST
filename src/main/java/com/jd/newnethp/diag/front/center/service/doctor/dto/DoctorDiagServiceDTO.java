package com.jd.newnethp.diag.front.center.service.doctor.dto;

import lombok.Data;
import org.codehaus.jackson.annotate.JsonIgnore;

import java.math.BigDecimal;

/**
 * @description: 电话问诊服务列表
 * @author: liliting1
 * @date: 2021/7/6 15:03
 */
@Data
public class DoctorDiagServiceDTO {

    /**
     * 服务sku
     */
    private Long skuId;


    /**
     * sku 京东价格
     */
    private BigDecimal price;

    /**
     * 服务时长
     */
    private Integer	serviceLength;

    /**
     * 服务类型
     */
    private Integer serviceType;

    /**
     * 服务类型
     */
    private Integer serviceTypeId;

    /**
     * 场景值：兼容原有逻辑
     */
    private String sceneCode;
    /**
     * 兼容原有逻辑
     */
    private Integer businessType;

    /**
     * 服务名称
     */
    private String serviceName;

    /**
     * 服务描述
     */
    private  String serviceDesc;

    /**
     * 划线规则
     * 1 划原始价价
     * 无   不划价
     */
    private  Integer linePrice;


    /**
     * 价格
     */
    private BigDecimal	payPrice;
//
//    /**
//     * 业务场景
//     */
//    private  Integer   businessScene;
//
//
//    /**
//     * 活动id
//     */
//    private  Long activityId;
//
//    /**
//     * 义诊类型
//     */
//    private Integer activityType;

    /**
     * 扩展字段
     */
    @JsonIgnore
    private String extAttr;

    /**
     * 接诊要求
     */
    private String receptionRequirements;

    /**
     * 最近可预约时间
     */
    private String recentlySchedule;
//
//    /**
//     * 是否是医生职业 1医生
//     */
//    private Integer professionType;

}
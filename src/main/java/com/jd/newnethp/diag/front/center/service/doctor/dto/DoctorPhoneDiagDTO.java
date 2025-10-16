package com.jd.newnethp.diag.front.center.service.doctor.dto;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FinalPriceCouponResultDTO;
import lombok.Data;
import org.codehaus.jackson.annotate.JsonIgnore;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @description: 电话问诊服务列表
 * @author: liliting1
 * @date: 2021/7/6 15:03
 */
@Data
public class DoctorPhoneDiagDTO {

    /**
     * 服务sku
     */
    private Long skuId;

    /**
     * 当前价格
     */
    @Deprecated
    private BigDecimal currentPrice;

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

    /**
     * 业务场景
     */
    private  Integer   businessScene;


    /**
     * 活动id
     */
    private  Long activityId;

    /**
     * 义诊类型
     */
    private Integer activityType;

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

    /**
     * 是否是医生职业 1医生
     */
    private Integer professionType;

    /**
     * 权益Id
     */
    private String beneficialId;

    /**
     * 私人医生父单id
     */
    private String privateDoctorParentOrderId;

    /**
     * 私人医生患者id
     */
    private String privateDoctorPatientId;

    /**
     * 操作类型
     */
    private Map<String,Object> operationTypes;
    /**
     * 提单权益类型，用于标识是否使用了权益提单，提单接口需要的参数，有疑问找其桔和明辉
     * 0:非权益 1:权益订单
     */
    private Integer submitBeneficialType;
    /**
     * 提单权益类别，表达提单的权益业务类型，提单接口需要的参数，有疑问找其桔和明辉
     * 1: PLUS, 2:家庭医生, 3:专用量表权益，4:普通权益 5.一体机
     */
    private Integer submitBeneficialCategory;


    /**
     * 是否显示plusicon
     */
    private Boolean showPlusIcon;
    /**
     * 优惠券
     */
    private FinalPriceCouponResultDTO couponResultDTO;
    /**
     * 到手价标识，值为jdhFinalPrice表示本次使用了到手价服务
     */
    private String finalPriceFlag;
    /**
     * 扩展信息
     */
    private Map<String, Object> extendInfo = new ConcurrentHashMap<>();
}
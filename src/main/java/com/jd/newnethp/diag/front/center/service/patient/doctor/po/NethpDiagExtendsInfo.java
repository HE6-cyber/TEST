package com.jd.newnethp.diag.front.center.service.patient.doctor.po;

import com.jd.newnethp.trade.center.export.core.dto.PicInfoDTO;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author : dpy
 * @version V1.0
 * @date Date : 2022年09月28日 下午5:38
 */
@Data
public class NethpDiagExtendsInfo {
    /**
     * 自增ID,主键
     */
    private Long id;

    /**
     * 问诊单ID，业务主键
     */
    private Long diagId;

    /**
     * 用户Ip
     */
    private String userIp;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 病情图片描述
     */
    private String diseasePic;

    /**
     * 售后服务单号
     */
    private Long afsServiceId;

    /**
     * 商家ID
     */
    private Long venderId;

    /**
     * 患者身高
     */
    private Integer patientHeight;

    /**
     * 患者体重
     */
    private Integer patientWeight;

    /**
     * 与患者关系
     */
    private String patientRelation;

    /**
     * 药物过敏
     */
    private String drugAllergy;

    /**
     * 食物过敏
     */
    private String foodAllergy;

    /**
     * 过往病史
     */
    private String ownIllHistory;

    /**
     * 家庭病史
     */
    private String familyIllHistory;

    /**
     * 习惯
     */
    private String habit;

    /**
     * 患者相关信息JSON串
     */
    private String patientData;

    /**
     * 第三方医生ID
     */
    private String thirdDoctorId;

    /**
     * 医生职业编码,暂保留项
     */
    private String docIdcode;

    /**
     * 医生性别 1 男 0 女
     */
    private Integer docSex;

    /**
     * 医生原价
     */
    private BigDecimal docPrice;

    /**
     * 医生职称
     */
    private Integer docTitle;

    /**
     * 是否名医 1 是 0 不是
     */
    private Integer docFamous;

    /**
     * 促销ID,多个逗号分隔
     */
    private String promotionId;

    /**
     * 记录是否有效（1:有效 负数无效）
     */
    private Integer status;

    /**
     * 接诊医生的第三方医生ID
     */
    private String receptionThirdDoctorId;

    /**
     * 接诊医生职业编码,暂保留项
     */
    private String receptionDocIdcode;

    /**
     * 接诊医生性别1 男 0 女
     */
    private Integer receptionDocSex;

    /**
     * 接诊医生是否名医 1 是 0 不是
     */
    private Integer receptionDocFamous;

    /**
     * 接诊医生原价
     */
    private BigDecimal receptionDocPrice;

    /**
     * 接诊医生工作类型 1 兼职 2全职
     */
    private Integer receptionDocJobType;

    /**
     * 接诊医生扣点
     */
    private BigDecimal receptionDocDeduction;

    /**
     * 接诊医生职称
     */
    private Integer receptionDocTitle;

    /**
     * 优惠券信息
     */
    private String couponDetail;

    /**
     * 优惠券金额
     */
    private BigDecimal couponSum;

    /**
     * 补贴金额
     */
    private BigDecimal subsidySum;

    /**
     * 医生扣点
     */
    private BigDecimal docDeduction;

    /**
     * 最近用药
     */
    private String recentMedication;
    /**
     * 症状持续时间
     */
    private String diseaseDuration;

    /**
     * 工作类型 1 兼职 2全职
     */
    private Integer docJobType;
    /**
     * 取消操作人
     */
    private String cancelOperator;
    /**
     * 取消操作信息
     */
    private String cancelOperatorDetail;

    /**
     * 记录创建时间
     */
    private Date created;

    /**
     * 修改时间
     */
    private Date modified;

    /**
     * 加密后的患者联系方式密文
     */
    private String patientPhoneEncrypt;
    /**
     * 患者联系方式
     */
    private String patientPhone;

    /**
     * 加密后的用户电话密文
     */
    private String userPhoneEncrypt;
    /**
     * 用户电话
     */
    private String userPhone;

    /**
     * 加密后的预约电话密文
     */
    private String appointmentPhoneEncrypt;
    /**
     * 预约电话
     */
    private String appointmentPhone;

    /**
     * 图片详情，从标签表获取数据
     */
    private List<PicInfoDTO> picInfos;

    /**
     * 用户pin
     */
    private String userPin;
}
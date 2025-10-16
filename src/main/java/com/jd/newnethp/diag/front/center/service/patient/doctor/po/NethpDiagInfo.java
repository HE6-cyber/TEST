package com.jd.newnethp.diag.front.center.service.patient.doctor.po;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author : dpy
 * @version V1.0
 * @date Date : 2022年09月28日 下午5:37
 */
@Data
public class NethpDiagInfo {
    /**
     * 自增ID,主键
     */
    private Long id;

    /**
     * 互联网医院平台问诊单ID，业务主键
     */
    private Long platformDiagId;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 关联父问诊单ID
     */
    private Long parentDiagid;

    /**
     * 问诊来源 (1:自建互联网医院 2：微医，4：好大夫)
     */
    private Integer subsystemDiagSource;

    /**
     * 第三方问诊单号
     */
    private String subsystemDiagId;

    /**
     * 用户pin
     */
    private String userPin;

    /**
     * 用户电话
     */
    private String userPhone;

    /**
     * 患者唯一标识
     */
    private Long patientId;

    /**
     * 就诊人姓名
     */
    private String patientName;

    /**
     * 性别 1-男 2-女
     */
    private Integer patientSex;

    /**
     * 患者生日
     */
    private Date patientBirthday;

    /**
     * 患者年龄
     */
    private String patientAgeString;

    /**
     * 患者联系方式
     */
    private String patientPhone;

    /**
     * 医生唯一标识
     */
    private Long doctorId;

    /**
     * 下单医生名称
     */
    private String doctorName;

    /**
     * 下单医生pin
     */
    private String doctorPin;

    /**
     * 医生服务SKUID
     */
    private Long skuId;

    /**
     * 下单一级科室code
     */
    private Long firstDepartmentCode;

    /**
     * 下单一级科室名称
     */
    private String firstDepartmentName;

    /**
     * 下单二级科室code
     */
    private Long secondDepartmentCode;

    /**
     * 下单二级科室名称
     */
    private String secondDepartmentName;

    /**
     * 医院编码
     */
    private Long hospitalCode;

    /**
     * 医院名称
     */
    private String hospitalName;
    /**
     * 接诊医生ID
     */
    private Long receptionDoctorId;

    /**
     * 接诊医生名称
     */
    private String receptionDoctorName;

    /**
     * 接诊医生PIN
     */
    private String receptionDoctorPin;

    /**
     * 接诊医生服务SKUID
     */
    private Long receptionSkuId;


    /**
     * 接诊一级科室code
     */
    private Long receptionFirstDepartmentCode;

    /**
     * 接诊一级科室名称
     */
    private String receptionFirstDepartmentName;

    /**
     * 接诊二级科室code
     */
    private Long receptionSecondDepartmentCode;

    /**
     * 接诊二级科室名称
     */
    private String receptionSecondDepartmentName;

    /**
     * 接诊医生的医院Code
     */
    private Long receptionHospitalCode;

    /**
     * 接诊医生的医院名称
     */
    private String receptionHospitalName;
    /**
     * 服务类型 1-图文 2-视频 3-电话
     */
    private Integer serviceType;

    /**
     * 业务类型
     */
    private Integer businessType;

    /**
     * 问诊类型
     */
    private Integer diagType;

    /**
     * 下单时间
     */
    private Date orderTime;

    /**
     * 病情描述
     */
    private String diseaseDesc;

    /**
     * 诊疗情况信息
     */
    private String treatmentMessage;

    /**
     * 问诊单状态（100: 下单中 17:待分诊 15：已确认 1:待接诊 2:已接诊 11:问诊正常结束）
     */
    private Integer diagnoseStatus;

    /**
     * 支付状态 81-待支付 82-已支付 83-已退款
     */
    private Integer payStatus;

    /**
     * 支付类型 （1:货到付款 4:在线支付）
     */
    private Integer payType;

    /**
     * 支付时间
     */
    private Date payTime;

    /**
     * 取消状态,默认0, 39-申请取消 40-申请取消失败 41-取消中 42-已取消 43-取消失败
     */
    private Integer cancelStatus;

    /**
     * 取消code(0:默认 、12:拒诊、13：退诊、16:举报、61: 已售后)
     */
    private Integer cancelCode;

    /**
     * 取消时间
     */
    private Date cancelTime;

    /**
     * 取消原因
     */
    private String cancelReason;
    /**
     * 问诊完成code
     */
    private Integer diagnoseEndCode;

    /**
     * 问诊结束原因
     */
    private String diagnoseEndReason;

    /**
     * 问诊开始时间
     */
    private Date diagnoseStartTime;

    /**
     * 问诊进入终态时间,即本字段记录的有可能是正常完成的结束时间也有可能是取消的时间,本字段仅仅是记录问诊时间与处方状态无关
     */
    private Date diagnoseEndTime;

    /**
     * 应付金额-医生服务的原始价格
     */
    private BigDecimal orderDueSum;

    /**
     * 订单实付金额-医生服务的原始价格减去各类优惠后的金额
     */
    private BigDecimal orderSum;

    /**
     * 订单类型 0-自营 22-pop
     */
    private Integer orderType;

    /**
     * 下单渠道 (1：网站，2：手机，3：M端，4：手Q，5：微信，6：手机浏览器,7:小程序)
     */
    private Integer channel;

    /**
     * 业务标识，存储"是"与"否"相关的数据
     */
    private String businessIdentification;

    /**
     * 业务ID
     */
    private String businessId;

    /**
     * 业务数据
     */
    private String businessData;

    /**
     * 预约电话
     */
    private String appointmentPhone;

    /**
     * 预约时间
     */
    private Date appointmentTime;

    /**
     * 回复次数限制
     */
    private Integer replyLimitNumbers;

    /**
     * 问诊时长限制
     */
    private Integer diagLimitTimes;

    /**
     * 是否测试问诊单 1-生产 2-测试
     */
    private Integer topicType;

    /**
     * 业务数据（内部使用）
     */
    private String innerBusinessData;

    /**
     * 是否有处方
     */
    private Boolean hasRx;

    /**
     * 是否评价
     */
    private Boolean evaluated;

    /**
     * 是否需要开方
     */
    private Boolean needRx;

    /**
     * 记录创建时间
     */
    private Date created;

    /**
     * 修改时间
     */
    private Date modified;

    /**
     * 记录是否有效（1:有效 负数无效）
     */
    private Integer status;

    /**
     * 取消原因code
     */
    private Integer cancelReasonCode;
    /**
     * 扩展表
     */
    private NethpDiagExtendsInfo nethpDiagExtendsInfo;


    /**
     * 结算金额-用于结算时使用
     */
    private BigDecimal orderSettlePrice;

    /**
     * 是否需要运营介入
     */
    private Boolean operator;

    /**
     * 处方审核状态
     */
    private Integer rxStatus;

    /**
     * 商家ID
     */
    private Long venderId;
    /**
     * 是否有处方-0:没有处方、1：标准处方、2：长处方
     */
    private Integer hasRxInteger;

    /**
     * 是否评价
     */
    private Integer evaluatedInteger;

    /**
     * 是否评价
     */
    private Integer needRxInteger;

    /**
     * 医助理PIN
     */
    private String receptionAssistantDoctorPin;

    /**
     * 租户类型 {@link com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum}
     */
    private String tenantType;


    /**
     * 会话ID
     */
    private String sid;

    /**
     * 业务状态
     */
    private Integer businessStatus;

    /**
     * 群聊会话id
     *
     * @return
     */
    private String gid;

    /**
     * 支付超时倒计时  单位：秒
     */
    private Long paymentTimeoutCountdown;

    /**
     * 版本
     */
    private long version;
}
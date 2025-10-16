package com.jd.newnethp.diag.front.center.service.messageframe.dto;

import com.jd.newnethp.diag.patient.center.export.core.dto.PicInfoDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 问诊单信息转换类
 *
 * @author chenweixu3
 * @date 2021年4月7日
 */
public class DiagInfoTransferDTO {

    /**
     * 主键id
     */
    private Long id;
    /**
     * 问诊单id
     */
    private Long platformDiagId;
    /**
     * 订单id
     */
    private Long orderId;
    /**
     * 问诊来源(1:自建互联网医院  2：微医  3：好大夫）
     */
    private Integer subsystemDiagSource;
    /**
     * 用户pin
     */
    private String userPin;
    /**
     * 用户电话
     */
    private String userPhone;
    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 患者姓名
     */
    private String patientName;
    /**
     * 患者性别
     */
    private Integer patientSex;
    /**
     * 患者生日（用来计算患者年龄）
     */
    private Date patientBirthday;
    /**
     * 患者年龄
     */
    private String patientAgeString;
    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 医生pin
     */
    private String doctorPin;
    /**
     * 服务类型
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
     * 问诊状态
     */
    private Integer diagnoseStatus;
    /**
     * 取消状态
     */
    private Integer cancelStatus;
    /**
     * 取消code
     */
    private Integer cancelCode;
    /**
     * 取消原因
     */
    private String cancelReason;
    /**
     * 问诊开始时间
     */
    private Date diagnoseStartTime;
    /**
     * 问诊结束时间
     */
    private Date diagnoseEndTime;
    /**
     * 下单渠道
     */
    private Integer channel;
    /**
     * 预约电话
     */
    private String appointmentPhone;
    /**
     * 预约时间
     */
    private Date appointmentTime;
    /**
     * 诊疗情况
     */
    private String treatmentMessage;
    /**
     * 病情图片描述
     */
    private String diseasePic;
    /**
     * 支付状态
     */
    private Integer payStatu;
    /**
     * 扩展数据
     */
    private String businessData;
    /**
     * 回复次数限制
     */
    private Integer replyLimitNumbers;
    /**
     * 问诊时长限制
     */
    private Integer diagLimitTimes;
    /**
     * mentalityErp
     */
    private String mentalityErp;
    /**
     * 是否评价
     */
    private Boolean evaluated;
    /**
     * sid 类型 2 表示新的会话id标识 patientId + doctorPin
     */
    private Integer sidStyle;
    /**
     * Field sid
     */
    private String sid;
    /**
     * 支付时间
     */
    private Date payTime;
    /**
     * 商家ID
     */
    private Long venderId;
    /**
     * 商家名称
     */
    private String venderName;
    /**
     * Field receptionFirstDepartmentName
     */
    private String receptionFirstDepartmentName;
    /**
     * Field receptionSecondDepartmentName
     */
    private String receptionSecondDepartmentName;
    /**
     * 订单实付金额-医生服务的原始价格减去各类优惠后的金额
     */
    private BigDecimal orderSum;
    /**
     *医院名称
     */
    private String hospitalName;
    /**
     *接诊医生的医院名称
     */
    private String receptionHospitalName;
    /**
     * 助理医生pin
     */
    private String receptionAssistantDoctorPin;
    /**
     *接诊医生工作类型 1 兼职 2全职
     */
    private Integer receptionDocJobType;
    /**
     * 拓展字段
     */
    private String innerBusinessData;
    /**
     * 租户类型 {@link com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum}
     */
    private String tenantType;
    /**
     * 体检报告id
     */
    private String reportId;
    private java.util.Locale Locale;
    /**
     * 查询问题标识
     */
    private Long diagToolId;
    /**
     * 查询答题结果标识
     */
    private Long diagTicketId;
    /**
     *
     */
    private InnerBusinessData innerBusinessDataObj;
    /**
     * 群聊id
     */
    private String gid;
    /**
     * 家庭医生权益卡类型
     *
     */
    private Integer beneficialAttribute;
    /**
     * 权益id
     */
    private Long beneficialId;
    /** Field firstDepartmentName  */
    private String firstDepartmentName;
    /** Field firstDepartmentCode  */
    private Long firstDepartmentCode;
    /** Field secondDepartmentName  */
    private String secondDepartmentName;
    /** Field secondDepartmentCode  */
    private Long secondDepartmentCode;
    /**
     * 权益包id
     */
    private Long beneficialPackageId;
    /**
     * 管家pin
     */
    private String assistantPin;
    /**
     * to pin
     */
    private String toPin;
    private Long teamId;
    /** ai 预问诊小结  */
    private String aiPreDiagSummary;
    /**
     * 权益
     */
    private Integer rights;
    /**
     * 过期时间
     */
    private Date expiredTime;
    /**
     * 父问诊单id
     */
    private Long baseDiagId;
    /**
     * 会诊单sid
     */
    private String gdiagSid;
    /**
     * 会诊单id
     */
    private Long gdiagId;
    /**
     * 会诊单发起医生pin
     */
    private String gdiagSponsorDoctorPin;
    /**
     * 会诊单发起医生name
     */
    private String gdiagSponsorDoctorName;
    /**
     * 会诊单接诊医生
     */
    private String gdiagReceptionDoctorPin;
    /**
     * 取消原因code
     */
    private Integer cancelReasonCode;
    /**
     * 大图信息
     */
    private List<PicInfoDTO> picInfos;
    /**
     * 上下午标识
     */
    private String baseAmPm;
    /**
     * CustomerJsonData
     */
    private String customerJsonData;
    /**
     * baseCardHintContent
     */
    private String baseCardHintContent;
    /**
     * baseDiagTypeDesc
     */
    private String baseDiagTypeDesc;
    /**
     * baseResetDoctorPin
     */
    private String baseResetDoctorPin;
    /**
     * baseSid
     */
    private String baseSid;
    /**
     * 事件类型,参见NethpDaigEventTypeEnum
     * MQ originSource
     */
    private String eventType;
    /**
     * 事件产生时间
     * MQ originSource
     */
    private Date eventTime;
    /**
     * 操作来源
     * MQ originSource
     */
    private String operateSource;
    /**
     * 操作人
     * MQ originSource
     */
    private String operateMan;
    /**
     * topic
     * MQ originSource
     */
    private String topic;
    /**
     * 医生服务ID
     */
    private Long skuId;
    /**
     * 接诊医生pin
     */
    private String receptionDoctorPin;
    /**
     * 接诊医生姓名
     */
    private String receptionDoctorName;
    /**
     * 患者电话
     */
    private String patientPhone;
    /**
     * 接诊一级科室code
     */
    private Long receptionFirstDepartmentCode;
    /**
     * 接诊二级科室code
     */
    private Long receptionSecondDepartmentCode;
    /**
     * 预约时间str yyyy-MM-dd
     */
    private String appointmentTimeStr;
    /**
     * 灰度标
     */
    private String businessGraySign;
    /**
     * 问诊/咨询
     */
    private String diagTitle;
    /**
     * 接单人职业
     */
    private Integer professionType;
    /**
     * 接单人职业名称
     */
    private String professionTypeDesc;
    /**
     * 接单/接诊
     */
    private String actionDesc;
    /**
     * 服务类型
     */
    private String serviceTypeStr;
    /**
     * 父问诊单id
     */
    private Long parentDiagId;
    /**
     * 患者手机号预约号优先（getAppointmentPhone==null?getUserPhone:getAppointmentPhone）
     */
    private String baseUserPhone;
    /**
     * 主诉补充的量表返回数据
     */
    private String scaleDiseaseCustomJsonData;

    /**
     * 小时保 ：policyFlowId;
     */
    private String hourPolicyFlowId;

    public String getScaleDiseaseCustomJsonData() {
        return scaleDiseaseCustomJsonData;
    }

    public void setScaleDiseaseCustomJsonData(String scaleDiseaseCustomJsonData) {
        this.scaleDiseaseCustomJsonData = scaleDiseaseCustomJsonData;
    }

    /**
     * 订单上次修改时间
     */
    private Date modified;

    /**
     * Instantiates a new Diag info dto.
     */
    public DiagInfoTransferDTO() {
    }

    /**
     * Gets id.
     *
     * @return the id
     */
    public Long getId() {
        return this.id;
    }

    /**
     * Sets id.
     *
     * @param id the id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Gets platform diag id.
     *
     * @return the platform diag id
     */
    public Long getPlatformDiagId() {
        return this.platformDiagId;
    }

    /**
     * Sets platform diag id.
     *
     * @param platformDiagId the platform diag id
     */
    public void setPlatformDiagId(Long platformDiagId) {
        this.platformDiagId = platformDiagId;
    }

    /**
     * Gets order id.
     *
     * @return the order id
     */
    public Long getOrderId() {
        return this.orderId;
    }

    /**
     * Sets order id.
     *
     * @param orderId the order id
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * Gets subsystem diag source.
     *
     * @return the subsystem diag source
     */
    public Integer getSubsystemDiagSource() {
        return this.subsystemDiagSource;
    }

    /**
     * Sets subsystem diag source.
     *
     * @param subsystemDiagSource the subsystem diag source
     */
    public void setSubsystemDiagSource(Integer subsystemDiagSource) {
        this.subsystemDiagSource = subsystemDiagSource;
    }

    /**
     * Gets user pin.
     *
     * @return the user pin
     */
    public String getUserPin() {
        return this.userPin;
    }

    /**
     * Sets user pin.
     *
     * @param userPin the user pin
     */
    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    /**
     * Gets user phone.
     *
     * @return the user phone
     */
    public String getUserPhone() {
        return this.userPhone;
    }

    /**
     * Sets user phone.
     *
     * @param userPhone the user phone
     */
    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    /**
     * Gets patient id.
     *
     * @return the patient id
     */
    public Long getPatientId() {
        return this.patientId;
    }

    /**
     * Sets patient id.
     *
     * @param patientId the patient id
     */
    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    /**
     * Gets patient name.
     *
     * @return the patient name
     */
    public String getPatientName() {
        return this.patientName;
    }

    /**
     * Sets patient name.
     *
     * @param patientName the patient name
     */
    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    /**
     * Gets patient sex.
     *
     * @return the patient sex
     */
    public Integer getPatientSex() {
        return this.patientSex;
    }

    /**
     * Sets patient sex.
     *
     * @param patientSex the patient sex
     */
    public void setPatientSex(Integer patientSex) {
        this.patientSex = patientSex;
    }

    /**
     * Gets patient birthday.
     *
     * @return the patient birthday
     */
    public Date getPatientBirthday() {
        return this.patientBirthday;
    }

    /**
     * Sets patient birthday.
     *
     * @param patientBirthday the patient birthday
     */
    public void setPatientBirthday(Date patientBirthday) {
        this.patientBirthday = patientBirthday;
    }

    /**
     * Gets doctor id.
     *
     * @return the doctor id
     */
    public Long getDoctorId() {
        return this.doctorId;
    }

    /**
     * Sets doctor id.
     *
     * @param doctorId the doctor id
     */
    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    /**
     * Gets doctor name.
     *
     * @return the doctor name
     */
    public String getDoctorName() {
        return this.doctorName;
    }

    /**
     * Sets doctor name.
     *
     * @param doctorName the doctor name
     */
    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    /**
     * Gets doctor pin.
     *
     * @return the doctor pin
     */
    public String getDoctorPin() {
        return this.doctorPin;
    }

    /**
     * Sets doctor pin.
     *
     * @param doctorPin the doctor pin
     */
    public void setDoctorPin(String doctorPin) {
        this.doctorPin = doctorPin;
    }

    /**
     * Gets service type.
     *
     * @return the service type
     */
    public Integer getServiceType() {
        return this.serviceType;
    }

    /**
     * Sets service type.
     *
     * @param serviceType the service type
     */
    public void setServiceType(Integer serviceType) {
        this.serviceType = serviceType;
    }

    /**
     * Gets business type.
     *
     * @return the business type
     */
    public Integer getBusinessType() {
        return this.businessType;
    }

    /**
     * Sets business type.
     *
     * @param businessType the business type
     */
    public void setBusinessType(Integer businessType) {
        this.businessType = businessType;
    }

    /**
     * Gets diag type.
     *
     * @return the diag type
     */
    public Integer getDiagType() {
        return this.diagType;
    }

    /**
     * Sets diag type.
     *
     * @param diagType the diag type
     */
    public void setDiagType(Integer diagType) {
        this.diagType = diagType;
    }

    /**
     * Gets order time.
     *
     * @return the order time
     */
    public Date getOrderTime() {
        return this.orderTime;
    }

    /**
     * Sets order time.
     *
     * @param orderTime the order time
     */
    public void setOrderTime(Date orderTime) {
        this.orderTime = orderTime;
    }

    /**
     * Gets disease desc.
     *
     * @return the disease desc
     */
    public String getDiseaseDesc() {
        return this.diseaseDesc;
    }

    /**
     * Sets disease desc.
     *
     * @param diseaseDesc the disease desc
     */
    public void setDiseaseDesc(String diseaseDesc) {
        this.diseaseDesc = diseaseDesc;
    }

    /**
     * Gets diagnose status.
     *
     * @return the diagnose status
     */
    public Integer getDiagnoseStatus() {
        return this.diagnoseStatus;
    }

    /**
     * Sets diagnose status.
     *
     * @param diagnoseStatus the diagnose status
     */
    public void setDiagnoseStatus(Integer diagnoseStatus) {
        this.diagnoseStatus = diagnoseStatus;
    }

    /**
     * Gets cancel code.
     *
     * @return the cancel code
     */
    public Integer getCancelCode() {
        return this.cancelCode;
    }

    /**
     * Sets cancel code.
     *
     * @param cancelCode the cancel code
     */
    public void setCancelCode(Integer cancelCode) {
        this.cancelCode = cancelCode;
    }

    /**
     * Gets cancel reason.
     *
     * @return the cancel reason
     */
    public String getCancelReason() {
        return this.cancelReason;
    }

    /**
     * Sets cancel reason.
     *
     * @param cancelReason the cancel reason
     */
    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }

    /**
     * Gets diagnose start time.
     *
     * @return the diagnose start time
     */
    public Date getDiagnoseStartTime() {
        return this.diagnoseStartTime;
    }

    /**
     * Sets diagnose start time.
     *
     * @param diagnoseStartTime the diagnose start time
     */
    public void setDiagnoseStartTime(Date diagnoseStartTime) {
        this.diagnoseStartTime = diagnoseStartTime;
    }

    /**
     * Gets diagnose end time.
     *
     * @return the diagnose end time
     */
    public Date getDiagnoseEndTime() {
        return this.diagnoseEndTime;
    }

    /**
     * Sets diagnose end time.
     *
     * @param diagnoseEndTime the diagnose end time
     */
    public void setDiagnoseEndTime(Date diagnoseEndTime) {
        this.diagnoseEndTime = diagnoseEndTime;
    }

    /**
     * Gets channel.
     *
     * @return the channel
     */
    public Integer getChannel() {
        return this.channel;
    }

    /**
     * Sets channel.
     *
     * @param channel the channel
     */
    public void setChannel(Integer channel) {
        this.channel = channel;
    }

    /**
     * Gets appointment phone.
     *
     * @return the appointment phone
     */
    public String getAppointmentPhone() {
        return this.appointmentPhone;
    }

    /**
     * Sets appointment phone.
     *
     * @param appointmentPhone the appointment phone
     */
    public void setAppointmentPhone(String appointmentPhone) {
        this.appointmentPhone = appointmentPhone;
    }

    /**
     * Gets appointment time.
     *
     * @return the appointment time
     */
    public Date getAppointmentTime() {
        return this.appointmentTime;
    }

    /**
     * Sets appointment time.
     *
     * @param appointmentTime the appointment time
     */
    public void setAppointmentTime(Date appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    /**
     * Gets treatment message.
     *
     * @return the treatment message
     */
    public String getTreatmentMessage() {
        return treatmentMessage;
    }

    /**
     * Sets treatment message.
     *
     * @param treatmentMessage the treatment message
     */
    public void setTreatmentMessage(String treatmentMessage) {
        this.treatmentMessage = treatmentMessage;
    }

    /**
     * Gets disease pic.
     *
     * @return the disease pic
     */
    public String getDiseasePic() {
        return diseasePic;
    }

    /**
     * Sets disease pic.
     *
     * @param diseasePic the disease pic
     */
    public void setDiseasePic(String diseasePic) {
        this.diseasePic = diseasePic;
    }

    /**
     * Gets patient age string.
     *
     * @return the patient age string
     */
    public String getPatientAgeString() {
        return this.patientAgeString;
    }

    /**
     * Sets patient age string.
     *
     * @param patientAgeString the patient age string
     */
    public void setPatientAgeString(String patientAgeString) {
        this.patientAgeString = patientAgeString;
    }

    /**
     * Gets pay statu.
     *
     * @return the pay statu
     */
    public Integer getPayStatu() {
        return payStatu;
    }

    /**
     * Sets pay statu.
     *
     * @param payStatu the pay statu
     */
    public void setPayStatu(Integer payStatu) {
        this.payStatu = payStatu;
    }

    /**
     * Gets business data.
     *
     * @return the business data
     */
    public String getBusinessData() {
        return businessData;
    }

    /**
     * Sets business data.
     *
     * @param businessData the business data
     */
    public void setBusinessData(String businessData) {
        this.businessData = businessData;
    }

    /**
     * Gets reply limit numbers.
     *
     * @return the reply limit numbers
     */
    public Integer getReplyLimitNumbers() {
        return replyLimitNumbers;
    }

    /**
     * Sets reply limit numbers.
     *
     * @param replyLimitNumbers the reply limit numbers
     */
    public void setReplyLimitNumbers(Integer replyLimitNumbers) {
        this.replyLimitNumbers = replyLimitNumbers;
    }

    /**
     * Gets diag limit times.
     *
     * @return the diag limit times
     */
    public Integer getDiagLimitTimes() {
        return diagLimitTimes;
    }

    /**
     * Sets diag limit times.
     *
     * @param diagLimitTimes the diag limit times
     */
    public void setDiagLimitTimes(Integer diagLimitTimes) {
        this.diagLimitTimes = diagLimitTimes;
    }

    /**
     * Gets mentality erp.
     *
     * @return the mentality erp
     */
    public String getMentalityErp() {
        return mentalityErp;
    }

    /**
     * Sets mentality erp.
     *
     * @param mentalityErp the mentality erp
     */
    public void setMentalityErp(String mentalityErp) {
        this.mentalityErp = mentalityErp;
    }

    /**
     * Gets evaluated.
     *
     * @return the evaluated
     */
    public Boolean getEvaluated() {
        return evaluated;
    }

    /**
     * Sets evaluated.
     *
     * @param evaluated the evaluated
     */
    public void setEvaluated(Boolean evaluated) {
        this.evaluated = evaluated;
    }

    /**
     * Gets sid style.
     *
     * @return the sid style
     */
    public Integer getSidStyle() {
        return sidStyle;
    }

    /**
     * Sets sid style.
     *
     * @param sidStyle the sid style
     */
    public void setSidStyle(Integer sidStyle) {
        this.sidStyle = sidStyle;
    }

    /**
     * Method getSid returns the sid of this DiagInfoDTO object.
     *
     *  Field sid
     *
     * @return the sid (type String) of this DiagInfoDTO object.
     */
    public String getSid() {
        return sid;
    }

    /**
     * Method setSid sets the sid of this DiagInfoDTO object.
     *
     *  Field sid
     *
     * @param sid the sid of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setSid(String sid) {
        this.sid = sid;
        return this;
    }

    /**
     * Method toString
     * @return String
     */
    /**
     * Method getPayTime returns the payTime of this DiagInfoDTO object.
     *
     *  支付时间
     *
     * @return the payTime (type Date) of this DiagInfoDTO object.
     */
    public Date getPayTime() {
        return payTime;
    }

    /**
     * Method setPayTime sets the payTime of this DiagInfoDTO object.
     *
     *  支付时间
     *
     * @param payTime the payTime of this DiagInfoDTO object.
     *
     */
    public void setPayTime(Date payTime) {
        this.payTime = payTime;
    }

    /**
     * Method toString
     * @return String
     */
    /**
     * Method getVenderId returns the venderId of this DiagInfoDTO object.
     *
     *  商家ID
     *
     * @return the venderId (type Long) of this DiagInfoDTO object.
     */
    public Long getVenderId() {
        return venderId;
    }

    /**
     * Method setVenderId sets the venderId of this DiagInfoDTO object.
     *
     *  商家ID
     *
     * @param venderId the venderId of this DiagInfoDTO object.
     *
     */
    public void setVenderId(Long venderId) {
        this.venderId = venderId;
    }

    public String getVenderName() {
        return venderName;
    }

    public void setVenderName(String venderName) {
        this.venderName = venderName;
    }

    /**
     * Method getReceptionFirstDepartmentName returns the receptionFirstDepartmentName of this DiagInfoDTO object.
     *
     * Field receptionFirstDepartmentName
     *
     * @return the receptionFirstDepartmentName (type String) of this DiagInfoDTO object.
     */
    public String getReceptionFirstDepartmentName() {
        return receptionFirstDepartmentName;
    }

    /**
     * Method setReceptionFirstDepartmentName sets the receptionFirstDepartmentName of this DiagInfoDTO object.
     *
     * Field receptionFirstDepartmentName
     *
     * @param receptionFirstDepartmentName the receptionFirstDepartmentName of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setReceptionFirstDepartmentName(String receptionFirstDepartmentName) {
        this.receptionFirstDepartmentName = receptionFirstDepartmentName;
        return this;
    }

    /**
     * Method getReceptionSecondDepartmentName returns the receptionSecondDepartmentName of this DiagInfoDTO object.
     *
     * Field receptionSecondDepartmentName
     *
     * @return the receptionSecondDepartmentName (type String) of this DiagInfoDTO object.
     */
    public String getReceptionSecondDepartmentName() {
        return receptionSecondDepartmentName;
    }

    /**
     * Method setReceptionSecondDepartmentName sets the receptionSecondDepartmentName of this DiagInfoDTO object.
     *
     * Field receptionSecondDepartmentName
     *
     * @param receptionSecondDepartmentName the receptionSecondDepartmentName of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setReceptionSecondDepartmentName(String receptionSecondDepartmentName) {
        this.receptionSecondDepartmentName = receptionSecondDepartmentName;
        return this;
    }

    /**
     * Method getOrderSum returns the orderSum of this DiagInfoDTO object.
     *
     *  订单实付金额-医生服务的原始价格减去各类优惠后的金额
     *
     * @return the orderSum (type BigDecimal) of this DiagInfoDTO object.
     */
    public BigDecimal getOrderSum() {
        return orderSum;
    }

    /**
     * Method setOrderSum sets the orderSum of this DiagInfoDTO object.
     *
     *  订单实付金额-医生服务的原始价格减去各类优惠后的金额
     *
     * @param orderSum the orderSum of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setOrderSum(BigDecimal orderSum) {
        this.orderSum = orderSum;
        return this;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    /**
     * Method getReceptionHospitalName returns the receptionHospitalName of this DiagInfoDTO object.
     *
     * 接诊医生的医院名称
     *
     * @return the receptionHospitalName (type String) of this DiagInfoDTO object.
     */
    public String getReceptionHospitalName() {
        return receptionHospitalName;
    }

    /**
     * Method setReceptionHospitalName sets the receptionHospitalName of this DiagInfoDTO object.
     *
     * 接诊医生的医院名称
     *
     * @param receptionHospitalName the receptionHospitalName of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setReceptionHospitalName(String receptionHospitalName) {
        this.receptionHospitalName = receptionHospitalName;
        return this;
    }

    /**
     * Method getReceptionAssistantDoctorPin returns the receptionAssistantDoctorPin of this DiagInfoDTO object.
     *
     *  母账号医生pin
     *
     * @return the receptionAssistantDoctorPin (type String) of this DiagInfoDTO object.
     */
    public String getReceptionAssistantDoctorPin() {
        return receptionAssistantDoctorPin;
    }

    /**
     * Method setReceptionAssistantDoctorPin sets the receptionAssistantDoctorPin of this DiagInfoDTO object.
     *
     *  母账号医生pin
     *
     * @param receptionAssistantDoctorPin the receptionAssistantDoctorPin of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setReceptionAssistantDoctorPin(String receptionAssistantDoctorPin) {
        this.receptionAssistantDoctorPin = receptionAssistantDoctorPin;
        return this;
    }

    /**
     * Method getCancelStatus returns the cancelStatus of this DiagInfoDTO object.
     *
     *  取消状态
     *
     * @return the cancelStatus (type Integer) of this DiagInfoDTO object.
     */
    public Integer getCancelStatus() {
        return cancelStatus;
    }

    /**
     * Method setCancelStatus sets the cancelStatus of this DiagInfoDTO object.
     *
     *  取消状态
     *
     * @param cancelStatus the cancelStatus of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setCancelStatus(Integer cancelStatus) {
        this.cancelStatus = cancelStatus;
        return this;
    }

    /**
     * Method getReceptionDocJobType returns the receptionDocJobType of this DiagInfoDTO object.
     *
     * 接诊医生工作类型 1 兼职 2全职
     *
     * @return the receptionDocJobType (type Integer) of this DiagInfoDTO object.
     */
    public Integer getReceptionDocJobType() {
        return receptionDocJobType;
    }

    /**
     * Method setReceptionDocJobType sets the receptionDocJobType of this DiagInfoDTO object.
     *
     * 接诊医生工作类型 1 兼职 2全职
     *
     * @param receptionDocJobType the receptionDocJobType of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setReceptionDocJobType(Integer receptionDocJobType) {
        this.receptionDocJobType = receptionDocJobType;
        return this;
    }

    /**
     * Method getInnerBusinessData returns the innerBusinessData of this DiagInfoDTO object.
     *
     *  拓展字段
     *
     * @return the innerBusinessData (type String) of this DiagInfoDTO object.
     */
    public String getInnerBusinessData() {
        return innerBusinessData;
    }

    /**
     * Method setInnerBusinessData sets the innerBusinessData of this DiagInfoDTO object.
     *
     *  拓展字段
     *
     * @param innerBusinessData the innerBusinessData of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setInnerBusinessData(String innerBusinessData) {
        this.innerBusinessData = innerBusinessData;
        return this;
    }

    /**
     * Method getTenantType returns the tenantType of this DiagInfoDTO object.
     *
     *  租户类型
     *
     * @return the tenantType (type String) of this DiagInfoDTO object.
     */
    public String getTenantType() {
        return tenantType;
    }

    /**
     * Method setTenantType sets the tenantType of this DiagInfoDTO object.
     *
     *  租户类型
     *
     * @param tenantType the tenantType of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setTenantType(String tenantType) {
        this.tenantType = tenantType;
        return this;
    }

    /**
     * Method getReportId returns the reportId of this DiagInfoDTO object.
     *
     * 体检报告id
     *
     * @return the reportId (type String) of this DiagInfoDTO object.
     */
    public String getReportId() {
        return reportId;
    }

    /**
     * Method setReportId sets the reportId of this DiagInfoDTO object.
     *
     * 体检报告id
     *
     * @param reportId the reportId of this DiagInfoDTO object.
     *
     * @return DiagInfoDTO
     */
    public DiagInfoTransferDTO setReportId(String reportId) {
        this.reportId = reportId;
        return this;
    }

    public java.util.Locale getLocale() {
        return Locale;
    }

    public void setLocale(java.util.Locale locale) {
        Locale = locale;
    }

    /**
     * @return {@link Long}
     */
    public Long getDiagToolId() {
        return diagToolId;
    }

    /**
     * @param diagToolId
     */
    public void setDiagToolId(Long diagToolId) {
        this.diagToolId = diagToolId;
    }

    /**
     * @return {@link Long}
     */
    public Long getDiagTicketId() {
        return diagTicketId;
    }

    /**
     * @param diagTicketId
     */
    public void setDiagTicketId(Long diagTicketId) {
        this.diagTicketId = diagTicketId;
    }

    public InnerBusinessData getInnerBusinessDataObj() {
        return innerBusinessDataObj;
    }

    public DiagInfoTransferDTO setInnerBusinessDataObj(InnerBusinessData innerBusinessDataObj) {
        this.innerBusinessDataObj = innerBusinessDataObj;
        return this;
    }

    public String getGid() {
        return gid;
    }

    public DiagInfoTransferDTO setGid(String gid) {
        this.gid = gid;
        return this;
    }

    public Integer getBeneficialAttribute() {
        return beneficialAttribute;
    }

    public DiagInfoTransferDTO setBeneficialAttribute(Integer beneficialAttribute) {
        this.beneficialAttribute = beneficialAttribute;
        return this;
    }

    public Long getBeneficialId() {
        return beneficialId;
    }

    public DiagInfoTransferDTO setBeneficialId(Long beneficialId) {
        this.beneficialId = beneficialId;
        return this;
    }

    public String getFirstDepartmentName() {
        return firstDepartmentName;
    }

    public DiagInfoTransferDTO setFirstDepartmentName(String firstDepartmentName) {
        this.firstDepartmentName = firstDepartmentName;
        return this;
    }

    public String getSecondDepartmentName() {
        return secondDepartmentName;
    }

    public DiagInfoTransferDTO setSecondDepartmentName(String secondDepartmentName) {
        this.secondDepartmentName = secondDepartmentName;
        return this;
    }

    public Long getBeneficialPackageId() {
        return beneficialPackageId;
    }

    public DiagInfoTransferDTO setBeneficialPackageId(Long beneficialPackageId) {
        this.beneficialPackageId = beneficialPackageId;
        return this;
    }

    public String getAssistantPin() {
        return assistantPin;
    }

    public DiagInfoTransferDTO setAssistantPin(String assistantPin) {
        this.assistantPin = assistantPin;
        return this;
    }

    public String getToPin() {
        return toPin;
    }

    public DiagInfoTransferDTO setToPin(String toPin) {
        this.toPin = toPin;
        return this;
    }

    public Long getTeamId() {
        return teamId;
    }

    public DiagInfoTransferDTO setTeamId(Long teamId) {
        this.teamId = teamId;
        return this;
    }

    public String getAiPreDiagSummary() {
        return aiPreDiagSummary;
    }

    public DiagInfoTransferDTO setAiPreDiagSummary(String aiPreDiagSummary) {
        this.aiPreDiagSummary = aiPreDiagSummary;
        return this;
    }

    public Integer getRights() {
        return rights;
    }

    public void setRights(Integer rights) {
        this.rights = rights;
    }

    public Date getExpiredTime() {
        return expiredTime;
    }

    public void setExpiredTime(Date expiredTime) {
        this.expiredTime = expiredTime;
    }

    public Long getBaseDiagId() {
        return baseDiagId;
    }

    public DiagInfoTransferDTO setBaseDiagId(Long baseDiagId) {
        this.baseDiagId = baseDiagId;
        return this;
    }

    public String getGdiagSid() {
        return gdiagSid;
    }

    public DiagInfoTransferDTO setGdiagSid(String gdiagSid) {
        this.gdiagSid = gdiagSid;
        return this;
    }

    public Long getGdiagId() {
        return gdiagId;
    }

    public DiagInfoTransferDTO setGdiagId(Long gdiagId) {
        this.gdiagId = gdiagId;
        return this;
    }

    public String getGdiagReceptionDoctorPin() {
        return gdiagReceptionDoctorPin;
    }

    public DiagInfoTransferDTO setGdiagReceptionDoctorPin(String gdiagReceptionDoctorPin) {
        this.gdiagReceptionDoctorPin = gdiagReceptionDoctorPin;
        return this;
    }

    public String getGdiagSponsorDoctorPin() {
        return gdiagSponsorDoctorPin;
    }

    public DiagInfoTransferDTO setGdiagSponsorDoctorPin(String gdiagSponsorDoctorPin) {
        this.gdiagSponsorDoctorPin = gdiagSponsorDoctorPin;
        return this;
    }

    public Integer getCancelReasonCode() {
        return cancelReasonCode;
    }

    public DiagInfoTransferDTO setCancelReasonCode(Integer cancelReasonCode) {
        this.cancelReasonCode = cancelReasonCode;
        return this;
    }

    public String getGdiagSponsorDoctorName() {
        return gdiagSponsorDoctorName;
    }

    public DiagInfoTransferDTO setGdiagSponsorDoctorName(String gdiagSponsorDoctorName) {
        this.gdiagSponsorDoctorName = gdiagSponsorDoctorName;
        return this;
    }

    public List<PicInfoDTO> getPicInfos() {
        return picInfos;
    }

    public void setPicInfos(List<PicInfoDTO> picInfos) {
        this.picInfos = picInfos;
    }

    public String getBaseAmPm() {
        return baseAmPm;
    }

    public void setBaseAmPm(String baseAmPm) {
        this.baseAmPm = baseAmPm;
    }

    public String getCustomerJsonData() {
        return customerJsonData;
    }

    public void setCustomerJsonData(String customerJsonData) {
        this.customerJsonData = customerJsonData;
    }

    public String getBaseCardHintContent() {
        return baseCardHintContent;
    }

    public void setBaseCardHintContent(String baseCardHintContent) {
        this.baseCardHintContent = baseCardHintContent;
    }

    public String getBaseDiagTypeDesc() {
        return baseDiagTypeDesc;
    }

    public void setBaseDiagTypeDesc(String baseDiagTypeDesc) {
        this.baseDiagTypeDesc = baseDiagTypeDesc;
    }

    public String getBaseResetDoctorPin() {
        return baseResetDoctorPin;
    }

    public void setBaseResetDoctorPin(String baseResetDoctorPin) {
        this.baseResetDoctorPin = baseResetDoctorPin;
    }

    public String getBaseSid() {
        return baseSid;
    }

    public void setBaseSid(String baseSid) {
        this.baseSid = baseSid;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Date getEventTime() {
        return eventTime;
    }

    public void setEventTime(Date eventTime) {
        this.eventTime = eventTime;
    }

    public String getOperateSource() {
        return operateSource;
    }

    public void setOperateSource(String operateSource) {
        this.operateSource = operateSource;
    }

    public String getOperateMan() {
        return operateMan;
    }

    public void setOperateMan(String operateMan) {
        this.operateMan = operateMan;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getReceptionDoctorPin() {
        return receptionDoctorPin;
    }

    public void setReceptionDoctorPin(String receptionDoctorPin) {
        this.receptionDoctorPin = receptionDoctorPin;
    }

    public String getReceptionDoctorName() {
        return receptionDoctorName;
    }

    public void setReceptionDoctorName(String receptionDoctorName) {
        this.receptionDoctorName = receptionDoctorName;
    }

    public String getPatientPhone() {
        return patientPhone;
    }

    public void setPatientPhone(String patientPhone) {
        this.patientPhone = patientPhone;
    }

    public Long getReceptionFirstDepartmentCode() {
        return receptionFirstDepartmentCode;
    }

    public void setReceptionFirstDepartmentCode(Long receptionFirstDepartmentCode) {
        this.receptionFirstDepartmentCode = receptionFirstDepartmentCode;
    }

    public Long getReceptionSecondDepartmentCode() {
        return receptionSecondDepartmentCode;
    }

    public void setReceptionSecondDepartmentCode(Long receptionSecondDepartmentCode) {
        this.receptionSecondDepartmentCode = receptionSecondDepartmentCode;
    }

    public String getAppointmentTimeStr() {
        return appointmentTimeStr;
    }

    public DiagInfoTransferDTO setAppointmentTimeStr(String appointmentTimeStr) {
        this.appointmentTimeStr = appointmentTimeStr;
        return this;
    }

    public String getBusinessGraySign() {
        return businessGraySign;
    }

    public void setBusinessGraySign(String businessGraySign) {
        this.businessGraySign = businessGraySign;
    }

    public String getDiagTitle() {
        return diagTitle;
    }

    public void setDiagTitle(String diagTitle) {
        this.diagTitle = diagTitle;
    }

    public Integer getProfessionType() {
        return professionType;
    }

    public void setProfessionType(Integer professionType) {
        this.professionType = professionType;
    }

    public String getProfessionTypeDesc() {
        return professionTypeDesc;
    }

    public void setProfessionTypeDesc(String professionTypeDesc) {
        this.professionTypeDesc = professionTypeDesc;
    }

    public String getActionDesc() {
        return actionDesc;
    }

    public void setActionDesc(String actionDesc) {
        this.actionDesc = actionDesc;
    }

    public String getServiceTypeStr() {
        return serviceTypeStr;
    }

    public void setServiceTypeStr(String serviceTypeStr) {
        this.serviceTypeStr = serviceTypeStr;
    }

    public Long getParentDiagId() {
        return parentDiagId;
    }

    public void setParentDiagId(Long parentDiagId) {
        this.parentDiagId = parentDiagId;
    }

    public String getBaseUserPhone() {
        return baseUserPhone;
    }

    public void setBaseUserPhone(String baseUserPhone) {
        this.baseUserPhone = baseUserPhone;
    }

    public Long getFirstDepartmentCode() {
        return firstDepartmentCode;
    }

    public void setFirstDepartmentCode(Long firstDepartmentCode) {
        this.firstDepartmentCode = firstDepartmentCode;
    }

    public Long getSecondDepartmentCode() {
        return secondDepartmentCode;
    }

    public void setSecondDepartmentCode(Long secondDepartmentCode) {
        this.secondDepartmentCode = secondDepartmentCode;
    }

    public Date getModified() {
        return modified;
    }

    public void setModified(Date modified) {
        this.modified = modified;
    }

    public String getHourPolicyFlowId() {
        return hourPolicyFlowId;
    }

    public void setHourPolicyFlowId(String hourPolicyFlowId) {
        this.hourPolicyFlowId = hourPolicyFlowId;
    }
}
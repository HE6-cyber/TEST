package com.jd.newnethp.diag.front.center.service.doctor.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * see https://cf.jd.com/pages/viewpage.action?pageId=403488870
 */
public class EvaluationDTO implements Serializable {
    /**
     * 评价id
     */
    private Long evaluationId;
    private Long doctorId;
    /**
     * 医生sku
     */
    private Long doctorSkuId;
    /**
     * 订单id
     */
    private Long diagOrderId;
    /**
     * 疾病描述
     */
    private String diseaseDescription;
    /**
     * 服务类型(1:图文问诊，2:电话问诊，3:视频问诊)
     */
    private Integer serviceType;
    /**
     * 反应时效(总分5分,分数越高响应代表越及时)
     */
    private Integer responseTime;
    /**
     * 服务态度(总分5分,分数越高态度越好)
     */
    private Integer serviceAttitude;
    /**
     * 本次评价平均分
     */
    private BigDecimal avgEvaluation;
    /**
     * 反应时效 总平均分
     */
    private BigDecimal totalAvgResponseTime;
    /**
     * 服务态度 总平均分
     */
    private BigDecimal totalAvgServiceAttitude;
    /**
     * 综合评分
     */
    private BigDecimal compositeEvaluation;
    /**
     * 评价内容
     */
    private String content;
    /**
     * 评价来源(1:京东,2:好大夫)
     */
    private Integer source;
    /**
     * 用户昵称，已加掩码
     */
    private String userNickName;
    private String userPin;
    private Date created;
    /**
     * 
     */
    private Double compositeScore;
    /**
     * 评价标签
     */
    private List<String> labelList;
    /**
     * 审核状态，0：无需审核，1：待审核，2：审核通过,3：审核驳回,4：待提交，5：问诊已取消
     */
    private Integer auditStatus;
    /**
     * 疾病
     */
    private String disease;
    /**
     * 服务名称
     */
    private String serviceTypeName;
    /**
     * 业务类型
     */
    private Integer businessType;
    private Long businessId;
    /**
     * 审核建议,1：患者未接通，2：待联系医生，3：评价显示，4：评价隐藏,5：无效评价
     */
    private Integer auditSuggest;
    /**
     * 是否是提前评价，1：是，0：否（默认）
     */
    private Integer inAdvance;
    /**
     * 回复质量分数
     */
    private Double replyQualityScore;
    /**
     * 服务态度分数
     */
    private Double serviceAttitudeScore;
    /**
     * 回复速度分数
     */
    private Double replySpeedScore;
    /**
     * 无效原因
     */
    private String invalidReason;
    /**
     * 是否存在不正当言论 1 存在 2 不存在
     */
    private Integer improperSpeech;
    private Boolean canAppeal;
    private Integer handleResult;
    /**
     * 0不展示脱敏，1展示脱敏
     */
    private int displayDesensitization;
    /**
     * 回复质量分数描述
     */
    private String replyQualityScoreDesc;
    /**
     * 服务态度分数描述
     */
    private String serviceAttitudeScoreDesc;
    /**
     * 回复速度分数描述
     */
    private String replySpeedScoreDesc;
    /**
     * 创建时间字符串
     */
    private String createdStr;
    /**
     * 扩展信息
     */
    private Map<String, Object> extendedInformationMap;

    /**
     * 数据来源,其中为2代表医师节
     */
    private Integer dataSource;

    /**
     * 评价数据 标签描述
     */
    private String dataSourceDesc;

    public Long getEvaluationId() {
        return evaluationId;
    }

    public void setEvaluationId(Long evaluationId) {
        this.evaluationId = evaluationId;
    }

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getDoctorSkuId() {
        return doctorSkuId;
    }

    public void setDoctorSkuId(Long doctorSkuId) {
        this.doctorSkuId = doctorSkuId;
    }

    public Long getDiagOrderId() {
        return diagOrderId;
    }

    public void setDiagOrderId(Long diagOrderId) {
        this.diagOrderId = diagOrderId;
    }

    public String getDiseaseDescription() {
        return diseaseDescription;
    }

    public void setDiseaseDescription(String diseaseDescription) {
        this.diseaseDescription = diseaseDescription;
    }

    public Integer getServiceType() {
        return serviceType;
    }

    public void setServiceType(Integer serviceType) {
        this.serviceType = serviceType;
    }

    public Integer getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(Integer responseTime) {
        this.responseTime = responseTime;
    }

    public Integer getServiceAttitude() {
        return serviceAttitude;
    }

    public void setServiceAttitude(Integer serviceAttitude) {
        this.serviceAttitude = serviceAttitude;
    }

    public BigDecimal getAvgEvaluation() {
        return avgEvaluation;
    }

    public void setAvgEvaluation(BigDecimal avgEvaluation) {
        this.avgEvaluation = avgEvaluation;
    }

    public BigDecimal getTotalAvgResponseTime() {
        return totalAvgResponseTime;
    }

    public void setTotalAvgResponseTime(BigDecimal totalAvgResponseTime) {
        this.totalAvgResponseTime = totalAvgResponseTime;
    }

    public BigDecimal getTotalAvgServiceAttitude() {
        return totalAvgServiceAttitude;
    }

    public void setTotalAvgServiceAttitude(BigDecimal totalAvgServiceAttitude) {
        this.totalAvgServiceAttitude = totalAvgServiceAttitude;
    }

    public BigDecimal getCompositeEvaluation() {
        return compositeEvaluation;
    }

    public void setCompositeEvaluation(BigDecimal compositeEvaluation) {
        this.compositeEvaluation = compositeEvaluation;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public String getUserNickName() {
        return userNickName;
    }

    public void setUserNickName(String userNickName) {
        this.userNickName = userNickName;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Double getCompositeScore() {
        return compositeScore;
    }

    public void setCompositeScore(Double compositeScore) {
        this.compositeScore = compositeScore;
    }

    public List<String> getLabelList() {
        return labelList;
    }

    public void setLabelList(List<String> labelList) {
        this.labelList = labelList;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        this.disease = disease;
    }

    public String getServiceTypeName() {
        return serviceTypeName;
    }

    public void setServiceTypeName(String serviceTypeName) {
        this.serviceTypeName = serviceTypeName;
    }

    public Integer getBusinessType() {
        return businessType;
    }

    public void setBusinessType(Integer businessType) {
        this.businessType = businessType;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    public Integer getAuditSuggest() {
        return auditSuggest;
    }

    public void setAuditSuggest(Integer auditSuggest) {
        this.auditSuggest = auditSuggest;
    }

    public Integer getInAdvance() {
        return inAdvance;
    }

    public void setInAdvance(Integer inAdvance) {
        this.inAdvance = inAdvance;
    }

    public Double getReplyQualityScore() {
        return replyQualityScore;
    }

    public void setReplyQualityScore(Double replyQualityScore) {
        this.replyQualityScore = replyQualityScore;
    }

    public Double getServiceAttitudeScore() {
        return serviceAttitudeScore;
    }

    public void setServiceAttitudeScore(Double serviceAttitudeScore) {
        this.serviceAttitudeScore = serviceAttitudeScore;
    }

    public Double getReplySpeedScore() {
        return replySpeedScore;
    }

    public void setReplySpeedScore(Double replySpeedScore) {
        this.replySpeedScore = replySpeedScore;
    }

    public String getInvalidReason() {
        return invalidReason;
    }

    public void setInvalidReason(String invalidReason) {
        this.invalidReason = invalidReason;
    }

    public Integer getImproperSpeech() {
        return improperSpeech;
    }

    public void setImproperSpeech(Integer improperSpeech) {
        this.improperSpeech = improperSpeech;
    }

    public Boolean getCanAppeal() {
        return canAppeal;
    }

    public void setCanAppeal(Boolean canAppeal) {
        this.canAppeal = canAppeal;
    }

    public Integer getHandleResult() {
        return handleResult;
    }

    public void setHandleResult(Integer handleResult) {
        this.handleResult = handleResult;
    }

    public int getDisplayDesensitization() {
        return displayDesensitization;
    }

    public void setDisplayDesensitization(int displayDesensitization) {
        this.displayDesensitization = displayDesensitization;
    }

    public String getReplyQualityScoreDesc() {
        return replyQualityScoreDesc;
    }

    public void setReplyQualityScoreDesc(String replyQualityScoreDesc) {
        this.replyQualityScoreDesc = replyQualityScoreDesc;
    }

    public String getServiceAttitudeScoreDesc() {
        return serviceAttitudeScoreDesc;
    }

    public void setServiceAttitudeScoreDesc(String serviceAttitudeScoreDesc) {
        this.serviceAttitudeScoreDesc = serviceAttitudeScoreDesc;
    }

    public String getReplySpeedScoreDesc() {
        return replySpeedScoreDesc;
    }

    public void setReplySpeedScoreDesc(String replySpeedScoreDesc) {
        this.replySpeedScoreDesc = replySpeedScoreDesc;
    }

    public String getCreatedStr() {
        return createdStr;
    }

    public void setCreatedStr(String createdStr) {
        this.createdStr = createdStr;
    }

    public Map<String, Object> getExtendedInformationMap() {
        return extendedInformationMap;
    }

    public void setExtendedInformationMap(Map<String, Object> extendedInformationMap) {
        this.extendedInformationMap = extendedInformationMap;
    }

    public Integer getDataSource() {
        return dataSource;
    }

    public void setDataSource(Integer dataSource) {
        this.dataSource = dataSource;
    }

    public String getDataSourceDesc() {
        return dataSourceDesc;
    }

    public void setDataSourceDesc(String dataSourceDesc) {
        this.dataSourceDesc = dataSourceDesc;
    }
}

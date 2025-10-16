package com.jd.newnethp.diag.front.center.service.doctor.dto;

import com.jdh.nethp.evaluate.client.dto.DiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.ImpressionClientDTO;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * see https://cf.jd.com/pages/viewpage.action?pageId=403488870
 */
public class DoctorEvaluationDTO implements Serializable {
    /**
     * 评价总数
     */
    private Integer count;
    /**
     * 好评率
     */
    private Double positive;
    /**
     * 默认好评数
     */
    private Integer defaultPositiveCount;
    /** @deprecated */
    @Deprecated
    private String impression;
    /**
     * 疾病标签
     */
    private List<DiseaseLabelClientDTO> diseaseLabels;
    /**
     * 分页的评价数据
     */
    private List<EvaluationDTO> evaluationDTOList;
    /**
     * 医生印象
     */
    private List<String> impressions;
    /**
     * 医生印象集合(包含数量)
     */
    private List<ImpressionClientDTO> impressionList;
    /**
     * 好评数
     */
    private Integer goodReputation;
    /**
     * 差评数
     */
    private Integer negativeComment;
    /**
     * 回复质量 好评率
     */
    private Double replyQualityPositive;
    /**
     * 服务态度 好评率
     */
    private Double serviceAttitudePositive;
    /**
     * 回复速度 好评率
     */
    private Double replySpeedPositive;
    /**
     * 最近6个月主动好评率
     */
    private Double lastSixMonthPositive;
    /**
     * 最近6个月回复质量 好评率
     */
    private Double lastSixMonthReplyQualityPositive;
    /**
     * 最近6个月服务态度 好评率
     */
    private Double lastSixMonthServiceAttitudePositive;
    /**
     * 最近6个月回复速度 好评率
     */
    private Double lastSixMonthReplySpeedPositive;
    private Long orderId;

    /**
     * 是否有下一页
     */
    private Boolean hasNextPage;


    /**
     * 线上+线下的综合好评率
     */
    private Double onlineAndOffOverGoodRate;

    /**
     * 线下好评率
     */
    private Double offGoodRate;

    /**
     * 线下治疗效果好评率
     */
    private Double offTreatmentRate;

    /**
     * 线下沟通态度好评率.
     */
    private Double offAttitudeRate;

    /**
     * 线下评价总数
     */
    private Integer offlineEvaluateCount;

    /**
     * 线下好评数
     */
    private Integer goodOfflineEvaluateCount;




    private Map<String,Object> extendData = new HashMap<>();

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public Double getPositive() {
        return positive;
    }

    public void setPositive(Double positive) {
        this.positive = positive;
    }

    public Integer getDefaultPositiveCount() {
        return defaultPositiveCount;
    }

    public void setDefaultPositiveCount(Integer defaultPositiveCount) {
        this.defaultPositiveCount = defaultPositiveCount;
    }

    public String getImpression() {
        return impression;
    }

    public void setImpression(String impression) {
        this.impression = impression;
    }

    public List<DiseaseLabelClientDTO> getDiseaseLabels() {
        return diseaseLabels;
    }

    public void setDiseaseLabels(List<DiseaseLabelClientDTO> diseaseLabels) {
        this.diseaseLabels = diseaseLabels;
    }

    public List<EvaluationDTO> getEvaluationDTOList() {
        return evaluationDTOList;
    }

    public void setEvaluationDTOList(List<EvaluationDTO> evaluationDTOList) {
        this.evaluationDTOList = evaluationDTOList;
    }

    public List<String> getImpressions() {
        return impressions;
    }

    public void setImpressions(List<String> impressions) {
        this.impressions = impressions;
    }

    public List<ImpressionClientDTO> getImpressionList() {
        return impressionList;
    }

    public void setImpressionList(List<ImpressionClientDTO> impressionList) {
        this.impressionList = impressionList;
    }

    public Integer getGoodReputation() {
        return goodReputation;
    }

    public void setGoodReputation(Integer goodReputation) {
        this.goodReputation = goodReputation;
    }

    public Integer getNegativeComment() {
        return negativeComment;
    }

    public void setNegativeComment(Integer negativeComment) {
        this.negativeComment = negativeComment;
    }

    public Double getReplyQualityPositive() {
        return replyQualityPositive;
    }

    public void setReplyQualityPositive(Double replyQualityPositive) {
        this.replyQualityPositive = replyQualityPositive;
    }

    public Double getServiceAttitudePositive() {
        return serviceAttitudePositive;
    }

    public void setServiceAttitudePositive(Double serviceAttitudePositive) {
        this.serviceAttitudePositive = serviceAttitudePositive;
    }

    public Double getReplySpeedPositive() {
        return replySpeedPositive;
    }

    public void setReplySpeedPositive(Double replySpeedPositive) {
        this.replySpeedPositive = replySpeedPositive;
    }

    public Double getLastSixMonthPositive() {
        return lastSixMonthPositive;
    }

    public void setLastSixMonthPositive(Double lastSixMonthPositive) {
        this.lastSixMonthPositive = lastSixMonthPositive;
    }

    public Double getLastSixMonthReplyQualityPositive() {
        return lastSixMonthReplyQualityPositive;
    }

    public void setLastSixMonthReplyQualityPositive(Double lastSixMonthReplyQualityPositive) {
        this.lastSixMonthReplyQualityPositive = lastSixMonthReplyQualityPositive;
    }

    public Double getLastSixMonthServiceAttitudePositive() {
        return lastSixMonthServiceAttitudePositive;
    }

    public void setLastSixMonthServiceAttitudePositive(Double lastSixMonthServiceAttitudePositive) {
        this.lastSixMonthServiceAttitudePositive = lastSixMonthServiceAttitudePositive;
    }

    public Double getLastSixMonthReplySpeedPositive() {
        return lastSixMonthReplySpeedPositive;
    }

    public void setLastSixMonthReplySpeedPositive(Double lastSixMonthReplySpeedPositive) {
        this.lastSixMonthReplySpeedPositive = lastSixMonthReplySpeedPositive;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Boolean getHasNextPage() {
        return hasNextPage;
    }

    public void setHasNextPage(Boolean hasNextPage) {
        this.hasNextPage = hasNextPage;
    }

    public Map<String, Object> getExtendData() {
        return extendData;
    }

    public void setExtendData(Map<String, Object> extendData) {
        this.extendData = extendData;
    }

    public Double getOnlineAndOffOverGoodRate() {
        return onlineAndOffOverGoodRate;
    }

    public void setOnlineAndOffOverGoodRate(Double onlineAndOffOverGoodRate) {
        this.onlineAndOffOverGoodRate = onlineAndOffOverGoodRate;
    }

    public Double getOffGoodRate() {
        return offGoodRate;
    }

    public void setOffGoodRate(Double offGoodRate) {
        this.offGoodRate = offGoodRate;
    }

    public Double getOffTreatmentRate() {
        return offTreatmentRate;
    }

    public void setOffTreatmentRate(Double offTreatmentRate) {
        this.offTreatmentRate = offTreatmentRate;
    }

    public Double getOffAttitudeRate() {
        return offAttitudeRate;
    }

    public void setOffAttitudeRate(Double offAttitudeRate) {
        this.offAttitudeRate = offAttitudeRate;
    }

    public Integer getOfflineEvaluateCount() {
        return offlineEvaluateCount;
    }

    public void setOfflineEvaluateCount(Integer offlineEvaluateCount) {
        this.offlineEvaluateCount = offlineEvaluateCount;
    }

    public Integer getGoodOfflineEvaluateCount() {
        return goodOfflineEvaluateCount;
    }

    public void setGoodOfflineEvaluateCount(Integer goodOfflineEvaluateCount) {
        this.goodOfflineEvaluateCount = goodOfflineEvaluateCount;
    }
}

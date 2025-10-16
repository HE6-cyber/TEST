package com.jd.newnethp.diag.front.center.service.screenTool;

import java.util.Date;

/**
 * @Classname EvaluationEvent
 * @Description 评价mq报文实体
 * @Date 2023/10/11 9:02 下午
 * @Created by xuheng
 */
public class EvaluationEvent {
    /**
     * ID
     */
    private Long id;

    /**
     * 评价Id
     */
    private Long evaluationId;

    /**
     * 消息Id
     */
    private String mid;

    /**
     * 检测项Id-eg:皮肤病
     */
    private Long detectId;

    /**
     * 具体检测项Id-eg:站内、站外、小孩皮肤病、老年皮肤病等
     */
    private Long detectDetailId;

    /**
     * 测记录Id
     */
    private Long detectRecordId;

    /**
     * 患者Pin
     */
    private String userPin;

    /**
     * 患者Id
     */
    private Long patientId;

    /**
     * 具体的评价内容
     */
    private String evaluationText;

    /**
     * 有无帮助的原因
     */
    private String evaluationReason;

    /**
     * 有无帮助-Code
     */
    private Integer evaluationHelpCode;

    /**
     * 有无帮助-Text
     */
    private String evaluationHelpText;

    /**
     * 评价方式  1-自评 2-默认评价
     */
    private Integer evaluationType;


    /**
     * 场景类型
     */
    private String sceneType;

    /**
     * 会话Id
     */
    private String sid;


    /**
     * 评价状态 1-评价 0-未评价
     */
    private Integer evaluationStatus;

    /**
     * 有效状态 1-有效 0-无效
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date created;

    /**
     * 修改时间
     */
    private Date modified;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEvaluationId() {
        return evaluationId;
    }

    public void setEvaluationId(Long evaluationId) {
        this.evaluationId = evaluationId;
    }

    public String getMid() {
        return mid;
    }

    public void setMid(String mid) {
        this.mid = mid;
    }

    public Long getDetectId() {
        return detectId;
    }

    public void setDetectId(Long detectId) {
        this.detectId = detectId;
    }

    public Long getDetectDetailId() {
        return detectDetailId;
    }

    public void setDetectDetailId(Long detectDetailId) {
        this.detectDetailId = detectDetailId;
    }

    public Long getDetectRecordId() {
        return detectRecordId;
    }

    public void setDetectRecordId(Long detectRecordId) {
        this.detectRecordId = detectRecordId;
    }

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public Long getPatientId() {
        return patientId;
    }

    public void setPatientId(Long patientId) {
        this.patientId = patientId;
    }

    public String getEvaluationText() {
        return evaluationText;
    }

    public void setEvaluationText(String evaluationText) {
        this.evaluationText = evaluationText;
    }

    public String getEvaluationReason() {
        return evaluationReason;
    }

    public void setEvaluationReason(String evaluationReason) {
        this.evaluationReason = evaluationReason;
    }

    public Integer getEvaluationHelpCode() {
        return evaluationHelpCode;
    }

    public void setEvaluationHelpCode(Integer evaluationHelpCode) {
        this.evaluationHelpCode = evaluationHelpCode;
    }

    public String getEvaluationHelpText() {
        return evaluationHelpText;
    }

    public void setEvaluationHelpText(String evaluationHelpText) {
        this.evaluationHelpText = evaluationHelpText;
    }

    public Integer getEvaluationType() {
        return evaluationType;
    }

    public void setEvaluationType(Integer evaluationType) {
        this.evaluationType = evaluationType;
    }

    public String getSceneType() {
        return sceneType;
    }

    public void setSceneType(String sceneType) {
        this.sceneType = sceneType;
    }

    public String getSid() {
        return sid;
    }

    public void setSid(String sid) {
        this.sid = sid;
    }

    public Integer getEvaluationStatus() {
        return evaluationStatus;
    }

    public void setEvaluationStatus(Integer evaluationStatus) {
        this.evaluationStatus = evaluationStatus;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getModified() {
        return modified;
    }

    public void setModified(Date modified) {
        this.modified = modified;
    }
}

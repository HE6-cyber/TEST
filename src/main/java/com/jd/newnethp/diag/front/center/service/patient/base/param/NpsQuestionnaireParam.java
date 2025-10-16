package com.jd.newnethp.diag.front.center.service.patient.base.param;

/**
 * NPS问卷入参
 * author zhangshaodi
 *
 * @date 2022/12/28 09:50
 */
public class NpsQuestionnaireParam {
    /**
     * 用户pin
     */
    private String userPin;
    /**
     * 页面来源
     */
    private String pageFrom;
    /**
     * 页面坐标
     */
    private String pageCoordinate;
    /**
     * 操作类型
     */
    private Long operateType;
    /**
     * 问诊单
     */
    private Long diagId;

    public String getUserPin() {
        return userPin;
    }

    public void setUserPin(String userPin) {
        this.userPin = userPin;
    }

    public String getPageFrom() {
        return pageFrom;
    }

    public void setPageFrom(String pageFrom) {
        this.pageFrom = pageFrom;
    }

    public String getPageCoordinate() {
        return pageCoordinate;
    }

    public void setPageCoordinate(String pageCoordinate) {
        this.pageCoordinate = pageCoordinate;
    }

    public Long getOperateType() {
        return operateType;
    }

    public void setOperateType(Long operateType) {
        this.operateType = operateType;
    }

    public Long getDiagId() {
        return diagId;
    }

    public void setDiagId(Long diagId) {
        this.diagId = diagId;
    }
}

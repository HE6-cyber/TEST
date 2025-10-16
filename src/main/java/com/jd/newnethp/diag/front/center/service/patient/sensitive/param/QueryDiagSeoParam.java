package com.jd.newnethp.diag.front.center.service.patient.sensitive.param;

/**
 * 查询问诊单SEO及脱敏信息入参
 *
 * @author dupenglun
 * @date 2021-12-15 17:23
 */
public class QueryDiagSeoParam {

    /**
     * 问诊单ID
     */
    private Long diagId;

    /**
     * 起始消息ID
     */
    private Long mid;

    /**
     * 查询会话数量
     */
    private Integer sessionNum;

    public Long getDiagId() {
        return diagId;
    }

    public void setDiagId(Long diagId) {
        this.diagId = diagId;
    }

    public Long getMid() {
        return mid;
    }

    public void setMid(Long mid) {
        this.mid = mid;
    }

    public Integer getSessionNum() {
        return sessionNum;
    }

    public void setSessionNum(Integer sessionNum) {
        this.sessionNum = sessionNum;
    }
}

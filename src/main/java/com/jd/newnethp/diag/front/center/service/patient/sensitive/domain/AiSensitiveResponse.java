package com.jd.newnethp.diag.front.center.service.patient.sensitive.domain;

import com.jd.newnethp.diag.front.center.service.patient.sensitive.param.AiSensitiveDiagSessionParam;

import java.util.List;

/**
 * AI脱敏接口响应对象
 *
 * @author dupenglun
 * @date 2021-12-16 14:40
 */
public class AiSensitiveResponse {

    /**
     * 响应编码
     */
    private String code;

    /**
     * 响应描述
     */
    private String msg;

    /**
     * 业务ID
     */
    private String businessId;

    /**
     * 时间
     */
    private String elapseTime;

    /**
     * 是否触碰敏感词
     */
    private Boolean sensitive_flag;

    /**
     * 会话内容
     */
    private List<AiSensitiveDiagSessionParam> data;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public String getBusinessId() {
        return businessId;
    }

    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    public String getElapseTime() {
        return elapseTime;
    }

    public void setElapseTime(String elapseTime) {
        this.elapseTime = elapseTime;
    }

    public Boolean getSensitive_flag() {
        return sensitive_flag;
    }

    public void setSensitive_flag(Boolean sensitive_flag) {
        this.sensitive_flag = sensitive_flag;
    }

    public List<AiSensitiveDiagSessionParam> getData() {
        return data;
    }

    public void setData(List<AiSensitiveDiagSessionParam> data) {
        this.data = data;
    }
}

package com.jd.newnethp.diag.front.center.service.patient.presubmitorder.dto;

import com.jd.medicine.b2c.base.export.error.ErrorCode;

import java.util.Map;

/**
 * 处理结果集
 *
 * @author pengdeman
 */
public class ProcessResult {

    /**
     * 处理结果
     */
    private boolean result;

    /**
     * 结果数据
     */
    private Map<String, Object> data;

    /**
     * 错误码
     */
    private ErrorCode errorCode;

    public ProcessResult (boolean result, Map<String, Object> data, ErrorCode errorCode) {
        super();
        this.result = result;
        this.data = data;
        this.errorCode = errorCode;
    }

    public boolean isResult() {
        return result;
    }

    public void setResult(boolean result) {
        this.result = result;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(ErrorCode errorCode) {
        this.errorCode = errorCode;
    }

    @Override
    public String toString() {
        return "ProcessResult{" +
                "result=" + result +
                ", data=" + data +
                ", errorCode=" + errorCode +
                '}';
    }
}

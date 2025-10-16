package com.jd.newnethp.diag.front.center.service.patient.ant.vo;

/**
 * @author wangmeng247
 * @date 2019/12/16 11:03:03
 */
public class JdXkResponsVo<T> {

    /**
     * 返回码
     */
    private Integer code;
    /**
     * 返回消息
     */
    private String msg;
    /**
     * 返回结果
     */
    private Boolean result;

    private T data;

    public Integer getCode() {
        return code;
    }

    public JdXkResponsVo setCode(Integer code) {
        this.code = code;
        return this;
    }

    public String getMsg() {
        return msg;
    }

    public JdXkResponsVo setMsg(String msg) {
        this.msg = msg;
        return this;
    }

    public Boolean getResult() {
        return result;
    }

    public JdXkResponsVo setResult(Boolean result) {
        this.result = result;
        return this;
    }

    public T getData() {
        return data;
    }

    public JdXkResponsVo<T> setData(T data) {
        this.data = data;
        return this;
    }
}

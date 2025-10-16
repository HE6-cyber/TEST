package com.jd.newnethp.diag.front.center.service.patient.ant.vo;

/**
 * @author wangmeng247
 * @date 2019/12/16 10:07:01
 */
public class AntResponseVo<T> {
    /**
     * 返回码
     */
    private Integer result_code;
    /**
     * 返回结果
     */
    private String result_msg;

    /**
     * 返回实体
     */
    private T result_model;

    private Integer SUCCESS_CODE = 200;

    public Integer getResult_code() {
        return result_code;
    }

    public AntResponseVo<T> setResult_code(Integer result_code) {
        this.result_code = result_code;
        return this;
    }

    public String getResult_msg() {
        return result_msg;
    }

    public AntResponseVo<T> setResult_msg(String result_msg) {
        this.result_msg = result_msg;
        return this;
    }

    public T getResult_model() {
        return result_model;
    }

    public AntResponseVo<T> setResult_model(T result_model) {
        this.result_model = result_model;
        return this;
    }

    public Boolean isSuccess(){
        if (SUCCESS_CODE.equals(this.result_code)){
            return true;
        }else{
            return false;
        }
    }
}

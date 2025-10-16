package com.jd.newnethp.diag.front.center.service.messageframe.exception;

import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.util.StringUtil;

/**
 * 参数错误类异常<br/>
 * 判断抛出此异常的标准为：<br/>
 * 1、由于非法传参或脏数据问题，接口调用或执行时，理论上永远都不会成功
 *
 * @author jinxin25
 * @date 2018 -12-28 10:01
 */
public class ParamInvalidException extends RuntimeException {

    /**
     * errorCode
     */
    private ErrorCode errorCode;

    /**
     * 自定义提示信息
     */
    private String customMsg;

    /**
     * Instantiates a new Param invalid exception.
     *
     * @param errorCode the error code
     */
    public ParamInvalidException(ErrorCode errorCode) {
        super(errorCode.toString());
        this.errorCode = errorCode;
    }

    /**
     * As param invalid exception param invalid exception.
     *
     * @param errorCode the error code
     * @return the param invalid exception
     */
    public static ParamInvalidException asParamInvalidException(ErrorCode errorCode) {
        return new ParamInvalidException(errorCode);
    }

    /**
     * Instantiates a new Param invalid exception.
     *
     * @param errorCode the error code
     * @param customMsg the custom msg
     */
    public ParamInvalidException(ErrorCode errorCode, String customMsg) {
        super(errorCode.getCode() + "-" + customMsg);
        this.customMsg = customMsg;
        this.errorCode = errorCode;
    }

    /**
     * As param invalid exception param invalid exception.
     *
     * @param errorCode the error code
     * @param customMsg the custom msg
     * @return the param invalid exception
     */
    public static ParamInvalidException asParamInvalidException(ErrorCode errorCode, String customMsg) {
        return new ParamInvalidException(errorCode, customMsg);
    }

    /**
     * Returns the detail message string of this throwable.
     *
     * @return the detail message string of this {@code Throwable} instance
     * (which may be {@code null}).
     */
    @Override
    public String getMessage() {
        if (StringUtil.isBlank(customMsg)) {
            return errorCode.getDescription();
        }
        return customMsg;
    }

    /**
     * Gets error code.
     *
     * @return the error code
     */
    public ErrorCode getErrorCode() {
        return errorCode;
    }
}

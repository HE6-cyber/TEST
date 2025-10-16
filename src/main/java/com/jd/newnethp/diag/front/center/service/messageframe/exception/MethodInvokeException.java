package com.jd.newnethp.diag.front.center.service.messageframe.exception;

import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.util.StringUtil;

/**
 * 方法执行异常<br/>
 * 判断抛出此异常的标准为：<br/>
 * 1、假设参数都合法，且调用方式合规，但是由于其他原因（包含但不限于配置、网络、被调用方系统bug、兼容性等原因）方法执行或调用出错<br/>
 * 2、最简单的判定逻辑：通过重复的调用，理论上可以返回成功
 *
 * @author jinxin25
 * @date 2018 -12-28 10:02
 */
public class MethodInvokeException extends RuntimeException {

    /**
     * errorCode
     */
    private ErrorCode errorCode;

    /**
     * 自定义提示信息
     */
    private String customMsg;

    /**
     * Instantiates a new Method invoke exception.
     *
     * @param errorCode the error code
     */
    public MethodInvokeException(ErrorCode errorCode) {
        super(errorCode.toString());
        this.errorCode = errorCode;
    }

    /**
     * As method invoke exception method invoke exception.
     *
     * @param errorCode the error code
     * @return the method invoke exception
     */
    public static MethodInvokeException asMethodInvokeException(ErrorCode errorCode) {
        return new MethodInvokeException(errorCode);
    }

    /**
     * Instantiates a new Method invoke exception.
     *
     * @param errorCode the error code
     * @param customMsg the custom msg
     */
    public MethodInvokeException(ErrorCode errorCode, String customMsg) {
        this.customMsg = customMsg;
        this.errorCode = errorCode;
    }

    /**
     * As method invoke exception method invoke exception.
     *
     * @param errorCode the error code
     * @param customMsg the custom msg
     * @return the method invoke exception
     */
    public static MethodInvokeException asMethodInvokeException(ErrorCode errorCode, String customMsg) {
        return new MethodInvokeException(errorCode, customMsg);
    }

    /**
     * Gets error code.
     *
     * @return the error code
     */
    public ErrorCode getErrorCode() {
        return errorCode;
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
}

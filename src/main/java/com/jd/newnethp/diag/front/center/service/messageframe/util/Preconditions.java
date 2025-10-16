package com.jd.newnethp.diag.front.center.service.messageframe.util;


import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.errorCode.AppErrorCode;
import com.jd.newnethp.diag.front.center.service.messageframe.exception.MethodInvokeException;
import com.jd.newnethp.diag.front.center.service.messageframe.exception.ParamInvalidException;


import java.util.Arrays;

/**
 * 参数前置校验
 *
 * @author jinxin25
 * @date 2019-06-25
 */
public final class Preconditions {

    /**
     * 参数判空，不符合条件抛出 {@link ParamInvalidException} 异常
     *
     * @param objs of type Object...
     */
    public static void checkNotNullWithParamInvalidException(Object... objs) {

        if (objs == null) {
            throw ParamInvalidException.asParamInvalidException(AppErrorCode.PARAM_LACK, "params lack,for input: null");
        }
        for (Object obj : objs) {
            if (obj == null || (obj instanceof String && StringUtil.isBlank(((String) obj).trim()))) {
                throw ParamInvalidException.asParamInvalidException(AppErrorCode.PARAM_LACK, "params lack,for input: " + Arrays.asList(objs));
            }
        }
    }

    /**
     * 参数判空，不符合条件抛出 {@link MethodInvokeException} 异常
     *
     * @param objs of type Object...
     */
    public static void checkNotNullWithMethodInvokeException(Object... objs) {

        if (objs == null) {
            throw MethodInvokeException.asMethodInvokeException(AppErrorCode.PARAM_LACK, "params lack,for input: null");
        }
        for (Object obj : objs) {
            if (obj == null || (obj instanceof String && StringUtil.isBlank(((String) obj).trim()))) {
                throw MethodInvokeException.asMethodInvokeException(AppErrorCode.PARAM_LACK, "params lack,for input: " + Arrays.asList(objs));
            }
        }
    }
}































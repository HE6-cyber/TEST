package com.jd.newnethp.diag.front.center.service.utils;

import com.jd.medicine.base.common.exception.BusinessException;

import java.util.Objects;

/**
 * vega抛异常工具类
 * author zhangshaodi
 *
 * @date 2023/4/7 20:15
 */
public final class VegaExceptionUtil {
    /**
     * 获取 业务异常
     * @param throwable
     * @return
     */
    public static BusinessException getBusinessException(Throwable throwable){
        if(Objects.isNull(throwable)){
            return null;
        }
        if(throwable instanceof BusinessException){
            return (BusinessException)throwable;
        }else{
            return getBusinessException(throwable.getCause());
        }
    }
}

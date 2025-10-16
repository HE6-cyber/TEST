package com.jd.newnethp.diag.front.center.service.generic.impl;

import com.jd.fastjson.JSONObject;
import com.jd.jsf.gd.util.StringUtils;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.newnethp.diag.front.center.common.domain.InnerInvokeModel;
import com.jd.newnethp.diag.front.center.common.domain.InvokeModel;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.generic.GenericInvoke;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.HashMap;

/**
 * 对内提供泛化调用
 *
 * @author fengshuo15
 * @date 2021-01-28 11:16
 */
@Slf4j
@Component("genericInnerInvokeImpl")
public class GenericInnerInvokeImpl implements GenericInvoke {
    @Override
    public Object genericInvoke(InvokeModel invokeModel) {
        log.info("InnerInvokeImpl->genericInvoke param:{}", invokeModel);
        try {
            InnerInvokeModel innerInvokeModel = (InnerInvokeModel) invokeModel;
            checkInnerParam(innerInvokeModel);
            Object bean = SpringContextHolder.getBean(innerInvokeModel.getInterfaceId());
            log.info("InnerInvokeImpl->genericInvoke bean:{}",bean);

            Class<?> cla = bean.getClass();
            Method method = cla.getMethod(innerInvokeModel.getMethodName(),innerInvokeModel.getType());
            log.info("InnerInvokeImpl->genericInvoke method:{}",method);
            Object result = method.invoke(innerInvokeModel.getMethodName(),innerInvokeModel.getParam());
            log.info("InnerInvokeImpl->genericInvoke result:{}",result);
            return result;
        } catch (BusinessException b) {
            log.info("InnerInvokeImpl->genericInvoke 请求参数有误");
        } catch (Exception e) {
            log.info("InnerInvokeImpl->genericInvoke 执行失败");
        }
        return null;
    }


    private void checkInnerParam(InnerInvokeModel genericInvokeModel) {
        if (genericInvokeModel == null) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        if (StringUtils.isEmpty(genericInvokeModel.getInterfaceId()) || StringUtils.isEmpty(genericInvokeModel.getMethodName())
               ) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
    }

}

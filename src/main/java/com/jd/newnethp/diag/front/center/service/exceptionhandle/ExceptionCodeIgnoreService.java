package com.jd.newnethp.diag.front.center.service.exceptionhandle;

import com.jd.medicine.b2c.base.export.error.ErrorCode;

/**
 * 异常码忽略
 * author zhangshaodi
 *
 * @date 2022/8/3 10:28
 */
public interface ExceptionCodeIgnoreService {

    Boolean exceptionCodeIgnoreByErrorCode(String method, ErrorCode errorCode);
}

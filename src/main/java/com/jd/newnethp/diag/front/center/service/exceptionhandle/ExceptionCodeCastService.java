package com.jd.newnethp.diag.front.center.service.exceptionhandle;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.newnethp.diag.front.center.common.domain.ExceptionCodeCastParam;

/**
 * 异常码转换
 * author zhangshaodi
 *
 * @date 2022/7/27 09:44
 */
public interface ExceptionCodeCastService {

    /**
     * 通过ErrorCode转换
     * @param exceptionCodeCastParam
     * @return
     */
    JsfResult exceptionCodeCastByErrorCode(ExceptionCodeCastParam exceptionCodeCastParam);

}

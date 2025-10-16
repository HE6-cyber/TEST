package com.jd.newnethp.diag.front.center.service.generic;

import com.jd.newnethp.diag.front.center.common.domain.GenericModel;
import com.jd.newnethp.diag.front.center.common.domain.InvokeModel;

/**
 * 泛化解析
 * @author zhangkai317
 * @data 2021-01-27
 */
public interface GenericParse{
    /**
     * 泛化解析
     * @param genericModel
     * @return
     */
    InvokeModel parse(GenericModel genericModel);

}

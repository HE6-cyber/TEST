package com.jd.newnethp.diag.front.center.service.generic;

import com.jd.newnethp.diag.front.center.common.domain.InvokeModel;

public interface GenericInvoke {
    /**
     * 泛化执行
     * @param invokeModel
     * @return
     */
    Object genericInvoke(InvokeModel invokeModel);
}

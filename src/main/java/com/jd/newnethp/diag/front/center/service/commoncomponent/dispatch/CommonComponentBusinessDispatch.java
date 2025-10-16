package com.jd.newnethp.diag.front.center.service.commoncomponent.dispatch;

import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.BusinessParam;
import com.jd.newnethp.diag.front.center.service.commoncomponent.domain.BusinessResult;

/**
 * 调度
 * @author zhangkai317
 * @date 2023年02月09日
 */
public interface CommonComponentBusinessDispatch {

    /**
     * 调度执行
     * @param businessParam
     * @return
     */
    BusinessResult businessDispatchExecute(BusinessParam businessParam);
}

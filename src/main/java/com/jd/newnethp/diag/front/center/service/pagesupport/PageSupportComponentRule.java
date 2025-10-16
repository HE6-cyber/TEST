package com.jd.newnethp.diag.front.center.service.pagesupport;

import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;

/**
 * 页面支撑组件校验bean
 * @author zhangkai317
 */
public interface PageSupportComponentRule {

    /**
     * 校验
     * @param pageSupportContext
     * @return
     */
    boolean check(PageSupportContext pageSupportContext,String componentId);
}

package com.jd.newnethp.diag.front.center.service.pagesupport;

import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;

/**
 * 页面展示初始化数据接口
 * @author zhangkai317
 * @data 2021年11月01日
 */
public interface PageDisplayInitData {

    /**
     * 初始化数据
     * @param pageDisplayContext
     */
    void initData(PageDisplayContext pageDisplayContext);
}

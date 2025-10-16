package com.jd.newnethp.diag.front.center.service.pagesupport;

import com.jd.newnethp.diag.front.center.export.pagesupport.dto.PageDisplayParamDTO;
import com.jd.newnethp.diag.front.center.export.pagesupport.dto.PageSupportParamDTO;

/**
 * 页面支撑业务处理
 * @author zhangkai317
 * @data 2021年10月29日
 */
public interface PageSupportService {
    /**
     * 页面支撑
     * @param pageSupportParamDTO
     * @return
     */
    Object pageSupport(PageSupportParamDTO pageSupportParamDTO);

    /**
     * 页面展示
     * @param pageDisplayParamDTO
     * @return
     */
    Object pageDisplay(PageDisplayParamDTO pageDisplayParamDTO);
}

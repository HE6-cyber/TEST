package com.jd.newnethp.diag.front.center.service.grayscale;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;

/**
 * ab业务处理
 */
public interface PageABTestBusinessService {
    /**
     * ab业务处理
     * @return
     */
    String abTest(PageABTestDTO pageABTestDTO, JSONObject abConfig, String testId);
}

package com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata;


import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageSupportInitData;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderListService;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 查询有效的B单
 * @author zhangkai317
 * 2022年07月26日18:24:23
 */
@Service("pageSupportValidDiagInfoInit")
public class PageSupportValidDiagInfoInitServiceImpl implements PageSupportInitData {

    @Autowired
    private OrderListService orderListService;

    @Override
    public void initData(PageSupportContext pageSupportContext) {
        Map<String, Object> paramMap = pageSupportContext.getParamMap();
        Long diagId = paramMap.get("diagId") != null ? Long.valueOf(paramMap.get("diagId").toString()) : null;
        if(Objects.isNull(diagId)){
            return;
        }
        DiagInfoDTO diagInfoDTO = orderListService.queryValidDiagInfoByParentDiagId(pageSupportContext.getUserPin(), diagId);
        if(Objects.nonNull(diagInfoDTO)){
            pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_VALID_DIAG_INFO,diagInfoDTO);
        }
    }
}

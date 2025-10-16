package com.jd.newnethp.diag.front.center.service.diaglist.buildbutton;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;

/**
 * 校验按钮
 * author zhangshaodi
 *
 * @date 2023/7/25 20:24
 */
public interface DiagListButtonCheckRuleService {

    /**
     *
     * @param diagOrderListItemResult
     * @param queryDiagListDTO
     * @return
     */
    Boolean checkRule(DiagOrderListItemResult diagOrderListItemResult, QueryDiagListDTO queryDiagListDTO);
}

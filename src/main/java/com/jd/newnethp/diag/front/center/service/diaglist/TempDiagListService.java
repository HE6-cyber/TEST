package com.jd.newnethp.diag.front.center.service.diaglist;

import com.jd.newnethp.diag.front.center.export.dto.param.DiagOrderListParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;

import java.util.List;
import java.util.Map;

/**
 * 问诊单列表-临时试验异步方法接口
 */
@Deprecated
public interface TempDiagListService {

    /**
     * 问诊单列表异步对比结果
     * @param map
     * @param requestParam
     */
    void showDiagListComparisonCheck(Map map, DiagOrderListParam requestParam, List<DiagOrderListItemResult> diagOrderListOneResults);

}
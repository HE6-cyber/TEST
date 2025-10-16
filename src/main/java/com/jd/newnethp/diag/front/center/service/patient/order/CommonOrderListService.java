package com.jd.newnethp.diag.front.center.service.patient.order;


import com.jd.newnethp.diag.front.center.common.domain.DiagOrderListInnerParam;
import com.jd.newnethp.diag.front.center.common.domain.DiagOrderListQuery;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.dto.diagorder.DiagOrderListOneResult;

import java.util.List;

/**
 * 通用订单列表
 */
public interface CommonOrderListService {

    /**
     * 展示问诊单列表
     *
     * @param diagOrderListInnerParam 问诊单列表内部参数
     * @return 问诊单列表
     */
    List<DiagOrderListOneResult> showDiagList(DiagOrderListInnerParam diagOrderListInnerParam);

    /**
     * 查询问诊单列表，调用交易中心查询ES接口
     * @param diagOrderListQuery
     * @return
     */
    List<NethpDiagInfo> queryDiagListToES(DiagOrderListQuery diagOrderListQuery);

}

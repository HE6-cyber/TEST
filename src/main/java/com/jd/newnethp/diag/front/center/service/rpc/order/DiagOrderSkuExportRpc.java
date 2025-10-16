package com.jd.newnethp.diag.front.center.service.rpc.order;

import com.jd.newnethp.order.center.query.export.model.DiagOrderSkuDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagOrderSkuListParam;

import java.util.List;

/**
 * 查询订单sku服务
 *
 * @author dupenglun
 * @date 2022-01-19 21:49
 */
public interface DiagOrderSkuExportRpc {

    /**
     * 根据问诊单ID、用户pin查询订单sku
     * @param queryDiagOrderSkuListParam
     * @return
     */
    List<DiagOrderSkuDTO> queryDiagOrderSkuList(QueryDiagOrderSkuListParam queryDiagOrderSkuListParam);

}

package com.jd.newnethp.diag.front.center.service.rpc.stock;

import com.jd.stock.state.export.vo.param.AreaStockStateGlobalParam;

import java.util.Map;

/**
 * 查询区域库存RPC
 * @author pengdeman
 */
public interface AreaStockStateExportRpc {

    /**
     * 查询区域库存状态
     * @param areaStockStateGlobalParam
     * @return
     */
    Map<String, Map<String, String>> queryAreaStockStateGlobal(AreaStockStateGlobalParam areaStockStateGlobalParam);

}

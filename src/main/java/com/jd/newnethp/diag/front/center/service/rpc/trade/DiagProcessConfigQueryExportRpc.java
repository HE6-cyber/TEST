package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.newnethp.trade.center.export.core.dto.CancelReasonConfig;

import java.util.List;

/**
 * 问诊过程配置查询接口rpc
 *
 * @author zhangyafeng1
 * @date 2023-11-21 15:29
 */
public interface DiagProcessConfigQueryExportRpc {

    /**
     * 查询取消原因枚举配置
     */
    List<CancelReasonConfig> queryCancelReasonConfig(List<Integer> cancelReasonCodeList);
}

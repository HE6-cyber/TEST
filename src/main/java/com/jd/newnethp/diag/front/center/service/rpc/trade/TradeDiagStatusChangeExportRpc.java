package com.jd.newnethp.diag.front.center.service.rpc.trade;

import com.jd.newnethp.trade.center.export.core.param.diagprocess.TradeCancelDiagParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.TradeDiagEndParam;

/**
 * 交易提供的问诊单状态更新接口rpc
 * @author zhangyafeng1
 * @date 2023-11-27 16:42
 */
public interface TradeDiagStatusChangeExportRpc {

    /**
     * 取消问诊单
     * @param tradeCancelDiagParam
     * @return
     */
    Boolean cancelDiag(TradeCancelDiagParam tradeCancelDiagParam);

    Boolean diagEnd(TradeDiagEndParam tradeDiagEndParam);
}

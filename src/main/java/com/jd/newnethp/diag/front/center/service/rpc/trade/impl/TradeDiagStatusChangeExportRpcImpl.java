package com.jd.newnethp.diag.front.center.service.rpc.trade.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagStatusChangeExportRpc;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.TradeCancelDiagParam;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.TradeDiagEndParam;
import com.jd.newnethp.trade.center.export.core.service.basediag.TradeDiagStatusChangeExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 交易提供的问诊单状态更新接口rp
 * @author zhangyafeng1
 * @date 2023-11-27 16:57
 */
@Service
public class TradeDiagStatusChangeExportRpcImpl implements TradeDiagStatusChangeExportRpc {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(TradeDiagStatusChangeExportRpcImpl.class);

    @Autowired
    private TradeDiagStatusChangeExport tradeDiagStatusChangeExport;

    /**
     * 取消问诊单
     *
     * @param tradeCancelDiagParam
     * @return
     */
    @Override
    @JProfiler(jKey = "rpc.trade.TradeDiagStatusChangeExportRpcImpl.cancelDiag", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean cancelDiag(TradeCancelDiagParam tradeCancelDiagParam) {
        logger.info("TradeDiagStatusChangeExportRpcImpl-->cancelDiag tradeCancelDiagParam={}", JsonUtil.toJSONString(tradeCancelDiagParam));
        Result<Boolean> jsfResult = tradeDiagStatusChangeExport.cancelDiag(ClientUtil.buildClientInfo(), tradeCancelDiagParam);
        logger.info("TradeDiagStatusChangeExportRpcImpl-->cancelDiag jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if(jsfResult !=null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData()!=null){
            return jsfResult.getData();
        }
        throw new BusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
    }

    @Override
    @JProfiler(jKey = "rpc.trade.TradeDiagStatusChangeExportRpcImpl.diagEnd", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean diagEnd(TradeDiagEndParam tradeDiagEndParam) {
        logger.info("TradeDiagStatusChangeExportRpcImpl->diagEnd,tradeCancelDiagParam={}", JsonUtil.toJSONString(tradeDiagEndParam));
        Result<Boolean> jsfResult = tradeDiagStatusChangeExport.diagEnd(ClientUtil.buildClientInfo(), tradeDiagEndParam);
        logger.info("TradeDiagStatusChangeExportRpcImpl-->diagEnd jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if(jsfResult !=null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData()!=null){
            return jsfResult.getData();
        }
        throw new BusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
    }
}

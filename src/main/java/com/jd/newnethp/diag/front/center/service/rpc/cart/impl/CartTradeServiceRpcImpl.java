package com.jd.newnethp.diag.front.center.service.rpc.cart.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.cart.CartTradeServiceRpc;
import com.jd.newnethp.trade.center.export.core.param.CartAddParam;
import com.jd.newnethp.trade.center.export.core.service.submit.CartTradeServiceExport;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Classname CartTradeServiceRpcImpl
 * @Description 购物车
 * @Date 2023/2/2 7:49 下午
 * @Created by xuheng
 */
@Service
public class CartTradeServiceRpcImpl implements CartTradeServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private CartTradeServiceExport cartTradeServiceExport;
    @Override
    @JProfiler(jKey = "rpc.cart.impl.CartTradeServiceRpcImpl.addItems", mState = {JProEnum.TP, JProEnum.FunctionError})
    public boolean addItems(CartAddParam param) {
        logger.info("CartTradeServiceRpcImpl#addItems -> param:{}", JsonUtil.toJSONString(param));
        if (param == null) {
            logger.info("CartTradeServiceRpcImpl#addItems -> 参数错误");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        try {
            Result<Boolean> booleanResult = cartTradeServiceExport.addItems(RxClientUtil.getNhpClientInfo("582Wj9IQOFtkxWw8dKgIfNHEzvEtaR1r"),param);
            logger.info("CartTradeServiceRpcImpl#addItems -> result:{}", JsonUtil.toJSONString(booleanResult));
            if (booleanResult != null && BusinessErrorCode.SUCCESS.getCode().equals(booleanResult.getCode()) && booleanResult.getData() != null) {
                return booleanResult.getData();
            }
        } catch (Throwable e) {
            logger.error("CartTradeServiceRpcImpl#addItems -> has error param:{}", JsonUtil.toJSONString(param), e);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return false;
    }
}

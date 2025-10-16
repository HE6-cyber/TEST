package com.jd.newnethp.diag.front.center.service.rpc.financial.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.financial.TakePrizeApiRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdpay.market.activity.api.TakePrizeApi;
import com.jdpay.market.activity.request.TakePrizeRequest;
import com.jdpay.market.activity.response.TakePrizeResponse;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @Description:
 * @Author:liuliangliang1
 * @date:2022/10/25 16:36
 */
@Service
public class TakePrizeApiRpcImpl implements TakePrizeApiRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    TakePrizeApi takePrizeApi;

    @Override
    @JProfiler(jKey = "rpc.financial.TakePrizeApiRpcImpl.takePrize", mState = {JProEnum.TP, JProEnum.FunctionError})
    public TakePrizeResponse takePrize(TakePrizeRequest param) {
        if(Objects.isNull(param)){
            return null;
        }
        logger.info("TakePrizeApiRpcImpl-->takePrize param={}", JsonUtil.toJSONString(param));
        TakePrizeResponse takePrizeResponse = takePrizeApi.takePrize(param);
        logger.info("TakePrizeApiRpcImpl-->takePrize takePrizeResponse={}", JsonUtil.toJSONString(takePrizeResponse));
        if (takePrizeResponse != null){
            return takePrizeResponse;
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR,"领奖接口调用异常");
    }
}

package com.jd.newnethp.diag.front.center.service.rpc.financial.impl;

import com.jd.medicine.b2c.base.export.error.ErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.financial.BabelQueryApiRpc;
import com.jd.survey.rpc.client.common.ErrorCodeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdpay.market.activity.api.BabelQueryApi;
import com.jdpay.market.activity.request.QueryWithRuleRequest;
import com.jdpay.market.activity.response.QueryWithRuleResponse;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @Description:
 * @Author:liuliangliang1
 * @date:2022/10/25 15:56
 */
@Service
public class BabelQueryApiRpcImpl implements BabelQueryApiRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    BabelQueryApi babelQueryApi;

    @Override
    @JProfiler(jKey = "rpc.financial.BabelQueryApiRpcImpl.queryWithRule", mState = {JProEnum.TP, JProEnum.FunctionError})
    public QueryWithRuleResponse queryWithRule(QueryWithRuleRequest param) {
        if(Objects.isNull(param)){
            return null;
        }
        logger.info("BabelQueryApiRpcImpl-->queryWithRule param={}", JsonUtil.toJSONString(param));
        QueryWithRuleResponse result = babelQueryApi.queryWithRule(param);
        logger.info("BabelQueryApiRpcImpl-->queryWithRule result={}", JsonUtil.toJSONString(result));
        if (result != null || result.getList().size() > 0){
            return result;
        }
        throw BusinessException.asBusinessException(BusinessErrorCode.UNKNOWN_ERROR,"验资接口返回为空");
    }
}

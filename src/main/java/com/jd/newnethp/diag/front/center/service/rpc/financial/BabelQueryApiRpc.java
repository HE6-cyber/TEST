package com.jd.newnethp.diag.front.center.service.rpc.financial;

import com.jdpay.market.activity.request.QueryWithRuleRequest;
import com.jdpay.market.activity.response.QueryWithRuleResponse;

/**
 * @Description: 新活动通天塔接口
 * @Author:liuliangliang1
 * @date:2022/10/25 15:42
 */
public interface BabelQueryApiRpc {

    QueryWithRuleResponse queryWithRule(QueryWithRuleRequest param);
}

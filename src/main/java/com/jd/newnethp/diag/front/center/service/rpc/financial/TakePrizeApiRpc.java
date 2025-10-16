package com.jd.newnethp.diag.front.center.service.rpc.financial;

import com.jdpay.market.activity.request.TakePrizeRequest;
import com.jdpay.market.activity.response.TakePrizeResponse;

/**
 * @Description: 中台营销发奖接口
 * @Author:liuliangliang1
 * @date:2022/10/25 15:44
 */
public interface TakePrizeApiRpc {

    TakePrizeResponse takePrize(TakePrizeRequest param);
}

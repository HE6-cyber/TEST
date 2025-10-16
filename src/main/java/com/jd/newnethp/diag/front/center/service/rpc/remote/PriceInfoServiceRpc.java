package com.jd.newnethp.diag.front.center.service.rpc.remote;

import com.jd.trade.guide.sdk.domain.param.SimpleGuideRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/7/27 15:52
 */
public interface PriceInfoServiceRpc {
    /**
     * 获取实时价格信息
     * @param skudIds
     * @return
     */
    Map<String, String> getRealPriceInfo(Set<String> skudIds);

    /**
     * 查询指定sku的价格
     */
    Map<String, BigDecimal> getRealPriceInfoList(List<String> skuIds);

    /**
     * 查询指定sku的到手价格
     */
    Map<Long, BigDecimal> getFinalPriceInfoList(SimpleGuideRequest simpleGuideRequest);

    Map<String, String> getRealPriceInfoByPin(Set<String> requestSkudIds, String pin, String area);
}

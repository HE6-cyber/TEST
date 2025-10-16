package com.jd.newnethp.diag.front.center.service.rpc.trade;

/**
 * 我京查询服务
 * author zhangshaodi
 *
 * @date 2022/12/31 17:34
 */
public interface JmiDiagInfoQueryExportRpc {

    /**
     * 获取订单详情页地址
     * @param orderId
     * @return
     */
    String queryOrderDetailUrl(Long orderId);

    /**
     * 根据配置查询中间页落地地址
     * @param orderId
     * @param config
     * @return
     */
    String queryOrderDetailUrl(Long orderId,String config);
}

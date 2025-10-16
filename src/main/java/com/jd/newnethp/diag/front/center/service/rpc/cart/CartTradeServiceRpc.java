package com.jd.newnethp.diag.front.center.service.rpc.cart;

import com.jd.newnethp.trade.center.export.core.param.CartAddParam;

/**
 * @Classname CartTradeServiceExport
 * @Description 购物车
 * @Date 2023/2/2 7:45 下午
 * @Created by xuheng
 */
public interface CartTradeServiceRpc {
    /**
     * 商品加车
     */
    boolean addItems(CartAddParam param);
}

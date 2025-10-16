package com.jd.newnethp.diag.front.center.service.rpc.screen;

import com.jd.newnethp.diag.front.center.service.rpc.screen.dto.StoreBaseInfo;

/**
 * 查询店铺信息
 */
public interface StoreInfoRpc {

    /**
     * 根据店铺id查询店铺信息
     * @param storeId
     * @return
     */
    StoreBaseInfo queryStoreInfo(Long storeId);
}

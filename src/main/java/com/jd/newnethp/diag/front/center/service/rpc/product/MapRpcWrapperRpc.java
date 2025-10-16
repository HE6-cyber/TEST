package com.jd.newnethp.diag.front.center.service.rpc.product;

import com.jd.gms.crs.enums.MapIdType;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface MapRpcWrapperRpc {
    /**
     * 根据skuId查询
     * @param clientInfo
     * @param skuIds
     * @param mapIdType
     * @return
     */
    Map<String, List<String>> querySkuIdOnShelvesFromColorSize(NhpClientInfo clientInfo, Set<String> skuIds, MapIdType mapIdType);
}

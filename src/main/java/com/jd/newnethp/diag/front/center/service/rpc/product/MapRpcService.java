package com.jd.newnethp.diag.front.center.service.rpc.product;

import java.util.Map;
import java.util.Set;

public interface MapRpcService {

    /**
     * 根据给定的 SKU IDs 查询对应的商品信息。
     * @param skuIds SKU IDs 集合
     * @return 包含商品信息的 Map，键为 SKU ID，值为商品信息的 JSON 字符串
     */
    Map<String, String> queryMapInfo(Set<String> skuIds);
}

package com.jd.newnethp.diag.front.center.service.commodity;

import java.util.List;
import java.util.Map;

/**
 * @Author zhangqi1011
 * @Date 2022/8/23 10:53
 * @PackageName:com.jd.newnethp.diag.front.center.service.rpc.commodity
 * @ClassName: CommodityService
 * @Description:
 * @Version 1.0
 */
public interface CommodityService {

    /**
     * 根据sku取商品信息
     *
     * @param skuIds        需要查询的sku集合
     * @return 查询商品详情
     */
    Map<Long, Map<String, String>> queryCommodityBaseList(List<String> skuIds);


}

package com.jd.newnethp.diag.front.center.service.rpc.product;

import com.jd.gms.crs.model.VideoCollect;
import com.jd.newnethp.diag.front.center.service.rpc.product.param.ProductBigFieldDTO;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface AssemblyRpcService {

    /**
     * 根据 SKU ID 集合查询商品大字段信息。
     * @param skuIds SKU ID 集合
     * @return 商品大字段信息列表
     */
    List<ProductBigFieldDTO> queryProductBigFieldBySku(Set<String> skuIds);

    /**
     * 根据给定的 SKU IDs 查询相关的视频收藏信息。
     * @param skuIds SKU IDs 集合，用于查询相关视频收藏信息。
     * @return 一个 Map 对象，其中键为 SKU ID，值为对应的视频收藏列表。
     */
    Map<String, List<VideoCollect>> queryVideos(Set<String> skuIds);
}

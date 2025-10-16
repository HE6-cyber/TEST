package com.jd.newnethp.diag.front.center.service.rpc.product;

import com.jd.gms.crs.model.Image;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface MaterialRpcService {

    /**
     * 根据给定的 SKU ID 集合查询智能主图。
     * @param skuIds SKU ID 集合，用于查询相关的智能主图。
     * @return 包含每个 SKU ID 对应的智能图像信息的 Map，Map 的键为 SKU ID，值为一个 List，其中每个元素是一个 Map，表示一张智能主图的详细信息。
     */
    Map<String, List<Map<String, String>>> queryIntelligentImage(Set<String> skuIds);

    /**
     * 根据给定的 SKU ID 集合查询对应的图片列表。
     * @param skuIds SKU ID 集合，不能为空。
     * @return 每个 SKU ID 对应的图片列表，返回值不为 null。
     */
    Map<String, List<Image>> queryImage(Set<String> skuIds);
}

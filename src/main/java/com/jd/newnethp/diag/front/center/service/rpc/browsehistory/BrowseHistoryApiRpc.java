package com.jd.newnethp.diag.front.center.service.rpc.browsehistory;

import com.jd.browse.history.domain.BrowseHistory;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.MainSearchProduct;

import java.util.List;
import java.util.Map;

/**
 * 主站查询用户浏览记录的接口
 * @author liuxiaoye9
 * @date 2023/10/18
 */
public interface BrowseHistoryApiRpc {

    /**
     * 根据医生PIN查询用户浏览记录列表
     * @param doctorPin
     * @return 查询到的记录列表
     */
    List<BrowseHistory> getBrowseHistoryByPin(String doctorPin);


    /**
     * 获取商品详情，实时商品名称和图片连接
     * @param skuIds skuID集合
     * @return Map key = skuID value 商品详情
     */
    Map<String, ProductInfo> getProductInfoBySkuIds(List<String> skuIds);
    Map<String, ProductInfo> getProductIdsBySkuIds(List<String> skuIds);

    /**
     * 获取商品详情，含到手价（pin不为空时）
     * @param skuIds skuID集合
     * @return Map key = skuID value 商品详情
     */
    Map<String, ProductInfo> getProductInfoBySkuIdsPin(List<String> skuIds,String pin);

    /**
     * 仅获取商品信息并写入缓存
     * @param skuIds
     * @return
     */
    Map<String, ProductInfo> getProductInfoBySkuId(List<String> skuIds);

    /**
     * 根据用户地址获取商品信息、到手价、京东价，处理价格展示
     * @param skuIds
     * @param userPin
     * @return
     */
    Map<String, ProductInfo> getProductInfoIncludePrice(List<String> skuIds,String userPin);
    /**
     * 根据用户地址获取商品信息、到手价、京东价，处理价格展示
     * @param skuIds
     * @param userPin
     * @return
     */
    Map<String, ProductInfo> getProductInfoIncludePriceForO2O(List<MainSearchProduct> productInfos, List<String> skuIds, String userPin);
}

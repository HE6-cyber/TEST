package com.jd.newnethp.diag.front.center.service.commodity.impl;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.jd.gms.crs.enums.Language;
import com.jd.gms.crs.enums.ProductBaseFieldEnum;
import com.jd.gms.crs.enums.Site;
import com.jd.gms.crs.enums.Terminal;
import com.jd.gms.crs.model.CrsResult;
import com.jd.gms.crs.request.JdRequestBuilder;
import com.jd.gms.crs.request.Request;
import com.jd.gms.crs.rpc.ProductRpc;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.commodity.CommodityService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;

/**
 * @Author zhangqi1011
 * @Date 2022/8/23 11:00
 * @PackageName:com.jd.newnethp.diag.front.center.service.commodity.impl
 * @ClassName: CommodityServiceImpl
 * @Description:
 * @Version 1.0
 */
@Service
public class CommodityServiceImpl implements CommodityService {

    /**
     * logger 日志
     */
    private static final Logger logger = LoggerFactory.getLogger(CommodityServiceImpl.class);

    /**
     * 商品详情查询接口 组件化
     */
    @Resource
    private ProductRpc productRpc;

    /**
     * duccUtil
     */
    @Resource
    private DuccUtil duccUtil;

    /**
     * 商品缓存
     */
    private static Cache<String, Object> commodityCache = CacheBuilder
            .newBuilder()
            .maximumSize(200)
            .expireAfterWrite(30, TimeUnit.MINUTES)
            .build();

    /**
     * 根据
     *
     * @param skuIds@return 查询商品详情
     */
    @Override
    public Map<Long, Map<String, String>> queryCommodityBaseList(List<String> skuIds) {
        try {
            Object object = commodityCache.get(JsonUtil.toJSONString(skuIds) + "", new Callable<Object>() {
                @Override
                public Object call() {
                    try {
                        //1.设置skuId
                        Set<Long> skuIdSet = new HashSet();
                        for(String skuId : skuIds){
                            skuIdSet.add(Long.valueOf(skuId));
                        }
                        //2.设置查询内容
                        Set<ProductBaseFieldEnum> baseFieldSet = new HashSet();
                        baseFieldSet.add(ProductBaseFieldEnum.VENDER_ID);
                        baseFieldSet.add(ProductBaseFieldEnum.IMAGE_PATH);
                        baseFieldSet.add(ProductBaseFieldEnum.NAME);
                        logger.info("QuickDiagOrderServiceImpl->queryCommodityBaseList,skuIdSet:{},baseFieldSet:{}", skuIdSet, baseFieldSet);
                        //20200117此处注意：新方法新增了三级类目字段，老方法没有（截止至注释的日期，目前只有保健品相关用到了三级类目字段）
                        Map<Long, Map<String, String>> resultMap = querySkuList(new ArrayList<Long>(skuIdSet));
                        logger.info("QuickDiagOrderServiceImpl->queryCommodityBaseList,商品详情结果[{}] new:{}", JsonUtil.toJSONString(skuIdSet), JsonUtil.toJSONString(resultMap));
                        if (resultMap != null) {
                            return resultMap;
                        }
                    } catch (Throwable e) {
                        logger.error("CommodityServiceImpl->call,查询缓存失败!", e);
                    }
                    return null;
                }
            });
            return (Map<Long, Map<String, String>>) object;
        } catch (Throwable e) {
            logger.error("CommodityServiceImpl->queryCommodityBase,查询商品详情异常!", e);
        }
        return null;
    }

    @JProfiler(jKey = "newnethp-diag-patient-center.method.CommodityServiceImpl.querySkus", mState = {JProEnum.TP, JProEnum.FunctionError})
    private Map<Long, Map<String, String>> querySkuList(List<Long> skuIds) {
        logger.info("QuickDiagOrderServiceImpl->querySkuList,skuId:{}", skuIds);
        return this.baseQuerySku(skuIds);
    }

    @JProfiler(jKey = "newnethp-diag-patient-center.method.CommodityServiceImpl.baseQuerySku", mState = {JProEnum.TP, JProEnum.FunctionError})
    private Map<Long, Map<String, String>> baseQuerySku(List<Long> skuIds) {
        logger.info("QuickDiagOrderServiceImpl->baseQuerySku,skuId:{}", JsonUtil.toJSONString(skuIds));
        if(CollectionUtils.isEmpty(skuIds)) {
            return null;
        }
        Set<String> skuIdSet = new HashSet(1);
        for(Long skuId : skuIds){
            skuIdSet.add(String.valueOf(skuId));
        }
        Request<String> request = JdRequestBuilder.newBuilder("health_newnethpfront")
                .skuIds(skuIdSet)
                // 配置申请的站点，申请多个，选择其中之一
                .site(Site.JD_COM)
                // 配置申请的语言，申请多个，选择其中之一
                .language(Language.ZH)
                // 配置申请的终端，申请多个，选择其中之一 不区分端时均按照PC请求
                .terminal(Terminal.PC)
                .build();
        logger.info("QuickDiagOrderServiceImpl->querySku,rpc call productRpc.querySku,request:{}", request);
        CrsResult<String, Map<String, String>> rpcResult = productRpc.querySku(request);
        logger.info("QuickDiagOrderServiceImpl->querySku,rpc call productRpc.querySku,rpc result:{}", JsonUtil.toJSONString(rpcResult));
        if(rpcResult != null && rpcResult.isSuccess()) {
            Map<Long, Map<String, String>> map = new HashMap<>();
            for(Long skuId : skuIds){
                Map<String, String> resultValue = rpcResult.getValue(String.valueOf(skuId));
                if(resultValue != null && !resultValue.isEmpty()) {
                    resultValue.put(ProductBaseFieldEnum.VENDER_ID.getField(), resultValue.get("vender_id"));
                    resultValue.put(ProductBaseFieldEnum.IMAGE_PATH.getField(), resultValue.get("img_dfs_url"));
                    resultValue.put(ProductBaseFieldEnum.NAME.getField(), resultValue.get("sku_name"));
                    resultValue.put(ProductBaseFieldEnum.CATEGORY.getField(),resultValue.get("category_id"));
                    resultValue.put(ProductBaseFieldEnum.CID2.getField(),resultValue.get("category_id2"));
                    resultValue.put(ProductBaseFieldEnum.U_CID.getField(),resultValue.get("category_id1"));
                    //TODO
                    resultValue.remove("vender_id");
                    resultValue.remove("img_dfs_url");
                    resultValue.remove("sku_name");
                    resultValue.remove("category_id");
                    resultValue.remove("category_id2");
                    resultValue.remove("category_id1");
                    map.put(skuId, resultValue);
                }
            }
            return map;
        }
        return null;
    }

}

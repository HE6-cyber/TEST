package com.jd.newnethp.diag.front.center.service.rpc.browsehistory.impl;

import com.jd.browse.history.api.BrowseHistoryApi;
import com.jd.browse.history.dict.BrowseTypeEnum;
import com.jd.browse.history.dict.LanguageEnum;
import com.jd.browse.history.dict.RequestChannel;
import com.jd.browse.history.domain.BaseResult;
import com.jd.browse.history.domain.BrowseHistory;
import com.jd.browse.history.domain.BrowseHistoryQuery;
import com.jd.browse.history.domain.ClientInfo;
import com.jd.gms.crs.enums.Language;
import com.jd.gms.crs.enums.Site;
import com.jd.gms.crs.enums.Terminal;
import com.jd.gms.crs.model.CrsResult;
import com.jd.gms.crs.request.JdRequestBuilder;
import com.jd.gms.crs.request.Request;
import com.jd.gms.crs.rpc.ProductRpc;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.address.AddressInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.domain.MainSearchProduct;
import com.jd.trade.guide.sdk.domain.param.SimpleGuideRequest;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.b2c.export.dto.address.AddressInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;


/**
 * 主站查询用户浏览记录的接口 :https://joyspace.jd.com/pages/mxJP9amR6trs4XtMLGtA
 * @author liuxiaoye9
 * @date 2023/10/18
 */
@Slf4j
@Service
public class BrowseHistoryApiRpcImpl implements BrowseHistoryApiRpc {

    private static final Logger logger = LogUtil.getLogger(BrowseHistoryApiRpcImpl.class);

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 获取商品详情缓存
     */
    public static final String NHD_PRODUCT_DETAIL = "ndpf_product_detail_skuid01_";
    public static final String NHD_PRODUCT_ID_LIST = "ndpf_product_detail_skuid02_";

    /**
     * 浏览历史记录rpc
     */
    @Resource
    private BrowseHistoryApi browseHistoryApi;

    /**
     * 价格实时信息
     */
    @Resource
    private PriceInfoServiceRpc priceInfoServiceRpc;

    /**
     * 商品详情rpc
     */
    @Resource
    private ProductRpc productRpc;

    /**
     * joyThreadPoolTaskExecutor
     */
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    /**
     * jimRedisService
     */
    @Resource
    private JimRedisService jimRedisService;
    @Autowired
    private AddressInfoExportRpc addressInfoExportRpc;
    private static final String SYSTEM_KEY = "health_newnethpfront";
    private static final String VENDER_ID = "vender_id";
    private static final String IS_CAN_USEDQ = "isCanUseDQ";
    private static final String IS_CAN_USEJQ = "isCanUseJQ";
    private static final String CATEGORY_ID = "category_id";
    private static final String CATEGORY_ID4 = "unLimit_cid";
    private static final String CATEGORY_ID1 = "category_id1";
    private static final String CATEGORY_ID2 = "category_id2";
    private static final String IMG_DFS_URL = "img_dfs_url";
    private static final String SKU_NAME = "sku_name";
    private static final String PRODUCT_NAME = "product_name";
    private static final String ITEM_ID = "item_id";
    private static final String SHOP_ID = "shop_id";
    private static final String SPU_ID = "spu_id";
    private static final String IS_GLOBAL_PURCHASE = "isGlobalPurchase";
    private static final String vender_bizid = "vender_bizid";
    private static final String IsSXQJ = "IsSXQJ";
    private static final String msbybt = "msbybt";
    private static final String sku_status = "sku_status";

    /**
     * 根据医生PIN查询用户浏览记录列表
     * @param doctorPin
     * @return 查询到的记录列表
     */
    @Override
    @JProfiler(jKey = "FC-rpc-BrowseHistoryApiRpcImpl.getBrowseHistoryByPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<BrowseHistory> getBrowseHistoryByPin(String doctorPin) {
        try {
            BrowseHistoryQuery query = new BrowseHistoryQuery();
            ClientInfo clientInfo = new ClientInfo();
            clientInfo.setBuid("301");
            clientInfo.setChannel(RequestChannel.APP);
            clientInfo.setSource(FrontConstant.JDOS_APP_NAME);
            clientInfo.setIp(IpUtil.getInet4AddressNoException());
            clientInfo.setLanguage(LanguageEnum.ZH);
            query.setClientInfo(clientInfo);
            query.setPin(doctorPin);
            query.setOnlySkuId(false);
            query.setPage(false);
            query.setTotalCountSwitch(false);
            query.setSiteId("cn_retail_jd");
            query.setBrowseTypeEnum(BrowseTypeEnum.BROWSE_SKU);
            log.info("BrowseHistoryApiRpcImpl->getBrowseHistoryByPin,param={}", JsonUtil.toJSONString(query));
            BaseResult<BrowseHistoryQuery, BrowseHistory> result = browseHistoryApi.getBrowseHistoryByPin(query);
            log.info("BrowseHistoryApiRpcImpl->getBrowseHistoryByPin,result={}", JsonUtil.toJSONString(result));
            if(result != null && Objects.equals(result.getCode(), 1)){
                return result.getList();
            }
        } catch (Exception e) {
            log.error("BrowseHistoryApiRpcImpl->getBrowseHistoryByPin,error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        return null;
    }

    /**
     * 获取商品详情，实时商品名称和图片连接，包含京东价，缓存30分钟
     *
     * @param skuIds skuID集合
     * @return Map key = skuID value 商品详情
     */
    @Override
    @JProfiler(jKey = "FC-rpc-BrowseHistoryApiRpcImpl.getProductInfoBySkuIds")
    public Map<String, ProductInfo> getProductInfoBySkuIds(List<String> skuIds) {
        try {
            if (CollectionUtil.isEmpty(skuIds)) {
                return null;
            }
            //返回结果 收集map
            Map<String, ProductInfo> productInfoMap = new HashMap<>();

            List<String> rpcIds = new ArrayList<>();
            for (String skuId : skuIds) {
                // 读取该skuid是否有缓存过
                String productStr = jimRedisService.get(NHD_PRODUCT_DETAIL+skuId);
                if (StringUtil.isBlank(productStr)) {
                    rpcIds.add(skuId);
                }else{
                    ProductInfo productInfo = JsonUtil.parseObject(productStr, ProductInfo.class);
                    productInfoMap.put(skuId, productInfo);
                }
            }

            //构建参数 10个一组去查询
            List<List<String>> lists = this.splitToPieces(skuIds, 30);
            for (List<String> stringList : lists){
                Set<String> skuIds1 = new HashSet<>();
                skuIds1.addAll(stringList);
                Request<String> request = getStringRequest(skuIds1);
                // 得到商品价格信息集合
                Future<Map<String, String>> priceFuture = threadPoolTaskExecutor.submit(() -> priceInfoServiceRpc.getRealPriceInfo(skuIds1));
                //获取商品详情
                logger.info("BrowseHistoryApiRpcImpl->getProductInfoBySkuIds,request={}", JsonUtil.toJSONString(request));
                Future<CrsResult<String, Map<String, String>>> productInfoFuture = threadPoolTaskExecutor.submit(() -> productRpc.querySku(request));
                Map<String, String> realPriceInfo = priceFuture.get();
                CrsResult<String, Map<String, String>> mapCrsResult = productInfoFuture.get();
                logger.info("BrowseHistoryApiRpcImpl->getProductInfoBySkuIds,mapCrsResult={}", JsonUtil.toJSONString(mapCrsResult));

                if (mapCrsResult != null && mapCrsResult.isSuccess()) {
                    for (String skuId : stringList) {
                        //商品详情map
                        Map<String, String> valueMap = mapCrsResult.getValue(skuId);
                        if (!CollectionUtils.isEmpty(valueMap)) {
                            //商品详情bean
                            ProductInfo productInfo = new ProductInfo();
                            if(StringUtil.isNotBlank(valueMap.get(CATEGORY_ID1))) {
                                productInfo.setCid1(Integer.valueOf(valueMap.get(CATEGORY_ID1)));
                            }
                            if (StringUtil.isNotBlank(valueMap.get(SKU_NAME))) {
                                productInfo.setSkuName(valueMap.get(SKU_NAME));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(IMG_DFS_URL))) {
                                productInfo.setImgDfsUrl(valueMap.get(IMG_DFS_URL));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(CATEGORY_ID2))) {
                                productInfo.setCid2(Integer.valueOf(valueMap.get(CATEGORY_ID2)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(CATEGORY_ID))) {
                                productInfo.setCatid(Integer.valueOf(valueMap.get(CATEGORY_ID)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(VENDER_ID))) {
                                productInfo.setVenderId(Integer.valueOf(NumberUtil.toInt(valueMap.get(VENDER_ID),0)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(vender_bizid))) {
                                productInfo.setVenderBizid(valueMap.get(vender_bizid));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(IsSXQJ))) {
                                productInfo.setSxqj(valueMap.get(IsSXQJ));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(msbybt))) {
                                productInfo.setMsbybt(valueMap.get(msbybt));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(sku_status))) {
                                productInfo.setSkuStatus(Integer.valueOf(valueMap.get(sku_status)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(SPU_ID))) {
                                productInfo.setSpuId(valueMap.get(SPU_ID));
                            }
                            productInfo.setIsGlobalPurchase(NumberUtil.toInt(valueMap.get(IS_GLOBAL_PURCHASE),1));
                            productInfo.setCanUseDQ(NumberUtil.toInt(valueMap.get(IS_CAN_USEDQ),1));
                            productInfo.setCanUseJQ(NumberUtil.toInt(valueMap.get(IS_CAN_USEJQ), 1));

                            //商品实时价格bean
                            String priceResult = realPriceInfo.get(skuId);
                            //Set该商品实时价格值
                            if (StringUtil.isNotBlank(priceResult)) {
                                productInfo.setJdPrice(priceResult);
                            }
                            productInfo.setSkuId(skuId);
                            productInfoMap.put(skuId, productInfo);
                            //储存一份到缓存中
                            jimRedisService.setEx(NHD_PRODUCT_DETAIL+skuId,JsonUtil.toJSONString(productInfo),30, TimeUnit.MINUTES);
                        }
                    }
                }
            }
            logger.info("BrowseHistoryApiRpcImpl -> getProductInfoBySkuIds, 查询商品实时信息, productInfoMap={}", JsonUtil.toJSONString(productInfoMap));
            return productInfoMap;
        } catch (Exception e) {
            logger.error("BrowseHistoryApiRpcImpl -> getProductInfoBySkuIds error, 查询商品实时信息失败", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    /**
     * 获取sku信息，并写入缓存12小时，仅包含3级类目信息和上下架状态
     * @param skuIds
     * @return
     */
    @Override
    @JProfiler(jKey = "FC-rpc-BrowseHistoryApiRpcImpl.getProductIdsBySkuIds")
    public Map<String, ProductInfo> getProductIdsBySkuIds(List<String> skuIds) {
        try {
            //返回结果 收集map
            Map<String, ProductInfo> productInfoMap = new HashMap<>();
            if (CollectionUtil.isEmpty(skuIds)) {
                return productInfoMap;
            }

            //构建参数 10个一组去查询
            List<List<String>> lists = this.splitToPieces(skuIds, 30);
            for (List<String> stringList : lists){
                Set<String> skuIds1 = new HashSet<>();
                skuIds1.addAll(stringList);
                Request<String> request = getStringRequest(skuIds1);
                //获取商品详情
                logger.info("BrowseHistoryApiRpcImpl->getProductIdsBySkuIds,request={}", JsonUtil.toJSONString(request));
                CrsResult<String, Map<String, String>> mapCrsResult = productRpc.querySku(request);
                logger.info("BrowseHistoryApiRpcImpl->getProductIdsBySkuIds,mapCrsResult={}", JsonUtil.toJSONString(mapCrsResult));

                if (mapCrsResult != null && mapCrsResult.isSuccess()) {
                    for (String skuId : stringList) {
                        //商品详情map
                        Map<String, String> valueMap = mapCrsResult.getValue(skuId);
                        if (!CollectionUtils.isEmpty(valueMap)) {
                            //商品详情bean
                            ProductInfo productInfo = new ProductInfo();
                            if(StringUtil.isNotBlank(valueMap.get(CATEGORY_ID1))) {
                                productInfo.setCid1(Integer.valueOf(valueMap.get(CATEGORY_ID1)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(CATEGORY_ID2))) {
                                productInfo.setCid2(Integer.valueOf(valueMap.get(CATEGORY_ID2)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(CATEGORY_ID))) {
                                productInfo.setCatid(Integer.valueOf(valueMap.get(CATEGORY_ID)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(sku_status))) {
                                productInfo.setSkuStatus(Integer.valueOf(valueMap.get(sku_status)));
                            }
                            productInfo.setSkuId(skuId);
                            productInfoMap.put(skuId, productInfo);
                            //储存一份到缓存中
                            jimRedisService.setEx(NHD_PRODUCT_ID_LIST+skuId,JsonUtil.toJSONString(productInfo),12, TimeUnit.HOURS);
                        }
                    }
                }
            }
            logger.info("BrowseHistoryApiRpcImpl -> getProductIdsBySkuIds, 查询商品实时信息, productInfoMap={}", JsonUtil.toJSONString(productInfoMap));
            return productInfoMap;
        } catch (Exception e) {
            logger.error("BrowseHistoryApiRpcImpl -> getProductIdsBySkuIds error, 查询商品实时信息失败", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    /**
     * 获取商品信息，包含详细信息、京东价、到手价，并缓存
     * @param skuIds skuID集合
     * @param pin
     * @return
     */
    @Override
    @JProfiler(jKey = "FC-rpc-BrowseHistoryApiRpcImpl.getProductInfoBySkuIdsPin")
    public Map<String, ProductInfo> getProductInfoBySkuIdsPin(List<String> skuIds, String pin) {
        //返回结果 收集map
        Map<String, ProductInfo> productInfoMap = new LinkedHashMap<>();
        Map<String, ProductInfo> tempProductInfoMap = new HashMap<>();
        try {
            if (CollectionUtil.isEmpty(skuIds)) {
                return null;
            }
            Future<Map<String, BigDecimal>> finalpriceFuture = null;
            if (StringUtil.isNotBlank(pin)){
                finalpriceFuture = threadPoolTaskExecutor.submit(() -> getFinalPriceInfoList(null,skuIds,pin,null));
            }

            // 查询缓存 并收集没有查到的skuID集合
            List<String> rpcIds = new ArrayList<>();
            for (String skuId : skuIds) {
                // 读取该skuid是否有缓存过
                String productStr = jimRedisService.get(NHD_PRODUCT_DETAIL+skuId);
                if (StringUtil.isBlank(productStr)) {
                    rpcIds.add(skuId);
                }else{
                    ProductInfo productInfo = JsonUtil.parseObject(productStr, ProductInfo.class);
                    tempProductInfoMap.put(skuId, productInfo);
                }
            }
            //实时获取sku信息
            Map<String, ProductInfo> productInfoBySkuIds = getProductInfoBySkuIds(rpcIds);
            if (MapUtils.isNotEmpty(productInfoBySkuIds)){
                tempProductInfoMap.putAll(productInfoBySkuIds);
            }
            //按顺序返回
            for (String skuId : skuIds) {
                if (StringUtil.isNotBlank(skuId)){
                    productInfoMap.put(skuId,tempProductInfoMap.get(skuId));
                }
            }
            //补充到手价
            if (finalpriceFuture != null){
                Map<String, BigDecimal> longBigDecimalMap = finalpriceFuture.get();
                if (MapUtils.isNotEmpty(longBigDecimalMap)){
                    for (ProductInfo value : productInfoMap.values()) {
                        BigDecimal fin = longBigDecimalMap.get(value.getSkuId());
                        if (fin != null){
                            value.setFinalPrice(fin.setScale(2,BigDecimal.ROUND_HALF_UP).toString());
                        }
                        String jdPrice = value.getJdPrice();
                        BigDecimal jd = StringUtil.isNotBlank(jdPrice) ? new BigDecimal(jdPrice) : null;
                        //到手价、京东价任何一个为空时，展示另一个价格，隐藏划线价
                        if (StringUtil.isAnyBlank(value.getJdPrice(),value.getFinalPrice())){
                            String s = StringUtil.isBlank(value.getFinalPrice()) ? value.getJdPrice() : value.getFinalPrice();
                            value.setShowPrice(s);
                            value.setLinePrice(null);
                        }else if (jd.compareTo(fin) != 1){
                            //京东价<=到手价 展示京东价，隐藏划线价
                            value.setShowPrice(value.getJdPrice());
                            value.setLinePrice(null);
                        }else {
                            //否则 展示到手价 划线价为京东价
                            value.setShowPrice(value.getFinalPrice());
                            value.setLinePrice(value.getJdPrice());
                        }
                    }
                }
            }

            logger.info("BrowseHistoryApiRpcImpl -> getProductInfoBySkuIdsPin, 查询商品实时信息, productInfoMap={}", JsonUtil.toJSONString(productInfoMap));
        } catch (Exception e) {
            logger.error("BrowseHistoryApiRpcImpl -> getProductInfoBySkuIdsPin error, 查询商品实时信息失败", e);
        }
        return productInfoMap;
    }

    private Map<String, BigDecimal> getFinalPriceInfoList(List<MainSearchProduct> productInfos,List<String> skuIds, String pin, AddressInfoDTO addressInfoDTO) {
       //如果有主站搜索结果,按照主站搜索结果进行价格计算
        if(CollectionUtil.isNotEmpty(productInfos)){
            //取出productInfos里的skuid信息
            List<String> skuIdList = productInfos.stream().map(MainSearchProduct::getSkuid).collect(Collectors.toList());
            //按照原来方式查询
            if (CollectionUtil.isEmpty(skuIdList) || StringUtil.isBlank(pin)){
                return null;
            }
            //默认收货地址取三级地址
            if(Objects.isNull(addressInfoDTO)) {
                addressInfoDTO = getUserAddress(pin);
            }
            Map<String, BigDecimal> result = new HashMap<>();
            List<Long> collect = skuIdList.stream().map(Long::parseLong).collect(Collectors.toList());
            List<List<Long>> lists = this.splitToPieces(collect, 30);
            for (List<Long> list : lists) {
                Set<Long> collect1 = list.stream().collect(Collectors.toSet());
                SimpleGuideRequest simpleGuideRequest = new SimpleGuideRequest();
                simpleGuideRequest.setPin(pin);
                simpleGuideRequest.setSkuIdSet(collect1);
                simpleGuideRequest.setProvinceId(addressInfoDTO.getProvinceId());
                simpleGuideRequest.setCityId(addressInfoDTO.getCityId());
                simpleGuideRequest.setCountryId(addressInfoDTO.getCountyId());
                simpleGuideRequest.setType(2);
                //取productInfos里面的skuid,如果skuid及store_id不为空,构建sukid及store_id的map
                Map<String,String> storeMap = new HashMap<>();
                for (MainSearchProduct productInfo : productInfos) {
                    if (StringUtil.isNotBlank(productInfo.getSkuid()) && StringUtil.isNotBlank(productInfo.getStore_id())){
                        storeMap.put(productInfo.getSkuid(),productInfo.getStore_id());
                    }
                }
                simpleGuideRequest.setStoreMap(storeMap);
                Map<Long, BigDecimal> finalPriceInfoList = priceInfoServiceRpc.getFinalPriceInfoList(simpleGuideRequest);
                if (MapUtils.isNotEmpty(finalPriceInfoList)){
                    for (Map.Entry<Long, BigDecimal> longBigDecimalEntry : finalPriceInfoList.entrySet()) {
                        result.put(longBigDecimalEntry.getKey().toString(),longBigDecimalEntry.getValue());
                    }
                }
            }
            return result;
       }else {
            //按照原来方式查询
            if (CollectionUtil.isEmpty(skuIds) || StringUtil.isBlank(pin)){
                return null;
            }
            //默认收货地址取三级地址
            if(Objects.isNull(addressInfoDTO)) {
                addressInfoDTO = getUserAddress(pin);
            }
            Map<String, BigDecimal> result = new HashMap<>();
            List<Long> collect = skuIds.stream().map(Long::parseLong).collect(Collectors.toList());
            List<List<Long>> lists = this.splitToPieces(collect, 30);
            for (List<Long> list : lists) {
                Set<Long> collect1 = list.stream().collect(Collectors.toSet());
                SimpleGuideRequest simpleGuideRequest = new SimpleGuideRequest();
                simpleGuideRequest.setPin(pin);
                simpleGuideRequest.setSkuIdSet(collect1);
                simpleGuideRequest.setProvinceId(addressInfoDTO.getProvinceId());
                simpleGuideRequest.setCityId(addressInfoDTO.getCityId());
                simpleGuideRequest.setCountryId(addressInfoDTO.getCountyId());
                simpleGuideRequest.setType(2);
                Map<Long, BigDecimal> finalPriceInfoList = priceInfoServiceRpc.getFinalPriceInfoList(simpleGuideRequest);
                if (MapUtils.isNotEmpty(finalPriceInfoList)){
                    for (Map.Entry<Long, BigDecimal> longBigDecimalEntry : finalPriceInfoList.entrySet()) {
                        result.put(longBigDecimalEntry.getKey().toString(),longBigDecimalEntry.getValue());
                    }
                }
            }
            return result;
        }

    }
    @Override
    @JProfiler(jKey = "FC-rpc-BrowseHistoryApiRpcImpl.getProductInfoBySkuId")
    public Map<String, ProductInfo> getProductInfoBySkuId(List<String> skuIds) {
        try {
            if (CollectionUtil.isEmpty(skuIds)) {
                return null;
            }
            //返回结果 收集map
            Map<String, ProductInfo> productInfoMap = new HashMap<>();
            List<String> rpcIds = new ArrayList<>();
            for (String skuId : skuIds) {
                // 读取该skuid是否有缓存过
                String productStr = jimRedisService.get(NHD_PRODUCT_DETAIL+skuId);
                if (StringUtil.isBlank(productStr)) {
                    rpcIds.add(skuId);
                }else{
                    ProductInfo productInfo = JsonUtil.parseObject(productStr, ProductInfo.class);
                    productInfoMap.put(skuId, productInfo);
                }
            }
            //构建参数 10个一组去查询
            List<List<String>> lists = this.splitToPieces(rpcIds, 30);
            for (List<String> stringList : lists){
                Set<String> skuIds1 = new HashSet<>();
                skuIds1.addAll(stringList);
                Request<String> request = getStringRequest(skuIds1);
                //获取商品详情
                logger.info("BrowseHistoryApiRpcImpl->getProductInfoBySkuIds,request={}", JsonUtil.toJSONString(request));
                CrsResult<String, Map<String, String>> mapCrsResult = productRpc.querySku(request);
                logger.info("BrowseHistoryApiRpcImpl->getProductInfoBySkuIds,mapCrsResult={}", JsonUtil.toJSONString(mapCrsResult));
                if (mapCrsResult != null && mapCrsResult.isSuccess()) {
                    for (String skuId : stringList) {
                        //商品详情map
                        Map<String, String> valueMap = mapCrsResult.getValue(skuId);
                        if (!CollectionUtils.isEmpty(valueMap)) {
                            //商品详情bean
                            ProductInfo productInfo = new ProductInfo();
                            if(StringUtil.isNotBlank(valueMap.get(CATEGORY_ID1))) {
                                productInfo.setCid1(Integer.valueOf(valueMap.get(CATEGORY_ID1)));
                            }
                            if (StringUtil.isNotBlank(valueMap.get(SKU_NAME))) {
                                productInfo.setSkuName(valueMap.get(SKU_NAME));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(IMG_DFS_URL))) {
                                productInfo.setImgDfsUrl(valueMap.get(IMG_DFS_URL));
                            }
                            //添加四级类目
                            if(StringUtil.isNotBlank(valueMap.get(CATEGORY_ID4))) {
                                productInfo.setCid4(Integer.valueOf(valueMap.get(CATEGORY_ID4)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(CATEGORY_ID2))) {
                                productInfo.setCid2(Integer.valueOf(valueMap.get(CATEGORY_ID2)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(CATEGORY_ID))) {
                                productInfo.setCatid(Integer.valueOf(valueMap.get(CATEGORY_ID)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(VENDER_ID))) {
                                productInfo.setVenderId(Integer.valueOf(NumberUtil.toInt(valueMap.get(VENDER_ID),0)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(vender_bizid))) {
                                productInfo.setVenderBizid(valueMap.get(vender_bizid));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(IsSXQJ))) {
                                productInfo.setSxqj(valueMap.get(IsSXQJ));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(msbybt))) {
                                productInfo.setMsbybt(valueMap.get(msbybt));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(sku_status))) {
                                productInfo.setSkuStatus(Integer.valueOf(valueMap.get(sku_status)));
                            }
                            if(StringUtil.isNotBlank(valueMap.get(SPU_ID))) {
                                productInfo.setSpuId(valueMap.get(SPU_ID));
                            }
                            productInfo.setIsGlobalPurchase(NumberUtil.toInt(valueMap.get(IS_GLOBAL_PURCHASE),1));
                            productInfo.setCanUseDQ(NumberUtil.toInt(valueMap.get(IS_CAN_USEDQ),1));
                            productInfo.setCanUseJQ(NumberUtil.toInt(valueMap.get(IS_CAN_USEJQ), 1));
                            productInfo.setSkuId(skuId);
                            productInfoMap.put(skuId, productInfo);
                            //储存一份到缓存中
                            jimRedisService.setEx(NHD_PRODUCT_DETAIL+skuId,JsonUtil.toJSONString(productInfo),30, TimeUnit.MINUTES);
                        }
                    }
                }
            }
            logger.info("BrowseHistoryApiRpcImpl -> getProductInfoBySkuIds, 查询商品实时信息, productInfoMap={}", JsonUtil.toJSONString(productInfoMap));
            return productInfoMap;
        } catch (Exception e) {
            logger.error("BrowseHistoryApiRpcImpl -> getProductInfoBySkuId error, 查询商品实时信息失败", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "FC-rpc-BrowseHistoryApiRpcImpl.getProductInfoIncludePrice")
    public Map<String, ProductInfo> getProductInfoIncludePrice(List<String> skuIds,String userPin) {
        logger.info("BrowseHistoryApiRpcImpl -> getProductInfoIncludePrice, skuIds={},pin={}", JsonUtil.toJSONString(skuIds), userPin);
        try {
            if (CollectionUtil.isEmpty(skuIds) || StringUtil.isEmpty(userPin)) {
                return null;
            }
            Map<String, ProductInfo> productInfoResult = new HashMap<>();
            Future<Map<String, ProductInfo>> productInfoFuture = threadPoolTaskExecutor.submit(() -> getProductInfoBySkuId(skuIds));
            AddressInfoDTO userAddress = getUserAddress(userPin);
            String area = userAddress.getProvinceId() + "-" + userAddress.getCityId() + "-" + userAddress.getCountyId() + "-0";
            Future<Map<String, String>> priceFuture = threadPoolTaskExecutor.submit(() -> {
                Map<String, String> skuPrice = new HashMap<>();
                List<List<String>> lists = this.splitToPieces(skuIds, 30);
                for (List<String> ids : lists) {
                    Map<String, String> realPriceInfoByPin = priceInfoServiceRpc.getRealPriceInfoByPin(new HashSet<>(ids), userPin, area);
                    if (MapUtils.isNotEmpty(realPriceInfoByPin)) {
                        skuPrice.putAll(realPriceInfoByPin);
                    }
                }
                return skuPrice;
            });
            Future<Map<String, BigDecimal>> finalPriceFuture = threadPoolTaskExecutor.submit(() -> {
                Map<String, BigDecimal> result = new HashMap<>();
                List<List<String>> lists = this.splitToPieces(skuIds, 30);
                for (List<String> ids : lists) {
                    Map<String, BigDecimal> finalPriceInfoList = getFinalPriceInfoList(null,ids, userPin, userAddress);
                    if (MapUtils.isNotEmpty(finalPriceInfoList)) {
                        result.putAll(finalPriceInfoList);
                    }
                }
                return result;
            });

            Map<String, ProductInfo> productInfoMap = productInfoFuture.get();
            Map<String, String> jdPriceMap = priceFuture.get();
            Map<String, BigDecimal> finalPriceMap = finalPriceFuture.get();
            if (MapUtils.isEmpty(productInfoMap)) {
                return productInfoResult;
            }
            for (String skuId : productInfoMap.keySet()) {
                ProductInfo product = productInfoMap.get(skuId);
                if (MapUtils.isNotEmpty(jdPriceMap) && jdPriceMap.containsKey(skuId)) {
                    product.setJdPrice(jdPriceMap.get(skuId));
                }
                if (MapUtils.isNotEmpty(finalPriceMap) && finalPriceMap.containsKey(skuId)) {
                    product.setFinalPrice(finalPriceMap.get(skuId).setScale(2, BigDecimal.ROUND_HALF_UP).toString());
                }
                BigDecimal jdPrice = StringUtil.isNotBlank(product.getJdPrice()) ? new BigDecimal(product.getJdPrice()) : null;
                //到手价、京东价任何一个为空时，展示另一个价格，隐藏划线价
                if (StringUtil.isAnyBlank(product.getJdPrice(), product.getFinalPrice())) {
                    String s = StringUtil.isBlank(product.getFinalPrice()) ? product.getJdPrice() : product.getFinalPrice();
                    product.setShowPrice(s);
                    product.setLinePrice(null);
                } else if (jdPrice.compareTo(finalPriceMap.get(skuId)) != 1) {
                    //京东价<=到手价 展示京东价，隐藏划线价
                    product.setShowPrice(product.getJdPrice());
                    product.setLinePrice(null);
                } else {
                    //否则 展示到手价 划线价为京东价
                    product.setShowPrice(product.getFinalPrice());
                    product.setLinePrice(product.getJdPrice());
                }
                productInfoResult.put(skuId, productInfoMap.get(skuId));
            }
            logger.info("BrowseHistoryApiRpcImpl -> getProductInfoIncludePrice, 查询商品价格信息, productInfoMap={}", JsonUtil.toJSONString(productInfoMap));
            return productInfoResult;
        } catch (Exception e) {
            logger.error("BrowseHistoryApiRpcImpl -> getProductInfoIncludePrice error, 查询商品价格信息失败", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    public Map<String, ProductInfo> getProductInfoIncludePriceForO2O(List<MainSearchProduct> productInfos, List<String> skuIds, String userPin) {
        logger.info("BrowseHistoryApiRpcImpl -> getProductInfoIncludePriceForO2O, skuIds={},pin={}", JsonUtil.toJSONString(skuIds), userPin);
        try {
            if (CollectionUtil.isEmpty(skuIds) || StringUtil.isEmpty(userPin)) {
                return null;
            }
            Map<String, ProductInfo> productInfoResult = new HashMap<>();
            Future<Map<String, ProductInfo>> productInfoFuture = threadPoolTaskExecutor.submit(() -> getProductInfoBySkuId(skuIds));
            AddressInfoDTO userAddress = getUserAddress(userPin);
            String area = userAddress.getProvinceId() + "-" + userAddress.getCityId() + "-" + userAddress.getCountyId() + "-0";
            Future<Map<String, String>> priceFuture = threadPoolTaskExecutor.submit(() -> {
                Map<String, String> skuPrice = new HashMap<>();
                List<List<String>> lists = this.splitToPieces(skuIds, 30);
                for (List<String> ids : lists) {
                    Map<String, String> realPriceInfoByPin = priceInfoServiceRpc.getRealPriceInfoByPin(new HashSet<>(ids), userPin, area);
                    if (MapUtils.isNotEmpty(realPriceInfoByPin)) {
                        skuPrice.putAll(realPriceInfoByPin);
                    }
                }
                return skuPrice;
            });
            Future<Map<String, BigDecimal>> finalPriceFuture = threadPoolTaskExecutor.submit(() -> {
                Map<String, BigDecimal> result = new HashMap<>();
                List<List<String>> lists = this.splitToPieces(skuIds, 30);
                for (List<String> ids : lists) {
                    Map<String, BigDecimal> finalPriceInfoList = getFinalPriceInfoList(productInfos,ids, userPin, userAddress);
                    if (MapUtils.isNotEmpty(finalPriceInfoList)) {
                        result.putAll(finalPriceInfoList);
                    }
                }
                return result;
            });

            Map<String, ProductInfo> productInfoMap = productInfoFuture.get();
            Map<String, String> jdPriceMap = priceFuture.get();
            Map<String, BigDecimal> finalPriceMap = finalPriceFuture.get();
            if (MapUtils.isEmpty(productInfoMap)) {
                return productInfoResult;
            }
            for (String skuId : productInfoMap.keySet()) {
                ProductInfo product = productInfoMap.get(skuId);
                if (MapUtils.isNotEmpty(jdPriceMap) && jdPriceMap.containsKey(skuId)) {
                    product.setJdPrice(jdPriceMap.get(skuId));
                }
                if (MapUtils.isNotEmpty(finalPriceMap) && finalPriceMap.containsKey(skuId)) {
                    product.setFinalPrice(finalPriceMap.get(skuId).setScale(2, BigDecimal.ROUND_HALF_UP).toString());
                }
                BigDecimal jdPrice = StringUtil.isNotBlank(product.getJdPrice()) ? new BigDecimal(product.getJdPrice()) : null;
                //到手价、京东价任何一个为空时，展示另一个价格，隐藏划线价
                if (StringUtil.isAnyBlank(product.getJdPrice(), product.getFinalPrice())) {
                    String s = StringUtil.isBlank(product.getFinalPrice()) ? product.getJdPrice() : product.getFinalPrice();
                    product.setShowPrice(s);
                    product.setLinePrice(null);
                } else if (jdPrice.compareTo(finalPriceMap.get(skuId)) != 1) {
                    //京东价<=到手价 展示京东价，隐藏划线价
                    product.setShowPrice(product.getJdPrice());
                    product.setLinePrice(null);
                } else {
                    //否则 展示到手价 划线价为京东价
                    product.setShowPrice(product.getFinalPrice());
                    product.setLinePrice(product.getJdPrice());
                }
                //如果如果获取不到的话,用店铺商品价格兜底设置
                if (StringUtil.isBlank(product.getShowPrice()) && CollectionUtil.isNotEmpty(productInfos)) {
                    //取productInfos里同skuid的店铺价格
                    for (MainSearchProduct productInfo : productInfos) {
                        if (skuId.equals(productInfo.getSkuid())) {
                            product.setShowPrice(productInfo.getStore_price());
                            break;
                        }
                    }
                }
                if (StringUtil.isBlank(product.getLinePrice()) && CollectionUtil.isNotEmpty(productInfos)) {
                    //取productInfos里同skuid的店铺价格
                    for (MainSearchProduct productInfo : productInfos) {
                        if (skuId.equals(productInfo.getSkuid())) {
                            product.setLinePrice(productInfo.getStore_price_l());
                            break;
                        }
                    }
                }
                productInfoResult.put(skuId, productInfoMap.get(skuId));
            }
            logger.info("BrowseHistoryApiRpcImpl -> getProductInfoIncludePriceForO2O, 查询商品价格信息, productInfoMap={}", JsonUtil.toJSONString(productInfoMap));
            return productInfoResult;
        } catch (Exception e) {
            logger.error("BrowseHistoryApiRpcImpl -> getProductInfoIncludePriceForO2O error, 查询商品价格信息失败", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    private AddressInfoDTO getUserAddress(String userPin) {
        //默认收货地址取三级地址
        List<AddressInfoDTO> addressInfoDTOS = addressInfoExportRpc.queryAddressList(userPin);
        AddressInfoDTO addressInfoDTO = null;
        if (CollectionUtil.isNotEmpty(addressInfoDTOS)){
            addressInfoDTO = addressInfoDTOS.stream().filter(AddressInfoDTO::isAddressDefault).findFirst().orElse(null);
            if (addressInfoDTO == null){
                //默认地址为空,取第一个地址
                addressInfoDTO = addressInfoDTOS.stream().findFirst().orElse(null);
            }
        }
        if (addressInfoDTO == null){
            //默认三级地址地址 1，2810，51081 北京大兴区北京经济技术开发区
            addressInfoDTO = new AddressInfoDTO();
            addressInfoDTO.setProvinceId(1);
            addressInfoDTO.setCityId(2810);
            addressInfoDTO.setCountyId(51081);
        }
        return addressInfoDTO;
    }

    /**
     * 将size为M的集合以每eachPieceSize为单位分隔成N组
     *
     * @param data          数据
     * @param eachPieceSize 每组的数量
     * @param <T>           泛型
     * @return N个分组
     */
    private <T> List<List<T>> splitToPieces(Collection<T> data, int eachPieceSize) {
        if (CollectionUtils.isEmpty(data)) {
            return new ArrayList<>(0);
        }
        if (eachPieceSize <= 0) {
            throw new IllegalArgumentException("参数错误");
        }
        List<List<T>> result = new ArrayList<>();
        for (int index = 0; index < data.size(); index += eachPieceSize) {
            result.add(data.stream().skip(index).limit(eachPieceSize).collect(Collectors.toList()));
        }
        return result;
    }


    /**
     * 获取商品详情，请求参数
     * @param skuIds  skuID集合
     * @return Request
     */
    private Request<String> getStringRequest(Set<String> skuIds) {
        //构建参数
        return JdRequestBuilder.newBuilder("health_newnethpfront")
                .skuIds(skuIds)
                // 配置申请的站点，申请多个，选择其中之一
                .site(Site.JD_COM)
                // 配置申请的语言，申请多个，选择其中之一
                .language(Language.ZH)
                // 配置申请的终端，申请多个，选择其中之一
                .terminal(Terminal.PC)
                .build();
    }

}

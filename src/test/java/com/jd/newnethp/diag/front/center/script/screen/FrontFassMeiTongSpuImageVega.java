package com.jd.newnethp.diag.front.center.script.screen;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jd.fastjson.JSONObject;
import com.jd.gms.crs.model.Image;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.common.exchange.rpc.ProductQueryRpc;
import com.jd.newnethp.diag.front.center.common.domain.ProductInfo;
import com.jd.newnethp.diag.front.center.service.rpc.browsehistory.BrowseHistoryApiRpc;
import com.jd.newnethp.diag.front.center.service.rpc.product.MapRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.product.MaterialRpcService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @author houkaifan.1
 * @description: 并发测试
 * @date 2025/09/17 16:19
 */

public class FrontFassMeiTongSpuImageVega  extends SingletonScript {

    @Autowired
    private MapRpcService mapRpcService;
    @Autowired
    private MaterialRpcService materialRpcService;
    @Autowired
    private ProductQueryRpc productQueryRpc;
    @Autowired
    private BrowseHistoryApiRpc browseHistoryApiRpc;
    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassMeiTongSpuImageVega-->inter={}", JsonUtil.toJSONString(binding));
        try {
            Object pinObj = binding.getVariable("pin");
            if (Objects.isNull(pinObj)) {
                logger.error("FrontFassMeiTongSpuImageVega pin is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            String userPin = (String) binding.getVariable("pin");

            String skuId = (String) binding.getVariable("skuId");
            if (Objects.isNull(skuId)) {
                logger.error("FrontFassMeiTongSpuImageVega paramObj is null");
                throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
//            String skuId = "100152688389" ;
//            String userPin = "jd_5890bb6f664c6";
            //查询商品通用名和sku名称
            if (StringUtil.isEmpty(skuId)) {
                logger.error("FrontFassMeiTongSpuImageVega -> run | 无skuId");
                return Collections.emptyList();
            }
            Set<String> skuIdSet = new HashSet<>();
            skuIdSet.add(skuId);
            //{\"100019321319\":\"100034113194,100034113196,100034113192,100010284051,100034113212,100019321249,100019321341,100034113250,100034113218,100034113190,100034113216,100034113214,100018207666,100018207662,100018207664,100034113198,100034113122,100034113282,100019321347,100034113246,100034113096,100019321345,100034113124,100034113094,100034113098,100019321253,100034113162,100034113092,100034113128,100034113160,100034113164,100019321291,100019321303,100019321305,100019321295,100034113186,100018207650,100019321279,100034113168,100018207632,100010284043,100018207654,100019321257,100034113206,100019321239,100019321351,100034113076,100034113072,100034113228,100034113112,100034113130,100034113088,100034113258,100019321337,100034113170,100019321333,100034113152,100019321261,100019321265,100034113134,100010328367,100019321319,100034113156,100018207596,100034113178,100018207640,100019321267,100019321269,100034113174,100034113080,100018207646,100034113176,100034113172,100034113232,100018207682,100034113100,100034113236,100034113230,100019321363,100034113264,100034113106,100010328371,100018343526,100034113260,100019321273,100018207638,100019321321,100019321299,100019321275,100034113144,100034113140,100034113146,100019321277,100019321297,100034113188,100019321293,100010284049,100018207630,100018207634,100034113166,100034113184,100018207652,100034113200,100034113240,100034113074,100034113078,100018343568,100034113132,100034113110,100034113086,100019321335,100018207600,100034113302,100019321263,100018207648,100034113154,100034113158,100019321285,100018207598,100019321281\"}
            String skusString = mapRpcService.queryMapInfo(skuIdSet).get(skuId);
            if (StringUtil.isEmpty(skusString)) {
                logger.info("FrontFassMeiTongSpuImageVega -> run | mapRpcService.queryMapInfo返回空，skuId={}", skuId);
                return Collections.emptyList();
            }

            ObjectMapper mapper = new ObjectMapper();
            Map<String, String> map = mapper.readValue(skusString, Map.class);
            String skuIdsStr = map.values().iterator().next(); // 如果只有一个key

            // 解析skuId列表
            List<String> skuIdList = Arrays.stream(skuIdsStr.split(","))
                    .map(String::trim)
                    .filter(StringUtil::isNotEmpty)
                    .collect(Collectors.toList());

            if (skuIdList.isEmpty()) {
                logger.info("FrontFassMeiTongSpuImageVega -> run | skuIdList为空，skuId={}", skuId);
                return Collections.emptyList();
            }
            //查询商详信息
//            Map<String, ProductInfo> productInfoBySkuIds = browseHistoryApiRpc.getProductInfoBySkuId(skuIdList);
//            if (org.apache.commons.collections.MapUtils.isEmpty(productInfoBySkuIds)) {
//                logger.info("FrontFassMeiTongSpuImageVega productInfoBySkuIds is null");
//            }

            // 多线程
            ExecutorService ioExecutorsThread = PfinderContext.executorServiceWrapper(
                    new ThreadPoolExecutor(50, 50 * 2, 0, TimeUnit.SECONDS,
                            new LinkedBlockingQueue<>(), new ThreadPoolExecutor.CallerRunsPolicy()));

            ConcurrentMap<String, List<Image>> tempMap = new ConcurrentHashMap<>();
            ConcurrentMap<String, List<Map<String, String>>> intelligentImageMap = new ConcurrentHashMap<>();
            Phaser pagePhaser = new Phaser();
            try {
                List<List<String>> lists = this.splitToPieces(skuIdList, 30);
                pagePhaser.bulkRegister(lists.size());
                for (List<String> ids : lists) {
                    final List<String> currentIds = ids; // 关键
                    ioExecutorsThread.execute(() -> {
                        try {
                            Map<String, List<Image>> imageMapList = materialRpcService.queryImage(new HashSet<>(currentIds));
                            if (MapUtils.isNotEmpty(imageMapList)) {
                                tempMap.putAll(imageMapList);
                                logger.info("FrontFassMeiTongSpuImageVega imageMapList putAll done for batch: {}", currentIds);
                            }
                        } catch (Exception e) {
                            logger.error("FrontFassMeiTongSpuImageVega run error:", e);
                        } finally {
                            pagePhaser.arriveAndDeregister();
                        }
                    });
                }
                // 等待所有线程执行完毕
                pagePhaser.arriveAndAwaitAdvance();


                // 第二轮
                Phaser intelligentPhaser = new Phaser();
                intelligentPhaser.bulkRegister(lists.size());
                for (List<String> ids : lists) {
                    final List<String> currentIds = ids;
                    ioExecutorsThread.execute(() -> {
                        try {
                            Map<String, List<Map<String, String>>> intelligentImageListMap = materialRpcService.queryIntelligentImage(new HashSet<>(currentIds));
                            if (MapUtils.isNotEmpty(intelligentImageListMap)) {
                                intelligentImageMap.putAll(intelligentImageListMap);
                                logger.info("FrontFassMeiTongSpuImageVega intelligentImageListMap putAll done for batch: {}", currentIds);
                            }
                        } finally {
                            intelligentPhaser.arriveAndDeregister();
                        }
                    });
                }
                intelligentPhaser.arriveAndAwaitAdvance(); // 等待所有queryIntelligentImage完成


            } catch (Exception e) {
                logger.error("FrontFassMeiTongSpuImageVega run error error:", e);
            }



            logger.info("FrontFassMeiTongSpuImageVega tempMap：{}", JSON.toJSONString(tempMap));
            logger.info("FrontFassMeiTongSpuImageVega intelligentImageListMap：{}", JSON.toJSONString(intelligentImageMap));

            // 查color
            Set<String> processedColors = new HashSet<>();
            List<JSONObject> resultList = new ArrayList<>();
            for (String sku : skuIdList) {
                List<Image> images = tempMap.get(sku);
                if (images == null || images.isEmpty()) {
                    logger.info("FrontFassMeiTongSpuImageVega -> run | 查询images为空, skuid={}", sku);
                    continue;
                }

                List<Map<String, String>> intelligentImages = intelligentImageMap.get(sku);
                if (intelligentImages == null || intelligentImages.isEmpty()) {
                    logger.info("FrontFassMeiTongSpuImageVega -> run | 查询intelligentImages为空, skuid={}", sku);
                    continue;
                }

                String color = "";
                color = productQueryRpc.querySkuInfo(sku).getColor();
                if (StringUtil.isEmpty(color)) {
                    logger.info("FrontFassMeiTongSpuImageVega -> run | 查询color为空, skuid={}", sku);
                    continue; // 没color直接跳过
                }
                // 只处理未出现过的color
                if (processedColors.contains(color)) {
                    continue; // 已处理过该 color，跳过
                }
                processedColors.add(color);

                logger.info("FrontFassMeiTongSpuImageVega -> run| images:{}", JSON.toJSONString(images));
                logger.info("FrontFassMeiTongSpuImageVega -> run| intelligentImages:{}", JSON.toJSONString(intelligentImages));
                logger.info("FrontFassMeiTongSpuImageVega -> run| color:{}", JSON.toJSONString(color));
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("skuid", sku);
                jsonObject.put("color", color);
//                jsonObject.put("imgDfsUrl",productInfoBySkuIds.get(sku).getImgDfsUrl());
//                jsonObject.put("finalPrice",productInfoBySkuIds.get(sku).getFinalPrice());
                jsonObject.put("intelligentImage",intelligentImages.get(0).get("imageUrl"));
                // 只保留type为0的第一个图片path
                jsonObject.put("imagesPath",images.stream()
                        .filter(img -> img.getType() != null && img.getType() == 0
                                && img.getIsPrimary() != null && img.getIsPrimary() == 0)
                        .map(Image::getPath)
                        .findFirst()
                        .orElse(null));
                resultList.add(jsonObject);
            }
            logger.info("FrontFassMeiTongSpuImageVega resultList：{}", JSON.toJSONString(resultList));
            return Collections.singletonMap("list", resultList);
        }
        catch (Throwable throwable) {
            logger.error("FrontFassMeiTongSpuImageVega -> run | error", throwable);
        }
        return null;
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
}
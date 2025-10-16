package com.jd.newnethp.diag.front.center.script.screen.materialcomponent;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.coupon.client.domain.*;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.mycoupon.client.param.CouponGeneralParam;
import com.jd.mycoupon.client.param.UserInfo;
import com.jd.mycoupon.client.result.CouponGeneral;
import com.jd.mycoupon.client.result.DiscountInfo;
import com.jd.mycoupon.client.result.DiscountItem;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.activitycoupon.ActivityCouponService;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.rpc.CouponGeneralServiceRpc;
import com.jd.newnethp.diag.front.center.service.screenTool.ScreenItemInfo;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author lihongdou3
 * @description: 构造优惠券
 * @date 2025/4/16 11:27
 */
public class BuildSkuConsultCouponAttachment extends SingletonScript {

    @Resource
    private DuccUtil duccUtil;

    @Autowired
    private CouponGeneralServiceRpc couponGeneralServiceRpc;

    @Autowired
    private ActivityCouponService activityCouponService;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private GrayscaleService grayscaleService;

    @Override
    public Object run(Binding binding) {
        logger.info("BuildSkuConsultCouponAttachment -> run,binding:{}", JSON.toJSONString(binding));
        try {
            ScreenItemInfo screenItemInfo = (ScreenItemInfo) binding.getVariable("screenItemInfo");
            if (Objects.isNull(screenItemInfo)) {
                logger.error("BuildSkuConsultCouponAttachment screenItemInfo is null");
                return null;
            }
            List<String> skuList = (List<String>) binding.getVariable("skuList");
            if (CollectionUtil.isEmpty(skuList)) {
                logger.error("BuildSkuConsultCouponAttachment skuList is null");
                return null;
            }

            if (Objects.equals(170L, screenItemInfo.getScreenItemId())) {
                PageTouchstoneResult coupon_170AbTest = grayscaleService.pageTouchstone(screenItemInfo.getPin(), "JDHNethpPatient_98620", null, false);
                if (Objects.isNull(coupon_170AbTest) || !coupon_170AbTest.getLabel().equals("new")) {
                    return null;
                }
            }

            //如果缓存中有数据,返回缓存中数,todo 根据有效期结束前增加缓存时间
            String cacheKey = getCacheKey(skuList, screenItemInfo);
            if (StringUtil.isNotBlank(jimRedisService.get(cacheKey))) {
                String cacheValue = jimRedisService.get(cacheKey);
                logger.info("BuildSkuConsultCouponAttachment->run->从缓存中获取优惠券信息：{}", cacheValue);
                return JsonUtil.parseObject(cacheValue);
            }

            final String putKey = getOperationCouponPutKey();
            CouponGeneral couponGeneral = null;
            //1.拿去运营配置优惠券
            BatchFindRuleResult batchFindRuleResult = this.validateCoupon(screenItemInfo, putKey);
            if (Objects.nonNull(batchFindRuleResult)) {
                //领取优惠券
                couponGeneral = this.sendCoupon(batchFindRuleResult, screenItemInfo);
            }

            logger.info("BuildSkuConsultCouponAttachment->run,buildCouponMessage,couponGeneral:{}", JsonUtil.toJSONString(couponGeneral));
            //失效的话查询最优优惠券
            if (couponGeneral == null) {
                //2.拿去阿尔法平台最优券,并领取
                JSONObject couponFromAlpha = getCouponFromAlpha(screenItemInfo, skuList);
                //没有的话,返回空
                if (couponFromAlpha == null) {
                    logger.info("BuildSkuConsultCouponAttachment->run->没有查到阿尔法优惠券信息！userPin={}", screenItemInfo.getPin());
                    return null;
                }
                logger.info("BuildSkuConsultCouponAttachment->run->优惠券信息：{}", JSON.toJSONString(couponFromAlpha));

                //设置当日用户领取优惠券缓存
                jimRedisService.setEx(cacheKey, JSON.toJSONString(couponFromAlpha), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
                return couponFromAlpha;
            }

            //3.领取并构造优惠券卡片
            JSONObject jsonObject = genCouponMessage(skuList, couponGeneral, screenItemInfo);
            logger.info("BuildSkuConsultCouponAttachment->run,buildCouponMessage,运营设置优惠券信息:{}", JsonUtil.toJSONString(jsonObject));
            //设置当日用户领取优惠券缓存
            jimRedisService.setEx(getCacheKey(skuList, screenItemInfo), JSON.toJSONString(jsonObject), TimeUtil.getSecondsLeftToSometimeInADay(1, 0), TimeUnit.SECONDS);
            return jsonObject;
        } catch (Exception e) {
            logger.error("BuildSkuConsultCouponAttachment -> run,error:{}", e.getMessage(), e);
        }
        return null;
    }

    private String getOperationCouponPutKey() {
        String putKeyType = "2";
        JSONObject couponPutKeyConfig = duccUtil.getObjectConfig(DuccResource.SCREENTOOL_CONFIG, "coupon_put_key_config", JSONObject.class, new JSONObject());
        JSONObject config = couponPutKeyConfig.getJSONObject(putKeyType);
        if (config == null) {
            logger.info("BuildSkuConsultCouponAttachment->validateCoupon,ducc未获取到配置");
            return null;
        }
        final String putKey = config.getString("putKey");
        if (StringUtil.isBlank(putKey)) {
            return null;
        }
        return putKey;
    }

    /**
     * 从alpha获取设置优惠券信息
     *
     * @param screenItemInfo
     * @param skuList
     * @return
     */
    private JSONObject getCouponFromAlpha(ScreenItemInfo screenItemInfo, List<String> skuList) {
        String userPin = screenItemInfo.getPin();
        Map<String, Object> param = new HashMap<>();
        param.put("pin", userPin);
        param.put("skuIdList", skuList);
        param.put("activityId", "BP-20250106-0001");
        param.put("appKey", "dc337a1f9568497a");
        param.put("clientType", "-1");
        param.put("uuid", "-1");
        param.put("openUUID", "-1");
        param.put("clientIp", IpUtil.getInet4AddressNoException());
        logger.info("BuildSkuConsultCouponAttachment-->getCouponFromAlpha param={}", JsonUtil.toJSONString(param));
        List<Map<String, Object>> alphaCouponList = activityCouponService.getAlphaCoupon(param);

//        String wordExclusion = "[{\"kylinBonusType\":\"SF_DATA_MILL_COUPON\",\"gwc_coupon\":{\"couponStatus\":\"0\",\"couponSource\":\"datamill\",\"batchId\":\"1298254659\",\"couponSourceDetail\":\"100115:1298254659:11:4674821\",\"biinfo\":\"BP-20250106-0001#BP-20250106-0001#null:null:null:null:null#null:null:BP-20250106-0001#ACT-20250106-0001#ACT-20250106-0001#null:null:null:null#null#24#SF_DATA_MILL_COUPON\"},\"batchInfo\":\"[{\\\"activityEndDate\\\":1763308799,\\\"activityKey\\\":\\\"FP_kzyf30a\\\",\\\"activityStartDate\\\":1755273600,\\\"batchId\\\":1298254659,\\\"bizTag\\\":\\\"0\\\",\\\"businessLabel\\\":\\\"0\\\",\\\"couponKind\\\":1,\\\"couponModel\\\":-99,\\\"couponSource\\\":\\\"datamill\\\",\\\"couponSourceDetail\\\":\\\"100115:1298254659:11:4674821\\\",\\\"couponStyle\\\":0,\\\"couponType\\\":1,\\\"discount\\\":10.0,\\\"discountDesc\\\":\\\"\\\",\\\"encryptedKey\\\":\\\"u9pbcao8ufp8odn9b230c76a5b0e71cb\\\",\\\"equityText\\\":\\\"满10.01元减10元\\\",\\\"extMap\\\":{\\\"matchCoupon\\\":\\\"1\\\",\\\"singleSkuCoupon\\\":\\\"0\\\",\\\"msbybt\\\":\\\"0\\\"},\\\"limitStr\\\":\\\"仅可购买京东健康部分商品\\\",\\\"linkUrl\\\":\\\"https://so.m.jd.com/list/couponSearch.action?couponbatch=1298254659&coupon_shopid=0\\\",\\\"modelFlag\\\":\\\"BP-20250106-0001#BP-20250106-0001#null:null:null:null:null#null:null:BP-20250106-0001#ACT-20250106-0001#ACT-20250106-0001#null:null:null:null#null#24#SF_DATA_MILL_COUPON\\\",\\\"plusFlag\\\":\\\"\\\",\\\"quota\\\":10.01,\\\"receiveEncryptedKey\\\":\\\"\\\",\\\"received\\\":\\\"0\\\",\\\"ruleId\\\":\\\"1002893005\\\",\\\"shopId\\\":\\\"0\\\",\\\"tittle\\\":\\\"广义新-苗佳-健康X器械联合满10.01减10-9月6\\\",\\\"urlKey\\\":\\\"u9pbcao8ufp8odn9b230c76a5b0e71cb\\\",\\\"venderId\\\":\\\"0\\\",\\\"ztResultCode\\\":200}]\",\"skuInfo\":\"{\\\"brandId\\\":\\\"241427\\\",\\\"firstCategory\\\":\\\"9192\\\",\\\"jdPrice\\\":\\\"178.0\\\",\\\"mainSkuId\\\":\\\"100003387633\\\",\\\"secondCategory\\\":\\\"9197\\\",\\\"shopId\\\":\\\"1000187605\\\",\\\"skuId\\\":\\\"725442\\\",\\\"thirdCategory\\\":\\\"1508\\\",\\\"venderId\\\":\\\"1000187605\\\"}\",\"skuId\":\"725442\"}]";
//        String wordExclusion = "[{\"kylinBonusType\":\"SF_DATA_MILL_COUPON\",\"gwc_coupon\":{\"couponStatus\":\"0\",\"couponSource\":\"datamill\",\"batchId\":\"1306546593\",\"couponSourceDetail\":\"100115:1306546593:11:4616812\",\"biinfo\":\"BP-20250106-0001#BP-20250106-0001#null:null:null:null:null#null:null:BP-20250106-0001#ACT-20250106-0001#ACT-20250106-0001#null:null:null:null#null#24#SF_DATA_MILL_COUPON\"},\"batchInfo\":\"[{\\\"activityEndDate\\\":1759247999,\\\"activityKey\\\":\\\"FP_lzrswyp\\\",\\\"activityStartDate\\\":1751990400,\\\"batchId\\\":1306546593,\\\"bizTag\\\":\\\"0\\\",\\\"businessLabel\\\":\\\"0\\\",\\\"couponKind\\\":1,\\\"couponModel\\\":-99,\\\"couponSource\\\":\\\"datamill\\\",\\\"couponSourceDetail\\\":\\\"100115:1306546593:11:4616812\\\",\\\"couponStyle\\\":0,\\\"couponType\\\":1,\\\"discount\\\":4.0,\\\"discountDesc\\\":\\\"\\\",\\\"encryptedKey\\\":\\\"ufpac4o3udp3o1n29749b0dadb23db9d\\\",\\\"equityText\\\":\\\"满4.01元减4元\\\",\\\"extMap\\\":{\\\"matchCoupon\\\":\\\"1\\\",\\\"singleSkuCoupon\\\":\\\"0\\\",\\\"msbybt\\\":\\\"0\\\"},\\\"limitStr\\\":\\\"仅可购买京东健康部分商品\\\",\\\"linkUrl\\\":\\\"https://so.m.jd.com/list/couponSearch.action?couponbatch=1306546593&coupon_shopid=0\\\",\\\"modelFlag\\\":\\\"BP-20250106-0001#BP-20250106-0001#null:null:null:null:null#null:null:BP-20250106-0001#ACT-20250106-0001#ACT-20250106-0001#null:null:null:null#null#24#SF_DATA_MILL_COUPON\\\",\\\"plusFlag\\\":\\\"\\\",\\\"quota\\\":4.01,\\\"receiveEncryptedKey\\\":\\\"\\\",\\\"received\\\":\\\"0\\\",\\\"ruleId\\\":\\\"221750990\\\",\\\"shopId\\\":\\\"0\\\",\\\"tittle\\\":\\\"25年新_直发券_全量券_杨洁_Q3健康4.01-1\\\",\\\"urlKey\\\":\\\"ufpac4o3udp3o1n29749b0dadb23db9d\\\",\\\"venderId\\\":\\\"0\\\",\\\"ztResultCode\\\":200}]\",\"skuInfo\":\"{\\\"brandId\\\":\\\"44475\\\",\\\"firstCategory\\\":\\\"9192\\\",\\\"jdPrice\\\":\\\"89.0\\\",\\\"mainSkuId\\\":\\\"100037761934\\\",\\\"secondCategory\\\":\\\"9196\\\",\\\"shopId\\\":\\\"1000012706\\\",\\\"skuId\\\":\\\"588459\\\",\\\"thirdCategory\\\":\\\"14698\\\",\\\"venderId\\\":\\\"1000012706\\\"}\",\"skuId\":\"725442\"}]";
//        String wordExclusion = "[{\"kylinBonusType\":\"SF_DATA_MILL_COUPON\",\"gwc_coupon\":{\"couponStatus\":\"0\",\"couponSource\":\"datamill\",\"batchId\":\"1298254659\",\"couponSourceDetail\":\"100115:1298254659:3:4674801\",\"biinfo\":\"BP-20250106-0001#BP-20250106-0001#null:null:null:null:null#null:null:BP-20250106-0001#ACT-20250106-0001#ACT-20250106-0001#null:null:null:null#null#24#SF_DATA_MILL_COUPON\"},\"batchInfo\":\"[{\\\"activityEndDate\\\":1763308799,\\\"activityKey\\\":\\\"FP_kzyf30a\\\",\\\"activityStartDate\\\":1755273600,\\\"batchId\\\":1298254659,\\\"bizTag\\\":\\\"0\\\",\\\"businessLabel\\\":\\\"0\\\",\\\"couponKind\\\":1,\\\"couponModel\\\":-99,\\\"couponSource\\\":\\\"datamill\\\",\\\"couponSourceDetail\\\":\\\"100115:1298254659:3:4674801\\\",\\\"couponStyle\\\":0,\\\"couponType\\\":1,\\\"discount\\\":10.0,\\\"discountDesc\\\":\\\"\\\",\\\"encryptedKey\\\":\\\"u9pbcao8ufp8odn9b230c76a5b0e71cb\\\",\\\"equityText\\\":\\\"满10.01元减10元\\\",\\\"extMap\\\":{\\\"matchCoupon\\\":\\\"1\\\",\\\"singleSkuCoupon\\\":\\\"0\\\",\\\"msbybt\\\":\\\"0\\\"},\\\"limitStr\\\":\\\"仅可购买京东健康部分商品\\\",\\\"linkUrl\\\":\\\"https://so.m.jd.com/list/couponSearch.action?couponbatch=1298254659&coupon_shopid=0\\\",\\\"modelFlag\\\":\\\"BP-20250106-0001#BP-20250106-0001#null:null:null:null:null#null:null:BP-20250106-0001#ACT-20250106-0001#ACT-20250106-0001#null:null:null:null#null#24#SF_DATA_MILL_COUPON\\\",\\\"plusFlag\\\":\\\"\\\",\\\"quota\\\":10.01,\\\"receiveEncryptedKey\\\":\\\"\\\",\\\"received\\\":\\\"0\\\",\\\"ruleId\\\":\\\"1002893005\\\",\\\"shopId\\\":\\\"0\\\",\\\"tittle\\\":\\\"广义新-苗佳-健康X器械联合满10.01减10-9月6\\\",\\\"urlKey\\\":\\\"u9pbcao8ufp8odn9b230c76a5b0e71cb\\\",\\\"venderId\\\":\\\"0\\\",\\\"ztResultCode\\\":200}]\",\"skuInfo\":\"{\\\"brandId\\\":\\\"44475\\\",\\\"firstCategory\\\":\\\"9192\\\",\\\"jdPrice\\\":\\\"89.0\\\",\\\"mainSkuId\\\":\\\"725442\\\",\\\"secondCategory\\\":\\\"9196\\\",\\\"shopId\\\":\\\"1000012706\\\",\\\"skuId\\\":\\\"725442\\\",\\\"thirdCategory\\\":\\\"14698\\\",\\\"venderId\\\":\\\"1000012706\\\"}\",\"skuId\":\"725442\"}]";
//        List<Map<String, Object>> alphaCouponList = JSON.parseObject(wordExclusion, new TypeReference<List<Map<String, Object>>>() {
//        });
        logger.info("BuildSkuConsultCouponAttachment->getCouponFromAlpha->从阿尔法查到的优惠券为={}", JsonUtil.toJSONString(alphaCouponList));
        if (CollectionUtil.isEmpty(alphaCouponList)) {
            logger.info("BuildSkuConsultCouponAttachment->getCouponResult->没有查到阿尔法优惠券信息！userPin={}, getAlphaCouponParam={}", userPin, JsonUtil.toJSONString(param));
            return null;
        }
        final Map<String, Object> finalCouponInfoMap = alphaCouponList.get(0);
        if (Objects.isNull(finalCouponInfoMap) || Objects.isNull(finalCouponInfoMap.get("batchInfo"))) {
            logger.info("BuildSkuConsultCouponAttachment->getCouponFromAlpha->不存在满足规则的优惠券！userPin={}", userPin);
            return null;
        }
        // 根据最优券规则，取第一个优惠券信息
        Map<String, Object> batchGetCouponResult = null;
        JSONArray alphaCouponArray = JSON.parseArray(finalCouponInfoMap.get("batchInfo").toString());
        if (Objects.nonNull(alphaCouponArray) && Objects.nonNull(alphaCouponArray.get(0))) {
            JSONObject batchInfoJsonObject = (JSONObject) alphaCouponArray.get(0);
            batchGetCouponResult = getReceiveCouponResult(skuList, userPin, batchInfoJsonObject, screenItemInfo);
            if (MapUtils.isEmpty(batchGetCouponResult) || !batchGetCouponResult.containsKey("discount")) {
                logger.info("BuildSkuConsultCouponAttachment->getCouponFromAlpha->构造优惠券信息为空！userPin={}, getAlphaCouponParam={}", userPin, JsonUtil.toJSONString(param));
                return null;
            }
        }

        //领取成功返回卡片信息
        JSONObject card = new JSONObject();
        card.put("msgType", "template2");
        card.put("nativeId", "00010259");
        card.put("templateData", new JSONObject(batchGetCouponResult));
        card.put("screenChatSort", screenItemInfo.getChatIndexByChatBackSource("Robot4ChatVega"));
        logger.info("BuildSkuConsultCouponAttachment->getCouponResult->构造阿尔法优惠券信息为={}", JsonUtil.toJSONString(card));
        return card;
    }

    private Map<String, Object> getReceiveCouponResult(List<String> skuList, String userPin, JSONObject batchInfoJsonObject, ScreenItemInfo screenItemInfo) {
        Map<String, Object> couponResultMap = new HashMap<>();
        BatchBaseGetCouponParam batchBaseGetCouponParam = new BatchBaseGetCouponParam();
        batchBaseGetCouponParam.setRuleId(batchInfoJsonObject.getLong("ruleId"));
        batchBaseGetCouponParam.setEncryptedKey(batchInfoJsonObject.getString("encryptedKey"));
        BatchGetCouponResult batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon2(userPin, Collections.singletonList(batchBaseGetCouponParam));
        if (Objects.nonNull(batchGetCouponResult) && Objects.nonNull(batchGetCouponResult.getBaseResult())
                && 100 == batchGetCouponResult.getBaseResult().getResultCode() && MapUtils.isNotEmpty(batchGetCouponResult.getGetCouponResults())) {
            // 过滤领取成功的单个券信息
            List<CouponInfo> batchCouponInfoList = batchGetCouponResult.getGetCouponResults().values()
                    .stream().filter(couponResult -> (Objects.nonNull(couponResult.getBaseResult())
                            && 999 == couponResult.getBaseResult().getResultCode()
                            && Objects.nonNull(couponResult.getCouponInfoList())))
                    .flatMap(couponResult -> couponResult.getCouponInfoList().stream())
                    .collect(Collectors.toList());
            //模拟数据
//        List<CouponInfo> batchCouponInfoList = new ArrayList<>();
//        CouponInfo couponInfo = new CouponInfo();
//        couponInfo.setBatchId(1111);
//        couponInfo.setCouponId("1111");
//        batchCouponInfoList.add(couponInfo);

            if (CollectionUtil.isNotEmpty(batchCouponInfoList)) {
                // 领取成功记一下缓存，用来判断用户账户下是否有这个券
                logger.info("BuildSkuConsultCouponAttachment->优惠券领取成功！userPin={}", userPin);
                couponResultMap.put("couponStyle", batchInfoJsonObject.get("couponStyle"));
                if (Objects.equals(batchInfoJsonObject.get("couponStyle"), 3)) {
                    if (Objects.nonNull(batchInfoJsonObject.get("discountDesc")) && StringUtil.isNotBlank(batchInfoJsonObject.get("discountDesc").toString())) {
                        Map<String, Object> discountDesc = JsonUtil.parseObject(batchInfoJsonObject.get("discountDesc").toString());
                        if (Objects.nonNull(discountDesc.get("info"))) {
                            List<Map<String, Object>> discountInfo = (List<Map<String, Object>>) discountDesc.get("info");
                            if (CollectionUtil.isNotEmpty(discountInfo) && Objects.nonNull(discountInfo.get(0)) && Objects.nonNull(discountInfo.get(0).get("discount"))) {
                                BigDecimal z = new BigDecimal(discountInfo.get(0).get("discount").toString()).multiply(BigDecimal.valueOf(10)).stripTrailingZeros();
                                couponResultMap.put("discountStr", z + "折");
                                couponResultMap.put("discount", z);
                                if (Objects.nonNull(discountInfo.get(0).get("quota"))) {
                                    couponResultMap.put("discountDesc", "满" + discountInfo.get(0).get("quota") + "元享" + z + "折");
                                }
                                //构造优惠券信息
                                genCommonparam(skuList, batchCouponInfoList, batchInfoJsonObject, couponResultMap, screenItemInfo);

                            }
                        }
                    } else {
                        logger.error("BuildSkuConsultCouponAttachment->getCouponResult->优惠券类型为折扣券，但是没有折扣信息！pin={}, batchInfoJsonObject={}", userPin, JsonUtil.toJSONString(batchInfoJsonObject));
                    }
                } else if (Objects.nonNull(batchInfoJsonObject.get("discount"))) {
                    couponResultMap.put("discountStr", "¥" + batchInfoJsonObject.get("discount"));
                    couponResultMap.put("discount", batchInfoJsonObject.get("discount"));
                    if (Objects.nonNull(batchInfoJsonObject.get("quota"))) {
                        couponResultMap.put("discountDesc", "满" + batchInfoJsonObject.get("quota") + "元减" + batchInfoJsonObject.get("discount") + "元");
                    }
                    //构造优惠券信息
                    genCommonparam(skuList, batchCouponInfoList, batchInfoJsonObject, couponResultMap, screenItemInfo);
                }
                return couponResultMap;
            }
        }
        return couponResultMap;
    }

    /**
     * 构建通用参数
     *
     * @param batchCouponInfoList
     * @param batchInfoJsonObject
     * @param couponResultMap
     * @param screenItemInfo
     */
    private void genCommonparam(List<String> skuList, List<CouponInfo> batchCouponInfoList, JSONObject batchInfoJsonObject, Map<String, Object> couponResultMap, ScreenItemInfo screenItemInfo) {
        //构造剩余参数
        //优惠券有效期
        Instant instant = Instant.ofEpochSecond(batchInfoJsonObject.getLongValue("activityEndDate"));
        LocalDate date = instant.atZone(ZoneId.systemDefault()).toLocalDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy.MM.dd");
        String endDate = date.format(formatter);
        Integer couponStyle = batchInfoJsonObject.getInteger("couponStyle");
        String buttonName = "立即使用";
        if (Objects.equals(170L, screenItemInfo.getScreenItemId())) {
            buttonName = "已领取";
        }
        couponResultMap.put("buttonName", buttonName);
        couponResultMap.put("backGroundImage", "https://img14.360buyimg.com/imagetools/jfs/t1/302549/27/23795/53310/68824acdF05b6f069/5fe88c8f1a021869.png");
        couponResultMap.put("endTime", "有效期至" + endDate);
        couponResultMap.put("couponId", batchCouponInfoList.get(0).getCouponId());
        couponResultMap.put("couponStyle", couponStyle);
        couponResultMap.put("skuId", skuList.get(0));
        couponResultMap.put("jumpType", 2);
    }


    /**
     * 原生跳转url
     */
    public String getNativeJumpUrl(JSONObject couponInfo) {
        try {
            String nativeUrl = "openApp.jdMobile://virtual?params=";
            //naive跳转链接
            StringBuilder jdhNativeWatchUrl = new StringBuilder(nativeUrl);
            Map<String, String> map = new HashMap<>();
            map.put("category", "jump");
            map.put("des", "productList");
            map.put("inlet", "234");
            map.put("from", "couponBatch");
            map.put("couponId", couponInfo.getString("batchId"));
            String maps = JsonUtil.toJSONString(map);
            return jdhNativeWatchUrl.append(maps).toString();
        } catch (Throwable t) {
            return null;
        }
    }


    /*
        获取缓存key
     */
    private static String getCacheKey(List<String> skuList, ScreenItemInfo screenItemInfo) {
        return "BuildSkuConsultCouponAttachment_" + screenItemInfo.getPin() + "_" + skuList.get(0);
    }

    private static JSONObject genCouponMessage(List<String> skuList, CouponGeneral couponGeneral, ScreenItemInfo screenItemInfo) {

        JSONObject cardMsg = new JSONObject();
        cardMsg.put("couponTitle", couponGeneral.getCouponTitle());
        cardMsg.put("backGroundImage", "https://img13.360buyimg.com/imagetools/jfs/t1/304272/10/19628/222351/687dc14bF8071961c/0d8a0b35ba07c192.png");
        cardMsg.put("endTime", "有效期至" + DateUtil.formatDate(couponGeneral.getEndTime(), "yyyy.MM.dd"));
        cardMsg.put("limitStr", couponGeneral.getLimitStr());
        cardMsg.put("couponId", couponGeneral.getCouponId());
        cardMsg.put("skuId", skuList.get(0));
        cardMsg.put("jumpType", 2);


        //1、满减couponStyle=0，取quota(门槛)和discount(优惠金额)——例，满100元减30元
        //2、折扣couponStyle=3，取批次扩展字段，ext_type=19，discountInfo——例，满100享7折，最高减50元
        //3、每满减couponStyle=28，取批次扩展字段，ext_type=54，everyMoneyOff——例，每满100元减20元，最高减60元
        int couponStyle = couponGeneral.getCouponStyle();
        cardMsg.put("couponStyle", couponStyle);

        String discountDesc = null;
        if (0 == couponStyle) {
            discountDesc = "满" + couponGeneral.getQuota().stripTrailingZeros().toPlainString() + "元可用";
            if (couponGeneral.getDiscount() != null) {
                cardMsg.put("discount", couponGeneral.getDiscount().stripTrailingZeros().toPlainString());
            }
        }
        if (3 == couponStyle) {
            Map<String, String> batchExtMap = couponGeneral.getExtInfo();
            DiscountInfo discountInfo = couponGeneral.getDiscountInfo();
            String s = batchExtMap.get("19");
            JSONObject jsonObject = JsonUtil.parseObject(s);
            if (Objects.nonNull(jsonObject)) {
                discountInfo = JsonUtil.parseObject(JsonUtil.toJSONString(jsonObject), DiscountInfo.class);
            }
            if (discountInfo != null) {
                DiscountItem discountItem = discountInfo.getInfo().stream().findFirst().orElse(null);
                if (discountItem != null) {
                    discountDesc = "满" + discountItem.getQuota().stripTrailingZeros().toPlainString() + "元可用";
                    cardMsg.put("discount", discountItem.getDiscount().multiply(new BigDecimal(10)).stripTrailingZeros().toPlainString());
                }
            }
        }
        cardMsg.put("discountDesc", discountDesc);

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("msgType", "template2");
        jsonObject.put("nativeId", "00010259");
        jsonObject.put("templateData", cardMsg);
        return jsonObject;
    }


    /**
     * 校验是否可以发送优惠卷
     *
     * @param screenItemInfo
     * @return
     */
    private BatchFindRuleResult validateCoupon(ScreenItemInfo screenItemInfo, String putKey) {
        if (StringUtil.isBlank(putKey)) {
            return null;
        }
        //获取优惠券活动信息
        BatchFindRuleResult couponRuleBatch = couponGeneralServiceRpc.findCouponRuleBatch(Collections.singletonList(putKey));
        if (couponRuleBatch == null || couponRuleBatch.getFindResultMap() == null || couponRuleBatch.getFindResultMap().isEmpty()) {
            logger.info("BuildSkuConsultCouponAttachment->validateCoupon,未获取到优惠卷活动信息");
            return null;
        }
        FindCouponRuleResult findCouponRuleResult = couponRuleBatch.getFindResultMap().get(putKey);
        if (findCouponRuleResult == null || findCouponRuleResult.getCouponRule() == null) {
            logger.info("BuildSkuConsultCouponAttachment->validateCoupon,未获取到优惠卷");
            return null;
        }
        CouponRule couponRule = findCouponRuleResult.getCouponRule();
        if (CollectionUtil.isEmpty(couponRule.getRuleExts())) {
            logger.info("BuildSkuConsultCouponAttachment->validateCoupon,未获取到优惠卷");
            return null;
        }
        //判断当前优惠价活动是否有效
        boolean effectiveDate = TimeUtil.isEffectiveDate(new Date(), couponRule.getBeginTime(), couponRule.getEndTime());
        if (!effectiveDate) {
            logger.info("BuildSkuConsultCouponAttachment->validateCoupon,优惠卷已过期");
            return null;
        }
        String roleId = couponRule.getRuleExts().get(0).getRoleId();
        //判断该用户是否可以领优惠卷
        Boolean validateGetCoupon = couponGeneralServiceRpc.validateGetCoupon(couponRule.getEncryptedKey(), Long.valueOf(roleId), couponRule.getActiveType(), screenItemInfo.getPin());
        if (!validateGetCoupon) {
            logger.info("BuildSkuConsultCouponAttachment->validateCoupon,已使用优惠卷");
            return null;
        }
        logger.info("BuildSkuConsultCouponAttachment->validateCoupon,优惠卷有效,信息为:{}", JsonUtil.toJSONString(couponRuleBatch));
        return couponRuleBatch;
    }

    /**
     * 推送优惠券
     *
     * @param couponRuleBatch
     * @param screenItemInfo
     * @return
     */
    private CouponGeneral sendCoupon(BatchFindRuleResult couponRuleBatch, ScreenItemInfo screenItemInfo) {
        BatchGetCouponResult batchGetCouponResult = couponGeneralServiceRpc.batchGetCoupon(screenItemInfo.getPin(), couponRuleBatch);
        //发失败，快速结束，不推消息。发成功，推红包卡片
        if (batchGetCouponResult == null || batchGetCouponResult.getBaseResult() == null || 100 != batchGetCouponResult.getBaseResult().getResultCode()) {
            logger.info("BuildSkuConsultCouponAttachment->sendCoupon,发送优惠卷异常");
            return null;
        }
        CouponInfo couponInfo = null;
        Map<String, GetCouponResult> getCouponResults = batchGetCouponResult.getGetCouponResults();
        if (MapUtils.isNotEmpty(getCouponResults)) {
            Collection<GetCouponResult> values = getCouponResults.values();
            if (CollectionUtil.isNotEmpty(values)) {
                for (GetCouponResult value : values) {
                    BaseResult baseResult = value.getBaseResult();
                    if (baseResult != null && 999 == baseResult.getResultCode()) {
                        List<CouponInfo> couponInfoList = value.getCouponInfoList();
                        if (CollectionUtil.isNotEmpty(couponInfoList)) {
                            couponInfo = couponInfoList.stream().findFirst().orElse(null);
                        }
                    }
                }
            }
        }
        if (couponInfo == null) {
            return null;
        }
        String couponId = couponInfo.getCouponId();
        List<CouponGeneral> couponGenerals = null;
        if (StringUtil.isNotBlank(couponId)) {
            // 查询主站券信息里的状态
            CouponGeneralParam couponGeneralParam = new CouponGeneralParam();
            couponGeneralParam.setCouponIdList(Arrays.asList(couponId));
            UserInfo userInfo = new UserInfo();
            userInfo.setPin(screenItemInfo.getPin());
            couponGeneralParam.setUserInfo(userInfo);
            couponGenerals = couponGeneralServiceRpc.getGeneralCouponByCouponId(couponGeneralParam);
        }
        CouponGeneral couponGeneral = null;
        if (CollectionUtil.isNotEmpty(couponGenerals)) {
            couponGeneral = couponGenerals.stream().findFirst().orElse(null);
        }
        return couponGeneral;
    }

}


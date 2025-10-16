package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayHandle;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.AdviceConfigEnumCollection;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.ConfigCardDetail;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.domain.CouponPrice;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.util.AdviceConfigUtil;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.SkuInfoVO;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceCardDTO;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 配置业务聚合
 * @author zhangkai317
 * @date 2022年06月22日
 */
@Component("pageDisplayConfigBusinessAggregationInit")
public class PageDisplayConfigBusinessAggregationInit implements PageDisplayInitData {

    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private PageDisplayHandle pageDisplayHandle;

    /**
     * 灰度接口
     */
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 查询主站sku价格
     */
    @Autowired
    private PriceInfoServiceRpc priceInfoServiceRpc;

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private VegaService vegaService;

    private static final Cache<String, Map<String,String>> cache = CacheBuilder
            .newBuilder()
            .maximumSize(2)
            .expireAfterWrite(2, TimeUnit.HOURS)
            .build();

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        if (!AdviceConfigUtil.checkConfig(pageDisplayContext)) {
            return;
        }
        // 优惠券
        List<CouponPrice> couponPricesList = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_COUPON_PRICE_LIST, List.class);
        Map<Long, CouponPrice> couponPricesMap = Maps.newHashMap();
        Map<String, String> realPriceInfo = Maps.newHashMap();
        if(CollectionUtil.isNotEmpty(couponPricesList)){
            couponPricesMap = couponPricesList.stream().collect(Collectors.toMap(CouponPrice::getSkuId, Function.identity(), (key1, key2) -> key2));
        }else{
            // 当获取不到sku优惠券后的价格时兜底用实时价格
            JSONObject supplementConfig = pageDisplayHandle.getSupplementJsonConfig(PageDisplayConstant.SUPPLEMENT_CONFIG_SUFFIX_NO_DOCTOR);
            List<Long> skuIds = supplementConfig.getObject("skuIds",new TypeReference<List<Long>>(){});
            String json = JSONObject.toJSONString(skuIds);
            Map<String, String> cachePrice = cache.getIfPresent(json);
            if(MapUtils.isNotEmpty(cachePrice)){
                realPriceInfo = cachePrice;
            }else{
                Set<String> skuSet = Sets.newHashSet();
                skuIds.forEach(sku-> skuSet.add(String.valueOf(sku)));
                realPriceInfo = priceInfoServiceRpc.getRealPriceInfo(skuSet);
                cache.put(json,realPriceInfo);
            }
        }
        UserBeneficialDTO userBeneficialDTO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_PLUS_BENEFICIAL,UserBeneficialDTO.class);
        // 配置获取
        AdviceAssociateDTO adviceAssociateDTO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_ADVICE_CONFIG, AdviceAssociateDTO.class);
        // 卡片
        List<AdviceCardDTO> cardList = adviceAssociateDTO.getCardList();
        JSONObject supplementConfig = pageDisplayHandle.getSupplementJsonConfig(PageDisplayConstant.SUPPLEMENT_CONFIG_SUFFIX_NO_DOCTOR);
        List<ConfigCardDetail> configCardDetails = Lists.newArrayList();
        for (int ad = 0;ad<cardList.size();ad++) {
            AdviceCardDTO adviceCardDTO = cardList.get(ad);
            String cardType = "cardType" + adviceCardDTO.getCardType();
            JSONArray cardTypeConfig = supplementConfig.getJSONArray(cardType);
            if (CollectionUtil.isEmpty(cardTypeConfig)) {
                continue;
            }
            ConfigCardDetail configCardDetail = new ConfigCardDetail();
            BeanUtil.copyProperties(adviceCardDTO,configCardDetail);
            configCardDetail.setQueryQuestion(0);
            // 非医卡片在第一个查询猜你想问
            //2025-04-01 产品确认TwoInOneAbScript脚本中的 base,A桶，当非医卡片是第一张卡时不出猜你想问
            //B,C,D等其他桶不受此处queryQuestion的影响，在TwoInOneAbScript脚本中由two_in_one_queryQuestion_ab_switch 开关控制
//            if(ad == 0 && Objects.equals(AdviceConfigEnumCollection.CardTypeEnum.NO_DOCTOR.getType(),adviceCardDTO.getCardType())){
//                configCardDetail.setQueryQuestion(1);
//            }
            // 获取符合条件的sku
            JSONObject realConfig = null;
            for(int i = 0;i<cardTypeConfig.size();i++){
                JSONObject config = cardTypeConfig.getJSONObject(i);
                Boolean result = (Boolean) AviatorEvaluator.execute(config.getString("rule"),pageDisplayContext.getContextParam(), true);
                logger.info("PageDisplayConfigBusinessAggregationInit-->rule:{},result:{}",config.getString("rule"),result);
                if(result){
                    realConfig = config;
                    break;
                }
            }
            // 设置sku券后价
            if(Objects.nonNull(realConfig)){
                Long skuId = realConfig.getLong("skuId");
                configCardDetail.setPrice(new BigDecimal(0));
                if(Objects.nonNull(skuId)) {
                    CouponPrice couponPrice = couponPricesMap.get(skuId);
                    if(Objects.isNull(couponPrice)){
                        String skuPrice = realPriceInfo.get(String.valueOf(skuId));
                        if(StringUtil.isNotBlank(skuPrice)){
                            configCardDetail.setPrice(new BigDecimal(skuPrice));
                        }
                    }else{
                        configCardDetail.setPrice(new BigDecimal(Objects.isNull(couponPrice.getCurrentPrice()) ? Objects.isNull(couponPrice.getJdPrice()) ? "0" :couponPrice.getJdPrice() : couponPrice.getCurrentPrice()));
                    }
                }
                configCardDetail.setInitialPrice(realConfig.getBigDecimal("linePrice"));
            }
            // 设置权益信息
            if(Objects.nonNull(userBeneficialDTO) && !Objects.equals(userBeneficialDTO.getResidueCount(),0)){
                configCardDetail.setBeneficialProvider(userBeneficialDTO.getBeneficialProvider());
                configCardDetail.setBeneficialId(userBeneficialDTO.getBeneficialId());
                configCardDetail.setTotalCount(userBeneficialDTO.getTotalCount());
                configCardDetail.setResidueCount(userBeneficialDTO.getResidueCount());
            }
            configCardDetail.setButtonText(adviceCardDTO.getButtonText());
            configCardDetail.setCardPictureUrl(adviceCardDTO.getCardPictureUrl());
            Map<String, Object> contextParam = pageDisplayContext.getContextParam();
            dealCardExtendData(adviceCardDTO,configCardDetail,contextParam,adviceAssociateDTO);
            String pageFrom = pageDisplayContext.find(PageDisplayConstant.PAGE_FROM,String.class);
            //猜你想问切量
            this.twoInOneAb(pageDisplayContext, adviceAssociateDTO, adviceCardDTO, configCardDetail,pageFrom);
            configCardDetails.add(configCardDetail);

        }
        //重新排序一下，因为在twoInOneAb  也要根据实验进行排序，所有在twoInOneAb 重置了 sort的值
        try {
            configCardDetails.sort(Comparator.comparing(ConfigCardDetail::getSort));
            //如果 配置了三张卡片，则只保留问医生卡、ai角色卡 ，需要把非医卡移除
            if (CollectionUtil.isNotEmpty(configCardDetails) && configCardDetails.size() >= 3){
                ConfigCardDetail configCardDetail = configCardDetails.stream().filter(e -> AdviceConfigEnumCollection.CardTypeEnum.NO_DOCTOR.getType().equals(e.getCardType())).findFirst().orElse(null);
                configCardDetails.remove(configCardDetail);
            }
        } catch (Throwable e) {
            logger.error("PageDisplayConfigBusinessAggregationInit->initData,error");
        }
        appendCareClinic(configCardDetails, pageDisplayContext);
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_CONFIG_CARD_DETAIL,configCardDetails);
    }

    /**
     * 处理卡片扩展字段
     * @param adviceCardDTO 卡片对象
     * @param configCardDetail 配置位卡片详情
     * @param contextParam  参数
     * @param adviceAssociateDTO  活动
     */
    private void dealCardExtendData(AdviceCardDTO adviceCardDTO,ConfigCardDetail configCardDetail,Map<String, Object> contextParam,AdviceAssociateDTO adviceAssociateDTO) {
        if (StringUtil.isNotEmpty(adviceCardDTO.getExtendData())){
            Map map = JsonUtil.parseObject(adviceCardDTO.getExtendData(), new TypeReference<Map>() {
            });
            if (map.containsKey("jumpUrl") && StringUtil.isNotEmpty(map.get("jumpUrl").toString())){
                StringBuilder jumpUrl = new StringBuilder(map.get("jumpUrl").toString());
                // 只有ai卡需要这些额外参数
                if (AdviceConfigEnumCollection.CardTypeEnum.AI_ROLE_CARD.getType().equals(adviceCardDTO.getCardType())){
                    Object pageFrom = contextParam.get("pageFrom");
                    Object hyEntry = contextParam.get("hy_entry");
                    String material = adviceAssociateDTO.getMaterial();
                    // 拼接上游店铺id + 入口固定hyentry pageFrom
                    if (jumpUrl.indexOf("?") > -1){
                        jumpUrl.append("&businessId=").append(material);
                    }else {
                        jumpUrl.append("?businessId=").append(material);
                    }
                    //如果参数中有hy_entry  并且jumpUrl 中不存在hy_entry 则直接用链接上的hy_entry
                    if (Objects.nonNull(hyEntry) && jumpUrl.indexOf("hy_entry") < 0){
                        jumpUrl.append("&hy_entry=").append(hyEntry);
                    }
                    //如果参数中有pageFrom 并且jumpUrl 中不存在pageFrom则直接用链接上的pageFrom
                    if (Objects.nonNull(pageFrom) && jumpUrl.indexOf("pageFrom") < 0){
                        jumpUrl.append("&pageFrom=").append(pageFrom);;
                    }
                    Object cid = contextParam.get("cid");
                    Object cid1 = contextParam.get("cid1");
                    Object cid2 = contextParam.get("cid2");
                    Object shopId = contextParam.get("shopId");
                    Object drugskuIdObject = contextParam.get("drugskuId");
                    if (Objects.nonNull(cid) && jumpUrl.indexOf("cid") < 0){
                        jumpUrl.append("&cid=").append(cid);
                    }
                    if (Objects.nonNull(shopId) && jumpUrl.indexOf("shopId") < 0){
                        jumpUrl.append("&shopId=").append(shopId);
                    }
                    // 下游需要把skuId 换成drugskuId
                    if (Objects.nonNull(drugskuIdObject) && jumpUrl.indexOf("drugskuId") < 0){
                        jumpUrl.append("&drugskuId=").append(drugskuIdObject);
                    }
                    if (Objects.nonNull(cid1) && jumpUrl.indexOf("cid1") < 0){
                        jumpUrl.append("&cid1=").append(cid1);
                    }
                    if (Objects.nonNull(cid2) && jumpUrl.indexOf("cid2") < 0){
                        jumpUrl.append("&cid2=").append(cid2);
                    }
                }
                map.put("jumpUrl",jumpUrl.toString());
            }
            configCardDetail.setExtParam(map);
        }
    }

    /**
     * 二合一试金石切量
     */
    private void twoInOneAb(PageDisplayContext pageDisplayContext, AdviceAssociateDTO adviceAssociateDTO, AdviceCardDTO adviceCardDTO, ConfigCardDetail configCardDetail,String pageFrom){
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("pageDisplayContext", pageDisplayContext);
            param.put("adviceAssociateDTO", adviceAssociateDTO);
            param.put("adviceCardDTO", adviceCardDTO);
            param.put("configCardDetail", configCardDetail);
            param.put("pageFrom",pageFrom);
            vegaService.executeScript("TwoInOneAbScript", param);
        } catch (Throwable e) {
            logger.error("PageDisplayConfigBusinessAggregationInit->twoInOneAb,error", e);
        }
    }

    /**
     * 追加关爱门诊卡片信息
     * @param configCardDetails
     * @param pageDisplayContext
     */
    private void appendCareClinic(List<ConfigCardDetail> configCardDetails, PageDisplayContext pageDisplayContext) {
        try {
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPin(pageDisplayContext.getUserPin());
            pageABTestDTO.setPageName("careClinic");
            //试金石判断走新老页面
            PageTouchstoneResult result = grayscaleService.pageTouchstone(pageABTestDTO);
            logger.info("PageDisplayConfigBusinessAggregationInit -> appendCareClinic, result={}", JSON.toJSONString(result));
            pageDisplayContext.put(PageDisplayConstant.BURIED_STR, result.getBuriedStr());
            if (result.getGrayscaleResultBool()){
                String categoryConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_DISPLAY_SUPPLEMENT_NO_DOCTOR,"");
                if (StringUtil.isBlank(categoryConfig)) {
                    logger.info("PageDisplayConfigBusinessAggregationInit -> appendCareClinic, 配置为空");
                    return;
                }
                JSONObject jsonObject = JsonUtil.parseObject(categoryConfig);
                JSONObject careClinicCardJson = jsonObject.getJSONObject(PageDisplayConstant.CARE_CLINIC);
                if (Objects.isNull(careClinicCardJson)){
                    logger.info("PageDisplayConfigBusinessAggregationInit -> appendCareClinic, 关爱门诊配置 配置为空");
                    return;
                }
                // 三级类目 和卡片配置key
                Map<String/*三级类目*/, Object/*卡片配置中的key*/> cidAndCardKeyConfig = careClinicCardJson.getJSONObject(PageDisplayConstant.CID_AND_CARD_KEY_CONFIG).getInnerMap();
                // 卡片配置
                Map<String, Object> careClinicCard = careClinicCardJson.getJSONObject(PageDisplayConstant.CARE_CLINIC_CARD).getInnerMap();
                if (Objects.isNull(cidAndCardKeyConfig) || Objects.isNull(careClinicCard)){
                    logger.info("PageDisplayConfigBusinessAggregationInit -> appendCareClinic, 关爱门诊配置 类目或者卡片 配置为空");
                    return;
                }

                // 用来判断类目 对应三级
                SkuInfoVO skuInfoVO = pageDisplayContext.find(PageDisplayConstant.CONTEXT_PARAM_SKU_INFO,SkuInfoVO.class);
                // 三级类目
                Integer cid = skuInfoVO.getCid();
                // 获取关爱门诊-卡片配置的key，如果获取不到说明这个类目不支持
                String careClinicCardKey = (String) cidAndCardKeyConfig.get(String.valueOf(cid));
                if (StringUtil.isBlank(careClinicCardKey)){
                    logger.info("PageDisplayConfigBusinessAggregationInit -> appendCareClinic, 类目不支持");
                    return;
                }
                configCardDetails.add(JsonUtil.parseObject(JsonUtil.toJSONString(careClinicCard.get(careClinicCardKey)), ConfigCardDetail.class));
            }
        }catch (Throwable t){
            logger.error("PageDisplayConfigBusinessAggregationInit -> appendCareClinic", t);
        }
    }
}

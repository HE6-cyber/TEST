package com.jd.newnethp.diag.front.center.service.vega.script

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.DateUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.medicine.inventory.export.dto.CouponRightDTO
import com.jd.medicine.inventory.export.param.CouponRightQueryParam
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO
import com.jd.newnethp.diag.front.center.export.dto.coupon.CouponOperationDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponResultDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuCouponDTO
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc
import com.jd.newnethp.diag.front.center.service.rpc.trade.AssetInfoQueryExportRpc
import com.jd.newnethp.trade.center.export.core.dto.asset.AssetInfoDTO
import com.jd.newnethp.trade.center.export.core.param.ExchangedAssetParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.collections.MapUtils
import org.jetbrains.annotations.NotNull
import org.slf4j.Logger
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

import javax.annotation.Resource
import java.math.RoundingMode
/**
 * 提单卡极速计算到手价
 * @author zhangkai317
 * @date 2024年06月27日
 */
class SubmitOrderCardFastDiagCouponPriceServiceScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(SubmitOrderCardFastDiagCouponPriceServiceScript.class);

    @Autowired
    private AssetInfoQueryExportRpc assetInfoQueryExportRpc;

    @Resource
    private DeductionInfoRpc deductionInfoRpc;


    @Override
    Object run(Binding binding) {
        // 取得参数
        DoctorServiceCard doctorServiceCard = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard;
        CardResultDTO cardResultDTO = binding.getVariable("cardResultDTO") as CardResultDTO;
        SkuCouponDTO couponDTO = binding.getVariable("couponDTO") as SkuCouponDTO;

        logger.info("SubmitOrderCardFastDiagCouponPriceServiceScript-run couponDTO:{}",JsonUtil.toJSONString(couponDTO))
        logger.info("SubmitOrderCardFastDiagCouponPriceServiceScript-run doctorServiceCard:{}",JsonUtil.toJSONString(doctorServiceCard))

        BigDecimal originalPrice = couponDTO.getShowSkuInfoDTO().getOriginalPrice()
        BigDecimal discountPrice = Objects.isNull(couponDTO.getShowSkuInfoDTO().getDiscountPrice()) ? BigDecimal.ZERO : couponDTO.getShowSkuInfoDTO().getDiscountPrice()
        BigDecimal extraPrice = Objects.isNull(couponDTO.getShowSkuInfoDTO().getExtraPrice()) ? BigDecimal.ZERO : couponDTO.getShowSkuInfoDTO().getExtraPrice()
        ShowSkuInfoDTO showSkuInfoDTO = couponDTO.getShowSkuInfoDTO()
        CouponResultDTO couponResultDTO = couponDTO.getCouponResultDTO()
        BigDecimal couponDiscount = BigDecimal.ZERO
        if(Objects.nonNull(couponResultDTO)){
            couponDiscount = couponResultDTO.getCouponDiscount()
        }
        Map<String,String> extendData = couponDTO.getShowSkuInfoDTO().getExtendsInfo()
        if (MapUtils.isNotEmpty(extendData)){
            if (extendData.containsKey("multiUseCardServicePackage")){
                Map multiUseCardServicePackage = extendData.get("multiUseCardServicePackage")
                if (multiUseCardServicePackage.containsKey("hasBuyMultiUseCard")
                        && (doctorServiceCard.getScene() == 675
                        || doctorServiceCard.getScene() == 115
                        || doctorServiceCard.getScene() == 476)){
                    return null;
                }
            }
        }
        // 入参sku
        Object paramSkuId = extendData.get("paramSkuId")
        logger.info("SubmitOrderCardFastDiagCouponPriceServiceScript->pin:{},skuId:{}",cardResultDTO.getUserPin(),paramSkuId)
        Map<String, Object> cardExtendInfo = cardResultDTO.getCardExtendInfo()
        if(Objects.isNull(cardExtendInfo)){
            cardExtendInfo = Maps.newHashMap()
        }
        UserBeneficialDTO userBeneficialDTO = cardResultDTO.findContextVal("plusBeneficial", UserBeneficialDTO.class)
        // 115场景的价格处理
        if(Objects.equals(doctorServiceCard.getScene(),115)){
            AssetInfoDTO assetInfo = getAssetInfoDTO(userBeneficialDTO,cardResultDTO,doctorServiceCard)

            BigDecimal price = showSkuInfoDTO.getPrice()
            // 无plus抵扣，只计算优惠券
            if(Objects.isNull(assetInfo)){
                BigDecimal finalPrice = price.subtract(couponDiscount)
                couponDTO.getShowSkuInfoDTO().setPrice(finalPrice)
                couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(couponDiscount)
                couponDTO.getShowSkuInfoDTO().setCouponDiscountType("coupon")
            }else{
                // 有plus抵扣，判断plus抵扣是否大于优惠券抵扣
                Integer compareResult = assetInfo.getAmount().compareTo(couponDiscount)
                if(compareResult >=0){
                    // 大于等于使用plus抵扣
                    couponDTO.getShowSkuInfoDTO().setCouponDiscountType("plus")
                    // 最终价格为原件减plus抵扣价格
                    BigDecimal finalPrice = price.subtract(assetInfo.getAmount())
                    couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(assetInfo.getAmount())
                    // 如果最终价格小于0，最终价格为0元
                    if(finalPrice.compareTo(BigDecimal.ZERO) < 0){
                        couponDTO.getShowSkuInfoDTO().setPrice(BigDecimal.ZERO);
                    }else{
                        couponDTO.getShowSkuInfoDTO().setPrice(finalPrice);
                    }
                }else{
                    // 如果plus抵扣价格小于优惠券，使用优惠券的价格
                    BigDecimal finalPrice = price.subtract(couponDiscount)
                    couponDTO.getShowSkuInfoDTO().setPrice(finalPrice)
                    couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(couponDiscount)
                    couponDTO.getShowSkuInfoDTO().setCouponDiscountType("coupon")
                }
            }

            // 115 plus身份实验
            if(Objects.nonNull(userBeneficialDTO)){
                // 有入参sku不删除
                if(Objects.isNull(paramSkuId)){
                    BigDecimal finPrice = originalPrice.add(extraPrice).subtract(discountPrice).subtract(couponDTO.getShowSkuInfoDTO().getCouponDiscountPrice())
                    couponDTO.getShowSkuInfoDTO().setPrice(finPrice)
                    extendData.put("linePrice",couponDTO.getShowSkuInfoDTO().getOriginalPrice().add(extraPrice).setScale(1, RoundingMode.HALF_UP).toString())
                    extendData.remove("submitOrderFeeFloatWindow")
                }else{
                    extendData.remove("submitOrderFeeFloatWindow")
                    BigDecimal finPrice = originalPrice.add(extraPrice).subtract(discountPrice)
                    couponDTO.getShowSkuInfoDTO().setPrice(finPrice)
                }
            }else{
                //115非plus
                if(Objects.isNull(paramSkuId)){
                    BigDecimal finPrice = originalPrice.add(extraPrice).subtract(discountPrice).subtract(couponDTO.getShowSkuInfoDTO().getCouponDiscountPrice())
                    couponDTO.getShowSkuInfoDTO().setPrice(finPrice)
                    extendData.put("linePrice",couponDTO.getShowSkuInfoDTO().getOriginalPrice().add(extraPrice).setScale(1, RoundingMode.HALF_UP).toString())
                }else{
                    extendData.remove("submitOrderFeeFloatWindow")
                    BigDecimal finPrice = originalPrice.add(extraPrice).subtract(discountPrice)
                    couponDTO.getShowSkuInfoDTO().setPrice(finPrice)
                }
            }

        }else if(Objects.equals(doctorServiceCard.getScene(),114)){
            // 是否有优先于三千的逻辑出现
            Map<Integer, List<CouponRightDTO>> couponMapList = cardResultDTO.findContextVal("activityCouponMapList", Map.class) as Map<Integer, List<CouponRightDTO>>
            List<Integer> activityIdType = doctorServiceCard.getActivityIdType()
            List<CouponRightDTO> activityCouponList = Lists.newArrayList()
            // 找到对应的活动
            if(CollectionUtil.isNotEmpty(activityIdType) && MapUtils.isNotEmpty(couponMapList)){
                for(Integer activityTypeId : activityIdType){
                    if(couponMapList.containsKey(activityTypeId)){
                        activityCouponList.addAll(couponMapList.get(activityTypeId))
                    }

                }

            }
            // 减去优惠券的价格
            BigDecimal finalPrice = originalPrice.subtract(couponDiscount)
            CouponInfoDTO maxCouponActivity = null;
            CouponOperationDTO couponResult = new CouponOperationDTO();
            List<CouponInfoDTO> activityCoupon = getCouponInfoDTOS(activityCouponList,showSkuInfoDTO,showSkuInfoDTO.getScene())
            if (activityCoupon != null){
                couponResult.getAvailableCoupons().addAll(activityCoupon);
            }
            // 获取一个最优价格
            if (CollectionUtil.isNotEmpty(couponResult.getAvailableCoupons())){
                maxCouponActivity = couponResult.getAvailableCoupons().stream()
                        .min(Comparator.comparing(CouponInfoDTO::getEstimateCouponAmount))
                        .orElse(null);
            }
            // 如果有虚拟券，且是最优
            if (Objects.nonNull(maxCouponActivity) && (Objects.isNull(finalPrice) || finalPrice.compareTo(maxCouponActivity.getEstimateCouponAmount()) > 0)){
                BigDecimal bigDecimal = maxCouponActivity.getEstimateCouponAmount();
                couponDTO.getShowSkuInfoDTO().setPrice(bigDecimal)
                couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(maxCouponActivity.getDiscount())
                couponDTO.getShowSkuInfoDTO().setCouponDiscountType("activity")
                // 虚拟券的情况下删除一些三千的逻辑
                showSkuInfoDTO.setExtraPrice(BigDecimal.ZERO)
                showSkuInfoDTO.setDiscountPrice(BigDecimal.ZERO)
                extendData.remove("discountLabelImg")
                extendData.remove("discountLabelDesc")
                extendData.remove("platformServiceFeeUuid")
                extendData.remove("platformDeductionAssetUuid")
                extendData.remove("individualPriceId")
                extendData.remove("platformDiscountChainName")
            }else {
                couponDTO.getShowSkuInfoDTO().setPrice(finalPrice.add(extraPrice).subtract(discountPrice));
                couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(couponDiscount)
                // 如果有中台券
                if(Objects.nonNull(couponResultDTO)){
                    couponDTO.getShowSkuInfoDTO().setCouponDiscountType("coupon")
                }
            }
            // 114身份处理
            if(Objects.nonNull(userBeneficialDTO)){
                extendData.remove("submitOrderFeeFloatWindow")
            }
        }
        if(couponDTO.getShowSkuInfoDTO().getPrice().compareTo(BigDecimal.ZERO) <0){
            couponDTO.getShowSkuInfoDTO().setPrice(BigDecimal.ZERO)
        }
        // 非plus删除隐藏弹窗标记
        if(!Objects.equals("plus",couponDTO.getShowSkuInfoDTO().getCouponDiscountType())){
            couponDTO.getShowSkuInfoDTO().getExtendsInfo().remove("isPlusExchangeHideWindow")
        }
        // 计算最终到手价
        logger.info("SubmitOrderCardFastDiagCouponPriceServiceScript-run result:{}",JsonUtil.toJSONString(couponDTO))
        return null
    }


    private List<CouponInfoDTO> getActivityCoupon(String pin,ShowSkuInfoDTO showSkuInfoDTO,Integer scene) {
        try {
            Integer orderScene= scene;
            List<CouponInfoDTO> availableCoupons = new ArrayList<>();
            availableCouponsAddCouponRightDTO(availableCoupons,pin,showSkuInfoDTO,orderScene);
            return availableCoupons;
        } catch (Exception e) {
            logger.error("SubmitOrderCardFastDiagCouponPriceServiceScript.getActivityCoupon 脚本发生异常，自动降级！！！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassPlusExchangePopupsInfo_error, String.format("查询活动卡片信息脚本异常, pin=%s, logId=%s", pin, MDC.get(SystemConstant.RX_LOGID)));

        }
        return null;
    }

    private void availableCouponsAddCouponRightDTO(List<CouponInfoDTO> availableCoupons, String pin, ShowSkuInfoDTO showSkuInfoDTO, Integer orderScene) {
        CouponRightQueryParam param1 = new CouponRightQueryParam();
        param1.setUserPin(pin);
        param1.setActivityTypeIdList(Lists.newArrayList(102))
        List<CouponRightDTO> couponRightDTOS1 = deductionInfoRpc.queryCouponRights(param1);
        logger.info("SubmitOrderCardFastDiagCouponPriceServiceScript->用户【{}】,couponRightDTOS{}={}",pin,JsonUtil.toJSONString(couponRightDTOS1));
        if (CollectionUtil.isNotEmpty(couponRightDTOS1)){
            List<CouponInfoDTO> availableCoupons1 = getCouponInfoDTOS(couponRightDTOS1, showSkuInfoDTO,orderScene);
            if (CollectionUtil.isNotEmpty(availableCoupons1)){
                availableCoupons.addAll(availableCoupons1);
            }
        }

    }

    private static @NotNull List<CouponInfoDTO> getCouponInfoDTOS(List<CouponRightDTO> couponRightDTOS, ShowSkuInfoDTO showSkuInfoDTO, Integer orderScene) {
        List<CouponInfoDTO> availableCoupons = new ArrayList<CouponInfoDTO>();
        for (CouponRightDTO couponRightDTO : couponRightDTOS) {
            if (StringUtil.isNotBlank(couponRightDTO.getUseBusinessScene())) {
                List<Integer> integers = JsonUtil.parseArray(couponRightDTO.getUseBusinessScene(), Integer.class);
                if (!integers.contains(orderScene)) {
                    continue;
                }
            }

            if (Integer.valueOf(1).equals(couponRightDTO.getCpuponStatus()) && showSkuInfoDTO.getOriginalPrice().compareTo(couponRightDTO.getThresholdAmount()) >= 0
                    && DateUtil.compareDate(couponRightDTO.getCouponBeginTime(),new Date()) < 1
                    && DateUtil.compareDate(couponRightDTO.getCouponEndTime(),new Date()) > -1) {
                CouponInfoDTO couponInfo = new CouponInfoDTO();
                couponInfo.setId(UUID.randomUUID().toString());
                couponInfo.setActivityId(couponRightDTO.getActivityId());
                couponInfo.setCouponId(couponRightDTO.getCouponId());
                couponInfo.setQuota(couponRightDTO.getThresholdAmount());
                //                couponInfo.setPlusTimes(1);
                couponInfo.setDiscount(couponRightDTO.getDiscountAmount());
                couponInfo.setCouponFrontType(2);
                couponInfo.setEstimateCouponAmount(showSkuInfoDTO.getOriginalPrice().subtract(couponInfo.getDiscount()));
                // getCouponFormType是2时是直减
                if(Objects.equals(couponRightDTO.getCouponFormType(),2)){
                    couponInfo.setEstimateCouponAmount(couponRightDTO.getDirectReductionAmount());
                    couponInfo.setDiscount(showSkuInfoDTO.getOriginalPrice().subtract(couponRightDTO.getDirectReductionAmount()));
                }
                couponInfo.setCardTitle(couponRightDTO.getCouponTypeName());
                //              couponInfo.setCardDesc("需扣减1次PLUS专享问诊权益");
                couponInfo.setEndTime(couponRightDTO.getCouponEndTime());
                couponInfo.setEndTimeString(DateUtil.formatDate(couponRightDTO.getCouponEndTime(),"yyyy年MM月dd日"));
                couponInfo.setCardSecondDesc("不可与其他优惠券叠加使用");
                couponInfo.setDiscountPlatformAmount(couponRightDTO.getDiscountAmount());
//                if (Integer.valueOf(95).equals(activityTypeId)){
//                    couponInfo.setDiscountPlatformAmount(null);
//                    couponInfo.setDiscountDoctorAmount(couponRightDTO.getDiscountAmount());
//                }
                availableCoupons.add(couponInfo);
            }
        }
        return availableCoupons;
    }

    private AssetInfoDTO getAssetInfoDTO(UserBeneficialDTO userBeneficialDTO,CardResultDTO cardResultDTO,DoctorServiceCard doctorServiceCard){
        if(Objects.isNull(userBeneficialDTO)){
            return null
        }
        AssetInfoDTO assetInfo = new AssetInfoDTO();
        ExchangedAssetParam exchangedAssetParam = new ExchangedAssetParam();
        try {
            exchangedAssetParam.setAssetProvider("JDH");
            exchangedAssetParam.setUserPin(cardResultDTO.getUserPin());
            exchangedAssetParam.setAssetType(10001);
            exchangedAssetParam.setBusinessScene(doctorServiceCard.getScene());
            Map<String, Object> extFieldMap = Maps.newHashMapWithExpectedSize(16);
            extFieldMap.put("beneficialId", userBeneficialDTO.getBeneficialId());
            exchangedAssetParam.setExtFieldMap(extFieldMap);
            assetInfo = assetInfoQueryExportRpc.queryExchangedAsset("FrontFassQueryPlusExchangeCardInfo", exchangedAssetParam);
            return assetInfo
        } catch (Exception e) {
            logger.error("SubmitOrderCardFastDiagCouponPriceServiceScript assetInfoQueryExportRpc.queryExchangedAsset发生异常自动降级！exchangedAssetParam={}", JsonUtil.toJSONString(exchangedAssetParam), e);
        }
        if (Objects.isNull(assetInfo) || Objects.isNull(assetInfo.getAmount())) {
            logger.error("SubmitOrderCardFastDiagCouponPriceServiceScript->用户【{}】获取兑换虚拟资产信息失败！exchangedAssetParam={}", pin, JsonUtil.toJSONString(exchangedAssetParam));
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryPlusExchangeCardInfo_error,
                    String.format("兑换卡片信息获取兑换虚拟资产信息失败！ pin=%s, logId=%s, exchangedAssetParam={}",
                            cardResultDTO.getUserPin(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(exchangedAssetParam)));
            return null;
        }
        return assetInfo
    }
}

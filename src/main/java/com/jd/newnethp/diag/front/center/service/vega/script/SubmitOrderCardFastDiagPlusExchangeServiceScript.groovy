package com.jd.newnethp.diag.front.center.service.vega.script

import com.google.common.collect.Maps
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponResultDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuCouponDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.rpc.trade.AssetInfoQueryExportRpc
import com.jd.newnethp.trade.center.export.core.dto.asset.AssetInfoDTO
import com.jd.newnethp.trade.center.export.core.param.ExchangedAssetParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.apache.commons.collections.MapUtils
import org.slf4j.Logger
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

import java.math.RoundingMode

/**
 * 提单卡极速计算到手价
 * @author zhangkai317
 * @date 2024年06月27日
 */
class SubmitOrderCardFastDiagPlusExchangeServiceScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(SubmitOrderCardFastDiagPlusExchangeServiceScript.class);

    @Autowired
    private AssetInfoQueryExportRpc assetInfoQueryExportRpc;

    @Override
    Object run(Binding binding) {
        // 取得参数
        DoctorServiceCard doctorServiceCard = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard;
        CardResultDTO cardResultDTO = binding.getVariable("cardResultDTO") as CardResultDTO;
        SkuCouponDTO couponDTO = binding.getVariable("couponDTO") as SkuCouponDTO;
        BigDecimal originalPrice = couponDTO.getShowSkuInfoDTO().getOriginalPrice()
        ShowSkuInfoDTO showSkuInfoDTO = couponDTO.getShowSkuInfoDTO()
        CouponResultDTO couponResultDTO = couponDTO.getCouponResultDTO()
        BigDecimal couponDiscount = BigDecimal.ZERO
        if(Objects.nonNull(couponResultDTO)){
            couponDiscount = couponResultDTO.getCouponDiscount()
        }
        Map<String,String> extendData = couponDTO.getShowSkuInfoDTO().getExtendsInfo()
        SubmitOrderCardParam param = cardResultDTO.findContextVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class)
        logger.info("SubmitOrderCardFastDiagPlusExchangeServiceScript->param:{}",JsonUtil.toJSONString(param))
        logger.info("SubmitOrderCardFastDiagPlusExchangeServiceScript->doctorServiceCard:{}",JsonUtil.toJSONString(doctorServiceCard))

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
        Object paramSkuId = param.getSkuId()
        // 入参sku
        logger.info("SubmitOrderCardFastDiagPlusExchangeServiceScript->pin:{},skuId:{}",cardResultDTO.getUserPin(),paramSkuId)
        UserBeneficialDTO userBeneficialDTO = cardResultDTO.findContextVal("plusBeneficial", UserBeneficialDTO.class)
        // 加价购场景的价格处理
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

        if(Objects.isNull(paramSkuId)){
            BigDecimal finPrice = originalPrice.subtract(couponDTO.getShowSkuInfoDTO().getCouponDiscountPrice())
            couponDTO.getShowSkuInfoDTO().setPrice(finPrice)
            if(finPrice.compareTo(couponDTO.getShowSkuInfoDTO().getOriginalPrice()) == -1){
                extendData.put("linePrice",couponDTO.getShowSkuInfoDTO().getOriginalPrice().setScale(1, RoundingMode.HALF_UP).toString())
            }
        }else{
            couponDTO.getShowSkuInfoDTO().setPrice(originalPrice)
        }

        if(couponDTO.getShowSkuInfoDTO().getPrice().compareTo(BigDecimal.ZERO) <0){
            couponDTO.getShowSkuInfoDTO().setPrice(BigDecimal.ZERO)
        }
        // 非plus删除隐藏弹窗标记
        if(!Objects.equals("plus",couponDTO.getShowSkuInfoDTO().getCouponDiscountType())){
            couponDTO.getShowSkuInfoDTO().getExtendsInfo().remove("isPlusExchangeHideWindow")
        }
        // 计算最终到手价
        logger.info("SubmitOrderCardFastDiagPlusExchangeServiceScript-run result:{}",JsonUtil.toJSONString(couponDTO))
        return null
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
            logger.error("SubmitOrderCardFastDiagPlusExchangeServiceScript assetInfoQueryExportRpc.queryExchangedAsset发生异常自动降级！exchangedAssetParam={}", JsonUtil.toJSONString(exchangedAssetParam), e);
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

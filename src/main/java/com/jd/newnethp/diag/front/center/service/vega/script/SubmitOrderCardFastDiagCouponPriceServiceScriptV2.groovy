package com.jd.newnethp.diag.front.center.service.vega.script

import com.google.common.collect.Maps
import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponResultDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuCouponDTO
import com.jd.newnethp.diag.front.center.service.rpc.trade.AssetInfoQueryExportRpc
import com.jd.newnethp.trade.center.export.core.dto.asset.AssetInfoDTO
import com.jd.newnethp.trade.center.export.core.param.ExchangedAssetParam
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired

/**
 * 提单卡极速计算到手价
 * @author zhangkai317
 * @date 2024年06月27日
 */
class SubmitOrderCardFastDiagCouponPriceServiceScriptV2 extends SingletonScript{

    @Autowired
    private AssetInfoQueryExportRpc assetInfoQueryExportRpc;

    @Override
    Object run(Binding binding) {
        // 取得参数
        DoctorServiceCard doctorServiceCard = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard;
        CardResultDTO cardResultDTO = binding.getVariable("cardResultDTO") as CardResultDTO;
        SkuCouponDTO couponDTO = binding.getVariable("couponDTO") as SkuCouponDTO;
        logger.info("SubmitOrderCardFastDiagCouponPriceServiceScript-run param:{}",JsonUtil.toJSONString(couponDTO))
        UserBeneficialDTO userBeneficialDTO = cardResultDTO.findContextVal("plusBeneficial", UserBeneficialDTO.class)
        AssetInfoDTO assetInfo = getAssetInfoDTO(userBeneficialDTO,cardResultDTO,doctorServiceCard)
        ShowSkuInfoDTO showSkuInfoDTO = couponDTO.getShowSkuInfoDTO()
        CouponResultDTO couponResultDTO = couponDTO.getCouponResultDTO()
        BigDecimal couponDiscount = BigDecimal.ZERO
        if(Objects.nonNull(couponDiscount)){
            couponDiscount = couponResultDTO.getCouponDiscount()
        }
        BigDecimal price = showSkuInfoDTO.getPrice()
        // 无plus抵扣，只计算优惠券
        if(Objects.isNull(assetInfo)){
            BigDecimal finalPrice = price.subtract(couponDiscount)
            couponDTO.getShowSkuInfoDTO().setPrice(finalPrice)
            couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(couponDiscount)
            couponDTO.getShowSkuInfoDTO().setCouponDiscountType("coupon")
        }else{

            Integer compareResult = assetInfo.getAmount().compareTo(couponDiscount)
            if(compareResult >=0){
                couponDTO.getShowSkuInfoDTO().setCouponDiscountType("plus")
                BigDecimal finalPrice = price.subtract(assetInfo.getAmount())
                couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(assetInfo.getAmount())
                if(finalPrice.compareTo(BigDecimal.ZERO) < 0){
                    couponDTO.getShowSkuInfoDTO().setPrice(BigDecimal.ZERO);
                }else{
                    couponDTO.getShowSkuInfoDTO().setPrice(finalPrice);
                }
            }else{
                BigDecimal finalPrice = price.subtract(couponDiscount)
                couponDTO.getShowSkuInfoDTO().setPrice(finalPrice)
                couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(couponDiscount)
                couponDTO.getShowSkuInfoDTO().setCouponDiscountType("coupon")
            }
        }
        logger.info("SubmitOrderCardFastDiagCouponPriceServiceScript-run result:{}",JsonUtil.toJSONString(couponDTO))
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

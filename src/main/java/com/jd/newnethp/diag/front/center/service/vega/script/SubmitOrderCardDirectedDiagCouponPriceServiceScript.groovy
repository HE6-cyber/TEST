package com.jd.newnethp.diag.front.center.service.vega.script

import com.jd.medicine.base.common.constant.SystemConstant
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.DateUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.medicine.inventory.export.dto.CouponRightDTO
import com.jd.medicine.inventory.export.param.CouponRightQueryParam
import com.jd.newnethp.diag.common.exchange.rpc.DoctorInfoSearchRpc
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant
import com.jd.newnethp.diag.front.center.common.domain.CardResultDTO
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO
import com.jd.newnethp.diag.front.center.export.dto.coupon.CouponOperationDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.CouponResultDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ShowSkuInfoDTO
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuCouponDTO
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.ump.profiler.proxy.Profiler
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam
import org.jetbrains.annotations.NotNull
import org.slf4j.Logger
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired
/**
 * 提单卡定向计算到手价
 * @author zhangkai317
 * @date 2024年06月27日
 */
class SubmitOrderCardDirectedDiagCouponPriceServiceScript extends SingletonScript{
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(SubmitOrderCardDirectedDiagCouponPriceServiceScript.class);
    @Autowired
    private DoctorInfoSearchRpc doctorInfoSearchRpc;

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    @Override
    Object run(Binding binding) {
        logger.info("SubmitOrderCardDirectedDiagCouponPriceServiceScript-run binding:{}",JsonUtil.toJSONString(binding))
        // 取得参数
        DoctorServiceCard doctorServiceCard = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard;
        CardResultDTO cardResultDTO = binding.getVariable("cardResultDTO") as CardResultDTO;
        SkuCouponDTO couponDTO = binding.getVariable("couponDTO") as SkuCouponDTO;

        CouponInfoDTO maxCouponActivity = null;
        CouponOperationDTO couponResult = new CouponOperationDTO();
        ShowSkuInfoDTO showSkuInfoDTO = couponDTO.getShowSkuInfoDTO()
        List<CouponInfoDTO> activityCoupon = getActivityCoupon(binding, cardResultDTO.getUserPin(), showSkuInfoDTO.getSkuId(),showSkuInfoDTO.getScene());
        if (activityCoupon != null){
            couponResult.getAvailableCoupons().addAll(activityCoupon);
        }
        if (CollectionUtil.isNotEmpty(couponResult.getAvailableCoupons())){
            maxCouponActivity = couponResult.getAvailableCoupons().stream()
                    .min(Comparator.comparing(CouponInfoDTO::getEstimateCouponAmount))
                    .orElse(null);
        }
        CouponResultDTO couponResultDTO = couponDTO.getCouponResultDTO()
        if(Objects.isNull(couponResultDTO) && Objects.isNull(maxCouponActivity)){
            return null
        }
        BigDecimal couponDisCount = null;
        BigDecimal finalPrice = showSkuInfoDTO.getPrice();
        if (Objects.nonNull(couponResultDTO)){
            BigDecimal price = showSkuInfoDTO.getPrice()
            couponDisCount = couponResultDTO.getCouponDiscount()
            // 无plus抵扣，只计算优惠券
            finalPrice = price.subtract(couponDisCount)
        }
        if (Objects.nonNull(maxCouponActivity) && (Objects.isNull(finalPrice) || finalPrice.compareTo(maxCouponActivity.getEstimateCouponAmount()) > 0)){
            BigDecimal bigDecimal = maxCouponActivity.getEstimateCouponAmount();
            BigDecimal extraPrice =couponDTO.getShowSkuInfoDTO().getExtraPrice() == null ? BigDecimal.ZERO : couponDTO.getShowSkuInfoDTO().getExtraPrice();
            BigDecimal discountPrice =couponDTO.getShowSkuInfoDTO().getDiscountPrice() == null ? BigDecimal.ZERO : couponDTO.getShowSkuInfoDTO().getDiscountPrice();
            couponDTO.getShowSkuInfoDTO().setPrice(bigDecimal.add(extraPrice).subtract(discountPrice));
            couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(maxCouponActivity.getDiscount())
            couponDTO.getShowSkuInfoDTO().setCouponDiscountType("activity")
        }else if(!Objects.isNull(finalPrice) && finalPrice.compareTo(BigDecimal.ZERO) < 0){
            couponDTO.getShowSkuInfoDTO().setPrice(BigDecimal.ZERO);
            couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(couponDisCount)
            couponDTO.getShowSkuInfoDTO().setCouponDiscountType("coupon")
        }else if (!Objects.isNull(finalPrice)){
            couponDTO.getShowSkuInfoDTO().setPrice(finalPrice);
            couponDTO.getShowSkuInfoDTO().setCouponDiscountPrice(couponDisCount)
            couponDTO.getShowSkuInfoDTO().setCouponDiscountType("coupon")
        }

        logger.info("SubmitOrderCardDirectedDiagCouponPriceServiceScript-run result:{}", JsonUtil.toJSONString(couponDTO))
        return null
    }


    private List<CouponInfoDTO> getActivityCoupon(Binding binding, String pin, Long skuId,Integer scene) {
        try {
            Integer orderScene= scene;
            DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
            clientParam.setTenantId(Objects.isNull(binding.getVariable("tenantId")) ? "JD8888" : binding.getVariable("tenantId").toString());
            clientParam.setSkuId(skuId);
            DoctorServiceInfoClientDTO doctorServiceInfo = doctorInfoSearchRpc.queryDoctorServiceBySkuId(clientParam);
            if (Objects.isNull(doctorServiceInfo) || !Objects.equals(doctorServiceInfo.getOnSellStatus(), 8)) {
                logger.info("FrontFassQueryPlusExchangeCardInfo->用户【{}】要使用plus兑换的服务【{}】下架了！", pin, skuId);
                return null;
            }
            List<CouponInfoDTO> availableCoupons = new ArrayList<>();
            availableCouponsAddCouponRightDTO(availableCoupons, 95,pin,doctorServiceInfo,orderScene);
            availableCouponsAddCouponRightDTO(availableCoupons, 96,pin,doctorServiceInfo,orderScene);
            availableCouponsAddCouponRightDTO(availableCoupons, 99,pin,doctorServiceInfo,orderScene);
            return availableCoupons;
        } catch (Exception e) {
            logger.error("FrontFassQueryPlusExchangeCardInfo.getActivityCoupon 脚本发生异常，自动降级！！！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassPlusExchangePopupsInfo_error, String.format("查询活动卡片信息脚本异常, pin=%s, logId=%s", binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));

        }
        return null;
    }

    private void availableCouponsAddCouponRightDTO(List<CouponInfoDTO> availableCoupons, int activityTypeId, String pin, DoctorServiceInfoClientDTO doctorServiceInfo, Integer orderScene) {
        CouponRightQueryParam param1 = new CouponRightQueryParam();
        param1.setUserPin(pin);
        param1.setActivityTypeId(activityTypeId);
        if (!Integer.valueOf(99).equals(activityTypeId)){
            param1.setRelationId(doctorServiceInfo.getDoctorId());
        }
        List<CouponRightDTO> couponRightDTOS1 = deductionInfoRpc.queryCouponRights(param1);
        logger.info("FrontFassQueryPlusExchangeCardInfo->用户【{}】,couponRightDTOS{}={}",pin,activityTypeId,JsonUtil.toJSONString(couponRightDTOS1));
        if (CollectionUtil.isNotEmpty(couponRightDTOS1)){
            List<CouponInfoDTO> availableCoupons1 = getCouponInfoDTOS(couponRightDTOS1, doctorServiceInfo,orderScene,activityTypeId);
            if (CollectionUtil.isNotEmpty(availableCoupons1)){
                availableCoupons.addAll(availableCoupons1);
            }
        }

    }

    private static @NotNull List<CouponInfoDTO> getCouponInfoDTOS(List<CouponRightDTO> couponRightDTOS, DoctorServiceInfoClientDTO doctorServiceInfo, Integer orderScene, Integer activityTypeId) {
        List<CouponInfoDTO> availableCoupons = new ArrayList<CouponInfoDTO>();
        for (CouponRightDTO couponRightDTO : couponRightDTOS) {
            if (StringUtil.isNotBlank(couponRightDTO.getUseBusinessScene())) {
                List<Integer> integers = JsonUtil.parseArray(couponRightDTO.getUseBusinessScene(), Integer.class);
                if (!integers.contains(orderScene)) {
                    continue;
                }
            }

            if (Integer.valueOf(1).equals(couponRightDTO.getCpuponStatus()) && doctorServiceInfo.getCurrentPrice().compareTo(couponRightDTO.getThresholdAmount()) >= 0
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
                couponInfo.setEstimateCouponAmount(doctorServiceInfo.getCurrentPrice().subtract(couponInfo.getDiscount()));
                couponInfo.setCardTitle(couponRightDTO.getCouponTypeName());
                //              couponInfo.setCardDesc("需扣减1次PLUS专享问诊权益");
                couponInfo.setEndTime(couponRightDTO.getCouponEndTime());
                couponInfo.setEndTimeString(DateUtil.formatDate(couponRightDTO.getCouponEndTime(),"yyyy年MM月dd日"));
                couponInfo.setCardSecondDesc("不可与其他优惠券叠加使用");
                couponInfo.setDiscountPlatformAmount(couponRightDTO.getDiscountAmount());
                if (Integer.valueOf(95).equals(activityTypeId)){
                    couponInfo.setDiscountPlatformAmount(null);
                    couponInfo.setDiscountDoctorAmount(couponRightDTO.getDiscountAmount());
                }
                availableCoupons.add(couponInfo);
            }
        }
        return availableCoupons;
    }

}

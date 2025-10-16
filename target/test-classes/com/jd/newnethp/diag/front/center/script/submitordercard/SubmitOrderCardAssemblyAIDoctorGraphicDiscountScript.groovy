package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript

/**
 * 优选医生卡片推出
 * zhangkai317
 */
class SubmitOrderCardAssemblyAIDoctorGraphicDiscountScript extends SingletonScript {


    private static final String SUBTITLE_ICON = "https://img13.360buyimg.com/imagetools/jfs/t1/216538/15/27268/912/6461a2f0Fc2722abd/45bcacee9875061e.png"

    @Override
    Object run(Binding binding) {
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        if(Objects.isNull(showSkuInfoDTO)){
            return null;
        }
        Map<String,Object> extendDataInfo = showSkuInfoDTO.getExtendsDataInfo()
        if(Objects.isNull(extendDataInfo)){
            return showSkuInfoDTO
        }
        Map<String,Object> doctor = extendDataInfo.get("doctor") as Map<String,Object>
        Map<String,Object> discountInfo = Maps.newHashMap()
        // 三千
        if(Objects.nonNull(showSkuInfoDTO.getDiscountPrice())){
            Map<String,Object> platformDiscountInfo = Maps.newHashMap()
            platformDiscountInfo.put("text", "立减"+showSkuInfoDTO.getDiscountPrice());
            platformDiscountInfo.put("title", "图文");
            platformDiscountInfo.put("img", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
            Map<String,Object> extendInfo = Maps.newHashMap()
            Map<String,Object> eventTracking = Maps.newHashMap()
            eventTracking.put("individual_price_id",extendDataInfo.get("individualPriceId"))
            extendInfo.put("eventTracking",eventTracking)
            doctor.put("extendInfo",extendInfo)
            platformDiscountInfo.put("individual_price_id", extendDataInfo.get("individualPriceId"));
            discountInfo.put("platformDiscountInfo",platformDiscountInfo)
        }
        // 优惠券
        if(Objects.nonNull(showSkuInfoDTO.getCouponDiscountPrice())){
            Map<String,Object> couponInfo = Maps.newHashMap()
            couponInfo.put("type", "coupon");
            couponInfo.put("img", "https://img12.360buyimg.com/imagetools/jfs/t1/4523/2/21016/5389/668bb6eaF8e7661a6/2b9c8e810887f60a.png");
            couponInfo.put("title", "优惠券");
            couponInfo.put("text", "优惠券");
            discountInfo.put("couponInfo",couponInfo)
        }
        doctor.put("discountInfo",discountInfo)
        logger.info("SubmitOrderCardAssemblyAIDoctorGraphicDiscountScript->extendDataInfo:{}",JsonUtil.toJSONString(extendDataInfo) )
        List<Map<String,Object>> serviceList = doctor.get("serviceList") as List<Map<String,Object>>
        serviceList.get(0).put("finalPrice",showSkuInfoDTO.getPrice())
        showSkuInfoDTO.setExtendsDataInfo(extendDataInfo)
        logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorScript-->result:{}", JsonUtil.toJSONString(showSkuInfoDTO))
        return showSkuInfoDTO
    }
}

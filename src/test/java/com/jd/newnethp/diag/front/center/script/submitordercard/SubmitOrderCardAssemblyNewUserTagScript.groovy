package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Maps
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.collections.MapUtils

import java.math.RoundingMode

/**
 * 新人标签
 * zhangkai317
 */
class SubmitOrderCardAssemblyNewUserTagScript extends SingletonScript {



    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        Boolean newUser = context.findContextVal("newUser", Boolean.class) as Boolean
        Double newUserDiscount = context.findContextVal("newUserDiscount", Double.class) as Double
        Map<String,String> extendInfo = showSkuInfoDTO.getExtendsInfo()
        if(MapUtils.isEmpty(extendInfo)){
            extendInfo = Maps.newHashMap()
        }

        if(Objects.equals(newUser,Boolean.TRUE) && Objects.nonNull(newUserDiscount)){
            BigDecimal discount = BigDecimal.valueOf(newUserDiscount)
            // 检查小数部分是否为0
            if (discount.scale() <= 0 || discount.stripTrailingZeros().scale() <= 0) {
                // 如果小数部分为0，取整
                discount = discount.setScale(0, RoundingMode.HALF_UP);
            } else {
                // 如果小数部分不为0，保留两位小数
                discount = discount.setScale(1, RoundingMode.HALF_UP);
            }
            extendInfo.put("newUserTag","新人立减"+discount+"元")
            extendInfo.put("newUserDiscountTag","新人限时立减")
        }
        return showSkuInfoDTO
    }
}

package com.jd.newnethp.diag.front.center.script.submitordercard


import com.google.common.collect.Maps
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.collections.MapUtils

/**
 * 添加真人标签
 * zhangkai317
 */
class SubmitOrderCardAssemblyRealPersonScript extends SingletonScript {

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        Boolean isShowAIDoctor = context.findContextVal("isShowAIDoctor",Boolean.class)
        Map<String,String> extendInfo = showSkuInfoDTO.getExtendsInfo()
        if(MapUtils.isEmpty(extendInfo)){
            extendInfo = Maps.newHashMap()
        }
        if(Objects.equals(isShowAIDoctor,Boolean.TRUE)){
            extendInfo.put("avatarLabel","真人")
        }
        showSkuInfoDTO.setExtendsInfo(extendInfo)
        return showSkuInfoDTO
    }
}

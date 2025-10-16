package com.jd.newnethp.diag.front.center.script.submitordercard


import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript

/**
 * 大为sku
 * zhangkai317
 */
class SubmitOrderCardAssemblyDaWeiSkuScript extends SingletonScript {

    @Override
    Object run(Binding binding) {
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        showSkuInfoDTO.setSkuId(100235846034)
        return showSkuInfoDTO
    }
}

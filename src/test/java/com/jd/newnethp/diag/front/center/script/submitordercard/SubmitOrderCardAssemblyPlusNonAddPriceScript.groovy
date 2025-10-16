package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Maps
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.collections.MapUtils

/**
 * plus权益无加价购处理-临时处理，后续要写在主体里
 * zhangkai317
 */
@Deprecated
class SubmitOrderCardAssemblyPlusNonAddPriceScript extends SingletonScript {

    @Override
    Object run(Binding binding) {
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        Map<String,Object> extendsDataInfo = showSkuInfoDTO.getExtendsDataInfo()
        Map<String,String> extendsInfo = showSkuInfoDTO.getExtendsInfo()
        if(MapUtils.isEmpty(extendsDataInfo)){
            extendsDataInfo = Maps.newHashMap()
        }
        if(MapUtils.isNotEmpty(extendsInfo)){
            for (Map.Entry<String, String> entry : extendsInfo.entrySet()) {
                String key = entry.getKey()
                String value = entry.getValue()
                // 只有当 extendsDataInfo 中不包含该 key 时，才将 extendsInfo 中的值放入
                if (!extendsDataInfo.containsKey(key)) {
                    extendsDataInfo.put(key, value);
                }
            }
        }
        return showSkuInfoDTO
    }
}

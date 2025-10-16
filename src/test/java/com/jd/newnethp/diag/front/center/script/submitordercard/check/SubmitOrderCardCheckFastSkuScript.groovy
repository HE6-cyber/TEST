package com.jd.newnethp.diag.front.center.script.submitordercard.check

import com.google.common.collect.Sets
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO
import org.apache.commons.collections.MapUtils

/**
 * 校验sku是否符合
 * zhangkai317
 */
class SubmitOrderCardCheckFastSkuScript extends SingletonScript {

    private static  final Set<String> HY_ENTRY_SETS = Sets.newHashSet("SXY_AskDoc");


    @Override
    Object run(Binding binding) {
        SubmitOrderCardInfo cardConfigInfo = binding.getVariable("cardConfigInfo") as SubmitOrderCardInfo
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        SubmitOrderCardParam submitOrdersCardParam = binding.getVariable("submitOrdersCardParam") as SubmitOrderCardParam
        Long skuId = submitOrdersCardParam.getSkuId()
        logger.info("SubmitOrderCardCheckFastSkuScript-run")
        //兼容商详入口传商品skuId的情况
        //如果是商详传了skuId,不需要校验skuId
        Integer scene = submitOrdersCardParam.getBusinessScene()
        Map<String, Object> param = submitOrdersCardParam.getExtendedParam()
        if(MapUtils.isNotEmpty(param) && param.containsKey("hy_entry")){
            if (HY_ENTRY_SETS.contains(param.get("hy_entry"))){
                return true;
            }
        }
        Map<String,DoctorSKUDTO> skuMap = context.findContextVal("virtualSkuMap"+cardConfigInfo.getDoctorType(),Map.class) as Map<String,DoctorSKUDTO>
        if(MapUtils.isEmpty(skuMap)){
            return false
        }
        DoctorSKUDTO doctorSku = skuMap.get(cardConfigInfo.getServiceType() + "_" + cardConfigInfo.getBusinessType() + "_" + cardConfigInfo.getSceneCode())
        if(Objects.isNull(doctorSku)){
            return false
        }
        if(Objects.isNull(skuId)){
            return true
        }
        if(!Objects.equals(skuId,doctorSku.getSkuId())){
            return false
        }
        return true
    }
}

package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FrontNethpDiscountDiagFeeDTO
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FrontNethpPlatformDiagFeeDTO
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.apache.commons.collections.MapUtils

/**
 * 价格计算
 * zhangkai317
 */
class SubmitOrderCardAssemblyFastCardCalculatePriceScriptV2 extends SingletonScript {



    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class)
        Map<String, String> algorithmExperimentMap = context.findContextVal("algorithmExperimentMap",Map.class) as Map<String,String>
        String extraType = showSkuInfoDTO.getExtraType()
        String sceneType = showSkuInfoDTO.getSceneType()
        Map<String,String> extendInfo = showSkuInfoDTO.getExtendsInfo()
        extendInfo.put("platformDiscountChainName",algorithmExperimentMap.get("platformDiscountChainName"))
        if(MapUtils.isEmpty(extendInfo)){
            extendInfo = Maps.newHashMap();
        }
        if(StringUtil.isBlank(extraType) || StringUtil.isBlank(sceneType)){
            return showSkuInfoDTO
        }
//        Map<String, FrontNethpPlatformDiagFeeDTO> plateMap = context.findContextVal("fastDiagExtraPriceMap", Map.class) as Map<String, FrontNethpPlatformDiagFeeDTO>
        Map<String, FrontNethpDiscountDiagFeeDTO> disPrice = context.findContextVal("fastDiagDiscountPriceMap", Map.class) as Map<String, FrontNethpDiscountDiagFeeDTO>
        if(MapUtils.isEmpty(disPrice)){
            return showSkuInfoDTO
        }
//        Map<String,String> plateUuidMap = context.findContextVal("fastDiagExtraPriceUuidMap", Map.class) as Map<String, String>
//        Map<String,String> disPriceUuidMap = context.findContextVal("fastDiagDiscountPriceUuidMap", Map.class) as Map<String, String>
//        FrontNethpPlatformDiagFeeDTO platformDiagFeeDTO = plateMap.get(extraType)
        FrontNethpDiscountDiagFeeDTO discountDiagFeeDTO = disPrice.get(sceneType)
        logger.info("SubmitOrderCardAssemblyFastCardCalculatePriceScript-->run,discountDiagFeeDTO:{}",JsonUtil.toJSONString(discountDiagFeeDTO))
        if(Objects.nonNull(discountDiagFeeDTO)) {
            showSkuInfoDTO.setExtraPrice(discountDiagFeeDTO.getFeePrice())
            showSkuInfoDTO.setDiscountPrice(discountDiagFeeDTO.getPrice())
            if(discountDiagFeeDTO.getFeePrice().compareTo(discountDiagFeeDTO.getPrice()) == -1){
                showSkuInfoDTO.setDiscountPrice(discountDiagFeeDTO.getFeePrice())
            }
            if(showSkuInfoDTO.getDiscountPrice().compareTo(BigDecimal.ZERO) > 0) {
                extendInfo.put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png")
                extendInfo.put("discountLabelDesc", "立减" + showSkuInfoDTO.getDiscountPrice())
            }
            if(Objects.isNull(paramVal.getSkuId())){

                return showSkuInfoDTO
            }else{
                BigDecimal price = showSkuInfoDTO.getPrice().add(discountDiagFeeDTO.getFeePrice()).subtract(discountDiagFeeDTO.getPrice());
                if(price.compareTo(BigDecimal.ZERO) < 0){
                    showSkuInfoDTO.setPrice(BigDecimal.ZERO);
                }else{
                    showSkuInfoDTO.setPrice(price);
                }
                showSkuInfoDTO.getExtendsInfo().put("platformServiceFeeUuid",discountDiagFeeDTO.getUniqueId())
                showSkuInfoDTO.getExtendsInfo().put("platformDeductionAssetUuid",discountDiagFeeDTO.getUniqueId())
            }
        }
        return showSkuInfoDTO
    }
}

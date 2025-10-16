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
class SubmitOrderCardAssemblyFastCardCalculatePriceScript extends SingletonScript {



    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class)
        Map<String, String> algorithmExperimentMap = context.findContextVal("algorithmExperimentMap",Map.class) as Map<String,String>
        String extraType = showSkuInfoDTO.getExtraType()
        String sceneType = showSkuInfoDTO.getSceneType()
        Map<String,String> extendInfo = showSkuInfoDTO.getExtendsInfo()
        if(MapUtils.isEmpty(extendInfo)){
            extendInfo = Maps.newHashMap();
            showSkuInfoDTO.setExtendsInfo(extendInfo)
        }
        if(Objects.nonNull(paramVal.getSkuId())){
            extendInfo.put("paramSkuId",String.valueOf(paramVal.getSkuId()))
        }
        extendInfo.put("cardScene",context.getScene())
        if(StringUtil.isBlank(extraType) || StringUtil.isBlank(sceneType)){
            return showSkuInfoDTO
        }
        extendInfo.put("platformDiscountChainName",algorithmExperimentMap.get("platformDiscountChainName"))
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
            // 如果立减价大于0展示立减标签
            if(showSkuInfoDTO.getDiscountPrice().compareTo(BigDecimal.ZERO) > 0){
                extendInfo.put("discountLabelImg","https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png")
                extendInfo.put("discountLabelDesc","立减"+showSkuInfoDTO.getDiscountPrice())
            }
            showSkuInfoDTO.getExtendsInfo().put("platformServiceFeeUuid",discountDiagFeeDTO.getUniqueId())
            showSkuInfoDTO.getExtendsInfo().put("platformDeductionAssetUuid",discountDiagFeeDTO.getUniqueId())
            showSkuInfoDTO.getExtendsInfo().put("individualPriceId",discountDiagFeeDTO.getUniqueId())

            logger.info("SubmitOrderCardAssemblyFastCardCalculatePriceScript-skuShow->pin:{},skuId:{}",paramVal.getUserPin(),paramVal.getSkuId())
            // 如果前台没传skuId要直接返回
            if(Objects.isNull(paramVal.getSkuId())){
                return showSkuInfoDTO
            }else{
//                return showSkuInfoDTO
//                // 如果传skuId 最终价格为
                BigDecimal price = showSkuInfoDTO.getPrice().add(discountDiagFeeDTO.getFeePrice()).subtract(discountDiagFeeDTO.getPrice());
                if(price.compareTo(BigDecimal.ZERO) < 0){
                    showSkuInfoDTO.setPrice(BigDecimal.ZERO);
                }else{
                    showSkuInfoDTO.setPrice(price);
                }
            }
        }
        logger.info("SubmitOrderCardAssemblyFastCardCalculatePriceScript-result->pin:{},showSkuInfoDTO:{}",paramVal.getUserPin(),JsonUtil.toJSONString(showSkuInfoDTO))
        return showSkuInfoDTO
    }
}
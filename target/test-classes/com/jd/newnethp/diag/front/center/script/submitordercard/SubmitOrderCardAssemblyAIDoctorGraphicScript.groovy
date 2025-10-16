package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.detail.DoctorServiceBasicClientDTO
import com.jdh.nethp.evaluate.client.dto.DiseaseLabelClientDTO
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelClientDTO
import org.apache.commons.collections.MapUtils
import org.springframework.beans.factory.annotation.Value

/**
 * 优选医生卡片推出
 * zhangkai317
 */
class SubmitOrderCardAssemblyAIDoctorGraphicScript extends SingletonScript {

    @Value('${ducc-env}')
    private String env

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        // 医生数据
        NethpDoctorCombinedDTO nethpDoctorCombinedDTO = context.findContextVal("recommendDoctorInfo",NethpDoctorCombinedDTO.class)
        if(Objects.isNull(nethpDoctorCombinedDTO)){
            return null
        }
        // 医生服务
        DoctorServiceBasicClientDTO doctorServiceBasicClientDTO = context.findContextVal("recommendDoctorService",DoctorServiceBasicClientDTO.class);
        if(Objects.isNull(doctorServiceBasicClientDTO)){
            return null
        }
        // 医生标签
        List<EntityTagRelationDTO> doctorInfoTags = context.findContextVal("recommendDoctorInfoTags",List.class) as List<EntityTagRelationDTO>
        String serviceKey = doctorServiceBasicClientDTO.getServiceType() + "_"+ doctorServiceBasicClientDTO.getBusinessType() + "_" + doctorServiceBasicClientDTO.getSceneCode()
        if(Objects.equals(serviceKey,"1_0_sessionRound")){
            showSkuInfoDTO.setScene(127)
        }else if(Objects.equals(serviceKey,"1_0_basic")){
            showSkuInfoDTO.setScene(67)
        }else{
            return null
        }
        List<DoctorDiseaseLabelClientDTO> diseaseLabelClientDTOS = context.findContextVal("recommendDoctorDiseaseCases",List.class) as List<DoctorDiseaseLabelClientDTO>
        Map<String,Object> extendDataInfo = showSkuInfoDTO.getExtendsDataInfo()
        logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorScript-showSkuInfoDTO.getExtendsInfo:{}",JsonUtil.toJSONString(showSkuInfoDTO.getExtendsDataInfo()))
        if(Objects.isNull(extendDataInfo)){
            extendDataInfo = Maps.newHashMap()
        }
        logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorScript-run")
        showSkuInfoDTO.setAutoSelectCoupon(true)
        showSkuInfoDTO.setSupportCoupon(true)
        showSkuInfoDTO.setDoctorHeadPic(nethpDoctorCombinedDTO.docHeadPic)
        showSkuInfoDTO.setTitle("一对一图文问诊")
        showSkuInfoDTO.setSkuId(doctorServiceBasicClientDTO.getSkuId())
        showSkuInfoDTO.setPrice(doctorServiceBasicClientDTO.getOriginPrice())
        showSkuInfoDTO.setOriginalPrice(doctorServiceBasicClientDTO.getOriginPrice())
        showSkuInfoDTO.setSceneCode(doctorServiceBasicClientDTO.getSceneCode())
        showSkuInfoDTO.setBeneficialId(null)
        showSkuInfoDTO.setRightsTotalNum(null)
        showSkuInfoDTO.setRightsResidueNum(null)
        showSkuInfoDTO.setBeneficialProvider(null)

        Map<String,Object> doctor = Maps.newHashMap()
        Map<String,Object> doctorInfo = Maps.newHashMap()
        // 医生信息
        doctorInfo.put("doctorId",nethpDoctorCombinedDTO.getDocId())
        doctorInfo.put("doctorName",nethpDoctorCombinedDTO.getDocName())
        doctorInfo.put("doctorTitleId",nethpDoctorCombinedDTO.getDocTitle())
        doctorInfo.put("doctorTitleName",nethpDoctorCombinedDTO.getDocTitleName())
        doctorInfo.put("secondDepartId",nethpDoctorCombinedDTO.getSecondDepartId())
        doctorInfo.put("secondDepartName",nethpDoctorCombinedDTO.getSecondDepartName())
        doctorInfo.put("firstDepartmentId",nethpDoctorCombinedDTO.getDepartId())
        doctorInfo.put("firstDepartmentName",nethpDoctorCombinedDTO.getDepartName())
        doctorInfo.put("goodAt",nethpDoctorCombinedDTO.getDocGoodAt())
        doctorInfo.put("doctorHeadPic",nethpDoctorCombinedDTO.getDocHeadPic())
        doctorInfo.put("professionType",nethpDoctorCombinedDTO.getProfessionType())
        doctorInfo.put("professionName",nethpDoctorCombinedDTO.getProfessionTypeName())
        doctorInfo.put("isOnline",false)
        Map<String,Object> onlineResult = context.findContextVal("onlineResult",Map.class)
        if(MapUtils.isNotEmpty(onlineResult) && onlineResult.containsKey(nethpDoctorCombinedDTO.getDocId().toString())){
            doctorInfo.put("isOnline",onlineResult.get(nethpDoctorCombinedDTO.getDocId().toString()))
        }
        doctor.put("doctorInfo",doctorInfo)

        // 医生服务信息
        List<Map<String,Object>> serviceList = Lists.newArrayList()
        Map<String,Object> graphicService = Maps.newHashMap()
        graphicService.put("skuId",doctorServiceBasicClientDTO.getSkuId())
        graphicService.put("skuName",doctorServiceBasicClientDTO.getSkuName())
        graphicService.put("serviceType",doctorServiceBasicClientDTO.getServiceType())
        graphicService.put("businessType",doctorServiceBasicClientDTO.getBusinessType())
        graphicService.put("sceneCode",doctorServiceBasicClientDTO.getSceneCode())
        graphicService.put("jdVolunteer",false)
        graphicService.put("jdPrice",doctorServiceBasicClientDTO.getOriginPrice())
        graphicService.put("priceSymbol","￥")
        graphicService.put("priceSuffix","起")
        graphicService.put("jumpUrl","https://m.healthjd.com/s/preInquiryNew?doctorId="+nethpDoctorCombinedDTO.getDocId()+"&inquiryGuideScene=68&serviceTypeId=1&skuId="+doctorServiceBasicClientDTO.getSkuId()+"&sourceId=1")
        serviceList.add(graphicService)
        doctor.put("serviceList",serviceList)

        // 医院信息
        Map<String,Object> hospitalInfo = Maps.newHashMap()
        hospitalInfo.put("hospitalId",nethpDoctorCombinedDTO.getHospitalId())
        hospitalInfo.put("hospitalName",nethpDoctorCombinedDTO.getHospitalName())
        hospitalInfo.put("hospitalGradeId",nethpDoctorCombinedDTO.getHospitalGrade())
        hospitalInfo.put("hospitalGradeName",nethpDoctorCombinedDTO.getHospitalGradeName())
        doctor.put("hospitalInfo",hospitalInfo)
        String jumpUrl = "https://laputa.healthjd.com/doctor_home/doctorHome/home?doctorId="+nethpDoctorCombinedDTO.getDocId()
        if(Objects.equals(env, "yfb")){
            jumpUrl = "https://laputa-yf.healthjd.com/doctor_home/doctorHome/home?doctorId="+nethpDoctorCombinedDTO.getDocId()
        }
        doctor.put("jumpUrl",jumpUrl)
        doctor.put("submitOrderCardScene",209)
        if(CollectionUtil.isNotEmpty(diseaseLabelClientDTOS)){
            Map<String,Object> diseaseInfo = Maps.newHashMap()
            List<Map<String,Object>> diseaseLabels = Lists.newArrayList()
            List<DiseaseLabelClientDTO> labels = diseaseLabelClientDTOS.get(0).getDiseaseLabelClientDTOS()
            for(DiseaseLabelClientDTO lab : labels){
                Map<String,Object> diseaseLabelMap = Maps.newHashMap()
                diseaseLabelMap.put("count",lab.getCount())
                diseaseLabelMap.put("labelSuffix","")
                diseaseLabelMap.put("highlight",0)
                diseaseLabelMap.put("disease",lab.getDisease())
                diseaseLabels.add(diseaseLabelMap)
            }
            diseaseInfo.put("diseaseLabels",diseaseLabels)
            doctor.put("diseaseInfo",diseaseInfo)
        }

        extendDataInfo.put("doctor",doctor)

        showSkuInfoDTO.setExtendsDataInfo(extendDataInfo)
        logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorScript-->result:{}", JsonUtil.toJSONString(showSkuInfoDTO))
        return showSkuInfoDTO
    }
}

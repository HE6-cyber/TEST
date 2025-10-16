package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO

/**
 * 优选医生卡片推出
 * zhangkai317
 */
class SubmitOrderCardAssemblyAIDoctorGraphicV2Script extends SingletonScript {


    private static final String SUBTITLE_ICON = "https://img13.360buyimg.com/imagetools/jfs/t1/216538/15/27268/912/6461a2f0Fc2722abd/45bcacee9875061e.png"

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        // 医生数据
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = context.findContextVal("doctorInfoDetail",DoctorInfoDetailClientDTO.class) as DoctorInfoDetailClientDTO
        if(Objects.isNull(doctorInfoDetailClientDTO)){
            return null
        }
        // 医生服务
        Map<String, DoctorServiceInfoClientDTO> doctorInfoDetailServiceOfSkuMap = context.findContextVal("doctorInfoDetailServiceOfSkuMap",Map.class) as Map<String, DoctorServiceInfoClientDTO>
        if(Objects.isNull(doctorInfoDetailServiceOfSkuMap)){
            return null
        }
//        // 医生标签
//        List<EntityTagRelationDTO> doctorInfoTags = context.findContextVal("recommendDoctorInfoTags",List.class) as List<EntityTagRelationDTO>
        if(Objects.isNull(paramVal.getSkuId()) || !doctorInfoDetailServiceOfSkuMap.containsKey(String.valueOf(paramVal.getSkuId()))){
            return null
        }
        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorInfoDetailServiceOfSkuMap.get(String.valueOf(paramVal.getSkuId()))
        String serviceKey = doctorServiceInfoClientDTO.getServiceType() + "_"+ doctorServiceInfoClientDTO.getBusinessTypeId() + "_" + doctorServiceInfoClientDTO.getSceneCode()
        if(Objects.equals(serviceKey,"1_0_sessionRound")){
            showSkuInfoDTO.setScene(127)
        }else if(Objects.equals(serviceKey,"1_0_basic")){
            showSkuInfoDTO.setScene(67)
        }else{
            return null
        }
        Map<String,Object> extendDataInfo = showSkuInfoDTO.getExtendsDataInfo()
        logger.info("SubmitOrderCardAssemblyAIDoctorGraphicV2Script-showSkuInfoDTO.getExtendsInfo:{}",JsonUtil.toJSONString(showSkuInfoDTO.getExtendsDataInfo()))
        if(Objects.isNull(extendDataInfo)){
            extendDataInfo = Maps.newHashMap()
        }
        logger.info("SubmitOrderCardAssemblyAIDoctorGraphicV2Script-run")
        showSkuInfoDTO.setAutoSelectCoupon(true)
        showSkuInfoDTO.setSupportCoupon(true)
        showSkuInfoDTO.setDoctorHeadPic(doctorInfoDetailClientDTO.getDoctorHeadPic())
        showSkuInfoDTO.setTitle("一对一图文问诊")
        showSkuInfoDTO.setSkuId(doctorServiceInfoClientDTO.getSkuId())
        showSkuInfoDTO.setPrice(doctorServiceInfoClientDTO.getOriginPrice())
        showSkuInfoDTO.setOriginalPrice(doctorServiceInfoClientDTO.getOriginPrice())
        showSkuInfoDTO.setSceneCode(doctorServiceInfoClientDTO.getSceneCode())
        showSkuInfoDTO.setBeneficialId(null)
        showSkuInfoDTO.setRightsTotalNum(null)
        showSkuInfoDTO.setRightsResidueNum(null)
        showSkuInfoDTO.setBeneficialProvider(null)

//        Map<String,Object> doctor = Maps.newHashMap()
//        Map<String,Object> doctorInfo = Maps.newHashMap()
//        // 医生信息
//        doctorInfo.put("doctorId",nethpDoctorCombinedDTO.getDocId())
//        doctorInfo.put("doctorName",nethpDoctorCombinedDTO.getDocName())
//        doctorInfo.put("doctorTitleId",nethpDoctorCombinedDTO.getDocTitle())
//        doctorInfo.put("doctorTitleName",nethpDoctorCombinedDTO.getDocTitleName())
//        doctorInfo.put("secondDepartId",nethpDoctorCombinedDTO.getSecondDepartId())
//        doctorInfo.put("secondDepartName",nethpDoctorCombinedDTO.getSecondDepartName())
//        doctorInfo.put("firstDepartmentId",nethpDoctorCombinedDTO.getDepartId())
//        doctorInfo.put("firstDepartmentName",nethpDoctorCombinedDTO.getDepartName())
//        doctorInfo.put("goodAt",nethpDoctorCombinedDTO.getDocGoodAt())
//        doctorInfo.put("doctorHeadPic",nethpDoctorCombinedDTO.getDocHeadPic())
//        doctorInfo.put("professionType",nethpDoctorCombinedDTO.getProfessionType())
//        doctorInfo.put("professionName",nethpDoctorCombinedDTO.getProfessionTypeName())
//        doctorInfo.put("isOnline",true)
//        doctor.put("doctorInfo",doctorInfo)
//
//        // 医生服务信息
//        List<Map<String,Object>> serviceList = Lists.newArrayList()
//        Map<String,Object> graphicService = Maps.newHashMap()
//        graphicService.put("skuId",doctorServiceBasicClientDTO.getSkuId())
//        graphicService.put("skuName",doctorServiceBasicClientDTO.getSkuName())
//        graphicService.put("serviceType",doctorServiceBasicClientDTO.getServiceType())
//        graphicService.put("businessType",doctorServiceBasicClientDTO.getBusinessType())
//        graphicService.put("sceneCode",doctorServiceBasicClientDTO.getSceneCode())
//        graphicService.put("jdVolunteer",false)
//        graphicService.put("jdPrice",doctorServiceBasicClientDTO.getOriginPrice())
//        graphicService.put("priceSymbol","￥")
//        graphicService.put("priceSuffix","起")
//        serviceList.add(graphicService)
//        doctor.put("serviceList",serviceList)
//
//        // 医院信息
//        Map<String,Object> hospitalInfo = Maps.newHashMap()
//        hospitalInfo.put("hospitalId",nethpDoctorCombinedDTO.getHospitalId())
//        hospitalInfo.put("hospitalName",nethpDoctorCombinedDTO.getHospitalName())
//        hospitalInfo.put("hospitalGradeId",nethpDoctorCombinedDTO.getHospitalGrade())
//        hospitalInfo.put("hospitalGradeName",nethpDoctorCombinedDTO.getHospitalGradeName())
//        doctor.put("hospitalInfo",hospitalInfo)
//
//        // 标签信息
//        if(CollectionUtil.isNotEmpty(doctorInfoTags)){
//            List<Map<String,Object>> doctorInfoTagsList = Lists.newArrayList()
//            // 只取前三个标签
//            List<EntityTagRelationDTO> tags = doctorInfoTags.size() > 3 ? doctorInfoTags.subList(0,3) : doctorInfoTags
//            for(EntityTagRelationDTO entityTagRelationDTO : tags){
//                Map<String,Object> map = Maps.newHashMap()
//                map.put("tagId",entityTagRelationDTO.getTagId())
//                map.put("tagName",entityTagRelationDTO.getTagName())
//                map.put("priorityLevel",entityTagRelationDTO.getPriorityLevel())
//                map.put("iconUrl",entityTagRelationDTO.getIconUrl())
//                map.put("entityId",entityTagRelationDTO.getEntityId())
//                map.put("entityType",entityTagRelationDTO.getEntityType())
//                doctorInfoTagsList.add(map)
//            }
//            doctor.put("doctorLabelList",doctorInfoTagsList)
//        }
//
//        extendDataInfo.put("doctor",doctor)

//

//
//
//        List<Map<String,Object>> subList = Lists.newArrayList()
//        Map<String,Object> sub1 = Maps.newHashMap()
//        sub1.put("icon",SUBTITLE_ICON)
//
//        showSkuInfoDTO.setSubtitleList(subList)
//        doctorInfo.put("secondDepartName", nethpDoctorCombinedDTO.getSecondDepartName())
//        doctorInfo.put("doctorId",nethpDoctorCombinedDTO.getDocId())
//        doctorInfo.put("doctorName",nethpDoctorCombinedDTO.getDocName())
//        doctorInfo.put("doctorTitle",nethpDoctorCombinedDTO.getDocTitleName())
//        doctorInfo.put("hospitalName",nethpDoctorCombinedDTO.getHospitalName())
//        doctorInfo.put("online","1")
//        if(Objects.equals(nethpDoctorCombinedDTO.hospitalGrade,3)){
//            doctorInfo.put("hospitalLevelTag","三甲")
//        }
//        if(CollectionUtil.isNotEmpty(doctorInfoTags)){
//            List<Map<String,Object>> doctorInfoTagsList = Lists.newArrayList()
//            // 只取前三个标签
//            List<EntityTagRelationDTO> tags = doctorInfoTags.size() > 3 ? doctorInfoTags.subList(0,3) : doctorInfoTags
//            for(EntityTagRelationDTO entityTagRelationDTO : tags){
//                Map<String,Object> map = Maps.newHashMap()
//                map.put("tagId",entityTagRelationDTO.getTagId())
//                map.put("tagName",entityTagRelationDTO.getTagName())
//                doctorInfoTagsList.add(map)
//            }
//            doctorInfo.put("doctorInfoTags",doctorInfoTagsList)
//        }
//        doctorInfo.put("showServiceTypeName","图文")
//        doctorInfo.put("doctorGoodAt",nethpDoctorCombinedDTO.getDocGoodAt())
//        extendDataInfo.put("cardStyle","6")
//        extendDataInfo.put("doctor",doctorInfo)
//        extendDataInfo.put("submitOrderFeeFloatWindow","show")
//        extendDataInfo.put("discountLabelImg","https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png")
//        if(CollectionUtil.isNotEmpty(reportAbSet)){
//            extendDataInfo.put("reportAbSet",reportAbSet)
//        }
//        if(StringUtil.isNotBlank(logId)){
//            extendDataInfo.put("logId",logId)
//        }
//        if(StringUtil.isNotBlank(individualPriceId)){
//            extendDataInfo.put("individualPriceId",individualPriceId)
//        }
        showSkuInfoDTO.setExtendsDataInfo(extendDataInfo)
        logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorScript-->result:{}", JsonUtil.toJSONString(showSkuInfoDTO))
        return showSkuInfoDTO
    }
}

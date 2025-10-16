package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.inventory.export.dto.DoctorSkuInfoDTO
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam
import org.apache.commons.collections.MapUtils

import javax.annotation.Resource
import java.util.stream.Collectors

/**
 * 提单卡电话内容输出
 * zhangkai317
 */
class SubmitOrderCardAssemblyPhoneService extends SingletonScript {

    @Resource
    private FinalPriceExportRpc finalPriceExportRpc;

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Map<String, DoctorServiceInfoClientDTO> doctorInfoDetailServiceOfSkuMap = context.findContextVal("doctorInfoDetailServiceOfSkuMap",Map.class) as Map<String, DoctorServiceInfoClientDTO>
        Map<String, DoctorSkuInfoDTO> activitySkuMap = context.findContextVal("activitySkuMap",Map.class) as Map<String, DoctorSkuInfoDTO>
        Map<String, DoctorSkuInfoDTO> activitySkuSceneCodeMap = context.findContextVal("activitySkuSceneCodeMap",Map.class) as Map<String, DoctorSkuInfoDTO>
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = context.findContextVal("doctorInfoDetail",DoctorInfoDetailClientDTO.class) as DoctorInfoDetailClientDTO
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        if(MapUtils.isEmpty(doctorInfoDetailServiceOfSkuMap) || Objects.isNull(doctorInfoDetailClientDTO)){
            return showSkuInfoDTO
        }
        ProfessionInfoClientDTO professionInfoDTO = getDoctorProfessionInfoClientDTO(doctorInfoDetailClientDTO)
        Long skuId = paramVal.getSkuId()

        DoctorServiceCard minService = null
        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = null
        if(Objects.isNull(skuId)){
            List<DoctorServiceInfoClientDTO> serviceList = doctorInfoDetailServiceOfSkuMap.values().stream().filter(d->(Objects.equals(d.getServiceType(),3) &&
                    Objects.equals(d.getBusinessTypeId(),0)) &&
                    !Objects.equals(d.getSceneCode(),"specialConsultation") &&
                    !Objects.equals(d.getSceneCode(),"expert") &&
                    !Objects.equals(d.getSceneCode(),"clinic") &&
                    !Objects.equals(d.getSceneCode(),"tcmCustomer")).collect(Collectors.toList())
            if(CollectionUtil.isEmpty(serviceList)){
                return null
            }
            List<DoctorServiceCard> pricaList = Lists.newArrayList()
            List<JdhFinalPriceSkuParam> skuParamList = Lists.newArrayList();
            for(DoctorServiceInfoClientDTO service : serviceList){
                JdhFinalPriceSkuParam jdhFinalPriceSkuParam = new JdhFinalPriceSkuParam()
                if(MapUtils.isNotEmpty(activitySkuSceneCodeMap) && Objects.nonNull(activitySkuMap.get(service.getSkuId()))){
                    DoctorSkuInfoDTO ac = activitySkuMap.get(service.getSkuId())
                    DoctorServiceCard dsc = new DoctorServiceCard()
                    dsc.setSkuId(service.getSkuId())
                    dsc.setPrice(ac.getActivityPrice())
                    pricaList.add(dsc)
                }else{
                    jdhFinalPriceSkuParam.setSkuId(String.valueOf(service.getSkuId()))
                    jdhFinalPriceSkuParam.setBusinessScene(68)
                    if(professionInfoDTO.getProfessionType()!=1){
                        jdhFinalPriceSkuParam.setBusinessScene(319)
                    }
                    skuParamList.add(jdhFinalPriceSkuParam)
                }
            }
            if(CollectionUtil.isNotEmpty(skuParamList)){
                JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
                jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE)
                jdhFinalPriceParam.setChannel(paramVal.getChannel())
                jdhFinalPriceParam.setUserPin(paramVal.getUserPin())
                jdhFinalPriceParam.setTenantId(doctorInfoDetailClientDTO.getTenantId())
                jdhFinalPriceParam.setCalculateType("order")
                if(Objects.nonNull(paramVal.getPatientId())){
                    jdhFinalPriceParam.setPatientId(String.valueOf(paramVal.getPatientId()))
                }
                jdhFinalPriceParam.setDiseaseDesc(paramVal.getDiseaseDesc())
                if(Objects.nonNull(paramVal.getDepartmentCode())){
                    jdhFinalPriceParam.setSecondDepartmentId(Integer.valueOf(String.valueOf(paramVal.getDepartmentCode())))
                }
                jdhFinalPriceParam.setSkuParamList(skuParamList)
                logger.info("调用到手价接口,SubmitOrderCardAssemblyPhoneService.run.93");
                JdhFinalPriceResultDTO jdhFinalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam)
                if(Objects.nonNull(jdhFinalPriceResultDTO) && MapUtils.isNotEmpty(jdhFinalPriceResultDTO.getFeeMap())){
                    feeMap = jdhFinalPriceResultDTO.getFeeMap()
                    for(JdhFinalPriceSkuFeeDetailDTO jfp : feeMap.values()){
                        DoctorServiceCard dsc = new DoctorServiceCard()
                        dsc.setSkuId(Long.valueOf(jfp.getSkuId()))
                        dsc.setPrice(jfp.getFinalPrice())
                        pricaList.add(dsc)
                    }
                }
            }
            if(CollectionUtil.isEmpty(pricaList)){
                return null
            }
            // 找一个最低价格的
            minService = pricaList.stream().min(Comparator.comparing(DoctorServiceCard::getPrice)).get()
        }else{
            DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorInfoDetailServiceOfSkuMap.get(String.valueOf(skuId))
            Boolean isPhone = (Objects.equals(doctorServiceInfoClientDTO.getServiceType(),3) &&
                    Objects.equals(doctorServiceInfoClientDTO.getBusinessTypeId(),0)) &&
                    !Objects.equals(doctorServiceInfoClientDTO.getSceneCode(),"specialConsultation") &&
                    !Objects.equals(doctorServiceInfoClientDTO.getSceneCode(),"expert") &&
                    !Objects.equals(doctorServiceInfoClientDTO.getSceneCode(),"clinic") &&
                    !Objects.equals(doctorServiceInfoClientDTO.getSceneCode(),"tcmCustomer")
            if(!isPhone){
                return null
            }
            // 有sku的情况
            if(MapUtils.isNotEmpty(activitySkuSceneCodeMap) && Objects.nonNull(activitySkuMap.get(String.valueOf(skuId)))){
                DoctorServiceCard dsc = new DoctorServiceCard()
                dsc.setSkuId(skuId)
                dsc.setPrice(activitySkuMap.get(String.valueOf(skuId)).getActivityPrice())
                minService = dsc
            }else{
                JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
                jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE)
                jdhFinalPriceParam.setChannel(paramVal.getChannel())
                jdhFinalPriceParam.setUserPin(paramVal.getUserPin())
                jdhFinalPriceParam.setCalculateType("order")
                jdhFinalPriceParam.setTenantId(doctorInfoDetailClientDTO.getTenantId())
                if(Objects.nonNull(paramVal.getPatientId())){
                    jdhFinalPriceParam.setPatientId(String.valueOf(paramVal.getPatientId()))
                }
                jdhFinalPriceParam.setDiseaseDesc(paramVal.getDiseaseDesc())
                if(Objects.nonNull(paramVal.getDepartmentCode())){
                    jdhFinalPriceParam.setSecondDepartmentId(Integer.valueOf(String.valueOf(paramVal.getDepartmentCode())))
                }
                List<JdhFinalPriceSkuParam> skuParamList = Lists.newArrayList();
                jdhFinalPriceParam.setSkuParamList(skuParamList)
                JdhFinalPriceSkuParam jdhFinalPriceSkuParam = new JdhFinalPriceSkuParam()
                jdhFinalPriceSkuParam.setSkuId(String.valueOf(skuId))
                jdhFinalPriceSkuParam.setBusinessScene(68)
                if(professionInfoDTO.getProfessionType()!=1){
                    jdhFinalPriceSkuParam.setBusinessScene(319)
                }
                skuParamList.add(jdhFinalPriceSkuParam)
                logger.info("调用到手价接口,SubmitOrderCardAssemblyPhoneService.run.150");
                JdhFinalPriceResultDTO jdhFinalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam)
                if(Objects.isNull(jdhFinalPriceResultDTO)){
                    return null
                }
                feeMap = jdhFinalPriceResultDTO.getFeeMap()
                DoctorServiceCard dsc = new DoctorServiceCard()
                dsc.setSkuId(skuId)
                dsc.setPrice(jdhFinalPriceResultDTO.getFeeMap().get(String.valueOf(skuId)).getFinalPrice())
                minService = dsc
            }

        }
        logger.info("SubmitOrderCardAssemblyPhoneService-->minService:{}", JsonUtil.toJSONString(minService))
        if(Objects.isNull(minService)){
            return null
        }
        DoctorSkuInfoDTO doctorSkuInfoDTO = MapUtils.isNotEmpty(activitySkuMap) ? activitySkuMap.get(String.valueOf(minService.getSkuId())) : null
        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorInfoDetailServiceOfSkuMap.get(String.valueOf(minService.getSkuId()))
        showSkuInfoDTO.setAutoSelectCoupon(true)
        showSkuInfoDTO.setSupportCoupon(true)
        showSkuInfoDTO.setDoctorHeadPic(doctorInfoDetailClientDTO.getDoctorHeadPic())
        showSkuInfoDTO.setTitle("电话问诊")
        showSkuInfoDTO.setBeneficialId(null)
        showSkuInfoDTO.setRightsTotalNum(null)
        showSkuInfoDTO.setRightsResidueNum(null)
        showSkuInfoDTO.setBeneficialProvider(null)
        showSkuInfoDTO.setSubtitle("和医生电话沟通，交流问题更充分")
        showSkuInfoDTO.setSkuImage("https://img10.360buyimg.com/imagetools/jfs/t1/161082/33/29988/3522/63105cdaE5288379d/aef38a73f1eba755.png")
        Map<String,String> extendData = showSkuInfoDTO.getExtendsInfo()
        if(MapUtils.isEmpty(extendData)){
            extendData = Maps.newHashMap()
        }
        extendData.put("pricePrefix","￥")
        extendData.put("doctorId",String.valueOf(doctorInfoDetailClientDTO.getDoctorId()))
        extendData.put("unit","起")
        extendData.put("diagType","30000")
        extendData.put("jumpIcon","https://img11.360buyimg.com/imagetools/jfs/t1/217626/9/28711/355/6464412eFd0d5a6c7/128a9aa330cc0c43.png")
        extendData.put("jumpLink","https://m.healthjd.com/s/phoneInquiryNew?doctorId="+doctorInfoDetailClientDTO.getDoctorId()+"&id="+doctorInfoDetailClientDTO.getDoctorId()+"&skuId="+minService.getSkuId()+"&serviceTypeId=3&sourceId=1")
        showSkuInfoDTO.setExtendsInfo(extendData)
        if(Objects.nonNull(doctorSkuInfoDTO)){
            showSkuInfoDTO.setActivityId(doctorSkuInfoDTO.getActivityId())
            showSkuInfoDTO.setSkuId(minService.getSkuId())
            showSkuInfoDTO.setPrice(minService.getPrice())
            showSkuInfoDTO.setOriginalPrice(doctorServiceInfoClientDTO.getOriginPrice())
            showSkuInfoDTO.setScene(66)
        }else{
            JdhFinalPriceSkuFeeDetailDTO jdhFinalPriceSkuFeeDetailDTO = feeMap.get(String.valueOf(minService.getSkuId()))
            showSkuInfoDTO.setSkuId(minService.getSkuId())
            showSkuInfoDTO.setPrice(minService.getPrice())
            showSkuInfoDTO.setOriginalPrice(doctorServiceInfoClientDTO.getOriginPrice())
            showSkuInfoDTO.setScene(68)
            if(professionInfoDTO.getProfessionType()!=1){
                showSkuInfoDTO.setScene(319)
            }
            showSkuInfoDTO.setCanUseCouponList(jdhFinalPriceSkuFeeDetailDTO.getCanUseCouponList())
            showSkuInfoDTO.setCanNotUseCouponList(jdhFinalPriceSkuFeeDetailDTO.getCanNotUseCouponList())
        }
        return showSkuInfoDTO
    }

    private ProfessionInfoClientDTO getDoctorProfessionInfoClientDTO(DoctorInfoDetailClientDTO doctorDiag){
        // 获取医生的职业信息
        List<ProfessionInfoClientDTO> professionInfoList = doctorDiag.getProfessionInfoList()
        ProfessionInfoClientDTO professionInfoDTO = null
        if(CollectionUtil.isNotEmpty(professionInfoList)){
            professionInfoDTO = professionInfoList.get(0)
        }
        if(Objects.isNull(professionInfoDTO)){
            professionInfoDTO = new ProfessionInfoClientDTO()
            professionInfoDTO.setProfessionType(1)
            professionInfoDTO.setProfessionName("医生")
        }
        return professionInfoDTO
    }
}

package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.google.common.collect.Sets
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import com.jdh.user.front.jsf.export.dto.price.*
import org.apache.commons.collections.MapUtils

import javax.annotation.Resource

/**
 * 定向图文提单卡内容输出-便捷复诊
 * zhangkai317
 */
class SubmitOrderCardExamineMinuteService extends SingletonScript {


    @Resource
    private FinalPriceExportRpc finalPriceExportRpc;

    /**
     * 提单卡优惠类型-活动配型
     */
    private static final Set<String> CARD_DISCOUNT_ACTIVITY_TYPE_LIST = Sets.newHashSet("jdNewUser",
            "largeJdNewUser","videoDiagNewUser","videoDiagNewUserCanJoin","zhanWaiNewUserOfPlatform","zhanWaiNewUserOfDoctor");

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        Map<String, DoctorServiceInfoClientDTO> doctorInfoDetailServiceMap = context.findContextVal("doctorInfoDetailServiceMap",Map.class) as Map<String, DoctorServiceInfoClientDTO>
        Map<String, DoctorServiceInfoClientDTO> doctorInfoDetailServiceOfSkuMap = context.findContextVal("doctorInfoDetailServiceOfSkuMap",Map.class) as Map<String, DoctorServiceInfoClientDTO>
        Boolean examineMinutelyBl = context.findContextVal("examineMinutely",Boolean.class) as Boolean
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = context.findContextVal("doctorInfoDetail",DoctorInfoDetailClientDTO.class) as DoctorInfoDetailClientDTO
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        Long skuId = paramVal.getSkuId()
        if(!Objects.equals(examineMinutelyBl,Boolean.TRUE) || MapUtils.isEmpty(doctorInfoDetailServiceMap)){
            return null
        }
        DoctorServiceInfoClientDTO finalService = null
        if(Objects.isNull(skuId)){
            DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorInfoDetailServiceMap.get("1_0_examineMinutely")
            finalService = doctorServiceInfoClientDTO;
        }else{
            DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorInfoDetailServiceOfSkuMap.get(String.valueOf(skuId))
            Boolean isExamineMinutely = Objects.equals(doctorServiceInfoClientDTO.getServiceType(),1) &&
                    Objects.equals(doctorServiceInfoClientDTO.getBusinessTypeId(),0) &&
                    Objects.equals(doctorServiceInfoClientDTO.getSceneCode(),"examineMinutely")
            if(!isExamineMinutely){
                return null
            }
            // 有sku的情况
            finalService = doctorInfoDetailServiceOfSkuMap.get(String.valueOf(skuId))
        }
        logger.info("SubmitOrderCardExamineMinuteService-->finalService:{}", JsonUtil.toJSONString(finalService))
        if(Objects.isNull(finalService)){
            return null
        }
        showSkuInfoDTO.setAutoSelectCoupon(true)
        showSkuInfoDTO.setSupportCoupon(true)
        showSkuInfoDTO.setDoctorHeadPic(doctorInfoDetailClientDTO.getDoctorHeadPic())
        showSkuInfoDTO.setScene(128)
        showSkuInfoDTO.setTitle("便捷复诊-3次追问")
        showSkuInfoDTO.setSubtitle("48小时内追问3次，及时调整治疗方案")
        showSkuInfoDTO.setBeneficialId(null)
        showSkuInfoDTO.setRightsTotalNum(null)
        showSkuInfoDTO.setRightsResidueNum(null)
        showSkuInfoDTO.setBeneficialProvider(null)
        showSkuInfoDTO.setSkuImage("https://img13.360buyimg.com/imagetools/jfs/t1/192703/39/26471/3999/63105d65E4752e41e/72a4e778388c7481.png")

        Map<String,String> extendData = showSkuInfoDTO.getExtendsInfo()
        if(MapUtils.isEmpty(extendData)){
            extendData = Maps.newHashMap()
        }
        extendData.put("detailLinkText","详细服务说明")
        extendData.put("doctorId",String.valueOf(doctorInfoDetailClientDTO.getDoctorId()))
        extendData.put("pricePrefix","￥")
        extendData.put("diagType","10000")

        showSkuInfoDTO.setExtendsInfo(extendData)

        showSkuInfoDTO.setSkuId(finalService.getSkuId())
        showSkuInfoDTO.setPrice(finalService.getOriginPrice())
        showSkuInfoDTO.setOriginalPrice(finalService.getOriginPrice())
//        ProfessionInfoClientDTO professionInfoDTO = getDoctorProfessionInfoClientDTO(doctorInfoDetailClientDTO)
        extendData.put("unit","/48小时")

        extendData.put("detailLinkUrl","https://cont.jd.com/content/12079736?source=proxy")
        JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
        jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
        jdhFinalPriceParam.setChannel(paramVal.getChannel());
        jdhFinalPriceParam.setUserPin(paramVal.getUserPin());
        jdhFinalPriceParam.setTenantId(paramVal.getTenantType());
        jdhFinalPriceParam.setCalculateType("order");
        if(Objects.nonNull(paramVal.getPatientId())){
            jdhFinalPriceParam.setPatientId(String.valueOf(paramVal.getPatientId()));
        }
        jdhFinalPriceParam.setDiseaseDesc(paramVal.getDiseaseDesc());
        if(Objects.nonNull(paramVal.getDepartmentCode())){
            jdhFinalPriceParam.setSecondDepartmentId(Integer.valueOf(String.valueOf(paramVal.getDepartmentCode())));
        }
        List<JdhFinalPriceSkuParam> skuParamList = Lists.newArrayList();
        JdhFinalPriceSkuParam jdhFinalPriceSkuParam = new JdhFinalPriceSkuParam();
        jdhFinalPriceSkuParam.setSkuId(String.valueOf(showSkuInfoDTO.getSkuId()));
        jdhFinalPriceSkuParam.setBusinessScene(showSkuInfoDTO.getScene());
        skuParamList.add(jdhFinalPriceSkuParam);
        jdhFinalPriceParam.setSkuParamList(skuParamList);
        logger.info("调用到手价接口,SubmitOrderCardExamineMinuteService.run.119");
        JdhFinalPriceResultDTO jdhFinalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
        if(Objects.nonNull(jdhFinalPriceResultDTO) &&
                MapUtils.isNotEmpty(jdhFinalPriceResultDTO.getFeeMap()) &&
                Objects.nonNull(jdhFinalPriceResultDTO.getFeeMap().get(String.valueOf(showSkuInfoDTO.getSkuId())))){
            JdhFinalPriceSkuFeeDetailDTO finalPrice = jdhFinalPriceResultDTO.getFeeMap().get(String.valueOf(showSkuInfoDTO.getSkuId()));
            showSkuInfoDTO.setPrice(finalPrice.getFinalPrice());
            showSkuInfoDTO.setCanUseCouponList(finalPrice.getCanUseCouponList());
            showSkuInfoDTO.setCanNotUseCouponList(finalPrice.getCanNotUseCouponList());
            List<JdhFinalPriceSkuFeeItemDTO> feeList = finalPrice.getFeeList();
            if(CollectionUtil.isNotEmpty(feeList)){
                for(JdhFinalPriceSkuFeeItemDTO fee : feeList){
                    // 平台服务费
                    if(Objects.equals("platformServiceFee",fee.getFeeType())){
                        showSkuInfoDTO.setExtraPrice(fee.getPrice());
                        continue;
                    }
                    // 平台立减
                    if(Objects.equals("platformDiscountFee",fee.getFeeType())){
                        showSkuInfoDTO.setDiscountPrice(fee.getPrice());
                        continue;
                    }
                    // plus抵扣
                    if(Objects.equals("plusBeneficial",fee.getFeeType())){
                        showSkuInfoDTO.setCouponDiscountType("plus");
                        showSkuInfoDTO.setCouponDiscountPrice(fee.getPrice());
                        continue;
                    }
                    // plus抵扣
                    if(Objects.equals("jdCoupon",fee.getFeeType())){
                        showSkuInfoDTO.setCouponDiscountType("coupon");
                        showSkuInfoDTO.setCouponDiscountPrice(fee.getPrice());
                        continue;
                    }
                    if(CARD_DISCOUNT_ACTIVITY_TYPE_LIST.contains(fee.getFeeType())){
                        showSkuInfoDTO.setCouponDiscountType("activity");
                        showSkuInfoDTO.setCouponDiscountPrice(fee.getPrice());
                        continue;
                    }
                    showSkuInfoDTO.setCouponDiscountType("coupon");
                    showSkuInfoDTO.setCouponDiscountPrice(BigDecimal.ZERO);
                }
            }
        }
        if(showSkuInfoDTO.getPrice().compareTo(showSkuInfoDTO.getOriginalPrice()) == -1){
            showSkuInfoDTO.setInitialPrice(showSkuInfoDTO.getOriginalPrice())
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

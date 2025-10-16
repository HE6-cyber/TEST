package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FrontNethpDiscountDiagFeeDTO
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorPracticeAchievementClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.detail.DoctorServiceBasicClientDTO
import com.jdh.user.front.jsf.export.dto.coupon.CouponDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam
import org.apache.commons.collections.MapUtils
import org.springframework.beans.factory.annotation.Autowired

import java.math.RoundingMode
import java.util.function.Function
import java.util.stream.Collectors

/**
 * 优选医生卡片推出
 * zhangkai317
 */
class SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorV2Script extends SingletonScript {


    private static final String SUBTITLE_ICON = "https://img13.360buyimg.com/imagetools/jfs/t1/216538/15/27268/912/6461a2f0Fc2722abd/45bcacee9875061e.png"

    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        Map<String, String> directedAlgorithmExperimentMap = context.findContextVal("directedAlgorithmExperimentMap",Map.class);
        // 医生数据
        NethpDoctorCombinedDTO nethpDoctorCombinedDTO = context.findContextVal("recommendDoctorInfo",NethpDoctorCombinedDTO.class)
        if(Objects.isNull(nethpDoctorCombinedDTO)){
            return null
        }
        // 疾病方向
        Map<String,Object> recommendDiseaseDomain = context.findContextVal("recommendDiseaseDomain",Map.class) as Map<String,Object>
        // 接诊数量
        DoctorPracticeAchievementClientDTO practiceAchievementClientDTO = context.findContextVal("recommendDoctorAcceptsTotalNum",DoctorPracticeAchievementClientDTO.class)
        // 平台价
//        FrontNethpPlatformDiagFeeDTO extraPriceInfo = context.findContextVal("directedDoctorExtraPrice",FrontNethpPlatformDiagFeeDTO.class)
        // 优惠价
        FrontNethpDiscountDiagFeeDTO discountPriceInfo = context.findContextVal("directedDoctorDiscountPrice", FrontNethpDiscountDiagFeeDTO.class)
        // 医生标签
        List<EntityTagRelationDTO> doctorInfoTags = context.findContextVal("recommendDoctorInfoTags",List.class) as List<EntityTagRelationDTO>
        // 推荐医生ab
        List<String> reportAbSet = context.findContextVal("reportAbSet",List.class) as List<String>
//        String directedDoctorExtraUuid = context.findContextVal("directedDoctorExtraUuid",String.class)
        String individualPriceId = context.findContextVal("individualPriceId",String.class)
        String logId = context.findContextVal("logId",String.class)
        // 医生服务
        DoctorServiceBasicClientDTO doctorServiceBasicClientDTO = context.findContextVal("recommendDoctorService",DoctorServiceBasicClientDTO.class);
        if(Objects.isNull(doctorServiceBasicClientDTO)){
            return null
        }
        String serviceKey = doctorServiceBasicClientDTO.getServiceType() + "_"+ doctorServiceBasicClientDTO.getBusinessType() + "_" + doctorServiceBasicClientDTO.getSceneCode()
        if(Objects.equals(serviceKey,"1_0_sessionRound")){
            showSkuInfoDTO.setScene(127)
        }else if(Objects.equals(serviceKey,"1_0_basic")){
            showSkuInfoDTO.setScene(67)
        }else{
            return null
        }
        Map<String,Object> extendDataInfo = showSkuInfoDTO.getExtendsDataInfo()
        logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorV2Script-showSkuInfoDTO.getExtendsInfo:{}",JsonUtil.toJSONString(showSkuInfoDTO.getExtendsDataInfo()))
        if(Objects.isNull(extendDataInfo)){
            extendDataInfo = Maps.newHashMap()
        }
        showSkuInfoDTO.setAutoSelectCoupon(true)
        showSkuInfoDTO.setDoctorId(nethpDoctorCombinedDTO.getDocId())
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
        if(Objects.nonNull(discountPriceInfo)){
            showSkuInfoDTO.setExtraPrice(discountPriceInfo.getFeePrice())
            showSkuInfoDTO.setDiscountPrice(discountPriceInfo.getPrice())
            if(discountPriceInfo.getFeePrice().compareTo(discountPriceInfo.getPrice()) == -1){
                showSkuInfoDTO.setDiscountPrice(discountPriceInfo.getFeePrice())
            }
            String platformDiscountChainName = directedAlgorithmExperimentMap.get("platformDiscountChainName");
            extendDataInfo.get("platformDiscountChainName",StringUtil.isNotBlank(platformDiscountChainName) ? platformDiscountChainName : "predictBatch_0")
            if(showSkuInfoDTO.getDiscountPrice().compareTo(BigDecimal.ZERO) > 0) {
                extendDataInfo.put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png")
                extendDataInfo.put("discountLabelDesc", "立减" + showSkuInfoDTO.getDiscountPrice())
            }
            BigDecimal price = showSkuInfoDTO.getPrice().add(discountPriceInfo.getFeePrice()).subtract(discountPriceInfo.getPrice());
            if(price.compareTo(BigDecimal.ZERO) < 0){
                showSkuInfoDTO.setPrice(BigDecimal.ZERO);
            }else{
                showSkuInfoDTO.setPrice(price);
            }
            extendDataInfo.put("platformServiceFeeUuid",discountPriceInfo.getUniqueId())
            extendDataInfo.put("platformDeductionAssetUuid",individualPriceId)
        }

        Map<String,Object> doctorInfo = Maps.newHashMap()

        List<Map<String,Object>> subList = Lists.newArrayList()
        Map<String,Object> sub1 = Maps.newHashMap()
        sub1.put("icon",SUBTITLE_ICON)
        logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorV2Script-->:practiceAchievementClientDTO:{}",JsonUtil.toJSONString(practiceAchievementClientDTO))
        if(MapUtils.isNotEmpty(recommendDiseaseDomain) && Objects.nonNull(recommendDiseaseDomain.get("diseaseDomainName")) && Objects.nonNull(practiceAchievementClientDTO)){
            String diseaseDomainName = recommendDiseaseDomain.get("diseaseDomainName") as String
            sub1.put("text","擅长处理<span>"+diseaseDomainName+"</span>问题")
            doctorInfo.put("doctorPracticeNum",practiceAchievementClientDTO.getScore())
            BigDecimal num = new BigDecimal(practiceAchievementClientDTO.getScore())
            BigDecimal divisor = new BigDecimal("5")
            BigDecimal result = num.divide(divisor, 0, RoundingMode.UP)
            // 将结果转换为Integer类型
            Integer sc = result.intValueExact()
            if(Objects.equals(sc,0)){
                sub1.put("text","擅长处理<span>"+diseaseDomainName+"</span>问题")
            }else if(sc > 100000){
                sub1.put("text","线上帮助过超10万名<span>"+diseaseDomainName+"</span>患者")
            }else if(sc > 10000 && sc <= 100000){
                sub1.put("text","线上帮助过超"+(sc/10000)+"万名<span>"+diseaseDomainName+"</span>患者")
            }else if(sc > 10 && sc <= 10000){
                sub1.put("text","线上帮助过超"+(sc-(sc%10))+"名<span>"+diseaseDomainName+"</span>患者")
            }else{
                sub1.put("text","线上帮助过超"+sc+"名<span>"+diseaseDomainName+"</span>患者")
            }
            subList.add(sub1)
        }else if(MapUtils.isNotEmpty(recommendDiseaseDomain) && Objects.nonNull(recommendDiseaseDomain.get("diseaseDomainName"))){
            String diseaseDomainName = recommendDiseaseDomain.get("diseaseDomainName") as String
            sub1.put("text","擅长处理<span>"+diseaseDomainName+"</span>问题")
            subList.add(sub1)
        }
        if(CollectionUtil.isNotEmpty(doctorInfoTags)){
            Map<String,Object> sub2 = Maps.newHashMap()
            sub2.put("icon",SUBTITLE_ICON)

            Map<String,EntityTagRelationDTO> tagMap = doctorInfoTags.stream().collect(Collectors.toMap(EntityTagRelationDTO::getTagId, Function.identity()))
            // 专科前十标签
            EntityTagRelationDTO tag10573 = tagMap.get("10573")
            // 百强标签
            EntityTagRelationDTO tag10572 = tagMap.get("10572")
            if(Objects.nonNull(tag10573)){
                sub2.put("text",tag10573.getTagName()+"医院")
                subList.add(sub2)
            }else if(Objects.nonNull(tag10572)){
                sub2.put("text",tag10572.getTagName()+"医院")
                subList.add(sub2)
            }
            // 好医生标签
            EntityTagRelationDTO tag10579 = tagMap.get("10579")
            if(Objects.nonNull(tag10579)){
                doctorInfo.put("goodDoctorTag",tag10579.getTagName())
            }
        }
        showSkuInfoDTO.setSubtitleList(subList)
        doctorInfo.put("doctorId",nethpDoctorCombinedDTO.getDocId())
        doctorInfo.put("doctorName",nethpDoctorCombinedDTO.getDocName())
        doctorInfo.put("doctorTitle",nethpDoctorCombinedDTO.getDocTitleName())
        doctorInfo.put("hospitalName",nethpDoctorCombinedDTO.getHospitalName())
        doctorInfo.put("online","1")
        if(Objects.equals(nethpDoctorCombinedDTO.hospitalGrade,3)){
            doctorInfo.put("hospitalLevelTag","三甲")
        }
//        if(Objects.equals(context.getScene(),"118_new2")){
//            extendDataInfo.put("leavePopUpWindowType","preferredForYouLeave")
//        }
        extendDataInfo.put("cardStyle","6")
        extendDataInfo.put("doctorInfo",doctorInfo)
        extendDataInfo.put("submitOrderFeeFloatWindow","show")
        extendDataInfo.put("discountLabelImg","https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png")
        if(CollectionUtil.isNotEmpty(reportAbSet)){
            extendDataInfo.put("reportAbSet",reportAbSet)
        }
        if(StringUtil.isNotBlank(logId)){
            extendDataInfo.put("logId",logId)
        }
        if(StringUtil.isNotBlank(individualPriceId)){
            extendDataInfo.put("individualPriceId",individualPriceId)
        }
//        if(Objects.equals(context.getScene(),"118_new2")){
//            extendDataInfo.put("submitOrderLargePayButton","true")
//            extendDataInfo.put("isShowCarePayPrice","true")
//            extendDataInfo.put("leavePopUpWindowType","directedDoctorLeave")
//        }
//        if(Objects.equals(context.getScene(),"118_new1")){
//            extendDataInfo.put("isShowPriceDetail","true")
//        }
        showSkuInfoDTO.setExtendsDataInfo(extendDataInfo)

        dealFinalPrice(paramVal, nethpDoctorCombinedDTO, showSkuInfoDTO, extendDataInfo);

        logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorV2Script-->result:{}", JsonUtil.toJSONString(showSkuInfoDTO))
        return showSkuInfoDTO
    }

    private void dealFinalPrice(SubmitOrderCardParam submitOrdersCardParam, NethpDoctorCombinedDTO nethpDoctorCombinedDTO, DoctorServiceCard showSkuInfoDTO, Map<String,String> extendData) {
        PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(submitOrdersCardParam.getUserPin());
        if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
            extendData.put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
        }
        if (!Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) && !Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
            return;
        }

        // 调用到手价接口
        JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
        jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
        jdhFinalPriceParam.setChannel(submitOrdersCardParam.getChannel());
        jdhFinalPriceParam.setUserPin(submitOrdersCardParam.getUserPin());
        jdhFinalPriceParam.setTenantId(nethpDoctorCombinedDTO.getTenantId());
        jdhFinalPriceParam.setCalculateType("order");
        JdhFinalPriceSkuParam jdhFinalPriceSkuParam = new JdhFinalPriceSkuParam();
        jdhFinalPriceSkuParam.setSkuId(String.valueOf(showSkuInfoDTO.getSkuId()));
        jdhFinalPriceSkuParam.setBusinessScene(showSkuInfoDTO.getScene());
        // 团队没有平台立减和加费，chainName不给值
//        if (Objects.equals("JD8888", doctorDiag.getTenantId())) {
//            jdhFinalPriceSkuParam.setPlatformDiscountChainName("predictBatch_00");
//        }
        jdhFinalPriceParam.setSkuParamList(Lists.newArrayList(jdhFinalPriceSkuParam));
        logger.info("调用到手价接口,SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorV2Script.dealFinalPrice.246");
        JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
        JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(showSkuInfoDTO.getSkuId()));
        showSkuInfoDTO.setPrice(feeDetailDTO.getFinalPrice());
        showSkuInfoDTO.setCanUseCouponList(feeDetailDTO.getCanUseCouponList());
        showSkuInfoDTO.setCanNotUseCouponList(feeDetailDTO.getCanNotUseCouponList());
        extendData.put("finalPriceFlag", "jdhFinalPrice");
        showSkuInfoDTO.setCouponDiscountPrice(feeDetailDTO.getTotalDiscount());
        // 用nonCoupon兜底，无论有没有券，都返回一个值，否则前端价格无法正常展示
        showSkuInfoDTO.setCouponDiscountType("nonCoupon");
        // 根据最优券返回正确的couponDiscountType
        if (CollectionUtil.isNotEmpty(feeDetailDTO.getCanUseCouponList())) {
            for (CouponDTO couponDTO : feeDetailDTO.getCanUseCouponList()) {
                if (Objects.nonNull(couponDTO.getSelected()) && couponDTO.getSelected()) {
                    if (Objects.equals(11, couponDTO.getCouponType())) {
                        showSkuInfoDTO.setCouponDiscountType("coupon");
                    } else if (Objects.equals(21, couponDTO.getCouponType())) {
                        showSkuInfoDTO.setCouponDiscountType("activity");
                    } else if (Objects.equals(31, couponDTO.getCouponType())) {
                        showSkuInfoDTO.setCouponDiscountType("plus");
                    }
                }
            }
        }
    }

    /**
     * plus v2.0实验
     * @param userPin
     * @return
     */
    private PageTouchstoneResult grayOfPlusV2(String userPin){
        //开始灰度
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName("plusv2");
        dto.setPin(userPin==null? GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        logger.info("SubmitOrderCardAssemblyGraphicOptimalChoiceDoctorV2Script.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }
}

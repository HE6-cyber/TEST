package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.google.common.collect.Sets
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.medicine.inventory.export.dto.DoctorSkuInfoDTO
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityRequest
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityResponse
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.rpc.inventory.insurance.InsuranceExportServiceRpc
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO
import com.jdh.user.front.jsf.export.dto.price.*
import org.apache.commons.collections.MapUtils
import org.springframework.beans.factory.annotation.Autowired

import javax.annotation.Resource

/**
 * 定向图文提单卡内容输出-千人千价
 * zhangkai317
 */
class SubmitOrderCardAssemblyGraphicV4Service extends SingletonScript {

    // 精神科二级科室
    @Resource
    private FinalPriceExportRpc finalPriceExportRpc;

    @Autowired
    private InsuranceExportServiceRpc insuranceExportServiceRpc;
    @Autowired
    private VegaService vegaService;
    @Autowired
    private GrayscaleService grayscaleService;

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
        Map<String, DoctorSkuInfoDTO> activitySkuMap = context.findContextVal("activitySkuMap",Map.class) as Map<String, DoctorSkuInfoDTO>
        Map<String, DoctorSkuInfoDTO> activitySkuSceneCodeMap = context.findContextVal("activitySkuSceneCodeMap",Map.class) as Map<String, DoctorSkuInfoDTO>
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = context.findContextVal("doctorInfoDetail",DoctorInfoDetailClientDTO.class) as DoctorInfoDetailClientDTO
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        if(MapUtils.isEmpty(doctorInfoDetailServiceMap) || Objects.isNull(doctorInfoDetailClientDTO)){
            return showSkuInfoDTO
        }
        PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(paramVal.getUserPin());

        Long skuId = paramVal.getSkuId()
        DoctorServiceInfoClientDTO finalService = null
        DoctorSkuInfoDTO activity = null;
        if(Objects.isNull(skuId)){
            // 没有skuId的情况 筛选出最低价格
            // 先看有没有义诊服务
            if(MapUtils.isNotEmpty(activitySkuSceneCodeMap)){
                for(String activitySkuSceneCodeKey : activitySkuSceneCodeMap.keySet()){
                    // 现阶段只有普通图文有义诊
                    if(activitySkuSceneCodeKey.contains("1_0_basic")){
                        activity = activitySkuSceneCodeMap.get(activitySkuSceneCodeKey)
                        finalService = doctorInfoDetailServiceMap.get(activitySkuSceneCodeKey)
                        break
                    }
                }
            }
            // 当义诊活动为空时，找最低价
            if(Objects.isNull(activity)){
                // 先找出图文的sku
                DoctorServiceInfoClientDTO sessionRound = null
                DoctorServiceInfoClientDTO basic = null
                for(String s : doctorInfoDetailServiceMap.keySet()){
                    if(s.contains("1_0_sessionRound")){
                        sessionRound = doctorInfoDetailServiceMap.get(s)
                    }
                    if(s.contains("1_0_basic")){
                        basic = doctorInfoDetailServiceMap.get(s)
                    }
                }
                // 设置优先级 限次图文127>普通定向图文67（非医定向图文318）
                if(Objects.nonNull(sessionRound)){
                    finalService = sessionRound
                }else if(Objects.nonNull(basic)){
                    finalService = basic
                }
            }
        }else{
            DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorInfoDetailServiceOfSkuMap.get(String.valueOf(skuId))
            Boolean isImage = (Objects.equals(doctorServiceInfoClientDTO.getServiceType(),1) &&
                    Objects.equals(doctorServiceInfoClientDTO.getBusinessTypeId(),0)) &&(
                    Objects.equals(doctorServiceInfoClientDTO.getSceneCode(),"basic") ||
                    Objects.equals(doctorServiceInfoClientDTO.getSceneCode(),"sessionRound"))
            if(!isImage){
                return null
            }
            // 有sku的情况
            if(MapUtils.isNotEmpty(activitySkuSceneCodeMap) && Objects.nonNull(activitySkuMap.get(String.valueOf(skuId)))){
                activity = activitySkuMap.get(String.valueOf(skuId))
            }
            finalService = doctorInfoDetailServiceOfSkuMap.get(String.valueOf(skuId))
        }
        logger.info("SubmitOrderCardAssemblyGraphicV4Service-->finalService:{}", JsonUtil.toJSONString(finalService))
        if(Objects.isNull(finalService)){
            return null
        }

        showSkuInfoDTO.setAutoSelectCoupon(true)
        showSkuInfoDTO.setSupportCoupon(true)
        showSkuInfoDTO.setDoctorHeadPic(doctorInfoDetailClientDTO.getDoctorHeadPic())
        showSkuInfoDTO.setTitle("图文问诊")
        showSkuInfoDTO.setBeneficialId(null)
        showSkuInfoDTO.setRightsTotalNum(null)
        showSkuInfoDTO.setRightsResidueNum(null)
        showSkuInfoDTO.setBeneficialProvider(null)
        showSkuInfoDTO.setSkuImage("https://img12.360buyimg.com/imagetools/jfs/t1/333216/13/14565/2762/68cb808fFa4d5ae8e/00d20a3aa8a24459.png")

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
        ProfessionInfoClientDTO professionInfoDTO = getDoctorProfessionInfoClientDTO(doctorInfoDetailClientDTO)
        String serviceStr = finalService.getServiceTypeId()+"_"+finalService.getBusinessTypeId()+"_"+finalService.getSceneCode()

        String serviceTimeStr = "30分钟"
        if(Objects.equals(doctorInfoDetailClientDTO.getJobType(),1)){
            serviceTimeStr = "48小时"
        }
        extendData.put("unit","/"+serviceTimeStr)
        // 有义诊活动
        if(Objects.nonNull(activity)){
            showSkuInfoDTO.setScene(65)
            showSkuInfoDTO.setActivityId(activity.getActivityId())
            showSkuInfoDTO.setSkuId(activity.getRelationSku())
            showSkuInfoDTO.setPrice(activity.getActivityPrice())
            Integer roundTimes = 5
            if(Objects.nonNull(activity.getRoundTimes())){
                roundTimes = activity.getRoundTimes()
            }
            extendData.put("unit","/48小时")
            if(Objects.equals(ProfessionTypeEnum.PROFESSION_DOCTOR.getType(),professionInfoDTO.getProfessionType())){
                showSkuInfoDTO.setTitle("图文义诊-"+roundTimes+"轮次")
                showSkuInfoDTO.setSubtitle("48小时内，"+roundTimes+"次随时提问，支持回看")
            }else{
                showSkuInfoDTO.setTitle("图文咨询")
                showSkuInfoDTO.setSubtitle("48小时内，"+roundTimes+"次随时提问，支持回看")
            }
            extendData.put("detailLinkUrl","https://cont.jd.com/content/12080015?source=proxy")
            extendData.put("doctorServiceSkuId",String.valueOf(finalService.getSkuId()))
            extendData.remove("platformDiscountChainName")
            return showSkuInfoDTO
        }
        // 再看有没有5轮次的服务
        if(Objects.equals(serviceStr,"1_0_sessionRound")){
            showSkuInfoDTO.setScene(127)
            showSkuInfoDTO.setTitle("图文问诊-5次追问")
            showSkuInfoDTO.setSubtitle("48小时内，5次随时提问，支持回看")
            extendData.put("detailLinkUrl","https://cont.jd.com/content/12079737?source=proxy")
            extendData.put("unit","/48小时")
        }else if(!Objects.equals(ProfessionTypeEnum.PROFESSION_DOCTOR.getType(),professionInfoDTO.getProfessionType()) &&
                Objects.equals(serviceStr,"1_0_basic")){
            showSkuInfoDTO.setScene(318)
            showSkuInfoDTO.setTitle("图文咨询")
            showSkuInfoDTO.setSubtitle("48小时内不限次沟通")
            extendData.put("detailLinkUrl","https://cont.jd.com/content/12080014?source=proxy")
            extendData.remove("platformDiscountChainName")
        }else if(Objects.equals(serviceStr,"1_0_basic")){
            CheckPolicyEligibilityRequest checkPolicyEligibilityRequest = new CheckPolicyEligibilityRequest();
            checkPolicyEligibilityRequest.setUserPin(context.getUserPin());
            checkPolicyEligibilityRequest.setSkuId(finalService.getSkuId());
            checkPolicyEligibilityRequest.setPolicyTypeId("timelyShield");
            CheckPolicyEligibilityResponse checkPolicyEligibilityResponse = insuranceExportServiceRpc.checkPolicyEligibility(checkPolicyEligibilityRequest);
            if(Objects.nonNull(checkPolicyEligibilityResponse) && Objects.equals(checkPolicyEligibilityResponse.isEligible(),Boolean.TRUE)){
                Map<String,Object> insuranceContent = Maps.newHashMap();
                insuranceContent.put("icon","https://img13.360buyimg.com/imagetools/jfs/t1/132846/38/52492/4481/67502146F710766f5/2fac0b4cbd9940a3.png")
                insuranceContent.put("text","免费赠送·1小时内接诊·超时赔付")
                insuranceContent.put("jumpIcon","https://img14.360buyimg.com/imagetools/jfs/t1/222199/19/48453/368/673d9d6fFd9bf6792/0ac0404453ffcbdf.png")
                insuranceContent.put("jumpUrl","https://pro.m.jd.com/mall/active/BU7FEWvhhysMD6pMM5AbZqmW2kF/index.html?showhead=no")
                extendData.put("policyTypeId","timelyShield")
                extendData.put("insuranceContent",JsonUtil.toJSONString(insuranceContent))
            }
            showSkuInfoDTO.setScene(67)
            showSkuInfoDTO.setTitle("图文问诊")
            showSkuInfoDTO.setSubtitle(serviceTimeStr+"内不限次沟通")
            extendData.put("detailLinkUrl","https://cont.jd.com/content/12079736?source=proxy")
        }else{
            return null
        }
        showSkuInfoDTO.setFeeType("platformFee")
        showSkuInfoDTO.setExtraType("image")
        showSkuInfoDTO.setSceneType("image")

        if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
            extendData.put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
        }
//        extendData.put("submitOrderFeeFloatWindow","show")
//        extendData.put("discountLabelImg","https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png")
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
        jdhFinalPriceSkuParam.setPlatformDiscountChainName(extendData.get("platformDiscountChainName"));
        skuParamList.add(jdhFinalPriceSkuParam);
        jdhFinalPriceParam.setSkuParamList(skuParamList);
        logger.info("调用到手价接口,SubmitOrderCardAssemblyGraphicV4Service.run.241");
        JdhFinalPriceResultDTO jdhFinalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
        if(Objects.nonNull(jdhFinalPriceResultDTO) &&
                MapUtils.isNotEmpty(jdhFinalPriceResultDTO.getFeeMap()) &&
                Objects.nonNull(jdhFinalPriceResultDTO.getFeeMap().get(String.valueOf(showSkuInfoDTO.getSkuId())))){
            JdhFinalPriceSkuFeeDetailDTO finalPrice = jdhFinalPriceResultDTO.getFeeMap().get(String.valueOf(showSkuInfoDTO.getSkuId()));
            showSkuInfoDTO.setPrice(finalPrice.getFinalPrice());
            showSkuInfoDTO.setCanUseCouponList(finalPrice.getCanUseCouponList());
            showSkuInfoDTO.setCanNotUseCouponList(finalPrice.getCanNotUseCouponList());
            if (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
                // PlusV2，走到手价时，返回到手价标识
                extendData.put("finalPriceFlag", "jdhFinalPrice");
            }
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
                        Map<String,Object> feeExtendDataMap = fee.getExtendData()
                        if(MapUtils.isNotEmpty(feeExtendDataMap)){
                            String uniqueId = feeExtendDataMap.get("platformDeductionAssetUuid");
                            String individualPriceId = feeExtendDataMap.get("platformDiscountFeeBurialPoint");
                            extendData.put("uniqueId",uniqueId);
                            extendData.put("individualPriceId",individualPriceId);
                            extendData.put("platformDiscountFeeBurialPoint",individualPriceId);
                        }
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
//            Map<String, Object> extendMap = finalPrice.getExtendMap();
//            if (MapUtils.isNotEmpty(extendMap) && extendMap.containsKey("qianRenExtendData")) {
//                Map<String, String> qianRenExtendData = (Map<String, String>) extendMap.get("qianRenExtendData");
//                String uniqueId = qianRenExtendData.get("uniqueId");
//                String individualPriceId = qianRenExtendData.get("individualPriceId");
//                extendData.put("uniqueId",uniqueId)
//                extendData.put("individualPriceId",individualPriceId)
//                extendData.put("platformDiscountFeeBurialPoint",individualPriceId)
//            }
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
        logger.info("SubmitOrderCardAssemblyGraphicV4Service.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }
}

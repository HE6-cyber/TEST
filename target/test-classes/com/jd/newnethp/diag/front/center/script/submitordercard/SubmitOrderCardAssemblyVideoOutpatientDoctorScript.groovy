package com.jd.newnethp.diag.front.center.script.submitordercard


import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.google.common.collect.Sets
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.DateUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.base.common.util.StringUtil
import com.jd.medicine.reservation.center.export.outpatienthall.dto.SimpleSchedulePlanCacheDTO
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO
import com.jdh.nethp.doctor.base.client.dto.doctorservice.detail.DoctorServiceBasicClientDTO
import com.jdh.user.front.jsf.export.dto.price.*
import org.apache.commons.collections.MapUtils
import org.springframework.beans.factory.annotation.Autowired

/**
 * 视频门诊医生卡推出
 * zhangkai317
 */
class SubmitOrderCardAssemblyVideoOutpatientDoctorScript extends SingletonScript {


    private static final String SUBTITLE_ICON = "https://img13.360buyimg.com/imagetools/jfs/t1/216538/15/27268/912/6461a2f0Fc2722abd/45bcacee9875061e.png"

    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;
    @Autowired
    private GrayscaleService grayscaleService;

    // 到手价接口返回的数据中是活动的FeeType，对应活动类型是99、95、96
    private static final Set<String> ACTIVITY_FEE_TYPE_SET = Sets.newHashSet("videoDiagNewUser", "videoDiagNewUserCanJoin", "zhanWaiNewUserOfPlatform", "zhanWaiNewUserOfDoctor");


    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);

        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        // 医生数据
        NethpDoctorCombinedDTO nethpDoctorCombinedDTO = context.findContextVal("recommendVideoDoctorInfo",NethpDoctorCombinedDTO.class)
        if(Objects.isNull(nethpDoctorCombinedDTO)){
            logger.info("SubmitOrderCardAssemblyVideoOutpatientDoctorScript->run,return2");
            return null
        }
        // 医生服务
        DoctorServiceBasicClientDTO doctorServiceBasicClientDTO = context.findContextVal("recommendVideoDoctorService",DoctorServiceBasicClientDTO.class);
        if(Objects.isNull(doctorServiceBasicClientDTO)){
            logger.info("SubmitOrderCardAssemblyVideoOutpatientDoctorScript->run,return3");
            return null
        }
        // 视频医生
        SimpleSchedulePlanCacheDTO recommendVideoDoctor = context.findContextVal("recommendVideoDoctor",SimpleSchedulePlanCacheDTO.class);
        if(Objects.isNull(recommendVideoDoctor)){
            logger.info("SubmitOrderCardAssemblyVideoOutpatientDoctorScript->run,return4");
            return null
        }
        String serviceKey = doctorServiceBasicClientDTO.getServiceType() + "_"+ doctorServiceBasicClientDTO.getBusinessType() + "_" + doctorServiceBasicClientDTO.getSceneCode()
        if(!Objects.equals(serviceKey,"2_35_videoScheduleDiag")){
            logger.info("SubmitOrderCardAssemblyVideoOutpatientDoctorScript->run,return5");
            return null
        }
        showSkuInfoDTO.setScene(680)
        Map<String,Object> extendDataInfo = showSkuInfoDTO.getExtendsDataInfo()
        logger.info("SubmitOrderCardAssemblyVideoOutpatientDoctorScript-showSkuInfoDTO.getExtendsInfo:{}",JsonUtil.toJSONString(showSkuInfoDTO.getExtendsDataInfo()))
        if(Objects.isNull(extendDataInfo)){
            extendDataInfo = Maps.newHashMap()
        }
        logger.info("SubmitOrderCardAssemblyVideoOutpatientDoctorScript-run")
        showSkuInfoDTO.setAutoSelectCoupon(true)
        showSkuInfoDTO.setSupportCoupon(true)
        showSkuInfoDTO.setDoctorHeadPic(nethpDoctorCombinedDTO.getDocHeadPic())
        showSkuInfoDTO.setTitle("")
        showSkuInfoDTO.setSkuId(doctorServiceBasicClientDTO.getSkuId())
        showSkuInfoDTO.setPrice(doctorServiceBasicClientDTO.getOriginPrice())
        showSkuInfoDTO.setOriginalPrice(doctorServiceBasicClientDTO.getOriginPrice())
        showSkuInfoDTO.setSceneCode(doctorServiceBasicClientDTO.getSceneCode())
        showSkuInfoDTO.setDoctorId(doctorServiceBasicClientDTO.getDocId())
        showSkuInfoDTO.setBeneficialId(null)
        showSkuInfoDTO.setRightsTotalNum(null)
        showSkuInfoDTO.setRightsResidueNum(null)
        showSkuInfoDTO.setBeneficialProvider(null)

        Map<String,Object> doctorInfo = Maps.newHashMap()

        List<Map<String,Object>> subList = Lists.newArrayList()
        Map<String,Object> sub1 = Maps.newHashMap()
        sub1.put("icon",SUBTITLE_ICON)
        sub1.put("text","专科医生，更对症、更专业")
        Map<String,Object> sub2 = Maps.newHashMap()
        sub2.put("icon",SUBTITLE_ICON)
        sub2.put("text","过往服务满意度100%")
        subList.add(sub1)
        subList.add(sub2)
        showSkuInfoDTO.setSubtitleList(subList)
        doctorInfo.put("doctorId",nethpDoctorCombinedDTO.getDocId())
        doctorInfo.put("doctorName",nethpDoctorCombinedDTO.getDocName())
        doctorInfo.put("doctorTitle",nethpDoctorCombinedDTO.getDocTitleName())
        doctorInfo.put("hospitalName",nethpDoctorCombinedDTO.getHospitalName())
        doctorInfo.put("scheduleId",recommendVideoDoctor.getScheduleId())
        doctorInfo.put("itemType",recommendVideoDoctor.getItemType())
        doctorInfo.put("planStartTime",recommendVideoDoctor.getTimeStart())
        doctorInfo.put("planEndTime",recommendVideoDoctor.getTimeEnd())
        doctorInfo.put("isVideoOutpatientPlan",true)
        doctorInfo.put("btnIcon","https://img14.360buyimg.com/imagetools/jfs/t1/257112/19/11765/671/6784d951F5d5eb546/6f0fb8afe61838d2.png")
        doctorInfo.put("videoPlanText", DateUtil.formatDate(recommendVideoDoctor.getTimeStart(), "MM月dd日HH:mm")+"-"+DateUtil.formatDate(recommendVideoDoctor.getTimeEnd(), "HH:mm"))
        doctorInfo.put("online","1")
        if(Objects.equals(nethpDoctorCombinedDTO.hospitalGrade,3)){
            doctorInfo.put("hospitalLevelTag","三甲")
        }
        extendDataInfo.put("cardStyle","6")
        extendDataInfo.put("doctorInfo",doctorInfo)
        extendDataInfo.put("submitOrderFeeFloatWindow","show")

        showSkuInfoDTO.setExtendsDataInfo(extendDataInfo)

        try {
            PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(context.getUserPin());
            if(StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
                extendDataInfo.put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
            }
            if (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
                SubmitOrderCardParam cardParam = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
                JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
                jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
                jdhFinalPriceParam.setChannel(cardParam.getChannel());
                jdhFinalPriceParam.setUserPin(context.getUserPin());
                jdhFinalPriceParam.setTenantId(nethpDoctorCombinedDTO.getTenantId());
                jdhFinalPriceParam.setCalculateType("order");
                JdhFinalPriceSkuParam jdhFinalPriceSkuParam = new JdhFinalPriceSkuParam();
                jdhFinalPriceSkuParam.setSkuId(String.valueOf(showSkuInfoDTO.getSkuId()));
                jdhFinalPriceSkuParam.setBusinessScene(showSkuInfoDTO.getScene());
                if (Objects.equals("JD8888", nethpDoctorCombinedDTO.getTenantId())) {
                    jdhFinalPriceSkuParam.setPlatformDiscountChainName("predictBatch_00");
                }
                jdhFinalPriceParam.setSkuParamList(Lists.newArrayList(jdhFinalPriceSkuParam));
                logger.info("调用到手价接口,SubmitOrderCardAssemblyVideoOutpatientDoctorScript.run.149");
                // 调用到手价接口
                JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
                Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
                JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(showSkuInfoDTO.getSkuId()));
                showSkuInfoDTO.setPrice(feeDetailDTO.getFinalPrice());
                showSkuInfoDTO.setCanUseCouponList(feeDetailDTO.getCanUseCouponList());
                showSkuInfoDTO.setCanNotUseCouponList(feeDetailDTO.getCanNotUseCouponList());
                extendDataInfo.put("finalPriceFlag", "jdhFinalPrice");

                showSkuInfoDTO.setCouponDiscountPrice(feeDetailDTO.getTotalDiscount());
                if (CollectionUtil.isNotEmpty(feeDetailDTO.getFeeList())) {
                    for (JdhFinalPriceSkuFeeItemDTO feeItemDTO : feeDetailDTO.getFeeList()) {
                        // 平台服务费
                        if (Objects.equals("platformServiceFee", feeItemDTO.getFeeType())) {
                            showSkuInfoDTO.setExtraPrice(feeItemDTO.getPrice());
                            continue;
                        }
                        // 平台立减
                        if (Objects.equals("platformDiscountFee", feeItemDTO.getFeeType())) {
                            showSkuInfoDTO.setDiscountPrice(feeItemDTO.getPrice());
                            if (showSkuInfoDTO.getDiscountPrice().compareTo(BigDecimal.ZERO) > 0) {
                                extendDataInfo.put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
                                extendDataInfo.put("discountLabelDesc", "立减" + showSkuInfoDTO.getDiscountPrice());
                            }
                            continue;
                        }
                        if (Objects.equals("jdCoupon", feeItemDTO.getFeeType())) {
                            showSkuInfoDTO.setCouponDiscountType("coupon");
                        } else if (ACTIVITY_FEE_TYPE_SET.contains(feeItemDTO.getFeeType())) {
                            showSkuInfoDTO.setCouponDiscountType("activity");
                        } else if (Objects.equals("plusBeneficial", feeItemDTO.getFeeType())) {
                            showSkuInfoDTO.setCouponDiscountType("plus");
                        }
                    }
                }
                // 千人千价埋点
                if (MapUtils.isNotEmpty(feeDetailDTO.getExtendMap()) && feeDetailDTO.getExtendMap().containsKey("qianRenExtendData")) {
                    Map<String, String> qianRenExtendData = (Map<String, String>) feeDetailDTO.getExtendMap().get("qianRenExtendData");
                    extendDataInfo.put("platformDiscountChainName", jdhFinalPriceSkuParam.getPlatformDiscountChainName());
                    extendDataInfo.put("uniqueId", qianRenExtendData.get("uniqueId"));
                    extendDataInfo.put("individualPriceId", qianRenExtendData.get("individualPriceId"));
                    extendDataInfo.put("platformDiscountFeeBurialPoint", qianRenExtendData.get("individualPriceId"));
                    extendDataInfo.put("platformServiceFeeUuid", qianRenExtendData.get("individualPriceId"));
                    extendDataInfo.put("platformDeductionAssetUuid", qianRenExtendData.get("individualPriceId"));
                }
            }
        } catch (Exception e) {
            logger.error("SubmitOrderCardAssemblyVideoOutpatientDoctorScript-->exception:{}", e)

        }

        logger.info("SubmitOrderCardAssemblyVideoOutpatientDoctorScript-->result:{}", JsonUtil.toJSONString(showSkuInfoDTO))



        return showSkuInfoDTO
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
        logger.info("SubmitOrderCardAssemblyVideoOutpatientDoctorScript.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }
}

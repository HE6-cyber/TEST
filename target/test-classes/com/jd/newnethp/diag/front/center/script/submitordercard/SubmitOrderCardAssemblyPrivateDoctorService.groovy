package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.google.common.collect.Sets
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc
import com.jd.newnethp.diag.front.center.service.vega.VegaService
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeItemDTO
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam
import org.apache.commons.collections.MapUtils
import org.springframework.beans.factory.annotation.Autowired

/**
 * 私人医生内容输出
 * zhangkai317
 */
class SubmitOrderCardAssemblyPrivateDoctorService extends SingletonScript {

    // 到手价接口返回的数据中是活动的FeeType，对应活动类型是99、95、96
    private static final Set<String> ACTIVITY_FEE_TYPE_SET = Sets.newHashSet("videoDiagNewUser", "videoDiagNewUserCanJoin", "zhanWaiNewUserOfPlatform", "zhanWaiNewUserOfDoctor");


    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;
    @Autowired
    private VegaService vegaService;
    // 精神科二级科室

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        DoctorSKUDTO doctorSku = context.findContextVal("doctorInfoService",DoctorSKUDTO.class);
        DoctorDiagDTO doctorDiag = context.findContextVal("doctorInfo", DoctorDiagDTO.class);
        SubmitOrderCardParam cardParam = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        logger.info("SubmitOrderCardAssemblyPrivateDoctorService-run")
        if(Objects.isNull(doctorSku)){
            return null;
        }

        showSkuInfoDTO.setSceneCode(doctorSku.getSceneCode())
        showSkuInfoDTO.setInitialPrice(doctorSku.getOriginPrice())
        showSkuInfoDTO.setSkuId(doctorSku.getSkuId())
        showSkuInfoDTO.setSkuImage("jfs/t1/195859/23/9484/3966/60d05bb6E18c4c5cc/1934a2cbe94695af.png")

        Map<String,String> extendData = Maps.newHashMap()
        extendData.put("privateDoctorType",doctorSku.getSceneCode().contains("privateDocTimesCard") ? "2" : "1")
        showSkuInfoDTO.setExtendsInfo(extendData)



        // 调用到手价接口
        JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
        jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
        jdhFinalPriceParam.setChannel(cardParam.getChannel());
        jdhFinalPriceParam.setUserPin(context.getUserPin());
        jdhFinalPriceParam.setTenantId(doctorDiag.getTenantId());
        jdhFinalPriceParam.setCalculateType("order");
        JdhFinalPriceSkuParam jdhFinalPriceSkuParam = new JdhFinalPriceSkuParam();
        jdhFinalPriceSkuParam.setSkuId(String.valueOf(showSkuInfoDTO.getSkuId()));
        jdhFinalPriceSkuParam.setBusinessScene(showSkuInfoDTO.getScene());
        // 私人医生没有千人千价
//        if (Objects.equals("JD8888", doctorDiag.getTenantId())) {
//            jdhFinalPriceSkuParam.setPlatformDiscountChainName(platformDiscountChainName);
//        }
        jdhFinalPriceParam.setSkuParamList(Lists.newArrayList(jdhFinalPriceSkuParam));
        logger.info("调用到手价接口,SubmitOrderCardAssemblyPrivateDoctorService.run.78");
        JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
        JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(showSkuInfoDTO.getSkuId()));
        showSkuInfoDTO.setPrice(feeDetailDTO.getFinalPrice());
        showSkuInfoDTO.setOriginalPrice(feeDetailDTO.getSkuPrice());
        showSkuInfoDTO.setCanUseCouponList(feeDetailDTO.getCanUseCouponList());
        showSkuInfoDTO.setCanNotUseCouponList(feeDetailDTO.getCanNotUseCouponList());
        extendData.put("finalPriceFlag", "jdhFinalPrice");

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
                        extendData.put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
                        extendData.put("discountLabelDesc", "立减" + showSkuInfoDTO.getDiscountPrice());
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
            extendData.put("platformDiscountChainName", jdhFinalPriceSkuParam.getPlatformDiscountChainName());
            extendData.put("uniqueId", qianRenExtendData.get("uniqueId"));
            extendData.put("individualPriceId", qianRenExtendData.get("individualPriceId"));
            extendData.put("platformDiscountFeeBurialPoint", qianRenExtendData.get("individualPriceId"));
            extendData.put("platformServiceFeeUuid", qianRenExtendData.get("individualPriceId"));
            extendData.put("platformDeductionAssetUuid", qianRenExtendData.get("individualPriceId"));
        }

//        if (showSkuInfoDTO.getPrice().compareTo(showSkuInfoDTO.getOriginalPrice()) == -1) {
//            showSkuInfoDTO.setInitialPrice(showSkuInfoDTO.getOriginalPrice());
//        }

        return showSkuInfoDTO
    }

}

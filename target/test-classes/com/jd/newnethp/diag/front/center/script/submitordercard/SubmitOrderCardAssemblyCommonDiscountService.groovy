package com.jd.newnethp.diag.front.center.script.submitordercard

import com.google.common.collect.Lists
import com.google.common.collect.Maps
import com.google.common.collect.Sets
import com.jd.medicine.base.common.util.CollectionUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO
import com.jd.newnethp.diag.front.center.common.constants.SubmitOrderCardConstant
import com.jd.newnethp.diag.front.center.common.domain.DoctorServiceCard
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInitDataContext
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import com.jdh.user.front.jsf.export.dto.coupon.CouponDTO
import com.jdh.user.front.jsf.export.dto.price.*
import org.apache.commons.collections.MapUtils
import org.springframework.beans.factory.annotation.Autowired

import javax.annotation.Resource
/**
 * 提单卡通用优惠信息补充组件
 * zhangkai317
 */
class SubmitOrderCardAssemblyCommonDiscountService extends SingletonScript {

    // 精神科二级科室
    @Resource
    private FinalPriceExportRpc finalPriceExportRpc;
    @Autowired
    private GrayscaleService grayscaleService;

    /**
     * 提单卡优惠类型-活动配型
     */
    private static final Set<String> CARD_DISCOUNT_ACTIVITY_TYPE_LIST = Sets.newHashSet("jdNewUser",
            "largeJdNewUser", "videoDiagNewUser", "videoDiagNewUserCanJoin", "zhanWaiNewUserOfPlatform", "zhanWaiNewUserOfDoctor");

    @Override
    Object run(Binding binding) {
        SubmitOrderCardInitDataContext context = binding.getVariable("context") as SubmitOrderCardInitDataContext
        SubmitOrderCardParam paramVal = context.findParamVal(SubmitOrderCardConstant.SUBMIT_ORDERS_CARD_PARAM, SubmitOrderCardParam.class);
        DoctorServiceCard showSkuInfoDTO = binding.getVariable("showSkuInfoDTO") as DoctorServiceCard
        if (Objects.isNull(showSkuInfoDTO)) {
            return null;
        }
        // plus 权益
        UserBeneficialDTO userBeneficialDTO = context.findContextVal("plusBeneficial", UserBeneficialDTO.class);

        logger.info("SubmitOrderCardAssemblyCommonDiscountService->showSkuInfoDTO:{}", JsonUtil.toJSONString(showSkuInfoDTO));
        Map<String, Object> extendDataInfo = showSkuInfoDTO.getExtendsDataInfo();
        Map<String, Object> extendsInfo = showSkuInfoDTO.getExtendsInfo();
        if (Objects.isNull(extendDataInfo)) {
            extendDataInfo = Maps.newHashMap();
            showSkuInfoDTO.setExtendsDataInfo(extendDataInfo);
        }
        if (Objects.isNull(extendsInfo)) {
            extendsInfo = Maps.newHashMap();
            showSkuInfoDTO.setExtendsInfo(extendsInfo);
        }
        if(Objects.nonNull(paramVal.getSkuId())){
            extendDataInfo.put("paramSkuId",String.valueOf(paramVal.getSkuId()));
            extendsInfo.put("paramSkuId",String.valueOf(paramVal.getSkuId()))
        }
        JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
        jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
        jdhFinalPriceParam.setChannel(paramVal.getChannel());
        jdhFinalPriceParam.setUserPin(paramVal.getUserPin());
        jdhFinalPriceParam.setTenantId(paramVal.getTenantType());
        jdhFinalPriceParam.setCalculateType("order");
        if (Objects.nonNull(paramVal.getPatientId())) {
            jdhFinalPriceParam.setPatientId(String.valueOf(paramVal.getPatientId()));
        }
        jdhFinalPriceParam.setDiseaseDesc(paramVal.getDiseaseDesc());
        if (Objects.nonNull(paramVal.getDepartmentCode())) {
            jdhFinalPriceParam.setSecondDepartmentId(Integer.valueOf(String.valueOf(paramVal.getDepartmentCode())));
        }
        List<JdhFinalPriceSkuParam> skuParamList = Lists.newArrayList();
        JdhFinalPriceSkuParam jdhFinalPriceSkuParam = new JdhFinalPriceSkuParam();
        jdhFinalPriceSkuParam.setSkuId(String.valueOf(showSkuInfoDTO.getSkuId()));
        jdhFinalPriceSkuParam.setBusinessScene(showSkuInfoDTO.getScene());
        if (extendDataInfo.containsKey("platformDiscountChainName")) {
            jdhFinalPriceSkuParam.setPlatformDiscountChainName(extendDataInfo.get("platformDiscountChainName") as String);
        } else if (extendsInfo.containsKey("platformDiscountChainName")) {
            jdhFinalPriceSkuParam.setPlatformDiscountChainName(extendsInfo.get("platformDiscountChainName") as String);
        }
        skuParamList.add(jdhFinalPriceSkuParam);
        jdhFinalPriceParam.setSkuParamList(skuParamList);
        logger.info("调用到手价接口,SubmitOrderCardAssemblyCommonDiscountService.run.79");
        JdhFinalPriceResultDTO jdhFinalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
        if (Objects.nonNull(jdhFinalPriceResultDTO) &&
                MapUtils.isNotEmpty(jdhFinalPriceResultDTO.getFeeMap()) &&
                Objects.nonNull(jdhFinalPriceResultDTO.getFeeMap().get(String.valueOf(showSkuInfoDTO.getSkuId())))) {
            JdhFinalPriceSkuFeeDetailDTO finalPrice = jdhFinalPriceResultDTO.getFeeMap().get(String.valueOf(showSkuInfoDTO.getSkuId()));
            showSkuInfoDTO.setPrice(finalPrice.getFinalPrice());
            showSkuInfoDTO.setInitialPrice(finalPrice.getSkuPrice());
            showSkuInfoDTO.setCanUseCouponList(finalPrice.getCanUseCouponList());
            showSkuInfoDTO.setCanNotUseCouponList(finalPrice.getCanNotUseCouponList());
            List<JdhFinalPriceSkuFeeItemDTO> feeList = finalPrice.getFeeList();

            // 特殊处理，653和210两个问诊单场景，明辉还没支持用到手价的加密信息提单，所以暂时先不返回finalPriceFlag，不返回这个参数，前端就不会用加密字段提单
            if (!Objects.equals(653, showSkuInfoDTO.getScene()) && !Objects.equals(201, showSkuInfoDTO.getScene())) {
                extendDataInfo.put("finalPriceFlag", "jdhFinalPrice");
                extendsInfo.put("finalPriceFlag", "jdhFinalPrice");
            }

            extendsInfo.put("linePrice", finalPrice.getSkuPrice().setScale(1, BigDecimal.ROUND_HALF_UP).toPlainString());
            extendDataInfo.put("linePrice", finalPrice.getSkuPrice().setScale(1, BigDecimal.ROUND_HALF_UP).toPlainString());

            if (CollectionUtil.isNotEmpty(feeList)) {
                for (JdhFinalPriceSkuFeeItemDTO fee : feeList) {
                    // 平台服务费
                    if (Objects.equals("platformServiceFee", fee.getFeeType())) {
                        showSkuInfoDTO.setExtraPrice(fee.getPrice());
//                        extendDataInfo.put("platformServiceFee", fee.getPrice());
//                        showSkuInfoDTO.setInitialPrice(finalPrice.getSkuPrice().add(fee.getPrice()));
//                        extendDataInfo.put("InitialPrice2", showSkuInfoDTO.getInitialPrice());
                        extendsInfo.put("linePrice", finalPrice.getSkuPrice().add(fee.getPrice()).setScale(1, BigDecimal.ROUND_HALF_UP).toPlainString());
                        extendDataInfo.put("linePrice", finalPrice.getSkuPrice().add(fee.getPrice()).setScale(1, BigDecimal.ROUND_HALF_UP).toPlainString());
                        continue;
                    }
                    // 平台立减
                    if (Objects.equals("platformDiscountFee", fee.getFeeType())) {
                        showSkuInfoDTO.setDiscountPrice(fee.getPrice());
                        Map<String, Object> feeExtendDataMap = fee.getExtendData();
                        if (MapUtils.isNotEmpty(feeExtendDataMap)) {
                            String uniqueId = feeExtendDataMap.get("platformDeductionAssetUuid");
                            String individualPriceId = feeExtendDataMap.get("platformDiscountFeeBurialPoint");
                            extendDataInfo.put("uniqueId", uniqueId);
                            extendsInfo.put("uniqueId", uniqueId);
                            extendDataInfo.put("individualPriceId", individualPriceId);
                            extendsInfo.put("individualPriceId", individualPriceId);
                            extendDataInfo.put("platformDiscountFeeBurialPoint", individualPriceId);
                            extendsInfo.put("platformDiscountFeeBurialPoint", individualPriceId);
                            extendDataInfo.put("platformServiceFeeUuid", individualPriceId);
                            extendsInfo.put("platformServiceFeeUuid", individualPriceId);
                            extendDataInfo.put("platformDeductionAssetUuid", individualPriceId);
                            extendsInfo.put("platformDeductionAssetUuid", individualPriceId);
                        }
                        if (showSkuInfoDTO.getDiscountPrice().compareTo(BigDecimal.ZERO) > 0) {
                            extendDataInfo.put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
                            extendsInfo.put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
                            extendDataInfo.put("discountLabelDesc", "立减" + showSkuInfoDTO.getDiscountPrice());
                            extendsInfo.put("discountLabelDesc", "立减" + showSkuInfoDTO.getDiscountPrice());
                        }
                        continue;
                    }
                    logger.info("SubmitOrderCardAssemblyCommonDiscountService-->feeType:{},isPlus:{}", fee.getFeeType(), Objects.equals("plusBeneficial", fee.getFeeType()));
                    // plus抵扣
                    if (Objects.equals("plusBeneficial", fee.getFeeType())) {
                        showSkuInfoDTO.setCouponDiscountType("plus");
                        showSkuInfoDTO.setCouponDiscountPrice(fee.getPrice());
                        continue;
                    }
                    // 优惠券
                    if (Objects.equals("jdCoupon", fee.getFeeType())) {
                        showSkuInfoDTO.setCouponDiscountType("coupon");
                        showSkuInfoDTO.setCouponDiscountPrice(fee.getPrice());
                        continue;
                    }
                    // 立减金
                    if (CARD_DISCOUNT_ACTIVITY_TYPE_LIST.contains(fee.getFeeType())) {
                        showSkuInfoDTO.setCouponDiscountType("activity");
                        showSkuInfoDTO.setCouponDiscountPrice(fee.getPrice());
                        continue;
                    }
//                    showSkuInfoDTO.setCouponDiscountType("coupon");
//                    showSkuInfoDTO.setCouponDiscountPrice(BigDecimal.ZERO);
//                    extendDataInfo.put("InitialPrice", showSkuInfoDTO.getInitialPrice());
//                    extendDataInfo.put("Price", showSkuInfoDTO.getPrice());
//                    extendDataInfo.put("skuPrice", finalPrice.getSkuPrice());
//                    extendDataInfo.put("FinalPrice", finalPrice.getFinalPrice());
                }
            }
            // 特殊逻辑，115 非plus，点击提单卡会出现老费用弹层，但是在卡片上点优惠券弹层选中券带不到老费用弹层上，所以移除suportPlusExchange字段，提单卡上不能打开优惠券弹层
            if (CollectionUtil.isNotEmpty(finalPrice.getCanUseCouponList())) {
                boolean  hasPlus = false;
                for (CouponDTO dto : finalPrice.getCanUseCouponList()) {
                    if (Objects.equals(31, dto.getCouponType())) {
                        hasPlus = true;
                        break;
                    }
                }
                if (!hasPlus && (Objects.equals(showSkuInfoDTO.getScene(), 115) || Objects.equals(showSkuInfoDTO.getScene(), 476))) {
                    extendsInfo.remove("suportPlusExchange");
                    extendDataInfo.remove("suportPlusExchange");
                }
            }
        }

        // 非plus删除隐藏弹窗标记
        if(!Objects.equals("plus", showSkuInfoDTO.getCouponDiscountType())){
            showSkuInfoDTO.getExtendsInfo().remove("isPlusExchangeHideWindow")
        }

        if (showSkuInfoDTO.getPrice().compareTo(showSkuInfoDTO.getOriginalPrice()) == -1) {
            showSkuInfoDTO.setInitialPrice(showSkuInfoDTO.getOriginalPrice())
        }

        logger.info("调用到手价接口,SubmitOrderCardAssemblyCommonDiscountService.run.showSkuInfoDTO={},scene={}",JsonUtil.toJSONString(showSkuInfoDTO),showSkuInfoDTO.getScene());
        return showSkuInfoDTO
    }
}

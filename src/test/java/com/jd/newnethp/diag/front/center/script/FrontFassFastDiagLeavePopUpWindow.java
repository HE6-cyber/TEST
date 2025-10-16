package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.export.triage.param.QueryJdDoctorParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.FrontNethpDiscountDiagFeeDTO;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.TopThreeParam;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorInfoSearchExportClientServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.triage.TriageDiagLimitExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.utils.UserBeneficialUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorPracticeAchievementClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.NethpPlatformDiagFeeDTO;
import com.jdh.nethp.doctor.base.client.param.doctorservice.NethpPlatformDiagFeeItemParam;
import com.jdh.nethp.doctor.base.client.param.doctorservice.NethpPlatformDiagFeeQueryParam;
import com.jdh.user.front.jsf.export.dto.GetFinalPriceFeeDetailDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 挽留弹窗
 * @author zhangkai317
 * @date 2024年09月11日
 */
public class FrontFassFastDiagLeavePopUpWindow extends SingletonScript {

    @Autowired
    private CouponInfoService couponInfoService;
    @Resource
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;

    @Autowired
    private DoctorInfoSearchExportClientServiceRpc doctorInfoSearchExportClientServiceRpc;

    @Autowired
    private AlgorithmServiceRpc algorithmServiceRpc;

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private TriageDiagLimitExportRpc triageDiagLimitExportRpc;

    @Autowired
    private DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;

    @Resource
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;

    @Autowired
    private UserInfoSDKService userInfoService;


    private static final Set<Long> ignoreDeptCode = Sets.newHashSet(7300035L,
            7300239L,
            7300036L,
            7300099L,
            7300043L,
            7300087L,
            7300088L,
            7300138L,
            7300221L,
            7300222L,
            7300223L);


    @Override
    public Object run(Binding binding) {
        try {
            Map variables = binding.getVariables();
            JSONObject param = new JSONObject(variables);
            String pin = param.getString("pin");
            String tenantType = param.getString("tenantType");
            String popUpType = param.getString("leavePopUpWindowType");
            if(StringUtil.isBlank(popUpType)){
                return null;
            }
            String triageYn = param.getString("triageYn"); // 是否分诊
            Long departmentCode = param.getLong("departmentCode");
            logger.info("FrontFassFastDiagLeavePopUpWindow->param:{}",param.toJSONString());
            if(Objects.equals("fastDiagNewUser",popUpType)){
                return getFastDiagNewUser(pin, tenantType, triageYn, departmentCode);
            }else {
                return getPriceLeaveResult(param, pin, tenantType,popUpType);
            }
        }catch (Exception e){
            logger.error("FrontFassFastDiagLeavePopUpWindow-error",e);
            return null;
        }
    }

    private Map<String,Object> getPriceLeaveResult(JSONObject param,String pin,String tenantType,String popUpType){
        Map<String,Object> result = getLeavePopUpResultV2(param.getBigDecimal("totalDiscount"));
        if(Objects.equals("fastDiagLeave",popUpType) || Objects.equals("jdFastDiagLeave",popUpType)){
            result.put("contentInfo",getFastContent(popUpType));
            result.put("contentType","fastDiag");
        }else if(Objects.equals("preferredForYouLeave",popUpType) || Objects.equals("directedDoctorLeave",popUpType)){
            result.put("contentInfo",getDoctorContent(param,tenantType));
            result.put("contentType","directedDiag");
        }
        result.put("btnList",getLeavePopUpBtn());
        return result;
    }

    private Map<String,Object> getFastContent(String popUpType){
        Map<String,Object> contentInfo = Maps.newHashMap();
        contentInfo.put("title","极速图文");
        List<Map<String,Object>> subTitleList = Lists.newArrayList();
        String icon = "https://img10.360buyimg.com/imagetools/jfs/t1/182804/20/47402/614/66e28c35F53fff95a/c27b2b1f11778170.png";
        Map<String,Object> sub1 = Maps.newHashMap();
        sub1.put("icon",icon);
        sub1.put("text","30s极速接诊");
        Map<String,Object> sub2 = Maps.newHashMap();
        sub2.put("icon",icon);
        sub2.put("text","30分钟图文沟通");
        Map<String,Object> sub3 = Maps.newHashMap();
        sub3.put("icon",icon);
        sub3.put("text","不满意可申诉");
        Map<String,Object> sub4 = Maps.newHashMap();
        sub4.put("icon",icon);
        sub4.put("text","实名医生认证");
        subTitleList.add(sub1);
        subTitleList.add(sub2);
        subTitleList.add(sub3);
        subTitleList.add(sub4);
        if(Objects.equals("jdFastDiagLeave",popUpType)){
            contentInfo.put("title","京东医生");
            contentInfo.put("tag","精选三甲/自营");
            sub1.put("text","精选三甲/自营医生");
            sub2.put("text","30s极速接诊");
            sub3.put("text","30分钟图文沟通");
            sub4.put("text","99%用户好评");
        }
        contentInfo.put("doctorImg","https://img10.360buyimg.com/imagetools/jfs/t1/74993/39/29519/30691/66e28c35Fe774cd85/8c2791eb26648a15.png");
        contentInfo.put("subTitleList",subTitleList);
        return contentInfo;
    }

    private Map<String,Object> getDoctorContent(JSONObject param,String tenantType){
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(param.getLong("doctorId"));
        doctorDetailClientParam.setTenantId(StringUtil.isBlank(tenantType)? "JD8888" : tenantType);
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorInfoSearchExportClientRpc.queryDoctorBaseInfo(doctorDetailClientParam);
        Map<String,Object> contentInfo = Maps.newHashMap();
        Map<String,Object> doctorInfo = Maps.newHashMap();
        doctorInfo.put("doctorHeadPic",doctorBaseInfoClientDTO.getDoctorHeadPic());
        doctorInfo.put("doctorName",doctorBaseInfoClientDTO.getDocName());
        doctorInfo.put("doctorTitle",doctorBaseInfoClientDTO.getDoctorTitleName());
        doctorInfo.put("hospitalName",doctorBaseInfoClientDTO.getHospitalName());
        if(Objects.equals(doctorBaseInfoClientDTO.getHospitalGrade(),3)){
            doctorInfo.put("thirdTag","三甲");
        }
        List<Map<String,Object>> subTitleList = Lists.newArrayList();
        String icon = "https://img10.360buyimg.com/imagetools/jfs/t1/182804/20/47402/614/66e28c35F53fff95a/c27b2b1f11778170.png";
        Map<String,Object> sub1 = Maps.newHashMap();
        sub1.put("icon",icon);
        if (Objects.equals(2, doctorBaseInfoClientDTO.getJobType())) {
            sub1.put("text","30分钟图文沟通·不满意可申诉");
        } else {
            sub1.put("text","48小时图文沟通·不满意可申诉");
        }
        Map<String,Object> sub2 = Maps.newHashMap();
        sub2.put("icon",icon);
        sub2.put("text","实名医生认证·服务保障");
        subTitleList.add(sub1);
        subTitleList.add(sub2);
        contentInfo.put("subTitleList",subTitleList);
        try{
            List<DoctorPracticeAchievementClientDTO> doctorPracticeAchievementClientDTOS = doctorInfoSearchExportClientRpc.queryDoctorPracticeAchievement(doctorDetailClientParam);
            if(CollectionUtil.isNotEmpty(doctorPracticeAchievementClientDTOS)){
                DoctorPracticeAchievementClientDTO firstDTO = doctorPracticeAchievementClientDTOS.stream()
                        .filter(dto -> Objects.equals(dto.getScoreType(),11))
                        .findFirst()
                        .orElse(null);
                if(Objects.nonNull(firstDTO)){
                    BigDecimal score = BigDecimal.valueOf(firstDTO.getScore());
                    score =  score.setScale(0, RoundingMode.HALF_UP);
                    sub1.put("text","线上帮助过"+score+"名患者");
                }
            }
        }catch (Exception e){
            logger.info("FrontFassFastDiagLeavePopUpWindow-->getPriceLeaveResult-->error,doctorId:{}",JsonUtil.toJSONString(doctorDetailClientParam),e);
        }
        contentInfo.put("doctorInfo",doctorInfo);
        return contentInfo;
    }

    /**
     * 组装获取算费接口入参
     * @param param
     * @param pin
     * @param tenantType
     * @return
     */
    private Map<String,Object> buildFinalPriceCalculateParam(JSONObject param,String pin,String tenantType){
        Map<String,Object> priceParam = Maps.newHashMap();
        priceParam.put("userPin",pin);
        priceParam.put("tenantId",StringUtil.isNotBlank(tenantType) ? tenantType : "JD8888");
        priceParam.put("patientId",param.getString("patientId"));
        priceParam.put("diseaseDesc",param.getString("diseaseDesc"));
        priceParam.put("departmentId",param.getInteger("departmentId"));
        priceParam.put("secondDepartmentId",param.getInteger("departmentCode"));
        priceParam.put("skuIdList",param.getObject("skuIdList",new TypeReference<List<String>>(){}));
        priceParam.put("channel",param.getInteger("channel"));
        priceParam.put("selectedPlus",param.getBoolean("selectedPlus"));
        priceParam.put("selectedCoupon",param.getBoolean("selectedCoupon"));
        priceParam.put("selectedDiagCare",param.getBoolean("selectedDiagCare"));
        priceParam.put("batchResult",param.getBoolean("batchResult"));
        priceParam.put("platformDiscountChainName",param.getString("platformDiscountChainName"));
        Boolean isFinalPrice = param.getBoolean("isFinalPrice");
        priceParam.put("firstCalculate",Objects.equals(isFinalPrice,Boolean.TRUE));
        priceParam.put("selectedActivityCouponId",param.getLong("selectedActivityCouponId"));
        priceParam.put("scene",param.getInteger("scene"));
        logger.info("FrontFassFastDiagLeavePopUpWindow-->buildFinalPriceCalculateParam:{}",JsonUtil.toJSONString(priceParam));
        return priceParam;
    }

    private Map<String,Object> getLeavePopUpResult(GetFinalPriceFeeDetailDTO finalPriceCalculate,String userPin){
        Map<String,Object> result = Maps.newHashMap();
        result.put("titleImg","https://img13.360buyimg.com/imagetools/jfs/t1/20049/8/24154/31346/66e28c35Fdb264be9/dca482baa8de9907.png");
        result.put("backgroundImg","https://img13.360buyimg.com/imagetools/jfs/t1/286240/39/22667/187556/6878be5eF00fda19a/84fe41f25e5a73fc.png");
        String totalDiscount = finalPriceCalculate.getTotalDiscount();

        // 有优惠的情况但是没有算法差价
        List<Map<String, Object>> feeList = finalPriceCalculate.getFeeList();
        // 如果为空，相当于没有算法加减价，直接返回对应文案
        Map<String, Object> feePriceMap = null;
        Map<String, Object> discountPriceMap = null;
        if(CollectionUtil.isNotEmpty(feeList)){
            for(Map<String, Object> map : feeList){
                if(Objects.equals(map.get("feeType"),"platformServiceFee")){
                    // 平台服务费
                    feePriceMap = map;
                }else if(Objects.equals(map.get("feeType"),"platformDiscountFee")){
                    // 算法立减
                    discountPriceMap = map;
                }
            }
        }
        // 没有优惠的情况
        if(StringUtil.isBlank(totalDiscount) || new BigDecimal(totalDiscount).compareTo(BigDecimal.ZERO) <= 0){
            result.put("title","您已选择服务，确认要离开吗？");
        }else{
            if(MapUtils.isNotEmpty(feePriceMap) && MapUtils.isNotEmpty(discountPriceMap)){
                String feePriceStr = (String) feePriceMap.get("price");
                String discountPriceStr = (String) discountPriceMap.get("price");
                BigDecimal feePrice = new BigDecimal(feePriceStr);
                BigDecimal discountPrice = new BigDecimal(discountPriceStr);
                BigDecimal totalDiscountPrice = getPrice(new BigDecimal(totalDiscount));
                result.put("firstDiscountPrice",discountPrice);
                if(feePrice.compareTo(discountPrice)>0){
                    Boolean plus = false;
                    try {
//                        boolean plusYn = userInfoService.isPlus(userPin);
//                        if(plusYn){
                        List<UserBeneficialDTO> userBeneficialDTOS = userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials(userPin);
                        UserBeneficialDTO userBeneficialDTO = UserBeneficialUtil.getSumCountBeneficial(userBeneficialDTOS);
                        if(Objects.nonNull(userBeneficialDTO)){
                            plus = true;
                        }
                    } catch (Exception e) {
                        logger.error("SubmitOrderCardQueryPlusScript -> buildCardInfo -> userAccountForAppExportServiceRpc.queryUseableJdPlusBeneficials error", e);
                    }
                    Map secondSubPrice = Maps.newHashMap();
                    Map userInf = Maps.newHashMap();
                    userInf.put("userPin",userPin);
                    userInf.put("userIdentify",plus ? "plus" : "user");
                    Map discountInf = Maps.newHashMap();
                    discountInf.put("docPrice",new BigDecimal(finalPriceCalculate.getSkuPrice()));
                    discountInf.put("skuId",finalPriceCalculate.getSkuId());
                    discountInf.put("platFee",feePrice);
                    discountInf.put("firstDiscount",discountPrice);
                    Map extendData = (Map) discountPriceMap.get("extendData");
                    discountInf.put("firstUniqueId",extendData.get("platformDeductionAssetUuid"));
                    discountInf.put("pageFlag","preDiag");
                    secondSubPrice.put("userInf",userInf);
                    secondSubPrice.put("discountInf",discountInf);
                    Map<String,Object> param = Maps.newHashMap();
                    param.put("scene","individualPrice");
                    param.put("chainName","secondDiscountPredict");
                    param.put("body",secondSubPrice);
                    JSONObject individualPricePriceResult = algorithmServiceRpc.inferByJsonStringT(JsonUtil.toJSONString(param));
                    if(MapUtils.isEmpty(individualPricePriceResult)){
                        result.put("title","本次已享优惠<span>"+totalDiscountPrice+"</span>元，确认要离开吗？");
                    }else{
                        JSONObject discountInf1 = individualPricePriceResult.getJSONObject("discountInf");
                        BigDecimal secondDiscount = getPrice(discountInf1.getBigDecimal("secondDiscount"));
                        if(secondDiscount.compareTo(BigDecimal.ZERO) > 0){
                            result.put("secondUniqueId",discountInf1.get("secondUniqueId"));
                            result.put("secondDiscount",secondDiscount);
                            result.put("totalDiscountPrice",discountPrice.add(secondDiscount));
                            result.put("title","本次已享优惠<span>"+totalDiscountPrice+"</span>元，继续支付还可享限时立减<span>"+secondDiscount+"</span>元优惠");
                        }else {
                            result.put("title","本次已享优惠<span>"+totalDiscountPrice+"</span>元，确认要离开吗？");
                        }

                    }
                }else{
                    result.put("title","本次已享优惠<span>"+totalDiscountPrice+"</span>元，确认要离开吗？");
                }
            }else if(StringUtil.isNotBlank(totalDiscount)){
                BigDecimal totalDiscountPrice = getPrice(new BigDecimal(totalDiscount));
                result.put("title","本次已享优惠<span>"+totalDiscountPrice+"</span>元，确认要离开吗？");
            }else{
                result.put("title","您已选择服务，确认要离开吗？");
            }
        }
        return result;
    }
    private Map<String,Object> getLeavePopUpResultV2(BigDecimal totalDiscount){
        Map<String,Object> result = Maps.newHashMap();
        result.put("titleImg","https://img13.360buyimg.com/imagetools/jfs/t1/20049/8/24154/31346/66e28c35Fdb264be9/dca482baa8de9907.png");
        result.put("backgroundImg","https://img13.360buyimg.com/imagetools/jfs/t1/286240/39/22667/187556/6878be5eF00fda19a/84fe41f25e5a73fc.png");
        // 没有优惠的情况
        if(Objects.isNull(totalDiscount) || totalDiscount.compareTo(BigDecimal.ZERO) <= 0){
            result.put("title","您已选择服务，确认要离开吗？");
        }else{
            BigDecimal totalDiscountPrice = getPrice(totalDiscount);
            result.put("title","本次已享优惠<span>"+totalDiscountPrice+"</span>元，确认要离开吗？");
        }
        return result;
    }

    private BigDecimal getPrice(BigDecimal price){
        if (price.scale() <= 0 || price.stripTrailingZeros().scale() <= 0) {
            // 如果小数部分为0，取整
            return price.setScale(0, RoundingMode.HALF_UP);
        }
        // 如果小数部分不为0，保留两位小数
        return price.setScale(2, RoundingMode.HALF_UP);
    }

    private List<Map<String,Object>> getLeavePopUpBtn(){
        List<Map<String,Object>> btnList = Lists.newArrayList();
        Map<String,Object> btn1 = Maps.newHashMap();
        btn1.put("text","暂时离开");
        btn1.put("operationType","closePop");
        Map<String,Object> btn2 = Maps.newHashMap();
        btn2.put("text","继续支付");
        btn2.put("operationType","toPay");
        btnList.add(btn1);
        btnList.add(btn2);
        return btnList;
    }

    private Map<String,Object> getFastDiagNewUser( String pin,String tenantType,String triageYn,Long departmentCode ){
        Map<String,Object> result = Maps.newHashMap();
        // 如果有科室，且科室是专科不弹这个挽留
        if (Objects.nonNull(departmentCode) ){
            if(ignoreDeptCode.contains(departmentCode)){
                return null;
            }
            // 没有医生返回空
            if(!haveDoctor(departmentCode,tenantType)){
                return null;
            }
        }
        // 查询新人优惠券
        CouponTemplateDTO couponTemplateDTO = getCouponTemplateDTO(pin);
        logger.info("FrontFassFastDiagLeavePopUpWindow-->couponTemplateDTO:{}",JsonUtil.toJSONString(couponTemplateDTO));
        if(Objects.isNull(couponTemplateDTO)){
            return null;
        }
        // 查询主数据sku
        DoctorDiagDTO doctorDiag = doctorInfoForSearchExportServiceRpc.getVirtualDoctor(61);
        List<DoctorSKUDTO> skus = doctorDiag.getSkus();
        // 找到115的sku
        DoctorSKUDTO doctorSKUDTO = skus.stream()
                .filter(sku -> Objects.equals(sku.getServiceTypeId(), 1) && Objects.equals(sku.getBusinessType(), 10) && Objects.equals(sku.getSceneCode(), "basic"))
                .findFirst()
                .orElse(null);
        BigDecimal discount = getPrice(BigDecimal.valueOf(couponTemplateDTO.getDiscount()));
        result.put("titleImg","https://img13.360buyimg.com/imagetools/jfs/t1/20049/8/24154/31346/66e28c35Fdb264be9/dca482baa8de9907.png");
        result.put("backgroundImg","https://img13.360buyimg.com/imagetools/jfs/t1/286240/39/22667/187556/6878be5eF00fda19a/84fe41f25e5a73fc.png");
        result.put("title","您有"+"<span>"+discount+"元</span>"+"新人优惠券未使用");
        result.put("subTitle","新人优惠券于<span>"+ DateUtil.formatDate(couponTemplateDTO.getAbsValidityEndTime(),"yyyy年MM月dd日") +"</span>后失效");
        Map<String,Object> contentInfo = Maps.newHashMap();
        contentInfo.put("title","京东医生");
        contentInfo.put("tag","精选三甲/自营");
        List<Map<String,Object>> subTitleList = Lists.newArrayList();
        String icon = "https://img10.360buyimg.com/imagetools/jfs/t1/182804/20/47402/614/66e28c35F53fff95a/c27b2b1f11778170.png";
        Map<String,Object> sub1 = Maps.newHashMap();
        sub1.put("icon",icon);
        sub1.put("text","精选三甲/自营医生");
        Map<String,Object> sub2 = Maps.newHashMap();
        sub2.put("icon",icon);
        sub2.put("text","30秒极速响应");
        Map<String,Object> sub3 = Maps.newHashMap();
        sub3.put("icon",icon);
        sub3.put("text","不满意可申诉");
        subTitleList.add(sub1);
        subTitleList.add(sub2);
        subTitleList.add(sub3);
        contentInfo.put("subTitleList",subTitleList);
        contentInfo.put("doctorImg","https://img10.360buyimg.com/imagetools/jfs/t1/74993/39/29519/30691/66e28c35Fe774cd85/8c2791eb26648a15.png");
        contentInfo.put("priceUnit","￥");
        contentInfo.put("newUserDiscount","新人立减"+discount+"元");
        contentInfo.put("priceText","起");
        BigDecimal originPrice = new BigDecimal("19.9");
        if(Objects.nonNull(doctorSKUDTO)){
            originPrice = doctorSKUDTO.getOriginPrice();
            result.put("skuId",doctorSKUDTO.getSkuId());
        }
        contentInfo.put("price",originPrice.subtract(BigDecimal.valueOf(couponTemplateDTO.getDiscount())));
        originPrice = originPrice.setScale(1, RoundingMode.HALF_UP);
        contentInfo.put("linePrice","￥"+originPrice);
        // 如果有科室且是分诊过后的再去查平台加减价格
        if(Objects.nonNull(departmentCode) && Objects.equals(triageYn,"Y")){
            // 查询主数据平台加价
            NethpPlatformDiagFeeDTO nethpPlatformDiagFeeDTO = this.getFrontNethpPlatformDiagFeeDTO(departmentCode);
            FrontNethpDiscountDiagFeeDTO frontNethpDiscountDiagFeeDTO = this.getFrontNethpDiscountDiagFeeDTO(doctorDiag, doctorSKUDTO, nethpPlatformDiagFeeDTO, pin);
            if(Objects.nonNull(nethpPlatformDiagFeeDTO) && Objects.nonNull(frontNethpDiscountDiagFeeDTO)){
                BigDecimal price = originPrice.add(nethpPlatformDiagFeeDTO.getPrice()).subtract(frontNethpDiscountDiagFeeDTO.getPrice()).subtract(discount);
                contentInfo.put("price",price);
                BigDecimal linePrice = originPrice.add(nethpPlatformDiagFeeDTO.getPrice());
                linePrice = linePrice.setScale(1, RoundingMode.HALF_UP);
                contentInfo.put("linePrice","￥"+linePrice);
                result.put("platformServiceFeeUuid",nethpPlatformDiagFeeDTO.getUniqueId());
                result.put("platformDeductionAssetUuid",frontNethpDiscountDiagFeeDTO.getUniqueId());
                result.put("platformDiscountChainName","predictBatch_5");
                result.put("submitCardScene",118);
            }
        }
        result.put("contentInfo",contentInfo);
        List<Map<String,Object>> btnList = Lists.newArrayList();
        Map<String,Object> btn1 = Maps.newHashMap();
        btn1.put("text","暂时离开");
        btn1.put("operationType","leave");
        Map<String,Object> btn2 = Maps.newHashMap();
        btn2.put("text","立享优惠");
        btn2.put("operationType","close");
        if(Objects.equals(triageYn,"Y")){
            btn2.put("operationType","submitOrder");
        }
        btnList.add(btn1);
        btnList.add(btn2);
        result.put("btnList",btnList);
        logger.info("FrontFassFastDiagLeavePopUpWindow--->result:{}",JsonUtil.toJSONString(result));
        return result;
    }

    private boolean haveDoctor(Long departmentCode,String tenantType){
        try{
            //京医服务3期配置参数
            String paramConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.JDDOCTOR_CONFIG_PARAM, "{\"doctorCount\":1}");
            TopThreeParam topThreeParam = JsonUtil.parseObject(paramConfig, TopThreeParam.class);
            QueryJdDoctorParam doctorCapabilityParam = new QueryJdDoctorParam();
            //科室
            doctorCapabilityParam.setSecondDepartmentCode(departmentCode);
            //租户
            doctorCapabilityParam.setTenantType(StringUtil.isNotBlank(tenantType) ? tenantType : "JD8888");
            Integer doctorCount = triageDiagLimitExportRpc.checkJdDoctorCapability(doctorCapabilityParam);
            //开通sku和并且开诊的医生大于等于3(产品提供，该值可调整)时漏出 京医服务（115）
            return doctorCount >= topThreeParam.getDoctorCount();
        }catch (Exception e){
            logger.error("SubmitOrderCardQueryJdDoctorHavaCapabilityScript->runCheck->checkDoctorCapability error",e);
            return false;
        }
    }
    /**
     * {
     *     "titleImg":"xxxx",
     *     "backgroundImg":"xxxx",
     *     "title":"xxxxx<span>10元</span>",
     *     "subTitle":"xxxxx",
     *     "contentInfo":{
     *         "title":"京东医生",
     *         "tag":"",
     *         "subTitleList":[
     *             {
     *                 "icon":"xxxx",
     *                 "text":"xxxx"
     *             },
     *             {
     *                 "icon":"xxxx",
     *                 "text":"xxxx"
     *             },
     *             {
     *                 "icon":"xxxx",
     *                 "text":"xxxx"
     *             }
     *         ],
     *         "doctorImg":"xxxxx",
     *         "price":"xxxx",
     *         "priceUnit":"￥",
     *         "priceText":"起",
     *         "linePrice":"xxxxxx",
     *         "newUserDiscount":"xxxxxxx"
     *     },
     *     "btnList":[
     *         {
     *             "text":"",
     *             "operationType":"leave"
     *         },
     *         {
     *             "text":"",
     *             "operationType":"close|submitOrder"
     *         }
     *     ]
     * }
     */

    /**
     * 算法减的金额
     * @param doctorDiag
     * @param doctorSKUDTO
     * @param nethpPlatformDiagFeeDTO
     * @param pin
     * @return
     */
    private FrontNethpDiscountDiagFeeDTO getFrontNethpDiscountDiagFeeDTO(DoctorDiagDTO doctorDiag,DoctorSKUDTO doctorSKUDTO,NethpPlatformDiagFeeDTO nethpPlatformDiagFeeDTO,String pin){
        if(Objects.isNull(nethpPlatformDiagFeeDTO) || Objects.isNull(doctorSKUDTO)){
            return null;
        }
        JSONObject queryParam = new JSONObject();
        queryParam.put("sceneType","fullJob");
        queryParam.put("extraType","fullJob");
        // 查询算法价格
        Map<String,Object> individualPricePriceBody = Maps.newHashMap();
        Map<String,Object> userInf = Maps.newHashMap();
        userInf.put("userPin",pin);
        userInf.put("userIdentify","user");
        individualPricePriceBody.put("userInf",userInf);
        List<Map<String,Object>> scenesInf = Lists.newArrayList();
        Map<String,Object> scenesParam = Maps.newHashMap();
        scenesParam.put("sceneType",queryParam.getString("sceneType"));
        String extraType = queryParam.getString("extraType");
        scenesParam.put("platFee",nethpPlatformDiagFeeDTO.getPrice());
        List<Map<String,Object>> docsInf = Lists.newArrayList();
        Map<String,Object> doc = Maps.newHashMap();
        doc.put("docId",String.valueOf(doctorDiag.getDoctorId()));
        doc.put("docPrice",doctorSKUDTO.getOriginPrice());
        doc.put("skuId",String.valueOf(doctorSKUDTO.getSkuId()));
        doc.put("pageFlag","pre_diag_detainment_pop_up_window");
        doc.put("platFee",nethpPlatformDiagFeeDTO.getPrice());
        docsInf.add(doc);
        scenesParam.put("docsInf",docsInf);
        scenesInf.add(scenesParam);
        individualPricePriceBody.put("scenesInf",scenesInf);
        Map<String,Object> param = Maps.newHashMap();
        param.put("scene","individualPrice");
        param.put("chainName","predictBatch_5");
        param.put("body",individualPricePriceBody);
        JSONObject individualPricePriceResult = algorithmServiceRpc.inferByJsonStringT(JsonUtil.toJSONString(param));
        if(MapUtils.isEmpty(individualPricePriceResult)){
            logger.info("FrontFassFastDiagDetainmentPopUpWindowPage--individualPricePriceResult is null，未查询出极速问诊算法的优惠价对象");
            return null;
        }
        List<JSONObject> scenesResult = individualPricePriceResult.getObject("scenesResult",new TypeReference<List<JSONObject>>(){});
        if(CollectionUtil.isEmpty(scenesResult)){
            return null;
        }
        JSONObject res = scenesResult.get(0);
        // 组装最终数据
        FrontNethpDiscountDiagFeeDTO discount = new FrontNethpDiscountDiagFeeDTO();
        discount.setSceneType(res.getString("sceneType"));
        List<JSONObject> docsResult = res.getObject("docsResult",new TypeReference<List<JSONObject>>(){});
        if(CollectionUtil.isEmpty(docsResult)){
            return null;
        }
        BigDecimal finalResult = docsResult.get(0).getBigDecimal("finalResult");
        if(Objects.isNull(finalResult)){
            return null;
        }
        discount.setUniqueId(docsResult.get(0).getString("uniqueId"));
        discount.setPrice(finalResult);
        return discount;
    }

    private CouponTemplateDTO getCouponTemplateDTO(String pin){
        List<CouponTemplateDTO> newUserCouponList = couponInfoService.queryUsedNewUserCouponList(pin, "JD8888");
        if(CollectionUtil.isEmpty(newUserCouponList)){
            return null;
        }
        Date nowDate = new Date();
        return newUserCouponList.stream().filter(coupon->Objects.equals(coupon.getCouponKind(),1) // 限品类
                && Objects.equals(coupon.getDiscount(),10D) // 减10元
                && Objects.equals(coupon.getQuota(),19.9D)
                && Objects.equals(coupon.getCouponStyle(),0) // 满减
                && Objects.equals(coupon.getCouponType(),1) // 京券
                && nowDate.getTime() < coupon.getAbsValidityEndTime().getTime()).findFirst().orElse(null);
    }

    private NethpPlatformDiagFeeDTO getFrontNethpPlatformDiagFeeDTO(Long departmentCode){
        // 查询主数据平台加价
        List<NethpPlatformDiagFeeItemParam> queryParamList = Lists.newArrayList();
        NethpPlatformDiagFeeItemParam n1 = new NethpPlatformDiagFeeItemParam();
        n1.setExtraType("fullJob");
        n1.setFeeType("platformFee");
        queryParamList.add(n1);
        queryParamList.forEach(c->{
            c.setSecondDepartId(departmentCode);
            c.setUserIdentity("user");
        });
        NethpPlatformDiagFeeQueryParam nethpPlatformDiagFeeQueryParam = new NethpPlatformDiagFeeQueryParam();
        nethpPlatformDiagFeeQueryParam.setNethpPlatformDiagFeeItemParams(queryParamList);
        List<NethpPlatformDiagFeeDTO> nethpPlatformDiagFeeDTOS = doctorInfoSearchExportClientServiceRpc.queryPlatformDiagFeeInfo(nethpPlatformDiagFeeQueryParam);
        if (CollectionUtil.isEmpty(nethpPlatformDiagFeeDTOS)) {
            return null;
        }
        return nethpPlatformDiagFeeDTOS.get(0);
    }

}

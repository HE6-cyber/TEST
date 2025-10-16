package com.jd.newnethp.diag.front.center.service.script.plusexchange;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.enums.BeneficialProviderExportEnum;
import com.jd.health.management.platform.employee.export.enums.ServicePackageStatusExportEnum;
import com.jd.health.management.platform.employee.export.param.UserServicePackageCommonParam;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.CouponRightDTO;
import com.jd.medicine.inventory.export.param.CouponRightQueryParam;
import com.jd.newnethp.diag.common.exchange.rpc.DoctorInfoSearchRpc;
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc;
import com.jd.newnethp.diag.common.exchange.service.activity.ActivityInfoService;
import com.jd.newnethp.diag.common.exchange.service.beneficial.BeneficialJdPlus;
import com.jd.newnethp.diag.common.exchange.service.impl.check.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.dto.coupon.CouponInfoDTO;
import com.jd.newnethp.diag.front.center.export.dto.coupon.CouponOperationDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.AssetInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.asset.AssetInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.export.core.param.ExchangedAssetParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import groovy.lang.Binding;
import org.jetbrains.annotations.NotNull;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * 获取plus问诊权益兑换卡片信息
 * 接口文档地址：https://joyspace.jd.com/pages/RCslWImcfsVKeR2GI7U1
 *
 * @author pengdeman
 */
public class FrontFassQueryPlusExchangeCardInfo extends SingletonScript {

    @Autowired
    private BeneficialJdPlus beneficialJdPlus;
    @Autowired
    private DoctorInfoSearchRpc doctorInfoSearchRpc;
    @Autowired
    private AssetInfoQueryExportRpc assetInfoQueryExportRpc;
    @Autowired
    private UserAccountForAppRpc userAccountForAppRpc;
    @Autowired
    private ActivityInfoService activityInfoService;
    @Resource
    private DeductionInfoRpc deductionInfoRpc;
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    private static final Map<Integer,String> activityDetailTypeMap = Maps.newHashMap();
    static{
        activityDetailTypeMap.put(99,"videoOutpatientNewUser");
    }

    private static final List<String> userPinList = Lists.newArrayList("webchatTest_1616",
            "jd_71016da8d4de3","webchatTest_1617","shanw112","hyxinren055","15732115094_p","u_539ffb122e42d","jd_EKskxxCJZaWj");

    @Override
    public Object run(Binding binding) {
        try {
            logger.info("FrontFassQueryPlusExchangeCardInfo-》pin={}, param={}", binding.getVariable("pin"), JsonUtil.toJSONString(binding));
            if (Objects.isNull(binding.getVariable("pin"))) {
                logger.error("FrontFassQueryPlusExchangeCardInfo->用户pin为空！");
                //throw BusinessException.asBusinessException(BusinessErrorCode.PIN_IS_NULL);
                return null;
            }
            String pin = binding.getVariable("pin").toString();
            if (Objects.isNull(binding.getVariable("skuId"))) {
                logger.error("FrontFassQueryPlusExchangeCardInfo->用户【{}】请求入参skuId为空！", pin);
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            Long skuId = Long.parseLong(binding.getVariable("skuId").toString());
            if (Objects.isNull(binding.getVariable("skuType"))) {
                logger.error("FrontFassQueryPlusExchangeCardInfo->用户【{}】请求入参skuType为空！", pin);
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            if (Objects.isNull(binding.getVariable("submitOrderScene"))) {
                logger.error("FrontFassQueryPlusExchangeCardInfo->submitOrderScene为空！");
                throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
            }
            CouponOperationDTO couponResult = new CouponOperationDTO();
            // 以下为plus兑换查询假券逻辑，25年plus需求改动，当前端传入参数suportPlusExchange=true时，才去查询plus假券，控制同一个场景在不同业务下的plus假券漏出
            String suportPlusExchange = (String) binding.getVariable("suportPlusExchange");
            if(Objects.equals(suportPlusExchange,"true")){
                DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
                clientParam.setTenantId(Objects.isNull(binding.getVariable("tenantId")) ? "JD8888" : binding.getVariable("tenantId").toString());
                clientParam.setSkuId(skuId);
                DoctorServiceInfoClientDTO doctorServiceInfo = doctorInfoSearchRpc.queryDoctorServiceBySkuId(clientParam);
                logger.info("FrontFassQueryPlusExchangeCardInfo->doctorServiceInfo:{}",JsonUtil.toJSONString(doctorServiceInfo));
                if (doctorServiceInfo != null && doctorServiceInfo.getDoctorId() != null){
                    DoctorListClientParam param = new DoctorListClientParam();
                    param.setDoctorIdSet(Sets.newHashSet(doctorServiceInfo.getDoctorId()));
                    //不限制测试医生
                    param.setBaseTestDoctor(-1);
                    param.setTenantId(TenantTypeEnum.JD_JD.getCode());
                    param.setPageIndex(1);
                    param.setPageSize(1);
                    param.setStatus(-1);
                    param.setFictitiousSign(true);
                    List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByEsParam(param);
                    if (CollectionUtil.isNotEmpty(doctorInfoClientDTOS)){
                        Integer plusRemain = beneficialJdPlus.getJdPlusBeneficialSurplusCount(pin);
                        if (java.util.Objects.isNull(plusRemain) || plusRemain <= 0) {
                            logger.error("FrontFassQueryPlusExchangeCardInfo->用户【{}】对应的plus问诊权益次数为空！", pin);
                        }else {
                            CouponInfoDTO plusCoupon = getPlusCoupon(binding,pin,skuId);
                            if (plusCoupon != null){
                                couponResult.getAvailableCoupons().add(plusCoupon);
                            }
                        }
                    }
                }
            }

            // suportCouponTypeList 支持的假券类型  后续通过此字段判断需要查询的假券类型
            List<CouponInfoDTO> activityCoupon = getActivityCoupon(binding, pin, skuId);
            if (activityCoupon != null){
                couponResult.getAvailableCoupons().addAll(activityCoupon);
            }
            if (CollectionUtil.isNotEmpty(couponResult.getAvailableCoupons())){
                CouponInfoDTO maxCoupon = couponResult.getAvailableCoupons().stream()
               .min(Comparator.comparing(CouponInfoDTO::getEstimateCouponAmount))
               .orElse(null);
                if (maxCoupon != null){
                    for (CouponInfoDTO couponInfoDTO : couponResult.getAvailableCoupons()) {
                        if (maxCoupon.getId() != null && maxCoupon.getId().equals(couponInfoDTO.getId())){
                            couponInfoDTO.setSelected(true);
                            break;
                        }

                    }
                }
            }
            logger.info("FrontFassQueryPlusExchangeCardInfo-》pin={}, couponResult={}", binding.getVariable("pin"), JsonUtil.toJSONString(couponResult));
            return JsonUtil.parseObject(JsonUtil.toJSONString(couponResult), Map.class);
        } catch (Exception e) {
            logger.error("FrontFassQueryPlusExchangeCardInfo 脚本发生异常，自动降级！！！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassPlusExchangePopupsInfo_error, String.format("查询plus兑换卡片信息脚本异常, pin=%s, logId=%s", binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    private List<CouponInfoDTO> getActivityCoupon(Binding binding, String pin, Long skuId) {
        try {
            Integer orderScene= null;
            if (!Objects.isNull(binding.getVariable("submitOrderScene"))) {
                orderScene = (Integer) binding.getVariable("submitOrderScene");
            }
            DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
            clientParam.setTenantId(Objects.isNull(binding.getVariable("tenantId")) ? "JD8888" : binding.getVariable("tenantId").toString());
            clientParam.setSkuId(skuId);
            DoctorServiceInfoClientDTO doctorServiceInfo = doctorInfoSearchRpc.queryDoctorServiceBySkuId(clientParam);
            if (Objects.isNull(doctorServiceInfo) || !Objects.equals(doctorServiceInfo.getOnSellStatus(), 8)) {
                logger.info("FrontFassQueryPlusExchangeCardInfo->用户【{}】要使用plus兑换的服务【{}】下架了！", pin, skuId);
                return null;
            }
            List<Integer> suportCouponTypeList= null;
            if (!Objects.isNull(binding.getVariable("suportCouponTypeList"))) {
                suportCouponTypeList = (List<Integer>) binding.getVariable("suportCouponTypeList");
                logger.info("FrontFassQueryPlusExchangeCardInfo->suportCouponTypeList:{}",JsonUtil.toJSONString(suportCouponTypeList));
            }
            List<CouponInfoDTO> availableCoupons = new ArrayList<>();
            if(CollectionUtil.isNotEmpty(suportCouponTypeList)){
                for (Integer suportCouponType : suportCouponTypeList){
                    availableCouponsAddCouponRightDTO(availableCoupons,suportCouponType,pin,doctorServiceInfo,orderScene);
                }
            }else{
                availableCouponsAddCouponRightDTO(availableCoupons,95,pin,doctorServiceInfo,orderScene);
                availableCouponsAddCouponRightDTO(availableCoupons,96,pin,doctorServiceInfo,orderScene);
                // 视频门诊服务才加载新人活动优惠券
                logger.info("FrontFassQueryPlusExchangeCardInfo.getActivityCoupon skuId={}, serviceGroupId={}, equals={}", doctorServiceInfo.getSkuId(), doctorServiceInfo.getServiceGroupId(), Objects.equals(doctorServiceInfo.getServiceGroupId(), 2009));
                if(Objects.equals(doctorServiceInfo.getServiceGroupId(), 2009)){
                    availableCouponsAddCouponRightDTO(availableCoupons,99,pin,doctorServiceInfo,orderScene);
                }
            }
            return availableCoupons;
        } catch (Exception e) {
            logger.error("FrontFassQueryPlusExchangeCardInfo.getActivityCoupon 脚本发生异常，自动降级！！！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassPlusExchangePopupsInfo_error, String.format("查询活动卡片信息脚本异常, pin=%s, logId=%s", binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));

        }
        return null;
    }

    private void availableCouponsAddCouponRightDTO(List<CouponInfoDTO> availableCoupons, int activityTypeId, String pin, DoctorServiceInfoClientDTO doctorServiceInfo, Integer orderScene) {
        CouponRightQueryParam param1 = new CouponRightQueryParam();
        param1.setUserPin(pin);
        param1.setActivityTypeId(activityTypeId);
        if (!Integer.valueOf(99).equals(activityTypeId) && !Integer.valueOf(101).equals(activityTypeId)&&!Integer.valueOf(102).equals(activityTypeId)){
            param1.setRelationId(doctorServiceInfo.getDoctorId());
        }
        List<CouponRightDTO> couponRightDTOS1 = deductionInfoRpc.queryCouponRights(param1);
        logger.info("FrontFassQueryPlusExchangeCardInfo->用户【{}】,couponRightDTOS{}={}",pin,activityTypeId,JsonUtil.toJSONString(couponRightDTOS1));
        if (CollectionUtil.isNotEmpty(couponRightDTOS1)){
            List<CouponInfoDTO> availableCoupons1 = getCouponInfoDTOS(couponRightDTOS1, doctorServiceInfo,orderScene,activityTypeId);
            if (CollectionUtil.isNotEmpty(availableCoupons1)){
                availableCoupons.addAll(availableCoupons1);
            }
        }

    }

    private @NotNull List<CouponInfoDTO> getCouponInfoDTOS(List<CouponRightDTO> couponRightDTOS, DoctorServiceInfoClientDTO doctorServiceInfo, Integer orderScene, Integer activityTypeId) {
        List<CouponInfoDTO> availableCoupons = new ArrayList<CouponInfoDTO>();
        for (CouponRightDTO couponRightDTO : couponRightDTOS) {
            if (StringUtil.isNotBlank(couponRightDTO.getUseBusinessScene())) {
                List<Integer> integers = JsonUtil.parseArray(couponRightDTO.getUseBusinessScene(), Integer.class);
                if (!integers.contains(orderScene)) {
                    continue;
                }
            }

            if (Integer.valueOf(1).equals(couponRightDTO.getCpuponStatus()) && doctorServiceInfo.getCurrentPrice().compareTo(couponRightDTO.getThresholdAmount()) >= 0
                    && DateUtil.compareDate(couponRightDTO.getCouponBeginTime(),new Date()) < 1
                    && DateUtil.compareDate(couponRightDTO.getCouponEndTime(),new Date()) > -1) {
                CouponInfoDTO couponInfo = new CouponInfoDTO();
                couponInfo.setId(UUID.randomUUID().toString());
                couponInfo.setActivityId(couponRightDTO.getActivityId());
                couponInfo.setCouponId(couponRightDTO.getCouponId());
                couponInfo.setQuota(couponRightDTO.getThresholdAmount());
    //                couponInfo.setPlusTimes(1);
                couponInfo.setDiscount(couponRightDTO.getDiscountAmount());
                if(Objects.nonNull(couponRightDTO.getDirectReductionAmount())){
                    couponInfo.setDirectReductionAmount(couponRightDTO.getDirectReductionAmount());
                }
                if(Objects.nonNull(couponRightDTO.getCouponFormType())){
                    couponInfo.setCouponFormType(couponRightDTO.getCouponFormType());
                }
                if(Objects.nonNull(couponRightDTO.getExtendData())){
                    couponInfo.setExtendData(couponRightDTO.getExtendData());
                }
                couponInfo.setCouponFrontType(2);
                couponInfo.setEstimateCouponAmount(doctorServiceInfo.getCurrentPrice().subtract(couponInfo.getDiscount()));
                couponInfo.setCardTitle(couponRightDTO.getCouponTypeName());
                //              couponInfo.setCardDesc("需扣减1次PLUS专享问诊权益");
                couponInfo.setEndTime(couponRightDTO.getCouponEndTime());
                couponInfo.setEndTimeString(DateUtil.formatDate(couponRightDTO.getCouponEndTime(),"yyyy年MM月dd日"));
                couponInfo.setCardSecondDesc("不可与其他优惠券叠加使用");
                couponInfo.setDiscountPlatformAmount(couponRightDTO.getDiscountAmount());
                if(Objects.equals(couponRightDTO.getCouponFormType(),2)){
                    // 直减到多少钱
                    BigDecimal directReductionAmount = couponRightDTO.getDirectReductionAmount().stripTrailingZeros();
                    couponInfo.setEstimateCouponAmount(directReductionAmount);
                    couponInfo.setQuota(doctorServiceInfo.getCurrentPrice());
                    // 直减券的时候 这是差价
                    couponInfo.setDiscount(doctorServiceInfo.getCurrentPrice().subtract(directReductionAmount));
                    couponInfo.setCardTitle("京东新用户直减券");
                    if(couponRightDTO.getActivityTypeId()==101 || couponRightDTO.getActivityTypeId()==102){
                        couponInfo.setCardSecondDesc("仅可购买京东互联网医院 普通极速问诊服务");
                    }
                }
                if (Integer.valueOf(95).equals(activityTypeId)){
                    couponInfo.setDiscountPlatformAmount(null);
                    couponInfo.setDiscountDoctorAmount(couponRightDTO.getDiscountAmount());
                }
                couponInfo.setActivityDetailType(activityDetailTypeMap.get(activityTypeId));
                availableCoupons.add(couponInfo);
            }
        }
        logger.info("FrontFassQueryPlusExchangeCardInfo->availableCoupons:{}",JsonUtil.toJSONString(availableCoupons));
        return availableCoupons;
    }

    private CouponInfoDTO getPlusCoupon(Binding binding, String pin, Long skuId) {
        if (Objects.isNull(binding.getVariable("skuType"))) {
            logger.error("FrontFassQueryPlusExchangeCardInfo->用户【{}】请求入参skuType为空！", pin);
            return null;
        }
        if (Objects.isNull(binding.getVariable("submitOrderScene"))) {
            logger.error("FrontFassQueryPlusExchangeCardInfo->submitOrderScene为空！");
            return null;
        }
        Integer orderScene = (Integer) binding.getVariable("submitOrderScene");
        Integer plusRemain = beneficialJdPlus.getJdPlusBeneficialSurplusCount(pin);
        if (java.util.Objects.isNull(plusRemain) || plusRemain <= 0) {
            logger.error("FrontFassQueryPlusExchangeCardInfo->用户【{}】对应的plus问诊权益次数为空！", pin);
            return null;
        }
        try {
            CouponInfoDTO couponInfo = new CouponInfoDTO();
            couponInfo.setId(UUID.randomUUID().toString());
            DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
            clientParam.setTenantId(Objects.isNull(binding.getVariable("tenantId")) ? "JD8888" : binding.getVariable("tenantId").toString());
            clientParam.setSkuId(skuId);
            DoctorServiceInfoClientDTO doctorServiceInfo = doctorInfoSearchRpc.queryDoctorServiceBySkuId(clientParam);
            if (java.util.Objects.isNull(doctorServiceInfo) || !Objects.equals(doctorServiceInfo.getOnSellStatus(), 8)) {
                logger.info("FrontFassQueryPlusExchangeCardInfo->用户【{}】要使用plus兑换的服务【{}】下架了！", pin, skuId);
                return null;
            }
            // 判断兑换券门槛值
            Integer skuType = Integer.parseInt(binding.getVariable("skuType").toString());
            if (skuType == 1) {
                if (doctorServiceInfo.getJdPrice().compareTo(BigDecimal.valueOf(19.9)) < 0) {
                    logger.error("FrontFassQueryPlusExchangeCardInfo->用户【{}】不满足非定向plus兑换价格门槛，价格【{}】！", pin, doctorServiceInfo.getJdPrice());
                    return null;
                }
                couponInfo.setQuota(BigDecimal.valueOf(19.9));
            } else {
                if (doctorServiceInfo.getJdPrice().compareTo(BigDecimal.valueOf(60)) < 0) {
                    logger.error("FrontFassQueryPlusExchangeCardInfo->用户【{}】不满足定向plus兑换价格门槛，价格【{}】！", pin, doctorServiceInfo.getJdPrice());
                    return null;
                }
                // 定向服务医生义诊不展示兑换
                Map<String, ActivitySkuDTO> doctorActivityInfoMap = new HashMap<>();
                if (Objects.nonNull(binding.getVariable("doctorId"))) {
                    doctorActivityInfoMap = activityInfoService.getDoctorActivityInfo(Lists.newArrayList(Long.parseLong(binding.getVariable("doctorId").toString())));
                }
                ActivitySkuDTO activitySkuDTO = doctorActivityInfoMap.get(binding.getVariable("doctorId") + "-" + skuId);
                if (Objects.nonNull(activitySkuDTO)) {
                    logger.info("FrontFassQueryPlusExchangeCardInfo->用户【{}】定向服务医生义诊不展示兑换！", pin);
                    return null;
                }
                couponInfo.setQuota(BigDecimal.valueOf(60));
            }

            ExchangedAssetParam exchangedAssetParam = new ExchangedAssetParam();
            exchangedAssetParam.setAssetProvider("JDH");
            exchangedAssetParam.setUserPin(pin);
            exchangedAssetParam.setAssetType(10001);
            exchangedAssetParam.setBusinessScene(orderScene);
            Map<String, Object> extFieldMap = Maps.newHashMapWithExpectedSize(16);
            List<UserServicePackageAllFieldDTO> userServicePackageAllField = userAccountForAppRpc.queryBeneficialListWithPackage(this.getUserServicePackageCommonParam(pin));
            UserRightItemAllFieldDTO userBeneficial = this.getUserBeneficialDTOS(userServicePackageAllField);
            if (Objects.isNull(userBeneficial) || Objects.isNull(userBeneficial.getBusinessUserRightItemId())) {
                Profiler.businessAlarm("FrontFassQueryPlusExchangeCardInfoNotBeneficial", String.format("用户【%s】没有查到对应的plus兑换所需要的权益信息！，logid:%s", pin, MDC.get(SystemConstant.RX_LOGID)));
                logger.error("FrontFassQueryPlusExchangeCardInfo->用户【{}】没有查到对应的plus兑换所需要的权益信息！", pin);
                return null;
            }
            logger.info("FrontFassQueryPlusExchangeCardInfo-->userBeneficial:{}",JsonUtil.toJSONString(userBeneficial));
            extFieldMap.put("beneficialId", userBeneficial.getBusinessUserRightItemId());
            exchangedAssetParam.setExtFieldMap(extFieldMap);
            AssetInfoDTO assetInfo = new AssetInfoDTO();
            try {
                assetInfo = assetInfoQueryExportRpc.queryExchangedAsset("FrontFassQueryPlusExchangeCardInfo", exchangedAssetParam);
            } catch (Exception e) {
                logger.error("FrontFassQueryPlusExchangeCardInfo assetInfoQueryExportRpc.queryExchangedAsset发生异常自动降级！exchangedAssetParam={}", JsonUtil.toJSONString(exchangedAssetParam), e);
            }
            if (Objects.isNull(assetInfo) || Objects.isNull(assetInfo.getAmount())) {
                logger.error("FrontFassQueryPlusExchangeCardInfo->用户【{}】获取兑换虚拟资产信息失败！exchangedAssetParam={}", pin, JsonUtil.toJSONString(exchangedAssetParam));
                Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassQueryPlusExchangeCardInfo_error,
                        String.format("兑换卡片信息获取兑换虚拟资产信息失败！ pin=%s, logId=%s, exchangedAssetParam={}",
                                binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(exchangedAssetParam)));
                return null;
            }

            couponInfo.setPlusTimes(plusRemain);
            couponInfo.setDiscount(assetInfo.getAmount());
            couponInfo.setCouponFrontType(1);
            couponInfo.setEstimateCouponAmount(doctorServiceInfo.getCurrentPrice().subtract(couponInfo.getDiscount()));
            couponInfo.setCardTitle("PLUS专享问诊权益抵扣卡");
            couponInfo.setCardDesc("需扣减1次PLUS专享问诊权益");
            couponInfo.setCardSecondDesc("不可与其他优惠券叠加使用");
            couponInfo.setBeneficialId(userBeneficial.getBusinessUserRightItemId());
            couponInfo.setIntegralExchangeStatus("1");
            String extend = userBeneficial.getExtend();
            if(StringUtil.isNotBlank(extend)){
                try {
                    JSONObject ex = JsonUtil.parseObject(extend);
                    if(Objects.equals("virtualRight",ex.getString("specialFlag"))){
                        couponInfo.setCardDesc("扣减1个PLUS积分兑换2次问诊权益，本单消耗1次");
                        couponInfo.setIntegralExchangeStatus("2");
                    }
                }catch (Exception e){

                }
            }
            logger.info("FrontFassQueryPlusExchangeCardInfo-》pin={}, couponInfo={}", binding.getVariable("pin"), JsonUtil.toJSONString(couponInfo));
            return couponInfo;
        } catch (Exception e) {
            logger.error("FrontFassQueryPlusExchangeCardInfo 脚本发生异常，自动降级！！！", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_FrontFassPlusExchangePopupsInfo_error, String.format("查询plus兑换卡片信息脚本异常, pin=%s, logId=%s", binding.getVariable("pin"), MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }


    private UserServicePackageCommonParam getUserServicePackageCommonParam(String userPin) {
        UserServicePackageCommonParam userServicePackageCommonParam = new UserServicePackageCommonParam();
        List<ServicePackageStatusExportEnum> packageStatusExportEnumList = new ArrayList<>();
        packageStatusExportEnumList.add(ServicePackageStatusExportEnum.EXCHANGED);
        userServicePackageCommonParam.setUserPin(userPin);
        userServicePackageCommonParam.setIsQueryVirtualRight(Boolean.TRUE);
        userServicePackageCommonParam.setServicePackageStatusExportEnums(packageStatusExportEnumList);
        List<BeneficialProviderExportEnum> beneficialProviderExportEnums = new ArrayList<>();
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.JD_PLUS);
        beneficialProviderExportEnums.add(BeneficialProviderExportEnum.NEW_JD_PLUS);
        userServicePackageCommonParam.setBeneficialProviderExportEnums(beneficialProviderExportEnums);
        return userServicePackageCommonParam;
    }

    private UserRightItemAllFieldDTO getUserBeneficialDTOS(List<UserServicePackageAllFieldDTO> userServicePackageAllFieldDTOS) {
        for (UserServicePackageAllFieldDTO userServicePackageAllFieldDTO : userServicePackageAllFieldDTOS) {
            if (Objects.isNull(userServicePackageAllFieldDTO) || CollectionUtil.isEmpty(userServicePackageAllFieldDTO.getRightItems())){
                continue;
            }
            List<UserRightItemAllFieldDTO> rightItems = userServicePackageAllFieldDTO.getRightItems();
            UserRightItemAllFieldDTO userRightItemAllFieldDTO = rightItems.stream().filter(this::isHumanMedicine).findFirst().orElse(null);
            if (null != userRightItemAllFieldDTO){
                String extend = userRightItemAllFieldDTO.getExtend();
                if(StringUtil.isNotBlank(extend)){
                    try {
                        JSONObject ex = JsonUtil.parseObject(extend);
                        ex.put("specialFlag",userServicePackageAllFieldDTO.getSpecialFlag());
                        userRightItemAllFieldDTO.setExtend(ex.toJSONString());
                    }catch (Exception e){

                    }
                }
                return userRightItemAllFieldDTO;
            }
        }
        return null;
    }

    /**
     * 健管权益 - 是否人医的权益
     * 首先category=2 然后判断categoryType
     * categoryType为空或者为4 代表人医
     * categoryType不为空且为7 代表宠医
     *
     * 另外你们可能还需要做一下兜底：
     * 就是如果category和categoryType  都是空值的情况
     * 你需要判断businessType=405就是人医的
     *
     * @param rightItem
     * @return
     */
    private boolean isHumanMedicine(UserRightItemAllFieldDTO rightItem) {
        if (rightItem.getCategoryType() == null && rightItem.getCategory() == null){
            return rightItem.getBusinessType().equals(405);
        }
        return rightItem.getCategory().equals(2) && (null == rightItem.getCategoryType() || rightItem.getCategoryType().equals(4));
    }
}

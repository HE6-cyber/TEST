package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.google.common.collect.Sets;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityDetailResponse;
import com.jd.medicine.inventory.export.service.insurance.dto.CheckPolicyEligibilityRequest;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.rpc.inventory.insurance.InsuranceExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.SceneCodeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * IM医生列表服务组件脚本
 * @author pengdeman
 */
public class ImDoctorServiceScript extends SingletonScript {

    @Autowired
    private ActivityService activityService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private VegaService vegaService;

    /**
     * 查准时保服务
     */
    @Autowired
    private InsuranceExportServiceRpc insuranceExportServiceRpc;

    private static final Set<String> testResult =
            Sets.newHashSet("base","old1","old2","new1","new2","new3","new4","new5");
//            Sets.newHashSet("xiugai");
    @Override
    public Object run(Binding binding) {
        logger.info("ImDoctorServiceScript->binding={}", JsonUtil.toJSONString(binding));
        if (Objects.isNull(binding.getVariable("detailInfoMap")) || Objects.isNull(binding.getVariable("doctorListSearchSuppor")) || Objects.isNull(binding.getVariable("doctorItemList"))) {
            logger.error("ImDoctorServiceScript->入参存在问题");
            return null;
        }
        Map<Long, DoctorDetailInfoDTO> detailInfoMap = (Map<Long, DoctorDetailInfoDTO>) binding.getVariable("detailInfoMap");
        DoctorListSearchSupportDTO doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
        List<DoctorListItemDTO> doctorItemList = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
        if (MapUtils.isNotEmpty(detailInfoMap)) {
            // 查询医生的义诊活动信息
            List<Long> doctorIds = detailInfoMap.values().stream().map(DoctorDetailInfoDTO::getDoctorId).collect(Collectors.toList());
            Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(doctorIds);

            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPageName("qianrenDoctorDetail");
            pageABTestDTO.setPin(doctorListSearchSuppor.getPin());
            pageABTestDTO.setBoolDefaultValue(false);
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);

            // 计算千人千价价格
            Map<String, Map<String, Object>> servicePriceInfo = this.servicePriceProcesser(detailInfoMap, doctorListSearchSuppor, doctorItemList);
            logger.info("ImDoctorServiceScript->千人千价价格计算结果-->servicePriceInfo:{}",JsonUtil.toJSONString(servicePriceInfo));
            for (DoctorListItemDTO doctorListItemDto : doctorItemList) {
                if (CollectionUtil.isEmpty(doctorListItemDto.getServiceList())) {
                    continue;
                }
                Map<String, Object> floor6Config = (Map<String, Object>) doctorListSearchSuppor.getDoctorListConfig().get(DuccConstant.FLOOR6_CONFIG_KEY);
                Map<String, Map<String, Object>> doctorServiceConfig = (Map<String, Map<String, Object>>) floor6Config.get(DuccConstant.FLOOR6_DOCTOR_SERVICE_INFO);

                // 算法立减价格
                BigDecimal algorithmPrice = null;
                Services commonTextService = null;
                Services roundTexService = null;
                // 判断准时保的skuId
                List<Long> timelyShieldSkuId = new ArrayList<>();
                for (Services services : doctorListItemDto.getServiceList()) {
                    //服务基本属性为空，跳过当前循环
                    if (StringUtil.hasBlank(services.getSceneCode()) || services.getServiceTypeId() == null
                            || services.getBusinessTypeId() == null) {
                        continue;
                    }
                    String serviceKey = services.getServiceTypeId() + "-" + services.getBusinessTypeId()+ "-" + services.getSceneCode();
                    //配置中不存在当前服务，跳过当前循环
                    if (!doctorServiceConfig.containsKey(serviceKey)) {
                        continue;
                    }
                    services.setServiceTypeName(doctorServiceConfig.get(serviceKey).get(DuccConstant.FLOOR6_SERVICE_NAME).toString());
                    // 通过医生id和skuId获取义诊活动信息
                    ActivitySkuDTO activitySku = activityMap.get(doctorListItemDto.getDoctorId() + "-" + services.getSkuId());
                    // 去掉金额的小数点
                    try {
                        if (testResult.contains(pageTouchstoneResult.getGrayscaleResultString())) {
                            String key = services.getDoctorId()+"_"+services.getSkuId();

                            if (Objects.nonNull(services.getJdPrice())) {
                                int decimalPointIndex = services.getJdPrice().indexOf('.');
                                if (decimalPointIndex != -1) {
                                    services.setJdPrice(services.getJdPrice().substring(0, decimalPointIndex));
                                }
                            }
                            if (Objects.nonNull(services.getCurrentPrice())) {
                                int decimalPointIndex = services.getCurrentPrice().indexOf('.');
                                if (decimalPointIndex != -1) {
                                    services.setCurrentPrice(services.getCurrentPrice().substring(0, decimalPointIndex));
                                }
                            }
                            Map<String, Object> servicePriceMap = servicePriceInfo.get(key);
                            if(MapUtils.isNotEmpty(servicePriceMap) && Objects.nonNull(servicePriceMap.containsKey("finalPrice"))){
                                BigDecimal finalPrice = (BigDecimal)servicePriceMap.get("finalPrice");
                                logger.info("ImDoctorServiceScript->千人千价修改setCurrentPrice-->key:{},finalPrice:{}",key,finalPrice);
                                int decimalPointIndex = finalPrice.toPlainString().indexOf('.');
                                if (decimalPointIndex != -1) {
                                    services.setCurrentPrice(finalPrice.toPlainString().substring(0, decimalPointIndex));
                                }else{
                                    services.setCurrentPrice(finalPrice.toPlainString());
                                }
                            }
                        }
                    } catch (Exception e) {
                        logger.error("ImDoctorServiceScript -> 价格处理出现异常!");
                    }
                    //如果存在义诊服务，设置义诊属性，结束循环
                    if (Objects.nonNull(activitySku)) {
                        services.setActivityType(activitySku.getActivityType());
                        services.setActivityRemainingNum(activitySku.getRemainingNum());
                        //如果活动剩余名额大于0，设置该服务实时价格为活动价,否则设置为京东价
                        String activityPrice = activitySku.getActivityPrice().toString();
                        try {
                            if (testResult.contains(pageTouchstoneResult.getGrayscaleResultString())) {
                                int decimalPointIndex = activityPrice.indexOf('.');
                                if (decimalPointIndex != -1) {
                                    activityPrice = activityPrice.substring(0, decimalPointIndex);
                                }
                            }
                        } catch (Exception e) {
                            logger.error("ImDoctorServiceScript -> 活动价格处理出现异常!");
                        }
                        services.setJdPrice(activitySku.getRemainingNum() > 0 ? activityPrice : services.getJdPrice());
                        commonTextService = services;
                    }

                    if (SceneCodeEnum.ROUND.getCode().equals(services.getSceneCode())) {
                        roundTexService = services;
                    } else {
                        commonTextService = services;
                    }
                    // 获取到定向图文的skuId
                    if(null!=services.getServiceTypeId() && services.getServiceTypeId().equals(1) && services.getBusinessTypeId()==0 &&services.getSceneCode().equals("basic")){
                        timelyShieldSkuId.add(services.getSkuId());
                    }
                    // 获取到限次图文127的skuId
                    if(null!=services.getServiceGroupId() && services.getServiceGroupId().equals(1009) && Objects.equals(services.getOnSellStatus(), 8)){
                        timelyShieldSkuId.add(services.getSkuId());
                    }
                    String key = doctorListItemDto.getDoctorId()+"_"+services.getSkuId();
                    if (Objects.nonNull(servicePriceInfo.get(key)) && Objects.isNull(algorithmPrice)) {
                        Map<String, Object> priceMap = servicePriceInfo.get(key);
                        if (Objects.nonNull(priceMap.get("algorithmPrice"))) {
                            algorithmPrice = (BigDecimal) priceMap.get("algorithmPrice");
                        }
                    }
                }
                // 算法立减价格处理
                if (Objects.nonNull(algorithmPrice) && algorithmPrice.compareTo(BigDecimal.ZERO) > 0) {
                    if (Objects.nonNull(doctorListItemDto.getExtendInfo())) {
                        doctorListItemDto.getExtendInfo().put("discountLabelDesc", "立减"+algorithmPrice);
                        doctorListItemDto.getExtendInfo().put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
                    } else {
                        Map<String, Object> extendInfo = new HashMap<>();
                        extendInfo.put("discountLabelDesc", "立减"+algorithmPrice);
                        extendInfo.put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
                        // 判断是否有准时保服务
                        if(CollectionUtil.isNotEmpty(timelyShieldSkuId)){
                            List<CheckPolicyEligibilityRequest> checkPolicyEligibilityRequestList = new ArrayList<>();
                            timelyShieldSkuId.stream().forEach(skuId->{
                                // 封装入参
                                CheckPolicyEligibilityRequest checkPolicyEligibilityRequest = new CheckPolicyEligibilityRequest();
                                checkPolicyEligibilityRequest.setUserPin(doctorListSearchSuppor.getPin());
                                checkPolicyEligibilityRequest.setSkuId(skuId);
                                checkPolicyEligibilityRequest.setPolicyTypeId("timelyShield");
                                checkPolicyEligibilityRequestList.add(checkPolicyEligibilityRequest);
                            });
                            List<CheckPolicyEligibilityDetailResponse> checkPolicyEligibilityDetailResponses = insuranceExportServiceRpc.batchCheckPolicyEligibility(checkPolicyEligibilityRequestList);
                            if(areAnyEligible(checkPolicyEligibilityDetailResponses)){
                                extendInfo.put("isOnTimeInsuranceFlag", Boolean.TRUE);
                                extendInfo.put("isOnTimeInsuranceUrl", "https://pro.m.jd.com/mall/active/BU7FEWvhhysMD6pMM5AbZqmW2kF/index.html?showhead=no");
                            }
                        }
                        doctorListItemDto.setExtendInfo(extendInfo);
                    }
                }
                //如果存在轮次图文时，优先展示轮次图文
                if (Objects.nonNull(roundTexService)) {
                    doctorListItemDto.setServiceList(Arrays.asList(roundTexService));
                    continue;
                }
                if (Objects.nonNull(commonTextService)) {
                    doctorListItemDto.setServiceList(Arrays.asList(commonTextService));
                } else {
                    doctorListItemDto.setServiceList(null);
                }
            }
        }
        return null;
    }
    public static boolean areAnyEligible(List<CheckPolicyEligibilityDetailResponse> checkPolicyEligibilityDetailResponses) {
        if (CollectionUtils.isEmpty(checkPolicyEligibilityDetailResponses)) {
            return false;
        }
        return checkPolicyEligibilityDetailResponses.stream()
                .anyMatch(response -> "timelyShield".equals(response.getPolicyTypeId()) && Objects.equals(response.isEligible(),Boolean.TRUE));
    }

    /**
     * 计算平台服务费和算法价格
     * @param doctorInfoMap
     * @param doctorListSearchSuppor
     * @param doctorListItemDtos
     * @return
     */
    private Map<String, Map<String, Object>> servicePriceProcesser (Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorListItemDtos) {
        Map<String, Map<String, Object>> servicePriceInfo = new HashMap<>();
        try {
            String pin = doctorListSearchSuppor.getPin();
            // 未登录时不计算平台服务费和平台立减
            if (StringUtil.isBlank(pin)) {
                return new HashMap<>();
            }
            PageABTestDTO pageABTestDTO = new PageABTestDTO();
            pageABTestDTO.setPageName("qianrenDoctorDetail");
            pageABTestDTO.setPin(pin);
            pageABTestDTO.setBoolDefaultValue(false);
            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
            if (!testResult.contains(pageTouchstoneResult.getGrayscaleResultString())) {
                return new HashMap<>();
            }
            List<Map<String, Object>> doctorInfoList = new ArrayList<>();
            logger.info("ImDoctorServiceScript->servicePriceProcesserxx->doctorInfoList={}", JsonUtil.toJSONString(doctorListItemDtos));
            for (DoctorListItemDTO doctorListItemDto : doctorListItemDtos) {
                DoctorDetailInfoDTO doctorInfoDto = doctorInfoMap.get(doctorListItemDto.getDoctorId());
                if (Objects.nonNull(doctorInfoDto) && Objects.nonNull(doctorInfoDto.getTenantId()) && Objects.equals("JD1000", doctorInfoDto.getTenantId())) {
                    logger.info("ImDoctorServiceScript->卫材不处理计算价格逻辑！");
                    break;
                }
                if (CollectionUtil.isEmpty(doctorInfoDto.getDoctorServiceInfoList())) {
                    logger.info("ImDoctorServiceScript->servicePriceProcesser->此医生服务为空，doctorId={}", doctorListItemDto.getDoctorId());
                    continue;
                }
                List<DoctorServiceInfo> onsellList = doctorInfoDto.getDoctorServiceInfoList().stream().filter(doctorService -> doctorService.getOnSellStatus() == 8).collect(Collectors.toList());
                List<DoctorServiceInfo> imgTextServiceFilter = onsellList.stream()
                        .filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessType() == 0
                                && (Objects.equals(doctorServiceInfo.getSceneCode(),"basic") || Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")))).collect(Collectors.toList());

                logger.info("ImDoctorServiceScript->servicePriceProcesserxx->imgTextServiceFilter={}", JsonUtil.toJSONString(imgTextServiceFilter));
                if (CollectionUtil.isEmpty(imgTextServiceFilter)) {
                    logger.info("ImDoctorServiceScript->servicePriceProcesser->此医生基础图文服务为空，doctorId={}", doctorListItemDto.getDoctorId());
                    continue;
                }
                for(DoctorServiceInfo doctorServiceInfo : imgTextServiceFilter) {
                    Map<String, Object> doctorInfo = new HashMap<>();
                    doctorInfo.put("doctorId", doctorListItemDto.getDoctorId());
                    doctorInfo.put("skuId", doctorServiceInfo.getSkuId().toString());
                    doctorInfo.put("servicePrice", doctorServiceInfo.getJdPrice());
                    doctorInfo.put("secondDepartmentId",String.valueOf(doctorInfoDto.getSecondDepartId()));
                    doctorInfoList.add(doctorInfo);
                }
            }
            logger.info("ImDoctorServiceScript->servicePriceProcesserxx->doctorInfoList={}", JsonUtil.toJSONString(doctorInfoList));
            if (CollectionUtil.isEmpty(doctorInfoList)) {
                return servicePriceInfo;
            }
            Map<String, Object> param = new HashMap<>();
            param.put("patientPin", doctorListSearchSuppor.getPin());
            param.put("doctorInfoList", doctorInfoList);
            param.put("pageFlag","im_doctor_recommend");
            param.put("platformDiscountChainName","predictBatch_00");
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new3")){
//                param.put("platformDiscountChainName","predictBatch_7");
//            }
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new4")){
//                param.put("platformDiscountChainName","predictBatch_80");
//            }
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"old1") ||
//                    Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"old2") ||
//                    Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new1") ||
//                    Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new2")){
//                param.put("platformDiscountChainName","predictBatch_7");
//            }
//            if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new3")){
//                param.put("platformDiscountChainName","predictBatch_7");
//            }
            Map<String, Map<String, Object>> servicePriceInfoTemp = (Map<String, Map<String, Object>>) vegaService.executeScript("CalculatingServicePriceScript", param);
            if (MapUtils.isEmpty(servicePriceInfoTemp)) {
                logger.info("ImDoctorServiceScript->servicePriceProcesser->没查到CalculatingServicePriceScript信息");
                return servicePriceInfo;
            }
            servicePriceInfo = servicePriceInfoTemp;
        } catch(Exception e) {
            logger.error("ImDoctorServiceScript->servicePriceProcesser error=", e);
        }
        return servicePriceInfo;
    }
}
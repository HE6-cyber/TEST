package com.jd.newnethp.diag.front.center.service.script.recommend;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainParamDTO;
import com.jd.newnethp.diag.common.exchange.rpc.HmpCommonServicePackageApiServiceRpc;
import com.jd.newnethp.diag.common.exchange.rpc.UserAccountForAppRpc;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FinalPriceCouponResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuAndCouponResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.SkuCouponDTO;
import com.jd.newnethp.diag.front.center.export.recommend.dto.ImRecommendDoctorServiceDTO;
import com.jd.newnethp.diag.front.center.export.recommend.dto.ImRecommendServiceDTO;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.newuser.NewUserService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.order.SubmitOrderPageService;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.BeneficialJdPlusExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.coupon.CouponForSkuDTO;
import com.jd.newnethp.diag.patient.center.export.core.enums.CancelStatusEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.detail.NethpDoctorCombinedDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorBatchClientParam;
import com.jdh.user.front.jsf.export.dto.coupon.CouponDTO;
import com.jdh.user.front.jsf.export.dto.price.*;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * IM诊后推荐服务扩展能力脚本
 * @author pengdeman
 */
public class ImRecommendServiceExtendScript extends SingletonScript {

    @Autowired
    private BusinessSourceService businessSourceService;
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private GrayscaleService grayscaleService;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private BeneficialJdPlusExportServiceRpc beneficialJdPlusExportServiceRpc;
    @Resource
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private SubmitOrderPageService submitOrderPageService;
    @Resource
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Resource
    private VegaService vegaService;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;
    @Autowired
    private NewUserService newUserService;

    @Autowired
    private UserAccountForAppRpc userAccountForAppRpc;

    @Autowired
    private HmpCommonServicePackageApiServiceRpc hmpCommonServicePackageApiServiceRpc;

    @Override
    public Object run(Binding binding) {
        String pin = null;
        try {
            long startTime = System.currentTimeMillis();
            logger.info("ImRecommendServiceExtendScript->跟踪耗时1-脚本执行开始");
            Map<String, Object> paramMap = (Map<String, Object>) binding.getVariable("paramMap");
            logger.info("ImRecommendServiceExtendScript-run, paramMap:{}", JsonUtil.toJSONString(paramMap));
            ImRecommendDoctorServiceDTO imRecommendDoctorService = (ImRecommendDoctorServiceDTO) binding.getVariable("imRecommendDoctorService");
            // 判断站外
            Boolean isOutside = Boolean.FALSE;
            pin = (String) paramMap.get("pin");
            if (Objects.nonNull(paramMap.get("businessSource"))) {
                String businessSource = (String) paramMap.get("businessSource");
                QueryBusinessSourceMappingInfoParam param = new QueryBusinessSourceMappingInfoParam();
                param.setBusinessSource(businessSource);
                Map<String, Object> mapping = businessSourceService.queryBusinessSourceMappingInfo(param);
                if (Objects.nonNull(mapping) && mapping.size() > 0) {
                    isOutside = Boolean.TRUE;
                }
            }
            logger.info("ImRecommendServiceExtendScript->跟踪耗时2-极速问诊卡片构建开始");
            if (!isOutside) {
                if (Objects.isNull(imRecommendDoctorService.getExtendData())){
                    Map<String, Object> extendData = new HashMap<>();
                    imRecommendDoctorService.setExtendData(extendData);
                }
                imRecommendDoctorService.getExtendData().put("bottomAreaTitle", "若您有其他科室问题，");
                imRecommendDoctorService.getExtendData().put("bottomButtonText", "按疾病找医生");
                imRecommendDoctorService.getExtendData().put("bottomButtonUrl", "https://m.healthjd.com/doctorHospitalList/");
                Boolean plusUser = isPlus(pin);
                Long diagId = (Long) paramMap.get("diagId");
                String finalPin = pin;
                CompletableFuture<DiagInfoDTO> diagInfoDTOCompletableFuture =
                        CompletableFuture.supplyAsync(() -> diagDetailInfoRpc.queryDiagInfoByDiagId(finalPin, diagId), threadPoolTaskExecutor);
                // 问诊单信息
                DiagInfoDTO diagInfoDTO = diagInfoDTOCompletableFuture.get(300, TimeUnit.MILLISECONDS);
                logger.info("ImRecommendServiceExtendScript->跟踪耗时3-极速问诊卡片构建查询问诊单信息结束");
                // 获取极速问诊卡片信息
                Map map = businessFastDiagCard(pin, (Integer) paramMap.get("businessScene"), (Long) paramMap.get("doctorId"), (String) paramMap.get("tenantId"), diagInfoDTO, (Integer) paramMap.get("channel"));
                if (MapUtils.isNotEmpty(map)){
                    imRecommendDoctorService.getExtendData().putAll(map);
                }
                logger.info("ImRecommendServiceExtendScript->跟踪耗时3.1-极速问诊卡片构建结束");
                PageABTestDTO pageABTestDTO = new PageABTestDTO();
                pageABTestDTO.setPin(pin);
                pageABTestDTO.setPageName("showTimesCard");
                //试金石判断 是否需要展示次卡，如果
                PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(pageABTestDTO);
                if (StringUtil.equals(pageTouchstone.getLabel(),"new2")
                        || StringUtil.equals(pageTouchstone.getLabel(),"new3")){
                    // 构建次卡服务信息
                    Map recommendScriptMap = new HashMap();
                    recommendScriptMap.put("userPin",pin);
                    recommendScriptMap.put("diagInfoDTO",diagInfoDTO);
                    recommendScriptMap.put("isPlus",plusUser);
                    recommendScriptMap.put("pageTouchstone",pageTouchstone);
                    Map res = (Map)vegaService.executeScript("ImRecommentMultiUseCardScript", recommendScriptMap);
                    if (MapUtils.isNotEmpty(res)){
                        imRecommendDoctorService.getExtendData().put("multiUseCard",res);
                    }
                }
                imRecommendDoctorService.getExtendData().put("multiUseCardAbTest",pageTouchstone.getBuriedStr());
                logger.info("ImRecommendServiceExtendScript->跟踪耗时4-次卡服务构建结束");
            }
            logger.info("ImRecommendServiceExtendScript->跟踪耗时5-定向问诊优惠券逻辑开始");
            // 定向问诊优惠组件的展示逻辑处理 当前医生服务不可用该优惠券，则不展示该标签
            Map<String, Object> doctorDetailCouponExtendScriptParam = new HashMap<>();
            doctorDetailCouponExtendScriptParam.put("pin", pin);
            List<CouponForSkuDTO> componentSkuList = new ArrayList<>();
            CouponForSkuDTO couponForSkuDTO = new CouponForSkuDTO();
            couponForSkuDTO.setDoctorId((Long) paramMap.get("doctorId"));
            List<Long> skus = new ArrayList<>();
            if(CollectionUtil.isNotEmpty(imRecommendDoctorService.getImRecommendServices())){
                for (ImRecommendServiceDTO services : imRecommendDoctorService.getImRecommendServices()){
                    skus.add(services.getSkuId());
                }
                couponForSkuDTO.setSkus(skus);
                couponForSkuDTO.setPin(pin);
                componentSkuList.add(couponForSkuDTO);
            }
            doctorDetailCouponExtendScriptParam.put("componentSkuList", componentSkuList);
            logger.info("ImRecommendServiceExtendScript->execute-FrontFassDoctorDetailCouponExtendScript-param={}", JsonUtil.toJSONString(doctorDetailCouponExtendScriptParam));
            // 调用优惠信息组件
            Object res = vegaService.executeScript("FrontFassDoctorDetailCouponExtendScript", doctorDetailCouponExtendScriptParam);
            logger.info("ImRecommendServiceExtendScript->execute-FrontFassDoctorDetailCouponExtendScript-res={}", JsonUtil.toJSONString(res));
            if (Objects.nonNull(res)) {
                Map<String,Object> resMap = (Map<String, Object>) res;
                if (MapUtils.isNotEmpty(resMap)){
                    Map<String,Object> resMapNew = new HashMap<>();
                    resMapNew.put("orderCouponDetail",resMap);
                    imRecommendDoctorService.getExtendData().putAll(resMapNew);
                }
            }

            logger.info("ImRecommendServiceExtendScript->跟踪耗时6-到手价开始");
            // 进行实验，命中，则走到手价接口获取价格
            PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(pin);
            if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
                if (Objects.isNull(imRecommendDoctorService.getExtendData())) {
                    imRecommendDoctorService.setExtendData(new ConcurrentHashMap<>());
                }
                imRecommendDoctorService.getExtendData().put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
                imRecommendDoctorService.getExtendMap().put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
            }
            if (StringUtil.isNotBlank(pin) && (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString()))) {
                logger.info("ImRecommendServiceExtendScript->execute-imRecommendDoctorService:{}", JsonUtil.toJSONString(imRecommendDoctorService));
                // 只要不是base，就走到手价接口
                List<JdhFinalPriceSkuParam> skuParamList = imRecommendDoctorService.getImRecommendServices().stream().filter(e -> Objects.nonNull(e.getSkuId())).map(e -> {
                    JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
                    skuParam.setSkuId(String.valueOf(e.getSkuId()));
                    Integer businessScene = e.getBusinessScene();
                    if (Objects.isNull(businessScene)) {
                        businessScene = getBusinessScene(e.getServiceTypeId(), e.getBusinessTypeId(), e.getSceneCode(), paramMap.get("tenantId").toString(), null, false);
                    }
                    skuParam.setBusinessScene(businessScene);
                    return skuParam;
                }).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(skuParamList)) {
                    JdhFinalPriceParam param = new JdhFinalPriceParam();
                    param.setUserPin(pin);
                    param.setTenantId(paramMap.get("tenantId").toString());
                    param.setFirstCalculate(true);
                    param.setChannel((Integer) paramMap.get("channel"));
                    param.setSkuParamList(skuParamList);
                    param.setCalculateType("order");
                    logger.info("调用到手价接口,ImRecommendServiceExtendScript.run.158");
                    JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(param);

                    // 有没有减10优惠券
                    boolean discount10 = false;
                    // 有没有减20优惠券
                    boolean discount20 = false;

                    for (ImRecommendServiceDTO imRecommendService : imRecommendDoctorService.getImRecommendServices()) {
                        imRecommendService.setFinalPriceFlag("jdhFinalPrice");
                        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
                        JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(imRecommendService.getSkuId()));
                        if (Objects.isNull(feeDetailDTO)) {
                            continue;
                        }
                        imRecommendService.setCurrentPrice(feeDetailDTO.getFinalPrice().toPlainString());

                        FinalPriceCouponResultDTO couponResultDTO = new FinalPriceCouponResultDTO();
                        couponResultDTO.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList()));
                        couponResultDTO.setCanNotUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanNotUseCouponList()));

                        List<JdhFinalPriceSkuFeeItemDTO> feeList = feeDetailDTO.getFeeList();
                        if (CollectionUtil.isNotEmpty(feeList)) {
                            for (JdhFinalPriceSkuFeeItemDTO feeItemDTO : feeList) {
                                if (Objects.equals(feeItemDTO.getFeeType(), "plusBeneficial")) {
                                    // 当前有plus参与计算到手价
                                    imRecommendService.setShowPlusIcon(true);
                                }
                                break;
                            }
                        }

                        imRecommendService.setCouponResultDTO(couponResultDTO);

                        // 若有优惠券 且 还没找到减20优惠券，就继续循环找找，如果已经找到了减20的优惠券，就找全了券，就不用再循环找了
                        if (CollectionUtil.isNotEmpty(feeDetailDTO.getCanUseCouponList()) && !discount20) {
                            for (CouponDTO couponDTO : feeDetailDTO.getCanUseCouponList()) {
                                if (Objects.equals(couponDTO.getCouponType(), 31)) {
                                    if (Objects.equals("10", couponDTO.getDiscount())) {
                                        discount10 = true;
                                    }
                                    if (Objects.equals("20", couponDTO.getDiscount())) {
                                        discount20 = true;
                                    }
                                }
                            }
                        }
                    }
                    logger.info("调用到手价接口,ImRecommendServiceExtendScript.run, discount10:{}, discount20:{}", discount10, discount20);
                    // 处理文案
                    List<Map> labelTextList = new ArrayList<>();
                    if (discount10) {
                        labelTextList.add(new HashMap() {{
                            put("text", "满25减10");
                            put("color", "red");
                        }});
                    }
                    if (discount20) {
                        // labelTextList.size() > 0 说明已经有 满25减10了，这里要先加一个顿号
                        if (labelTextList.size() > 0) {
                            labelTextList.add(new HashMap() {{
                                put("text", "、");
                                put("color", "black");
                            }});
                        }
                        labelTextList.add(new HashMap() {{
                            put("text", "满50减20");
                            put("color", "red");
                        }});
                    }
                    if (labelTextList.size() > 0) {
                        labelTextList.add(0, new HashMap() {{
                            put("text", "专享");
                            put("color", "black");
                        }});
                    }

                    if (CollectionUtil.isNotEmpty(labelTextList)) {
                        Map<String, Object> plusCouponLabelInfo = new HashMap<>();
                        plusCouponLabelInfo.put("plusCouponLabel", labelTextList);
                        plusCouponLabelInfo.put("plusCouponDetailUrl", "https://pro.m.jd.com/mall/active/33AxdSgVg3dKayL5nzPABeoHU3NW/index.html");
                        imRecommendDoctorService.getExtendData().put("plusCouponLabelInfo", plusCouponLabelInfo);
                    }

                    // 订单详情页页-推荐服务调这里，构造文案
                    if (discount10 || discount10) {
                        Map<String, Object> doctorDetailCoupon = new HashMap<>();
                        doctorDetailCoupon.put("couponType", "plus");
                        if (discount20) {
                            doctorDetailCoupon.put("couponDesc", "抵10或20元");
                        } else if (discount10) {
                            // 说明只有一个PLUS券，此时只可能是满25减10元券，此时文案是PLUS抵10元
                            doctorDetailCoupon.put("couponDesc", "抵10元");
                        }
                        doctorDetailCoupon.put("plusCouponDetailUrl", "https://pro.m.jd.com/mall/active/33AxdSgVg3dKayL5nzPABeoHU3NW/index.html");
                        imRecommendDoctorService.getExtendData().put("recommendDoctorCantUseCoupon", doctorDetailCoupon);
                    }
                }
                logger.info("ImRecommendServiceExtendScript->跟踪耗时7-到手价结束");
            } else {
                // 老逻辑，不走千人千价
                // 千人千价到手价+立减标签逻辑
                try {
                    if (Objects.nonNull(imRecommendDoctorService) && CollectionUtil.isNotEmpty(imRecommendDoctorService.getImRecommendServices())) {
                        List<ImRecommendServiceDTO> imgTextServiceFilter = imRecommendDoctorService.getImRecommendServices().stream().filter(doctorServiceInfo -> (doctorServiceInfo.getServiceTypeId() == 1 && doctorServiceInfo.getBusinessTypeId() == 0
                                && (Objects.equals(doctorServiceInfo.getSceneCode(), "basic") || Objects.equals(doctorServiceInfo.getSceneCode(), "sessionRound")))).collect(Collectors.toList());
                        if (CollectionUtil.isNotEmpty(imgTextServiceFilter)) {
                            Long doctorId = (Long) paramMap.get("doctorId");
                            String tenantId = paramMap.get("tenantId").toString();
                            NethpDoctorCombinedDTO nethpDoctorCombined = getDoctorCombined(doctorId, tenantId);
                            if (Objects.isNull(nethpDoctorCombined)) {
                                return null;
                            }
                            Map<String, Object> param = new HashMap<>();
                            param.put("patientPin", pin);
                            List<Map<String, Object>> doctorInfoList = new ArrayList<>();
                            for (ImRecommendServiceDTO service : imgTextServiceFilter) {
                                Map<String, Object> doctorInfo = new HashMap<>();
                                doctorInfo.put("doctorId", doctorId);
                                doctorInfo.put("skuId", service.getSkuId().toString());
                                doctorInfo.put("servicePrice", new BigDecimal(service.getCurrentPrice()));
                                doctorInfo.put("secondDepartmentId", String.valueOf(nethpDoctorCombined.getSecondDepartId()));
                                doctorInfoList.add(doctorInfo);
                            }
                            param.put("doctorInfoList", doctorInfoList);
                            param.put("pageFlag", "im_recommend_service");
                            param.put("platformDiscountChainName", "predictBatch_00");
                            PageABTestDTO pageABTestDTO = new PageABTestDTO();
                            pageABTestDTO.setPageName("qianrenDoctorDetail");
                            pageABTestDTO.setPin(pin);
                            pageABTestDTO.setBoolDefaultValue(false);
                            PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pageABTestDTO);
//                        if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new3")){
//                            param.put("platformDiscountChainName","predictBatch_7");
//                        }
//                        if(Objects.equals(pageTouchstoneResult.getGrayscaleResultString(),"new4")){
//                            param.put("platformDiscountChainName","predictBatch_80");
//                        }
                            Map<String, Map<String, Object>> servicePriceInfo = (Map<String, Map<String, Object>>) vegaService.executeScript("CalculatingServicePriceScript", param);
                            if (MapUtils.isNotEmpty(servicePriceInfo)) {
                                for (ImRecommendServiceDTO service : imRecommendDoctorService.getImRecommendServices()) {
                                    String key = doctorId + "_" + service.getSkuId();
                                    if (MapUtils.isNotEmpty(servicePriceInfo) && Objects.nonNull(servicePriceInfo.get(key))) {
                                        Map<String, Object> priceMap = servicePriceInfo.get(key);
                                        if (Objects.nonNull(priceMap.get("finalPrice"))) {
                                            BigDecimal finalPrice = (BigDecimal) priceMap.get("finalPrice");
                                            //service.setJdPrice(finalPrice.stripTrailingZeros().toPlainString());
                                            service.setCurrentPrice(finalPrice.stripTrailingZeros().toPlainString());
                                        }
                                        // 算法立减价格
                                        if (Objects.nonNull(priceMap.get("algorithmPrice"))) {
                                            BigDecimal algorithmPrice = (BigDecimal) priceMap.get("algorithmPrice");
                                            //心理咨询师-6  心理治疗师=17
                                            if (algorithmPrice.compareTo(BigDecimal.ZERO) > 0 && !Objects.equals(nethpDoctorCombined.getProfessionType(), 6) && !Objects.equals(nethpDoctorCombined.getProfessionType(), 17)) {
                                                if (Objects.isNull(imRecommendDoctorService.getExtendData())) {
                                                    Map<String, Object> extendData = new HashMap<>();
                                                    imRecommendDoctorService.setExtendData(extendData);
                                                }
                                                imRecommendDoctorService.getExtendData().put("discountLabelDesc", "立减" + priceMap.get("algorithmPrice"));
                                                imRecommendDoctorService.getExtendData().put("discountLabelImg", "https://img14.360buyimg.com/imagetools/jfs/t1/247471/6/13987/1844/668b8295F1d1d95b8/803b5a565ea7e8ea.png");
                                            }
                                        }
                                    }
                                }
                            }
                            logger.info("ImRecommendServiceExtendScript -> run, 获取千人千价到手价+立减标签逻辑成功！imRecommendDoctorService={}", JsonUtil.toJSONString(imRecommendDoctorService));
                        }
                    }
                } catch (Exception e) {
                    logger.error("ImRecommendServiceExtendScript -> run error, 千人千价到手价+立减标签逻辑失败", e);
                }
            }
            logger.info("ImRecommendServiceExtendScript->跟踪耗时8, 整体耗时={}ms", System.currentTimeMillis() - startTime);
        } catch (Exception e) {
            logger.error("ImRecommendServiceExtendScript->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_ImRecommendServiceExtendScript_error, String.format("IM诊后推荐服务扩展脚本ImRecommendServiceExtendScript异常, pin=%s, logId=%s", pin, MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }

    private Map businessFastDiagCard(String pin, Integer businessScene, Long doctorId, String tenantId,DiagInfoDTO diagInfoDTO, Integer channel) {
        if (businessScene == null || !duccUtil.hasConfigByValue(DuccResource.DOCTOR_CONFIG, "ImRecommendServiceFastCardBusinessScene", businessScene)){
            return null;
        }
        Map<String, Object> extendData = new HashMap<>();
//        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(pin, "ImRecommendServiceFastCard", null, false);
//        extendData.put("buriedStr",pageTouchstoneResult.getBuriedStr());
//        if (!"new".equals(pageTouchstoneResult.getGrayscaleResultString())){
//            return extendData;
//        }


        // 查询plus权益次数
        try {
            String finalPin = pin;
            CompletableFuture<Integer> plusRemainFutrue = CompletableFuture.supplyAsync(() -> isPlusUser(finalPin), threadPoolTaskExecutor);
            CompletableFuture<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOCompletableFuture = CompletableFuture.supplyAsync(() -> getDoctorCombined(doctorId, tenantId), threadPoolTaskExecutor);
            //inquiryGuideScene=6 ------> businessScene=37
            String json = "{\"businessScene\":37,\"tenantType\":\"JD8888\",\"channel\":" + channel + "}";
            logger.info("ImRecommendServiceExtendScript->businessFastDiagCard, json={}", json);
            CompletableFuture<SkuAndCouponResultDTO> skuAndCouponResultDTOCompletableFuture = CompletableFuture.supplyAsync(() -> submitOrderPageService.getCardShowSkuInfoList(37, finalPin, null, json, JsonUtil.parseObject(json)), threadPoolTaskExecutor);

            Integer plusRemain = plusRemainFutrue.get(1000, TimeUnit.MILLISECONDS);
            SkuAndCouponResultDTO skuAndCouponResultDTO = skuAndCouponResultDTOCompletableFuture.get(1000, TimeUnit.MILLISECONDS);
            SkuCouponDTO skuCouponDTO = skuAndCouponResultDTO.getSkuCouponList().stream().findFirst().orElse(null);
            List list = new ArrayList();
            Map map = null;
            if (skuCouponDTO != null) {
                map = fastDiagCard(skuCouponDTO,plusRemain,diagInfoDTO,pin);
                // 极速新人券标签
                JSONObject bodyJson = new JSONObject();
                bodyJson.put("userPin", finalPin);
                bodyJson.put("sceneCode", "QuickDiagNewUser");
                bodyJson.put("sourcePage", "im");
                Object fastDiagNewUserLabel = newUserService.getNewUserLabel(bodyJson);
                if (Objects.nonNull(fastDiagNewUserLabel)) {
                    Map<String, Object> fastDiagNewUserLabelInfo = (Map<String, Object>) fastDiagNewUserLabel;
                    map.put("fastDiagNewUserLabel", fastDiagNewUserLabel);
                    map.put("bubbleIcon", fastDiagNewUserLabelInfo.get("labelUrl"));
                }
            }
            if (MapUtils.isNotEmpty(map)){
                list.add(map);
            }
            if (CollectionUtil.isNotEmpty(list)){
                extendData.put("fastDiagTitle","极速问诊服务");
                extendData.put("fastDiagList",list);

                NethpDoctorCombinedDTO doctorCombined = nethpDoctorCombinedDTOCompletableFuture.get(1000, TimeUnit.MILLISECONDS);
                String imRecommendServicesTitle = "当前医生服务";
                if (doctorCombined != null && StringUtil.isNotBlank(doctorCombined.getDocName())){
                    imRecommendServicesTitle = doctorCombined.getDocName() + "医生服务";
                    if (!Integer.valueOf(1).equals(doctorCombined.getProfessionType())){
                        imRecommendServicesTitle = doctorCombined.getDocName()+"咨询师服务";
                    }
                }
                extendData.put("imRecommendServicesTitle",imRecommendServicesTitle);
            }
        }catch (Throwable e){
            logger.error("ImRecommendServiceExtendScript.businessFastDiagCard",e);

        }

        return extendData;
    }


    private Integer isPlusUser(String userPin) {
        PlusBeneficialRemainParamDTO paramDTO = new PlusBeneficialRemainParamDTO();
        paramDTO.setUserPin(userPin);
        paramDTO.setBeneficialProviderList(Lists.newArrayList(16, 202));
        PlusBeneficialRemainDTO dto = beneficialJdPlusExportServiceRpc.queryPlusBeneficialRemainV2(paramDTO);
        if (dto != null){
            return dto.getCount();
        }
        return 0;
    }
    private Boolean isPlus(String userPin) {
       return isPlusUser(userPin) > 0;
    }


    private Map fastDiagCard(SkuCouponDTO skuCouponDTO, Integer plusRemain,DiagInfoDTO diagInfoDTO,String pin) {
        BigDecimal price = skuCouponDTO.getShowSkuInfoDTO().getPrice();
        String title = skuCouponDTO.getShowSkuInfoDTO().getTitle();
        List<Map<String, Object>> subtitleList = null;
        if (CollectionUtil.isNotEmpty(skuCouponDTO.getShowSkuInfoDTO().getSubtitleList())){
            subtitleList = Arrays.asList(skuCouponDTO.getShowSkuInfoDTO().getSubtitleList().get(0));
        }
//        String skuImage = skuCouponDTO.getShowSkuInfoDTO().getSkuImage();
        Map<String, Object> map = new HashMap<>();
        map.put("title", title);
        map.put("titleIcon", "https://img11.360buyimg.com/imagetools/jfs/t1/244219/19/25336/5588/673daa6dF37700d83/d5babf962cc2c3ce.png");
        map.put("price", price);
        map.put("skuId", skuCouponDTO.getShowSkuInfoDTO().getSkuId());
        if (plusRemain != null && plusRemain > 0 && price.compareTo(new BigDecimal(19.9)) >= 0) {
            map.put("price", price.subtract(new BigDecimal(10)));
            map.put("bubbleIcon", "https://img14.360buyimg.com/imagetools/jfs/t1/248156/6/25232/16321/673dad2fF74d4d46f/2d1edb3ef19589cc.png");
        }
//        if (!skuImage.contains("https")){
//            skuImage = "https://img13.360buyimg.com/imagetools/"+skuImage;
//        }
        map.put("skuImage", "https://img11.360buyimg.com/imagetools/jfs/t1/132909/23/49016/30405/673dad2fFccd16c11/528e97306d3daacd.png");
        if (CollectionUtil.isNotEmpty(subtitleList)){
            map.put("subtitleList", subtitleList);
        }
        map.put("btnText", "去咨询");
        map.put("jumpUrl", "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=6&pageFrom=RecForU");
        if(null!= diagInfoDTO){
            // 匿名用户不带diagId
            if(null!=diagInfoDTO.getPatientId()){
                // 只有!(10004||10005 ) &取消才带主诉 || 10001 带主诉
                Integer diagType = diagInfoDTO.getDiagType();
                if(10001 == diagType){
                    map.put("jumpUrl", "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=6&pageFrom=RecForU&diagId="+diagInfoDTO.getPlatformDiagId());
                }else{
                    if(10004 != diagType && 10005 != diagType){
                        if (CancelStatusEnum.CANCELED.getCancelStatus().equals(diagInfoDTO.getCancelStatus())
                                || CancelStatusEnum.WAIT_CANCEL.getCancelStatus().equals(diagInfoDTO.getCancelStatus())){
                            map.put("jumpUrl", "https://m.healthjd.com/s/preInquiryNew?inquiryGuideScene=6&pageFrom=RecForU&diagId="+diagInfoDTO.getPlatformDiagId());
                        }
                    }
                }
            }
        }
        map.put("onlineIcon", "https://img13.360buyimg.com/imagetools/jfs/t1/143973/26/48656/34071/004e5001F7c85b086/e067c01e97063a8c.gif");
        return map;
    }

    private NethpDoctorCombinedDTO getDoctorCombined(Long doctorId, String tenantId) {

        DoctorBatchClientParam param = new DoctorBatchClientParam();
        // 设置DoctorBatchClientParam对象的doctorIdSet和tenantId属性
        param.setDoctorIdSet(new HashSet<>(Arrays.asList(doctorId)));
        tenantId = tenantId == null ? FrontConstant.JD_TENANT_TYPE : tenantId;
        param.setTenantId(tenantId);
        // 从缓存中查询医生列表
        List<NethpDoctorCombinedDTO> nethpDoctorCombinedDTOS = doctorSearchRpc.queryDoctorListFromCache(param);
        if (CollectionUtil.isNotEmpty(nethpDoctorCombinedDTOS)){
            return nethpDoctorCombinedDTOS.stream().findFirst().orElse(null);
        }
        return null;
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
        logger.info("ImRecommendServiceExtendScript.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }

    /**
     * 获取问诊单场景值
     * @param serviceType
     * @param businessType
     * @param sceneCode
     * @param tenantId
     * @param businessSource
     * @param isYiZhen
     * @return
     */
    private Integer getBusinessScene(Integer serviceType, Integer businessType, String sceneCode, String tenantId, String businessSource, Boolean isYiZhen) {
        Map<String, Object> param = new HashMap<>();
        param.put("serviceType", serviceType);
        param.put("businessType", businessType);
        param.put("sceneCode", sceneCode);
        param.put("tenantId", tenantId);
        param.put("businessSource", businessSource);
        param.put("isYiZhen", isYiZhen);
        Integer businessScene = (Integer) vegaService.executeScript("SkuAndBusinessSceneScript", param);
        return businessScene;
    }
}

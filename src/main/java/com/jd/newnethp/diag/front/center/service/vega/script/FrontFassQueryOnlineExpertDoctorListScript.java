package com.jd.newnethp.diag.front.center.service.vega.script;


import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDepartmentParam;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.user.front.jsf.export.dto.coupon.CouponDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceParam;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceResultDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuFeeDetailDTO;
import com.jdh.user.front.jsf.export.dto.price.JdhFinalPriceSkuParam;
import groovy.lang.Binding;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;

/**
 * 获取专家在线医生列表
 * 以前这个jsf接口是查医生列表的：com.jd.newnethp.diag.front.center.export.patient.color.DoctorListExport#queryDoctorListByScene(java.util.Map)
 * 不过这个jsf接口出参是list，不太方便，所以搞一个新接口
 *
 * @author zhangyafeng1
 * @date 2025-04-17 20:56
 */
public class FrontFassQueryOnlineExpertDoctorListScript extends SingletonScript {

    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;
    @Autowired
    private VegaService vegaService;

    @Override
    public Object run(Binding binding) {

        HallDepartmentParam hallDepartmentParam = buildParam(binding);
        if (Objects.isNull(hallDepartmentParam)) {
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }

        if (StringUtil.isEmpty(hallDepartmentParam.getUserPin())) {
            return JsfResultUtil.buildJsfResult(BusinessErrorCode.PIN_IS_NULL);
        }
        // 医生列表
        List<HallDoctorDTO> hallDoctorDTOS = doctorBaseInfoService.queryDoctorListByScene(hallDepartmentParam);

        Map<String, Object> result = new HashMap<>();


        if (CollectionUtil.isNotEmpty(hallDoctorDTOS)) {
            result.put("doctorList", hallDoctorDTOS);
            dealFinalPrice(result, hallDoctorDTOS, hallDepartmentParam);
        }

        return result;
    }

    /**
     * 构造参数
     *
     * @param binding
     * @return
     */
    private HallDepartmentParam buildParam(Binding binding) {
        String pin = (String) binding.getVariable("pin");
        String departmentId = (String) binding.getVariable("departmentId");
        Date appointDate = (Date) binding.getVariable("appointDate");
        String appointTime = (String) binding.getVariable("appointTime");
        String sceneCode = (String) binding.getVariable("sceneCode");
        Long patientId = (Long) binding.getVariable("patientId");
        Integer docTitleType = (Integer) binding.getVariable("docTitleType");
        Integer secondDepartmentId = (Integer) binding.getVariable("secondDepartmentId");
        Integer firstDepartmentId = (Integer) binding.getVariable("firstDepartmentId");
        Double lat = (Double) binding.getVariable("lat");
        Double lon = (Double) binding.getVariable("lon");
        Integer channel = (Integer) binding.getVariable("channel");

        boolean checkParam = Objects.isNull(departmentId) && Objects.isNull(appointDate) && Objects.isNull(appointTime)
                && Objects.isNull(sceneCode) && Objects.isNull(patientId) && Objects.isNull(docTitleType)
                && Objects.isNull(secondDepartmentId) && Objects.isNull(firstDepartmentId)
                && Objects.isNull(lat) && Objects.isNull(lon) && Objects.isNull(channel);

        if (checkParam) {
            return null;
        }

        HallDepartmentParam param = new HallDepartmentParam();
        param.setDepartmentId(departmentId);
        param.setAppointDate(appointDate);
        param.setAppointTime(appointTime);
        param.setUserPin(pin);
        param.setSceneCode(sceneCode);
        param.setPatientId(patientId);
        param.setDocTitleType(docTitleType);
        param.setSecondDepartmentId(secondDepartmentId);
        param.setFirstDepartmentId(firstDepartmentId);
        param.setLat(lat);
        param.setLon(lon);
        param.setChannel(channel);

        return param;
    }

    private void dealFinalPrice(Map<String, Object> result, List<HallDoctorDTO> hallDoctorDTOS, HallDepartmentParam hallDepartmentParam) {
        PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(hallDepartmentParam.getUserPin());
        if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
            result.put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
        }
        if (StringUtil.isBlank(hallDepartmentParam.getUserPin()) || !Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) && !Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
            return;
        }

        // 调用到手价接口
        JdhFinalPriceParam jdhFinalPriceParam = new JdhFinalPriceParam();
        jdhFinalPriceParam.setFirstCalculate(Boolean.TRUE);
        jdhFinalPriceParam.setChannel(hallDepartmentParam.getChannel());
        jdhFinalPriceParam.setUserPin(hallDepartmentParam.getUserPin());
        jdhFinalPriceParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        jdhFinalPriceParam.setCalculateType("show");
        List<JdhFinalPriceSkuParam> skuParamList = new ArrayList<>();
        for (HallDoctorDTO doctorDTO : hallDoctorDTOS) {
            for (Services services : doctorDTO.getServiceList()) {
                if (Objects.isNull(services.getSkuId())) {
                    continue;
                }
                JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
                skuParam.setSkuId(String.valueOf(services.getSkuId()));
                Integer businessScene = getBusinessScene(services.getServiceTypeId(), services.getBusinessTypeId(), services.getSceneCode(), TenantTypeEnum.JD_JD.getCode(), null, services.getIsJdVolunteer());
                skuParam.setBusinessScene(services.getBusinessScene());
                if (Objects.isNull(services.getBusinessScene())) {
                    skuParam.setBusinessScene(businessScene);
                    services.setBusinessScene(businessScene);
                } else if (!Objects.equals(services.getBusinessScene(), businessScene)) {
                    logger.error("ReSetHallDoctorDTOPriceFass->dealFinalPrice-businessScene不一致,businessScene={}, services:{}", businessScene, JsonUtil.toJSONString(services));
                    String msg = "问诊单场景和通过SkuAndBusinessSceneScript脚本获取到的问诊单场景不一致，请检查！,traceId=" + MDC.get(SystemConstant.NHP_TRACE_LOGID);
                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_BUSINESS_SCENE_NOT_EQUAL_ERROR, msg);
                }
                skuParam.setPlatformDiscountChainName("predictBatch_00");
                skuParamList.add(skuParam);
            }
        }
        if (CollectionUtil.isEmpty(skuParamList)) {
            logger.info("准备调用到手价接口，无sku，不再调用,FrontFassQueryOnlineExpertDoctorListScript.dealFinalPrice.168");
            return;
        }
        jdhFinalPriceParam.setSkuParamList(skuParamList);
        logger.info("调用到手价接口,FrontFassQueryOnlineExpertDoctorListScript.dealFinalPrice.163");
        // rpc查询到手价
        JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(jdhFinalPriceParam);
        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();

        // 有没有减10优惠券
        boolean discount10 = false;
        // 有没有减20优惠券
        boolean discount20 = false;

        // 循环设定价格、优惠券
        for (HallDoctorDTO doctorDTO : hallDoctorDTOS) {
            for (Services services : doctorDTO.getServiceList()) {
                JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(services.getSkuId()));
                if (Objects.isNull(feeDetailDTO)) {
                    continue;
                }
                services.setCurrentPrice(feeDetailDTO.getFinalPrice().toPlainString());
                services.setJdPrice(feeDetailDTO.getSkuPrice().toPlainString());
                services.setOriginPrice(services.getJdPrice());
                services.setPlatformDiscountChainName("predictBatch_00");
                services.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList()));
                services.setFinalPriceFlag("jdhFinalPrice");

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
        }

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
        Map<String, Object> plusCouponLabelInfo = new HashMap<>();
        if (CollectionUtil.isNotEmpty(labelTextList)) {
            plusCouponLabelInfo.put("plusCouponLabel", labelTextList);
            plusCouponLabelInfo.put("plusCouponDetailUrl", "https://pro.m.jd.com/mall/active/33AxdSgVg3dKayL5nzPABeoHU3NW/index.html");
            result.put("plusCouponLabelInfo", plusCouponLabelInfo);
        }
    }

    /**
     * 获取问诊单场景值
     *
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

    /**
     * plus v2.0实验
     *
     * @param userPin
     * @return
     */
    private PageTouchstoneResult grayOfPlusV2(String userPin) {
        //开始灰度
        PageABTestDTO dto = new PageABTestDTO();
        dto.setPageName("plusv2");
        dto.setPin(userPin == null ? GrayscaleConstants.DEFAULT_NULL_PIN : userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        logger.info("FrontFassQueryOnlineExpertDoctorListScript.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }
}

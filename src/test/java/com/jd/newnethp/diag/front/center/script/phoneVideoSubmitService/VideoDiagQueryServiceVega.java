package com.jd.newnethp.diag.front.center.script.phoneVideoSubmitService;

import com.google.common.collect.Maps;
import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FinalPriceCouponResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.FinalPriceCouponDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorServiceParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.user.front.jsf.export.dto.price.*;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 视频问诊排班页服务选择
 */
public class VideoDiagQueryServiceVega extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Autowired
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;
    /**
     * 权益业务场景与问诊场景值映射
     */
    private static Map<Integer,Integer> BENEFICIALATTRIBUTE_DIAGSCENE_VIDEO = new HashMap<Integer, Integer>() {{put(493, 507);put(409, 507);}};

    /**
     * 权益业务场景与问诊场景值映射 -- 非医
     */
    private static Map<Integer,Integer> BENEFICIALATTRIBUTE_DIAGSCENE_VIDEO_NONDOCTOR = new HashMap<Integer, Integer>() {{put(493, 528);put(409, 528);}};


    /**
     * 1、权益-pin合法
     * 2、权益类型匹配问诊场景
     * 3、sku展示价格处理
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {

        logger.info("VideoDiagQueryServiceVega script binging={}", JsonUtil.toJSONString(binding));
        DoctorServiceParam param = (DoctorServiceParam) binding.getVariable("param");
        List<DoctorPhoneDiagDTO> doctorPhoneDiagDTOList = (List<DoctorPhoneDiagDTO>) binding.getVariable("doctorPhoneDiagDTOList");
        doctorPhoneDiagDTOList.forEach(p -> {
            if (param.getBeneficialId() != null && param.getBeneficialId() > 0) {
                p.setBusinessScene(369);
            } else {
                if (!Objects.equals(p.getBusinessScene(), 680)){
                    p.setBusinessScene((p.getProfessionType() != null && p.getProfessionType() != 1) ? 320 : 69);
                }
            }
        });
        if (param.getBeneficialId() == null){
            if (CollectionUtil.isNotEmpty(doctorPhoneDiagDTOList)) {
                // 进行实验，命中，则走到手价接口获取价格
                PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(param.getUserPin());
                if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
                    for (DoctorPhoneDiagDTO diagDTO : doctorPhoneDiagDTOList) {
                        // 循环设置实验结果
                        diagDTO.getExtendInfo().put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
                    }
                }
                if (StringUtil.isNotBlank(param.getUserPin()) && (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString()))) {
                    List<JdhFinalPriceSkuParam> skuParamList = doctorPhoneDiagDTOList.stream().filter(e -> Objects.nonNull(e.getSkuId())).map(e -> {
                        JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
                        skuParam.setSkuId(String.valueOf(e.getSkuId()));
                        skuParam.setBusinessScene(e.getBusinessScene());
                        return skuParam;
                    }).collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(skuParamList)) {
                        // 只要不是base，就走到手价接口
                        JdhFinalPriceParam finalPriceParam = new JdhFinalPriceParam();
                        finalPriceParam.setUserPin(param.getUserPin());
                        finalPriceParam.setTenantId(StringUtil.isNoneBlank(param.getTenantId()) ? param.getTenantId() : PatientHallAssembler.TEND_ID);
                        finalPriceParam.setFirstCalculate(true);
                        finalPriceParam.setChannel(param.getChannel());
                        finalPriceParam.setSkuParamList(skuParamList);
                        finalPriceParam.setCalculateType("order");
                        logger.info("调用到手价接口,VideoDiagQueryServiceVega.run.121");
                        JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(finalPriceParam);
                        for (DoctorPhoneDiagDTO diagDTO : doctorPhoneDiagDTOList) {
                            Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
                            JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(diagDTO.getSkuId()));
                            if (Objects.isNull(feeDetailDTO)) {
                                continue;
                            }
                            diagDTO.setPrice(feeDetailDTO.getFinalPrice());
                            diagDTO.setFinalPriceFlag("jdhFinalPrice");

                            List<FinalPriceCouponDTO> canUseCouponList = FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList());
                            List<FinalPriceCouponDTO> canNotUseCouponList = FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanNotUseCouponList());

                            FinalPriceCouponResultDTO couponResultDTO = new FinalPriceCouponResultDTO();
                            couponResultDTO.setCanUseCouponList(canUseCouponList);
                            couponResultDTO.setCanNotUseCouponList(canNotUseCouponList);

                            List<JdhFinalPriceSkuFeeItemDTO> feeList = feeDetailDTO.getFeeList();
                            if (CollectionUtil.isNotEmpty(feeList)) {
                                for (JdhFinalPriceSkuFeeItemDTO feeItemDTO : feeList) {
                                    if (Objects.equals(feeItemDTO.getFeeType(), "plusBeneficial")) {
                                        // 当前有plus参与计算到手价
                                        diagDTO.setShowPlusIcon(true);
                                    }
                                    break;
                                }
                            }

                            diagDTO.setCouponResultDTO(couponResultDTO);
                        }
                    }
                }
            }

            return doctorPhoneDiagDTOList;
        }

        UserBeneficialDTO userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(param.getUserPin(),param.getBeneficialId());
        if (userBeneficialDTO == null){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("VideoDiagQueryServiceVega error, logId=%s, 权益信息为空", MDC.get(SystemConstant.RX_LOGID)));
            return doctorPhoneDiagDTOList;
        }
        if (!BENEFICIALATTRIBUTE_DIAGSCENE_VIDEO.containsKey(userBeneficialDTO.getBeneficialAttribute()) || !BENEFICIALATTRIBUTE_DIAGSCENE_VIDEO_NONDOCTOR.containsKey(userBeneficialDTO.getBeneficialAttribute())){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("VideoDiagQueryServiceVega error, logId=%s, 权益绑定服务类型错误", MDC.get(SystemConstant.RX_LOGID)));
            return doctorPhoneDiagDTOList;
        }
        List<EquityCategoryDoctorDTO> itemDoctorInfo = rightItemRecordServiceRpc.getItemDoctorInfo(param.getBeneficialId());
        if (CollectionUtil.isEmpty(itemDoctorInfo)){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("VideoDiagQueryServiceVega error, logId=%s, 权益未绑定sku", MDC.get(SystemConstant.RX_LOGID)));
            return doctorPhoneDiagDTOList;
        }
        Set<Long> skuCollect = itemDoctorInfo.stream().map(item -> item.getSkuId()).collect(Collectors.toSet());
        Iterator<DoctorPhoneDiagDTO> iterator = doctorPhoneDiagDTOList.iterator();
        while (iterator.hasNext()) {
            DoctorPhoneDiagDTO item = iterator.next();
            if (!skuCollect.contains(item.getSkuId())) {
                iterator.remove();
            }
        }
        if (CollectionUtil.isEmpty(doctorPhoneDiagDTOList)){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("VideoDiagQueryServiceVega error, logId=%s, 定向视频服务履约,医生服务已关闭", MDC.get(SystemConstant.RX_LOGID)));
            RpcResultErrorCode rpcResultErrorCode = new RpcResultErrorCode("201181","服务已关闭，请选择其他服务或联系客服");
            throw   new BusinessException(rpcResultErrorCode);
        }
        for (DoctorPhoneDiagDTO doctorPhoneDiagDTO : doctorPhoneDiagDTOList) {
            if (skuCollect.contains(doctorPhoneDiagDTO.getSkuId())){
                doctorPhoneDiagDTO.setPayPrice(BigDecimal.ZERO);
                doctorPhoneDiagDTO.setPrice(BigDecimal.ZERO);
                //493 通用定向视频
                //494 通用定向电话
                //495 通用定向图文
                Integer doctorProfessionType = getDoctorProfessionType(param.getTenantId(), doctorPhoneDiagDTO.getSkuId());
                Integer diagScene = getDiagScene(doctorProfessionType,userBeneficialDTO.getBeneficialAttribute());
                doctorPhoneDiagDTO.setBusinessScene(diagScene);
                Map<String,Object> operationTypes = Maps.newHashMap();
                operationTypes.put("hideCoupon",1);
                operationTypes.put("deletePatientJump",1);
                doctorPhoneDiagDTO.setOperationTypes(operationTypes);
                // 外部的权益(provider == 217)，场景值置为816，比如博瑞权益
                if (Objects.equals(userBeneficialDTO.getBeneficialProvider(), 217)) {
                    doctorPhoneDiagDTO.setBusinessScene(816);
                }
                // 在定向视频提单这里使用的都是普通权益，所以写死固定值，有问题找其桔
                doctorPhoneDiagDTO.setSubmitBeneficialType(1);
                doctorPhoneDiagDTO.setSubmitBeneficialCategory(4);

            }
        }
        logger.info("VideoDiagQueryServiceVega doctorPhoneDiagDTOList={}", JsonUtil.toJSONString(doctorPhoneDiagDTOList));
        return doctorPhoneDiagDTOList;


    }

    private Integer getDoctorProfessionType(String tenantType,Long skuId){
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = new DoctorServiceQueryClientParam();
        doctorServiceQueryClientParam.setSkuId(skuId);
        if (StringUtil.isEmpty(tenantType)) {
            doctorServiceQueryClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        } else {
            doctorServiceQueryClientParam.setTenantId(tenantType);
        }
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoBySkuId(doctorServiceQueryClientParam);
        List<ProfessionInfoClientDTO> professionInfoList = doctorInfoDetailClientDTO.getProfessionInfoList();
        if(CollectionUtil.isNotEmpty(professionInfoList) && professionInfoList.get(0) != null) {
            Integer professionType = professionInfoList.get(0).getProfessionType();
            return professionType;
        }
        return null;
    }

    private  Integer getDiagScene(Integer professionType,Integer beneficialAttribute){
        //如果职业是医生
        if (ProfessionTypeEnum.PROFESSION_DOCTOR.getType().equals(professionType)){
            return BENEFICIALATTRIBUTE_DIAGSCENE_VIDEO.get(beneficialAttribute);
        }else {
            //如果职业是非医
            return BENEFICIALATTRIBUTE_DIAGSCENE_VIDEO_NONDOCTOR.get(beneficialAttribute);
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
        logger.info("VideoDiagQueryServiceVega.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }

}

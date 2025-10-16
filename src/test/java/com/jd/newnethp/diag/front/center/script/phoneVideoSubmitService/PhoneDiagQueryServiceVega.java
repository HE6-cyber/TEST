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
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.export.dto.QueryDoctorPhoneDiagServiceParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.nethp.base.export.enums.ProfessionTypeEnum;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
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
 * 电话问诊排班页服务选择
 */
public class PhoneDiagQueryServiceVega extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Autowired
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    /**
     * 权益业务场景与问诊场景值映射-- 医生
     */
    private static Map<Integer,Integer> BENEFICIALATTRIBUTE_DIAGSCENE_PHONE = new HashMap<Integer, Integer>() {{put(494, 506);put(408, 506);}};
    /**
     * 权益业务场景与问诊场景值映射 -- 非医
     */
    private static Map<Integer,Integer> BENEFICIALATTRIBUTE_DIAGSCENE_PHONE_NONDOCTOR = new HashMap<Integer, Integer>() {{put(494, 527);put(408, 527);}};


    /**
     * 1、权益-pin合法
     * 2、权益类型匹配问诊场景
     * 3、sku展示价格处理
     * @param binding
     * @return
     */
    @Override
    public Object run(Binding binding) {
        logger.info("PhoneDiagQueryServiceVega script binging={}", JsonUtil.toJSONString(binding));
        QueryDoctorPhoneDiagServiceParam param = (QueryDoctorPhoneDiagServiceParam) binding.getVariable("param");
        List<DoctorPhoneDiagDTO> doctorPhoneDiagDTOList = (List<DoctorPhoneDiagDTO>) binding.getVariable("doctorPhoneDiagDTOList");
        if (param.getBeneficialId() == null){
            return doctorPhoneDiagDTOList;
        }
        UserBeneficialDTO userBeneficialDTO = (UserBeneficialDTO)binding.getVariable("userBeneficialDTO");

        if(Objects.isNull(userBeneficialDTO)){
            userBeneficialDTO = userAccountForAppExportServiceRpc.queryBeneficial(param.getUserPin(),param.getBeneficialId());
        }
        if (userBeneficialDTO == null){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("PhoneDiagQueryServiceVega error, logId=%s, 权益信息为空", MDC.get(SystemConstant.RX_LOGID)));
            return doctorPhoneDiagDTOList;
        }
        if (!BENEFICIALATTRIBUTE_DIAGSCENE_PHONE.containsKey(userBeneficialDTO.getBeneficialAttribute()) || !BENEFICIALATTRIBUTE_DIAGSCENE_PHONE_NONDOCTOR.containsKey(userBeneficialDTO.getBeneficialAttribute())){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("PhoneDiagQueryServiceVega error, logId=%s, 权益绑定服务类型错误", MDC.get(SystemConstant.RX_LOGID)));
            return doctorPhoneDiagDTOList;
        }
        List<EquityCategoryDoctorDTO> itemDoctorInfo = rightItemRecordServiceRpc.getItemDoctorInfo(param.getBeneficialId());
        if (CollectionUtil.isEmpty(itemDoctorInfo)){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("PhoneDiagQueryServiceVega error, logId=%s, 权益未绑定sku", MDC.get(SystemConstant.RX_LOGID)));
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
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_EXCUTE_SCRIPT_ERROR, String.format("PhoneDiagQueryServiceVega error, logId=%s, 定向电话服务履约,医生sku已经下架", MDC.get(SystemConstant.RX_LOGID)));
            RpcResultErrorCode rpcResultErrorCode = new RpcResultErrorCode("201181","服务已关闭，请选择其他服务或联系客服");
            throw   new BusinessException(rpcResultErrorCode);
        }
        logger.info("PhoneDiagQueryServiceVega|处理后doctorPhoneDiagDTOList={}，skuSet={}", JsonUtil.toJSONString(doctorPhoneDiagDTOList),skuCollect);
        for (DoctorPhoneDiagDTO doctorPhoneDiagDTO : doctorPhoneDiagDTOList) {
            if (skuCollect.contains(doctorPhoneDiagDTO.getSkuId())){
                doctorPhoneDiagDTO.setPayPrice(BigDecimal.ZERO);
                doctorPhoneDiagDTO.setPrice(BigDecimal.ZERO);
                // 根据权益业务场景 和 医生职业等信息兑换 提单场景 （区分医生和非医）
                Integer doctorProfessionType = getDoctorProfessionType(TenantTypeEnum.JD_JD.getCode(), doctorPhoneDiagDTO.getSkuId());
                Integer diagScene = getDiagScene(doctorProfessionType,userBeneficialDTO.getBeneficialAttribute());
                doctorPhoneDiagDTO.setBusinessScene(diagScene);
                Map<String,Object> operationTypes = Maps.newHashMap();
                operationTypes.put("hideCoupon",1);
                operationTypes.put("deletePatientJump",1);
                doctorPhoneDiagDTO.setOperationTypes(operationTypes);
            }
        }


        logger.info("PhoneDiagQueryServiceVega doctorPhoneDiagDTOList={}", JsonUtil.toJSONString(doctorPhoneDiagDTOList));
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
            return BENEFICIALATTRIBUTE_DIAGSCENE_PHONE.get(beneficialAttribute);
        }else {
            //如果职业是非医
            return BENEFICIALATTRIBUTE_DIAGSCENE_PHONE_NONDOCTOR.get(beneficialAttribute);
        }
    }

}

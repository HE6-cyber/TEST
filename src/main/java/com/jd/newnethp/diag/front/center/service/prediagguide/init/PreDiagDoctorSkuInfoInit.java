package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DiagOrderConstants;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 根据医生skuId查询医生信息以及服务信息
 */
@Component
public class PreDiagDoctorSkuInfoInit extends AbstractPreDiagGuideCodeInitComponent {

    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;
    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DOCTOR_SKU_INFO_BY_SKU_ID;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        ProfessionInfoClientDTO professionInfoClient = new ProfessionInfoClientDTO();
        professionInfoClient.setProfessionType(1);
        professionInfoClient.setProfessionName("医生");
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, professionInfoClient);
        String doctorSkuId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_SKU_ID, String.class);
        if(StringUtil.isBlank(doctorSkuId)){
            return contextMap;
        }
        String tenantType = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.CONTEXT_PARAM_TENANT_TYPE, String.class);
        if(StringUtil.isBlank(tenantType)){
            tenantType = "JD8888";
        }
        DoctorServiceQueryClientParam doctorDetailClientParam = new DoctorServiceQueryClientParam();
        doctorDetailClientParam.setSkuId(Long.valueOf(doctorSkuId));
        doctorDetailClientParam.setTenantId(tenantType);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = null;
        try{
            doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoBySkuId(doctorDetailClientParam);
        }catch (Exception e){
            logger.error("PreDiagDoctorSkuInfoInit->getPreDiagExecuteInitData,医生服务查询异常",e);
        }
        String doctorId = preDiagGuideBaseParam.findParamVal("doctorId",String.class);
        if(Objects.isNull(doctorInfoDetailClientDTO)){
            return contextMap;
        }
        if(StringUtil.isNotBlank(doctorId) && !Objects.equals(doctorInfoDetailClientDTO.getDoctorId().toString(),doctorId)){
            return contextMap;
        }
        // 校验sku是否上下架
        List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO = doctorInfoDetailClientDTO.getDoctorServiceInfoClientDTO();
        if(CollectionUtil.isEmpty(doctorServiceInfoClientDTO)){
            return contextMap;
        }
        DoctorServiceInfoClientDTO doctorService = null;
        for(DoctorServiceInfoClientDTO service : doctorServiceInfoClientDTO){
            if(Objects.equals(service.getSkuId().toString(),doctorSkuId) && Objects.equals(service.getOnSellStatus(), DiagOrderConstants.SERVICE_ON_SELL_STATUS)){
                doctorService = service;
                break;
            }
        }
        if(Objects.isNull(doctorService)){
            return contextMap;
        }
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO, doctorInfoDetailClientDTO);
        List<ProfessionInfoClientDTO> professionInfoList = doctorInfoDetailClientDTO.getProfessionInfoList();
        if(CollectionUtil.isNotEmpty(professionInfoList)){
            professionInfoClient = professionInfoList.get(0);
        }
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_PROFESSION_INFO_INFO, professionInfoClient);
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_SERVICE_INFO_CLIENT_DTO, doctorService);
        return contextMap;

    }
}

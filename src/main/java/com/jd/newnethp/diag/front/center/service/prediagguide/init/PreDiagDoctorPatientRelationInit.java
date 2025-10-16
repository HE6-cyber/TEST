package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.in.diag.export.im.dto.PatientDoctorRelationPinDTO;
import com.jd.newnethp.in.diag.export.im.enums.PinToPinRelationEnum;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.ConcurrentMap;

/**
 * @Author liliting1
 * @Date 2024/6/24
 * @Description:
 * @Version 1.0
 */
@Component
public class PreDiagDoctorPatientRelationInit extends AbstractPreDiagGuideCodeInitComponent{

    @Resource
    private ImQueryExportRpc imQueryExportRpc;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_DOCTOR_PATIENT_RELATION;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        String userPin = preDiagGuideBaseParam.getUserPin();
        String doctorId = preDiagGuideBaseParam.findParamVal("doctorId",String.class);
        if (StringUtils.isEmpty(doctorId)){
            return null;
        }
        DoctorDetailClientParam clientParam= new DoctorDetailClientParam();
        clientParam.setDoctorId(Long.valueOf(doctorId));
        clientParam.setTenantId(TenantTypeRelationEnum.JD_JD.getCode());
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(clientParam);
        if (doctorInfoDetailClientDTO == null){
            return null;
        }
        String doctorPin = doctorInfoDetailClientDTO.getDoctorPin();
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        PatientDoctorRelationPinDTO patientDoctorRelationPinDTO = imQueryExportRpc.queryRelationCache(userPin,doctorPin);
        if (patientDoctorRelationPinDTO != null){
            //对象businessFlag属性为1 则为医带患
            Integer businessFlag = patientDoctorRelationPinDTO.getBusinessFlag();
            //医带患  或者诊后单
            /**
             *   00000001 = 1 是否医带患
             *   00000010 = 2 是否有诊后单
             *   00000011 = 3 医带患和是否有诊后单
             */
            if (PinToPinRelationEnum.DOCTOR_ONLINE_PATIENT.getBusinessStatus().equals(businessFlag)
            || PinToPinRelationEnum.HAS_AFTER_DIAG.getBusinessStatus().equals(businessFlag) ||
               businessFlag == 3){
                contextMap.put(PreDiagGuideConstant.HAS_DOCTOR_ONLINE_PATIENT, true);
                return contextMap;
            }
        }
        contextMap.put(PreDiagGuideConstant.HAS_DOCTOR_ONLINE_PATIENT, false);
        return contextMap;
    }
}

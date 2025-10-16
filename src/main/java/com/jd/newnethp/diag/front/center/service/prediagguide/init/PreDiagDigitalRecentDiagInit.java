package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.fastjson.JSON;
import com.jd.gms.greatdane.common.TenantEnum;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.TenantTypeRelationEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImMessageExportRpc;
import com.jd.newnethp.in.diag.export.im.dto.NethpNewSessionDto;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentMap;

/**
 * 查医患最新单
 */
@Component
@Slf4j
public class PreDiagDigitalRecentDiagInit extends AbstractPreDiagGuideCodeInitComponent {

    @Autowired
    private ImMessageExportRpc imMessageExportRpc;

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PRE_DIAG_DIGITAL_DIAG;
    }

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        log.info("PreDiagDigitalRecentDiagInit.getPreDiagExecuteInitData, preDiagGuideBaseParam = {}", JSON.toJSONString(preDiagGuideBaseParam));
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = preDiagGuideBaseParam.findContextVal(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_INFO_DETAIL_CLIENT_DTO, DoctorInfoDetailClientDTO.class);
        log.info("PreDiagDigitalRecentDiagInit.getPreDiagExecuteInitData, doctorInfoDetailClientDTO = {}", JSON.toJSONString(doctorInfoDetailClientDTO));
        if (doctorInfoDetailClientDTO == null) {
            return null;
        }
        String tenantId = preDiagGuideBaseParam.findParamVal("tenantId", String.class);
        if (StringUtil.isEmpty(tenantId)) {
            tenantId = TenantTypeRelationEnum.JD_JD.getCode();
        }
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        NethpNewSessionDto pdPinNewSession = imMessageExportRpc.getPDPinNewSession(preDiagGuideBaseParam.getUserPin(), doctorInfoDetailClientDTO.getDoctorPin(), tenantId);
        if (pdPinNewSession == null) {
            return null;
        }
        PatientRelationBaseDTO patientRelationBysid = imMessageExportRpc.getPatientRelationBysid(pdPinNewSession.getSid());
        if (patientRelationBysid == null) {
            return null;
        }
        if (patientRelationBysid.getDiagId() != null) {
            context.put(PreDiagGuideConstant.DOCTOR_PATIENT_RECENT_DIAG, patientRelationBysid.getDiagId());
            log.info("PreDiagDigitalRecentDiagInit.getPreDiagExecuteInitData, context = {}", JSON.toJSONString(context));
        }
        return context;
    }
}

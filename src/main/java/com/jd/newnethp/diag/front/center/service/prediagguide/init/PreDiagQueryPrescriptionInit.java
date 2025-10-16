package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.rx.doctor.export.dto.RxDetailDTO;
import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
import com.jd.nethp.rx.doctor.export.dto.RxSkuDTO;
import com.jd.nethp.rx.doctor.export.param.RxQueryParam;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentMap;

/**
 * 查处方
 */

@Slf4j
@Component
public class PreDiagQueryPrescriptionInit extends AbstractPreDiagGuideCodeInitComponent {

    @Autowired
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;

    @Autowired
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Autowired
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        log.info("PreDiagQueryPrescriptionInit->getPreDiagExecuteInitData,开始执行");
        ConcurrentMap<String, Object> context = Maps.newConcurrentMap();
        if(StringUtil.isBlank(preDiagGuideBaseParam.getUserPin())){
            return context;
        }
        try {
            Object diagId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DIAG_ID,Object.class);
            if (Objects.isNull(diagId)) {
                return context;
            }
            DiagInfoDTO diagInfoDTO =  diagDetailInfoRpc.queryDiagInfoByDiagId(preDiagGuideBaseParam.getUserPin(),Long.valueOf((String) diagId));
            if(Objects.isNull(diagInfoDTO)){
                return context;
            }

            RxQueryParam rxQueryParam = new RxQueryParam();
            rxQueryParam.setDiagId(Long.valueOf((String) diagId));
            String diseaseName = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DISEASE,String.class);
            String medicineName = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.MEDICINE_NAME,String.class);
            log.info("PreDiagQueryPrescriptionInit->getPreDiagExecuteInitData,diseaseName={},medicineName={}",diseaseName,medicineName);
            String userPin = preDiagGuideBaseParam.getUserPin();
            Long patientId = diagInfoDTO.getPatientId();
            //处方上有疾病名称和药品名称才带入患者
            if(StringUtil.isNotBlank(diseaseName) && StringUtil.isNotBlank(medicineName) && StringUtil.isNotBlank(userPin) && Objects.nonNull(patientId)){
                PatientInfoListItemDTO patientInfo = getPatientList(userPin,patientId);
                if(Objects.nonNull(patientInfo)){
                    context.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT, patientInfo);
                    return context;
                }
            }

        }catch (Exception e){
            log.error("PreDiagQueryPrescriptionInit->getPreDiagExecuteInitData,error",e);
        }
        return context;
    }

    /**
     * 获取患者档案
     * @param userPin 患者pin
     * @return List<PatientInfoListItemDTO> 患者档案信息
     */
    private PatientInfoListItemDTO getPatientList(String userPin,Long patientId) {
        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setUserPin(userPin);
        intHosPatientInfoDTO.setPatientId(patientId);
        try {
            IntHosPatientInfoDTO patientInfo = patientHealthRecordRpc.getPatientDetailInfo(intHosPatientInfoDTO);
            return buildPatientInfoListItemDTO(patientInfo);
        }catch (Exception e){
            log.error("PreDiagQueryPrescriptionInit->getPatientList,error",e);
        }
        return null;
    }

    /**
     * 通过 IntHosPatientInfoDTO 对象构造 PatientInfoListItemDTO 对象 收敛返回字段
     *
     * @param intHosPatientInfoDTO 患者档案信息
     * @return PatientInfoListItemDTO
     */
    private PatientInfoListItemDTO buildPatientInfoListItemDTO(IntHosPatientInfoDTO intHosPatientInfoDTO) {
        PatientInfoListItemDTO patientInfoListItemDTO = new PatientInfoListItemDTO();
        if(Objects.isNull(intHosPatientInfoDTO)){
            return patientInfoListItemDTO;
        }
        patientInfoListItemDTO.setPatientId(intHosPatientInfoDTO.getPatientId());
        patientInfoListItemDTO.setPatientName(intHosPatientInfoDTO.getPatientName());
        patientInfoListItemDTO.setSex(intHosPatientInfoDTO.getSex());
        patientInfoListItemDTO.setAge(intHosPatientInfoDTO.getAge());
        patientInfoListItemDTO.setPhone(intHosPatientInfoDTO.getMaskPhone());
        patientInfoListItemDTO.setVerifyStatus(intHosPatientInfoDTO.getVerifyStatus());
        if (intHosPatientInfoDTO.getBirthday() != null){
            Date date = DateUtil.parseDateWithPatterns(intHosPatientInfoDTO.getBirthday(), FrontConstant.PATIENTINFO_BIRTHDAY_STYLE);
            patientInfoListItemDTO.setBirthday(DateUtil.formatDate(date,"yyyy-MM-dd HH:mm:ss"));
        }

        return patientInfoListItemDTO;
    }


    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_CHIEF_QUERY_PRESCRIPTION;
    }

}

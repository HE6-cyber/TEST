package com.jd.newnethp.diag.front.center.service.prediagguide.init;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.medicalpromise.MedicalPromiseJsfExportRpc;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jdh.o2oservice.export.medicalpromise.dto.MedicalPromiseDTO;
import com.jdh.o2oservice.export.medicalpromise.query.MedicalPromiseRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentMap;

/**
 * @author xuheng
 * @Classname PreDiagMedicalPromiseInit
 * @Description 查询患者检验单信息
 * @Date 2024/12/3 上午10:12
 */
@Component("preDiagMedicalPromiseInit")
public class PreDiagMedicalPromiseInit extends AbstractPreDiagGuideCodeInitComponent{
    private static final Logger logger = LoggerFactory.getLogger(PreDiagAdviceConfigInit.class);

    @Resource
    private MedicalPromiseJsfExportRpc medicalPromiseJsfExportRpc;

    @Resource
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @Override
    protected ConcurrentMap<String, Object> getPreDiagExecuteInitData(PreDiagGuideBaseParam preDiagGuideBaseParam) {
        Object diagReportId = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DIAG_REPORT_ID,Object.class);
        Object diagReportType = preDiagGuideBaseParam.findParamVal(PreDiagGuideConstant.DIAG_REPORT_TYPE,Object.class);
        logger.info("PreDiagMedicalPromiseInit->getPreDiagExecuteInitData|diagReportId={},diagReportType={},preDiagGuideBaseParam={}", JsonUtil.toJSONString(diagReportId), JsonUtil.toJSONString(diagReportType), JsonUtil.toJSONString(preDiagGuideBaseParam));
        if (Objects.isNull(diagReportId)){
            return null;
        }
        if (!"10006".equals(diagReportType.toString())){
            return null;
        }
        if(StringUtil.isBlank(preDiagGuideBaseParam.getUserPin())){
            return null;
        }
        ConcurrentMap<String, Object> map = Maps.newConcurrentMap();
        MedicalPromiseRequest medicalPromiseRequest = new MedicalPromiseRequest();
        medicalPromiseRequest.setMedicalPromiseId(Long.valueOf(diagReportId.toString()));
        medicalPromiseRequest.setPatientDetail(true);
        MedicalPromiseDTO medicalPromiseDTO = medicalPromiseJsfExportRpc.queryMedicalPromise(medicalPromiseRequest);
        if (Objects.nonNull(medicalPromiseDTO) && preDiagGuideBaseParam.getUserPin().equals(medicalPromiseDTO.getUserPin())){
            //  默认患者
            if (Objects.nonNull(medicalPromiseDTO.getPatientId())){
                List<IntHosPatientInfoDTO> patientInfoList = patientHealthRecordRpc.getPatientInfoList(preDiagGuideBaseParam.getUserPin());
                Optional<IntHosPatientInfoDTO> first = patientInfoList.stream().filter(e -> Objects.equals(e.getPatientId(), medicalPromiseDTO.getPatientId())).findFirst();
                if (first.isPresent()){
                    map.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_DEFAULT_PATIENT,first.get());
                }
            }
        }
        return map;
    }

    @Override
    protected PreDiagComponentEnum getPreDiagComponentEnum() {
        return PreDiagComponentEnum.INIT_PREDIAG_MEDICALPROMISE_REPORTID;
    }
}

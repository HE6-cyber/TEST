package com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl;

import com.jd.health.patient.dto.PatientExaminationDTO;
import com.jd.health.patient.param.examination.PatientExaminationParam;
import com.jd.health.patient.response.JsfResult;
import com.jd.health.patient.service.PatientExaminationExportService;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientExaminationExportServiceRpc;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/8/10 20:12
 */
@Service
public class PatientExaminationExportServiceRpcImpl implements PatientExaminationExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private PatientExaminationExportService patientExaminationExportService;
    @Override
    public List<PatientExaminationDTO> queryPatientExamination(String userPin,String tenantId,Integer type,Long examineDataId) {

        try {
            PatientExaminationParam patientExaminationParam = new PatientExaminationParam();
            patientExaminationParam.setUserPin(userPin);
            patientExaminationParam.setType(type);
            patientExaminationParam.setTenantId(tenantId);
            patientExaminationParam.setExamineDataId(examineDataId);
            logger.info("PatientExaminationExportServiceRpcImpl-->queryPatientExamination patientExaminationParam={}", JsonUtil.toJSONString(patientExaminationParam));
            JsfResult<List<PatientExaminationDTO>> listJsfResult = patientExaminationExportService.queryPatientExamination(patientExaminationParam);
            logger.info("PatientExaminationExportServiceRpcImpl-->queryPatientExamination listJsfResult={}", JsonUtil.toJSONString(listJsfResult));
            if(listJsfResult !=null && BusinessErrorCode.SUCCESS.getCode().equals(listJsfResult.getCode()) && listJsfResult.getData()!=null){
                return listJsfResult.getData();
            }
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.QUERY_PATIENT_EXAMINATION_ERROR,
                    System.currentTimeMillis(),
                    String.format("活动id=%s,userPin=%s", MDC.get(SystemConstant.RX_LOGID),userPin));
        }
        return null;
    }
}

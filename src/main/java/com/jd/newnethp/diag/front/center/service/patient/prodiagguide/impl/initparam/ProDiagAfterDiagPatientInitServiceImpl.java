package com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam;

import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagInitParam;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * 患者的10001单pid是否被删除
 *
 * @author zhaobaolin1
 * @date 2021-11-01 9:15 上午
 **/
@Service("proDiagAfterDiagPatientInit")
public class ProDiagAfterDiagPatientInitServiceImpl implements ProDiagInitParam {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(ProDiagAfterDiagPatientInitServiceImpl.class);

    @Autowired
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;


    @Override
    public void initParam(ProDiagGuideContext proDiagGuideContext) {
        Map<String,Object> diagAfterInfo = proDiagGuideContext.find(ProDiagGuideConstant.CONTEXT_PARAM_AFTER_DIAG_ORDER, Map.class);
        if(MapUtils.isEmpty(diagAfterInfo)){
            return;
        }
        Object patientIdObj = diagAfterInfo.get("patientId");
        if(Objects.isNull(patientIdObj)){
            return;
        }
        Long patientId = Long.valueOf(String.valueOf(patientIdObj));
        PatientInfoParam patientInfoParam = new PatientInfoParam();
        patientInfoParam.setPatientId(patientId);
        patientInfoParam.setUserPin(proDiagGuideContext.getUserPin());
        patientInfoParam.setTenantId("8888");
        PatientInfoDTO patientInfo = patientInfoExportServiceRpc.queryPatientInfo(patientInfoParam);
        if (Objects.nonNull(patientInfo)) {
            proDiagGuideContext.put(ProDiagGuideConstant.CONTEXT_PARAM_AFTER_DIAG_PATIENT_INFO, patientInfo);
        }
    }
}

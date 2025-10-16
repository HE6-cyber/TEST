package com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl;

import com.jd.health.patient.param.PatientTagInfoParam;
import com.jd.health.patient.response.JsfResult;
import com.jd.health.patient.service.PatientTagInfoExportService;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientTagInfoExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class PatientTagInfoExportServiceRpcImpl implements PatientTagInfoExportServiceRpc {

    @Autowired
    PatientTagInfoExportService patientTagInfoExportService;

    @Override
    @JProfiler(jKey = "PatientTagInfoExportServiceRpcImpl.savePatientTagInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean savePatientTagInfo(List<PatientTagInfoParam> patientTagInfoParam) {
        try {
            log.info("PatientTagInfoExportServiceRpcImpl->savePatientTagInfo|param={}", JsonUtil.toJSONString(patientTagInfoParam));
            JsfResult<Boolean> result = patientTagInfoExportService.savePatientTagInfo(patientTagInfoParam);
            log.info("PatientTagInfoExportServiceRpcImpl->savePatientTagInfo|result={}", JsonUtil.toJSONString(result));
            if (result != null && Objects.equals(result.getCode(), BusinessErrorCode.SUCCESS.getCode())) {
                return result.getData();
            }
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_CARD_SHOW_MONITOR_ERROR,
                    String.format("logId=%s 保存患者标签失败请关注", MDC.get(SystemConstant.RX_LOGID)));
        }
        return false;
    }
}

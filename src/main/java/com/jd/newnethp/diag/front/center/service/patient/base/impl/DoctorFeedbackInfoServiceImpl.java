package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.common.exchange.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 医生的反馈信息实现
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class DoctorFeedbackInfoServiceImpl implements DoctorFeedbackInfoService {

    @Autowired
    private VegaService vegaService;

    @Override
    public String patientEvaluationRateProcess(Double patientEvaluationRate) {
        try {
            Map<String, Object> param = Maps.newHashMapWithExpectedSize(8);
            param.put("patientEvaluationRate", patientEvaluationRate);
            return (String) vegaService.executeScript("ApplauseRateScript", param);
        } catch (Exception e) {
            log.error("DoctorFeedbackInfoServiceImpl->patientEvaluationRateProcess->error={}", JsonUtil.toJSONString(e));
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_PATIENT_EVALUATION_RATE_PROCESS_ERROR, "医生好评率处理发生异常，error info ="+JsonUtil.toJSONString(e));
            return "-";
        }
    }

    @Override
    public String receivePatientNumProcess(Long receivePatientNum) {
        try {
            Map<String, Object> param = Maps.newHashMapWithExpectedSize(8);
            param.put("receivePatientNum", receivePatientNum);
            return (String) vegaService.executeScript("ReceivePatientNumScript", param);
        } catch (Exception e) {
            log.error("DoctorFeedbackInfoServiceImpl->receivePatientNumProcess->error={}", JsonUtil.toJSONString(e));
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_RECEIVE_PATIENT_NUM_PROCESS_ERROR, "医生接诊量处理发生异常，error info ="+JsonUtil.toJSONString(e));
            return "-";
        }
    }

    @Override
    public DoctorAverageResponseTimeDTO averageResponseTimeProcess(Long doctorId) {
        try {
            Map<String, Object> param = Maps.newHashMapWithExpectedSize(8);
            param.put("doctorId", doctorId);
            return (DoctorAverageResponseTimeDTO) vegaService.executeScript("AverageResponseTimeScript", param);
        } catch (Exception e) {
            log.error("DoctorFeedbackInfoServiceImpl->averageResponseTimeProcess->error={}", JsonUtil.toJSONString(e));
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_AVERAGE_RESPONSE_TIME_PROCESS_ERROR, "医生接诊时长处理发生异常，error info ="+JsonUtil.toJSONString(e));
            return null;
        }
    }
}

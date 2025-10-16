package com.jd.newnethp.diag.front.center.service.rpc.patient.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientHistoryQueryExportServiceRpc;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.history.PatientHistoryDTO;
import com.jd.pop.patient.client.domain.history.PatientHistoryParam;
import com.jd.pop.patient.client.service.history.PatientHistoryQueryExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @ClassName PatientHistoryQueryExportServiceRpcImpl
 * @Author gaoyanguo3
 * @Description
 * @Date 20:48 2025/6/17
 **/
@Service
@Slf4j
public class PatientHistoryQueryExportServiceRpcImpl implements PatientHistoryQueryExportServiceRpc {

    @Autowired
    private PatientHistoryQueryExportService patientHistoryQueryExportService;


    @Override
    @JProfiler(jKey = "PatientHistoryQueryExportServiceRpcImpl.queryPatientHistory", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientHistoryDTO queryPatientHistory(PatientHistoryParam patientHistoryParam) {
        try {
            log.info("PatientHistoryQueryExportServiceRpcImpl.queryPatientHistory param={}", JsonUtil.toJSONString(patientHistoryParam));
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("queryPatientHistory", null);
            JsfResult<PatientHistoryDTO> result = patientHistoryQueryExportService.queryPatientHistory(patientHistoryParam,jsfClientInfo);
            log.info("PatientHistoryQueryExportServiceRpcImpl.queryPatientHistory result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }catch (Throwable ex){
            log.error("PatientHistoryQueryExportServiceRpcImpl.queryPatientHistory ex",ex);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }

    }
}

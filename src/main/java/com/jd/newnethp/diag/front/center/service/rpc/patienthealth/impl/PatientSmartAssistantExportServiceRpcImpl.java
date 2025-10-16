package com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl;

import com.jd.health.patient.dto.SmartAssistantOutputDTO;
import com.jd.health.patient.param.SmartAssistantParam;
import com.jd.health.patient.response.JsfResult;
import com.jd.health.patient.service.PatientSmartAssistantExportService;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientSmartAssistantExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @Classname PatientSmartAssistantExportServiceRpcImpl
 * @Description 2d档案追问
 * @Date 2023/10/7 10:14 上午
 * @Created by xuheng
 */
@Service
public class PatientSmartAssistantExportServiceRpcImpl implements PatientSmartAssistantExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private PatientSmartAssistantExportService patientSmartAssistantExportService;


    @Override
    @JProfiler(jKey = "front.center.service.rpc.patienthealth.impl.PatientSmartAssistantExportServiceRpcImpl.intelligentOutput", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<SmartAssistantOutputDTO> intelligentOutput(SmartAssistantParam param) {
        try {
            if (param == null || param.getPatientId() == null || StringUtil.isBlank(param.getSessionId())){
                logger.info("PatientSmartAssistantExportServiceRpcImpl->intelligentOutput|param is null,param= {}", JsonUtil.toJSONString(param));
                return null;
            }
            logger.info("PatientSmartAssistantExportServiceRpcImpl->intelligentOutput|param={}", JsonUtil.toJSONString(param));
            JsfResult<List<SmartAssistantOutputDTO>> result = patientSmartAssistantExportService.intelligentOutput(param);
            logger.info("PatientSmartAssistantExportServiceRpcImpl->intelligentOutput|result={}", JsonUtil.toJSONString(result));
            if (result != null && Objects.equals(result.getCode(), BusinessErrorCode.SUCCESS.getCode())){
                return result.getData();
            }
        }catch (Exception e){
            logger.error("PatientSmartAssistantExportServiceRpcImpl->intelligentOutput|异常｜error",e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "front.center.service.rpc.patienthealth.impl.PatientSmartAssistantExportServiceRpcImpl.getPatientCompletionCard", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SmartAssistantOutputDTO getPatientCompletionCard(SmartAssistantParam param) {
        try {
            if (param == null || param.getPatientId() == null || StringUtil.isBlank(param.getSessionId())){
                logger.info("PatientSmartAssistantExportServiceRpcImpl->getPatientCompletionCard|param is null,param= {}", JsonUtil.toJSONString(param));
                return null;
            }
            logger.info("PatientSmartAssistantExportServiceRpcImpl->getPatientCompletionCard|param={}", JsonUtil.toJSONString(param));
            JsfResult<SmartAssistantOutputDTO> result = patientSmartAssistantExportService.getPatientCompletionCard(param);
            logger.info("PatientSmartAssistantExportServiceRpcImpl->getPatientCompletionCard|result={}", JsonUtil.toJSONString(result));
            if (result != null && Objects.equals(result.getCode(), BusinessErrorCode.SUCCESS.getCode())){
                return result.getData();
            }
        }catch (Exception e){
            logger.error("PatientSmartAssistantExportServiceRpcImpl->getPatientCompletionCard|异常｜error",e);
        }
        return null;
    }
}

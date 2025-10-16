package com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl;

import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.health.patient.response.JsfResult;
import com.jd.health.patient.response.Page;
import com.jd.health.patient.service.PatientInfoExportService;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/1/10 14:02
 */
@Service
public class PatientInfoExportServiceRpcImpl implements PatientInfoExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private PatientInfoExportService patientInfoExportService;
    @Override
    @JProfiler(jKey = "rpc.com.jd.health.patient.service.patientInfoExportService.addPatientInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public JsfResult<PatientInfoDTO> addPatientInfo(PatientInfoDTO patientInfoDTO) {
        logger.info("PatientInfoExportServiceRpcImpl--addPatientInfo patientInfoDTO={}", JsonUtil.toJSONString(patientInfoDTO));
        JsfResult<PatientInfoDTO> result = patientInfoExportService.addPatientInfo(patientInfoDTO);
        logger.info("PatientInfoExportServiceRpcImpl--addPatientInfo result={}", JsonUtil.toJSONString(result));
        return result;
    }

    @Override
    @JProfiler(jKey = "rpc.com.jd.health.patient.service.patientInfoExportService.addPatientInfoIdentify", mState = {JProEnum.TP, JProEnum.FunctionError})
    public JsfResult<PatientInfoDTO> addPatientInfoIdentify(PatientInfoDTO patientInfoDTO) {
        logger.info("PatientInfoExportServiceRpcImpl--addPatientInfoIdentify patientInfoDTO={}", JsonUtil.toJSONString(patientInfoDTO));
        JsfResult<PatientInfoDTO> result = patientInfoExportService.addPatientInfoIdentify(patientInfoDTO);
        logger.info("PatientInfoExportServiceRpcImpl--addPatientInfoIdentify result={}", JsonUtil.toJSONString(result));
        return result;
    }

    @Override
    @JProfiler(jKey = "rpc.com.jd.health.patient.service.patientInfoExportService.updatePatientInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public JsfResult<PatientInfoDTO> updatePatientInfo(PatientInfoDTO patientInfoDTO) {
        logger.info("PatientInfoExportServiceRpcImpl--updatePatientInfo patientInfoDTO={}", JsonUtil.toJSONString(patientInfoDTO));
        JsfResult<PatientInfoDTO> result = patientInfoExportService.updatePatientInfo(patientInfoDTO);
        logger.info("PatientInfoExportServiceRpcImpl--updatePatientInfo result={}", JsonUtil.toJSONString(result));
        return result;
    }

    @Override
    @JProfiler(jKey = "rpc.com.jd.health.patient.service.patientInfoExportService.updatePatientInfoIdentify", mState = {JProEnum.TP, JProEnum.FunctionError})
    public JsfResult<PatientInfoDTO> updatePatientInfoIdentify(PatientInfoDTO patientInfoDTO) {
        logger.info("PatientInfoExportServiceRpcImpl--updatePatientInfoIdentify patientInfoDTO={}", JsonUtil.toJSONString(patientInfoDTO));
        JsfResult<PatientInfoDTO> result = patientInfoExportService.updatePatientInfoIdentify(patientInfoDTO);
        logger.info("PatientInfoExportServiceRpcImpl--updatePatientInfoIdentify result={}", JsonUtil.toJSONString(result));
        return result;
    }

    @Override
    @JProfiler(jKey = "rpc.com.jd.health.patient.service.patientInfoExportService.deletePatientInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean deletePatientInfo(PatientInfoParam patientInfoParam) {
        logger.info("PatientInfoExportServiceRpcImpl--deletePatientInfo patientInfoDTO={}", JsonUtil.toJSONString(patientInfoParam));
        JsfResult<Boolean> result = patientInfoExportService.deletePatientInfo(patientInfoParam);
        logger.info("PatientInfoExportServiceRpcImpl--deletePatientInfo result={}", JsonUtil.toJSONString(result));
        if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        return false;
    }

    @Override
    @JProfiler(jKey = "rpc.com.jd.health.patient.service.patientInfoExportService.queryPatientInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientInfoDTO queryPatientInfo(PatientInfoParam patientInfoParam) {
        logger.info("PatientInfoExportServiceRpcImpl--queryPatientInfo patientInfoParam={}", JsonUtil.toJSONString(patientInfoParam));
        JsfResult<PatientInfoDTO> result = patientInfoExportService.queryPatientInfo(patientInfoParam);
        logger.info("PatientInfoExportServiceRpcImpl--queryPatientInfo result={}", JsonUtil.toJSONString(result));
        if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.com.jd.health.patient.service.patientInfoExportService.pagePatientInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Page<PatientInfoDTO> pagePatientInfo(PatientInfoParam patientInfoParam) {
        logger.info("PatientInfoExportServiceRpcImpl--pagePatientInfo patientInfoParam={}", JsonUtil.toJSONString(patientInfoParam));
        JsfResult<Page<PatientInfoDTO>> result = patientInfoExportService.pagePatientInfo(patientInfoParam);
        logger.info("PatientInfoExportServiceRpcImpl--pagePatientInfo result={}", JsonUtil.toJSONString(result));
        if(result !=null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData()!=null){
            return result.getData();
        }
        return null;
    }
}

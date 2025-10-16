package com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoCommandExportServiceRpc;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoParam;
import com.jd.pop.patient.client.service.patient.PatientInfoCommandExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 健康档案新增修改接口
 * author zhangshaodi
 *
 * @date 2022/11/21 19:47
 */
@Service
public class PatientInfoCommandExportServiceRpcImpl implements PatientInfoCommandExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private PatientInfoCommandExportService patientInfoCommandExportService;
    @Override
    @JProfiler(jKey = "rpc.com.jd.pop.patient.client.service.patient.PatientInfoCommandExportService.savePatientInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public JsfResult<PatientBaseInfoDTO> savePatientInfo(PatientBaseInfoParam patientBaseInfoParam) {
        try {
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("savePatientInfo", null);
            logger.info("PatientInfoCommandExportServiceRpcImpl-->savePatientInfo patientBaseInfoParam={},jsfClientInfo={}", JsonUtil.toJSONString(patientBaseInfoParam),JsonUtil.toJSONString(jsfClientInfo));
            JsfResult<PatientBaseInfoDTO> result = patientInfoCommandExportService.savePatientInfo(patientBaseInfoParam, jsfClientInfo);
            logger.info("PatientInfoCommandExportServiceRpcImpl-->savePatientInfo result={}", JsonUtil.toJSONString(result));
            return result;
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.PATIENT_INFO_COMMAND_EXPORT_SERVICE_SAVE_PATIENT_INFO_ERROR,
                    String.format("新增健康档案V2异常,userPin=%s", MDC.get(SystemConstant.RX_LOGID),patientBaseInfoParam.getUserPin()));
            logger.error("PatientInfoCommandExportServiceRpcImpl-->savePatientInfo | error",e);
        }
        return null;
    }

    @Override
    public JsfResult<Boolean> updatePatientInfo(PatientBaseInfoParam patientBaseInfoDTO) {
        try {
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("savePatientInfo", null);
            logger.info("PatientInfoCommandExportServiceRpcImpl-->updatePatientInfo patientBaseInfoDTO={},jsfClientInfo={}", JsonUtil.toJSONString(patientBaseInfoDTO),JsonUtil.toJSONString(jsfClientInfo));
            JsfResult<Boolean> result = patientInfoCommandExportService.updatePatientInfo(patientBaseInfoDTO, jsfClientInfo);
            logger.info("PatientInfoCommandExportServiceRpcImpl-->updatePatientInfo result={}", JsonUtil.toJSONString(result));
            return result;
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.PATIENT_INFO_COMMAND_EXPORT_SERVICE_SAVE_PATIENT_INFO_ERROR,
                    String.format("新增健康档案V2异常,userPin=%s", MDC.get(SystemConstant.RX_LOGID),patientBaseInfoDTO.getUserPin()));
            logger.error("PatientInfoCommandExportServiceRpcImpl-->updatePatientInfo | error",e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.com.jd.pop.patient.client.service.patient.PatientInfoCommandExportService.savePatientBasicInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public JsfResult<PatientBaseInfoDTO> savePatientBasicInfo(PatientBaseInfoParam patientBaseInfoDTO) {
        try {
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("savePatientInfo", null);
            logger.info("PatientInfoCommandExportServiceRpcImpl-->savePatientBasicInfo patientBaseInfoDTO={},jsfClientInfo={}", JsonUtil.toJSONString(patientBaseInfoDTO),JsonUtil.toJSONString(jsfClientInfo));
            JsfResult<PatientBaseInfoDTO> result = patientInfoCommandExportService.savePatientBasicInfo(patientBaseInfoDTO, jsfClientInfo);
            logger.info("PatientInfoCommandExportServiceRpcImpl-->savePatientBasicInfo result={}", JsonUtil.toJSONString(result));
             return result;
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.PATIENT_INFO_COMMAND_EXPORT_SERVICE_SAVE_PATIENT_BASIC_INFO_ERROR,
                    String.format("新增健康档案—患者简单健康档案异常,userPin=%s", MDC.get(SystemConstant.RX_LOGID),patientBaseInfoDTO.getUserPin()));
            logger.error("PatientInfoCommandExportServiceRpcImpl-->savePatientBasicInfo | error",e);
        }
        return null;
    }

    @Override
    public JsfResult<Boolean> updatePatientBasicInfo(PatientBaseInfoParam patientBaseInfoDTO) {
        try {
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("savePatientInfo", null);
            logger.info("PatientInfoCommandExportServiceRpcImpl-->updatePatientBasicInfo patientBaseInfoDTO={},jsfClientInfo={}", JsonUtil.toJSONString(patientBaseInfoDTO),JsonUtil.toJSONString(jsfClientInfo));
            JsfResult<Boolean> result = patientInfoCommandExportService.updatePatientBasicInfo(patientBaseInfoDTO, jsfClientInfo);
            logger.info("PatientInfoCommandExportServiceRpcImpl-->updatePatientBasicInfo result={}", JsonUtil.toJSONString(result));
            return result;
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.PATIENT_INFO_COMMAND_EXPORT_SERVICE_UPDATE_PATIENT_BASIC_INFO_ERROR,
                    String.format("修改健康档案—患者简单健康档案异常,userPin=%s", MDC.get(SystemConstant.RX_LOGID),patientBaseInfoDTO.getUserPin()));
            logger.error("PatientInfoCommandExportServiceRpcImpl-->updatePatientBasicInfo | error",e);
        }
        return null;
    }
}

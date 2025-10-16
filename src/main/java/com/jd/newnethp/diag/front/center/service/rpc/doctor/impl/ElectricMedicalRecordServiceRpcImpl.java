package com.jd.newnethp.diag.front.center.service.rpc.doctor.impl;

import com.jd.doctor.illcase.audit.export.dto.electricmedical.ElectricMedicalRecordDTO;
import com.jd.doctor.illcase.audit.export.electricmedical.ElectricMedicalRecordExportService;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpEndPointConstant;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.ElectricMedicalRecordServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 查电子病例详情
 * author zhangshaodi
 *
 * @date 2021/12/27 10:55
 */
@Service
public class ElectricMedicalRecordServiceRpcImpl implements ElectricMedicalRecordServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    @Autowired
    private ElectricMedicalRecordExportService electricMedicalRecordExportService;

    @Override
    @JProfiler(jKey = "rpc.doctor.illcase.audit.electricMedicalRecordExportService.queryElectricMedicalRecordDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ElectricMedicalRecordDTO queryElectricMedicalRecordDetail(Long electricMedicalRecordId) {
        logger.info("ElectricMedicalRecordServiceRpcImpl-->queryElectricMedicalRecordDetail electricMedicalRecordId:{}",electricMedicalRecordId);
        JsfResult<ElectricMedicalRecordDTO> result = electricMedicalRecordExportService.queryElectricMedicalRecordDetail(electricMedicalRecordId, ClientUtil.buildJSFClientInfo(null));
        logger.info("ElectricMedicalRecordServiceRpcImpl-->queryElectricMedicalRecordDetail result:{}", JsonUtil.toJSONString(result));
        if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
            return result.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.doctor.illcase.audit.electricMedicalRecordExportService.queryElectricMedicalRecordByIdAndPatientPin", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ElectricMedicalRecordDTO queryElectricMedicalRecordByIdAndPatientPin(Long electricMedicalRecordId,String userPin) {
        try{
            logger.info("ElectricMedicalRecordServiceRpcImpl-->queryElectricMedicalRecordByIdAndPatientPin electricMedicalRecordId:{},userPin:{}",electricMedicalRecordId,userPin);
            JsfResult<ElectricMedicalRecordDTO> result = electricMedicalRecordExportService.queryElectricMedicalRecordByIdAndPatientPin(electricMedicalRecordId, userPin,ClientUtil.buildJSFClientInfo(null));
            logger.info("ElectricMedicalRecordServiceRpcImpl-->queryElectricMedicalRecordByIdAndPatientPin result:{}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMP_CUSTOM_QUERY_ELECTRIC_MEDICAL_RECORD_BY_ID_AND_PATIENT_PIN_KEY,
                    System.currentTimeMillis(),
                    String.format("queryElectricMedicalRecordByIdAndPatientPin error。log id=%s,electricMedicalRecordId=%s,userPin=%s",
                            MDC.get(SystemConstant.RX_LOGID),electricMedicalRecordId+"",userPin));
            logger.info("ElectricMedicalRecordServiceRpcImpl-->queryElectricMedicalRecordByIdAndPatientPin error", e);
        }

        return null;
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.ELECTRIC_MEDICAL_RECORD_QUERY_BASE_INFO, mState = {JProEnum.TP, JProEnum.FunctionError})
    public ElectricMedicalRecordDTO queryElectricMedicalRecordBaseInfo(String usageScenario, Long diagId) {
        if (logger.isInfoEnabled()) {
            logger.info("ElectricMedicalRecordServiceRpcImpl->queryElectricMedicalRecordByDiagId->usageScenario={}, diagId={}", usageScenario, diagId);
        }
        if (StringUtil.isBlank(usageScenario)) {
            logger.error("ElectricMedicalRecordServiceRpcImpl->queryElectricMedicalRecordByDiagId->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (diagId == null) {
            logger.error("ElectricMedicalRecordServiceRpcImpl->queryElectricMedicalRecordByDiagId->请求参数异常！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.ELECTRIC_MEDICAL_RECORD_QUERY_BASE_INFO+"_"+usageScenario);
            JsfResult<ElectricMedicalRecordDTO> jsfResult = electricMedicalRecordExportService.queryElectricMedicalRecordByDiagId(diagId, ClientUtil.buildJSFClientInfo("queryElectricMedicalRecordByDiagId"));
            if (logger.isInfoEnabled()) {
                logger.info("ElectricMedicalRecordServiceRpcImpl->queryElectricMedicalRecordByDiagId->jsfResult={}", JsonUtil.toJSONString(jsfResult));
            }
            if (Objects.nonNull(jsfResult) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), jsfResult.getCode())) {
                return jsfResult.getData();
            }
            throw BusinessException.asBusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
        } catch (Exception e) {
            logger.error("ElectricMedicalRecordServiceRpcImpl->queryElectricMedicalRecordByDiagId->RPC invoke error=", e);
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
    }

    @Override
    @JProfiler(jKey = UmpEndPointConstant.ELECTRIC_MEDICAL_RECORD_QUERY_EM_RECORD_BY_DIAG_ID, mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<ElectricMedicalRecordDTO> queryEmRecordByDiagId(String usageScenario, Long diagId) {
        if (logger.isInfoEnabled()) {
            logger.info("ElectricMedicalRecordServiceRpcImpl->queryEmRecordByDiagId->usageScenario={}, diagId={}", usageScenario, diagId);
        }
        if (StringUtil.isBlank(usageScenario)) {
            logger.error("ElectricMedicalRecordServiceRpcImpl->queryEmRecordByDiagId->RPC使用场景必传！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        if (diagId == null) {
            logger.error("ElectricMedicalRecordServiceRpcImpl->queryEmRecordByDiagId->请求参数异常！");
            throw BusinessException.asBusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        CallerInfo usageScenarioCallerInfo = null;
        try {
            usageScenarioCallerInfo = UmpUtil.getInstance().start(UmpEndPointConstant.ELECTRIC_MEDICAL_RECORD_QUERY_EM_RECORD_BY_DIAG_ID+"_"+usageScenario);
            JsfResult<List<ElectricMedicalRecordDTO>> jsfResult = electricMedicalRecordExportService.queryEmRecordByDiagId(diagId, ClientUtil.buildJSFClientInfo("queryEmRecordByDiagId"));
            if (logger.isInfoEnabled()) {
                logger.info("ElectricMedicalRecordServiceRpcImpl->queryEmRecordByDiagId->jsfResult={}", JsonUtil.toJSONString(jsfResult));
            }
            if (Objects.nonNull(jsfResult) && Objects.equals(BusinessErrorCode.SUCCESS.getCode(), jsfResult.getCode())) {
                return jsfResult.getData();
            }
            throw BusinessException.asBusinessException(RpcResultErrorCode.buildErrorResult(jsfResult));
        } catch (Exception e) {
            logger.error("ElectricMedicalRecordServiceRpcImpl->queryEmRecordByDiagId->RPC invoke error=", e);
            UmpUtil.getInstance().error(usageScenarioCallerInfo);
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } finally {
            UmpUtil.getInstance().end(usageScenarioCallerInfo);
        }
    }
}

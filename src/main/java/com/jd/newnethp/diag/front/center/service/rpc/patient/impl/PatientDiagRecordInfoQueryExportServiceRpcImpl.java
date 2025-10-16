package com.jd.newnethp.diag.front.center.service.rpc.patient.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoQueryExportServiceRpc;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoClientParam;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoParam;
import com.jd.pop.patient.client.service.diagrecord.PatientDiagRecordInfoQueryExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 患者复诊资料RPC
 *
 * @author zhaobaolin1
 * @date 2022-07-05 11:16 上午
 **/
@Service
public class PatientDiagRecordInfoQueryExportServiceRpcImpl implements PatientDiagRecordInfoQueryExportServiceRpc {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(PatientDiagRecordInfoQueryExportServiceRpcImpl.class);

    @Resource
    private PatientDiagRecordInfoQueryExportService patientDiagRecordInfoQueryExportService;

    @Override
    @JProfiler(jKey = "PatientDiagRecordInfoQueryExportServiceRpcImpl.queryPatientDiagRecordInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<PatientDiagRecordInfoDTO> queryPatientDiagRecordInfoList(PatientDiagRecordInfoParam param) {
        try {
            logger.info("PatientDiagRecordInfoQueryExportServiceRpcImpl->queryPatientDiagRecordInfoList,param={}", JsonUtil.toJSONString(param));
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("queryPatientDiagRecordInfoList", null);
            JsfResult<List<PatientDiagRecordInfoDTO>> result = patientDiagRecordInfoQueryExportService.queryPatientDiagRecordInfoList(param, jsfClientInfo);
            logger.info("PatientDiagRecordInfoQueryExportServiceRpcImpl->queryPatientDiagRecordInfoList,result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Throwable e) {
            logger.error("PatientDiagRecordInfoQueryExportServiceRpcImpl->queryPatientDiagRecordInfoList,error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "PatientDiagRecordInfoQueryExportServiceRpcImpl.queryPatientDiagRecordInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<PatientDiagRecordInfoDTO> queryPatientDiagRecordInfo(PatientDiagRecordInfoClientParam param){
        try {
            logger.info("PatientDiagRecordInfoQueryExportServiceRpcImpl->queryPatientDiagRecordInfo,param={}", JsonUtil.toJSONString(param));
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("queryPatientDiagRecordInfo", null);
            JsfResult<List<PatientDiagRecordInfoDTO>> result = patientDiagRecordInfoQueryExportService.queryPatientDiagRecordInfo(param, jsfClientInfo);
            logger.info("PatientDiagRecordInfoQueryExportServiceRpcImpl->queryPatientDiagRecordInfo,result={}", JsonUtil.toJSONString(result));
            if(result != null && result.isSuccess()){
                return result.getData();
            }
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        } catch (Throwable e) {
            logger.error("PatientDiagRecordInfoQueryExportServiceRpcImpl->patientDiagRecordInfoDTOList,error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}

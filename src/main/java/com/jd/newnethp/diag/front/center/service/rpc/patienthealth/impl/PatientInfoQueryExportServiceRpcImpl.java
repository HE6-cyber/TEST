package com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl;

import com.jd.health.patient.dto.MenstrualRecordDTO;
import com.jd.health.patient.param.MenstrualRecordParam;
import com.jd.health.patient.response.Page;
import com.jd.health.patient.service.MenstrualRecordExportService;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.JsfResult;
import com.jd.pop.patient.client.domain.PatientInfoQueryParam;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.pop.patient.client.service.patient.PatientInfoQueryExportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 查询健康档案V2
 * author zhangshaodi
 *
 * @date 2022/11/21 18:31
 */
@Service
public class PatientInfoQueryExportServiceRpcImpl implements PatientInfoQueryExportServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());
    private static String SUCCESS_CODE = "0";
    @Autowired
    private PatientInfoQueryExportService patientInfoQueryExportService;

    /**
     * https://cf.jd.com/pages/viewpage.action?pageId=587576447
     */
    @Autowired
    private MenstrualRecordExportService menstrualRecordExportService;

    @Override
    @JProfiler(jKey = "rpc.com.jd.pop.patient.client.service.patient.PatientInfoQueryExportService.queryPatientInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientBaseInfoDTO queryPatientInfo(String userPin, Long patientId) {
        try {
            PatientInfoQueryParam param = new PatientInfoQueryParam();
            param.setUserPin(userPin);
            param.setPatientId(patientId);
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("queryPatientInfo", null);
            logger.info("PatientInfoQueryExportServiceRpcImpl-->queryPatientInfo param={},jsfClientInfo={}", JsonUtil.toJSONString(param),JsonUtil.toJSONString(jsfClientInfo));
            JsfResult<PatientBaseInfoDTO> result = patientInfoQueryExportService.queryPatientInfo(param, jsfClientInfo);
            logger.info("PatientInfoQueryExportServiceRpcImpl-->queryPatientInfo result={}",JsonUtil.toJSONString(result));
            if(result !=null && SUCCESS_CODE.equals(result.getCode()) && result.getData()!=null){
                return result.getData();
            }
        } catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.PATIENT_INFO_QUERY_EXPORT_SERVICE_QUERY_PATIENT_INFO_ERROR,
                    String.format("查询健康档案V2异常,userPin=%s", MDC.get(SystemConstant.RX_LOGID),userPin));
            logger.error("PatientInfoCommandExportServiceRpcImpl-->queryPatientInfo | error",e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.com.jd.pop.patient.client.service.patient.PatientInfoQueryExportService.queryPatientInfoList", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<PatientBaseInfoDTO> queryPatientInfoList(String userPin) {

        try {
            PatientInfoQueryParam param = new PatientInfoQueryParam();
            param.setUserPin(userPin);
            JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("queryPatientInfoList", null);
            logger.info("PatientInfoCommandExportServiceRpcImpl-->queryPatientInfoList param={},jsfClientInfo={}", JsonUtil.toJSONString(param),JsonUtil.toJSONString(jsfClientInfo));
            JsfResult<List<PatientBaseInfoDTO>> result = patientInfoQueryExportService.queryPatientInfoList(param, jsfClientInfo);
            logger.info("PatientInfoCommandExportServiceRpcImpl-->queryPatientInfoList queryPatientInfoList={}",JsonUtil.toJSONString(result));
            if(result !=null && SUCCESS_CODE.equals(result.getCode()) && result.getData()!=null){
                return result.getData();
            }
        } catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.PATIENT_INFO_QUERY_EXPORT_SERVICE_QUERY_PATIENT_INFO_LIST_ERROR,
                    String.format("查询健康档案列表V2异常,userPin=%s", MDC.get(SystemConstant.RX_LOGID),userPin));
            logger.error("PatientInfoCommandExportServiceRpcImpl-->queryPatientInfoList | error",e);
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.MenstrualRecordExportService.addMenstrualRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public MenstrualRecordDTO addMenstrualRecord(MenstrualRecordDTO menstrualRecordDTO) {
        logger.info("PatientInfoQueryExportServiceRpcImpl->addMenstrualRecord,menstrualRecordDTO={}", JsonUtil.toJSONString(menstrualRecordDTO));
        com.jd.health.patient.response.JsfResult<MenstrualRecordDTO> jsfResult = menstrualRecordExportService.addMenstrualRecord(menstrualRecordDTO);
        logger.info("PatientInfoQueryExportServiceRpcImpl->addMenstrualRecord,jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if(jsfResult != null && jsfResult.isSuccess()){
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.MenstrualRecordExportService.updateMenstrualRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public MenstrualRecordDTO updateMenstrualRecord(MenstrualRecordDTO menstrualRecordDTO) {
        logger.info("PatientInfoQueryExportServiceRpcImpl->addMenstrualRecord,menstrualRecordDTO={}", JsonUtil.toJSONString(menstrualRecordDTO));
        com.jd.health.patient.response.JsfResult<MenstrualRecordDTO> jsfResult = menstrualRecordExportService.addMenstrualRecord(menstrualRecordDTO);
        logger.info("PatientInfoQueryExportServiceRpcImpl->addMenstrualRecord,jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if(jsfResult != null && jsfResult.isSuccess()){
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.MenstrualRecordExportService.deleteMenstrualRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean deleteMenstrualRecord(MenstrualRecordParam menstrualRecordDTO) {
        logger.info("PatientInfoQueryExportServiceRpcImpl->deleteMenstrualRecord,menstrualRecordDTO={}", JsonUtil.toJSONString(menstrualRecordDTO));
        com.jd.health.patient.response.JsfResult<Boolean> jsfResult = menstrualRecordExportService.deleteMenstrualRecord(menstrualRecordDTO);
        logger.info("PatientInfoQueryExportServiceRpcImpl->deleteMenstrualRecord,jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if(jsfResult != null && jsfResult.isSuccess()){
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.MenstrualRecordExportService.queryMenstrualRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public MenstrualRecordDTO queryMenstrualRecord(MenstrualRecordParam menstrualRecordDTO) {
        logger.info("PatientInfoQueryExportServiceRpcImpl->queryMenstrualRecord,menstrualRecordDTO={}", JsonUtil.toJSONString(menstrualRecordDTO));
        com.jd.health.patient.response.JsfResult<MenstrualRecordDTO> jsfResult = menstrualRecordExportService.queryMenstrualRecord(menstrualRecordDTO);
        logger.info("PatientInfoQueryExportServiceRpcImpl->queryMenstrualRecord,jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if(jsfResult != null && jsfResult.isSuccess()){
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "rpc.MenstrualRecordExportService.pageMenstrualRecord", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<MenstrualRecordDTO> pageMenstrualRecord(MenstrualRecordParam menstrualRecordDTO) {
        logger.info("PatientInfoQueryExportServiceRpcImpl->pageMenstrualRecord,menstrualRecordDTO={}", JsonUtil.toJSONString(menstrualRecordDTO));
        com.jd.health.patient.response.JsfResult<Page<MenstrualRecordDTO>> jsfResult = menstrualRecordExportService.pageMenstrualRecord(menstrualRecordDTO);
        logger.info("PatientInfoQueryExportServiceRpcImpl->pageMenstrualRecord,jsfResult={}", JsonUtil.toJSONString(jsfResult));
        if(jsfResult != null && jsfResult.isSuccess() && jsfResult.getData() != null){
            return jsfResult.getData().getData();
        }
        return null;
    }
}

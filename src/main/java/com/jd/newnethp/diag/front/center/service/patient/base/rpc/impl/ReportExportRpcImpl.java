package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.fly.angel.eye.annotations.AngelEyeInvoker;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.ReportExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.ImQuerySidDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.ImQuerySidResultDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.PatientRelationBaseDTO;
import com.jd.newnethp.diag.patient.center.export.core.service.im.ImHistorySessionExport;
import com.jd.newnethp.diag.patient.center.export.core.service.relation.DoctorPatientRelationExport;
import com.jd.pop.patient.client.domain.JsfResult;
import com.jd.pop.patient.client.domain.ReportQueryParam;
import com.jd.pop.patient.client.domain.ReportUrlDTO;
import com.jd.pop.patient.client.service.ReportManageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 报告解读，包接口的类
 * @author chaijin12
 * @date 2020-02-28 11:31
 */
@Service
public class ReportExportRpcImpl implements ReportExportRpc {
    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private ReportManageService reportManageService;
    @Resource
    private DoctorPatientRelationExport doctorPatientRelationExport;

    /**
     * imHistorySessionExport
     */
    @Resource
    private ImHistorySessionExport imHistorySessionExport;

    /**
     * https://cf.jd.com/pages/viewpage.action?pageId=251157748
     * @param reportQueryParam
     * @return
     */
    @Override
    @AngelEyeInvoker(description = "报告解读接口",paraDesc = "token")
    public ReportUrlDTO getReportUrlInfo(ReportQueryParam reportQueryParam) {
        logger.info("ReportExportRpcImpl-->getReportUrlInfo|rpc call com.jd.health.medical.examination.export.service.ManReportExportService.getReportUrlInfo,param:{}",JsonUtil.toJSONString(reportQueryParam));
        JsfResult<ReportUrlDTO> jsfResult =reportManageService.getReportUrlInfo(reportQueryParam);
        logger.info("ReportExportRpcImpl-->getReportUrlInfo|rpc call com.jd.health.medical.examination.export.service.ManReportExportService.getReportUrlInfo, result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.getData()!=null) {
            if("0".equals(jsfResult.getCode())){
                return jsfResult.getData();
            }
        }
        return null;
    }

    @Override
    public String getPatientPinByPatientId(Long patientId){
        logger.info("ReportExportRpcImpl-->getPatientPinByPatientId|rpc call com.jd.health.medical.examination.export.service.ManReportExportService.getPatientPinByPatientId,patientId:{}",patientId);
        Result<String> jsfResult =doctorPatientRelationExport.getPatientPinByPatientId(patientId);
        logger.info("ReportExportRpcImpl-->getPatientPinByPatientId|rpc call com.jd.health.medical.examination.export.service.ManReportExportService.getPatientPinByPatientId, result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && jsfResult.getData()!=null) {
            if("0000".equals(jsfResult.getCode())){
                return jsfResult.getData();
            }
        }
        return null;
    }

    @Override
    public PatientRelationBaseDTO getPatientRelationBysid(String sid){
        logger.info("ReportExportRpcImpl-->getPatientRelationBysid,sid:{}",sid);
        Result<PatientRelationBaseDTO> jsfResult =doctorPatientRelationExport.getPatientRelationBysid(sid);
        logger.info("ReportExportRpcImpl-->getPatientRelationBysid|rpc,result:{}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null) {
            if(BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())){
                return jsfResult.getData();
            }
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    public ImQuerySidResultDTO queryHistorySession(ImQuerySidDTO querySidDTO) {
        logger.info("ReportExportRpcImpl-->queryHistorySession,sid:{}",querySidDTO);
        Result<ImQuerySidResultDTO> result = imHistorySessionExport.queryHistorySession(querySidDTO);
        logger.info("ReportExportRpcImpl-->queryHistorySession|rpc,result:{}", JsonUtil.toJSONString(result));
        if (result != null && result.getData()!=null) {
            if(BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())){
                return result.getData();
            }
        }
        throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
    }

    @Override
    public String getLatestSid(String doctorPin, Long patientId) {
        logger.info("ReportExportRpcImpl-->getLatestSid,doctorPin:{},patientId:{}", doctorPin,patientId);
        String latestSid = null;
        try {
            Result<PatientRelationBaseDTO> result = doctorPatientRelationExport.getUnDeleteRelationBaseDTOByPidAndDpin(doctorPin, patientId);
            logger.info("ReportExportRpcImpl-->getLatestSid,rpc result:{}", JsonUtil.toJSONString(result));
            if(result != null
                    && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode())
                    && result.getData() != null
                    && result.getData().getSid() != null) {
                latestSid = result.getData().getSid();
            }
        } catch (Throwable e) {
            logger.error("ReportExportRpcImpl-->getLatestSid,cause error", e);
        }finally {
        }
        if(StringUtil.isBlank(latestSid)) {
            logger.error("ReportExportRpcImpl-->getLatestSid,latestSid null");
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
        logger.info("ReportExportRpcImpl-->getLatestSid,return:{}", latestSid);
        return latestSid;
    }
}

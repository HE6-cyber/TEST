package com.jd.newnethp.diag.front.center.service.rpc.diagin.impl;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.b2c.base.export.error.DefaultErrorCode;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.DiagSummaryExportRpc;
import com.jd.newnethp.in.diag.export.summary.DiagSummaryExport;
import com.jd.newnethp.in.diag.export.summary.dto.DiagSummaryDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 问诊单小结接口
 *
 * @author dupenglun
 * @date 2021-12-30 22:30
 */
@Slf4j
@Service
public class DiagSummaryExportRpcImpl implements DiagSummaryExportRpc {

    /**
     * 诊中问诊小结接口
     */
    @Resource
    private DiagSummaryExport diagSummaryExport;

    /**
     * 根据患者pin 和 问诊单id 查询小结内容
     * @param userPin
     * @param diagId
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.DiagSummaryExportRpcImpl.queryDiagSummary", mState = {JProEnum.TP, JProEnum.FunctionError})
    public DiagSummaryDTO queryDiagSummary(String userPin, Long diagId) {
        log.info("DiagSummaryExportRpcImpl-->queryDiagRecordByDoctorId, userPin:{}, diagId:{}", userPin, diagId);
        if (userPin == null || diagId == null) {
            return null;
        }
        try {
            Result<DiagSummaryDTO> summaryDTOResult = diagSummaryExport.queryDiagSummary(RxClientUtil.getRxClientDTO(""), userPin, diagId);
            log.info("DiagSummaryExportRpcImpl-->queryDiagRecordByDoctorId, response:{}", JsonUtil.toJSONString(summaryDTOResult));
            if(summaryDTOResult == null || !DefaultErrorCode.SUCCESS.getCode().equals(summaryDTOResult.getCode())){
                log.error("DiagSummaryExportRpcImpl-->queryDiagRecordByDoctorId,resultcode error");
                return null;
            }
            return summaryDTOResult.getData();
        } catch (Throwable t) {
            log.error("DiagSummaryExportRpcImpl-->queryDiagRecordByDoctorId, error");
            throw BusinessException.asBusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }
}

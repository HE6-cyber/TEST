package com.jd.newnethp.diag.front.center.service.rpc.cloudvideo.impl;

import com.jd.healthy.cloud.pacs.export.base.result.JsfResult;
import com.jd.healthy.cloud.pacs.export.workflow.dto.ReportMsgDetailDto;
import com.jd.healthy.cloud.pacs.export.workflow.service.ApplyReportExportService;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.service.rpc.cloudvideo.ApplyReportExportServiceRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ApplyReportExportServiceRpcImpl implements ApplyReportExportServiceRpc {

    @Autowired
    private ApplyReportExportService applyReportExportService;

    @Override
    @JProfiler(jKey = "rpc.cloudvideo.impl.ApplyReportExportServiceRpcImpl.queryByReportId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public ReportMsgDetailDto queryByReportId(Long reportId) {
        log.info("ApplyReportExportServiceRpcImpl#queryByReportId -> 入参 reportId={}", reportId);
        if (reportId == null) {
            log.error("ApplyReportExportServiceRpcImpl#queryByReportId -> 参数为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ReportMsgDetailDto res = null;
        try {
            JsfResult<ReportMsgDetailDto> jsfResult = applyReportExportService.queryByReportId(reportId);
            log.info("ApplyReportExportServiceRpcImpl#queryByReportId -> jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                res = jsfResult.getData();
            }
            return res;
        } catch (Throwable e) {
            log.error("ApplyReportExportServiceRpcImpl#queryByReportId -> has error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

    @Override
    @JProfiler(jKey = "rpc.cloudvideo.impl.ApplyReportExportServiceRpcImpl.getReportLink", mState = {JProEnum.TP, JProEnum.FunctionError})
    public String getReportLink(Integer scene, Integer endType, Long reportId, Long diagId, String pin) {
        log.info("ApplyReportExportServiceRpcImpl#getReportLink -> 入参 scene={}, endType={}, reportId={}, diagId={}, pin={}", scene, endType, reportId, diagId, pin);
        if (scene == null || endType == null || reportId == null || diagId == null || StringUtil.isBlank(pin)) {
            log.error("ApplyReportExportServiceRpcImpl#getReportLink -> 参数为空");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        String res = null;
        try {
            JsfResult<String> jsfResult = applyReportExportService.getReportLink(scene, endType, reportId, diagId, pin);
            log.info("ApplyReportExportServiceRpcImpl#getReportLink -> jsfResult={}", JsonUtil.toJSONString(jsfResult));
            if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode())) {
                res = jsfResult.getData();
            }
            return res;
        } catch (Throwable e) {
            log.error("ApplyReportExportServiceRpcImpl#getReportLink -> has error", e);
            throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
        }
    }

}
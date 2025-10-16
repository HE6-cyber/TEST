package com.jd.newnethp.diag.front.center.service.rpc.report.Impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.service.rpc.report.ReportExportApiServiceRpc;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.healthy.inspect.bridge.api.channel.ChannelJsfResult;
import com.jdh.healthy.inspect.bridge.api.report.dto.PatientInquiryDTO;
import com.jdh.healthy.inspect.bridge.api.report.param.PatientInquiryParam;
import com.jdh.healthy.inspect.bridge.api.report.query.ReportExplainApiQry;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 互医在线问诊反查接口
 * @author lijingyi30
 * @date 2023-12-05 18:14
 */
@Service
public class ReportExportApiServiceRpcImpl implements ReportExportApiServiceRpc {
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private ReportExplainApiQry reportExplainApiQry;

    @Override
    public PatientInquiryDTO queryInquiryInfo(String userPin, Long inquiryId) {
        try {
            logger.info("ReportExportApiServiceRpcImpl-->queryInquiryInfo userPin={},inquiryId={}", userPin,inquiryId);
            PatientInquiryParam param = new PatientInquiryParam();
            param.setInquiryId(inquiryId);
            param.setUserPin(userPin);
            ChannelJsfResult<PatientInquiryDTO> result = reportExplainApiQry.queryInquiryInfo(param);
            logger.info("ReportExportApiServiceRpcImpl-->queryInquiryInfo result={}", JsonUtil.toJSONString(result));
            if (result != null && BusinessErrorCode.SUCCESS.getCode().equals(result.getCode()) && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            logger.error("ReportExportApiServiceRpcImpl-->queryInquiryInfo exception", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_REPORTEXPORTAPISERVICE_QUERYINQUIRYINFO_ERROR, String.format("互医在线问诊反查接口查找异常,userPin=%s,logId=%s", userPin, MDC.get(SystemConstant.RX_LOGID)));
        }
        return null;
    }
}

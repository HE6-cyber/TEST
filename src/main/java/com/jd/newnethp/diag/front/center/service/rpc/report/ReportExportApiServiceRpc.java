package com.jd.newnethp.diag.front.center.service.rpc.report;

import com.jdh.healthy.inspect.bridge.api.report.dto.PatientInquiryDTO;

/**
 * 互医在线问诊反查接口
 * @author lijingyi30
 * @date 2023-12-05 18:14
 */
public interface ReportExportApiServiceRpc {
    PatientInquiryDTO queryInquiryInfo(String userPin,Long inquiryId);

}

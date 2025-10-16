package com.jd.newnethp.diag.front.center.service.rpc.diagin;

import com.jd.newnethp.in.diag.export.summary.dto.DiagSummaryDTO;

/**
 * 问诊单小结
 *
 * @author dupenglun
 * @date 2021-12-30 22:27
 */
public interface DiagSummaryExportRpc {

    /**
     * 根据患者pin 和 问诊单id 查询小结内容
     * @param userPin
     * @param diagId
     * @return
     */
    DiagSummaryDTO queryDiagSummary(String userPin, Long diagId);
}

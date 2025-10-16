package com.jd.newnethp.diag.front.center.service.rpc.medical;

import com.jd.health.medical.examination.export.dto.CheckReportUrlDTO;

import java.util.List;

/**
 * 描述 获取报告列表
 * author zhangshaodi
 *
 * @date 2021/7/1 21:10
 */
public interface CheckReportForManExportServiceRpc {
    /**
     * 获取报告列表
     * @param userPin
     * @param reportIdStrs
     * @return
     */
    List<CheckReportUrlDTO> getCheckReportByOrderIdReportIds(String userPin ,List<String> reportIdStrs);
}

package com.jd.newnethp.diag.front.center.service.report.impl;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReportUrlParamDTO;
import com.jd.newnethp.diag.front.center.service.report.ReportUrlService;
import com.jd.newnethp.diag.front.center.service.report.dto.ReportUrlResultDTO;
import com.jd.newnethp.diag.front.center.service.rpc.cloudvideo.ApplyReportExportServiceRpc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 云影像 报告查询来源
 *
 * @author liujiangshan1
 * @date 2021-11-22 13:54
 */
@Component("cloudVideoReportUrlService")
public class CloudVideoReportUrlServiceImpl implements ReportUrlService {

    @Autowired
    private ApplyReportExportServiceRpc applyReportExportServiceRpc;

    @Override
    public ReportUrlResultDTO getReportUrl(ReportUrlParamDTO reportUrlParamDTO) {
        //云影像那边查询报告链接，diagId 不会进行反查
        String url=applyReportExportServiceRpc.getReportLink(1,1,Long.getLong(reportUrlParamDTO.getReportId()),reportUrlParamDTO.getDiagId(),reportUrlParamDTO.getUserPin());
        ReportUrlResultDTO dto=new ReportUrlResultDTO();
        dto.setReportId(Long.getLong(reportUrlParamDTO.getReportId()));
        dto.setReportUrl(url);
        return dto;
    }
}

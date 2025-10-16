package com.jd.newnethp.diag.front.center.service.report.dto;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2021-11-22 11:36
 */
public class ReportUrlResultDTO {
    /**
     * 报告id
     */
    private Long reportId;
    /**
     * 报告url
     */
    private String reportUrl;


    public Long getReportId() {
        return reportId;
    }

    public ReportUrlResultDTO setReportId(Long reportId) {
        this.reportId = reportId;
        return this;
    }

    public String getReportUrl() {
        return reportUrl;
    }

    public ReportUrlResultDTO setReportUrl(String reportUrl) {
        this.reportUrl = reportUrl;
        return this;
    }
}

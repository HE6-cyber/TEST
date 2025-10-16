package com.jd.newnethp.diag.front.center.service.report;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReportUrlParamDTO;
import com.jd.newnethp.diag.front.center.service.report.dto.ReportUrlResultDTO;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2021-11-22 11:38
 */
public interface ReportUrlService {

    ReportUrlResultDTO getReportUrl(ReportUrlParamDTO reportUrlParamDTO);

}

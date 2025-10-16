package com.jd.newnethp.diag.front.center.service.report.impl;

import com.jd.ais.health.domain.dto.GrantAuthForPatientDataDto;
import com.jd.ais.health.domain.param.GrantAuthForPatientDataParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ReportUrlParamDTO;
import com.jd.newnethp.diag.front.center.service.report.ReportUrlService;
import com.jd.newnethp.diag.front.center.service.report.dto.ReportUrlResultDTO;
import com.jd.newnethp.diag.front.center.service.rpc.cloudvideo.ApplyReportExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.healthlab.HealthLabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 云影像 报告查询来源
 *
 * @author liujiangshan1
 * @date 2021-11-22 13:54
 */
@Component("bloodSugarReportUrlService")
public class BloodSugarReportUrlServiceImpl implements ReportUrlService {

    @Autowired
    private HealthLabService healthLabService;

    @Override
    public ReportUrlResultDTO getReportUrl(ReportUrlParamDTO reportUrlParamDTO) {


        GrantAuthForPatientDataParam grantAuthForPatientDataParam = new GrantAuthForPatientDataParam();
        grantAuthForPatientDataParam.setPatientId(reportUrlParamDTO.getPatientId());
        grantAuthForPatientDataParam.setPin(reportUrlParamDTO.getUserPin());
        grantAuthForPatientDataParam.setDtxId(3);
        grantAuthForPatientDataParam.setDtxType("xt_daily_report");
        grantAuthForPatientDataParam.setTenantCode("EQIAPP");
        GrantAuthForPatientDataDto grantAuthForPatientDataDto = healthLabService.grantAuthForPatientData(grantAuthForPatientDataParam);
        ReportUrlResultDTO dto=new ReportUrlResultDTO();
        dto.setReportId(Long.getLong(reportUrlParamDTO.getReportId()));
        dto.setReportUrl(grantAuthForPatientDataDto.getUrl());
        return dto;
    }
}

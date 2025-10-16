package com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl;

import com.jd.health.patient.dto.indicator.DayIndicatorDetailDTO;
import com.jd.health.patient.dto.indicator.IndicatorDetailDTO;
import com.jd.health.patient.param.indicator.IndicatorDetailQueryParam;
import com.jd.health.patient.service.PatientIndicatorExportService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthReportRpc;
import com.jd.pop.patient.client.domain.JSFClientInfo;
import com.jd.pop.patient.client.domain.JsfResult;
import com.jd.pop.patient.client.domain.PatientHealthReportDTO;
import com.jd.pop.patient.client.service.PatientHealthReportService;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.health.record.data.jsf.bean.report.dto.ReportDetailDTO;
import com.jdh.health.record.data.jsf.bean.report.par.ReportUserParam;
import com.jdh.health.record.data.jsf.common.RecordPage;
import com.jdh.health.record.data.jsf.service.ReportRepositoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 健康报告非结构化数据对外服务接口实现
 *
 * @author pengdeman
 * @date 2021-06-11 10:10:10
 */
@Slf4j
@Service
public class PatientHealthReportRpcImpl implements PatientHealthReportRpc {

    @Resource
    PatientHealthReportService patientHealthReportService;

    @Resource
    ReportRepositoryService reportRepositoryService;

    @Resource
    PatientIndicatorExportService patientIndicatorExportService;



    private static final String SUCCESS_CODE = "0";

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthReportService.queryPatientHealthReport", mState = {JProEnum.TP, JProEnum.FunctionError})
    public PatientHealthReportDTO queryPatientHealthReport(PatientHealthReportDTO patientHealthReportDTO) {

        log.info("PatientHealthReportRpcImpl -> queryPatientHealthReport -> patientHealthReportDTO:{}", JsonUtil.toJSONString(patientHealthReportDTO));
        JSFClientInfo jsfClientInfo = RxClientUtil.getJSFClientInfo1("com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.PatientHealthReportRpcImpl.queryPatientHealthReport", "");
        JsfResult<PatientHealthReportDTO> jsfResult = patientHealthReportService.queryPatientHealthReport(patientHealthReportDTO, jsfClientInfo);
        log.info("PatientHealthReportRpcImpl -> queryPatientHealthReport -> result:{}", JsonUtil.toJSONString(jsfResult));

        if (Objects.nonNull(jsfResult) && SUCCESS_CODE.equals(jsfResult.getCode()) && Objects.nonNull(jsfResult.getData())) {
            return jsfResult.getData();
        }

        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthReportService.pageReportByUserInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public RecordPage<ReportDetailDTO> pageReportByUserInfo(ReportUserParam param) {
        log.info("PatientHealthReportRpcImpl -> pageReportByUserInfo, param={}", JsonUtil.toJSONString(param));
        com.jd.medicine.b2c.base.export.domain.JsfResult<RecordPage<ReportDetailDTO>> jsfResult = reportRepositoryService.pageReportByUserInfo(param);
        log.info("PatientHealthReportRpcImpl -> pageReportByUserInfo, result={}", JsonUtil.toJSONString(jsfResult));
        if (Objects.nonNull(jsfResult) && "0000".equals(jsfResult.getCode()) && Objects.nonNull(jsfResult.getData())) {
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthReportService.selectAllLastByParam", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<IndicatorDetailDTO> selectAllLastByParam(IndicatorDetailQueryParam indicatorDetailQueryParam) {
        log.info("PatientHealthReportRpcImpl -> selectAllLastByParam, param={}", JsonUtil.toJSONString(indicatorDetailQueryParam));
        com.jd.health.patient.response.JsfResult<List<IndicatorDetailDTO>> jsfResult = patientIndicatorExportService.selectAllLastByParam(indicatorDetailQueryParam);
        log.info("PatientHealthReportRpcImpl -> selectAllLastByParam, result={}", JsonUtil.toJSONString(jsfResult));
        if (Objects.nonNull(jsfResult) && "0000".equals(jsfResult.getCode()) && Objects.nonNull(jsfResult.getData())) {
            return jsfResult.getData();
        }
        return null;
    }

    @Override
    @JProfiler(jKey = "newnethp-diag-front-center-PatientHealthReportService.listDayIndicatorDetail", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<DayIndicatorDetailDTO> listDayIndicatorDetail(IndicatorDetailQueryParam indicatorDetailQueryParam) {
        log.info("PatientHealthReportRpcImpl -> listDayIndicatorDetail, param={}", JsonUtil.toJSONString(indicatorDetailQueryParam));
        com.jd.health.patient.response.JsfResult<List<DayIndicatorDetailDTO>> jsfResult = patientIndicatorExportService.listDayIndicatorDetail(indicatorDetailQueryParam);
        log.info("PatientHealthReportRpcImpl -> listDayIndicatorDetail, result={}", JsonUtil.toJSONString(jsfResult));
        if (Objects.nonNull(jsfResult) && "0000".equals(jsfResult.getCode()) && Objects.nonNull(jsfResult.getData())) {
            return jsfResult.getData();
        }
        return null;
    }
}

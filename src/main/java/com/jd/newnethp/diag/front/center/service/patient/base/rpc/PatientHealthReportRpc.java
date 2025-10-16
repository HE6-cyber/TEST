package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.health.patient.dto.indicator.DayIndicatorDetailDTO;
import com.jd.health.patient.dto.indicator.IndicatorDetailDTO;
import com.jd.health.patient.param.indicator.IndicatorDetailQueryParam;
import com.jd.pop.patient.client.domain.PatientHealthReportDTO;
import com.jdh.health.record.data.jsf.bean.report.dto.ReportDetailDTO;
import com.jdh.health.record.data.jsf.bean.report.par.ReportUserParam;
import com.jdh.health.record.data.jsf.common.RecordPage;

import java.util.List;

/**
 * 健康报告非结构化数据对外服务接口
 *
 * @author pengdeman
 * @date 2021-06-11 10:10:10
 */
public interface PatientHealthReportRpc {

    /**
     * 查询健康报告详情数据
     *
     * @param patientHealthReportDTO 查询入参
     * @return 健康报告信息
     */
    PatientHealthReportDTO queryPatientHealthReport(PatientHealthReportDTO patientHealthReportDTO);


    /**
     * 根据用户信息查询报告列表
     * @param param
     * @return
     */
    RecordPage<ReportDetailDTO> pageReportByUserInfo(ReportUserParam param);


    /**
     * 批量查询所有最新指标
     * @param indicatorDetailQueryParam
     * @return
     */
    List<IndicatorDetailDTO> selectAllLastByParam(IndicatorDetailQueryParam indicatorDetailQueryParam);


    /**
     * http://nethp.document.jd.com/docs/home/1283293778447113/1521891572094597
     * 查询指标详情
     * @param indicatorDetailQueryParam
     * @return
     */
    List<DayIndicatorDetailDTO> listDayIndicatorDetail(IndicatorDetailQueryParam indicatorDetailQueryParam);
}

package com.jd.newnethp.diag.front.center.service.patient.base.rpc;

import com.jd.newnethp.diag.patient.center.export.core.dto.ImQuerySidDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.ImQuerySidResultDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.PatientRelationBaseDTO;
import com.jd.pop.patient.client.domain.ReportQueryParam;
import com.jd.pop.patient.client.domain.ReportUrlDTO;

/**
 * 报告解读接口服务
 * @author chaijin12
 * @date 2020-02-28 09:21
 */
public interface ReportExportRpc {

    ReportUrlDTO getReportUrlInfo(ReportQueryParam reportQueryParam);

    String getPatientPinByPatientId(Long patientId);

    /**
     * 根据SID查询医患关系
     * @param sid
     * @return
     */
    @Deprecated
    PatientRelationBaseDTO getPatientRelationBysid(String sid);

    /**
     * 查询历史会话
     *
     * @param querySidDTO 查询历史会话参数
     * @return String 会话id
     */
    ImQuerySidResultDTO queryHistorySession(ImQuerySidDTO querySidDTO);


    /**
     * 获取最近的会话id
     * @param doctorPin
     * @param patientId
     * @return
     */
    String getLatestSid(String doctorPin,Long patientId);

}

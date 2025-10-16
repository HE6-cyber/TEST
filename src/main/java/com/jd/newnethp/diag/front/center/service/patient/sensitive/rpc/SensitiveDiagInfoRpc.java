package com.jd.newnethp.diag.front.center.service.patient.sensitive.rpc;

import com.jd.medicine.b2c.base.export.domain.PageRequest;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.diag.man.center.export.dto.DiagSeoMapDTO;
import com.jd.newnethp.diag.man.center.export.dto.Sensitive.SensitiveDiagDTO;
import com.jd.newnethp.diag.man.center.export.dto.SeoResultDTO;
import com.jd.newnethp.diag.man.center.export.param.QueryDiagSeoMapParam;
import com.jd.newnethp.diag.man.center.export.param.QueryDiagSeoResultParam;

import java.util.List;

/**
 * 订单敏感信息相关服务
 *
 * @author dupenglun
 * @date 2021-12-16 10:20
 */
public interface SensitiveDiagInfoRpc {

    /**
     * 查询订单SEO相关信息
     * @param queryDiagSeoResultParam
     * @return
     */
    SeoResultDTO queryDiagSEOResult(QueryDiagSeoResultParam queryDiagSeoResultParam);

    /**
     * 查询医生问诊记录
     * @param doctorId
     * @param pageRequest
     * @return
     */
    Pagination<SensitiveDiagDTO> queryDiagRecordByDoctorId(Long doctorId, PageRequest pageRequest);

    /**
     * 查询问诊单SEO网站地图信息
     * @param queryDiagSeoMapParam
     * @return
     */
    Pagination<DiagSeoMapDTO> queryDiagSEOMap(QueryDiagSeoMapParam queryDiagSeoMapParam);
}

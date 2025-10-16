package com.jd.newnethp.diag.front.center.service.patient.sensitive;

import com.jd.medicine.b2c.base.export.domain.Pagination;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagSeoMapFrontDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.sensitive.DoctorDiagSessionSeoDTO;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.param.QueryDiagSeoMapFrontParam;
import com.jd.newnethp.diag.front.center.service.patient.sensitive.param.QueryDiagSeoParam;


/**
 * 问诊单SEO及脱敏
 *
 * @author dupenglun
 * @date 2021-12-15 16:22
 */
public interface DiagSeoService {

    /**
     * 获取问诊单SEO及会话脱敏信息
     * @param diagId
     * @return
     */
    DoctorDiagSessionSeoDTO getDoctorDiagSessionSeo(QueryDiagSeoParam queryDiagSeoParam);

    /**
     * 查询问诊单SEO网站地图
     * @param queryDiagSeoMapFrontParam
     * @return
     */
    Pagination<DiagSeoMapFrontDTO> queryDiagSEOMap(QueryDiagSeoMapFrontParam queryDiagSeoMapFrontParam);
}

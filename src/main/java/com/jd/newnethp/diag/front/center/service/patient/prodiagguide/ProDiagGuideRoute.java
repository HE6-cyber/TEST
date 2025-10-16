package com.jd.newnethp.diag.front.center.service.patient.prodiagguide;

import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.export.patient.gw.prodiagguide.ProDiagGuideResultDTO;

/**
 * 预问诊指导策略
 * @author zhangkai317
 */
public interface ProDiagGuideRoute {
    /**
     * 预问诊指导策略
     * @return
     */
    ProDiagGuideResultDTO screening(ProDiagGuideContext proDiagGuideContext);
}

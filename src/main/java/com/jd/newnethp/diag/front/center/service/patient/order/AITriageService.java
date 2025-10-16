package com.jd.newnethp.diag.front.center.service.patient.order;

import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;

/**
 * ai分诊-从派单系统迁移过来
 * @author zhangkai317
 * 2022年12月26
 */
public interface AITriageService {

    /**
     * 获取ai分诊结果
     * @param triageDepartmentParam
     * @return
     */
    TriageDepartmentDTO getAITriageResult(TriageDepartmentParam triageDepartmentParam);
}

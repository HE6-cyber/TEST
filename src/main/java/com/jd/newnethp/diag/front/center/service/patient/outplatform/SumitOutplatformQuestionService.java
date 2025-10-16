package com.jd.newnethp.diag.front.center.service.patient.outplatform;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.export.patient.outplatform.param.SubmitOutplatformQuestionParam;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.DiagOrderSubmitResult;

/**
 * 外部平台提单服务
 *
 * @author wangchegnlin13
 * @date 2020-06-15 16:04
 */
public interface SumitOutplatformQuestionService {
    /**
     * 对外平台提单
     * @param submitOutplatformQuestionParam
     * @return
     */
    Result<DiagOrderSubmitResult> submitOutplatformQuestion(SubmitOutplatformQuestionParam submitOutplatformQuestionParam);
}

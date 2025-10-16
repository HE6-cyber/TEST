package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.NpsQuestionnaireParam;

import java.util.Map;

/**
 * NPS问卷策略
 * author zhangshaodi
 *
 * @date 2022/12/28 10:23
 */
public interface NpsQuestionnaireStrategyService {
    /**
     *
     * @param npsQuestionnaireParam
     * @param questionnaireDTO
     * @return
     */
    Map<String,Object> runStrategy(NpsQuestionnaireParam npsQuestionnaireParam, QuestionnaireDTO questionnaireDTO);
}

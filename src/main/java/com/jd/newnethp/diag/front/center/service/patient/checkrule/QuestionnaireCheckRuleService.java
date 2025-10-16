package com.jd.newnethp.diag.front.center.service.patient.checkrule;

import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;

/**
 * 问卷校验规则
 * author zhangshaodi
 *
 * @date 2022/6/23 20:08
 */
public interface QuestionnaireCheckRuleService {

    Boolean runCheckRule(String userPin, QuestionnaireDTO questionnaireDTO);

}

package com.jd.newnethp.diag.front.center.service.patient.checkrule;

/**
 * 黑名单用户
 * author zhangshaodi
 *
 * @date 2022/11/7 18:39
 */
public interface QuestionnaireCheckBlackService {

    Boolean runCheckBlack(String userPin);
}

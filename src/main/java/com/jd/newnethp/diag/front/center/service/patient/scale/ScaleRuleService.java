package com.jd.newnethp.diag.front.center.service.patient.scale;

import com.jd.newnethp.diag.front.center.export.dto.QuestionnaireDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/11/8 13:04
 */
public interface ScaleRuleService {

    /**
     * 校验黑名单用户
     * @param userPin
     * @param questionnaireDTO
     * @return
     */
    Boolean checkBlack(String userPin, QuestionnaireDTO questionnaireDTO);

    /**
     * 判断发送规则
     * @param userPin
     * @param questionnaireDTO
     * @return
     */
    Boolean checkRule(String userPin,QuestionnaireDTO questionnaireDTO,String from);


    /**
     * 校验问诊单的问诊类型和业务场景是否需要发问卷
     * true:需要发问卷
     * false:不需要发问卷
     * @param dto
     * @return
     */
    Boolean checkDiag(DiagInfoDTO dto);

}

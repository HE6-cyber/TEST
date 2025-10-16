package com.jd.newnethp.diag.front.center.service.patient.assistant;

import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.assistant.AssistantQuestionDTO;
import com.jd.newnethp.diag.front.center.service.patient.assistant.vo.ConversationVo;

/**
 * AI辅诊
 *
 * @author ext.yuanguolei
 * @date 2020-04-24 13:38
 */
public interface AssistantService {

    /**
     * 查询辅诊问题
     *
     * @param conversationVo 问诊单ID和患者PIN信息
     * @return AssistantQuestionDTO
     */
    AssistantQuestionDTO queryAssistantQuestion(ConversationVo conversationVo);

    /**
     * 发送辅诊问题答案
     *
     * @param conversationVo 答案信息
     * @return AssistantQuestionDTO
     */
    AssistantQuestionDTO sendAssistantQuestionResult(ConversationVo conversationVo);

    /**
     * 缓存辅诊问题答案
     *
     * @param conversationVo 答案信息
     * @return Boolean
     */
    Boolean cacheAssistantQuestionResult(ConversationVo conversationVo);

    /**
     * ai预问诊完成
     *
     * @param diagId 问诊单号
     * @param userPin 用户pin
     * @return Boolean
     */
    Boolean aiPreDiagnoseFinish(Long diagId, String userPin);
}

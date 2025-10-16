package com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.nethp.survey.plan.center.export.dto.*;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.QuestionAnswerDraftSurveyDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.QuestionInfoPatientAppSurveyDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleIntroduceDTO;

import java.util.List;

/**
 * @author xuheng21
 * @Description: 患者端-答题过程接口
 * https://cf.jd.com/pages/viewpage.action?pageId=233971691
 * @date 2019-11-21 11:04
 */
public interface ScalePatientAnsweringRpc {


    /**
     * 保存答题草稿
     * 一题一题得答，每次返回下一题id
     * 做题
     *
     * @param questionAnswerDraftSurveyDTO
     * @param verifyPinDTO
     * @return
     */
    Long saveUserAnswerDraft(QuestionAnswerDraftSurveyDTO questionAnswerDraftSurveyDTO, VerifyPinDTO verifyPinDTO);

    /**
     * 根据 questionId 获取题目信息
     * 包括：
     * 1.当前题目信息
     * 2.上一题questionId
     * 3.每个选项对应的下一题的questionId
     *
     * @param toolId
     * @param questionId
     * @param verifyPinDTO
     * @return
     */
    QuestionInfoPatientAppSurveyDTO getQuestionInfoForApp(Long toolId, Long questionId, VerifyPinDTO verifyPinDTO);


    /**
     * 查询草稿
     *
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    List<QuestionAnswerDraftSurveyDTO> queryUserAnswerDraft(Long toolId, VerifyPinDTO verifyPinDTO);


    /**
     * 提交最终的答卷
     *
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    Boolean submitUserAnswer(Long toolId, VerifyPinDTO verifyPinDTO);

    /**
     * 查询用户起始的题目
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    Long queryStartQuestionId(Long toolId, VerifyPinDTO verifyPinDTO);

    /**
     * 通过toolId获取量表简介信息，不含题
     *
     * @param toolId
     * @return
     */
    SurveyScaleIntroduceDTO getPatientScaleIntroduce(Long toolId, VerifyPinDTO verifyPinDTO);
}

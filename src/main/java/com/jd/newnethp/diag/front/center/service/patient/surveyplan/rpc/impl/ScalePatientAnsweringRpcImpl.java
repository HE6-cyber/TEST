package com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.survey.plan.center.export.dto.*;
import com.jd.nethp.survey.plan.center.export.tool.app.ScalePatientAnsweringExportService;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.QuestionAnswerDraftSurveyDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.QuestionInfoPatientAppSurveyDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleIntroduceDTO;
import com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc.ScalePatientAnsweringRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ScalePatientAnsweringRpcImpl implements ScalePatientAnsweringRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 患者端-答题过程与结果接口
     * https://cf.jd.com/pages/viewpage.action?pageId=233971691
     */
    @Autowired
    private ScalePatientAnsweringExportService scalePatientAnsweringExportService;


    /**
     * 保存答题草稿
     * 一题一题得答，每次返回下一题id
     * 做题
     *
     * @param questionAnswerDraftSurveyDTO
     * @param verifyPinDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyScaleForUserRpcImpl.saveUserAnswerDraft", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long saveUserAnswerDraft(QuestionAnswerDraftSurveyDTO questionAnswerDraftSurveyDTO, VerifyPinDTO verifyPinDTO) {
        logger.info("SurveyScaleForUserRpcImpl-->saveUserAnswerDraft before rcp call| questionAnswerDraftSurveyDTO={},verifyPinDTO={}", JsonUtil.toJSONString(questionAnswerDraftSurveyDTO), JsonUtil.toJSONString(verifyPinDTO));
        Long result = null;
        if (questionAnswerDraftSurveyDTO == null || verifyPinDTO == null){
            return result;
        }
        JsfResult<Long> jsfResult = scalePatientAnsweringExportService.saveUserAnswerDraft(questionAnswerDraftSurveyDTO, verifyPinDTO);
        logger.info("SurveyScaleForUserRpcImpl-->saveUserAnswerDraft after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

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
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyScaleForUserRpcImpl.getQuestionInfoForApp", mState = {JProEnum.TP, JProEnum.FunctionError})
    public QuestionInfoPatientAppSurveyDTO getQuestionInfoForApp(Long toolId, Long questionId, VerifyPinDTO verifyPinDTO) {
        logger.info("SurveyScaleForUserRpcImpl-->getQuestionInfoForApp before rcp call| toolId={},questionId={},verifyPinDTO={}", toolId, questionId,JsonUtil.toJSONString(verifyPinDTO));
        QuestionInfoPatientAppSurveyDTO result = null;
        if (toolId == null || questionId == null || verifyPinDTO == null){
            return result;
        }
        JsfResult<QuestionInfoPatientAppSurveyDTO> jsfResult = scalePatientAnsweringExportService.getQuestionInfoForApp(toolId, questionId, verifyPinDTO);
        logger.info("SurveyScaleForUserRpcImpl-->getQuestionInfoForApp after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 查询草稿
     *
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyScaleForUserRpcImpl.queryUserAnswerDraft", mState = {JProEnum.TP, JProEnum.FunctionError})
    public List<QuestionAnswerDraftSurveyDTO> queryUserAnswerDraft(Long toolId, VerifyPinDTO verifyPinDTO) {
        logger.info("SurveyScaleForUserRpcImpl-->queryUserAnswerDraft before rcp call| toolId={},verifyPinDTO={}", toolId,JsonUtil.toJSONString(verifyPinDTO));
        List<QuestionAnswerDraftSurveyDTO> result = null;
        if (toolId == null || verifyPinDTO == null){
            return result;
        }
        JsfResult<List<QuestionAnswerDraftSurveyDTO>> jsfResult = scalePatientAnsweringExportService.queryUserAnswerDraft(toolId, verifyPinDTO);
        logger.info("SurveyScaleForUserRpcImpl-->queryUserAnswerDraft after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 提交最终的答卷
     *
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyScaleForUserRpcImpl.submitUserAnswer", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean submitUserAnswer(Long toolId, VerifyPinDTO verifyPinDTO) {
        logger.info("SurveyScaleForUserRpcImpl-->submitUserAnswer before rcp call| toolId={},verifyPinDTO={}", toolId,JsonUtil.toJSONString(verifyPinDTO));
        Boolean result = Boolean.FALSE;
        if (toolId == null || verifyPinDTO == null){
            return result;
        }
        JsfResult<Boolean> jsfResult = scalePatientAnsweringExportService.submitUserAnswer(toolId, verifyPinDTO);
        logger.info("SurveyScaleForUserRpcImpl-->submitUserAnswer after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 查询用户起始的题目
     *
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyScaleForUserRpcImpl.queryStartQuestionId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Long queryStartQuestionId(Long toolId, VerifyPinDTO verifyPinDTO) {
        logger.info("SurveyScaleForUserRpcImpl-->queryStartQuestionId before rcp call| toolId={},verifyPinDTO={}", toolId, JsonUtil.toJSONString(verifyPinDTO));
        Long result = null;
        if (toolId == null || verifyPinDTO == null){
            return result;
        }
        JsfResult<Long> jsfResult = scalePatientAnsweringExportService.queryStartQuestionId(toolId, verifyPinDTO);
        logger.info("SurveyScaleForUserRpcImpl-->queryStartQuestionId after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 通过toolId获取量表简介信息，不含题
     *
     * @param toolId
     * @param verifyPinDTO
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyScaleForUserRpcImpl.getPatientScaleIntroduce", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyScaleIntroduceDTO getPatientScaleIntroduce(Long toolId, VerifyPinDTO verifyPinDTO) {
        logger.info("SurveyScaleForUserRpcImpl-->getPatientScaleIntroduce before rcp call| toolId={},verifyPinDTO={}", toolId, JsonUtil.toJSONString(verifyPinDTO));
        SurveyScaleIntroduceDTO result = null;
        if (toolId == null || verifyPinDTO == null){
            return result;
        }
        JsfResult<SurveyScaleIntroduceDTO> jsfResult = scalePatientAnsweringExportService.getPatientScaleIntroduce(toolId, verifyPinDTO);
        logger.info("SurveyScaleForUserRpcImpl-->getPatientScaleIntroduce after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }
}

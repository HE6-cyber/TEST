package com.jd.newnethp.diag.front.center.service.patient.surveyplan;

import com.jd.nethp.survey.plan.center.export.dto.SurveyDetailDTO;
import com.jd.nethp.survey.plan.center.export.dto.VerifyPinDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.CmpArticleDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.QuestionAnswerDraftSurveyDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.QuestionInfoPatientAppSurveyDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleIntroduceDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.UserAnswerSurveyDTO;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.param.*;

import java.util.List;

public interface PatientSurveyPlanService {

    /**
     * 通过工具id获取文章方法
     * @param toolId
     * @param userPin
     * @return
     */
    CmpArticleDTO getCmpArticleById(Long toolId, String userPin);

    /**
     * 患者查询最终答卷
     *
     * @param toolId
     * @param ticketId
     * @param userPin
     * @return
     */
    UserAnswerSurveyDTO queryScaleAnswerForUser(Long toolId, Long ticketId, String userPin);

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
     * 通过toolId获取量表简介信息，不含题
     *
     * @param toolId
     * @return
     */
    SurveyScaleIntroduceDTO getPatientScaleIntroduceByToolId(Long toolId);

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

    /**
     * 根据任务组id和患者id查询任务列表
     * @param taskGroupId
     * @return
     */
    SurveyDetailDTO queryInProgressDetailByTaskGroupIdAndPatientPin(Long taskGroupId, String patientPin);

    /**
     * 付费随访计划购买页-主接口
     * @param purchaseMainReqParam
     * @return
     */
    PurchaseMainResDTO surveyPlanPurchaseMain(PurchaseMainReqParam purchaseMainReqParam);

    /**
     * 付费随访计划购买页-导航栏-服务内容
     * @param purchaseMainNavigationParam
     * @return
     */
    ServiceContentResDTO surveyPlanPurchaseServiceContent(PurchaseMainNavigationParam purchaseMainNavigationParam);

    /**
     * 付费随访计划购买页-导航栏-服务明细
     * @param purchaseMainNavigationParam
     * @return
     */
    ServiceDetailResDTO surveyPlanPurchaseServiceDetail(PurchaseMainNavigationParam purchaseMainNavigationParam);

    /**
     * 付费随访计划购买页-导航栏-服务说明
     * @param purchaseMainNavigationParam
     * @return
     */
    ServiceInfoResDTO surveyPlanPurchaseServiceInfo(PurchaseMainNavigationParam purchaseMainNavigationParam);

    /**
     * 付费随访计划购买页-导航栏-更多推荐
     * @param purchaseMainNavigationParam
     * @return
     */
    MoreServiceResDTO surveyPlanPurchaseMoreService(PurchaseMainNavigationParam purchaseMainNavigationParam);

    /**
     * 付费随访商详页查询服务明细
     * @param param
     * @return
     */
    ServiceDetailResDTO surveyPaySkuServiceDetail(PurchaseMainNavigationParam param);

    /**
     * 权益中间页
     * @param param
     * @return
     */
    SurveyBeneficialMiddlePageResult surveyBeneficialMiddlePage(SurveyBeneficialMiddlePageParam param);

    /**
     * 判断随访服务排序
     *
     * @param usageScenario 使用场景code
     * @param judgeSurveyPlanServiceSortParam 入参
     * @return 判断结果 true按新排序规则 false按旧排序规则
     */
    Boolean judgeSurveyPlanServiceSort(String usageScenario, JudgeSurveyPlanServiceSortParam judgeSurveyPlanServiceSortParam);
}

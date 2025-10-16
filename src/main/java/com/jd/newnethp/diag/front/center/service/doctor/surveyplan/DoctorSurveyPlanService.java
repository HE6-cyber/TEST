package com.jd.newnethp.diag.front.center.service.doctor.surveyplan;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.nethp.survey.plan.center.export.dto.*;
import com.jd.nethp.survey.plan.center.export.dto.query.SurveyPlanTemplateAppQueryDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.CmpArticleDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.SurveyPlanToolDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.query.DoctorSurveyToolsQueryDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.query.SurveyToolsQueryDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleInfoDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.UserAnswerSurveyDTO;

import java.util.List;

public interface DoctorSurveyPlanService {
    /**
     * 查询任务类型及状态
     * @param doctorPin
     * @param patientId
     * @return
     */
    List<PatientTaskGroupDTO> queryPatientItemTask(String doctorPin, Long patientId);

    /**
     * 查询随访的任务详情列表
     * @param doctorPin
     * @param patientId
     * @param type
     * @return
     */
    List<PatientTaskItemDTO> queryItemList(String doctorPin, Long patientId, Integer type);
    /**
     * 查询量表列表
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    Pagination<SurveyPlanToolDTO> doctorQueryScales(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO);

    /**
     * 查询问诊表列表
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    Pagination<SurveyPlanToolDTO> doctorQueryInquiryTable(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO);

    /**
     * 查询提醒列表
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    Pagination<SurveyPlanToolDTO> doctorQueryAlerts(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO);

    /**
     * 查询患教列表
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    Pagination<SurveyPlanToolDTO> doctorQueryPatientEducationArticles(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO);
    /**
     * 模板id查询
     *
     * @param templateId 模板id
     * @return 返回
     */
    SurveyPlanTemplateDTO getPlanByTemplateId(Long templateId, String doctorPin);
    /**
     * 搜索关键词
     *
     * @param queryDTO 查询条件
     * @return 返回名字和模板id
     */
    Pagination<PlanTemplateSimpleDTO> searchKeyword(SurveyPlanTemplateAppQueryDTO queryDTO);

    /**
     * 将模板保存到我的
     * @param templateId 模板id
     * @param doctorPin 医生pin
     * @return 返回
     */
    Boolean copyToMyPlan(Long templateId, String doctorPin);

    /**
     * 从我的里面移除
     * @param templateId 模板id
     * @param doctorPin 医生pin
     * @return 返回
     */
    Boolean removePlan(Long templateId,String doctorPin);

    /**
     * 查询提醒内容(根据toolId获取Tool)
     * @param toolId
     * @return
     */
    SurveyPlanToolDTO doctorGetToolDetailByToolId(Long toolId);

    /**
     * APP端医生复制工具(医生将工具加入[我的收藏])
     * @param toolId
     * @param doctorPin
     * @return
     */
    Boolean doctorCopySurveyPlanTool(Long toolId, String doctorPin);

    /**
     * APP端医生删除工具(医生将工具从[我的收藏]移除)
     * @param toolId
     * @param doctorPin
     * @return
     */
    Boolean doctorRemoveSurveyPlanTool(Long toolId,String doctorPin);

    /**
     * 通过toolId获取量表内容,含题
     *
     * @param queryDTO
     * @return
     */
    SurveyScaleInfoDTO getDoctorReadScaleDetailByToolId(SurveyToolsQueryDTO queryDTO);

    /**
     * 医生查询最终答卷
     *
     * @param toolId
     * @param ticketId
     * @param doctorPin 网关传参
     * @return
     */
    UserAnswerSurveyDTO queryScaleAnswerForDoctor(Long toolId, Long ticketId, String doctorPin);

    /**
     * 查询科室是否在科室白名单中（随访计划、量表、问诊表专用）
     * @param firstDepartmentId
     * @param secondDepartmentId
     * @return
     */
    WhiteListResultDTO queryIsInWhilteListWithPlanScaleInquiry(Long firstDepartmentId, Long secondDepartmentId);
    /**
     * 查询科室是否在科室白名单中（随访计划、量表、问诊表专用）
     * @param firstDepartmentId
     * @param secondDepartmentId
     * @param doctorPin
     * @return
     */
    WhiteListResultDTO queryIsInWhiteListWithPlanScaleInquiry(Long firstDepartmentId, Long secondDepartmentId,String doctorPin);
    /**
     * 查询医生进行中的随访计划
     * @param docPin
     * @return
     */
    List<SurveyTaskInProgressDTO> queryTaskInProgressByDocPin(String docPin);

    /**
     * 根据任务组id查询任务列表
     * @param taskGroupId
     * @return
     */
    SurveyDetailDTO queryInProgressDetailByTaskGroupId(Long taskGroupId, String docPin);

    /**
     * 医生主动发送随访计划到一个患者
     * @param sendPlanToPatientParamDTO
     * @return
     */
    Boolean doctorSendToPatientByPlan(SendPlanToPatientParamDTO sendPlanToPatientParamDTO);

    /**
     * 医生主动发送随访计划到多个患者
     * @param sendPlanToPatientListParamDTO
     * @return
     */
    Boolean doctorSendToPatientListByPlan(SendPlanToPatientListParamDTO sendPlanToPatientListParamDTO);

    /**
     * 医生主动发送某种东西(量表、问诊表、患教文章)到一个患者
     * @param sendToPatientParamDTO
     * @return
     */
    Boolean doctorSendToPatientDirect(SendThingToPatientParamDTO sendToPatientParamDTO);

    /**
     * 医生主动发送某种东西(量表、问诊表、患教文章)到多个患者
     * @param sendToPatientListParamDTO
     * @return
     */
    Boolean doctorSendToPatientListDirect(SendThingToPatientListParamDTO sendToPatientListParamDTO);

    /**
     * 通过toolId获取量表内容,含题
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    SurveyScaleInfoDTO getDoctorReadScaleDetail(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO);

    /**
     * 通过工具id获取文章方法
     * @param toolId
     * @param userPin
     * @return
     */
    CmpArticleDTO getCmpArticleById(Long toolId, String userPin);
}

package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.impl;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.survey.plan.center.export.dto.*;
import com.jd.nethp.survey.plan.center.export.dto.query.SurveyPlanTemplateAppQueryDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.CmpArticleDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.SurveyPlanToolDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.query.DoctorSurveyToolsQueryDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.query.SurveyToolsQueryDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleInfoDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.UserAnswerSurveyDTO;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.DoctorSurveyPlanService;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.*;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DoctorSurveyPlanServiceImpl implements DoctorSurveyPlanService {
    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    /**
     *医生端-查询量表/问诊表/患教/提醒列表/信息 加入移除收藏
     */
    @Autowired
    private DoctorSurveyToolForAppRpc doctorSurveyToolForAppRpc;
    /**
     *患者的随访
     */
    @Autowired
    private SurveyInPatientService surveyInPatientService;

    /**
     * 随访计划
     */
    @Autowired
    private SurveyPlanTemplateAppRpc surveyPlanTemplateAppRpc;

    /**
     * 随访计划-医生端-查询是否支持科室接口
     */
    @Autowired
    private DoctorDepartmentWhiteListRpc doctorDepartmentWhiteListRpc;

    /**
     * 随访计划-医患端-查询量表/问诊表/患教文章内容信息
     */
    @Autowired
    private DoctorScaleInfoReadRpc doctorScaleInfoReadRpc;

    /**
     * 随访计划-医生端-答题结果查询接口
     */
    @Autowired
    private DoctorScaleAnswerResultReadRpc doctorScaleAnswerResultReadRpc;

    /**
     * 随访计划-医生端-医生进行中的随访计划接口
     */
    @Autowired
    private SurveyTaskInProgressRpc surveyTaskInProgressRpc;

    /**
     * 医生端-医生向患者发送随访计划接口
     */
    @Autowired
    private SurveyTaskRpc surveyTaskRpc;

    /**
     * 医患端-查询量表/问诊表/患教文章内容信息
     */
    @Autowired
    private DoctorArticleDetailForAppRpc doctorArticleDetailForAppRpc;

    /**
     * 查询任务类型及状态
     *
     * @param doctorPin
     * @param patientId
     * @return
     */
    @Override
    public List<PatientTaskGroupDTO> queryPatientItemTask(String doctorPin, Long patientId) {
        if(StringUtil.isBlank(doctorPin) || null==patientId){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyInPatientService.queryPatientItemTask(doctorPin,patientId);
    }

    /**
     * 查询随访的任务详情列表
     *
     * @param doctorPin
     * @param patientId
     * @param type
     * @return
     */
    @Override
    public List<PatientTaskItemDTO> queryItemList(String doctorPin, Long patientId, Integer type) {
        if(StringUtil.isBlank(doctorPin) || null==patientId || null==type){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyInPatientService.queryItemList(doctorPin,patientId,type);
    }

    /**
     * 查询量表列表
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    @Override
    public Pagination<SurveyPlanToolDTO> doctorQueryScales(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO) {
        if(doctorSurveyToolsQueryDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorSurveyToolForAppRpc.doctorQueryScales(doctorSurveyToolsQueryDTO);
    }

    /**
     * 查询问诊表列表
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    @Override
    public Pagination<SurveyPlanToolDTO> doctorQueryInquiryTable(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO) {
        if(doctorSurveyToolsQueryDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorSurveyToolForAppRpc.doctorQueryInquiryTable(doctorSurveyToolsQueryDTO);
    }

    /**
     * 查询提醒列表
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    @Override
    public Pagination<SurveyPlanToolDTO> doctorQueryAlerts(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO) {
        if(doctorSurveyToolsQueryDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorSurveyToolForAppRpc.doctorQueryAlerts(doctorSurveyToolsQueryDTO);
    }

    /**
     * 查询患教列表
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    @Override
    public Pagination<SurveyPlanToolDTO> doctorQueryPatientEducationArticles(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO) {
        if(doctorSurveyToolsQueryDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorSurveyToolForAppRpc.doctorQueryPatientEducationArticles(doctorSurveyToolsQueryDTO);
    }

    /**
     * 模板id查询
     *
     * @param templateId 模板id
     * @param doctorPin 醫生pin
     * @return 返回
     */
    @Override
    public SurveyPlanTemplateDTO getPlanByTemplateId(Long templateId, String doctorPin) {
        if(templateId == null || StringUtil.isEmpty(doctorPin)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyPlanTemplateAppRpc.getPlanByTemplateId(templateId, doctorPin);
    }

    /**
     * 搜索关键词
     *
     * @param queryDTO 查询条件
     * @return 返回名字和模板id
     */
    @Override
    public Pagination<PlanTemplateSimpleDTO> searchKeyword(SurveyPlanTemplateAppQueryDTO queryDTO) {
        if(queryDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyPlanTemplateAppRpc.searchKeyword(queryDTO);
    }

    /**
     * 将模板保存到我的
     *
     * @param templateId 模板id
     * @param doctorPin  医生pin
     * @return 返回
     */
    @Override
    public Boolean copyToMyPlan(Long templateId, String doctorPin) {
        if(templateId == null || StringUtil.isEmpty(doctorPin)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyPlanTemplateAppRpc.copyToMyPlan(templateId, doctorPin);
    }

    /**
     * 从我的里面移除
     *
     * @param templateId 模板id
     * @param doctorPin  医生pin
     * @return 返回
     */
    @Override
    public Boolean removePlan(Long templateId, String doctorPin) {
        if(templateId == null || StringUtil.isEmpty(doctorPin)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyPlanTemplateAppRpc.removePlan(templateId, doctorPin);
    }

    /**
     * 查询提醒内容(根据toolId获取Tool)
     *
     * @param toolId
     * @return
     */
    @Override
    public SurveyPlanToolDTO doctorGetToolDetailByToolId(Long toolId) {
        if(toolId == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorSurveyToolForAppRpc.doctorGetToolDetailByToolId(toolId);
    }

    /**
     * APP端医生复制工具(医生将工具加入[我的收藏])
     *
     * @param toolId
     * @param doctorPin
     * @return
     */
    @Override
    public Boolean doctorCopySurveyPlanTool(Long toolId, String doctorPin) {
        if(toolId == null || StringUtil.isEmpty(doctorPin)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorSurveyToolForAppRpc.doctorCopySurveyPlanTool(toolId, doctorPin);
    }

    /**
     * APP端医生删除工具(医生将工具从[我的收藏]移除)
     *
     * @param toolId
     * @param doctorPin
     * @return
     */
    @Override
    public Boolean doctorRemoveSurveyPlanTool(Long toolId, String doctorPin) {
        if(toolId == null || StringUtil.isEmpty(doctorPin)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorSurveyToolForAppRpc.doctorRemoveSurveyPlanTool(toolId, doctorPin);
    }

    /**
     * 通过toolId获取量表内容,含题
     *
     * @param queryDTO
     * @return
     */
    @Override
    public SurveyScaleInfoDTO getDoctorReadScaleDetailByToolId(SurveyToolsQueryDTO queryDTO) {
        if(queryDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorScaleInfoReadRpc.getDoctorReadScaleDetailByToolId(queryDTO);
    }

    /**
     * 医生查询最终答卷
     *
     * @param toolId
     * @param ticketId
     * @param doctorPin 网关传参
     * @return
     */
    @Override
    public UserAnswerSurveyDTO queryScaleAnswerForDoctor(Long toolId, Long ticketId, String doctorPin) {
        if(toolId == null || ticketId == null || StringUtil.isEmpty(doctorPin)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorScaleAnswerResultReadRpc.queryScaleAnswerForDoctor(toolId, ticketId, doctorPin);
    }

    /**
     * 查询科室是否在科室白名单中（随访计划、量表、问诊表专用）
     *
     * @param firstDepartmentId
     * @param secondDepartmentId
     * @return
     */
    @Override
    public WhiteListResultDTO queryIsInWhilteListWithPlanScaleInquiry(Long firstDepartmentId, Long secondDepartmentId) {
        if (secondDepartmentId == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorDepartmentWhiteListRpc.queryIsInWhilteList(firstDepartmentId, secondDepartmentId);
    }

    /**
     * 查询科室是否在科室白名单中（随访计划、量表、问诊表专用）
     *
     * @param firstDepartmentId
     * @param secondDepartmentId
     * @param doctorPin
     * @return
     */
    @Override
    public WhiteListResultDTO queryIsInWhiteListWithPlanScaleInquiry(Long firstDepartmentId, Long secondDepartmentId, String doctorPin) {
        if (secondDepartmentId == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorDepartmentWhiteListRpc.queryIsInWhiteList(firstDepartmentId, secondDepartmentId,doctorPin);
    }

    /**
     * 查询医生进行中的随访计划
     *
     * @param docPin
     * @return
     */
    @Override
    public List<SurveyTaskInProgressDTO> queryTaskInProgressByDocPin(String docPin) {
        if (StringUtil.isEmpty(docPin)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyTaskInProgressRpc.queryTaskInProgressByDocPin(docPin);
    }

    /**
     * 根据任务组id查询任务列表
     *
     * @param taskGroupId
     * @param docPin
     * @return
     */
    @Override
    public SurveyDetailDTO queryInProgressDetailByTaskGroupId(Long taskGroupId, String docPin) {
        if (taskGroupId == null || StringUtil.isEmpty(docPin)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyTaskInProgressRpc.queryInProgressDetailByTaskGroupId(taskGroupId, docPin);
    }

    /**
     * 医生主动发送随访计划到一个患者
     *
     * @param sendPlanToPatientParamDTO
     * @return
     */
    @Override
    public Boolean doctorSendToPatientByPlan(SendPlanToPatientParamDTO sendPlanToPatientParamDTO) {
        if (sendPlanToPatientParamDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyTaskRpc.doctorSendToPatientByPlan(sendPlanToPatientParamDTO);
    }

    /**
     * 医生主动发送随访计划到多个患者
     *
     * @param sendPlanToPatientListParamDTO
     * @return
     */
    @Override
    public Boolean doctorSendToPatientListByPlan(SendPlanToPatientListParamDTO sendPlanToPatientListParamDTO) {
        if (sendPlanToPatientListParamDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyTaskRpc.doctorSendToPatientListByPlan(sendPlanToPatientListParamDTO);
    }

    /**
     * 医生主动发送某种东西(量表、问诊表、患教文章)到一个患者
     *
     * @param sendToPatientParamDTO
     * @return
     */
    @Override
    public Boolean doctorSendToPatientDirect(SendThingToPatientParamDTO sendToPatientParamDTO) {
        if (sendToPatientParamDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyTaskRpc.doctorSendToPatientDirect(sendToPatientParamDTO);
    }

    /**
     * 医生主动发送某种东西(量表、问诊表、患教文章)到多个患者
     *
     * @param sendToPatientListParamDTO
     * @return
     */
    @Override
    public Boolean doctorSendToPatientListDirect(SendThingToPatientListParamDTO sendToPatientListParamDTO) {
        if (sendToPatientListParamDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return surveyTaskRpc.doctorSendToPatientListDirect(sendToPatientListParamDTO);
    }

    /**
     * 通过toolId获取量表内容,含题
     *
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    @Override
    public SurveyScaleInfoDTO getDoctorReadScaleDetail(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO) {
        if(doctorSurveyToolsQueryDTO == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorSurveyToolForAppRpc.getDoctorReadScaleDetail(doctorSurveyToolsQueryDTO);
    }

    /**
     * 通过工具id获取文章方法
     *
     * @param toolId
     * @param userPin
     * @return
     */
    @Override
    public CmpArticleDTO getCmpArticleById(Long toolId, String userPin) {
        if(toolId == null){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        return doctorArticleDetailForAppRpc.getCmpArticleById(toolId, userPin);
    }
}

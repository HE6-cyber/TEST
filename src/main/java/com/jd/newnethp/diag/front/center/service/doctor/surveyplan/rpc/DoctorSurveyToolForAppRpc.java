package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.nethp.survey.plan.center.export.tool.dto.SurveyPlanToolDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.query.DoctorSurveyToolsQueryDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleInfoDTO;

/**
 * @author xuheng21
 * @Description: 医生端-查询量表/问诊表/患教/提醒列表/信息 加入移除收藏
 * @date 2019-11-21 11:04
 */
public interface DoctorSurveyToolForAppRpc {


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
     * @param doctorSurveyToolsQueryDTO
     * @return
     */
    SurveyScaleInfoDTO getDoctorReadScaleDetail(DoctorSurveyToolsQueryDTO doctorSurveyToolsQueryDTO);
}

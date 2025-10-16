package com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc;


import com.jd.nethp.survey.plan.center.export.dto.SurveyDetailDTO;

/**
 * @author xuheng21
 * @Description: 随访计划-患者端-根据任务组id和患者id查询任务列表
 * https://cf.jd.com/pages/viewpage.action?pageId=233479531
 * @date 2019-11-22 11:04
 */
public interface PatientSurveyTaskInProgressRpc {

    /**
     * 根据任务组id和患者id查询任务列表
     * @param taskGroupId
     * @return
     */
    SurveyDetailDTO queryInProgressDetailByTaskGroupIdAndPatientPin(Long taskGroupId, String patientPin);


}

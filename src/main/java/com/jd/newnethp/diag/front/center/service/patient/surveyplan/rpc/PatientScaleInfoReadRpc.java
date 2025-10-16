package com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc;


import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleIntroduceDTO;

/**
 * @author xuheng21
 * @Description: 随访计划-医患端-查询量表/问诊表/患教文章内容信息
 * https://cf.jd.com/pages/viewpage.action?pageId=233481365
 * @date 2019-11-22 11:04
 */
public interface PatientScaleInfoReadRpc {

    /**
     * 通过toolId获取量表简介信息，不含题
     *
     * @param toolId
     * @return
     */
    SurveyScaleIntroduceDTO getPatientScaleIntroduceByToolId(Long toolId);

}

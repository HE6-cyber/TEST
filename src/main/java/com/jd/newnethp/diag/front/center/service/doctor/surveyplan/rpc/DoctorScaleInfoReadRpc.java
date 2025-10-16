package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc;


import com.jd.nethp.survey.plan.center.export.tool.dto.query.SurveyToolsQueryDTO;
import com.jd.nethp.survey.plan.center.export.tool.dto.scale.SurveyScaleInfoDTO;

/**
 * @author xuheng21
 * @Description: 随访计划-医患端-查询量表/问诊表/患教文章内容信息
 * https://cf.jd.com/pages/viewpage.action?pageId=233481365
 * @date 2019-11-22 11:04
 */
public interface DoctorScaleInfoReadRpc {

    /**
     * 通过toolId获取量表内容,含题
     *
     * @param queryDTO
     * @return
     */
    SurveyScaleInfoDTO getDoctorReadScaleDetailByToolId(SurveyToolsQueryDTO queryDTO);

}

package com.jd.newnethp.diag.front.center.service.patient.surveyplan.rpc;


import com.jd.nethp.survey.plan.center.export.tool.dto.scale.UserAnswerSurveyDTO;

/**
 * @author xuheng21
 * @Description: 随访计划-患者端-答题结果查询接口
 * https://cf.jd.com/pages/viewpage.action?pageId=234412477
 * @date 2019-11-22 11:04
 */
public interface PatientScaleAnswerResultReadRpc {

    /**
     * 患者查询最终答卷
     *
     * @param toolId
     * @param ticketId
     * @param userPin
     * @return
     */
    UserAnswerSurveyDTO queryScaleAnswerForUser(Long toolId, Long ticketId, String userPin);

}

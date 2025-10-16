package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc;


import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.nethp.survey.plan.center.export.dto.PlanTemplateSimpleDTO;
import com.jd.nethp.survey.plan.center.export.dto.SurveyPlanTemplateDTO;
import com.jd.nethp.survey.plan.center.export.dto.query.SurveyPlanTemplateAppQueryDTO;

/**
 * @author xuheng21
 * @Description: 随访计划
 * https://cf.jd.com/pages/viewpage.action?pageId=233478626
 * @date 2019-11-21 11:04
 */
public interface SurveyPlanTemplateAppRpc {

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
     * 模板id查询
     *
     * @param templateId 模板id
     * @param doctorPin 医生pin
     * @return 返回
     */
    SurveyPlanTemplateDTO getPlanByTemplateId(Long templateId, String doctorPin);


}

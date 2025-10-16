package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc;


import com.jd.nethp.survey.plan.center.export.dto.*;

/**
 * @author xuheng21
 * @Description: 医生端-医生向患者发送随访计划接口
 * https://cf.jd.com/pages/viewpage.action?pageId=231051755
 * @date 2019-11-22 11:04
 */
public interface SurveyTaskRpc {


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


}

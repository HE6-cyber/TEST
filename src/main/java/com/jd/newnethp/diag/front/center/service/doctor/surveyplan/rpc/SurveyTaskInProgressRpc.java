package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc;


import com.jd.nethp.survey.plan.center.export.dto.SurveyDetailDTO;
import com.jd.nethp.survey.plan.center.export.dto.SurveyTaskInProgressDTO;

import java.util.List;

/**
 * @author xuheng21
 * @Description: 随访计划-医生端-医生进行中的随访计划接口
 * https://cf.jd.com/pages/viewpage.action?pageId=233479531
 * @date 2019-11-22 11:04
 */
public interface SurveyTaskInProgressRpc {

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


}

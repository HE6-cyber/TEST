package com.jd.newnethp.diag.front.center.service.patient.personalcente;

import com.jd.newnethp.diag.front.center.export.dto.SurveyTaskDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.PersonalCenterDto;
import com.jd.newnethp.diag.patient.center.export.core.dto.PersonalCenterParam;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskGroupPageQueryParam;

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2021/8/22 22:27
 */
public interface PersonalCenteService {

    /**
     * 获取患者pin、头像url、待支付数量、待接诊数量、问诊中数量、处方数量
     * @param param
     * @param pageSource
     * @return
     */
    PersonalCenterDto getMyInfoFont(PersonalCenterParam param,String pageSource);

    /**
     * 个人中心-工具与服务-康复指导（随访计划）
     * 根据userPin查询用户下所有患者的、免费+付费的、各种状态的随访计划列表
     * 返回数据需包含随访计划id、名称、患者姓名、随访计划周期、随访计划状态、医生id、任务完成进度等数据；
     * 需支持全量获取、按照随访状态获取、按照患者pid获取列表；
     * 服务反馈地址查询接口；
     */
    List<SurveyTaskDTO> getSurveyPlanList(SurveyTaskGroupPageQueryParam param);

}

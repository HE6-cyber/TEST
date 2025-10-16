package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc;


import com.jd.nethp.survey.plan.center.export.dto.WhiteListResultDTO;

/**
 * @author xuheng21
 * @Description: 随访计划-医生端-查询是否支持科室接口
 * https://cf.jd.com/pages/viewpage.action?pageId=233989241
 * @date 2019-11-22 11:04
 */
public interface DoctorDepartmentWhiteListRpc {


    /**
     * 查询科室是否在科室白名单中（随访计划、量表、问诊表专用）
     * @param firstDepartmentId
     * @param secondDepartmentId
     * @return
     */
    WhiteListResultDTO queryIsInWhilteList(Long firstDepartmentId, Long secondDepartmentId);


    /**
     * 查询科室是否在科室白名单中（随访计划、量表、问诊表专用）
     * @param firstDepartmentId
     * @param secondDepartmentId
     * @return
     */
    WhiteListResultDTO queryIsInWhiteList(Long firstDepartmentId, Long secondDepartmentId,String doctorPin);

}

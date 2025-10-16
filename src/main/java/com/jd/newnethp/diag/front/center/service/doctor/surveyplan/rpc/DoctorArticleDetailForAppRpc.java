package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc;

import com.jd.nethp.survey.plan.center.export.tool.dto.CmpArticleDTO;

/**
 * @author xuheng21
 * @Description: 患者端-查询量表/问诊表/患教文章内容信息
 * https://cf.jd.com/pages/viewpage.action?pageId=233481365
 * @date 2019-11-21 11:04
 */
public interface DoctorArticleDetailForAppRpc {

    /**
     * 通过工具id获取文章方法
     * @param toolId
     * @param userPin
     * @return
     */
    CmpArticleDTO getCmpArticleById(Long toolId, String userPin);
}

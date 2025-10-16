package com.jd.newnethp.diag.front.center.service.rpc.jdsurvey;

/**
 * 获取京东问卷
 * author zhangshaodi
 *
 * @date 2022/7/14 21:05
 */
public interface SurveyOpenApiServiceRpc {
    /**
     * 获取问卷链接
     * @param surveyType
     * @param source
     * @return
     */
    String getAutoSurveyInfo(String surveyType,String source);
}

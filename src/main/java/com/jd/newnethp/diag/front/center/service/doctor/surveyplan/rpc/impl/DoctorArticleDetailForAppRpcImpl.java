package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.survey.plan.center.export.tool.app.ArticleDetailForAppExportService;
import com.jd.nethp.survey.plan.center.export.tool.dto.CmpArticleDTO;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.DoctorArticleDetailForAppRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class DoctorArticleDetailForAppRpcImpl implements DoctorArticleDetailForAppRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 患者端-查询量表/问诊表/患教文章内容信息
     * https://cf.jd.com/pages/viewpage.action?pageId=233481365
     */
    @Autowired
    private ArticleDetailForAppExportService articleDetailForAppExportService;

    /**
     * 通过工具id获取文章方法
     *
     * @param toolId
     * @param userPin
     * @return
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.CommonSurveyToolDetailForAppRpcImpl.getCmpArticleById", mState = {JProEnum.TP, JProEnum.FunctionError})
    public CmpArticleDTO getCmpArticleById(Long toolId, String userPin) {
        logger.info("CommonSurveyToolDetailForAppRpcImpl-->getCmpArticleById before rcp call| userPin={},toolId={}", userPin,toolId);
        CmpArticleDTO result = null;
        if (toolId == null){
            return result;
        }
        JsfResult<CmpArticleDTO> jsfResult = articleDetailForAppExportService.getCmpArticleById(toolId, userPin);
        logger.info("CommonSurveyToolDetailForAppRpcImpl-->getCmpArticleById after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null){
            result = jsfResult.getData();
        }
        return result;
    }
}

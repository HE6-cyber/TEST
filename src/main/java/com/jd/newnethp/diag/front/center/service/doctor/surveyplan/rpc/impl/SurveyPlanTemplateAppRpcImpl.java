package com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.impl;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.survey.plan.center.export.app.SurveyPlanTemplateAppExportService;
import com.jd.nethp.survey.plan.center.export.dto.PlanTemplateSimpleDTO;
import com.jd.nethp.survey.plan.center.export.dto.SurveyPlanTemplateDTO;
import com.jd.nethp.survey.plan.center.export.dto.query.SurveyPlanTemplateAppQueryDTO;
import com.jd.newnethp.diag.front.center.service.doctor.surveyplan.rpc.SurveyPlanTemplateAppRpc;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class SurveyPlanTemplateAppRpcImpl implements SurveyPlanTemplateAppRpc {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 根据模板id查询随访计划模板
     */
    @Autowired
    private SurveyPlanTemplateAppExportService surveyPlanTemplateAppExportService;


    /**
     * 搜索关键词
     *
     * @param queryDTO 查询条件
     * @return 返回名字和模板id
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyPlanTemplateAppRpcImpl.searchKeyword", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Pagination<PlanTemplateSimpleDTO> searchKeyword(SurveyPlanTemplateAppQueryDTO queryDTO) {
        logger.info("SurveyPlanTemplateAppRpcImpl-->searchKeyword before rcp call| queryDTO={}", JsonUtil.toJSONString(queryDTO));
        Pagination<PlanTemplateSimpleDTO> result = null;
        if (queryDTO == null) {
            return result;
        }
        JsfResult<Pagination<PlanTemplateSimpleDTO>> jsfResult = surveyPlanTemplateAppExportService.searchKeyword(queryDTO);
        logger.info("SurveyPlanTemplateAppRpcImpl-->searchKeyword after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 将模板保存到我的
     *
     * @param templateId 模板id
     * @param doctorPin  医生pin
     * @return 返回
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyPlanTemplateAppRpcImpl.copyToMyPlan", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean copyToMyPlan(Long templateId, String doctorPin) {
        logger.info("SurveyPlanTemplateAppRpcImpl-->copyToMyPlan before rcp call| templateId={},templateId={}", templateId, doctorPin);
        Boolean result = Boolean.FALSE;
        if (templateId == null || StringUtil.isEmpty(doctorPin)) {
            return result;
        }
        JsfResult<Boolean> jsfResult = surveyPlanTemplateAppExportService.copyToMyPlan(templateId, doctorPin);
        logger.info("SurveyPlanTemplateAppRpcImpl-->copyToMyPlan after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 从我的里面移除
     *
     * @param templateId 模板id
     * @param doctorPin  医生pin
     * @return 返回
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyPlanTemplateAppRpcImpl.removePlan", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Boolean removePlan(Long templateId, String doctorPin) {
        logger.info("SurveyPlanTemplateAppRpcImpl-->removePlan before rcp call| templateId={},templateId={}", templateId, doctorPin);
        Boolean result = Boolean.FALSE;
        if (templateId == null || StringUtil.isEmpty(doctorPin)) {
            return result;
        }
        JsfResult<Boolean> jsfResult = surveyPlanTemplateAppExportService.removePlan(templateId, doctorPin);
        logger.info("SurveyPlanTemplateAppRpcImpl-->removePlan after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }

    /**
     * 模板id查询
     *
     * @param templateId 模板id
     * @param doctorPin  医生pin
     * @return 返回
     */
    @Override
    @JProfiler(jKey = "newnethp-diag-front-center.SurveyPlanTemplateAppRpcImpl.getPlanByTemplateId", mState = {JProEnum.TP, JProEnum.FunctionError})
    public SurveyPlanTemplateDTO getPlanByTemplateId(Long templateId, String doctorPin) {
        logger.info("SurveyPlanTemplateAppRpcImpl-->getPlanByTemplateId before rcp call| templateId={},doctorPin={}", templateId, doctorPin);
        SurveyPlanTemplateDTO result = null;
        if (templateId == null || StringUtil.isEmpty(doctorPin)) {
            return result;
        }
        JsfResult<SurveyPlanTemplateDTO> jsfResult = surveyPlanTemplateAppExportService.getPlanByTemplateId(templateId, doctorPin);
        logger.info("SurveyPlanTemplateAppRpcImpl-->getPlanByTemplateId after rcp call| result={}", JsonUtil.toJSONString(jsfResult));
        if (jsfResult != null && BusinessErrorCode.SUCCESS.getCode().equals(jsfResult.getCode()) && jsfResult.getData() != null) {
            result = jsfResult.getData();
        }
        return result;
    }
}

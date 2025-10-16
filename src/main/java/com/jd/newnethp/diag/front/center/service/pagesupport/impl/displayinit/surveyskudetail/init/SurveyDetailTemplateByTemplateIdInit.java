package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.init;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateQueryByTemplateIdParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 根据模版id查询随访模板
 *
 * @author wufeifan5
 * @date 2022-09-21 14:58
 */
@Slf4j
@Service("surveyDetailTemplateByTemplateIdInit")
public class SurveyDetailTemplateByTemplateIdInit implements PageDisplayInitData {

    @Autowired
    public SurveyPlanRpcService surveyPlanRpcService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        log.info("SurveyDetailTemplateByTemplateIdInit#initData -> start");
        Map<String, Object> paramMap = pageDisplayContext.getContextParam();
        Integer entryMode = Integer.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE).toString());
        //entryMode=4（用户权益随访模版场景）需要查询随访模版组装服务介绍详情，其他场景不需要
        if (!SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(entryMode)) {
            log.info("SurveyDetailTemplateByTemplateIdInit#initData -> entryMode is not templateId, return");
            return;
        }
        TemplateQueryByTemplateIdParam templateQueryByTemplateIdParam = new TemplateQueryByTemplateIdParam();
        templateQueryByTemplateIdParam.setTemplateId(Long.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_TEMPLATEID).toString()));
        SurveyTemplateDTO surveyTemplateDTO = surveyPlanRpcService.queryTemplateByTemplateId(templateQueryByTemplateIdParam);
        if (surveyTemplateDTO == null) {
            log.error("SurveyDetailTemplateByTemplateIdInit#initData -> 模板随访信息获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TEMPLATE_NULL);
        }
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE, surveyTemplateDTO);
        log.info("SurveyDetailTemplateByTemplateIdInit#initData -> end surveyTemplate:{}", JsonUtil.toJSONString(surveyTemplateDTO));
    }

}
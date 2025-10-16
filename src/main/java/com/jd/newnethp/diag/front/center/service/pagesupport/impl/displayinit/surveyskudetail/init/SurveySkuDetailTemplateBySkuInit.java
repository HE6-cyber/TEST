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
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateQueryBySkuIdParam;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 根据skuId查询随访模板
 *
 * @author wufeifan5
 * @date 2022-09-21 14:58
 */
@Slf4j
@Service("surveySkuDetailTemplateBySkuInit")
public class SurveySkuDetailTemplateBySkuInit implements PageDisplayInitData {

    @Autowired
    public SurveyPlanRpcService surveyPlanRpcService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        log.info("SurveySkuDetailTemplateBySkuInit#initData -> start");
        Map<String, Object> paramMap = pageDisplayContext.getContextParam();
        Integer entryMode = Integer.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE).toString());
        if (!SurveyDataTypeEnum.SKU.getCode().equals(entryMode)) {
            log.info("SurveySkuDetailTemplateBySkuInit#initData -> entryMode is not sku, return");
            return;
        }
        TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
        templateQueryBySkuIdParam.setSkuId(Long.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_SKUID).toString()));
        SurveyTemplateDTO surveyTemplateDTO = surveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam);
        if (surveyTemplateDTO == null) {
            log.error("SurveySkuDetailTemplateBySkuInit#initData -> 模板随访信息获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TEMPLATE_NULL);
        }
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE, surveyTemplateDTO);
        log.info("SurveySkuDetailTemplateBySkuInit#initData -> end surveyTemplate:{}", JsonUtil.toJSONString(surveyTemplateDTO));
    }

}
package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.TemplateSkuDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SortedTemplatePaySkuDTO;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 构建spu数据
 *
 * @author wufeifan5
 * @date 2022-09-22 22:11
 */
@Slf4j
@Service("servicePlan")
public class SurveySkuDetailServicePlanDataBuilder extends SurveySkuDetailModeDataBuilder {

    @Override
    public JSONObject buildModeData(Map paramMap, JSONObject servicePlan) {
        log.info("SurveySkuDetailServicePlanDataBuilder#buildModeData -> start");
        List<SortedTemplatePaySkuDTO> templatePaySkus = (List<SortedTemplatePaySkuDTO>) paramMap.get(SurveyPlanSkuConstants.KEYWORD_TEMPLATE_PAY_SKU);
        // 构建spu数据
        servicePlan.put(SurveyPlanSkuConstants.KEYWORD_TITLE, String.format(servicePlan.getString(SurveyPlanSkuConstants.KEYWORD_TITLE), templatePaySkus.size()));
        List<TemplateSkuDTO> templateSkus = new ArrayList<>();
        TemplateSkuDTO templateSku = null;
        Boolean matched = Boolean.FALSE;
        JSONObject skuConfig = servicePlan.getJSONObject(SurveyPlanSkuConstants.KEYWORD_CHILDREN);
        UserBeneficialDTO haveSurveyBeneficial = (UserBeneficialDTO)paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_BENEFICIAL);
        String beneficialSkuId = (String) paramMap.get(SurveyPlanSkuConstants.KEYWORD_BENEFICIAL_SKUID);
        Integer businessScene = servicePlan.getInteger(SurveyPlanSkuConstants.KEYWORD_BUSINESS_SCENE);
        Integer beneficialBusinessScene = servicePlan.getInteger(SurveyPlanSkuConstants.KEYWORD_BENEFICIAL_BUSINESS_SCENE);
        for (SortedTemplatePaySkuDTO paySku : templatePaySkus){
            templateSku = new TemplateSkuDTO();
            BeanUtil.copyProperties(paySku, templateSku);
            Integer itemCount = paySku.getItemCount() + (Objects.equals(paySku.getSurveySummaryStatus(), 1) ? 1 : 0);
            templateSku.setDesc(String.format(skuConfig.getString(SurveyPlanSkuConstants.KEYWORD_DESC), paySku.getTaskDays(), itemCount));
            templateSkus.add(templateSku);
            // 权益的sku是否匹配
            templateSku.setBusinessScene(businessScene);
            if(Objects.nonNull(haveSurveyBeneficial) && Objects.equals(String.valueOf(templateSku.getSkuId()),beneficialSkuId)){
                templateSku.setBusinessScene(beneficialBusinessScene);
                templateSku.setPriceStatus(1);
            }
            if (!templateSku.getSelected()) {
                continue;
            }
            matched = paySku.getMatched();
        }
        servicePlan.put(SurveyPlanSkuConstants.KEYWORD_MATCHED, matched);
        servicePlan.put(SurveyPlanSkuConstants.KEYWORD_CHILDREN, templateSkus);
        log.info("SurveySkuDetailServicePlanDataBuilder#buildModeData -> result:{}", JsonUtil.toJSONString(servicePlan));
        return servicePlan;
    }

}
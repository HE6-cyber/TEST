package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.init;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuParam;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 随访模板sku初始化
 *
 * @author wufeifan5
 * @date 2022-09-21 15:17
 */
@Slf4j
@Service("surveySkuDetailTemplateSkuInit")
public class SurveySkuDetailTemplateSkuInit implements PageDisplayInitData {

    @Autowired
    public SurveyPlanRpcService surveyPlanRpcService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        log.info("SurveySkuDetailTemplateSkuInit#initData -> start");
        Map<String, Object> paramMap = pageDisplayContext.getContextParam();
        //entryMode=4-权益随访模版模式下无sku,不需要组装sku信息-b端合作博瑞二期添加
        if (SurveyPlanSkuConstants.SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE))) {
            return;
        }
        SurveyPlanTemplateSkuParam surveyPlanTemplateSkuParam = new SurveyPlanTemplateSkuParam();
        surveyPlanTemplateSkuParam.setTenantId(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_TENANTID) ? (String) paramMap.get(SurveyPlanSkuConstants.KEYWORD_TENANTID) : "JD8888");
        surveyPlanTemplateSkuParam.setDocPin((String) paramMap.get(SurveyPlanSkuConstants.KEYWORD_DOCTOR_PIN));
        surveyPlanTemplateSkuParam.setTemplateId(Long.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_TEMPLATEID).toString()));
        SurveyPlanTemplateSkuDTO templateSku = surveyPlanRpcService.getTemplateSku(surveyPlanTemplateSkuParam);
        if (Objects.isNull(templateSku)) {
            log.info("SurveySkuDetailTemplateSkuInit#initData -> 单个查询随访计划sku服务失败");
            return;
        }
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_TEMPLATE_SKU, templateSku);
        log.info("SurveySkuDetailTemplateSkuInit#initData -> end templateSku:{}", JsonUtil.toJSONString(templateSku));
    }

}
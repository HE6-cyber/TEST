package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.init;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDateGroupDTO;
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateItemQueryParam;

import java.util.Arrays;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 随访商详页-模板项
 *
 * @author wufeifan5
 * @date 2022-09-21 15:48
 */
@Slf4j
@Service("surveySkuDetailTemplateItemInit")
public class SurveySkuDetailTemplateItemInit implements PageDisplayInitData {

    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        log.info("SurveySkuDetailTemplateItemInit#initData -> start");
        Map<String, Object> paramMap = pageDisplayContext.getContextParam();
        Integer entryMode = (Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE);
        //entryMode=1（sku数据）及entryMode=4（权益随访模版数据）需要组装随访任务信息，其他场景不需要
        if (!SurveyDataTypeEnum.SKU.getCode().equals(entryMode) && !SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(entryMode)) {
            log.info("SurveySkuDetailTemplateItemInit#initData -> entryMode is not sku, return");
            return;
        }
        TemplateItemQueryParam param = new TemplateItemQueryParam();
        param.setTenantType(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_TENANTID) ? (String) paramMap.get(SurveyPlanSkuConstants.KEYWORD_TENANTID) : "JD8888");
        param.setBusinessLine(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_BUSINESS_LINE) ? Integer.parseInt(paramMap.get(SurveyPlanSkuConstants.KEYWORD_BUSINESS_LINE).toString()) : 1);
        param.setTemplateId(Long.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_TEMPLATEID).toString()));
        param.setPageNo(paramMap.containsKey("pageNo") ? (Integer) paramMap.get("pageNo") : 1);
        param.setPageSize(paramMap.containsKey("pageSize") ? (Integer) paramMap.get("pageSize") : 3);
        //只查询患者任务
        param.setSendToKindPeople(1);
        Pagination<SurveyTemplateDateGroupDTO> surveyTemplateDateGroupDTOPagination = surveyPlanRpcService.queryTemplateItem(param);
        if (surveyTemplateDateGroupDTOPagination == null || CollectionUtils.isEmpty(surveyTemplateDateGroupDTOPagination.getData())) {
            log.error("SurveySkuDetailTemplateItemInit#initData -> 模板随访明细信息获取失败");
//            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TEMPLATE_DETAIL_NULL);
            return;
        }
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE_DATA_GROUP, surveyTemplateDateGroupDTOPagination);
        log.info("SurveySkuDetailTemplateItemInit#initData -> end surveyTemplateDataGroup:{}", JsonUtil.toJSONString(surveyTemplateDateGroupDTOPagination));
    }

}
package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.init;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskGroupQueryParam;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 随访商详页-任务组数据初始化
 *
 * @author wufeifan5
 * @date 2022-09-21 15:11
 */
@Slf4j
@Service("surveySkuDetailTaskGroupInit")
public class SurveySkuDetailTaskGroupInit implements PageDisplayInitData {

    @Autowired
    public SurveyPlanRpcService surveyPlanRpcService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        log.info("SurveySkuDetailTaskGroupInit#initData -> start");
        Map<String, Object> paramMap = pageDisplayContext.getContextParam();
        Integer entryMode = (Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE);
        if (!SurveyDataTypeEnum.TASK_GROUP.getCode().equals(entryMode)) {
            log.info("SurveySkuDetailTaskGroupInit#initData -> entryMode is not task-group, return");
            return;
        }
        SurveyTaskGroupQueryParam surveyTaskGroupQueryParam = new SurveyTaskGroupQueryParam();
        surveyTaskGroupQueryParam.setTaskGroupId(Long.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_TASK_GROUP_ID).toString()));
        surveyTaskGroupQueryParam.setTenantType(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_TENANTID) ? (String) paramMap.get(SurveyPlanSkuConstants.KEYWORD_TENANTID) : "JD8888");
        surveyTaskGroupQueryParam.setUserPin(pageDisplayContext.getUserPin());
        surveyTaskGroupQueryParam.setBusinessLine(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_BUSINESS_LINE) ? Integer.parseInt(paramMap.get(SurveyPlanSkuConstants.KEYWORD_BUSINESS_LINE).toString()) : 1);
        SurveyTaskGroupDTO surveyTaskGroupDTO = surveyPlanRpcService.queryTaskGroup(surveyTaskGroupQueryParam);
        if (surveyTaskGroupDTO == null) {
            log.error("SurveySkuDetailTaskGroupInit#initData -> 任务随访信息获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TASK_NULL);
        }
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_TEMPLATEID, surveyTaskGroupDTO.getTemplatePlanId());
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TASK_GROUP, surveyTaskGroupDTO);
        log.info("SurveySkuDetailTaskGroupInit#initData -> end templateId:{}", surveyTaskGroupDTO.getTemplatePlanId());
        log.info("SurveySkuDetailTaskGroupInit#initData -> end surveyTaskGroup:{}", JsonUtil.toJSONString(surveyTaskGroupDTO));
    }

}
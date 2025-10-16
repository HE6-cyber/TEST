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
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskDateGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskDateGroupPageQueryParam;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 请填写类的描述
 *
 * @author wufeifan5
 * @date 2022-09-21 16:01
 */
@Slf4j
@Service("surveySkuDetailTaskDateGroupInit")
public class SurveySkuDetailTaskDateGroupInit implements PageDisplayInitData {

    /**
     * 随访SKU化一期rpc接口集合
     */
    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        log.info("SurveySkuDetailTaskDateGroupInit#initData -> start");
        Map<String, Object> paramMap = pageDisplayContext.getContextParam();
        Integer entryMode = (Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE);
        if (!SurveyDataTypeEnum.TASK_GROUP.getCode().equals(entryMode)) {
            log.info("SurveySkuDetailTaskDateGroupInit#initData -> entryMode is not task-group, return");
            return;
        }
        SurveyTaskDateGroupPageQueryParam param = new SurveyTaskDateGroupPageQueryParam();
        param.setTaskGroupId(Long.valueOf(paramMap.get(SurveyPlanSkuConstants.KEYWORD_TASK_GROUP_ID).toString()));
        param.setTenantType(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_TENANTID) ? (String) paramMap.get(SurveyPlanSkuConstants.KEYWORD_TENANTID) : "JD8888");
        param.setUserPin(pageDisplayContext.getUserPin());
        param.setBusinessLine(paramMap.containsKey(SurveyPlanSkuConstants.KEYWORD_BUSINESS_LINE) ? Integer.parseInt(paramMap.get(SurveyPlanSkuConstants.KEYWORD_BUSINESS_LINE).toString()) : 1);
        param.setPageNo(paramMap.containsKey("pageNo") ? (Integer) paramMap.get("pageNo") : 1);
        param.setPageSize(paramMap.containsKey("pageSize") ? (Integer) paramMap.get("pageSize") : 3);
        //只查询患者任务
        param.setSendToKindPeople(1L);
        Pagination<SurveyTaskDateGroupDTO> surveyTaskDateGroupDTOPagination = surveyPlanRpcService.queryTaskDateGroupByPage(param);
        if (surveyTaskDateGroupDTOPagination == null || CollectionUtils.isEmpty(surveyTaskDateGroupDTOPagination.getData())) {
            log.error("SurveySkuDetailTaskDateGroupInit#initData -> 任务随访明细信息获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_TASK_DETAIL_NULL);
        }
        paramMap.put(SurveyPlanSkuConstants.KEYWORD_SURVEY_TASK_DATA_GROUP, surveyTaskDateGroupDTOPagination);
        log.info("SurveySkuDetailTaskDateGroupInit#initData -> end surveyTaskDataGroup:{}", JsonUtil.toJSONString(surveyTaskDateGroupDTOPagination));
    }

}
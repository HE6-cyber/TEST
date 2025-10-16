package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.SurveyTaskGroupPageQueryParam;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 进行中的服务
 * @author zhangkai317
 * @Date 2022年05月08日
 */
@Component("pageDisplaySurveyDoingServicesInit")
public class PageDisplaySurveyDoingServicesInit implements PageDisplayInitData {

    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        Long doctorId = pageDisplayContext.find("doctorId", Long.class);
        String tenantType = pageDisplayContext.find("tenantType", String.class);

        try{
            SurveyTaskGroupPageQueryParam surveyTaskGroupPageQueryParam = new SurveyTaskGroupPageQueryParam();
            surveyTaskGroupPageQueryParam.setPageNo(1);
            surveyTaskGroupPageQueryParam.setPageSize(30);
//            surveyTaskGroupPageQueryParam.setTaskGroupStatus(Sets.newHashSet(1,2));
            surveyTaskGroupPageQueryParam.setTaskPhaseStatus(1);
            surveyTaskGroupPageQueryParam.setDoctorId(doctorId);
            surveyTaskGroupPageQueryParam.setUserPin(pageDisplayContext.getUserPin());
            surveyTaskGroupPageQueryParam.setBusinessLine(1);
            surveyTaskGroupPageQueryParam.setFreeType(2);
            surveyTaskGroupPageQueryParam.setTenantType(StringUtil.isBlank(tenantType) ? "JD8888":tenantType);
            Pagination<SurveyTaskGroupDTO> surveyTaskGroupDTOPagination = surveyPlanRpcService.queryTaskGroupByPage(surveyTaskGroupPageQueryParam);
            if (Objects.nonNull(surveyTaskGroupDTOPagination) && CollectionUtil.isNotEmpty(surveyTaskGroupDTOPagination.getData())){
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_DOING_SERVICES_COUNT,surveyTaskGroupDTOPagination.getTotalCount());
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_SURVEY_DOING_SERVICES,surveyTaskGroupDTOPagination.getData());
            }
        }catch (Exception e){
            logger.info("PageDisplaySurveyDoingServicesInit-->initData-->queryTaskGroupByPage,error",e);
        }
    }
}


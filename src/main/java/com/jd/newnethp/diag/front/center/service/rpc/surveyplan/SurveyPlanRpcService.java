package com.jd.newnethp.diag.front.center.service.rpc.surveyplan;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.newnethp.survey.plan.client.service.task.dto.*;
import com.jd.newnethp.survey.plan.client.service.task.param.*;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDateGroupDTO;
import com.jd.newnethp.survey.plan.client.service.template.param.*;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SortedTemplatePaySkuDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyPlanTemplateSkuParam;

import com.jd.newnethp.survey.plan.client.service.templatesku.dto.SurveyTemplateSkuDiseaseDTO;
import com.jd.newnethp.survey.plan.client.service.templatesku.param.SortedPaySkusParam;
import java.util.List;

/**
 * 随访sku化一期接口
 * @author chenweixu3
 * @date 2022/4/27 8:42 PM
 **/
public interface SurveyPlanRpcService {

    /**
     * 单个查询随访计划sku服务
     * @param surveyPlanTemplateSkuParam
     * @return
     */
    SurveyPlanTemplateSkuDTO getTemplateSku(SurveyPlanTemplateSkuParam surveyPlanTemplateSkuParam);

    /**
     * 批量查询其他随访计划sku服务
     * @param surveyPlanTemplateSkuParam
     * @return
     */
    List<SurveyPlanTemplateSkuDTO> getOtherTemplateSkus(SurveyPlanTemplateSkuParam surveyPlanTemplateSkuParam);

    /**
     * 通过skuId查询随访模板（任务持续天数）
     * @param templateQueryBySkuIdParam
     * @return
     */
    SurveyTemplateDTO queryTemplateBySkuId(TemplateQueryBySkuIdParam templateQueryBySkuIdParam);

    /**
     * 通过templateId查询随访模板（任务持续天数）
     * @param templateQueryByTemplateIdParam
     * @return
     */
    SurveyTemplateDTO queryTemplateByTemplateId(TemplateQueryByTemplateIdParam templateQueryByTemplateIdParam);


    /**
     * 查询随访模板信息
     * @param templateQueryParam
     * @return
     */
    SurveyTemplateDTO queryTemplate(TemplateQueryParam templateQueryParam);

    /**
     * 查询随访模板项信息,按天分页 按照时间groupBy
     * @param templateItemQueryParam
     * @return
     */
    Pagination<SurveyTemplateDateGroupDTO> queryTemplateItem(TemplateItemQueryParam templateItemQueryParam);

    /**
     * 查询任务组信息
     * @param surveyPlanTemplateSkuParam
     * @return
     */
    SurveyTaskGroupDTO queryTaskGroup(SurveyTaskGroupQueryParam surveyPlanTemplateSkuParam);

    /**
     * 根据taskGroupId查询taskDateGroup 不包含 任务项及奖励列表
     * @param surveyTaskDateGroupQueryParam
     * @return
     */
    List<SurveyTaskDateGroupDTO> queryTaskDateGroup(SurveyTaskDateGroupQueryParam surveyTaskDateGroupQueryParam);

    /**
     * 根据taskGroupId、groupLevel查询taskItem
     */
    List<SurveyTaskItemDTO> queryTaskItem(SurveyTaskItemQueryParam param);

    /**
     * 分页查询 任务日期组taskDateGroup信息 包含 任务项及奖励列表
     * @param surveyTaskDateGroupPageQueryParam
     * @return
     */
    Pagination<SurveyTaskDateGroupDTO> queryTaskDateGroupByPage(SurveyTaskDateGroupPageQueryParam surveyTaskDateGroupPageQueryParam);

    /**
     * 分页查询任务组信息
     */
    Pagination<SurveyTaskGroupDTO> queryTaskGroupByPage(SurveyTaskGroupPageQueryParam param);

    /**
     * 领取随访奖励
     * @param param
     * @return
     */
    List<SurveyTaskRewardDTO> receiveTaskItemReward(ReceiveTaskItemRewardParam param);

    /**
     * 查询进行中的随访数量
     * @param param
     * @return
     */
    Integer queryInProgressSkuTaskCount(InProgressSkuTaskCountQueryParam param);

    /**
     * 查询可购随访服务
     * @param param
     * @return
     */
    Pagination<SurveyTemplateDTO> querySkuTemplateByPage(SkuTemplatePageQueryParam param);


    /**
     * 通过 来源订单id 查询任务组信息
     * @param param
     * @return
     */
    SurveyTaskGroupDTO queryTaskGroupBySourceOrderId(SurveyTaskGroupQueryParam param);

    /**
     * 获取排序后的医生付费随访服务列表
     * @param param
     * @return
     */
    List<SortedTemplatePaySkuDTO> getSortedTemplatePaySkus(SortedPaySkusParam param);

    /**
     * 获取医生随访sku疾病信息
     *
     * @param usageScenario RPC接口在前台的使用场景，主要用来监控前台使用该接口的流量分布，在使用该接口的时候请传你使用的场景字符串
     * @param param 查询接口入参
     * @return 随访sku疾病信息
     */
    List<SurveyTemplateSkuDiseaseDTO> querySurveySkuDiseaseInfo(String usageScenario, SurveyPlanTemplateSkuParam param);

    /**
     * 查进行中的随访
     * @param param
     * @return
     */
    List<QueryDoctorPatientSurveyInfoDTO> queryDoctorPatientSurveyInfo(QueryDoctorPatientSurveyInfoParam param);
}

package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.ServiceDetail;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.ServiceDetailElement;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.ServiceDetailResDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskDateGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDateGroupDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateItemDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.TemplateItemRewardDTO;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 构建随访服务预览数据
 *
 * @author wufeifan5
 * @date 2022-09-22 18:48
 */
@Slf4j
@Service("servicePreview")
public class SurveySkuDetailServicePreviewDataBuilder extends SurveySkuDetailModeDataBuilder{

    @Override
    public ServiceDetailResDTO buildModeData(Map paramMap, JSONObject config) {
        log.info("SurveySkuDetailServicePreviewDataBuilder#buildModeData -> start");
        if (Objects.isNull(config)) {
            log.error("SurveySkuDetailServicePreviewDataBuilder#buildModeData -> ducc静态数据获取失败");
            throw new BusinessException(AppBusinessErrorCode.SURVEY_PURCHASE_SKU_DUCC_NULL);
        }
        // 1. 返回数据
        ServiceDetailResDTO serviceDetailResDTO = new ServiceDetailResDTO();
        serviceDetailResDTO.setTitle(config.getString(SurveyPlanSkuConstants.KEYWORD_TITLE));
        Pagination<ServiceDetail> serviceDetailsPageNation = null;
        Integer entryMode = (Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE);
        if (SurveyDataTypeEnum.SKU.getCode().equals(entryMode)) {
            serviceDetailResDTO.setPattern(1);
            serviceDetailsPageNation = buildServiceDetailByTemplateItem(paramMap, config);
        } else if (SurveyDataTypeEnum.TASK_GROUP.getCode().equals(entryMode)) {
            serviceDetailResDTO.setPattern(2);
            serviceDetailsPageNation = buildServiceDetailByTaskGroup(paramMap, config);
        } else if (SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(entryMode)) {
            serviceDetailResDTO.setPattern(1);
            serviceDetailsPageNation = buildServiceDetailByTemplateItem(paramMap, config);
        }
        serviceDetailResDTO.setServiceDetailsPageNation(serviceDetailsPageNation);
        log.info("SurveySkuDetailServicePreviewDataBuilder#buildModeData -> result:{}", JsonUtil.toJSONString(serviceDetailResDTO));
        return serviceDetailResDTO;
    }

    private Pagination<ServiceDetail> buildServiceDetailByTemplateItem(Map paramMap, JSONObject config) {
        Pagination<SurveyTemplateDateGroupDTO> surveyTemplateDateGroupDTOPagination = (Pagination<SurveyTemplateDateGroupDTO>) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE_DATA_GROUP);
        Pagination<ServiceDetail> serviceDetailsPageNation = new Pagination<>();
        List<ServiceDetail> serviceDetails = new ArrayList<>();
        serviceDetailsPageNation.setPageNo(surveyTemplateDateGroupDTOPagination.getPageNo());
        serviceDetailsPageNation.setPageSize(surveyTemplateDateGroupDTOPagination.getPageSize());
        serviceDetailsPageNation.setTotalCount(surveyTemplateDateGroupDTOPagination.getTotalCount());
        serviceDetailsPageNation.setData(serviceDetails);
        if (CollectionUtils.isEmpty(surveyTemplateDateGroupDTOPagination.getData())) {
            return serviceDetailsPageNation;
        }
        ServiceDetail serviceDetail = null;
        List<SurveyTemplateItemDTO> templateItemDTOS = null;
        ServiceDetailElement serviceDetailElement = null;
        List<TemplateItemRewardDTO> templateItemRewardDTOS = null;
        List<ServiceDetailElement> serviceDetailElements = null;
        String itemKey = null;
        String finalAwardWords = null;
        JSONObject awardConf = config.getJSONObject(SurveyPlanSkuConstants.KEYWORD_REWARD_CONFIG);
        StringBuilder sb = new StringBuilder();
        for (SurveyTemplateDateGroupDTO surveyTemplate : surveyTemplateDateGroupDTOPagination.getData()) {
            serviceDetail = new ServiceDetail();
            serviceDetailElements = new ArrayList<>();
            if (surveyTemplate.getGroupLevel() == 0) {
                serviceDetail.setSubTitle("重要");
            } else {
                if (StringUtil.isNotEmpty(surveyTemplate.getDateGroupNodeName())) {
                    serviceDetail.setSubTitle(surveyTemplate.getDateGroupNodeName());
                } else {
                    serviceDetail.setSubTitle("第" + surveyTemplate.getGroupName());
                }
            }
            serviceDetail.setSendToKindPeople(surveyTemplate.getSendToKindPeople());
            templateItemDTOS = surveyTemplate.getTemplateItems();
            for (SurveyTemplateItemDTO item : templateItemDTOS) {
                // 将给医生的任务翻译成电话回访666
                if (item.getSendToKindPeople() == 2) {
                    item.setItemType(666);
                }
                if (Objects.isNull(item.getToolSecondType())) {
                    itemKey = SurveyPlanSkuConstants.PRX_TASK + item.getItemType();
                } else {
                    itemKey = SurveyPlanSkuConstants.PRX_TASK + item.getItemType() + "_" + item.getToolSecondType();
                }
                if (!config.containsKey(itemKey)) {
                    continue;
                }
                // 获取任务配置
                serviceDetailElement = JsonUtil.parseObject(config.getString(itemKey), ServiceDetailElement.class);
                if (StringUtils.isEmpty(item.getItemTypeNameForPatient())) {
                    serviceDetailElement.setItemTitle(String.format(serviceDetailElement.getItemTitle(), StringUtils.isEmpty(item.getItemName()) ? "" : item.getItemName()));
                } else {
                    if (item.getItemType().equals(SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode())) {
                        serviceDetailElement.setItemTitle(item.getItemTypeNameForPatient());
                    } else {
                        serviceDetailElement.setItemTitle(item.getItemTypeNameForPatient() + "：" + item.getItemName());
                    }
                }
                serviceDetailElements.add(serviceDetailElement);
                // 获取奖励，配置奖励信息
                templateItemRewardDTOS = item.getRewards();
                if (CollectionUtils.isEmpty(templateItemRewardDTOS) || Objects.isNull(awardConf)) {
                    serviceDetailElement.setItemAwardDesc("");
                    continue;
                }
                for (TemplateItemRewardDTO reward : templateItemRewardDTOS) {
                    if (!awardConf.containsKey(SurveyPlanSkuConstants.PRX_REWARD + reward.getRewardType())) {
                        continue;
                    }
                    sb.append(String.format(awardConf.getString(SurveyPlanSkuConstants.PRX_REWARD + reward.getRewardType()), reward.getRewardCount())).append("、");
                }
                finalAwardWords = sb.toString();
                sb.setLength(0);
                if (finalAwardWords.endsWith("、")) {
                    finalAwardWords = finalAwardWords.substring(0, finalAwardWords.length() - 1);
                }
                serviceDetailElement.setItemAward(finalAwardWords);
            }
            serviceDetail.setServiceDetailElements(serviceDetailElements);
            serviceDetails.add(serviceDetail);
        }
        return serviceDetailsPageNation;
    }

    private Pagination<ServiceDetail> buildServiceDetailByTaskGroup(Map paramMap, JSONObject config) {
        Pagination<SurveyTaskDateGroupDTO> surveyTaskDateGroupDTOPagination = (Pagination<SurveyTaskDateGroupDTO>) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TASK_DATA_GROUP);
        Pagination<ServiceDetail> serviceDetailsPageNation = new Pagination<>();
        List<ServiceDetail> serviceDetails = new ArrayList<>();
        serviceDetailsPageNation.setPageNo(surveyTaskDateGroupDTOPagination.getPageNo());
        serviceDetailsPageNation.setPageSize(surveyTaskDateGroupDTOPagination.getPageSize());
        serviceDetailsPageNation.setTotalCount(surveyTaskDateGroupDTOPagination.getTotalCount());
        serviceDetailsPageNation.setData(serviceDetails);
        if (CollectionUtils.isEmpty(surveyTaskDateGroupDTOPagination.getData())) {
            return serviceDetailsPageNation;
        }
        ServiceDetail serviceDetail = null;
        List<SurveyTaskItemDTO> surveyTaskItems = null;
        ServiceDetailElement serviceDetailElement = null;
        List<SurveyTaskRewardDTO> surveyTaskRewards = null;
        List<ServiceDetailElement> serviceDetailElements = null;
        String itemKey = null;
        String finalAwardWords = null;
        JSONObject awardConf = config.getJSONObject(SurveyPlanSkuConstants.KEYWORD_REWARD_CONFIG);
        StringBuilder sb = new StringBuilder();
        for (SurveyTaskDateGroupDTO surveyTaskDateGroup : surveyTaskDateGroupDTOPagination.getData()){
            if (Objects.equals(surveyTaskDateGroup.getSendToKindPeople(), 2L)) {
                continue;
            }
            serviceDetail = new ServiceDetail();
            serviceDetailElements = new ArrayList<>();
            if (surveyTaskDateGroup.getGroupLevel() == 0) {
                serviceDetail.setSubTitle("重要");
            } else {
                serviceDetail.setSubTitle(surveyTaskDateGroup.getDateGroupName());
            }
            serviceDetail.setSendToKindPeople(surveyTaskDateGroup.getSendToKindPeople());
            surveyTaskItems = surveyTaskDateGroup.getTaskItems();
            for (SurveyTaskItemDTO item : surveyTaskItems) {
                // 将给医生的任务翻译成电话回访666
                if (item.getSendToKindPeople() == 2) {
                    item.setItemType(666);
                }
                if (Objects.isNull(item.getToolSecondType())) {
                    itemKey = SurveyPlanSkuConstants.PRX_TASK + item.getItemType();
                } else {
                    itemKey = SurveyPlanSkuConstants.PRX_TASK + item.getItemType() + "_" + item.getToolSecondType();
                }
                if (!config.containsKey(itemKey)) {
                    continue;
                }
                // 获取任务配置
                serviceDetailElement = JsonUtil.parseObject(config.getString(itemKey), ServiceDetailElement.class);
                // 设置项目名称，如果任务总返回项目类型，使用返回的类型
                if (StringUtils.isEmpty(item.getItemTypeNameForPatient())) {
                    serviceDetailElement.setItemTitle(String.format(serviceDetailElement.getItemTitle(), StringUtils.isEmpty(item.getItemName()) ? "" : item.getItemName()));
                } else {
                    if (item.getItemType().equals(SurveyPlanSkuConstants.TemplateItemTypeEnum.REMIND.getCode())) {
                        serviceDetailElement.setItemTitle(item.getItemTypeNameForPatient());
                    } else {
                        serviceDetailElement.setItemTitle(item.getItemTypeNameForPatient() + "：" + item.getItemName());
                    }
                }
                serviceDetailElements.add(serviceDetailElement);
                // 获取奖励，配置奖励信息
                surveyTaskRewards = item.getTaskRewards();
                if (CollectionUtils.isEmpty(surveyTaskRewards) || Objects.isNull(awardConf)) {
                    serviceDetailElement.setItemAwardDesc("");
                    continue;
                }
                for (SurveyTaskRewardDTO reward : surveyTaskRewards) {
                    if (!awardConf.containsKey(SurveyPlanSkuConstants.PRX_REWARD + reward.getRewardType())) {
                        continue;
                    }
                    sb.append(String.format(awardConf.getString(SurveyPlanSkuConstants.PRX_REWARD + reward.getRewardType()),reward.getRewardCount())).append("、");
                }
                finalAwardWords = sb.toString();
                sb.setLength(0);
                if (finalAwardWords.endsWith("、")) {
                    finalAwardWords = finalAwardWords.substring(0, finalAwardWords.length() - 1);
                }
                serviceDetailElement.setItemAward(finalAwardWords);
            }
            serviceDetail.setServiceDetailElements(serviceDetailElements);
            serviceDetails.add(serviceDetail);
        }
        return serviceDetailsPageNation;
    }

}
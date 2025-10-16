package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.survey.plan.center.export.enums.ToolTypeEnum;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.ServiceContentElement;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemTypeCountDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardTypeCountDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateItemTypeCountDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateRewardTypeCountDTO;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.jd.newnethp.survey.plan.client.service.template.dto.TemplateItemRewardDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 构建底部数据
 *
 * @author wufeifan5
 * @date 2022-09-21 18:40
 */
@Slf4j
@Service("serviceBottom")
public class SurveySkuDetailServiceBottomDataBuilder extends SurveySkuDetailModeDataBuilder {

    @Override
    public JSONObject buildModeData(Map paramMap, JSONObject config) {
        log.info("SurveySkuDetailServiceBottomDataBuilder#buildModeData -> start");
        // 构建奖励数据
        buildRewardBottomData(paramMap, config);
        log.info("SurveySkuDetailServiceBottomDataBuilder#buildModeData -> result:{}", JsonUtil.toJSONString(config));
        return config;
    }

    private void buildRewardBottomData(Map paramMap, JSONObject config) {
        Integer entryMode = (Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE);
        if (SurveyDataTypeEnum.SKU.getCode().equals(entryMode)) {
            buildRewardBottomDataByTemplate(paramMap, config);
        } else if (SurveyDataTypeEnum.TASK_GROUP.getCode().equals(entryMode)) {
            buildRewardBottomDataByTaskGroup(paramMap, config);
        }
    }
    private JSONObject buildRewardBottomDataByTemplate(Map<String, Object> paramMap, JSONObject rewardBottomConfig) {
        SurveyTemplateDTO surveyTemplateDTO = (SurveyTemplateDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE);
        JSONObject healthBenefits = rewardBottomConfig.getJSONObject(SurveyPlanSkuConstants.KEYWORD_HEALTH_BENEFITS);
        if (Objects.nonNull(healthBenefits)) {
            // 旧配置，不存在配置内容，取任务奖励进行渲染
            if (healthBenefits.getJSONArray(SurveyPlanSkuConstants.KEYWORD_REWARDS).size() < 1) {
                // 如果没有奖励，移除奖励模块
                if (CollectionUtils.isEmpty(surveyTemplateDTO.getRewardCounts())) {
                    rewardBottomConfig.remove(SurveyPlanSkuConstants.KEYWORD_HEALTH_BENEFITS);
                    return rewardBottomConfig;
                }
                List<String> rewards = new ArrayList<>();
                for (SurveyTemplateRewardTypeCountDTO rewardTypeCount : surveyTemplateDTO.getRewardCounts()) {
                    rewards.add(rewardTypeCount.getRewardName() + "x" + rewardTypeCount.getRewardCount());
                }
                healthBenefits.put(SurveyPlanSkuConstants.KEYWORD_REWARDS, rewards);
            } else {
                // 标题
                int itemPhaseTotalCount = 0;
                List<SurveyTemplateItemTypeCountDTO> itemCounts = surveyTemplateDTO.getItemCounts();
                if (!CollectionUtils.isEmpty(itemCounts)) {
                    for (SurveyTemplateItemTypeCountDTO item : itemCounts) {
                        if (!Objects.equals(item.getItemType(), ToolTypeEnum.SUREY.getCode())) {
                            itemPhaseTotalCount += item.getUserTypeCount() + item.getDoctorTypeCount();
                        }
                    }
                }
                if (Objects.equals(1, surveyTemplateDTO.getSurveySummaryStatus())) {
                    itemPhaseTotalCount += 1;
                }
                String title = String.format(healthBenefits.getString(SurveyPlanSkuConstants.KEYWORD_TITLE), surveyTemplateDTO.getTaskDays());
                healthBenefits.put(SurveyPlanSkuConstants.KEYWORD_TITLE, title);
                // 奖励
                List<ServiceContentElement> elementList = JsonUtil.parseArray(healthBenefits.getString(SurveyPlanSkuConstants.KEYWORD_REWARDS), ServiceContentElement.class);
                int finalItemPhaseTotalCount = itemPhaseTotalCount;
                elementList.forEach(serviceContentElement -> {
                    if (serviceContentElement.getType().equals(SurveyPlanSkuConstants.KEYWORD_GUIDE_COUNT)){
                        serviceContentElement.setCount(finalItemPhaseTotalCount);
                    } else if (serviceContentElement.getType().equals(SurveyPlanSkuConstants.KEYWORD_COMMUNICATE_PROJECT)){
                        int communicateCount = 0;
                        if (!CollectionUtils.isEmpty(surveyTemplateDTO.getTemplateRewards())) {
                            communicateCount = surveyTemplateDTO.getTemplateRewards()
                                    .stream()
                                    .filter(templateItemRewardDTO -> templateItemRewardDTO.getRewardType()
                                            .equals(SurveyPlanSkuConstants.RewardTypeEnum.PACKAGE.getCode()))
                                    .mapToInt(TemplateItemRewardDTO::getRewardCount)
                                    .sum();
                        }
                        serviceContentElement.setCount(communicateCount);
                    }
                });
                List<String> rewards = new ArrayList<>();
                elementList.forEach(serviceContentElement -> {
                    if (serviceContentElement.getCount() > 0) {
                        rewards.add(serviceContentElement.getItem() + serviceContentElement.getCount() + serviceContentElement.getUnit());
                    }
                });
                healthBenefits.put(SurveyPlanSkuConstants.KEYWORD_REWARDS, rewards);
            }
        }
        return rewardBottomConfig;
    }

    private JSONObject buildRewardBottomDataByTaskGroup(Map<String, Object> paramMap, JSONObject rewardBottomConfig) {
        SurveyTaskGroupDTO surveyTaskGroup = (SurveyTaskGroupDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TASK_GROUP);
        JSONObject healthBenefits = rewardBottomConfig.getJSONObject(SurveyPlanSkuConstants.KEYWORD_HEALTH_BENEFITS);
        if (Objects.nonNull(healthBenefits)){
            // 旧配置，不存在配置内容，取任务奖励进行渲染
            if (healthBenefits.getJSONArray(SurveyPlanSkuConstants.KEYWORD_REWARDS).size() < 1) {
                // 查询是否有奖励
                if (CollectionUtils.isEmpty(surveyTaskGroup.getRewardCounts())) {
                    rewardBottomConfig.remove(SurveyPlanSkuConstants.KEYWORD_HEALTH_BENEFITS);
                    return rewardBottomConfig;
                }
                List<String> rewards = new ArrayList<>();
                for (SurveyTaskRewardTypeCountDTO rewardTypeCount : surveyTaskGroup.getRewardCounts()) {
                    rewards.add(rewardTypeCount.getRewardName() + "x" + rewardTypeCount.getRewardCount());
                }
                healthBenefits.put(SurveyPlanSkuConstants.KEYWORD_REWARDS, rewards);
            } else {
                // 标题
                int itemPhaseTotalCount = 0;
                List<SurveyTaskItemTypeCountDTO> itemCounts = surveyTaskGroup.getItemCounts();
                if (!CollectionUtils.isEmpty(itemCounts)) {
                    for (SurveyTaskItemTypeCountDTO item : itemCounts) {
                        if (!Objects.equals(item.getItemType(), ToolTypeEnum.SUREY.getCode())) {
                            itemPhaseTotalCount += item.getUserTypeCount() + item.getDoctorTypeCount();
                        }
                    }
                }
                if (Objects.equals(1, surveyTaskGroup.getSurveySummaryStatus())) {
                    itemPhaseTotalCount += 1;
                }
                String title = String.format(healthBenefits.getString(SurveyPlanSkuConstants.KEYWORD_TITLE), surveyTaskGroup.getTaskDays());
                healthBenefits.put(SurveyPlanSkuConstants.KEYWORD_TITLE, title);
                // 奖励
                List<ServiceContentElement> elementList = JsonUtil.parseArray(healthBenefits.getString(SurveyPlanSkuConstants.KEYWORD_REWARDS), ServiceContentElement.class);
                int finalItemPhaseTotalCount = itemPhaseTotalCount;
                elementList.forEach(serviceContentElement -> {
                    if (serviceContentElement.getType().equals(SurveyPlanSkuConstants.KEYWORD_GUIDE_COUNT)){
                        serviceContentElement.setCount(finalItemPhaseTotalCount);
                    } else if (serviceContentElement.getType().equals(SurveyPlanSkuConstants.KEYWORD_COMMUNICATE_PROJECT)){
                        int communicateCount = 0;
                        if (!CollectionUtils.isEmpty(surveyTaskGroup.getTaskRewards())) {
                            communicateCount = surveyTaskGroup.getTaskRewards()
                                    .stream()
                                    .filter(templateItemRewardDTO -> templateItemRewardDTO.getRewardType()
                                            .equals(SurveyPlanSkuConstants.RewardTypeEnum.PACKAGE.getCode()))
                                    .mapToInt(SurveyTaskRewardDTO::getRewardCount)
                                    .sum();
                        }
                        serviceContentElement.setCount(communicateCount);
                    }
                });
                List<String> rewards = new ArrayList<>();
                elementList.forEach(serviceContentElement -> {
                    if (serviceContentElement.getCount() > 0) {
                        rewards.add(serviceContentElement.getItem() + serviceContentElement.getCount() + serviceContentElement.getUnit());
                    }
                });
                healthBenefits.put(SurveyPlanSkuConstants.KEYWORD_REWARDS, rewards);
            }
        }
        return rewardBottomConfig;
    }

}
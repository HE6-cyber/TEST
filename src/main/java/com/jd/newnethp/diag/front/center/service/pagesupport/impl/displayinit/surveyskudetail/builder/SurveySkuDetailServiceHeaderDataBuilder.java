package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.survey.plan.center.export.enums.ToolTypeEnum;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.TemplateItemTypeEnum;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.ServiceContentElement;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemTypeCountDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardTypeCountDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateItemTypeCountDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateRewardTypeCountDTO;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.jd.newnethp.survey.plan.client.service.template.dto.TemplateItemRewardDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 请填写类的描述
 *
 * @author wufeifan5
 * @date 2022-09-22 21:55
 */
@Slf4j
@Service("serviceHeader")
public class SurveySkuDetailServiceHeaderDataBuilder extends SurveySkuDetailModeDataBuilder{

    @Override
    public ServiceContentElement buildModeData(Map paramMap, JSONObject config) {
        log.info("SurveySkuDetailServiceHeaderDataBuilder#buildModeData -> start");
        ServiceContentElement serviceHeader = null;
        Integer entryMode = (Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE);
        if (SurveyDataTypeEnum.SKU.getCode().equals(entryMode)) {
            // 根据template 构建头部数据
            serviceHeader = buildServiceHeaderByTemplate(paramMap, config);
        } else if (SurveyDataTypeEnum.TASK_GROUP.getCode().equals(entryMode)) {
            // 根据taskGroup构建头部数据
            serviceHeader = buildServiceHeaderByTaskGroup(paramMap, config);
        }
        log.info("SurveySkuDetailServiceHeaderDataBuilder#buildModeData -> result:{}", JsonUtil.toJSONString(serviceHeader));
        return serviceHeader;
    }

    /**
     * 根据taskGroup构建头部数据
     * @param paramMap
     * @param config
     * @return
     */
    private ServiceContentElement buildServiceHeaderByTaskGroup(Map paramMap, JSONObject config) {
        SurveyTaskGroupDTO surveyTaskGroup = (SurveyTaskGroupDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TASK_GROUP);
        ServiceContentElement element = new ServiceContentElement();
        List<ServiceContentElement> children = new ArrayList<>();
        element.setChildren(children);
        // 如果有头部运营图，直接返回，否则构建头部数据
        if (!org.apache.commons.lang.StringUtils.isEmpty(surveyTaskGroup.getHeaderImgUrl())) {
            element.setImg(surveyTaskGroup.getHeaderImgUrl());
            return element;
        }
        List<ServiceContentElement> elementConfig = JsonUtil.parseArray(config.getString(SurveyPlanSkuConstants.KEYWORD_CHILDREN), ServiceContentElement.class);
        Map<String, Object> headerDataMap = new HashMap<>();
        // 设置任务周期天数
        headerDataMap.put(SurveyPlanSkuConstants.KEYWORD_RECURE_PLAN, surveyTaskGroup.getTaskDays());
        //设置项目总数
        headerDataMap.put(SurveyPlanSkuConstants.KEYWORD_PLAN_PROJECT, surveyTaskGroup.getItemCount());
        if (!CollectionUtils.isEmpty(surveyTaskGroup.getRewardCounts())) {
            for (SurveyTaskRewardTypeCountDTO taskRewardTypeCount : surveyTaskGroup.getRewardCounts()) {
                if (taskRewardTypeCount.getPatientRewardCount() != null && taskRewardTypeCount.getPatientRewardCount() == 0) {
                    continue;
                }
                headerDataMap.put(SurveyPlanSkuConstants.PRX_REWARD + taskRewardTypeCount.getRewardType(), taskRewardTypeCount.getPatientRewardCount() != null ? taskRewardTypeCount.getPatientRewardCount() : taskRewardTypeCount.getRewardCount());
            }
        }
        // 设置与医生沟通轮次
        int communicateCount = 0;
        if (!CollectionUtils.isEmpty(surveyTaskGroup.getTaskRewards())){
            communicateCount = surveyTaskGroup.getTaskRewards()
                    .stream()
                    .filter(surveyTaskRewardDTO -> surveyTaskRewardDTO.getRewardType()
                            .equals(SurveyPlanSkuConstants.RewardTypeEnum.PACKAGE.getCode()))
                    .mapToInt(SurveyTaskRewardDTO::getRewardCount)
                    .sum();
        }
        headerDataMap.put(SurveyPlanSkuConstants.KEYWORD_COMMUNICATE_PROJECT, communicateCount);
        // 设置医生康复引导次数
        int count = 0;
        List<SurveyTaskItemTypeCountDTO> itemCounts = surveyTaskGroup.getItemCounts();
        if (!CollectionUtils.isEmpty(itemCounts)) {
            for (SurveyTaskItemTypeCountDTO item : itemCounts) {
                if (!Objects.equals(item.getItemType(), ToolTypeEnum.SUREY.getCode())) {
                    count += item.getUserTypeCount() + item.getDoctorTypeCount();
                }
            }
        }
        if (Objects.equals(1, surveyTaskGroup.getSurveySummaryStatus())) {
            count += 1;
        }
        headerDataMap.put(SurveyPlanSkuConstants.KEYWORD_GUIDE_COUNT, count);
        // 构建头部数据
        buildServiceHeaderData(headerDataMap, children, elementConfig);
        return element;
    }

    /**
     * 根据template 构建头部数据
     * @param paramMap
     * @param config
     * @return
     */
    private ServiceContentElement buildServiceHeaderByTemplate(Map paramMap, JSONObject config) {
        SurveyTemplateDTO surveyTemplateDTO = (SurveyTemplateDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE);
        ServiceContentElement element = new ServiceContentElement();
        List<ServiceContentElement> children = new ArrayList<>();
        element.setChildren(children);
        if (!StringUtils.isEmpty(surveyTemplateDTO.getHeaderImgUrl())) {
            element.setImg(surveyTemplateDTO.getHeaderImgUrl());
            return element;
        }
        List<ServiceContentElement> elementConfig = JsonUtil.parseArray(config.getString(SurveyPlanSkuConstants.KEYWORD_CHILDREN), ServiceContentElement.class);
        Map<String,Object> headerDataMap = new HashMap<>();
        // 设置任务周期天数
        headerDataMap.put(SurveyPlanSkuConstants.KEYWORD_RECURE_PLAN, surveyTemplateDTO.getTaskDays());
        // 设置项目总数
        Integer typeCount = surveyTemplateDTO.getItemCounts()
                .stream()
                .filter(itemCountDTO -> !itemCountDTO.getItemType().equals(TemplateItemTypeEnum.DOCTOR_TASK.getCode()))
                .mapToInt(SurveyTemplateItemTypeCountDTO::getTypeCount)
                .sum();
        headerDataMap.put(SurveyPlanSkuConstants.KEYWORD_PLAN_PROJECT, typeCount);
        if (!CollectionUtils.isEmpty(surveyTemplateDTO.getRewardCounts())) {
            for (SurveyTemplateRewardTypeCountDTO templateRewardTypeCount : surveyTemplateDTO.getRewardCounts()) {
                if (templateRewardTypeCount.getPatientRewardCount() != null && templateRewardTypeCount.getPatientRewardCount() == 0) {
                    continue;
                }
                headerDataMap.put(SurveyPlanSkuConstants.PRX_REWARD + templateRewardTypeCount.getRewardType(), templateRewardTypeCount.getPatientRewardCount() != null ? templateRewardTypeCount.getPatientRewardCount() : templateRewardTypeCount.getRewardCount());
            }
        }
        // 设置与医生沟通轮次
        int communicateCount = 0;
        if (!CollectionUtils.isEmpty(surveyTemplateDTO.getTemplateRewards())) {
            communicateCount = surveyTemplateDTO.getTemplateRewards()
                    .stream()
                    .filter(templateItemRewardDTO -> templateItemRewardDTO.getRewardType()
                            .equals(SurveyPlanSkuConstants.RewardTypeEnum.PACKAGE.getCode()))
                    .mapToInt(TemplateItemRewardDTO::getRewardCount)
                    .sum();
        }
        headerDataMap.put(SurveyPlanSkuConstants.KEYWORD_COMMUNICATE_PROJECT, communicateCount);
        // 设置医生康复引导次数
        int count = 0;
        List<SurveyTemplateItemTypeCountDTO> itemCounts = surveyTemplateDTO.getItemCounts();
        if (!CollectionUtils.isEmpty(itemCounts)) {
            for (SurveyTemplateItemTypeCountDTO item : itemCounts) {
                if (!Objects.equals(item.getItemType(), ToolTypeEnum.SUREY.getCode())) {
                    count += item.getUserTypeCount() + item.getDoctorTypeCount();
                }
            }
        }
        if (Objects.equals(1, surveyTemplateDTO.getSurveySummaryStatus())) {
            count += 1;
        }
        headerDataMap.put(SurveyPlanSkuConstants.KEYWORD_GUIDE_COUNT, count);
        // 构建头部数据
        buildServiceHeaderData(headerDataMap, children, elementConfig);
        return element;
    }

    /**
     * 构建头部数据
     * @param headerDataMap
     * @param children
     * @param elementConfig
     */
    private void buildServiceHeaderData(Map<String, Object> headerDataMap, List<ServiceContentElement> children, List<ServiceContentElement> elementConfig) {
        for (ServiceContentElement elementItem : elementConfig) {
            if (SurveyPlanSkuConstants.KEYWORD_GUIDEPLAN.equals(elementItem.getType())) {
                elementItem.setItem(String.format(elementItem.getItem(), headerDataMap.get(SurveyPlanSkuConstants.KEYWORD_RECURE_PLAN)));
            }
            doBuildHeaderData(headerDataMap, elementItem);
            if (!CollectionUtils.isEmpty(elementItem.getChildren())) {
                children.add(elementItem);
            }
        }
    }

    /**
     * 根据头部类型构建数据
     * @param headerDataMap
     * @param elementItem
     */
    private void doBuildHeaderData(Map<String, Object> headerDataMap, ServiceContentElement elementItem) {
        if (CollectionUtils.isEmpty(elementItem.getChildren())) {
            return;
        }
        Iterator<ServiceContentElement> iterator = elementItem.getChildren().iterator();
        while (iterator.hasNext()) {
            ServiceContentElement item = iterator.next();
            Object replaced = headerDataMap.get(item.getType());
            if (item.getType().equals(SurveyPlanSkuConstants.KEYWORD_COMMUNICATE_PROJECT)){
                Integer communicateCount = (Integer) replaced;
                if (communicateCount == 0){
                    iterator.remove();
                }
            }
            if (Objects.isNull(replaced)) {
                iterator.remove();
            } else {
                if (SurveyPlanSkuConstants.KEYWORD_GUIDEPLAN.equals(elementItem.getType())) {
                    item.setCount(Integer.valueOf(replaced.toString()));
                } else if (SurveyPlanSkuConstants.KEYWORD_FINISH_REWORD.equals(elementItem.getType())) {
                    item.setItem(String.format(item.getItem(),replaced));
                } else {
                    iterator.remove();
                }
            }
        }
        // 排序
        if (!CollectionUtils.isEmpty(elementItem.getChildren())) {
            elementItem.getChildren().sort(Comparator.comparing(ServiceContentElement::getSort));
        }
    }

}
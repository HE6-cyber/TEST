package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.surveyskudetail.builder;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.survey.plan.center.export.enums.ToolTypeEnum;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.RewardTypeEnum;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.SurveyDataTypeEnum;
import com.jd.newnethp.diag.front.center.common.constants.SurveyPlanSkuConstants.TemplateItemTypeEnum;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.ServiceContentElement;
import com.jd.newnethp.diag.front.center.export.patient.surveyplan.dto.ServiceContentResDTO;
import com.jd.newnethp.diag.front.center.service.commonlist.util.contentreplacement.ContentReplaceUtil;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskGroupDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemTypeCountDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskRewardTypeCountDTO;
import com.jd.newnethp.survey.plan.client.service.template.dto.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

/**
 * 构建服务内容
 *
 * @author wufeifan5
 * @date 2022-09-21 17:37
 */
@Slf4j
@Service("serviceIntroduction")
public class SurveySkuDetailServiceIntroductionDataBuilder extends SurveySkuDetailModeDataBuilder {

    @Override
    public ServiceContentResDTO buildModeData(Map paramMap, JSONObject config) {
        log.info("SurveySkuDetailServiceIntroductionDataBuilder#buildModeData -> start");
        Integer entryMode = (Integer) paramMap.get(SurveyPlanSkuConstants.KEYWORD_ENTRY_MODE);
        List<ServiceContentElement> serviceContentElements = new ArrayList<>();
        if (SurveyDataTypeEnum.SKU.getCode().equals(entryMode) || SurveyDataTypeEnum.BENEFICIAL_AND_TEMPLATE.getCode().equals(entryMode)) {
            serviceContentElements = buildServiceIntroductionByTemplate(paramMap, config);
        } else if (SurveyDataTypeEnum.TASK_GROUP.getCode().equals(entryMode)) {
            serviceContentElements = buildServiceIntroductionByTaskGroup(paramMap, config);
        }
        ServiceContentResDTO serviceContentResDTO = new ServiceContentResDTO();
        serviceContentResDTO.setTitle(config.getString(SurveyPlanSkuConstants.KEYWORD_TITLE));
        serviceContentResDTO.setServiceContentItems(serviceContentElements);
        log.info("SurveySkuDetailServiceIntroductionDataBuilder#buildModeData -> result:{}", JsonUtil.toJSONString(serviceContentResDTO));
        return serviceContentResDTO;
    }

    /**
     * 根据template 构建随访内容
     * buildModeData > buildServiceIntroductionByTemplate
     */
    private List<ServiceContentElement> buildServiceIntroductionByTemplate(Map paramMap, JSONObject config) {
        SurveyTemplateDTO surveyTemplateDTO = (SurveyTemplateDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TEMPLATE);
        // 获取填充数据
        Map<String, Object> fillDataMap = buildFillDataBySurveyTemplate(surveyTemplateDTO);
        // 构建内容元素
        List<ServiceContentElement> serviceContentElements = buildServiceContentElements(fillDataMap, config);
        // 排序
        elementSort(serviceContentElements);
        return serviceContentElements;
    }

    /**
     * 根据template 获取填充数据
     * buildModeData > buildServiceIntroductionByTemplate > buildFillDataBySurveyTemplate
     */
    private Map<String, Object> buildFillDataBySurveyTemplate(SurveyTemplateDTO surveyTemplateDTO) {
        Map<String, Object> fillDataMap = new HashMap<>();
        int itemCount = 0;
        if (!CollectionUtils.isEmpty(surveyTemplateDTO.getItemCounts())) {
            // 统计任务总数 排除重复医生任务数 itemType = 5
            itemCount = surveyTemplateDTO.getItemCounts()
                    .stream()
                    .filter(itemCountDto -> !itemCountDto.getItemType().equals(5))
                    .mapToInt(SurveyTemplateItemTypeCountDTO::getTypeCount)
                    .sum();
        }
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_TYPE_COUNT, itemCount);
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_ITEM_TYPE_COUNT, surveyTemplateItemCountDTOCoverTo(surveyTemplateDTO.getItemCounts()));
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_REWARD_TYPE_COUNT, surveyTemplateRewardTypeCountDTOCoverTo(surveyTemplateDTO.getRewardCounts()));
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_TASK_DAYS, surveyTemplateDTO.getTaskDays());
        if (!CollectionUtils.isEmpty(surveyTemplateDTO.getContentSlotImages())) {
            fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_CONTENT_SLOT_IMAGES, surveyTemplateDTO.getContentSlotImages());
        }
        // 设置医生主动康复指导次数（用户任务数+随访小结）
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
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_GUIDE_COUNT, count);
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
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_COMMUNICATE_PROJECT, communicateCount);
        // 设置随访小结状态
        fillDataMap.put(SurveyPlanSkuConstants.SURVEY_SUMMARY_STATUS, surveyTemplateDTO.getSurveySummaryStatus());
        return fillDataMap;
    }

    /**
     * 数据转换
     * buildModeData > buildServiceIntroductionByTemplate > buildFillDataBySurveyTemplate > surveyTemplateItemCountDTOCoverTo
     */
    private List<ItemTypeCount> surveyTemplateItemCountDTOCoverTo(List<SurveyTemplateItemTypeCountDTO> itemCounts) {
        if (CollectionUtils.isEmpty(itemCounts)) {
            return null;
        }
        List<ItemTypeCount> list = new ArrayList<>();
        ItemTypeCount itemTypeCount = null;
        for (SurveyTemplateItemTypeCountDTO dto : itemCounts) {
            itemTypeCount = new ItemTypeCount();
            BeanUtil.copyProperties(dto, itemTypeCount);
            list.add(itemTypeCount);
        }
        return list;
    }

    /**
     * 数据转换
     * buildModeData > buildServiceIntroductionByTemplate > buildFillDataBySurveyTemplate > surveyTemplateRewardTypeCountDTOCoverTo
     */
    private Object surveyTemplateRewardTypeCountDTOCoverTo(List<SurveyTemplateRewardTypeCountDTO> rewardCounts) {
        if (CollectionUtils.isEmpty(rewardCounts)) {
            return null;
        }
        List<RewardTypeCount> list = new ArrayList<>();
        RewardTypeCount rewardTypeCount = null;
        for (SurveyTemplateRewardTypeCountDTO dto : rewardCounts) {
            rewardTypeCount = new RewardTypeCount();
            BeanUtil.copyProperties(dto, rewardTypeCount);
            list.add(rewardTypeCount);
        }
        return list;
    }

    /**
     * 根据taskGroup 构建随访内容
     * buildModeData > buildServiceIntroductionByTaskGroup
     */
    private List<ServiceContentElement> buildServiceIntroductionByTaskGroup(Map paramMap, JSONObject config) {
        SurveyTaskGroupDTO surveyTaskGroupDTO = (SurveyTaskGroupDTO) paramMap.get(SurveyPlanSkuConstants.KEYWORD_SURVEY_TASK_GROUP);
        // 获取填充数据
        Map<String, Object> fileDataMap = buildFillDataMapByTaskGroup(surveyTaskGroupDTO);
        // 构建内容元素
        List<ServiceContentElement> serviceContentElements = buildServiceContentElements(fileDataMap, config);
        // 排序
        elementSort(serviceContentElements);
        return serviceContentElements;
    }

    /**
     * 根据taskGroup 获取填充数据
     * buildModeData > buildServiceIntroductionByTaskGroup > buildFillDataMapByTaskGroup
     */
    private Map<String, Object> buildFillDataMapByTaskGroup(SurveyTaskGroupDTO surveyTaskGroupDTO) {
        Map<String, Object> fillDataMap = new HashMap<>();
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_TYPE_COUNT, surveyTaskGroupDTO.getItemCount());
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_ITEM_TYPE_COUNT, surveyTaskItemCountDTOCoverTo(surveyTaskGroupDTO.getItemCounts()));
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_REWARD_TYPE_COUNT, surveyTaskRewardTypeCountDTOCoverTo(surveyTaskGroupDTO.getRewardCounts()));
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_TASK_DAYS, surveyTaskGroupDTO.getTaskDays());
        if (!CollectionUtils.isEmpty(surveyTaskGroupDTO.getContentSlotImages())) {
            fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_CONTENT_SLOT_IMAGES, surveyTaskGroupDTO.getContentSlotImages());
        }
        // 设置医生主动康复指导次数（用户任务数+随访小结）
        int count = 0;
        List<SurveyTaskItemTypeCountDTO> itemCounts = surveyTaskGroupDTO.getItemCounts();
        if (!CollectionUtils.isEmpty(itemCounts)) {
            for (SurveyTaskItemTypeCountDTO item : itemCounts) {
                if (!Objects.equals(item.getItemType(), ToolTypeEnum.SUREY.getCode())) {
                    count += item.getUserTypeCount() + item.getDoctorTypeCount();
                }
            }
        }
        if (Objects.equals(1, surveyTaskGroupDTO.getSurveySummaryStatus())) {
            count += 1;
        }
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_GUIDE_COUNT, count);
        // 设置与医生沟通轮次
        int communicateCount = 0;
        if (!CollectionUtils.isEmpty(surveyTaskGroupDTO.getTaskRewards())) {
            communicateCount = surveyTaskGroupDTO.getTaskRewards()
                    .stream()
                    .filter(surveyTaskRewardDTO -> surveyTaskRewardDTO.getRewardType()
                            .equals(SurveyPlanSkuConstants.RewardTypeEnum.PACKAGE.getCode()))
                    .mapToInt(SurveyTaskRewardDTO::getRewardCount)
                    .sum();
        }
        fillDataMap.put(SurveyPlanSkuConstants.KEYWORD_COMMUNICATE_PROJECT, communicateCount);
        // 设置随访小结状态
        fillDataMap.put(SurveyPlanSkuConstants.SURVEY_SUMMARY_STATUS, surveyTaskGroupDTO.getSurveySummaryStatus());
        return fillDataMap;
    }

    /**
     * 数据转换
     * buildModeData > buildServiceIntroductionByTaskGroup > buildFillDataMapByTaskGroup > surveyTaskItemCountDTOCoverTo
     */
    public List<ItemTypeCount> surveyTaskItemCountDTOCoverTo(List<SurveyTaskItemTypeCountDTO> surveyTaskItemTypeCountDTOS) {
        if (CollectionUtils.isEmpty(surveyTaskItemTypeCountDTOS)) {
            return null;
        }
        List<ItemTypeCount> list = new ArrayList<>();
        ItemTypeCount itemTypeCount = null;
        for (SurveyTaskItemTypeCountDTO dto : surveyTaskItemTypeCountDTOS) {
            itemTypeCount = new ItemTypeCount();
            BeanUtil.copyProperties(dto, itemTypeCount);
            list.add(itemTypeCount);
        }
        return list;
    }

    /**
     * 数据转换
     * buildModeData > buildServiceIntroductionByTaskGroup > buildFillDataMapByTaskGroup > surveyTaskRewardTypeCountDTOCoverTo
     */
    public List<RewardTypeCount> surveyTaskRewardTypeCountDTOCoverTo(List<SurveyTaskRewardTypeCountDTO> surveyTaskRewardTypeCountDTOS) {
        if (CollectionUtils.isEmpty(surveyTaskRewardTypeCountDTOS)) {
            return null;
        }
        List<RewardTypeCount> list = new ArrayList<>();
        RewardTypeCount rewardTypeCount = null;
        for (SurveyTaskRewardTypeCountDTO dto : surveyTaskRewardTypeCountDTOS) {
            rewardTypeCount = new RewardTypeCount();
            BeanUtil.copyProperties(dto, rewardTypeCount);
            list.add(rewardTypeCount);
        }
        return list;
    }

    /**
     * 构建内容元素
     * buildModeData > buildServiceIntroductionByTemplate
     * buildModeData > buildServiceIntroductionByTaskGroup
     */
    private List<ServiceContentElement> buildServiceContentElements(Map<String, Object> fillDataMap, JSONObject config) {
        List<ServiceContentElement> serviceContentElements = new ArrayList<>();
        ServiceContentElement element = null;
        List<ServiceContentElement> childElements = null;
        JSONArray serviceContentItems = config.getJSONArray(SurveyPlanSkuConstants.KEYWORD_SERVICE_CONTENT_ITEMS);
        for (Object obj : serviceContentItems) {
            JSONObject itemConfig = (JSONObject) obj;
            element = JsonUtil.parseObject(itemConfig.toString(), ServiceContentElement.class);
            if (StringUtil.isNotBlank(element.getItem())) {
                Integer taskDays = (Integer) fillDataMap.get(SurveyPlanSkuConstants.KEYWORD_TASK_DAYS);
                element.setItem(String.format(element.getItem(), taskDays));
            }
            if (StringUtil.isNotBlank(element.getDesc())) {
                Integer taskDays = (Integer) fillDataMap.get(SurveyPlanSkuConstants.KEYWORD_TASK_DAYS);
                Integer typeCount = (Integer) fillDataMap.get(SurveyPlanSkuConstants.KEYWORD_TYPE_COUNT);
                Integer guideCount = (Integer) fillDataMap.get(SurveyPlanSkuConstants.KEYWORD_GUIDE_COUNT);
                element.setDesc(String.format(element.getDesc(), taskDays, guideCount, typeCount));
            }
            // 占位符替换
            if (!CollectionUtils.isEmpty(element.getItemArr())){
                element.getItemArr().forEach(serviceContentElementItemDetail -> {
                    serviceContentElementItemDetail.setContent(ContentReplaceUtil.getReplaceCompletedContent(
                            serviceContentElementItemDetail.getContent(), JsonUtil.toJSONString(fillDataMap)
                    ));
                });
            }
            serviceContentElements.add(element);
            // 获取运营图
            if (fillDataMap.containsKey(SurveyPlanSkuConstants.KEYWORD_CONTENT_SLOT_IMAGES) && Objects.nonNull(fillDataMap.get(SurveyPlanSkuConstants.KEYWORD_CONTENT_SLOT_IMAGES))) {
                List<ContentSlotImgDTO> contentSlotImgDTOS = (List<ContentSlotImgDTO>) fillDataMap.get(SurveyPlanSkuConstants.KEYWORD_CONTENT_SLOT_IMAGES);
                for (ContentSlotImgDTO slotImg : contentSlotImgDTOS) {
                    if (itemConfig.getString(SurveyPlanSkuConstants.KEYWORD_TYPE).equals(SurveyPlanSkuConstants.PRX_IMG + slotImg.getTag())) {
                        element.setImg(slotImg.getImgUrl());
                    }
                }
            }
            if (StringUtil.isNotBlank(element.getImg())) {
                element.setType("showType_1"); // 设置显示类型为showType_1 只渲染图片
                element.setChildren(new ArrayList<>());
                continue;
            }
            // 如果没有配置运营图，查看配置中是否有children配置，有加载children数据
            JSONArray childrenItemConfig = itemConfig.getJSONArray(SurveyPlanSkuConstants.KEYWORD_CHILDREN);
            if (Objects.isNull(childrenItemConfig) || childrenItemConfig.size() == 0 ) {
                continue;
            }
            childElements = new ArrayList<>();
            for (Object childObj : childrenItemConfig) {
                JSONObject childConfig = (JSONObject) childObj;
                childElements.add(buildServiceContentElement(childConfig, fillDataMap));
            }
            element.setType("showType_2"); // 设置显示类型 为 showType_2 渲染children 数据
            element.setChildren(childElements.stream().filter(Objects::nonNull).collect(Collectors.toList()));
        }
        return serviceContentElements;
    }

    /**
     * 构建数据元素
     * buildModeData > buildServiceIntroductionByTemplate > buildServiceContentElement
     * buildModeData > buildServiceIntroductionByTaskGroup > buildServiceContentElement
     */
    private ServiceContentElement buildServiceContentElement(JSONObject childConfig, Map<String, Object> fillDataMap) {
        ServiceContentElement element = JsonUtil.parseObject(childConfig.toString(), ServiceContentElement.class);
        List<ServiceContentElement> childElements = new ArrayList<>();
        // 构建任务池中元素
        if (SurveyPlanSkuConstants.KEYWORD_TASK_POOL.equals(element.getType())){
            if (StringUtil.isNotBlank(element.getItem())){
                Integer guideCount = (Integer) fillDataMap.get(SurveyPlanSkuConstants.KEYWORD_GUIDE_COUNT);
                element.setItem(String.format(element.getItem(), guideCount));
            }
            List<ItemTypeCount> list = null;
            if (fillDataMap.containsKey(SurveyPlanSkuConstants.KEYWORD_ITEM_TYPE_COUNT)) {
                list = (List<ItemTypeCount>) fillDataMap.get(SurveyPlanSkuConstants.KEYWORD_ITEM_TYPE_COUNT);
            }
            childElements = buildTaskPollData(list, childConfig.getJSONObject(SurveyPlanSkuConstants.KEYWORD_CHILDREN), childConfig.getInteger(SurveyPlanSkuConstants.KEYWORD_MAX_SIZE), Objects.equals(1, fillDataMap.get(SurveyPlanSkuConstants.SURVEY_SUMMARY_STATUS)));
        }
        // 构建奖励池元素
        else if (SurveyPlanSkuConstants.KEYWORD_REWARD_POOL.equals(element.getType())) {
            List<RewardTypeCount> list = null;
            if (fillDataMap.containsKey(SurveyPlanSkuConstants.KEYWORD_REWARD_TYPE_COUNT)) {
                list = (List<RewardTypeCount>) fillDataMap.get(SurveyPlanSkuConstants.KEYWORD_REWARD_TYPE_COUNT);
            }
            childElements = buildRewardPoolData(list, childConfig.getJSONObject(SurveyPlanSkuConstants.KEYWORD_CHILDREN));
        }
        // 如果沟通轮次为0则过滤
        else if (SurveyPlanSkuConstants.KEYWORD_BASIC_REWARDS.equals(element.getType())) {
            Integer communicateCount = (Integer) fillDataMap.get(SurveyPlanSkuConstants.KEYWORD_COMMUNICATE_PROJECT);
            if (communicateCount == 0) {
                return null;
            }
        }
        // 占位符替换
        if (!CollectionUtils.isEmpty(element.getItemArr())){
            element.getItemArr().forEach(serviceContentElementItemDetail -> {
                serviceContentElementItemDetail.setContent(ContentReplaceUtil.getReplaceCompletedContent(
                        serviceContentElementItemDetail.getContent(), JsonUtil.toJSONString(fillDataMap)
                ));
            });
        }
        element.setChildren(childElements);
        return element;
    }

    /**
     * 构建任务数据
     * buildModeData > buildServiceIntroductionByTemplate > buildServiceContentElement > buildTaskPollData
     * buildModeData > buildServiceIntroductionByTaskGroup > buildServiceContentElement > buildTaskPollData
     */
    private List<ServiceContentElement> buildTaskPollData(List<ItemTypeCount> itemCounts, JSONObject taskPoolConfig, Integer maxSize, boolean hasSurveySummaryStatus) {
        List<ServiceContentElement> elements = new ArrayList<>();
        ServiceContentElement element = null;
        if (CollectionUtils.isEmpty(itemCounts)) {
            return elements;
        }
        Map<String, Integer> itemCountMap = new HashMap<>();
        for (ItemTypeCount itemTypeCount : itemCounts) {
            // 健康数据上传:硬件任务+数据上传+运动计步+临床辅助检查+实验室检查
            // 关键字:task_7891011
            if (
                    TemplateItemTypeEnum.HARDWARE_TASKS.getCode().equals(itemTypeCount.getItemType()) ||
                    TemplateItemTypeEnum.DATA_UPLOAD.getCode().equals(itemTypeCount.getItemType()) ||
                    TemplateItemTypeEnum.SPORTS_RECORD.getCode().equals(itemTypeCount.getItemType()) ||
                    TemplateItemTypeEnum.ASSISTANT_EXAMINATION.getCode().equals(itemTypeCount.getItemType()) ||
                    TemplateItemTypeEnum.LABORATORY_EXAMINATION.getCode().equals(itemTypeCount.getItemType())
            ) {
                setOrAppendMapData(itemCountMap, "task_7891011", itemTypeCount.getUserTypeCount());
            }
            // 健康信息反馈:量表+问诊表+CRF表
            // 关键字:task_888
            else if (
                    TemplateItemTypeEnum.SCALA_FORM.getCode().equals(itemTypeCount.getItemType()) ||
                    TemplateItemTypeEnum.INQUIRY_FORM.getCode().equals(itemTypeCount.getItemType()) ||
                    TemplateItemTypeEnum.CRF_TASK.getCode().equals(itemTypeCount.getItemType())
            ) {
                setOrAppendMapData(itemCountMap, "task_888", itemTypeCount.getUserTypeCount());
            }
            // 医生病情回访:医生任务
            // 关键字:task_5
            else if (TemplateItemTypeEnum.DOCTOR_TASK.getCode().equals(itemTypeCount.getItemType())) {
                setOrAppendMapData(itemCountMap, SurveyPlanSkuConstants.PRX_TASK + itemTypeCount.getItemType(), itemTypeCount.getDoctorTypeCount());
            }
            // 疾病必备知识、医生留言提醒:患教文章、提醒事项
            // 关键字:task_3、task_4
            else {
                setOrAppendMapData(itemCountMap, SurveyPlanSkuConstants.PRX_TASK + itemTypeCount.getItemType(), itemTypeCount.getUserTypeCount());
            }
        }
        // 匹配任务池中任务，包含添加到elements 中
        for (Map.Entry<String, Integer> entry : itemCountMap.entrySet()) {
            if (!taskPoolConfig.containsKey(entry.getKey()) || Objects.isNull(entry.getValue()) || entry.getValue() <= 0) {
                continue;
            }
            element = JsonUtil.parseObject(taskPoolConfig.getString(entry.getKey()), ServiceContentElement.class);
            if (Objects.isNull(element)) {
                continue;
            }
            element.setCount(entry.getValue());
            elements.add(element);
        }
        // 如果elements 数量小于4 添加医生小结
        if (Objects.isNull(maxSize)) {
            maxSize = 4;
        }
        if (elements.size() < maxSize && hasSurveySummaryStatus) {
            element = JsonUtil.parseObject(taskPoolConfig.getString("task_0"), ServiceContentElement.class);
            elements.add(element);
        }
        elementSort(elements);
        return elements;
    }

    /**
     * buildModeData > buildServiceIntroductionByTemplate > buildServiceContentElement > buildTaskPollData > setOrAppendMapData
     * buildModeData > buildServiceIntroductionByTaskGroup > buildServiceContentElement > buildTaskPollData > setOrAppendMapData
     */
    public void setOrAppendMapData(Map<String, Integer> map, String key, Integer number) {
        if (map.containsKey(key)) {
            map.put(key, map.get(key) + number);
        } else {
            map.put(key, number);
        }
    }

    /**
     * 构建奖励数据
     * buildModeData > buildServiceIntroductionByTemplate > buildServiceContentElement > buildRewardPoolData
     * buildModeData > buildServiceIntroductionByTaskGroup > buildServiceContentElement > buildRewardPoolData
     */
    private List<ServiceContentElement> buildRewardPoolData(List<RewardTypeCount> rewardCounts, JSONObject rewardPoolConfig) {
        List<ServiceContentElement> elements = new ArrayList<>();
        ServiceContentElement element = null;
        if (CollectionUtils.isEmpty(rewardCounts)) {
            return elements;
        }
        // 根据奖励类型匹配奖励池中配置
        for (RewardTypeCount rewardCount : rewardCounts) {
            if (
                    !rewardPoolConfig.containsKey(SurveyPlanSkuConstants.PRX_REWARD + rewardCount.getRewardType()) ||
                    Objects.isNull(rewardCount.getRewardCount())
            ) {
                continue;
            }
            element = JsonUtil.parseObject(rewardPoolConfig.getString(SurveyPlanSkuConstants.PRX_REWARD + rewardCount.getRewardType()), ServiceContentElement.class);
            if (Objects.isNull(element)) {
                continue;
            }
            if (StringUtil.isNotBlank(element.getItem())) {
                element.setItem(String.format(element.getItem(), rewardCount.getRewardCount()));
            }
            elements.add(element);
            // 当奖励类型为优惠券时，设置优惠描述
            if (
                    RewardTypeEnum.COUPON.getCode().equals(rewardCount.getRewardType()) &&
                    StringUtil.isNotBlank(element.getDesc())
            ) {
                element.setDesc(String.format(element.getDesc(), rewardCount.getMaxRewardDesc()));
            }
        }
        elementSort(elements);
        return elements;
    }

    /**
     * 元素排序
     * buildModeData > buildServiceIntroductionByTemplate > buildServiceContentElement > buildTaskPollData > elementSort
     * buildModeData > buildServiceIntroductionByTaskGroup > buildServiceContentElement > buildTaskPollData > elementSort
     * buildModeData > buildServiceIntroductionByTemplate > buildServiceContentElement > buildRewardPoolData > elementSort
     * buildModeData > buildServiceIntroductionByTaskGroup > buildServiceContentElement > buildRewardPoolData > elementSort
     */
    public void elementSort(List<ServiceContentElement> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        list.sort(Comparator.comparing(ServiceContentElement::getSort));
    }

    public class ItemTypeCount {
        /**
         * 任务类型
         */
        private Integer itemType;
        /**
         * 任务数量
         */
        private Integer typeCount;
        /**
         * 用户数量
         */
        private Integer userTypeCount;
        /**
         * 医生数量
         */
        private Integer doctorTypeCount;

        public Integer getItemType() {
            return itemType;
        }
        public void setItemType(Integer itemType) {
            this.itemType = itemType;
        }
        public Integer getTypeCount() {
            return typeCount;
        }
        public void setTypeCount(Integer typeCount) {
            this.typeCount = typeCount;
        }
        public Integer getUserTypeCount() {
            return userTypeCount;
        }
        public void setUserTypeCount(Integer userTypeCount) {
            this.userTypeCount = userTypeCount;
        }
        public Integer getDoctorTypeCount() {
            return doctorTypeCount;
        }
        public void setDoctorTypeCount(Integer doctorTypeCount) {
            this.doctorTypeCount = doctorTypeCount;
        }

    }

    public class RewardTypeCount {
        /**
         * 激励类型 1京豆 2优惠券 3追问包
         */
        private Integer rewardType;
        /**
         * 激励名称
         */
        private String rewardName;
        /**
         * 激励合计数量
         */
        private Integer rewardCount;
        /**
         * 已领取数量
         */
        private Integer receiveCount;
        /**
         * 最大奖励描述
         */
        private String maxRewardDesc;

        public Integer getRewardType() {
            return rewardType;
        }
        public void setRewardType(Integer rewardType) {
            this.rewardType = rewardType;
        }
        public String getRewardName() {
            return rewardName;
        }
        public void setRewardName(String rewardName) {
            this.rewardName = rewardName;
        }
        public Integer getRewardCount() {
            return rewardCount;
        }
        public void setRewardCount(Integer rewardCount) {
            this.rewardCount = rewardCount;
        }
        public Integer getReceiveCount() {
            return receiveCount;
        }
        public void setReceiveCount(Integer receiveCount) {
            this.receiveCount = receiveCount;
        }
        public String getMaxRewardDesc() {
            return maxRewardDesc;
        }
        public void setMaxRewardDesc(String maxRewardDesc) {
            this.maxRewardDesc = maxRewardDesc;
        }

    }

}
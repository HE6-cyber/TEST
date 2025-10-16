package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author xuheng
 * @Classname DoctorListRecommendationReasonExtendScirpt
 * @Description 医生列表推荐理由
 * @Date 2025/7/22 11:19
 */
public class DoctorListRecommendReasonExtendScript extends SingletonScript {
    /**
     * 注入的DuccUtil工具类，用于处理相关业务逻辑。
     */
    @Autowired
    private DuccUtil duccUtil;
    /**
     * 存储医生列表推荐理由的扩展配置信息，用于构建推荐理由。
     * [
     *     {
     *         "weight": 99,
     *         "name": "专业方向",
     *         "typeList": [
     *             {
     *                 "typeName": "特色擅长疾病",
     *                 "weight": 100,
     *                 "jointMark": "|",
     *                 "commonJointRules": [
     *                     "###诊疗专家",
     *                     "专注###领域",
     *                     "###权威",
     *                     "深耕###治疗"
     *                 ],
     *                 "customJointRules": [
     *                     {
     *                         "value": "慢性前列腺炎",
     *                         "jointRules": [
     *                             "慢性前列腺炎预后良好",
     *                             "擅长慢性前列腺炎的诊疗"
     *                         ]
     *                     },
     *                     {
     *                         "value": "前列腺炎",
     *                         "jointRules": [
     *                             "前列腺炎治愈率高"
     *                         ]
     *                     },
     *                     {
     *                         "value": "尿路感染",
     *                         "jointRules": [
     *                             "尿路感染快速治愈"
     *                         ]
     *                     }
     *                 ]
     *             },
     *             {
     *                 "typeName": "擅长疾病",
     *                 "weight": 60,
     *                 "jointMark": "|",
     *                 "commonJointRules": [
     *                     "###诊疗专家",
     *                     "专注###领域",
     *                     "###权威",
     *                     "深耕###治疗"
     *                 ]
     *             },
     *             {
     *                 "typeName": "特色疾病疗法",
     *                 "weight": 80,
     *                 "jointMark": "|",
     *                 "commonJointRules": [
     *                     "###认证专家",
     *                     "掌握###技术",
     *                     "###领军者",
     *                     "首创###方案",
     *                     "###技术标杆",
     *                     "精研###疗法"
     *                 ]
     *             }
     *         ]
     *     }
     * ]
     */
    private final String  DOCTOR_LIST_RECOMMEND_REASON_EXTEND_CONFIG = "[{\"name\":\"专业方向\",\"typeList\":[{\"commonJointRules\":[\"深耕###治疗\",\"专注###领域\",\"###权威\",\"###诊疗专家\"],\"customJointRules\":[{\"jointRules\":[\"擅长减重饮食、糖尿病饮食指导等慢病健康管理\"],\"value\":\"糖尿病\"},{\"jointRules\":[\"亚健康调理\"],\"value\":\"高血压\"},{\"jointRules\":[\"心理疾病等规范化诊疗\"],\"value\":\"失眠\"}],\"jointMark\":\"·\",\"typeName\":\"特色擅长疾病\",\"weight\":80},{\"commonJointRules\":[\"###诊疗专家\",\"专注###领域\",\"###权威\",\"深耕###治疗\"],\"customJointRules\":[{\"jointRules\":[\"\"],\"value\":\"糖尿病\"}],\"jointMark\":\"·\",\"typeName\":\"擅长疾病\",\"weight\":60},{\"commonJointRules\":[\"###\"],\"jointMark\":\"·\",\"typeName\":\"特色标签\",\"weight\":40},{\"commonJointRules\":[\"###认证专家\",\"掌握###技术\",\"###领军者\",\"首创###方案\",\"###技术标杆\",\"精研###疗法\"],\"jointMark\":\"·\",\"typeName\":\"特色疾病疗法\",\"weight\":90}],\"weight\":90},{\"name\":\"\",\"typeList\":[{\"commonJointRules\":[\"\"],\"jointMark\":\"\",\"typeName\":\"\",\"weight\":0}],\"weight\":0},{\"name\":\"医生评级\",\"typeList\":[{\"commonJointRules\":[\"###级专家\",\"###主任\"],\"jointMark\":\"·\",\"typeName\":\"职称等级\",\"weight\":100},{\"commonJointRules\":[\"###专科专家\"],\"jointMark\":\"·\",\"typeName\":\"专科排名\",\"weight\":80}],\"weight\":100}]";

    /**
     * 灰度服务，用于试金石分流。
     */
    @Autowired
    private GrayscaleService grayscaleService;
    /**
     * 扩展医生列表推荐理由脚本，根据搜索结果和医生信息列表构建推荐理由并填充到医生列表项中。
     * @param binding 绑定对象，包含了搜索支持和医生信息列表等变量。
     */
    @Override
    public Object run(Binding binding) {
        logger.info("DoctorListRecommendReasonExtendScript->binding={}", JsonUtil.toJSONString(binding));
        if (Objects.isNull(binding.getVariable("doctorItemList"))) {
            return null;
        }
        if (Objects.isNull(binding.getVariable("doctorListSearchSuppor"))) {
            return null;
        }
        DoctorListSearchSupportDTO doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
        logger.info("DoctorListRecommendationReasonExtendScirpt.run.kjashdfklaj={}",JsonUtil.toJSONString(doctorListSearchSuppor));
        Map<String, Object> searchResult = doctorListSearchSuppor.getParamContextObject("searchResult");
        if (MapUtils.isEmpty(searchResult)) {
            return null;
        }
        if (Objects.isNull(searchResult.get("doctorInfoList"))){
            return null;
        }
        String pin = doctorListSearchSuppor.getPin();
        //试金石分流
        PageABTestDTO pageABTestDTO = new PageABTestDTO();
        pageABTestDTO.setPageName("JDHNethpPatient_90183");
        pageABTestDTO.setPin(pin);
        pageABTestDTO.setBoolDefaultValue(false);
        logger.info("DoctorListRecommendationReasonExtendScirpt setPageConfig | abtest param:{}", JsonUtil.toJSONString(pageABTestDTO));
        PageTouchstoneResult digitalHumanFlag = grayscaleService.pageTouchstone(pageABTestDTO);
        logger.info("DoctorListRecommendationReasonExtendScirpt setPageConfig | abtest result:{}", JsonUtil.toJSONString(digitalHumanFlag));
        if (digitalHumanFlag.getRunning() && !digitalHumanFlag.getGrayscaleResultBool()) {
            return null;
        }

        List<Map<String, Object>> doctorInfoList = (List<Map<String, Object>>) searchResult.get("doctorInfoList");
        List<DoctorListItemDTO> doctorListItem = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
        logger.info("DoctorListRecommendationReasonExtendScirpt.run,adddad={},doctorListItem={}",JsonUtil.toJSONString(doctorInfoList),JsonUtil.toJSONString(doctorListItem));


        //构建推荐理由
        Map<Long,String> recommendReasonMap = buildRecommendReason(doctorInfoList);
        if (MapUtils.isEmpty(recommendReasonMap)){
            return null;
        }
        //填充推荐理由
        for (DoctorListItemDTO doctorListItemDTO : doctorListItem) {
            if (!recommendReasonMap.containsKey(doctorListItemDTO.getDoctorId())){
                continue;
            }
            String recommendReason = recommendReasonMap.get(doctorListItemDTO.getDoctorId());
            if (StringUtil.isNotBlank(recommendReason)){
                doctorListItemDTO.getExtendInfo().put("recommendReason",recommendReason);
                doctorListItemDTO.getExtendInfo().put("recommendReasonIcon","https://img12.360buyimg.com/imagetools/jfs/t1/305391/19/23660/3512/689046d3Fa4c4b93a/901c37e8ce87551d.png");
            }
        }
        return null;
    }

    /**
     * 构建医生推荐理由的方法。
     * @param doctorInfoList 医生信息列表，每个元素是一个包含医生信息的 Map 对象。
     * @return 一个 Map 对象，其中键为医生的 ID，值为该医生的推荐理由。
     * groups数据结构
     * [
     *     {
     *         "weight": 99,
     *         "name": "第一组",
     *         "typeList": [
     *             {
     *                 "typeName": "职称等级",
     *                 "weight": 99,
     *                 "jointMark": "-",
     *                 "commonJointRules": [
     *                     "a1###诊疗专家",
     *                     "a1擅长###治疗",
     *                     "a1掌握###特色疗法",
     *                     "a1这个医生很牛逼"
     *                 ],
     *                 "customJointRules": [
     *                     {
     *                         "value": "aaaaa",
     *                         "jointRules": [
     *                             "a1###哈哈",
     *                             "a1dasd"
     *                         ]
     *                     }
     *                 ]
     *             },
     *             {
     *                 "typeName": "a2",
     *                 "weight": 9,
     *                 "jointMark": "-",
     *                 "commonJointRules": [
     *                     "a2###诊疗专家",
     *                     "a2擅长###治疗",
     *                     "a2掌握###特色疗法",
     *                     "a2这个医生很牛逼"
     *                 ],
     *                 "customJointRules": [
     *                     {
     *                         "value": "aaaaa",
     *                         "jointRules": [
     *                             "a2###哈哈",
     *                             "a2dasd"
     *                         ]
     *                     }
     *                 ]
     *             }
     *         ]
     *     },
     *     {
     *         "weight": 9,
     *         "name": "第er组",
     *         "typeList": [
     *             {
     *                 "typeName": "an",
     *                 "weight": 99,
     *                 "jointMark": "-",
     *                 "commonJointRules": [
     *                     "an###诊疗专家",
     *                     "an擅长###治疗",
     *                     "an掌握###特色疗法",
     *                     "an这个医生很牛逼"
     *                 ],
     *                 "customJointRules": [
     *                     {
     *                         "value": "aaaaa",
     *                         "jointRules": [
     *                             "an###哈哈",
     *                             "andasd"
     *                         ]
     *                     }
     *                 ]
     *             }
     *         ]
     *     }
     * ]
     */
    private Map<Long, String> buildRecommendReason(List<Map<String, Object>> doctorInfoList) {
        Map<Long, String> recommendReasonMap = new HashMap<>();
        List<Group> groups = JsonUtil.parseArray(DOCTOR_LIST_RECOMMEND_REASON_EXTEND_CONFIG, Group.class);
        for (Map<String, Object> stringObjectMap : doctorInfoList) {
            Map<String, List<String>> recommendFeaturesMap = new HashMap<>();
            List<String> list1 = Arrays.asList(
                    "哮喘", "肾病", "肝病", "肺炎", "流感"
            );
            List<String> list2 = Arrays.asList(
                    "心脏病", "aaaaa", "癌症", "高血压", "中风",
                    "艾滋病", "结核病", "疟疾", "麻疹", "腮腺炎"
            );
            List<String> list3 = Arrays.asList(
                    "心脏病", "aaaaa", "癌症", "高血压", "中风",
                    "哮喘", "肾病", "肝病", "肺炎", "流感",

                    "白血病", "糖尿病", "胃溃疡", "抑郁症", "焦虑症"
            );
            recommendFeaturesMap.put("特色擅长疾病",list1);
            recommendFeaturesMap.put("特色疾病疗法",list2);
            recommendFeaturesMap.put("职称等级",list3);
//            stringObjectMap.put("aiTagMatchedItemInfo",recommendFeaturesMap);
            //根据给定的Map和Group列表构建GroupResult对象列表。
            List<GroupResult> groupResults = buildGroupResults(stringObjectMap,groups);
            logger.info("DoctorListRecommendationReasonExtendScirpt.run.groupResults={},doctorId={}",JsonUtil.toJSONString(groupResults),stringObjectMap.get("doctorId").toString());

            //根据组的权重将GroupResult对象交错排序并返回。
            List<GroupResult> finalResultList = jiaochaSortGroupResults(groupResults,groups);
            logger.info("DoctorListRecommendationReasonExtendScirpt.run.finalResultList={},doctorId={}",JsonUtil.toJSONString(finalResultList),stringObjectMap.get("doctorId").toString());

            //将GroupResult对象的结果拼接成一个有限长度的字符串。
            String finalResult = jointLengthGroupResult(finalResultList,20);
            logger.info("DoctorListRecommendationReasonExtendScirpt.run.finalResult={},doctorId={}",finalResult,stringObjectMap.get("doctorId").toString());
            if (StringUtil.isBlank(finalResult)){
                continue;
            }
            recommendReasonMap.put(Long.valueOf(stringObjectMap.get("doctorId").toString()), finalResult);
        }


        return recommendReasonMap;
    }

    /**
     * 将多个 GroupResult 对象的结果按指定长度拼接成一个字符串。
     * @param finalResultList GroupResult 对象的列表
     * @param length 指定的拼接长度
     * @return 拼接后的字符串结果，若输入的 finalResultList 为空则返回 null
     */
    private String jointLengthGroupResult(List<GroupResult> finalResultList, int length) {
        if (CollectionUtil.isEmpty(finalResultList)) {
            return null;
        }

        // 用于存储最终拼接结果
        StringBuilder finalResult = new StringBuilder();
        // 当前拼接结果的长度
        int currentLength = 0;

        for (GroupResult groupResult : finalResultList) {
            String result = groupResult.getResult();
            int resultLength = result.length();

            // 检查拼接后是否会超过指定长度
            if (currentLength + resultLength > length) {
                break;
            }

            // 如果当前结果不为空，则添加连接符
            if (currentLength > 0) {
                finalResult.append(groupResult.getJointMark());
                currentLength += groupResult.getJointMark().length();
            }

            finalResult.append(result);
            currentLength += resultLength;
        }

        return finalResult.toString();
    }

    /**
     * 根据给定的Map和Group列表构建GroupResult对象列表。
     * @param stringObjectMap 包含算法待定字段的Map对象
     * @param groups Group对象列表
     * @return 构建的GroupResult对象列表，若推荐特性Map为空则返回null
     */
    private List<GroupResult> buildGroupResults(Map<String, Object> stringObjectMap, List<Group> groups) {
        Map<String, List<String>> recommendFeaturesMap = (Map<String, List<String>>) stringObjectMap.get("aiTagMatchedItemInfo");
        if (MapUtils.isEmpty(recommendFeaturesMap)) {
            return null;
        }
        Random random = new Random();
        // 用于存储每个组的拼接结果
        List<GroupResult> groupResults = new ArrayList<>();

        // 处理每个组
        for (Group group : groups) {
            // 获取当前组中权重最高的类型
            Type highestWeightType = null;
            int highestWeight = Integer.MIN_VALUE;
            for (Type type : group.getTypeList()) {
                // 如果类型名称为空或为空字符串，则跳过该类型
                if (type == null || StringUtil.isBlank(type.getTypeName())){
                    continue;
                }
                String typeNameTrimmed = type.getTypeName().trim();
                if (recommendFeaturesMap.containsKey(typeNameTrimmed)) {
                    int weight = type.getWeight();
                    if (weight > highestWeight) {
                        highestWeight = weight;
                        highestWeightType = type;
                    }
                }
            }

            // 如果当前组没有权重最高的类型，则跳过该组
            if (highestWeightType == null) {
                continue;
            }

            // 创建一个当前可用规则列表的副本
            List<String> rulesToApply = highestWeightType.getCommonJointRules(); // 默认使用 commonJointRules
            // 将 自定义规则 转换为 Map
            Map<String, List<String>> customJointRulesMap = new HashMap<>();
            for (CustomJointRule rule : highestWeightType.getCustomJointRules()) {
                String value = rule.getValue();
                if (StringUtil.isBlank(value)) {
                    continue;
                }
                List<String> jointRules = rule.getJointRules();
                String[] split = value.trim().split(",");
                for (String s : split) {
                    customJointRulesMap.put(s, jointRules);
                }
            }

            // 创建一个当前可用规则列表
            List<String> availableRules = new ArrayList<>(rulesToApply);
            // 获取当前组中权重最高的类型对应的值
            List<String> values = recommendFeaturesMap.get(highestWeightType.getTypeName().trim());
            if (values != null) {
                Set<String> processedValues = new HashSet<>(); // 用于跟踪已经处理过的值
                // 遍历每个值
                int index = 0;
                for (String value : values) {
                    index++;
                    if (processedValues.contains(value)) {
                        continue; // 如果已经处理过该值，则跳过
                    }
                    processedValues.add(value); // 标记该值为已处理
                    // 如果 availableRules 为空，重新初始化为原始规则列表
                    if (availableRules.isEmpty()) {
                        availableRules = new ArrayList<>(rulesToApply);
                    }
                    // 检查 自定义规则 是否匹配
                    List<String> tempRules = null;
                    if (customJointRulesMap.containsKey(value)) {
                        // 如果匹配到自定义规则，本次循环则使用自定义规则，原规则临时存放到tempRules
                        tempRules = availableRules;
                        availableRules = customJointRulesMap.get(value);
                    }

                    if (!availableRules.isEmpty()) {
                        // 从 availableRules 中随机选择一个规则
                        String rule = availableRules.remove(random.nextInt(availableRules.size()));

                        groupResults.add(new GroupResult(group.getName(), group.getWeight(), index, highestWeightType.getJointMark(), rule.replace("###", value).trim()));
                    }
                    if (tempRules != null) {
                        // 恢复可用规则列表
                        availableRules = tempRules;
                    }
                }
            }
        }
        return groupResults;
    }

    /**
     * 根据组的权重将GroupResult对象交错排序并返回。
     * @param groupResults 需要排序的GroupResult对象列表。
     * @param groups 组对象列表，用于获取每个组的权重信息。
     * @return 排序后的GroupResult对象列表。
     */
    private List<GroupResult> jiaochaSortGroupResults(List<GroupResult> groupResults, List<Group> groups) {
        if (CollectionUtil.isEmpty(groupResults)) {
            return null;
        }
        // 将groupResults按照组名进行分组
        Map<String, List<GroupResult>> groupedResults = groupResults.stream()
                .collect(Collectors.groupingBy(GroupResult::getGroup));

        // 按组的权重降序排序
        List<Group> sortedGroups = groups.stream()
                .sorted(Comparator.comparingInt(Group::getWeight).reversed())
                .collect(Collectors.toList());


        // 获取最大可能的索引数
        int maxIndex = groupedResults.values().stream()
                .mapToInt(List::size)
                .max()
                .orElse(0);

        // 交错拼接
        List<GroupResult> finalResultList = new ArrayList<>();
        for (int i = 0; i < maxIndex; i++) {
            for (Group group : sortedGroups) {
                List<GroupResult> currentGroupResults = groupedResults.get(group.getName());
                if (currentGroupResults != null && i < currentGroupResults.size()) {
                    GroupResult groupResult = currentGroupResults.get(i);
                    finalResultList.add(groupResult);
                }
            }
        }
        return finalResultList;
    }

    /**
     * 将给定列表的前 n 个 GroupResult 对象的结果按顺序拼接起来，使用 jointMark 作为连接符。
     * @param finalResultList 需要拼接的 GroupResult 对象列表。
     * @param n 需要拼接的 GroupResult 对象的数量。
     * @return 拼接后的结果字符串。
     */
    private String jointSubGroupResult(List<GroupResult> finalResultList, int n) {
        if (CollectionUtil.isEmpty(finalResultList)) {
            return "";
        }
        // 截取前 n 个元素
        List<GroupResult> subList = finalResultList.stream()
                .limit(n)
                .collect(Collectors.toList());

        // 用于存储最终拼接结果
        StringBuilder finalResult = new StringBuilder();

        // 拼接 subList 中的结果
        for (GroupResult groupResult : subList) {
            if (finalResult.length() > 0) {
                // 如果 finalResult 不为空，则使用 jointMark 作为连接符
                finalResult.append(groupResult.getJointMark());
            }
            finalResult.append(groupResult.getResult());
        }
        return finalResult.toString();
    }

    static class Group {
        /**
         * 表示该组的权重。
         */
        private int weight;
        /**
         * 组的名称。
         */
        private String name;
        /**
         * 存储该组中所有类型的列表。
         */
        private List<Type> typeList;

        /**
         * 获取物体的重量
         * @return 物体的重量
         */
        // Getters and Setters
        public int getWeight() {
            return weight;
        }

        /**
         * 设置物体的重量
         * @param weight 物体的重量，单位为千克
         */
        public void setWeight(int weight) {
            this.weight = weight;
        }

        /**
         * 获取名称
         * @return 名称字符串
         */
        public String getName() {
            return name;
        }

        /**
         * 设置对象的名称
         * @param name 对象的名称
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * 获取类型列表
         * @return 类型列表
         */
        public List<Type> getTypeList() {
            return typeList;
        }


        /**
         * 设置类型列表
         * @param typeList 类型列表
         */
        public void setTypeList(List<Type> typeList) {
            this.typeList = typeList;
        }
    }

    static class Type {
        /**
         * 类型名称。
         */
        private String typeName;
        /**
         * 该类型的权重值。
         */
        private int weight;
        /**
         * 该类型的关节标记。
         */
        private String jointMark;
        /**
         * 存储该类型的通用关节规则列表。
         */
        private List<String> commonJointRules;
        /**
         * 自定义关节规则列表。
         */
        private List<CustomJointRule> customJointRules;

        // Getters and Setters
        public String getTypeName() {
            return typeName;
        }

        /**
         * 设置类型名称
         * @param typeName 类型名称
         */
        public void setTypeName(String typeName) {
            this.typeName = typeName;
        }

        /**
         * 获取物体的重量
         * @return 物体的重量（单位：千克）
         */
        public int getWeight() {
            return weight;
        }

        /**
         * 设置物体的重量
         * @param weight 物体的重量，以克为单位
         */
        public void setWeight(int weight) {
            this.weight = weight;
        }

        /**
         * 获取联合标记。
         * @return 联合标记字符串。
         */
        public String getJointMark() {
            return jointMark;
        }

        public void setJointMark(String jointMark) {
            this.jointMark = jointMark;
        }

        public List<String> getCommonJointRules() {
            return commonJointRules;
        }

        public void setCommonJointRules(List<String> commonJointRules) {
            this.commonJointRules = commonJointRules;
        }

        public List<CustomJointRule> getCustomJointRules() {
            return customJointRules;
        }

        public void setCustomJointRules(List<CustomJointRule> customJointRules) {
            this.customJointRules = customJointRules;
        }
    }

    static class CustomJointRule {
        /**
         * 存储自定义联合规则的值。
         */
        private String value;
        /**
         * 存储自定义联合规则的列表。
         */
        private List<String> jointRules;

        // Getters and Setters
        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public List<String> getJointRules() {
            return jointRules;
        }

        public void setJointRules(List<String> jointRules) {
            this.jointRules = jointRules;
        }
    }
    // 用于存储组的拼接结果和权重
    static class GroupResult {
        /**
         * 组的名称。
         */
        private final String group;
        /**
         * 组的权重。
         */
        private final int weight;
        /**
         * 表示该组在原始数据中的位置。
         */
        private final int index;
        /**
         * 表示该组在拼接时使用的连接符。
         */
        private final String jointMark;
        /**
         * 存储组的拼接结果。
         */
        private final String result;

        /**
         * 构造一个GroupResult对象，用于存储分组结果信息。
         * @param group 分组名称
         * @param weight 分组权重
         * @param index 分组索引
         * @param jointMark 联合标记
         * @param result 分组结果
         */
        public GroupResult(String group, int weight, int index, String jointMark, String result) {
            this.group = group;
            this.weight = weight;
            this.index = index;
            this.jointMark = jointMark;
            this.result = result;
        }


        public String getGroup() {
            return group;
        }

        public int getWeight() {
            return weight;
        }

        public int getIndex() {
            return index;
        }

        public String getJointMark() {
            return jointMark;
        }

        public String getResult() {
            return result;
        }
    }
}

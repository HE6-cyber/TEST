package com.jd.newnethp.diag.front.center.service.script.doctorlabel;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.domain.AIGuideBo;
import com.jd.newnethp.diag.front.center.common.domain.AIGuideTree;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.NumberTransformChineseUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DiseaseLabelInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiseaseLabelDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.NethpDoctorTagRpc;
import com.jd.newnethp.trade.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.EntityTagRelationDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpDoctorTagQueryParam;
import com.jdh.nethp.evaluate.client.dto.DiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelParam;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Classname DoctorLabelScript
 * @Description 医生标签脚本
 * @Date 2024/2/26 3:11 下午
 * @Created by xuheng
 */
public class DoctorLabelScript extends SingletonScript {
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private NethpDoctorTagRpc nethpDoctorTagRpc;
    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;
    private static String DOCTORLABELSCRIPT_DISEASELABELS = "DoctorLabelScript_diseaseLabels";
    private static String DONTSHOW_SECONDDEPARTID = "dontShowSecondDepartId";

    /**
     * 缓存
     */
    @Autowired
    private JimRedisService jimRedisService;
    @Override
    public Object run(Binding binding) {
//        logger.info("xxxxxxxxx={}",JsonUtil.toJSONString(binding));
        DoctorDetailConfigDTO doctorDetailResponse = null;
        QueryDoctorDetailParam queryDoctorDetailParam = null;
        List<DoctorListItemDTO> doctorItemList = null;
        DoctorListSearchSupportDTO doctorListSearchSuppor = null;
        if (binding.hasVariable("doctorDetailResponse")) {
            doctorDetailResponse = (DoctorDetailConfigDTO) binding.getVariable("doctorDetailResponse");
        }
        if (binding.hasVariable("requestParam")) {
            queryDoctorDetailParam = (QueryDoctorDetailParam) binding.getVariable("requestParam");
        }
        if (binding.hasVariable("doctorItemList")) {
            doctorItemList = (List<DoctorListItemDTO>) binding.getVariable("doctorItemList");
        }
        if (binding.hasVariable("doctorListSearchSuppor")) {
            doctorListSearchSuppor = (DoctorListSearchSupportDTO) binding.getVariable("doctorListSearchSuppor");
        }
        //医生标签默认返回空对象{}
        Map<Long, List<EntityTagRelationDTO>> longListMap = getDoctorTagAggList(queryDoctorDetailParam,doctorItemList);
        //医生评价疾病标签 默认返回空对象{}
        Map<Long, DoctorDiseaseLabelClientDTO> longDiseaseLabelMap = getDiseaseLabelList(queryDoctorDetailParam,doctorItemList);
        if (MapUtils.isEmpty(longListMap) && MapUtils.isEmpty(longDiseaseLabelMap) ){
            return null;
        }
        //医生主页
        if (doctorDetailResponse != null && Objects.nonNull(queryDoctorDetailParam) && Objects.nonNull(queryDoctorDetailParam.getDoctorId())){
            List<EntityTagRelationDTO> entityTagInfoClientDTOS = longListMap.get(queryDoctorDetailParam.getDoctorId());
            doctorDetailResponse.getDoctorLabel().setDoctorLabel(buildDoctorLabel(entityTagInfoClientDTOS));
            DoctorDiseaseLabelClientDTO doctorDiseaseLabelClientDTO = longDiseaseLabelMap.get(queryDoctorDetailParam.getDoctorId());
            doctorDetailResponse.getDoctorLabel().setDiseaseLabel(buildDiseaseLabel(doctorDiseaseLabelClientDTO,doctorDetailResponse, null,doctorListSearchSuppor));
        }
        //医生列表
        if (CollectionUtil.isNotEmpty(doctorItemList)){
            for (DoctorListItemDTO itemDTO : doctorItemList) {
                List<EntityTagRelationDTO> entityTagInfoClientDTOS = longListMap.get(itemDTO.getDoctorId());
                itemDTO.getDoctorLabel().setDoctorLabel(buildDoctorLabel(entityTagInfoClientDTOS));
                DoctorDiseaseLabelClientDTO doctorDiseaseLabelClientDTO = longDiseaseLabelMap.get(itemDTO.getDoctorId());
                List<DiseaseLabelDTO> list = buildDiseaseLabel(doctorDiseaseLabelClientDTO, doctorDetailResponse, itemDTO, doctorListSearchSuppor);
                itemDTO.getDoctorLabel().setDiseaseLabel(list);
                DiseaseLabelInfoDTO diseaseLabelInfo = convertedDiseaseLabelInfoDTO(list);
                itemDTO.setDiseaseLabelInfo(diseaseLabelInfo);

            }
        }
//        logger.info("xxxxxxxxx,doctorDetailResponse={},doctorItemList={}",JsonUtil.toJSONString(doctorDetailResponse),JsonUtil.toJSONString(doctorItemList));
        return null;
    }

    private DiseaseLabelInfoDTO convertedDiseaseLabelInfoDTO(List<DiseaseLabelDTO> list) {
        if (CollectionUtils.isEmpty(list)){
            return null;
        }
        DiseaseLabelInfoDTO diseaseLabelInfoDTO = new DiseaseLabelInfoDTO();
        diseaseLabelInfoDTO.setDiseaseLabels(list);
        return diseaseLabelInfoDTO;
    }

    private Map<Long, DoctorDiseaseLabelClientDTO> getDiseaseLabelList(QueryDoctorDetailParam queryDoctorDetailParam, List<DoctorListItemDTO> doctorItemList) {
        List<DoctorDiseaseLabelParam> param = null;
        if (queryDoctorDetailParam != null){
            param = new ArrayList<>();
            DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
            doctorDiseaseLabelParam.setDoctorId(queryDoctorDetailParam.getDoctorId());
            doctorDiseaseLabelParam.setTenantId(queryDoctorDetailParam.getTenantId());
            param.add(doctorDiseaseLabelParam);
        }
        if (CollectionUtil.isNotEmpty(doctorItemList)){
            // 构建查询入参
            param = doctorItemList.stream().map(doctorListItemDTO-> {
                DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
                doctorDiseaseLabelParam.setDoctorId(doctorListItemDTO.getDoctorId());
                String tenantId = TenantTypeEnum.JD_JD.getCode();
                if (doctorListItemDTO.getDoctorInfo() != null && StringUtil.isNotBlank(doctorListItemDTO.getDoctorInfo().getTenantId())){
                    tenantId = doctorListItemDTO.getDoctorInfo().getTenantId();
                }
                doctorDiseaseLabelParam.setTenantId(tenantId);
                return doctorDiseaseLabelParam;
            } ).collect(Collectors.toList());
        }
        logger.info("DoctorLabelScript->getDiseaseLabelList->param={}",JsonUtil.toJSONString(param));
        Map<Long, DoctorDiseaseLabelClientDTO> map = new HashMap<>(8);;
        if (CollectionUtil.isEmpty(param)){
            return map;
        }
        try {
            List<DoctorDiseaseLabelClientDTO> doctorDiseaseLabels = doctorEvaluationRemoteService.queryDoctorDiseaseLabel(param);
            if (CollectionUtils.isNotEmpty(doctorDiseaseLabels)) {
                for (DoctorDiseaseLabelClientDTO doctorDiseaseLabel : doctorDiseaseLabels) {
                    map.put(doctorDiseaseLabel.getDoctorId(),doctorDiseaseLabel);
                }
            }
        } catch (Exception e) {
            logger.error("DoctorLabelScript.getDiseaseLabelList is error。",e);
        }
        return map;
    }

    /**
     * 根据提供的医生疾病标签客户端DTO、医生详细信息响应和医生列表项DTO构建疾病标签列表。
     * @param doctorDiseaseLabelClientDTO 医生疾病标签客户端DTO
     * @param doctorDetailResponse 医生详细信息响应
     * @param itemDTO 医生列表项DTO
     * @param doctorListSearchSuppor
     * @return 疾病标签列表或如果不满足某些条件则返回null
     */
    private List<DiseaseLabelDTO> buildDiseaseLabel(DoctorDiseaseLabelClientDTO doctorDiseaseLabelClientDTO, DoctorDetailConfigDTO doctorDetailResponse, DoctorListItemDTO itemDTO, DoctorListSearchSupportDTO doctorListSearchSuppor) {
        if(doctorDiseaseLabelClientDTO == null || CollectionUtil.isEmpty(doctorDiseaseLabelClientDTO.getDiseaseLabelClientDTOS())){
            return null;
        }
        List<DiseaseLabelDTO> sortDiseaseLabelDtos = null;
        try {
            // 获取评价疾病标签配置
            String config = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, DOCTORLABELSCRIPT_DISEASELABELS, "");
            if (StringUtil.isBlank(config)){
                return null;
            }
            JSONObject diseaseLabelsConfig = JsonUtil.parseObject(config);
            // 获取疾病标签展示数量配置
            Integer showSize = 3;
            // 获取疾病数量单位
            String numberUnit = "";
            // 获取评价疾病标签需要屏蔽的医生id
            List<Long> dontShowDoctorIds = new ArrayList<>();
            // 获取评价疾病标签需要屏蔽的医生二级科室
            List<Long> dontShowSecondDepartIds = new ArrayList<>();

            if (Objects.nonNull(diseaseLabelsConfig.get(DoctorListConfigConstants.DONT_SHOW_DISEASE_LABELS_DOCTOR_ID))) {
                dontShowDoctorIds = (List<Long>) diseaseLabelsConfig.get(DoctorListConfigConstants.DONT_SHOW_DISEASE_LABELS_DOCTOR_ID);
            }
            if (Objects.nonNull(diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_SIZE))) {
                showSize = (Integer) diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_SIZE);
            }
            if (Objects.nonNull(diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_NUMBER_UNIT))) {
                numberUnit = (String) diseaseLabelsConfig.get(DoctorListConfigConstants.DISEASE_LABELS_NUMBER_UNIT);
            }
            if (Objects.nonNull(diseaseLabelsConfig.get(DONTSHOW_SECONDDEPARTID))) {
                dontShowSecondDepartIds = (List<Long>) diseaseLabelsConfig.get(DONTSHOW_SECONDDEPARTID);
            }
            //提取过滤参数
            Long doctorId = doctorDetailResponse != null ? doctorDetailResponse.getDoctorId() : itemDTO != null ? itemDTO.getDoctorId() : null;
            Long secondDepartId = doctorDetailResponse != null ? doctorDetailResponse.getSecondDepartId() : itemDTO != null ? itemDTO.getDoctorInfo() != null? itemDTO.getDoctorInfo().getSecondDepartId() : null : null;
            if (dontShowDoctorIds.contains(doctorId) || dontShowSecondDepartIds.contains(secondDepartId)) {
                return null;
            }
            // 获取query词
            String queryWord  = null;
            if (doctorListSearchSuppor != null && doctorListSearchSuppor.getQueryDoctorListParam() != null && Objects.nonNull(doctorListSearchSuppor.getQueryDoctorListParam().getQuerySentence())) {
                queryWord = doctorListSearchSuppor.getQueryDoctorListParam().getQuerySentence();
            }
            // 获取ai搜索卡已选内容
            List<String> aiSelectedDiseaseLabels = getAISelectedDiseaseLabels(doctorListSearchSuppor);
            //筛选出计数不为空且疾病名称不是"全部"的DTO对象，然后按计数值降序排序
            List<DiseaseLabelClientDTO> diseaseLabels = doctorDiseaseLabelClientDTO.getDiseaseLabelClientDTOS().stream().filter(d
                    -> d.getCount() != null && !"全部".equals(d.getDisease())).sorted(Comparator.comparingInt(DiseaseLabelClientDTO::getCount)
                    .reversed()).collect(Collectors.toList());

            //构建疾病集合
            List<DiseaseLabelDTO> diseaseLabelDtos = Lists.newArrayListWithCapacity(diseaseLabels.size());
            for (DiseaseLabelClientDTO diseaseLabel : diseaseLabels) {
                DiseaseLabelDTO diseaseLabelDTO = new DiseaseLabelDTO();
                diseaseLabelDTO.setDisease(diseaseLabel.getDisease());
                String countStr = NumberTransformChineseUtil.int2chineseNumW(Long.valueOf(diseaseLabel.getCount()));
                countStr = StringUtil.isBlank(countStr) ? "0" : countStr;
                diseaseLabelDTO.setCount(countStr + numberUnit);
                diseaseLabelDTO.setHighlight((StringUtil.isNotEmpty(queryWord) && diseaseLabel.getDisease().contains(queryWord)) ? 1 : 0);
                if (diseaseLabelDTO.getHighlight() == 0 && CollectionUtil.isNotEmpty(aiSelectedDiseaseLabels) && aiSelectedDiseaseLabels.contains(diseaseLabel.getDisease())) {
                    diseaseLabelDTO.setHighlight(1);
                }
                diseaseLabelDtos.add(diseaseLabelDTO);
            }
            //高亮排序
            if (CollectionUtil.isNotEmpty(diseaseLabelDtos)) {
                diseaseLabelDtos = diseaseLabelDtos.stream()
                        .sorted((o1, o2) -> Integer.compare(o2.getHighlight(), o1.getHighlight()))
                        .collect(Collectors.toList());
            }


            // query词命中后置顶
            String finalQueryWord = queryWord;
            List<DiseaseLabelDTO> finalDiseaseLabelDtos = diseaseLabelDtos;
            sortDiseaseLabelDtos = diseaseLabelDtos.stream()
                    .filter(item -> item != null &&item.getDisease() != null && item.getDisease().equals(finalQueryWord))
                    .findFirst()
                    .map(keywordItem -> {
                        List<DiseaseLabelDTO> tempList = new ArrayList<>(finalDiseaseLabelDtos);
                        tempList.remove(keywordItem);
                        tempList.add(0, keywordItem);
                        return tempList;
                    })
                    .orElse(diseaseLabelDtos);
            //截取并返回集合
            return sortDiseaseLabelDtos.size() > showSize ? sortDiseaseLabelDtos.subList(0, showSize) : sortDiseaseLabelDtos;
        } catch (Exception e) {
            logger.error("DoctorLabelScript.buildDiseaseLabel is error",e);
        }
        return sortDiseaseLabelDtos;
    }

    private List<String> getAISelectedDiseaseLabels(DoctorListSearchSupportDTO doctorListSearchSuppor) {
        if (doctorListSearchSuppor != null && doctorListSearchSuppor.getQueryDoctorListParam() != null && !StringUtil.isAnyBlank(doctorListSearchSuppor.getQueryDoctorListParam().getTreeId(),doctorListSearchSuppor.getQueryDoctorListParam().getNodeId())) {
            String treeIdCacheKey = RedisConstant.TREE_ID_CACHE_KEY_PREFIX + doctorListSearchSuppor.getQueryDoctorListParam().getTreeId();
            String aiGuideBoStr = jimRedisService.get(treeIdCacheKey);
            if (StringUtil.isNotBlank(aiGuideBoStr) && !"-1".equals(aiGuideBoStr)) {
                AIGuideBo aiGuideBo = convertedToAIGuideBo(aiGuideBoStr);
                if (aiGuideBo != null && aiGuideBo.getTree() != null) {
                    AIGuideTree tree = aiGuideBo.getTree();
                    AIGuideTree currentNode = getCurrentNode(tree.getNode(), doctorListSearchSuppor.getQueryDoctorListParam().getNodeId());
                    if (Objects.nonNull(currentNode)) {
                        String parentNodeId = currentNode.getParentNodeId();
                        // 没有父节点，没有已选节点
                        if (StringUtil.isBlank(parentNodeId)) {
                            return null;
                        }
                        // 获取节点信息Map
                        Map<String, AIGuideTree> nodeMap = new HashMap<>();
                        getSelectedNodeList(tree.getNode(), nodeMap, parentNodeId);

                        // 构造已选节点列表
                        List<AIGuideTree> selectedNodeList = new ArrayList<>();
                        selectedNodeList.add(currentNode);
                        buildSelectedNodeList(selectedNodeList, nodeMap, parentNodeId);
                        return selectedNodeList.stream().map(AIGuideTree::getNodeName).collect(Collectors.toList());
                    }
                }
            }

        }
        return null;
    }

    /**
     * 构建已选节点列表
     *
     * @param selectedNodeList
     * @param nodeMap
     * @param parentNodeId
     */
    private void buildSelectedNodeList(List<AIGuideTree> selectedNodeList, Map<String, AIGuideTree> nodeMap, String parentNodeId) {
        AIGuideTree parentNode = nodeMap.get(parentNodeId);
        if (Objects.isNull(parentNode)) {
            return;
        }
        //头插法，保证顺序
        selectedNodeList.add(0, parentNode);
        if (StringUtil.isNotBlank(parentNode.getParentNodeId())) {
            buildSelectedNodeList(selectedNodeList, nodeMap, parentNode.getParentNodeId());
        }
    }

    /**
     * 获取节点信息Map
     *
     * @param aiGuideTreeList
     * @param nodeMap
     * @param parentNodeId
     */

    private void getSelectedNodeList(List<AIGuideTree> aiGuideTreeList, Map<String, AIGuideTree> nodeMap, String parentNodeId) {
        for (AIGuideTree node : aiGuideTreeList) {
            if (Objects.isNull(node) || Objects.isNull(node.getNodeId())) {
                continue;
            }
            nodeMap.put(node.getNodeId(), node);
            // 从头循环到父节点结束(已选节点在父节点之前)
            if (parentNodeId.equals(node.getNodeId())) {
                return;
            }
            if (CollectionUtil.isNotEmpty(node.getNode())) {
                getSelectedNodeList(node.getNode(), nodeMap, parentNodeId);
            }
        }
    }
    /**
     * 在树中递归查找指定nodeId的节点
     * @param nodeList 当前层级的节点列表
     * @param nodeId 要查找的节点ID
     * @return 找到的节点，未找到返回null
     */
    private AIGuideTree getCurrentNode(List<AIGuideTree> nodeList, String nodeId) {
        if (CollectionUtil.isEmpty(nodeList) || StringUtil.isBlank(nodeId)) {
            return null;
        }

        for (AIGuideTree node : nodeList) {

            // 检查当前节点是否匹配
            if (nodeId.equals(node.getNodeId())) {
                return node;
            }

            // 递归搜索子节点
            if (CollectionUtil.isNotEmpty(node.getNode())) {
                AIGuideTree foundNode = getCurrentNode(node.getNode(), nodeId);
                if (foundNode != null) {
                    return foundNode;
                }
            }
        }
        return null;
    }

    /**
     * 转换数据类型
     * @param sourceAsString
     */
    private AIGuideBo convertedToAIGuideBo(String sourceAsString) {
        AIGuideBo aiGuideBo = new AIGuideBo();
        JSONObject jsonObject = JsonUtil.parseObject(sourceAsString);

        // 处理tree字段（嵌套JSON对象）
        try {
            String treeStr = jsonObject.getString("tree");
            if(StringUtil.isNotBlank(treeStr)){
                AIGuideTree tree = JSONObject.parseObject(treeStr, AIGuideTree.class);
                if(Objects.nonNull(tree)){
                    aiGuideBo.setTree(tree);
                }
            }
        } catch (Exception e) {
            logger.error("解析tree字段异常", e);
        }

        // 处理其他字段（通用模式）
        aiGuideBo.setTreeId(jsonObject.getString("treeId"));
        aiGuideBo.setQuery(jsonObject.getString("query"));

        return aiGuideBo;
    }

    private Map<Long, List<EntityTagRelationDTO>> getDoctorTagAggList(QueryDoctorDetailParam queryDoctorDetailParam, List<DoctorListItemDTO> doctorItemList) {
        NethpDoctorTagQueryParam param = new NethpDoctorTagQueryParam();
        param.setQueryType(2);
        if (queryDoctorDetailParam != null){
            Long doctorId = queryDoctorDetailParam.getDoctorId();
            Set set = new HashSet();
            set.add(doctorId);
            param.setDoctorIds(set);
        }
        if (CollectionUtil.isNotEmpty(doctorItemList)){
            Set<Long> collect = doctorItemList.stream().map(v -> v.getDoctorId()).collect(Collectors.toSet());
            param.setDoctorIds(collect);
        }
        logger.info("DoctorLabelScript->getDoctorTagAggList->param={}",JsonUtil.toJSONString(param));
        Map<Long, List<EntityTagRelationDTO>> map = new HashMap<>();;
        if (param == null || CollectionUtil.isEmpty(param.getDoctorIds()) || param.getQueryType() == null){
            return map;
        }
        try {
            Set<Long> doctorIds = param.getDoctorIds();
            Integer queryType = param.getQueryType();
            Set<Long> temp = new HashSet<>();
            for (Long doctorId : doctorIds) {
                temp.add(doctorId);
                if (temp.size() > 9){
                    NethpDoctorTagQueryParam param1 = new NethpDoctorTagQueryParam();
                    param1.setQueryType(queryType);
                    param1.setDoctorIds(temp);
                    Map<Long, List<EntityTagRelationDTO>> longListMap = nethpDoctorTagRpc.queryDoctorTagAggList(param1);
                    if (MapUtils.isNotEmpty(longListMap)){
                        map.putAll(longListMap);
                    }
                    temp.clear();
                }
            }
            if (CollectionUtil.isNotEmpty(temp)){
                NethpDoctorTagQueryParam param1 = new NethpDoctorTagQueryParam();
                param1.setQueryType(queryType);
                param1.setDoctorIds(temp);
                Map<Long, List<EntityTagRelationDTO>> longListMap = nethpDoctorTagRpc.queryDoctorTagAggList(param1);
                if (MapUtils.isNotEmpty(longListMap)){
                    map.putAll(longListMap);
                }
                temp.clear();
            }
        } catch (Exception e) {
            logger.error("DoctorLabelScript.getDoctorTagAggList is error。",e);
        }
        return map;
    }


    private List buildDoctorLabel(List<EntityTagRelationDTO> entityTagInfoClientDTOS) {
        if (CollectionUtil.isEmpty(entityTagInfoClientDTOS)){
            return null;
        }
        List list = null;
        try {
            String config = duccUtil.getStringConfig(DuccResource.DOCTOR_CONFIG, DuccConstant.DOCTOR_LABEL_ID_MAP_CONFIG,"");
            if (StringUtil.isBlank(config)){
                return entityTagInfoClientDTOS;
            }
            JSONObject jsonObject = JsonUtil.parseObject(config);
            list = new ArrayList();
            logger.info("sssssss={}",JsonUtil.toJSONString(entityTagInfoClientDTOS));
            for (Object entityTagInfoClientDTO : entityTagInfoClientDTOS) {
                Map map = JsonUtil.parseObject(JsonUtil.toJSONString(entityTagInfoClientDTO), Map.class);
                String tagId = map.get("tagId").toString();
                Object o = jsonObject.get(tagId);
                if (Objects.nonNull(o)){
                    Map map1 = JsonUtil.parseObject(JsonUtil.toJSONString(o), Map.class);
                    map.putAll(map1);
                }
                list.add(map);
            }
        } catch (Exception e) {
            logger.error("DoctorLabelScript.buildDoctorLabel is error",e);
        }
        return list;
    }
}

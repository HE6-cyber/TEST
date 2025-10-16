package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.common.util.ArrayUtils;
import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.algorithm.engineering.search.export.param.NumberRangeParam;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.AIGuideBo;
import com.jd.newnethp.diag.front.center.common.domain.AIGuideTree;
import com.jd.newnethp.diag.front.center.common.domain.NumberRangeParamDTO;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 构建搜索医生列表调用垂搜接口入参
 *
 * @author pengdeman
 */
public class FrontFassGetHumanDoctorSearchParamScript extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private LbsServiceRpc lbsServiceRpc;
    @Autowired
    private BusinessSourceService businessSourceService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private RestHighLevelClient restHighLevelClient;
    @Value("${ducc-env}")
    private String env;
    @Autowired
    private JimRedisService jimRedisService;

    @Override
    public Object run(Binding binding) {
        try {
            logger.info("FrontFassGetHumanDoctorSearchParamScript execute!");
            if (Objects.isNull(binding.getVariable("queryDoctorListParam"))) {
                return null;
            }
            QueryDoctorListParam param = (QueryDoctorListParam) binding.getVariable("queryDoctorListParam");
            Map<String, Object> humanDoctorSearchParamMap = JsonUtil.parseObject(JsonUtil.toJSONString(param), Map.class);
            if (param != null && "specialistOnlineDoctorSearchV2".equals(param.getSceneCode())){
                param.setIsExpert(false);
                humanDoctorSearchParamMap.put("isExpert",false);
                humanDoctorSearchParamMap.put("doctorSecTagIdsList",Arrays.asList("10679"));
            }
            if(Objects.equals(param.getAiDoctor(),Boolean.TRUE)){
                humanDoctorSearchParamMap.put("digitalHuman","1");
            }
            if (param != null && "specialistOnlineDoctorSearch".equals(param.getSceneCode())){
                param.setIsExpert(true);
                humanDoctorSearchParamMap.put("isExpert",true);
            }
            // 处理租户id：单个租户特殊处理-目前仅有卫材在使用
            List<String> tenantIds = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.SPECIAL_TENANT_ID, String.class);
            if (StringUtils.isNotBlank(param.getTenantId()) && CollectionUtils.isNotEmpty(tenantIds) && tenantIds.contains(param.getTenantId())) {
                param.setTenantIds(Arrays.asList(param.getTenantId()));
                humanDoctorSearchParamMap.put("tenantIds", Arrays.asList(param.getTenantId()));
            } else {
                String tenantId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRIVATE_DOMAIN_TENANT_ID_KEY, "");
                if (StringUtil.isNotBlank(tenantId)) {
                    List<String> tenantIdList = Arrays.asList(tenantId.split(","));
                    humanDoctorSearchParamMap.put("tenantIds", tenantIdList);
                    param.setTenantId(tenantId);
                }
            }
            if (CollectionUtil.isNotEmpty(param.getNumberRangeParams())) {
                Set<NumberRangeParam> numberRangeParamSet = new HashSet<>();
                for (NumberRangeParamDTO numberRangeParam : param.getNumberRangeParams()) {
                    NumberRangeParam rangeParam = new NumberRangeParam();
                    rangeParam.setMin(numberRangeParam.getMin());
                    rangeParam.setMax(numberRangeParam.getMax());
                    numberRangeParamSet.add(rangeParam);
                }
                humanDoctorSearchParamMap.put("numberRangeParams", numberRangeParamSet);
            }
            humanDoctorSearchParamMap.put("pageNo", param.getPageIndex());
            Division division = this.getDivison(param.getLng(), param.getLat());
            // 本地标签搜索，前端传入是否筛选标记，通过经纬度查询用户省份
            if (Objects.nonNull(division) && Objects.nonNull(division.getProvinceId()) && Objects.nonNull(param.getLocal()) && param.getLocal()) {
                humanDoctorSearchParamMap.put("provinceId", division.getProvinceId());
            }
            // 根据用户地理信息和医生地理信息计算地域分
            if (Objects.nonNull(division)) {
                Map ext = new HashMap();
                if (Objects.nonNull(division.getProvinceId())) {
                    ext.put("provinceIdContext", division.getProvinceId());
                }
                if (Objects.nonNull(division.getCityId())) {
                    ext.put("cityIdContext", division.getCityId());
                }
                if (MapUtils.isNotEmpty(ext)) {
                    humanDoctorSearchParamMap.put("ext", ext);
                }
            }
            humanDoctorSearchParamMap.put("pin", param.getUserPin());

            // 外部合作H5特殊逻辑处理
            if (Objects.nonNull(param.getBusinessSource())) {
                QueryBusinessSourceMappingInfoParam queryBusinessSourceMappingInfoParam = new QueryBusinessSourceMappingInfoParam();
                queryBusinessSourceMappingInfoParam.setBusinessSource(param.getBusinessSource());
                Map<String, Object> mappingInfo = businessSourceService.queryBusinessSourceMappingInfo(queryBusinessSourceMappingInfoParam);
                // 外部合作H5复禾健康特殊场景逻辑：只展示图文和电话
                if (Objects.isNull(humanDoctorSearchParamMap.get("doctorServiceTypeIds"))) {
                    if (MapUtils.isNotEmpty(mappingInfo) && Objects.nonNull(mappingInfo.get("doctorServiceTypeIds"))) {
                        List<Integer> doctorServiceTypeIds = (List<Integer>) mappingInfo.get("doctorServiceTypeIds");
                        humanDoctorSearchParamMap.put("doctorServiceTypeIds", doctorServiceTypeIds);
                    }
                }
                if (MapUtils.isNotEmpty(mappingInfo)) {
                    // 外部合作H5需要重置搜索接口场景code
                    param.setSceneCode("seoSearch");
                    // 外部合作H5只查询兼职医生
                    humanDoctorSearchParamMap.put("jobTypeIds", Lists.newArrayList(1));
                    humanDoctorSearchParamMap.put("sceneCode", "seoSearch");
                } else {
                    // 可能没有配置外部合作H5映射，按外部规则兜底
                    param.setSceneCode("seoSearch");
                    humanDoctorSearchParamMap.put("jobTypeIds", Lists.newArrayList(1));
                    humanDoctorSearchParamMap.put("sceneCode", "seoSearch");
                }
                // 宿豫医院接入判断
                if (Objects.equals("suyuHospital", param.getBusinessSource())) {
                    param.setSceneCode("suyuHospitalClientDoctorList");
                    if (Objects.nonNull(mappingInfo.get("orgunit"))) {
                        humanDoctorSearchParamMap.put("orgUnitList", Collections.singletonList(mappingInfo.get("orgunit").toString()));
                    }
                    humanDoctorSearchParamMap.put("sceneCode", "suyuHospitalClientDoctorList");
                    humanDoctorSearchParamMap.remove("jobTypeIds");
                }
            }
            if (CollectionUtil.isNotEmpty(param.getDiseaseIdList())) {
                List<String> diseaseIdList = new ArrayList<>();
                for (Long diseaseId : param.getDiseaseIdList()) {
                    diseaseIdList.add(String.valueOf(diseaseId));
                }
                humanDoctorSearchParamMap.put("diseaseIdList", diseaseIdList);
            }
            // 控制推荐医生个数
            humanDoctorSearchParamMap.put("recommendPageSize", 15);
            // 根据hyEntry换templateCode新逻辑开关
            if (true) {
                String template = getTemplateByHyEntry(param.getHyEntry());
                if (StringUtil.isNotBlank(template)) {
                    humanDoctorSearchParamMap.put("templateCode", template);
                }
            } else {
                String template = getTemplate(param.getHyEntry(), param.getUserPin());
                if (StringUtil.isNotBlank(template)) {
                    humanDoctorSearchParamMap.put("templateCode", template);
                }
            }
            Map<String, List<String>> aiQAFeatureMap = getAIQAFeture(param.getTreeId(),param.getNodeId());
            if (MapUtils.isNotEmpty(aiQAFeatureMap)){
                humanDoctorSearchParamMap.put("aiQAFeatureMap", aiQAFeatureMap);
                humanDoctorSearchParamMap.put("aiQAFeatureMapVersion", "v1-test");
                if (aiQAFeatureMap.containsKey("默认科室")){
                    humanDoctorSearchParamMap.put("secondDepartNameList", aiQAFeatureMap.get("默认科室"));
                }
            }
            String tempQuery = getDefAITree(param.getTreeId(),param.getNodeId());
            if (StringUtil.isNotBlank(tempQuery)){
                humanDoctorSearchParamMap.put("querySentence",tempQuery);
            }
            return humanDoctorSearchParamMap;
        } catch (Exception e) {
            logger.error("FrontFassGetHumanDoctorSearchParamScript->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表构建查询搜索接口入参脚本FrontFassGetHumanDoctorSearchParamScript异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
        return null;
    }

    private String getDefAITree(String treeId, String nodeId) {
        String tempQuery = null;
        if (StringUtil.isAnyBlank(treeId,nodeId)){
            return tempQuery;
        }
        Map<String, List<String>> aiQAFeatureMap = new HashMap<>();
        AIGuideBo aiGuideBo = rpcAIGuideBo(treeId);
        if (aiGuideBo == null || aiGuideBo.getTree() == null) {
            return tempQuery;
        }
        AIGuideTree tree = aiGuideBo.getTree();
        AIGuideTree currentNode = getCurrentNode(tree.getNode(), nodeId);
        logger.info("AIsousuoGetNodeId->run,nodeId={},currentNode={}", nodeId,JSONObject.toJSONString(currentNode));
        if("默认决策树".equals(aiGuideBo.getQuery()) && Objects.nonNull(currentNode) && nodeId.equals(currentNode.getNodeId()) && StringUtil.isNotBlank(currentNode.getNodeName())){
            tempQuery = currentNode.getNodeName();
        }
        logger.info("TestDataFass->id:{},aiQAFeatureMap:{}",nodeId,JsonUtil.toJSONString(aiQAFeatureMap));
        return tempQuery;
    }

    /**
     * 通过hyEntry查询模版code
     * @param hyEntry hyEntry
     * @return templateCode
     */
    private String getTemplateByHyEntry(String hyEntry) {
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "search_doctor_list_hyentry_template_mapping_new");
        if (StringUtil.isBlank(duccConfig)) {
            logger.error("FrontFassGetHumanDoctorSearchParamScript->getTemplateByHyEntry->duccConfig is null");
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(duccConfig);
        if (!jsonObject.containsKey("hyEntryTemplateMappingNewList")) {
            logger.error("FrontFassGetHumanDoctorSearchParamScript->getTemplateByHyEntry->水滴配置缺少模版配置！");
            return null;
        }
        JSONArray array = jsonObject.getJSONArray("hyEntryTemplateMappingNewList");
        if (Objects.isNull(array) || array.isEmpty()) {
            logger.error("FrontFassGetHumanDoctorSearchParamScript->getTemplateByHyEntry->水滴配置模版配置缺少数据！");
            return null;
        }
        for (int i = 0; i < array.size(); i++) {
            JSONObject itemJson = array.getJSONObject(i);
            if (Objects.equals(itemJson.getString("hyEntry"), hyEntry)) {
                return itemJson.getString("template");
            }
        }
        return null;
    }

    private Map<String, List<String>> getAIQAFeture(String treeId, String nodeId) {
        if (StringUtil.isAnyBlank(treeId,nodeId)){
            return null;
        }
        Map<String, List<String>> aiQAFeatureMap = new HashMap<>();
        AIGuideBo aiGuideBo = rpcAIGuideBo(treeId);
        if (aiGuideBo == null || aiGuideBo.getTree() == null) {
            return null;
        }
        AIGuideTree tree = aiGuideBo.getTree();
        AIGuideTree currentNode = getCurrentNode(tree.getNode(), nodeId);
        logger.info("AIsousuoGetNodeId->run,nodeId={},currentNode={}", nodeId,JSONObject.toJSONString(currentNode));
        if(Objects.nonNull(currentNode) && nodeId.equals(currentNode.getNodeId()) && currentNode.getRule() != null){
            try {
                aiQAFeatureMap = (Map<String, List<String>>) currentNode.getRule();
            } catch (Exception e) {
                logger.error("getAIQAFeture->类型转换error,nodeId={},currentNode={}", nodeId,JSONObject.toJSONString(currentNode.getRule()),e);
            }
        }
        logger.info("TestDataFass->id:{},aiQAFeatureMap:{}",nodeId,JsonUtil.toJSONString(aiQAFeatureMap));
        return aiQAFeatureMap;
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

    private AIGuideBo rpcAIGuideBo(String treeId) {
        AIGuideBo aiGuideBo = null;
        String treeIdCacheKey = RedisConstant.TREE_ID_CACHE_KEY_PREFIX + treeId;
        String aiGuideBoStr = jimRedisService.get(treeIdCacheKey);
        if (StringUtil.isNotBlank(aiGuideBoStr) && !"-1".equals(aiGuideBoStr)) {
            jimRedisService.expire(treeIdCacheKey, 5 * 60);
            aiGuideBo = convertedToAIGuideBo(aiGuideBoStr);
            return aiGuideBo;
        }
        SearchRequest searchRequest = new SearchRequest("ai_search_guide_index");
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.filter(QueryBuilders.matchQuery("env", env));
        // 构造查询请求，直接根据query词查询
        boolQueryBuilder.filter(QueryBuilders.matchQuery("treeId", treeId));

        searchRequest.source().query(boolQueryBuilder);
        // 执行搜索请求
        SearchResponse searchResponse = null;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            logger.error("rpcAIGuideBo->es->error,treeId={}",treeId,e);
        }
        SearchHit[] searchHits = searchResponse.getHits().getHits();
        String sourceAsString = "-1";
        if (ArrayUtils.isNotEmpty(searchHits) && Objects.nonNull(searchHits[0])){
            sourceAsString = searchHits[0].getSourceAsString();
            if (StringUtil.isNotBlank(sourceAsString)){
                aiGuideBo = convertedToAIGuideBo(sourceAsString);
            }
        }
        jimRedisService.setEx(treeIdCacheKey, sourceAsString, 5, TimeUnit.MINUTES);
        return aiGuideBo;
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

    private Division getDivison(Object lng, Object lat) {
        if (Objects.isNull(lng) || Objects.isNull(lat)) {
            return null;
        }
        Double lngConv = null;
        Double latConv = null;
        try {
            lngConv = Double.valueOf(lng.toString());
            latConv = Double.valueOf(lat.toString());
        } catch (Exception e) {
            logger.info("FrontFassGetHumanDoctorSearchParamScript,经纬度 格式不对:{},{}", lng, lat);
            return null;
        }
        P2pServiceRequest request = new P2pServiceRequest();
        request.setLongitude(lngConv);
        request.setLatitude(latConv);
        request.setLbsType(LbsTypeEnum.JD_TYPE);
        return lbsServiceRpc.getDivisionByP2p(request);
    }

    /**
     * 获取hyEntry对应的搜索排序模板
     *
     * @param hyEntry
     * @param userPin
     * @return
     */
    private String getTemplate(String hyEntry, String userPin) {
        // 执行实验
        String expPin = Objects.nonNull(userPin) ? userPin : "_KfXy90cwpV~0AId0FdM";
        PageTouchstoneResult pageTouchstoneResult = grayscaleService.pageTouchstone(expPin, "doctorListFastCard", null, true);
        Boolean grayscaleResultBool = pageTouchstoneResult.getGrayscaleResultBool();
        String duccConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "search_doctor_list_hyentry_template_mapping");
        // 实验结果-走新
        if (Objects.nonNull(grayscaleResultBool) && grayscaleResultBool) {
            if (StringUtil.isNotBlank(duccConfig)) {
                JSONObject jsonObject = JsonUtil.parseObject(duccConfig);
                if (jsonObject.containsKey("hyEntryTemplateMappingNewList")) {
                    JSONArray array = jsonObject.getJSONArray("hyEntryTemplateMappingNewList");
                    if (Objects.nonNull(array) && array.size() > 0) {
                        for (int i = 0; i < array.size(); i++) {
                            JSONObject itemJson = array.getJSONObject(i);
                            // 配置中能找到，返回配置的位置
                            if (Objects.equals(itemJson.getString("hyEntry"), hyEntry)) {
                                return itemJson.getString("template");
                            }
                        }
                    }
                }
                // 没找到返回null
                return null;
            }
        } else {
            // 实验结果-走老
            // 默认位置
            JSONObject jsonObject = JsonUtil.parseObject(duccConfig);
            if (jsonObject.containsKey("hyEntryTemplateMappingList")) {
                JSONArray array = jsonObject.getJSONArray("hyEntryTemplateMappingList");
                if (Objects.nonNull(array) && array.size() > 0) {
                    for (int i = 0; i < array.size(); i++) {
                        JSONObject itemJson = array.getJSONObject(i);
                        // 配置中能找到，返回配置的位置
                        if (Objects.equals(itemJson.getString("hyEntry"), hyEntry)) {
                            return itemJson.getString("template");
                        }
                    }
                }
            }
        }

        return null;
    }
}

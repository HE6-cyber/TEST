package com.jd.newnethp.diag.front.center.script.doctorfilterbar;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.FilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.TextDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.patient.base.DepartmentService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.rpc.disease.DiseaseServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.TenantLineDepartQuery;
import groovy.lang.Binding;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 获取所有部门
 * @author yaohongwei1
 * DoctorFilterBarAllDepartment
 * @date 2023/5/6 11:00
 */
public class DoctorFilterBarAllDepartment extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private DepartmentRpc departmentRpc;
    @Autowired
    private BusinessSourceService businessSourceService;
    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;
    @Autowired
    private DiseaseServiceRpc diseaseServiceRpc;

    private final Logger logger = LoggerFactory.getLogger(getClass());
    private static String configStr = "";
    private static JSONObject configJson;
    static {
        configJson = JsonUtil.parseObject(configStr);
    }

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorFilterBarAllDepartment script->binging={}", JsonUtil.toJSONString(binding));
        Integer channel = null;
        String tenantId = null;
        String businessSource = null;

        DoctorFilterBarDTO doctorFilterBarDTO = null;
        if (Objects.nonNull(binding.getVariable("channel"))) {
            channel = (Integer) binding.getVariable("channel");
        }

        if (Objects.nonNull(binding.getVariable("doctorFilterBarDTO"))) {
            doctorFilterBarDTO = (DoctorFilterBarDTO) binding.getVariable("doctorFilterBarDTO");
        }
        //租户
        if (Objects.nonNull(binding.getVariable("tenantId"))) {
            tenantId = (String) binding.getVariable("tenantId");
        }
        if (Objects.nonNull(binding.getVariable("businessSource"))) {
            businessSource = (String) binding.getVariable("businessSource");
        }

        String userPin = (String) binding.getVariable("userPin");

        //支持多租户
        String bar = null;
        if(StringUtils.isNotBlank(tenantId) ) {
            bar = getBarByTenantId(tenantId.trim());
        }
        //默认公域
        if (StringUtils.isEmpty(bar)) {
            bar = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_LIST_FILTER_BAR);
        }
        if (StringUtils.isEmpty(bar)) {
            return doctorFilterBarDTO;
        }


        JSONObject barJson = JsonUtil.parseObject(bar);
        // 所有部门
        List<AllDepartmentDTO> allDepartment = null;
        if (StringUtils.isNotBlank(tenantId) ) {
            allDepartment  = getAllDepartmentByTenantId(tenantId);
        }else {
            //原有逻辑
            allDepartment = getAllDepartment();
        }

        List<TextDTO> doctorSortBar = JsonUtil.parseArray(barJson.getString("doctorSortBar"), TextDTO.class);
        FilterBarDTO doctorFilterBar = JsonUtil.parseObject(barJson.getString("doctorFilterBar"), FilterBarDTO.class);
        List<TextDTO> hospitalSortBar = JsonUtil.parseArray(barJson.getString("hospitalSortBar"), TextDTO.class);
        FilterBarDTO hospitalFilterBar = JsonUtil.parseObject(barJson.getString("hospitalFilterBar"), FilterBarDTO.class);
        // 根据业务来源控制服务筛选，后续替换为studio
        if (Objects.nonNull(businessSource)) {
            QueryBusinessSourceMappingInfoParam queryBusinessSourceMappingInfoParam = new QueryBusinessSourceMappingInfoParam();
            queryBusinessSourceMappingInfoParam.setBusinessSource(businessSource);
            Map<String, Object> mappingInfo = businessSourceService.queryBusinessSourceMappingInfo(queryBusinessSourceMappingInfoParam);
            if (MapUtils.isNotEmpty(mappingInfo) && Objects.nonNull(mappingInfo.get("serviceTypesStr"))) {
                doctorFilterBar.setServiceTypes(JsonUtil.parseArray(mappingInfo.get("serviceTypesStr").toString(), TextDTO.class));
            } else {
                String serviceTypesStr = "[{\"value\":1,\"name\":\"图文问诊\"},{\"value\":1009,\"name\":\"限次图文\"},{\"value\":3,\"name\":\"电话问诊\"}]";
                doctorFilterBar.setServiceTypes(JsonUtil.parseArray(serviceTypesStr, TextDTO.class));
            }
            doctorFilterBar.setSelfEmployedDoc(null);
            if (Objects.equals("suyuHospital", businessSource)) {
                doctorFilterBar.setHospitalGrade(null);
                hospitalFilterBar.setHospitalGrade(null);
                doctorFilterBar.setOpenRx(null);
            }
        }
        if (channel != null && channel == 7 && !ObjectUtils.isEmpty(doctorFilterBar) && !ObjectUtils.isEmpty(doctorFilterBar.getServiceTypes())) {
            doctorFilterBar.getServiceTypes().remove(1);
        }

        List<Map<String, Object>> departmentAndDiseaseList = getDepartmentAndDiseaseList(tenantId);
        logger.info("DoctorFilterBarAllDepartment->run->departmentAndDiseaseList:{}", JsonUtil.toJSONString(departmentAndDiseaseList));
        List<Map<String, Object>> commonDiseaseList = getCommonDiseaseList(userPin, tenantId);
        logger.info("DoctorFilterBarAllDepartment->run->commonDiseaseList:{}", JsonUtil.toJSONString(commonDiseaseList));

        dealDisease(departmentAndDiseaseList, commonDiseaseList);
        logger.info("DoctorFilterBarAllDepartment->run->departmentAndDiseaseList:{}, commonDiseaseList:{}", JsonUtil.toJSONString(departmentAndDiseaseList), JsonUtil.toJSONString(commonDiseaseList));

        doctorFilterBarDTO.setDepartment(allDepartment);
        doctorFilterBarDTO.setDoctorSortBar(doctorSortBar);
        doctorFilterBarDTO.setHospitalSortBar(hospitalSortBar);
        doctorFilterBarDTO.setHospitalFilterBar(hospitalFilterBar);
        logger.info("DoctorFilterBarAllDepartment doctorFilterBar={}", JsonUtil.toJSONString(doctorFilterBar));
        doctorFilterBarDTO.setDoctorFilterBar(doctorFilterBar);
        doctorFilterBarDTO.setDepartmentAndDiseaseList(departmentAndDiseaseList);
        doctorFilterBarDTO.setCommonDiseaseList(commonDiseaseList);

        logger.info("DoctorFilterBarAllDepartment doctorFilterBarDTO={}", JsonUtil.toJSONString(doctorFilterBarDTO));
        return doctorFilterBarDTO;
    }

    /**
     * 从水滴运营后台获取科室和疾病列表
     * @param tenantId
     * @return
     */
    private List<Map<String, Object>> getDepartmentAndDiseaseList(String tenantId) {
        if (StringUtil.isBlank(tenantId)) {
            tenantId = "JD8888";
        }
        String stringConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "doctor_search_filter_depart_disease_" + tenantId);
        JSONObject jsonObject = JSONObject.parseObject(stringConfig);
        JSONArray array = jsonObject.getJSONArray("department");
        List<Map<String, Object>> list = (List<Map<String, Object>>) CovertResultUtil.getFinalResult(array);
        return list;
    }

    /**
     * 从算法获取常见疾病
     * @param userPin
     * @return
     */
    private List<Map<String, Object>> getCommonDiseaseList(String userPin, String tenantId) {
        try {
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("pin", userPin);
            paramMap.put("sortItem", 3);
//        Map<String, Object> extMap = new HashMap<>();
//        extMap.put("")
            String sceneCode = "diseaseComDoctorSearch";
            if (Objects.equals("JD1000", tenantId)) {
                sceneCode = "diseaseComYFTDoctorSearch";
            }
            Map<String, Object> map = unifiedSearchPortalExportRpc.search(sceneCode, paramMap);
            logger.info("DoctorFilterBarAllDepartment->getCommonDiseaseList->userPin:{}, map:{}", userPin, JsonUtil.toJSONString(map));
            List<Map<String, Object>> diseaseList = (List<Map<String, Object>>) map.get("diseaseInfoList");
            return diseaseList;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /**
     * 处理科室和疾病列表，这些疾病的名称需要从主数据查
     * 处理常见疾病，这些疾病只有id，名称需要从主数据查
     * @param departmentAndDiseaseList
     * @param commonDiseaseList
     */
    private void dealDisease(List<Map<String, Object>> departmentAndDiseaseList, List<Map<String, Object>> commonDiseaseList) {
        if (CollectionUtil.isEmpty(departmentAndDiseaseList)) {
            // departmentAndDiseaseList为空就不用继续处理了
            return;
        }
        // 构造一个虚拟疾病对象
        Map disease0Map = new HashMap();
        disease0Map.put("diseaseId", -1);
        disease0Map.put("diseaseName", "不限疾病");

        // 先处理真实存在的一级科室数据，这些一级科室是真实数据不是虚构的，在二级科室列表的0号位置插入一条虚拟科室数据，id为-1，departName为不限科室，diseaseList为该一级科室下所有二级科室下的疾病列表，由于不同二级科室下的疾病可能有重复，所以按diseaseId去重，保证一级科室下不会出现重复疾病
        // 循环一级科室
        for (Map<String, Object> firstDepartItem : departmentAndDiseaseList) {
            // firstDepartDiseaseList代表某个一级科室下的所有二级科室下的疾病列表的和
            List<Map> firstDepartDiseaseList = new ArrayList<>();
            // 一级科室下所有疾病id，用于去重
            Set<Integer> diseaseIdSet = new HashSet<>();
            List<Map<String, Object>> secondDepartList = (List<Map<String, Object>>) firstDepartItem.get("subDepartList");
            // 循环二级科室
            if (CollectionUtil.isNotEmpty(secondDepartList)) {
                for (Map<String, Object> secondDepartItem : secondDepartList) {
                    List<Map<String, Object>> diseaseList = (List<Map<String, Object>>) secondDepartItem.get("diseaseList");
                    if (CollectionUtil.isNotEmpty(diseaseList)) {
                        // 循环疾病
                        for (Map<String, Object> diseaseMap : diseaseList) {
                            Integer diseaseId = (Integer) diseaseMap.get("diseaseId");
                            if (Objects.nonNull(diseaseId) && !diseaseIdSet.contains(diseaseId)) {
                                firstDepartDiseaseList.add(diseaseMap);
                                diseaseIdSet.add(diseaseId);
                            }
                        }
                        // 已经将这个二级科室下的疾病全部拿走了，再在0号位置插入一个虚拟的名为不限疾病的疾病。在这个时机插入，就保证上面提取二级科室下所有疾病时不会提取到虚拟疾病
                        diseaseList.add(0, disease0Map);
                    }

                }
            }
            if (CollectionUtil.isNotEmpty(firstDepartDiseaseList)) {
                // 一级科室下的所有疾病的列表的0号位置也加一个不限疾病
                firstDepartDiseaseList.add(0, disease0Map);
                Map<String, Object> map0 = new HashMap<>();
                map0.put("id", -1);
                map0.put("departName", "不限科室");
                map0.put("diseaseList", firstDepartDiseaseList);
                secondDepartList.add(0, map0);
            }
        }


        Set<Long> diseaseIdSet = new HashSet<>();
        // 循环科室拿到所有的疾病id，ducc配置的科室下的疾病不再查疾病接口获取名称，直接用配置的疾病名称
        logger.info("DoctorFilterBarAllDepartment->dealDisease->commonDiseaseList:{}", JsonUtil.toJSONString(commonDiseaseList));
        // 热门疾病查询疾病接口获取疾病名称
        if (CollectionUtil.isNotEmpty(commonDiseaseList)) {
            List<Long> diseaseIdList = commonDiseaseList.stream().map(e -> Long.valueOf((String) e.get("diseaseId"))).collect(Collectors.toList());
            diseaseIdSet.addAll(diseaseIdList);
        }
        logger.info("DoctorFilterBarAllDepartment->dealDisease->diseaseIdSet:{}", JsonUtil.toJSONString(diseaseIdSet));
        // 通过前面拿到的所有疾病id批量查询疾病信息
//        List<DiseaseAndRelatedInfoBo> diseaseList = diseaseServiceRpc.queryDiseaseInfoByDiseaseId(diseaseIdSet);
//        logger.info("DoctorFilterBarAllDepartment->dealDisease->diseaseList:{}", JsonUtil.toJSONString(diseaseList));
//        if (CollectionUtil.isNotEmpty(diseaseList)) {
//            Map<Long, String> diseaseMap = diseaseList.stream().collect(Collectors.toMap(e -> e.getDiseaseBaseBo().getDiseaseId(), e -> e.getDiseaseBaseBo().getDiseaseName(), (k1, k2) -> k1));
//            // 循环两级科室，设置疾病名称
//            if (CollectionUtil.isNotEmpty(commonDiseaseList)) {
//                for (int i = commonDiseaseList.size() - 1; i >= 0; i--) {
//                    Map<String, Object> commonDisease = commonDiseaseList.get(i);
//                    Long diseaseId = Long.valueOf((String) commonDisease.get("diseaseId"));
//                    logger.info("DoctorFilterBarAllDepartment->dealDisease->diseaseId:{}", diseaseId);
//                    if (diseaseMap.containsKey(diseaseId)) {
//                        commonDisease.put("diseaseName", diseaseMap.get(diseaseId));
//                    } else {
//                        commonDiseaseList.remove(i);
//                    }
//                }
//            }
//        } else {
//            // 查不到任何疾病，移除所有常见疾病（也就是前端不显示常见疾病），科室和疾病就按照水滴后台配置的展示
//            logger.info("DoctorFilterBarAllDepartment->dealDisease->clean");
//            if (CollectionUtil.isNotEmpty(commonDiseaseList)) {
//                commonDiseaseList.clear();
//            }
//        }
    }

    /**
     * 所有部门
     *
     * @return
     */
    private List<AllDepartmentDTO> getAllDepartment() {
        // 所有部门
        List<AllDepartmentDTO> allDepartment = departmentService.getAllDepartment();
        Optional.ofNullable(allDepartment).ifPresent(a -> {
            long i = -1;
            for (AllDepartmentDTO allDepartmentDTO : a) {
                if (CollectionUtils.isEmpty(allDepartmentDTO.getSubDepartList())) {
                    continue;
                }
                allDepartmentDTO.getSubDepartList().add(0,new AllDepartmentDTO.Builder().id(i--).departName("全部科室").build());

            }
            a.add(0,new AllDepartmentDTO.Builder().id(0L).departName("科室")
                    .subDepartList(Lists.newArrayList(new AllDepartmentDTO.Builder().id(0L).departName("全部科室").build()))
                    .build());
        });
        // 添加全部部门标签
        return allDepartment;
    }

    /**
     * 根据租户查询科室
     * @param tenantId
     * @return
     */
    private List<AllDepartmentDTO> getAllDepartmentByTenantId(String  tenantId) {
        // 所有部门
        TenantLineDepartQuery tenantLineDepartQuery = new TenantLineDepartQuery();
        tenantLineDepartQuery.setTenantCode(tenantId);
        tenantLineDepartQuery.setPatientVisible(1);
        List<TenantLineDepartClientDTO> tenantLineDepartClientDTOS = departmentRpc.queryTenantLineDepartsByQuery(tenantLineDepartQuery);
        List<AllDepartmentDTO> allDepartment = new ArrayList<>();
        if (CollectionUtil.isEmpty(tenantLineDepartClientDTOS)) {
            return null;
        }
        for (TenantLineDepartClientDTO departmentDTO : tenantLineDepartClientDTOS) {
            allDepartment.add(buildAllDepartmentDTOFromTenantLineDepartClientDTO(departmentDTO));
        }

        Optional.ofNullable(allDepartment).ifPresent(a -> {
            long i = -1;
            for (AllDepartmentDTO allDepartmentDTO : a) {
                if (CollectionUtils.isEmpty(allDepartmentDTO.getSubDepartList())) {
                    continue;
                }
                allDepartmentDTO.getSubDepartList().add(0,new AllDepartmentDTO.Builder().id(i--).departName("全部科室").build());

            }
            a.add(0,new AllDepartmentDTO.Builder().id(0L).departName("科室")
                    .subDepartList(Lists.newArrayList(new AllDepartmentDTO.Builder().id(0L).departName("全部科室").build()))
                    .build());
        });
        // 添加全部部门标签
        return allDepartment;
    }


    /**
     * 构建转换对象
     * @param tenantLineDepartClientDTO
     * @return departmentDTO
     */
    private AllDepartmentDTO buildAllDepartmentDTOFromTenantLineDepartClientDTO(TenantLineDepartClientDTO tenantLineDepartClientDTO) {
        if (tenantLineDepartClientDTO == null) {
            return null;
        }

        AllDepartmentDTO allDepartmentDTO = new AllDepartmentDTO();
        allDepartmentDTO.setId(tenantLineDepartClientDTO.getId());
        allDepartmentDTO.setDepartName(tenantLineDepartClientDTO.getDepartName());
        allDepartmentDTO.setDepartLevel(tenantLineDepartClientDTO.getDepartLevel());
        List<TenantLineDepartClientDTO> subList = tenantLineDepartClientDTO.getSubDepartList();

        if (!CollectionUtil.isEmpty(subList)) {
            List<AllDepartmentDTO> allDepartmentSubList = new ArrayList<>();
            allDepartmentDTO.setSubDepartList(allDepartmentSubList);
            for (TenantLineDepartClientDTO dto : subList) {
                allDepartmentSubList.add(buildAllDepartmentDTOFromTenantLineDepartClientDTO(dto));
            }
        }
        return allDepartmentDTO;

    }

    /**
     * 根据租户获取搜索栏配置
     * @param tenantId
     * @return
     */
    private String getBarByTenantId(String tenantId) {
        JSONObject jsonObject = JSONObject.parseObject(getBarConfig());
        String  tenantIdStr = jsonObject.getString(tenantId);
        logger.info("getBarByTenantId-tenantIdStr={}", tenantIdStr);
        return tenantIdStr;
    }


    private String getBarConfig() {
        return "{\"JD1000\":{\"doctorSortBar\":[{\"value\":1,\"name\":\"综合排序\"},{\"value\":2,\"name\":\"接诊人次优先\"},{\"value\":3,\"name\":\"好评优先\"},{\"value\":5,\"name\":\"响应速度优先\"}],\"doctorFilterBar\":{\"hospitalGrade\":\"三甲\",\"famous\":\"名医\",\"openRx\":\"可处方\",\"local\":\"本地\",\"serviceTypes\":[{\"value\":1,\"name\":\"图文问诊\"},{\"value\":3,\"name\":\"电话问诊\"},{\"value\":2,\"name\":\"视频问诊\"},{\"value\":19,\"name\":\"门诊加号\",\"fastFilter\":true,\"fastFilterSort\":4}],\"doctorTitleFilterName\":\"职称\",\"doctorTitles\":[{\"value\":1,\"name\":\"主任医师\"},{\"value\":2,\"name\":\"副主任医师\"},{\"value\":3,\"name\":\"主治医师\"},{\"value\":4,\"name\":\"住院医师\"}],\"numberRanges\":[{\"min\":0,\"max\":30,\"name\":\"0-30\"},{\"min\":31,\"max\":60,\"name\":\"31-60\"},{\"min\":61,\"max\":100,\"name\":\"61-100\"},{\"min\":100,\"name\":\"100以上\"}]},\"hospitalSortBar\":[{\"value\":1,\"name\":\"综合排序\"},{\"value\":2,\"name\":\"离我最近\"}],\"hospitalFilterBar\":{\"publicHospital\":\"公立医院\",\"register\":\"可挂号\",\"hospitalGrade\":\"三甲医院\"}}}";
    }
}

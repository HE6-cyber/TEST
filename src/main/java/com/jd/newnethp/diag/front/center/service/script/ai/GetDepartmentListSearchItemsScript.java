package com.jd.newnethp.diag.front.center.service.script.ai;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.CovertResultUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.rpc.search.UnifiedSearchPortalExportRpc;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.TenantLineDepartQuery;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * AI京医智能体融合页面，获取科室列表搜索项脚本
 *
 * @author pengdeman
 */
public class GetDepartmentListSearchItemsScript extends SingletonScript {

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DepartmentRpc departmentRpc;
    @Autowired
    private JimRedisService jimRedisService;
    @Autowired
    private UnifiedSearchPortalExportRpc unifiedSearchPortalExportRpc;

    @Override
    public Object run(Binding binding) {
        Map result = new HashMap<>();
        Map<Long, Set<Long>> aiDoctorDepartmentInfoResult = new HashMap<>();
        String aiDoctorDepartmentCache = jimRedisService.get("ai_doctor_department_cache");
        if (StringUtil.isNotBlank(aiDoctorDepartmentCache)) {
            aiDoctorDepartmentInfoResult = JsonUtil.parseObject(aiDoctorDepartmentCache, new TypeReference<Map<Long, Set<Long>>>(){});
        }
        String tenantId = binding.hasVariable("tenantId") ? binding.getVariable("tenantId").toString() : "JD8888";
        String filterType = binding.hasVariable("filterType") ? binding.getVariable("filterType").toString() : "default";

        if (Objects.equals("default", filterType)) {
            List<Map<String, Object>> departmentByDripworks = getAllDepartmentByDripworks(tenantId);
            result.put("departmentList", departmentByDripworks);
            List<Map<String, Object>> hotDepartmentList = getHotDepartmentListBySearch();
            result.put("hotDepartmentList", hotDepartmentList);
        } else if (Objects.equals("ai", filterType)) {
            Map<Long, String> firstDepartmentIdNameMap = new HashMap<>();
            List<Map<String, Object>> departmentByDripworks = getAiAllDepartmentByDripworks(tenantId, aiDoctorDepartmentInfoResult, firstDepartmentIdNameMap);
            result.put("departmentList", departmentByDripworks);
            List<Map<String, Object>> hotDepartmentList = getHotDepartmentList(aiDoctorDepartmentInfoResult, firstDepartmentIdNameMap);
            result.put("aiHotDepartmentList", hotDepartmentList);
        }

        return result;
    }

    /**
     * 从垂搜接口获取快捷筛选科室信息
     *
     * @return
     */
    private List<Map<String, Object>> getHotDepartmentListBySearch() {
        try {
            Map param = new HashMap<>();
            param.put("pageIndex", 1);
            param.put("pageSize", 20);
            Map<String, Object> data = unifiedSearchPortalExportRpc.search("internetHomeDeptList", param);
            if (MapUtils.isEmpty(data)) {
                return null;
            }
            Map<String, Object> recommendDep = new HashMap<>();
            recommendDep.put("departName","推荐");
            recommendDep.put("departId","-1");
            recommendDep.put("departLevel","2");
            recommendDep.put("firstDepartId","-1");
            List<Map<String, Object>> deptInfoList = new ArrayList<>();
            deptInfoList.add(recommendDep);
            List<Map<String, Object>> deptInfoListResult = (List<Map<String, Object>>) data.get("deptInfoList");
            for (Map<String, Object> deptInfo : deptInfoListResult) {
                String deptId = (String) deptInfo.get("departId");
                String departLevel = (String) deptInfo.get("departLevel");
                String firstDepartId = (String) deptInfo.get("firstDepartId");
                if (StringUtil.isNotBlank(deptId) && StringUtil.isNotBlank(departLevel) && StringUtil.isNotBlank(firstDepartId)) {
                    deptInfo.put("departId", Integer.valueOf(deptId));
                    deptInfo.put("departLevel", Integer.valueOf(departLevel));
                    deptInfo.put("firstDepartId", Integer.valueOf(firstDepartId));
                    deptInfoList.add(deptInfo);
                }
            }
            return deptInfoList;
        } catch (Exception e) {
            logger.error("GetDepartmentListSearchItemsScript->getHotDepartmentListBySearch->error=", e);
        }
        return null;
    }

    /**
     * 从水滴获取科室信息
     * 复用垂搜科室筛选同个数据源
     *
     * @param tenantId 租户id
     * @return 科室信息
     */
    private List<Map<String, Object>> getAllDepartmentByDripworks(String tenantId) {
        String stringConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "doctor_search_filter_depart_disease_" + tenantId);
        JSONObject jsonObject = JSONObject.parseObject(stringConfig);
        JSONArray array = jsonObject.getJSONArray("department");
        if (CollectionUtil.isEmpty(array)) {
            logger.error("GetDepartmentListSearchItemsScript->getAllDepartmentByDripworks->水滴配置的科室信息异常！array is null!");
            Profiler.businessAlarm("GetDepartmentListSearchItemsScript_error", String.format("从水滴获取科室配置异常！logId=%s, 脚本=%s", MDC.get(SystemConstant.RX_LOGID), "GetDepartmentListSearchItemsScript"));
            return null;
        }
        List<Map<String, Object>> departmentList = (List<Map<String, Object>>) CovertResultUtil.getFinalResult(array);
        if (CollectionUtil.isEmpty(departmentList)) {
            logger.error("GetDepartmentListSearchItemsScript->getAllDepartmentByDripworks->水滴配置的科室信息异常！array={}", JsonUtil.toJSONString(array));
            Profiler.businessAlarm("GetDepartmentListSearchItemsScript_error", String.format("从水滴获取科室配置异常！logId=%s, 脚本=%s", MDC.get(SystemConstant.RX_LOGID), "GetDepartmentListSearchItemsScript"));
            return null;
        }
        List<Map<String, Object>> allDepartmentListResult = new ArrayList<>();

        for (Map<String, Object> departmentItem : departmentList) {
            Map<String, Object> firstLevelDepartment = new HashMap<>();
            firstLevelDepartment.put("id", departmentItem.get("id"));
            firstLevelDepartment.put("departName", departmentItem.get("departName"));
            List<Map<String, Object>> subDepartmentList = (List<Map<String, Object>>) departmentItem.get("subDepartList");
            if (CollectionUtil.isNotEmpty(subDepartmentList)) {
                List<Map<String, Object>> subDepartmentListResult = new ArrayList<>();
                for (Map<String, Object> subDepartmentItem : subDepartmentList) {
                    Map<String, Object> subLevelDepartment = new HashMap<>();
                    subLevelDepartment.put("id", subDepartmentItem.get("id"));
                    subLevelDepartment.put("departName", subDepartmentItem.get("departName"));
                    subDepartmentListResult.add(subLevelDepartment);
                }
                Map<String, Object> map0 = new HashMap<>();
                map0.put("id", -1);
                map0.put("departName", "不限科室");
                subDepartmentListResult.add(0, map0);
                firstLevelDepartment.put("subDepartList", subDepartmentListResult);
            }
            if (CollectionUtil.isNotEmpty(subDepartmentList)) {
                allDepartmentListResult.add(firstLevelDepartment);
            } else {
                logger.error("GetDepartmentListSearchItemsScript->一级科室下不存在满足条件的二级科室！一级科室={}", departmentItem.get("departName"));
            }
        }

        // 不限科室构建
        Map<String, Object> firstDepartmentBuild = new HashMap<>();
        firstDepartmentBuild.put("id", -1);
        firstDepartmentBuild.put("departName", "不限科室");
        List<Map<String, Object>> subDepartmentListBuild = new ArrayList<>();
        Map<String, Object> subDepartmentBuild = new HashMap<>();
        subDepartmentBuild.put("id", -1);
        subDepartmentBuild.put("departName", "不限科室");
        subDepartmentListBuild.add(subDepartmentBuild);
        firstDepartmentBuild.put("subDepartList", subDepartmentListBuild);
        allDepartmentListResult.add(0, firstDepartmentBuild);

        return allDepartmentListResult;
    }

    /**
     * ai医生搜索从水滴获取科室信息
     *
     * @param tenantId 租户id
     * @param aiDoctorDepartmentInfoResult 数字人科室集合
     * @param firstDepartmentIdNameMap 一级科室id和名称映射
     * @return 科室信息
     */
    private List<Map<String, Object>> getAiAllDepartmentByDripworks(String tenantId, Map<Long, Set<Long>> aiDoctorDepartmentInfoResult, Map<Long, String> firstDepartmentIdNameMap) {
        String stringConfig = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, "doctor_search_filter_depart_disease_" + tenantId);
        JSONObject jsonObject = JSONObject.parseObject(stringConfig);
        JSONArray array = jsonObject.getJSONArray("department");
        if (CollectionUtil.isEmpty(array)) {
            logger.error("GetDepartmentListSearchItemsScript->getAiAllDepartmentByDripworks->ai医生搜索水滴配置的科室信息异常！array is null!");
            Profiler.businessAlarm("GetDepartmentListSearchItemsScript_error", String.format("ai医生搜索从水滴获取科室配置异常！logId=%s, 脚本=%s", MDC.get(SystemConstant.RX_LOGID), "GetDepartmentListSearchItemsScript"));
            return null;
        }
        List<Map<String, Object>> departmentList = (List<Map<String, Object>>) CovertResultUtil.getFinalResult(array);
        if (CollectionUtil.isEmpty(departmentList)) {
            logger.error("GetDepartmentListSearchItemsScript->getAiAllDepartmentByDripworks->ai医生搜索水滴配置的科室信息异常！array={}", JsonUtil.toJSONString(array));
            Profiler.businessAlarm("GetDepartmentListSearchItemsScript_error", String.format("ai医生搜索从水滴获取科室配置异常！logId=%s, 脚本=%s", MDC.get(SystemConstant.RX_LOGID), "GetDepartmentListSearchItemsScript"));
            return null;
        }
        List<Map<String, Object>> allDepartmentListResult = new ArrayList<>();

        for (Map<String, Object> departmentItem : departmentList) {
            if (!aiDoctorDepartmentInfoResult.containsKey(Long.parseLong(departmentItem.get("id").toString()))) {
                continue;
            }
            firstDepartmentIdNameMap.put(Long.parseLong(departmentItem.get("id").toString()), departmentItem.get("departName").toString());
            Map<String, Object> firstLevelDepartment = new HashMap<>();
            firstLevelDepartment.put("id", departmentItem.get("id"));
            firstLevelDepartment.put("departName", departmentItem.get("departName"));
            Set<Long> secondDepartmentCodeSet = aiDoctorDepartmentInfoResult.get(Long.parseLong(departmentItem.get("id").toString()));
            List<Map<String, Object>> subDepartmentList = (List<Map<String, Object>>) departmentItem.get("subDepartList");
            if (CollectionUtil.isNotEmpty(subDepartmentList)) {
                List<Map<String, Object>> subDepartmentListResult = new ArrayList<>();
                for (Map<String, Object> subDepartmentItem : subDepartmentList) {
                    if (!secondDepartmentCodeSet.contains(Long.parseLong(subDepartmentItem.get("id").toString()))) {
                        continue;
                    }
                    Map<String, Object> subLevelDepartment = new HashMap<>();
                    subLevelDepartment.put("id", subDepartmentItem.get("id"));
                    subLevelDepartment.put("departName", subDepartmentItem.get("departName"));
                    subDepartmentListResult.add(subLevelDepartment);
                }
                Map<String, Object> map0 = new HashMap<>();
                map0.put("id", -1);
                map0.put("departName", "不限科室");
                subDepartmentListResult.add(0, map0);
                firstLevelDepartment.put("subDepartList", subDepartmentListResult);
            }
            if (CollectionUtil.isNotEmpty(subDepartmentList)) {
                allDepartmentListResult.add(firstLevelDepartment);
            } else {
                logger.error("GetDepartmentListSearchItemsScript->ai医生搜索一级科室下不存在满足条件的二级科室！一级科室={}", departmentItem.get("departName"));
            }
        }

        // 不限科室构建
        Map<String, Object> firstDepartmentBuild = new HashMap<>();
        firstDepartmentBuild.put("id", -1);
        firstDepartmentBuild.put("departName", "不限科室");
        List<Map<String, Object>> subDepartmentListBuild = new ArrayList<>();
        Map<String, Object> subDepartmentBuild = new HashMap<>();
        subDepartmentBuild.put("id", -1);
        subDepartmentBuild.put("departName", "不限科室");
        subDepartmentListBuild.add(subDepartmentBuild);
        firstDepartmentBuild.put("subDepartList", subDepartmentListBuild);
        allDepartmentListResult.add(0, firstDepartmentBuild);

        return allDepartmentListResult;
    }


    /**
     * 获取最热门的科室信息
     *
     * @param aiDoctorDepartmentInfoResult 数字人科室集合
     * @param firstDepartmentIdNameMap 一级科室id和名称映射
     * @return 最热门的科室信息
     */
    private List<Map<String, Object>> getHotDepartmentList(Map<Long, Set<Long>> aiDoctorDepartmentInfoResult, Map<Long, String> firstDepartmentIdNameMap) {
        String configSecendDepartmentCodeList = "[4,13,69,34,33,3,11]";
        List<Long> hotDepartmentList = JsonUtil.parseArray(configSecendDepartmentCodeList, Long.class);

        List<Map<String, Object>> hotDepartmentListResult = new ArrayList<>();
        List<Long> aiDoctorSecondDepartmentCodeList = new ArrayList<>(aiDoctorDepartmentInfoResult.keySet());

        for (Long hotDepartmentCode : hotDepartmentList) {
            if (aiDoctorSecondDepartmentCodeList.contains(hotDepartmentCode)) {
                Map<String, Object> hotDepartment = new HashMap<>();
                hotDepartment.put("firstDepartId", hotDepartmentCode);
                hotDepartment.put("departName", firstDepartmentIdNameMap.get(hotDepartmentCode));
                hotDepartment.put("departLevel", 1);
                hotDepartmentListResult.add(hotDepartment);
            }
        }
        Map<String, Object> map0 = new HashMap<>();
        map0.put("firstDepartId", -1);
        map0.put("departName", "全部");
        map0.put("departLevel", 1);
        hotDepartmentListResult.add(0, map0);
        return hotDepartmentListResult;
    }


    /**
     * 查询全部科室信息
     *
     * @param tenantId 租户id
     * @param aiDoctorDepartmentInfoResult 数字人科室集合
     * @return 全部科室信息
     */
    private List<AllDepartmentDTO> getAllDepartmentByTenantId(String tenantId, Map<Long, Set<Long>> aiDoctorDepartmentInfoResult) {

        TenantLineDepartQuery tenantLineDepartQuery = new TenantLineDepartQuery();
        tenantLineDepartQuery.setTenantCode(tenantId);
        tenantLineDepartQuery.setPatientVisible(1);
        List<TenantLineDepartClientDTO> departList = departmentRpc.queryTenantLineDepartsByQuery(tenantLineDepartQuery);
        if (CollectionUtil.isEmpty(departList)) {
            logger.error("GetDepartmentListSearchItemsScript->getAllDepartmentByTenantId->查询科室列表为空！");
            return Collections.emptyList();
        }

        List<AllDepartmentDTO> allDepartments = new ArrayList<>();
        for (TenantLineDepartClientDTO departItem : departList) {
            if (aiDoctorDepartmentInfoResult.containsKey(departItem.getId())) {
                Set<Long> secondDepartmentCodeSet = aiDoctorDepartmentInfoResult.get(departItem.getId());
                AllDepartmentDTO firsLevelDepartment = new AllDepartmentDTO();
                firsLevelDepartment.setId(departItem.getId());
                firsLevelDepartment.setDepartName(departItem.getDepartName());
                firsLevelDepartment.setDepartLevel(departItem.getDepartLevel());
                List<TenantLineDepartClientDTO> subDepartmentList = departItem.getSubDepartList();
                if (CollectionUtil.isNotEmpty(subDepartmentList)) {
                    List<AllDepartmentDTO> subDepartments = new ArrayList<>();
                    for (TenantLineDepartClientDTO subItem : subDepartmentList) {
                        if (secondDepartmentCodeSet.contains(subItem.getId())) {
                            AllDepartmentDTO subDepartment = new AllDepartmentDTO();
                            subDepartment.setId(subItem.getId());
                            subDepartment.setDepartName(subItem.getDepartName());
                            subDepartment.setDepartLevel(subItem.getDepartLevel());
                            subDepartments.add(subDepartment);
                        }
                    }
                    firsLevelDepartment.setSubDepartList(subDepartments);
                }
                allDepartments.add(firsLevelDepartment);
            }
        }

        AtomicLong i = new AtomicLong(-1);
        allDepartments.forEach(allDepartmentDTO -> {
            if (CollectionUtil.isNotEmpty(allDepartmentDTO.getSubDepartList())) {
                allDepartmentDTO.getSubDepartList().add(0, new AllDepartmentDTO.Builder().id(i.getAndDecrement()).departName("全部科室").build());
            }
        });

        allDepartments.add(0, new AllDepartmentDTO.Builder().id(0L).departName("科室")
            .subDepartList(Collections.singletonList(new AllDepartmentDTO.Builder().id(0L).departName("全部科室").build()))
            .build());

        return allDepartments;
    }

}

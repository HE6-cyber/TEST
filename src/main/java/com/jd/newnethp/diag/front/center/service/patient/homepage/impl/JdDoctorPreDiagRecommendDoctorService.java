package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.generic.dto.GenericDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.docotrlist.DoctorListService;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.homepage.FloorElementService;
import com.jd.newnethp.diag.front.center.service.patient.homepage.domain.IMRecommendDoctorListItem;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 京医服务落地页-预问诊自营医生推荐医生
 *
 * @author pengdeman
 */
@Slf4j
@Service("jdDoctorRecommendDoctor")
public class JdDoctorPreDiagRecommendDoctorService implements FloorElementService {

    /**
     * 自营医生推荐泛化调用id
     */
    private static final String DOCTOR_RECOMMEND_GENERIC_ID = "20";

    @Autowired
    private GenericService genericService;

    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorListService doctorListService;

    @Override
    @SentinelResource(value = "jdDoctorRecommendDoctor", defaultFallback = "defaultFallback")
    @JProfiler(jKey = "newnethp-diag-front-center.JdDoctorPreDiagRecommendDoctorService.getElement", mState = {JProEnum.TP, JProEnum.FunctionError})
    public Object getElement(Map map) {
        // 场景值code校验 preDiagQuickRecommendDoctor
        if (Objects.isNull(map.get("sceneCode"))) {
            log.error("PreDiagRecommendDoctorServiceImpl -> getElement sceneCode is null");
            return null;
        }
        String userPin = Objects.isNull(map.get("pin")) ? null : map.get("pin").toString();
        // 泛化调用推荐接口
        List<DoctorRecommendRankDTO> recommendDoctors = genericCallRecommendDoctor(map);
        if (CollectionUtils.isEmpty(recommendDoctors)) {
            return null;
        }
        // 构建医生信息
        Map<Long, IMRecommendDoctorListItem> mapRecommendDoctor = buildRecommendDoctorInfo(recommendDoctors, userPin);
        if (MapUtils.isEmpty(mapRecommendDoctor)) {
            return null;
        }
        // 构建最终返回对象
        List<IMRecommendDoctorListItem> imRecommendDoctorListItems = new ArrayList<>();
        recommendDoctors.forEach(recommendDoctor -> {
            if(mapRecommendDoctor.containsKey(Long.parseLong(recommendDoctor.getDoctorId()))){
                imRecommendDoctorListItems.add(mapRecommendDoctor.get(Long.parseLong(recommendDoctor.getDoctorId())));
            } else {
                // 如果推荐出的医生没有图文问诊服务则不返回
                log.error("PreDiagRecommendDoctorServiceImpl -> getElement -> 该医生没有图文问诊服务，医生id={} ", recommendDoctor.getDoctorId());
            }
        });
        return imRecommendDoctorListItems;
    }

    /**
     * 泛化调用推荐医生接口
     *
     * @param map 入参
     * @return 推荐医生信息
     */
    private List<DoctorRecommendRankDTO> genericCallRecommendDoctor(Map map) {
        GenericDTO generic = new GenericDTO();
        generic.setGenericId(DOCTOR_RECOMMEND_GENERIC_ID);
        JSONObject paramsJson = new JSONObject();
        List<Object> params = new ArrayList<>();
        params.add(map.get("sceneCode").toString());
        map.put("recommendCount", map.get("doctorNum"));
        map.put("useScene", "jdDoctor");
        params.add(map);
        paramsJson.put("queryParam", params);
        generic.setGenericParam(paramsJson.toJSONString());
        log.info("JdDoctorPreDiagRecommendDoctorService -> getElement generic={}", JsonUtil.toJSONString(generic));
        Map<String,Object> resMap = genericService.getGenericResult(generic);
        log.info("JdDoctorPreDiagRecommendDoctorService -> getElement resMap={}", JsonUtil.toJSONString(resMap));
        if (resMap == null || resMap.get("resKey") == null) {
            return null;
        }
        return JSONArray.parseArray(resMap.get("resKey").toString(), DoctorRecommendRankDTO.class);
    }

    /**
     * 构建推荐医生信息
     *
     * @param recommendDoctors 推荐医生信息
     * @return Map<医生id, 医生信息>结构医生信息
     */
    private Map<Long, IMRecommendDoctorListItem> buildRecommendDoctorInfo(List<DoctorRecommendRankDTO> recommendDoctors, String userPin) {

        // 批量查询医生信息
        List<Long> doctorIds = recommendDoctors.stream().map(recommendDoctor -> Long.parseLong(recommendDoctor.getDoctorId())).collect(Collectors.toList());
        List<DoctorInfoClientDTO> doctorInfoClients = doctorSearchRpc.queryDoctorInfoByIdList(doctorIds, TenantTypeEnum.JD_JD.getCode());
        if (CollectionUtils.isEmpty(doctorInfoClients)) {
            return null;
        }

        // 组装请求参数，调用医生信息构建组件【医生列表的组件】
        List<DoctorListItemDTO> doctorListItems = Lists.newLinkedList();
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorInfoClients.forEach(doctorInfo -> {
            DoctorListItemDTO doctorListItem = new DoctorListItemDTO();
            doctorListItem.setDoctorId(doctorInfo.getDocId());
            doctorListItem.setExtendInfo(new ConcurrentHashMap<>());
            if (CollectionUtil.isNotEmpty(doctorInfo.getDoctorServiceInfoList())) {
                List<Services> servicesList = Lists.newArrayListWithCapacity(8);
                doctorInfo.getDoctorServiceInfoList().forEach(doctorServiceInfoClientDTO -> {
                    Services serviceInfo = new Services();
                    BeanUtil.copyProperties(doctorServiceInfoClientDTO, serviceInfo);
                    serviceInfo.setJdPrice(doctorServiceInfoClientDTO.getJdPrice().toString());
                    serviceInfo.setCurrentPrice(doctorServiceInfoClientDTO.getCurrentPrice().toString());
                    servicesList.add(serviceInfo);
                });
                doctorListItem.setServiceList(servicesList);
            }
            doctorListItems.add(doctorListItem);
        });
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.IM_RECOMMEND_DOCTOR_LIST, "");
        if (StringUtil.isBlank(stringConfig)) {
            return null;
        }
        Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
        if (MapUtils.isEmpty(configMap) || Objects.isNull(configMap.get(DoctorListConfigConstants.FLOOR_SHOW))) {
            return null;
        }
        List<String> doctorListComponentList = (List<String>) configMap.get(DoctorListConfigConstants.FLOOR_SHOW);
        doctorListSearchSuppor.setDoctorModuleList(doctorListComponentList);
        doctorListSearchSuppor.setDoctorListConfig(configMap);
        doctorListService.multithreadExecuteComponent(doctorListComponentList, doctorInfoClients, doctorListSearchSuppor, doctorListItems);
        log.info("JdDoctorPreDiagRecommendDoctorService->buildRecommendDoctorInfo->doctorListItems={}", JsonUtil.toJSONString(doctorListItems));
        if (CollectionUtil.isEmpty(doctorListItems)) {
            return null;
        }

        // 构建最终结构数据
        Map<Long, IMRecommendDoctorListItem> mapRecommendDoctor = Maps.newHashMapWithExpectedSize(doctorListItems.size());
        String traceId = recommendDoctors.get(0).getTraceId();
        for (DoctorListItemDTO doctorListItem : doctorListItems) {
            if (CollectionUtil.isEmpty(doctorListItem.getServiceList())) {
                continue;
            }
            IMRecommendDoctorListItem imRecommendDoctorListItem = new IMRecommendDoctorListItem();
            BeanUtil.copyProperties(doctorListItem, imRecommendDoctorListItem);
            imRecommendDoctorListItem.setTraceId(traceId);
            mapRecommendDoctor.put(doctorListItem.getDoctorId(),imRecommendDoctorListItem);
        }
        return mapRecommendDoctor;
    }

    public Object defaultFallback() {
        log.error("jdDoctorRecommendDoctor trigger current limiting");
        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_JD_DOCTOR_RECOMMEND_DOCTOR_KEY, System.currentTimeMillis(), "jdDoctorRecommendDoctor trigger current limiting");
        throw BusinessException.asBusinessException(AppBusinessErrorCode.SERVICE_LIMIT);
    }
}

package com.jd.newnethp.diag.front.center.service.doctordetail.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.monitor.MonitorDataHolder;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.doctordetail.DoctorDetailInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * 医生详情服务实现类
 * @author pengdeman
 */
@Slf4j
@Service
public class DoctorDetailInfoServiceImpl implements DoctorDetailInfoService {

    @Resource
    private DuccUtil duccUtil;
    @Resource
    private VegaService vegaService;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private DoctorDetailAsyncService doctorDetailAsyncService;

    @Override
    public DoctorDetailConfigDTO getDoctorMainDetail(QueryDoctorDetailParam queryDoctorDetailParam) {
        if (log.isInfoEnabled()) {
            log.info("DoctorDetailInfoServiceImpl->getDoctorMainDetail->queryDoctorDetailParam={}", JsonUtil.toJSONString(queryDoctorDetailParam));
        }
        DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        doctorDetailResponse.setExtendInfo(new ConcurrentHashMap<>());
        // 按场景统计调用量
        CallerInfo callerInfo = UmpUtil.getInstance().start(DoctorDetailConstant.COMMON_QUERY_DOCTOR_DETAIL_UMP_PREFIX + queryDoctorDetailParam.getDoctorDetailScence());

        // 查询医生基本信息
        Map<String, Object> paramScript = new HashMap<>(8);
        paramScript.put("queryDoctorDetailParam", queryDoctorDetailParam);
        DoctorDetailClientParam doctorDetailClientParam = (DoctorDetailClientParam) vegaService.executeScript("DoctorDetailParamBuildScript", paramScript);
        log.info("DoctorDetailInfoServiceImpl->getDoctorMainDetail->script process result queryDoctorDetailParam={}", JsonUtil.toJSONString(queryDoctorDetailParam));
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        if (Objects.isNull(doctorInfoDetailClientDTO)) {
            MonitorDataHolder.addEvent("通过医生id调用主数据接口未查询到信息！");
            return doctorDetailResponse;
        }

        // 获取医生详情配置信息
        DoctorDetailModuleDTO doctorDetailConfigModule;
        try {
            Map<String, Object> scriptParam = new HashMap<>(8);
            scriptParam.put("queryDoctorDetailParam", queryDoctorDetailParam);
            scriptParam.put("doctorInfoDetailClientDTO", doctorInfoDetailClientDTO);
            doctorDetailConfigModule = (DoctorDetailModuleDTO) vegaService.executeScript("DoctorDetailConfigBuildScript", scriptParam);
            if (log.isInfoEnabled()) {
                log.info("DoctorDetailInfoServiceImpl->getDoctorMainDetail->doctorDetailConfigModule={}", JsonUtil.toJSONString(doctorDetailConfigModule));
            }
            if(CollectionUtils.isEmpty(doctorDetailConfigModule.getDoctorModuleList())){
                Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生详情模块配置信息有误!doctorDetailConfigModule val=%s", JsonUtil.toJSONString(doctorDetailConfigModule)));
                return doctorDetailResponse;
            }
        } catch (Exception e) {
            log.error("DoctorDetailInfoServiceImpl->getDoctorMainDetail->获取医生配置信息异常，走降级逻辑，error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, "获取医生配置信息异常，走降级逻辑！！！");
            doctorDetailConfigModule = this.doctorDetailConfigDowngradeLogic(queryDoctorDetailParam, doctorInfoDetailClientDTO);
        }

        // 前置数据处理组件
        List<String> beforeComponentList = doctorDetailConfigModule.getDoctorBeforeComponentList();
        MonitorDataHolder.addEvent("医生主页前置数据处理组件为：" + beforeComponentList);
        if (CollectionUtil.isNotEmpty(beforeComponentList)) {
            Collection<Future<Boolean>> beforeComponentFutures = new ArrayList<>();
            for(String beforeComponent : beforeComponentList){
                Future<Boolean> componentFuture = doctorDetailAsyncService.executeDoctorDetailBeforeProcess(doctorInfoDetailClientDTO, doctorDetailResponse, doctorDetailConfigModule, beforeComponent, queryDoctorDetailParam);
                beforeComponentFutures.add(componentFuture);
            }
            int timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "doctor_detail_before_timeout", 1000);
            for (Future<Boolean> beforeComponentFuture : beforeComponentFutures) {
                try {
                    beforeComponentFuture.get(timeout, TimeUnit.MILLISECONDS);
                } catch (Exception e) {
                    log.error("DoctorDetailInfoServiceImpl->getDoctorMainDetail->beforeComponentFuture.get", e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生主页前置数据填充组件构建信息异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                }
            }
        }

        // 数据处理组件
        List<String> moduleList = doctorDetailConfigModule.getDoctorModuleList();
        MonitorDataHolder.addEvent("医生主页核心数据处理组件为：" + moduleList);
        Collection<Future<Boolean>> futures = new ArrayList<>();
        for (String module : moduleList) {
            Future<Boolean> moduleQueryFuture = doctorDetailAsyncService.queryDoctorDetailScheduling(doctorInfoDetailClientDTO, doctorDetailResponse, doctorDetailConfigModule, module, queryDoctorDetailParam);
            futures.add(moduleQueryFuture);
        }
        int beforeTimeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "doctor_detail_before_timeout", 1000);
        for (Future<Boolean> future : futures) {
            try {
                future.get(beforeTimeout, TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                log.error("DoctorDetailInfoServiceImpl->getDoctorMainDetail --> future.get", e);
            }
        }

        // 后置数据处理组件
        List<String> afterComponentList = doctorDetailConfigModule.getDoctorAfterComponentList();
        MonitorDataHolder.addEvent("医生主页后置数据处理组件为：" + afterComponentList);
        if (CollectionUtil.isNotEmpty(afterComponentList)) {
            Collection<Future<Boolean>> afterComponentFutures = new ArrayList<>();
            for(String afterComponent : afterComponentList){
                Future<Boolean> componentFuture = doctorDetailAsyncService.executeDoctorDetailAfterProcess(doctorInfoDetailClientDTO, doctorDetailResponse, doctorDetailConfigModule, afterComponent, queryDoctorDetailParam);
                afterComponentFutures.add(componentFuture);
            }
            int timeout = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, "doctor_detail_after_timeout", 1000);
            for (Future<Boolean> afterComponentFuture : afterComponentFutures) {
                try {
                    afterComponentFuture.get(timeout, TimeUnit.MILLISECONDS);
                } catch (Exception e) {
                    log.error("DoctorDetailInfoServiceImpl->getDoctorMainDetail->afterComponentFuture.get", e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生主页后置数据填充组件构建信息异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                }
            }
        }

        dealPlatformDiscountFeeBurialPoint(doctorDetailResponse);
        UmpUtil.getInstance().end(callerInfo);
        return doctorDetailResponse;
    }

    /**
     * 获取医生主页配置降级逻辑
     * @param queryDoctorDetailParam
     * @param doctorInfoDetailClientDTO
     * @return
     */
    private DoctorDetailModuleDTO doctorDetailConfigDowngradeLogic(QueryDoctorDetailParam queryDoctorDetailParam, DoctorInfoDetailClientDTO doctorInfoDetailClientDTO) {
        DoctorDetailModuleDTO moduleDTO = new DoctorDetailModuleDTO();
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_detail_config_main", "");
        if (StringUtil.isNotEmpty(stringConfig)) {
            try {
                Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
                moduleDTO.setDoctorDetailConfig(configMap);
                if (MapUtils.isNotEmpty(configMap)) {
                    List<String> floorConfig = (List<String>) configMap.get(DuccConstant.DETAIL_SERVICE_FLOOR);
                    if (CollectionUtils.isEmpty(floorConfig)) {
                        log.error("doctorDetailConfigDowngradeLogic->floor值为空，出现异常需要处理。floorConfig val={}", JsonUtil.toJSONString(floorConfig));
                    }
                    moduleDTO.setDoctorModuleList(floorConfig);
                    if (Objects.nonNull(configMap.get(DuccConstant.AFTER_BUILD))) {
                        List<String> afterComponentConfig = (List<String>) configMap.get(DuccConstant.AFTER_BUILD);
                        moduleDTO.setDoctorAfterComponentList(afterComponentConfig);
                    }
                    if (Objects.nonNull(configMap.get(DuccConstant.BEFORE_BUILD))) {
                        List<String> beforeComponentConfig = (List<String>) configMap.get(DuccConstant.BEFORE_BUILD);
                        moduleDTO.setDoctorBeforeComponentList(beforeComponentConfig);
                    }
                }
            } catch (Exception ex) {
                log.error("doctorDetailConfigDowngradeLogic error", ex);
                Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("doctorDetailConfigDowngradeLogic->医生详情配置处理异常! configKey=%s", "doctor_detail_config_main"));
            }
        } else {
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("doctorDetailConfigDowngradeLogic->医生详情配置key不存在! configKey=%s", "doctor_detail_config_main"));
        }
        moduleDTO.setPin(queryDoctorDetailParam.getPin());
        moduleDTO.setChannel(queryDoctorDetailParam.getChannel());
        moduleDTO.setComponentSkuList(queryDoctorDetailParam.getComponentSkuList());
        return moduleDTO;
    }

    /**
     * 处理一下算法的平台立减埋点，这个埋点有问题，埋点只能传1个值，但是实际上会露出多个sku，暂时只会露出一个有立减的sku，所以这里特殊处理一下
     * TODO 后面优化到后置组件里
     * @param doctorDetailResponse 返回对象
     */
    private void dealPlatformDiscountFeeBurialPoint(DoctorDetailConfigDTO doctorDetailResponse) {
        List<Services> serviceList = doctorDetailResponse.getServiceList();

        if (CollectionUtil.isNotEmpty(serviceList)) {
            List<String> individualPriceIdList = new ArrayList<>();
            for (Services services : serviceList) {
                String individualPriceId = services.getIndividualPriceId();
                if (StringUtil.isNotBlank(individualPriceId)) {
                    individualPriceIdList.add(individualPriceId);
                }
            }
            if (CollectionUtil.isNotEmpty(individualPriceIdList)) {
                if (Objects.nonNull(doctorDetailResponse.getExtendInfo()) && doctorDetailResponse.getExtendInfo().containsKey("eventTracking")) {
                    Map eventTracking = (Map) doctorDetailResponse.getExtendInfo().get("eventTracking");
                    eventTracking.put("individual_price_id", String.join(",", individualPriceIdList));
                } else {
                    Map eventTracking = new HashMap();
                    eventTracking.put("individual_price_id", String.join(",", individualPriceIdList));
                    doctorDetailResponse.getExtendInfo().put("eventTracking", eventTracking);
                }
            }

        }
    }
}

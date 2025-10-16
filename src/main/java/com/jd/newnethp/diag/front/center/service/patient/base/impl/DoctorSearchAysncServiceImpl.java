package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSearchServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorSearchAsyncService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.ump.profiler.proxy.Profiler;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Future;

/**
 * 医生列表组件异步执行调度
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class DoctorSearchAysncServiceImpl implements DoctorSearchAsyncService {

    @Autowired
    private VegaService vegaService;

    @Override
    @Async("threadPoolTaskExecutor")
    public Future<Boolean> doctorListSearchScheduling(Map<Long, DoctorInfoDTO> doctorInfoDtoMap, List<DoctorListItemDTO> doctorListItemDtos,
                                                      DoctorListSearchSupportDTO doctorListSearchSuppor, String doctorModule) {
        try {
            setTraceId(doctorListSearchSuppor);
            log.info("DoctorSearchAysncServiceImpl->doctorListSearchScheduling,doctorModule={}", doctorModule);
            List<String> doctorListModules = ApplicationContextHelper.getDoctorListModules();
            if (CollectionUtil.isNotEmpty(doctorListModules) && doctorListModules.contains(doctorModule)) {
                try {
                    //根据配置获取不同的数据组件
                    DoctorListSearchServiceUnit doctorListSearchServiceUnit = (DoctorListSearchServiceUnit) ApplicationContextHelper.getBean(doctorModule);
                    doctorListSearchServiceUnit.buildDoctorListInfo(doctorInfoDtoMap, doctorListItemDtos, doctorListSearchSuppor);
                    log.info("DoctorSearchAysncServiceImpl->doctorListSearchScheduling,doctorModule={}，end", doctorModule);
                    return new AsyncResult<>(true);
                } catch (Exception e) {
                    log.error("DoctorSearchAysncServiceImpl->doctorListSearchScheduling error，医生列表组件={}", doctorModule, e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表组件【%s】构建信息异常，logid:%s, 异常信息：%s", doctorModule, MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                    return new AsyncResult<>(false);
                }
            } else {
                log.info("DoctorSearchAysncServiceImpl->doctorListSearchScheduling getBean isNull, doctorModule = {}", doctorModule);
                Map<String, Object> param = new HashMap<>();
                param.put("doctorInfoMap", doctorInfoDtoMap);
                param.put("doctorItemList", doctorListItemDtos);
                param.put("doctorListSearchSuppor", doctorListSearchSuppor);
                Object excuteScriptResultObject = vegaService.executeScript(doctorModule, param);
                if (Objects.isNull(excuteScriptResultObject)) {
                    log.info("DoctorSearchAysncServiceImpl -> doctorListSearchScheduling excuteScriptResult is null, scriptName={}", doctorModule);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表fass组件【%s】执行后返回null，logid:%s", doctorModule, MDC.get(SystemConstant.RX_LOGID)));
                    return new AsyncResult<>(false);
                }
                Map<String, Map<String, Object>> excuteScriptResultMap = (Map<String, Map<String, Object>>) excuteScriptResultObject;
                if (MapUtils.isEmpty(excuteScriptResultMap)) {
                    return new AsyncResult<>(false);
                }
                doctorListItemDtos.forEach(doctorItem -> {
                    if (Objects.isNull(doctorItem.getExtendInfo())) {
                        doctorItem.setExtendInfo(Maps.newConcurrentMap());
                    }
                    if (Objects.nonNull(excuteScriptResultMap.get(doctorItem.getDoctorId().toString()))) {
                        Map<String, Object> doctorItemResult = excuteScriptResultMap.get(doctorItem.getDoctorId().toString());
                        doctorItem.getExtendInfo().putAll(doctorItemResult);
                    }
                });
                return new AsyncResult<>(true);
            }
        } catch (Exception e) {
            log.error("DoctorSearchAysncServiceImpl->doctorListSearchScheduling->获取执行组件异常, 医生列表组件={}", doctorModule, e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表组件【%s】获取执行组件异常，logid:%s, 异常信息：%s", doctorModule, MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
            MDC.put(SystemConstant.NHP_TRACE_LOGID,null);
        }
    }

    @Override
    @Async("threadPoolTaskExecutor")
    public Future<Boolean> doctorListComponentScheduling(String componentName, Map<Long, DoctorDetailInfoDTO> doctorInfoMap, DoctorListSearchSupportDTO doctorListSearchSuppor, List<DoctorListItemDTO> doctorItemList) {
        long startTime = System.currentTimeMillis();
        try {
            if (log.isInfoEnabled()) {
                log.info("DoctorSearchAysncServiceImpl->doctorListComponentScheduling componentName={} doctorInfoMap={} doctorListSearchSuppor={} doctorItemList={}",componentName,JsonUtil.toJSONString(doctorInfoMap),JsonUtil.toJSONString(doctorListSearchSuppor),JsonUtil.toJSONString(doctorItemList));
            }
            List<String> doctorListComponents = ApplicationContextHelper.getDoctorListModules();
            if (CollectionUtil.isNotEmpty(doctorListComponents) && doctorListComponents.contains(componentName)) {
                try {
                    DoctorListSearchServiceUnit doctorListSearchServiceUnit = (DoctorListSearchServiceUnit) ApplicationContextHelper.getBean(componentName);
                    if (Objects.isNull(doctorListSearchServiceUnit)) {
                        Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("获取医生列表组件【%s】异常，logid:%s", componentName, MDC.get(SystemConstant.RX_LOGID)));
                        return new AsyncResult<>(false);
                    }
                    doctorListSearchServiceUnit.componentExecute(doctorInfoMap, doctorListSearchSuppor, doctorItemList);
                    return new AsyncResult<>(true);
                } catch (Exception e) {
                    log.error("DoctorSearchAysncServiceImpl->doctorListComponentScheduling error，医生列表组件={}", componentName, e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表组件【%s】构建信息异常，logid:%s, 异常信息：%s", componentName, MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                    return new AsyncResult<>(false);
                }
            } else {
                log.info("DoctorSearchAysncServiceImpl->doctorListComponentExecute getBean isNull, componentName = {}", componentName);
                Map<String, Object> param = new HashMap<>();
                param.put("doctorInfoMap", doctorInfoMap);
                param.put("doctorItemList", doctorItemList);
                param.put("doctorListSearchSuppor", doctorListSearchSuppor);
                Object excuteScriptResultObject = vegaService.executeScript(componentName, param);
                if (Objects.isNull(excuteScriptResultObject)) {
                    log.info("DoctorSearchAysncServiceImpl->doctorListComponentExecute faas script componentName={} execute return null", componentName);
                    return new AsyncResult<>(true);
                }
                Map<String, Map<String, Object>> excuteScriptResultMap = (Map<String, Map<String, Object>>) excuteScriptResultObject;
                if (MapUtils.isNotEmpty(excuteScriptResultMap)) {
                    doctorItemList.forEach(doctorItem -> {
                        if (Objects.isNull(doctorItem.getExtendInfo())) {
                            doctorItem.setExtendInfo(Maps.newConcurrentMap());
                        }
                        if (Objects.nonNull(excuteScriptResultMap.get(doctorItem.getDoctorId().toString()))) {
                            Map<String, Object> doctorItemResult = excuteScriptResultMap.get(doctorItem.getDoctorId().toString());
                            doctorItem.getExtendInfo().putAll(doctorItemResult);
                        }
                    });
                }
                return new AsyncResult<>(true);
            }
        } catch (Exception e) {
            log.error("DoctorSearchAysncServiceImpl->doctorListComponentScheduling->获取执行组件异常, 医生列表组件={}", componentName, e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_LIST_BUILD_INFO_ERROR, String.format("医生列表组件【%s】执行异常，logid:%s, 异常信息：%s", componentName, MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
            MDC.put(SystemConstant.NHP_TRACE_LOGID,null);
            if (log.isInfoEnabled()) {
                log.info("DoctorSearchAysncServiceImpl->doctorListComponentScheduling->componentName=【{}】cost=【{}】", componentName, System.currentTimeMillis() - startTime);
            }
        }
    }

    /**
     * 设置logId
     * @param doctorListSearchSuppor 入参
     */
    private void setTraceId(DoctorListSearchSupportDTO doctorListSearchSuppor) {
        if (StringUtil.isNotEmpty(doctorListSearchSuppor.getLogId())) {
            MDC.put(SystemConstant.RX_LOGID, doctorListSearchSuppor.getLogId());
        }
        if (StringUtil.isNotEmpty(doctorListSearchSuppor.getNhpTraceLogid())) {
            MDC.put(SystemConstant.NHP_TRACE_LOGID, doctorListSearchSuppor.getNhpTraceLogid());
        }
    }
}

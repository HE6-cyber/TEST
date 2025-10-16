package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.monitor.MonitorDataHolder;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAfterBuildServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailBeforeBuildServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.pfinder.profiler.sdk.PfinderContext;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Future;

/**
 * 医生详情异步执行接口
 *
 * @author pengdeman
 */
@Slf4j
@Service
public class DoctorDetailAsyncServiceImpl implements DoctorDetailAsyncService {

    @Autowired
    private VegaService vegaService;

    @Override
    @Async("doctorHomePageThreadPoolTaskExecutor")
    public Future<Boolean> executeDoctorDetailBeforeProcess(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO response, DoctorDetailModuleDTO moduleInfo, String beforeComponent, QueryDoctorDetailParam queryDoctorDetailParam) {
        long startTime = System.currentTimeMillis();
        try {
            setTraceId(moduleInfo);
            if (CollectionUtils.isEmpty(moduleInfo.getDoctorDetailConfig())) {
                log.error("DoctorDetailAsyncServiceImpl->executeDoctorDetailBeforeProcess->doctorDetailConfig is empty");
                return new AsyncResult<>(false);
            }

            List<String> doctorDetailAfterModules = ApplicationContextHelper.getDoctorDetailAfterModules();
            if (CollectionUtil.isNotEmpty(doctorDetailAfterModules) && doctorDetailAfterModules.contains(beforeComponent)) {
                try {
                    //根据配置获取不同的数据组件
                    DoctorDetailBeforeBuildServiceUnit doctorDetailBeforeBuildServiceUnit = (DoctorDetailBeforeBuildServiceUnit) ApplicationContextHelper.getBean(beforeComponent);
                    if (Objects.isNull(doctorDetailBeforeBuildServiceUnit)) {
                        Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BEFORE_BUILD_INFO_ERROR, String.format("医生主页前置组件【%s】异常，pin=%s, logid:%s", beforeComponent, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID)));
                        return new AsyncResult<>(false);
                    }
                    doctorDetailBeforeBuildServiceUnit.buildMiddleObject(doctorDetail, response, moduleInfo, queryDoctorDetailParam);
                    return new AsyncResult<>(true);
                } catch (Exception e) {
                    log.error("DoctorDetailAsyncServiceImpl-->executeDoctorDetailBeforeProcess error, logid={}", MDC.get(SystemConstant.RX_LOGID), e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BEFORE_BUILD_INFO_ERROR, String.format("医生主页前置组件【%s】构建信息异常，pin=%s, logid=%s, 异常信息=%s", beforeComponent, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                    return new AsyncResult<>(false);
                }
            }else {
                try {
                    log.info("DoctorDetailAsyncServiceImpl -> executeDoctorDetailBeforeProcess beforeComponent = {}, logid={}", beforeComponent, MDC.get(SystemConstant.RX_LOGID));
                    Map<String, Object> param = new HashMap<>();
                    param.put("doctorInfoDetailClientDTO", doctorDetail);
                    param.put("doctorDetailConfigDTO", response);
                    param.put("doctorDetailModuleDTO", moduleInfo);
                    param.put("queryDoctorDetailParam", queryDoctorDetailParam);
                    vegaService.executeScript(beforeComponent, param);
                    return new AsyncResult<>(true);
                }catch (Exception e){
                    log.error("DoctorDetailAsyncServiceImpl-->executeDoctorDetailBeforeProcess error, logid={}", MDC.get(SystemConstant.RX_LOGID), e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BEFORE_BUILD_INFO_ERROR, String.format("医生主页前置组件【%s】构建信息异常，pin=%s, logid=%s, 异常信息=%s", beforeComponent, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                    return new AsyncResult<>(false);
                }
            }
        } catch (Exception ex) {
            log.error("执行异常", ex);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BEFORE_BUILD_INFO_ERROR, String.format("医生详情前置组件【%s】构建信息异常，pin=%s, logid=%s, 异常信息=%s", beforeComponent, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(ex)));
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
            MDC.remove(FrontConstant.PFTID_KEY);
            long elapsedTime = System.currentTimeMillis() - startTime;
            MonitorDataHolder.addEvent("医生主页组件【" + beforeComponent + "】耗时"+ elapsedTime +"ms");
        }
    }

    @Override
    @Async("doctorHomePageThreadPoolTaskExecutor")
    public Future<Boolean> queryDoctorDetailScheduling(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, String module, QueryDoctorDetailParam queryDoctorDetailParam) {
        long startTime = System.currentTimeMillis();
        try {
            setTraceId(doctorDetailConfigModule);
            if (CollectionUtils.isEmpty(doctorDetailConfigModule.getDoctorDetailConfig())) {
                log.error("DoctorDetailAsyncServiceImpl->queryDoctorDetailScheduling->doctorDetailConfig is empty");
                return new AsyncResult<>(false);
            }
            List<String> doctorDetailModules = ApplicationContextHelper.getDoctorDetailModules();
            if (CollectionUtil.isNotEmpty(doctorDetailModules) && doctorDetailModules.contains(module)) {
                try {
                    DoctorDetailServiceUnit doctorListSearchServiceUnit = (DoctorDetailServiceUnit) ApplicationContextHelper.getBean(module);
                    if (Objects.isNull(doctorListSearchServiceUnit)) {
                        Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生主页组件【%s】异常，pin=%s, logid=%s", module, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID)));
                        return new AsyncResult<>(false);
                    }
                    doctorListSearchServiceUnit.buildDoctorDetailInfo(doctorDetail, doctorDetailResponse, doctorDetailConfigModule, queryDoctorDetailParam);
                    return new AsyncResult<>(true);
                } catch (Exception e) {
                    log.error("DoctorDetailAsyncServiceImpl-->queryDoctorDetailScheduling error, logid={}", MDC.get(SystemConstant.RX_LOGID), e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生主页组件【%s】构建信息异常，pin=%s, logid=%s, 异常信息=%s", module, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                    return new AsyncResult<>(false);
                }
            } else {
                log.info("DoctorDetailAsyncServiceImpl -> queryDoctorDetailScheduling getBean isNull, doctorModule = {}, logid={}", module, MDC.get(SystemConstant.RX_LOGID));
                Map<String, Object> param = new HashMap<>();
                param.put("originalDoctorDetail", doctorDetail);
                param.put("requestParam", queryDoctorDetailParam);
                param.put("doctorDetailResponse", doctorDetailResponse);
                param.put("doctorDetailModuleDTO", doctorDetailConfigModule);
                Object excuteScriptResultObject = vegaService.executeScript(module, param);
                if (Objects.nonNull(excuteScriptResultObject)) {
                    Map<String, Object> excuteScriptResultMap = (Map<String, Object>) excuteScriptResultObject;
                    if (Objects.isNull(doctorDetailResponse.getExtendInfo())) {
                        doctorDetailResponse.setExtendInfo(new HashMap<>());
                    }
                    if (MapUtils.isNotEmpty(excuteScriptResultMap)) {
                        doctorDetailResponse.getExtendInfo().putAll(excuteScriptResultMap);
                    }
                }
                return new AsyncResult<>(true);
            }
        } catch (Exception ex) {
            log.error("执行异常", ex);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生主页组件【%s】构建信息异常，pin=%s, logid=%s, 异常信息=%s", module, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(ex)));
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
            MDC.remove(FrontConstant.PFTID_KEY);
            long elapsedTime = System.currentTimeMillis() - startTime;
            MonitorDataHolder.addEvent("医生主页核心组件【" + module + "】耗时"+ elapsedTime +"ms");
        }
    }

    @Override
    @Async("doctorHomePageThreadPoolTaskExecutor")
    public Future<Boolean> executeDoctorDetailAfterProcess(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO response, DoctorDetailModuleDTO moduleInfo, String afterComponent, QueryDoctorDetailParam queryDoctorDetailParam) {
        long startTime = System.currentTimeMillis();
        try {
            setTraceId(moduleInfo);
            if (CollectionUtils.isEmpty(moduleInfo.getDoctorDetailConfig())) {
                log.error("DoctorDetailAsyncServiceImpl->executeDoctorDetailAfterProcess->doctorDetailConfig is empty");
                return new AsyncResult<>(false);
            }

            List<String> doctorDetailAfterModules = ApplicationContextHelper.getDoctorDetailAfterModules();
            log.info("doctorDetailAfterModules={}",JsonUtil.toJSONString(doctorDetailAfterModules));
            if (CollectionUtil.isNotEmpty(doctorDetailAfterModules) && doctorDetailAfterModules.contains(afterComponent)) {
                try {
                    //根据配置获取不同的数据组件
                    DoctorDetailAfterBuildServiceUnit detailAfterBuildServiceUnit = (DoctorDetailAfterBuildServiceUnit) ApplicationContextHelper.getBean(afterComponent);
                    if (Objects.isNull(detailAfterBuildServiceUnit)) {
                        Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_AFTER_BUILD_INFO_ERROR, String.format("医生主页后置组件【%s】异常，pin=%s, logid=%s", afterComponent, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID)));
                        return new AsyncResult<>(false);
                    }
                    detailAfterBuildServiceUnit.buildDoctorDetailInfo(doctorDetail, response, moduleInfo, queryDoctorDetailParam);
                    return new AsyncResult<>(true);
                } catch (Exception e) {
                    log.error("DoctorDetailAsyncServiceImpl-->executeDoctorDetailAfterProcess error, logid={}", MDC.get(SystemConstant.RX_LOGID), e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_AFTER_BUILD_INFO_ERROR, String.format("医生主页后置组件【%s】构建信息异常，pin=%s, logid=%s, 异常信息=%s", afterComponent, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                    return new AsyncResult<>(false);
                }
            }else {
                try {
                    log.info("DoctorDetailAsyncServiceImpl -> executeDoctorDetailAfterProcess afterComponent = {}, logid={}", afterComponent, MDC.get(SystemConstant.RX_LOGID));
                    Map<String, Object> param = new HashMap<>();
                    param.put("doctorInfoDetailClientDTO", doctorDetail);
                    param.put("doctorDetailConfigDTO", response);
                    param.put("doctorDetailModuleDTO", moduleInfo);
                    param.put("queryDoctorDetailParam", queryDoctorDetailParam);
                    vegaService.executeScript(afterComponent, param);
                    return new AsyncResult<>(true);
                }catch (Exception e){
                    log.error("DoctorDetailAsyncServiceImpl-->executeDoctorDetailAfterProcess error, logid={}", MDC.get(SystemConstant.RX_LOGID), e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_AFTER_BUILD_INFO_ERROR, String.format("医生主页后置组件【%s】构建信息异常，pin=%s, logid=%s, 异常信息=%s", afterComponent, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                    return new AsyncResult<>(false);
                }
            }
        } catch (Exception ex) {
            log.error("执行异常", ex);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_AFTER_BUILD_INFO_ERROR, String.format("医生详情后置组件【%s】构建信息异常，pin=%s, logid=%s, 异常信息=%s", afterComponent, queryDoctorDetailParam.getPin(), MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(ex)));
            return new AsyncResult<>(false);
        } finally {
            MDC.put(SystemConstant.RX_LOGID, null);
            MDC.remove(FrontConstant.PFTID_KEY);
            long elapsedTime = System.currentTimeMillis() - startTime;
            MonitorDataHolder.addEvent("医生主页后置组件【" + afterComponent + "】耗时"+ elapsedTime +"ms");
        }
    }

    /**
     * 设置logId
     */
    private void setTraceId(DoctorDetailModuleDTO doctorDetailConfigModule) {
        if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
            MDC.put(SystemConstant.RX_LOGID, doctorDetailConfigModule.getLogId());
            MDC.put(FrontConstant.PFTID_KEY, PfinderContext.getInstance().traceId());
        }
    }
}

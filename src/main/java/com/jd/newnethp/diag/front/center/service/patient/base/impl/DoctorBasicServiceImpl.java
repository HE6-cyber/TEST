package com.jd.newnethp.diag.front.center.service.patient.base.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorTagSearchDTO;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.UmpUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorOtherInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorSkuReportLogDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.YellowPageDoctorOtherInfoDTO;
import com.jd.newnethp.diag.front.center.service.businesssource.BusinessSourceService;
import com.jd.newnethp.diag.front.center.service.businesssource.dto.QueryBusinessSourceMappingInfoParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.job.helper.ApplicationContextHelper;
import com.jd.newnethp.diag.front.center.service.patient.base.*;
import com.jd.newnethp.diag.front.center.service.patient.base.param.*;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.hospital.PrivateDoctorInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.enums.DiagTypeEnum;
import com.jd.pop.nethp.base.export.param.DoctorDetailParam;
import com.jd.ump.profiler.CallerInfo;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 医生信息服务
 */
@Service
public class DoctorBasicServiceImpl implements DoctorBasicService {

    Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private DuccUtil duccUtil;

    @Resource
    private DoctorDetailAsyncService doctorDetailAsyncService;

    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    @Resource
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Resource
    private JimRedisService jimRedisService;

    @Resource
    private PrivateDoctorInfoService privateDoctorInfoService;

    @Resource
    private DoctorBaseInfoService doctorBaseInfoService;

    @Resource
    private VegaService vegaService;
    @Resource
    private HospitalBaseInfoService hospitalBaseInfoService;
    @Resource
    private BusinessSourceService businessSourceService;

    @Override
    public Map<String, Object> commonQueryDoctorDetail(QueryDoctorDetailParam param) {

        Map<String, Object> doctorDetailResponse = new HashMap<>();
        DoctorInfoDetailClientDTO doctorInfoDetailClient = doctorSearchRpc.queryDoctorInfoByDocId(this.covertParam(param));
        if (Objects.isNull(doctorInfoDetailClient)) {
            return doctorDetailResponse;
        }
        // 按场景统计调用量
        CallerInfo callerInfo = UmpUtil.getInstance().start(DoctorDetailConstant.COMMON_QUERY_DOCTOR_DETAIL_UMP_PREFIX + param.getDoctorDetailScence());

        // 获取医生详情配置
        Map<String, Object> doctorDetailConfig = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DoctorDetailConstant.FASS_DOCTOR_DETAIL_CONFIG_PREFIX + param.getDoctorDetailScence(), Map.class, null);
        if (MapUtils.isEmpty(doctorDetailConfig) || Objects.isNull(doctorDetailConfig.get("moduleVegaScript"))) {
            return doctorDetailResponse;
        }

        // 构建执行脚本上下文
        Map<String, Object> ScriptContext = new HashMap<>();
        ScriptContext.put("originalDoctorDetail", doctorInfoDetailClient);
        ScriptContext.put("requestParam", param);

        // 数据填充脚本
        List<String> moduleVegaScripts = (List<String>) doctorDetailConfig.get("moduleVegaScript");
        this.asyncExcute(moduleVegaScripts, doctorDetailResponse, ScriptContext, doctorDetailConfig);
        // 后续数据填充脚本
        ScriptContext.put("doctorDetailResponse", doctorDetailResponse);
        List<String> afterMduleVegaScripts = (List<String>) doctorDetailConfig.get("afterModuleVegaScript");
        this.asyncExcute(afterMduleVegaScripts, doctorDetailResponse, ScriptContext, doctorDetailConfig);

        UmpUtil.getInstance().end(callerInfo);

        logger.info("DoctorBasicServiceImpl->commonQueryDoctorDetail->doctorDetailResponse={}", JsonUtil.toJSONString(doctorDetailResponse));
        return doctorDetailResponse;
    }

    /**
     * 异步多线程执行vega脚本
     * 脚本文件路径：com.jd.newnethp.diag.front.center.vegascript.doctordetail
     *
     * @param vegaScripts          vega脚本code集合
     * @param doctorDetailResponse 返回对象
     * @param ScriptContext        脚本上线文
     * @param doctorDetailConfig   医生详情配置信息
     */
    private void asyncExcute(List<String> vegaScripts, Map<String, Object> doctorDetailResponse, Map<String, Object> ScriptContext, Map<String, Object> doctorDetailConfig) {
        if (CollectionUtil.isEmpty(vegaScripts)) {
            return;
        }
        String logId = MDC.get(SystemConstant.RX_LOGID);
        String traceLogId = MDC.get(SystemConstant.NHP_TRACE_LOGID);
        List<CompletableFuture<Void>> list = new ArrayList<>();
        vegaScripts.forEach(scriptName -> {
            CompletableFuture<Void> completableFuture = CompletableFuture.supplyAsync(() -> {
                try {
                    if (StringUtil.isBlank(MDC.get(SystemConstant.RX_LOGID))) {
                        MDC.put(SystemConstant.RX_LOGID, logId);
                    }
                    if (StringUtil.isBlank(MDC.get(SystemConstant.NHP_TRACE_LOGID))) {
                        MDC.put(SystemConstant.NHP_TRACE_LOGID, traceLogId);
                    }
                    Object vegaScriptResult = vegaService.executeScript(scriptName, ScriptContext);
                    if (Objects.nonNull(vegaScriptResult)) {
                        doctorDetailResponse.putAll((Map<String, Object>) vegaScriptResult);
                    } else {
                        logger.error("commonQueryDoctorDetail->logId 【{}】 vega script 【{}】 excute result is null", logId, scriptName);
                        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMON_QUERY_DOCTOR_DETAIL_ERROR, String.format("通用查询医生详情执行vega脚本返回结果为空，可能存在问题，logid:%s, 脚本名称：%s", MDC.get(SystemConstant.RX_LOGID), scriptName));
                    }
                } catch (Exception e) {
                    logger.error("commonQueryDoctorDetail->logId 【{}】 vega script 【{}】 excute error", logId, scriptName, e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMON_QUERY_DOCTOR_DETAIL_ERROR, String.format("通用查询医生详情执行vega脚本异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                } finally {
                    MDC.put(SystemConstant.RX_LOGID, null);
                    MDC.put(SystemConstant.NHP_TRACE_LOGID, null);
                }
                return null;
            });
            list.add(completableFuture);
        });

        CompletableFuture<Void> completableFuture = CompletableFuture.allOf(list.toArray(new CompletableFuture[]{}));
        int timeout = Objects.nonNull(doctorDetailConfig.get("timeOut")) ? (Integer) doctorDetailConfig.get("timeOut") : 500;
        try {
            completableFuture.get(timeout, TimeUnit.MILLISECONDS);
        } catch (BusinessException e) {
            logger.error("commonQueryDoctorDetail->vega script execute businessError 执行异常", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMON_QUERY_DOCTOR_DETAIL_ERROR, String.format("通用查询医生详情发生业务异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        } catch (Throwable e) {
            logger.error("commonQueryDoctorDetail->vega script execute error 执行异常", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_COMMON_QUERY_DOCTOR_DETAIL_ERROR, String.format("通用查询医生详情发生未知异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    @Override
    public DoctorDetailConfigDTO getDoctorDetailData(QueryDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        doctorDetailResponse.setExtendInfo(new ConcurrentHashMap<>());
        // 按场景统计调用量
        CallerInfo callerInfo = UmpUtil.getInstance().start(DoctorDetailConstant.COMMON_QUERY_DOCTOR_DETAIL_UMP_PREFIX + queryDoctorDetailParam.getDoctorDetailScence());
        DoctorDetailClientParam doctorDetailClientParam = covertParam(queryDoctorDetailParam);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        if (Objects.isNull(doctorInfoDetailClientDTO)) {
            return doctorDetailResponse;
        }
        DoctorDetailModuleDTO doctorDetailConfigModule = this.initModule(queryDoctorDetailParam, doctorInfoDetailClientDTO);
        if(CollectionUtils.isEmpty(doctorDetailConfigModule.getDoctorModuleList())){
            logger.error("医生详情模块配置信息有误!doctorDetailConfigModule val={}",JsonUtil.toJSONString(doctorDetailConfigModule));
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生详情模块配置信息有误!doctorDetailConfigModule val=%s", JsonUtil.toJSONString(doctorDetailConfigModule)));
            return doctorDetailResponse;
        }
        List<String> moduleList = doctorDetailConfigModule.getDoctorModuleList();
        if (logger.isInfoEnabled()) {
            logger.info("DoctorBasicServiceImpl->getDoctorDetailData->moduleList={}", JsonUtil.toJSONString(moduleList));
            logger.info("DoctorBasicServiceImpl->getDoctorDetailData->doctorDetailConfigModule={}", JsonUtil.toJSONString(doctorDetailConfigModule));
            logger.info("DoctorBasicServiceImpl->getDoctorDetailData->queryDoctorDetailParam={}", JsonUtil.toJSONString(queryDoctorDetailParam));
        }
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
                logger.error("DoctorBasicServiceImpl -> getDoctorDetailData --> future.get", e);
            }
        }
        logger.info("DoctorBasicServiceImpl->getDoctorDetailData->before->doctorDetailResponse={}", JsonUtil.toJSONString(doctorDetailResponse));

        // 填充数据后数据处理组件
        List<String> afterComponentList = doctorDetailConfigModule.getDoctorAfterComponentList();
        logger.info("DoctorBasicServiceImpl->getDoctorDetailData->afterComponentList={}", JsonUtil.toJSONString(afterComponentList));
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
                    logger.error("DoctorBasicServiceImpl->getDoctorDetailData->afterComponentFuture.get", e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生主页后置数据填充组件构建信息异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                }
            }
        }
        // 处理一下算法的平台立减埋点，这个埋点有问题，埋点只能传1个值，但是实际上会露出多个sku，暂时只会露出一个有立减的sku，所以这里特殊处理一下
        dealPlatformDiscountFeeBurialPoint(doctorDetailResponse);
        UmpUtil.getInstance().end(callerInfo);
        return doctorDetailResponse;
    }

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

    public void reSetServiceSceneTime(DoctorDetailConfigDTO doctorDetailResponse) {
        try {
            logger.info("DoctorBasicServiceImpl-->reSetServiceSceneTime");
            List<Services> serviceList = doctorDetailResponse.getServiceList();
            if (CollectionUtils.isEmpty(serviceList)) {
                return;
            }

            for (Services services : serviceList) {
                if (services.getServiceTypeId() == null || services.getBusinessTypeId() == null) {
                    logger.info("DoctorBasicServiceImpl-->reSetServiceSceneTime services={}", JsonUtil.toJSONString(services));
                    continue;
                }
                logger.info("reSetServiceSceneTime.item:{}", JsonUtil.toJSONString(services));
                if (services.getServiceTypeId() == 1 && services.getBusinessTypeId() == 0) {
                    Long doctorId = doctorDetailResponse.getDoctorId();
                    String tenantId = doctorDetailResponse.getTenantId();
                    Long skuId = services.getSkuId();
                    DoctorServiceQueryClientParam clientParam = new DoctorServiceQueryClientParam();
                    clientParam.setSkuId(skuId);
                    clientParam.setTenantId(tenantId);
                    clientParam.setDocId(doctorId);

                    DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = doctorSearchRpc.queryDoctorServiceBySkuId(clientParam);

                    if (doctorServiceInfoClientDTO == null) {
                        logger.info("reSetServiceSceneTime -> doctorServiceInfoClientDTO is null");
                        continue;
                    }

                    Integer serviceLength = 0;
                    if (services.getServiceTypeId() == 1) {
                        serviceLength = doctorServiceInfoClientDTO.getServiceLength();
                    } else {
                        serviceLength = doctorServiceInfoClientDTO.getTelephoneServiceLength();
                    }
                    logger.info("reSetServiceSceneTime -> serviceLength={}", serviceLength);
                    if (serviceLength == null || serviceLength < 300) {
                        logger.info("reSetServiceSceneTime -> serviceLength is null");
                        String desc = services.getDesc();
                        if (StringUtil.isNotBlank(desc) && desc.contains("{time}")) {
                            String replace = desc.replace("{time}", services.getServiceSceneTime());
                            services.setDesc(replace);
                        }
                        String extDesc = services.getExtDesc();
                        if (StringUtil.isNotBlank(extDesc) && extDesc.contains("{time}")) {
                            String replace = extDesc.replace("{time}", services.getServiceSceneTime());
                            services.setExtDesc(replace);
                        }
                        continue;
                    }

                    Integer minute = serviceLength / 60;
                    String hour = minuteToHour(minute);
                    logger.info("reSetServiceSceneTime -> hour={}", hour);
                    services.setServiceSceneTime(hour);
                    String desc = services.getDesc();
                    if (StringUtil.isNotBlank(desc) && desc.contains("{time}")) {
                        String replace = desc.replace("{time}", services.getServiceSceneTime());
                        services.setDesc(replace);
                    }
                    String extDesc = services.getExtDesc();
                    if (StringUtil.isNotBlank(extDesc) && extDesc.contains("{time}")) {
                        String replace = extDesc.replace("{time}", services.getServiceSceneTime());
                        services.setExtDesc(replace);
                    }
                    logger.info("reSetServiceSceneTime -> services={}", JsonUtil.toJSONString(services));
                }
            }
        } catch (Exception e) {
            logger.error("DoctorBasicServiceImpl-->reSetServiceSceneTime error", e);
        }
    }

    /**
     * 分钟转小时
     *
     * @param minute
     * @return
     */
    private String minuteToHour(Integer minute) {

        String resultStr = "";
        String defaultTime = "0时0分";
        String hourStr = "小时";
        String minStr = "分钟";
        int hourUnit = 60;
        if (minute != null) {
            if (minute != 0) {
                if (minute / hourUnit == 0) {
                    resultStr = minute % hourUnit + minStr;
                } else {
                    if (minute % hourUnit == 0) {
                        resultStr = minute / hourUnit + hourStr;
                    } else {
                        resultStr = (minute / hourUnit + hourStr + minute % hourUnit + minStr);
                    }
                }
            } else {
                resultStr = defaultTime;
            }
        } else {
            resultStr = defaultTime;
        }
        return resultStr;
    }

    /**
     * 根据订单ID查询医生详情
     *
     * @param queryDoctorDetailParam 请求参数
     * @return
     */
    @Override
    public DoctorDetailConfigDTO getDoctorDetailDataByOrderId(QueryDiagDoctorDetailParam queryDoctorDetailParam) {
        DiagInfoDTO diagInfoDTO = diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(queryDoctorDetailParam.getDiagId(), null);

        if (diagInfoDTO == null || diagInfoDTO.getReceptionDoctorId() == null) {
            return null;
        }
        DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        doctorDetailResponse.setExtendInfo(new ConcurrentHashMap<>());
        DoctorDetailClientParam doctorDetailClientParam = covertDiagParam(queryDoctorDetailParam);
        doctorDetailClientParam.setDoctorId(diagInfoDTO.getReceptionDoctorId());
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        if (Objects.isNull(doctorInfoDetailClientDTO)) {
            return doctorDetailResponse;
        }
        String configKey = DuccConstant.DIAG_DOCTOR_DETAIL_CONFIG;
        if (Objects.nonNull(queryDoctorDetailParam.getBusinessSource())) {
            QueryBusinessSourceMappingInfoParam param = new QueryBusinessSourceMappingInfoParam();
            param.setBusinessSource(queryDoctorDetailParam.getBusinessSource());
            Map<String, Object> businessSourceMappingInfo = businessSourceService.queryBusinessSourceMappingInfo(param);
            String configSuffix = (String) businessSourceMappingInfo.get("configSuffixOfDoctorDetailDataByOrderId");
            if (Objects.nonNull(configSuffix)) {
                configKey = configKey + "_" + configSuffix;
            }
            Integer sourceId = (Integer) businessSourceMappingInfo.get("sourceId");
            if (Objects.nonNull(sourceId)) {
                queryDoctorDetailParam.setSourceId(sourceId);
            }
        }
        logger.info("DoctorBasicServiceImpl->getDoctorDetailDataByOrderId->configKey:{}, queryDoctorDetailParam:{}", configKey, JsonUtil.toJSONString(queryDoctorDetailParam));
        DoctorDetailModuleDTO doctorDetailConfigModule = initModule(configKey);
        doctorDetailConfigModule.setPin(queryDoctorDetailParam.getPin());
//        DoctorDetailModuleDTO doctorDetailConfigModule = initDiagDoctorModule(queryDoctorDetailParam);
        if (CollectionUtils.isEmpty(doctorDetailConfigModule.getDoctorModuleList())) {
            logger.warn("医生详情模块配置信息有误!diagDoctorDetailConfigModule val={}", JsonUtil.toJSONString(doctorDetailConfigModule));
            return doctorDetailResponse;
        }
        List<String> moduleList = doctorDetailConfigModule.getDoctorModuleList();
        logger.info("moduleList val={}", JsonUtil.toJSONString(moduleList));
        Collection<Future<Boolean>> futures = new ArrayList<>();
        for (String module : moduleList) {
            Future<Boolean> moduleQueryFuture = doctorDetailAsyncService.queryDoctorDetailScheduling(doctorInfoDetailClientDTO, doctorDetailResponse, doctorDetailConfigModule, module, queryDoctorDetailParam);
            futures.add(moduleQueryFuture);
        }
        for (Future<Boolean> future : futures) {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                logger.error("DoctorBasicServiceImpl -> getDoctorDetailDataByOrderId --> future.get", e);
            }
        }

        // 填充数据后数据处理组件
        List<String> afterComponentList = doctorDetailConfigModule.getDoctorAfterComponentList();
        logger.info("DoctorBasicServiceImpl->getDoctorDetailData->afterComponentList={}", JsonUtil.toJSONString(afterComponentList));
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
                    logger.error("DoctorBasicServiceImpl->getDoctorDetailData->afterComponentFuture.get", e);
                    Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生主页后置数据填充组件构建信息异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                }
            }
        }

        if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_TIME_SWITCH, false)) {
            //取主数据服务时长
            reSetServiceSceneTime(doctorDetailResponse);
        }

        return doctorDetailResponse;

    }

    /**
     * 查询医生主页非核心信息
     *
     * @param queryDoctorDetailParam 请求参数
     * @return
     */
    @Override
    public DoctorOtherInfoDTO getDoctorOther(QueryDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = new DoctorInfoDetailClientDTO();
        doctorInfoDetailClientDTO.setDoctorId(queryDoctorDetailParam.getDoctorId());
        DoctorDetailModuleDTO doctorDetailConfigModule = initDoctorOtherModule(queryDoctorDetailParam);
        if (CollectionUtils.isEmpty(doctorDetailConfigModule.getDoctorModuleList())) {
            logger.warn("医生详情模块配置信息有误!doctorOtherConfigModule val={}", JsonUtil.toJSONString(doctorDetailConfigModule));
            return null;
        }
        List<String> moduleList = doctorDetailConfigModule.getDoctorModuleList();
        logger.info("DoctorBasicServiceImpl -> getDoctorOthermoduleList val={}", JsonUtil.toJSONString(moduleList));
        Collection<Future<Boolean>> futures = new ArrayList<>();
        for (String module : moduleList) {
            Future<Boolean> moduleQueryFuture = doctorDetailAsyncService.queryDoctorDetailScheduling(doctorInfoDetailClientDTO, doctorDetailResponse, doctorDetailConfigModule, module, queryDoctorDetailParam);
            futures.add(moduleQueryFuture);
        }
        for (Future<Boolean> future : futures) {
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                logger.error("DoctorBasicServiceImpl -> getDoctorOther --> future.get", e);
            }
        }
        DoctorOtherInfoDTO doctorOtherInfoDTO = new DoctorOtherInfoDTO();
        BeanUtil.copyProperties(doctorDetailResponse, doctorOtherInfoDTO);
        return doctorOtherInfoDTO;
    }

    /**
     * 查询黄页医生非核心信息
     *
     * @param queryDoctorOtherParam 请求参数
     * @return
     */
    @Override
    public YellowPageDoctorOtherInfoDTO getYellowPageDoctorOther(QueryYellowPageDoctorOtherParam queryDoctorOtherParam) {
        YellowPageDoctorOtherInfoDTO yellowPageDoctorOtherInfoDTO = new YellowPageDoctorOtherInfoDTO();
        if (StringUtil.hasBlank(queryDoctorOtherParam.getPin())) {
            yellowPageDoctorOtherInfoDTO.setServiceInviteStatus(true);
        }
        //根据key获取邀请数据
        String inviteData = jimRedisService.get(RedisConstant.INVITE_DOCTOR_PREFIX_KEY + queryDoctorOtherParam.getPin() + queryDoctorOtherParam.getYellowpagesDocId());
        //根据缓存中数据是否为空，设置邀请状态
        if (StringUtil.hasBlank(inviteData)) {
            yellowPageDoctorOtherInfoDTO.setServiceInviteStatus(false);
        } else {
            yellowPageDoctorOtherInfoDTO.setServiceInviteStatus(true);
        }
        logger.info("DoctorInfoServiceImpl-->setServiceInviteStatus, pin:{}, doctorId:{}, inviteStatus:{}", queryDoctorOtherParam.getPin(),
                queryDoctorOtherParam.getYellowpagesDocId(), yellowPageDoctorOtherInfoDTO.getServiceInviteStatus());
        return yellowPageDoctorOtherInfoDTO;
    }

    @Override
    public List<DoctorTagDTO> processDoctorTag(Map<Integer, List<DoctorTagClientDTO>> tagMap, String cofingKey) {
        logger.info("DoctorBasicServiceImpl->processDoctorTag->tagMap={}", JsonUtil.toJSONString(tagMap));
        if (MapUtils.isEmpty(tagMap)) {
            return null;
        }
        try {
            List<DoctorTagDTO> result = Lists.newArrayListWithCapacity(tagMap.size());
            String doctorTagConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, cofingKey, "");
            Map<String, Object> doctorTagConfigMap = JsonUtil.parseObject(doctorTagConfig, Map.class);
            logger.info("DoctorBasicServiceImpl->processDoctorTag->doctorTagConfigMap={}", JsonUtil.toJSONString(doctorTagConfigMap));
            // 遍历医生标签配置
            doctorTagConfigMap.forEach((k, v) -> {
                List<DoctorTagClientDTO> doctorTagSearchs = tagMap.get(Integer.parseInt(k));
                // 如果配置的打标type存在，则处理
                if (CollectionUtils.isNotEmpty(doctorTagSearchs)) {
                    Map<String, Object> tagConfigInfo = (Map<String, Object>) v;
                    tagConfigInfo.forEach((tagk, tagv) -> {
                        List<DoctorTagClientDTO> doctorTagFilter = doctorTagSearchs.stream().
                                filter(doctorTagSearch -> doctorTagSearch.getDictionaryId().equals(Long.parseLong(tagk))).collect(Collectors.toList());
                        if (CollectionUtils.isNotEmpty(doctorTagFilter)) {
                            Map<String, Object> tagConfig = (Map<String, Object>) tagv;
                            DoctorTagDTO doctorTag = new DoctorTagDTO();
                            doctorTag.setTagField(doctorTagFilter.get(0).getDictionaryId().toString());
                            doctorTag.setTagType(Integer.parseInt(tagConfig.get("tagType").toString()));
                            doctorTag.setTagContent(tagConfig.get("tagContent").toString());
                            doctorTag.setTagUrl(tagConfig.get("tagUrl").toString());
                            doctorTag.setTagBackgroundUrl(tagConfig.get("tagBackgroundUrl").toString());
                            doctorTag.setTagSort(Integer.parseInt(tagConfig.get("tagSort").toString()));
                            result.add(doctorTag);
                        }
                    });
                }
            });
            logger.info("DoctorBasicServiceImpl->processDoctorTag->result={}", JsonUtil.toJSONString(result));
            return result;
        } catch (Throwable e) {
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_TAG_PROCESS_ERROR, "DoctorBasicServiceImpl->processDoctorTag error：" + e.getMessage());
            logger.error("DoctorBasicServiceImpl->processDoctorTag error", e);
        }
        return null;
    }

    @Override
    public Map<Integer, List<DoctorTagClientDTO>> doctorTagBeanConvert(Map<Integer, List<DoctorTagSearchDTO>> tagMap) {
        if (MapUtils.isEmpty(tagMap)) {
            return null;
        }
        Map<Integer, List<DoctorTagClientDTO>> resultMap = Maps.newHashMapWithExpectedSize(16);
        tagMap.forEach((k, v) -> {
            List<DoctorTagClientDTO> doctorTagClientDTOS = Lists.newArrayListWithCapacity(v.size());
            v.forEach(doctorTagSearch -> {
                DoctorTagClientDTO doctorTagClient = new DoctorTagClientDTO();
                BeanUtil.copyProperties(doctorTagSearch, doctorTagClient);
                doctorTagClientDTOS.add(doctorTagClient);
            });
            resultMap.put(k, doctorTagClientDTOS);
        });
        return resultMap;
    }

    @Override
    public Map<Integer, List<DoctorTagClientDTO>> doctorTagBeanConvertNew(Map<Integer, List<com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorTagSearchDTO>> tagMap) {
        if (MapUtils.isEmpty(tagMap)) {
            return null;
        }
        Map<Integer, List<DoctorTagClientDTO>> resultMap = Maps.newHashMapWithExpectedSize(16);
        tagMap.forEach((k, v) -> {
            List<DoctorTagClientDTO> doctorTagClientDTOS = Lists.newArrayListWithCapacity(v.size());
            v.forEach(doctorTagSearch -> {
                DoctorTagClientDTO doctorTagClient = new DoctorTagClientDTO();
                BeanUtil.copyProperties(doctorTagSearch, doctorTagClient);
                doctorTagClientDTOS.add(doctorTagClient);
            });
            resultMap.put(k, doctorTagClientDTOS);
        });
        return resultMap;
    }

    /**
     * 根据医生sku查询埋点相关信息
     *
     * @return
     */
    @Override
    public DoctorSkuReportLogDTO getReportLogByDoctorSku(QuerySkuReportLogParam querySkuReportLogParam) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = new DoctorServiceQueryClientParam();
        doctorServiceQueryClientParam.setSkuId(querySkuReportLogParam.getSkuId());
        if (querySkuReportLogParam.getTenantId() == null) {
            doctorServiceQueryClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        } else {
            doctorServiceQueryClientParam.setTenantId(querySkuReportLogParam.getTenantId());
        }
        DoctorInfoDetailClientDTO doctorInfoDetail = doctorSearchRpc.queryDoctorInfoBySkuId(doctorServiceQueryClientParam);
        DoctorSkuReportLogDTO doctorSkuReportLogDTO = new DoctorSkuReportLogDTO();
        Integer diagType = null;
        if (doctorInfoDetail == null) {
            logger.info("DoctorInfoServiceImpl-->getReportLogByDoctorSku, doctorInfo is null, skuId:{}", querySkuReportLogParam.getSkuId());
            return null;
        }
        if (CollectionUtil.isEmpty(doctorInfoDetail.getDoctorServiceInfoClientDTO())) {
            logger.info("DoctorInfoServiceImpl-->getReportLogByDoctorSku, serviceList is null, skuId:{}", querySkuReportLogParam.getSkuId());
            return null;
        }

        for (DoctorServiceInfoClientDTO doctorServiceInfo : doctorInfoDetail.getDoctorServiceInfoClientDTO()) {
            if (!querySkuReportLogParam.getSkuId().equals(doctorServiceInfo.getSkuId())) {
                continue;
            }
            DiagTypeEnum diagTypeEnum = DiagTypeEnum.fromSerAndBusType(doctorServiceInfo.getServiceTypeId(), doctorServiceInfo.getBusinessTypeId());
            if (diagTypeEnum == null) {
                continue;
            }
            diagType = diagTypeEnum.getId();
        }
        logger.info("DoctorInfoServiceImpl-->getReportLogByDoctorSku, diagType:{}", diagType);
        doctorSkuReportLogDTO.setDiagType(diagType);
        return doctorSkuReportLogDTO;
    }

    @Override
    public DoctorDetailConfigDTO getDoctorDetailDataForLocalLife(QueryDoctorDetailParam queryDoctorDetailParam) {
        /**
         * 1、读取ducc配置
         * 2、遍历ducc配置模块，异步调用各个模块并组装数据
         * 3、调用其它服务
         */
        DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        DoctorDetailModuleDTO doctorDetailConfigModule = initLocalLifeModule(queryDoctorDetailParam);
        if (CollectionUtils.isEmpty(doctorDetailConfigModule.getDoctorModuleList())) {
            logger.warn("医生详情模块配置信息有误!doctorDetailConfigModule val={}", JsonUtil.toJSONString(doctorDetailConfigModule));
            //todo 如果配置信息为空，采用降级，查询所有
            return doctorDetailResponse;
        }

        DoctorDetailClientParam doctorDetailClientParam = covertParam(queryDoctorDetailParam);
        //根据id 查询医生信息 先缓存（无） -> rpc（无） -> 空
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        if (Objects.isNull(doctorInfoDetailClientDTO)) {
            return doctorDetailResponse;
        }

        List<String> moduleList = doctorDetailConfigModule.getDoctorModuleList();
        logger.info("getDoctorDetailDataForLocalLife-->moduleList val={}", JsonUtil.toJSONString(moduleList));
        long start = System.currentTimeMillis();
        Collection<Future<Boolean>> futures = new ArrayList<>();
        for (String module : moduleList) {
            Future<Boolean> moduleQueryFuture = doctorDetailAsyncService.queryDoctorDetailScheduling(doctorInfoDetailClientDTO, doctorDetailResponse, doctorDetailConfigModule, module, queryDoctorDetailParam);
            futures.add(moduleQueryFuture);
        }
        long end = System.currentTimeMillis();
        logger.info("getDoctorDetailDataForLocalLife-->time:{}", end - start);
        for (Future<Boolean> future : futures) {
            long start1 = System.currentTimeMillis();
            try {
                future.get(1, TimeUnit.SECONDS);
            } catch (Exception e) {
                long end1 = System.currentTimeMillis();
                logger.error("DoctorBasicServiceImpl ->getDoctorDetailDataForLocalLife error-->time:{}", end1 - start1);
                logger.error("DoctorBasicServiceImpl -> getDoctorDetailDataForLocalLife --> future.get", e);
            }
        }
        return doctorDetailResponse;
    }

    @Override
    public DoctorDetailConfigDTO getDoctorBaseServiceInfo(QueryDoctorDetailParam queryDoctorDetailParam) {
        /**
         * 1、读取ducc配置
         * 2、遍历ducc配置模块，异步调用各个模块并组装数据
         * 3、调用其它服务
         */
        DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
        DoctorDetailClientParam doctorDetailClientParam = covertParam(queryDoctorDetailParam);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
        if (Objects.isNull(doctorInfoDetailClientDTO)) {
            return doctorDetailResponse;
        }
        DoctorDetailModuleDTO doctorDetailConfigModule = initDoctorServiceModule(queryDoctorDetailParam);
        if (CollectionUtils.isEmpty(doctorDetailConfigModule.getDoctorModuleList())) {
            logger.warn("医生详情模块配置信息有误!doctorDetailConfigModule val={}", JsonUtil.toJSONString(doctorDetailConfigModule));
            //todo 如果配置信息为空，采用降级，查询所有
            return doctorDetailResponse;
        }
        List<String> moduleList = doctorDetailConfigModule.getDoctorModuleList();
        logger.info("moduleList val={}", JsonUtil.toJSONString(moduleList));
        Collection<Future<Boolean>> futures = new ArrayList<>();
        for (String module : moduleList) {
            Future<Boolean> moduleQueryFuture = doctorDetailAsyncService.queryDoctorDetailScheduling(doctorInfoDetailClientDTO, doctorDetailResponse, doctorDetailConfigModule, module, queryDoctorDetailParam);
            futures.add(moduleQueryFuture);
        }
        for (Future<Boolean> future : futures) {
            try {
                future.get(5, TimeUnit.SECONDS);
            } catch (Exception e) {
                logger.error("DoctorBasicServiceImpl -> getDoctorDetailData --> future.get", e);
            }
        }
        //服务构建后过滤
        List<String> afterModuleList = (List<String>) doctorDetailConfigModule.getDoctorDetailConfig().get(DuccConstant.AFTER_BUILD);
        if (CollectionUtils.isNotEmpty(afterModuleList)) {
            for (String afterModule : afterModuleList) {
                try {
                    //根据配置获取不同的数据组件
                    DoctorDetailAfterBuildServiceUnit detailAfterBuildServiceUnit = (DoctorDetailAfterBuildServiceUnit) ApplicationContextHelper.getBean(afterModule);
                    if (detailAfterBuildServiceUnit == null) {
                        continue;
                    }
                    detailAfterBuildServiceUnit.buildDoctorDetailInfo(doctorInfoDetailClientDTO, doctorDetailResponse, doctorDetailConfigModule, queryDoctorDetailParam);
                } catch (Exception e) {
                    logger.error("getDoctorDetailData after build error,组件名:{},error:{}", afterModule, e.getMessage());
                }
            }
        }
        return doctorDetailResponse;
    }

    @Override
    public DoctorDetailDTO generalQueryDoctorDetail(GeneralQueryDoctorDetailParam generalQueryDoctorDetailParam) {
        DoctorDetailParam param = new DoctorDetailParam();
        param.setDoctorId(generalQueryDoctorDetailParam.getDoctorId());
        param.setPin(generalQueryDoctorDetailParam.getPin());
        param.setTenantId(generalQueryDoctorDetailParam.getTenantId());
        DoctorDetailDTO doctorDetailDTO;
        List<String> jd8888TenantIdList = duccUtil.getListConfig(DuccResource.DOCTOR_CONFIG, "Jd8888TenantIdList", String.class);
        if (Objects.isNull(generalQueryDoctorDetailParam.getVenderId()) || "8888".equals(generalQueryDoctorDetailParam.getVenderId().toString())
                || jd8888TenantIdList.contains(generalQueryDoctorDetailParam.getTenantId())) {
            doctorDetailDTO = doctorBaseInfoService.queryDoctorDetail(param, new JSONObject());
        } else {
            doctorDetailDTO = privateDoctorInfoService.getDoctorHospitalDoctorByVender(generalQueryDoctorDetailParam.getDoctorId(), generalQueryDoctorDetailParam.getVenderId());
        }
        hospitalBaseInfoService.replaceHospital(Arrays.asList(doctorDetailDTO),Arrays.asList("hospital"),String.valueOf(doctorDetailDTO.getHospitalId()), DoctorDetailDTO.class);
        return doctorDetailDTO;
    }

    @Override
    public DoctorInfoDetailClientDTO getDoctorDetail(DoctorDetailClientParam param) {
        return doctorSearchRpc.queryDoctorInfoByDocId(param);
    }

    /**
     * 初始化医生主页模块信息
     * 配置key拼接规则：公域请求配置key后不拼接JD8888，其他租户请求在最后拼接租户id
     * 配置key拼接格式：doctor_detail_config_业务场景_租户id
     *
     * @param queryDoctorDetailParam 查询医生详情入参
     * @param doctorInfoDetailClientDTO 医生详情信息
     * @return 医生主页模块信息
     */
    private DoctorDetailModuleDTO initModule(QueryDoctorDetailParam queryDoctorDetailParam,DoctorInfoDetailClientDTO doctorInfoDetailClientDTO) {
        String doctorDetailConfigKey = DuccConstant.DOCTOR_DETAIL_CONFIG;
        // 权益长图文特殊处理
        if (Objects.nonNull(queryDoctorDetailParam.getBenefitId())) {
            doctorDetailConfigKey = DuccConstant.DOCTOR_DETAIL_BENEFIT_CONFIG;
        }
        // 支持不同场景配置
        if (StringUtil.isNotBlank(queryDoctorDetailParam.getDoctorDetailScence())) {
            doctorDetailConfigKey = doctorDetailConfigKey + "_" + queryDoctorDetailParam.getDoctorDetailScence();
        }
        // 支持不同租户配置
        List<String> tenantIds = duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.SPECIAL_TENANT_ID, String.class);
        if (StringUtils.isNotBlank(doctorInfoDetailClientDTO.getTenantId()) && CollectionUtils.isNotEmpty(tenantIds) && tenantIds.contains(doctorInfoDetailClientDTO.getTenantId())) {
            doctorDetailConfigKey = doctorDetailConfigKey + "_" + doctorInfoDetailClientDTO.getTenantId();
        }
        doctorDetailConfigKey = getDoctorDetailConfigKey(queryDoctorDetailParam,doctorInfoDetailClientDTO,doctorDetailConfigKey);
        DoctorDetailModuleDTO moduleDTO = initModule(doctorDetailConfigKey);
        moduleDTO.setPin(queryDoctorDetailParam.getPin());
        moduleDTO.setChannel(queryDoctorDetailParam.getChannel());
        moduleDTO.setComponentSkuList(queryDoctorDetailParam.getComponentSkuList());
        logger.info("DoctorBasicServiceImpl->initModule->构建医生详情模块信息结构={}", JsonUtil.toJSONString(moduleDTO));
        return moduleDTO;
    }

    /**
     * 咨询师职业处理
     * @param doctorInfoDetailClientDTO
     * @param doctorDetailConfigKey
     * @return
     */
    private  String getDoctorDetailConfigKey(QueryDoctorDetailParam queryDoctorDetailParam,DoctorInfoDetailClientDTO doctorInfoDetailClientDTO,String doctorDetailConfigKey){
        Map<String, Object> param = new HashMap<>();
        param.put("doctorInfoDetailClientDTO", doctorInfoDetailClientDTO);
        param.put("doctorDetailConfigKey", doctorDetailConfigKey);
        param.put("queryDoctorDetailParam", queryDoctorDetailParam);
        Object res = vegaService.executeScript("GetDoctorDetailConfigKey", param);
        if (Objects.nonNull(res)) {
            Map<String, String> resMap = (Map<String, String>) res;
            String key = resMap.get("result");
            return  key;
        }
        return  doctorDetailConfigKey;
    }

    private DoctorDetailModuleDTO initDoctorServiceModule(QueryDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailModuleDTO moduleDTO = initModule(DuccConstant.DOCTOR_SERVICE_DETAIL_CONFIG);
        moduleDTO.setPin(queryDoctorDetailParam.getPin());
        moduleDTO.setChannel(queryDoctorDetailParam.getChannel());
        moduleDTO.setComponentSkuList(queryDoctorDetailParam.getComponentSkuList());
        return moduleDTO;
    }

    /**
     * 获取组件模块
     *
     * @param queryDoctorDetailParam
     * @return
     */
    private DoctorDetailModuleDTO initDiagDoctorModule(QueryDiagDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailModuleDTO moduleDTO = initModule(DuccConstant.DIAG_DOCTOR_DETAIL_CONFIG);
        moduleDTO.setPin(queryDoctorDetailParam.getPin());
        return moduleDTO;
    }

    private DoctorDetailModuleDTO initDoctorOtherModule(QueryDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailModuleDTO moduleDTO = initModule(DuccConstant.DOCTOR_DETAIL_OTHER_CONFIG);
        moduleDTO.setPin(queryDoctorDetailParam.getPin());
        moduleDTO.setChannel(queryDoctorDetailParam.getChannel());
        moduleDTO.setComponentSkuList(queryDoctorDetailParam.getComponentSkuList());
        return moduleDTO;
    }

    private DoctorDetailModuleDTO initLocalLifeModule(QueryDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailModuleDTO moduleDTO = initModule(DuccConstant.DOCTOR_DETAIL_LOCAL_LIFE_CONFIG);
        moduleDTO.setPin(queryDoctorDetailParam.getPin());
        moduleDTO.setChannel(queryDoctorDetailParam.getChannel());
        moduleDTO.setComponentSkuList(queryDoctorDetailParam.getComponentSkuList());
        return moduleDTO;
    }

    /**
     * 根据配置获取组件模块
     *
     * @param configKey ducc配置key
     * @return
     */
    private DoctorDetailModuleDTO initModule(String configKey) {
        logger.info("DoctorBasicServiceImpl->initModule->configKey={}", configKey);
        DoctorDetailModuleDTO moduleDTO = new DoctorDetailModuleDTO();
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, configKey, "");
        if (StringUtil.isNotEmpty(stringConfig)) {
            try {
                Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
                moduleDTO.setDoctorDetailConfig(configMap);
                if (MapUtils.isNotEmpty(configMap)) {
                    List<String> floorConfig = (List<String>) configMap.get(DuccConstant.DETAIL_SERVICE_FLOOR);
                    if (CollectionUtils.isEmpty(floorConfig)) {
                        logger.error("floor值为空，出现异常需要处理。floorConfig val={}", JsonUtil.toJSONString(floorConfig));
                    }
                    moduleDTO.setDoctorModuleList(floorConfig);
                    if (Objects.nonNull(configMap.get(DuccConstant.AFTER_BUILD))) {
                        List<String> afterComponentConfig = (List<String>) configMap.get(DuccConstant.AFTER_BUILD);
                        moduleDTO.setDoctorAfterComponentList(afterComponentConfig);
                    }
                }
            } catch (Exception ex) {
                logger.error("DoctorBasicServiceImpl->initModule error", ex);
            }
        } else {
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生详情配置key不存在! configKey=%s", configKey));
        }
        if (StringUtil.isNotBlank(MDC.get(SystemConstant.RX_LOGID))) {
            moduleDTO.setLogId(MDC.get(SystemConstant.RX_LOGID));
        }
        return moduleDTO;
    }

    /**
     * 查询参数转换
     *
     * @param queryDoctorDetailParam 前端查询入参
     * @return 主数据接口查询入参
     */
    private DoctorDetailClientParam covertParam(QueryDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        BeanUtil.copyProperties(queryDoctorDetailParam, doctorDetailClientParam);
        List<Integer> businessTypeList = new ArrayList<>();
        businessTypeList.add(BusinessTypeEnum.COMMON.getType());
        businessTypeList.add(BusinessTypeEnum.FAMILY_SERVICE_PACK.getType());
        businessTypeList.add(BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType());
        businessTypeList.add(BusinessTypeEnum.PLUS_SIGN_DIAG.getType());
        businessTypeList.add(BusinessTypeEnum.SLOW_DISEASE_SERVICE.getType());
        businessTypeList.add(BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType());
        businessTypeList.add(BusinessTypeEnum.NEW_PRIVATE_DOCTOR.getType());
        doctorDetailClientParam.setBusinessTypeList(businessTypeList);
        if (StringUtil.isEmpty(queryDoctorDetailParam.getTenantId())) {
            doctorDetailClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        }
        return doctorDetailClientParam;
    }

    /**
     * 查询参数转换
     *
     * @param queryDoctorDetailParam 前端查询入参
     * @return 主数据接口查询入参
     */
    private DoctorDetailClientParam covertDiagParam(QueryDiagDoctorDetailParam queryDoctorDetailParam) {
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        BeanUtil.copyProperties(queryDoctorDetailParam, doctorDetailClientParam);
        List<Integer> businessTypeList = new ArrayList<>();
        businessTypeList.add(BusinessTypeEnum.COMMON.getType());
        businessTypeList.add(BusinessTypeEnum.FAMILY_SERVICE_PACK.getType());
        businessTypeList.add(BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType());
        businessTypeList.add(BusinessTypeEnum.PLUS_SIGN_DIAG.getType());
        businessTypeList.add(BusinessTypeEnum.SLOW_DISEASE_SERVICE.getType());
        doctorDetailClientParam.setBusinessTypeList(businessTypeList);
        doctorDetailClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        return doctorDetailClientParam;
    }
}

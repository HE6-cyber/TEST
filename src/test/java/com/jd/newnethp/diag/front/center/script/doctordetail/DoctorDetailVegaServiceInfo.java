package com.jd.newnethp.diag.front.center.script.doctordetail;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.domain.SchedulePlanDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.SearchBuriedPointUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceMarkDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorServiceInfoConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorServicePackageRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.SceneCodeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.survey.plan.client.service.task.param.InProgressSkuTaskCountQueryParam;
import com.jd.newnethp.survey.plan.client.service.template.dto.SurveyTemplateDTO;
import com.jd.newnethp.survey.plan.client.service.template.param.TemplateQueryBySkuIdParam;
import com.jd.newnethp.trade.center.identify.export.dto.DiagDoctorUserRelationInfo;
import com.jd.newnethp.trade.center.identify.export.param.QueryDoctorUserRelationParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.servicepackage.ServicePackageClientDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import groovy.lang.Binding;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * 医生详情-医生服务信息组件
 */
public class DoctorDetailVegaServiceInfo extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    /**
     * 服务token
     */
    private final static String TOKEN = "ab321d";
    /**
     * 预约加号业务类型id
     */
    private final static Integer PLUS_SING_DIAG_TYPE_ID = 1102;
    /**
     * 分隔符
     */
    private final static String SPLIT_STR = "-";
    /**
     * 默认问诊时长
     */
    private final static String DEFAULT_DIAG_TIME = "30分钟";
    /**
     * 健康管理服务包key值
     */
    private final static String SERVICE_PACKAGE = "servicePackage";
    /**
     * 便捷复诊角标类型
     */
    public static final Integer EXAMINE_MINUTELY_MARK_TYPE = 5;

    @Autowired
    private ActivityService activityService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private DoctorServicePackageRpc doctorServicePackageRpc;
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;
    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;
    @Autowired
    private SchedulePlanExportService schedulePlanExportService;
    @Autowired
    private CouponAmountAsyncService couponAmountAsyncService;
    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    @Override
    public Object run(Binding binding) {
        logger.info("DoctorDetailVegaServiceInfo script binging={}", JsonUtil.toJSONString(binding));

        Map<String, Object> result = new HashMap<>();
        DoctorInfoDetailClientDTO originalDoctorDetail = null;
        if (Objects.nonNull(binding.getVariable("originalDoctorDetail"))) {
            originalDoctorDetail = (DoctorInfoDetailClientDTO) binding.getVariable("originalDoctorDetail");
            logger.info("DoctorDetailVegaServiceInfo script originalDoctorDetail = {}", JsonUtil.toJSONString(originalDoctorDetail));
        }
        if (Objects.isNull(originalDoctorDetail)) {
            return result;
        }

        QueryDoctorDetailParam requestParam = new QueryDoctorDetailParam();
        if (Objects.nonNull(binding.getVariable("requestParam"))) {
            requestParam = (QueryDoctorDetailParam) binding.getVariable("requestParam");
            logger.info("DoctorDetailVegaDoctorBaseInfo script requestParam = {}", JsonUtil.toJSONString(requestParam));
        }

        // 获取医生服务配置
        String serviceInfoConfigKey = DoctorDetailConstant.DOCTOR_DETAIL_COMPONENTS_CONFIG_PREFIX+DoctorDetailConstant.DOCTOR_SERVICE_KEY;
        String serviceInfoConfigString = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, serviceInfoConfigKey);
        if (StringUtil.isEmpty(serviceInfoConfigString)) {
            return result;
        }
        Map<String, Object> doctorServiceConfig = JsonUtil.parseObject(serviceInfoConfigString, Map.class);
        logger.info("DoctorDetailVegaServiceInfo script->doctorServiceConfig:{}", JsonUtil.toJSONString(doctorServiceConfig));

        Map<String, DoctorServiceInfoConfig> duccDoctorService = this.getServiceConfigList(doctorServiceConfig);
        if (Objects.isNull(duccDoctorService)) {
            logger.error("DoctorDetailVegaServiceInfo->duccDoctorService is null");
            return result;
        }

        // 判断是否为云影像场景，并医生服务白名单
        List<String> duccWhiteList = null;
        boolean cloudVideoFlag = false;
        if (requestParam.getInquiryGuideScene() != null && requestParam.getInquiryGuideScene() == 4) {
            cloudVideoFlag = true;
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_DEATIL_SERVICE_WHITELIST, "");
            if (StringUtil.isNotBlank(stringConfig)){
                duccWhiteList = JsonUtil.parseArray(stringConfig, String.class);
            }
        }

        // 构建医生服务信息
        Map<String, Services> serviceMap = this.builderServiceMap(originalDoctorDetail, duccDoctorService, doctorServiceConfig, duccWhiteList, requestParam);
        logger.info("DoctorDetailVegaServiceInfo->builderServiceMap-》构建医生服务信息={}", JSON.toJSONString(serviceMap));

        // 设置慢病服务包 云影像时屏蔽
        if (!cloudVideoFlag) {
            this.setServicePackage(originalDoctorDetail.getDoctorId(), requestParam.getOnLineChannelName(), serviceMap, duccDoctorService);
        }
        logger.info("DoctorDetailVegaServiceInfo->serviceMap valNew={}",JSON.toJSONString(serviceMap));

        // 排序
        Collection<Services> sortedServiceList  = this.getSortedServiceVal(doctorServiceConfig, serviceMap, requestParam);
        // 设置角标
        this.setComerMarkType(sortedServiceList, originalDoctorDetail.getDoctorServiceInfoClientDTO(), doctorServiceConfig);
        logger.info("DoctorDetailVegaServiceInfo->sorted val={}",JSON.toJSONString(sortedServiceList));
        result.put("serviceList", new ArrayList<>(sortedServiceList));
        // 获取服务最低价格sku
        this.getServiceLowPrice(originalDoctorDetail, result);
        return result;
    }

    private void getServiceLowPrice(DoctorInfoDetailClientDTO originalDoctorDetail, Map<String, Object> result) {
        List<DoctorServiceInfoClientDTO> serviceInfoList = originalDoctorDetail.getDoctorServiceInfoClientDTO();
        //最低价sku
        Long lowestSku = DoctorDetailConstant.DEFALT_LOWEST_SKU;
        try {
            //服务判空处理
            if(Objects.nonNull(serviceInfoList)){
                lowestSku = serviceInfoList.stream().filter(service -> Objects.nonNull(service)
                        && DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(service.getOnSellStatus())
                        && SearchBuriedPointUtil.containsService(service.getServiceTypeId(), service.getBusinessTypeId(), service.getSceneCode()))
                        .min(Comparator.comparing(DoctorServiceInfoClientDTO::getJdPrice))
                        .map(DoctorServiceInfoClientDTO::getSkuId).orElse(DoctorDetailConstant.DEFALT_LOWEST_SKU);
            }
        } catch (Exception e) {
            logger.error("DoctorDetailVegaServiceInfo->getServiceLowPrice->getLowest error", e);
        }
        logger.info("查询获取的最低价sku为={}",JSON.toJSONString(lowestSku));
        result.put("lowestSku", lowestSku);

        // 获取医生主页最低价
        if (Objects.nonNull(result.get("serviceList"))) {
            List<Services> serviceList = (List<Services>) result.get("serviceList");
            serviceList.sort(Comparator.comparing(s -> new BigDecimal(s.getJdPrice())));
            logger.info("DoctorDetailVegaServiceInfo->getServiceLowPrice->serviceList={}", JsonUtil.toJSONString(serviceList));
            if (Objects.nonNull(serviceList.get(0)) && Objects.nonNull(serviceList.get(0).getJdPrice())) {
                result.put("doctorHomePageMinPrice", serviceList.get(0).getJdPrice());
            }
        }
    }

    /**
     * 设置服务角标类型
     *
     * @param sortedServiceList
     * @param doctorServiceInfoClientDTO
     * @param doctorServiceConfig
     */
    private void setComerMarkType(Collection<Services> sortedServiceList, List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO, Map<String, Object> doctorServiceConfig) {
        if (CollectionUtil.isEmpty(sortedServiceList)) {
            return;
        }
        // 角标排除场景
        Map<String, String> excludeMarkScene = new HashMap<>();
        if (Objects.nonNull(doctorServiceConfig.get(DoctorDetailConstant.EXCLUDE_MARK_SCENE_KEY))) {
            List<String> sceneList = (List<String>) doctorServiceConfig.get(DoctorDetailConstant.EXCLUDE_MARK_SCENE_KEY);
            for (String scene : sceneList) {
                excludeMarkScene.put(scene, scene);
            }
        }
        Map<String, String> contentMap = new HashMap<>();
        for (DoctorServiceInfoClientDTO doctorServiceInfo : doctorServiceInfoClientDTO) {
            String contentKey = doctorServiceInfo.getServiceTypeId() + SPLIT_STR + doctorServiceInfo.getBusinessTypeId();
            if (doctorServiceInfo.getTelephoneServiceLength() == null) {
                continue;
            }
            //排除场景
            if (excludeMarkScene.containsKey(doctorServiceInfo.getSceneCode())){
                continue;
            }
            String diagServiceLength = String.valueOf(doctorServiceInfo.getTelephoneServiceLength() / 60);
            logger.info("DoctorDetailVegaServiceInfo->setComerMarkType, diagServiceLength={}", diagServiceLength);
            if (contentMap.containsKey(contentKey)) {
                contentMap.put(contentKey, contentMap.get(contentKey) + "/" + diagServiceLength);
                continue;
            }
            contentMap.put(contentKey, diagServiceLength);
        }
        logger.info("DoctorDetailVegaServiceInfo->setComerMarkType, contentMap={}", JsonUtil.toJSONString(contentMap));
        for (Services services : sortedServiceList) {
            // 如果是开药门诊服务则设置新的角标类型
            if (SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(services.getSceneCode())) {
                services.setComerMarkType(4);
                continue;
            }
            if (ActivityTypeEnum.VOLUNTEER_DIAG.getId().equals(services.getActivityType())) {
                services.setComerMarkType(1);
                continue;
            }
            String contentKey = services.getServiceTypeId() + SPLIT_STR + services.getBusinessTypeId();
            if (DoctorServiceEnum.SERVICE_TYPE_PHONE.getServiceType().equals(services.getServiceTypeId())
                    && DoctorServiceEnum.SERVICE_TYPE_PHONE.getBusinessType().equals(services.getBusinessTypeId())) {
                services.setComerMarkType(2);
            }
            if(ServiceTypeEnum.SUPPLEMENT.getId().equals(services.getServiceTypeId())
                    && BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType().equals(services.getBusinessTypeId())){
                services.setComerMarkType(3);
                if(services.getSurveyDoingCount() > 0){
                    services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("进行中"+services.getSurveyDoingCount()));
                }else{
                    services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("复诊用户专享"));
                }
            }
            if (contentMap.containsKey(contentKey)) {
                services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO(contentMap.get(contentKey) + "分钟"));
            }
            // 便捷复诊功能开关开关
            Boolean fastServiceFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAST_SERVICE_EXAMINE_SWITCH, true);
            if (fastServiceFlag) {
                String serviceMarkKey = getSortServiceKey(services, true);
                String markConfigStr = getMarkSceneConfigStr(doctorServiceConfig, serviceMarkKey);
                if (markConfigStr != null) {
                    if (SceneCodeEnum.EXAMINE_MINUTELY.getCode().equals(services.getSceneCode())) {
                        services.setComerMarkType(EXAMINE_MINUTELY_MARK_TYPE);
                    }
                    services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO(markConfigStr));
                }
            }
        }
    }

    /**
     * 获取角标配置
     *
     * @param doctorServiceConfig
     * @param serviceMarkKey
     * @return
     */
    private String getMarkSceneConfigStr(Map<String, Object> doctorServiceConfig, String serviceMarkKey) {
        String markSceneConfigStr = null;
        Object markConfig = doctorServiceConfig.get(DoctorDetailConstant.MARK_SCENE_CONFIG_KEY);
        if (Objects.isNull(markConfig)) {
            return markSceneConfigStr;
        }
        Map<String, String> markConfigServiceMap = (Map<String, String>) markConfig;
        logger.info("DoctorDetailVegaServiceInfo->getMarkSceneConfigStr->markConfigServiceMap={}",JSON.toJSONString(markConfigServiceMap));
        //以排序的map为准，将结果生成有序再返回
        for (Map.Entry<String, String> item : markConfigServiceMap.entrySet()) {
            String key = item.getKey();
            if (serviceMarkKey.equals(key)) {
                markSceneConfigStr = item.getValue();
                break;
            }
        }
        return markSceneConfigStr;
    }

    /**
     * 获取排序服务key
     *
     * @param services 服务
     * @param needScene 是否需要场景值
     * @return key
     */
    private String getSortServiceKey(Services services, boolean needScene) {
        Integer serviceTypeId = services.getServiceTypeId();
        Integer businessTypeId = services.getBusinessTypeId();
        if (serviceTypeId == null || businessTypeId == null) {
            logger.info("DoctorDetailVegaServiceInfo->getSortServiceKey->serviceTypeId  or businessTypeId is null");
        }
        String serviceKey = serviceTypeId + SPLIT_STR + businessTypeId;
        if (needScene) {
            if (StringUtils.isNotEmpty(services.getSceneCode())) {
                return serviceKey + SPLIT_STR + services.getSceneCode();
            }
        }
        return serviceKey;
    }

    /**
     * 获取排序后的值
     *
     * @param doctorServiceConfig 服务配置
     * @param serviceMap 医生服务数据
     * @param requestParam 接口入参
     * @return 排序结果
     */
    private Collection<Services> getSortedServiceVal(Map<String, Object> doctorServiceConfig, Map<String, Services> serviceMap, QueryDoctorDetailParam requestParam) {
        Boolean diagFlag = this.checkBeforerDiag(requestParam);
        logger.info("DoctorDetailVegaServiceInfo->diagFlag val={}",diagFlag);
        Object serviceSort;
        if (diagFlag){
            serviceSort = doctorServiceConfig.get(DoctorDetailConstant.BEFORE_SERVICE_SORT_KEY);
        }else {
            serviceSort = doctorServiceConfig.get(DoctorDetailConstant.AFTER_SERVICE_SORT_KEY);
        }
        LinkedList<Services> result = new LinkedList<>();
        if (Objects.isNull(serviceSort)) {
            for (Map.Entry<String, Services> item : serviceMap.entrySet()) {
                result.add(item.getValue());
            }
            return result;
        }

        Map<String, Integer> serviceSortMap = (Map<String, Integer>) serviceSort;
        //根据value排序
        Map<String, Integer> sortedServiceMap = this.sortByValueAscending(serviceSortMap);
        logger.info("DoctorDetailVegaServiceInfo->getSortedServiceVal->sorted service sortedServiceMap={}",JSON.toJSONString(sortedServiceMap));
        //以排序的map为准，将结果生成有序再返回
        for (Map.Entry<String, Integer> item : sortedServiceMap.entrySet()) {
            String key = item.getKey();
            if (serviceMap.containsKey(key)) {
                result.add(serviceMap.get(key));
            }
        }
        logger.info("DoctorDetailVegaServiceInfo->getSortedServiceVal->result val={}",JSON.toJSONString(result));
        return result;
    }

    /**
     * 升序排序
     * @param map
     * @param <K>
     * @param <V>
     * @return
     */
    private  <K, V extends Comparable<? super V>> Map<K, V> sortByValueAscending(Map<K, V> map)
    {
        List<Map.Entry<K, V>> list = new LinkedList<>(map.entrySet());
        list.sort(Map.Entry.comparingByValue());

        Map<K, V> result = new LinkedHashMap<>();
        for (Map.Entry<K, V> entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

    /**
     * 判断诊前诊后订单
     *
     * @param requestParam 查询参数
     * @return 判断结果
     */
    private Boolean checkBeforerDiag(QueryDoctorDetailParam requestParam) {
        QueryDoctorUserRelationParam param  = new QueryDoctorUserRelationParam();
        param.setUserPin(requestParam.getPin());
        param.setDoctorId(requestParam.getDoctorId());
        List<DiagDoctorUserRelationInfo> diagDoctorUserRelationInfos = diagInfoQueryExportRpc.queryDoctorUserRelations(param);
        if (Objects.isNull(diagDoctorUserRelationInfos)){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    /**
     * 设置慢病服务包 云影像时屏蔽不执行
     *
     * @param doctorId 医生id
     * @param onLineChannelName 服务包上线渠道
     * @param serviceMap 医生服务map
     * @param duccDoctorService 医生服务配置信息
     */
    private void setServicePackage(Long doctorId, String onLineChannelName, Map<String, Services> serviceMap, Map<String, DoctorServiceInfoConfig> duccDoctorService) {
        boolean queryPackageSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_SERVICE_PACKAGE_SWITCH, false);
        if (!queryPackageSwitch) {
            return;
        }
        List<ServicePackageClientDTO> servicePackageClientDTOS = doctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(doctorId, onLineChannelName);
        if (CollectionUtil.isEmpty(servicePackageClientDTOS)) {
            logger.info("DoctorDetailVegaServiceInfo->setServicePackage->servicePackageClientDTOS is empty");
            return;
        }
        DoctorServiceInfoConfig doctorServiceInfoConfig = duccDoctorService.get(SERVICE_PACKAGE);
        //获取最低价格服务包，用于医生主页展示
        ServicePackageClientDTO servicePackage = servicePackageClientDTOS.stream().min(Comparator.comparing(ServicePackageClientDTO::getServicePackagePrice)).get();

        Services services = this.covertServicePackageToService(servicePackage, doctorServiceInfoConfig);
        serviceMap.put(SERVICE_PACKAGE,services);
    }

    /**
     * 服务包转换成服务对象
     *
     * @param servicePackage 服务包信息
     * @param doctorServiceInfoConfig 医生服务配置信息
     * @return 服务对象
     */
    private Services covertServicePackageToService(ServicePackageClientDTO servicePackage, DoctorServiceInfoConfig doctorServiceInfoConfig) {
        if (servicePackage == null) {
            return null;
        }
        Services services = new Services();
        if (servicePackage.getServicePackagePrice() != null) {
            services.setJdPrice(servicePackage.getServicePackagePrice().toString());
            services.setCurrentPrice(servicePackage.getServicePackagePrice().toString());
        }
        if (doctorServiceInfoConfig != null) {
            services.setPriceDesc(doctorServiceInfoConfig.getPriceDesc());
            services.setSkuImg(doctorServiceInfoConfig.getIcon());
            services.setServiceTypeName(doctorServiceInfoConfig.getName());
            services.setDesc(doctorServiceInfoConfig.getDesc());
        }
        services.setServiceName(servicePackage.getServicePackageName());
        services.setSkuId(servicePackage.getServicePackageSku());
        services.setDoctorServiceType(DoctorServiceTypeEnum.HEALTH_MANAGE_PACKAGE.getType());
        return services;
    }

    /**
     * 构建服务，返回最终服务
     *
     * @param originalDoctorDetail 医生信息
     * @param duccDoctorService 服务解析后的配置信息
     * @param doctorServiceConfig 原服务配置信息
     * @param duccWhiteList 云影像场景白名单
     * @param requestParam 查询入参
     * @return 处理后的服务
     */
    private Map<String, Services> builderServiceMap(DoctorInfoDetailClientDTO originalDoctorDetail, Map<String,
            DoctorServiceInfoConfig> duccDoctorService, Map<String, Object> doctorServiceConfig, List<String> duccWhiteList, QueryDoctorDetailParam requestParam) {
        List<DoctorServiceInfoClientDTO> serviceInfoList = originalDoctorDetail.getDoctorServiceInfoClientDTO();
        if (CollectionUtil.isEmpty(serviceInfoList)) {
            return Maps.newHashMap();
        }

        //服务对应关系
        Map<String, List<Services>> servicesMap = new HashMap<>();
        //获取医生对应的活动信息
        Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(Collections.singletonList(originalDoctorDetail.getDoctorId()));

        //需要排除的scene
        Map<String, String> excludeSceneMap = new HashMap<>();
        if (Objects.nonNull(doctorServiceConfig.get(DoctorDetailConstant.EXCLUDE_SCENE_KEY))) {
            List<String> sceneList = (List<String>) doctorServiceConfig.get(DoctorDetailConstant.EXCLUDE_SCENE_KEY);
            for (String scene : sceneList) {
                excludeSceneMap.put(scene, scene);
            }
        }
        logger.info("DoctorDetailVegaServiceInfo->builderServiceMap->excludeSceneMap={}",JSON.toJSONString(excludeSceneMap));

        // 专家团队服务处理，展示最低价服务
        Boolean multipleDoctorTeamYn = false;
        List<DoctorServiceInfoClientDTO> teamServiceList = serviceInfoList.stream().filter(service -> (service.getServiceTypeId() == 1
                && service.getBusinessTypeId() == 13
                && Objects.equals(DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL,service.getOnSellStatus())
                && !excludeSceneMap.containsKey(service.getSceneCode()))).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(teamServiceList)) {
            multipleDoctorTeamYn = teamServiceList.size() > 1;
            teamServiceList.sort(Comparator.comparing(DoctorServiceInfoClientDTO::getCurrentPrice));
            // 取最低价专家团队服务
            DoctorServiceInfoClientDTO lowPriceTeamService = teamServiceList.get(0);
            logger.info("DoctorDetailVegaServiceInfo->builderServiceMap->lowPriceTeamService={}", JsonUtil.toJSONString(lowPriceTeamService));
            serviceInfoList.removeAll(teamServiceList);
            serviceInfoList.add(lowPriceTeamService);
        }

        //获取租户对应医生来源配置
        Map<String, Integer> tenantSourceMap = new HashMap<>();
        if (Objects.nonNull(doctorServiceConfig.get(DoctorDetailConstant.TENANT_SOURCE))) {
            try {
                tenantSourceMap = (Map<String, Integer>) doctorServiceConfig.get(DoctorDetailConstant.TENANT_SOURCE);
            } catch (Exception e) {
                logger.error("DoctorDetailVegaServiceInfo->builderServiceMap->tenantSourceMap, error", e);
            }

        }

        // 循环遍历医生服务
        Integer surveyCount = 0;
        for (DoctorServiceInfoClientDTO serviceInfoDTO : serviceInfoList) {
            // 屏蔽服务漏出【诊后0元随访】
            if (ServiceTypeEnum.SUPPLEMENT.getId().equals(serviceInfoDTO.getServiceTypeId()) &&
                    BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType().equals(serviceInfoDTO.getBusinessTypeId()) &&
                    "commonZero".equals(serviceInfoDTO.getSceneCode())) {
                continue;
            }

            if (duccWhiteList != null) {
                String serviceSence = serviceInfoDTO.getServiceTypeId() + "_" + serviceInfoDTO.getBusinessTypeId() + "_" + serviceInfoDTO.getSceneCode();
                if (!duccWhiteList.contains(serviceSence)) {
                    continue;
                }
            }
            //忽略非上架状态服务
            if (!DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(serviceInfoDTO.getOnSellStatus())) {
                logger.info("DoctorDetailVegaServiceInfo->服务【{}】sku【{}】服务已下架", serviceInfoDTO.getServiceTypeName(), serviceInfoDTO.getSkuId());
                continue;
            }
            //不带场景的服务key拼接
            String serviceKey = getServiceKey(serviceInfoDTO, false);
            //带场景的服务key拼接
            String serviceSceneKey = getServiceKey(serviceInfoDTO, true);
            // 如果ducc未配置该服务展示则跳过
            if (!duccDoctorService.containsKey(serviceKey)) {
                logger.error("DoctorDetailVegaServiceInfo->在ducc中未配置该服务,serviceInfoDTO val={}", JSON.toJSONString(serviceInfoDTO));
                continue;
            }
            //屏蔽指定场景
            if (excludeSceneMap.containsKey(serviceInfoDTO.getSceneCode())) {
                continue;
            }
            // 便捷复诊打开了 这个场景 examineMinutely的屏蔽。非便捷复诊。其他追问场景继续屏蔽
            if (Objects.nonNull(serviceInfoDTO.getSceneCode()) && SceneCodeEnum.EXAMINE_MINUTELY.getCode().equals(serviceInfoDTO.getSceneCode())){
                boolean isBjfz = ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId()) && BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId());
                if(!isBjfz){
                    logger.info("DoctorDetailVegaServiceInfo->非便捷复诊。其他追问场景继续屏蔽={}", JSON.toJSONString(serviceInfoDTO));
                    continue;
                }
            }

            // 便捷复诊服务处理
            Boolean fastServiceFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAST_SERVICE_EXAMINE_SWITCH, true);
            Boolean examineMinutelyBlFlag = false;
            // 图文追问 便捷复诊 新增服务服务是不是展示逻辑
            if (Objects.nonNull(serviceInfoDTO.getSceneCode())
                    && ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId())
                    && BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId())
                    && SceneCodeEnum.EXAMINE_MINUTELY.getCode().equals(serviceInfoDTO.getSceneCode())
                    && fastServiceFlag) {
                //是否符合展示服务要求
                Boolean examineMinutelyBl = doctorBaseInfoService.checkDoctorShowFastService(originalDoctorDetail.getDoctorId(), requestParam.getPin());
                examineMinutelyBlFlag = examineMinutelyBl;
                logger.info("DoctorDetailVegaServiceInfo->是否符合展示便捷复诊服务要求 doctorId={}, userPin={}, examineMinutelyBl={}", originalDoctorDetail.getDoctorId(), requestParam.getPin(), examineMinutelyBl);
                // 开关打开且不符合要求 不展示服务
                if (!examineMinutelyBl) {
                    continue;
                }
                serviceKey = serviceSceneKey;
            }

            // 诊后申请服务处理-开药逻辑，存在申请开药服务且医生和患者存在诊后报道关系才展示服务
            if (Objects.nonNull(serviceInfoDTO.getSceneCode()) && SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(serviceInfoDTO.getSceneCode())) {
                if (Objects.isNull(requestParam.getPin())) {
                    continue;
                }
                // 开药门诊入口开关
                Boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.APPLY_PRESCRIBE_MEDICINE_SWITCH, true);
                Boolean openFlag = afterPreDiagorderService.judgePrescriptionClinicShow(requestParam.getPin(), originalDoctorDetail.getDoctorId());
                if (!flag || !openFlag) {
                    continue;
                }
                serviceKey = serviceSceneKey;
            }

            // 预约加号服务处理
            boolean querySchedulePlanSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_SCHEDULE_PLAN_SWITCH, false);
            // 预约加号服务，查询排班，如果没有排班则不展示服务
            if (BusinessTypeEnum.PLUS_SIGN_DIAG.getType().equals(serviceInfoDTO.getBusinessTypeId()) && querySchedulePlanSwitch) {
                String skuId = serviceInfoDTO.getSkuId().toString();
                ClientInfo clientInfo = new ClientInfo();
                clientInfo.setBusinessTypeId(PLUS_SING_DIAG_TYPE_ID);
                clientInfo.setToken(TOKEN);
                Result<Map<String, Map<String, SchedulePlanDTO>>> schedulePlanListByOrgId = schedulePlanExportService.getSchedulePlanListByOrgId(originalDoctorDetail.getDoctorId().toString(), skuId, clientInfo);
                logger.info("DoctorDetailVegaServiceInfo->getSchedulePlanListByOrgId->schedulePlanListByOrgId={}", JSON.toJSONString(schedulePlanListByOrgId));
                if (schedulePlanListByOrgId == null || schedulePlanListByOrgId.getData() == null || schedulePlanListByOrgId.getData().isEmpty()) {
                    continue;
                }
            }
            if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId())
                    && BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId())
                    && SceneCodeEnum.ROUND.getCode().equals(serviceInfoDTO.getSceneCode())){
                serviceKey = serviceSceneKey;
            }

            //设置问诊时长
            DoctorServiceInfoConfig doctorServiceSingleConfig = duccDoctorService.get(serviceKey);
            serviceInfoDTO.setServiceTypeName(doctorServiceSingleConfig.getName());
            if(CollectionUtil.isNotEmpty(originalDoctorDetail.getProfessionInfoList())
                    && originalDoctorDetail.getProfessionInfoList().get(0).getProfessionType() != null
                    && originalDoctorDetail.getProfessionInfoList().get(0).getProfessionType() != 1
                    && StringUtil.isNotBlank(doctorServiceSingleConfig.getName2())){
                serviceInfoDTO.setServiceTypeName(doctorServiceSingleConfig.getName2());
            }
            Services services = this.builderServices(originalDoctorDetail.getDoctorId(), serviceInfoDTO, activityMap, doctorServiceSingleConfig);
            if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId())
                    && BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType().equals(serviceInfoDTO.getBusinessTypeId())) {
                services.setMultipleDoctorTeamYn(multipleDoctorTeamYn);
            }
            if (fastServiceFlag && examineMinutelyBlFlag) {
                // 复诊便携服务 自定义轮次信息
                services.setSessionRound(doctorServiceSingleConfig.getCustomSessionRound());
            }
            if (services.getCurrentPrice() != null) {
                // 随访的单独处理
                if(ServiceTypeEnum.SUPPLEMENT.getId().equals(serviceInfoDTO.getServiceTypeId()) &&
                        BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType().equals(serviceInfoDTO.getBusinessTypeId())){
                    surveyCount = surveyCount+1;
                    services.setServiceSceneTime(null);
                }else{
                    this.setServiceDiagTime(doctorServiceSingleConfig, serviceSceneKey, services);
                }
                //设置分隔符
                services.setSplitChar(doctorServiceSingleConfig.getSplitChar());
                services.setPriceDesc(doctorServiceSingleConfig.getPriceDesc());
            }
            String skuLinkUrl = doctorServiceSingleConfig.getSkuLinkUrl();
            if(StringUtil.isNotBlank(skuLinkUrl)){
                skuLinkUrl = ParseParamterUtil.findParamAndReplace(skuLinkUrl, JsonUtil.toJSONStringWithDateFormat(services));
                services.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
            }
            //根据租户获取配置中"医生来源"信息
            if (tenantSourceMap.containsKey(originalDoctorDetail.getTenantId())) {
                services.setSourceId(tenantSourceMap.get(originalDoctorDetail.getTenantId()));
            }
            if (!servicesMap.containsKey(serviceKey)) {
                servicesMap.computeIfAbsent(serviceKey, s -> new ArrayList<>());
            }
            servicesMap.get(serviceKey).add(services);
        }
        logger.info("DoctorDetailVegaServiceInfo->builderServiceMap->servicesMap={}", JsonUtil.toJSONString(servicesMap));
        String commonTextService = ServiceTypeEnum.IMAGE_TEXT.getId() + SPLIT_STR + BusinessTypeEnum.COMMON.getType();
        String roundTextService = ServiceTypeEnum.IMAGE_TEXT.getId() + SPLIT_STR + BusinessTypeEnum.COMMON.getType() + SPLIT_STR + SceneCodeEnum.ROUND.getCode();
        // 图文轮次优先级大于普通图文如果都有就屏蔽普通图文
        if (servicesMap.containsKey(commonTextService) && servicesMap.containsKey(roundTextService)) {
            servicesMap.remove(commonTextService);
        }
        //异步计算医生可服务里的sku搭配优惠券后最大优惠后金额
        Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
        for(Map.Entry<String,List<Services>> listEntry : servicesMap.entrySet()){
            List<Services> services = listEntry.getValue();
            for(Services service : services){
                //优先展示义诊，有义诊时不展示折后价格
                if(service.getActivityRemainingNum() == null || service.getActivityRemainingNum() <=0){
                    service.setCurrentPrice(service.getJdPrice());
                }
                //计算医生服务类型sku的所有使用优惠券  并选优惠最大的  计算券后最低价
                Future<Boolean> amountFuture = couponAmountAsyncService.queryCouponedAmount(service,requestParam.getPin(),requestParam.getChannel(), MDC.get(SystemConstant.RX_LOGID), true);
                futuresAmount.add(amountFuture);
            }
        }
        for (Future<Boolean> future : futuresAmount) {
            try {
                future.get();
            } catch (Exception e) {
                logger.error("DoctorDetailVegaServiceInfo->builderServiceMap->queryCouponedAmount-> future.get", e);
            }
        }
        // 最终优惠价格
        Map<String,Services> finalMap = new HashMap<>();
        for(Map.Entry<String,List<Services>> listEntry : servicesMap.entrySet()){
            String key = listEntry.getKey();
            List<Services> services = listEntry.getValue();
            BigDecimal cPrice = new BigDecimal(services.get(0).getCurrentPrice());
            finalMap.put(listEntry.getKey(),services.get(0));
            for(Services service : services){
                //计算最低价
                BigDecimal price = new BigDecimal(service.getCurrentPrice());
                // 如果最初的价格大于当前service价格则用最低的
                if(cPrice.compareTo(price) > 0){
                    cPrice = price;
                    finalMap.put(listEntry.getKey(),service);
                }
            }
        }
        String key = ServiceTypeEnum.SUPPLEMENT.getId()+SPLIT_STR+BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType();
        if(finalMap.containsKey(key)){
            // 有随访需要查看随访是否有进行中的
            InProgressSkuTaskCountQueryParam inProgressSkuTaskCountQueryParam = new InProgressSkuTaskCountQueryParam();
            inProgressSkuTaskCountQueryParam.setDoctorId(originalDoctorDetail.getDoctorId());
            inProgressSkuTaskCountQueryParam.setUserPin(requestParam.getPin());
            inProgressSkuTaskCountQueryParam.setTenantType(StringUtil.isNotBlank(originalDoctorDetail.getTenantId()) ? originalDoctorDetail.getTenantId() : "JD8888");
            inProgressSkuTaskCountQueryParam.setBusinessLine(1);
            Integer doingCount = 0;
            try{
                if (StringUtil.isNotBlank(requestParam.getPin())){
                    doingCount = surveyPlanRpcService.queryInProgressSkuTaskCount(inProgressSkuTaskCountQueryParam);
                }
            }catch (Exception e){
                logger.error("DoctorDetailVegaServiceInfo->builderServiceMap->进行中的随访查询错误", e);
            }
            Services surveyService = finalMap.get(key);
            surveyService.setSurveyCount(surveyCount);
            surveyService.setSurveyDoingCount(doingCount);
            if(surveyCount == 1){
                // 天处理
                TemplateQueryBySkuIdParam templateQueryBySkuIdParam = new TemplateQueryBySkuIdParam();
                templateQueryBySkuIdParam.setSkuId(surveyService.getSkuId());
                try{
                    SurveyTemplateDTO surveyTemplateDTO = surveyPlanRpcService.queryTemplateBySkuId(templateQueryBySkuIdParam);
                    surveyService.setServiceSceneTime(surveyTemplateDTO.getTaskDays()+"天");
                }catch (Exception e){
                    logger.warn("DoctorDetailVegaServiceInfo->builderServiceMap->随访模板查询错误", e);
                }
            }
        }
        return finalMap;
    }

    private void setServiceDiagTime(DoctorServiceInfoConfig doctorServiceSingleConfig, String serviceSceneKey, Services services) {
        Map<String, Object> subListInfoMap = doctorServiceSingleConfig.getSubListInfo();
        String serviceDiagTime = DEFAULT_DIAG_TIME;
        boolean existsSubScene = false;
        if (Objects.isNull(subListInfoMap)) {
            logger.error("DoctorDetailVegaServiceInfo->setServiceDiagTime->未设置问诊时长");
            return;
        }
        for (Map.Entry<String, Object> item : subListInfoMap.entrySet()) {
            String subScene = item.getKey();
            Object configMinute = item.getValue();
            Integer minute = Integer.parseInt(configMinute.toString());
            if (subScene.equals(serviceSceneKey)) {
                existsSubScene = true;
                //特殊处理，门诊加号没有问诊时间
                if(minute.equals(0)){
                    serviceDiagTime=null;
                } else {
                    serviceDiagTime = this.minuteToHour(minute);
                }
                break;
            }
        }
        if (!existsSubScene) {
            logger.info("DoctorDetailVegaServiceInfo->setServiceDiagTime->未匹配上场景，场景为"+serviceSceneKey);
            logger.info("DoctorDetailVegaServiceInfo->setServiceDiagTime->未匹配上问诊时间，serviceSceneKey val={} doctorServiceConfig={}", serviceSceneKey, JSON.toJSONString(doctorServiceSingleConfig));
        } else {
            services.setServiceSceneTime(serviceDiagTime);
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

    private Services builderServices(Long doctorId, DoctorServiceInfoClientDTO serviceInfoDTO, Map<String, ActivitySkuDTO> activityMap, DoctorServiceInfoConfig doctorServiceSingleConfig) {
        Services sers = new Services();
        sers.setCurrentPrice(processPrice(serviceInfoDTO.getCurrentPrice()));
        sers.setJdPrice(processPrice(serviceInfoDTO.getJdPrice()));
        sers.setServiceTypeId(serviceInfoDTO.getServiceTypeId());
        sers.setServiceTypeName(serviceInfoDTO.getServiceTypeName());
        sers.setSkuId(serviceInfoDTO.getSkuId());

        sers.setSourceId(serviceInfoDTO.getSourceId());
        sers.setSourceName(serviceInfoDTO.getSourceName());
        sers.setSkuImg(serviceInfoDTO.getSkuImg());
        sers.setSkuName(serviceInfoDTO.getSkuName());
        sers.setServiceUserNum(serviceInfoDTO.getServiceUserNum());
        sers.setOnSellStatus(serviceInfoDTO.getOnSellStatus());

        sers.setSceneCode(serviceInfoDTO.getSceneCode());
        sers.setBusinessTypeId(serviceInfoDTO.getBusinessTypeId());
        sers.setTeamId(serviceInfoDTO.getTeamId());
        sers.setTeamName(serviceInfoDTO.getTeamName());
        sers.setTeamMemberAmount(serviceInfoDTO.getTeamMemberAmount());
        sers.setMainSceneCode(serviceInfoDTO.getSceneCode());
        sers.setServiceGroupId(serviceInfoDTO.getServiceGroupId());
        sers.setDoctorServiceType(DoctorServiceTypeEnum.DIAGNOSE_SERVICE.getType());
        sers.setDoctorId(doctorId);
        sers.setSkuImg(doctorServiceSingleConfig.getIcon());
        sers.setDesc(doctorServiceSingleConfig.getDesc());
        //设置服务活动相关信息
        this.setDoctorDetailActivityInfo(doctorId, sers, activityMap, doctorServiceSingleConfig);
        return sers;
    }

    /**
     * 医生详情，设置医生义诊活动信息
     */
    private void setDoctorDetailActivityInfo(Long doctorId, Services service, Map<String, ActivitySkuDTO> activityMap, DoctorServiceInfoConfig doctorServiceSingleConfig) {
        logger.info("DoctorDetailVegaServiceInfo->setDoctorDetailActivityInfo->doctorServiceConfig={}", JsonUtil.toJSONString(doctorServiceSingleConfig));
        //从map中获取医生SKU对应的活动信息
        logger.info("DoctorDetailVegaServiceInfo->setDoctorDetailActivityInfo->doctorId={}, skuId={}", doctorId, service.getSkuId());
        ActivitySkuDTO activitySku = activityMap.get(doctorId + "-" + service.getSkuId());
        logger.info("DoctorDetailVegaServiceInfo->setDoctorDetailActivityInfo->activitySku={}, service={}", JsonUtil.toJSONString(activitySku), JsonUtil.toJSONString(service));
        if (activitySku != null) {
            //设置医生服务活动信息
            service.setActivityId(activitySku.getActivityId());
            service.setActivityStartTime(activitySku.getActivityStartTime());
            service.setActivityEndTime(activitySku.getActivityEndTime());
            service.setActivityRemainingNum(activitySku.getRemainingNum());
            service.setActivityScope(activitySku.getDoctorActivityScope());
            // 如果活动名额大于0并且义诊活动价格小于医生服务价格则替换currentPrice为义诊活动价格，否则替换为jdPrice【义诊优化需求，义诊价格可能高于服务价格】
            if (activitySku.getRemainingNum() > 0 && Objects.nonNull(activitySku.getActivityPrice()) && activitySku.getActivityPrice().compareTo(new BigDecimal(service.getJdPrice())) < 0) {
                service.setCurrentPrice(activitySku.getActivityPrice().toString());
                //义诊服务名称处理, 如果是图文轮次服务参加了义诊活动根据活动接口返回的轮次信息替换服务名称
                if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(service.getServiceTypeId())
                        && BusinessTypeEnum.COMMON.getType().equals(service.getBusinessTypeId())) {
                    logger.info("DoctorDetailVegaServiceInfo->setDoctorDetailActivityInfo->runtimes={}", activitySku.getRoundTimes());
                    Integer runtimes = Objects.isNull(activitySku.getRoundTimes()) ? 5 : activitySku.getRoundTimes();

                    String volunteerActiveName = doctorServiceSingleConfig.getVolunteerActiveName();
                    logger.info("DoctorDetailVegaServiceInfo->setDoctorDetailActivityInfo->volunteerActiveName={}", volunteerActiveName);
                    if(StringUtil.isNotBlank(volunteerActiveName)){
                        service.setServiceTypeName(volunteerActiveName.replace("{runtimes}",runtimes+""));
                    }else {
                        service.setServiceTypeName("图文"+runtimes+"轮次");
                    }
                    String volunteerActiveDesc = doctorServiceSingleConfig.getVolunteerActiveDesc();
                    logger.info("DoctorDetailVegaServiceInfo->setDoctorDetailActivityInfo->volunteerActiveDesc={}", volunteerActiveDesc);
                    if(StringUtil.isNotBlank(volunteerActiveDesc)){
                        String replace = volunteerActiveDesc.replace("{runtimes}", runtimes + "");
                        logger.info("DoctorDetailVegaServiceInfo->setDoctorDetailActivityInfo->replace={}", replace);
                        logger.info("DoctorDetailVegaServiceInfo->setDoctorDetailActivityInfo->desc={}", doctorServiceSingleConfig.getDesc());
                        doctorServiceSingleConfig.setDesc(replace);
                        logger.info("DoctorDetailVegaServiceInfo->setDoctorDetailActivityInfo->after desc={}", doctorServiceSingleConfig.getDesc());
                    }
                }
            } else {
                service.setCurrentPrice(service.getJdPrice());
            }
            // 如果义诊活动价格小于服务价格才显示义诊角标【义诊优化需求，义诊价格可能高于服务价格】
            if (Objects.nonNull(activitySku.getActivityPrice()) && activitySku.getActivityPrice().compareTo(new BigDecimal(service.getJdPrice())) < 0) {
                service.setActivityType(activitySku.getActivityType());
            }
        }
    }

    /**
     * 价格四舍五入，并去掉小数点
     * @param price 价格
     * @return 处理后价格
     */
    private String processPrice(BigDecimal price) {
        if(price == null){
            return "0";
        }
        if(price.equals(BigDecimal.ZERO)){
            return "0";
        }
        if(new BigDecimal(price.intValue()).compareTo(price)==0){
            //是整数
            return price.setScale(0, BigDecimal.ROUND_HALF_UP).toString();
        }else{
            //包含小数
            return price.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        }
    }

    /**
     * 获取服务确定唯一的key
     *
     * @param serviceInfoDTO 医生服务信息
     * @param needScene 是否需要场景拼接
     * @return 服务key
     */
    private String getServiceKey(DoctorServiceInfoClientDTO serviceInfoDTO, boolean needScene) {
        Integer serviceTypeId = serviceInfoDTO.getServiceTypeId();
        Integer businessTypeId = serviceInfoDTO.getBusinessTypeId();
        if (serviceTypeId == null || businessTypeId == null) {
            logger.info("DoctorDetailVegaServiceInfo->getServiceKey->serviceTypeId or businessTypeId is null");
        }
        String serviceKey = serviceTypeId + SPLIT_STR + businessTypeId;
        if (needScene) {
            if (StringUtils.isNotEmpty(serviceInfoDTO.getSceneCode())) {
                return serviceKey + SPLIT_STR + serviceInfoDTO.getSceneCode();
            }
        }
        return serviceKey;
    }

    /**
     * 解析医生服务列表配置
     *
     * @param doctorServiceConfig 医生服务配置
     * @return 医生服务类型拼接key，医生配置信息
     */
    private Map<String, DoctorServiceInfoConfig> getServiceConfigList(Map<String, Object> doctorServiceConfig) {
        logger.info("DoctorDetailVegaServiceInfo->getServiceConfigList->doctorServiceConfig={}", JSON.toJSONString(doctorServiceConfig));
        Map<String, DoctorServiceInfoConfig> doctorServiceInfoMap = new HashMap<>();
        if (Objects.isNull(doctorServiceConfig)) {
            logger.error("DoctorDetailVegaServiceInfo->getServiceConfigList->doctorService is null");
            return doctorServiceInfoMap;
        }
        Object showServiceListObj = doctorServiceConfig.get(DoctorDetailConstant.SHOW_SERVICE_List_KEY);
        if (Objects.isNull(showServiceListObj)) {
            logger.error("DoctorDetailVegaServiceInfo->getServiceConfigList->医生服务为null");
            return doctorServiceInfoMap;
        }
        List<Map<String, Object>> showServiceList = (List<Map<String, Object>>) showServiceListObj;
        for (Map<String, Object> item : showServiceList) {
            for (Map.Entry<String, Object> serviceItem : item.entrySet()) {
                String key = serviceItem.getKey();
                if (!doctorServiceInfoMap.containsKey(key)) {
                    Map<String, Object> serviceInfoMap = (Map<String, Object>) serviceItem.getValue();
                    DoctorServiceInfoConfig serviceConfig = new DoctorServiceInfoConfig();
                    Object icon = serviceInfoMap.get(DoctorDetailConstant.SERVICE_ICON);
                    serviceConfig.setIcon(icon == null ? null : icon.toString());
                    Object name = serviceInfoMap.get(DoctorDetailConstant.SERVICE_NAME);
                    serviceConfig.setName(name == null ? null : name.toString());
                    Object name2 = serviceInfoMap.get(DoctorDetailConstant.SERVICE_NAME2);
                    serviceConfig.setName2(name2 == null ? null : name2.toString());
                    Object excludeSubList = serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXCLUDE_SUBLIST);
                    serviceConfig.setExcludeSubList(excludeSubList == null ? null : (List<String>) excludeSubList);
                    Object subListInfo = serviceInfoMap.get(DoctorDetailConstant.SERVICE_SUBLIST_INFO);
                    serviceConfig.setSubListInfo(subListInfo == null ? null : (Map<String, Object>) subListInfo);
                    Object ext = serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXT);
                    serviceConfig.setExt(ext == null ? null : (Map<String, Object>) ext);
                    Object splitChar = serviceInfoMap.get(DoctorDetailConstant.SERVICE_SPLIT_CHAR);
                    serviceConfig.setSplitChar(splitChar == null ? null : splitChar.toString());
                    Object desc= serviceInfoMap.get(DoctorDetailConstant.SERVICE_DESC);
                    serviceConfig.setDesc(desc==null?null:desc.toString());
                    Object priceDesc= serviceInfoMap.get(DoctorDetailConstant.SERVICE_PRICE_DESC);
                    serviceConfig.setPriceDesc(priceDesc==null?null:priceDesc.toString());
                    Object customSessionRound= serviceInfoMap.get(DoctorDetailConstant.CUSTOM_SESSION_ROUND);
                    serviceConfig.setCustomSessionRound(customSessionRound == null ? null : (Integer) customSessionRound);
                    Object volunteerActiveDesc = serviceInfoMap.get(DoctorDetailConstant.SERVICE_VOLUNTEERACTIVEDESC);
                    serviceConfig.setVolunteerActiveDesc(volunteerActiveDesc == null ? null : volunteerActiveDesc.toString());
                    serviceConfig.setSkuLinkUrl(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_SKU_LINK_URL)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_SKU_LINK_URL).toString());
                    doctorServiceInfoMap.put(key, serviceConfig);
                }
            }
        }
        logger.info("DoctorDetailVegaServiceInfo->getServiceConfigList->doctorServiceInfoMap={}",JSON.toJSONString(doctorServiceInfoMap));
        return doctorServiceInfoMap;
    }
}

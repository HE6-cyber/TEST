package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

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
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.SearchBuriedPointUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorServiceMarkDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorDetailServiceUnit;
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
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.servicepackage.ServicePackageClientDTO;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Future;

/**
 * 医生具备问诊服务能力
 * 使用DoctorDetailServiceInfoImpl组件替换该组件
 *
 */
@Deprecated
@Component("serviceListNew")
public class DoctorDetailNewServiceListImpl implements DoctorDetailServiceUnit {

    /**
     * 日志组件
     */
    Logger logger = LoggerFactory.getLogger(DoctorDetailNewServiceListImpl.class);

    /**
     * 活动服务
     */
    @Resource
    private ActivityService activityService;

    /**
     * schedulePlanExportService
     */
    @Resource
    private SchedulePlanExportService schedulePlanExportService;

    /**
     * 医生服务包
     */
    @Resource
    private DoctorServicePackageRpc doctorServicePackageRpc;

    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 随访任务
     */
    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;

    /**
     * 异步执行
     */
    @Resource
    private CouponAmountAsyncService couponAmountAsyncService;


    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;

    /**
     * 灰度接口
     */
    @Autowired
    private GrayscaleService grayscaleService;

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
    /**
     *  问诊单信息接口
     */
    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;


    /**
     *
     * 组装医生服务信息
     *
     * @param doctorDetail             医生基础信息
     * @param doctorDetailResponse     医生详情返回结果
     * @param doctorDetailConfigModule 医生详情配置信息
     */
    @Override
    @JProfiler(jKey = "doctor_detail_frame_serviceListNew", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            logger.info("doctorDetail val={},doctorDetailResponse val={},doctorDetailConfigModule val={},queryDoctorDetailParam val={}", JSON.toJSONString(doctorDetail), JSON.toJSONString(doctorDetailResponse), JSON.toJSONString(doctorDetailConfigModule), queryDoctorDetailParam.toString());
            Object doctorServiceObj = doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_SERVICE_KEY);
            if (Objects.isNull(doctorServiceObj)) {
                logger.warn("doctor_detail_frame_serviceListNew doctorService config is empty");
                return;
            }

            Map<String, Object> doctorService = (Map<String, Object>) doctorServiceObj;
            Map<String, DoctorServiceInfoConfig> duccDoctorService = getServiceConfigList(doctorService);
            if (CollectionUtils.isEmpty(duccDoctorService)) {
                logger.error("doctor_detail_frame_serviceListNew doctorService is null");
                return;
            }
            // 判断是否为云影像场景，并医生服务白名单
            List<String> duccWhiteList = null;
            boolean cloudVideoFlag = false;
            if (queryDoctorDetailParam.getInquiryGuideScene() != null && queryDoctorDetailParam.getInquiryGuideScene() == 4) {
                cloudVideoFlag = true;
                String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_DEATIL_SERVICE_WHITELIST, "");
                if (StringUtil.isNotBlank(stringConfig)){
                    duccWhiteList = JsonUtil.parseArray(stringConfig, String.class);
                }
            }

            Map<String, Services> serviceMap = this.builderServiceMap(doctorDetail, duccDoctorService, doctorService, duccWhiteList,queryDoctorDetailParam);
            logger.info("doctor_detail_frame_serviceListNew serviceMap val={}",JSON.toJSONString(serviceMap));

            // 设置慢病服务包 云影像时屏蔽
            if (!cloudVideoFlag) {
                setServicePackage(doctorDetailResponse.getDoctorId(), queryDoctorDetailParam.getOnLineChannelName(), serviceMap, duccDoctorService);
            }
            logger.info("doctor_detail_frame_serviceListNew serviceMap valNew={}",JSON.toJSONString(serviceMap));

            // todo 判断是诊前还是诊后诊前
            Boolean diagFlag = checkBeforerDiag(queryDoctorDetailParam);
            logger.info("doctor_detail_frame_serviceListNew serviceMap val={}",diagFlag);
            // 排序
            Collection<Services> sortedServiceList  = this.getSortedServiceVal(doctorService, serviceMap,diagFlag);
            // 设置角标
            setComerMarkType(sortedServiceList, doctorDetail.getDoctorServiceInfoClientDTO(),doctorService);
            logger.info("doctor_detail_frame_serviceListNew sorted val={}",JSON.toJSONString(sortedServiceList));
            doctorDetailResponse.setServiceList(new ArrayList<>(sortedServiceList));

            List<DoctorServiceInfoClientDTO> serviceInfoList = doctorDetail.getDoctorServiceInfoClientDTO();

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
                logger.error("doctor_detail_frame_serviceListNew getLowest error", e);
            }
            logger.info("查询获取的最低价sku为={}",JSON.toJSONString(lowestSku));
            doctorDetailResponse.setLowestSku(lowestSku);
        } catch (Exception e) {
            logger.error("医生服务接口解析失败", e);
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
     * 获取排序后的值
     *
     * @param doctorService
     * @param doctorDetailMap
     * @return
     */
    private Collection<Services> getSortedServiceVal(Map<String, Object> doctorService, Map<String, Services> doctorDetailMap,Boolean flag) {
        Object serviceSort;
        if (flag){
             serviceSort = doctorService.get(DoctorDetailConstant.BEFORE_SERVICE_SORT_KEY);
        }else {
            serviceSort = doctorService.get(DoctorDetailConstant.AFTER_SERVICE_SORT_KEY);
        }
        LinkedList<Services> result = new LinkedList<>();
        if (Objects.isNull(serviceSort)) {
            for (Map.Entry<String, Services> item : doctorDetailMap.entrySet()) {
                result.add(item.getValue());
            }
            return result;
        }

        Map<String, Integer> serviceSortMap = (Map<String, Integer>) serviceSort;
        //根据value排序
        Map<String, Integer> sortedServiceMap = sortByValueAscending(serviceSortMap);
        logger.info("doctor_detail_frame_serviceListNew sorted service sortedServiceMap={}",JSON.toJSONString(sortedServiceMap));
        //以排序的map为准，将结果生成有序再返回
        for (Map.Entry<String, Integer> item : sortedServiceMap.entrySet()) {
            String key = item.getKey();
            if (doctorDetailMap.containsKey(key)) {
                result.add(doctorDetailMap.get(key));
            }
        }
        logger.info("result val={}",JSON.toJSONString(result));
        return result;
    }
    /**
     * * 装组服务
     * * 查询的结果与ducc匹配，能够匹配上的则显示
     * * 先匹配服务大类()的，再匹配小的，同时匹配要排除的项
     *
     * 这一大坨就是在过滤服务和修改服务信息里的部分属性
     *
     * @param dto
     * @param duccDoctorService
     * @param doctorService
     * @param duccWhiteList 云影像医生服务白名单
     */
    private Map<String, Services> builderServiceMap(DoctorInfoDetailClientDTO dto, Map<String, DoctorServiceInfoConfig> duccDoctorService, Map<String, Object> doctorService, List<String> duccWhiteList,QueryDoctorDetailParam queryDoctorDetailParam) {
        List<DoctorServiceInfoClientDTO> serviceInfoList = dto.getDoctorServiceInfoClientDTO();
        if (CollectionUtil.isEmpty(serviceInfoList)) {
            return Maps.newHashMap();
        }
        //服务对应关系
        Map<String, List<Services>> servicesMap = new HashMap<>();
        Long doctorId = dto.getDoctorId();
        //获取医生对应的活动信息
        Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(Collections.singletonList(doctorId));
        //需要排除的scene
        Map<String, String> excludeSceneMap = getExcludeScene(doctorService);
        logger.info("doctor_detail_frame_serviceListNew 过滤场景的scene val={}",JSON.toJSONString(excludeSceneMap));
        //获取租户对应医生来源配置
        Map<String, Integer> tenantSourceMap = getTenantSource(doctorService);


        Integer surveyCount = 0;
        String surveyName = "";
        for (DoctorServiceInfoClientDTO serviceInfoDTO : serviceInfoList) {
            // 医生主页服务露出，屏蔽诊后0元随访
            if (ServiceTypeEnum.SUPPLEMENT.getId().equals(serviceInfoDTO.getServiceTypeId()) &&
                    BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType().equals(serviceInfoDTO.getBusinessTypeId()) &&
                    "commonZero".equals(serviceInfoDTO.getSceneCode())
            ) {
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
                continue;
            }
            //不带场景
            String serviceKey = getServiceKey(serviceInfoDTO, false);
            //带场景
            String serviceSceneKey = getServiceKey(serviceInfoDTO, true);
            if (!duccDoctorService.containsKey(serviceKey)) {
                logger.warn("在ducc中找不到配置的服务,serviceInfoDTO val={}", JSON.toJSONString(serviceInfoDTO));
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
                    logger.info("DoctorDetailServiceListImpl -> 非便捷复诊。其他追问场景继续屏蔽 {}", JSON.toJSONString(serviceInfoDTO));
                    continue;
                }
            }
            // 便捷复诊功能开关开关
            Boolean fastServiceFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAST_SERVICE_EXAMINE_SWITCH, true);
            // 便捷复诊AB方案 开关开关
            Boolean fastServiceABFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAST_SERVICE_EXAMINE_SWITCH_AB, true);
            Boolean examineMinutelyBlFlag = false;
            // 图文追问 便捷复诊 新增服务服务是不是展示逻辑
            if (Objects.nonNull(serviceInfoDTO.getSceneCode())
                    && ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId())
                    && BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId())
                    && SceneCodeEnum.EXAMINE_MINUTELY.getCode().equals(serviceInfoDTO.getSceneCode())
                    && fastServiceFlag) {
                // 便捷复诊AB方案打开。不满足AB规则的过滤
                if (fastServiceABFlag) {
                    if (!grayBoolSwitch(queryDoctorDetailParam.getPin())) {
                        continue;
                    }
                }
                //是否符合展示服务要求
                Boolean examineMinutelyBl = doctorBaseInfoService.checkDoctorShowFastService(dto.getDoctorId(), queryDoctorDetailParam.getPin());
                examineMinutelyBlFlag = examineMinutelyBl;
                logger.info("DoctorDetailServiceListImpl -> 是否符合展示便捷复诊服务要求  doctorId={}, userPin={}, examineMinutelyBl={}", dto.getDoctorId(), queryDoctorDetailParam.getPin(), examineMinutelyBl);
                // 开关打开且不符合要求 不展示服务
                if (!examineMinutelyBl) {
                    continue;
                }
                serviceKey = serviceSceneKey;
            }

            // 诊后申请开药逻辑，存在申请开药服务且医生和患者存在诊后报道关系才展示服务
            if (Objects.nonNull(serviceInfoDTO.getSceneCode()) && SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(serviceInfoDTO.getSceneCode())) {
                if (Objects.isNull(queryDoctorDetailParam.getPin())) {
                    continue;
                }
                // 开药门诊入口开关
                Boolean flag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.APPLY_PRESCRIBE_MEDICINE_SWITCH, true);
                Boolean openFlag = afterPreDiagorderService.judgePrescriptionClinicShow(queryDoctorDetailParam.getPin(), dto.getDoctorId());
                if (!flag || !openFlag) {
                    continue;
                }
                serviceKey = serviceSceneKey;
            }

            //查询医生排班开关
            boolean querySchedulePlanSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_SCHEDULE_PLAN_SWITCH, false);
            // 预约加号服务，查询排班，如果没有排班则不展示服务
            if (BusinessTypeEnum.PLUS_SIGN_DIAG.getType().equals(serviceInfoDTO.getBusinessTypeId()) && querySchedulePlanSwitch) {
                String skuId = serviceInfoDTO.getSkuId().toString();
                ClientInfo clientInfo = getClientInfo();
                Result<Map<String, Map<String, SchedulePlanDTO>>> schedulePlanListByOrgId = schedulePlanExportService.getSchedulePlanListByOrgId(doctorId.toString(), skuId, clientInfo);
                logger.info("DoctorDetailServiceListImpl->getSchedulePlanListByOrgId->schedulePlanListByOrgId={}", JSON.toJSONString(schedulePlanListByOrgId));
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
            DoctorServiceInfoConfig doctorServiceConfig = duccDoctorService.get(serviceKey);
            serviceInfoDTO.setServiceTypeName(doctorServiceConfig.getName());
            if(CollectionUtil.isNotEmpty(dto.getProfessionInfoList())
                    && dto.getProfessionInfoList().get(0).getProfessionType() != null
                    && dto.getProfessionInfoList().get(0).getProfessionType() != 1
                    && StringUtil.isNotBlank(doctorServiceConfig.getName2())){
                serviceInfoDTO.setServiceTypeName(doctorServiceConfig.getName2());
            }
            Services services = builderServices(dto.getDoctorId(), serviceInfoDTO, activityMap,doctorServiceConfig);
            services.setSkuImg(doctorServiceConfig.getIcon());
            if (fastServiceFlag && examineMinutelyBlFlag) {
                // 复诊便携服务 自定义轮次信息
                services.setSessionRound(doctorServiceConfig.getCustomSessionRound());
            }
            if (services.getCurrentPrice() != null) {
                // 随访的单独处理
                if(ServiceTypeEnum.SUPPLEMENT.getId().equals(serviceInfoDTO.getServiceTypeId()) &&
                        BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType().equals(serviceInfoDTO.getBusinessTypeId())){
                    surveyCount = surveyCount+1;
                    surveyName = serviceInfoDTO.getSkuName();
                    services.setServiceSceneTime(null);
                }else{
                    setServiceDiagTime(doctorServiceConfig, serviceSceneKey, services);
                }
                //设置分隔符
                services.setSplitChar(doctorServiceConfig.getSplitChar());
                services.setPriceDesc(doctorServiceConfig.getPriceDesc());
            }
            services.setDesc(doctorServiceConfig.getDesc());
            //根据租户获取配置中"医生来源"信息
            if (tenantSourceMap.containsKey(dto.getTenantId())) {
                services.setSourceId(tenantSourceMap.get(dto.getTenantId()));
            }
            if (!servicesMap.containsKey(serviceKey)) {
                servicesMap.computeIfAbsent(serviceKey, s -> new ArrayList<>());
            }
            servicesMap.get(serviceKey).add(services);
        }
        logger.info("DoctorDetailServiceListImpl->builderServiceMap->servicesMap={}", JsonUtil.toJSONString(servicesMap));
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
                Future<Boolean> amountFuture = couponAmountAsyncService.queryCouponedAmount(service,queryDoctorDetailParam.getPin(),queryDoctorDetailParam.getChannel(), MDC.get(SystemConstant.RX_LOGID), true);
                futuresAmount.add(amountFuture);
            }
        }
        for (Future<Boolean> future : futuresAmount) {
            try {
                future.get();
            } catch (Exception e) {
                logger.error("DoctorBasicServiceImpl -> queryCouponedAmount --> future.get", e);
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
            inProgressSkuTaskCountQueryParam.setDoctorId(doctorId);
            inProgressSkuTaskCountQueryParam.setUserPin(queryDoctorDetailParam.getPin());
            inProgressSkuTaskCountQueryParam.setTenantType(StringUtil.isNotBlank(dto.getTenantId()) ? dto.getTenantId() : "JD8888");
            inProgressSkuTaskCountQueryParam.setBusinessLine(1);
            Integer doingCount = 0;
            try{
                if (StringUtil.isNotBlank(queryDoctorDetailParam.getPin())){
                    doingCount = surveyPlanRpcService.queryInProgressSkuTaskCount(inProgressSkuTaskCountQueryParam);
                }
            }catch (Exception e){
                logger.warn("DialogDoctorDetailServiceListImpl->builderServiceMap 进行中的随访查询错误",e);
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
                    logger.warn("DialogDoctorDetailServiceListImpl->builderServiceMap 随访模板查询错误",e);
                }
            }
        }
        return finalMap;
    }

    /**
     * 便捷复诊 灰度方案 满足返回true
     * @param userPin
     * @return
     */
    private boolean grayBoolSwitch(String userPin){
        //开始灰度
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName(GrayscaleConstants.EXAMINE_MINUTELY_SWITCH);
        dto.setPin(userPin==null?GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        if(grayResult.getGrayscaleResultBool()){
            return true;
        }
        logger.info("没有满足切量,不执行该组件,grayBoolSwitch");
        return false;
    }

    /**
     * 设置服务问诊时长
     *
     * @param doctorServiceConfig
     * @param serviceSceneKey
     * @param services
     */
    private void setServiceDiagTime(DoctorServiceInfoConfig doctorServiceConfig, String serviceSceneKey, Services services) {
        Map<String, Object> subListInfoMap = doctorServiceConfig.getSubListInfo();
        String serviceDiagTime = DEFAULT_DIAG_TIME;
        boolean existsSubScene = false;
        if (CollectionUtils.isEmpty(subListInfoMap)) {
            logger.error("未设置问诊时长");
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
                    serviceDiagTime = minuteToHour(minute);
                }
                break;
            }
        }
        if (!existsSubScene) {
            logger.warn("未匹配上场景，场景为"+serviceSceneKey);
            logger.warn("未匹配上问诊时间，serviceSceneKey val={} doctorServiceConfig={}", serviceSceneKey, JSON.toJSONString(doctorServiceConfig));
        } else {
            services.setServiceSceneTime(serviceDiagTime);
        }
    }

    /**
     * 获取排除场景
     *
     * @param doctorService
     * @return
     */
    private Map<String, String> getExcludeScene(Map<String, Object> doctorService) {
        Map<String, String> sceneMap = new HashMap<>();
        Object excludeScene = doctorService.get(DoctorDetailConstant.EXCLUDE_SCENE_KEY);
        if (Objects.isNull(excludeScene)) {
            return sceneMap;
        }
        List<String> sceneList = (List<String>) excludeScene;
        for (String scene : sceneList) {
            sceneMap.put(scene, scene);
        }
        return sceneMap;
    }
    /**
     * 获取角标排除场景
     *
     * @param doctorService
     * @return
     */
    private Map<String, String> getExcludeMarkScene(Map<String, Object> doctorService) {
        Map<String, String> sceneMap = new HashMap<>();
        Object excludeScene = doctorService.get(DoctorDetailConstant.EXCLUDE_MARK_SCENE_KEY);
        if (Objects.isNull(excludeScene)) {
            return sceneMap;
        }
        List<String> sceneList = (List<String>) excludeScene;
        for (String scene : sceneList) {
            sceneMap.put(scene, scene);
        }
        return sceneMap;
    }

    /**
     * 获取角标配置 之后可优化角标配置到这里
     *
     * @param doctorService
     * @return
     */
    private String getMarkSceneConfigStr(Map<String, Object> doctorService, String serviceKey) {
        String markSceneConfigStr = null;
        Object markConfig = doctorService.get(DoctorDetailConstant.MARK_SCENE_CONFIG_KEY);
        if (Objects.isNull(markConfig)) {
            return markSceneConfigStr;
        }
        Map<String, String> markConfigServiceMap = (Map<String, String>) markConfig;
        logger.info("sorted service markConfigServiceMap={}",JSON.toJSONString(markConfigServiceMap));
        //以排序的map为准，将结果生成有序再返回
        for (Map.Entry<String, String> item : markConfigServiceMap.entrySet()) {
            String key = item.getKey();
            if (serviceKey.equals(key)) {
                markSceneConfigStr = item.getValue();
                break;
            }
        }
        return markSceneConfigStr;
    }
    /**
     * 获取租户sourceID配置
     *
     * @param doctorService
     * @return
     */
    private Map<String, Integer> getTenantSource(Map<String, Object> doctorService) {
        Map<String, Integer> sourceMap = new HashMap<>();
        Object tenantSource = doctorService.get(DoctorDetailConstant.TENANT_SOURCE);
        if (Objects.isNull(tenantSource)) {
            return sourceMap;
        }
        try {
            return (Map<String, Integer>) tenantSource;
        } catch (Exception e) {
            logger.error("DoctorDetailServiceListImpl-->getTenantSource, error");
        }
        return sourceMap;
    }

    /**
     * 获取服务key
     *
     * @param doctorServiceInfo
     * @return
     */
    private String getServiceKey(DoctorServiceInfoClientDTO doctorServiceInfo, boolean needScene) {
        Integer serviceTypeId = doctorServiceInfo.getServiceTypeId();
        Integer businessTypeId = doctorServiceInfo.getBusinessTypeId();
        if (serviceTypeId == null || businessTypeId == null) {
            logger.info("serviceTypeId  or businessTypeId is null");
        }
        String serviceKey = serviceTypeId + SPLIT_STR + businessTypeId;
        if (needScene) {
            if (StringUtils.isNotEmpty(doctorServiceInfo.getSceneCode())) {
                return serviceKey + SPLIT_STR + doctorServiceInfo.getSceneCode();
            }
        }
        return serviceKey;
    }

    /**
     * 获取服务key
     *
     * @param services
     * @return
     */
    private String getSortServiceKey(Services services, boolean needScene) {
        Integer serviceTypeId = services.getServiceTypeId();
        Integer businessTypeId = services.getBusinessTypeId();
        if (serviceTypeId == null || businessTypeId == null) {
            logger.info("serviceTypeId  or businessTypeId is null");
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
     * 获取服务列表list
     *
     * @param doctorService
     * @return
     */
    private Map<String, DoctorServiceInfoConfig> getServiceConfigList(Map<String, Object> doctorService) {
        logger.info("getServiceConfigList doctorService val={}", JSON.toJSONString(doctorService));
        Map<String, DoctorServiceInfoConfig> doctorServiceInfoMap = new HashMap<>();
        if (CollectionUtils.isEmpty(doctorService)) {
            logger.error("doctorService is null");
            return doctorServiceInfoMap;
        }
        Object showServiceListObj = doctorService.get(DoctorDetailConstant.SHOW_SERVICE_List_KEY);

        if (showServiceListObj == null) {
            logger.error("医生服务为null");
            return doctorServiceInfoMap;
        }
        List<Map<String, Object>> showServiceList = (List<Map<String, Object>>) showServiceListObj;
        for (Map<String, Object> item : showServiceList) {
            for (Map.Entry<String, Object> serviceItem : item.entrySet()) {
                String key = serviceItem.getKey();
                if (!doctorServiceInfoMap.containsKey(key)) {
                    DoctorServiceInfoConfig serviceInfo = convertServiceInfo(serviceItem);
                    doctorServiceInfoMap.put(key, serviceInfo);
                }
            }
        }
        logger.info("doctorServiceInfoMap val={}",JSON.toJSONString(doctorServiceInfoMap));
        return doctorServiceInfoMap;
    }

    /**
     * 生成服务信息
     *
     * @param serviceInfo
     * @return
     */
    private DoctorServiceInfoConfig convertServiceInfo(Map.Entry<String, Object> serviceInfo) {
        Map<String, Object> serviceInfoMap = (Map<String, Object>) serviceInfo.getValue();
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
        return serviceConfig;
    }

    /**
     * 创建用户参数
     *
     * @return 客户端数据
     */
    private ClientInfo getClientInfo() {
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setBusinessTypeId(PLUS_SING_DIAG_TYPE_ID);
        clientInfo.setToken(TOKEN);
        return clientInfo;
    }

    /**
     * 组装服务信息
     *
     * @param doctorId
     * @param item
     * @param activityMap
     * @return
     */
    private Services builderServices(Long doctorId, DoctorServiceInfoClientDTO item, Map<String, ActivitySkuDTO> activityMap,DoctorServiceInfoConfig doctorServiceConfig) {
        Services sers = new Services();
        sers.setCurrentPrice(processPrice(item.getCurrentPrice()));
        sers.setJdPrice(processPrice(item.getJdPrice()));
        sers.setServiceTypeId(item.getServiceTypeId());
        sers.setServiceTypeName(item.getServiceTypeName());
        sers.setSkuId(item.getSkuId());

        sers.setSourceId(item.getSourceId());
        sers.setSourceName(item.getSourceName());
        sers.setSkuImg(item.getSkuImg());
        sers.setSkuName(item.getSkuName());
        sers.setServiceUserNum(item.getServiceUserNum());
        sers.setOnSellStatus(item.getOnSellStatus());

        sers.setSceneCode(item.getSceneCode());
        sers.setBusinessTypeId(item.getBusinessTypeId());
        sers.setTeamId(item.getTeamId());
        sers.setTeamName(item.getTeamName());
        sers.setTeamMemberAmount(item.getTeamMemberAmount());
        sers.setMainSceneCode(item.getSceneCode());
        sers.setServiceGroupId(item.getServiceGroupId());
        sers.setDoctorServiceType(DoctorServiceTypeEnum.DIAGNOSE_SERVICE.getType());
        //设置服务活动相关信息
        setDoctorDetailActivityInfo(doctorId, sers, activityMap,doctorServiceConfig);
        return sers;
    }

    /**
     * 价格四舍五入，并去掉小数点
     * @param price
     * @return
     */
    private String processPrice(BigDecimal price){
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
     * 医生详情，设置医生义诊活动信息
     */
    private void setDoctorDetailActivityInfo(Long doctorId, Services service, Map<String, ActivitySkuDTO> activityMap,DoctorServiceInfoConfig doctorServiceConfig) {
        logger.info("DoctorBaseInfoServiceImpl-->setDoctorDetailActivityInfo, doctorServiceConfig={}", JsonUtil.toJSONString(doctorServiceConfig));
        //从map中获取医生SKU对应的活动信息
        logger.info("DoctorBaseInfoServiceImpl-->setDoctorDetailActivityInfo, doctorId={}, skuId={}", doctorId, service.getSkuId());
        ActivitySkuDTO activitySku = activityMap.get(doctorId + "-" + service.getSkuId());
        logger.info("DoctorBaseInfoServiceImpl-->setDoctorDetailActivityInfo, activitySku={}, service={}", JsonUtil.toJSONString(activitySku), JsonUtil.toJSONString(service));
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
//                        && BusinessTypeEnum.COMMON.getType().equals(service.getBusinessTypeId()) && "sessionRound".equals(service.getSceneCode())) {
                        && BusinessTypeEnum.COMMON.getType().equals(service.getBusinessTypeId())) {
                    logger.info("DoctorDetailServiceListImpl->setDoctorDetailActivityInfo->runtimes={}", activitySku.getRoundTimes());
                    Integer runtimes = Objects.isNull(activitySku.getRoundTimes()) ? 5 : activitySku.getRoundTimes();

                    String volunteerActiveName = doctorServiceConfig.getVolunteerActiveName();
                    logger.info("DoctorDetailServiceListImpl->setDoctorDetailActivityInfo->volunteerActiveName={}", volunteerActiveName);
                    if(StringUtil.isNotBlank(volunteerActiveName)){
                        service.setServiceTypeName(volunteerActiveName.replace("{runtimes}",runtimes+""));
                    }else {
                        service.setServiceTypeName("图文"+runtimes+"轮次");
                    }


                    String volunteerActiveDesc = doctorServiceConfig.getVolunteerActiveDesc();
                    logger.info("DoctorDetailServiceListImpl->setDoctorDetailActivityInfo->volunteerActiveDesc={}", volunteerActiveDesc);
                    if(StringUtil.isNotBlank(volunteerActiveDesc)){
                        String replace = volunteerActiveDesc.replace("{runtimes}", runtimes + "");
                        logger.info("DoctorDetailServiceListImpl->setDoctorDetailActivityInfo->replace={}", replace);
                        logger.info("DoctorDetailServiceListImpl->setDoctorDetailActivityInfo->desc={}", doctorServiceConfig.getDesc());
                        doctorServiceConfig.setDesc(replace);
                        logger.info("DoctorDetailServiceListImpl->setDoctorDetailActivityInfo-> after desc={}", doctorServiceConfig.getDesc());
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
     * 设置服务角标类型
     * @param sortedServiceList
     */
    private void setComerMarkType(Collection<Services> sortedServiceList, List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO,Map<String, Object> doctorService){
        if (CollectionUtil.isEmpty(sortedServiceList)) {
            return;
        }
        // 角标排除场景
        Map<String, String> excludeMarkScene = getExcludeMarkScene(doctorService);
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
            logger.info("DoctorBaseInfoServiceImpl-->setComerMarkType, diagServiceLength={}", diagServiceLength);
            if (contentMap.containsKey(contentKey)) {
                contentMap.put(contentKey, contentMap.get(contentKey) + "/" + diagServiceLength);
                continue;
            }
            contentMap.put(contentKey, diagServiceLength);
        }
        logger.info("DoctorBaseInfoServiceImpl-->setComerMarkType, contentMap={}", JsonUtil.toJSONString(contentMap));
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
                String markConfigStr = getMarkSceneConfigStr(doctorService, serviceMarkKey);
                if (markConfigStr != null) {
                    if (SceneCodeEnum.EXAMINE_MINUTELY.getCode().equals(services.getSceneCode())) {
                        services.setComerMarkType(EXAMINE_MINUTELY_MARK_TYPE);
                    }
                    services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO(markConfigStr));
                }
            }

        }
    }

    public void setServicePackage(Long docId, String onLineChannelName,Map<String, Services> serviceMap, Map<String, DoctorServiceInfoConfig> duccDoctorService) {
        boolean queryPackageSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_SERVICE_PACKAGE_SWITCH, false);
        if (!queryPackageSwitch) {
            return;
        }
        List<ServicePackageClientDTO> servicePackageClientDTOS = doctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(docId, onLineChannelName);
        if (CollectionUtil.isEmpty(servicePackageClientDTOS)) {
            logger.info("DoctorDetailServiceListImpl-->setMinPriceServicePackageToService, servicePackageClientDTOS is empty");
            return;
        }
        DoctorServiceInfoConfig doctorServiceInfoConfig = duccDoctorService.get(SERVICE_PACKAGE);
        //获取最低价格服务包，用于医生主页展示
        ServicePackageClientDTO servicePackage = servicePackageClientDTOS.stream().min(Comparator.comparing(ServicePackageClientDTO::getServicePackagePrice)).get();

        Services services = covertServicePackageToService(servicePackage, doctorServiceInfoConfig);
        serviceMap.put(SERVICE_PACKAGE,services);
    }

    /**
     * 服务包对象转换为服务对象
     * @param servicePackage 服务包信息
     * @return 服务信息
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
    private Boolean checkBeforerDiag(QueryDoctorDetailParam queryDoctorDetailParam){
        QueryDoctorUserRelationParam param  = new QueryDoctorUserRelationParam();
        param.setUserPin(queryDoctorDetailParam.getPin());
        param.setDoctorId(queryDoctorDetailParam.getDoctorId());
        List<DiagDoctorUserRelationInfo> diagDoctorUserRelationInfos = diagInfoQueryExportRpc.queryDoctorUserRelations(param);
        if (CollectionUtils.isEmpty(diagDoctorUserRelationInfos)){
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }
}

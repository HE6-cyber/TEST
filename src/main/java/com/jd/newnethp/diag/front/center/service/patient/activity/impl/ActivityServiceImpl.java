package com.jd.newnethp.diag.front.center.service.patient.activity.impl;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivityServiceDetailDTO;
import com.jd.medicine.inventory.export.dto.ActivitySkuInfoDTO;
import com.jd.medicine.inventory.export.dto.DoctorSkuInfoDTO;
import com.jd.medicine.inventory.export.dto.FictitiousActivityDTO;
import com.jd.medicine.inventory.export.param.ActivityAttendDetailQueryParam;
import com.jd.medicine.inventory.export.param.ClientInfo;
import com.jd.medicine.inventory.export.param.DoctorActivityInfoParam;
import com.jd.newnethp.diag.front.center.common.constants.*;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.doctordetail.DoctorDetailConfigDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorDetailModuleDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityUtil;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.CouponAmountAsyncService;
import com.jd.newnethp.diag.front.center.service.patient.base.domain.DoctorServiceInfoConfig;
import com.jd.newnethp.diag.front.center.service.patient.base.param.QueryDoctorDetailParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.coupon.service.CouponInfoService;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.remote.PriceInfoServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.teamquery.NethpTeamQueryClientRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.SceneCodeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.in.diag.export.im.dto.PatientDoctorRelationPinDTO;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.SortParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamInfoDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.MDC;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *
 * @author dupenglun
 * @date 2020-11-12 18:05
 */
@Service
public class ActivityServiceImpl implements ActivityService {

    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DeductionInfoRpc deductionInfoRpc;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 优惠券接口
     */
    @Autowired
    CouponInfoService couponInfoService;

    @Resource
    private PriceInfoServiceRpc priceInfoServiceRpc;
    /**
     * 分隔符
     */
    private final static String SPLIT_STR = "-";
    @Autowired
    private CouponAmountAsyncService couponAmountAsyncService;
    @Autowired
    private NethpTeamQueryClientRpc NethpTeamQueryClientRpc;
    @Resource
    private VegaService vegaService;
    @Autowired
    private ImQueryExportRpc imQueryExportRpc;

    /**
     * 活动结束时，前端提示语
     */
    private static final String ACTIVITY_END_MESSAGE = "非常抱歉，当前活动已结束，感谢您的参与";

    /**
     * 活动名额为0时，前端提示语
     */
    private static final String ACTIVITY_REMAINING_NUM_ZERO = "非常抱歉，该医生的今日义诊活动名额已领完，恢复问诊价格";
    @Resource
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * 私人医生次卡展示顺序
     */
    private Map<String, Integer> privateDoctorServiceOrder = buildPrivateDoctorServiceOrder();
    private Map<String, Integer> buildPrivateDoctorServiceOrder() {
        Map<String, Integer> map = new HashMap<>();
        map.put("1-30-privateDoctorNew1",1);
        map.put("1-30-privateDoctorNew3",1);
        map.put("1-30-privateDoctorNew6",1);
        map.put("1-30-privateDoctorNew12",1);
        map.put("1-30-privateDocTimesCard1",2);
        map.put("1-30-privateDocTimesCard2",2);
        map.put("1-30-privateDocTimesCard3",2);
        map.put("1-30-privateDocTimesCard4",2);
        return map;
    }

    //私人医生次卡 sceneCodes
    private List<String> privateDoctorTimesServiceSceneCodes = Arrays.asList("privateDocTimesCard1","privateDocTimesCard2","privateDocTimesCard3","privateDocTimesCard4");


    /**
     * 根据医生id与skuId获取对应服务活动信息
     * @param doctorId
     * @param skuId
     * @return
     */
    @Override
    public DoctorSkuActivityDTO getDoctorServiceSkuActivity(Long doctorId, Long skuId,String userPin) {
        logger.info("ActivityServiceImpl-->getDoctorServiceSkuActivity, doctorId={}, skuId={}", doctorId, skuId);
        DoctorSkuActivityDTO doctorSkuActivity = new DoctorSkuActivityDTO();
        doctorSkuActivity.setSkuId(skuId);
        doctorSkuActivity.setShowRuleText(false);
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(doctorId);
        //获取医生活动信息
        Map<String, ActivitySkuDTO> activityMap = getDoctorActivityInfo(doctorIds);
        ActivitySkuDTO activitySku = activityMap.get(doctorId + "-" + skuId);
        if (activitySku != null) {
            //设置医生服务活动信息
            doctorSkuActivity.setActivityType(activitySku.getActivityType());
            doctorSkuActivity.setActivityRemainingNum(activitySku.getRemainingNum());
            if ((new Integer(0)).equals(activitySku.getRemainingNum())) {
                doctorSkuActivity.setPromptMessage(ACTIVITY_REMAINING_NUM_ZERO);
            }
            getLimitPopup(doctorId, skuId, doctorSkuActivity, userPin);
            doctorSkuActivity.setShowRuleText(true);
        } else {
            doctorSkuActivity.setPromptMessage(ACTIVITY_END_MESSAGE);
        }
        logger.info("ActivityServiceImpl-->getDoctorServiceSkuActivity, doctorSkuActivity={}", JsonUtil.toJSONString(doctorSkuActivity));
        return doctorSkuActivity;
    }

    /**
     * 查询活动信息
     * @param activityId
     * @return
     */
    @Override
    public ActivityExportDTO getActivityInfoById(String activityId) {
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ACTIVITY_CONFIG_KEY, "");
        Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
        logger.info("configMap val={}", JSON.toJSONString(configMap));
        Object json = configMap.get(activityId);
        if(Objects.isNull(json)){
            throw BusinessException.asBusinessException(AppBusinessErrorCode.ACTIVITY_ID_EMPTY);
        }
        logger.info("json val={}",JSON.toJSONString(json));
        ActivityExportDTO activityExportDTO = JsonUtil.parseObject(json.toString(), ActivityExportDTO.class);
        logger.info("activityExportDTO val={}",JSON.toJSONString(activityExportDTO));
        return activityExportDTO;
    }

    @Override
    public DiagCareServiceCardDTO getActivityInfoByIds(String pin,String body) {
        if (StringUtil.isAnyEmpty(pin,body)){
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(body);
        Long activityId = jsonObject.getLong("activityId");
        Long orderId = jsonObject.getLong("orderId");
        Long activityAttendId = jsonObject.getLong("activityAttendId");
        if (activityId == null && orderId ==null && activityAttendId == null){
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        ActivityAttendDetailQueryParam param = new ActivityAttendDetailQueryParam();
        param.setUserPin(pin);
        param.setActivityId(activityId);
        param.setActivityAttendId(activityAttendId);
        param.setJdOrderNo(orderId);

        ActivityServiceDetailDTO activityServiceDetailDTO = deductionInfoRpc.queryActivityServiceInfo(param);
        if (activityServiceDetailDTO == null){
            return null;
        }
        //获取用户可用优惠券集合
        List<PatientCouponDataDTO> userAllUsableCoupons = null;
        if (CollectionUtil.isNotEmpty(activityServiceDetailDTO.getCouponInfoList())){
            userAllUsableCoupons = couponInfoService.getUserAllUsableCoupons(param.getUserPin());
        }
        Map<String, BigDecimal> activityPrice = getActivityPrice();
        return ActivityUtil.buildDiagCareCardDetailDTOSResult(activityServiceDetailDTO, userAllUsableCoupons,activityPrice);
    }

    /**
     * @return map<活动id,价格>
     */
    @Override
    public Map<String, BigDecimal> getActivityPrice() {
        String config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAGCARD_ACTIVITYID_SKUID,"");
        if (StringUtil.isEmpty(config)){
            return null;
        }
        JSONObject jsonObject = JsonUtil.parseObject(config);
        //活动-价格 map
        Map<String, BigDecimal> map = new HashMap<>(jsonObject.size());
        //活动-sku map
        Map<String, Long> mappingMap = JsonUtil.parseObject(config, Map.class);

        List<String> skuIds = jsonObject.values().stream().map(s -> s.toString()).collect(Collectors.toList());
        //sku-价格 map
        Map<String, BigDecimal> realPriceInfoList = priceInfoServiceRpc.getRealPriceInfoList(skuIds);

        for (Map.Entry<String, Long> entry : mappingMap.entrySet()) {
            Long sku = entry.getValue();
            if (sku != null){
                BigDecimal bigDecimal = realPriceInfoList.get(sku.toString());
                if (bigDecimal == null){
                    continue;
                }
                map.put(entry.getKey(),bigDecimal);
            }
        }
        logger.info("ActivityServiceImpl.getActivityPrice result={}",JsonUtil.toJSONString(map));
        return map;
    }



    /**
     * 获取义诊轮次弹窗
     * @param doctorId
     * @param skuId
     * @return
     */
    private void getLimitPopup(Long doctorId, Long skuId,DoctorSkuActivityDTO doctorSkuActivity, String userPin) {
        logger.info("ActivityServiceImpl-->getLimitPopup, doctorId={}, skuId={}", doctorId, skuId);
        //先查看缓存是否有
        String monthLimitKey = userPin+"-"+doctorId+ FrontConstant.FREE_CLINIC_MONTH_LIMIT_KEY_SUFFIX;
        String dayLimitKey = userPin+FrontConstant.FREE_CLINIC_DAY_LIMIT_KEY_SUFFIX;
        String monthLimit = jimRedisService.get(monthLimitKey);
        String dayLimit = jimRedisService.get(dayLimitKey);
        logger.info("ActivityServiceImpl-->getLimitPopup,monthLimitKey:{}, dayLimitKey:{},monthLimit:{}, dayLimit:{}",
                monthLimitKey, dayLimitKey,monthLimit, dayLimit);
        if(StringUtils.isEmpty(monthLimit) && StringUtils.isEmpty(dayLimit)){
            return;
        }
        // 判断dayLimit是否是-1 如果是-1证明没有设置过期时间，避免患者用不了，删除这个key先保证患者可用，等后面解决了-1的问题，关闭中这个开关
        if(duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,DuccConstant.DAY_LIMIT_ACTIVITY_SWITCH,false)){
            if(!StringUtils.isEmpty(dayLimit) && Integer.parseInt(dayLimit) == -1){
                logger.error("ActivityServiceImpl-->getLimitPopup-dayLimit是-1,先删除这个key, doctorId={}, skuId={}", doctorId, skuId);
                jimRedisService.del(dayLimitKey);
            }
        }
        // 先判断本月是否向同一个医生只能问诊1次
        if(StringUtils.isEmpty(dayLimit) || (!StringUtils.isEmpty(dayLimit) && Integer.parseInt(dayLimit) > 0)){
            // 再判断每天是否已问诊3次
            if(StringUtils.isEmpty(monthLimit) || (!StringUtils.isEmpty(monthLimit) && Integer.parseInt(monthLimit) > 0)){
                return;
            } else {
                doctorSkuActivity.setRuleResult(1);
                doctorSkuActivity.setRuleText(FrontConstant.DOCTOR_ALREADY_LIMIT);
            }
        } else {
            String text = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_ACTIVITY_LIMIT_TEXT);
            doctorSkuActivity.setRuleText(text);
            doctorSkuActivity.setRuleResult(2);
        }
        getDetailService(doctorId, skuId, doctorSkuActivity,userPin);
        logger.info("ActivityServiceImpl-->getLimitPopup, doctorSkuActivity{}",
                JsonUtil.toJSONString(doctorSkuActivity));
    }

    /**
     * 获取具体服务
     *
     * @param doctorId
     * @param skuId
     * @param doctorSkuActivity
     */
    private void getDetailService(Long doctorId, Long skuId, DoctorSkuActivityDTO doctorSkuActivity,String userPin) {
        try {
            QueryDoctorDetailParam queryDoctorDetailParam = new QueryDoctorDetailParam();
            queryDoctorDetailParam.setDoctorId(doctorId);
            queryDoctorDetailParam.setPin(userPin);
            queryDoctorDetailParam.setStatus(-1);
            DoctorDetailClientParam doctorDetailClientParam = covertParam(queryDoctorDetailParam);
            DoctorInfoDetailClientDTO doctorDetail = doctorSearchRpc.queryDoctorInfoByDocId(doctorDetailClientParam);
            DoctorDetailConfigDTO doctorDetailResponse = new DoctorDetailConfigDTO();
            DoctorDetailModuleDTO doctorDetailConfigModule = this.initModule(queryDoctorDetailParam, doctorDetail);
            buildDoctorDetailInfo(doctorDetail, doctorDetailResponse, doctorDetailConfigModule, queryDoctorDetailParam);
            List<Services> serviceList = doctorDetailResponse.getServiceList();
            if (CollectionUtil.isNotEmpty(serviceList)) {
                List<DoctorServiceInfoDTO> list = new ArrayList<>();
                serviceList.stream().filter(Objects::nonNull).forEach(services -> convertService(list, services));
                doctorSkuActivity.setDoctorServices(list);
                logger.info("ActivityServiceImpl-->getDetailService->doctorSkuActivity={}", JsonUtil.toJSONString(doctorSkuActivity));
            }
        }catch (Exception e){
            Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_DIAG_EVENT_UPDATE_STOCK_LISTENER_ERROR, String.format("义诊弹窗的推荐服务查找异常！，logId=%s，traceId=%s", MDC.get(SystemConstant.RX_LOGID),MDC.get(SystemConstant.NHP_TRACE_LOGID)));

        }
    }
    /**
     * 转换类型
     */
    private void convertService(List<DoctorServiceInfoDTO> list,Services service) {
        DoctorServiceInfoDTO doctorServiceInfoDTO = new DoctorServiceInfoDTO();
        BeanUtils.copyProperties(service,doctorServiceInfoDTO);
        doctorServiceInfoDTO.setJdPrice(new BigDecimal(service.getJdPrice()));
        list.add(doctorServiceInfoDTO);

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
        if (org.apache.commons.lang3.StringUtils.isNotBlank(doctorInfoDetailClientDTO.getTenantId()) && org.apache.commons.collections.CollectionUtils.isNotEmpty(tenantIds) && tenantIds.contains(doctorInfoDetailClientDTO.getTenantId())) {
            doctorDetailConfigKey = doctorDetailConfigKey + "_" + doctorInfoDetailClientDTO.getTenantId();
        }
        DoctorDetailModuleDTO moduleDTO = initModule(doctorDetailConfigKey);
        moduleDTO.setPin(queryDoctorDetailParam.getPin());
        moduleDTO.setChannel(queryDoctorDetailParam.getChannel());
        moduleDTO.setComponentSkuList(queryDoctorDetailParam.getComponentSkuList());
        logger.info("ActivityServiceImpl-->initModule->构建医生详情模块信息结构={}", JsonUtil.toJSONString(moduleDTO));
        return moduleDTO;
    }
    /**
     * 根据配置获取组件模块
     *
     * @param configKey ducc配置key
     * @return
     */
    private DoctorDetailModuleDTO initModule(String configKey) {
        logger.info("ActivityServiceImpl-->initModule->configKey={}", configKey);
        DoctorDetailModuleDTO moduleDTO = new DoctorDetailModuleDTO();
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, configKey, "");
        if (StringUtil.isNotEmpty(stringConfig)) {
            try {
                Map<String, Object> configMap = JsonUtil.parseObject(stringConfig, Map.class);
                moduleDTO.setDoctorDetailConfig(configMap);
                if (MapUtils.isNotEmpty(configMap)) {
                    List<String> floorConfig = (List<String>) configMap.get(DuccConstant.DETAIL_SERVICE_FLOOR);
                    if (org.apache.commons.collections.CollectionUtils.isEmpty(floorConfig)) {
                        logger.error("floor值为空，出现异常需要处理。floorConfig val={}", JsonUtil.toJSONString(floorConfig));
                    }
                    moduleDTO.setDoctorModuleList(floorConfig);
                    if (Objects.nonNull(configMap.get(DuccConstant.AFTER_BUILD))) {
                        List<String> afterComponentConfig = (List<String>) configMap.get(DuccConstant.AFTER_BUILD);
                        moduleDTO.setDoctorAfterComponentList(afterComponentConfig);
                    }
                }
            } catch (Exception ex) {
                logger.error("ActivityServiceImpl-->initModule error", ex);
            }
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
        businessTypeList.add(com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.COMMON.getType());
        businessTypeList.add(com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.FAMILY_SERVICE_PACK.getType());
        businessTypeList.add(com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType());
        businessTypeList.add(com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.PLUS_SIGN_DIAG.getType());
        businessTypeList.add(com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.SLOW_DISEASE_SERVICE.getType());
        businessTypeList.add(com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType());
        businessTypeList.add(com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.NEW_PRIVATE_DOCTOR.getType());
        doctorDetailClientParam.setBusinessTypeList(businessTypeList);
        if (StringUtil.isEmpty(queryDoctorDetailParam.getTenantId())) {
            doctorDetailClientParam.setTenantId(TenantTypeEnum.JD_JD.getCode());
        }
        return doctorDetailClientParam;
    }
    /**
     * 获取医生活动信息
     * @param doctorIds
     */
    @Override
    public Map<String, ActivitySkuDTO> getDoctorActivityInfo(List<Long> doctorIds) {
        logger.info("ActivityServiceImpl-->getDoctorActivityInfo, doctorIds={}", doctorIds.toString());
        Map<String, ActivitySkuDTO> activityMap = new HashMap<>();
        //医生活动开关未开启时，不走后续获取逻辑
        if (!hasActivity()) {
            return activityMap;
        }
        if (CollectionUtil.isEmpty(doctorIds)) {
            return activityMap;
        }
        List<Integer> activityTypes = new ArrayList<>();
        activityTypes.add(ActivityTypeEnum.VOLUNTEER_DIAG.getId());
        //构建RPC调用参数
        ClientInfo clientInfo = buildClientInfo();
        DoctorActivityInfoParam doctorActivityInfoParam = buildDoctorActivityInfoParam(doctorIds, activityTypes, clientInfo);
        List<ActivitySkuInfoDTO> activitySkuInfos = deductionInfoRpc.getDoctorActivityInfoList(doctorActivityInfoParam);
        logger.info("ActivityServiceImpl-->getDoctorActivityInfo, doctorActivityInfos={}", JsonUtil.toJSONString(activitySkuInfos));
        if (CollectionUtil.isEmpty(activitySkuInfos)) {
            return activityMap;
        }
        //获取活动及活动SKU信息
        for (ActivitySkuInfoDTO activitySkuInfo : activitySkuInfos) {
            if (CollectionUtil.isEmpty(activitySkuInfo.getDoctorSkuLists())) {
                continue;
            }
            for (DoctorSkuInfoDTO doctorSkuInfo : activitySkuInfo.getDoctorSkuLists()) {
                long nowTime = System.currentTimeMillis();
                //如果当前时间不在活动时间范围内，跳出当前循环
                if (!(nowTime >= doctorSkuInfo.getEffectiveTime() && nowTime <= doctorSkuInfo.getDeadTime())) {
                    continue;
                }
                Date activityStartTime = new Date();
                activityStartTime.setTime(doctorSkuInfo.getEffectiveTime());
                Date activityEndTime = new Date();
                activityEndTime.setTime(doctorSkuInfo.getDeadTime());
                //将活动SKU信息，以doctorId+skuId维度，存入map
                ActivitySkuDTO activitySkuDTO =  new ActivitySkuDTO(doctorSkuInfo.getActivityId(), doctorSkuInfo.getActivityType(),
                        activityStartTime, activityEndTime, doctorSkuInfo.getOriginalPrice(), doctorSkuInfo.getActivityPrice(),
                        doctorSkuInfo.getRemainingNum(), doctorSkuInfo.getDoctorActivityScope(), doctorSkuInfo.getRoundTimes());
                boolean switchFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,DuccConstant.GET_DOCTOR_ACTIVITY_NOT_ZERO_SWITCH,false);
                if (switchFlag) {
                    if(null != doctorSkuInfo.getDiagTime()) {
                        activitySkuDTO.setDiagTime(doctorSkuInfo.getDiagTime());
                    }
                }
                activityMap.put(activitySkuInfo.getDoctorId() + "-" + doctorSkuInfo.getSkuId(), activitySkuDTO);
            }
        }

        logger.info("ActivityServiceImpl-->getDoctorActivityInfo, activityMap={}", JsonUtil.toJSONString(activityMap));
        return activityMap;
    }


    private ClientInfo buildClientInfo() {
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setAppCode(FrontConstant.APP_ID);
        clientInfo.setAppName(FrontConstant.APP_NAME);
        return clientInfo;
    }

    private DoctorActivityInfoParam buildDoctorActivityInfoParam(List<Long> doctorIds, List<Integer> activityType, ClientInfo clientInfo) {
        DoctorActivityInfoParam doctorActivityInfoParam = new DoctorActivityInfoParam();
        doctorActivityInfoParam.setDoctorIds(doctorIds);
        doctorActivityInfoParam.setActivityType(activityType);
        doctorActivityInfoParam.setClientInfo(clientInfo);
        return doctorActivityInfoParam;
    }

    /**
     * 医生活动降级开关
     * @return
     */
    private Boolean hasActivity(){
        boolean hasActivity = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_ACTIVITY_DEGRADATION_KEY, true);
        return hasActivity;
    }

    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            logger.info("ActivityServiceImpl-->doctorId={}, professionInfoList={}, serviceList={}", doctorDetail.getDoctorId(), doctorDetail.getProfessionInfoList(), JsonUtil.toJSONString(doctorDetail.getDoctorServiceInfoClientDTO()));

            // 检查服务和配置信息
            if (!this.checkServiceAndConfig(doctorDetail, doctorDetailConfigModule)) {
                return;
            }

            // 获取配置信息
            Map<String, Object> doctorServiceConfig = (Map<String, Object>) doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_SERVICE_KEY);
            Map<String, DoctorServiceInfoConfig> serviceConfigList = this.getServiceConfigList(doctorServiceConfig);
            if (CollectionUtils.isEmpty(serviceConfigList)) {
                logger.error("ActivityServiceImpl-->医生主页服务配置中展示服务配置解析失败！！！");
                return;
            }

            // 按serviceTypeId+businessTypeId+sceneCode屏蔽服务
            List<DoctorServiceInfoClientDTO> serviceInfoList = doctorDetail.getDoctorServiceInfoClientDTO().stream().filter(serviceInfo -> DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(serviceInfo.getOnSellStatus())).collect(Collectors.toList());
            this.shieldService(doctorServiceConfig, serviceInfoList);
            if (CollectionUtils.isEmpty(serviceInfoList)) {
                logger.info("ActivityServiceImpl-->屏蔽服务后没有满足展示的服务信息！！！");
                return;
            }

            Map<String, Services> serviceMap = this.serviceInfoBuild(serviceInfoList, doctorDetail, serviceConfigList, doctorServiceConfig, queryDoctorDetailParam);
            logger.info("ActivityServiceImpl-->构建医生服务信息结果为={}", JSON.toJSONString(serviceMap));

            // 排序
            Collection<Services> sortedServiceList = this.getSortedServiceVal(serviceMap);
            logger.info("ActivityServiceImpl-->服务排序后结果为={}",JSON.toJSONString(sortedServiceList));

            // 服务组件执行脚本扩展点
            this.executeScriptExtend(serviceInfoList, sortedServiceList, doctorServiceConfig, serviceConfigList, doctorDetail, queryDoctorDetailParam, doctorDetailResponse);

            doctorDetailResponse.setServiceList(new ArrayList<>(sortedServiceList));

        } catch (Exception e) {
            logger.error("ActivityServiceImpl-->医生服务组件执行失败", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("queryDoctorServiceActivityInfo获取医生服务活动构建医生信息异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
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
     * @param doctorDetailMap
     * @return
     */
    private Collection<Services> getSortedServiceVal(Map<String, Services> doctorDetailMap) {
        String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.ACTIVITY_RECOMMEND_SERVICE_SORT, "");
        Map<String, Integer> serviceSortMap = JsonUtil.parseObject(stringConfig, Map.class);
        LinkedList<Services> result = new LinkedList<>();
        //根据value排序
        Map<String, Integer> sortedServiceMap = sortByValueAscending(serviceSortMap);
        logger.info("ActivityServiceImpl-->getSortedServiceVal->sortedServiceMap={}",JSON.toJSONString(sortedServiceMap));
        //以排序的map为准，将结果生成有序再返回
        for (Map.Entry<String, Integer> item : sortedServiceMap.entrySet()) {
            String key = item.getKey();
            if (doctorDetailMap.containsKey(key)) {
                result.add(doctorDetailMap.get(key));
            }
        }
        logger.info("ActivityServiceImpl-->getSortedServiceVal->result val={}",JSON.toJSONString(result));
        return result;
    }

    /**
     * 校验服务和配置信息
     *
     * @param doctorDetail 医生详情
     * @param doctorDetailConfigModule 配置信息
     * @return 校验结果
     */
    private Boolean checkServiceAndConfig(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailModuleDTO doctorDetailConfigModule) {
        if (CollectionUtil.isEmpty(doctorDetail.getDoctorServiceInfoClientDTO())) {
            logger.info("ActivityServiceImpl-->该医生未开通服务");
            return false;
        }
        List<DoctorServiceInfoClientDTO> serviceInfoList = doctorDetail.getDoctorServiceInfoClientDTO().stream().filter(serviceInfo -> DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(serviceInfo.getOnSellStatus())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(serviceInfoList)) {
            logger.info("ActivityServiceImpl-->该医生不存在上架的服务");
            return false;
        }
        if (Objects.isNull(doctorDetailConfigModule.getDoctorDetailConfig())
                || Objects.isNull(doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_SERVICE_KEY))) {
            logger.error("ActivityServiceImpl-->医生主页服务配置为空！！！");
            return false;
        }
        return true;
    }

    /**
     * 通过配置屏蔽服务
     *
     * @param doctorServiceConfig 配置信息
     * @param serviceInfoList 服务信息
     */
    private void shieldService(Map<String, Object> doctorServiceConfig, List<DoctorServiceInfoClientDTO> serviceInfoList) {
        if (Objects.nonNull(doctorServiceConfig.get(DoctorDetailConstant.SHIELD_SERVICE_CONFIG))) {
            List<String> shiledServiceKeys = (List<String>) doctorServiceConfig.get(DoctorDetailConstant.SHIELD_SERVICE_CONFIG);
            Iterator<DoctorServiceInfoClientDTO> iterator = serviceInfoList.iterator();
            while(iterator.hasNext()){
                DoctorServiceInfoClientDTO serviceInfo = iterator.next();
                String serviceKey = (Objects.isNull(serviceInfo.getServiceTypeId()) ? "N" : serviceInfo.getServiceTypeId())
                        + "_" + (Objects.isNull(serviceInfo.getBusinessTypeId()) ? "N" : serviceInfo.getBusinessTypeId())
                        + "_" + (Objects.isNull(serviceInfo.getSceneCode()) ? "N" : serviceInfo.getSceneCode());
                if (shiledServiceKeys.contains(serviceKey)){
                    logger.info("ActivityServiceImpl-->服务key【{}】被移除！", serviceKey);
                    iterator.remove();
                }
            }
        }
    }

    /**
     * 服务组件执行脚本扩展点
     *
     * @param serviceInfoList 初始服务集合数据
     * @param sortedServiceList 最终返回的服务集合数据
     * @param doctorServiceConfig 医生服务组件的全部配置信息
     * @param serviceConfigList 医生服务组件服务列表配置信息
     * @param doctorDetail 医生详情信息
     * @param queryDoctorDetailParam 接口入参对象
     * @param doctorDetailResponse 接口返回对象
     */
    private void executeScriptExtend(List<DoctorServiceInfoClientDTO> serviceInfoList, Collection<Services> sortedServiceList,
                                     Map<String, Object> doctorServiceConfig, Map<String, DoctorServiceInfoConfig> serviceConfigList,
                                     DoctorInfoDetailClientDTO doctorDetail, QueryDoctorDetailParam queryDoctorDetailParam,
                                     DoctorDetailConfigDTO doctorDetailResponse) {
        Map<String, Object> param = new HashMap<>();
        param.put("initialServiceInfoList", serviceInfoList);
        param.put("finalServiceInfoList", sortedServiceList);
        param.put("doctorServiceConfig", doctorServiceConfig);
        param.put("serviceConfigList", serviceConfigList);
        param.put("doctorDetail", doctorDetail);
        param.put("queryDoctorDetailParam", queryDoctorDetailParam);
        param.put("queryDoctorServiceFrom", DoctorDetailConstant.QUERY_DOCTOR_SERVICE_FROM_FUNCTION_ID);
        param.put("doctorDetailResponse", doctorDetailResponse);
        vegaService.executeScript("FrontFassDoctorDetailServiceExtendScript", param);
    }

    /**
     * 新版服务信息构建
     * 筛选出最终的服务
     *
     * @param serviceInfoList 服务集合
     * @param doctorDetail 医生详情
     * @param serviceConfigList 服务ducc配置集合
     * @param doctorServiceConfig 医生服务ducc配置
     * @param queryDoctorDetailParam 接口入参
     * @return
     */
    private Map<String, Services> serviceInfoBuild(List<DoctorServiceInfoClientDTO> serviceInfoList, DoctorInfoDetailClientDTO doctorDetail,
                                                   Map<String, DoctorServiceInfoConfig> serviceConfigList, Map<String, Object> doctorServiceConfig,
                                                   QueryDoctorDetailParam queryDoctorDetailParam) {

        // 专家团队服务处理，展示最低价服务
        boolean oneOwnerTeamFlag = this.processDoctorTeamService(serviceInfoList, doctorDetail);
        // 预咨询降级开关
        Boolean preDiagTypeSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.PRE_DIAG_TYPE_SWITCH, true);
        // 按serviceTypeId+businessTypeId+scenceCode拼接key聚合服务，最后用最低价规则选出最终服务
        Map<String, List<Services>> servicesMap = new HashMap<>();
        for (DoctorServiceInfoClientDTO serviceInfoDTO : serviceInfoList) {
            // 云影像场景展示规则
            if (this.judgingCloudVideo(queryDoctorDetailParam)) {
                continue;
            }
            //不带场景的服务key拼接
            String serviceKey = getServiceKey(serviceInfoDTO, false);
            //带场景的服务key拼接，如果服务是带场景的需要在下面循环中处理替换下serviceKey
            String serviceSceneKey = getServiceKey(serviceInfoDTO, true);
            // 预问诊服务漏出 serviceType=1, businessType=0, sceneCode=prePsyCounsel
            if (Boolean.TRUE.equals(preDiagTypeSwitch) && ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId()) &&
                    BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId()) &&
                    "prePsyCounsel".equals(serviceInfoDTO.getSceneCode())) {
                List<ProfessionInfoClientDTO> professionInfoList = doctorDetail.getProfessionInfoList();
                logger.info("ActivityServiceImpl-->serviceInfoBuild->professionInfoList={}",JsonUtil.toJSONString(professionInfoList));
                if(CollectionUtils.isEmpty(professionInfoList) || Objects.isNull(professionInfoList.get(0))){
                    continue;
                }
                Integer professionType = professionInfoList.get(0).getProfessionType();
                //心理咨询师-6    心理治疗师=17
                if(professionType == null || (professionType != 6 && professionType !=17)){
                    continue;
                }
                PatientDoctorRelationPinDTO patientDoctorRelationPinDTO = imQueryExportRpc.queryRelation(queryDoctorDetailParam.getPin(), doctorDetail.getDoctorPin());
                logger.info("ActivityServiceImpl-->serviceInfoBuild->patientDoctorRelationPinDTO={}",JsonUtil.toJSONString(patientDoctorRelationPinDTO));
                if(Objects.nonNull(patientDoctorRelationPinDTO)){
                    continue;
                }
                serviceKey = serviceSceneKey;
            }

            // 图文追问 便捷复诊 不展示
            if (Objects.nonNull(serviceInfoDTO.getSceneCode())
                    && ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId())
                    && BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId())
                    && SceneCodeEnum.EXAMINE_MINUTELY.getCode().equals(serviceInfoDTO.getSceneCode())) {
                continue;
            }
            // 诊后申请服务处理-开药逻辑 不展示
            if (Objects.nonNull(serviceInfoDTO.getSceneCode())
                    && SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(serviceInfoDTO.getSceneCode())) {
                continue;
            }

            if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId())
                    && BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId())
                    && SceneCodeEnum.ROUND.getCode().equals(serviceInfoDTO.getSceneCode())){
                serviceKey = serviceSceneKey;
            }

            // 判断ducc配置showServiceList是否配置当前服务key，没配置则跳过不保留服务
            if (!serviceConfigList.containsKey(serviceKey)) {
                logger.error("ActivityServiceImpl-->serviceInfoBuild->在ducc中未配置该服务,serviceInfoDTO val={}", JSON.toJSONString(serviceInfoDTO));
                continue;
            }

            // 构建最终的service对象
            Services services = this.buildServiceInfo(doctorDetail, serviceInfoDTO, doctorServiceConfig, serviceConfigList, serviceKey, oneOwnerTeamFlag);

            if (!servicesMap.containsKey(serviceKey)) {
                servicesMap.computeIfAbsent(serviceKey, s -> new ArrayList<>());
            }
            servicesMap.get(serviceKey).add(services);
        }
        logger.info("ActivityServiceImpl-->serviceInfoBuild->servicesMap={}", JsonUtil.toJSONString(servicesMap));

        // 优先展示轮次图文服务移除普通图文服务
        String commonTextService = ServiceTypeEnum.IMAGE_TEXT.getId() + SPLIT_STR + BusinessTypeEnum.COMMON.getType();
        String roundTextService = ServiceTypeEnum.IMAGE_TEXT.getId() + SPLIT_STR + BusinessTypeEnum.COMMON.getType() + SPLIT_STR + SceneCodeEnum.ROUND.getCode();
        if (servicesMap.containsKey(roundTextService)) {
            servicesMap.remove(commonTextService);

        }
        // 私人医生服务展示顺序、价格
        String privateDoctorServiceKey = ServiceTypeEnum.IMAGE_TEXT.getId()+SPLIT_STR+ com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.NEW_PRIVATE_DOCTOR.getType();
        if(servicesMap.containsKey(privateDoctorServiceKey) && CollectionUtil.isNotEmpty(servicesMap.get(privateDoctorServiceKey)) && servicesMap.get(privateDoctorServiceKey).size() > 1){
            //按优先级取号服务并获取到最低价
            try{
                Integer nowShowOrder = null;
                List<Services> highOrderPrivateServices = new ArrayList<>();
                Iterator<Services> iterator = servicesMap.get(privateDoctorServiceKey).iterator();
                while (iterator.hasNext()){
                    Services services = iterator.next();
                    String orderKey = privateDoctorServiceKey.concat(SPLIT_STR).concat(services.getMainSceneCode());
                    Integer order = privateDoctorServiceOrder.get(orderKey);
                    if(nowShowOrder == null || nowShowOrder < order){
                        highOrderPrivateServices.clear();
                        nowShowOrder = order;
                    }
                    if(order.equals(nowShowOrder)){
                        highOrderPrivateServices.add(services);
                    }
                }
                //最低价服务逻辑，若存在多个同价sku，则只展示同价中最新配置的（若取不到更新时间 则展示同价中月份最小的）
                highOrderPrivateServices = sameLowestPriceServiceHandle(highOrderPrivateServices);
                servicesMap.put(privateDoctorServiceKey, highOrderPrivateServices);
                logger.info("ActivityServiceImpl-->serviceInfoBuild->servicesMap for private-doctor={}", JsonUtil.toJSONString(servicesMap));
            }catch (Exception e){
                logger.error("ActivityServiceImpl-->serviceInfoBuild->servicesMap for private-doctor,error:", e);
            }
        }

        //异步计算医生可服务里的sku搭配优惠券后最大优惠后金额
        List<String> shieldServiceCouponAfterPrice = new ArrayList<>();
        if (Objects.nonNull(doctorServiceConfig.get(DoctorDetailConstant.SHIELD_SERVICE_COUPON_AFTER_PRICE))) {
            shieldServiceCouponAfterPrice = (List<String>) doctorServiceConfig.get(DoctorDetailConstant.SHIELD_SERVICE_COUPON_AFTER_PRICE);
        }
        Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
        for(Map.Entry<String,List<Services>> listEntry : servicesMap.entrySet()){
            List<Services> services = listEntry.getValue();
            for(Services service : services){
                String serviceKey = service.getServiceTypeId()+"_"+service.getBusinessTypeId();
                String serviceSceneKey = service.getServiceTypeId()+"_"+service.getBusinessTypeId()+"_"+service.getSceneCode();
                if (shieldServiceCouponAfterPrice.contains(serviceKey) || shieldServiceCouponAfterPrice.contains(serviceSceneKey)) {
                    continue;
                }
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
                logger.error("ActivityServiceImpl-->serviceInfoBuild->queryCouponedAmount-> future.get", e);
            }
        }

        // 最终优惠价格
        Map<String,Services> finalMap = new HashMap<>();
        for(Map.Entry<String,List<Services>> listEntry : servicesMap.entrySet()){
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

        return finalMap;
    }

    /**
     * 构建服务信息
     *
     * @param doctorDetail 医生信息
     * @param doctorServiceInfo 服务信息
     * @param serviceConfigList 服务配置集合
     * @return 服务信息
     */
    private Services buildServiceInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorServiceInfoClientDTO doctorServiceInfo, Map<String, Object> doctorServiceConfig,
                                      Map<String, DoctorServiceInfoConfig> serviceConfigList, String serviceKey,Boolean oneOwnerTeamFlag) {


        //获取租户对应医生来源配置
        Map<String, Integer> tenantSourceMap = new HashMap<>();
        if (Objects.nonNull(doctorServiceConfig.get(DoctorDetailConstant.TENANT_SOURCE))) {
            tenantSourceMap = (Map<String, Integer>) doctorServiceConfig.get(DoctorDetailConstant.TENANT_SOURCE);
        }
        DoctorServiceInfoConfig doctorServiceSingleConfig = serviceConfigList.get(serviceKey);
        Services sers = new Services();
        sers.setCurrentPrice(processPrice(doctorServiceInfo.getCurrentPrice()));
        sers.setJdPrice(processPrice(doctorServiceInfo.getJdPrice()));
        sers.setServiceTypeId(doctorServiceInfo.getServiceTypeId());
        // 非医职业服务名称特殊处理
        if (CollectionUtil.isNotEmpty(doctorDetail.getProfessionInfoList())
                && doctorDetail.getProfessionInfoList().get(0).getProfessionType() != null
                && doctorDetail.getProfessionInfoList().get(0).getProfessionType() != 1
                && StringUtil.isNotBlank(doctorServiceSingleConfig.getName2())){
            sers.setServiceTypeName(doctorServiceSingleConfig.getName2());
        } else {
            sers.setServiceTypeName(doctorServiceSingleConfig.getName());
        }
        sers.setSkuId(doctorServiceInfo.getSkuId());
        sers.setSourceId(doctorServiceInfo.getSourceId());
        sers.setSourceName(doctorServiceInfo.getSourceName());
        sers.setSkuImg(doctorServiceInfo.getSkuImg());
        sers.setSkuName(doctorServiceInfo.getSkuName());
        sers.setServiceUserNum(doctorServiceInfo.getServiceUserNum());
        sers.setOnSellStatus(doctorServiceInfo.getOnSellStatus());
        sers.setSceneCode(doctorServiceInfo.getSceneCode());
        sers.setBusinessTypeId(doctorServiceInfo.getBusinessTypeId());
        sers.setTeamId(doctorServiceInfo.getTeamId());
        sers.setTeamName(doctorServiceInfo.getTeamName());
        sers.setTeamMemberAmount(doctorServiceInfo.getTeamMemberAmount());
        sers.setMainSceneCode(doctorServiceInfo.getSceneCode());
        sers.setServiceGroupId(doctorServiceInfo.getServiceGroupId());
        sers.setDoctorServiceType(DoctorServiceTypeEnum.DIAGNOSE_SERVICE.getType());
        sers.setDoctorId(doctorDetail.getDoctorId());
        sers.setSkuImg(doctorServiceSingleConfig.getIcon());
        sers.setDesc(doctorServiceSingleConfig.getDesc());
        sers.setExtDesc(doctorServiceSingleConfig.getExtDesc());
        //老私人医生设置服务时长（新私人医生服务时长单位是分钟 ）
        if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(sers.getServiceTypeId())
                && com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.FAMILY_SERVICE_PACK.getType().equals(sers.getBusinessTypeId())
                && doctorServiceInfo.getServiceLength() != null
                && doctorServiceInfo.getServiceLength() > 0){
            Integer serviceLengthToDay = doctorServiceInfo.getServiceLength()/(24*60);
            if(serviceLengthToDay > 0){
                sers.setServiceSceneTime(serviceLengthToDay + "天");
            }
        }
        //私人医生次卡设置服务时长（新私人医生服务时长单位是秒 ）
        if(ServiceTypeEnum.IMAGE_TEXT.getId().equals(sers.getServiceTypeId())
                && com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.NEW_PRIVATE_DOCTOR.getType().equals(sers.getBusinessTypeId())
                && privateDoctorTimesServiceSceneCodes.contains(sers.getSceneCode())
                && doctorServiceInfo.getServiceLength() != null
                && doctorServiceInfo.getServiceLength() > 0){
            Integer serviceLengthToMonth = doctorServiceInfo.getServiceLength()/(30*24*3600);
            if(serviceLengthToMonth > 0){
                sers.setServiceSceneTime(serviceLengthToMonth + "月");
            }
        }
        String skuLinkUrl = doctorServiceSingleConfig.getSkuLinkUrl();
        if(StringUtil.isNotBlank(skuLinkUrl)){
            skuLinkUrl = ParseParamterUtil.findParamAndReplace(skuLinkUrl, JsonUtil.toJSONStringWithDateFormat(sers));
            sers.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
        }
        if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(doctorServiceInfo.getServiceTypeId())
                && BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType().equals(doctorServiceInfo.getBusinessTypeId())) {
            // 始终跳转专家团队列表，前端使用这个字段判断跳页
            sers.setMultipleDoctorTeamYn(true);
            boolean doctorTeamServiceUrlSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_TAME_SERVICE_URL_SWITCH, false);
            if (doctorTeamServiceUrlSwitch) {
                logger.info("ActivityServiceImpl-->serviceInfoBuild->专家团队,oneOwnerTeamFlag={},doctorServiceSingleConfig.getSkuReplaceUrl()={}", oneOwnerTeamFlag,
                        doctorServiceSingleConfig.getSkuReplaceUrl());
                if (oneOwnerTeamFlag && org.apache.commons.lang.StringUtils.isNotEmpty(doctorServiceSingleConfig.getSkuReplaceUrl())) {
                    logger.info("ActivityServiceImpl-->serviceInfoBuild->替换url：{}", doctorServiceSingleConfig.getSkuReplaceUrl());
                    skuLinkUrl = ParseParamterUtil.findParamAndReplace(doctorServiceSingleConfig.getSkuReplaceUrl(), JsonUtil.toJSONStringWithDateFormat(sers));
                    sers.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
                }
            }
        }
        if (sers.getCurrentPrice() != null) {
            //设置分隔符
            sers.setSplitChar(doctorServiceSingleConfig.getSplitChar());
            sers.setPriceDesc(doctorServiceSingleConfig.getPriceDesc());
        }

        //根据租户获取配置中"医生来源"信息
        if (tenantSourceMap.containsKey(doctorDetail.getTenantId())) {
            sers.setSourceId(tenantSourceMap.get(doctorDetail.getTenantId()));
        }
        return sers;
    }

    /**
     * 判断云影像场景
     *
     * @param queryDoctorDetailParam 查询入参
     * @return 判断结果 true云影像场景 false不是云影像场景
     */
    private boolean judgingCloudVideo(QueryDoctorDetailParam queryDoctorDetailParam) {
        return Objects.nonNull(queryDoctorDetailParam.getInquiryGuideScene()) && queryDoctorDetailParam.getInquiryGuideScene() == 4;
    }

    /**
     * 解析医生展示服务列表配置（只有配置了才展示）
     *
     * @param doctorServiceConfig 医生服务配置
     * @return 医生服务类型拼接key，医生配置信息
     */
    private Map<String, DoctorServiceInfoConfig> getServiceConfigList(Map<String, Object> doctorServiceConfig) {

        Map<String, DoctorServiceInfoConfig> doctorServiceInfoMap = new HashMap<>();
        if (Objects.isNull(doctorServiceConfig.get(DoctorDetailConstant.SHOW_SERVICE_List_KEY))) {
            logger.error("ActivityServiceImpl-->医生主页服务配置展示服务配置为空！！！");
            return doctorServiceInfoMap;
        }
        List<Map<String, Object>> showServiceList = (List<Map<String, Object>>) doctorServiceConfig.get(DoctorDetailConstant.SHOW_SERVICE_List_KEY);

        for (Map<String, Object> item : showServiceList) {
            for (Map.Entry<String, Object> serviceItem : item.entrySet()) {
                if (doctorServiceInfoMap.containsKey(serviceItem.getKey())) {
                    continue;
                }
                Map<String, Object> serviceInfoMap = (Map<String, Object>) serviceItem.getValue();
                DoctorServiceInfoConfig serviceConfig = new DoctorServiceInfoConfig();
                serviceConfig.setIcon(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_ICON)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_ICON).toString());
                serviceConfig.setName(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_NAME)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_NAME).toString());
                serviceConfig.setName2(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_NAME2)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_NAME2).toString());
                serviceConfig.setExcludeSubList(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXCLUDE_SUBLIST)) ? null : (List<String>) serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXCLUDE_SUBLIST));
                serviceConfig.setSubListInfo(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_SUBLIST_INFO)) ? null : (Map<String, Object>) serviceInfoMap.get(DoctorDetailConstant.SERVICE_SUBLIST_INFO));
                serviceConfig.setExt(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXT)) ? null : (Map<String, Object>) serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXT));
                serviceConfig.setSplitChar(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_SPLIT_CHAR)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_SPLIT_CHAR).toString());
                serviceConfig.setDesc(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_DESC)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_DESC).toString());
                serviceConfig.setExtDesc(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXTDESC)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_EXTDESC).toString());
                serviceConfig.setPriceDesc(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_PRICE_DESC)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_PRICE_DESC).toString());
                serviceConfig.setCustomSessionRound(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.CUSTOM_SESSION_ROUND)) ? null : (Integer) serviceInfoMap.get(DoctorDetailConstant.CUSTOM_SESSION_ROUND));
                serviceConfig.setVolunteerActiveDesc(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_VOLUNTEERACTIVEDESC)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_VOLUNTEERACTIVEDESC).toString());
                serviceConfig.setSkuLinkUrl(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_SKU_LINK_URL)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_SKU_LINK_URL).toString());
                serviceConfig.setSkuReplaceUrl(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_SKU_LINK_URL_REPLACE)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_SKU_LINK_URL_REPLACE).toString());
                serviceConfig.setCountServiceTime(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.COUNT_SERVICE_TIME)) ? null : (Boolean) serviceInfoMap.get(DoctorDetailConstant.COUNT_SERVICE_TIME));
                serviceConfig.setVolunteerActiveName(Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.SERVICE_VOLUNTEERACTIVEName)) ? null : serviceInfoMap.get(DoctorDetailConstant.SERVICE_VOLUNTEERACTIVEName).toString());
                boolean switchFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,DuccConstant.GET_DOCTOR_ACTIVITY_NOT_ZERO_SWITCH,false);
                if (switchFlag) {
                    serviceConfig.setUseVolunteerActiveDiagTime(!Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.DOCTOR_DETAIL_USE_ACTIVITY_DIAG_TIME_CONFIG)) && (Boolean) serviceInfoMap.get(DoctorDetailConstant.DOCTOR_DETAIL_USE_ACTIVITY_DIAG_TIME_CONFIG));
                }
                serviceConfig.setGetMainDataServiceTime(!Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.GET_MAIN_DATA_SERVICE_TIME)) && (Boolean) serviceInfoMap.get(DoctorDetailConstant.GET_MAIN_DATA_SERVICE_TIME));
                doctorServiceInfoMap.put(serviceItem.getKey(), serviceConfig);
            }
        }
        logger.info("ActivityServiceImpl-->将医生主页服务配置转换结果如下={}",JSON.toJSONString(doctorServiceInfoMap));
        return doctorServiceInfoMap;
    }

    /**
     * 同价sku处理
     * @param highOrderPrivateServices
     * @return
     */
    private List<Services> sameLowestPriceServiceHandle(List<Services> highOrderPrivateServices) {
        if(CollectionUtil.isNotEmpty(highOrderPrivateServices)){
            BigDecimal lowestPrice = new BigDecimal(highOrderPrivateServices.get(0).getCurrentPrice());
            List<Services> lowestPriceService = new ArrayList<>(Arrays.asList(highOrderPrivateServices.get(0)));
            for(int i = 1; i < highOrderPrivateServices.size(); i++){
                Services currentService = highOrderPrivateServices.get(i);
                BigDecimal currentServicePrice = new BigDecimal(currentService.getCurrentPrice());
                if(lowestPrice.compareTo(currentServicePrice) > 0){
                    lowestPrice = currentServicePrice;
                    lowestPriceService = new ArrayList<>(Arrays.asList(currentService));
                    continue;
                }
                if(lowestPrice.compareTo(currentServicePrice) == 0){
                    lowestPriceService.add(currentService);
                }
            }
            //多个最低价处理（取同价中月份最小的）
            if(lowestPriceService.size() > 1){
                Services lowestMonthsService = lowestPriceService.get(0);
                for(int i = 1; i < lowestPriceService.size(); i++){
                    if(lowestMonthsService.getServiceSceneTime() != null
                            && lowestPriceService.get(i).getServiceSceneTime() != null){
                        Integer lowestMonths = Integer.valueOf(lowestMonthsService.getServiceSceneTime().replace("月",""));
                        Integer currentMonths = Integer.valueOf(lowestPriceService.get(i).getServiceSceneTime().replace("月",""));
                        if(lowestMonths.compareTo(currentMonths) > 0){
                            lowestMonthsService = lowestPriceService.get(i);
                        }
                    }
                }
                highOrderPrivateServices = new ArrayList<>(Arrays.asList(lowestMonthsService));
            }else{
                highOrderPrivateServices = lowestPriceService;
            }
        }
        return highOrderPrivateServices;
    }

    private boolean processDoctorTeamService(List<DoctorServiceInfoClientDTO> serviceInfoList, DoctorInfoDetailClientDTO doctorInfoDetail) {
        logger.info("ActivityServiceImpl-->processDoctorTeamService->serviceInfoList={}", JsonUtil.toJSONString(serviceInfoList));
        DoctorServiceInfoClientDTO minPriceTeamService = new DoctorServiceInfoClientDTO();

        //医生只有一个自己创建的专家团队标示
        Boolean oneOwnerFlag = false;
        //医生自己创建的团队是否只有一个
        Boolean ownerTeamOneFlag = false;
        //医生加入的团队是否为空
        Boolean joinTeamEmptyFlag = false;
        // 查询该医生创建的专家团队服务
        List<DoctorServiceInfoClientDTO> teamServiceList = serviceInfoList.stream().filter(service -> (service.getServiceTypeId() == 1
                && service.getBusinessTypeId() == 13
                && Objects.equals(DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL,service.getOnSellStatus()))).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(teamServiceList)) {
            if(teamServiceList.size() == 1) {
                ownerTeamOneFlag = true;
            }
            teamServiceList.sort(Comparator.comparing(DoctorServiceInfoClientDTO::getCurrentPrice));
            // 取最低价专家团队服务
            minPriceTeamService = teamServiceList.get(0);
            serviceInfoList.removeAll(teamServiceList);
        }

        // 查询该医生加入的专家团队
        BigDecimal joinTeamMinPrice = null;
        NethpTeamInfoDTO nethpTeamInfoDTO = null;
        try {
            Boolean degraded = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DoctorDetailConstant.DOCTOR_DETAIL_SERVICE_JOIN_TEAM_DEGRADED, false);
            if (!degraded) {
                NethpTeamListQueryParam param = new NethpTeamListQueryParam();
                param.setDoctorId(doctorInfoDetail.getDoctorId());
                param.setOnSellStatus(8);
                // 专家类型 1专家团队；2是基层专家团队（基层保供）
                param.setTeamType(1);
                param.setJoinOnly(true);
                param.setPageIndex(1);
                param.setPageSize(1);
                // 按价格排序
                List<SortParam> sortParams = new ArrayList<>();
                SortParam sortParam = new SortParam();
                sortParam.setSortEnum(1);
                sortParam.setSortColumName("price");
                sortParams.add(sortParam);
                param.setSortParams(sortParams);
                boolean queryDoctorTeamSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.PROCESS_DOCTOR_TEAM_TEAM_QUERY_SWITCH, false);
                if (queryDoctorTeamSwitch) {
                    param.setDoctorStateList(Sets.newHashSet(2));
                    param.setHaveMember(true);
                }
                Pagination<NethpTeamDTO> pagination = NethpTeamQueryClientRpc.getDoctorPageList(param);
                if (Objects.isNull(pagination) || CollectionUtil.isEmpty(pagination.getData() )) {
                    joinTeamEmptyFlag = true;
                }

                if (Objects.nonNull(pagination) && CollectionUtil.isNotEmpty(pagination.getData())
                        && Objects.nonNull(pagination.getData().get(0)) && Objects.nonNull(pagination.getData().get(0).getNethpTeamInfoDTO())
                        && Objects.nonNull(pagination.getData().get(0).getNethpTeamInfoDTO().getSkuPrice())) {
                    nethpTeamInfoDTO = pagination.getData().get(0).getNethpTeamInfoDTO();
                    joinTeamMinPrice = pagination.getData().get(0).getNethpTeamInfoDTO().getSkuPrice();
                }
            }
        } catch (Exception e) {
            logger.error("ActivityServiceImpl-->processDoctorTeamService->error", e);
        }

        //医生只有一个自己创建的专家团队标示 赋值
        if (ownerTeamOneFlag && joinTeamEmptyFlag) {
            oneOwnerFlag = true;
        }

        if (Objects.isNull(joinTeamMinPrice) && Objects.isNull(minPriceTeamService.getJdPrice())) {
            logger.info("ActivityServiceImpl-->processDoctorTeamService->该医生没有创建和加入任何专家团队，医生id={}", doctorInfoDetail.getDoctorId());
            return oneOwnerFlag;
        }

        if (Objects.isNull(joinTeamMinPrice) && Objects.nonNull(minPriceTeamService.getJdPrice())) {
            serviceInfoList.add(minPriceTeamService);
            logger.info("ActivityServiceImpl-->processDoctorTeamService->该医生只有创建的最低价专家团队，医生id={} teamService={}", doctorInfoDetail.getDoctorId(), JsonUtil.toJSONString(minPriceTeamService));
            return oneOwnerFlag;
        }

        if (Objects.nonNull(joinTeamMinPrice) && Objects.isNull(minPriceTeamService.getJdPrice())) {
            serviceInfoList.add(this.createJoinTeamService(joinTeamMinPrice, nethpTeamInfoDTO.getSkuId()));
            logger.info("ActivityServiceImpl-->processDoctorTeamService->该医生只有加入的最低价专家团队，医生id={} teamService={}", doctorInfoDetail.getDoctorId(), JsonUtil.toJSONString(minPriceTeamService));
            return oneOwnerFlag;
        }

        if (Objects.nonNull(joinTeamMinPrice) && Objects.nonNull(minPriceTeamService.getJdPrice())) {
            if (joinTeamMinPrice.compareTo(minPriceTeamService.getJdPrice()) < 0) {
                minPriceTeamService = this.createJoinTeamService(joinTeamMinPrice, nethpTeamInfoDTO.getSkuId());
                logger.info("ActivityServiceImpl-->processDoctorTeamService->该医生存在加入和创建的专家团队，其中加入的专家团队价格低，医生id={} teamService={}", doctorInfoDetail.getDoctorId(), JsonUtil.toJSONString(minPriceTeamService));
            } else {
                logger.info("ActivityServiceImpl-->processDoctorTeamService->该医生存在加入和创建的专家团队，其中创建的专家团队价格低，医生id={} teamService={}", doctorInfoDetail.getDoctorId(), JsonUtil.toJSONString(minPriceTeamService));
            }
            serviceInfoList.add(minPriceTeamService);
        }
        return oneOwnerFlag;
    }

    /**
     * 创建加入的专家团队服务
     *
     * @param joinTeamMinPrice 加入的专家团队最低价
     * @param skuId skuid信息
     * @return 加入专家团队服务
     */
    private DoctorServiceInfoClientDTO createJoinTeamService(BigDecimal joinTeamMinPrice, Long skuId) {
        DoctorServiceInfoClientDTO joinTeamMinPriceService = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DoctorDetailConstant.DOCTOR_DETAIL_SERVICE_JOIN_TEAM_CONFIG, DoctorServiceInfoClientDTO.class, null);
        joinTeamMinPriceService.setCurrentPrice(joinTeamMinPrice);
        joinTeamMinPriceService.setJdPrice(joinTeamMinPrice);
        joinTeamMinPriceService.setSkuId(skuId);
        return joinTeamMinPriceService;
    }

    /**
     * 获取服务确定唯一的key
     *
     * @param doctorServiceInfo 医生服务信息
     * @param needScene 是否需要场景拼接
     * @return 服务key
     */
    private String getServiceKey(DoctorServiceInfoClientDTO doctorServiceInfo, boolean needScene) {
        Integer serviceTypeId = doctorServiceInfo.getServiceTypeId();
        Integer businessTypeId = doctorServiceInfo.getBusinessTypeId();
        if (serviceTypeId == null || businessTypeId == null) {
            logger.info("ActivityServiceImpl-->getServiceKey->serviceTypeId or businessTypeId is null");
        }
        String serviceKey = serviceTypeId + SPLIT_STR + businessTypeId;
        if (needScene) {
            if (org.apache.commons.lang.StringUtils.isNotEmpty(doctorServiceInfo.getSceneCode())) {
                return serviceKey + SPLIT_STR + doctorServiceInfo.getSceneCode();
            }
        }
        return serviceKey;
    }

    /**
     * 价格四舍五入，并去掉小数点
     * @param price 价格
     * @return 处理后价格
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

}

package com.jd.newnethp.diag.front.center.service.patient.color.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.ActivityResultDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.inventory.export.param.ActivityExecuteParam;
import com.jd.medicine.inventory.export.param.ActivityQueryParam;
import com.jd.medicine.reservation.center.export.outpatienthall.param.TimeSlotScheduleDoctorParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.UmpKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.NightDiagTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.UserIdentityEnum;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailSimpleDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorEvaluationDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorEvaluationItemDTO;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInfoForSearchExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.color.DiagnosisAtNightService;
import com.jd.newnethp.diag.front.center.service.patient.coupon.domain.DiagAtNightCouponConfigInfo;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.plus.PatientPlusService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.rpc.OrderRightsExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jd.pop.nethp.base.export.dto.DoctorBaseDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorListClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.doctor.base.client.page.EsSearchPagination;
import com.jdh.nethp.evaluate.client.dto.EvaluationDiagClientParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 夜间速诊
 * author zhangshaodi
 *
 * @date 2022/6/26 16:17
 */
@Service
public class DiagnosisAtNightServiceImpl implements DiagnosisAtNightService {

    private final static Logger logger = LoggerFactory.getLogger(DiagnosisAtNightServiceImpl.class);
    /**
     * 新用户领券记录 标记  查询领取记录，领取时使用
     */
    private static final Long NEW_USER_OPERATE_TYPE = 23L;
    /**
     * 老用户领券记录 标记  查询领取记录，领取时使用
     */
    private static final Long OLD_USER_OPERATE_TYPE = 24L;
    /**
     * 系统环境标识
     */
    @Value("${ducc-env}")
    private String env;
    /**
     * 批量查询医生信息es-每页数据条数
     */
    private static final Integer QUERY_DOCTOR_INFO_LIST_BY_SEARCH_AFTER_PAGE_SIZE = 300;
    /**
     * 医生信息查询-关注医生信息字段
     */
    private final static Set<String> QUERY_DOCTOR_SOURCE_FETCH_SET = Sets.newHashSet(
            "docId",
            "docName",
            "pin",
            "docHeadPic",
            "docSex",
            "departId",
            "departName",
            "secondDepartId",
            "secondDepartName",
            "docTitle",
            "docTitleName",
            "professionType",
            "professionName",
            "hospitalId",
            "hospitalName",
            "hospitalGradeId",
            "hospitalGradeName",
            "tenantId",
            "jobType"
    );

    @Resource
    private PatientPlusService patientPlusService;
    @Autowired
    private OrderRightsExportRpc orderRightsExportRpc;
    @Resource
    private DuccUtil duccUtil;
    @Resource
    private DeductionInfoRpc deductionInfoRpc;
    @Resource
    private DoctorInfoForSearchExportServiceRpc doctorInfoForSearchExportServiceRpc;
    @Resource
    private JimRedisService jimRedisService;
    @Resource
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;
    @Resource
    private DoctorSearchRpc doctorSearchRpc;
    @Resource
    private OrderServiceRpc orderServiceRpc;
    @Resource
    private UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Autowired
    private AutoUmpUtil autoUmpUtil;
    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;


    @Override
    public DiagnosisAtNightTagDTO getDiagnosisAtNightTag(String userPin) {
        UserIdentityEnum userIdentity = judgeUserIdentity(userPin);
        final String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_TAG);
        JSONObject diagnosisAtNightTagDTOMap = JsonUtil.parseObject(json,JSONObject.class);
        DiagnosisAtNightTagDTO diagnosisAtNightTagDTO = diagnosisAtNightTagDTOMap.getObject(userIdentity.getType(),DiagnosisAtNightTagDTO.class);
        return  diagnosisAtNightTagDTO;
    }

    @Override
    public DiagnosiAtNightCouponDTO getDiagnosisAtNightPop(String userPin) {
        DiagnosiAtNightCouponDTO diagnosiAtNightCouponDTO = new DiagnosiAtNightCouponDTO();

        UserIdentityEnum userIdentity = judgeUserIdentity(userPin);
        //0.判断用户是否领取过优惠券
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(userPin);
        userOperateMarkDTO.setOperateType(getOperateType(userIdentity));
        final UserOperateMarkDTO operateResult = userOperateMarkExportRpc.operateDetail(userOperateMarkDTO);
        //如果有标记记录，则认为领取过，不再执行后续领取逻辑
        if (operateResult != null && operateResult.getOperateType().equals(getOperateType(userIdentity)) && StringUtil.isNotBlank(operateResult.getPin())) {
            diagnosiAtNightCouponDTO.setIsPop(false);
            logger.error("DiagnosisAtNightServiceImpl->getDiagnosisAtNightPop|用户已经领取过，不弹框),result={}",JsonUtil.toJSONString(operateResult));
            return diagnosiAtNightCouponDTO;
        }
        final String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_COUPON_POP_CONFIG);
        JSONObject diagnosisAtNightTagDTOMap = JsonUtil.parseObject(json,JSONObject.class);
        DiagAtNightCouponConfigInfo diagAtNightCouponConfigInfo = diagnosisAtNightTagDTOMap.getObject(userIdentity.getType(),DiagAtNightCouponConfigInfo.class);
//        活动类型ID：PLUS=75；新用户=74；普通=73
//        活动ID：PLUS=942764808198276；普通=941224541948933；新人=942766827591816
        ActivityQueryParam activityQueryParam = new ActivityQueryParam();
        activityQueryParam.setActivityType(diagAtNightCouponConfigInfo.getActivityType());
        activityQueryParam.setTenement(diagAtNightCouponConfigInfo.getTenantType());
        //1.先根据活动类型查询活动信息
        List<ActivityInfoDTO> activityInfoDTOList = deductionInfoRpc.getActivityByType(activityQueryParam);
        if (CollectionUtil.isEmpty(activityInfoDTOList)){
           logger.error("DiagnosisAtNightServiceImpl->getDiagnosisAtNightPop|该活动类型下没有活动信息,param={}",JsonUtil.toJSONString(activityQueryParam));
            throw new BusinessException(AppBusinessErrorCode.NFD_COUPON_ACTIVITY_CLOSE);
        }
        //2.封装活动对象
        ActivityInfoDTO activityInfoDTO = activityInfoDTOList.get(0);
        final List<CouponTemplateDTO> couponTemplates = activityInfoDTO.getCouponTemplates();
        if (CollectionUtil.isEmpty(couponTemplates)){
            logger.error("DiagnosisAtNightServiceImpl->getDiagnosisAtNightPop|该活动类型没有优惠券信息,param={}",JsonUtil.toJSONString(activityQueryParam));
            throw new BusinessException(AppBusinessErrorCode.NFD_COUPON_ACTIVITY_CLOSE);
        }
        final CouponTemplateDTO couponTemplateDTO = couponTemplates.get(0);
        diagnosiAtNightCouponDTO.setValidityType(couponTemplateDTO.getValidityType());
        diagnosiAtNightCouponDTO.setEffectiveDays(couponTemplateDTO.getEffectiveDays());
        diagnosiAtNightCouponDTO.setActivityStartTime(couponTemplateDTO.getAbsValidityStartTime());
        diagnosiAtNightCouponDTO.setActivityEndTime(couponTemplateDTO.getAbsValidityEndTime());
        diagnosiAtNightCouponDTO.setTitle(couponTemplateDTO.getCouponTitle());
        Double discount = couponTemplateDTO.getDiscount();
        diagnosiAtNightCouponDTO.setDiscount(discount);
        Double quota = couponTemplateDTO.getQuota();
        //3.如果是折扣券，就计算出来折扣
        if(couponTemplateDTO.getCouponStyle() != null && couponTemplateDTO.getCouponStyle().equals(3) && quota != null && discount != null && quota >0 && quota > discount){
            //计算出折扣
            double d = (quota - discount) / quota * 10;
            BigDecimal bigDecimal = new BigDecimal(d);
            d = bigDecimal.setScale(1, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().doubleValue();
            diagnosiAtNightCouponDTO.setDiscount(d);
        }
        diagnosiAtNightCouponDTO.setQuota(couponTemplateDTO.getQuota());
        diagnosiAtNightCouponDTO.setCouponStyle(couponTemplateDTO.getCouponStyle());
        diagnosiAtNightCouponDTO.setCouponType(couponTemplateDTO.getCouponType());
        diagnosiAtNightCouponDTO.setCouponKind(couponTemplateDTO.getCouponKind());
        diagnosiAtNightCouponDTO.setDelayDays(couponTemplateDTO.getDelayDays());
        diagnosiAtNightCouponDTO.setBackGroundImageUrl(diagAtNightCouponConfigInfo.getBackGroundImageUrl());

        //4.领取优惠券
        ActivityExecuteParam activityExecuteParam = new ActivityExecuteParam();
        activityExecuteParam.setActivityType(activityQueryParam.getActivityType());
        activityExecuteParam.setActivityId(diagAtNightCouponConfigInfo.getActivityId());
        activityExecuteParam.setClientIp(IpUtil.getInet4AddressNoException());
        activityExecuteParam.setUserPin(userPin);
        ActivityResultDTO activityResultDTO = deductionInfoRpc.executeMarketingActivity(activityExecuteParam);

        if (activityResultDTO == null || !"200".equals(activityResultDTO.getCode())) {
            logger.error("DiagnosisAtNightServiceImpl->getDiagnosisAtNightPop|优惠券领取失败(可能用户以及领取过，不弹框),result={}",JsonUtil.toJSONString(activityResultDTO));
            diagnosiAtNightCouponDTO.setIsPop(false);
        }else{
            diagnosiAtNightCouponDTO.setIsPop(true);
            //5.标记为已经领取
            markReceive(userPin,userIdentity,couponTemplateDTO);
        }
        return  diagnosiAtNightCouponDTO;
    }

    @Override
    public DiagnosiAtNightServiceInfoDTO getServiceFeature(Integer phoneDiag) {
        DiagnosiAtNightServiceInfoDTO diagnosiAtNightServiceInfoDTO;
        if(NightDiagTypeEnum.PHONE_DIAG.getCode().equals(phoneDiag)){
            final String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_SERVICE_FEATURE);
            diagnosiAtNightServiceInfoDTO = JsonUtil.parseObject(json, DiagnosiAtNightServiceInfoDTO.class);
        } else {
            final String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_PIC_SERVICE_FEATURE);
            diagnosiAtNightServiceInfoDTO = JsonUtil.parseObject(json, DiagnosiAtNightServiceInfoDTO.class);
        }
        return diagnosiAtNightServiceInfoDTO;
    }

    @Override
    public DiagnosiAtNightServiceAbilityDTO getServiceAbility() {
        // 获取真实医生排班数据开关
        if (duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.PAGE_NIGHT_DIAG_REAL_DOCTOR_SCHEDULE_SWITCH, true)) {
            // 获取配置
            final String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_SERVICE_ABILITY, "");
            JSONObject jsonObject = JsonUtil.parseObject(json);
            if (Objects.isNull(jsonObject)) {
                logger.error("DiagnosisAtNightServiceImpl#getServiceAbility -> 配置信息出错");
                autoUmpUtil.businessAlarm(UmpKeyConstant.NIGHT_DIAG_SERVICE_CONF_NOT_EXIST, "夜间速诊落地页-服务信息配置不存在");
                return null;
            }
            // 解析并校验配置数据
            String title = jsonObject.getString("title");
            String subTitle = jsonObject.getString("subTitle");
            Map<String, String> timeSlotTypeMap = jsonObject.getObject("timeSlotTypeMap", new TypeReference<Map<String, String>>(){});
            Integer timeSlotType = getTimeSlotType(timeSlotTypeMap);
            if (timeSlotType == null) {
                logger.error("DiagnosisAtNightServiceImpl#getServiceAbility -> getTimeSlotType is null");
                autoUmpUtil.businessAlarm(UmpKeyConstant.NIGHT_DIAG_SERVICE_CONF_NOT_EXIST, "夜间速诊落地页-服务信息配置不存在");
                return null;
            }
            Integer doctorNum = jsonObject.getInteger("doctorNum") == null ? 10 : jsonObject.getInteger("doctorNum");
            List<String> doctorPinList = jsonObject.getObject("doctorPins", new TypeReference<List<String>>(){});
            boolean checkJsonObjectFailed =
                    StringUtil.hasBlank(title, subTitle)
                    || CollectionUtils.isEmpty(timeSlotTypeMap)
                    || CollectionUtils.isEmpty(doctorPinList);
            if (checkJsonObjectFailed) {
                logger.error("DiagnosisAtNightServiceImpl#getServiceAbility -> 配置信息出错");
                autoUmpUtil.businessAlarm(UmpKeyConstant.NIGHT_DIAG_SERVICE_CONF_NOT_EXIST, "夜间速诊落地页-服务信息配置不存在");
                return null;
            }
            // 组装返回数据
            DiagnosiAtNightServiceAbilityDTO diagnosiAtNightServiceAbilityDTO = new DiagnosiAtNightServiceAbilityDTO();
            diagnosiAtNightServiceAbilityDTO.setTitle(title);
            diagnosiAtNightServiceAbilityDTO.setSubTitle(subTitle);
            List<DiagnosiAtNightServiceDoctorInfoDTO> scheduleDoctorList = new ArrayList<>();
            diagnosiAtNightServiceAbilityDTO.setDiagnosiAtNightServiceDoctorInfoDTOS(scheduleDoctorList);
            // 获取医生排班信息（夜间页面优化】需求和产品确认，后端无法返回scheduleDoctorList时，使用默认配置中的医生）
            List<Long> doctorIdList = null;
            try {
                TimeSlotScheduleDoctorParam param = new TimeSlotScheduleDoctorParam();
                param.setTenantType("JD8888");
                param.setScheduleTypeList(Collections.singletonList(4));
                param.setTimeSlotType(timeSlotType);
                param.setScheduleTimeStart(new Date());
                param.setScheduleTimeEnd(new Date());
                doctorIdList = doctorScheduleHallRpc.scheduleTimeSlotDoctorNum(param);
            } catch (Exception e) {
                logger.error("DiagnosisAtNightServiceImpl#getServiceAbility -> scheduleTimeSlotDoctorNum has error", e);
                autoUmpUtil.businessAlarm(UmpKeyConstant.NIGHT_DIAG_SERVICE_GET_DOCTOR_SCHEDULE_ERROR, "夜间速诊落地页-获取医生排班出错");
            }
            scheduleDoctorList.addAll(getListOfSourceByRandomNum(doctorNum, doctorIdList, doctorPinList));
            logger.info("DiagnosisAtNightServiceImpl#getServiceAbility -> diagnosiAtNightServiceAbilityDTO={}", JsonUtil.toJSONString(diagnosiAtNightServiceAbilityDTO));
            return diagnosiAtNightServiceAbilityDTO;
        } else {
            final String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_SERVICE_ABILITY);
            Map<String,Object>  jsonMap = JsonUtil.parseObject(json);
            List<String> doctors = (List<String>) jsonMap.get("doctorPins");
            List<DiagnosiAtNightServiceDoctorInfoDTO> list = new ArrayList<>(10);
            Random random = new Random();
            Set<Integer> deDuplicatete = new HashSet<>();
            int limit = Math.min(10, doctors.size());
            for (int i = 0; i < limit; i++) {
                int index = 0;
                if (limit < doctors.size()) {
                    index = random.nextInt(doctors.size());
                    while (deDuplicatete.contains(index)) {
                        index = random.nextInt(doctors.size());
                    }
                } else {
                    index = i;
                }
                deDuplicatete.add(index);
                String doctorPin = doctors.get(index);
                final DoctorBaseDTO doctorBaseDTO = doctorInfoForSearchExportServiceRpc.queryDoctorInfoByPin(doctorPin);
                if (doctorBaseDTO == null){
                    continue;
                }
                DiagnosiAtNightServiceDoctorInfoDTO diagnosiAtNightServiceDoctorInfoDTO = new DiagnosiAtNightServiceDoctorInfoDTO();
                diagnosiAtNightServiceDoctorInfoDTO.setDoctorName(doctorBaseDTO.getDocName());
                diagnosiAtNightServiceDoctorInfoDTO.setDoctorTitle(doctorBaseDTO.getDocTitleName());
                diagnosiAtNightServiceDoctorInfoDTO.setDepartmentName(doctorBaseDTO.getDepartName());
                diagnosiAtNightServiceDoctorInfoDTO.setDoctorPicUrl(doctorBaseDTO.getDocHeadPic());
                diagnosiAtNightServiceDoctorInfoDTO.setDoctorBelongHospitalName(doctorBaseDTO.getHospitalName());
                diagnosiAtNightServiceDoctorInfoDTO.setDoctorDetailUrl("https://m.healthjd.com/doctor/"+doctorBaseDTO.getDocId());
                diagnosiAtNightServiceDoctorInfoDTO.setDoctorId(String.valueOf(doctorBaseDTO.getDocId()));
                list.add(diagnosiAtNightServiceDoctorInfoDTO);
            }
            DiagnosiAtNightServiceAbilityDTO diagnosiAtNightServiceAbilityDTO = new DiagnosiAtNightServiceAbilityDTO();
            diagnosiAtNightServiceAbilityDTO.setDiagnosiAtNightServiceDoctorInfoDTOS(list);
            diagnosiAtNightServiceAbilityDTO.setTitle((String) jsonMap.get("title"));
            diagnosiAtNightServiceAbilityDTO.setSubTitle((String) jsonMap.get("subTitle"));
            return diagnosiAtNightServiceAbilityDTO;
        }
    }

    @Override
    public  List<DoctorEvaluationItemDTO> getUserEvaluate(String userPin,String tenantId) {
        List<DoctorEvaluationItemDTO> doctorEvaluationItemList = Lists.newArrayList();
        //获取京东医生订单id列表配置
        String jdDoctorOrderId = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_ORDERS_LIST);
        String doctorEvaluationCache = jimRedisService.get(jdDoctorOrderId);
        if (StringUtil.isNotBlank(doctorEvaluationCache)) {
            List<DoctorEvaluationItemDTO> doctorEvaluationItems = JsonUtil.parseArray(doctorEvaluationCache, DoctorEvaluationItemDTO.class);
            if (CollectionUtil.isNotEmpty(doctorEvaluationItems)) {
                logger.info("DoctorEvaluationExportImpl->queryDoctorEvaluationByOrder,cache return={}", JsonUtil.toJSONString(doctorEvaluationItems));
                return doctorEvaluationItems ;
            }
        }
        List<Long> orderIds =JsonUtil.parseArray(jdDoctorOrderId,Long.class);
        if (CollectionUtil.isEmpty(orderIds) || Objects.isNull(tenantId)) {
            throw new BusinessException(AppBusinessErrorCode.PARAM_INVALID);
        }
        // 查询医生评价
        EvaluationDiagClientParam param = new EvaluationDiagClientParam();
        param.setOrderIds(Sets.newHashSet(orderIds));
        param.setTenantId(tenantId);
        param.setUserPin(userPin);
        List<DoctorEvaluationDTO> evaluationList = doctorEvaluationRemoteService.getDoctorEvaluationByOrderIds(param);
        logger.info("DoctorEvaluationExportImpl->doctorEvaluationDTOList:[{}]", JsonUtil.toJSONString(evaluationList));
        if (CollectionUtil.isEmpty(evaluationList)) {
            return doctorEvaluationItemList;
        }
        // 批量查询医生信息
        Map<Long, DoctorInfoClientDTO> doctorInfoMap = new HashMap<>();
        List<Long> doctorIds = evaluationList.stream().map(DoctorEvaluationDTO::getDoctorId).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(doctorIds)) {
            List<DoctorInfoClientDTO> doctorInfoClientDTOS = doctorSearchRpc.queryDoctorInfoByIdList(doctorIds, tenantId);
            if (CollectionUtil.isNotEmpty(doctorInfoClientDTOS)) {
                doctorInfoMap = doctorInfoClientDTOS.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity(), (key1, key2) -> key2));
            }
        }
        // 补充医生信息
        String jumpUrl = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.JD_DOCTOR_PAGE_EVALUATIION_JUMP_URL);
        for (DoctorEvaluationDTO evaluationDTO : evaluationList) {
            if (Objects.nonNull(doctorInfoMap.get(evaluationDTO.getDoctorId()))) {
                DoctorEvaluationItemDTO doctorEvaluationItem = new DoctorEvaluationItemDTO();
                doctorEvaluationItem.setJumpUrl(jumpUrl + evaluationDTO.getDoctorId());
                DoctorInfoClientDTO doctorInfo = doctorInfoMap.get(evaluationDTO.getDoctorId());
                DoctorDetailSimpleDTO detailSimpleDTO = new DoctorDetailSimpleDTO();
                detailSimpleDTO.setDoctorId(doctorInfo.getDocId());
                detailSimpleDTO.setName(doctorInfo.getDocName());
                detailSimpleDTO.setHospitalId(doctorInfo.getHospitalId());
                detailSimpleDTO.setImageUrl(doctorInfo.getDocHeadPic());
                detailSimpleDTO.setSecondDepartName(doctorInfo.getSecondDepartName());
                detailSimpleDTO.setSecondDepartId(doctorInfo.getSecondDepartId());
                doctorEvaluationItem.setDoctorDetailSimpleDTO(detailSimpleDTO);
                doctorEvaluationItem.setDoctorEvaluationDTO(evaluationDTO);
                doctorEvaluationItemList.add(doctorEvaluationItem);
            }
        }
        jimRedisService.setEx(jdDoctorOrderId, JsonUtil.toJSONString(doctorEvaluationItemList), 30, TimeUnit.MINUTES);
        logger.info("DoctorEvaluationExportImpl->queryDoctorEvaluationByOrder,diag:{}", JsonUtil.toJSONString(doctorEvaluationItemList));
        return doctorEvaluationItemList;
    }

    @Override
    public Boolean isInNight() {
        DiagAtNightTrafficDistributionDTO diag = new DiagAtNightTrafficDistributionDTO();
        try {
            String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM,DuccConstant.DIAG_AT_NIGHT_SERVICE_TIME_RANGE);
            JSONObject jsonObject = JsonUtil.parseObject(json,JSONObject.class);
            Date now = new Date();
            Date startTime = DateUtil.parseDateWithPatterns(jsonObject.getString("startTime"),"HH:mm");
            Date endTime = DateUtil.parseDateWithPatterns(jsonObject.getString("endTime"),"HH:mm");
            String formatDate = DateUtil.formatDate(now, "HH:mm");
            now = DateUtil.parseDateWithPatterns(formatDate, "HH:mm");
            //startTime < now < endTime
            if (DateUtil.compareDate(now,startTime) >= 0 || DateUtil.compareDate(endTime,now) >= 0) {
                return  Boolean.TRUE.booleanValue();
            }else {
                return  Boolean.FALSE.booleanValue();
            }
        } catch (Exception e) {
            logger.error("DiagnosisAtNightServiceImpl->isInNight|时间处理异常",e);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
    }

    @Override
    public DiagAtNightTrafficDistributionDTO recommendServiceAtDayTime() {
        DiagAtNightTrafficDistributionDTO diag = new DiagAtNightTrafficDistributionDTO();
        try {
            String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_SERVICE_IN_DAYTIME_DOCUMENT);
            diag = JsonUtil.parseObject(stringConfig,DiagAtNightTrafficDistributionDTO.class);
            BigDecimal price  = orderServiceRpc.getSkuJdPrice(diag.getSkuId());
            diag.setPrice(price.doubleValue());
            logger.info("DoctorEvaluationExportImpl->recommendServiceAtDayTime,result:{}", JsonUtil.toJSONString(diag));
            return diag;
        } catch (Exception e) {
            logger.error("DiagnosisAtNightServiceImpl->recommendServiceAtDayTime|接口处理异常",e);
            throw new BusinessException(AppBusinessErrorCode.SERVER_ERROR);
        }
    }

    @Override
    public DiagnosiAtNightServiceAbilityDTO getServicePrice() {
        // 获取配置
        final String json = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DIAG_AT_NIGHT_SERVICE_ABILITY, "");
        JSONObject jsonObject = JsonUtil.parseObject(json);
        if (Objects.isNull(jsonObject)) {
            logger.error("DiagnosisAtNightServiceImpl#getServicePrice -> 配置信息出错");
            autoUmpUtil.businessAlarm(UmpKeyConstant.NIGHT_DIAG_SERVICE_CONF_NOT_EXIST, "夜间速诊落地页-服务信息配置不存在");
            return null;
        }
        // 解析并校验配置数据
        Long skuId, phoneSkuId;
        if (isYfb()) {
            skuId = jsonObject.getLong("yfb_skuId");
            phoneSkuId = jsonObject.getLong("yfb_phoneSkuId");
        } else {
            skuId = jsonObject.getLong("skuId");
            phoneSkuId = jsonObject.getLong("phoneSkuId");
        }
        boolean checkJsonObjectFailed = skuId == null || phoneSkuId == null;
        if (checkJsonObjectFailed) {
            logger.error("DiagnosisAtNightServiceImpl#getServicePrice -> 配置信息出错");
            autoUmpUtil.businessAlarm(UmpKeyConstant.NIGHT_DIAG_SERVICE_CONF_NOT_EXIST, "夜间速诊落地页-服务信息配置不存在");
            return null;
        }
        // 获取sku价格（【夜间页面优化】需求和产品确认，后端无法返回skuPrice时，前端在tab页上不展示价格）
        try {
            DoctorServiceQueryClientParam diagParam = new DoctorServiceQueryClientParam();
            diagParam.setSkuId(skuId);
            diagParam.setTenantId("JD8888");
            DoctorServiceInfoClientDTO diagService = doctorSearchRpc.queryDoctorServiceBySkuId(diagParam);
            DoctorServiceQueryClientParam phoneDiagParam = new DoctorServiceQueryClientParam();
            phoneDiagParam.setSkuId(phoneSkuId);
            phoneDiagParam.setTenantId("JD8888");
            DoctorServiceInfoClientDTO phoneDiagService = doctorSearchRpc.queryDoctorServiceBySkuId(phoneDiagParam);
            boolean checkDoctorServiceFailed =
                    Objects.isNull(diagService)
                    || Objects.isNull(phoneDiagService)
                    || Objects.isNull(diagService.getJdPrice())
                    || Objects.isNull(phoneDiagService.getJdPrice());
            if (checkDoctorServiceFailed) {
                logger.error("DiagnosisAtNightServiceImpl#getServicePrice -> 获取价格信息数据不全");
                throw new BusinessException(BusinessErrorCode.RPC_CALL_ERROR);
            }
            DiagnosiAtNightServiceAbilityDTO diagnosiAtNightServiceAbilityDTO = new DiagnosiAtNightServiceAbilityDTO();
            diagnosiAtNightServiceAbilityDTO.setDiagSkuPrice(diagService.getJdPrice().setScale(1, RoundingMode.DOWN).toString());
            diagnosiAtNightServiceAbilityDTO.setPhoneDiagSkuPrice(phoneDiagService.getJdPrice().setScale(1, RoundingMode.DOWN).toString());
            return diagnosiAtNightServiceAbilityDTO;
        } catch (Exception e) {
            logger.error("DiagnosisAtNightServiceImpl#getServicePrice -> queryDoctorServiceBySkuId has error", e);
            autoUmpUtil.businessAlarm(UmpKeyConstant.NIGHT_DIAG_SERVICE_GET_SKU_PRICE_ERROR, "夜间速诊落地页-获取价格信息出错");
        }
        return null;
    }

    /**
     * 判断用户身份
     * @param userPin
     * @return
     */
    private UserIdentityEnum judgeUserIdentity(String userPin){
        final Boolean plus = patientPlusService.isPlus(userPin);
        if (plus){
            return UserIdentityEnum.PLUS;
        }
        final Boolean newUser = orderRightsExportRpc.isNewUser(userPin);
        if(newUser){
            return  UserIdentityEnum.NEW_USER;
        }
        return UserIdentityEnum.OTHER;
    }

    private Long getOperateType(UserIdentityEnum userIdentityEnum){
        Long operateType = 29l;
        switch (userIdentityEnum) {
            case PLUS:
                operateType = 30l;
                break;
            case NEW_USER:
                operateType = 29l;
                break;
            case OTHER:
                operateType = 31l;
                break;
        }
        return operateType;
    }

    private Boolean markReceive(String userPin,UserIdentityEnum userIdentityEnum,CouponTemplateDTO couponTemplateDTO) {
        UserOperateMarkDTO userOperateMarkDTO = new UserOperateMarkDTO();
        userOperateMarkDTO.setPin(userPin);
        Long operateType = getOperateType(userIdentityEnum);
        userOperateMarkDTO.setOperateType(operateType);
        userOperateMarkDTO.setAppEnum(2);
        userOperateMarkDTO.setSpare(0l);
        //影响天数转成秒
        long timeout = couponTemplateDTO.getEffectiveDays() * 24 * 60 * 60;
        userOperateMarkDTO.setTimeout(timeout);
        return userOperateMarkExportRpc.markRead(userOperateMarkDTO);
    }

    /**
     * 判断当前系统环境是否是预发布
     */
    private boolean isYfb() {
        return "yfb".equals(env);
    }

    /**
     * 夜间速诊-获取医生排班当前系统时间所处时段Type
     */
    private Integer getTimeSlotType(Map<String, String> timeSlotTypeMap) {
        Integer result = null;
        int now = LocalDateTime.now().getHour();
        for (Map.Entry<String, String> entry : timeSlotTypeMap.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            String[] timeRange = value.split("-");
            if (now >= Integer.parseInt(timeRange[0]) && now < Integer.parseInt(timeRange[1])) {
                result = Integer.parseInt(key);
                break;
            }
        }
        return result;
    }

    /**
     * 随机获取doctorNum个医生数据返回
     * @param doctorIds & doctorPins 二选一传入，以doctorIds为主
     */
    private List<DiagnosiAtNightServiceDoctorInfoDTO> getListOfSourceByRandomNum(Integer doctorNum, List<Long> doctorIds, List<String> doctorPins) {
        if (CollectionUtils.isEmpty(doctorIds) && CollectionUtils.isEmpty(doctorPins)) {
            logger.info("DiagnosisAtNightServiceImpl#getListOfSourceByRandomNum -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        List<DiagnosiAtNightServiceDoctorInfoDTO> result = new ArrayList<>();
        // 根据传入集合大小，取doctorNum个随机医生，放入新集合
        if (!CollectionUtils.isEmpty(doctorIds)) {
            List<Long> doctorIdList = new ArrayList<>();
            int limit = Math.min(doctorNum, doctorIds.size());
            if (limit >= doctorIds.size()) {
                doctorIdList.addAll(doctorIds);
            } else {
                int index;
                Random random = new Random();
                Set<Integer> deDuplicateSet = new HashSet<>();
                for (int i = 0; i < limit; i++) {
                    index = random.nextInt(doctorIds.size());
                    while (deDuplicateSet.contains(index)) {
                        index = random.nextInt(doctorIds.size());
                    }
                    deDuplicateSet.add(index);
                    doctorIdList.add(doctorIds.get(index));
                }
            }
            int index = 0;
            int pageNo = 1;
            int maxPageNo = (doctorIdList.size() + QUERY_DOCTOR_INFO_LIST_BY_SEARCH_AFTER_PAGE_SIZE - 1) / QUERY_DOCTOR_INFO_LIST_BY_SEARCH_AFTER_PAGE_SIZE;
            while (pageNo <= maxPageNo) {
                List<Long> subList = doctorIdList.subList(index, Math.min(index + QUERY_DOCTOR_INFO_LIST_BY_SEARCH_AFTER_PAGE_SIZE, doctorIdList.size()));
                DoctorListClientParam param = buildDocSearchParam(1, new HashSet<>(subList), null, null);
                EsSearchPagination<DoctorInfoClientDTO> dtoEsSearchPagination = doctorInfoForSearchExportServiceRpc.queryDoctorInfoListBySearchAfter(param);
                List<DoctorInfoClientDTO> data = dtoEsSearchPagination.getData();
                if (!CollectionUtils.isEmpty(data)) {
                    for (DoctorInfoClientDTO item : data) {
                        DiagnosiAtNightServiceDoctorInfoDTO diagnosiAtNightServiceDoctorInfoDTO = new DiagnosiAtNightServiceDoctorInfoDTO();
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorName(item.getDocName());
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorTitle(item.getDocTitleName());
                        diagnosiAtNightServiceDoctorInfoDTO.setDepartmentName(item.getDepartName());
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorPicUrl(item.getDocHeadPic());
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorBelongHospitalName(item.getHospitalName());
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorDetailUrl("https://m.healthjd.com/doctor/" + item.getDocId());
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorId(String.valueOf(item.getDocId()));
                        result.add(diagnosiAtNightServiceDoctorInfoDTO);
                    }
                }
                index += QUERY_DOCTOR_INFO_LIST_BY_SEARCH_AFTER_PAGE_SIZE;
                pageNo++;
            }
        } else if (!CollectionUtils.isEmpty(doctorPins)) {
            List<String> doctorPinList = new ArrayList<>();
            int limit = Math.min(doctorNum, doctorPins.size());
            if (limit >= doctorPins.size()) {
                doctorPinList.addAll(doctorPins);
            } else {
                int index;
                Random random = new Random();
                Set<Integer> deDuplicateSet = new HashSet<>();
                for (int i = 0; i < limit; i++) {
                    index = random.nextInt(doctorPins.size());
                    while (deDuplicateSet.contains(index)) {
                        index = random.nextInt(doctorPins.size());
                    }
                    deDuplicateSet.add(index);
                    doctorPinList.add(doctorPins.get(index));
                }
            }
            int index = 0;
            int pageNo = 1;
            int maxPageNo = (doctorPinList.size() + QUERY_DOCTOR_INFO_LIST_BY_SEARCH_AFTER_PAGE_SIZE - 1) / QUERY_DOCTOR_INFO_LIST_BY_SEARCH_AFTER_PAGE_SIZE;
            while (pageNo <= maxPageNo) {
                List<String> subList = doctorPinList.subList(index, Math.min(index + QUERY_DOCTOR_INFO_LIST_BY_SEARCH_AFTER_PAGE_SIZE, doctorPinList.size()));
                DoctorListClientParam param = buildDocSearchParam(1, null, new HashSet<>(subList), null);
                EsSearchPagination<DoctorInfoClientDTO> dtoEsSearchPagination = doctorInfoForSearchExportServiceRpc.queryDoctorInfoListBySearchAfter(param);
                List<DoctorInfoClientDTO> data = dtoEsSearchPagination.getData();
                if (!CollectionUtils.isEmpty(data)) {
                    for (DoctorInfoClientDTO item : data) {
                        DiagnosiAtNightServiceDoctorInfoDTO diagnosiAtNightServiceDoctorInfoDTO = new DiagnosiAtNightServiceDoctorInfoDTO();
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorName(item.getDocName());
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorTitle(item.getDocTitleName());
                        diagnosiAtNightServiceDoctorInfoDTO.setDepartmentName(item.getDepartName());
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorPicUrl(item.getDocHeadPic());
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorBelongHospitalName(item.getHospitalName());
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorDetailUrl("https://m.healthjd.com/doctor/" + item.getDocId());
                        diagnosiAtNightServiceDoctorInfoDTO.setDoctorId(String.valueOf(item.getDocId()));
                        result.add(diagnosiAtNightServiceDoctorInfoDTO);
                    }
                }
                index += QUERY_DOCTOR_INFO_LIST_BY_SEARCH_AFTER_PAGE_SIZE;
                pageNo++;
            }
        }
        return result;
    }

    /**
     * 构建es查询参数
     * @param doctorIdSet & doctorPinSet 二选一传入，以doctorIdSet为主
     */
    private DoctorListClientParam buildDocSearchParam(int pageNo, Set<Long> doctorIdSet, Set<String> doctorPinSet, Object[] sortValues) {
        if (CollectionUtils.isEmpty(doctorIdSet) && CollectionUtils.isEmpty(doctorPinSet)) {
            logger.info("DiagnosisAtNightServiceImpl#buildDocSearchParam -> 参数错误");
            throw new BusinessException(BusinessErrorCode.ILLEGAL_ARG_ERROR);
        }
        DoctorListClientParam param = new DoctorListClientParam();
        if (!CollectionUtils.isEmpty(doctorIdSet)) {
            // 医生id集合
            param.setDoctorIdSet(doctorIdSet);
        } else if (!CollectionUtils.isEmpty(doctorPinSet)) {
            // 医生pin集合
            param.setDoctorPinSet(doctorPinSet);
        }
        // 测试医生标记—0:否 1：是 -1：不限制，线上默认只查询正式医生
        param.setBaseTestDoctor(-1);
        // 当前页码，第一页是1
        param.setPageIndex(pageNo);
        // 分页参数 ，最多100
        param.setPageSize(QUERY_DOCTOR_INFO_LIST_BY_SEARCH_AFTER_PAGE_SIZE);
        // 租户
        param.setTenantId("JD8888");
        // JD_NETHP("jdNetHospital", "公域"),NATIONAL_HOSPITAL("nationalHospital", "私域"),;
        param.setBusinessMode("jdNetHospital");
        // 是否回服务信息， 默认true， 这个如果只查询医生基础信息，就设置为false
        param.setSearchSkuService(false);
        // 指定需要的字段，按需指定可以提升效率，后续的接入调用需要指定。注意： 服务相关信息不需要指定
        param.setSourceFetchSet(QUERY_DOCTOR_SOURCE_FETCH_SET);
        // 除首次请求后，后续每次必传
        if (Objects.nonNull(sortValues)) {
            param.setSortValues(sortValues);
        }
        return param;
    }

    public static void main(String[] args) {
        String json = "{\n" +
                "\"timeSlotTypeMap\":{\n" +
                "    \"22\":\"0-1\",\n" +
                "    \"23\":\"1-2\",\n" +
                "    \"24\":\"2-3\",\n" +
                "    \"25\":\"3-4\",\n" +
                "    \"26\":\"4-5\",\n" +
                "    \"27\":\"5-6\",\n" +
                "    \"28\":\"6-7\",\n" +
                "    \"29\":\"7-8\",\n" +
                "    \"30\":\"8-9\",\n" +
                "    \"31\":\"9-10\",\n" +
                "    \"32\":\"10-11\",\n" +
                "    \"33\":\"11-14\",\n" +
                "    \"36\":\"14-15\",\n" +
                "    \"37\":\"15-16\",\n" +
                "    \"38\":\"16-17\",\n" +
                "    \"39\":\"17-18\",\n" +
                "    \"40\":\"18-19\",\n" +
                "    \"41\":\"19-20\",\n" +
                "    \"42\":\"20-21\",\n" +
                "    \"43\":\"21-22\",\n" +
                "    \"44\":\"22-23\",\n" +
                "    \"45\":\"23-24\"\n" +
                "}\n" +
                "}";
        JSONObject jsonObject = JsonUtil.parseObject(json);
        Map<String, String> timeSlotTypeMap = jsonObject.getObject("timeSlotTypeMap", new TypeReference<Map<String, String>>(){});
        Integer result = null;
        for (int i = 0; i < 24; i++) {
            for (Map.Entry<String, String> entry : timeSlotTypeMap.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                String[] timeRange = value.split("-");
                if (i >= Integer.parseInt(timeRange[0]) && i < Integer.parseInt(timeRange[1])) {
                    result = Integer.parseInt(key);
                    break;
                }
            }
            System.out.println(i + "->" + result);
        }

    }

}
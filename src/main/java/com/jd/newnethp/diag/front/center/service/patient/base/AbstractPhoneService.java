package com.jd.newnethp.diag.front.center.service.patient.base;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.inventory.export.dto.ActivitySkuInfoDTO;
import com.jd.medicine.inventory.export.dto.DoctorSkuInfoDTO;
import com.jd.medicine.inventory.export.param.DoctorActivityInfoParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.enums.ActivityTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.ClientUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorScheduleQueryParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.rpc.DeductionInfoRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorServiceParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.schedule.client.domain.ScheduleClientParam;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateClientDTO;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateTimeUnitClientDTO;
import com.jdh.nethp.schedule.client.domain.TimeRangeClientDTO;
import com.jdh.nethp.schedule.client.service.ScheduleTemplateExportClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Slf4j
public abstract class AbstractPhoneService extends AbstractDiagnoseService {

    @Autowired
    private JimRedisService jimRedisService;
    @Resource
    private DeductionInfoRpc deductionInfoRpc;
    @Autowired
    private ScheduleTemplateExportClient scheduleTemplateExportClient;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    protected void setRecentlySchedule(DoctorServiceParam param, List<DoctorPhoneDiagDTO> list) {
        list.forEach(p -> {
            // 获取当前sku的最近可预约时间
            p.setRecentlySchedule(recentlySchedule(param.getDoctorId(), p.getSkuId(), p.getServiceLength(), p.getBusinessScene()));
        });
    }

    @Override
    protected DoctorServiceQueryClientParam buildParam(DoctorServiceParam param) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = super.buildParam(param);
        return doctorServiceQueryClientParam;
    }

    @Override
    protected List<DoctorPhoneDiagDTO> queryService(DoctorServiceParam param, List<DoctorOpenServiceClientDTO> list) {
        List<DoctorPhoneDiagDTO> doctorPhoneDiagDTOS = new ArrayList<>();
        for (DoctorOpenServiceClientDTO doctorServiceInfoDTO : list) {
            if (doctorServiceInfoDTO.getOnSellStatus() == 8) { //上
                DoctorPhoneDiagDTO doctorPhoneDiagDTO = new DoctorPhoneDiagDTO();
                // 保留两位小时
                doctorPhoneDiagDTO.setPrice(doctorServiceInfoDTO.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
                doctorPhoneDiagDTO.setPayPrice(doctorServiceInfoDTO.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
                doctorPhoneDiagDTO.setBusinessScene(68); //普通电话问诊服务
                if (doctorServiceInfoDTO.getProfessionType() != null && doctorServiceInfoDTO.getProfessionType() != 1) {
                    doctorPhoneDiagDTO.setBusinessScene(319); //非医普通电话问诊服务
                    doctorPhoneDiagDTO.setProfessionType(doctorServiceInfoDTO.getProfessionType());
                }
                // 视频门诊服务时businessScene=680
                if (Objects.equals(doctorServiceInfoDTO.getServiceType(), 2) && Objects.equals(doctorServiceInfoDTO.getBusinessType(), 35) && Objects.equals(doctorServiceInfoDTO.getSceneCode(), "videoScheduleDiag")){
                    doctorPhoneDiagDTO.setBusinessScene(680); //电话视频门诊服务
                }
                Integer second = doctorServiceInfoDTO.getTelephoneServiceLength();//问诊时长
                Integer minute = 0; //把秒转成分钟
                if (second == null || second < 60) {
                    String stringConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_DETAIL_CONFIG, "");
                    JSONObject serviceConf = JSON.parseObject(stringConfig);
                    JSONArray serviceListConf = serviceConf.getJSONObject("doctorService").getJSONArray("showServiceList");
                    String serviceListKey = doctorServiceInfoDTO.getServiceType() + "-" + doctorServiceInfoDTO.getBusinessType();
                    for (int i = 0; i < serviceListConf.size(); i++) {
                        JSONObject item = serviceListConf.getJSONObject(i).getJSONObject(serviceListKey);
                        if (item != null) {
                            minute = item.getJSONObject("subListInfo").getInteger(serviceListKey + "-basic");
                        }
                    }
                } else {
                    minute = second / 60; //把秒转成分钟
                }
                doctorPhoneDiagDTO.setServiceLength(minute);
                doctorPhoneDiagDTO.setServiceDesc("一次通话服务，最长" + minute + "分钟");
                if (new Integer(2).equals(param.getServiceTypeId())) {
                    doctorPhoneDiagDTO.setServiceDesc("一次视频服务，最长" + minute + "分钟");
                }
                doctorPhoneDiagDTO.setSkuId(doctorServiceInfoDTO.getSkuId());
                // 患者没有义诊过 或者 没有超过义诊上限
                if (!isOverLimit(param.getUserPin(), param.getDoctorId())) {
                    // 义诊--对电话问诊服务的处理
                    volunteerDeal(doctorPhoneDiagDTO, param.getDoctorId());
                    log.info("queryDoctorPhoneDiagServiceList-->义诊处理,doctorPhoneDiagDTO = {}", JsonUtil.toJSONString(doctorPhoneDiagDTO));
                }
                // 从扩展字段中取出接诊要求
                if (StringUtil.isNotBlank(doctorServiceInfoDTO.getExtAttr())) {
                    JSONObject extAttrJson = JsonUtil.parseObject(doctorServiceInfoDTO.getExtAttr());
                    String receptionRequirements = extAttrJson.getString("receptionRequirements");
                    doctorPhoneDiagDTO.setReceptionRequirements(StringUtil.isNotBlank(receptionRequirements) ? receptionRequirements : "");
                }
                doctorPhoneDiagDTOS.add(doctorPhoneDiagDTO);
            }
        }
        return doctorPhoneDiagDTOS;
    }

    @Override
    public List getDoctorSchedulePlanList(DoctorScheduleQueryParam param) {
        return null;
    }

    /**
     * 是否超过义诊上限
     *
     * @param userPin
     * @param doctorId
     * @return true：超过  false：没有超过
     */
    private Boolean isOverLimit(String userPin, Long doctorId) {
        // 先查看缓存是否有
        String monthLimitKey = userPin + "-" + doctorId + FrontConstant.FREE_CLINIC_MONTH_LIMIT_KEY_SUFFIX;
        String dayLimitKey = userPin + FrontConstant.FREE_CLINIC_DAY_LIMIT_KEY_SUFFIX;
        String monthLimit = jimRedisService.get(monthLimitKey);
        String dayLimit = jimRedisService.get(dayLimitKey);
        log.info("queryDoctorPhoneDiagServiceList-->通过redis缓存中的值确认患者是否义诊过,monthLimitKey:{}, dayLimitKey:{},monthLimit:{}, dayLimit:{}", monthLimitKey, dayLimitKey, monthLimit, dayLimit);
        // 患者没有义诊过 或者 没有超过义诊上限
        if (StringUtil.isEmpty(dayLimit) || (!StringUtil.isEmpty(dayLimit) && Integer.parseInt(dayLimit) > 0)) {
            // 是否超过医生义诊上限
            if (StringUtil.isEmpty(monthLimit) || (!StringUtil.isEmpty(monthLimit) && Integer.parseInt(monthLimit) > 0)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 义诊处理
     *
     * @param doctorPhoneDiagDTO
     * @param doctorId
     */
    private void volunteerDeal(DoctorPhoneDiagDTO doctorPhoneDiagDTO, Long doctorId) {
        List<Integer> activityTypes = new ArrayList<>();
        activityTypes.add(ActivityTypeEnum.VOLUNTEER_DIAG.getId());
        com.jd.medicine.inventory.export.param.ClientInfo clientInfo = buildClientInfo();
        DoctorActivityInfoParam doctorActivityInfoParam = buildDoctorActivityInfoParam(Lists.newArrayList(doctorId), activityTypes, clientInfo);
        List<ActivitySkuInfoDTO> activitySkuInfos = deductionInfoRpc.getDoctorActivityInfoList(doctorActivityInfoParam);
        log.info("volunteerDeal-->如果是义诊对电话问诊服务的处理, activitySkuInfos={}", JsonUtil.toJSONString(activitySkuInfos));
        //得到医生 义诊信息
        if (CollectionUtil.isNotEmpty(activitySkuInfos)) {
            for (ActivitySkuInfoDTO activitySkuInfo : activitySkuInfos) {
                List<DoctorSkuInfoDTO> doctorSkuLists = activitySkuInfo.getDoctorSkuLists();
                if (CollectionUtil.isEmpty(doctorSkuLists)) {
                    continue;
                }
                for (DoctorSkuInfoDTO doctorSkuInfoDTO : doctorSkuLists) {
                    long nowTime = System.currentTimeMillis();
                    if (doctorSkuInfoDTO != null && doctorSkuInfoDTO.getDeadTime() != null
                            && doctorSkuInfoDTO.getEffectiveTime() != null && doctorSkuInfoDTO.getSkuId() != null) {
                        if (doctorSkuInfoDTO.getSkuId().equals(doctorPhoneDiagDTO.getSkuId()) &&
                                nowTime > doctorSkuInfoDTO.getEffectiveTime() &&
                                nowTime < doctorSkuInfoDTO.getDeadTime() &&
                                doctorSkuInfoDTO.getRemainingNum() > 0) { //本月义诊次数没有超过上限
                            doctorPhoneDiagDTO.setPayPrice(doctorSkuInfoDTO.getActivityPrice());
                            doctorPhoneDiagDTO.setBusinessScene(66);  //普通电话问诊场景是68   义诊的场景是66  所以这里需要配置为66
                            doctorPhoneDiagDTO.setActivityId(doctorSkuInfoDTO.getActivityId());
                            doctorPhoneDiagDTO.setActivityType(doctorSkuInfoDTO.getActivityType());
                        }
                    }
                }
            }
        }
    }

    private String recentlySchedule(Long doctorId, Long skuId, Integer minute, Integer businessScene) {
        JSONObject result = null;
        DoctorScheduleQueryParam doctorScheduleQueryParam = new DoctorScheduleQueryParam();
        doctorScheduleQueryParam.setDoctorId(doctorId);
        doctorScheduleQueryParam.setSkuId(skuId);
//        Date todayZero = new Date();
//        todayZero.setHours(0);
//        todayZero.setMinutes(0);
//        todayZero.setSeconds(0);
//        doctorScheduleQueryParam.setFromDay(todayZero);
        LocalDateTime todayZero = LocalDateTime.now().with(LocalTime.MIN);
        Date formDay = Date.from(todayZero.atZone(ZoneId.systemDefault()).toInstant());
        doctorScheduleQueryParam.setFromDay(formDay);

        ScheduleClientParam param = buildScheduleParam(doctorScheduleQueryParam);
        if(Objects.equals(businessScene, 680)){
            param.setItemType(12);
        }
        log.info("DoctorBaseInfoServiceImpl-->recentlySchedule-查询医生电话问诊排班信息-最终请求参数,param={}", JsonUtil.toJSONStringWithDateFormat(param));
        com.jd.medicine.b2c.base.export.domain.JsfResult<List<ScheduleTemplateClientDTO>> jsfResult = scheduleTemplateExportClient.queryNewScheduleTemplateUseful(param, ClientUtil.buildClientInfo("ab321d"));
        log.info("DoctorBaseInfoServiceImpl-->recentlySchedule-医生端返回的医生排班信息结果,doctorId={},result={}", param.getOriginOrgId(), JsonUtil.toJSONStringWithDateFormat(jsfResult));
        if (jsfResult != null && jsfResult.isSuccess() && jsfResult.getData() != null) {
            List<ScheduleTemplateClientDTO> scheduleTemplateClientDTOS = jsfResult.getData();
            if (!CollectionUtil.isEmpty(scheduleTemplateClientDTOS)) {
                outCycle:
                for (ScheduleTemplateClientDTO scheduleTemplateClientDTO : scheduleTemplateClientDTOS) {
                    if (scheduleTemplateClientDTO != null && !CollectionUtil.isEmpty(scheduleTemplateClientDTO.getTimeUnitList())) {
                        for (ScheduleTemplateTimeUnitClientDTO scheduleTemplateTimeUnitClientDTO : scheduleTemplateClientDTO.getTimeUnitList()) {
                            if (scheduleTemplateTimeUnitClientDTO != null && 1 == scheduleTemplateTimeUnitClientDTO.getTimeUnitStatus()) {
                                if (!CollectionUtil.isEmpty(scheduleTemplateTimeUnitClientDTO.getTimeRangeList())) {
                                    for (TimeRangeClientDTO timeRangeClientDTO : scheduleTemplateTimeUnitClientDTO.getTimeRangeList()) {
                                        if (1 == timeRangeClientDTO.getTimeRangeStatus()) {
                                            if (calculateLimitTime(minute, timeRangeClientDTO)) {
                                                result = new JSONObject();
                                                result.put("scheduleDate", new SimpleDateFormat("yyyy-MM-dd").format(scheduleTemplateTimeUnitClientDTO.getScheduleDay()));
                                                JSONObject timeRange = new JSONObject();
                                                timeRange.put("startHour", timeRangeClientDTO.getStartHour());
                                                timeRange.put("startMinute", timeRangeClientDTO.getStartMinute());
                                                timeRange.put("endHour", timeRangeClientDTO.getEndHour());
                                                timeRange.put("endMinute", timeRangeClientDTO.getEndMinute());
                                                timeRange.put("scheduleId", timeRangeClientDTO.getScheduleId());
                                                result.put("timeRange", timeRange);
                                                result.put("cycleValue", scheduleTemplateTimeUnitClientDTO.getCycleValue());
                                                result.put("templateId", scheduleTemplateTimeUnitClientDTO.getTemplateId());
                                                break outCycle;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return result == null ? null : JsonUtil.toJSONString(result);
    }

    private com.jd.medicine.inventory.export.param.ClientInfo buildClientInfo() {
        com.jd.medicine.inventory.export.param.ClientInfo clientInfo = new com.jd.medicine.inventory.export.param.ClientInfo();
        clientInfo.setAppCode(FrontConstant.APP_ID);
        clientInfo.setAppName(FrontConstant.APP_NAME);
        return clientInfo;
    }

    /**
     * 组装义诊相关的参数
     *
     * @param doctorIds
     * @param activityType
     * @param clientInfo
     * @return
     */
    private DoctorActivityInfoParam buildDoctorActivityInfoParam(List<Long> doctorIds, List<Integer> activityType, com.jd.medicine.inventory.export.param.ClientInfo clientInfo) {
        DoctorActivityInfoParam doctorActivityInfoParam = new DoctorActivityInfoParam();
        doctorActivityInfoParam.setDoctorIds(doctorIds);
        doctorActivityInfoParam.setActivityType(activityType);
        doctorActivityInfoParam.setClientInfo(clientInfo);
        return doctorActivityInfoParam;
    }

    /**
     * 构建入参
     *
     * @param doctorScheduleQueryParam
     * @return
     */
    protected ScheduleClientParam buildScheduleParam(DoctorScheduleQueryParam doctorScheduleQueryParam) {
        ScheduleClientParam param = new ScheduleClientParam();
        param.setFromDay(doctorScheduleQueryParam.getFromDay());
        param.setBusinessTypeId(1102); // 医生端需要传的  电话问诊业务类型  固定1102
        // 返回的时间是7天的  从选择的时间加7天 就是结束的时间
        Date toDate = DateUtil.addDays(doctorScheduleQueryParam.getFromDay(), 7);
        param.setToDay(toDate);
        param.setOriginOrgId(doctorScheduleQueryParam.getDoctorId().toString());
        param.setToken("ab321d");
        param.setTenantId(doctorScheduleQueryParam.getTenantType());
        if (StringUtil.isBlank(doctorScheduleQueryParam.getTenantType())) {
            param.setTenantId("JD8888");
        }
        param.setOriginItemId(doctorScheduleQueryParam.getSkuId() != null ? doctorScheduleQueryParam.getSkuId().toString() : null);
        return param;
    }

    private boolean calculateLimitTime(Integer minute, TimeRangeClientDTO timeRangeClientDTO) {
        if (minute == null || timeRangeClientDTO == null) {
            return false;
        }
        int endHour = (timeRangeClientDTO.getEndHour() == 0) ? 24 : timeRangeClientDTO.getEndHour();
        int hasHour = endHour - timeRangeClientDTO.getStartHour();
        int hasMinute = timeRangeClientDTO.getEndMinute() - timeRangeClientDTO.getStartMinute();
        return (hasHour * 60 + hasMinute) >= minute;
    }
}

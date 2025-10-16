package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctordetail;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Sets;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.b2c.base.export.domain.Result;
import com.jd.medicine.base.common.constant.SystemConstant;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.reservation.center.export.SchedulePlanExportService;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.domain.gw.plus.PlusScheduleDTO;
import com.jd.newnethp.diag.front.center.common.constants.DoctorDetailConstant;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.UmpCustomKeyConstant;
import com.jd.newnethp.diag.front.center.common.enums.*;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil;
import com.jd.newnethp.diag.front.center.common.utils.SearchBuriedPointUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.ActivitySkuDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.coupon.FinalPriceCouponDTO;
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
import com.jd.newnethp.diag.front.center.service.patient.healthfile.PatientHealthFileService;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.ScheduleTemplateExportClientRPC;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scheduletemplate.ScheduleTemplateExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.surveyplan.SurveyPlanRpcService;
import com.jd.newnethp.diag.front.center.service.rpc.teamquery.NethpTeamQueryClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.scheduletemplate.ScheduleTemplateService;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.enums.BusinessTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.SceneCodeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.patient.center.export.core.enums.TenantTypeEnum;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import com.jd.newnethp.in.diag.export.im.dto.PatientDoctorRelationPinDTO;
import com.jd.newnethp.in.diag.export.im.dto.PidDpinNewDTO;
import com.jd.newnethp.survey.plan.client.service.task.param.InProgressSkuTaskCountQueryParam;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.ump.annotation.JProEnum;
import com.jd.ump.annotation.JProfiler;
import com.jd.ump.profiler.proxy.Profiler;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.ProfessionInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.SortParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamDTO;
import com.jdh.nethp.doctor.base.client.dto.relation.NethpTeamInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.servicepackage.ServicePackageClientDTO;
import com.jdh.nethp.doctor.base.client.param.relation.NethpTeamListQueryParam;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import com.jdh.nethp.schedule.client.domain.ScheduleClientParam;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateClientDTO;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateTimeUnitClientDTO;
import com.jdh.user.front.jsf.export.dto.coupon.CouponDTO;
import com.jdh.user.front.jsf.export.dto.price.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

import static com.jd.newnethp.diag.front.center.common.utils.FrontDateUtil.convertTimeToDateMonthAndDay;

/**
 * 医生详情医生服务信息组件
 *
 * @author pengdeman
 */
@Slf4j
@Component("doctorDetailServiceInfo")
public class DoctorDetailServiceInfoImpl implements DoctorDetailServiceUnit {
    /**
     * 分隔符
     */
    private final static String SPLIT_STR = "-";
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
    private SchedulePlanExportService schedulePlanExportService;
    @Autowired
    private DoctorServicePackageRpc doctorServicePackageRpc;
    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;
    @Autowired
    private DuccUtil duccUtil;
    @Autowired
    private SurveyPlanRpcService surveyPlanRpcService;
    @Autowired
    private CouponAmountAsyncService couponAmountAsyncService;
    @Autowired
    private DoctorBaseInfoService doctorBaseInfoService;
    @Autowired
    private NethpTeamQueryClientRpc NethpTeamQueryClientRpc;
    @Resource
    private VegaService vegaService;
    @Autowired
    private PatientHealthFileService patientHealthFileService;
    @Autowired
    private ImQueryExportRpc imQueryExportRpc;
    @Autowired
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;
    @Autowired
    private ScheduleTemplateExportClientRPC scheduleTemplateExportClientRPC;
    @Autowired
    private ScheduleTemplateExportClientRpc scheduleTemplateExportClientRpc;
    @Autowired
    private ScheduleTemplateService scheduleTemplateService;
    @Autowired
    private GrayscaleService grayscaleService;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;

    /**
     * 私人医生次卡展示顺序
     */
    private Map<String, Integer> privateDoctorServiceOrder = buildPrivateDoctorServiceOrder();

    private Map<String, Integer> buildPrivateDoctorServiceOrder() {
        Map<String, Integer> map = new HashMap<>();
        map.put("1-30-privateDoctorNew1", 1);
        map.put("1-30-privateDoctorNew3", 1);
        map.put("1-30-privateDoctorNew6", 1);
        map.put("1-30-privateDoctorNew12", 1);
        map.put("1-30-privateDocTimesCard1", 2);
        map.put("1-30-privateDocTimesCard2", 2);
        map.put("1-30-privateDocTimesCard3", 2);
        map.put("1-30-privateDocTimesCard4", 2);
        return map;
    }

    //私人医生次卡 sceneCodes
    private List<String> privateDoctorTimesServiceSceneCodes = Arrays.asList("privateDocTimesCard1", "privateDocTimesCard2", "privateDocTimesCard3", "privateDocTimesCard4");

    @Override
    @JProfiler(jKey = "doctor_detail_frame_doctorDetailServiceInfo", mState = {JProEnum.TP, JProEnum.FunctionError})
    public void buildDoctorDetailInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailConfigDTO doctorDetailResponse, DoctorDetailModuleDTO doctorDetailConfigModule, QueryDoctorDetailParam queryDoctorDetailParam) {
        try {
            log.info("doctor_detail_frame_doctorDetailServiceInfo->doctorId={}, professionInfoList={}, serviceList={}", doctorDetail.getDoctorId(), doctorDetail.getProfessionInfoList(), JsonUtil.toJSONString(doctorDetail.getDoctorServiceInfoClientDTO()));

            // 服务组件脚本化切量
            PageTouchstoneResult pageTouchstone = grayscaleService.pageTouchstone(queryDoctorDetailParam.getPin(), "JDHNethpPatient_89615", null, false);
            if (Objects.nonNull(pageTouchstone) && pageTouchstone.getGrayscaleResultBool()) {
                log.info("doctor_detail_frame_doctorDetailServiceInfo->走新的脚本化逻辑！");
                Map<String, Object> params = new HashMap<>();
                params.put("queryDoctorDetailParam", queryDoctorDetailParam);
                params.put("doctorDetail", doctorDetail);
                params.put("doctorDetailConfigModule", doctorDetailConfigModule);
                params.put("doctorDetailResponse", doctorDetailResponse);
                vegaService.executeScript("DoctorHomaPageServiceScript", params);
                return;
            }

            log.info("doctor_detail_frame_doctorDetailServiceInfo->走老的本地代码逻辑！===============后续废弃，不再维护==============");
            // 检查服务和配置信息
            if (!this.checkServiceAndConfig(doctorDetail, doctorDetailConfigModule)) {
                return;
            }

            // 获取配置信息
            Map<String, Object> doctorServiceConfig = (Map<String, Object>) doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_SERVICE_KEY);
            Map<String, DoctorServiceInfoConfig> serviceConfigList = this.getServiceConfigList(doctorServiceConfig);
            if (CollectionUtils.isEmpty(serviceConfigList)) {
                log.error("doctor_detail_frame_doctorDetailServiceInfo->医生主页服务配置中展示服务配置解析失败！！！");
                return;
            }

            // 按serviceTypeId+businessTypeId+sceneCode屏蔽服务
            List<DoctorServiceInfoClientDTO> serviceInfoList = doctorDetail.getDoctorServiceInfoClientDTO().stream().filter(serviceInfo -> DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(serviceInfo.getOnSellStatus())).collect(Collectors.toList());
            this.shieldService(doctorServiceConfig, serviceInfoList);
            if (CollectionUtils.isEmpty(serviceInfoList)) {
                log.info("doctor_detail_frame_doctorDetailServiceInfo->屏蔽服务后没有满足展示的服务信息！！！");
                return;
            }

            PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(queryDoctorDetailParam.getPin());
            if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
                if (Objects.isNull(doctorDetailResponse.getExtendInfo())) {
                    doctorDetailResponse.setExtendInfo(new ConcurrentHashMap<>());
                }
                doctorDetailResponse.getExtendInfo().put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
            }

            // 查询医生义诊信息
            Map<String, ActivitySkuDTO> activityMap = activityService.getDoctorActivityInfo(Collections.singletonList(doctorDetail.getDoctorId()));
            Map<String, Services> serviceMap = this.serviceInfoBuild(serviceInfoList, doctorDetail, serviceConfigList, doctorServiceConfig, queryDoctorDetailParam, activityMap, grayOfPlusV2Result, doctorDetailResponse);
            log.info("doctor_detail_frame_doctorDetailServiceInfo->构建医生服务信息结果为={}", JSON.toJSONString(serviceMap));
            this.setServicePackage(doctorDetail, doctorDetailResponse.getDoctorId(), queryDoctorDetailParam, serviceMap, serviceConfigList);
            log.info("doctor_detail_frame_doctorDetailServiceInfo->设置慢病服务包后的服务信息为={}", JSON.toJSONString(serviceMap));

            Collection<Services> sortedServiceList = this.getSortedServiceVal(serviceInfoList, doctorDetail, doctorServiceConfig, serviceMap, queryDoctorDetailParam);
            log.info("doctor_detail_frame_doctorDetailServiceInfo->服务排序后结果为={}", JSON.toJSONString(sortedServiceList));

            this.setComerMarkType(sortedServiceList, serviceInfoList, doctorServiceConfig, doctorDetail, queryDoctorDetailParam);
            log.info("doctor_detail_frame_doctorDetailServiceInfo->设置角标后结果为={}", JSON.toJSONString(sortedServiceList));

            // 服务组件执行脚本扩展点
            this.executeScriptExtend(serviceInfoList, sortedServiceList, doctorServiceConfig, serviceConfigList, doctorDetail, queryDoctorDetailParam, doctorDetailResponse, activityMap, grayOfPlusV2Result);

            doctorDetailResponse.setServiceList(new ArrayList<>(sortedServiceList));
            // 获取服务最低价格sku
            this.getServiceLowPrice(serviceInfoList, doctorDetailResponse);

        } catch (Exception e) {
            log.error("doctor_detail_frame_doctorDetailServiceInfo->医生服务组件执行失败", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生主页组件【doctorDetailServiceInfo】构建信息异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     * 校验服务和配置信息
     *
     * @param doctorDetail             医生详情
     * @param doctorDetailConfigModule 配置信息
     * @return 校验结果
     */
    private Boolean checkServiceAndConfig(DoctorInfoDetailClientDTO doctorDetail, DoctorDetailModuleDTO doctorDetailConfigModule) {
        if (CollectionUtil.isEmpty(doctorDetail.getDoctorServiceInfoClientDTO())) {
            log.info("doctor_detail_frame_doctorDetailServiceInfo->该医生未开通服务");
            return false;
        }
        List<DoctorServiceInfoClientDTO> serviceInfoList = doctorDetail.getDoctorServiceInfoClientDTO().stream().filter(serviceInfo -> DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(serviceInfo.getOnSellStatus())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(serviceInfoList)) {
            log.info("doctor_detail_frame_doctorDetailServiceInfo->该医生不存在上架的服务");
            return false;
        }
        if (Objects.isNull(doctorDetailConfigModule.getDoctorDetailConfig())
                || Objects.isNull(doctorDetailConfigModule.getDoctorDetailConfig().get(DoctorDetailConstant.DOCTOR_SERVICE_KEY))) {
            log.error("doctor_detail_frame_doctorDetailServiceInfo->医生主页服务配置为空！！！");
            return false;
        }
        return true;
    }

    /**
     * 通过配置屏蔽服务
     *
     * @param doctorServiceConfig 配置信息
     * @param serviceInfoList     服务信息
     */
    private void shieldService(Map<String, Object> doctorServiceConfig, List<DoctorServiceInfoClientDTO> serviceInfoList) {
        if (Objects.nonNull(doctorServiceConfig.get(DoctorDetailConstant.SHIELD_SERVICE_CONFIG))) {
            List<String> shiledServiceKeys = (List<String>) doctorServiceConfig.get(DoctorDetailConstant.SHIELD_SERVICE_CONFIG);
            Iterator<DoctorServiceInfoClientDTO> iterator = serviceInfoList.iterator();
            while (iterator.hasNext()) {
                DoctorServiceInfoClientDTO serviceInfo = iterator.next();
                String serviceKey = (Objects.isNull(serviceInfo.getServiceTypeId()) ? "N" : serviceInfo.getServiceTypeId())
                        + "_" + (Objects.isNull(serviceInfo.getBusinessTypeId()) ? "N" : serviceInfo.getBusinessTypeId())
                        + "_" + (Objects.isNull(serviceInfo.getSceneCode()) ? "N" : serviceInfo.getSceneCode());
                if (shiledServiceKeys.contains(serviceKey)) {
                    log.info("doctor_detail_frame_doctorDetailServiceInfo->服务key【{}】被移除！", serviceKey);
                    iterator.remove();
                }
            }
        }
    }

    /**
     * 服务组件执行脚本扩展点
     *
     * @param serviceInfoList        初始服务集合数据
     * @param sortedServiceList      最终返回的服务集合数据
     * @param doctorServiceConfig    医生服务组件的全部配置信息
     * @param serviceConfigList      医生服务组件服务列表配置信息
     * @param doctorDetail           医生详情信息
     * @param queryDoctorDetailParam 接口入参对象
     * @param doctorDetailResponse   接口返回对象
     * @param activityMap
     * @param grayOfPlusV2Result
     */
    private void executeScriptExtend(List<DoctorServiceInfoClientDTO> serviceInfoList, Collection<Services> sortedServiceList,
                                     Map<String, Object> doctorServiceConfig, Map<String, DoctorServiceInfoConfig> serviceConfigList,
                                     DoctorInfoDetailClientDTO doctorDetail, QueryDoctorDetailParam queryDoctorDetailParam,
                                     DoctorDetailConfigDTO doctorDetailResponse, Map<String, ActivitySkuDTO> activityMap, PageTouchstoneResult grayOfPlusV2Result) {
        try {
            Map<String, Object> param = new HashMap<>();
            param.put("initialServiceInfoList", serviceInfoList);
            param.put("finalServiceInfoList", sortedServiceList);
            param.put("doctorServiceConfig", doctorServiceConfig);
            param.put("serviceConfigList", serviceConfigList);
            param.put("doctorDetail", doctorDetail);
            param.put("queryDoctorDetailParam", queryDoctorDetailParam);
            param.put("doctorDetailResponse", doctorDetailResponse);
            param.put("activityMap", activityMap);
            param.put("plusV2GrayResult", grayOfPlusV2Result);
            vegaService.executeScript("FrontFassDoctorDetailServiceExtendScript", param);
        } catch (Exception e) {
            log.error("DoctorDetailServiceInfoImpl->executeScriptExtend->error=", e);
            Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生主页组件【doctorDetailServiceInfo】扩展脚本构建信息执行异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
        }
    }

    /**
     * 新版服务信息构建
     * 筛选出最终的服务
     *
     * @param serviceInfoList        服务集合
     * @param doctorDetail           医生详情
     * @param serviceConfigList      服务ducc配置集合
     * @param doctorServiceConfig    医生服务ducc配置
     * @param queryDoctorDetailParam 接口入参
     * @param activityMap
     * @param grayOfPlusV2Result
     * @param doctorDetailResponse
     * @return
     */
    private Map<String, Services> serviceInfoBuild(List<DoctorServiceInfoClientDTO> serviceInfoList, DoctorInfoDetailClientDTO doctorDetail,
                                                   Map<String, DoctorServiceInfoConfig> serviceConfigList, Map<String, Object> doctorServiceConfig,
                                                   QueryDoctorDetailParam queryDoctorDetailParam, Map<String, ActivitySkuDTO> activityMap, PageTouchstoneResult grayOfPlusV2Result, DoctorDetailConfigDTO doctorDetailResponse) {

        // 专家团队服务处理，展示最低价服务
        boolean oneOwnerTeamFlag = this.processDoctorTeamService(serviceInfoList, doctorDetail);

        // 预咨询降级开关
        Boolean preDiagTypeSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.PRE_DIAG_TYPE_SWITCH, true);
        // 便携复诊降级开关
        Boolean fastServiceFlag = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.FAST_SERVICE_EXAMINE_SWITCH, true);
        // 开药门诊降级开关
        Boolean applyPrescriptMedicineSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.APPLY_PRESCRIBE_MEDICINE_SWITCH, true);
        // 预约加号服务处理
        Boolean querySchedulePlanSwitch = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.QUERY_SCHEDULE_PLAN_SWITCH, false);
        // 云影响展示的服务白名单
        String cloudServiceConfig = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_DEATIL_SERVICE_WHITELIST, "");

        Integer surveyCount = 0;
        // 按serviceTypeId+businessTypeId+scenceCode拼接key聚合服务，最后用最低价规则选出最终服务
        Map<String, List<Services>> servicesMap = new HashMap<>();
        for (DoctorServiceInfoClientDTO serviceInfoDTO : serviceInfoList) {
            // 云影像场景展示规则
            if (this.judgingCloudVideo(queryDoctorDetailParam)) {
                List<String> duccWhiteList = StringUtil.isNotBlank(cloudServiceConfig) ? JsonUtil.parseArray(cloudServiceConfig, String.class) : new ArrayList<>();
                String serviceSence = serviceInfoDTO.getServiceTypeId() + "_" + serviceInfoDTO.getBusinessTypeId() + "_" + serviceInfoDTO.getSceneCode();
                if (!duccWhiteList.contains(serviceSence)) {
                    continue;
                }
            }
            //不带场景的服务key拼接
            String serviceKey = getServiceKey(serviceInfoDTO, false);
            //带场景的服务key拼接，如果服务是带场景的需要在下面循环中处理替换下serviceKey
            String serviceSceneKey = getServiceKey(serviceInfoDTO, true);
            //视频门诊有排班才漏出
            if("2-35-videoScheduleDiag".equals(serviceSceneKey)){
                // 当前时间
                Date currentDate = new Date();
                // 创建 Calendar 实例
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(currentDate);  // 设置当前日期
                // 增加三天
                calendar.add(Calendar.DAY_OF_MONTH, 3);
                // 获取增加三天后的日期
                Date newDate = calendar.getTime();
                // 获取新的年月日部分
                Calendar newCalendar = Calendar.getInstance();
                newCalendar.setTime(newDate);
                // 设置新的日期（年月日部分），时间部分重置为00:00:00
                newCalendar.set(Calendar.HOUR_OF_DAY, 0);
                newCalendar.set(Calendar.MINUTE, 0);
                newCalendar.set(Calendar.SECOND, 0);
                newCalendar.set(Calendar.MILLISECOND, 0);
                // 创建新的 Date 对象（只保留年月日，时间部分是00:00:00）
                Date resultDate = newCalendar.getTime();
                List<ScheduleTemplateClientDTO> scheduleTemplateClientDTOS = new ArrayList<>();
                Boolean isVideoClinic = false;
                try {
                    scheduleTemplateClientDTOS = scheduleTemplateExportClientRPC.queryScheduleByConfigDate(doctorDetail.getDoctorId().toString(),currentDate,resultDate,queryDoctorDetailParam.getPin(),serviceInfoDTO.getSkuId().toString());
                    if(CollectionUtil.isEmpty(scheduleTemplateClientDTOS)){
                        continue;
                    }
                    for (ScheduleTemplateClientDTO scheduleTemplateClientDTO : scheduleTemplateClientDTOS){
                        if(Objects.nonNull(scheduleTemplateClientDTO) && CollectionUtil.isNotEmpty(scheduleTemplateClientDTO.getTimeUnitList())){
                            List<ScheduleTemplateTimeUnitClientDTO> timeUnitList = scheduleTemplateClientDTO.getTimeUnitList();
                            for (ScheduleTemplateTimeUnitClientDTO scheduleTemplateTimeUnitClientDTO : timeUnitList) {
                                if(Objects.nonNull(scheduleTemplateTimeUnitClientDTO)){
                                    Integer timeUnitStatus = scheduleTemplateTimeUnitClientDTO.getTimeUnitStatus();
                                    //当天可约
                                    if(Objects.nonNull(timeUnitStatus) && timeUnitStatus == 1){
                                        isVideoClinic = true;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }catch (Exception e){
                    log.error("DoctorDetailServiceInfoImpl->serviceInfoBuild->error=", e);
                }
                if(isVideoClinic){
                    serviceKey = serviceSceneKey;
                }else {
                    continue;
                }
            }

            // 预问诊服务漏出 serviceType=1, businessType=0, sceneCode=prePsyCounsel
            if (Boolean.TRUE.equals(preDiagTypeSwitch) && ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId()) &&
                    BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId()) &&
                    "prePsyCounsel".equals(serviceInfoDTO.getSceneCode())) {
                List<ProfessionInfoClientDTO> professionInfoList = doctorDetail.getProfessionInfoList();
                log.info("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->professionInfoList={}", JsonUtil.toJSONString(professionInfoList));
                if (CollectionUtils.isEmpty(professionInfoList) || Objects.isNull(professionInfoList.get(0))) {
                    continue;
                }
                Integer professionType = professionInfoList.get(0).getProfessionType();
                //心理咨询师-6    心理治疗师=17
                if (professionType == null || (professionType != 6 && professionType != 17)) {
                    continue;
                }
                PatientDoctorRelationPinDTO patientDoctorRelationPinDTO = imQueryExportRpc.queryRelation(queryDoctorDetailParam.getPin(), doctorDetail.getDoctorPin());
                log.info("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->patientDoctorRelationPinDTO={}", JsonUtil.toJSONString(patientDoctorRelationPinDTO));
                if (Objects.nonNull(patientDoctorRelationPinDTO)) {
                    continue;
                }
                serviceKey = serviceSceneKey;
            }

            // 便捷复诊服务处理
            Boolean examineMinutelyBlFlag = false;
            // 图文追问 便捷复诊 新增服务服务是不是展示逻辑
            if (Objects.nonNull(serviceInfoDTO.getSceneCode())
                    && ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId())
                    && BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId())
                    && SceneCodeEnum.EXAMINE_MINUTELY.getCode().equals(serviceInfoDTO.getSceneCode())
                    && fastServiceFlag) {
                //是否符合展示服务要求
                Boolean examineMinutelyBl = doctorBaseInfoService.checkDoctorShowFastService(doctorDetail.getDoctorId(), queryDoctorDetailParam.getPin());
                examineMinutelyBlFlag = examineMinutelyBl;
                log.info("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->是否符合展示便捷复诊服务要求 doctorId={}, userPin={}, examineMinutelyBl={}", doctorDetail.getDoctorId(), queryDoctorDetailParam.getPin(), examineMinutelyBl);
                // 开关打开且不符合要求 不展示服务
                if (!examineMinutelyBl) {
                    continue;
                }
                serviceKey = serviceSceneKey;
            }

            // 诊后申请服务处理-开药逻辑，存在申请开药服务且医生和患者存在诊后报道关系才展示服务
            if (Objects.nonNull(serviceInfoDTO.getSceneCode())
                    && SubmitOrderBusinessSceneEnum.APPLY_PRESCRIBE.getCode().equals(serviceInfoDTO.getSceneCode())) {
                if (Objects.isNull(queryDoctorDetailParam.getPin())) {
                    continue;
                }
                if (!applyPrescriptMedicineSwitch) {
                    continue;
                }
                Boolean openFlag = afterPreDiagorderService.judgePrescriptionClinicShow(queryDoctorDetailParam.getPin(), doctorDetail.getDoctorId());
                if (!openFlag) {
                    continue;
                }
                serviceKey = serviceSceneKey;
            }

            // 预约加号服务，查询排班，如果没有排班则不展示服务
            // 加号-增加可约天数&支持运营设置  PRD：https://joyspace.jd.com/pages/0Bt4sHnIsClcqiFX9CrC 不用判断排班了，只判断是否服务上下架，但是展示14天内最近一次可约加号的时间
            if (BusinessTypeEnum.PLUS_SIGN_DIAG.getType().equals(serviceInfoDTO.getBusinessTypeId()) && querySchedulePlanSwitch) {
                if (!Objects.equals(serviceInfoDTO.getOnSellStatus(), 8)) {
                    log.info("doctorDetailServiceInfo-->judgeStatusAndThreshold->几号服务下架了，主页不展示入口, doctorPin={}", doctorDetail.getDoctorPin());
                    continue;
                }
            }
            if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(serviceInfoDTO.getServiceTypeId())
                    && BusinessTypeEnum.COMMON.getType().equals(serviceInfoDTO.getBusinessTypeId())
                    && SceneCodeEnum.ROUND.getCode().equals(serviceInfoDTO.getSceneCode())) {
                serviceKey = serviceSceneKey;
            }

            // 判断ducc配置showServiceList是否配置当前服务key，没配置则跳过不保留服务
            if (!serviceConfigList.containsKey(serviceKey)) {
                log.error("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->在ducc中未配置该服务,serviceInfoDTO val={}", JSON.toJSONString(serviceInfoDTO));
                continue;
            }

            // 构建最终的service对象
            Services services = this.buildServiceInfo(doctorDetail, serviceInfoDTO, doctorServiceConfig, serviceConfigList, serviceKey, examineMinutelyBlFlag, oneOwnerTeamFlag, activityMap);

            // 随访服务数量累加
            if (Objects.nonNull(services.getCurrentPrice()) && ServiceTypeEnum.SUPPLEMENT.getId().equals(serviceInfoDTO.getServiceTypeId()) &&
                    BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType().equals(serviceInfoDTO.getBusinessTypeId())) {
                surveyCount = surveyCount + 1;
            }
            if (!servicesMap.containsKey(serviceKey)) {
                servicesMap.computeIfAbsent(serviceKey, s -> new ArrayList<>());
            }
            servicesMap.get(serviceKey).add(services);
        }
        log.info("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->servicesMap={}", JsonUtil.toJSONString(servicesMap));

        // 普通图文会设置义诊，当普通图文参与了义诊活动，并且有义诊库存、义诊价格小于服务价格，则优先展示普通图文服务移除轮次图文服务，否则优先展示轮次图文服务移除普通图文服务
        String commonTextService = ServiceTypeEnum.IMAGE_TEXT.getId() + SPLIT_STR + BusinessTypeEnum.COMMON.getType();
        String roundTextService = ServiceTypeEnum.IMAGE_TEXT.getId() + SPLIT_STR + BusinessTypeEnum.COMMON.getType() + SPLIT_STR + SceneCodeEnum.ROUND.getCode();
        if (servicesMap.containsKey(commonTextService) && servicesMap.containsKey(roundTextService)) {
            Services commonService = servicesMap.get(commonTextService).get(0);//获取普通图文服务
            Services roundService = servicesMap.get(roundTextService).get(0);//获取轮次图文服务
            if (!ObjectUtils.isEmpty(commonService) && !ObjectUtils.isEmpty(commonService.getActivityRemainingNum()) && commonService.getActivityRemainingNum() > 0 && !ObjectUtils.isEmpty(roundService) && !ObjectUtils.isEmpty(roundService.getCurrentPrice())) {
                BigDecimal commonPrice = new BigDecimal(commonService.getCurrentPrice());
                BigDecimal roundPrice = new BigDecimal(roundService.getCurrentPrice());
                if (commonPrice.compareTo(roundPrice) < 0) {
                    servicesMap.remove(roundTextService);
                }
            }
            if (servicesMap.containsKey(roundTextService)) {
                servicesMap.remove(commonTextService);
            }
        }
        //随访服务在未登录或没有会话时不展示
        String key = ServiceTypeEnum.SUPPLEMENT.getId() + SPLIT_STR + BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType();
        if (servicesMap.containsKey(key)) {
            //未登录时不展示随访服务
            String userPin = queryDoctorDetailParam.getPin();
            if (StringUtil.isBlank(userPin)) {
                servicesMap.remove(key);
            } else {
                Boolean sfFirstOrderLimitSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.SF_FIRST_ORDER_LIMIT_SWITCH, false);
                if (sfFirstOrderLimitSwitch) {
                    PidDpinNewDTO pidDpinNewDTO = patientHealthFileService.queryLatestSession(doctorDetail.getDoctorId(), userPin);
                    log.info("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->pidDpinNewDTO={}", JsonUtil.toJSONString(pidDpinNewDTO));
                    /**
                     * 是否有会话，没有会话时不展示随访服务
                     * 这样做是因为会话的接口会返回对象，所以要再判断下pidDpinNewDTO.getPid()是否为null
                     */
                    if (pidDpinNewDTO == null || pidDpinNewDTO.getPid() == null) {
                        log.info("doctor_detail_frame_doctorDetailServiceInfo 过滤了随访服务 userPin={}", userPin);
                        servicesMap.remove(key);
                    }
                }
            }
        }
        // 私人医生服务展示顺序、价格
        String privateDoctorServiceKey = ServiceTypeEnum.IMAGE_TEXT.getId() + SPLIT_STR + com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.NEW_PRIVATE_DOCTOR.getType();
        if (servicesMap.containsKey(privateDoctorServiceKey) && CollectionUtil.isNotEmpty(servicesMap.get(privateDoctorServiceKey)) && servicesMap.get(privateDoctorServiceKey).size() > 1) {
            //按优先级取号服务并获取到最低价
            try {
                Integer nowShowOrder = null;
                List<Services> highOrderPrivateServices = new ArrayList<>();
                Iterator<Services> iterator = servicesMap.get(privateDoctorServiceKey).iterator();
                while (iterator.hasNext()) {
                    Services services = iterator.next();
                    String orderKey = privateDoctorServiceKey.concat(SPLIT_STR).concat(services.getMainSceneCode());
                    Integer order = privateDoctorServiceOrder.get(orderKey);
                    if (nowShowOrder == null || nowShowOrder < order) {
                        highOrderPrivateServices.clear();
                        nowShowOrder = order;
                    }
                    if (order.equals(nowShowOrder)) {
                        highOrderPrivateServices.add(services);
                    }
                }
                //最低价服务逻辑，若存在多个同价sku，则只展示同价中最新配置的（若取不到更新时间 则展示同价中月份最小的）
                highOrderPrivateServices = sameLowestPriceServiceHandle(highOrderPrivateServices);
                servicesMap.put(privateDoctorServiceKey, highOrderPrivateServices);
                log.info("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->servicesMap for private-doctor={}", JsonUtil.toJSONString(servicesMap));
            } catch (Exception e) {
                log.error("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->servicesMap for private-doctor,error:", e);
            }
        }

        //异步计算医生可服务里的sku搭配优惠券后最大优惠后金额
        List<String> shieldServiceCouponAfterPrice = new ArrayList<>();
        if (Objects.nonNull(doctorServiceConfig.get(DoctorDetailConstant.SHIELD_SERVICE_COUPON_AFTER_PRICE))) {
            shieldServiceCouponAfterPrice = (List<String>) doctorServiceConfig.get(DoctorDetailConstant.SHIELD_SERVICE_COUPON_AFTER_PRICE);
        }
        // plus v2.0 实验，base桶走老逻辑，其他的在后面走到手价
        if (!Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) && !Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString())) {
            Collection<Future<Boolean>> futuresAmount = new ArrayList<>();
            for (Map.Entry<String, List<Services>> listEntry : servicesMap.entrySet()) {
                List<Services> services = listEntry.getValue();
                for (Services service : services) {
//                    String serviceKey = service.getServiceTypeId() + "_" + service.getBusinessTypeId();
//                    String serviceSceneKey = service.getServiceTypeId() + "_" + service.getBusinessTypeId() + "_" + service.getSceneCode();
//                    if (shieldServiceCouponAfterPrice.contains(serviceKey) || shieldServiceCouponAfterPrice.contains(serviceSceneKey)) {
//                        continue;
//                    }
                    //优先展示义诊，有义诊时不展示折后价格
                    if (service.getActivityRemainingNum() == null || service.getActivityRemainingNum() <= 0) {
                        service.setCurrentPrice(service.getJdPrice());
                    }
                    //计算医生服务类型sku的所有使用优惠券  并选优惠最大的  计算券后最低价
                    Future<Boolean> amountFuture = couponAmountAsyncService.queryCouponedAmount(service, queryDoctorDetailParam.getPin(), queryDoctorDetailParam.getChannel(), MDC.get(SystemConstant.RX_LOGID), true);
                    futuresAmount.add(amountFuture);
                }
            }
            for (Future<Boolean> future : futuresAmount) {
                try {
                    future.get();
                } catch (Exception e) {
                    log.error("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->queryCouponedAmount-> future.get", e);
                }
            }
        } else {
            log.info("DoctorDetailServiceInfoImpl->serviceInfoBuild, servicesMap:{}, shieldServiceCouponAfterPrice:{}", JsonUtil.toJSONString(servicesMap), JsonUtil.toJSONString(shieldServiceCouponAfterPrice));

            List<JdhFinalPriceSkuParam> skuParamList = new ArrayList<>();
            String platformDiscountChainName = null;
            if (Objects.equals("JD8888", doctorDetail.getTenantId())) {
                // 只有公域才有千人千价
                platformDiscountChainName = "predictBatch_00";
            }
            for (Map.Entry<String, List<Services>> entry : servicesMap.entrySet()) {
                List<Services> services = entry.getValue();
                for (Services service : services) {
//                    String serviceKey = service.getServiceTypeId() + "_" + service.getBusinessTypeId();
//                    String serviceSceneKey = service.getServiceTypeId() + "_" + service.getBusinessTypeId() + "_" + service.getSceneCode();
//                    if (shieldServiceCouponAfterPrice.contains(serviceKey) || shieldServiceCouponAfterPrice.contains(serviceSceneKey)) {
//                        continue;
//                    }
                    //优先展示义诊，有义诊时不展示折后价格
                    if (service.getActivityRemainingNum() != null && service.getActivityRemainingNum() > 0) {
                        log.info("DoctorDetailServiceInfoImpl->serviceInfoBuild, 跳过, service:{}", JsonUtil.toJSONString(service));
//                        service.setCurrentPrice(service.getJdPrice());
                        continue;
                    }
                    if (Objects.isNull(service.getSkuId())) {
                        continue;
                    }
                    JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
                    skuParam.setSkuId(String.valueOf(service.getSkuId()));
                    // 只有定向图文才需要计算千人千价
                    if (service.getServiceTypeId() == 1 && service.getBusinessTypeId() == 0
                            && (Objects.equals(service.getSceneCode(), "basic") || Objects.equals(service.getSceneCode(), "sessionRound"))) {
                        skuParam.setPlatformDiscountChainName(platformDiscountChainName);
                    }
                    Integer businessScene = getBusinessScene(service.getServiceTypeId(), service.getBusinessTypeId(), service.getSceneCode(), TenantTypeEnum.JD_JD.getCode(), null, service.getIsJdVolunteer());
                    skuParam.setBusinessScene(service.getBusinessScene());
                    if (Objects.isNull(service.getBusinessScene())) {
                        skuParam.setBusinessScene(businessScene);
                        service.setBusinessScene(businessScene);
                    } else if (!Objects.equals(service.getBusinessScene(), businessScene)){
                        log.error("DoctorDetailServiceInfoImpl->serviceInfoBuild-businessScene不一致,businessScene={}, services:{}", businessScene, JsonUtil.toJSONString(services));
                        String msg = "问诊单场景和通过SkuAndBusinessSceneScript脚本获取到的问诊单场景不一致，请检查！,traceId=" + MDC.get(SystemConstant.NHP_TRACE_LOGID);
                        Profiler.businessAlarm(UmpCustomKeyConstant.UMPCUSTOM_BUSINESS_SCENE_NOT_EQUAL_ERROR, msg);
                    }
                    skuParamList.add(skuParam);
                }
            }
            JdhFinalPriceParam param = new JdhFinalPriceParam();
            param.setUserPin(queryDoctorDetailParam.getPin());
            param.setTenantId(doctorDetail.getTenantId());
            param.setFirstCalculate(true);
            param.setChannel(Objects.isNull(queryDoctorDetailParam.getChannel()) ? 2 : queryDoctorDetailParam.getChannel());
            param.setSkuParamList(skuParamList);
            param.setCalculateType("show");
            if (CollectionUtil.isNotEmpty(skuParamList)) {
                log.info("调用到手价接口,DoctorDetailServiceInfoImpl.serviceInfoBuild.659");
                Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = new HashMap<>();
                if (Objects.nonNull(queryDoctorDetailParam.getPin())) {
                    try {
                        JdhFinalPriceResultDTO jdhFinalPrice = finalPriceExportRpc.getJdhFinalPrice(param);
                        feeMap = jdhFinalPrice.getFeeMap();
                    } catch (Exception e) {
                        log.error("DoctorDetailServiceInfoImpl->serviceInfoBuild, 调用到手价接口异常, param:{}, e:{}", JsonUtil.toJSONString(param), e);
                        Profiler.businessAlarm(UmpCustomKeyConstant.DOCTOR_DETAIL_BUILD_INFO_ERROR, String.format("医生主页组件【doctorDetailServiceInfo】调用到手价接口异常，logid:%s, 异常信息：%s", MDC.get(SystemConstant.RX_LOGID), JsonUtil.toJSONString(e)));
                    }
                }
                // 去重的plus券，方便后面处理plus优惠券相关文案
                Set<String> plusCouponDuplicateSet = new HashSet<>();
                List<CouponDTO> unrepeatedFinalPriceCouponList = new ArrayList<>();

                for (Map.Entry<String, List<Services>> entry : servicesMap.entrySet()) {
                    List<Services> services = entry.getValue();
                    for (Services service : services) {
                        if (feeMap.containsKey(String.valueOf(service.getSkuId()))) {
                            JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(service.getSkuId()));
                            // 设置到手价标识
                            service.setFinalPriceFlag("jdhFinalPrice");
                            service.setPlatformDiscountChainName(platformDiscountChainName);
                            service.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList()));
                            // 到手价
                            service.setCurrentPrice(feeDetailDTO.getFinalPrice().toPlainString());
                            // 千人千价埋点
                            if (MapUtils.isNotEmpty(feeDetailDTO.getExtendMap()) && feeDetailDTO.getExtendMap().containsKey("qianRenExtendData")) {
                                Map<String, String> qianRenExtendData = (Map<String, String>) feeDetailDTO.getExtendMap().get("qianRenExtendData");
                                if (Objects.isNull(doctorDetailResponse.getExtendInfo())) {
                                    doctorDetailResponse.setExtendInfo(new ConcurrentHashMap<>());
                                }
                                Map<String, Object> eventTracking = new HashMap<>();
                                eventTracking.put("individual_price_id", qianRenExtendData.get("individualPriceId"));
                                eventTracking.put("unique_id", qianRenExtendData.get("platformDiscount"));
                                doctorDetailResponse.getExtendInfo().put(queryDoctorDetailParam.getDoctorId() + "_" + service.getSkuId() + "_eventTracking", eventTracking);
                            }

                            List<CouponDTO> canUseCouponList = feeDetailDTO.getCanUseCouponList();
                            if (CollectionUtil.isNotEmpty(canUseCouponList)) {
                                for (CouponDTO couponDTO : canUseCouponList) {
                                    if (Objects.equals(31, couponDTO.getCouponType())) {
                                        String plusCouponDuplicateStr = couponDTO.getQuota() + "_" + couponDTO.getDiscount();
                                        if (!plusCouponDuplicateSet.contains(plusCouponDuplicateStr)) {
                                            plusCouponDuplicateSet.add(plusCouponDuplicateStr);
                                            unrepeatedFinalPriceCouponList.add(couponDTO);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                log.info("DoctorDetailServiceInfoImpl->serviceInfoBuild, unrepeatedFinalPriceCouponList:{}", JsonUtil.toJSONString(unrepeatedFinalPriceCouponList));

                // 处理文案
                if (CollectionUtil.isNotEmpty(unrepeatedFinalPriceCouponList)) {
                    // 医生服务模块上的plus优惠券信息
                    Map<String, Object> doctorServicePlusCouponMap = new HashMap<>();
                    // 医生主页底部横条plus优惠券信息
                    Map<String, Object> doctorDetalBottomPlusCouponMap = new HashMap<>();
                    // 按quota倒序排序
                    unrepeatedFinalPriceCouponList.sort(new Comparator<CouponDTO>() {
                        @Override
                        public int compare(CouponDTO o1, CouponDTO o2) {
                            return new BigDecimal(o1.getQuota()).compareTo(new BigDecimal(o2.getQuota()));
                        }
                    });
                    log.info("DoctorDetailServiceInfoImpl->serviceInfoBuild, sorted-unrepeatedFinalPriceCouponList:{}", JsonUtil.toJSONString(unrepeatedFinalPriceCouponList));
                    List<String> discountTextList = new ArrayList<>();
                    List<Map> doctorDetalBottomPlusCouponLabelTextList = new ArrayList<>();
                    for (CouponDTO couponDTO : unrepeatedFinalPriceCouponList) {
                        String discountText = "满" + couponDTO.getQuota() + "减" + couponDTO.getDiscount();
                        Map<String, Object> map = new HashMap<>();
                        map.put("text", discountText);
                        map.put("color", "red");
                        doctorDetalBottomPlusCouponLabelTextList.add(map);
//                        doctorDetalBottomPlusCouponLabelTextList.add(new HashMap() {{
//                            put("text", discountText);
//                            put("color", "red");
//                        }});
                        discountTextList.add(discountText);
                    }

                    if (unrepeatedFinalPriceCouponList.size() > 1) {
                        // 说明有两张券
                        doctorServicePlusCouponMap.put("plusCouponLabel", "抵10或20元");
                    } else {
                        // 说明只有一个PLUS券，此时只可能是满25减10元券，此时文案是PLUS抵10元
                        doctorServicePlusCouponMap.put("plusCouponLabel", "抵10元");
                    }

                    // 有两条，中间加一个黑色顿号
                    if (doctorDetalBottomPlusCouponLabelTextList.size() == 2) {
                        Map<String, Object> map = new HashMap<>();
                        map.put("text", "、");
                        map.put("color", "black");
                        doctorDetalBottomPlusCouponLabelTextList.add(1, map);
//                        doctorDetalBottomPlusCouponLabelTextList.add(1, (new HashMap() {{
//                            put("text", "、");
//                            put("color", "black");
//                        }}));
                    }

                    doctorDetalBottomPlusCouponMap.put("plusCouponLabel", doctorDetalBottomPlusCouponLabelTextList);
                    doctorServicePlusCouponMap.put("plusCouponDetailUrl", "https://pro.m.jd.com/mall/active/33AxdSgVg3dKayL5nzPABeoHU3NW/index.html");
                    doctorDetalBottomPlusCouponMap.put("plusCouponDetailUrl", "https://pro.m.jd.com/mall/active/33AxdSgVg3dKayL5nzPABeoHU3NW/index.html");

                    doctorDetailResponse.getExtendInfo().put("doctorDetalBottomPlusCouponMap", doctorDetalBottomPlusCouponMap);
                    doctorDetailResponse.getExtendInfo().put("doctorServicePlusCouponMap", doctorServicePlusCouponMap);
                }
            }
        }

        // 最终优惠价格
        Map<String, Services> finalMap = new HashMap<>();
        for (Map.Entry<String, List<Services>> listEntry : servicesMap.entrySet()) {
            List<Services> services = listEntry.getValue();
            BigDecimal cPrice = new BigDecimal(services.get(0).getCurrentPrice());
            finalMap.put(listEntry.getKey(), services.get(0));
            for (Services service : services) {
                //计算最低价
                BigDecimal price = new BigDecimal(service.getCurrentPrice());
                // 如果最初的价格大于当前service价格则用最低的
                if (cPrice.compareTo(price) > 0) {
                    cPrice = price;
                    finalMap.put(listEntry.getKey(), service);
                }
            }
        }

        if (finalMap.containsKey(key)) {
            // 有随访需要查看随访是否有进行中的
            InProgressSkuTaskCountQueryParam inProgressSkuTaskCountQueryParam = new InProgressSkuTaskCountQueryParam();
            inProgressSkuTaskCountQueryParam.setDoctorId(doctorDetail.getDoctorId());
            inProgressSkuTaskCountQueryParam.setUserPin(queryDoctorDetailParam.getPin());
            inProgressSkuTaskCountQueryParam.setTenantType(StringUtil.isNotBlank(doctorDetail.getTenantId()) ? doctorDetail.getTenantId() : "JD8888");
            inProgressSkuTaskCountQueryParam.setBusinessLine(1);
            Integer doingCount = 0;
            try {
                if (StringUtil.isNotBlank(queryDoctorDetailParam.getPin())) {
                    doingCount = surveyPlanRpcService.queryInProgressSkuTaskCount(inProgressSkuTaskCountQueryParam);
                }
            } catch (Exception e) {
                log.error("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->进行中的随访查询错误", e);
            }
            Services surveyService = finalMap.get(key);
            surveyService.setSurveyCount(surveyCount);
            surveyService.setSurveyDoingCount(doingCount);
            // 跳转随访落地页，锚定服务不能使用最低价服务，所以这设置为null，后续getSortedServiceVal方法有疾病匹配规则会重新设置，前端判断这个skuid不为空则带到连接上，跳转落地页面
            surveyService.setSkuId(null);
        }
        return finalMap;
    }

    /**
     * 构建服务信息
     *
     * @param doctorDetail      医生信息
     * @param doctorServiceInfo 服务信息
     * @param serviceConfigList 服务配置集合
     * @param activityMap
     * @return 服务信息
     */
    private Services buildServiceInfo(DoctorInfoDetailClientDTO doctorDetail, DoctorServiceInfoClientDTO doctorServiceInfo, Map<String, Object> doctorServiceConfig,
                                      Map<String, DoctorServiceInfoConfig> serviceConfigList, String serviceKey, Boolean examineMinutelyBlFlag, Boolean oneOwnerTeamFlag, Map<String, ActivitySkuDTO> activityMap) {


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
                && StringUtil.isNotBlank(doctorServiceSingleConfig.getName2())) {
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
        //设置服务活动相关信息
        this.setDoctorDetailActivityInfo(doctorDetail.getDoctorId(), sers, activityMap, doctorServiceSingleConfig);
        //老私人医生设置服务时长（新私人医生服务时长单位是分钟 ）
        if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(sers.getServiceTypeId())
                && com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.FAMILY_SERVICE_PACK.getType().equals(sers.getBusinessTypeId())
                && doctorServiceInfo.getServiceLength() != null
                && doctorServiceInfo.getServiceLength() > 0) {
            Integer serviceLengthToDay = doctorServiceInfo.getServiceLength() / (24 * 60);
            if (serviceLengthToDay > 0) {
                sers.setServiceSceneTime(serviceLengthToDay + "天");
            }
        }
        //私人医生次卡设置服务时长（新私人医生服务时长单位是秒 ）
        if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(sers.getServiceTypeId())
                && com.jd.newnethp.diag.front.center.common.enums.BusinessTypeEnum.NEW_PRIVATE_DOCTOR.getType().equals(sers.getBusinessTypeId())
                && privateDoctorTimesServiceSceneCodes.contains(sers.getSceneCode())
                && doctorServiceInfo.getServiceLength() != null
                && doctorServiceInfo.getServiceLength() > 0) {
            Integer serviceLengthToMonth = doctorServiceInfo.getServiceLength() / (30 * 24 * 3600);
            if (serviceLengthToMonth > 0) {
                sers.setServiceSceneTime(serviceLengthToMonth + "月");
            }
        }
        String skuLinkUrl = doctorServiceSingleConfig.getSkuLinkUrl();
        if (StringUtil.isNotBlank(skuLinkUrl)) {
            skuLinkUrl = ParseParamterUtil.findParamAndReplace(skuLinkUrl, JsonUtil.toJSONStringWithDateFormat(sers));
            sers.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
        }
        if (ServiceTypeEnum.IMAGE_TEXT.getId().equals(doctorServiceInfo.getServiceTypeId())
                && BusinessTypeEnum.IMAGE_TEXT_EXPERT_TEAM.getType().equals(doctorServiceInfo.getBusinessTypeId())) {
            // 始终跳转专家团队列表，前端使用这个字段判断跳页
            sers.setMultipleDoctorTeamYn(true);
            boolean doctorTeamServiceUrlSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_TAME_SERVICE_URL_SWITCH, false);
            if (doctorTeamServiceUrlSwitch) {
                log.info("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->专家团队,oneOwnerTeamFlag={},doctorServiceSingleConfig.getSkuReplaceUrl()={}", oneOwnerTeamFlag,
                        doctorServiceSingleConfig.getSkuReplaceUrl());
                if (oneOwnerTeamFlag && StringUtils.isNotEmpty(doctorServiceSingleConfig.getSkuReplaceUrl())) {
                    log.info("doctor_detail_frame_doctorDetailServiceInfo->serviceInfoBuild->替换url：{}", doctorServiceSingleConfig.getSkuReplaceUrl());
                    skuLinkUrl = ParseParamterUtil.findParamAndReplace(doctorServiceSingleConfig.getSkuReplaceUrl(), JsonUtil.toJSONStringWithDateFormat(sers));
                    sers.setSkuLinkUrl(skuLinkUrl.replaceAll("\"", ""));
                }
            }
        }
        if (examineMinutelyBlFlag) {
            // 复诊便携服务 自定义轮次信息
            sers.setSessionRound(doctorServiceSingleConfig.getCustomSessionRound());
        }
        if (sers.getCurrentPrice() != null) {
            // 随访的单独处理
            if (ServiceTypeEnum.SUPPLEMENT.getId().equals(doctorServiceInfo.getServiceTypeId()) &&
                    BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType().equals(doctorServiceInfo.getBusinessTypeId())) {
                sers.setServiceSceneTime(null);
            }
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
     * 设置服务角标类型
     *
     * @param sortedServiceList
     */
    private void setComerMarkType(Collection<Services> sortedServiceList, List<DoctorServiceInfoClientDTO> doctorServiceInfoClientDTO,
                                  Map<String, Object> doctorService, DoctorInfoDetailClientDTO doctorDetail, QueryDoctorDetailParam queryDoctorDetailParam) {
        if (CollectionUtil.isEmpty(sortedServiceList)) {
            return;
        }
        // 角标排除场景
        Map<String, String> excludeMarkScene = new HashMap<>();
        if (Objects.nonNull(doctorService.get(DoctorDetailConstant.EXCLUDE_MARK_SCENE_KEY))) {
            List<String> sceneList = (List<String>) doctorService.get(DoctorDetailConstant.EXCLUDE_MARK_SCENE_KEY);
            for (String scene : sceneList) {
                excludeMarkScene.put(scene, scene);
            }
        }
        Map<String, String> contentMap = new HashMap<>();
        for (DoctorServiceInfoClientDTO doctorServiceInfo : doctorServiceInfoClientDTO) {
            if (!Objects.equals(doctorServiceInfo.getOnSellStatus(), DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL)) {
                continue;
            }
            String contentKey = doctorServiceInfo.getServiceTypeId() + SPLIT_STR + doctorServiceInfo.getBusinessTypeId();
            if (doctorServiceInfo.getTelephoneServiceLength() == null) {
                continue;
            }
            //排除场景
            if (excludeMarkScene.containsKey(doctorServiceInfo.getSceneCode()) || excludeMarkScene.containsKey(contentKey)) {
                continue;
            }
            String diagServiceLength = doctorServiceInfo.getTelephoneServiceLength() / 60 + "分钟";
            log.info("doctor_detail_frame_doctorDetailServiceInfo->setComerMarkType, diagServiceLength={}", diagServiceLength);
            if (contentMap.containsKey(contentKey)) {
                contentMap.put(contentKey, contentMap.get(contentKey) + "/" + diagServiceLength);
                continue;
            }
            contentMap.put(contentKey, diagServiceLength);
        }
        log.info("doctor_detail_frame_doctorDetailServiceInfo->setComerMarkType, contentMap={}", JsonUtil.toJSONString(contentMap));
        for (Services services : sortedServiceList) {
            if (!Objects.equals(services.getOnSellStatus(), DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL)) {
                continue;
            }
            if (checkOperationServiceMark(services, doctorService)) {
                setOperationServiceMark(services, doctorService);
                continue;
            }
            // 私人医生角标代码合并到统一处理角标
            if (DoctorServiceEnum.PRIVATE_DOCTOR_NEW.getServiceType().equals(services.getServiceTypeId())
                    && (DoctorServiceEnum.PRIVATE_DOCTOR_NEW.getBusinessType().equals(services.getBusinessTypeId()) ||
                    DoctorServiceEnum.PRIVATE_DOCTOR_OLD.getBusinessType().equals(services.getBusinessTypeId()))) {
                //新私人医生需要判断是否是非医
                if (DoctorServiceEnum.PRIVATE_DOCTOR_NEW.getBusinessType().equals(services.getBusinessTypeId())) {
                    //非医时服务名和描述要修改
                    Integer professionType = doctorDetail.getProfessionInfoList().get(0).getProfessionType();
                    if (professionType != 1) {
                        services.setDesc("私人定制 长期陪伴");
                        services.setServiceTypeName("会员服务");
                    }
                }
                services.setComerMarkType(6);
                //是否有进行中的私人医生服务
                Boolean havePrivateMember = isHavePrivateMember(queryDoctorDetailParam.getPin(), queryDoctorDetailParam.getDoctorId());
                log.info("doctor_detail_frame_doctorDetailServiceInfo havePrivateMember={}", havePrivateMember);
                if (havePrivateMember) {
                    services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("服务中"));
                }
            }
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
            if ((DoctorServiceEnum.SERVICE_TYPE_PHONE.getServiceType().equals(services.getServiceTypeId())
                    && DoctorServiceEnum.SERVICE_TYPE_PHONE.getBusinessType().equals(services.getBusinessTypeId()))) {
                services.setComerMarkType(2);
                // 定向问诊优惠券投放策略需求 需要把电话或者视频的最近可预约时间前置，设置doctorServiceMarkDTO
                buildPhoneVedioDoctorServiceMarkDTO(queryDoctorDetailParam,services,3);
            }
            if ((DoctorServiceEnum.SERVICE_TYPE_VIDEO.getServiceType().equals(services.getServiceTypeId())
                    && DoctorServiceEnum.SERVICE_TYPE_VIDEO.getBusinessType().equals(services.getBusinessTypeId()))) {
                services.setComerMarkType(2);
                // 定向问诊优惠券投放策略需求 需要把电话或者视频的最近可预约时间前置，设置doctorServiceMarkDTO
                buildPhoneVedioDoctorServiceMarkDTO(queryDoctorDetailParam,services,2);
            }
            log.info("doctor_detail_frame_doctorDetailServiceInfo->setDoctorServiceMarkDTO={}", JsonUtil.toJSONString(services.getDoctorServiceMarkDTO()));
            if (ServiceTypeEnum.SUPPLEMENT.getId().equals(services.getServiceTypeId())
                    && BusinessTypeEnum.SURVEY_SKU_BUSINESS_TYPE.getType().equals(services.getBusinessTypeId())) {
                services.setComerMarkType(3);
                if (services.getSurveyDoingCount() > 0) {
                    services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("进行中" + services.getSurveyDoingCount()));
                } else {
                    services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("复诊用户专享"));
                }
            }
            if (contentMap.containsKey(contentKey)) {
                services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO(contentMap.get(contentKey)));
            }
            // 便捷复诊功能开关开关
            Boolean fastServiceFlag = duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, DuccConstant.FAST_SERVICE_EXAMINE_SWITCH, true);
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

            Boolean preDiagTypeSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.PRE_DIAG_TYPE_SWITCH, true);
            if (Boolean.FALSE.equals(preDiagTypeSwitch)) {return;}
            if (DoctorServiceEnum.SERVICE_TYPE_IMAGE.getServiceType().equals(services.getServiceTypeId())
                    && DoctorServiceEnum.SERVICE_TYPE_IMAGE.getBusinessType().equals(services.getBusinessTypeId()) &&
                    SubmitOrderBusinessSceneEnum.JING_PRE_DIAG.getCode().equals(services.getSceneCode())) {

                String serviceMarkKey = getSortServiceKey(services, true);
                String markConfigStr = getMarkSceneConfigStr(doctorService, serviceMarkKey);
                if (markConfigStr != null) {
                    services.setComerMarkType(2);
                    services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO(markConfigStr));
                }
            }
            if (DoctorServiceEnum.SERVICE_TYPE_SUPPLEMENT.getServiceType().equals(services.getServiceTypeId())
                    && DoctorServiceEnum.SERVICE_TYPE_SUPPLEMENT.getBusinessType().equals(services.getBusinessTypeId())) {
                try {
                    // 查询排班新接口
                    ClientInfo  clientInfo = getClientInfo();
                    Result<List<PlusScheduleDTO>> plusScheduleDTOList = schedulePlanExportService.getSchedulePlanListByDoctorId(services.getDoctorId().toString(), services.getSkuId().toString(), clientInfo);
                    log.info("doctorDetailServiceInfo->setComerMarkType-->getSchedulePlanListByDoctorId,plusScheduleDTOList={}", JsonUtil.toJSONString(plusScheduleDTOList));
                    if(plusScheduleDTOList != null && plusScheduleDTOList.getData() != null ) {
                        // 返回给前端的最近可预约的日期
                        Date recentData=null;
                        List<PlusScheduleDTO> dataList = plusScheduleDTOList.getData();
                        if (Objects.nonNull(dataList) && CollectionUtil.isNotEmpty(dataList)) {
                            // 将医院按照排班日期升序排序
                            Comparator<PlusScheduleDTO> comparator = Comparator.comparing(PlusScheduleDTO::getTimeStart);
                            dataList.sort(comparator);
                            // 排班系统符合协和等医院id的白名单
                            String xieheHospitalIdList = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.XIEHE_HOSPITALID_WHITELIST, "");
                            Date date = new Date();
                            // 协和医院可预约的最近日期
                            Date reservationXieHeDate = null;
                            // 非协和医院可预约的最近日期
                            Date reservationDate = null;
                            // 遍历排班计划 组装返回给前端的排班数据结构
                            for (PlusScheduleDTO plusScheduleDTO : dataList) {
                                long diffStartDays = FrontDateUtil.getBetweenDayInLocalDate(date, plusScheduleDTO.getTimeStart());
                                // 近14天的
                                if(diffStartDays>14){
                                    continue;
                                }
                                if(xieheHospitalIdList.contains(plusScheduleDTO.getHospitalId().toString()) && null== reservationXieHeDate){
                                    // 可约加号时间取：14天内能正常加号的出诊时间（排除不可约/停诊/可约名额=0的情况）
                                    // 协和医院出诊时间-预约已截止：不可点击
                                    if(diffStartDays>1 && plusScheduleDTO.getRemainingAmount()>0 && plusScheduleDTO.getOpenStatus()==1){
                                        reservationXieHeDate = plusScheduleDTO.getScheduleDay();
                                    }
                                }else if(null== reservationDate){
                                    // 可约加号时间取：14天内能正常加号的出诊时间（排除不可约/停诊/可约名额=0的情况）
                                    // 非协和医院出诊时间-预约已截止：不可点击
                                    if(diffStartDays>0 && plusScheduleDTO.getRemainingAmount()>0 && plusScheduleDTO.getOpenStatus()==1){
                                        reservationDate = plusScheduleDTO.getScheduleDay();
                                    }
                                }
                            }
                            // 判断协和和普通医院哪个日期近 取到返回给前端
                            if(reservationXieHeDate!=null && reservationDate!=null){
                                if(reservationXieHeDate.before(reservationDate)){
                                    recentData = reservationXieHeDate;
                                }else{
                                    recentData = reservationDate;
                                }
                            }else if(reservationXieHeDate!=null ){
                                recentData = reservationXieHeDate;
                            }else if(reservationDate!=null ){
                                recentData = reservationDate;
                            }
                        }
                        // 转成几月几日有号返回给前端
                        if(null != recentData){
                            services.setComerMarkType(7);
                            String monthDay = convertTimeToDateMonthAndDay(recentData);
                            String markContent = monthDay+"有号";
                            log.info("doctorDetailServiceInfo->setComerMarkType-->getSchedulePlanListByOrgId,markContent={}", markContent);
                            services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO(markContent));
                        }
                    }
                } catch (Exception e) {
                    log.error("doctorDetailServiceInfo->setComerMarkType->查询加号服务排班信息异常！！");
                }
            }

            // comerMarkType为空，此时尚未设置角标，设置plus优惠(PLUS优惠)和优惠券(限时专享)角标
//            if (Objects.isNull(services.getComerMarkType()) && Objects.equals("digital", queryDoctorDetailParam.getDoctorDetailScence())) {
            if (Objects.isNull(services.getComerMarkType())) {
                // plus优惠、优惠券优惠只有数字人医生主页下的图文、电话、视频才出
                if ((DoctorServiceEnum.SERVICE_TYPE_IMAGE.getServiceType().equals(services.getServiceTypeId())
                        && DoctorServiceEnum.SERVICE_TYPE_IMAGE.getBusinessType().equals(services.getBusinessTypeId()))
                        || (DoctorServiceEnum.SERVICE_TYPE_PHONE.getServiceType().equals(services.getServiceTypeId())
                        && DoctorServiceEnum.SERVICE_TYPE_PHONE.getBusinessType().equals(services.getBusinessTypeId()))
                        || (DoctorServiceEnum.SERVICE_TYPE_VIDEO.getServiceType().equals(services.getServiceTypeId())
                        && DoctorServiceEnum.SERVICE_TYPE_VIDEO.getBusinessType().equals(services.getBusinessTypeId()))) {
                    List<FinalPriceCouponDTO> canUseCouponList = services.getCanUseCouponList();
                    if (CollectionUtil.isNotEmpty(canUseCouponList)) {
                        boolean hasPlusCoupon = false;
                        boolean hasJdCoupon = false;
                        for (FinalPriceCouponDTO couponDTO : canUseCouponList) {
                            if (Objects.equals(31, couponDTO.getCouponType())) {
                                // plus假券
                                hasPlusCoupon = true;
                            } else if (Objects.equals(10, couponDTO.getCouponType()) || Objects.equals(11, couponDTO.getCouponType())) {
                                // 京东优惠券
                                hasJdCoupon = true;
                            }
                        }
                        if (hasPlusCoupon) {
                            services.setComerMarkType(8);
                            services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("PLUS专享"));
                        } else if (hasJdCoupon) {
                            services.setComerMarkType(9);
                            services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO("限时优惠"));
                        }
                    }
                }
            }
        }
    }

    /**
     * 查询电话或者视频的最近可约时间
     * @param queryDoctorDetailParam
     * @param services
     * @param itemType
     */
    private void buildPhoneVedioDoctorServiceMarkDTO(QueryDoctorDetailParam queryDoctorDetailParam, Services services,Integer itemType) {
        try{
            // 试金石判断
            if(StringUtil.isBlank(queryDoctorDetailParam.getPin()) || null==queryDoctorDetailParam.getDoctorId()){
                return;
            }
            ScheduleClientParam param = new ScheduleClientParam();
            LocalDateTime todayZero = LocalDateTime.now().with(LocalTime.MIN);
            param.setFromDay(Date.from(todayZero.atZone(ZoneId.systemDefault()).toInstant()));
            param.setBusinessTypeId(1102); // 医生端需要传的  电话问诊业务类型  固定1102
            // 返回的时间是7天的  从选择的时间加7天 就是结束的时间
            Integer rangeDays = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.DOCTOR_PHONE_DIAG_SCHEDULE_RANGE_DAYS, 7);
            Date toDate = DateUtil.addDays(Date.from(todayZero.atZone(ZoneId.systemDefault()).toInstant()), rangeDays);
            param.setToDay(toDate);
            param.setOriginOrgId(queryDoctorDetailParam.getDoctorId().toString());
            param.setToken("ab321d");
            param.setTenantId(queryDoctorDetailParam.getTenantId());
            if (StringUtil.isBlank(queryDoctorDetailParam.getTenantId())) {
                param.setTenantId("JD8888");
            }
            // 2视频 3电话
            param.setItemType(itemType);
            param.setOriginItemId(services.getSkuId() != null ? services.getSkuId().toString() : null);
            List<ScheduleTemplateClientDTO> scheduleTemplateClientDTOS = scheduleTemplateExportClientRpc.queryNewScheduleTemplateUseful(param);
            String template = scheduleTemplateService.baseRecentlySchedule(scheduleTemplateClientDTOS,20);
            log.info("ScheduleTemplateExportClientRpcImpl->queryNewScheduleTemplateUseful->template={}", template);
            if (StringUtil.isNotBlank(template)) {
                buildDoctorServiceMark(template,services);
            }
        } catch (Exception e) {
            log.error("doctorDetailServiceInfo baseRecentlySchedule error", e);
        }
    }


    /**
     * 设置电话或者视频的最早可约时间
     * @param recentlySchedule
     * @param services
     */
    private void buildDoctorServiceMark(String recentlySchedule, Services services) {
        JSONObject jsonObject = JSONObject.parseObject(recentlySchedule);
        String scheduleDate = jsonObject.getString("scheduleDate");
        JSONObject timeRangeObject = jsonObject.getJSONObject("timeRange");
        Integer startHour = timeRangeObject.getInteger("startHour");
        Integer startMinute = timeRangeObject.getInteger("startMinute");
        // 使用 String.format 格式化数字，使其成为两位数
        String formattedHour = String.format("%02d", startHour);
        String formattedMinute = String.format("%02d", startMinute);
        String scheduleDateTime = scheduleDate+" "+formattedHour+":"+formattedMinute+":00";
        // 获取最近排班时间
        LocalDateTime localDateTime = TimeUtil.stringTolocalDateTime(scheduleDateTime);
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();
        // 获取明天0点的时间
        LocalDateTime tomorrow = now.plusDays(1).with(LocalTime.MIN);
        // 计算距离明天0点还剩下的时间
        Duration durationToday = Duration.between(now, tomorrow);
        // 计算当前时间距明天0点还剩下的分钟数
        long minutesToday = durationToday.toMinutes();
        log.info("doctorDetailServiceInfo->setDoctorServiceMarkDTO->查询电话或者视频的最近可预约时间minutesToday={}",minutesToday);
        // 计算当前时间距后天0点还剩下的分钟数
        LocalDateTime tomorrow2 = now.plusDays(2).with(LocalTime.MIN);
        Duration durationToday2 = Duration.between(now, tomorrow2);
        long minutesToday2 = durationToday2.toMinutes();
        log.info("doctorDetailServiceInfo->setDoctorServiceMarkDTO->查询电话或者视频的最近可预约时间minutesToday2={}",minutesToday2);
        // 计算当前时间距最近排班时间的分钟数
        Duration duration = Duration.between(now, localDateTime);
        long minutes = duration.toMinutes();
        long hoursDifference = duration.toHours();
        log.info("doctorDetailServiceInfo->setDoctorServiceMarkDTO->查询电话或者视频的最近可预约时间hoursDifference={},minutes={}",hoursDifference,minutes);
        // 比较当前时间距离最近排班时间是否超过12小时
        log.info("doctorDetailServiceInfo->setDoctorServiceMarkDTO->查询电话或者视频的最近可预约时间localDateTime={}",localDateTime);
        // 当可预约时间距离当前时间在60分钟及以内时，展示文案为：{A}分钟内可约
        if(minutes<=60 && minutes>0){
            int recentMinutes = (int) (Math.ceil(minutes / 10.0) * 10);
            services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO( recentMinutes+"分钟内可约"));
        } else if(minutes>60 && minutes<minutesToday ){
            // 当可预约时间距离当前时间在当天60分钟以上&是今天的时候，展示文案为：最早可约17:00
            services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO( "最早可约"+formattedHour+":"+formattedMinute));
        } else if(minutes>=minutesToday && minutes<minutesToday2 ){
            // 当可预约时间距离当前时间在第二天时，展示文案为：最早可约明天
            services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO( "最早可约明天"));
        } else if(minutes>=minutesToday2){
            // 当可预约时间距离当前时间在第三天及以上时，展示文案为：最早可约星期几
            DayOfWeek dayOfWeek = localDateTime.getDayOfWeek();
            services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO( "最早可约"+dayOfWeek.getDisplayName(TextStyle.FULL, java.util.Locale.CHINA)));
        }
    }

    /**
     * @return 客户端数据
     */
    private ClientInfo getClientInfo() {
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setBusinessTypeId(1102);
        clientInfo.setToken("ab321d");
        return clientInfo;
    }
    /**
     * 是否有进行中的私人医生服务
     *
     * @param userPin
     * @param doctorId
     * @return
     */
    private Boolean isHavePrivateMember(String userPin, Long doctorId) {
        /**
         * 判断医患pin之间是否有进行中的私人医生服务：
         * 1、有私人医生服务
         * 2、私人医生服务过期
         * 3、私人医生服务上的患者是否删除
         */

        MemberInfoQueryDTO memberInfoQueryDTO = new MemberInfoQueryDTO();
        memberInfoQueryDTO.setPatientPin(userPin);
        memberInfoQueryDTO.setDoctorId(doctorId);
        memberInfoQueryDTO.setQueryType(3);
        List memberTypeList = new ArrayList<Integer>();
        memberTypeList.add(2);
        memberTypeList.add(4);
        memberInfoQueryDTO.setMemberTypeList(memberTypeList);

        MemberInfoExportRpc memberInfoExportRpc = SpringContextHolder.getBean("memberInfoExportRpcImpl");
        List<MemberInfoDTO> memberInfoDTOS = memberInfoExportRpc.queryMultiDimensionByCondition(memberInfoQueryDTO);
        if (CollectionUtil.isEmpty(memberInfoDTOS)) {
            return false;
        }

        List<PatientBaseInfoDTO> patientInfoList = patientInfoQueryExportServiceRpc.queryPatientInfoList(userPin);
        log.info("DoctorDetailServiceInfoImpl->isHavePrivateMember, patientInfoList:{}", JsonUtil.toJSONString(patientInfoList));
        if (CollectionUtil.isEmpty(patientInfoList)) {
            return false;
        }
        Map<Long, PatientBaseInfoDTO> patientMap = patientInfoList.stream()
                .collect(Collectors.toMap(PatientBaseInfoDTO::getPatientId, patient -> patient));
        Date nowDate = new Date();
        List<MemberInfoDTO> memberList = memberInfoDTOS.stream().filter(memberInfoDTO -> {
            Date memberStartTime = memberInfoDTO.getMemberStartTime();
            Date memberEndTime = memberInfoDTO.getMemberEndTime();
            boolean memberEndTimeBeforeNowDate = TimeUtil.isTimeBetweenAppointTime(nowDate, memberStartTime, memberEndTime);
            // 老私人医生
            if (Objects.equals(memberInfoDTO.getMemberType(), 2)) {
                return memberEndTimeBeforeNowDate && memberInfoDTO.getStatus() == 1;
            } else {
                return memberEndTimeBeforeNowDate && memberInfoDTO.getStatus() == 1 && patientMap.containsKey(memberInfoDTO.getPatientId());
            }
        }).sorted(Comparator.comparing(MemberInfoDTO::getMemberEndTime)).collect(Collectors.toList());

        return CollectionUtil.isNotEmpty(memberList);
    }

    private boolean checkOperationServiceMark(Services services, Map<String, Object> doctorService) {
        if (Objects.nonNull(doctorService.get(DoctorDetailConstant.OPERATION_SERVICE_MARKKEY))) {
            Map<String, Object> stringObjectMap = (Map<String, Object>) doctorService.get(DoctorDetailConstant.OPERATION_SERVICE_MARKKEY);
            String doctorIdServiceKey = getDoctorIdServiceKey(services);
            if (stringObjectMap.containsKey(doctorIdServiceKey)) {
                return true;
            }
        }
        return false;
    }

    private String getDoctorIdServiceKey(Services services) {
        String sortServiceKey = getSortServiceKey(services, false);
        String key = services.getDoctorId() + SPLIT_STR + sortServiceKey;
        return key;
    }

    private void setOperationServiceMark(Services services, Map<String, Object> doctorService) {
        if (checkOperationServiceMark(services, doctorService)) {
            Map<String, Object> stringObjectMap = (Map<String, Object>) doctorService.get(DoctorDetailConstant.OPERATION_SERVICE_MARKKEY);
            Object o = stringObjectMap.get(getDoctorIdServiceKey(services));
            if (Objects.isNull(o)) {
                return;
            }
            JSONObject jsonObject = JsonUtil.parseObject(JsonUtil.toJSONString(o));
            if (Objects.isNull(jsonObject)) {
                return;
            }
            services.setComerMarkType(jsonObject.getInteger("comerMarkType"));
            services.setDoctorServiceMarkDTO(new DoctorServiceMarkDTO(jsonObject.getString("markContent")));
        }
    }

    /**
     * 获取排序服务key
     *
     * @param services  服务信息
     * @param needScene 是否需要场景值
     * @return
     */
    private String getSortServiceKey(Services services, boolean needScene) {
        Integer serviceTypeId = services.getServiceTypeId();
        Integer businessTypeId = services.getBusinessTypeId();
        if (serviceTypeId == null || businessTypeId == null) {
            log.info("doctor_detail_frame_doctorDetailServiceInfo->getSortServiceKey->serviceTypeId  or businessTypeId is null");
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
        log.info("doctor_detail_frame_doctorDetailServiceInfo->getMarkSceneConfigStr->markConfigServiceMap={}", JSON.toJSONString(markConfigServiceMap));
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
     * 获取最低价
     *
     * @param serviceInfoList 服务集合
     */
    private void getServiceLowPrice(List<DoctorServiceInfoClientDTO> serviceInfoList, DoctorDetailConfigDTO doctorDetailResponse) {
        //最低价sku
        Long lowestSku = DoctorDetailConstant.DEFALT_LOWEST_SKU;
        try {
            //服务判空处理
            if (Objects.nonNull(serviceInfoList)) {
                lowestSku = serviceInfoList.stream().filter(service -> Objects.nonNull(service)
                                && DoctorDetailConstant.DOCTOR_SERVICE_ON_SELL.equals(service.getOnSellStatus())
                                && SearchBuriedPointUtil.containsService(service.getServiceTypeId(), service.getBusinessTypeId(), service.getSceneCode()))
                        .min(Comparator.comparing(DoctorServiceInfoClientDTO::getJdPrice))
                        .map(DoctorServiceInfoClientDTO::getSkuId).orElse(DoctorDetailConstant.DEFALT_LOWEST_SKU);
            }
        } catch (Exception e) {
            log.error("doctor_detail_frame_serviceListNew getLowest error", e);
        }
        log.info("doctor_detail_frame_doctorDetailServiceInfo->查询获取的最低价sku为={}", JSON.toJSONString(lowestSku));
        doctorDetailResponse.setLowestSku(lowestSku);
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
            log.error("doctor_detail_frame_doctorDetailServiceInfo->医生主页服务配置展示服务配置为空！！！");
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
                boolean switchFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_ACTIVITY_NOT_ZERO_SWITCH, false);
                if (switchFlag) {
                    serviceConfig.setUseVolunteerActiveDiagTime(!Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.DOCTOR_DETAIL_USE_ACTIVITY_DIAG_TIME_CONFIG)) && (Boolean) serviceInfoMap.get(DoctorDetailConstant.DOCTOR_DETAIL_USE_ACTIVITY_DIAG_TIME_CONFIG));
                }
                serviceConfig.setGetMainDataServiceTime(!Objects.isNull(serviceInfoMap.get(DoctorDetailConstant.GET_MAIN_DATA_SERVICE_TIME)) && (Boolean) serviceInfoMap.get(DoctorDetailConstant.GET_MAIN_DATA_SERVICE_TIME));
                doctorServiceInfoMap.put(serviceItem.getKey(), serviceConfig);
            }
        }
        log.info("doctor_detail_frame_doctorDetailServiceInfo->将医生主页服务配置转换结果如下={}", JSON.toJSONString(doctorServiceInfoMap));
        return doctorServiceInfoMap;
    }

    /**
     * 同价sku处理
     *
     * @param highOrderPrivateServices
     * @return
     */
    private List<Services> sameLowestPriceServiceHandle(List<Services> highOrderPrivateServices) {
        if (CollectionUtil.isNotEmpty(highOrderPrivateServices)) {
            BigDecimal lowestPrice = new BigDecimal(highOrderPrivateServices.get(0).getCurrentPrice());
            List<Services> lowestPriceService = new ArrayList<>(Arrays.asList(highOrderPrivateServices.get(0)));
            for (int i = 1; i < highOrderPrivateServices.size(); i++) {
                Services currentService = highOrderPrivateServices.get(i);
                BigDecimal currentServicePrice = new BigDecimal(currentService.getCurrentPrice());
                if (lowestPrice.compareTo(currentServicePrice) > 0) {
                    lowestPrice = currentServicePrice;
                    lowestPriceService = new ArrayList<>(Arrays.asList(currentService));
                    continue;
                }
                if (lowestPrice.compareTo(currentServicePrice) == 0) {
                    lowestPriceService.add(currentService);
                }
            }
            //多个最低价处理（取同价中月份最小的）
            if (lowestPriceService.size() > 1) {
                Services lowestMonthsService = lowestPriceService.get(0);
                for (int i = 1; i < lowestPriceService.size(); i++) {
                    if (lowestMonthsService.getServiceSceneTime() != null
                            && lowestPriceService.get(i).getServiceSceneTime() != null) {
                        Integer lowestMonths = Integer.valueOf(lowestMonthsService.getServiceSceneTime().replace("月", ""));
                        Integer currentMonths = Integer.valueOf(lowestPriceService.get(i).getServiceSceneTime().replace("月", ""));
                        if (lowestMonths.compareTo(currentMonths) > 0) {
                            lowestMonthsService = lowestPriceService.get(i);
                        }
                    }
                }
                highOrderPrivateServices = new ArrayList<>(Arrays.asList(lowestMonthsService));
            } else {
                highOrderPrivateServices = lowestPriceService;
            }
        }
        return highOrderPrivateServices;
    }

    private boolean processDoctorTeamService(List<DoctorServiceInfoClientDTO> serviceInfoList, DoctorInfoDetailClientDTO doctorInfoDetail) {
        log.info("doctor_detail_frame_doctorDetailServiceInfo->processDoctorTeamService->serviceInfoList={}", JsonUtil.toJSONString(serviceInfoList));

        //医生只有一个自己创建的专家团队标示
        Boolean oneOwnerFlag = false;
        if (CollectionUtil.isNotEmpty(serviceInfoList)) {

            for (Iterator<DoctorServiceInfoClientDTO> it = serviceInfoList.iterator(); it.hasNext(); ) {
                DoctorServiceInfoClientDTO element = it.next();
                // 所有团队服务都移除掉，不再使用医生信息中的团队服务，而是专门调用rpc接口查询团队服务
                if (Objects.equals(NumberUtil.INTEGER_ONE, element.getServiceTypeId()) && Objects.equals(Integer.valueOf(13), element.getBusinessTypeId())) {
                    it.remove();
                }
            }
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
                // 0代表页面上可以露出看的团队，这个字段的含义是指派，医生团队分大小团队，isAssigned==1的是小团队，小团队不能被用户看到，用户只能下单到大团队，医生再指派到小团队
                param.setIsAssigned(0);
                Pagination<NethpTeamDTO> pagination = NethpTeamQueryClientRpc.getDoctorPageList(param);

                if (Objects.nonNull(pagination) && CollectionUtil.isNotEmpty(pagination.getData())
                        && Objects.nonNull(pagination.getData().get(0)) && Objects.nonNull(pagination.getData().get(0).getNethpTeamInfoDTO())
                        && Objects.nonNull(pagination.getData().get(0).getNethpTeamInfoDTO().getSkuPrice())) {
                    nethpTeamInfoDTO = pagination.getData().get(0).getNethpTeamInfoDTO();
                    joinTeamMinPrice = pagination.getData().get(0).getNethpTeamInfoDTO().getSkuPrice();
                    DoctorServiceInfoClientDTO joinTeamService = this.createJoinTeamService(joinTeamMinPrice, nethpTeamInfoDTO.getSkuId());
                    serviceInfoList.add(joinTeamService);
                    oneOwnerFlag = pagination.getData().size() == 1;
                }
            }
        } catch (Exception e) {
            log.error("doctor_detail_frame_doctorDetailServiceInfo->processDoctorTeamService->error", e);
        }

        return oneOwnerFlag;
    }

    /**
     * 创建加入的专家团队服务
     *
     * @param joinTeamMinPrice 加入的专家团队最低价
     * @param skuId            skuid信息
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
     * @param needScene         是否需要场景拼接
     * @return 服务key
     */
    private String getServiceKey(DoctorServiceInfoClientDTO doctorServiceInfo, boolean needScene) {
        Integer serviceTypeId = doctorServiceInfo.getServiceTypeId();
        Integer businessTypeId = doctorServiceInfo.getBusinessTypeId();
        if (serviceTypeId == null || businessTypeId == null) {
            log.info("doctor_detail_frame_doctorDetailServiceInfo->getServiceKey->serviceTypeId or businessTypeId is null");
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
     * 价格四舍五入，并去掉小数点
     *
     * @param price 价格
     * @return 处理后价格
     */
    private String processPrice(BigDecimal price) {
        if (price == null) {
            return "0";
        }
        if (price.equals(BigDecimal.ZERO)) {
            return "0";
        }
        if (new BigDecimal(price.intValue()).compareTo(price) == 0) {
            //是整数
            return price.setScale(0, BigDecimal.ROUND_HALF_UP).toString();
        } else {
            //包含小数
            return price.setScale(2, BigDecimal.ROUND_HALF_UP).toString();
        }
    }

    /**
     * 医生详情，设置医生义诊活动信息
     */
    private void setDoctorDetailActivityInfo(Long doctorId, Services service, Map<String, ActivitySkuDTO> activityMap, DoctorServiceInfoConfig doctorServiceConfig) {
        //从map中获取医生SKU对应的活动信息
        log.info("doctor_detail_frame_doctorDetailServiceInfo->setDoctorDetailActivityInfo->doctorId={}, skuId={}", doctorId, service.getSkuId());
        ActivitySkuDTO activitySku = activityMap.get(doctorId + "-" + service.getSkuId());
        log.info("doctor_detail_frame_doctorDetailServiceInfo->setDoctorDetailActivityInfo->activitySku={}, service={}", JsonUtil.toJSONString(activitySku), JsonUtil.toJSONString(service));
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
                    log.info("doctor_detail_frame_doctorDetailServiceInfo->setDoctorDetailActivityInfo->runtimes={}", activitySku.getRoundTimes());
                    Integer runtimes = Objects.isNull(activitySku.getRoundTimes()) ? 5 : activitySku.getRoundTimes();

                    String volunteerActiveName = doctorServiceConfig.getVolunteerActiveName();
                    log.info("doctor_detail_frame_doctorDetailServiceInfo->setDoctorDetailActivityInfo->volunteerActiveName={}", volunteerActiveName);
                    if (StringUtil.isNotBlank(volunteerActiveName)) {
                        service.setServiceTypeName(volunteerActiveName.replace("{runtimes}", runtimes + ""));
                    } else {
                        service.setServiceTypeName("图文" + runtimes + "轮次");
                    }
                    String volunteerActiveDesc = doctorServiceConfig.getVolunteerActiveDesc();
                    log.info("doctor_detail_frame_doctorDetailServiceInfo->setDoctorDetailActivityInfo->volunteerActiveDesc={}", volunteerActiveDesc);
                    if (StringUtil.isNotBlank(volunteerActiveDesc)) {
                        String replace = volunteerActiveDesc.replace("{runtimes}", runtimes + "");
                        log.info("doctor_detail_frame_doctorDetailServiceInfo->setDoctorDetailActivityInfo->replace={}", replace);
                        log.info("doctor_detail_frame_doctorDetailServiceInfo->setDoctorDetailActivityInfo->desc={}", doctorServiceConfig.getDesc());
                        doctorServiceConfig.setDesc(replace);
                        service.setDesc(replace);
                        log.info("doctor_detail_frame_doctorDetailServiceInfo->setDoctorDetailActivityInfo->after desc={}", doctorServiceConfig.getDesc());
                    }
                    if (StringUtil.isNotBlank(doctorServiceConfig.getExtDesc())) {
                        String replace1 = doctorServiceConfig.getExtDesc().replace("{runtimes}", runtimes + "");
                        service.setExtDesc(replace1);
                    }
                    //义诊的问诊时长使用义诊活动配置的时长
                    boolean switchFlag = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.GET_DOCTOR_ACTIVITY_NOT_ZERO_SWITCH, false);
                    if (switchFlag) {
                        Boolean volunteerActiveDiagTimeFlag = doctorServiceConfig.getUseVolunteerActiveDiagTime();
                        Long diagTime = activitySku.getDiagTime();
                        log.info("doctor_detail_frame_doctorDetailServiceInfo-volunteerActiveDiagTime,diagTime={},volunteerActiveDiagTimeFlag={}", diagTime, volunteerActiveDiagTimeFlag);
                        if (Objects.equals(Boolean.TRUE, volunteerActiveDiagTimeFlag)) {
                            service.setVolunteerActiveDiagTime(null == diagTime ? null : diagTime.intValue());
                        }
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
     * 设置慢病服务包 云影像时屏蔽不执行
     *
     * @param docId                  医生id
     * @param queryDoctorDetailParam 接口入参-服务包上线渠道
     * @param serviceMap             医生服务map
     * @param duccDoctorService      医生服务配置信息
     */
    public void setServicePackage(DoctorInfoDetailClientDTO doctorDetail, Long docId, QueryDoctorDetailParam queryDoctorDetailParam, Map<String, Services> serviceMap, Map<String, DoctorServiceInfoConfig> duccDoctorService) {
        boolean queryPackageSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.QUERY_SERVICE_PACKAGE_SWITCH, false);
        if (!queryPackageSwitch) {
            return;
        }
        // 屏蔽场景 云影像时屏蔽
        if (this.judgingCloudVideo(queryDoctorDetailParam)) {
            return;
        }
        List<ServicePackageClientDTO> servicePackageClientDTOS = doctorServicePackageRpc.queryServicePackageListByDocIdAndChannel(docId, queryDoctorDetailParam.getOnLineChannelName());
        if (CollectionUtil.isEmpty(servicePackageClientDTOS)) {
            log.info("doctor_detail_frame_doctorDetailServiceInfo->setServicePackage->servicePackageClientDTOS is empty");
            return;
        }
        DoctorServiceInfoConfig doctorServiceInfoConfig = duccDoctorService.get(SERVICE_PACKAGE);
        //获取最低价格服务包，用于医生主页展示
        ServicePackageClientDTO servicePackage = servicePackageClientDTOS.stream().min(Comparator.comparing(ServicePackageClientDTO::getServicePackagePrice)).get();

        Services services = covertServicePackageToService(servicePackage, doctorServiceInfoConfig);

        // 重设服务名称
        Boolean reSetDoctorServiceTitleSwitch = duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, DuccConstant.RE_SET_DOCTOR_SERVICE_TITLE_SWITCH, false);
        if (reSetDoctorServiceTitleSwitch) {
            this.resetServiceTitle(services, doctorDetail.getProfessionInfoList());
        }

        serviceMap.put(SERVICE_PACKAGE, services);
    }


    /**
     * 重设服务名称
     *
     * @param services
     * @param professionInfoList 职业列表
     */
    private void resetServiceTitle(Services services, List<ProfessionInfoClientDTO> professionInfoList) {
        if (CollectionUtil.isEmpty(professionInfoList)) {
            return;
        }
        Integer professionType = professionInfoList.get(0).getProfessionType();
        log.info("DoctorDetailServiceInfoImpl resetServiceTitle professionType={}", professionType);

        //心理咨询师-6    心理治疗师=17
        if (professionType != null && (professionType == 6 || professionType == 17)) {
            services.setServiceTypeName("咨询套餐");
            services.setDesc("定制化咨询方案");
            log.info("DoctorDetailServiceInfoImpl resetServiceTitle service={}", JsonUtil.toJSONString(services));
        }
    }

    /**
     * 服务包对象转换为服务对象
     *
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
            services.setExtDesc(doctorServiceInfoConfig.getExtDesc());
        }
        services.setServiceName(servicePackage.getServicePackageName());
        services.setSkuId(servicePackage.getServicePackageSku());
        services.setDoctorServiceType(DoctorServiceTypeEnum.HEALTH_MANAGE_PACKAGE.getType());
        return services;
    }

    /**
     * 获取排序后的值
     * 科室排序规则 > 默认排序规则 > 自然排序规则
     *
     * @param doctorDetail
     * @param doctorServiceConfig    服务配置
     * @param serviceMap             医生服务数据
     * @param queryDoctorDetailParam 接口入参
     * @return 排序结果
     */
    private Collection<Services> getSortedServiceVal(List<DoctorServiceInfoClientDTO> serviceInfoList, DoctorInfoDetailClientDTO doctorDetail, Map<String, Object> doctorServiceConfig, Map<String, Services> serviceMap, QueryDoctorDetailParam queryDoctorDetailParam) {
        Map<String, Object> param = new HashMap<>();
        param.put("initialServiceInfoList", serviceInfoList);
        param.put("doctorServiceConfig", doctorServiceConfig);
        param.put("doctorDetail", doctorDetail);
        param.put("serviceMap", serviceMap);
        param.put("queryDoctorDetailParam", queryDoctorDetailParam);
        LinkedList<Services> result = new LinkedList<>();
        Object res = vegaService.executeScript("FrontFassDoctorDetailServiceSortedScript", param);
        if (Objects.nonNull(res)) {
            Map<String, Object> resMap = (Map<String, Object>) res;
            result = (LinkedList<Services>) resMap.get("result");
        }
        return result;
    }

    /**
     * plus v2.0实验
     * @param userPin
     * @return
     */
    private PageTouchstoneResult grayOfPlusV2(String userPin){
        //开始灰度
        PageABTestDTO dto=new PageABTestDTO();
        dto.setPageName("plusv2");
        dto.setPin(userPin==null? GrayscaleConstants.DEFAULT_NULL_PIN:userPin);
        dto.setBoolDefaultValue(true);
        PageTouchstoneResult grayResult = grayscaleService.pageTouchstone(dto);
        log.info("DoctorDetailServiceInfoImpl.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }

    /**
     * 获取问诊单场景值
     * @param serviceType
     * @param businessType
     * @param sceneCode
     * @param tenantId
     * @param businessSource
     * @param isYiZhen
     * @return
     */
    private Integer getBusinessScene(Integer serviceType, Integer businessType, String sceneCode, String tenantId, String businessSource, Boolean isYiZhen) {
        Map<String, Object> param = new HashMap<>();
        param.put("serviceType", serviceType);
        param.put("businessType", businessType);
        param.put("sceneCode", sceneCode);
        param.put("tenantId", tenantId);
        param.put("businessSource", businessSource);
        param.put("isYiZhen", isYiZhen);
        Integer businessScene = (Integer) vegaService.executeScript("SkuAndBusinessSceneScript", param);
        return businessScene;
    }
}

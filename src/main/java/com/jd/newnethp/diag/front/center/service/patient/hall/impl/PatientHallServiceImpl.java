package com.jd.newnethp.diag.front.center.service.patient.hall.impl;

import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DepartmentStoreNumDto;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorStoreDto;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DepartmentStoreParam;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DoctorStoreParam;
import com.jd.nethp.log.core.utils.ObjectUtils;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.nethp.model.center.export.domain.ReservationInfoDto;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.GrayscaleConstants;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallAppointStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallOnlineStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallStoreTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FinalPriceCouponResultDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDepartmentParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDoctorParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.NethpAICenterRpc;
import com.jd.newnethp.diag.front.center.service.patient.doctor.DoctorActiveService;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallDoctorScheduleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallService;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.patient.order.UserOrderRelation;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorStoreExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userfront.FinalPriceExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.FinalPriceCouponDtoConvertor;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.depart.query.TenantLineDepartQuery;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelParam;
import com.jdh.user.front.jsf.export.dto.price.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 门诊大厅服务实现
 * PRD文档：https://cf.jd.com/pages/viewpage.action?pageId=777023261
 * 接口文档：https://cf.jd.com/pages/viewpage.action?pageId=827737895
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/6 11:18 上午
 */
@Slf4j
@Service
public class PatientHallServiceImpl implements PatientHallService {

    /**
     * 视频电话医生推荐场景值
     */
    private static final String SCENE_CODE = "outPatientHall";

    /**
     * 视频电话医生推荐场景值2
     */
    private static final String SCENE_CODE_2 = "ophVideoTab";


    /**
     * 特殊科室id 表示全部
     */
    private static final String SPECIAL_DEPART_ID = "-99";

    /**
     * 医生服务请求token
     */
    @Value("${com.jdh.nethp.doctor.base.client.service.doctor.DoctorInfoSearchExportClient.token}")
    private String doctorInfoToken;

    /**
     * AI服务RPC接口
     */
    @Autowired
    private NethpAICenterRpc nethpAiCenterRpc;

    /**
     * 主数据医生RPC接口
     */
    @Autowired
    private DoctorSearchRpc doctorSearchRpc;

    /**
     * 医生号源RPC接口
     */
    @Autowired
    private DoctorStoreExportServiceRpc doctorStoreExportRpc;

    @Autowired
    private DepartmentRpc departmentRpc;

    /**
     * ducc工具类
     */
    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private JimRedisService jimRedisService;

    @Autowired
    private OrderServiceRpc orderServiceRpc;

    @Autowired
    private GrayscaleService grayscaleService;

    private static final String MESSAGE_TEMPLATE = "%d分钟前%s**预约了%s专家线上门诊";

    /**
     * 门诊大厅排班服务
     */
    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;
    /**
     * 门诊大厅服务
     */
    @Autowired
    private PatientHallService patientHallService;
    /**
     * 门诊大厅医生排班服务
     */
    @Autowired
    private PatientHallDoctorScheduleService patientHallDoctorScheduleService;

    @Value("${spring.profiles.active}")
    private String env;

    @Autowired
    private UserOrderRelation userOrderRelation;

    @Autowired
    private DoctorEvaluationRemoteService doctorEvaluationRemoteService;

    @Autowired
    private DoctorActiveService doctorActiveService;
    @Autowired
    private FinalPriceExportRpc finalPriceExportRpc;

    /**
     * 查询科室列表
     *
     * @param hallDepartmentParam 入参
     * @return 科室列表
     */
    @Override
    public List<HallDepartmentDTO> queryDepartmentList(HallDepartmentParam hallDepartmentParam) {
        log.info("queryDepartmentList begin,the param is:{}", JsonUtil.toJSONString(hallDepartmentParam));
        // 从医生端查询某日科室信息,默认当天
        ClientInfo clientInfo = PatientHallAssembler.buildClientInfo(doctorInfoToken);
        DepartmentStoreParam departmentStoreParam = PatientHallAssembler.buildDepartmentStoreParam(hallDepartmentParam);
        List<DepartmentStoreNumDto> departmentStoreNumDTOS = doctorStoreExportRpc.listDepartmentStoreNum(departmentStoreParam, clientInfo);
        // 从ducc获取科室排序配置
        String departmentSortConfig = this.getHallDoctorConfig(DuccConstant.PATIENT_HALL_DEPARTMENT_SORT);
        List<PatientHallBO.SortBO> sortBoList = JsonUtil.parseArray(departmentSortConfig, PatientHallBO.SortBO.class);
        //获取主数据科室信息
        TenantLineDepartQuery departQuery=new TenantLineDepartQuery();
        departQuery.setTenantCode(PatientHallAssembler.TEND_ID);
        List<TenantLineDepartClientDTO> departClientDTOList=departmentRpc.queryTenantLineDepartsByQueryWithoutError(departQuery);
        //获取用户最近下单科室
        Long userRecentDeptId=userOrderRelation.getRecentFirstDeptId(hallDepartmentParam.getUserPin());
        // 参数转换
        List<HallDepartmentDTO> departmentDTOS = PatientHallAssembler.convertHallDepartmentDTOS(departmentStoreNumDTOS, sortBoList,departClientDTOList,userRecentDeptId);
        //如果上线 用户没走白名单或者没满足切量，需要过滤掉-99的code防止报错
        if(!grayscaleService.simpleGrayscale(GrayscaleConstants.PATIENT_HALL_SWITCH_V3,StringUtil.isEmpty(hallDepartmentParam.getUserPin())?GrayscaleConstants.DEFAULT_NULL_PIN:hallDepartmentParam.getUserPin(),false)){
            departmentDTOS=departmentDTOS.stream().filter(item->{return !Long.valueOf(-99L).equals(item.getDepartmentId());}).collect(Collectors.toList());
        }
        // 排序规则: 优先根据医生端计算的科室号源数量进行排序,其次根据业务侧提供默认优先级进行排序
        departmentDTOS.sort(Comparator.comparing(HallDepartmentDTO::getFirstSortNo).thenComparing(HallDepartmentDTO::getReservationNum, Comparator.reverseOrder())
                .thenComparing(HallDepartmentDTO::getSortNo));
        log.info("queryDepartmentList end,the result is:{}", JsonUtil.toJSONString(departmentDTOS));
        return departmentDTOS;
    }

    /**
     * 查询预约信息列表
     *
     * @param hallDepartmentParam 入参
     * @return 预约信息列表
     */
    @Override
    public List<HallDoctorStoreDTO> queryReservationList(HallDepartmentParam hallDepartmentParam) {
        log.info("queryReservationList begin,the param is:{}", JsonUtil.toJSONString(hallDepartmentParam));
        // 请求可预约信息
        List<String> dateList = PatientHallAssembler.buildReservationDateParam();
        List<ReservationInfoDto> reservationInfoDTOS =
                nethpAiCenterRpc.reservationInformation(hallDepartmentParam.getDepartmentId(), dateList);
        boolean addDefault=duccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM,DuccConstant.PATIENT_HALL_PERID_ALL,false);
        // 可预约信息转换
        List<HallDoctorStoreDTO> hallDoctorStoreDTOS = PatientHallAssembler.convertHallReservationDTOS(reservationInfoDTOS,addDefault);
        log.info("queryReservationList end,the result is:{}", JsonUtil.toJSONString(hallDoctorStoreDTOS));
        return hallDoctorStoreDTOS;
    }

    /**
     * 查询推荐医生信息列表
     *
     * @param hallDepartmentParam 入参
     * @return 医生列表
     */
    @Override
    public List<HallDoctorDTO> queryDoctorList(HallDepartmentParam hallDepartmentParam) {
        log.info("queryDoctorList begin,the param is:{}", JsonUtil.toJSONString(hallDepartmentParam));
        // 获取ducc配置的推荐医生数量
        String recommendCount = this.getHallDoctorConfig(DuccConstant.PATIENT_HALL_RECOMMEND_DOCTOR_COUNT);
        Long orderDepartId = null;
        //如果不是特殊值 则不传下单科室id
        String sceneCode = SCENE_CODE;
        if (SPECIAL_DEPART_ID.equals(hallDepartmentParam.getDepartmentId())){
            sceneCode = SCENE_CODE_2;
            // 获取用户最近一次下单的科室id
            orderDepartId = userOrderRelation.getRecentFirstDeptId(hallDepartmentParam.getUserPin());

        }
        // 从AI侧查询推荐医生信息
        Map<String, Object> paramMap = PatientHallAssembler.buildRecommendRankParam(hallDepartmentParam, recommendCount, sceneCode, orderDepartId);
        List<DoctorRecommendRankDTO> doctorRecommendRankDTOS = nethpAiCenterRpc.doctorRecommend(sceneCode, paramMap);
        // 根据AI返回结果初始化推荐医生数据
        List<HallDoctorDTO> initDoctorDTOS = PatientHallAssembler.initDoctorDTOS(doctorRecommendRankDTOS);
        log.info("queryDoctorList initDoctorDTOS result:{}", JsonUtil.toJSONString(initDoctorDTOS));
        // 没有推荐的医生数据
        if (CollectionUtil.isEmpty(initDoctorDTOS)){
            return new ArrayList<>(0);
        }

        // 从主数据查询医生信息
        List<Long> doctorIds = initDoctorDTOS.stream().map(HallDoctorDTO::getDoctorId).collect(Collectors.toList());
        List<DoctorInfoClientDTO> doctorClientDTOS = doctorSearchRpc.queryDoctorInfoByIdList(doctorIds, PatientHallAssembler.TEND_ID);

        // 从ducc获取医生服务配置
        String doctorServiceConfig = this.getHallDoctorConfig(DuccConstant.PATIENT_HALL_DOCTOR_SERVICE);
        List<PatientHallBO.ServiceBO> doctorServiceBoList = JsonUtil.parseArray(doctorServiceConfig, PatientHallBO.ServiceBO.class);

        //查询疾病标签
        List<DoctorDiseaseLabelParam> doctorDiseaseLabelParams = doctorIds.stream().map(docId-> {
            DoctorDiseaseLabelParam doctorDiseaseLabelParam = new DoctorDiseaseLabelParam();
            doctorDiseaseLabelParam.setDoctorId(docId);
            doctorDiseaseLabelParam.setTenantId(PatientHallAssembler.TEND_ID);
            return doctorDiseaseLabelParam;
        } ).collect(Collectors.toList());
        Map<Long, DoctorDiseaseLabelClientDTO> doctorDiseaseLabelMap = doctorEvaluationRemoteService.queryDoctorDiseaseLabelMap(doctorDiseaseLabelParams);

        //专家在线配置信息
        Map<String, Object> configInfo = JsonUtil.parseObject(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.EXPERTS_ONLINE_CONFIG, "{}"), Map.class);
        //查询医生在线状态
        Map<Long, Boolean> onlineStatus = doctorActiveService.queryOnlineStatus(doctorClientDTOS);
        // 根据主数据返回转换医生信息明细,并按服务类型排序: 电话-视频
        List<HallDoctorDTO> hallDoctorDTOS = PatientHallAssembler.convertDoctorDTOS(configInfo, onlineStatus, initDoctorDTOS, doctorClientDTOS, doctorServiceBoList,doctorDiseaseLabelMap);
        // TODO 按照标签排序
        // hallDoctorDTOS.sort();
        log.info("queryDoctorList end,the result is:{}", JsonUtil.toJSONString(hallDoctorDTOS));
        return hallDoctorDTOS;
    }

    /**
     * 查询医生电话及视频问诊服务
     *
     * @param hallDoctorParam 入参
     * @return 问诊服务列表
     */
    @Override
    public List<DoctorPhoneDiagDTO> queryDoctorServiceList(HallDoctorParam hallDoctorParam) {
        log.info("queryDoctorServiceList begin,the param is:{}", JsonUtil.toJSONString(hallDoctorParam));
        DoctorServiceQueryClientParam clientParam = PatientHallAssembler.buildDoctorServiceParam(hallDoctorParam);
        List<DoctorOpenServiceClientDTO> doctorOpenServiceList =
                doctorSearchRpc.queryDoctorServiceByDocId(clientParam);
        // 从ducc获取医生服务配置
        String doctorServiceConfig = this.getHallDoctorConfig(DuccConstant.PATIENT_HALL_DOCTOR_SERVICE);
        List<PatientHallBO.ServiceBO> doctorServiceBoList = JsonUtil.parseArray(doctorServiceConfig, PatientHallBO.ServiceBO.class);
        // 信息转换,并按照场景值排序: 电话-视频
        List<DoctorPhoneDiagDTO> doctorServiceList =
                PatientHallAssembler.convertDoctorServiceDTOS(doctorOpenServiceList, doctorServiceBoList);
        doctorServiceList.sort(Comparator.comparing(DoctorPhoneDiagDTO::getBusinessScene));
        //需要去判断是否有排班，如果没有,则都不返回
        List<HallDoctorStoreDTO> hallDoctorStoreDTOS = queryDoctorStoreList(hallDoctorParam);
        HallStoreTypeEnum storeTypeEnum=PatientHallAssembler.hasScheduleService(hallDoctorStoreDTOS);
        if(storeTypeEnum == null || storeTypeEnum.equals(HallStoreTypeEnum.ALL)){
            //都为空，正常不可能，先默认返回吧
            setRecentValidDoctorStore(doctorServiceList, hallDoctorStoreDTOS);
            log.info("queryDoctorServiceList end,the storeTypeEnum is  null or ALL,{},result:{}",storeTypeEnum,JsonUtil.toJSONString(doctorServiceList));
            return doctorServiceList;
        }

        log.info("queryDoctorServiceList begin,doctorServiceList={},storeTypeEnum={}", JsonUtil.toJSONString(doctorServiceList), storeTypeEnum);
        doctorServiceList=doctorServiceList.stream().filter(item->{
            return storeTypeEnum.getServiceType().equals(item.getServiceType());
        }).collect(Collectors.toList());

        log.info("queryDoctorServiceList end,doctorServiceList={},storeTypeEnum={}", JsonUtil.toJSONString(doctorServiceList), storeTypeEnum);
        setRecentValidDoctorStore(doctorServiceList, hallDoctorStoreDTOS);
        log.info("queryDoctorServiceList end,the result is:{}", JsonUtil.toJSONString(doctorServiceList));

        if (CollectionUtil.isNotEmpty(doctorServiceList)) {
            // 进行实验，命中，则走到手价接口获取价格
            PageTouchstoneResult grayOfPlusV2Result = grayOfPlusV2(hallDoctorParam.getUserPin());
            if (StringUtil.isNotBlank(grayOfPlusV2Result.getBuriedStr())) {
                for (DoctorPhoneDiagDTO diagDTO : doctorServiceList) {
                    // 循环设置实验结果
                    diagDTO.getExtendInfo().put("plusV2BuriedStr", grayOfPlusV2Result.getBuriedStr());
                }
            }
            if (StringUtil.isNotBlank(hallDoctorParam.getUserPin()) && (Objects.equals("plusV1", grayOfPlusV2Result.getGrayscaleResultString()) || Objects.equals("plusV2", grayOfPlusV2Result.getGrayscaleResultString()))) {
                List<JdhFinalPriceSkuParam> skuParamList = doctorServiceList.stream().filter(e -> Objects.nonNull(e.getSkuId())).map(e -> {
                    JdhFinalPriceSkuParam skuParam = new JdhFinalPriceSkuParam();
                    skuParam.setSkuId(String.valueOf(e.getSkuId()));
                    skuParam.setBusinessScene(e.getBusinessScene());
                    return skuParam;
                }).collect(Collectors.toList());

                if (CollectionUtil.isNotEmpty(skuParamList)) {
                    // 只要不是base，就走到手价接口
                    JdhFinalPriceParam param = new JdhFinalPriceParam();
                    param.setUserPin(hallDoctorParam.getUserPin());
                    param.setTenantId(StringUtil.isNoneBlank(hallDoctorParam.getTenantId()) ? hallDoctorParam.getTenantId() : PatientHallAssembler.TEND_ID);
                    param.setFirstCalculate(true);
                    param.setChannel(hallDoctorParam.getChannel());
                    param.setSkuParamList(skuParamList);
                    param.setCalculateType("order");
                    log.info("调用到手价接口,PatientHallServiceImpl.queryDoctorServiceList.350");
                    JdhFinalPriceResultDTO finalPriceResultDTO = finalPriceExportRpc.getJdhFinalPrice(param);
                    for (DoctorPhoneDiagDTO diagDTO : doctorServiceList) {
                        Map<String, JdhFinalPriceSkuFeeDetailDTO> feeMap = finalPriceResultDTO.getFeeMap();
                        JdhFinalPriceSkuFeeDetailDTO feeDetailDTO = feeMap.get(String.valueOf(diagDTO.getSkuId()));
                        if (Objects.isNull(feeDetailDTO)) {
                            continue;
                        }
                        diagDTO.setPrice(feeDetailDTO.getFinalPrice());

                        feeDetailDTO.getCanUseCouponList();
                        feeDetailDTO.getCanNotUseCouponList();
                        FinalPriceCouponResultDTO couponResultDTO = new FinalPriceCouponResultDTO();
                        couponResultDTO.setCanUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanUseCouponList()));
                        couponResultDTO.setCanNotUseCouponList(FinalPriceCouponDtoConvertor.convert(feeDetailDTO.getCanNotUseCouponList()));

                        List<JdhFinalPriceSkuFeeItemDTO> feeList = feeDetailDTO.getFeeList();
                        if (CollectionUtil.isNotEmpty(feeList)) {
                            for (JdhFinalPriceSkuFeeItemDTO feeItemDTO : feeList) {
                                if (Objects.equals(feeItemDTO.getFeeType(), "plusBeneficial")) {
                                    // 当前有plus参与计算到手价
                                    diagDTO.setShowPlusIcon(true);
                                }
                                break;
                            }
                        }

                        diagDTO.setCouponResultDTO(couponResultDTO);

                        diagDTO.setFinalPriceFlag("jdhFinalPrice");
                    }
                }
            }
        }

        return doctorServiceList;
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
        log.info("PatientHallServiceImpl.grayOfPlusV2 -> 灰度结果：{}", JsonUtil.toJSONString(grayResult));
        return grayResult;
    }

    /**
     * 设置最近可约医生排班
     *
     * @param doctorServiceList
     * @param hallDoctorStoreDTOS
     */
    private void setRecentValidDoctorStore(List<DoctorPhoneDiagDTO> doctorServiceList, List<HallDoctorStoreDTO> hallDoctorStoreDTOS) {
        if (ObjectUtils.isEmpty(doctorServiceList)) {
            return;
        }

        log.info("PatientHallServiceImpl->setRecentValidDoctorStore,doctorServiceList={},hallDoctorStoreDTOS={}", JsonUtil.toJSONStringWithDateFormat(doctorServiceList), JsonUtil.toJSONStringWithDateFormat(hallDoctorStoreDTOS));

        doctorServiceList.forEach(service -> {
            HallStorePeriodDTO recentValidDoctorStore = getRecentValidDoctorStore(hallDoctorStoreDTOS, service.getServiceType());
            log.info("PatientHallServiceImpl->setRecentValidDoctorStore,recentValidDoctorStore={}", JsonUtil.toJSONStringWithDateFormat(recentValidDoctorStore));
            service.setRecentlySchedule(JsonUtil.toJSONStringWithDateFormat(recentValidDoctorStore));
        });
    }

    /**
     * 获取最近可约医生排班
     *
     * @param hallDoctorStoreDTOS
     * @param serviceType
     * @return
     */
    private HallStorePeriodDTO getRecentValidDoctorStore(List<HallDoctorStoreDTO> hallDoctorStoreDTOS, Integer serviceType) {
        log.info("PatientHallServiceImpl->setRecentValidDoctorStore,hallDoctorStoreDTOS={},serviceType={}", JsonUtil.toJSONStringWithDateFormat(hallDoctorStoreDTOS), serviceType);

        if (ObjectUtils.isEmpty(hallDoctorStoreDTOS)) {
            return null;
        }

        for (HallDoctorStoreDTO hallDoctorStoreDTO : hallDoctorStoreDTOS) {
            if (ObjectUtils.isEmpty(hallDoctorStoreDTO)) {
                continue;
            }

            for (HallStorePeriodDTO hallStorePeriodDTO : hallDoctorStoreDTO.getPeriodList()) {
                if (ObjectUtils.isEmpty(hallStorePeriodDTO)) {
                    continue;
                }

                if (!HallStoreTypeEnum.ALL.getScheduleService().equals(hallStorePeriodDTO.getScheduleService())
                        && !HallStoreTypeEnum.getScheduleService(serviceType).equals(hallStorePeriodDTO.getScheduleService())
                ) {
                    continue;
                }

                if (HallAppointStatusEnum.RESERVATION_ING.getStatus().equals(hallStorePeriodDTO.getStoreStatus())) {
                    return hallStorePeriodDTO;
                }
            }
        }

        return null;
    }

    /**
     * 查询医生号源信息列表
     *
     * @param hallDoctorParam 入参
     * @return 医生预号源信息列表
     */
    @Override
    public List<HallDoctorStoreDTO> queryDoctorStoreList(HallDoctorParam hallDoctorParam) {
        log.info("queryDoctorStoreList begin,the param is:{}", JsonUtil.toJSONString(hallDoctorParam));
        // 从医生端查询医生号源信息列表
        ClientInfo clientInfo = PatientHallAssembler.buildClientInfo(doctorInfoToken);
        DoctorStoreParam doctorStoreParam = PatientHallAssembler.buildDoctorStoreListParam(hallDoctorParam);
        List<DoctorStoreDto> doctorStoreDTOS = doctorStoreExportRpc.listDoctorStoreInfo(doctorStoreParam, clientInfo);
        // 医生端返回的号源列表是全量的,包含电话+视频,需自行根据条件过滤
        Date tenMinutesLater = DateUtil.addMinutes(new Date(), 10);

        doctorStoreDTOS = doctorStoreDTOS.stream()
                .filter((doctorStore) -> {
                    //去掉当前时间+10分钟 以前的数据
                    return DateUtil.compareDate(doctorStore.getStoreStartTime(), tenMinutesLater) > 0;
                })
                .collect(Collectors.toList());

        if (Objects.nonNull(hallDoctorParam.getServiceType())) {
            doctorStoreDTOS = doctorStoreDTOS.stream()
                    .filter((doctorStore) ->
                            // 判断是不是查询对应的电话和问诊服务的排班
                            HallStoreTypeEnum.ALL.getScheduleService().equals(doctorStore.getScheduleService()) || HallStoreTypeEnum.getScheduleService(hallDoctorParam.getServiceType()).equals(doctorStore.getScheduleService())
                    )
                    .collect(Collectors.toList());
        }

        // 参数转换
        List<HallDoctorStoreDTO> hallReservationDTOS = PatientHallAssembler.convertDoctorStoreDTOS(doctorStoreDTOS);
        // 按照号源日期正序排序,同一日期按照号源开始时间排序
        hallReservationDTOS.sort(Comparator.comparing(HallDoctorStoreDTO::getAppointDate));
        log.info("queryDoctorStoreList end,the result is:{}", JsonUtil.toJSONString(hallReservationDTOS));
        return hallReservationDTOS;
    }


    /**
     * 查询单条医生号源信息,验证号源是否可用
     *
     * @param hallDoctorParam 入参
     * @return 医生号源信息
     */
    @Override
    public HallStoreVerifyDTO verifyDoctorStore(HallDoctorParam hallDoctorParam) {
        log.info("verifyDoctorStore begin,the param is:{}", JsonUtil.toJSONString(hallDoctorParam));
        // 从医生端查询医生号源信息
        ClientInfo clientInfo = PatientHallAssembler.buildClientInfo(doctorInfoToken);
        DoctorStoreParam doctorStoreParam = PatientHallAssembler.buildDoctorStoreParam(hallDoctorParam);
        DoctorStoreDto doctorStoreDto = doctorStoreExportRpc.getDoctorStoreInfo(doctorStoreParam, clientInfo);
        // 参数转换
        HallStoreVerifyDTO hallStoreVerifyDTO = PatientHallAssembler.convertStoreVerifyDTO(doctorStoreDto);
        log.info("verifyDoctorStore convert result:{}", JsonUtil.toJSONString(hallStoreVerifyDTO));
        // 若当前时间距离预约时段小于等于10分钟,按失败场景处理
        if (Objects.nonNull(doctorStoreDto)) {
            Date tenMinutesLater = DateUtil.addMinutes(new Date(), 10);
            int storeResult = DateUtil.compareDate(tenMinutesLater, doctorStoreDto.getStoreStartTime());
            hallStoreVerifyDTO.setVerifyResult(storeResult < 0);
        }
        log.info("verifyDoctorStore end,the result is:{}", JsonUtil.toJSONString(hallStoreVerifyDTO));
        return hallStoreVerifyDTO;
    }

    /**
     * 批量查询医生号源信息列表
     *
     * @param hallDoctorParam 入参
     * @return 医生号源信息集合
     */
    @Override
    public Map<Long, List<HallDoctorStoreDTO>> queryBatchDoctorStoreList(HallDoctorParam hallDoctorParam) {
        log.info("queryBatchDoctorStoreList begin,the param is:{}", JsonUtil.toJSONString(hallDoctorParam));
        // 从医生端查询医生号源信息
        ClientInfo clientInfo = PatientHallAssembler.buildClientInfo(doctorInfoToken);
        DoctorStoreParam doctorStoreParam = PatientHallAssembler.buildBatchDoctorStoreParam(hallDoctorParam);
        Map<Long, List<DoctorStoreDto>> doctorStoreMap =
                doctorStoreExportRpc.mapDoctorStoreInfoForDoctorIdList(doctorStoreParam, clientInfo);
        // 参数转换
        Map<Long, List<HallDoctorStoreDTO>> hallDoctorStoreMap = PatientHallAssembler.convertDoctorStoreMap(doctorStoreMap);
        log.info("queryBatchDoctorStoreList end,the result is:{}", JsonUtil.toJSONString(hallDoctorStoreMap));
        return hallDoctorStoreMap;
    }


    @Override
    public List<String> queryUserOrderScore() {
        List<String> result = null;
        Integer time = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_USER_ORDER_SCORE_TIME, 30);
        Integer count = duccUtil.getIntegerConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_USER_ORDER_SCORE_COUNT, 60);
        //过去三十分钟的时间戳
        Instant lastInstant = Instant.now().minusSeconds(60L * time);
        String redisKey=env+RedisConstant.USER_SUBMIT_ORDER_SCORE_CACHE_KEY;
        Set<String> diagEventParamStr = jimRedisService.zRangeByScore(redisKey, lastInstant.toEpochMilli(), System.currentTimeMillis());
        if (CollectionUtil.isNotEmpty(diagEventParamStr)) {
            List<Long> diagIds = diagEventParamStr.stream()
                    .limit(count)
                    .map(x -> JsonUtil.parseObject(x, NethpDiagEventParam.class))
                    .map(NethpDiagEventParam::getDiagId)
                    .collect(Collectors.toList());
            result = new ArrayList<>(diagIds.size());
            List<DiagInfoDTO> diagInfoDTOList = orderServiceRpc.getNethpDiagDetailByDiagIdBatch(diagIds);
            for (DiagInfoDTO diagInfoDTO : diagInfoDTOList) {
                //查询问诊单详情，获取患者姓名和医生姓名
                Instant orderTime = diagInfoDTO.getOrderTime().toInstant();
                Instant nowTime = Instant.now();
                //几分钟前,小于1分钟取1
                long diffAsMinutes = ChronoUnit.MINUTES.between(orderTime, nowTime);
                if(diffAsMinutes <=0){
                    diffAsMinutes=1;
                }
                //患者姓名，取姓
                char patientName = diagInfoDTO.getPatientName().charAt(0);
                //医生姓名
                String doctorName = diagInfoDTO.getDoctorName();
                //format message
                String message = String.format(MESSAGE_TEMPLATE, diffAsMinutes, patientName, doctorName);
                log.info("queryUserOrderScore,message:{}", message);
                result.add(message);
            }
        }
        return result;
    }

    /**
     * 门诊大厅判断返回图文还是电话视频预问诊链接
     *
     * @param userPin
     * @param doctorId
     * @return
     */
    @Override
    public HallDoctorRedirectDTO getDoctorListHallPreHref(String userPin, Long doctorId) {
        /**
         1.判断图文条件
            有排班 & 时间段结束前30分钟 & 并发度未满
         2.否则判断视频电话类型
            有号源且在线
         */
        // 判断门诊大厅图文问诊
        Date currentDate=new Date();
        List<DoctorScheduleDetailDto> scheDuleList=doctorScheduleHallRpc.getDoctorScheduleList(doctorId,currentDate,null);
        if(CollectionUtil.isNotEmpty(scheDuleList)){
            PatientHallBO.TextDoctorConfigBO textDoctorConfigBO = duccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_TEXT_DOCTOR_COUNT, PatientHallBO.TextDoctorConfigBO.class, new PatientHallBO.TextDoctorConfigBO());
            HallStoreVerifyDTO hallStoreVerifyDTO = PatientHallAssembler.verifyDoctorScheduleList(scheDuleList, textDoctorConfigBO.getShowEndMinute()==null?30:textDoctorConfigBO.getShowEndMinute());
            if (Objects.nonNull(hallStoreVerifyDTO) && Objects.nonNull(textDoctorConfigBO)){
                boolean isFull=patientHallDoctorScheduleService.isConcurrencyFull(doctorId,textDoctorConfigBO.getConcurrencyUpper());
                //符合条件返回数据  并发未满
                if (!isFull){
                    //如果是图文服务，需要把对应的skuid传过去
                    DoctorDetailClientParam param=new DoctorDetailClientParam();
                    param.setDoctorId(doctorId);
                    param.setTenantId(PatientHallAssembler.TEND_ID);
                    DoctorInfoDetailClientDTO detailDto=doctorSearchRpc.queryDoctorInfoByDocId(param);
                    List<Services> textSerces= PatientHallAssembler.convertServiceDTOS(detailDto.getDoctorServiceInfoClientDTO(),textDoctorConfigBO.getShowList());
                    Long skuId=CollectionUtil.isNotEmpty(textSerces)?textSerces.get(0).getSkuId():null;
                    return new HallDoctorRedirectDTO().setForwardUrl(getHallDoctorConfig(DuccConstant.PATIENT_HALL_PRE_TEXT_HREF))
                            .setDoctorId(doctorId).setSkuId(skuId);
                }
            }

        }
        //否则判断视频电话类型
        Set<Long> doctorIds = new HashSet<>();
        doctorIds.add(doctorId);
        HallDoctorParam hallDoctorParam = new HallDoctorParam();
        hallDoctorParam.setDoctorIds(doctorIds);
        Map<Long, List<HallDoctorStoreDTO>> doctorStoreMap = patientHallService.queryBatchDoctorStoreList(hallDoctorParam);
        if(!doctorStoreMap.isEmpty()){
            // 验证医生门诊大厅号源
            HallStoreVerifyDTO hallStoreVerifyDTO = PatientHallAssembler.verifyDoctorStoreList(doctorStoreMap.get(doctorId));
            if (Arrays.asList(HallOnlineStatusEnum.ONLINE_NOW.getStatus(),HallOnlineStatusEnum.ONLINE_TODAY.getStatus(),
                    HallOnlineStatusEnum.ONLINE_OTHER_DAY.getStatus()).contains(hallStoreVerifyDTO.getOnlineStatus())){
                return  new HallDoctorRedirectDTO().setForwardUrl(getHallDoctorConfig(DuccConstant.PATIENT_HALL_PRE_PHONE_HREF)).setDoctorId(doctorId);
            }
        }
        //默认url
        return new HallDoctorRedirectDTO().setForwardUrl(getHallDoctorConfig(DuccConstant.PATIENT_HALL_PRE_DEFAULT_HREF)).setDoctorId(doctorId);
    }

    /**
     * 获取医生服务ducc配置
     *
     * @return 医生服务配置
     */
    private String getHallDoctorConfig(String key) {
        // 获取ducc配置,沟通结果无配置不需要报警,这里输出日志方便排错
        String configValue = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, key, "");
        log.info("getHallDoctorConfig end,ducc key is:{},value is:{}", key, configValue);
        if (StringUtil.isEmpty(configValue)) {
            log.error("queryDoctorServiceList error,because the configValue is null!!!");
        }
        return configValue;
    }

}

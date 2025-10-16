package com.jd.newnethp.diag.front.center.service.patient.hall.assember;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.jd.common.util.StringUtils;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.medicine.base.common.spring.SpringContextHolder;
import com.jd.medicine.base.common.util.*;
import com.jd.medicine.reservation.center.export.domain.ClientInfo;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DepartmentStoreNumDto;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorStoreDto;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DepartmentStoreParam;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DoctorStoreParam;
import com.jd.nethp.model.center.export.domain.DoctorRecommendRankDTO;
import com.jd.nethp.model.center.export.domain.ReservationInfoDto;
import com.jd.newnethp.diag.front.center.common.enums.ServiceTypeEnum;
import com.jd.newnethp.diag.front.center.common.enums.hall.*;
import com.jd.newnethp.diag.front.center.common.utils.MaskUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AggregationService;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiseaseLabelDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.*;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDepartmentParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDoctorParam;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorFeedbackInfoService;
import com.jd.newnethp.diag.front.center.service.patient.doctor.bo.DoctorListUnitBO;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.query.DoctorServiceQueryClientParam;
import com.jdh.nethp.doctor.base.client.dto.hospital.HospitalDetailInfoClientDTO;
import com.jdh.nethp.evaluate.client.dto.DiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.SimpleEvaluationDTO;
import com.jdh.nethp.message.frame.util.ParseParamterUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 门诊大厅转换类
 *
 * @author wuhongguang1
 * @version 1.0
 * @date 2022/4/6 6:51 下午
 */
@Slf4j
public class PatientHallAssembler {

    /**
     * 租户id
     */
    public static final String TEND_ID = "JD8888";

    /**
     * 时间格式--小时
     */
    private static final String HOUR_FORMAT = "HH";

    /**
     * 时间格式--年月日
     */
    private static final String DATE_FORMAT = "yyyy-MM-dd";
    /**
     * 时间格式-小时分钟
     */
    public static final String TIME_FORMAT_STR = "HH:mm";
    /**
     * 时间格式--星期
     */
    private static final String WEEK_FORMAT = "E";

    /**
     * 周几前缀
     */
    private static final String WEEK_HEAD = "周";

    /**
     * 图标名称
     */
    public static final String DEPT_ICON_KEY = "fastDiagIcon";

    /**
     * 默认医生推荐数量
     */
    private static final Integer DEFAULT_RECOMMEND_COUNT = 30;

    /**
     * 日期分割点,前后的预约规则不同,当前为22点
     */
    private static final Integer DEFAULT_DAY_POINT = 22;

    /**
     * 每分钟秒数
     */
    private static final Integer EACH_MINUTE_SECONDS = 60;

    /**
     * 默认时段
     */
    public static final String ALL_PERIOD_KEY = "全部";

    /**
     * 并发度判断diagTYpeList，这个不是强制判断，只是用来简单做个限制，没必要读取配置
     */
    public static final List<Integer> ACTIVE_DIAG_TYPE_LIST = Arrays.asList(10000, 10003, 10004, 10005, 10006, 10007, 10008, 10009, 10010, 20000, 30000, 30003);


    /**
     * 医生列表显示疾病标签数量
     */
    public static final int DEFAULT_DISEASE_LABELS_SIZE = 3;

    /**
     * 默认医生推荐数量
     */
    private static final Integer DEFAULT_RECOMMEND_NUMBER = 20;

    /**
     * 特殊科室id 表示全部
     */
    private static final Integer SPECIAL_DEPART_ID = -99;

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientHallAssembler.class);

    /**
     * 构建基础信息入参
     *
     * @param token token
     * @return 入参
     */
    public static ClientInfo buildClientInfo(String token) {
        ClientInfo clientInfo = new ClientInfo();
        clientInfo.setTenantId(TEND_ID);
        clientInfo.setToken(token);
        return clientInfo;
    }

    /**
     * 构建医生端科室查询条件
     * 医生端会返回所有的科室,无论某天某科室是否有号源
     *
     * @param hallDepartmentParam 条件
     * @return 入参
     */
    public static DepartmentStoreParam buildDepartmentStoreParam(HallDepartmentParam hallDepartmentParam) {
        DepartmentStoreParam departmentStoreParam = new DepartmentStoreParam();
        departmentStoreParam.setTenantType(TEND_ID);
        departmentStoreParam.setStoreTime(hallDepartmentParam.getAppointDate());
        // 不指定日期条件,默认查询当天
        if (Objects.isNull(departmentStoreParam.getStoreTime())) {
            departmentStoreParam.setStoreTime(new Date());
        }
        return departmentStoreParam;
    }

    /**
     * 构建医生端科室查询条件
     * 医生端会返回所有的科室,无论某天某科室是否有号源
     *
     * @param appointDate 预约日期
     * @return 入参
     */
    public static DepartmentStoreParam buildDepartmentStoreParamByDate(Date appointDate) {
        DepartmentStoreParam departmentStoreParam = new DepartmentStoreParam();
        departmentStoreParam.setTenantType(TEND_ID);
        departmentStoreParam.setStoreTime(appointDate);
        // 不指定日期条件,默认查询当天
        if (Objects.isNull(departmentStoreParam.getStoreTime())) {
            departmentStoreParam.setStoreTime(new Date());
        }
        return departmentStoreParam;
    }

    /**
     * 构建预约日期列表,根据当日22点前后做逻辑区分
     * 1.当日22点之前,查询条件为今日及未来6天
     * 2.当日22点之后,查询条件为未来7天
     *
     * @return 日期条件
     */
    public static LinkedList<String> buildReservationDateParam() {
        // 定义日期偏移区间,默认查询未来7天
        int left = 1, right = 7;
        try {
            // 拿到当前小时,22点前查询今日及未来6天,否则查询未来7天
            String currentHourStr = DateUtil.formatDate(new Date(), HOUR_FORMAT);
            int currentHour = Integer.parseInt(currentHourStr);
            if (currentHour < DEFAULT_DAY_POINT) {
                --left;
                --right;
            }
        } catch (NumberFormatException e) {
            log.error("buildReservationDateList get currentHour error", e);
        }
        // 构建日期条件
        LinkedList<String> dateList = new LinkedList<>();
        for (int i = left; i <= right; ++i) {
            Date date = DateUtil.addDays(new Date(), i);
            dateList.add(DateUtil.formatDate(date, DATE_FORMAT));
        }
        return dateList;
    }

    /**
     * 构建推荐医生查询入参
     *
     * @param hallDepartmentParam 条件
     * @return 入参
     */
    public static Map<String, Object> buildRecommendRankParam(HallDepartmentParam hallDepartmentParam, String recommendCount, String useSceneCode, Long orderDepartId) {
        Map<String, Object> paramMap = new HashMap<>(1 << 3);
        paramMap.put("pin", hallDepartmentParam.getUserPin());
        paramMap.put("recommendCount", StringUtil.isBlank(recommendCount) ? DEFAULT_RECOMMEND_COUNT : Integer.parseInt(recommendCount));
        paramMap.put("departId", hallDepartmentParam.getDepartmentId());
        paramMap.put("useScene", useSceneCode);
        //如果前端没传日期 默认今天
        paramMap.put("appointTime", Objects.isNull(hallDepartmentParam.getAppointDate()) ? DateUtil.formatDate(new Date(), DATE_FORMAT) : DateUtil.formatDate(hallDepartmentParam.getAppointDate(), DATE_FORMAT));
        //如果科室id为特殊值 则再传一个最近下单科室id
        if (!Objects.isNull(orderDepartId)) {
            paramMap.put("orderDepartId", orderDepartId);
        }
        //如果时间段不为空（前端传了） 并且 时间段不为 ”全部“
        if (!Objects.isNull(hallDepartmentParam.getAppointTime()) && !ALL_PERIOD_KEY.equals(hallDepartmentParam.getAppointTime())) {
            paramMap.put("timeSlice", hallDepartmentParam.getAppointTime());
        }
        return paramMap;
    }

    /**
     * 构建推荐医生查询入参
     *
     * @param param 条件
     * @return 入参
     */
    public static Map<String, Object> buildAiRecommendParam(HallDepartmentParam param, String recommendCount, Division divison) {
        Map<String, Object> paramMap = new HashMap<>(1 << 3);
        paramMap.put("pin", param.getUserPin());
        paramMap.put("recommendCount", StringUtil.isBlank(recommendCount) ? DEFAULT_RECOMMEND_NUMBER : Integer.parseInt(recommendCount));
        //一级科室id 全部一级科室为 -99
        if (null != param.getFirstDepartmentId() && !SPECIAL_DEPART_ID.equals(param.getFirstDepartmentId())) {
            paramMap.put("firstDepartmentId", param.getFirstDepartmentId());
        }
        if (null != param.getSecondDepartmentId()) {
            paramMap.put("secondDepartmentId", param.getSecondDepartmentId());
        }
        paramMap.put("useScene", param.getSceneCode());
        paramMap.put("patientId", param.getPatientId() == null ? "" : param.getPatientId());
        if (param.getDocTitleType() != null) {
            paramMap.put("docTitleType", param.getDocTitleType());
        }
        if (Objects.nonNull(divison)) {
            paramMap.put("lat", BigDecimal.valueOf(param.getLat()));
            paramMap.put("lon", BigDecimal.valueOf(param.getLon()));
            paramMap.put("provinceId", divison.getProvinceId());
            paramMap.put("cityId", divison.getCityId());
        }
        return paramMap;
    }


    /**
     * 构建门诊大厅图文推荐医生查询入参
     *
     * @param hallDepartmentParam 条件
     * @return 入参
     */
    public static Map<String, Object> buildTextRecommendRankParam(HallDepartmentParam hallDepartmentParam, Integer recommendCount, String useScene, Long userOrderDeptId) {
        Map<String, Object> paramMap = new HashMap<>(1 << 3);
        paramMap.put("pin", hallDepartmentParam.getUserPin());
        paramMap.put("recommendCount", recommendCount == null ? 20 : recommendCount);
        paramMap.put("departId", hallDepartmentParam.getDepartmentId());
        paramMap.put("appointTime", hallDepartmentParam.getAppointDate() == null ? new Date() : hallDepartmentParam.getAppointDate());
        paramMap.put("useScene", useScene);
        if (!Objects.isNull(userOrderDeptId)) {
            paramMap.put("orderDepartId", userOrderDeptId);
        }
        return paramMap;
    }

    /**
     * 构建医生开通服务查询条件
     *
     * @param hallDoctorParam 条件
     * @return 入参
     */
    public static DoctorServiceQueryClientParam buildDoctorServiceParam(HallDoctorParam hallDoctorParam) {
        DoctorServiceQueryClientParam doctorServiceQueryClientParam = new DoctorServiceQueryClientParam();
        doctorServiceQueryClientParam.setDocId(hallDoctorParam.getDoctorId());
        // 适配医生服务查询逻辑,若入参有租户id则优先使用,否则使用公域租户
        doctorServiceQueryClientParam.setTenantId(StringUtils.isEmpty(hallDoctorParam.getTenantId()) ? TEND_ID : hallDoctorParam.getTenantId());
        doctorServiceQueryClientParam.setTurnAllService(true);
        return doctorServiceQueryClientParam;
    }

    /**
     * 构建医生号源列表查询条件
     *
     * @param hallDoctorParam 条件
     * @return 入参
     */
    public static DoctorStoreParam buildDoctorStoreListParam(HallDoctorParam hallDoctorParam) {
        DoctorStoreParam doctorStoreParam = new DoctorStoreParam();
        doctorStoreParam.setTenantType(TEND_ID);
        doctorStoreParam.setDoctorId(hallDoctorParam.getDoctorId());
        // 预约日期不为空则查询当天,否则走默认-查询未来7天
        if (Objects.nonNull(hallDoctorParam.getAppointDate())) {
            doctorStoreParam.setStoreTimeStart(hallDoctorParam.getAppointDate());
            doctorStoreParam.setStoreTimeEnd(hallDoctorParam.getAppointDate());
        } else {
            LinkedList<String> dateList = buildReservationDateParam();
            doctorStoreParam.setStoreTimeStart(DateUtil.parseDateWithPatterns(dateList.getFirst(), DATE_FORMAT));
            doctorStoreParam.setStoreTimeEnd(DateUtil.parseDateWithPatterns(dateList.getLast(), DATE_FORMAT));
        }
        return doctorStoreParam;
    }

    /**
     * 构建医生号源信息查询条件
     *
     * @param hallDoctorParam 条件
     * @return 入参
     */
    public static DoctorStoreParam buildDoctorStoreParam(HallDoctorParam hallDoctorParam) {
        DoctorStoreParam doctorStoreParam = new DoctorStoreParam();
        doctorStoreParam.setTenantType(TEND_ID);
        doctorStoreParam.setDoctorId(hallDoctorParam.getDoctorId());
        doctorStoreParam.setStoreId(hallDoctorParam.getStoreId());
        return doctorStoreParam;
    }

    /**
     * 构建医生号源信息查询条件
     *
     * @param hallDoctorParam 条件
     * @return 入参
     */
    public static DoctorStoreParam buildBatchDoctorStoreParam(HallDoctorParam hallDoctorParam) {
        DoctorStoreParam doctorStoreParam = new DoctorStoreParam();
        doctorStoreParam.setTenantType(TEND_ID);
        doctorStoreParam.setDoctorIdList(new ArrayList<>(hallDoctorParam.getDoctorIds()));
        // 预约日期不为空则查询当天,否则走默认-查询未来7天
        if (Objects.nonNull(hallDoctorParam.getAppointDate())) {
            doctorStoreParam.setStoreTimeStart(hallDoctorParam.getAppointDate());
            doctorStoreParam.setStoreTimeEnd(hallDoctorParam.getAppointDate());
        } else {
            LinkedList<String> dateList = buildReservationDateParam();
            doctorStoreParam.setStoreTimeStart(DateUtil.parseDateWithPatterns(dateList.getFirst(), DATE_FORMAT));
            doctorStoreParam.setStoreTimeEnd(DateUtil.parseDateWithPatterns(dateList.getLast(), DATE_FORMAT));
        }
        return doctorStoreParam;
    }

    /**
     * 转换科室及号源信息
     *
     * @param departmentStoreNumDTOS rpc信息
     * @param sortBoList             科室排序配置
     * @param departClientDTOList    图标数据
     * @return 科室及号源信息
     */
    public static List<HallDepartmentDTO> convertHallDepartmentDTOS(List<DepartmentStoreNumDto> departmentStoreNumDTOS, List<PatientHallBO.SortBO> sortBoList, List<TenantLineDepartClientDTO> departClientDTOList, Long userOrderDeptId) {
        //首先做个判断，因为医生端不是返回所有的科室，患者段需要展示所有的科室，所以先把医生端的数据补全
        Map<Long, PatientHallBO.SortBO> sortMap = Optional.ofNullable(sortBoList).map(sorts -> sorts.stream().collect(Collectors.toMap(PatientHallBO.SortBO::getDepartmentId, Function.identity()))).orElse(Collections.emptyMap());
        Map<Long, TenantLineDepartClientDTO> detailMap = Optional.ofNullable(departClientDTOList).map(sorts -> sorts.stream().collect(Collectors.toMap(TenantLineDepartClientDTO::getId, Function.identity()))).orElse(Collections.emptyMap());
        Map<Long, DepartmentStoreNumDto> rpcResultMap = Optional.ofNullable(departmentStoreNumDTOS).map(dataList -> dataList.stream().collect(Collectors.toMap(DepartmentStoreNumDto::getDepartmentId, Function.identity()))).orElse(Collections.emptyMap());
        for (Map.Entry<Long, PatientHallBO.SortBO> item : sortMap.entrySet()) {
            if (rpcResultMap.get(item.getKey()) == null) {
                if (item.getValue() == null) {
                    continue;
                }
                DepartmentStoreNumDto dto = new DepartmentStoreNumDto();
                dto.setDepartmentId(item.getValue().getDepartmentId());
                dto.setDepartmentName(item.getValue().getDepartmentName());
                dto.setStoreNum(0);
                departmentStoreNumDTOS.add(dto);
            }
        }
        return Optional.ofNullable(departmentStoreNumDTOS).map(departmentList -> departmentList.stream().map(department -> {
            HallDepartmentDTO hallDepartmentDTO = new HallDepartmentDTO();
            // 一二级排序字段判空处理,避免排序逻辑受到干扰
            hallDepartmentDTO.setReservationNum(Objects.isNull(department.getStoreNum()) ? 0 : department.getStoreNum());
            // 从ducc获取的第一优先级排序逻辑，《全部》标签的优先级为0 其他科室默认100
            hallDepartmentDTO.setDepartmentId(department.getDepartmentId());
            hallDepartmentDTO.setDepartmentName(department.getDepartmentName());
            PatientHallBO.SortBO sortBO = sortMap.get(hallDepartmentDTO.getDepartmentId());
            Integer firstSortNo = Objects.isNull(sortBO) ? 100 : Objects.isNull(sortBO.getFirstSortNo()) ? 100 : sortBO.getFirstSortNo();
            hallDepartmentDTO.setFirstSortNo(firstSortNo);
            //设置用户最近下单科室,如果号源数为0，不参与一级排序
            log.info("本身科室code:{},下单科室code:{},是否一直:{}", hallDepartmentDTO.getDepartmentId(), userOrderDeptId, hallDepartmentDTO.getDepartmentId().equals(userOrderDeptId));
            if (hallDepartmentDTO.getReservationNum() > 0 && hallDepartmentDTO.getDepartmentId().equals(userOrderDeptId)) {
                //用户最近下单科室优先级由0改为1 目前《全部》优先级更高
                hallDepartmentDTO.setFirstSortNo(1);
            }
            Integer sortNo = sortMap.get(hallDepartmentDTO.getDepartmentId()) == null ? 0 : sortMap.get(hallDepartmentDTO.getDepartmentId()).getSortNo();
            hallDepartmentDTO.setSortNo(Objects.isNull(sortNo) ? 0 : sortNo);
            //处理图标
            TenantLineDepartClientDTO deptDetail = detailMap.get(department.getDepartmentId());
            if (deptDetail != null) {
                hallDepartmentDTO.setDiseaseDesc(deptDetail.getDiseaseDesc());
                hallDepartmentDTO.setIconUrl(deptDetail.getIconUrl());
                if (Objects.nonNull(deptDetail.getExtAttr()) && deptDetail.getExtAttr().contains(DEPT_ICON_KEY)) {
                    JSONObject jsonObject = JsonUtil.parseObject(deptDetail.getExtAttr());
                    String fastDiagIcon = jsonObject.getString(DEPT_ICON_KEY);
                    hallDepartmentDTO.setIconUrl(StringUtil.isNotBlank(fastDiagIcon) ? fastDiagIcon : "");
                }
            }

            return hallDepartmentDTO;
        }).collect(Collectors.toList())).orElse(Collections.emptyList());
    }

    /**
     * 转换预约信息
     *
     * @param reservationInfoDTOS rpc信息
     * @return 预约信息
     */
    public static List<HallDoctorStoreDTO> convertHallReservationDTOS(List<ReservationInfoDto> reservationInfoDTOS, boolean addDefault) {
        return Optional.ofNullable(reservationInfoDTOS).map(reservationList -> reservationList.stream().map(reservation -> {
            // 转换可预约信息
            List<DoctorRecommendRankDTO> doctorList = reservation.getDoctorReservationInfoList();
            HallDoctorStoreDTO reservationDTO = new HallDoctorStoreDTO();
            reservationDTO.setAppointDate(DateUtil.parseDateWithPatterns(reservation.getDate(), DATE_FORMAT));
            String weekContent = DateUtil.formatDate(reservationDTO.getAppointDate(), WEEK_FORMAT);
            reservationDTO.setAppointWeek(WEEK_HEAD.concat(weekContent.substring(2)));
            reservationDTO.setAppointCount(reservation.getAvailableOrderQuantity());
            reservationDTO.setAppointStatus(HallAppointStatusEnum.getStatus(reservation.getAvailableOrderQuantity(), CollectionUtil.isEmpty(doctorList) ? 0 : doctorList.size()));

            //门诊大厅优化-未来几天没有医生或者没有号源,当前日期显示即将放号
            if (HallAppointStatusEnum.RESERVATION_FUTURE.getStatus().equals(reservationDTO.getAppointStatus())
                    //今天
                    && DateUtil.isSameDay(new Date(), reservationDTO.getAppointDate())) {
                // 今天的状态重置为休息中
                reservationDTO.setAppointStatus(HallAppointStatusEnum.RESERVATION_REST.getStatus());
            }

            if (addDefault && CollectionUtil.isNotEmpty(reservation.getTimePeriod())) {
                List<String> allPeriodList = new ArrayList<>();
                allPeriodList.add(ALL_PERIOD_KEY);
                allPeriodList.addAll(reservation.getTimePeriod());
                reservationDTO.setPeriodTextList(allPeriodList);
            } else {
                reservationDTO.setPeriodTextList(reservation.getTimePeriod());
            }
            return reservationDTO;
        }).collect(Collectors.toList())).orElse(Collections.emptyList());
    }

    /**
     * 根据AI侧推荐医生数据初始化医生信息
     *
     * @param doctorRecommendRankDTOS 推荐医生信息
     * @return 医生初始化数据
     */
    public static List<HallDoctorDTO> initDoctorDTOS(List<DoctorRecommendRankDTO> doctorRecommendRankDTOS) {
        return Optional.ofNullable(doctorRecommendRankDTOS).map(recommendList -> recommendList.stream().map(recommend -> {
            HallDoctorDTO hallDoctorDTO = new HallDoctorDTO();
            hallDoctorDTO.setDoctorId(Long.parseLong(recommend.getDoctorId()));
            hallDoctorDTO.setReservationNum(recommend.getOutPatientNumber());
            //hallDoctorDTO.setServiceLevel(String.valueOf(recommend.getStoreLevel()));
            hallDoctorDTO.setScheduleService(recommend.getScheduleService());
            String earlyAvailableTimeString = recommend.getEarlyAvailableTime();
            //转义成前端展示格式
            String setEarlyAvailableTime = setEarlyAvailableTime(earlyAvailableTimeString);
            hallDoctorDTO.setEarlyAvailableTime(setEarlyAvailableTime);
            hallDoctorDTO.setTraceId(recommend.getTraceId());
            return hallDoctorDTO;
        }).collect(Collectors.toList())).orElse(Collections.emptyList());
    }

    /**
     * 根据主数据医生数据转换医生信息
     *
     * @param hallDoctorDTOS                   初始化的医生信息
     * @param doctorClientDTOS                 主数据医生数据
     * @param serviceConfigList                ducc医生服务配置信息
     * @param doctorDiseaseLabelMap
     * @return 推荐医生信息结果
     */
    public static List<HallDoctorDTO> convertDoctorDTOS(Map<String, Object> configInfo, Map<Long, Boolean> onlineStatus, List<HallDoctorDTO> hallDoctorDTOS, List<DoctorInfoClientDTO> doctorClientDTOS, List<PatientHallBO.ServiceBO> serviceConfigList, Map<Long, DoctorDiseaseLabelClientDTO> doctorDiseaseLabelMap) {
        // 医生在线标签配置
        DoctorListUnitBO.TagBO configBo = JsonUtil.parseObject(configInfo.get("onlineTag").toString(), DoctorListUnitBO.TagBO.class);
        // 主数据医生信息按医生id分组
        Map<Long, DoctorInfoClientDTO> doctorClientMap = Optional.ofNullable(doctorClientDTOS).map(doctorClientList -> doctorClientList.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity()))).orElse(Collections.emptyMap());
        // 根据主数据医生信息先过滤一下,避免AI侧推荐医生在主数据不存在的情况,该场景直接隐藏此医生
        List<HallDoctorDTO> existDoctorList = hallDoctorDTOS.stream().filter(d -> doctorClientMap.containsKey(d.getDoctorId())).collect(Collectors.toList());
        for (HallDoctorDTO hallDoctorDTO : existDoctorList) {
            DoctorInfoClientDTO doctorClientDTO = doctorClientMap.get(hallDoctorDTO.getDoctorId());
            // 转换医生信息
            hallDoctorDTO.setDoctorInfo(convertDoctorBaseDTO(doctorClientDTO));

            // 医生在线标签
            Boolean isOnline = onlineStatus.get(doctorClientDTO.getDocId());
            if (Objects.nonNull(isOnline) && isOnline) {
                DoctorTagDTO dto = new DoctorTagDTO();
                BeanUtils.copyProperties(configBo, dto);
                hallDoctorDTO.getDoctorInfo().setOnlineTag(dto);
            }
            //营销标签
            hallDoctorDTO.setMarketingTag(configInfo.get("expertMarketingTag").toString());

            // 转换医院及科室信息
            hallDoctorDTO.setHospitalInfo(convertHospitalDTO(doctorClientDTO));
            // 转换医生擅长信息
            hallDoctorDTO.setGoodAtInfo(convertGoodAtDTO(doctorClientDTO));
            // 转换医生服务信息,同时赋值价格
            hallDoctorDTO.setServiceList(convertServiceDTOS(doctorClientDTO.getDoctorServiceInfoList(), serviceConfigList));
            //设置标签
            //过滤排班 指定的服务
            if (CollectionUtil.isNotEmpty(hallDoctorDTO.getServiceList())) {
                List<Services> servicesList = hallDoctorDTO.getServiceList().stream().filter(item -> {
                    Integer scheduleService = HallStoreTypeEnum.getScheduleService(item.getServiceTypeId());
                    if (HallStoreTypeEnum.ALL.getScheduleService().equals(hallDoctorDTO.getScheduleService()) || scheduleService.equals(hallDoctorDTO.getScheduleService())) {
                        return true;
                    }
                    return false;
                }).collect(Collectors.toList());
                hallDoctorDTO.setServiceList(servicesList);
            }
            // 处理价格信息
            if (CollectionUtil.isNotEmpty(hallDoctorDTO.getServiceList())) {
                // 按照服务类型排序: 电话-视频,并过滤没有服务
                hallDoctorDTO.getServiceList().sort(Comparator.comparing(Services::getServiceTypeId).reversed());
                // 组装价格
                String price = hallDoctorDTO.getServiceList().get(0).getCurrentPrice();
                if (price != null) {
                    BigDecimal skuPrice = new BigDecimal(price);
                    hallDoctorDTO.setSkuPrice(skuPrice.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
                }
            }
            //门诊大厅优化增加好评率,接诊人数
            hallDoctorDTO.setFeedbackInfo(convertFeedbackInfoDTO(doctorClientDTO));
            //疾病标签及数量
            hallDoctorDTO.setDiseaseLabelInfo(convertDiseaseLabel(doctorClientDTO, doctorDiseaseLabelMap));
        }
        return existDoctorList;
    }

    /**
     * 根据主数据医生数据转换医生信息
     *
     * @param hallDoctorDTOS                   初始化的医生信息
     * @param doctorClientDTOS                 主数据医生数据
     * @param serviceConfigList                ducc医生服务配置信息
     * @param doctorDiseaseLabelMap            疾病信息
     * @param doctorAverageResponseTimeService
     * @return 推荐医生信息结果
     */
    public static List<HallDoctorDTO> convertDoctorDTOList(Map<String, Object> configInfo, Map<Long, Boolean> onlineStatus, List<HallDoctorDTO> hallDoctorDTOS, List<DoctorInfoClientDTO> doctorClientDTOS, List<PatientHallBO.ServiceBO> serviceConfigList, Map<Long, DoctorDiseaseLabelClientDTO> doctorDiseaseLabelMap, Map<Long, HospitalDetailInfoClientDTO> doctorTitleMap, Map<Long, List<SimpleEvaluationDTO>> doctor3MonthGoodEvaluation, Map<Long, List<DoctorDiagInfo>> doctorDiagInfos, Division userDivison, DoctorAverageResponseTimeService doctorAverageResponseTimeService) {
        // 医生在线标签配置
        DoctorListUnitBO.TagBO configBo = JsonUtil.parseObject(configInfo.get("onlineTag").toString(), DoctorListUnitBO.TagBO.class);
        // 主数据医生信息按医生id分组
        Map<Long, DoctorInfoClientDTO> doctorClientMap = Optional.ofNullable(doctorClientDTOS).map(doctorClientList -> doctorClientList.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity()))).orElse(Collections.emptyMap());
        // 根据主数据医生信息先过滤一下,避免AI侧推荐医生在主数据不存在的情况,该场景直接隐藏此医生
        List<HallDoctorDTO> existDoctorList = hallDoctorDTOS.stream().filter(d -> doctorClientMap.containsKey(d.getDoctorId())).collect(Collectors.toList());
        for (HallDoctorDTO hallDoctorDTO : existDoctorList) {
            DoctorInfoClientDTO doctorClientDTO = doctorClientMap.get(hallDoctorDTO.getDoctorId());
            // 转换医生信息
            hallDoctorDTO.setDoctorInfo(convertDoctorBaseDTO(doctorClientDTO));

            // 医生在线标签
            Boolean isOnline = onlineStatus.get(doctorClientDTO.getDocId());
            if (Objects.nonNull(isOnline) && isOnline) {
                DoctorTagDTO dto = new DoctorTagDTO();
                BeanUtils.copyProperties(configBo, dto);
                hallDoctorDTO.getDoctorInfo().setOnlineTag(dto);
            }
            //营销标签
            hallDoctorDTO.setMarketingTag(configInfo.get("expertMarketingTag").toString());
            // 医院信息
            HospitalDetailInfoClientDTO hospital = doctorTitleMap.get(hallDoctorDTO.getDoctorId());
            // 转换医院及科室信息
            hallDoctorDTO.setHospitalInfo(convertHospitalDTO(doctorClientDTO, hospital, userDivison));
            // 转换医生擅长信息
            hallDoctorDTO.setGoodAtInfo(convertGoodAtDTO(doctorClientDTO));
            List<Services> services = convertServiceDTOS(doctorClientDTO.getDoctorServiceInfoList(), serviceConfigList);
            //排序一下，列表中图文、电话标签展示顺序
            services.sort(Comparator.comparing(Services::getServiceTypeId));
            // 转换医生服务信息,同时赋值价格
            hallDoctorDTO.setServiceList(services);
            //设置标签
            // 处理价格信息
            if (CollectionUtil.isNotEmpty(hallDoctorDTO.getServiceList())) {
                Services servicesMin = hallDoctorDTO.getServiceList().stream().filter(item -> StringUtil.isNotBlank(item.getCurrentPrice())).min(Comparator.comparing(item -> new BigDecimal(item.getCurrentPrice()))).orElseGet(null);
                if (servicesMin != null) {
                    BigDecimal skuPrice = new BigDecimal(servicesMin.getCurrentPrice());
                    hallDoctorDTO.setSkuPrice(skuPrice.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
                }
            }

            try {
                //TODO 仅处理图文&电话，新增类型需调整代码
                aggregationServices(hallDoctorDTO, services);
            } catch (Throwable throwable) {
                log.error("PatientHallAssembler->convertDoctorDTOList,error", throwable);
            }

            //门诊大厅优化增加好评率,接诊人数
            hallDoctorDTO.setFeedbackInfo(convertFeedbackInfoDTO(doctorClientDTO, doctorAverageResponseTimeService));
            //疾病标签及数量
            hallDoctorDTO.setDiseaseLabelInfo(convertDiseaseLabel(doctorClientDTO, doctorDiseaseLabelMap));
            // 医生标签跑马灯
            hallDoctorDTO.setDoctorTitle(buildDoctorTitle(hospital, doctorClientDTO));
            hallDoctorDTO.setDoctor3MonthGoodEvaluation(buildPatientEvaluationDTOS(doctor3MonthGoodEvaluation.get(hallDoctorDTO.getDoctorId())));
            hallDoctorDTO.setDoctorDiagInfos(doctorDiagInfos.get(hallDoctorDTO.getDoctorId()));
        }
        return existDoctorList;
    }

    /**
     * 聚合医生服务
     *
     * @param hallDoctorDTO
     * @param services
     * @return
     */
    private static void aggregationServices(HallDoctorDTO hallDoctorDTO, List<Services> services) {
        List<AggregationService> aggregationServices = services.stream()
                .map(s -> {
                    AggregationService t = new AggregationService();
                    BeanUtil.copyProperties(s, t);
                    t.setHasMore(false);

                    String serviceType = ServiceTypeEnum.PHONE.getId().equals(s.getServiceTypeId()) ? "phoneInquiryNew" : "preInquiry";
                    String url = String.format("https://m.healthjd.com/s/%s?id=%s&serviceTypeId=%s&skuId=%s", serviceType, hallDoctorDTO.getDoctorId(), s.getServiceTypeId(), s.getSkuId());

                    t.setUrl(url);
                    return t;
                })
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(AggregationService::getServiceTypeId, Function.identity(), PatientHallAssembler::mergeServices),
                        map -> new ArrayList<>(map.values())
                ));

        LOGGER.info("PatientHallAssembler->aggregationServices, aggregationServices={}", JsonUtil.toJSONString(aggregationServices));
        hallDoctorDTO.setAggregationServices(aggregationServices);
    }

    private static AggregationService mergeServices(AggregationService key1, AggregationService key2) {
        if (isPriceCreatable(key1) && isPriceCreatable(key2)) {
            BigDecimal price1 = createBigDecimal(key1.getCurrentPrice());
            BigDecimal price2 = createBigDecimal(key2.getCurrentPrice());

            AggregationService selectedService = price1.compareTo(price2) > 0 ? key2 : key1;
            selectedService.setHasMore(true);
            return selectedService;
        }

        key1.setHasMore(true);
        return key1;
    }

    private static boolean isPriceCreatable(AggregationService service) {
        return NumberUtil.isCreatable(service.getCurrentPrice());
    }

    private static BigDecimal createBigDecimal(String price) {
        return NumberUtil.createBigDecimal(price);
    }


    /**
     * 构建医生头衔
     *
     * @param hospitalDetailInfoClientDTO
     * @param doctorClientDTO
     * @return
     */
    private static List<Long> buildDoctorTitle(HospitalDetailInfoClientDTO hospitalDetailInfoClientDTO, DoctorInfoClientDTO doctorClientDTO) {
        List<Long> titleId = new ArrayList<>();
        if (null != hospitalDetailInfoClientDTO && null != hospitalDetailInfoClientDTO.getHospitalSortTop()) {
            Integer hospitalSortTop = hospitalDetailInfoClientDTO.getHospitalSortTop();
            titleId.add(Long.valueOf(hospitalSortTop));
        }
        if (MapUtils.isEmpty(doctorClientDTO.getDoctorTagDTOMap())) {
            return titleId;
        }
        List<DoctorTagClientDTO> doctorTagClientDTOS = doctorClientDTO.getDoctorTagDTOMap().values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        // 存在专科带头人
        boolean existDictionaryId = doctorTagClientDTOS.stream().anyMatch(doctorTagClientDTO -> doctorTagClientDTO.getDictionaryId() == 10069L);
        if (existDictionaryId) {
            titleId.add(10069L);
        }
        return titleId;
    }

    private static List<PatientEvaluationDTO> buildPatientEvaluationDTOS(List<SimpleEvaluationDTO> simpleEvaluationDTOS) {
        List<PatientEvaluationDTO> patientEvaluationDTOList = Lists.newArrayList();
        if (CollectionUtil.isEmpty(simpleEvaluationDTOS)) {
            return new ArrayList<>(0);
        }
        for (SimpleEvaluationDTO simpleEvaluationDTO : simpleEvaluationDTOS) {
            patientEvaluationDTOList.add(convertFromSimpleEvaluationDTO(simpleEvaluationDTO));
        }
        return patientEvaluationDTOList;


    }

    private static PatientEvaluationDTO convertFromSimpleEvaluationDTO(SimpleEvaluationDTO simpleEvaluationDTO) {
        PatientEvaluationDTO patientEvaluationDTO = new PatientEvaluationDTO();
        //patientEvaluationDTO.setUserPin(MaskUtil.desensitizedName(simpleEvaluationDTO.getUserPin()));
        patientEvaluationDTO.setNickName(MaskUtil.desensitizedName(simpleEvaluationDTO.getUserNickName()));
        patientEvaluationDTO.setCompositeScore(simpleEvaluationDTO.getCompositeScore());
        return patientEvaluationDTO;
    }

    /**
     * 转换医生服务信息
     *
     * @param doctorServiceInfoClientDTOS rpc信息
     * @return 医生服务信息
     */
    public static List<DoctorPhoneDiagDTO> convertDoctorServiceDTOS(List<DoctorOpenServiceClientDTO> doctorServiceInfoClientDTOS, List<PatientHallBO.ServiceBO> serviceConfigList) {
        // 按照serviceType+businessType+sceneCode对ducc配置分组
        Map<String, PatientHallBO.ServiceBO> serviceMap = Optional.ofNullable(serviceConfigList).map(services -> services.stream().collect(Collectors.toMap(PatientHallBO.ServiceBO::getUniqueCode, Function.identity()))).orElse(Collections.emptyMap());
        // 遍历服务信息,若数据门诊大厅服务为空则返回空数组(兜底场景)
        return Optional.ofNullable(doctorServiceInfoClientDTOS).map(doctorServiceList -> doctorServiceList.stream().map(doctorService -> {
            // 获取医生服务唯一标识及对应配置
            String uniqueCode = String.valueOf(doctorService.getServiceType()) + doctorService.getBusinessType() + doctorService.getSceneCode();
            PatientHallBO.ServiceBO doctorServiceBO = serviceMap.get(uniqueCode);
            log.info("医生服务，code:{},得到的map:{}", uniqueCode, doctorServiceBO);
            // 非门诊大厅的服务返回null,最后统一过滤。特别说明: 如果ducc未配置对应的服务类型,则视为其它服务过滤掉
            if (Objects.isNull(doctorServiceBO)) {
                return null;
            }
            // 组装服务信息
            DoctorPhoneDiagDTO doctorPhoneDiagDTO = new DoctorPhoneDiagDTO();
            doctorPhoneDiagDTO.setSkuId(doctorService.getSkuId());
            // 金额保留两位小数
            doctorPhoneDiagDTO.setPrice(doctorService.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
            doctorPhoneDiagDTO.setPayPrice(doctorService.getPrice().setScale(2, BigDecimal.ROUND_HALF_UP));
            // 问诊时长逻辑处理,秒转分钟,若医生服务时长不足60秒则过滤掉,可以视为一个兜底逻辑
            if (Objects.isNull(doctorService.getServiceLength()) || doctorService.getServiceLength() < EACH_MINUTE_SECONDS) {
                return null;
            }
            Integer minutes = doctorService.getServiceLength() / EACH_MINUTE_SECONDS;
            doctorPhoneDiagDTO.setServiceLength(minutes);
            // ducc配置信息组装
            doctorPhoneDiagDTO.setBusinessScene(doctorServiceBO.getBusinessScene());
            doctorPhoneDiagDTO.setServiceName(doctorServiceBO.getServiceName());
            doctorPhoneDiagDTO.setServiceType(doctorService.getServiceType());
            doctorPhoneDiagDTO.setServiceDesc(ParseParamterUtil.findParamAndReplace(doctorServiceBO.getServiceDesc(), JsonUtil.toJSONString(doctorPhoneDiagDTO)));
            return doctorPhoneDiagDTO;
        }).filter(Objects::nonNull).collect(Collectors.toList())).orElse(Collections.emptyList());
    }

    /**
     * 转换医生号源信息列表
     *
     * @param doctorStoreDTOS rpc信息
     * @return 医生号源信息列表
     */
    public static List<HallDoctorStoreDTO> convertDoctorStoreDTOS(List<DoctorStoreDto> doctorStoreDTOS) {
        if (CollectionUtil.isEmpty(doctorStoreDTOS)) {
            return Collections.emptyList();
        }
        // 医生端返回的号源列表是平铺结构,如:7天*每天10天=70条,需自行按日期分组
        Map<Date, List<DoctorStoreDto>> doctorStoreMap = doctorStoreDTOS.stream().collect(Collectors.groupingBy(DoctorStoreDto::getStoreTime));
        // 按日期遍历号源
        return doctorStoreMap.keySet().stream().map(storeDate -> {
            // 组装号源信息
            HallDoctorStoreDTO hallDoctorStoreDTO = new HallDoctorStoreDTO();
            hallDoctorStoreDTO.setDoctorId(doctorStoreDTOS.get(0).getDoctorId());
            hallDoctorStoreDTO.setAppointDate(storeDate);
            String weekContent = DateUtil.formatDate(storeDate, WEEK_FORMAT);
            hallDoctorStoreDTO.setAppointWeek(WEEK_HEAD.concat(weekContent.substring(2)));
            hallDoctorStoreDTO.setPeriodList(convertStorePeriodDTO(doctorStoreMap.get(storeDate)));
            // 计算当天号源数量及预约状态 TODO 医生端枚举替换
            long appointCount = hallDoctorStoreDTO.getPeriodList().stream().filter(period -> HallAppointStatusEnum.RESERVATION_ING.getStatus().equals(period.getStoreStatus())).count();
            hallDoctorStoreDTO.setAppointCount((int) appointCount);
            hallDoctorStoreDTO.setAppointStatus(HallAppointStatusEnum.getStatus(hallDoctorStoreDTO.getAppointCount()));
            return hallDoctorStoreDTO;
        }).collect(Collectors.toList());
    }

    /**
     * 转换医生号源信息
     *
     * @param doctorStoreDTO rpc信息
     * @return 医生号源信息
     */
    public static HallStoreVerifyDTO convertStoreVerifyDTO(DoctorStoreDto doctorStoreDTO) {
        // 组装号源验证信息
        HallStoreVerifyDTO hallStoreVerifyDTO = new HallStoreVerifyDTO();
        if (Objects.isNull(doctorStoreDTO)) {
            // 若未查询到号源信息,直接返回验证失败
            hallStoreVerifyDTO.setVerifyResult(Boolean.FALSE);
            return hallStoreVerifyDTO;
        }
        hallStoreVerifyDTO.setDoctorId(doctorStoreDTO.getDoctorId());
        hallStoreVerifyDTO.setStoreId(doctorStoreDTO.getStoreId());
        // TODO 医生端枚举替换
        hallStoreVerifyDTO.setVerifyResult(HallAppointStatusEnum.RESERVATION_ING.getStatus().equals(doctorStoreDTO.getStoreStatus()));
        return hallStoreVerifyDTO;
    }

    /**
     * 转换批量医生号源信息
     *
     * @param doctorStoreMap 批量医生号源集合
     * @return 批量医生号源信息
     */
    public static Map<Long, List<HallDoctorStoreDTO>> convertDoctorStoreMap(Map<Long, List<DoctorStoreDto>> doctorStoreMap) {
        return Optional.ofNullable(doctorStoreMap).map(storeMap -> {
            Map<Long, List<HallDoctorStoreDTO>> maResult = new HashMap<>(1 << 5);
            // 获取每个医生多日期号源集合
            storeMap.keySet().forEach(doctorId -> {
                List<HallDoctorStoreDTO> hallDoctorStoreDTOS = convertDoctorStoreDTOS(doctorStoreMap.get(doctorId));
                hallDoctorStoreDTOS.sort(Comparator.comparing(HallDoctorStoreDTO::getAppointDate));
                maResult.put(doctorId, hallDoctorStoreDTOS);
            });
            return maResult;
        }).orElse(Collections.emptyMap());
    }

    /**
     * 转换科室及号源信息-图文科室列表
     *
     * @param sortBoList          科室排序配置
     * @param departClientDTOList 图标数据
     * @return 科室及号源信息
     */
    public static List<HallDepartmentDTO> convertHallDepartmentDTOS(List<PatientHallBO.SortBO> sortBoList, List<TenantLineDepartClientDTO> departClientDTOList, Long userOrderDept, Map<Long, Integer> reservationNums) {
        Map<Long, PatientHallBO.SortBO> sortMap = Optional.ofNullable(sortBoList).map(sorts -> sorts.stream().collect(Collectors.toMap(PatientHallBO.SortBO::getDepartmentId, Function.identity()))).orElse(Collections.emptyMap());
        Map<Long, TenantLineDepartClientDTO> detailMap = Optional.ofNullable(departClientDTOList).map(sorts -> sorts.stream().collect(Collectors.toMap(TenantLineDepartClientDTO::getId, Function.identity()))).orElse(Collections.emptyMap());
        //根据排序配置补全图标等信息
        return Optional.ofNullable(sortBoList).map(departmentList -> departmentList.stream().map(department -> {
            HallDepartmentDTO hallDepartmentDTO = new HallDepartmentDTO();
            hallDepartmentDTO.setFirstSortNo(Objects.isNull(department.getFirstSortNo()) ? 100 : department.getFirstSortNo());
            hallDepartmentDTO.setDepartmentId(department.getDepartmentId());
            hallDepartmentDTO.setDepartmentName(department.getDepartmentName());
            //设置号源数,如果科室id =-99，需要设置号源数100
            Integer reservationNum = (Objects.isNull(reservationNums.get(department.getDepartmentId())) ? 0 : reservationNums.get(department.getDepartmentId()));
            if (Long.valueOf(-99L).equals(department.getDepartmentId())) {
                reservationNum = 1;
            }
            hallDepartmentDTO.setReservationNum(reservationNum);
            //<全部> 标签优先级提高 排在第一 用户最近下单科室排第二 后面排序根据默认规则排序
            if (hallDepartmentDTO.getDepartmentId().equals(userOrderDept)) {
                hallDepartmentDTO.setFirstSortNo(1);
            }
            Integer sortNo = sortMap.get(hallDepartmentDTO.getDepartmentId()) == null ? 0 : sortMap.get(hallDepartmentDTO.getDepartmentId()).getSortNo();
            hallDepartmentDTO.setSortNo(Objects.isNull(sortNo) ? 0 : sortNo);
            //处理图标
            TenantLineDepartClientDTO deptDetail = detailMap.get(department.getDepartmentId());
            if (deptDetail != null) {
                hallDepartmentDTO.setDiseaseDesc(deptDetail.getDiseaseDesc());
                hallDepartmentDTO.setIconUrl(deptDetail.getIconUrl());
                if (Objects.nonNull(deptDetail.getExtAttr()) && deptDetail.getExtAttr().contains(DEPT_ICON_KEY)) {
                    JSONObject jsonObject = JsonUtil.parseObject(deptDetail.getExtAttr());
                    String fastDiagIcon = jsonObject.getString(DEPT_ICON_KEY);
                    hallDepartmentDTO.setIconUrl(StringUtil.isNotBlank(fastDiagIcon) ? fastDiagIcon : "");
                }
            }
            return hallDepartmentDTO;
        }).collect(Collectors.toList())).orElse(Collections.emptyList());
    }

    /**
     * 转换同日期下号源时段信息
     *
     * @param doctorStoreDTOS 同一日期下号源列表
     * @return 同日期下号源时段信息
     */
    private static List<HallStorePeriodDTO> convertStorePeriodDTO(List<DoctorStoreDto> doctorStoreDTOS) {
        return Optional.ofNullable(doctorStoreDTOS).map(doctorStoreList -> doctorStoreList.stream().map(doctorStore -> {
            HallStorePeriodDTO hallStorePeriodDTO = new HallStorePeriodDTO();
            hallStorePeriodDTO.setStoreId(doctorStore.getStoreId());
            hallStorePeriodDTO.setDiagId(doctorStore.getDiagId());
            hallStorePeriodDTO.setScheduleService(doctorStore.getScheduleService());
            hallStorePeriodDTO.setStoreStartTime(doctorStore.getStoreStartTime());
            hallStorePeriodDTO.setStoreEndTime(doctorStore.getStoreEndTime());
            hallStorePeriodDTO.setStoreStatus(doctorStore.getStoreStatus());
            hallStorePeriodDTO.setScheduleType(doctorStore.getScheduleType());
            return hallStorePeriodDTO;
        }).sorted(Comparator.comparing(HallStorePeriodDTO::getStoreStartTime)).collect(Collectors.toList())).orElse(Collections.emptyList());

    }

    /**
     * 转换医生基础信息
     *
     * @param doctorClientDTO 主数据医生信息
     * @return 医生基础信息
     */
    private static DoctorBaseInfoDTO convertDoctorBaseDTO(DoctorInfoClientDTO doctorClientDTO) {
        DoctorBaseInfoDTO doctorBaseDTO = new DoctorBaseInfoDTO();
        doctorBaseDTO.setTenantId(doctorBaseDTO.getTenantId());
        doctorBaseDTO.setDoctorName(doctorClientDTO.getDocName());
        doctorBaseDTO.setDoctorHeadPic(doctorClientDTO.getDocHeadPic());
        doctorBaseDTO.setDoctorTitleName(doctorClientDTO.getDocTitleName());
        //设置标签
        List<DoctorTagDTO> doctorTags = new ArrayList<>();
        if (Objects.nonNull(doctorClientDTO.getHospitalGrade()) && doctorClientDTO.getHospitalGrade() == 3) {
            doctorTags.add(new DoctorTagDTO("hospitalGradeId", 1, "三甲", 0, true));
        }
        if (Objects.nonNull(doctorClientDTO.getOperationalOpenRxStatus()) && doctorClientDTO.getOperationalOpenRxStatus().intValue() == 1) {
            doctorTags.add(new DoctorTagDTO("openRx", 1, "可开方", 0, true));
        }
        doctorBaseDTO.setDoctorTagList(doctorTags);
        doctorBaseDTO.setPatientEvaluationRate(doctorClientDTO.getPatientEvaluationRate());
        return doctorBaseDTO;
    }

    /**
     * 转换医院信息
     *
     * @param doctorClientDTO 主数据医生信息
     * @return 医院信息
     */
    private static HospitalInfoDTO convertHospitalDTO(DoctorInfoClientDTO doctorClientDTO) {
        HospitalInfoDTO hospitalDTO = new HospitalInfoDTO();
        // 医院信息
        hospitalDTO.setHospitalId(doctorClientDTO.getHospitalId());
        hospitalDTO.setHospitalName(doctorClientDTO.getHospitalName());
        hospitalDTO.setHospitalGradeId(doctorClientDTO.getHospitalGrade());
        hospitalDTO.setHospitalGradeName(doctorClientDTO.getHospitalGradeName());
        // 科室信息
        hospitalDTO.setDepartmentId(doctorClientDTO.getDepartId());
        hospitalDTO.setDepartmentName(doctorClientDTO.getDepartName());
        hospitalDTO.setSecondDepartId(doctorClientDTO.getSecondDepartId());
        hospitalDTO.setSecondDepartName(doctorClientDTO.getSecondDepartName());
        return hospitalDTO;
    }

    /**
     * 转换医院信息
     *
     * @param doctorClientDTO 主数据医生信息
     * @return 医院信息
     */
    private static HospitalInfoDTO convertHospitalDTO(DoctorInfoClientDTO doctorClientDTO, HospitalDetailInfoClientDTO hospital, Division userDivison) {
        HospitalInfoDTO hospitalDTO = new HospitalInfoDTO();
        // 医院信息
        hospitalDTO.setHospitalId(doctorClientDTO.getHospitalId());
        hospitalDTO.setHospitalName(doctorClientDTO.getHospitalName());
        hospitalDTO.setHospitalGradeId(doctorClientDTO.getHospitalGrade());
        hospitalDTO.setHospitalGradeName(doctorClientDTO.getHospitalGradeName());
        // 科室信息
        hospitalDTO.setDepartmentId(doctorClientDTO.getDepartId());
        hospitalDTO.setDepartmentName(doctorClientDTO.getDepartName());
        hospitalDTO.setSecondDepartId(doctorClientDTO.getSecondDepartId());
        hospitalDTO.setSecondDepartName(doctorClientDTO.getSecondDepartName());
        boolean isLocalDoctor = hospital != null && hospital.getProvinceId() != null && userDivison != null && String.valueOf(hospital.getProvinceId()).equals(userDivison.getProvinceId());
        hospitalDTO.setHasInLocal(isLocalDoctor);
        return hospitalDTO;
    }

    /**
     * 转换医生擅长信息
     *
     * @param doctorClientDTO 主数据医生信息
     * @return 医生擅长信息
     */
    private static GoodAtInfoDTO convertGoodAtDTO(DoctorInfoClientDTO doctorClientDTO) {
        GoodAtInfoDTO goodAtDTO = new GoodAtInfoDTO();
        goodAtDTO.setDoctorGoodAt(doctorClientDTO.getDocGoodAt());
        return goodAtDTO;
    }

    /**
     * 转换医生服务信息
     *
     * @param doctorServiceDTOS 主数据医生服务
     * @param serviceConfigList 医生服务配置
     * @return 医生服务信息
     */
    public static List<Services> convertServiceDTOS(List<DoctorServiceInfoClientDTO> doctorServiceDTOS, List<PatientHallBO.ServiceBO> serviceConfigList) {
        // 按照serviceType+businessType+sceneCode对ducc配置分组
        Map<String, PatientHallBO.ServiceBO> serviceMap = Optional.ofNullable(serviceConfigList).map(services -> services.stream().collect(Collectors.toMap(PatientHallBO.ServiceBO::getUniqueCode, Function.identity()))).orElse(Collections.emptyMap());
        return Optional.ofNullable(doctorServiceDTOS).map(doctorServiceList -> doctorServiceList.stream().map(doctorService -> {
            // 获取医生服务唯一标识及对应配置
            String uniqueCode = String.valueOf(doctorService.getServiceTypeId()) + doctorService.getBusinessTypeId() + doctorService.getSceneCode();
            log.debug("得到的serviceCode:{}", uniqueCode);
            PatientHallBO.ServiceBO doctorServiceBO = serviceMap.get(uniqueCode);
            // 非门诊大厅的服务返回null,最后统一过滤。特别说明: 如果ducc未配置对应的服务类型,则视为其它服务过滤掉
            if (Objects.isNull(doctorServiceBO)) {
                log.debug("serviceCode:{} 得到的map为空", uniqueCode);
                return null;
            }
            // 转换医生服务
            Services services = new Services();
            services.setSkuId(doctorService.getSkuId());
            services.setCurrentPrice(String.valueOf(doctorService.getCurrentPrice()));
            Integer minutes = doctorService.getServiceLength() == null ? 0 : doctorService.getServiceLength() / EACH_MINUTE_SECONDS;
            services.setLimitTime(minutes);
            services.setServiceName(doctorServiceBO.getServiceShortName());
            services.setServiceSceneTime(doctorServiceBO.getServiceSceneTime());
            services.setServiceTypeId(doctorService.getServiceTypeId());
            services.setBusinessScene(doctorServiceBO.getBusinessScene());
            services.setBusinessTypeId(doctorService.getBusinessTypeId());
            log.debug("PatientHallAssembler->convertServiceDTOS,services={}", JsonUtil.toJSONString(services));
            return services;
        }).filter(Objects::nonNull).collect(Collectors.toList())).orElse(Collections.emptyList());
    }

    /**
     * 校验医生号源,由远到近层层判断
     * 规则：离线-->其它日期在线-->当日在线-->现在时刻在线
     *
     * @param hallDoctorStoreDTOS 号源信息
     * @return 号源验证结果
     */
    public static HallStoreVerifyDTO verifyDoctorStoreList(List<HallDoctorStoreDTO> hallDoctorStoreDTOS) {
        // 初始化为离线状态
        HallStoreVerifyDTO hallStoreVerifyDTO = new HallStoreVerifyDTO();
        hallStoreVerifyDTO.setVerifyResult(Boolean.FALSE);
        hallStoreVerifyDTO.setOnlineStatus(HallOnlineStatusEnum.OFF_LINE.getStatus());
        if (CollectionUtil.isEmpty(hallDoctorStoreDTOS)) {
            return hallStoreVerifyDTO;
        }
        hallDoctorStoreDTOS = hallDoctorStoreDTOS.stream().filter(store -> store.getAppointCount() > 0).sorted(Comparator.comparing(HallDoctorStoreDTO::getAppointDate)).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(hallDoctorStoreDTOS)) {
            return hallStoreVerifyDTO;
        }
        // 若存在号源,则某天一定在线,默认取最近的一天
        hallStoreVerifyDTO.setVerifyResult(Boolean.TRUE);
        hallStoreVerifyDTO.setDoctorId(hallDoctorStoreDTOS.get(0).getDoctorId());
        hallStoreVerifyDTO.setOnlineStatus(HallOnlineStatusEnum.ONLINE_OTHER_DAY.getStatus());
        hallStoreVerifyDTO.setOnlineDate(DateUtil.formatDate(hallDoctorStoreDTOS.get(0).getAppointDate(), DATE_FORMAT));
        //专家号 一定是 视频和电话，这个地方返回给前端，标志一下专家号
        hallStoreVerifyDTO.setServiceType(ServiceTypeEnum.PHONE.getId());
        Date currentDate = new Date();
        // 继续判断当天是否存在号源
        for (HallDoctorStoreDTO hallDoctorStoreDTO : hallDoctorStoreDTOS) {
            // 非当天号源直接跳过
            if (!DateUtil.isSameDay(currentDate, hallDoctorStoreDTO.getAppointDate())) {
                continue;
            }
            hallStoreVerifyDTO.setOnlineStatus(HallOnlineStatusEnum.ONLINE_TODAY.getStatus());
            hallStoreVerifyDTO.setOnlineDate(DateUtil.formatDate(currentDate, DATE_FORMAT));
            // 继续判断当前时刻是否存在号源
            for (HallStorePeriodDTO hallStorePeriodDTO : hallDoctorStoreDTO.getPeriodList()) {
                int gtBegin = currentDate.compareTo(hallStorePeriodDTO.getStoreStartTime());
                int ltEnd = currentDate.compareTo(hallStorePeriodDTO.getStoreEndTime());
                // 条件：当前时间大于等于号源开始时间&小于等于号源结束时间
                if (gtBegin >= 0 && ltEnd <= 0) {
                    hallStoreVerifyDTO.setOnlineStatus(HallOnlineStatusEnum.ONLINE_NOW.getStatus());
                    break;
                }
            }
            // 遍历完当天的号源则结束遍历
            break;
        }
        return hallStoreVerifyDTO;
    }

    public static HallStoreTypeEnum hasScheduleService(List<HallDoctorStoreDTO> doctorStoreDTOS) {
        if (CollectionUtil.isEmpty(doctorStoreDTOS)) {
            return null;
        }

        //有电话和视频 返回all,否则返回其中任意一个
        HallStoreTypeEnum phone = null;
        HallStoreTypeEnum video = null;

        for (HallDoctorStoreDTO doctorStoreDTO : doctorStoreDTOS) {
            for (HallStorePeriodDTO item : doctorStoreDTO.getPeriodList()) {
                if (HallStoreTypeEnum.ALL.getScheduleService().equals(item.getScheduleService())) {
                    return HallStoreTypeEnum.ALL;
                }
                if (HallStoreTypeEnum.PHONE.getScheduleService().equals(item.getScheduleService())) {
                    phone = HallStoreTypeEnum.PHONE;
                }
                if (HallStoreTypeEnum.VIDEO.getScheduleService().equals(item.getScheduleService())) {
                    video = HallStoreTypeEnum.VIDEO;
                }

                if (phone != null && video != null) {
                    return HallStoreTypeEnum.ALL;
                }
            }
        }

        if (phone != null) {
            return phone;
        }
        if (video != null) {
            return video;
        }
        return null;
    }

    /**
     * @param doctorRecommendRankDTOS
     * @param doctorClientDTOS
     * @param textDoctorConfigBO
     * @param doctorDiseaseLabelMap   not null
     * @return
     */
    public static List<HallDoctorDTO> convertTextDoctorDTOS(List<DoctorRecommendRankDTO> doctorRecommendRankDTOS, List<DoctorInfoClientDTO> doctorClientDTOS, PatientHallBO.TextDoctorConfigBO textDoctorConfigBO, Map<Long, DoctorDiseaseLabelClientDTO> doctorDiseaseLabelMap) {
        //这个地方不能把ai的排序给干掉了
        Map<String, Integer> sortMap = new HashMap<>();
        for (int i = 0; i < doctorRecommendRankDTOS.size(); i++) {
            sortMap.put(doctorRecommendRankDTOS.get(i).getDoctorId(), i);
        }
        Map<String, DoctorRecommendRankDTO> recommendDoctorMap = Optional.ofNullable(doctorRecommendRankDTOS).map(recommendList -> recommendList.stream().collect(Collectors.toMap(DoctorRecommendRankDTO::getDoctorId, Function.identity(), (k1, k2) -> {
            return k1;
        }))).orElse(Collections.emptyMap());
        List<HallDoctorDTO> resultList = doctorClientDTOS.stream().map(item -> {
            HallDoctorDTO dto = new HallDoctorDTO();
            dto.setDoctorId(item.getDocId());
            // 转换医生信息
            dto.setDoctorInfo(convertDoctorBaseDTO(item));
            // 转换医院及科室信息
            dto.setHospitalInfo(convertHospitalDTO(item));
            // 转换医生擅长信息
            dto.setGoodAtInfo(convertGoodAtDTO(item));
            //转化好评率
            dto.setFeedbackInfo(convertFeedbackInfoDTO(item));
            //转换疾病标签
            dto.setDiseaseLabelInfo(convertDiseaseLabel(item, doctorDiseaseLabelMap));
            // 转换医生服务信息,同时赋值价格
            dto.setServiceList(convertServiceDTOS(item.getDoctorServiceInfoList(), textDoctorConfigBO.getShowList()));
            // 处理价格信息
            if (CollectionUtil.isNotEmpty(dto.getServiceList())) {
                // 按照服务类型排序: 电话-视频,并过滤没有服务
                dto.getServiceList().sort(Comparator.comparing(Services::getServiceTypeId).reversed());
                // 组装价格
                String price = dto.getServiceList().get(0).getCurrentPrice();
                if (price != null) {
                    BigDecimal skuPrice = new BigDecimal(price);
                    dto.setSkuPrice(skuPrice.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
                }
            }
            //设置是否约满
            Integer upper = textDoctorConfigBO.getConcurrencyUpper() == null ? 10 : textDoctorConfigBO.getConcurrencyUpper();
            Integer cuurentCount = recommendDoctorMap.get(String.valueOf(dto.getDoctorId())).getConcurrentNumber();
            cuurentCount = cuurentCount == null ? 0 : cuurentCount;
            dto.setReserveFull((cuurentCount < upper) ? 0 : 1);
            //设置排序
            Integer sortNum = sortMap.get(String.valueOf(dto.getDoctorId()));
            dto.setSortNum(sortNum == null ? 0 : sortNum);
            //设置打卡
            dto.setScheduleOnline(recommendDoctorMap.get(String.valueOf(dto.getDoctorId())).getScheduleOnline());
            return dto;
        }).collect(Collectors.toList());
        Collections.sort(resultList, (i1, i2) -> {
            return i1.getSortNum() - i2.getSortNum();
        });
        return resultList;
    }

    /**
     * @param doctorRecommendRankDTOS
     * @param doctorClientDTOS
     * @param textDoctorConfigBO
     * @param doctorDiseaseLabelMap   not null
     * @return
     */
    public static void buildTextDoctorDTOS(Map<String, Object> configInfo, Map<Long, Boolean> onlineStatus, List<HallDoctorDTO> hallDoctorDTOS, List<DoctorRecommendRankDTO> doctorRecommendRankDTOS, List<DoctorInfoClientDTO> doctorClientDTOS, PatientHallBO.TextDoctorConfigBO textDoctorConfigBO, Map<Long, DoctorDiseaseLabelClientDTO> doctorDiseaseLabelMap) {
        // 医生在线标签配置
        DoctorListUnitBO.TagBO configBo = JsonUtil.parseObject(configInfo.get("onlineTag").toString(), DoctorListUnitBO.TagBO.class);
        //这个地方不能把ai的排序给干掉了
        Map<String, Integer> sortMap = new HashMap<>();
        for (int i = 0; i < doctorRecommendRankDTOS.size(); i++) {
            sortMap.put(doctorRecommendRankDTOS.get(i).getDoctorId(), i);
        }
        Map<String, DoctorRecommendRankDTO> recommendDoctorMap = Optional.ofNullable(doctorRecommendRankDTOS).map(recommendList -> recommendList.stream().collect(Collectors.toMap(DoctorRecommendRankDTO::getDoctorId, Function.identity(), (k1, k2) -> {
            return k1;
        }))).orElse(Collections.emptyMap());
        Map<Long, DoctorInfoClientDTO> doctorDataMap = Optional.ofNullable(doctorClientDTOS).map(recommendList -> recommendList.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity(), (k1, k2) -> {
            return k1;
        }))).orElse(Collections.emptyMap());
        hallDoctorDTOS.forEach(dto -> {

            DoctorInfoClientDTO originData = doctorDataMap.get(dto.getDoctorId());
            if (originData == null) {
                log.info("convertTextDoctorDTOS,没有查到原始医生信息，医生id:{}", dto.getDoctorId());
                return;
            }
            // 转换医生信息
            dto.setDoctorInfo(convertDoctorBaseDTO(originData));
            // 医生在线标签
            Boolean isOnline = onlineStatus.get(originData.getDocId());
            if (Objects.nonNull(isOnline) && isOnline) {
                DoctorTagDTO dt = new DoctorTagDTO();
                BeanUtils.copyProperties(configBo, dt);
                dto.getDoctorInfo().setOnlineTag(dt);
            }
            //划线价格
            dto.setLinePrice(Double.valueOf(configInfo.get("linePrice").toString()));
            //营销标签
            dto.setMarketingTag(configInfo.get("commonMarketingTag").toString());
            // 转换医院及科室信息
            dto.setHospitalInfo(convertHospitalDTO(originData));
            // 转换医生擅长信息
            dto.setGoodAtInfo(convertGoodAtDTO(originData));
            //转化好评率
            dto.setFeedbackInfo(convertFeedbackInfoDTO(originData));
            //转换疾病标签
            if (doctorDiseaseLabelMap != null) {
                dto.setDiseaseLabelInfo(convertDiseaseLabel(originData, doctorDiseaseLabelMap));
            }
            // 转换医生服务信息,同时赋值价格
            dto.setServiceList(convertServiceDTOS(originData.getDoctorServiceInfoList(), textDoctorConfigBO.getShowList()));
            // 处理价格信息
            if (CollectionUtil.isNotEmpty(dto.getServiceList())) {
                // 按照服务类型排序: 电话-视频,并过滤没有服务
                dto.getServiceList().sort(Comparator.comparing(Services::getServiceTypeId).reversed());
                // 组装价格
                String price = dto.getServiceList().get(0).getCurrentPrice();
                if (price != null) {
                    BigDecimal skuPrice = new BigDecimal(price);
                    dto.setSkuPrice(skuPrice.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue());
                }
            }
            //设置是否约满
            Integer upper = textDoctorConfigBO.getConcurrencyUpper() == null ? 10 : textDoctorConfigBO.getConcurrencyUpper();
            Integer cuurentCount = recommendDoctorMap.get(String.valueOf(dto.getDoctorId())).getConcurrentNumber();
            cuurentCount = cuurentCount == null ? 0 : cuurentCount;
            dto.setReserveFull((cuurentCount < upper) ? 0 : 1);
            //设置排序
            Integer sortNum = sortMap.get(String.valueOf(dto.getDoctorId()));
            dto.setSortNum(sortNum == null ? 0 : sortNum);
            //设置打卡
            //dto.setScheduleOnline(recommendDoctorMap.get(String.valueOf(dto.getDoctorId())).getScheduleOnline());
            //屏蔽正在出诊标签
            dto.setScheduleOnline(0);
            return;
        });
        //Collections.sort(resultList,(i1,i2)->{return i1.getSortNum()-i2.getSortNum();});
    }

    /**
     * 转义时间
     * //线上文案：可约xx  改为  最快YY可通话，关于“YY”的展示逻辑如下：
     * //1）如果当天可约，且最近可约时间（通话的起始时间）减去  当前时间 小于等于 60分钟，YY的文案如：30分钟（向下取整）
     * //2）如果当天可约，且最近可约时间（通话的起始时间）减去  当前时间 大于 60分钟，YY的文案如：1.2小时（保留一位小数，向下取一位小数）
     * //3）如果第二天可约，YY的文案为：明天
     * //4）如果第三天可约，YY的文案为：后天
     * //5）如果第4-7天可约，展示为具体日期，YY的文案如：8月25日
     *
     * @return
     */
    public static String setEarlyAvailableTime(String earlyAvailableTimeString) {
        try {
            if (StringUtil.isBlank(earlyAvailableTimeString)) {
                return null;
            }
            LocalDateTime earlyAvailableTime = LocalDateTime.parse(earlyAvailableTimeString, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            LocalDateTime now = LocalDateTime.now();
            Duration betweenDay = Duration.between(now.toLocalDate().atStartOfDay(), earlyAvailableTime.toLocalDate().atStartOfDay());
            Long dayNum = betweenDay.toDays();
            if (dayNum < 0 || dayNum > 6) {
                return null;
            } else if (dayNum >= 3 && dayNum <= 6) {
                return "最快" + earlyAvailableTime.format(DateTimeFormatter.ofPattern("MM月dd日")) + "可通话";
            } else if (dayNum == 2) {
                return "最快后天可通话";
            } else if (dayNum == 1) {
                return "最快明天可通话";
            } else if (dayNum == 0) {
                Duration between = Duration.between(now, earlyAvailableTime);
                long toMinutes = between.toMinutes();
                if (toMinutes > 60) {
                    BigDecimal divide = BigDecimal.valueOf(toMinutes).divide(BigDecimal.valueOf(60), 1, RoundingMode.DOWN);
                    return "最快" + divide + "小时可通话";
                } else {
                    return "最快" + toMinutes + "分钟可通话";
                }
            }
        } catch (Exception e) {
            log.error("PatientHallAssembler->setEarlyAvailableTime,error", e);
        }
        return null;
    }

    /**
     * 处理疾病标签
     *
     * @param hallDoctorDTOS
     * @param doctorClientDTOS
     * @param doctorDiseaseLabelMap
     */
    public static void buildTextDoctorDiseaseLabel(List<HallDoctorDTO> hallDoctorDTOS, List<DoctorInfoClientDTO> doctorClientDTOS, Map<Long, DoctorDiseaseLabelClientDTO> doctorDiseaseLabelMap) {
        Map<Long, DoctorInfoClientDTO> doctorDataMap = Optional.ofNullable(doctorClientDTOS).map(recommendList -> recommendList.stream().collect(Collectors.toMap(DoctorInfoClientDTO::getDocId, Function.identity(), (k1, k2) -> {
            return k1;
        }))).orElse(Collections.emptyMap());
        hallDoctorDTOS.forEach(dto -> {
            DoctorInfoClientDTO originData = doctorDataMap.get(dto.getDoctorId());
            if (originData == null) {
                log.info("convertTextDoctorDTOS,没有查到原始医生信息，医生id:{}", dto.getDoctorId());
                return;
            }
            //转换疾病标签
            if (doctorDiseaseLabelMap != null) {
                dto.setDiseaseLabelInfo(convertDiseaseLabel(originData, doctorDiseaseLabelMap));
            }
            return;
        });
    }


    private static DiseaseLabelInfoDTO convertDiseaseLabel(DoctorInfoClientDTO item, Map<Long, DoctorDiseaseLabelClientDTO> doctorDiseaseLabelMap) {
        DoctorDiseaseLabelClientDTO doctorDiseaseLabelClientDTO = doctorDiseaseLabelMap.get(item.getDocId());
        if (doctorDiseaseLabelClientDTO == null) {
            log.info("convertDiseaseLabel 转化疾病标签,标签数据为空:{}", item.getDocId());
            return null;
        }
        DiseaseLabelInfoDTO diseaseLabelInfoDto = new DiseaseLabelInfoDTO();
        List<DiseaseLabelClientDTO> diseaseLabels = doctorDiseaseLabelClientDTO.getDiseaseLabelClientDTOS().stream().filter(d -> d.getCount() != null && !"全部".equals(d.getDisease())).sorted(Comparator.comparingInt(DiseaseLabelClientDTO::getCount).reversed()).collect(Collectors.toList());
        diseaseLabels = diseaseLabels.size() > DEFAULT_DISEASE_LABELS_SIZE ? diseaseLabels.subList(0, DEFAULT_DISEASE_LABELS_SIZE) : diseaseLabels;
        List<DiseaseLabelDTO> diseaseLabelDtos = Lists.newArrayListWithCapacity(diseaseLabels.size());
        diseaseLabels.forEach(diseaseLabel -> {
            DiseaseLabelDTO diseaseLabelDTO = new DiseaseLabelDTO();
            diseaseLabelDTO.setDisease(diseaseLabel.getDisease());
            String countStr;
            if (Objects.nonNull(diseaseLabel.getCount()) && diseaseLabel.getCount() > 10000) {
                countStr = BigDecimal.valueOf((float) diseaseLabel.getCount() / 10000).setScale(1, BigDecimal.ROUND_HALF_UP) + "万";
            } else {
                countStr = Objects.nonNull(diseaseLabel.getCount()) ? diseaseLabel.getCount().toString() : "0";
            }
            diseaseLabelDTO.setCount(countStr);
            diseaseLabelDtos.add(diseaseLabelDTO);
        });
        diseaseLabelInfoDto.setDiseaseLabels(diseaseLabelDtos);
        return diseaseLabelInfoDto;
    }

    private static FeedbackInfoDTO convertFeedbackInfoDTO(DoctorInfoClientDTO item) {
        return convertFeedbackInfoDTO(item, null);
    }

    private static FeedbackInfoDTO convertFeedbackInfoDTO(DoctorInfoClientDTO item, DoctorAverageResponseTimeService doctorAverageResponseTimeService) {
        if (item == null) {
            return null;
        }
        DoctorFeedbackInfoService doctorFeedbackInfoService = SpringContextHolder.getBean("doctorFeedbackInfoServiceImpl");
        // 处理响应时间
        double responseMinute = -1;
        if (Objects.nonNull(item.getAverageResponseTime())) {
            responseMinute = item.getAverageResponseTime() / 60;
        }
        //处理接诊人数（小于等于4位数，完全展示；大于4位数，展示以万为单位，保留1位小数，如X.X万）
        String receivePatientNumStr = doctorFeedbackInfoService.receivePatientNumProcess(item.getReceivePatientNum());
        FeedbackInfoDTO feedbackInfoDto = new FeedbackInfoDTO();
//        feedbackInfoDto.setAverageResponseTime(responseMinute == -1 ? null : ResponseTimeEnum.getServiceName(responseMinute));
        feedbackInfoDto.setPatientEvaluationRate(doctorFeedbackInfoService.patientEvaluationRateProcess(item.getPatientEvaluationRate()));
        feedbackInfoDto.setReceivePatientNum(receivePatientNumStr);

        if (Objects.nonNull(item.getAverageResponseTime()) && Objects.nonNull(doctorAverageResponseTimeService)) {

            DoctorAverageResponseTimeDTO responseTimeDTO = doctorAverageResponseTimeService.getResponseTimeByDoctorId(item.getDocId());
            feedbackInfoDto.setAverageResponseTimeDTO(responseTimeDTO);
        }

        return feedbackInfoDto;
    }

    /**
     * 判断图文医生的排班
     * 规则：离线-->其它日期在线-->当日在线-->现在时刻在线
     *
     * @param doctorScheduleDetailDtos 排班信息
     * @return
     */
    public static HallStoreVerifyDTO verifyDoctorScheduleList(List<DoctorScheduleDetailDto> doctorScheduleDetailDtos, Integer showEndMinutes) {


        if (CollectionUtil.isEmpty(doctorScheduleDetailDtos)) {
            return null;
        }
        // 判断医生活动时间是否结束
        Date currentDate = new Date();
        //当前时间在排期内
        AtomicReference<Boolean> nowTimeInSchedule = new AtomicReference<>(Boolean.FALSE);
        //showEndMinutes分钟后在排期内
        AtomicReference<Boolean> afterTimeInSchedule = new AtomicReference<>(Boolean.FALSE);
        //当前时间
        LocalTime current = LocalTime.now();
        //30分钟后
        LocalTime afterTime = current.plus(showEndMinutes, ChronoUnit.MINUTES);


        doctorScheduleDetailDtos.forEach(item -> {
            //数据为空,或者时间安排都满足了条件
            if (item == null || (nowTimeInSchedule.get() && afterTimeInSchedule.get())) {
                return;
            }
            if (!HallScheduleStatusEnum.PASS.getStatus().equals(item.getScheduleStatus())) {
                return;
            }
            if (!HallShelfStatusEnum.ONLINE.getStatus().equals(item.getShelfStatus())) {
                return;
            }
            if (!HallStoreTypeEnum.TEXT.getScheduleService().equals(item.getScheduleService())) {
                return;
            }
            //判断是当前并在当前时间段
            if (!TimeUtil.isSameDate(currentDate, item.getScheduleTime())) {
                return;
            }
            List<LocalTime> timeList = parseTimeArr(item.getScheduleTimeInfo());
            if (CollectionUtil.isEmpty(timeList)) {
                return;
            }
            if (!nowTimeInSchedule.get()) {
                for (int i = 0; i < timeList.size(); i = i + 2) {
                    if (current.compareTo(timeList.get(i)) >= 0 && current.compareTo(timeList.get(i + 1)) <= 0) {
                        log.info("PatientHallAssembler#check,返回true,{},{}", timeList.get(i), timeList.get(i + 1));
                        nowTimeInSchedule.set(Boolean.TRUE);
                    }
                }
            }

            if (!afterTimeInSchedule.get()) {
                for (int i = 0; i < timeList.size(); i = i + 2) {
                    if (afterTime.compareTo(timeList.get(i)) >= 0 && afterTime.compareTo(timeList.get(i + 1)) <= 0) {
                        log.info("PatientHallAssembler#check,返回true,{},{}", timeList.get(i), timeList.get(i + 1));
                        afterTimeInSchedule.set(Boolean.TRUE);
                    }
                }
            }

        });
        //时间安排不满足条件则返回空
        if (!nowTimeInSchedule.get() || !afterTimeInSchedule.get()) {
            return null;
        }

        // 初始化为离线状态
        HallStoreVerifyDTO hallStoreVerifyDTO = new HallStoreVerifyDTO();
        hallStoreVerifyDTO.setVerifyResult(Boolean.TRUE);
        hallStoreVerifyDTO.setDoctorId(doctorScheduleDetailDtos.get(0).getDoctorId());
        hallStoreVerifyDTO.setOnlineStatus(HallOnlineStatusEnum.ONLINE_NOW.getStatus());
        hallStoreVerifyDTO.setOnlineDate(DateUtil.formatDate(currentDate, DATE_FORMAT));
        hallStoreVerifyDTO.setServiceType(ServiceTypeEnum.IMAGE_TEXT.getId());
        return hallStoreVerifyDTO;
    }


    /**
     * 从参数中解析数 localTime
     * ["13:00-15:00"]
     *
     * @param timeParam
     * @return
     */
    public static List<LocalTime> parseTimeArr(String timeParam) {
        if (StringUtil.isBlank(timeParam)) {
            return null;
        }
        List<String> duraList = JsonUtil.parseArray(timeParam, String.class);
        List<LocalTime> returnList = new ArrayList<>();
        for (String durtion : duraList) {
            List<LocalTime> itemList = TimeUtil.parseTimeArr(durtion, TIME_FORMAT_STR);
            if (itemList == null) {
                continue;
            }
            returnList.addAll(itemList);
        }
        //如果list数据不是偶数，返回null;
        if (returnList.size() % 2 != 0) {
            return null;
        }
        return returnList;
    }

}

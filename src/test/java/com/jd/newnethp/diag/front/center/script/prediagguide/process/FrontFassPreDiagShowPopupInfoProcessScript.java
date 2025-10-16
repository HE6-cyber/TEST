//package com.jd.newnethp.diag.front.center.script.prediagguide.process;
//
//import com.alibaba.fastjson.JSONObject;
//import com.jd.medicine.base.common.spring.service.JimRedisService;
//import com.jd.medicine.base.common.util.CollectionUtil;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.medicine.reservation.center.export.domain.SchedulePlanDTO;
//import com.jd.medicine.reservation.center.export.domain.ScheduleQueryDTO;
//import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
//import com.jd.newnethp.diag.front.center.common.utils.RxClientUtil;
//import com.jd.newnethp.diag.front.center.common.utils.TimePeriodUtil;
//import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
//import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
//import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorAverageResponseTimeDTO;
//import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
//import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
//import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
//import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryDoctorDiagNumExportRpc;
//import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImQueryExportRpc;
//import com.jd.newnethp.diag.front.center.service.rpc.doctor.ActiveDoctorExportRpc;
//import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
//import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorWorkStatusExportServiceRpc;
//import com.jd.newnethp.diag.front.center.service.rpc.review.NewUserDirectionalDiagServiceExportRpc;
//import com.jd.newnethp.diag.review.center.export.dto.DirectionalDiagNewUserDataDTO;
//import com.jd.newnethp.in.diag.export.diaglist.dto.DoctorDiagNumDto;
//import com.jd.newnethp.in.diag.export.diaglist.param.DoctorDiagNumParam;
//import com.jd.newnethp.in.diag.export.im.dto.PatientDoctorRelationPinDTO;
//import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
//import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
//import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
//import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.NethpDoctorResourceQueryClientParam;
//import com.jdh.nethp.doctor.base.client.dto.doctorinfo.resource.reception.PatientRequirementsDTO;
//import com.jdh.nethp.doctor.base.client.dto.doctorinfo.resource.reception.ReceptionRequirementsDTO;
//import com.jdh.nethp.doctor.diag.client.doctorstatus.dto.BusyIdleDto;
//import com.jdh.nethp.doctor.diag.client.doctorstatus.dto.BusyIdleTimeConfigDto;
//import com.jdh.nethp.doctor.diag.client.doctorstatus.param.BusyIdleParam;
//import groovy.lang.Binding;
//import org.apache.commons.lang3.StringUtils;
//
//import javax.annotation.Resource;
//import java.math.BigDecimal;
//import java.time.Instant;
//import java.time.LocalDateTime;
//import java.time.LocalTime;
//import java.time.ZoneId;
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//import java.util.concurrent.CompletableFuture;
//import java.util.concurrent.TimeUnit;
//
///**
// * 查询预问诊预期管理增强PopupInfo详细信息
// *
// * @Author liuxiaoye9
// * @Date 2025/01/06
// * @Description:
// * @Version 1.0
// * 迁移至com.jd.newnethp.diag.front.center.service.script.prediagpopups.FrontFassPreDiagShowPopupInfoProcessScript
// */
//public class FrontFassPreDiagShowPopupInfoProcessScript extends SingletonScript {
//
//    /**
//     * 用于查询医患PIN的10001单的RPC接口。
//     */
//    @Resource
//    private ImQueryExportRpc imQueryExportRpc;
//
//    /**
//     * 医生信息
//     */
//    @Resource
//    private DoctorSearchRpc doctorSearchRpc;
//
//    /**
//     * 查询工作状态
//     */
//    @Resource
//    private ActiveDoctorExportRpc activeDoctorExportRpc;
//
//    /**
//     * 医生待接诊等待时间
//     */
//    @Resource
//    private ImQueryDoctorDiagNumExportRpc imQueryDoctorDiagNumExportRpc;
//
//    /**
//     * 排班查询
//     */
//    @Resource
//    private DoctorScheduleHallRpc doctorScheduleHallRpc;
//
//    /**
//     * 医生忙碌状态服务
//     */
//    @Resource
//    private DoctorWorkStatusExportServiceRpc doctorWorkStatusExportServiceRpc;
//
//    /**
//     * 缓存
//     */
//    @Resource
//    private JimRedisService jimRedisService;
//
//    /**
//     * 医生平均响应时间处理服务
//     */
//    @Resource
//    private DoctorAverageResponseTimeService doctorAverageResponseTimeService;
//
//    /**
//     * 根据用户PIN和时间范围查询用户下的定向问诊数据
//     */
//    @Resource
//    private NewUserDirectionalDiagServiceExportRpc newUserDirectionalDiagServiceExportRpc;
//
//    /**
//     * 试金石
//     */
//    @Resource
//    private GrayscaleService grayscaleService;
//
//    @Override
//    public Object run(Binding binding) {
//        logger.info("FrontFassPreDiagShowPopupInfoProcessScript-->入参param={}", JsonUtil.toJSONString(binding));
//        JSONObject jsonObject = new JSONObject(binding.getVariables());
//        // 返回结果
//        Map<String, Object> result = new HashMap<>();
//        String userPin = (String) binding.getVariable("pin");
//        if (Objects.isNull(userPin)) {
//            return null;
//        }
//        Long doctorId = (Long) binding.getVariable("doctorId");
//        if (Objects.isNull(doctorId)||doctorId<=0) {
//            // 兼容下前端传进来的doctorId为空 需要取id的情况
//            String doctorIdStr = (String) binding.getVariable("id");
//            logger.info("FrontFassPreDiagShowPopupInfoProcessScript-doctorId为空->userPin={},id={}", userPin,doctorIdStr);
//            if(StringUtils.isBlank(doctorIdStr)){
//                return null;
//            }
//            doctorId = Long.valueOf(doctorIdStr);
//            if(doctorId<=0){
//                return null;
//            }
//        }
//        String businessScene = jsonObject.getString("inquiryGuideScene");
//        String isShowPreManageFlag = jsonObject.getString("isShowPreManageFlag");
//        // 判断isShowPreManageFlag是否等于1  如果等于1 是定向推荐这个里的弹窗信息  兼容没有inquiryGuidScene的场景 默认当68处理
//        if(StringUtils.isNotBlank(isShowPreManageFlag) && "1".equals(isShowPreManageFlag)){
//            logger.info("FrontFassPreDiagShowPopupInfoProcessScript-->userPin={},isShowPreManageFlag={}默认当68处理", userPin,isShowPreManageFlag);
//            businessScene="68";
//        }
//        String serviceTypeId = jsonObject.getString("serviceTypeId");
//        boolean isPhoneOrVideoFlag = false;
//        // 判断是电话和视频的预问诊
//        if(StringUtils.isNotBlank(serviceTypeId) && ("2".equals(serviceTypeId)||"3".equals(serviceTypeId))){
//            isPhoneOrVideoFlag= true ;
//        }else{
//            if (Objects.isNull(businessScene)) {
//                return null;
//            }
//            // 判断场景值是否符合展示就诊提示
//            if (!"68,70".contains(businessScene)) {
//                logger.info("FrontFassPreDiagShowPopupInfoProcessScript-->场景值不符合展示就诊提示userPin={}", userPin);
//                return null;
//            }
//        }
//
//        // 查询医生信息
//        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
//        doctorDetailClientParam.setDoctorId(doctorId);
//        doctorDetailClientParam.setTenantId((String) binding.getVariable("tenantType"));
//        doctorDetailClientParam.setStatus(-1);
//        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = doctorSearchRpc.queryDoctorBaseInfoByDocId(doctorDetailClientParam, RxClientUtil.getNhpClientInfo());
//        if (null==doctorBaseInfoClientDTO || 0 == doctorBaseInfoClientDTO.getStatus()) {
//            result.put("doctorBottomInfo", "该医生已注销");
//        }
//
//        //1=【接诊时长】，2=【接诊要求】，4=【忙碌】，6=【待接诊超3提示】，7=【门诊中提示】，8=【夜间提示】"
//        Set<Integer> typeValueSet = new HashSet<>();
//        // 判断是否符合预期管理展示的条件
//        boolean preManageInfo = false;
//        int preManageFlag=0;
//        int waitReplyNum=0;
//        String personDayAverageDuration = null;
//        Integer businessFlag =null;
//
//        boolean busyStatus = false;
//        // 试金石
//        PageABTestDTO pageABTestDTO = new PageABTestDTO();
//        pageABTestDTO.setPageName("oneHourTwo");
//        pageABTestDTO.setPin(userPin);
//        pageABTestDTO.setBoolDefaultValue(false);
//        PageTouchstoneResult pageTouchstoneResultQianren = grayscaleService.pageTouchstone(pageABTestDTO);
//        BusyIdleDto busyIdleDto = new BusyIdleDto();
//        if(!isPhoneOrVideoFlag && !"70".contains(businessScene)) {
//            // BF继续
//            logger.info("DiagEventOverTimeWaitSendCouponListener-->dealMessage,userPin={}命中试金石，直接空消费",userPin );
//            // 查医生的忙碌状态
//            BusyIdleParam busyIdleParam = new BusyIdleParam();
//            busyIdleParam.setDoctorPin(doctorBaseInfoClientDTO.getPin());
//            busyIdleParam.setTenantType(doctorBaseInfoClientDTO.getTenantId());
//            busyIdleDto = doctorWorkStatusExportServiceRpc.queryDoctorCurrentBusyTime(busyIdleParam);
//            if(null!=busyIdleDto && CollectionUtil.isNotEmpty(busyIdleDto.getTodayBusyTime())){
//                long nowTime = System.currentTimeMillis();
//                for (BusyIdleTimeConfigDto busyIdleTimeConfigDto : busyIdleDto.getTodayBusyTime()){
//                    // 判断当前时间在忙碌时间内不
//                    if(nowTime <=busyIdleTimeConfigDto.getEndTime() && nowTime >=busyIdleTimeConfigDto.getStartTime()){
//                        busyStatus = true;
//                        typeValueSet.add(4);
//                        break;
//                    }
//                }
//            }
//            logger.info("FrontFassPreDiagShowPopupInfoProcessScript-busyStatus:{}", busyStatus);
//        }
//
//        // 忙碌的
//        if(busyStatus && !"70".contains(businessScene)){
//            // 设置忙碌展示的信息
//            result.put("busyTitleInfo", "医生忙碌中，无法及时接诊");
//            result.put("busyDetailTimeUnit", "忙碌时段：");
//            List<String > busyDetailTimeUnitList = new ArrayList<>();
//            // 创建一个时间段列表
//            List<TimePeriodUtil> timePeriods = new ArrayList<>();
//            for (BusyIdleTimeConfigDto busyIdleTimeConfigDto : busyIdleDto.getTodayBusyTime()){
//                if(busyIdleTimeConfigDto.getStartTime()==null || busyIdleTimeConfigDto.getEndTime()==null){
//                    continue;
//                }
//                // 判断时间是否已过期
//                if(busyIdleTimeConfigDto.getEndTime().compareTo(System.currentTimeMillis())<0){
//                    continue;
//                }
//                // 转换为 LocalDateTime（使用系统默认时区）
//                LocalDateTime dateTimeStart = Instant.ofEpochMilli(busyIdleTimeConfigDto.getStartTime())
//                        .atZone(ZoneId.systemDefault())
//                        .toLocalDateTime();
//                // 转换为 LocalDateTime（使用系统默认时区）
//                LocalDateTime dateTimeEnd = Instant.ofEpochMilli(busyIdleTimeConfigDto.getEndTime())
//                        .atZone(ZoneId.systemDefault())
//                        .toLocalDateTime();
//                // 要检查的时间段
//                TimePeriodUtil targetPeriod = new TimePeriodUtil(dateTimeStart,dateTimeEnd);
//                // 检查时间段列表中是否包含这个时间段
//                boolean isNotContained = true;
//                if(CollectionUtil.isNotEmpty(timePeriods)){
//                    for (TimePeriodUtil period : timePeriods) {
//                        if (period.contains(targetPeriod)) {
//                            isNotContained = false;
//                            break;
//                        }
//                        if(targetPeriod.contains(period)){
//                            timePeriods.remove(period);
//                            break;
//                        }
//                    }
//                    if(!isNotContained){
//                        continue;
//                    }
//                }
//                timePeriods.add(new TimePeriodUtil(dateTimeStart,dateTimeEnd));
//            }
//
//            if(CollectionUtil.isNotEmpty(timePeriods)){
//
//                // 按起始时间排序
//                timePeriods.sort(Comparator.comparing(TimePeriodUtil::getStartTime));
//                // 合并重叠的时间段
//                List<TimePeriodUtil> timePeriodsNew = new ArrayList<>();
//                TimePeriodUtil prev = timePeriods.get(0);
//                for (int i = 1; i < timePeriods.size(); i++) {
//                    TimePeriodUtil curr = timePeriods.get(i);
//                    if (prev.getEndTime().equals(curr.getStartTime())) {
//                        // 合并
//                        prev = new TimePeriodUtil(prev.getStartTime(), curr.getEndTime());
//                    } else {
//                        timePeriodsNew.add(prev);
//                        prev = curr;
//                    }
//                }
//                timePeriodsNew.add(prev);
//
//                for (TimePeriodUtil timePeriodUtil : timePeriodsNew){
//                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM月dd日 HH:mm");
//                    String format1 = timePeriodUtil.getStartTime().format(formatter);
//                    String format2 = timePeriodUtil.getEndTime().format(formatter);
//                    busyDetailTimeUnitList.add(format1+" 至 "+format2);
//                }
//            }
//
//            result.put("busyDetailTimeUnitList",busyDetailTimeUnitList);
//            if(CollectionUtil.isNotEmpty(busyDetailTimeUnitList)){
//                // 给前端返回preManage 1代表展示忙碌的  ，2代表展示平均等待时长的
//                result.put("preManage",1);
//                typeValueSet.add(4);
//                preManageInfo=true;
//                if(null!=pageTouchstoneResultQianren && null!=pageTouchstoneResultQianren.getBuriedStr()){
//                    // 增加棱镜埋点
//                    result.put("touchstone_expids",pageTouchstoneResultQianren.getBuriedStr());
//                }
//            }
//            String busyTime="";
//            try{
//                // 获取当前时段忙碌的截止时间
//                if(CollectionUtil.isNotEmpty(busyIdleDto.getTodayBusyTime())){
//                    BusyIdleTimeConfigDto busyIdleTimeConfigDto = busyIdleDto.getTodayBusyTime().get(0);
//                    if(null!=busyIdleTimeConfigDto.getEndTime()){
//                        LocalDateTime dateTime = LocalDateTime.ofInstant(
//                                Instant.ofEpochMilli(busyIdleTimeConfigDto.getEndTime()),
//                                ZoneId.systemDefault()
//                        );
//                        busyTime = dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))+"前";
//                    }
//                }
//            } catch (Throwable e) {
//                logger.error("PreDiagShowPopupInfoProcessScript.busyTime is error", e);
//            }
//            result.put("buttonUpTipsInfo", busyTime+doctorBaseInfoClientDTO.getProfessionTypeName()+"忙碌，下单后请耐心等待");
//            result.put("busyBottomInfo","在医生非忙碌时段，会及时通知医生接诊，请您耐心等待（超72小时未接诊将自动退款）");
//            // 缓存 为了问诊结束时候发优惠券的判断 且没有触发忙碌/平均等待时长两个弹框的逻辑  https://joyspace.jd.com/pages/e8Hn0XZLBmyA9BqZG1m8
//            jimRedisService.setEx(RedisConstant.PRE_DIAG_SHOW_POPUP_PREFIX+userPin+doctorId, "1", 1, TimeUnit.HOURS);
//        }else if(!isPhoneOrVideoFlag && !"70".contains(businessScene)){
//            // 查询是否有10001的单子  2||3有
//            businessFlag = getPreDiagHaveAfterDiagType(doctorBaseInfoClientDTO.getPin(), userPin);
//            // 判断是否在黑名单中 支持按医生id黑名单屏蔽，在黑名单中的医生，患者端无论什么情况都不展示
//            String blackDcotorList = "123123123,412915713747,342212596102,178910128806,366613599412,403013941282,172410071603,375113708213,270511224595,266311101874,191610221225,376313735284,377513741705,4245120990818,4392124700007,268511174425,4396124735224,276811321051,178510119627,375913742012,198410295685,350712757594,283011503913,423198356171,4374124612875,409413993818,273211257172,258710982263,354813056483,278311354255,176010086436 ,371913707255,409414006183,4394124717236,373613726075";
//            if(blackDcotorList.contains(doctorId.toString())){
//                logger.info("PreDiagShowPopupInfoProcessScript-->在黑名单中的医生={}，患者端无论什么情况都不展示提示userPin={}",doctorId, userPin);
//            }else{
//                if (null != businessFlag && (businessFlag == 2 || businessFlag == 3)) {
//                    logger.info("PreDiagShowPopupInfoProcessScript-->有10001的单子，预期管理模块不展示-userPin={}", userPin);
//                    // 不展示预期管理
//                    preManageInfo = false;
//                } else {
//                    // 当医患不存在报到关系10001，校验医生是否在线
//                    Boolean onlineFlag = activeDoctorExportRpc.getActiveDoctorStatisticalDTOByDocId(doctorBaseInfoClientDTO.getDoctorId());
//                    // 2.如果上面条件没满足 获取查医生当前时段平均等待时长接口的返回值 判断医生当前时段平均等待时长是否≥3h
//                    // 异步查医生当前时段平均等待时长接口
//                    Long finalDoctorId = doctorId;
//                    CompletableFuture<DoctorAverageResponseTimeDTO> doctorTwReceptDiagDurationDTOFuture = CompletableFuture.supplyAsync(() -> doctorAverageResponseTimeService.getResponseTimeByDoctorId(finalDoctorId));
//                    DoctorAverageResponseTimeDTO doctorTwReceptDiagDurationDTO = null;
//                    try {
//                        doctorTwReceptDiagDurationDTO = doctorTwReceptDiagDurationDTOFuture.get(500, TimeUnit.MILLISECONDS);
//                    } catch (Throwable e) {
//                        logger.error("PreDiagShowPopupInfoProcessScript.doctorTwReceptDiagDurationDTO is error", e);
//                    }
//                    logger.info("PreDiagShowPopupInfoProcessScript-->pin={},异步获取doctorTwReceptDiagDurationDTO={}", userPin,JSONObject.toJSONString(doctorTwReceptDiagDurationDTO));
//                    if (doctorTwReceptDiagDurationDTO != null) {
//                        // 下游接口可能没有返回这个字段
//                        if (doctorTwReceptDiagDurationDTO.getAverageResponseTime() == null) {
//                            // 不展示预期管理
//                            preManageInfo = false;
//                            doctorTwReceptDiagDurationDTO = new DoctorAverageResponseTimeDTO();
//                            doctorTwReceptDiagDurationDTO.setAverageResponseTime("8");
//                            personDayAverageDuration = doctorTwReceptDiagDurationDTO.getAverageResponseTime();
//                            doctorTwReceptDiagDurationDTO.setResponseMinute(480.00);
//                            result.put("responseMinute", doctorTwReceptDiagDurationDTO.getResponseMinute());
//                            doctorTwReceptDiagDurationDTO.setTimeUnit("小时");
//                        } else {
//                            personDayAverageDuration = doctorTwReceptDiagDurationDTO.getAverageResponseTime();
//                            result.put("responseMinute", doctorTwReceptDiagDurationDTO.getResponseMinute());
//                        }
//                    }else{
//                        doctorTwReceptDiagDurationDTO = new DoctorAverageResponseTimeDTO();
//                        doctorTwReceptDiagDurationDTO.setAverageResponseTime("8");
//                        personDayAverageDuration = doctorTwReceptDiagDurationDTO.getAverageResponseTime();
//                        doctorTwReceptDiagDurationDTO.setResponseMinute(480.00);
//                        result.put("responseMinute", doctorTwReceptDiagDurationDTO.getResponseMinute());
//                        doctorTwReceptDiagDurationDTO.setTimeUnit("小时");
//                    }
//                    // int flag =3;
//                    int flag = timeJudge();
//                    // 判断当医生不在黑名单、医患没有报到关系时，如果患者是“定向新”:
//                    // 医生在线&医生当前时段平均响应时长≤15分钟时，不展示预期管理
//                    // 其他情况，都需要展示预期管理 https://joyspace.jd.com/pages/9E4zahH5FUlfu32PYjWO
//                    // 判断患者是否是预问诊定向新 :近365天，已成交的定向问诊订单≤1的用户。
//                    DirectionalDiagNewUserDataDTO directionalDiagNewUserDataDTO = new DirectionalDiagNewUserDataDTO();
//                    directionalDiagNewUserDataDTO.setUserPin(userPin);
//                    List<DirectionalDiagNewUserDataDTO> directionalDiagNewUserDataDTOS = newUserDirectionalDiagServiceExportRpc.queryPreDirectionalDiagListByUserPin(directionalDiagNewUserDataDTO);
//                    // 当患者不是“定向新”时，逻辑同当前已有的逻辑
//                    if(CollectionUtil.isNotEmpty(directionalDiagNewUserDataDTOS) && directionalDiagNewUserDataDTOS.size()>1){
//                        if (onlineFlag) {
//                            // 不展示预期管理
//                            preManageInfo = false;
//                        } else {
//                            // 医生不在线，则根据以下条件按或关系判断，满足条件就展示  多线程执行
//                            logger.info("PreDiagShowPopupInfoProcessScript-->pin={},异步调用接口开始时间={}", userPin,System.currentTimeMillis());
//                            if (doctorTwReceptDiagDurationDTO.getResponseMinute()>180) {
//                                typeValueSet.add(1);
//                                logger.info("PreDiagShowPopupInfoProcessScript-->pin={},医生当前时段平均等待时长≥3h,preManageInfo=true", userPin);
//                                // 展示预期管理
//                                preManageInfo = true;
//                            }
//                            // 异步查医生当前待接诊订单数量接口
//                            DoctorDiagNumParam doctorDiagNumParam = buildQueryTabelCountParam(doctorBaseInfoClientDTO);
//                            CompletableFuture<DoctorDiagNumDto> doctorDiagNumDtoFuture = CompletableFuture.supplyAsync(() -> imQueryDoctorDiagNumExportRpc.queryTabelCount(doctorDiagNumParam));
//                            // 异步查医生门诊加号设置的出诊时间接口
//                            logger.info("PreDiagShowPopupInfoProcessScript-timeJudge->flag={}", flag);
//                            ScheduleQueryDTO queryDTO = buildQuerySchedulePlanParam(doctorId,doctorBaseInfoClientDTO,flag);
//                            CompletableFuture<List<SchedulePlanDTO>> schedulePlanDTOSFuture = CompletableFuture.supplyAsync(() -> doctorScheduleHallRpc.getSchedulePlanByDoctorId(queryDTO));
//                            logger.info("PreDiagShowPopupInfoProcessScript-->pin={},异步调用接口完成时间={}", userPin,System.currentTimeMillis());
//
//                            // 1.当前时段是0-5点间
//                            if (flag ==3) {
//                                logger.info("PreDiagShowPopupInfoProcessScript-->pin={},当前时段是0-5点间,preManageInfo=true", userPin);
//                                // 展示预期管理
//                                typeValueSet.add(8);
//                                preManageInfo = true;
//                            }
//                            // 2. 如果上面条件没满足 继续判断医生当前已存在≥3个待接诊订单
//                            if(!preManageInfo){
//                                DoctorDiagNumDto doctorDiagNumDto=null;
//                                try{
//                                    doctorDiagNumDto = doctorDiagNumDtoFuture.get(500, TimeUnit.MILLISECONDS);
//                                } catch (Throwable e) {
//                                    logger.error("PreDiagShowPopupInfoProcessScript.doctorDiagNumDtoFuture is error", e);
//                                }
//                                logger.info("PreDiagShowPopupInfoProcessScript-->pin={},异步获取doctorDiagNumDto={}", userPin,JSONObject.toJSONString(doctorDiagNumDto));
//                                if(null!=doctorDiagNumDto){
//                                    if(doctorDiagNumDto.getWaitReplyNum()!=null && doctorDiagNumDto.getWaitReplyNum()>=3){
//                                        logger.info("PreDiagShowPopupInfoProcessScript-->pin={},医生当前已存在≥3个待接诊订单,preManageInfo=true", userPin);
//                                        typeValueSet.add(6);
//                                        // 展示预期管理
//                                        preManageInfo = true;
//                                        preManageFlag = 1;
//                                        waitReplyNum = doctorDiagNumDto.getWaitReplyNum();
//                                    }
//                                }
//                            }
//
//                            // 3.如果上面条件没满足 继续判断当前时段在医生门诊加号设置的出诊时间内
//                            if(!preManageInfo) {
//                                List<SchedulePlanDTO> schedulePlanDTOS = null;
//                                try {
//                                    schedulePlanDTOS = schedulePlanDTOSFuture.get(500, TimeUnit.MILLISECONDS);
//                                } catch (Throwable e) {
//                                    logger.error("PreDiagShowPopupInfoProcessScript.schedulePlanDTOSFuture is error", e);
//                                }
//                                logger.info("PreDiagShowPopupInfoProcessScript-->pin={},异步获取schedulePlanDTOS={}", userPin,JSONObject.toJSONString(schedulePlanDTOS));
//                                if (CollectionUtil.isNotEmpty(schedulePlanDTOS)) {
//                                    // 判断当前在该需求里属于什么时间段
//                                    int flag1 = timeThisDurationJudge();
//                                    for (SchedulePlanDTO schedulePlanDTO : schedulePlanDTOS){
//                                        if(schedulePlanDTO.getSegment()!=null){
//                                            if(schedulePlanDTO.getSegment().equals(flag1) && schedulePlanDTO.getTimeUnitCurrStock()>0){
//                                                logger.info("PreDiagShowPopupInfoProcessScript-->pin={},医生doctorId={}当前时段在医生门诊加号设置的出诊时间内,preManageInfo=true", userPin, doctorId);
//                                                // 展示预期管理
//                                                typeValueSet.add(7);
//                                                preManageInfo = true;
//                                                preManageFlag = 2;
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//
//                            // 展示预期管理信息
//                            if(preManageInfo) {
//                                // 预期管理信息-平均等待时长信息
//                                if(personDayAverageDuration != null){
//                                    BigDecimal paramResponseMinute = new BigDecimal(personDayAverageDuration);
//                                    result.put("averageWaitDurationTime", paramResponseMinute);
//                                    result.put("averageWaitDurationTimeUnit", doctorTwReceptDiagDurationDTO.getTimeUnit());
//                                    result.put("buttonUpTipsInfo","平均等待时长"+paramResponseMinute+doctorTwReceptDiagDurationDTO.getTimeUnit()+"，下单后请耐心等待");
//                                }
//                                if(preManageFlag==1 && waitReplyNum>0){
//                                    result.put("bottomTipsInfo0",  doctorBaseInfoClientDTO.getProfessionTypeName()+"已有"+ waitReplyNum+"个未接诊订单。");
//                                    result.put("buttonUpTipsInfo",doctorBaseInfoClientDTO.getProfessionTypeName()+"有"+ waitReplyNum+"个待接诊，下单后请耐心等待");
//                                }
//                                // 给前端返回preManage 1代表展示忙碌的，2代表展示平均等待时长的
//                                result.put("preManage",2);
//                                if(preManageFlag==2){
//                                    // 预期管理信息-底部提示文案
//                                    result.put("bottomTipsInfo0",  doctorBaseInfoClientDTO.getProfessionTypeName()+"今天在门诊值班。");
//                                }
//                                // 记录平均等待时长的弹窗缓存 为了问诊结束时候发优惠券的判断 且没有触发忙碌/平均等待时长两个弹框的逻辑  https://joyspace.jd.com/pages/e8Hn0XZLBmyA9BqZG1m8
//                                jimRedisService.setEx(RedisConstant.PRE_DIAG_SHOW_POPUP_PREFIX+userPin+doctorId, "1", 1, TimeUnit.HOURS);
//                                result.put("bottomTipsInfo1", doctorBaseInfoClientDTO.getProfessionTypeName()+"日常有线下临床工作，可能回复稍有延迟，感谢您的谅解和耐心等待（超72小时未接诊将为您自动退费）");
//                                // 判断是否是夜间的时段，
//                                if(flag==3){
//                                    String bottomTipsInfo0 = (String) result.get("bottomTipsInfo0");
//                                    if(StringUtils.isNotBlank(bottomTipsInfo0)){
//                                        result.put("bottomTipsInfo0",  bottomTipsInfo0+"夜间服务提醒：");
//                                    }else{
//                                        result.put("bottomTipsInfo0",  "夜间服务提醒：");
//                                    }
//                                    result.put("bottomTipsInfo1", "夜间"+doctorBaseInfoClientDTO.getProfessionTypeName()+"回复可能稍有延迟，如病情紧急建议您及时线下就诊，感谢您的谅解和耐心等待。（超72小时未接诊将为您自动退费）");
//                                    result.put("buttonUpTipsInfo","夜间医生响应较慢，请您耐心等待");
//                                }
//                            }else{
//                                preManageInfo=false;
//                            }
//                        }
//                    }else{
//                        // 属于预问诊定向新 医生在线&医生当前时段平均响应时长≤15分钟时，不展示预期管理
//                        double responseMinute = (double) result.get("responseMinute");
//                        if(onlineFlag && null!=result.get("responseMinute") && responseMinute<=15){
//                            logger.info("PreDiagShowPopupInfoProcessScript定向新-->pin={},医生当前时段平均等待时长<=15分,preManageInfo=false", userPin);
//                            // 不展示预期管理
//                            preManageInfo = false;
//                        }else if(!onlineFlag || ((null==result.get("responseMinute") || responseMinute>15)) ){
//                            preManageInfo = true;
//                            // 异步查医生当前待接诊订单数量接口
//                            DoctorDiagNumParam doctorDiagNumParam = buildQueryTabelCountParam(doctorBaseInfoClientDTO);
//                            CompletableFuture<DoctorDiagNumDto> doctorDiagNumDtoFuture = CompletableFuture.supplyAsync(() -> imQueryDoctorDiagNumExportRpc.queryTabelCount(doctorDiagNumParam));
//                            // 异步查医生门诊加号设置的出诊时间接口
//                            logger.info("PreDiagShowPopupInfoProcessScript定向新-timeJudge->flag={}", flag);
//                            ScheduleQueryDTO queryDTO = buildQuerySchedulePlanParam(doctorId,doctorBaseInfoClientDTO,flag);
//                            CompletableFuture<List<SchedulePlanDTO>> schedulePlanDTOSFuture = CompletableFuture.supplyAsync(() -> doctorScheduleHallRpc.getSchedulePlanByDoctorId(queryDTO));
//                            logger.info("PreDiagShowPopupInfoProcessScript定向新-->pin={},异步调用接口完成时间={}", userPin,System.currentTimeMillis());
//                            // 定向新的情况下 判断是否拿到了最终要展示的预期管理信息
//                            boolean haveResult =false;
//                            // 预期管理信息-平均等待时长信息
//                            if(personDayAverageDuration != null){
//                                typeValueSet.add(1);
//                                BigDecimal paramResponseMinute = new BigDecimal(personDayAverageDuration);
//                                result.put("averageWaitDurationTime", paramResponseMinute);
//                                result.put("averageWaitDurationTimeUnit", doctorTwReceptDiagDurationDTO.getTimeUnit());
//                                result.put("buttonUpTipsInfo","平均等待时长"+paramResponseMinute+doctorTwReceptDiagDurationDTO.getTimeUnit()+"，下单后请耐心等待");
//                            }
//
//                            // 1.当前时段是0-5点间
//                            if (flag ==3) {
//                                logger.info("PreDiagShowPopupInfoProcessScript定向新-->pin={},当前时段是0-5点间,preManageInfo=true", userPin);
//                                // 展示预期管理
//                                typeValueSet.add(8);
//                                haveResult = true;
//                            }
//                            // 2. 如果上面条件没满足 继续判断医生当前已存在≥3个待接诊订单
//                            if(!haveResult){
//                                DoctorDiagNumDto doctorDiagNumDto=null;
//                                try{
//                                    doctorDiagNumDto = doctorDiagNumDtoFuture.get(500, TimeUnit.MILLISECONDS);
//                                } catch (Throwable e) {
//                                    logger.error("PreDiagShowPopupInfoProcessScript.doctorDiagNumDtoFuture is error", e);
//                                }
//                                logger.info("PreDiagShowPopupInfoProcessScript定向新-->pin={},异步获取doctorDiagNumDto={}", userPin,JSONObject.toJSONString(doctorDiagNumDto));
//                                if(null!=doctorDiagNumDto){
//                                    if(doctorDiagNumDto.getWaitReplyNum()!=null && doctorDiagNumDto.getWaitReplyNum()>=3){
//                                        logger.info("PreDiagShowPopupInfoProcessScript定向新-->pin={},医生当前已存在≥3个待接诊订单,preManageInfo=true", userPin);
//                                        // 展示预期管理
//                                        haveResult = true;
//                                        typeValueSet.add(6);
//                                        preManageFlag = 1;
//                                        waitReplyNum = doctorDiagNumDto.getWaitReplyNum();
//                                    }
//                                }
//                            }
//
//                            // 3.如果上面条件没满足 继续判断当前时段在医生门诊加号设置的出诊时间内
//                            if(!haveResult) {
//                                List<SchedulePlanDTO> schedulePlanDTOS = null;
//                                try {
//                                    schedulePlanDTOS = schedulePlanDTOSFuture.get(500, TimeUnit.MILLISECONDS);
//                                } catch (Throwable e) {
//                                    logger.error("PreDiagShowPopupInfoProcessScript.schedulePlanDTOSFuture is error", e);
//                                }
//                                logger.info("PreDiagShowPopupInfoProcessScript定向新-->pin={},异步获取schedulePlanDTOS={}", userPin,JSONObject.toJSONString(schedulePlanDTOS));
//                                if (CollectionUtil.isNotEmpty(schedulePlanDTOS)) {
//                                    // 判断当前在该需求里属于什么时间段
//                                    int flag1 = timeThisDurationJudge();
//                                    for (SchedulePlanDTO schedulePlanDTO : schedulePlanDTOS){
//                                        if(schedulePlanDTO.getSegment()!=null){
//                                            if(schedulePlanDTO.getSegment().equals(flag1) && schedulePlanDTO.getTimeUnitCurrStock()>0){
//                                                logger.info("PreDiagShowPopupInfoProcessScript定向新-->pin={},医生doctorId={}当前时段在医生门诊加号设置的出诊时间内,preManageInfo=true", userPin, doctorId);
//                                                // 展示预期管理
//                                                haveResult = true;
//                                                typeValueSet.add(7);
//                                                preManageFlag = 2;
//                                            }
//                                        }
//                                    }
//                                }
//                            }
//
//                            if(preManageFlag==1 && waitReplyNum>0){
//                                result.put("bottomTipsInfo0",  doctorBaseInfoClientDTO.getProfessionTypeName()+"已有"+ waitReplyNum+"个未接诊订单。");
//                                result.put("buttonUpTipsInfo",doctorBaseInfoClientDTO.getProfessionTypeName()+"有"+ waitReplyNum+"个待接诊，下单后请耐心等待");
//                            }
//                            // 给前端返回preManage 1代表展示忙碌的，2代表展示平均等待时长的
//                            result.put("preManage",2);
//                            if(preManageFlag==2){
//                                // 预期管理信息-底部提示文案
//                                result.put("bottomTipsInfo0",  doctorBaseInfoClientDTO.getProfessionTypeName()+"今天在门诊值班。");
//                            }
//                            // 记录平均等待时长的弹窗缓存 为了问诊结束时候发优惠券的判断 且没有触发忙碌/平均等待时长两个弹框的逻辑  https://joyspace.jd.com/pages/e8Hn0XZLBmyA9BqZG1m8
//                            jimRedisService.setEx(RedisConstant.PRE_DIAG_SHOW_POPUP_PREFIX+userPin+doctorId, "1", 1, TimeUnit.HOURS);
//                            result.put("bottomTipsInfo1", doctorBaseInfoClientDTO.getProfessionTypeName()+"日常有线下临床工作，可能回复稍有延迟，感谢您的谅解和耐心等待（超72小时未接诊将为您自动退费）");
//                            // 判断是否是夜间的时段，
//                            if(flag==3){
//                                String bottomTipsInfo0 = (String) result.get("bottomTipsInfo0");
//                                if(StringUtils.isNotBlank(bottomTipsInfo0)){
//                                    result.put("bottomTipsInfo0",  bottomTipsInfo0+"夜间服务提醒：");
//                                }else{
//                                    result.put("bottomTipsInfo0",  "夜间服务提醒：");
//                                }
//                                result.put("bottomTipsInfo1", "夜间"+doctorBaseInfoClientDTO.getProfessionTypeName()+"回复可能稍有延迟，如病情紧急建议您及时线下就诊，感谢您的谅解和耐心等待。（超72小时未接诊将为您自动退费）");
//                                result.put("buttonUpTipsInfo","夜间医生响应较慢，请您耐心等待");
//                            }
//                        }
//                    }
//                }
//            }
//        }
//
//
//        // 判断是否符合就诊要求展示的条件
//        boolean receptionRequire=false;
//        // 1、仅运营端存在配置时，才展示。没配置的字段不展示，如果某模块下所有字段都没配，该模块整体不展示
//        NethpDoctorResourceQueryClientParam nethpDoctorResourceQueryClientParam = new NethpDoctorResourceQueryClientParam();
//        nethpDoctorResourceQueryClientParam.setDocId(doctorId);
//        nethpDoctorResourceQueryClientParam.setTenantId(doctorDetailClientParam.getTenantId());
//        ReceptionRequirementsDTO receptionRequirementsDTO = doctorSearchRpc.queryDoctorReceptionRequirementsDTO(nethpDoctorResourceQueryClientParam);
//        // 展示就诊要求 运营端可配置是否需要报到患者确认，若配置为【无需报到患者确认】且医患之间有报到关系（10001单）时，不展示该模块
//        if(null == receptionRequirementsDTO ||(null != businessFlag && (businessFlag == 2 || businessFlag == 3) && receptionRequirementsDTO.getPatientConfirm() != 1)){
//            receptionRequire = false;
//        }else{
//            typeValueSet.add(2);
//            List<Map<String, String>> receptionRequireDetailContent = new ArrayList<>();
//            // patientRequirements 是否对患者有要求
//            if(null != receptionRequirementsDTO.getPatientRequirements()){
//                PatientRequirementsDTO patientRequirements = receptionRequirementsDTO.getPatientRequirements();
//                logger.info("DoctorSearchRpcImpl-->queryDoctorReceptionRequirementsDTO,patientRequirements={}", JsonUtil.toJSONStringWithDateFormat(patientRequirements));
//                String subContent="";
//                // 是否对患者有要求-新老患者
//                if(null!= patientRequirements.getOldOrNew() && patientRequirements.getOldOrNew().equals(1)){
//                    subContent += "只接诊线下找我本人就诊过的老患者";
//                }
//                logger.info("PreDiagShowPopupInfoProcessScript1-->pin={},subContent={},", userPin,subContent);
//                logger.info("PreDiagShowPopupInfoProcessScript1-->pin={},!patientRequirements.getGender().equals(0)={},{}", userPin,!patientRequirements.getGender().equals(0),patientRequirements.getGender());
//                // 是否对患者有要求-性别
//                if(null!= patientRequirements.getGender() && !patientRequirements.getGender().equals(0)){
//                    logger.info("PreDiagShowPopupInfoProcessScript1-->pin1111={},subContent={},", userPin,subContent);
//                    if(patientRequirements.getGender().equals(1)){
//                        if (StringUtils.isNotBlank(subContent)) {
//                            subContent+="\n"+"只接诊男性患者";
//                            logger.info("PreDiagShowPopupInfoProcessScript1234-->pin={},subContent={},", userPin,subContent);
//                        }else{
//                            subContent+="只接诊男性患者";
//                        }
//                    }else{
//                        logger.info("PreDiagShowPopupInfoProcessScript145-->pin={},subContent={},", userPin,subContent);
//                        if (StringUtils.isNotBlank(subContent)) {
//                            subContent+="\n"+"只接诊女性患者";
//                        }else{
//                            subContent+="只接诊女性患者";
//                        }
//                    }
//                }
//                logger.info("PreDiagShowPopupInfoProcessScript2-->pin={},subContent={}", userPin,subContent);
//                // 是否对患者有要求-怀孕患者
//                if(null!= patientRequirements.getPregnant() && patientRequirements.getPregnant().equals(1)){
//                    if (StringUtils.isNotBlank(subContent)) {
//                        subContent+="\n"+"不接诊怀孕患者";
//                    }else{
//                        subContent+="不接诊怀孕患者";
//                    }
//                }
//                logger.info("PreDiagShowPopupInfoProcessScript3-->pin={},subContent={}", userPin,subContent);
//                // 是否对患者有要求-年龄
//                if(null!= patientRequirements.getMaxAge() || null!=patientRequirements.getMinAge()){
//                    // 年龄单位
//                    Integer minAgeUnit = patientRequirements.getMinAgeUnit();
//                    String minAgeUnitStr="";
//                    if(null!=minAgeUnit) {
//                        switch (minAgeUnit) {
//                            case 1:
//                                minAgeUnitStr = "天";
//                                break;
//                            case 2:
//                                minAgeUnitStr = "月";
//                                break;
//                            case 3:
//                                minAgeUnitStr = "岁";
//                                break;
//                        }
//                    }
//                    Integer maxAgeUnit = patientRequirements.getMaxAgeUnit();
//                    String maxAgeUnitStr="";
//                    if(null!=maxAgeUnit) {
//                        switch (maxAgeUnit) {
//                            case 1:
//                                maxAgeUnitStr = "天";
//                                break;
//                            case 2:
//                                maxAgeUnitStr = "月";
//                                break;
//                            case 3:
//                                maxAgeUnitStr = "岁";
//                                break;
//                        }
//                    }
//                    if(null!= patientRequirements.getMaxAge() && null!=patientRequirements.getMinAge()){
//                        if (StringUtils.isNotBlank(subContent)) {
//                            subContent+="\n"+"只接受年龄在"+patientRequirements.getMinAge()+minAgeUnitStr+"-"+patientRequirements.getMaxAge()+maxAgeUnitStr+"之间的患者";
//                        }else{
//                            subContent+="只接受年龄在"+patientRequirements.getMinAge()+minAgeUnitStr+"-"+patientRequirements.getMaxAge()+maxAgeUnitStr+"之间的患者";
//                        }
//                    } else if(null!=patientRequirements.getMinAge()){
//                        if (StringUtils.isNotBlank(subContent)) {
//                            subContent+="\n"+"只接受年龄在"+patientRequirements.getMinAge()+minAgeUnitStr+"以上的患者";
//                        }else{
//                            subContent+="只接受年龄在"+patientRequirements.getMinAge()+minAgeUnitStr+"以上的患者";
//                        }
//                    }else if(null!=patientRequirements.getMaxAge()){
//                        if (StringUtils.isNotBlank(subContent)) {
//                            subContent+="\n"+"只接受年龄在"+patientRequirements.getMaxAge()+maxAgeUnitStr+"以下的患者";
//                        }else{
//                            subContent+="只接受年龄在"+patientRequirements.getMaxAge()+maxAgeUnitStr+"以下的患者";
//                        }
//                    }
//                }
//                if(StringUtils.isNotBlank(subContent)){
//                    Map<String, String> stringMap = new HashMap<>();
//                    stringMap.put("subTitle", "基本要求");
//                    stringMap.put("subContent", subContent);
//                    receptionRequireDetailContent.add(stringMap);
//                }
//            }
//
//            // 是否对疾病有要求
//            if(null != receptionRequirementsDTO.getDiseaseRequirements()){
//                String subContent="";
//                if(receptionRequirementsDTO.getDiseaseRequirements().getRequire().equals(1)){
//                    subContent="只接诊以下疾病：\n"+receptionRequirementsDTO.getDiseaseRequirements().getContent();
//                }
//                if(receptionRequirementsDTO.getDiseaseRequirements().getRequire().equals(2)){
//                    subContent="不接诊以下疾病：\n"+receptionRequirementsDTO.getDiseaseRequirements().getContent();
//                }
//                logger.info("PreDiagShowPopupInfoProcessScript6-->pin={},subContent={}", userPin,subContent);
//                if(StringUtils.isNotBlank(subContent)){
//                    Map<String, String> stringMap = new HashMap<>();
//                    stringMap.put("subTitle", "疾病要求");
//                    stringMap.put("subContent", subContent);
//                    receptionRequireDetailContent.add(stringMap);
//                }
//            }
//
//            // 是否有其他要求
//            if(StringUtils.isNotBlank(receptionRequirementsDTO.getOtherRequirements())){
//                Map<String, String> stringMap = new HashMap<>();
//                stringMap.put("subTitle", "其他要求");
//                stringMap.put("subContent", receptionRequirementsDTO.getOtherRequirements());
//                receptionRequireDetailContent.add(stringMap);
//            }
//            if(CollectionUtil.isNotEmpty(receptionRequireDetailContent)){
//                receptionRequire = true;
//                // 就诊要求信息
//                result.put("receptionRequireTitle", doctorBaseInfoClientDTO.getProfessionTypeName()+"接诊要求");
////                result.put("receptionRequireSubTitle", "不满足接诊要求可能被退诊");
//                result.put("receptionRequireDetail", receptionRequireDetailContent);
//            }
//        }
//        // 两个有一个要展示的，就返回医生信息+底部按钮
//        if(preManageInfo || receptionRequire){
//            // 符合 展示预期管理信息-医生信息
//            result.put("doctorHeadPic", doctorBaseInfoClientDTO.getDoctorHeadPic());
//            result.put("doctorName", doctorBaseInfoClientDTO.getDocName());
//            result.put("docTitle", doctorBaseInfoClientDTO.getDoctorTitleName());
//            // 仅医生展示，非医不展示医院
//            if(doctorBaseInfoClientDTO.getProfessionType()==1){
//                result.put("hospitalName", doctorBaseInfoClientDTO.getHospitalName());
//                result.put("hospitalGradeName", doctorBaseInfoClientDTO.getHospitalGradeName());
//                result.put("hospitalGradeId", doctorBaseInfoClientDTO.getHospitalGrade());
//            }
//            result.put("acceptTitle", "温馨提示");
//
//            List<Map<String, String>> btnList = new ArrayList<>();
//            Map<String, String> map = new HashMap<>();
//            map.put("type", "cancelBtn");
//            Map<String, String> map1 = new HashMap<>();
//            // 医生非医文案不同
//            if(doctorBaseInfoClientDTO.getProfessionType()==1){
//                map.put("text", "不接受, 更换医生");
//                map1.put("text", "我已确认, 继续问诊");
//            }else{
//                map.put("text", "不接受, 返回");
//                map1.put("text", "我已确认, 继续咨询");
//            }
//            map1.put("type", "confirmBtn");
//            btnList.add(map);
//            btnList.add(map1);
//            result.put("btnList", btnList);
//            result.put("typeValue", typeValueSet);
//        }else{
//            logger.info("PreDiagShowPopupInfoProcessScript-->都不符合result=null");
//            return null;
//        }
//        logger.info("PreDiagShowPopupInfoProcessScript-->result={}", JsonUtil.toJSONString(result));
//        return result;
//    }
//
//    /**
//     * 判断当前时间是白天还是凌晨还是黑夜
//     * @return  1:白天 2:晚上 3:凌晨
//     */
//    public static int timeThisDurationJudge(){
//        LocalTime now = LocalTime.now();
//        //时间标准是产品提供的：
//        // 上午：8:00-12:00；下午：13:00-17:00；晚上：17:30-22:00
//        //上午
//        LocalTime start = LocalTime.of(8, 0, 0);
//        LocalTime end = LocalTime.of(12, 00, 00);
//        if (now.isAfter(start) && now.isBefore(end) || now.equals(start) || now.equals(end)) {
//            return 1;
//        }
//        //下午
//        start = LocalTime.of(13, 0, 0);
//        end = LocalTime.of(17, 00, 00);
//        if (now.isAfter(start) && now.isBefore(end) || now.equals(start) || now.equals(end)) {
//            return 2;
//        }
//        //晚上
//        start = LocalTime.of(17, 30, 00);
//        end = LocalTime.of(22, 00, 00);
//        if (now.isAfter(start) && now.isBefore(end) || now.equals(start) || now.equals(end)) {
//            return 3;
//        }
//        return -1;
//    }
//
//    /**
//     * 构建查询医生待接诊数量接口的入参
//     * @param doctorBaseInfoClientDTO
//     * @return
//     */
//    private DoctorDiagNumParam buildQueryTabelCountParam(DoctorBaseInfoClientDTO doctorBaseInfoClientDTO) {
//        DoctorDiagNumParam doctorDiagNumParam = new DoctorDiagNumParam();
//        doctorDiagNumParam.setDoctorPin(doctorBaseInfoClientDTO.getPin());
//        doctorDiagNumParam.setTenantType(doctorBaseInfoClientDTO.getTenantId());
//        return doctorDiagNumParam;
//    }
//
//    /**
//     * 判断当前时间是白天还是凌晨还是黑夜
//     * @return  1:白天 2:晚上 3:凌晨
//     */
//    public int timeJudge(){
//        LocalTime now = LocalTime.now();
//        logger.info("PreDiagShowPopupInfoProcessScript-timeJudge->now={}", now);
//        //时间标准是产品提供的：
//        // 按白天（05:00:00-17:59:59）、晚上（18:00:00-23:59:59点）、凌晨（00:00:00-04:59:59）分别计算医生的平均接诊时长，每个时段反给患者前台对应时段的数据
//        //白天
//        LocalTime start = LocalTime.of(5, 0, 0);
//        LocalTime end = LocalTime.of(17, 59, 59);
//        if (now.isAfter(start) && now.isBefore(end) || now.equals(start) || now.equals(end)) {
//            return 1;
//        }
//        //晚上
//        start = LocalTime.of(18, 0, 0);
//        end = LocalTime.of(21, 59, 59);
//        if (now.isAfter(start) && now.isBefore(end) || now.equals(start) || now.equals(end)) {
//            return 2;
//        }
//        //凌晨
//        start = LocalTime.of(22, 0, 0);
//        end = LocalTime.of(23, 59, 59);
//        if (now.isAfter(start) && now.isBefore(end) || now.equals(start) || now.equals(end)) {
//            return 3;
//        }
//        //凌晨
//        start = LocalTime.of(0, 0, 0);
//        end = LocalTime.of(5, 59, 59);
//        if (now.isAfter(start) && now.isBefore(end) || now.equals(start) || now.equals(end)) {
//            return 3;
//        }
//        return -1;
//    }
//
//    /**
//     * 构建查询排班接口的入参
//     * @param doctorId
//     * @param doctorBaseInfoClientDTO
//     * @return
//     */
//    private ScheduleQueryDTO buildQuerySchedulePlanParam(Long doctorId, DoctorBaseInfoClientDTO doctorBaseInfoClientDTO,int flag) {
//        ScheduleQueryDTO queryDTO = new ScheduleQueryDTO();
//        queryDTO.setOriginOrgId(doctorId.toString());
//        queryDTO.setTenantId(doctorBaseInfoClientDTO.getTenantId());
//        // 获取当前时间的 Calendar 实例
//        Calendar calendar = Calendar.getInstance();
//        // 设置时间为今天0点
//        calendar.set(Calendar.HOUR_OF_DAY, 0);
//        calendar.set(Calendar.MINUTE, 0);
//        calendar.set(Calendar.SECOND, 0);
//        calendar.set(Calendar.MILLISECOND, 0);
//        // 获取 Date 对象
//        Date date = calendar.getTime();
//        queryDTO.setFromDay(date);
//        queryDTO.setToDay(date);
//        // 预约类型，2视频、3电话、4加号
//        queryDTO.setItemType(4);
//        logger.info("PreDiagShowPopupInfoProcessScript-->queryDTO={}", JsonUtil.toJSONString(queryDTO));
//        return queryDTO;
//    }
//
//    private void buildStartTimeAndEndTime(int i, int i1, Date startTime, Date endTime) {
//        // 创建 Calendar 实例
//        Calendar calendar = Calendar.getInstance();
//        // 设置时间为凌晨 5 点
//        calendar.set(Calendar.HOUR_OF_DAY, i);
//        calendar.set(Calendar.MINUTE, 0);
//        calendar.set(Calendar.SECOND, 0);
//        calendar.set(Calendar.MILLISECOND, 0);
//        // 获取设置后的日期
//        startTime = calendar.getTime();
//        // 设置时间为凌晨 5 点
//        calendar.set(Calendar.HOUR_OF_DAY, i1);
//        calendar.set(Calendar.MINUTE, 0);
//        calendar.set(Calendar.SECOND, 0);
//        calendar.set(Calendar.MILLISECOND, 0);
//        // 获取设置后的日期
//        endTime = calendar.getTime();
//    }
//
//    /**
//     * 查询医患PIN的10001单
//     *
//     * @param doctorPin
//     * @param userPin
//     * @return
//     */
//    private Integer getPreDiagHaveAfterDiagType(String doctorPin, String userPin) {
//        if (StringUtils.isEmpty(doctorPin)) {
//            return null;
//        }
//        PatientDoctorRelationPinDTO patientDoctorRelationPinDTO = imQueryExportRpc.queryRelationCache(userPin, doctorPin);
//        if (patientDoctorRelationPinDTO != null) {
//            //对象businessFlag属性为1 则为医带患  2 是否有诊后单 3 医带患和是否有诊后单
//            return patientDoctorRelationPinDTO.getBusinessFlag();
//        }
//        return null;
//    }
//
//}

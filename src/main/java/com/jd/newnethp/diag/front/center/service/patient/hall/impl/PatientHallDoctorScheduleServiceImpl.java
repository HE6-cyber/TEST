package com.jd.newnethp.diag.front.center.service.patient.hall.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.medicine.reservation.center.export.outpatienthall.param.TimeSlotScheduleDoctorParam;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.enums.hall.*;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallDoctorScheduleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.assember.PatientHallAssembler;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.DoctorActiveBO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.identify.export.dto.AliveDiagInfo;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-05-25 11:20
 */
@Service
public class PatientHallDoctorScheduleServiceImpl implements PatientHallDoctorScheduleService {

    /**
     * 门诊大厅排班服务
     */
    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;

    @Autowired
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Autowired
    private DuccUtil duccUtil;

    /**
     * 排班时间格式
     */
    public static final String TIME_FORMAT_STR="HH:mm";


    /**
     * 自定义
     */
    public static final String CONFG_TIME_FORMAT_STR="HH:mm:ss";


    /**
     * 日志
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Override
    public boolean isDoctorInActivityNow(Long doctorId) {
        // 判断医生活动时间是否结束
        Date currentDate=new Date();
        List<DoctorScheduleDetailDto> scheDuleList=doctorScheduleHallRpc.getDoctorScheduleList(doctorId,currentDate,null);
        if(CollectionUtil.isEmpty(scheDuleList)){
            return false;
        }
        DoctorScheduleDetailDto currentSchedule=scheDuleList.stream().filter(item->{
            if(item == null){
                return false;
            }
            if(!HallScheduleStatusEnum.PASS.getStatus().equals(item.getScheduleStatus())){
                return false;
            }
            if(!HallShelfStatusEnum.ONLINE.getStatus().equals(item.getShelfStatus())){
                return false;
            }
            if(!HallStoreTypeEnum.TEXT.getScheduleService().equals(item.getScheduleService())){
                return false;
            }
            //判断是当前并在当前时间段
            if(!TimeUtil.isSameDate(currentDate,item.getScheduleTime())){
                return false;
            }
            List<LocalTime> timeList=parseTimeArr(item.getScheduleTimeInfo());
            if(CollectionUtil.isEmpty(timeList)){
                return false;
            }
            //判断是不是在时间格式内
            LocalTime current=LocalTime.now();
            for(int i=0;i<timeList.size();i=i+2){
                if(current.compareTo(timeList.get(i))>=0 && current.compareTo(timeList.get(i+1))<=0){
                    logger.info("PatientHallDoctorScheduleServiceImpl#check,返回true,{},{}",timeList.get(i),timeList.get(i+1));
                    return true;
                }
            }
            return false;
        }).findFirst().orElse(null);
        return currentSchedule==null?false:true;
    }



    @Override
    /**
     * 异常情况，默认都没有并发未满,如果当前医生的问诊单数 >=设定的问诊单数,则并发已满
     */
    public boolean isConcurrencyFull(Long doctorId, Integer upper) {
        if(upper<0 || doctorId ==null){
            return false;
        }
        List<AliveDiagInfo> list=diagInfoQueryExportRpc.queryDoctorDiagCount(Arrays.asList(doctorId), PatientHallAssembler.ACTIVE_DIAG_TYPE_LIST);
        if(CollectionUtil.isEmpty(list)){
            return false;
        }
        AliveDiagInfo aliveDiagInfo=list.stream().filter(item->{
            if(doctorId.equals(item.getDoctorId())){
                return true;
            }
            return false;
        }).findFirst().orElse(null);
        if(aliveDiagInfo == null){
            logger.error("PatientHallDoctorScheduleServiceImpl-isConcurrencyFull,没有查到对应的医生数据,doctId:{}",doctorId);
            return false;
        }
        return aliveDiagInfo.getCount().compareTo(upper)>=0;
    }

    /**
     * 返回并发满的医生id集合
     * @param doctorIds
     * @param upper
     * @return
     */
    @Override
    public List<Long> concurrencyFull(List<Long> doctorIds, Integer upper) {
        if(upper<=0 || CollectionUtil.isEmpty(doctorIds) ){
            return new ArrayList<>();
        }
        List<AliveDiagInfo> list=diagInfoQueryExportRpc.queryDoctorDiagCount(doctorIds, PatientHallAssembler.ACTIVE_DIAG_TYPE_LIST);
        if(CollectionUtil.isEmpty(list)){
            return new ArrayList<>();
        }
        List<Long> concurrencyFullList = new ArrayList<>();
        list.forEach(aliveDiagInfo -> {
            if (upper.compareTo(aliveDiagInfo.getCount()) <= 0){
                concurrencyFullList.add(aliveDiagInfo.getDoctorId());
            }
        });


        return concurrencyFullList;
    }

    @Override
    public DoctorActiveBO doctorInActivityNow(Long doctorId) {
        // 判断医生活动时间是否结束
        Date currentDate=new Date();
        List<DoctorScheduleDetailDto> scheDuleList=doctorScheduleHallRpc.getDoctorScheduleList(doctorId,currentDate,null);
        if(CollectionUtil.isEmpty(scheDuleList)){
            return DoctorActiveBO.builder().isActive(false).build();
        }
        DoctorScheduleDetailDto currentSchedule=scheDuleList.stream().filter(item->{
            if(item == null){
                return false;
            }
            if(!HallScheduleStatusEnum.PASS.getStatus().equals(item.getScheduleStatus())){
                return false;
            }
            if(!HallShelfStatusEnum.ONLINE.getStatus().equals(item.getShelfStatus())){
                return false;
            }
            if(!HallStoreTypeEnum.TEXT.getScheduleService().equals(item.getScheduleService())){
                return false;
            }
            //判断是当前并在当前时间段
            if(!TimeUtil.isSameDate(currentDate,item.getScheduleTime())){
                return false;
            }
            List<LocalTime> timeList=parseTimeArr(item.getScheduleTimeInfo());
            if(CollectionUtil.isEmpty(timeList)){
                return false;
            }
            //判断是不是在时间格式内
            LocalTime current=LocalTime.now();
            for(int i=0;i<timeList.size();i=i+2){
                if(current.compareTo(timeList.get(i))>=0 && current.compareTo(timeList.get(i+1))<=0){
                    logger.info("PatientHallDoctorScheduleServiceImpl#check,返回true,{},{}",timeList.get(i),timeList.get(i+1));
                    return true;
                }
            }
            return false;
        }).findFirst().orElse(null);
        if(currentSchedule == null){
            return DoctorActiveBO.builder().isActive(false).build();
        }
        return DoctorActiveBO.builder().
                isActive(true).
                scheduleService(currentSchedule.getScheduleService()).
                scheduleType(currentSchedule.getScheduleType()).build();
    }

    @Override
    public Map<Long, Integer> getCurrentTextDotorCount(List<Long> deptIds) {
        if(CollectionUtil.isEmpty(deptIds)){
            return Collections.emptyMap();
        }
        //只有早上8点到 晚上22点，才会去rpc查询。其他的都是0;
        List<String> timeList=duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.PATIENT_HALL_IMAGE_TEXT_DEPARTMENT_TIEM_SORT, String.class);
        if(CollectionUtil.isEmpty(timeList)){
            return Collections.emptyMap();
        }
        LocalTime currentTime=LocalTime.now();
        Boolean isInConfig=false;
        for(String item:timeList){
            List<LocalTime> itemList=TimeUtil.parseTimeArr(item,CONFG_TIME_FORMAT_STR);
            if(CollectionUtil.isEmpty(itemList) || itemList.size()!=2){
                continue;
            }
            if(currentTime.compareTo(itemList.get(0))>=0 && currentTime.compareTo(itemList.get(1))<=0){
                isInConfig=true;
                break;
            }
        }
        if(!isInConfig){
            logger.info("PatientHallDoctorScheduleServiceImpl.getCurrentTextDotorCount 不在配置的时间内，默认返回:{}",currentTime);
            return Collections.emptyMap();
        }
        Date currentDateTime=new Date();
        //这个地方需要包装一下，把号源数 变成1，是否有号源
        Map<Long,Integer> countMap=doctorScheduleHallRpc.getDeptActivityDoctorCount(getDeptParam(deptIds,currentDateTime));
        countMap=countMap.entrySet().stream().collect(Collectors.toMap(item->{return item.getKey();},item->{return item.getValue()!=null&&item.getValue()>0?1:0;},(k1,k2)->{return k1;}));
        //Map<Long,Integer> countMap= deptIds.stream().collect(Collectors.toMap(Function.identity(),item->{return getSingDeptDocCount(item,currentDateTime)>0?1:0;},(i1,i2)->{return i1;}));
        logger.info("PatientHallDoctorScheduleServiceImpl.getCurrentTextDotorCount ,得到的map:{}",countMap);
        return countMap;
    }

    public Integer getSingDeptDocCount(Long deptId,Date date){
        TimeSlotScheduleDoctorParam param=new TimeSlotScheduleDoctorParam();
        param.setTenantType(PatientHallAssembler.TEND_ID);
        param.setFirstDepartmentId(deptId);
        param.setScheduleTimeStart(date);
        param.setScheduleTimeEnd(date);
        param.setTimeSlotType(HallTimeSlotEnum.getSlotCodeByTime(LocalTime.now()));
        param.setScheduleTypeList(Arrays.asList(HallScheduleTypeEnum.NORMAL_TEXT.getCode()));
        return doctorScheduleHallRpc.getActivityDoctorCount(param);
    }

    public TimeSlotScheduleDoctorParam getDeptParam(List<Long> deptIds,Date date){
        TimeSlotScheduleDoctorParam param=new TimeSlotScheduleDoctorParam();
        param.setTenantType(PatientHallAssembler.TEND_ID);
        param.setFirstDepartmentIdList(deptIds);
        param.setScheduleTimeStart(date);
        param.setScheduleTimeEnd(date);
        param.setTimeSlotType(HallTimeSlotEnum.getSlotCodeByTime(LocalTime.now()));
        param.setScheduleTypeList(Arrays.asList(HallScheduleTypeEnum.NORMAL_TEXT.getCode()));
        return param;
    }
    /**
     * 从参数中解析数 localTime
     *  ["13:00-15:00"]
     * @param timeParam
     * @return
     */
    public List<LocalTime> parseTimeArr(String timeParam) {
        if(StringUtil.isBlank(timeParam)){
            return null;
        }
        List<String> duraList=JsonUtil.parseArray(timeParam,String.class);
        List<LocalTime> returnList=new ArrayList<>();
        for(String durtion:duraList){
            List<LocalTime> itemList=TimeUtil.parseTimeArr(durtion,TIME_FORMAT_STR);
            if(itemList == null){
                continue;
            }
            returnList.addAll(itemList);
        }
        //如果list数据不是偶数，返回null;
        if(returnList.size()%2 != 0){
            logger.info("PatientHallDoctorScheduleServiceImpl time个数不是偶数,跳过:{}",timeParam);
            return null;
        }
        return returnList;
    }
}

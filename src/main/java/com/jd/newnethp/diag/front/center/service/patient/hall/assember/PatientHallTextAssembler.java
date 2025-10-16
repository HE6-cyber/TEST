package com.jd.newnethp.diag.front.center.service.patient.hall.assember;

import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallScheduleStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallShelfStatusEnum;
import com.jd.newnethp.diag.front.center.common.enums.hall.HallStoreTypeEnum;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorDTO;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *
 * @author liujiangshan1
 * @date 2022-07-28 20:50
 */
@Slf4j
public class PatientHallTextAssembler {

    /**
     * 排班时间格式
     */
    public static final String TIME_FORMAT_STR="HH:mm";

    /**
     * 构建医生 当前出诊时间
     * @param hallDoctorDTOS
     * @param doctorSchedulMap
     * @param textDoctorConfigBO
     */
    public static void buildDoctorSchedule(List<HallDoctorDTO> hallDoctorDTOS, Map<Long, List<DoctorScheduleDetailDto>> doctorSchedulMap, PatientHallBO.TextDoctorConfigBO textDoctorConfigBO) {
        if(CollectionUtil.isEmpty(hallDoctorDTOS)){
            return;
        }
        Date date=new Date();
        LocalTime localTime=LocalTime.now();
        hallDoctorDTOS.forEach(item->{
            List<DoctorScheduleDetailDto> scheduleDetailDtos=doctorSchedulMap.get(item.getDoctorId());
            if(CollectionUtil.isEmpty(scheduleDetailDtos)){
                return;
            }
            //List<DoctorScheduleDetailDto> currentDayList=
            List<List<LocalTime>> normalList=scheduleDetailDtos.stream().filter(scheItem->{
                if(scheItem == null){
                    return false;
                }
                if(!HallScheduleStatusEnum.PASS.getStatus().equals(scheItem.getScheduleStatus())){
                    return false;
                }
                if(!HallShelfStatusEnum.ONLINE.getStatus().equals(scheItem.getShelfStatus())){
                    return false;
                }
                if(!HallStoreTypeEnum.TEXT.getScheduleService().equals(scheItem.getScheduleService())){
                    return false;
                }
                //判断是当天, ["13:00-15:00"]
                if(!TimeUtil.isSameDate(date,scheItem.getScheduleTime())){
                    return false;
                }
                return true;
            }).map(scheduleItem->{return parseTimeArr(scheduleItem.getScheduleTimeInfo());}).filter(CollectionUtil::isNotEmpty).flatMap(listItem->{return listItem.stream();}).filter(CollectionUtil::isNotEmpty)
                    .filter(durtionItem->{return durtionItem.get(1).compareTo(localTime)>=0;}).sorted((d1,d2)->{return d1.get(0).compareTo(d2.get(0));}).collect(Collectors.toList());
            if(CollectionUtil.isEmpty(normalList)){
                return;
            }
            //找到连续的时间段;normalList 里面 存的的是 每个连续的时间段，[13:00,15:00],[18:00,19:00]]
            LocalTime startTime=normalList.get(0).get(0);
            LocalTime endTime=normalList.get(0).get(1);
            for(int i=1;i<normalList.size();i++){
                //[18:00,19:00]
                List<LocalTime> duraTime=normalList.get(i);
                //如果时间段的 开始时间和 初始的结束时间一致，那么就是连续的。
                if(duraTime.get(0).compareTo(endTime)==0){
                    endTime=duraTime.get(1);
                }
            }
            item.setScheduleTimeShow(startTime.format(DateTimeFormatter.ofPattern(TIME_FORMAT_STR))+"-"+endTime.format(DateTimeFormatter.ofPattern(TIME_FORMAT_STR)));
        });
    }


    /**
     * 从参数["13:00-15:00"]中解析数 localTime,返回[[13:00,15:00],[]]
     *
     * @param timeParam
     * @return
     */
    public static List<List<LocalTime>> parseTimeArr(String timeParam) {
        if(StringUtil.isBlank(timeParam)){
            return null;
        }
        List<String> duraList= JsonUtil.parseArray(timeParam,String.class);
        List<List<LocalTime>> returnList=new ArrayList<>();
        for(String durtion:duraList){
            List<LocalTime> itemList=TimeUtil.parseTimeArr(durtion,TIME_FORMAT_STR);
            if(CollectionUtil.isEmpty(itemList) || itemList.size()!=2){
                log.info("PatientHallATextAssembler time个数不是偶数,跳过:{},{}",timeParam,durtion);
                continue;
            }
            returnList.add(itemList);
        }
        return returnList;
    }
}

package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.SingleConstants;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import com.jdh.nethp.message.frame.MessageDelayRuleService;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 请填写类的描述
 *门诊大厅-没有医生的时候 当科室有医生的时候 提醒患者跳转
 * @author liujiangshan1
 * @date 2022-08-04 13:43
 */
@Component(HallTipDelayTimeRule.DELAY_COMP_NAME)
public class HallTipDelayTimeRule implements MessageDelayRuleService {
    /**
     * 组件
     */
    public static final String DELAY_COMP_NAME="hallTipDelayRule";

    /**
     * logger
     */
    private Logger logger = LogUtil.getLogger(getClass());

    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;



    @Override
    public Long executeRule(SendMessageData messageDTO, MessageConfig messageConfig) {
        Object deptIdObj=messageDTO.getParam().get("deptId");
        Long deptId= deptIdObj==null? -99L:(Long) deptIdObj;
        //默认 都是每天8点 有医生参加活动，如果是8点以后，需要提醒到明天8点以后，8点以前需要提醒到今天8点。 正常科室， 需要查询实际 某天有多少医生参加活动
        LocalTime currentTime=LocalTime.now();
        LocalDateTime currentDateTIme=LocalDateTime.now();
        LocalDateTime endDateTime = currentTime.getHour() >= 8 ? LocalDateTime.of(LocalDate.now().plusDays(1), SingleConstants.DEFAULT_START_TIME) : LocalDateTime.of(LocalDate.now(), SingleConstants.DEFAULT_START_TIME);
        if(!Long.valueOf(-99L).equals(deptId)){
            DoctorScheduleDetailDto doctorScheduleDetailDto = doctorScheduleHallRpc.getLatestScheduleByDeptAndDay(currentTime.getHour() >= 8 ? DateUtil.addDays(new Date(),1):new Date(),deptId);
            if(doctorScheduleDetailDto!=null){
                endDateTime=convertToTime(doctorScheduleDetailDto);
            }
        }
        Long delayTime=currentDateTIme.until(endDateTime,ChronoUnit.SECONDS);
        logger.info("HallTipDelayTimeRule,deptId:{},dealyTime:{}",deptId,delayTime);
        return delayTime;
    }

    public LocalDateTime convertToTime(DoctorScheduleDetailDto doctorScheduleDetailDto) {
        Date date = doctorScheduleDetailDto.getScheduleTime();
        String timeInfo = doctorScheduleDetailDto.getScheduleTimeInfo();
        LocalDate localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalTime localTime = getRecentLocalTime(timeInfo);
        return LocalDateTime.of(localDate, localTime);
    }

    /**
     * ["13:00-15:00"],返回早的一个时间点
     *
     * @param timeInfo
     * @return
     */
    private LocalTime getRecentLocalTime(String timeInfo) {
        List<String> timeList = JsonUtil.parseArray(timeInfo, String.class);
        if (CollectionUtil.isEmpty(timeList)) {
            return SingleConstants.DEFAULT_START_TIME;
        }
        List<LocalTime> parseTimeList = timeList.stream().flatMap(item -> {
            return TimeUtil.parseTimeArr(item, "HH:mm").stream();
        }).sorted().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(parseTimeList)) {
            return SingleConstants.DEFAULT_START_TIME;
        }
        return parseTimeList.get(0);
    }
}

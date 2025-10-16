package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.hall;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.dto.DoctorScheduleDetailDto;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageDisplayConstant;
import com.jd.newnethp.diag.front.center.common.constants.SingleConstants;
import com.jd.newnethp.diag.front.center.common.domain.PageDisplayContext;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.service.pagesupport.PageDisplayInitData;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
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
 * 门诊大厅- 最近的科室活动时间
 * @author liujiangshan1
 * @date 2022-07-29 16:31
 */
@Component(PageDisplayHallLatestActiveTimeInit.INIT_COMP_NAME)
public class PageDisplayHallLatestActiveTimeInit implements PageDisplayInitData {
    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    /**
     * 组件名称
     */
    public static final String INIT_COMP_NAME = "pageDisplayHallLatestActiveTimeInit";




    @Autowired
    private DuccUtil duccUtil;

    @Autowired
    private DoctorScheduleHallRpc doctorScheduleHallRpc;

    /**
     * 上下文 中 返回 是否展示倒计时按钮，是否展示 提醒标签
     * @param pageDisplayContext
     */
    @Override
    public void initData(PageDisplayContext pageDisplayContext) {
        logger.info("PageDisplayHallLatestActiveTimeInit执行组件");
        //判断传进来的科室id
        Long deptId = pageDisplayContext.find("deptId", Long.class);
        if (deptId == null) {
            deptId = -99L;
        }
        //如果是 全部科室，开始时间就是 默认是每天8:00
        LocalTime currentTime=LocalTime.now();
        if(Long.valueOf(-99L).equals(deptId)){
            LocalDateTime dateTime = currentTime.getHour() >= 8 ? LocalDateTime.of(LocalDate.now().plusDays(1), SingleConstants.DEFAULT_START_TIME) : LocalDateTime.of(LocalDate.now(), SingleConstants.DEFAULT_START_TIME);
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_HALL_LATEST_ACTIVE_TIME,dateTime.format(DateTimeFormatter.ofPattern(FrontConstant.DATE_TIME_FORMAT)));
        }else{
            DoctorScheduleDetailDto doctorScheduleDetailDto= doctorScheduleHallRpc.getLatestScheduleByDeptAndDay(currentTime.getHour() >= 8 ? DateUtil.addDays(new Date(),1):new Date(),deptId);
            if(doctorScheduleDetailDto!=null){
                pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_HALL_LATEST_ACTIVE_TIME,convertToTime(doctorScheduleDetailDto).format(DateTimeFormatter.ofPattern(FrontConstant.DATE_TIME_FORMAT)));
            }
        }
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

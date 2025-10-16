package com.jd.newnethp.diag.front.center.service.pagesupport.impl.displayinit.hall;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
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
import lombok.Data;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 门诊大厅-图文推荐没有医生 文案展示
 * {
 * "showCountDown":true,
 * "title":"距离医生出诊时间还剩",
 * "subTitle":"每日08:00 - 22:00 可约",
 * "showTipButton":true
 * "countDownSecond" 倒计时秒数
 * }
 * <p>
 * pageDisplayHallNoDataTextInit:{
 * timeRule:[
 * {timeDu:08:00:00-22:00:00,showCountDown:false,showCountDown:false}
 * ]
 * }
 *
 * @author liujiangshan1
 * @date 2022-07-29 16:31
 */
@Component(PageDisplayHallNoDataTextInit.INIT_COMP_NAME)
@Deprecated
public class PageDisplayHallNoDataTextInit implements PageDisplayInitData {
    /**
     * logger
     */
    private final Logger logger = LogUtil.getLogger(this.getClass());

    /**
     * 组件名称
     */
    public static final String INIT_COMP_NAME = "pageDisplayHallNoDataTextInit";

    /**
     * 时间规则
     */
    public static final String TIME_PARAM_KEY = "timeRule";


    /**
     * 时间格式
     */
    public static final String TIME_FORMAT_STR = "HH:mm:ss";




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
        logger.info("PageDisplayHallNoDataTextInit执行组件");
        //判断传进来的科室id
        Long deptId = pageDisplayContext.find("deptId", Long.class);
        if (deptId == null) {
            deptId = -99L;
        }
        JSONObject coreConfig = pageDisplayContext.getPageDisplayCoreConfig();
        JSONObject compConfig = coreConfig.getJSONObject(INIT_COMP_NAME);
        if (compConfig == null || compConfig.getJSONArray(TIME_PARAM_KEY) == null) {
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_HALL_COUNT_DOWN, buidDefault());
            return;
        }
        JSONArray jsonArray = compConfig.getJSONArray(TIME_PARAM_KEY);
        /**
         * timeRule:[
         *  {timeDu:08:00:00-22:00:00,showCountDown:false,showCountDown:false}
         *  ]
         */
        List<ParamItem> ruleTimeList = jsonArray.toJavaList(ParamItem.class);
        //符合当前时间段的数据
        ParamItem currentParamItem = null;
        LocalTime currentTime = LocalTime.now();
        for (ParamItem item : ruleTimeList) {
            List<LocalTime> itemList = TimeUtil.parseTimeArr(item.getTimeDu(), TIME_FORMAT_STR);
            if (CollectionUtil.isEmpty(itemList) || itemList.size() != 2) {
                continue;
            }
            if (currentTime.compareTo(itemList.get(0)) >= 0 && currentTime.compareTo(itemList.get(1)) <= 0) {
                currentParamItem = item;
                break;
            }
        }
        if (currentParamItem == null) {
            pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_HALL_COUNT_DOWN, buidDefault());
            return;
        }
        pageDisplayContext.put(PageDisplayConstant.CONTEXT_PARAM_HALL_COUNT_DOWN, buidByParam(currentParamItem, currentTime, deptId));
    }

    /**
     * 返回是否展示 倒计时按钮 ，是否展示 提醒按钮，返回倒计时开始时间
     * 倒计时 时间 如果是-99，在判断是否过了8点，过了返回明天8点，没过返回今天的8点
     *
     * @param currentParamItem
     * @param currentTime
     * @param deptId
     * @return
     */
    public JSONObject buidByParam(ParamItem currentParamItem, LocalTime currentTime, Long deptId) {
        JSONObject dataObj = new JSONObject();
        dataObj.put("showCountDown", currentParamItem.getShowCountDown());
        dataObj.put("showTipButton", currentParamItem.getShowTipButton());
        //如果展示倒计时 如果是-99的时候，默认返回 08:00 否则，rpc调用医生端接口返回
        if (currentParamItem.getShowCountDown()) {
            LocalDateTime dateTime = currentTime.getHour() >= 8 ? LocalDateTime.of(LocalDate.now().plusDays(1), SingleConstants.DEFAULT_START_TIME) : LocalDateTime.of(LocalDate.now(), SingleConstants.DEFAULT_START_TIME);
            if (deptId.equals(-99L)) {
                dataObj.put("countDownTime", dateTime.format(DateTimeFormatter.ofPattern(FrontConstant.DATE_TIME_FORMAT)));
            } else {
                //如果大于8点 查明天的。小于8点查今天的
                DoctorScheduleDetailDto doctorScheduleDetailDto = doctorScheduleHallRpc.getLatestScheduleByDeptAndDay(currentTime.getHour() >= 8 ?DateUtil.addDays(new Date(),1):new Date(),deptId);
                dataObj.put("countDownTime", doctorScheduleDetailDto == null ? dateTime.format(DateTimeFormatter.ofPattern(FrontConstant.DATE_TIME_FORMAT)) : convertToTime(doctorScheduleDetailDto).format(DateTimeFormatter.ofPattern(FrontConstant.DATE_TIME_FORMAT)));
            }
        }
        logger.info("PageDisplayHallNoDataTextInit执行组件,结果:{}", dataObj.toJSONString());
        return dataObj;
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

    public static JSONObject buidDefault() {
        JSONObject dataObj = new JSONObject();
        dataObj.put("showCountDown", false);
        dataObj.put("showTipButton", false);
        return dataObj;
    }


    @Data
    public static class ParamItem {
        /**
         * 时间段 "timeDu":"08:00:00-22:00:00"
         */
        private String timeDu;

        /***
         * 是否展示倒计时
         */
        private Boolean showCountDown;

        /**
         * 是否展示提醒按钮
         */
        private Boolean showTipButton;

    }
}

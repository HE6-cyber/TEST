package com.jd.newnethp.diag.front.center.service.vega.script

import com.alibaba.fastjson.JSONObject
import com.alibaba.fastjson.TypeReference
import com.jd.medicine.base.common.logging.LogUtil
import com.jd.medicine.base.common.util.JsonUtil
import com.jd.newnethp.diag.front.center.common.enums.DuccResource
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript
import org.slf4j.Logger
import org.springframework.beans.factory.annotation.Autowired

import java.time.LocalDateTime
import java.time.LocalTime

/**
 * 获取夜间时段信息
 * @author zhangyafeng1
 * @date 2023-09-07 22:18
 */
class GetNightTimePeriodScript extends SingletonScript {
    /**
     * logger
     */
    private static Logger logger = LogUtil.getLogger(GetNightTimePeriodScript.class);

    @Autowired
    private DuccUtil duccUtil;

    @Override
    Object run(Binding binding) {
        String tenantId = binding.getVariable("tenantId") as String;
        String type = binding.getVariable("type") as String;


        String key = new StringBuilder().append("night_time_period_").append(tenantId).toString();
        String config = duccUtil.getStringConfig(DuccResource.YUN_YING_CONFIG, key, "{\"nightTimePeriod\":[23,0],\"adviceNoticeTimePeriod\":[\"23:55:00\",\"23:59:59\"]}");
        JSONObject period = JsonUtil.parseObject(config);
//        NightTimePeriod period = JsonUtil.parseObject(config, NightTimePeriod.class);

        switch (type) {
            case "chechCurrentTimeAtNight":
                return checkCurrentTimeAtNight(period);
            case "chechCurrentTimeAtNightAdviceNotice":
                return chechCurrentTimeAtNightAdviceNotice(period);
            case "getNightHourPerios":
                return getNightHourPerios(period);
            default :
                return null;
        }
    }

    /**
     * 获取夜间时段起止小时
     * 下标0是开始小时数
     * 下标1是结束小时数
     * @param period
     * @return
     */
    private List<Integer> getNightHourPerios(JSONObject period) {
        List<Integer> timePeriodList = period.getObject("nightTimePeriod", new TypeReference<List<Integer>>() {});
        return timePeriodList;
    }

    /**
     * 检查当前时间是否在夜间时段内
     * @param period
     * @return
     */
    private Map<String, Boolean> checkCurrentTimeAtNight(JSONObject period) {
        Map<String, Boolean> result = new HashMap<>();
        List<Integer> timePeriodList = period.getObject("nightTimePeriod", new TypeReference<List<Integer>>() {});
        Integer startHour = timePeriodList.get(0);
        Integer endHour = timePeriodList.get(1);

        Integer nowHour = LocalDateTime.now().getHour();
        logger.info("GetNightTimePeriodScript->chechCurrentTimeAtNight,nowHour:{}, startHour:{}, endHour:{}", nowHour, startHour, endHour);
        boolean checked = false;
        if (startHour <= endHour) {
            // 当startHour == endHour时，代表无夜间时段，结果一定是false
            checked = nowHour >= startHour && nowHour < endHour;
        } else {
            checked = nowHour >=startHour || nowHour < endHour;
        }
        result.put("result", checked);
        return result;
    }

    /**
     * 检查当前时间是否在预告时段内
     * @param period
     * @return
     */
    private Map<String, Boolean> chechCurrentTimeAtNightAdviceNotice(JSONObject period) {
        Map<String, Boolean> result = new HashMap<>();
        List<String> timePeriodList = period.getObject("adviceNoticeTimePeriod", new TypeReference<List<String>>() {});
        LocalTime startTime = TimeUtil.stringToLocalTime(timePeriodList.get(0));
        LocalTime endTime = TimeUtil.stringToLocalTime(timePeriodList.get(1));
        LocalTime now = LocalTime.now();
        // startTiem <= now <= endTime
        if (!startTime.isAfter(now) && !now.isAfter(endTime)) {
            result.put("result", true);
            return result;
        }
        result.put("result", false);
        return result;
    }
}
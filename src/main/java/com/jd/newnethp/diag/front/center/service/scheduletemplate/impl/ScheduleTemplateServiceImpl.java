package com.jd.newnethp.diag.front.center.service.scheduletemplate.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.scheduletemplate.ScheduleTemplateService;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateClientDTO;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateTimeUnitClientDTO;
import com.jdh.nethp.schedule.client.domain.TimeRangeClientDTO;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.List;

/**
 * 排班模板处理
 */
@Service
public class ScheduleTemplateServiceImpl implements ScheduleTemplateService {

    public String baseRecentlySchedule(List<ScheduleTemplateClientDTO> scheduleTemplateClientDTOS,Integer minute){
        JSONObject result = null;
        if (!CollectionUtil.isEmpty(scheduleTemplateClientDTOS)) {
            outCycle :
            for (ScheduleTemplateClientDTO scheduleTemplateClientDTO : scheduleTemplateClientDTOS) {
                if (scheduleTemplateClientDTO != null && !CollectionUtil.isEmpty(scheduleTemplateClientDTO.getTimeUnitList())) {
                    for (ScheduleTemplateTimeUnitClientDTO scheduleTemplateTimeUnitClientDTO : scheduleTemplateClientDTO.getTimeUnitList()) {
                        if (scheduleTemplateTimeUnitClientDTO != null && 1 == scheduleTemplateTimeUnitClientDTO.getTimeUnitStatus()) {
                            if (!CollectionUtil.isEmpty(scheduleTemplateTimeUnitClientDTO.getTimeRangeList())) {
                                for (TimeRangeClientDTO timeRangeClientDTO : scheduleTemplateTimeUnitClientDTO.getTimeRangeList()) {
                                    if (1 == timeRangeClientDTO.getTimeRangeStatus()) {
                                        if (calculateLimitTime(minute, timeRangeClientDTO)) {
                                            result = new JSONObject();
                                            result.put("scheduleDate", new SimpleDateFormat("yyyy-MM-dd").format(scheduleTemplateTimeUnitClientDTO.getScheduleDay()));
                                            JSONObject timeRange = new JSONObject();
                                            timeRange.put("startHour", timeRangeClientDTO.getStartHour());
                                            timeRange.put("startMinute", timeRangeClientDTO.getStartMinute());
                                            timeRange.put("endHour", timeRangeClientDTO.getEndHour());
                                            timeRange.put("endMinute", timeRangeClientDTO.getEndMinute());
                                            result.put("timeRange", timeRange);
                                            result.put("cycleValue", scheduleTemplateTimeUnitClientDTO.getCycleValue());
                                            result.put("templateId", scheduleTemplateTimeUnitClientDTO.getTemplateId());
                                            break outCycle;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return result == null ? null : JsonUtil.toJSONString(result);
    }

    private boolean calculateLimitTime(Integer minute, TimeRangeClientDTO timeRangeClientDTO) {
        if (minute == null || timeRangeClientDTO == null) {
            return false;
        }
        int hasHour = timeRangeClientDTO.getEndHour() - timeRangeClientDTO.getStartHour();
        int hasMinute = timeRangeClientDTO.getEndMinute() - timeRangeClientDTO.getStartMinute();
        return (hasHour * 60 + hasMinute) >= minute;
    }
}

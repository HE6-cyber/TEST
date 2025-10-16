package com.jd.newnethp.diag.front.center.service.scheduletemplate;

import com.jdh.nethp.schedule.client.domain.ScheduleTemplateClientDTO;

import java.util.List;

/**
 * 排班服务
 */
public interface ScheduleTemplateService {


    /**
     * 给c端的基本排班数据
     * @param scheduleTemplateClientDTOS
     * @param minute
     * @return
     */
    String baseRecentlySchedule(List<ScheduleTemplateClientDTO> scheduleTemplateClientDTOS, Integer minute);
}

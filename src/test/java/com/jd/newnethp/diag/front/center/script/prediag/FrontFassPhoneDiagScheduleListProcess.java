package com.jd.newnethp.diag.front.center.script.prediag;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorScheduleQueryParam;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateClientDTO;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateTimeUnitClientDTO;
import com.jdh.nethp.schedule.client.domain.TimeRangeClientDTO;
import groovy.lang.Binding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 电话问诊排班数据处理
 */
public class FrontFassPhoneDiagScheduleListProcess extends SingletonScript {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    public Object run(Binding binding) {
        logger.info("FrontFassPhoneDiagScheduleListProcess script binging={}", JsonUtil.toJSONString(binding));

        if (Objects.isNull(binding.getVariable("scheduleTemplates"))) {
            return null;
        }
        List<ScheduleTemplateClientDTO> scheduleTemplates = (List<ScheduleTemplateClientDTO>) binding.getVariable("scheduleTemplates");
        logger.info("FrontFassPhoneDiagScheduleListProcess script scheduleTemplates = {}", JsonUtil.toJSONString(scheduleTemplates));

        DoctorScheduleQueryParam doctorScheduleQueryParam = null;
        if (Objects.nonNull(binding.getVariable("doctorScheduleQueryParam"))) {
            doctorScheduleQueryParam = (DoctorScheduleQueryParam) binding.getVariable("doctorScheduleQueryParam");
            logger.info("FrontFassPhoneDiagScheduleListProcess script doctorScheduleQueryParam = {}", JsonUtil.toJSONString(doctorScheduleQueryParam));
        }

        List<JSONObject> result = new ArrayList();
        for (ScheduleTemplateClientDTO scheduleTemplate : scheduleTemplates) {
            List<ScheduleTemplateTimeUnitClientDTO> scheduleTemplateTimeUnits = scheduleTemplate.getTimeUnitList();
            if (CollectionUtil.isEmpty(scheduleTemplateTimeUnits)) {
                continue;
            }
            for (ScheduleTemplateTimeUnitClientDTO scheduleTemplateTimeUnit : scheduleTemplateTimeUnits) {
                // 过滤已失效和已约满的时间段
                if (CollectionUtil.isNotEmpty(scheduleTemplateTimeUnit.getTimeRangeList())) {
                    List<TimeRangeClientDTO> filterTimeRanges = scheduleTemplateTimeUnit.getTimeRangeList().stream().filter(timeRange -> timeRange.getTimeRangeStatus() == 1).collect(Collectors.toList());
                    scheduleTemplateTimeUnit.setTimeRangeList(filterTimeRanges);
                }
                // 得到当前系统时间
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(DateUtil.parseDateWithPatterns(DateUtil.getDate(FrontConstant.PATIENTINFO_BIRTHDAY_STYLE), FrontConstant.PATIENTINFO_BIRTHDAY_STYLE));
                JSONObject jsonObject = JSONObject.parseObject(JsonUtil.toJSONString(scheduleTemplateTimeUnit));
                Integer week = scheduleTemplateTimeUnit.getCycleValue();
                Calendar scheduleDate = Calendar.getInstance();
                scheduleDate.setTime(doctorScheduleQueryParam.getFromDay());
                // calendar从星期天开始算的  所以返回的数字要处理下
                week = week < 7 ? week + 1 : 1;
                // 把星期转成日期
                scheduleDate.set(Calendar.DAY_OF_WEEK, week);
                // 假如返回的cycleValue星期是 1，而当天是星期3，这样转成的日期 是过去的星期一（已经过期），所以需要加个7，返回未来的星期一
                if (scheduleDate.getTime().getTime() < calendar.getTime().getTime()){ // 判断是否比当天还小，小就+7
                    scheduleDate.set(Calendar.DATE, scheduleDate.get(Calendar.DATE) + 7);
                }
                // 排班日期
                jsonObject.put("scheduleDate", new SimpleDateFormat("yyyy-MM-dd").format(scheduleDate.getTime()));
                result.add(jsonObject);
            }
        }
        return result;
    }
}

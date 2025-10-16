package com.jd.newnethp.diag.front.center.service.familydoctor.impl;

import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.familydoctor.FamilyDoctorTimeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Calendar;

@Service
public class FamilyDoctorTimeServiceImpl implements FamilyDoctorTimeService {

    /**
     * logger
     */
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Resource
    private DuccUtil duccUtil;

    @Override
    public Boolean isNight() {
        String dayTime = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.FAMILY_DOCTOR_DAY_TIME_RANGE, "8-21");
        String[] split = dayTime.split("-");
        Integer startTime = Integer.valueOf(split[0]);
        Integer endTime = Integer.valueOf(split[1]);
        Calendar c = Calendar.getInstance();
        int hours = c.get(Calendar.HOUR_OF_DAY);
        //获取当前是否是夜间时间
        return hours < startTime || hours > endTime;
    }
}

package com.jd.newnethp.diag.front.center.service.patient.checkrule.activitycheckruleserviceimpl;

import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.utils.TimeUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityItemDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.ActivityCheckRuleService;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;
import java.util.Date;

/**
 * 描述  是否在活动时间内
 * author zhangshaodi
 *
 * @date 2022/8/11 23:14
 */
@Component("isInActivityTime")
public class IsInActivityTimeImpl implements ActivityCheckRuleService {
    private Logger logger = LogUtil.getLogger(getClass());
    /**
     * 格式化
     */
    private static final String DATE_FORMAT_STR="yyyy-MM-dd HH:mm:ss";
    @Override
    public Boolean checkRule(String userPin, ActivityDTO activityDTO, ActivityItemDTO activityItemDTO) {

        Date startDate = DateUtil.parseDateWishDefault(activityDTO.getActivityStartTime(),null,DATE_FORMAT_STR);
        Date endDate = DateUtil.parseDateWishDefault(activityDTO.getActivityEndTime(),null,DATE_FORMAT_STR);

        Boolean timeBetweenAppointTime = TimeUtil.isTimeBetweenAppointTime(new Date(), startDate, endDate);
        logger.info("isInActivityTimeImpl timeBetweenAppointTime={}",timeBetweenAppointTime);
        return timeBetweenAppointTime;
    }
}

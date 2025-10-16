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
 * 描述 当前日期是否在活动前
 * author zhangshaodi
 *
 * @date 2022/8/17 15:57
 */
@Component("isBeforeActivityTime")
public class IsBeforeActivityTimeImpl implements ActivityCheckRuleService {
    private Logger logger = LogUtil.getLogger(getClass());
    /**
     * 格式化
     */
    private static final String DATE_FORMAT_STR="yyyy-MM-dd HH:mm:ss";
    @Override
    public Boolean checkRule(String userPin, ActivityDTO activityDTO, ActivityItemDTO activityItemDTO) {
        Date startDate = DateUtil.parseDateWishDefault(activityDTO.getActivityStartTime(),null,DATE_FORMAT_STR);
        Boolean isBefore = TimeUtil.isBefore(new Date(),startDate);
        logger.info("isInActivityTimeImpl timeBetweenAppointTime={}",isBefore);
        return !isBefore;
    }
}

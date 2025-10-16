package com.jd.newnethp.diag.front.center.service.patient.checkrule;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityItemDTO;
/**
 * 活动校验规则
 * author zhangshaodi
 *
 * @date 2022/8/11 23:12
 */
public interface ActivityCheckRuleService {

    Boolean checkRule(String userPin,ActivityDTO activityDTO,ActivityItemDTO activityItemDTO);
}

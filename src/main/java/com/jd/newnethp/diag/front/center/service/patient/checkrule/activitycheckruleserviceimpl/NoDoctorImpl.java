package com.jd.newnethp.diag.front.center.service.patient.checkrule.activitycheckruleserviceimpl;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.medicalworkers.ActivityItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.checkrule.ActivityCheckRuleService;
import org.springframework.stereotype.Component;

/**
 * 描述 没有医生
 * author zhangshaodi
 *
 * @date 2022/8/17 16:51
 */
@Component("noDoctor")
public class NoDoctorImpl implements ActivityCheckRuleService {
    @Override
    public Boolean checkRule(String userPin, ActivityDTO activityDTO, ActivityItemDTO activityItemDTO) {
        return true;
    }
}

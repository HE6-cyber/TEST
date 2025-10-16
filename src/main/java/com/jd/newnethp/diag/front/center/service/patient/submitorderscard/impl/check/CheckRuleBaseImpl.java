package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import org.springframework.stereotype.Service;

/**
 * 基本校验
 *
 * @author pengdeman
 */
@Service("checkRuleBase")
public class CheckRuleBaseImpl implements CheckCardShowRuleService {

    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        return true;
    }
}

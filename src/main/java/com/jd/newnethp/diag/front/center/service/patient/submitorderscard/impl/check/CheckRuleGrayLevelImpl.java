package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import org.springframework.stereotype.Service;

/**
 * 单卡片灰度
 * @author zhangkai317
 * @data 2022年11月17日
 */
@Service("checkRuleGrayLevel")
public class CheckRuleGrayLevelImpl implements CheckCardShowRuleService {
    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        // TODO 由于和患者中心的配置不搭,暂时不知道用什么方式灰度
        return true;
    }
}

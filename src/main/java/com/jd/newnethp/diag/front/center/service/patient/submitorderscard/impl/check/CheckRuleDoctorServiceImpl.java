package com.jd.newnethp.diag.front.center.service.patient.submitorderscard.impl.check;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorderscard.SubmitOrderCardParam;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.CheckCardShowRuleService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardInfo;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.dto.DoctorSKUDTO;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 医生信息过滤
 * @author zhangkai317
 * @data 2022年12月6日
 */
@Service("checkRuleDoctorService")
public class CheckRuleDoctorServiceImpl implements CheckCardShowRuleService {
    @Override
    public boolean runCheck(SubmitOrderCardInfo cardConfigInfo, DoctorSKUDTO doctorSku, DoctorDiagDTO doctorDiag, SubmitOrderCardParam submitOrdersCardParam, SubmitOrderCardContext submitOrderCardContext) {
        boolean serviceIdCheck = Objects.equals(cardConfigInfo.getServiceType(),doctorSku.getServiceTypeId());
        boolean businessIdCheck = Objects.equals(cardConfigInfo.getBusinessType(),doctorSku.getBusinessType());
        boolean sceneCodeCheck = Objects.equals(cardConfigInfo.getSceneCode(),doctorSku.getSceneCode());
        return serviceIdCheck && businessIdCheck && sceneCodeCheck;
    }
}

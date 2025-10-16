package com.jd.newnethp.diag.front.center.service.patient.im.recommendservice.impl;

import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorDetailDTO;
import com.jd.newnethp.diag.front.center.service.patient.afterdiag.AfterPreDiagorderService;
import com.jd.newnethp.diag.front.center.service.patient.im.recommendservice.CheckRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * IM推荐医生服务开药门诊入口展示逻辑
 *
 * @author pengdeman
 */
@Slf4j
@Service("checkApplyPrescribe")
public class CheckApplyPrescribeServiceImpl implements CheckRuleService {

    @Autowired
    private AfterPreDiagorderService afterPreDiagorderService;
    @Autowired
    private DuccUtil duccUtil;

    @Override
    public Boolean imServiceCheckRule(DoctorDetailDTO doctorDetailDTO, Map<String, Object> config, String pin) {
        log.info("CheckApplyPrescribeServiceImpl->imServiceCheckRule->doctorId={}, userPin={}, secondDepartId={}", doctorDetailDTO.getDoctorId(), pin, doctorDetailDTO.getSecondDepartId());
        try {
            if(StringUtil.isEmpty(pin)) {
                return false;
            }
            if (duccUtil.getBooleanConfig(DuccResource.DEGRADATION_SWITCH_CONFIG, "oldInterfaceSwitch", Boolean.TRUE)) {
                return afterPreDiagorderService.judgePrescriptionClinicShow(pin, doctorDetailDTO.getDoctorId());
            } else {
                return afterPreDiagorderService.judgePrescriptionClinicServiceAndRelation(pin, doctorDetailDTO.getDoctorId());
            }
        } catch (Throwable e) {
            log.error("CheckApplyPrescribeServiceImpl->imServiceCheckRule->error=", e);
        }
        return false;
    }
}

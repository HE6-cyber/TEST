package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;

import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-05-09 19:47
 */
public interface DoctorListTopRuleUnit {
    List<Long> topDoctor(List<Long> doctorIds, String userPin, UserBeneficialDTO userBeneficialDTO);
}

package com.jd.newnethp.diag.front.center.service.patient.base;

import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;

import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-05-09 18:07
 */
public interface DoctorListSortRuleUnit {
    List<Long> doctorSort(Long benefitId,List<Long> doctorIds, UserBeneficialDTO userBeneficialDTO,List<DoctorListItemDTO> doctorListItemDTOS);

}

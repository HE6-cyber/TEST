package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorListSort;

import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSortRuleUnit;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.ScheduleTemplateExportClientRPC;
import com.jdh.nethp.schedule.client.domain.DoctorEarliestScheduleStatusDTO;
import groovy.util.logging.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-05-09 19:31
 */
@Slf4j
@Service("doctorListSortByNature")
public class DoctorListSortByNatureImpl implements DoctorListSortRuleUnit {
    @Override
    public List<Long> doctorSort(Long benefitId,List<Long> doctorIds, UserBeneficialDTO userBeneficialDTO,List<DoctorListItemDTO> doctorListItemDTOS){
        return doctorIds;
    }
}

package com.jd.newnethp.diag.front.center.service.rpc.benefical;

import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jdh.nethp.schedule.client.domain.DoctorEarliestScheduleStatusDTO;
import com.jdh.nethp.schedule.client.domain.DoctorItem;
import com.jdh.nethp.schedule.client.domain.ScheduleTemplateClientDTO;

import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-05-08 16:01
 * 查找医生排班表，并按照排班顺序排序
 */
public interface ScheduleTemplateExportClientRPC {
    List<DoctorEarliestScheduleStatusDTO> batchQueryDoctorEarliestSchedule(Long benefitId,List<Long> doctorIds,Integer itemType,List<DoctorListItemDTO> doctorListItemDTOS);

    List<ScheduleTemplateClientDTO> queryScheduleByConfigDate(String originOrgId, Date fromDay,Date toDay,String pin,String originItemId);

    List<DoctorEarliestScheduleStatusDTO> batchQueryDoctorSchedule(HashMap<Long,List<DoctorItem>> skuMap, List<DoctorListItemDTO> doctorListItemDTOS);

}

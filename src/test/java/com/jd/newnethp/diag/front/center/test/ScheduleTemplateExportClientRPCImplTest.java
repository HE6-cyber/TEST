package com.jd.newnethp.diag.front.center.test;

import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.impl.ScheduleTemplateExportClientRPCImpl;
import com.jdh.nethp.schedule.client.domain.DoctorEarliestScheduleStatusDTO;
import com.jdh.nethp.schedule.client.service.ScheduleTemplateExportClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-05-25 10:31
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(Mockito.class)
public class ScheduleTemplateExportClientRPCImplTest {
    @InjectMocks
    private ScheduleTemplateExportClientRPCImpl scheduleTemplateExportClientRPC;
    @Mock
    private ScheduleTemplateExportClient scheduleTemplateExportClient;
    @Mock
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;
    @Test
    public void batchQueryDoctorEarliestScheduleTest(){
        List<Long> doctorIds = new ArrayList<>(Arrays.asList(2L, 3L, 4L, 1L));
        List<DoctorEarliestScheduleStatusDTO> dtos = new ArrayList<>();
        DoctorEarliestScheduleStatusDTO dto = new DoctorEarliestScheduleStatusDTO();
        dto.setOriginOrgId(2L);
        dtos.add(dto);
        DoctorEarliestScheduleStatusDTO dto2 = new DoctorEarliestScheduleStatusDTO();
        dto2.setOriginOrgId(1L);
        dto2.setEarliestScheduleDate(new Date(2022));
        dto2.setStartHour(2);
        dto2.setStartMinute(30);
        dtos.add(dto2);
        DoctorEarliestScheduleStatusDTO dto3 = new DoctorEarliestScheduleStatusDTO();
        dto3.setOriginOrgId(3L);
        dto3.setEarliestScheduleDate(new Date(2022));
        dto3.setStartHour(2);
        dto3.setStartMinute(32);
        dtos.add(dto3);
        DoctorEarliestScheduleStatusDTO dto4 = new DoctorEarliestScheduleStatusDTO();
        dto4.setOriginOrgId(4L);
        dtos.add(dto4);
        JsfResult result = JsfResultUtil.buildSuccessJsfResult(dtos);
        PowerMockito.when(scheduleTemplateExportClient.batchQueryDoctorEarliestSchedule(Mockito.any(),Mockito.any())).thenReturn(result);
        List<EquityCategoryDoctorDTO> equityCategoryDoctorDTOS = new ArrayList<>();
        EquityCategoryDoctorDTO equityCategoryDoctorDTO = new EquityCategoryDoctorDTO();
        equityCategoryDoctorDTO.setSkuId(123L);
        equityCategoryDoctorDTO.setDoctorId(2L);
        equityCategoryDoctorDTOS.add(equityCategoryDoctorDTO);
        EquityCategoryDoctorDTO equityCategoryDoctorDTO2 = new EquityCategoryDoctorDTO();
        equityCategoryDoctorDTO2.setSkuId(123L);
        equityCategoryDoctorDTO2.setDoctorId(1L);
        equityCategoryDoctorDTOS.add(equityCategoryDoctorDTO2);
        EquityCategoryDoctorDTO equityCategoryDoctorDTO3 = new EquityCategoryDoctorDTO();
        equityCategoryDoctorDTO3.setSkuId(123L);
        equityCategoryDoctorDTO3.setDoctorId(3L);
        equityCategoryDoctorDTOS.add(equityCategoryDoctorDTO3);
        EquityCategoryDoctorDTO equityCategoryDoctorDTO4 = new EquityCategoryDoctorDTO();
        equityCategoryDoctorDTO4.setSkuId(123L);
        equityCategoryDoctorDTO4.setDoctorId(4L);
        equityCategoryDoctorDTOS.add(equityCategoryDoctorDTO4);
        PowerMockito.when(rightItemRecordServiceRpc.getItemDoctorInfo(Mockito.any())).thenReturn(equityCategoryDoctorDTOS);
        List<DoctorListItemDTO> doctorListItemDTOS = new ArrayList<>();
        DoctorListItemDTO doctorListItemDTO1 = new DoctorListItemDTO();
        doctorListItemDTO1.setDoctorId(1L);
        DoctorListItemDTO doctorListItemDTO2 = new DoctorListItemDTO();
        doctorListItemDTO2.setDoctorId(2L);
        DoctorListItemDTO doctorListItemDTO3 = new DoctorListItemDTO();
        doctorListItemDTO3.setDoctorId(3L);
        DoctorListItemDTO doctorListItemDTO4 = new DoctorListItemDTO();
        doctorListItemDTO4.setDoctorId(4L);
        doctorListItemDTOS.add(doctorListItemDTO1);
        doctorListItemDTOS.add(doctorListItemDTO2);
        doctorListItemDTOS.add(doctorListItemDTO3);
        doctorListItemDTOS.add(doctorListItemDTO4);
        List<DoctorEarliestScheduleStatusDTO> doctorEarliestScheduleStatusDTOS = scheduleTemplateExportClientRPC.batchQueryDoctorEarliestSchedule(123L,doctorIds,2,doctorListItemDTOS);
        System.out.println(JsonUtil.toJSONString(doctorEarliestScheduleStatusDTOS));
    }
}

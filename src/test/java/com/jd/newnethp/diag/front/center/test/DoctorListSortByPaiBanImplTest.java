package com.jd.newnethp.diag.front.center.test;

import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.reservation.center.export.outpatienthall.param.DoctorScheduleParam;
import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorListSort.DoctorListSortByPaiBanImpl;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.ScheduleTemplateExportClientRPC;
import com.jdh.nethp.schedule.client.domain.DoctorEarliestScheduleStatusDTO;
import com.jdh.nethp.schedule.client.service.ScheduleTemplateExportClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-05-11 15:05
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorListSortByPaiBanImplTest {
    @InjectMocks
    private DoctorListSortByPaiBanImpl doctorListSortByPaiBanImpl;
    @Mock
    private ScheduleTemplateExportClientRPC scheduleTemplateExportClientRPC;


    @Test
    public void DoctorListSortByPaiBanImplTest(){
        //public List<Long> doctorSort(List<Long> doctorIds, UserBeneficialDTO userBeneficialDTO)
        UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
        RightPropsRelationDTO rightPropsRelationDTO = new RightPropsRelationDTO();
        rightPropsRelationDTO.setPropId(138608536715265L);
        rightPropsRelationDTO.setPropvalueName("20000");
        userBeneficialDTO.setRightProps(new ArrayList<>(Arrays.asList(rightPropsRelationDTO)));
        userBeneficialDTO.setBeneficialType(1234);
        userBeneficialDTO.setSkuId(111L);
        userBeneficialDTO.setServicePackageRecordId(2222L);
        List<Long> doctorIds = new ArrayList<>(Arrays.asList(2L, 3L, 4L, 1L));
        List<DoctorEarliestScheduleStatusDTO> dtos = new ArrayList<>();
        DoctorEarliestScheduleStatusDTO dto = new DoctorEarliestScheduleStatusDTO();
        dto.setOriginOrgId(2L);
        dtos.add(dto);
        DoctorEarliestScheduleStatusDTO dto2 = new DoctorEarliestScheduleStatusDTO();
        dto2.setOriginOrgId(1L);
        dtos.add(dto2);
        DoctorEarliestScheduleStatusDTO dto3 = new DoctorEarliestScheduleStatusDTO();
        dto3.setOriginOrgId(3L);
        dtos.add(dto3);
        DoctorEarliestScheduleStatusDTO dto4 = new DoctorEarliestScheduleStatusDTO();
        dto4.setOriginOrgId(4L);
        dtos.add(dto4);
        PowerMockito.when(scheduleTemplateExportClientRPC.batchQueryDoctorEarliestSchedule(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.anyList())).thenReturn(dtos);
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
        doctorIds = doctorListSortByPaiBanImpl.doctorSort(123L,doctorIds,userBeneficialDTO,doctorListItemDTOS);
        System.out.println(doctorIds);
    }
}

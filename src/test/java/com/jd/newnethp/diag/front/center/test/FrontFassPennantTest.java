package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.script.doctordetail.OrderDetailVegaPennant;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.DoctorInfoSearchExportClientRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.doctordiag.impl.DoctorExportRpcImpl;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorServiceInfoClientDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import groovy.lang.Binding;

import java.util.ArrayList;
import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-07-19 14:28
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class FrontFassPennantTest {
    @InjectMocks
    private OrderDetailVegaPennant fass;
    @Mock
    private DoctorInfoSearchExportClientRpcImpl doctorInfoSearchExportClientRpc;
    @Mock
    private DoctorExportRpcImpl doctorExportRpc;
    @Test
    public void runTest(){
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = new DoctorInfoDetailClientDTO();
        List<DoctorServiceInfoClientDTO> doctorServiceList = new ArrayList<>();
        DoctorServiceInfoClientDTO doctorServiceInfoClientDTO = new DoctorServiceInfoClientDTO();
        doctorServiceInfoClientDTO.setSkuId(123L);
        doctorServiceList.add(doctorServiceInfoClientDTO);
        doctorInfoDetailClientDTO.setDoctorServiceInfoClientDTO(doctorServiceList);
        PowerMockito.when(doctorInfoSearchExportClientRpc.queryFictitiousDoctor(Mockito.anyInt(),Mockito.any())).thenReturn(doctorInfoDetailClientDTO);
        List<DiagInfoDTO> diagInfoDTOList = new ArrayList<>();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setSkuId(123L);
        diagInfoDTO.setTenantType("JD8888");
        diagInfoDTOList.add(diagInfoDTO);
        //PowerMockito.when(doctorExportRpc.queryPennantList(Mockito.any())).thenReturn(diagInfoDTOList);
        System.out.println(JsonUtil.toJSONString(fass.run(binding())));;
    }
    private Binding binding(){
        Long doctorId = 123L;
        Binding binding = new Binding();
        binding.setVariable("doctorId",doctorId);
        return binding;
    }
}

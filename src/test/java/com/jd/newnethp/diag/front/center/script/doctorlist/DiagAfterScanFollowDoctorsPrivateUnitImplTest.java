package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.rpc.member.MemberInfoExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoQueryDTO;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DiagAfterScanFollowDoctorsPrivateUnitImplTest {

    @Mock
    private MemberInfoExportRpc mockMemberInfoExportRpc;
    @Mock
    private PatientHealthRecordRpc mockPatientHealthRecordRpc;

    @InjectMocks
    private DiagAfterScanFollowDoctorsPrivateUnitImpl diagAfterScanFollowDoctorsPrivateUnitImplUnderTest;

    @Test
    public void testRun() throws Exception {
        final Binding binding = new Binding(new HashMap<>());

        final IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setId(0L);
        intHosPatientInfoDTO.setPatientName("patientName");
        intHosPatientInfoDTO.setSex(0);
        intHosPatientInfoDTO.setPhone("phone");
        intHosPatientInfoDTO.setPatientId(0L);
        final List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = Arrays.asList(intHosPatientInfoDTO);
        when(mockPatientHealthRecordRpc.getPatientInfoList("patientPin")).thenReturn(intHosPatientInfoDTOS);

        final MemberInfoDTO memberInfoDTO = new MemberInfoDTO();
        memberInfoDTO.setDoctorPin("doctorPin");
        memberInfoDTO.setMemberStartTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        memberInfoDTO.setMemberEndTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        memberInfoDTO.setPatientId(0L);
        memberInfoDTO.setDoctorId(0L);
        final List<MemberInfoDTO> memberInfoDTOS = Arrays.asList(memberInfoDTO);
        when(mockMemberInfoExportRpc.queryMultiDimensionByCondition(any(MemberInfoQueryDTO.class)))
                .thenReturn(memberInfoDTOS);

        final Object result = diagAfterScanFollowDoctorsPrivateUnitImplUnderTest.run(binding);
        Assert.assertNotNull(result);
    }

    @Test
    public void testRun_PatientHealthRecordRpcReturnsNoItems() {
        final Binding binding = new Binding(new HashMap<>());
        when(mockPatientHealthRecordRpc.getPatientInfoList("patientPin")).thenReturn(Collections.emptyList());

        final Object result = diagAfterScanFollowDoctorsPrivateUnitImplUnderTest.run(binding);

        assertNull(result);
    }

    @Test
    public void testRun_MemberInfoExportRpcReturnsNoItems() {
        final Binding binding = new Binding(new HashMap<>());

        final IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setId(0L);
        intHosPatientInfoDTO.setPatientName("patientName");
        intHosPatientInfoDTO.setSex(0);
        intHosPatientInfoDTO.setPhone("phone");
        intHosPatientInfoDTO.setPatientId(0L);
        final List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = Arrays.asList(intHosPatientInfoDTO);
        when(mockPatientHealthRecordRpc.getPatientInfoList("patientPin")).thenReturn(intHosPatientInfoDTOS);

        when(mockMemberInfoExportRpc.queryMultiDimensionByCondition(any(MemberInfoQueryDTO.class)))
                .thenReturn(Collections.emptyList());

        final Object result = diagAfterScanFollowDoctorsPrivateUnitImplUnderTest.run(binding);

        assertNull(result);
    }
}

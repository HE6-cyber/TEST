package com.jd.newnethp.diag.front.center.script;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import java.util.Map;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.script.prediagguide.process.PreDiagModicalRecordWellcomeProcess_Script;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.rpc.review.MedicalRecordReviewExportRpc;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.MedicalRecordInformationDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.ExamineDoctorStatusEnum;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.enums.ExamineOperateStatusEnum;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
@RunWith(PowerMockRunner.class)
@PrepareForTest({MedicalRecordReviewExportRpc.class, Maps.class})
public class FrontFassMedicalRecordBusinessPollingTest {

    @InjectMocks
    private FrontFassMedicalRecordBusinessPolling script;
    @Mock
    private MedicalRecordReviewExportRpc medicalRecordReviewExportRpc;
    @Test
    public void testRun() throws Exception {

        // 创建mock对象
        // 设置mock对象的行为
        MedicalRecordInformationDTO medicalRecordInformationMock = mock(MedicalRecordInformationDTO.class);
        when(medicalRecordInformationMock.getDiagId()).thenReturn(123L);
        when(medicalRecordInformationMock.getExamineDoctorStatus()).thenReturn(ExamineDoctorStatusEnum.Examine_Reject.getCode());
        when(medicalRecordInformationMock.getExamineOperateStatus()).thenReturn(ExamineOperateStatusEnum.Examine_Reject.getCode());
        when(medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(anyString(), anyLong(), anyString())).thenReturn(medicalRecordInformationMock);

        Binding binding = new Binding();
        binding.setVariable("pin", "123");
        binding.setVariable("doctorId", 11111L);
        binding.setVariable("tenantType", "JD8888");
        Object result = script.run(binding);
        Map<String, Object> map = (Map<String, Object>) result;
        assertEquals(map.get("operationType"),1);
        assertNotNull(map.get("jumpUrl"));

        when(medicalRecordInformationMock.getDiagId()).thenReturn(null);
        when(medicalRecordInformationMock.getExamineDoctorStatus()).thenReturn(ExamineDoctorStatusEnum.Examine_Wait.getCode());
        when(medicalRecordInformationMock.getExamineOperateStatus()).thenReturn(ExamineOperateStatusEnum.Examine_Wait.getCode());
        when(medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(anyString(), anyLong(), anyString())).thenReturn(medicalRecordInformationMock);
        Object result1 = script.run(binding);
        Map<String, Object> map1 = (Map<String, Object>) result1;
        assertNull(map1.get("operationType"));

        when(medicalRecordInformationMock.getDiagId()).thenReturn(null);
        when(medicalRecordInformationMock.getExamineDoctorStatus()).thenReturn(ExamineDoctorStatusEnum.Examine_Wait.getCode());
        when(medicalRecordInformationMock.getExamineOperateStatus()).thenReturn(ExamineOperateStatusEnum.Examine_Reject.getCode());
        when(medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(anyString(), anyLong(), anyString())).thenReturn(medicalRecordInformationMock);
        Object result2 = script.run(binding);
        Map<String, Object> map2 = (Map<String, Object>) result2;
        assertEquals(map2.get("operationType"),2);
    }
}
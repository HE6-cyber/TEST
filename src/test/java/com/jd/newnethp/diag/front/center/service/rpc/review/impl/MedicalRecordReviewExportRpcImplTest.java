package com.jd.newnethp.diag.front.center.service.rpc.review.impl;

import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.util.StringUtil;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.MedicalRecordReviewExport;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.dto.MedicalRecordInformationDTO;
import com.jdh.afterdiag.medicalrecord.export.medicalrecordreview.params.MedicalRecordInformationParam;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MedicalRecordReviewExport.class, StringUtil.class})
public class MedicalRecordReviewExportRpcImplTest {
    @InjectMocks
    private MedicalRecordReviewExportRpcImpl medicalRecordReviewExportRpc;
    @Mock
    private MedicalRecordReviewExport medicalRecordReviewExport;
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void testQueryMedicalRecordInformationByUserPinAndDoctorId() throws Exception {
        // Mock input parameters
        String userPin = "userPin";
        Long doctorId = 1L;
        String tenantType = "tenantType";
        // Mock MedicalRecordInformationParam
        MedicalRecordInformationParam medicalRecordInformationParam = new MedicalRecordInformationParam();
        medicalRecordInformationParam.setUserPin(userPin);
        medicalRecordInformationParam.setDoctorId(doctorId);
        medicalRecordInformationParam.setTenantType(tenantType);
        // Mock JsfResult
        JsfResult<MedicalRecordInformationDTO> result = new JsfResult<>();
        result.setCode(BusinessErrorCode.SUCCESS.getCode());
        MedicalRecordInformationDTO medicalRecordInformationDTO = new MedicalRecordInformationDTO();
        result.setData(medicalRecordInformationDTO);
        // Mock static method StringUtil.isBlank()
        PowerMockito.whenNew(MedicalRecordInformationParam.class).withNoArguments().thenReturn(medicalRecordInformationParam);
        PowerMockito.when(medicalRecordReviewExport.queryMedicalRecordInformationByUserPinAndDoctorIdForRotation(medicalRecordInformationParam, Mockito.any())).thenReturn(result);
        // Call the method to be tested
        MedicalRecordInformationDTO resultDTO = medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(userPin, doctorId, tenantType);
        // Verify the result
        Assert.assertNotNull(resultDTO);
        Assert.assertEquals(medicalRecordInformationDTO, resultDTO);
    }
}
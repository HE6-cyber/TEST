package com.jd.newnethp.diag.front.center.service.patient.afterdiag.impl;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.common.constants.DoctorListConfigConstants;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.QueryLoggedMedicalRecordTargetResponseDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.QueryLoggedMedicalRecordTargetParam;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.review.MedicalRecordReviewExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DoctorPatientExportRpc;
import org.apache.commons.lang.StringUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MedicalRecordReviewExportRpc.class, Maps.class})
public class AfterPreDiagorderServiceImplTest{
    @InjectMocks
    private AfterPreDiagorderServiceImpl afterPreDiagorderService;
    @Mock
    private DoctorPatientExportRpc doctorPatientExportRpc;

    @Mock
    private DuccUtil duccUtil;

    @Mock
    private MedicalRecordReviewExportRpc medicalRecordReviewExportRpc;

    @Test
    public void testConfig() {
        // Setup
        String userPin = "123456";
        GrayscaleService grayscaleService = Mockito.mock(GrayscaleService.class);
        DuccUtil duccUtil = Mockito.mock(DuccUtil.class);
        PageTouchstoneResult pageTouchstoneResult = Mockito.mock(PageTouchstoneResult.class);
        Mockito.when(grayscaleService.pageTouchstone(Mockito.anyString(), Mockito.anyString(), Mockito.isNull(), Mockito.isNull())).thenReturn(pageTouchstoneResult);
        Mockito.when(pageTouchstoneResult.getGrayscaleResultBool()).thenReturn(true);
        Mockito.when(duccUtil.getStringConfig(Mockito.eq(DuccResource.CORE_SYSTEM), Mockito.eq(DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS_TO_LOGGED + "_new"), Mockito.anyString())).thenReturn("configValue");
        Mockito.when(duccUtil.getStringConfig(Mockito.eq(DuccResource.CORE_SYSTEM), Mockito.eq(DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS), Mockito.anyString())).thenReturn("configValue");

        // Test
        String config = null;
        if (StringUtils.isNotBlank(userPin)) {
            pageTouchstoneResult.setGrayscaleResultBool(true);
            config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS_TO_LOGGED + "_new", "");
        } else {
            config = duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS, "");
        }

        // Verify
        Assert.assertEquals("configValue", config);
        //Mockito.verify(grayscaleService).pageTouchstone(Mockito.anyString(), Mockito.anyString(), Mockito.isNull(), Mockito.isNull());
        Mockito.verify(duccUtil).getStringConfig(Mockito.eq(DuccResource.CORE_SYSTEM), Mockito.eq(DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS_TO_LOGGED + "_new"), Mockito.anyString());
        Mockito.verify(duccUtil, Mockito.never()).getStringConfig(Mockito.eq(DuccResource.CORE_SYSTEM), Mockito.eq(DoctorListConfigConstants.DOCTOR_LIST_SCAN_FOLLOW_DOCTORS), Mockito.anyString());
    }

    @Test
    public void testQueryLoggedMedicalRecordJumpTarget() throws Exception {

        when(duccUtil.getStringConfig(any(),anyString(),anyString())).thenReturn(getDuccDepts());
        // 创建参数对象
        QueryLoggedMedicalRecordTargetParam request = new QueryLoggedMedicalRecordTargetParam();
        request.setTenantType("exampleTenant");
        request.setDoctorId(123456L);
        request.setUserPin("exampleUser");
        request.setBusinessSource("exampleBusiness");
        // 创建预期的返回对象
        QueryLoggedMedicalRecordTargetResponseDTO expectedResponse = new QueryLoggedMedicalRecordTargetResponseDTO();
        expectedResponse.setUrl("exampleUrl");
        List<Map<String,Object>> listMap = Lists.newArrayList();
        when(doctorPatientExportRpc.queryDiagAfterOrder(anyString(), anyLong())).thenReturn(listMap);
        when(medicalRecordReviewExportRpc.queryMedicalRecordInformationByUserPinAndDoctorId(anyString(),anyLong(),anyString())).thenReturn(null);
        QueryLoggedMedicalRecordTargetResponseDTO queryLoggedMedicalRecordTargetResponseDTO = afterPreDiagorderService.queryLoggedMedicalRecordJumpTarget(request);
        assertNotNull(queryLoggedMedicalRecordTargetResponseDTO.getUrl());

    }


    private String getDuccDepts(){
        return "[\n" +
                "  {\n" +
                "    \"skipType\": 1,\n" +
                "    \"appUrl\": \"/pages/webview/index?h5_url=https%3A%2F%2Fm.healthjd.com%2Fs%2FReportDoctorNew%3FbusinessSource%3D${businessSource}%26tenantType%3D${tenantType}%26appId%3D${appId}%26openId%3D${openId}%26channel%3D13%26a%3D医生列表\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 2,\n" +
                "    \"appUrl\": \"\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 3,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fim.healthjd.com%2Fim%2F%3FrelationId%3D${relationId}%26a%3D聊天im页\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 4,\n" +
                "    \"appUrl\": \"\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 5,\n" +
                "    \"appUrl\": \"\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 6,\n" +
                "    \"appUrl\": \"/pages/afterDiagnosis/index?doctorId=${doctorId}&businessSource=${businessSource}&openId=${openId}&appId=${appId}\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 7,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fm.healthjd.com%2Fdoctor%2F${doctorId}%3FdoctorId%3D${doctorId}\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 8,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 9,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 10,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 11,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 12,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}%26skipStep=serveCard\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 13,\n" +
                "    \"appUrl\": \"/pages/middleConsultationIsLogin/index?appId=${appId}&businessSource=${businessSource}&doctorId=${doctorId}&tenantType=${tenantType}&openId=${openId}&patientId=${patientId}&skipStep=serveCard\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 14,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fim.healthjd.com%2Fim%2F%3FdiagId%3D${diagId}%26sceneFrom%3DafterDiagWeChat%26a%3D聊天im页\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 15,\n" +
                "    \"appUrl\": \"/pages/webview/index?h5_url=https%3A%2F%2Fm.healthjd.com%2Fdoctor%2F${doctorId}%3FdoctorId%3D${doctorId}\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 16,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fm.healthjd.com%2Fs%2Finquiry%2Fhistory\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 17,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}%3inquiryGuideScene%3D54\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"skipType\": 18,\n" +
                "    \"appUrl\": \"https%3A%2F%2Fm.healthjd.com%2FjdhHealth%2Finquiry%2FpreInquiry%3FbusinessSource%3D${businessSource}%26doctorId%3D${doctorId}\"\n" +
                "  }\n" +
                "]";
    }
}
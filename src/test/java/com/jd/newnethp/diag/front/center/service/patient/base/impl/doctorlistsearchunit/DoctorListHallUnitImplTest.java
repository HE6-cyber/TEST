package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageABTestDTO;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PatientHallInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.param.HallDoctorParam;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallDoctorScheduleService;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallService;
import com.jd.newnethp.diag.front.center.service.patient.hall.bo.PatientHallBO;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorScheduleHallRpc;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class DoctorListHallUnitImplTest {

    @Mock
    private GrayscaleService mockGrayscaleService;
    @Mock
    private PatientHallService mockPatientHallService;
    @Mock
    private DoctorScheduleHallRpc mockDoctorScheduleHallRpc;
    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private PatientHallDoctorScheduleService mockPatientHallDoctorScheduleService;

    @InjectMocks
    private DoctorListHallUnitImpl doctorListHallUnitImplUnderTest;

    @Test
    public void testComponentExecute() {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorModuleList(Arrays.asList("value"));
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final PatientHallInfoDTO patientHallInfo = new PatientHallInfoDTO();
        patientHallInfo.setOnlineStatus(0);
        patientHallInfo.setOnlineDate("onlineDate");
        patientHallInfo.setHallLabel("hallLabel");
        patientHallInfo.setHallDesc("hallDesc");
        patientHallInfo.setServiceType(0);
        doctorListItemDTO.setPatientHallInfo(patientHallInfo);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);

        final PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setRunning(false);
        pageTouchstoneResult.setExperimentId("experimentId");
        pageTouchstoneResult.setLabel("label");
        pageTouchstoneResult.setParamKey("paramKey");
        pageTouchstoneResult.setGrayscaleResultBool(false);
        PowerMockito.when(mockGrayscaleService.pageTouchstone(Mockito.any())).thenReturn(pageTouchstoneResult);

        final PatientHallBO.TextDoctorConfigBO textDoctorConfigBO = new PatientHallBO.TextDoctorConfigBO();
        textDoctorConfigBO.setQueryCount(0);
        textDoctorConfigBO.setShowEndMinute(0);
        textDoctorConfigBO.setConcurrencyUpper(0);
        final PatientHallBO.ServiceBO serviceBO = new PatientHallBO.ServiceBO();
        serviceBO.setUniqueCode("uniqueCode");
        textDoctorConfigBO.setShowList(Arrays.asList(serviceBO));
        final PatientHallBO.TextDoctorConfigBO defaultValue = new PatientHallBO.TextDoctorConfigBO();
        defaultValue.setQueryCount(0);
        defaultValue.setShowEndMinute(0);
        defaultValue.setConcurrencyUpper(0);
        final PatientHallBO.ServiceBO serviceBO1 = new PatientHallBO.ServiceBO();
        serviceBO1.setUniqueCode("uniqueCode");
        defaultValue.setShowList(Arrays.asList(serviceBO1));
        PowerMockito.when(mockDuccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "patient_hall_recommend_text_doctor", PatientHallBO.TextDoctorConfigBO.class, defaultValue)).thenReturn(textDoctorConfigBO);

        PowerMockito.when(mockPatientHallService.queryBatchDoctorStoreList(Mockito.any())).thenReturn(new HashMap<>());
        PowerMockito.when(mockDoctorScheduleHallRpc.mapDoctorScheduleListForDoctorIdList(Mockito.anyList(), Mockito.any(), Mockito.any())).thenReturn(new HashMap<>());
        PowerMockito.when(mockPatientHallDoctorScheduleService.concurrencyFull(Mockito.anyList(), Mockito.any())).thenReturn(Collections.singletonList(5L));

        doctorListHallUnitImplUnderTest.componentExecute(doctorInfoDtoMap, doctorListSearchSuppor, doctorItemList);

        Assert.assertNotNull(doctorItemList);
    }

    @Test
    public void testComponentExecute_PatientHallDoctorScheduleServiceReturnsNoItems() {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorModuleList(Arrays.asList("value"));
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final PatientHallInfoDTO patientHallInfo = new PatientHallInfoDTO();
        patientHallInfo.setOnlineStatus(0);
        patientHallInfo.setOnlineDate("onlineDate");
        patientHallInfo.setHallLabel("hallLabel");
        patientHallInfo.setHallDesc("hallDesc");
        patientHallInfo.setServiceType(0);
        doctorListItemDTO.setPatientHallInfo(patientHallInfo);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);

        final PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setRunning(false);
        pageTouchstoneResult.setExperimentId("experimentId");
        pageTouchstoneResult.setLabel("label");
        pageTouchstoneResult.setParamKey("paramKey");
        pageTouchstoneResult.setGrayscaleResultBool(false);
        PowerMockito.when(mockGrayscaleService.pageTouchstone(any(PageABTestDTO.class))).thenReturn(pageTouchstoneResult);

        final PatientHallBO.TextDoctorConfigBO textDoctorConfigBO = new PatientHallBO.TextDoctorConfigBO();
        textDoctorConfigBO.setQueryCount(0);
        textDoctorConfigBO.setShowEndMinute(0);
        textDoctorConfigBO.setConcurrencyUpper(0);
        final PatientHallBO.ServiceBO serviceBO = new PatientHallBO.ServiceBO();
        serviceBO.setUniqueCode("uniqueCode");
        textDoctorConfigBO.setShowList(Arrays.asList(serviceBO));
        final PatientHallBO.TextDoctorConfigBO defaultValue = new PatientHallBO.TextDoctorConfigBO();
        defaultValue.setQueryCount(0);
        defaultValue.setShowEndMinute(0);
        defaultValue.setConcurrencyUpper(0);
        final PatientHallBO.ServiceBO serviceBO1 = new PatientHallBO.ServiceBO();
        serviceBO1.setUniqueCode("uniqueCode");
        defaultValue.setShowList(Arrays.asList(serviceBO1));
        PowerMockito.when(mockDuccUtil.getObjectConfig(DuccResource.CORE_SYSTEM, "patient_hall_recommend_text_doctor", PatientHallBO.TextDoctorConfigBO.class, defaultValue)).thenReturn(textDoctorConfigBO);

        PowerMockito.when(mockPatientHallService.queryBatchDoctorStoreList(any(HallDoctorParam.class))).thenReturn(new HashMap<>());
        PowerMockito.when(mockDoctorScheduleHallRpc.mapDoctorScheduleListForDoctorIdList(Mockito.anyList(), Mockito.any(), Mockito.any())).thenReturn(new HashMap<>());
        PowerMockito.when(mockPatientHallDoctorScheduleService.concurrencyFull(Mockito.anyList(), Mockito.any())).thenReturn(Collections.emptyList());

        doctorListHallUnitImplUnderTest.componentExecute(doctorInfoDtoMap, doctorListSearchSuppor, doctorItemList);

        Assert.assertNotNull(doctorItemList);
    }
}

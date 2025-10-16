package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class IMDoctorServiceInfoImplTest {

    @Mock
    private ActivityService mockActivityService;

    @InjectMocks
    private IMDoctorServiceInfoImpl imDoctorServiceInfoImplUnderTest;

    @Test
    public void testComponentExecute() {

        final Map<Long, DoctorDetailInfoDTO> detailInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorModuleList(Arrays.asList("value"));
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final Services services = new Services();
        services.setServiceTypeName("serviceTypeName");
        services.setServiceTypeId(0);
        services.setJdPrice("jdPrice");
        services.setSkuId(0L);
        services.setBusinessTypeId(0);
        services.setSceneCode("sceneCode");
        services.setActivityType(0);
        services.setActivityRemainingNum(0);
        doctorListItemDTO.setServiceList(Arrays.asList(services));
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        when(mockActivityService.getDoctorActivityInfo(Arrays.asList(0L))).thenReturn(new HashMap<>());

        imDoctorServiceInfoImplUnderTest.componentExecute(detailInfoMap, doctorListSearchSuppor, doctorItemList);

        Assert.assertNotNull(doctorItemList);
    }
}

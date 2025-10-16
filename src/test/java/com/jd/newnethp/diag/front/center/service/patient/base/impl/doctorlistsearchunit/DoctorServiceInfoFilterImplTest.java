package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import cn.hutool.core.lang.Assert;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorServiceInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.PriceDiscountsVolunteerDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.activity.ActivityService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorServiceInfoFilterImplTest {

    @Mock
    private ActivityService mockActivityService;

    @InjectMocks
    private DoctorServiceInfoFilterImpl doctorServiceInfoFilterImplUnderTest;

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
        final DoctorServiceInfoDTO doctorServiceInfo = new DoctorServiceInfoDTO();
        doctorServiceInfo.setDoctorServiceInfoList(Arrays.asList("value"));
        doctorListItemDTO.setDoctorServiceInfo(doctorServiceInfo);
        final PriceDiscountsVolunteerDiagDTO priceDiscountsVolunteerDiag = new PriceDiscountsVolunteerDiagDTO();
        priceDiscountsVolunteerDiag.setServiceMinPrice("serviceMinPrice");
        priceDiscountsVolunteerDiag.setVolunteerDiag(false);
        priceDiscountsVolunteerDiag.setActivityRemainingNum(0);
        doctorListItemDTO.setPriceDiscountsVolunteerDiag(priceDiscountsVolunteerDiag);
        doctorListItemDTO.setLowestSku(0L);
        doctorListItemDTO.setmTest("mTest");
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        PowerMockito.when(mockActivityService.getDoctorActivityInfo(Mockito.anyList())).thenReturn(new HashMap<>());

        doctorServiceInfoFilterImplUnderTest.componentExecute(detailInfoMap, doctorListSearchSuppor, doctorItemList);

        Assert.notNull(doctorItemList);
    }
}

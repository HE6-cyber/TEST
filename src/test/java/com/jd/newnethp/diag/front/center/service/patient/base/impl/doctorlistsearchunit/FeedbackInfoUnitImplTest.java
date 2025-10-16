package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import cn.hutool.core.lang.Assert;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.*;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorAverageResponseTimeService;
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

@RunWith(MockitoJUnitRunner.class)
public class FeedbackInfoUnitImplTest {

    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private DoctorAverageResponseTimeService mockDoctorAverageResponseTimeService;

    @InjectMocks
    private FeedbackInfoUnitImpl feedbackInfoUnitImplUnderTest;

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
        final DoctorBaseInfoDTO doctorInfo = new DoctorBaseInfoDTO();
        doctorInfo.setDoctorName("doctorName");
        doctorListItemDTO.setDoctorInfo(doctorInfo);
        final FeedbackInfoDTO feedbackInfo = new FeedbackInfoDTO();
        final DoctorAverageResponseTimeDTO averageResponseTimeDTO = new DoctorAverageResponseTimeDTO();
        feedbackInfo.setAverageResponseTimeDTO(averageResponseTimeDTO);
        doctorListItemDTO.setFeedbackInfo(feedbackInfo);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_list_feedback_script", "")).thenReturn("result");

        final DoctorAverageResponseTimeDTO doctorAverageResponseTimeDTO = new DoctorAverageResponseTimeDTO();
        doctorAverageResponseTimeDTO.setAverageResponseTime("averageResponseTime");
        doctorAverageResponseTimeDTO.setTimeUnit("timeUnit");
        doctorAverageResponseTimeDTO.setPrefixText("prefixText");
        doctorAverageResponseTimeDTO.setSuffixText("suffixText");
        PowerMockito.when(mockDoctorAverageResponseTimeService.getResponseTimeByDoctorId(Mockito.any())).thenReturn(doctorAverageResponseTimeDTO);

        feedbackInfoUnitImplUnderTest.componentExecute(detailInfoMap, doctorListSearchSuppor, doctorItemList);

        Assert.notNull(doctorItemList.get(0).getFeedbackInfo());
    }
}

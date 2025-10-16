package com.jd.newnethp.diag.front.center.script.mentalhealth;

import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ MockUtil.class})
@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
public class MentalHealthServicesScriptNewTest {

    /**
     * 医生信息MAP
     */
    private static final String DOCTOR_INFO_MAP = "doctorInfoMap";

    /**
     * 医生项集合
     */
    private static final String DOCTOR_ITEM_LIST = "doctorItemList";

    /**
     * 医生列表查询补充DTO
     */
    private static final String DOCTOR_LIST_SEARCH_SUPPORT = "doctorListSearchSuppor";

    @Test
    public void testRun() {
        Binding binding = mock(Binding.class);
        Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap = new HashMap<>();
        DoctorDetailInfoDTO detailInfoDTO = new DoctorDetailInfoDTO();
        detailInfoDTO.setDoctorId(338912568566L);
        detailInfoDTO.setDoctorName("吴欲涛");
        doctorInfoDtoMap.put(338912568566L, detailInfoDTO);
        List<DoctorListItemDTO> doctorListItemDTOList = new ArrayList<>();
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();

        when(binding.getVariable(DOCTOR_INFO_MAP)).thenReturn(doctorInfoDtoMap);
        when(binding.getVariable(DOCTOR_ITEM_LIST)).thenReturn(doctorListItemDTOList);
        when(binding.getVariable(DOCTOR_LIST_SEARCH_SUPPORT)).thenReturn(doctorListSearchSuppor);

        MentalHealthServicesScriptNew mentalHealthServices = new MentalHealthServicesScriptNew();

        mentalHealthServices.run(binding);

    }
}
package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import cn.hutool.core.lang.Assert;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.GoodAtInfoDTO;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GoodAtInfoServiceUnitImplTest {

    private GoodAtInfoServiceUnitImpl goodAtInfoServiceUnitImplUnderTest;

    @Before
    public void setUp() throws Exception {
        goodAtInfoServiceUnitImplUnderTest = new GoodAtInfoServiceUnitImpl();
    }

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
        final GoodAtInfoDTO goodAtInfo = new GoodAtInfoDTO();
        goodAtInfo.setDoctorGoodAtDesc("doctorGoodAtDesc");
        doctorListItemDTO.setGoodAtInfo(goodAtInfo);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);

        goodAtInfoServiceUnitImplUnderTest.componentExecute(detailInfoMap, doctorListSearchSuppor, doctorItemList);

        Assert.notNull(doctorItemList);
    }
}

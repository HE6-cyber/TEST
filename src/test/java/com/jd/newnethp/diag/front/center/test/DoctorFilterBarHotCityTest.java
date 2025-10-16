package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AreaDTO;
import com.jd.newnethp.diag.front.center.script.doctorfilterbar.DoctorFilterBarHotCity;
import com.jd.newnethp.diag.front.center.service.patient.base.AreaService;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorFilterBarHotCityTest {

    @Mock
    private AreaService mockAreaService;

    @InjectMocks
    private DoctorFilterBarHotCity doctorFilterBarHotCityUnderTest;

    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        DoctorFilterBarDTO doctorFilterBarDTO = new DoctorFilterBarDTO();
        param.put("doctorFilterBarDTO", doctorFilterBarDTO);
        final Binding binding = new Binding(param);
        when(mockAreaService.getHotCityList()).thenReturn(getHotCitys());

        final Object result = doctorFilterBarHotCityUnderTest.run(binding);

        Assert.assertNotNull(result);

    }

    private List<AreaDTO> getHotCitys() {
        List<AreaDTO> provinces = new ArrayList<>();
        AreaDTO areaDTO = new AreaDTO();
        areaDTO.setAreaLevel(1);
        areaDTO.setId(1);
        areaDTO.setName("北京");
        provinces.add(areaDTO);
        return provinces;
    }
}

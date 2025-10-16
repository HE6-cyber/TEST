package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AreaDTO;
import com.jd.newnethp.diag.front.center.script.doctorfilterbar.DoctorFilterBarSelectedProvinceCites;
import com.jd.newnethp.diag.front.center.service.patient.base.AreaService;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorFilterBarSelectedProvinceCitesTest {

    @Mock
    private AreaService mockAreaService;

    @InjectMocks
    private DoctorFilterBarSelectedProvinceCites doctorFilterBarSelectedProvinceCitesUnderTest;

    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        DoctorFilterBarDTO doctorFilterBarDTO = new DoctorFilterBarDTO();
        param.put("doctorFilterBarDTO", doctorFilterBarDTO);
        param.put("selectedProvince", 1);
        final Binding binding = new Binding(param);
        when(mockAreaService.getCityListByProvince(0)).thenReturn(Arrays.asList(new AreaDTO()));

        final Object result = doctorFilterBarSelectedProvinceCitesUnderTest.run(binding);

        Assert.assertNotNull(result);
    }
}

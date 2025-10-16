package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AreaDTO;
import com.jd.newnethp.diag.front.center.script.doctorfilterbar.DoctorFilterBarArea;
import com.jd.newnethp.diag.front.center.service.patient.base.AreaService;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;

import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorFilterBarAreaTest {

    @Mock
    private AreaService mockAreaService;

    @InjectMocks
    private DoctorFilterBarArea doctorFilterBarAreaUnderTest;

    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        DoctorFilterBarDTO doctorFilterBarDTO = new DoctorFilterBarDTO();
        param.put("doctorFilterBarDTO", doctorFilterBarDTO);
        final Binding binding = new Binding(param);
        PowerMockito.when(mockAreaService.getAllProvinces()).thenReturn(getAllProvinces());

        final Object result = doctorFilterBarAreaUnderTest.run(binding);

        Assert.assertNotNull(result);
    }

    private List<AreaDTO> getAllProvinces() {
        List<AreaDTO> provinces = new ArrayList<>();
        AreaDTO areaDTO = new AreaDTO();
        areaDTO.setAreaLevel(1);
        areaDTO.setId(1);
        areaDTO.setName("北京");
        provinces.add(areaDTO);
        return provinces;
    }
}

package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.AllDepartmentDTO;
import com.jd.newnethp.diag.front.center.script.doctorfilterbar.DoctorFilterBarAllDepartment;
import com.jd.newnethp.diag.front.center.service.patient.base.DepartmentService;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorFilterBarAllDepartmentTest {

    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private DepartmentService mockDepartmentService;

    @InjectMocks
    private DoctorFilterBarAllDepartment doctorFilterBarAllDepartmentUnderTest;

    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        param.put("channel", 3);
        DoctorFilterBarDTO doctorFilterBarDTO = new DoctorFilterBarDTO();
        param.put("doctorFilterBarDTO", doctorFilterBarDTO);
        final Binding binding = new Binding(param);
        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_list_filter_bar",
                "defaultValue")).thenReturn("result");
        when(mockDepartmentService.getAllDepartment()).thenReturn(Arrays.asList(new AllDepartmentDTO()));

        final Object result = doctorFilterBarAllDepartmentUnderTest.run(binding);

        Assert.assertNotNull(result);
    }

    @Test
    public void testRun_DepartmentServiceReturnsNull() {
        Map<String, Object> param = new HashMap<>();
        param.put("channel", 3);
        DoctorFilterBarDTO doctorFilterBarDTO = new DoctorFilterBarDTO();
        param.put("doctorFilterBarDTO", doctorFilterBarDTO);
        final Binding binding = new Binding(param);
        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_list_filter_bar",
                "defaultValue")).thenReturn("result");
        when(mockDepartmentService.getAllDepartment()).thenReturn(null);

        final Object result = doctorFilterBarAllDepartmentUnderTest.run(binding);

        Assert.assertNotNull(result);

    }

    @Test
    public void testRun_DepartmentServiceReturnsNoItems() {
        Map<String, Object> param = new HashMap<>();
        param.put("channel", 3);
        DoctorFilterBarDTO doctorFilterBarDTO = new DoctorFilterBarDTO();
        param.put("doctorFilterBarDTO", doctorFilterBarDTO);
        final Binding binding = new Binding(param);
        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_list_filter_bar",
                "defaultValue")).thenReturn("result");
        when(mockDepartmentService.getAllDepartment()).thenReturn(Collections.emptyList());

        final Object result = doctorFilterBarAllDepartmentUnderTest.run(binding);

        Assert.assertNotNull(result);

    }
}

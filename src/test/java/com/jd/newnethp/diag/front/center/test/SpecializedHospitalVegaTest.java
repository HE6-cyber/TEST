package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.floating.FloatingParam;
import com.jd.newnethp.diag.front.center.script.floatingWindow.SpecializedHospitalVega;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SpecializedHospitalVegaTest {

    @Mock
    private DuccUtil duccUtil;
    @Mock
    private DoctorSearchRpc doctorSearchRpc;
    @InjectMocks
    private SpecializedHospitalVega specializedHospitalVega;

    /**
     * run
     */
    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        FloatingParam param1 = new FloatingParam();
        List<FloatingDTO> list = new ArrayList<>();
        param.put("param", param1);
        param.put("floatings", list);
        final Binding binding = new Binding(param);
        when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        DoctorInfoDetailClientDTO dto = new DoctorInfoDetailClientDTO();
        dto.setSecondDepartId(7300099L);
        when(doctorSearchRpc.queryDoctorInfoByDocPin(Mockito.any())).thenReturn(dto);
        specializedHospitalVega.run(binding);
        Assert.assertTrue(CollectionUtil.isNotEmpty(list));
    }

    /**
     * 降级
     */
    @Test
    public void testRunjiangji() {
        Map<String, Object> param = new HashMap<>();
        FloatingParam param1 = new FloatingParam();
        List<FloatingDTO> list = new ArrayList<>();
        param.put("param", param1);
        param.put("floatings", list);
        final Binding binding = new Binding(param);
        when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);
        DoctorInfoDetailClientDTO dto = new DoctorInfoDetailClientDTO();
        dto.setSecondDepartId(7300099L);
        when(doctorSearchRpc.queryDoctorInfoByDocPin(Mockito.any())).thenReturn(dto);
        specializedHospitalVega.run(binding);
        Assert.assertTrue(CollectionUtil.isEmpty(list));
    }

    /**
     * 非配置科室医生
     */
    @Test
    public void testRunkeshibudui() {
        Map<String, Object> param = new HashMap<>();
        FloatingParam param1 = new FloatingParam();
        List<FloatingDTO> list = new ArrayList<>();
        param.put("param", param1);
        param.put("floatings", list);
        final Binding binding = new Binding(param);
        when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        DoctorInfoDetailClientDTO dto = new DoctorInfoDetailClientDTO();
        dto.setSecondDepartId(123L);
        when(doctorSearchRpc.queryDoctorInfoByDocPin(Mockito.any())).thenReturn(dto);
        specializedHospitalVega.run(binding);
        Assert.assertTrue(CollectionUtil.isEmpty(list));
    }

    /**
     * 医生为空
     */
    @Test
    public void testRunyishengnull() {
        Map<String, Object> param = new HashMap<>();
        FloatingParam param1 = new FloatingParam();
        List<FloatingDTO> list = new ArrayList<>();
        param.put("param", param1);
        param.put("floatings", list);
        final Binding binding = new Binding(param);
        when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        DoctorInfoDetailClientDTO dto = new DoctorInfoDetailClientDTO();
        dto.setSecondDepartId(123L);
        when(doctorSearchRpc.queryDoctorInfoByDocPin(Mockito.any())).thenReturn(null);
        specializedHospitalVega.run(binding);
        Assert.assertTrue(CollectionUtil.isEmpty(list));
    }

    /**
     * 科室为空
     */
    @Test
    public void testRunkeshinull() {
        Map<String, Object> param = new HashMap<>();
        FloatingParam param1 = new FloatingParam();
        List<FloatingDTO> list = new ArrayList<>();
        param.put("param", param1);
        param.put("floatings", list);
        final Binding binding = new Binding(param);
        when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        DoctorInfoDetailClientDTO dto = new DoctorInfoDetailClientDTO();
        when(doctorSearchRpc.queryDoctorInfoByDocPin(Mockito.any())).thenReturn(dto);
        specializedHospitalVega.run(binding);
        Assert.assertTrue(CollectionUtil.isEmpty(list));
    }
    /**
     * 入参为空
     */
    @Test
    public void testRunparamnull() {
        Map<String, Object> param = new HashMap<>();
        FloatingParam param1 = new FloatingParam();
        List<FloatingDTO> list = new ArrayList<>();
//        param.put("param", param1);
//        param.put("floatings", list);
        final Binding binding = new Binding(param);
        when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        DoctorInfoDetailClientDTO dto = new DoctorInfoDetailClientDTO();
        when(doctorSearchRpc.queryDoctorInfoByDocPin(Mockito.any())).thenReturn(dto);
        try {
            specializedHospitalVega.run(binding);
        } catch (BusinessException e) {
            Assert.assertTrue(e.getErrorCode().getCode().equals("0001"));
        }
        Assert.assertTrue(CollectionUtil.isEmpty(list));
    }

}

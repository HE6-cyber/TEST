package com.jd.newnethp.diag.front.center.test;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalFrontDTO;
import com.jd.newnethp.diag.front.center.script.hospital.HospitalBuildDoctorListVega;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;


@RunWith(MockitoJUnitRunner.class)
public class HospitalBuildDoctorListVegaTest {
    @InjectMocks
    private HospitalBuildDoctorListVega hospitalBuildDoctorListVega;

    @Mock
    private ExecutorService orderDetailThreadPoolTaskExecutor;

    @Test
    public void test() {
        HospitalListParam param = new HospitalListParam();
        param.setUserPin("pin");
        HospitalFrontDTO dto = new HospitalFrontDTO();
        dto.setHospitalId(123L);
        DoctorListItemDTO dto1 = new DoctorListItemDTO();
        dto1.setDoctorId(222L);
        dto.setDoctorList(Arrays.asList(dto1));
        DoctorBaseInfoDTO dto2 = new DoctorBaseInfoDTO();
        dto2.setDoctorId(222L);
        dto1.setDoctorInfo(dto2);
        List<HospitalFrontDTO> hospitalFrontDTOS = Arrays.asList(dto);
        Map<String,Object> faasParam = Maps.newHashMap();
        faasParam.put("param",param);
        faasParam.put("hospitalDTOList",hospitalFrontDTOS);
        final Binding binding = new Binding(faasParam);
        Object run = hospitalBuildDoctorListVega.run(binding);
        Assert.assertNotNull(run);
    }



}

package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.google.common.collect.Maps;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalFrontDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(MockitoJUnitRunner.class)
public class DoctorListTurnOutwardUrlVegaNewTest {
    @InjectMocks
    private DoctorListTurnOutwardUrlVegaNew doctorListTurnOutwardUrlVega;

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
        dto2.setTenantId("JD8888");
        dto1.setDoctorInfo(dto2);
        List<HospitalFrontDTO> hospitalFrontDTOS = Arrays.asList(dto);
        Map<String,Object> faasParam = Maps.newHashMap();
        faasParam.put("param",param);
        faasParam.put("doctorItemList",dto.getDoctorList());
        Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
        DoctorDetailInfoDTO doctorInfoDTO = new DoctorDetailInfoDTO();
        doctorInfoDTO.setDoctorId(222L);
        doctorInfoDTO.setTenantId("JD8888");
        doctorInfoMap.put(222L,doctorInfoDTO);
        faasParam.put("doctorInfoMap",doctorInfoMap);
        final Binding binding = new Binding(faasParam);
        Object run = doctorListTurnOutwardUrlVega.run(binding);
        for (DoctorListItemDTO itemDTO : dto.getDoctorList()) {
            System.out.println(itemDTO.getExtendInfo());
            Assert.assertTrue(itemDTO.getExtendInfo().containsKey("turnOutwardUrl"));
        }
    }

    @Test
    public void testnull() {
        HospitalListParam param = new HospitalListParam();
        param.setUserPin("pin");
        HospitalFrontDTO dto = new HospitalFrontDTO();
        dto.setHospitalId(123L);
        DoctorListItemDTO dto1 = new DoctorListItemDTO();
        dto1.setDoctorId(222L);
        dto.setDoctorList(Arrays.asList(dto1));
        DoctorBaseInfoDTO dto2 = new DoctorBaseInfoDTO();
        dto2.setDoctorId(222L);
        dto2.setTenantId("JD88288");
        dto1.setDoctorInfo(dto2);
        List<HospitalFrontDTO> hospitalFrontDTOS = Arrays.asList(dto);
        Map<String,Object> faasParam = Maps.newHashMap();
        faasParam.put("param",param);
        faasParam.put("doctorItemList",dto.getDoctorList());
        final Binding binding = new Binding(faasParam);
        Object run = doctorListTurnOutwardUrlVega.run(binding);
        for (DoctorListItemDTO itemDTO : dto.getDoctorList()) {
            Assert.assertTrue(!itemDTO.getExtendInfo().containsKey("turnOutwardUrl"));
        }
    }
}

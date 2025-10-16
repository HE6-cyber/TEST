package com.jd.newnethp.diag.front.center.test;

import com.google.common.collect.Lists;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.Services;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.hall.HallDoctorDTO;
import com.jd.newnethp.diag.front.center.script.ReSetHallDoctorDTOPriceFass;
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

/**
 * @author zhangjunyi7
 * @version 1.0
 * @date 2023/5/30 14:40
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ReSetHallDoctorDTOPriceFassTest {
    
    
    @Test
    public void faasTest() {
        Binding binding = this.createBinding();
        ReSetHallDoctorDTOPriceFass fass = new ReSetHallDoctorDTOPriceFass();
        fass.run(binding);
        System.out.println("-----------------------------");
        System.out.println(JsonUtil.toJSONString(binding));
    }
    
    private Binding createBinding() {
        Map<String, Object> param = new HashMap<>();
        Binding binding = new Binding();
        binding.setVariable("param", param);
        List<HallDoctorDTO> hallDoctorDTOS  = Lists.newArrayList();
        HallDoctorDTO dto1 = new HallDoctorDTO();
        dto1.setServiceList(new ArrayList<Services>(){{
            Services s1 = new Services();
            Services s2 = new Services();
            s1.setCurrentPrice("123.00");
            s2.setCurrentPrice("123");
            add(s1);
            add(s2);
        }});
        HallDoctorDTO dto2 = new HallDoctorDTO();
        dto2.setServiceList(new ArrayList<Services>(){{
            Services s1 = new Services();
            Services s2 = new Services();
            s1.setCurrentPrice("");
            s2.setCurrentPrice(null);
            add(s1);
            add(s2);
        }});
        hallDoctorDTOS.add(dto1);
        hallDoctorDTOS.add(dto2);
        param.put("hallDoctorDTOS", hallDoctorDTOS);
        return binding;
    }
}

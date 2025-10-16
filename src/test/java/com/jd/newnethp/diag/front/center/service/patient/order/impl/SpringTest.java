package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagButtonDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.annotation.Resource;

@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(locations = "classpath:spring-test.xml")
public class SpringTest {

    @Resource
    private DiagButtonDTO diagButtonDTO;
    @Test
    public void test(){
        System.out.println(diagButtonDTO);
    }

}

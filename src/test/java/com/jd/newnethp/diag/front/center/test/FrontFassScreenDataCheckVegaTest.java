package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.script.screen.FrontFassScreenDataCheckVega;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;

@RunWith(MockitoJUnitRunner.class)
public class FrontFassScreenDataCheckVegaTest {

    @InjectMocks
    private FrontFassScreenDataCheckVega frontFassScreenDataCheckVega;
    private String env = "yfb";

    @Test
    public void frontFassScreenDataCheckVegatest() throws Throwable{

        Map<String, Object> param = new HashMap<>();
        param.put("screenRecordId", 11111L);
        param.put("imageUrl", "http://img30.360buyimg.com/yiyaoapp/jfs/t1/169966/35/24828/52587/616e9d13E75b96025/429e224cee95849e.jpg");
        final Binding binding = new Binding(param);
        final Object result = frontFassScreenDataCheckVega.run(binding);
        Assert.assertNotNull(result);
    }

}

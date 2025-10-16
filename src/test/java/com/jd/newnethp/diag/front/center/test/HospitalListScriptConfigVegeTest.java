package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.script.hospital.HospitalListScriptConfigVege;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import groovy.lang.Binding;
import junit.framework.TestCase;
import org.apache.commons.collections.MapUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;

/**
 * @Classname HospitalListScriptConfigVegeTest
 * @Description 单测
 * @Date 2023/6/9 4:27 下午
 * @Created by xuheng
 */
@RunWith(MockitoJUnitRunner.class)
public class HospitalListScriptConfigVegeTest extends TestCase {
    @InjectMocks
    private HospitalListScriptConfigVege hospitalListScriptConfigVege;

    @Test
    public void testScriptConfig() {
        HospitalListParam hospitalListParam = new HospitalListParam();
        hospitalListParam.setMapId("12313");
        hospitalListParam.setTenantId("JD1000");
        Map<String, Object> param = new HashMap<>();
        param.put("param", hospitalListParam);

        final Binding binding = new Binding(param);
        final Object result = hospitalListScriptConfigVege.run(binding);
        System.out.println(result);
        Map map = (Map) result;
        Assert.assertTrue(map.containsKey("hospitalSource") && map.containsKey("hospitalExtendInfo") );
    }
    @Test
    public void testScriptConfigNull() {
        HospitalListParam hospitalListParam = new HospitalListParam();
        Map<String, Object> param = new HashMap<>();
        param.put("param", hospitalListParam);

        final Binding binding = new Binding(param);
        final Object result = hospitalListScriptConfigVege.run(binding);
        System.out.println(result);
        Map result1 = (Map) result;
        Assert.assertTrue(MapUtils.isEmpty(result1));
    }
}
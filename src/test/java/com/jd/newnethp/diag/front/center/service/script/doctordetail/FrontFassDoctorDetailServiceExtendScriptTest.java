package com.jd.newnethp.diag.front.center.service.script.doctordetail;

import groovy.lang.Binding;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

import static org.junit.Assert.assertNull;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class FrontFassDoctorDetailServiceExtendScriptTest {

    private FrontFassDoctorDetailServiceExtendScript frontFassDoctorDetailServiceExtendScriptUnderTest;

    @Before
    public void setUp() throws Exception {
        frontFassDoctorDetailServiceExtendScriptUnderTest = new FrontFassDoctorDetailServiceExtendScript();
    }

    @Test
    public void testRun() throws Exception {
        StringBuilder serviceSceneTime = new StringBuilder();
        serviceSceneTime.append("30/60/");
        System.out.println(serviceSceneTime.lastIndexOf("/"));
        serviceSceneTime.deleteCharAt(serviceSceneTime.lastIndexOf("/"));
        System.out.println(serviceSceneTime);
        serviceSceneTime.append("分钟");
        System.out.println(serviceSceneTime);
        // Setup
        final Binding binding = new Binding(new HashMap<>());

        // Run the test
        final Object result = frontFassDoctorDetailServiceExtendScriptUnderTest.run(binding);

        // Verify the results
        assertNull(result);
    }
}

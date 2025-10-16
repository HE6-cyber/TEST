package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.script.FrontFassPreDiagSensitiveWordCheck;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName FrontFassPreDiagSensitiveWordCheckTest
 * @Description
 * @Author lvyifan
 * @Date 2023/5/23 14:28
 **/
@RunWith(MockitoJUnitRunner.class)
public class FrontFassPreDiagSensitiveWordCheckTest {
    
    /**
     * frontFassPreDiagSensitiveWordCheckTest
     */
    @Spy
    private FrontFassPreDiagSensitiveWordCheck frontFassPreDiagSensitiveWordCheckTest;
    
    /**
     * test
     */
    @Test
    public void test() {
        Map<String, Object> param = new HashMap<>();
        param.put("text", "头特别痛，流鼻涕");
        final Binding binding = new Binding(param);
        final Object result = frontFassPreDiagSensitiveWordCheckTest.run(binding);
        Assert.assertNotNull(result);
    }
}
package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.script.prediag.FrontFassPhonePreSubmitPageAb;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;

import java.util.HashMap;
import java.util.Map;

@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({MockUtil.class})
public class FrontFassPhonePreSubmitPageAbTest {

    @Mock
    private GrayscaleService mockGrayscaleService;

    @InjectMocks
    private FrontFassPhonePreSubmitPageAb frontFassPhonePreSubmitPageAbUnderTest;

    @Test
    public void testRun() {

        Map<String, Object> param = new HashMap<>();
        param.put("pin", "ABC");
        final Binding binding = new Binding(param);

        final PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setExperimentId("experimentId");
        pageTouchstoneResult.setLabel("label");
        pageTouchstoneResult.setParamKey("paramKey");
        pageTouchstoneResult.setGrayscaleResultBool(true);
        pageTouchstoneResult.setGrayscaleResultInt(0);
        pageTouchstoneResult.setGrayscaleResultString("grayscaleResultString");
        pageTouchstoneResult.setGrayscaleResultDouble(0.0);
        pageTouchstoneResult.setBuriedStr("buriedStr");
        PowerMockito.when(mockGrayscaleService.pageTouchstone(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(pageTouchstoneResult);

        final Object result = frontFassPhonePreSubmitPageAbUnderTest.run(binding);

        Assert.assertNotNull(result);
    }
}
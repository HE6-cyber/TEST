package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.b2c.delayqueue.client.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.service.script.prediag.FrontFassBoolSupplementChiefComplaint;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;


/**
 * @author lijingyi30
 * @date 2023-10-18 10:05
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class FrontFassBoolSupplementChiefComplaintTest {
    @InjectMocks
    private FrontFassBoolSupplementChiefComplaint fass;
    @Mock
    private AlgorithmServiceRpc algorithmServiceRpc;
    @Mock
    private GrayscaleService grayscaleService;
    @Mock
    private DuccUtil duccUtil;

    @Test
    public void run(){
        Binding binding = new Binding();
        String text = "";
        binding = JsonUtil.parseObject(text,Binding.class);
        Map map = new HashMap();
        PowerMockito.when(algorithmServiceRpc.inferByJsonStringT("")).thenReturn(map);
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.any(),"")).thenReturn(null);
        PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setGrayscaleResultInt(1);
        PowerMockito.when(grayscaleService.pageTouchstone(Mockito.any())).thenReturn(pageTouchstoneResult);
        System.out.println(fass.run(binding));
    }
}

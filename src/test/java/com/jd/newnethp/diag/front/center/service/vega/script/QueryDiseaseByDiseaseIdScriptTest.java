package com.jd.newnethp.diag.front.center.service.vega.script;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import groovy.lang.Binding;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.any;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class QueryDiseaseByDiseaseIdScriptTest extends TestCase {

    @InjectMocks
    QueryDiseaseByDiseaseIdScript script;

    @Mock
    JsfActuatorProxy jsfDiseaseService;

    @Rule
    public final ExpectedException exception = ExpectedException.none();

    private Object diseaseInfoFronRpcResult = JsonUtil.parseObject("{\"msg\":\"OK\",\"code\":\"0000\",\"data\":{\"diseaseName\":\"人工耳蜗植入后电极脱出的后遗症\",\"sex\":0,\"tenantId\":\"JD8888\",\"description\":\"人工耳蜗植入后电极脱出的后遗症\",\"pathogeny\":\"人工耳蜗脱出\",\"icd\":\"T98.305\",\"class\":\"com.jd.health.disease.domian.DiseaseBaseBo\",\"diseaseId\":165593,\"sexStr\":\"不限制\"},\"success\":true,\"class\":\"com.jd.medicine.b2c.base.export.domain.JsfResult\"}");

    @Test
    public void testRpcExists() {
        PowerMockito.when(jsfDiseaseService.generalizationInvoke(any(), any(), any())).thenReturn(diseaseInfoFronRpcResult);

        Binding binding = new Binding();
        binding.setVariable("diseaseId", 165593L);
        Object obj = script.run(binding);

        String expect = "{\"diseaseName\":\"人工耳蜗植入后电极脱出的后遗症\",\"sex\":0,\"tenantId\":\"JD8888\",\"description\":\"人工耳蜗植入后电极脱出的后遗症\",\"pathogeny\":\"人工耳蜗脱出\",\"icd\":\"T98.305\",\"class\":\"com.jd.health.disease.domian.DiseaseBaseBo\",\"diseaseId\":165593,\"sexStr\":\"不限制\"}";
        Assert.assertEquals(expect, JsonUtil.toJSONString(obj));
    }

    @Test
    public void testRpcNotExists() {
        PowerMockito.when(jsfDiseaseService.generalizationInvoke(any(), any(), any())).thenReturn(null);

        Binding binding = new Binding();
        binding.setVariable("diseaseId", 165593L);
        Object obj = script.run(binding);
        Assert.assertNull(obj);
    }

    @Test
    public void testParamNull() {
        PowerMockito.when(jsfDiseaseService.generalizationInvoke(any(), any(), any())).thenReturn(diseaseInfoFronRpcResult);

        Binding binding = new Binding();
        exception.expect(BusinessException.class);
        Object obj = script.run(binding);
    }
}
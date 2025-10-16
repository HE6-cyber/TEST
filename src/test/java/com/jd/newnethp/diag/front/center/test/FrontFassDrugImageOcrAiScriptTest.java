package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.service.script.prediag.FrontFassDrugImageOcrAiScript;
import com.jd.newnethp.diag.front.center.service.rpc.algorithm.AlgorithmServiceRpc;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

/**
 * @className: FrontFassDrugImageOcrAiScriptTest
 * @description: TODO 类描述
 * @author: guoyi11
 * @date: 2023/10/16
 **/
@RunWith(MockitoJUnitRunner.class)
public class FrontFassDrugImageOcrAiScriptTest {


    @Mock
    private AlgorithmServiceRpc algorithmServiceRpc;

    @InjectMocks
    private FrontFassDrugImageOcrAiScript frontFassDrugImageOcrAiScriptTest;

    @Test
    public void testRun() {
        Binding binding = new Binding();
        binding.setVariable("imageUrl","http://img30.360buyimg.local/yiyaoapp/jfs/t1/207515/39/22123/239769/62944ec7E751560b5/588747c45bdce6e5.jpg");

        when(algorithmServiceRpc.inferByJsonStringT(anyString())).thenReturn(algorithmServiceData());

        Assert.assertNotNull(frontFassDrugImageOcrAiScriptTest.run(binding));
    }

    @Test
    public void testNull() {
        Binding binding = new Binding();
        binding.setVariable("imageUrl",null);

        when(algorithmServiceRpc.inferByJsonStringT(anyString())).thenReturn(algorithmServiceData());

        Assert.assertNotNull(frontFassDrugImageOcrAiScriptTest.run(binding));
    }


    private String algorithmServiceData() {
        return "{\n" +
                "        \"code\": 0,  \n" +
                "            \"data\": {\n" +
                "        \"type\": 4,  \n" +
                "                \"parseResults\": {\n" +
                "            \"rxSkus\": [\n" +
                "            {\n" +
                "                \"drugCommonName\": \"甲硝唑片\"\n" +
                "            }\n" +
                "      ]\n" +
                "        }\n" +
                "    }\n" +
                "    }";
    }
}

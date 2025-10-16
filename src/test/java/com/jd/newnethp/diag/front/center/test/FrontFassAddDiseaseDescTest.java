package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.script.prediag.FrontFassAddDiseaseDesc;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.TradeDiagInfoChangeExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiseaseDescDTO;
import com.jd.newnethp.trade.center.export.core.param.diagprocess.AddDiseaseDescParam;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FrontFassAddDiseaseDescTest {

    @Mock
    private TradeDiagInfoChangeExportRpc mockTradeDiagInfoChangeExportRpc;

    @Mock
    private MessageFrameUtil messageFrameUtil;

    @InjectMocks
    private FrontFassAddDiseaseDesc frontFassAddDiseaseDescUnderTest;

    @Test
    public void testRun() {

        Map<String, Object> param = new HashMap<>();
        param.put("pin", "ABC");
        DiseaseDescDTO diseaseDescDTO = new DiseaseDescDTO();
        diseaseDescDTO.setDiseaseDesc("aklsdjklasdjkl");
        param.put("DiseaseDescDTO", diseaseDescDTO);

        final Binding binding = new Binding(param);
        when(mockTradeDiagInfoChangeExportRpc.addDiseaseDesc(any(AddDiseaseDescParam.class))).thenReturn(true);
        when(messageFrameUtil.senMsg(any(SendMessageData.class))).thenReturn(null);

        final Object result = frontFassAddDiseaseDescUnderTest.run(binding);

        Map<String, Object> addResult = JsonUtil.parseObject(JsonUtil.toJSONString(result), Map.class);

        Assert.assertNotNull(addResult);
        Assert.assertNotNull(addResult.get("addResult"));
        Assert.assertTrue((Boolean) addResult.get("addResult"));

    }
}

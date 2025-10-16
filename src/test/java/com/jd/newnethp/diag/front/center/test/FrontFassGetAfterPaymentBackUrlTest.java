package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.script.prediag.FrontFassGetAfterPaymentBackUrl;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.pay.PayDiagOrderExportParam;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FrontFassGetAfterPaymentBackUrlTest {

    @Mock
    private DiagDetailInfoRpc mockDiagDetailInfoRpc;

    @InjectMocks
    private FrontFassGetAfterPaymentBackUrl frontFassGetAfterPaymentBackUrlUnderTest;

    @Test
    public void testRun() {

        Map<String, Object> param = new HashMap<>();
        param.put("body", "");
        PayDiagOrderExportParam payDiagOrderExportParam = new PayDiagOrderExportParam();
        param.put("payDiagOrderExportParam", payDiagOrderExportParam);
        final Binding binding = new Binding(param);

        final DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setId(0L);
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setOrderId(0L);
        diagInfoDTO.setParentDiagid(0L);
        diagInfoDTO.setSubsystemDiagSource(0);
        diagInfoDTO.setSubsystemDiagId("subsystemDiagId");
        diagInfoDTO.setUserPin("userPin");
        diagInfoDTO.setUserPhone("userPhone");
        diagInfoDTO.setPatientId(0L);
        diagInfoDTO.setPatientName("patientName");
        diagInfoDTO.setPatientSex(0);
        diagInfoDTO.setPatientBirthday(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        diagInfoDTO.setPatientAgeString("patientAgeString");
        diagInfoDTO.setPatientPhone("patientPhone");
        diagInfoDTO.setDiagType(0);
        when(mockDiagDetailInfoRpc.queryDiagInfoByDiagId("userPin", 0L)).thenReturn(diagInfoDTO);

        final Object result = frontFassGetAfterPaymentBackUrlUnderTest.run(binding);

        assertNull(result);
    }
    @Test
    public void test40031Run() {

        Map<String, Object> param = new HashMap<>();
        param.put("body", "{\"diagId\":123231231213}");
        PayDiagOrderExportParam payDiagOrderExportParam = new PayDiagOrderExportParam();
        param.put("payDiagOrderExportParam", payDiagOrderExportParam);
        final Binding binding = new Binding(param);

        final DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setId(0L);
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setOrderId(0L);
        diagInfoDTO.setParentDiagid(0L);
        diagInfoDTO.setSubsystemDiagSource(0);
        diagInfoDTO.setSubsystemDiagId("subsystemDiagId");
        diagInfoDTO.setUserPin("userPin");
        diagInfoDTO.setUserPhone("userPhone");
        diagInfoDTO.setPatientId(0L);
        diagInfoDTO.setPatientName("patientName");
        diagInfoDTO.setPatientSex(0);
        diagInfoDTO.setPatientBirthday(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        diagInfoDTO.setPatientAgeString("patientAgeString");
        diagInfoDTO.setPatientPhone("patientPhone");
        diagInfoDTO.setDiagType(40031);
        diagInfoDTO.setVersion(400312311L);
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("scaleId","1231231");
        diagInfoDTO.setBusinessData(JsonUtil.toJSONString(jsonObject));
        when(mockDiagDetailInfoRpc.queryDiagInfoByDiagId(Mockito.any(), Mockito.any())).thenReturn(diagInfoDTO);

        final Object result = frontFassGetAfterPaymentBackUrlUnderTest.run(binding);

        Assert.assertTrue(payDiagOrderExportParam.getBackUrl().contains("1231231"));
    }
}

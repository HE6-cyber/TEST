package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.script.prediag.FrontFassPaySuccessDesc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FrontFassPaySuccessDescTest {

    @Mock
    private DiagDetailInfoRpc mockDiagDetailInfoRpc;

    @InjectMocks
    private FrontFassPaySuccessDesc frontFassPaySuccessDescUnderTest;

    @Test
    public void testRun() {

        Map<String, Object> param = new HashMap<>();
        param.put("diagId", 1234L);
        param.put("pin", "ABC");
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
        diagInfoDTO.setDiagType(30000);
        when(mockDiagDetailInfoRpc.queryDiagInfoByDiagId("userPin", 0L)).thenReturn(diagInfoDTO);

        final Object result = frontFassPaySuccessDescUnderTest.run(binding);

        Map<String, Object> PaySuccessDesc = JsonUtil.parseObject(JsonUtil.toJSONString(result), Map.class);

        System.out.println(PaySuccessDesc);
    }
}

package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.script.prediag.FrontFassQueryResidueTimes;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.param.DiagChangeNumParam;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FrontFassQueryResidueTimesTest {

    @Mock
    private DiagInfoQueryExportRpc mockDiagInfoQueryExportRpc;
    @Mock
    private VegaService mockVegaService;
    @Mock
    private DiagDetailExportRpc mockDiagDetailExportRpc;

    @InjectMocks
    private FrontFassQueryResidueTimes frontFassQueryResidueTimesUnderTest;

    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        param.put("diagId", 1234);
        param.put("pin", "ABC");
        param.put("type", "ttt");
        final Binding binding = new Binding(param);
        when(mockDiagInfoQueryExportRpc.queryDataChangeNum(any(DiagChangeNumParam.class))).thenReturn(0);

        final DiagDetailDTO diagDetailDTO = new DiagDetailDTO();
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
        diagDetailDTO.setDiagInfoDTO(diagInfoDTO);
        when(mockDiagDetailExportRpc.getNethpDiagDetailByDiagId(0L, "userPin")).thenReturn(diagDetailDTO);
        final Object result = frontFassQueryResidueTimesUnderTest.run(binding);

        Assert.assertNotNull(result);
    }
}

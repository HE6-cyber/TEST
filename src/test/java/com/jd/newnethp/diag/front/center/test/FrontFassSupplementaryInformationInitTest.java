package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.JSON;
import com.jd.newnethp.diag.front.center.script.prediag.FrontFassSupplementaryInformationInit;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.order.center.query.export.model.DiagDetailDTO;
import com.jd.newnethp.order.center.query.export.model.DiagInfoDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagDetailByDiagIdParam;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class FrontFassSupplementaryInformationInitTest {

    @Mock
    private VegaService vegaService;
    @Mock
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @InjectMocks
    private FrontFassSupplementaryInformationInit FrontFassSupplementaryInformationInitUnderTest;

    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        param.put("diagId", 1L);
        param.put("pin", "1");
        Binding binding = new Binding(param);
        Map executeScript = new HashMap();
        executeScript.put("residueTimes", 1);
        PowerMockito.doReturn(executeScript).when(vegaService).executeScript(any(String.class), any(Map.class));

        DiagDetailDTO diagDetailDTO = new DiagDetailDTO();
        DiagInfoDTO diagInfo = new DiagInfoDTO();
        diagInfo.setDiagType(10000);
        diagInfo.setFirstDepartmentCode(13L);
        diagInfo.setSecondDepartmentCode(7300037L);
        InnerBusinessData innerBusinessData = new InnerBusinessData();
        innerBusinessData.setBusinessScene(67);
        diagInfo.setInnerBusinessData(JSON.toJSONString(innerBusinessData));
        diagDetailDTO.setDiagInfo(diagInfo);
        PowerMockito.doReturn(diagDetailDTO).when(diagDetailInfoRpc).queryDiagDetailByDiagId(any(QueryDiagDetailByDiagIdParam.class));

        Object result = FrontFassSupplementaryInformationInitUnderTest.run(binding);
    }

}

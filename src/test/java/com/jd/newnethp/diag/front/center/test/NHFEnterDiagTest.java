package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.script.NHFEnterDiagBuildStatu;
import com.jd.newnethp.diag.front.center.script.NHFEnterDiagOpenInputBox;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;


@RunWith(MockitoJUnitRunner.class)
public class NHFEnterDiagTest {

    @Mock
    private DiagDetailInfoRpc mockDiagDetailInfoRpc;

    @InjectMocks
    private NHFEnterDiagBuildStatu nhfEnterDiagBuildStatu;


    @InjectMocks
    private NHFEnterDiagOpenInputBox nhfEnterDiagOpenInputBox;

    @Test
    public void nhfEnterDiagOpenInputBox() throws Throwable{
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        Map<String, Object> param = new HashMap<>();
        param.put("diagInfo", diagInfoDTO);
        final Binding binding = new Binding(param);
        final Object result = nhfEnterDiagOpenInputBox.run(binding);
        System.out.println(JsonUtil.toJSONString(result));
    }

    @Test
    public void nhfEnterDiagBuildStatu() {
        final DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setId(0L);
        diagInfoDTO.setPatientPhone("patientPhone");
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setDiagnoseStatus(2);
        Map<String, Object> param = new HashMap<>();
        param.put("diagInfo", diagInfoDTO);
        final Binding binding = new Binding(param);
        final Object result = nhfEnterDiagBuildStatu.run(binding);
        System.out.println(JsonUtil.toJSONString(result));
    }

}

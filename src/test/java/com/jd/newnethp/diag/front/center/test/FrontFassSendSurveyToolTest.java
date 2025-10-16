package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.JSON;
import com.jd.health.scale.export.response.JsfResult;
import com.jd.newnethp.diag.front.center.script.prediag.FrontFassSendSurveyTool;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.order.center.query.export.model.DiagDetailDTO;
import com.jd.newnethp.order.center.query.export.model.DiagInfoDTO;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskSendDTO;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FrontFassSendSurveyToolTest {

    @Mock
    private DiagDetailInfoRpc diagDetailInfoRpc;

    @Mock
    private JsfActuatorProxy sendSurveyToolReturlUrlJsfActuator;

    @InjectMocks
    private FrontFassSendSurveyTool frontFassSendSurveyToolTest;

    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        param.put("diagId", 1L);
        param.put("pin", "1");
        param.put("scaleId", 1);
        param.put("ticketId", 1);
        Binding binding = new Binding(param);
        DiagDetailDTO diagDetailDTO = new DiagDetailDTO();
        DiagInfoDTO diagInfo = new DiagInfoDTO();
        diagInfo.setDoctorId(1L);
        diagInfo.setPatientId(13L);
        diagInfo.setDoctorPin("11");
        diagInfo.setSid("1");
        diagInfo.setUserPin("22");
        diagInfo.setPlatformDiagId(1L);
        diagDetailDTO.setDiagInfo(diagInfo);
        when(diagDetailInfoRpc.queryDiagDetailByDiagId(Mockito.any())).thenReturn(diagDetailDTO);

        JsfResult<SurveyTaskSendDTO> surveyTaskSendDTOJsfResult = new JsfResult<>();
        SurveyTaskSendDTO surveyTaskSendDTO = new SurveyTaskSendDTO();
        surveyTaskSendDTO.setJumpUrl("http://url");
        surveyTaskSendDTOJsfResult.setCode("0000");
        surveyTaskSendDTOJsfResult.setSuccess(true);
        surveyTaskSendDTOJsfResult.setData(surveyTaskSendDTO);
        when(sendSurveyToolReturlUrlJsfActuator.generalizationInvoke(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(JSON.toJSONString(surveyTaskSendDTOJsfResult));

        Object result = frontFassSendSurveyToolTest.run(binding);
    }
}

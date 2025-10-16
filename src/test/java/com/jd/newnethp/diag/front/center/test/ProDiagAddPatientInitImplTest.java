package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.b2c.trade.center.export.domain.detect.DetectUserInfoDTO;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.ProDiagGuideConstant;
import com.jd.newnethp.diag.front.center.common.domain.ProDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.impl.initparam.ProDiagAddPatientInitImpl;
import com.jd.newnethp.diag.front.center.service.rpc.detectuser.DetectUserExportRpc;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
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
import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ProDiagAddPatientInitImplTest {

    @Mock
    private DetectUserExportRpc detectUserExportRpc;
    @Mock
    private PatientHealthRecordRpc patientHealthRecordRpc;
    @InjectMocks
    private ProDiagAddPatientInitImpl proDiagAddPatientInit;

    @Test
    public void initParamTest () {
        PowerMockito.when(detectUserExportRpc.getDetectUserByHuYi(Mockito.any())).thenReturn(this.getDetectUser());
        PowerMockito.when(patientHealthRecordRpc.getPatientInfoList(Mockito.any())).thenReturn(this.getPatientList());
        PowerMockito.when(patientHealthRecordRpc.savePatientInfo(Mockito.any())).thenReturn(this.getSavePatientResult());
        ProDiagGuideContext proDiagGuideContext = new ProDiagGuideContext();
        proDiagGuideContext.setContextParam(new HashMap<>());
        proDiagGuideContext.setUserPin("zhangsan");
        proDiagAddPatientInit.initParam(proDiagGuideContext);
        proDiagGuideContext.getContextParam().get(ProDiagGuideConstant.CONTEXT_PARAM_PATIENT_INFO);
        proDiagGuideContext.getContextParam().get(ProDiagGuideConstant.CONTEXT_PARAM_DETECT_USER_INFO_ID);
    }

    private IntHosPatientInfoDTO getSavePatientResult() {
        String s = "{\"birthday\":\"1987-10-20\",\"id\":20618337,\"patientId\":12547137311058,\"patientName\":\"张龙\",\"phone\":\"15364380972\",\"relation\":1,\"sex\":1,\"source\":1,\"userPin\":\"jd_QmagsyYSjJMv\"}";
        return JsonUtil.parseObject(s, IntHosPatientInfoDTO.class);
    }

    private List<IntHosPatientInfoDTO> getPatientList() {
        String s = "[\n" +
                "    {\n" +
                "        \"age\":\"21岁\",\n" +
                "        \"birthday\":\"2001-09-02\",\n" +
                "        \"channel\":1,\n" +
                "        \"created\":1662703641000,\n" +
                "        \"id\":17680959,\n" +
                "        \"maskPhone\":\"155****2362\",\n" +
                "        \"modified\":1662703683000,\n" +
                "        \"orderAge\":21,\n" +
                "        \"patientId\":12443125604148,\n" +
                "        \"patientName\":\"黄休息休息\",\n" +
                "        \"phone\":\"15701182362\",\n" +
                "        \"sex\":1,\n" +
                "        \"status\":1,\n" +
                "        \"userPin\":\"jd_5c176f971c752\",\n" +
                "        \"verifyStatus\":1,\n" +
                "        \"verifyType\":0\n" +
                "    }\n" +
                "]";
        return JsonUtil.parseArray(s, IntHosPatientInfoDTO.class);
    }

    private DetectUserInfoDTO getDetectUser() {
        String s = "{\"age\":34,\"detectUserInfoId\":\"1965002750000153\",\"detectUserName\":\"邹余\",\"idCard\":\"500382198804208209\",\"phone\":\"18500135305\",\"sex\":1,\"userPin\":\"小鱼_zouy\"}";
        return JsonUtil.parseObject(s, DetectUserInfoDTO.class);
    }
}

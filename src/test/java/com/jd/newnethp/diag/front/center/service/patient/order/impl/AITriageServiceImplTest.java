package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.google.common.collect.Lists;
import com.jd.health.triage.api.domain.AITriageResultBo;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.dto.TriageDepartmentDTO;
import com.jd.newnethp.diag.front.center.export.dto.param.TriageDepartmentParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.PatientHealthRecordRpc;
import com.jd.newnethp.diag.front.center.service.patient.prodiagguide.ProDiagConfigurable;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.scale.ScaleExportServiceRpc;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import groovy.lang.Tuple2;
import junit.framework.TestCase;
import org.junit.Assert;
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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.ExecutorService;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class AITriageServiceImplTest {

    @InjectMocks
    private AITriageServiceImpl aITriageServiceImpl;

    @Mock
    private ScaleExportServiceRpc scaleExportServiceRpc;

    @Mock
    private IntentIdentificationExportRpc intentIdentificationExportRpc;

    @Mock
    private PatientHealthRecordRpc patientHealthRecordRpc;

    @Mock
    private ProDiagConfigurable proDiagConfigurable;

    @Mock
    private ExecutorService aiTriageThreadPoolTaskExecutor;

    @Test
    public void getScaleIdAndAiTriage() throws InvocationTargetException, IllegalAccessException {
        Method getScaleIdAndAiTriage = PowerMockito.method(AITriageServiceImpl.class, "getScaleIdAndAiTriage");

        TriageDepartmentParam triageDepartmentParam = new TriageDepartmentParam();
        triageDepartmentParam.setUserPin("1");
        triageDepartmentParam.setPatientId(2L);
        triageDepartmentParam.setDiseaseDesc("你是谁");
        PowerMockito.when(intentIdentificationExportRpc.isCovid19(triageDepartmentParam.getDiseaseDesc())).thenReturn("0");
        Tuple2<Long,TriageDepartmentDTO> invoke2 = (Tuple2<Long, TriageDepartmentDTO>) getScaleIdAndAiTriage.invoke(aITriageServiceImpl,triageDepartmentParam,getDepartmentRuleList());
        Assert.assertNull(invoke2.getFirst());
    }

    @Test
    public void getTriageDepartmentByPidOrDesc() throws InvocationTargetException, IllegalAccessException {
        TriageDepartmentParam triageDepartmentParam = new TriageDepartmentParam();
        triageDepartmentParam.setUserPin("1");
        triageDepartmentParam.setPatientId(2L);
        triageDepartmentParam.setDiseaseDesc("你是谁");
        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setUserPin(triageDepartmentParam.getUserPin());
        intHosPatientInfoDTO.setPatientId(triageDepartmentParam.getPatientId());
        PowerMockito.when(patientHealthRecordRpc.getPatientDetailInfo(intHosPatientInfoDTO)).thenReturn(getPatientInfo());

        PowerMockito.when(intentIdentificationExportRpc.getTriageResult(Mockito.any())).thenReturn(getTriageResult());

        Method getTriageDepartmentByPidOrDesc = PowerMockito.method(AITriageServiceImpl.class, "getTriageDepartmentByPidOrDesc");
        TriageDepartmentDTO invoke2 = (TriageDepartmentDTO) getTriageDepartmentByPidOrDesc.invoke(aITriageServiceImpl,triageDepartmentParam);
        Assert.assertEquals(invoke2.getFirstDepartmentId()+"",7089L+"");
    }

    private AITriageResultBo getTriageResult(){
        AITriageResultBo aiTriageResultBo = new AITriageResultBo();
        aiTriageResultBo.setTriageId("123");
        aiTriageResultBo.setFirstDepartmentId(7089L);

        return aiTriageResultBo;
    }

    private  IntHosPatientInfoDTO getPatientInfo(){
        IntHosPatientInfoDTO intHosPatientInfoDTO = new IntHosPatientInfoDTO();
        intHosPatientInfoDTO.setSex(1);
        intHosPatientInfoDTO.setPatientName("hahah");
        intHosPatientInfoDTO.setBirthday("1990-09-13");
        return intHosPatientInfoDTO;
    }

    private List<ProDiagConfigurable.ObtainScaleConditionConfig> getDepartmentRuleList(){
        ProDiagConfigurable.ObtainScaleConditionConfig obtainScaleConditionConfig = new ProDiagConfigurable.ObtainScaleConditionConfig(Lists.newArrayList(1L,2L),3L);
        return Lists.newArrayList(obtainScaleConditionConfig);
    }
}

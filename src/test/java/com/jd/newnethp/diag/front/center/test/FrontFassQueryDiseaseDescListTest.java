package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.JSONObject;
import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.health.patient.param.PatientInfoParam;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.script.prediag.FrontFassQueryDiseaseDescList;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserPrivacyExportRpc;
import com.jd.newnethp.order.center.query.export.model.DiagDetailDTO;
import com.jd.newnethp.order.center.query.export.model.DiagInfoDTO;
import com.jd.newnethp.order.center.query.export.model.DiagSignDTO;
import com.jd.newnethp.order.center.query.export.param.QueryDiagDetailByDiagIdParam;
import com.jd.newnethp.survey.plan.client.service.task.dto.SurveyTaskItemDTO;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FrontFassQueryDiseaseDescListTest {

    @Mock
    private DiagDetailInfoRpc mockDiagDetailInfoRpc;
    @Mock
    private PatientInfoExportServiceRpc mockPatientInfoExportServiceRpc;
    @Mock
    private UserPrivacyExportRpc mockUserPrivacyExportRpc;

    @InjectMocks
    private FrontFassQueryDiseaseDescList frontFassQueryDiseaseDescListUnderTest;

    @Mock
    private JsfActuatorProxy queryItemInfoByRelationJsfActuator;


    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        param.put("diagId", 1234);
        param.put("pin", "ABC");
        final Binding binding = new Binding(param);

        final DiagDetailDTO diagDetailDTO = new DiagDetailDTO();
        final DiagInfoDTO diagInfo = new DiagInfoDTO();
        diagInfo.setSyncFlag(0);
        diagInfo.setId(0L);
        diagInfo.setPlatformDiagId(0L);
        diagInfo.setOrderId(0L);
        diagInfo.setParentDiagid(0L);
        diagInfo.setSubsystemDiagSource(0);
        diagInfo.setSubsystemDiagId("subsystemDiagId");
        diagInfo.setPatientId(0L);
        diagInfo.setDiseaseDesc("diseaseDesc");
        diagInfo.setCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        diagDetailDTO.setDiagInfo(diagInfo);
        final DiagSignDTO diagSignDTO = new DiagSignDTO();
        diagSignDTO.setTagName("diseaseSupplement");
        diagSignDTO.setTagValue("tagValue");
        diagSignDTO.setStatus(0);
        diagDetailDTO.setDiagSignList(Arrays.asList(diagSignDTO));
        when(mockDiagDetailInfoRpc.queryDiagDetailByDiagId(any(QueryDiagDetailByDiagIdParam.class)))
                .thenReturn(diagDetailDTO);

        final PatientInfoDTO patientInfoDTO = new PatientInfoDTO();
        patientInfoDTO.setPatientId(0L);
        patientInfoDTO.setPatientName("patientName");
        patientInfoDTO.setSex(0);
        patientInfoDTO.setBirthday(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        patientInfoDTO.setHeight(0.0);
        patientInfoDTO.setWeight(0.0);
        patientInfoDTO.setBloodGroup(0);
        patientInfoDTO.setPhone("phone");
        patientInfoDTO.setPhoneEncrypt("phoneEncrypt");
        patientInfoDTO.setNationality("nationality");
        patientInfoDTO.setPermanentAddress("permanentAddress");
        patientInfoDTO.setRegionAddress("regionAddress");
        patientInfoDTO.setPostalAddress("postalAddress");
        patientInfoDTO.setUserPin("userPin");
        patientInfoDTO.setAge("age");
        when(mockPatientInfoExportServiceRpc.queryPatientInfo(any(PatientInfoParam.class))).thenReturn(patientInfoDTO);
        when(queryItemInfoByRelationJsfActuator.generalizationInvoke("queryItemInfoByRelation", any(), any())).thenReturn(buildQueryItemInfoByRelation());

        when(mockUserPrivacyExportRpc.getUserPrivacy("userPin")).thenReturn(false);

        final Object result = frontFassQueryDiseaseDescListUnderTest.run(binding);

        Assert.assertNotNull(result);
    }

    private Object buildQueryItemInfoByRelation(){
        List<SurveyTaskItemDTO> surveyTaskItemDTOList = new ArrayList<>();
        SurveyTaskItemDTO surveyTaskItemDTO = new SurveyTaskItemDTO();
        surveyTaskItemDTO.setItemName("测试");
        surveyTaskItemDTO.setViewAnswerUrl("http://m.healthjd.com");
        surveyTaskItemDTO.setAnswerQuestionString("答题结果");
        surveyTaskItemDTO.setFeedbackTime(new Date());
        surveyTaskItemDTOList.add(surveyTaskItemDTO);
        return surveyTaskItemDTOList;
    }
}

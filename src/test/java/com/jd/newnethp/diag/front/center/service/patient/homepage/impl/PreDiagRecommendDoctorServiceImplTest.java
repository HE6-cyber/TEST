package com.jd.newnethp.diag.front.center.service.patient.homepage.impl;

import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.generic.GenericService;
import com.jd.newnethp.diag.front.center.service.rpc.ai.IntentIdentificationExportRpc;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

@RunWith(MockitoJUnitRunner.class)
public class PreDiagRecommendDoctorServiceImplTest {

    @InjectMocks
    private PreDiagRecommendDoctorServiceImpl preDiagRecommendDoctorServiceImpl;

    @Mock
    private GenericService genericService;

    @Mock
    private IntentIdentificationExportRpc intentIdentificationExportRpc;

    @Mock
    private DuccUtil duccUtil;


    @Test
    public void testGenericCallRecommendDoctor() throws InvocationTargetException, IllegalAccessException {
        Method method = PowerMockito.method(PreDiagRecommendDoctorServiceImpl.class, "genericCallRecommendDoctor", Map.class);
        Mockito.when(duccUtil.getListConfig(DuccResource.CORE_SYSTEM, DuccConstant.SPECIAL_PREINQUIRY_RECOMMEND_DOCTOR_DEPT_CONFIG, Long.class)).thenReturn(getDuccDepts());
        Mockito.when(intentIdentificationExportRpc.intentIdentification(Mockito.any())).thenReturn(buildAIResult());
        Mockito.when(genericService.getGenericResult(Mockito.any())).thenReturn(null);

        Map map = new HashMap();
        map.put("sceneCode","prepareInquiryRecommendDoctor");
        map.put("useScene","preInquiryPage");
        map.put("secondDepartmentId",7300087);
        map.put("diseaseDesc","心情沮丧，易发怒");

        Object doctors = method.invoke(preDiagRecommendDoctorServiceImpl, map);

    }

    private List<Long> getDuccDepts() {
        return Arrays.asList(7300087L,7300088L,7300138L,7300221L,7300222L,7300223L);
    }

    private Map<String,Object> buildAIResult(){
        Map<String,Object> map = new HashMap<>();
        map.put("result",1);
        return map;
    }
}
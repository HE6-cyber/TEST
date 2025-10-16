package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PreDiagSelectPatientProcessTest{

    @InjectMocks
    private PreDiagSelectPatientProcess preDiagSelectPatientProcess;

    @Test
    public void getPreDiagExecuteProcessData(){

        Map<String,Object> paramParam = Maps.newHashMap();
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam diagGuideBaseParam = PreDiagGuideBaseParam.builder()
                .paramMap(paramParam)
                .contextParam(contextMap)
                .build();
        JSONObject config = getConfig();

        // case1: 无患者档案
        ProcessComponentModel preDiagExecuteProcessDataCase1 = preDiagSelectPatientProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNull(preDiagExecuteProcessDataCase1);

        // case2 : 有患者档案
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_HAVE_PATIENT_INFO,true);
        ProcessComponentModel preDiagExecuteProcessDataCase2 = preDiagSelectPatientProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNotNull(preDiagExecuteProcessDataCase2);

    }


    private JSONObject getConfig(){
        return JsonUtil.parseObject("{\n" +
                "      \"name\": \"preDiagSelectPatientProcess\",\n" +
                "      \"action\": \"selectPatient\",\n" +
                "      \"text\": \"请问您想为以下哪位患者咨询？\"\n" +
                "    }");
    }
}
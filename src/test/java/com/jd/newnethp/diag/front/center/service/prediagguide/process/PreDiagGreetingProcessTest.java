package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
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
public class PreDiagGreetingProcessTest{

    @InjectMocks
    private PreDiagGreetingProcess preDiagGreetingProcess;

    @Test
    public void getPreDiagExecuteProcessData(){

        Map<String,Object> paramParam = Maps.newHashMap();


        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        contextMap.put(PreDiagGuideConstant.IS_PLUS,true);
        UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
        userBeneficialDTO.setResidueCount(2);
        userBeneficialDTO.setTotalCount(2);
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_PLUS_BENEFICIAL,userBeneficialDTO);
        PreDiagGuideBaseParam diagGuideBaseParam = PreDiagGuideBaseParam.builder()
                .paramMap(paramParam)
                .contextParam(contextMap)
                .build();
        JSONObject config = getConfig();

        // case1: 无患者档案
        ProcessComponentModel greeting = preDiagGreetingProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNotNull(greeting);
        System.out.println(JsonUtil.toJSONString(greeting));



    }


    private JSONObject getConfig(){
        return JsonUtil.parseObject("{\n" +
                "      \"name\": \"preDiagGreetingProcess\",\n" +
                "      \"action\": \"greeting\",\n" +
                "      \"attr\": {\n" +
                "        \"plusHaveCount\": \"'尊贵的PLUS会员，我是您的导诊助手。本次您可享受免费问诊服务（剩'+'次/共'+plusBeneficial.totalCount+'次'+plusBeneficial.totalCount+')。'\",\n" +
                "        \"plusNonCount\": \"尊贵的PLUS会员，我是您的导诊助手。\",\n" +
                "        \"newUser\": \"新人 您好，我是您的导诊助手。本次您可享受新人问诊服务。\",\n" +
                "        \"default\": \"您好，我是您的导诊助手。\"\n" +
                "      }\n" +
                "    }");
    }
}
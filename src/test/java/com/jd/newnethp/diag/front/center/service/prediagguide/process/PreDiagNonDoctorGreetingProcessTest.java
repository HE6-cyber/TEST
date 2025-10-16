package com.jd.newnethp.diag.front.center.service.prediagguide.process;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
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
public class PreDiagNonDoctorGreetingProcessTest{

    @InjectMocks
    private PreDiagNonDoctorGreetingProcess preDiagNonDoctorGreetingProcess;

    @Test
    public void getPreDiagExecuteProcessData(){

        Map<String,Object> paramParam = Maps.newHashMap();
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam diagGuideBaseParam = PreDiagGuideBaseParam.builder()
                .paramMap(paramParam)
                .contextParam(contextMap)
                .build();
        JSONObject config = getConfig();

        // case1: 无配置
        ProcessComponentModel preDiagExecuteProcessDataCase1 = preDiagNonDoctorGreetingProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNull(preDiagExecuteProcessDataCase1);

        // case2 : 有配置 有头图
        AdviceAssociateDTO adviceAssociateDTO = new AdviceAssociateDTO();
        adviceAssociateDTO.setIntroduceCardUrl("xxxxxxx");
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        ProcessComponentModel preDiagExecuteProcessDataCase2 = preDiagNonDoctorGreetingProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNull(preDiagExecuteProcessDataCase2);

        // case3 : 有配置 无头图
        adviceAssociateDTO.setIntroduceCardUrl(null);
        // 免费的
        adviceAssociateDTO.setPayType(0);
        ProcessComponentModel preDiagExecuteProcessDataCase3 = preDiagNonDoctorGreetingProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNotNull(preDiagExecuteProcessDataCase3);

    }


    private JSONObject getConfig(){
        return JsonUtil.parseObject("{\n" +
                "      \"name\": \"preDiagNonDoctorGreetingProcess\",\n" +
                "      \"action\": \"greeting\",\n" +
                "      \"attr\": {\n" +
                "        \"nonPlusFree\": \"您好，京东健康为您提供健康咨询服务，本次您可享受免费服务，我是您的AI助手，先收集您最关心的问题，稍后请专业人员为您解答。\",\n" +
                "        \"nonPlusCharges\": \"您好，京东健康为您提供健康咨询服务，我是您的AI助手，先收集您最关心的问题，稍后请专业人员为您解答。\",\n" +
                "        \"plusFree\": \"'您好，尊贵的Plus会员，本次您可免费享受健康咨询服务（'+plusBeneficial.residueCount+'/'+plusBeneficial.totalCount+'次Plus权益）。我是您的AI助手，先收集您最关心的问题，稍后请专业人员为您解答。'\"\n" +
                "      }\n" +
                "    }");
    }
}
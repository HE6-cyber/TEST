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
public class PreDiagJdDoctorBackGroundImgUrlProcessTest {

    @InjectMocks
    private PreDiagJdDoctorBackGroundImgUrlProcess preDiagJdDoctorBackGroundImgUrlProcess;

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
        ProcessComponentModel preDiagExecuteProcessDataCase1 = preDiagJdDoctorBackGroundImgUrlProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNull(preDiagExecuteProcessDataCase1);

        // case2 : 有配置
        AdviceAssociateDTO adviceAssociateDTO = new AdviceAssociateDTO();
        adviceAssociateDTO.setIntroduceCardUrl("xxxxxxx");
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        ProcessComponentModel preDiagExecuteProcessDataCase2 = preDiagJdDoctorBackGroundImgUrlProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNotNull(preDiagExecuteProcessDataCase2);

    }


    private JSONObject getConfig(){
        return JsonUtil.parseObject("{\n" +
                "      \"name\": \"preDiagJdDoctorBackGroundImgUrlProcess\",\n" +
                "      \"action\": \"jdDoctorBackGroundImgUrl\"\n" +
                "    }");
    }
}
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
public class PreDiagAIAutoGuideProcessTest{

    @InjectMocks
    private PreDiagAIAutoGuideProcess preDiagAIAutoGuideProcess;

    @Test
    public void getPreDiagExecuteProcessData(){

        Map<String,Object> paramParam = Maps.newHashMap();
        ConcurrentMap<String, Object> contextMap = Maps.newConcurrentMap();
        PreDiagGuideBaseParam diagGuideBaseParam = PreDiagGuideBaseParam.builder()
                .paramMap(paramParam)
                .contextParam(contextMap)
                .build();
        JSONObject config = getConfig();

        // case1: 咚咚不执行
        paramParam.put("pageFrom","dongDongCustomer");
        ProcessComponentModel preDiagExecuteProcessDataCase1 = preDiagAIAutoGuideProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNull(preDiagExecuteProcessDataCase1);
        // case2 : 无运营配置数据不执行
        paramParam.remove("pageFrom");
        ProcessComponentModel preDiagExecuteProcessDataCase2 = preDiagAIAutoGuideProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNull(preDiagExecuteProcessDataCase2);

        // case3 : 不是实验3
        AdviceAssociateDTO adviceAssociateDTO = new AdviceAssociateDTO();
        adviceAssociateDTO.setExperimentalScheme(2);
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        ProcessComponentModel preDiagExecuteProcessDataCase3 = preDiagAIAutoGuideProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNull(preDiagExecuteProcessDataCase3);

        // case3 : 是实验3
        adviceAssociateDTO.setExperimentalScheme(3);
        contextMap.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        ProcessComponentModel preDiagExecuteProcessDataCase4 = preDiagAIAutoGuideProcess.getPreDiagExecuteProcessData(diagGuideBaseParam, config);
        Assert.assertNotNull(preDiagExecuteProcessDataCase4);
        Assert.assertEquals(preDiagExecuteProcessDataCase4.getAction(),"aiAutoGuide");
        Assert.assertEquals(preDiagExecuteProcessDataCase4.getExtendData().get("cardBusinessScene"),130);
        Object process = preDiagExecuteProcessDataCase4.getExtendData().get("process");
        Assert.assertNotNull(process);

    }

    private JSONObject getConfig(){
        return JsonUtil.parseObject("{\n" +
                "      \"name\": \"preDiagAIGuideAutoProcess\",\n" +
                "      \"action\": \"aiAutoGuide\",\n" +
                "      \"extendData\": {\n" +
                "        \"cardBusinessScene\": 130,\n" +
                "        \"process\": [\n" +
                "          \"greeting\",\n" +
                "          \"symptom\",\n" +
                "          \"aiAutoGuide\",\n" +
                "          \"selectPatient\",\n" +
                "          \"protocolZhiqingSysMsg\",\n" +
                "          \"selectDepartment\",\n" +
                "          \"recommendService\"\n" +
                "        ]\n" +
                "      }\n" +
                "    }");
    }
}

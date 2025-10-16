package com.jd.newnethp.diag.front.center.script.prediagguide.process;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.ProcessComponentModel;
import com.jd.newnethp.diag.front.center.service.utils.ContentReplacementUtil;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import groovy.lang.Binding;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;
@RunWith(PowerMockRunner.class)
@PrepareForTest({PreDiagModicalRecordWellcomeProcess_Script.class})
public class PreDiagModicalRecordWellcomeProcess_ScriptTest {
    @InjectMocks
    private PreDiagModicalRecordWellcomeProcess_Script script;
    @Mock
    private ContentReplacementUtil contentReplacementUtil;
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void testRun() {
        ConcurrentMap<String,Object> contextParam = Maps.newConcurrentMap();
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = new DoctorBaseInfoClientDTO();
        doctorBaseInfoClientDTO.setDocName("ccc");
        contextParam.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO,doctorBaseInfoClientDTO);
        // 准备测试数据
        PreDiagGuideBaseParam preDiagGuideContext = PreDiagGuideBaseParam.builder().contextParam(contextParam).build();
        JSONObject nodeConfig = JsonUtil.parseObject("{\n" +
                "      \"name\": \"preDiagGuideFAASProcessComponent\",\n" +
                "      \"functionId\": \"preDiagModicalRecordWellcomeProcess\",\n" +
                "      \"action\": \"wellcomeText\",\n" +
                "      \"role\": \"doctor\",\n" +
                "      \"text\": \"'您好，我是'+doctorBaseInfo.docName+'医生，欢迎你来到我的诊室，为了尽快的确认您的信息，请您完善您的就医信息。'\"\n" +
                "    }");
        Map<String, Object> paramMap = Maps.newHashMap();
        paramMap.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO, doctorBaseInfoClientDTO);
        // 设置mock对象的行为
        when(contentReplacementUtil.getContentByScript(paramMap, nodeConfig.getString("text"))).thenReturn("您好，我是ccc医生，欢迎你来到我的诊室，为了尽快的确认您的信息，请您完善您的就医信息。");
        // 执行测试
        Binding binding = new Binding();
        binding.setVariable(PreDiagGuideConstant.FAAS_PROCESS_PARAM_KEY, preDiagGuideContext);
        binding.setVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY, nodeConfig);
        Object result = script.run(binding);
        // 验证结果
        ProcessComponentModel processComponentModel = (ProcessComponentModel) result;
        assertEquals(nodeConfig.getString("action"), processComponentModel.getAction());
        assertEquals("您好，我是ccc医生，欢迎你来到我的诊室，为了尽快的确认您的信息，请您完善您的就医信息。", processComponentModel.getText());
        assertEquals(nodeConfig.getString("role"), processComponentModel.getRole());
    }
}
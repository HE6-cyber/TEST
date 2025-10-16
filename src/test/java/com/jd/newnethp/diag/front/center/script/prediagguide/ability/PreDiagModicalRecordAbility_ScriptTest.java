package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.prediagguide.PreDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import groovy.lang.Binding;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.assertEquals;

@RunWith(PowerMockRunner.class)
@PrepareForTest({SingletonScript.class, Binding.class, PreDiagGuideBaseParam.class})
public class PreDiagModicalRecordAbility_ScriptTest {
    private PreDiagModicalRecordAbility_Script script;
    @Before
    public void setUp() {
        script = new PreDiagModicalRecordAbility_Script();
    }
    @Test
    public void testRun() {
        ConcurrentMap<String,Object> contextParam = Maps.newConcurrentMap();
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = new DoctorBaseInfoClientDTO();
        doctorBaseInfoClientDTO.setDocName("123");
        contextParam.put(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO,doctorBaseInfoClientDTO);
        // 准备测试数据
        PreDiagGuideBaseParam preDiagGuideContext = PreDiagGuideBaseParam.builder().contextParam(contextParam).build();
        // 设置mock对象的行为
        // 执行测试
        Binding binding = new Binding();
        binding.setVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY, preDiagGuideContext);
        binding.setVariable(PreDiagGuideConstant.FAAS_CONFIG_PARAM_KEY, null);
        Object result = script.run(binding);
        // 验证结果
        ConcurrentMap<String, Object> abilityMap = (ConcurrentMap<String, Object>) result;
        assertEquals(abilityMap.get("secondDepartId"), doctorBaseInfoClientDTO.getSecondDepartId());
        PreDiagGuideContext preDiagGuideContext1 = PreDiagGuideContext.builder().build();
        preDiagGuideContext1.putAllPreDiagGuideAbility(abilityMap);
    }
}
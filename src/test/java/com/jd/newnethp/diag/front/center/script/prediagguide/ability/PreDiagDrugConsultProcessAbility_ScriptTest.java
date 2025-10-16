package com.jd.newnethp.diag.front.center.script.prediagguide.ability;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.prediagguide.PreDiagGuideContext;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jd.newnethp.diag.review.center.export.dto.advice.AdviceAssociateDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * @Author liliting1
 * @Date 2023/8/23
 * @Description:
 * @Version 1.0
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SingletonScript.class, Binding.class, PreDiagGuideBaseParam.class})
public class PreDiagDrugConsultProcessAbility_ScriptTest {
    private PreDiagDrugConsultProcessAbility_Script script;
    @Before
    public void setUp() {
        script = new PreDiagDrugConsultProcessAbility_Script();
    }
    @Test
    public void testRun() {
        ConcurrentMap<String,Object> contextParam = Maps.newConcurrentMap();
        String json = "{\"channel\":13,\"configId\":1234404090746120,\"configLocation\":2,\"configName\":\"测试--药品咨询\",\"configType\":1,\"endTime\":1692806400000,\"experimentalScheme\":1,\"guessAskDataSource\":2,\"imGuideFastDiagTag\":\"0\",\"material\":\"3142374\",\"materialList\":[{\"configId\":1234404090746120,\"configType\":1,\"extendData\":\"{\\\"guessAskList\\\"" +
                ":[\\\"感冒可以吃吗？\\\",\\\"测试测试\\\"]}\",\"material\":\"3142374\",\"relativeMaterial\":\"感冒可以吃吗？\",\"role\":-1},{\"configId\":1234404090746120,\"configType\":1,\"extendData\":\"{\\\"guessAskList\\\":[\\\"感冒可以吃吗？\\\",\\\"测试测试\\\"]}\",\"material\":\"3142374\",\"relativeMaterial\":\"测试测试\",\"role\":-1}],\"payType\":1,\"preGuideTitleBarColor\"" +
                ":\"#FF0222\",\"serviceSku\":9708677,\"startTime\":1692201600000,\"useStatus\":1}";
        AdviceAssociateDTO adviceAssociateDTO = JsonUtil.parseObject(json,AdviceAssociateDTO.class);
        contextParam.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        // 准备测试数据
        PreDiagGuideBaseParam preDiagGuideContext = PreDiagGuideBaseParam.builder().contextParam(contextParam).build();
        // 设置mock对象的行为
        // 执行测试
        Binding binding = new Binding();
        binding.setVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY, preDiagGuideContext);

        Object result = script.run(binding);
        // 验证结果
        ConcurrentMap<String, Object> abilityMap = (ConcurrentMap<String, Object>) result;
        assertNotNull(abilityMap.get("process"));
        System.out.println(result);
        PreDiagGuideContext preDiagGuideContext1 = PreDiagGuideContext.builder().build();
        preDiagGuideContext1.putAllPreDiagGuideAbility(abilityMap);
    }

    @Test
    public void testRunNonAdviceAssociateDTO() {
        ConcurrentMap<String,Object> contextParam = Maps.newConcurrentMap();
        Map<String,Object> map = new HashMap<>();
        map.put("indications","解热镇痛。用于感冒引起的头痛，发热，鼻塞，流涕，咽痛。");
        contextParam.put(PreDiagGuideConstant.DRUG_INFO_MAP,map);

        // 准备测试数据
        PreDiagGuideBaseParam preDiagGuideContext = PreDiagGuideBaseParam.builder().contextParam(contextParam).build();
        // 设置mock对象的行为
        // 执行测试
        Binding binding = new Binding();
        binding.setVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY, preDiagGuideContext);

        Object result = script.run(binding);
        System.out.println(result);
        // 验证结果
        ConcurrentMap<String, Object> abilityMap = (ConcurrentMap<String, Object>) result;
        assertNotNull(abilityMap.get("process"));
        PreDiagGuideContext preDiagGuideContext1 = PreDiagGuideContext.builder().build();
        preDiagGuideContext1.putAllPreDiagGuideAbility(abilityMap);
    }

    /**
     * 付费
     */
    @Test
    public void testRunPay() {
        ConcurrentMap<String,Object> contextParam = Maps.newConcurrentMap();
        Map<String,Object> map = new HashMap<>();
        map.put("indications","解热镇痛。用于感冒引起的头痛，发热，鼻塞，流涕，咽痛。");

        map.put("dosageAdministration","开水冲服，一次10g（1袋），一日3次");

        contextParam.put(PreDiagGuideConstant.DRUG_INFO_MAP,map);
        String json = "{\"channel\":13,\"configId\":1234404090746120,\"configLocation\":2,\"configName\":\"测试--药品咨询\",\"configType\":1,\"endTime\":1692806400000,\"experimentalScheme\":1,\"guessAskDataSource\":2,\"imGuideFastDiagTag\":\"0\",\"material\":\"3142374\",\"materialList\":[{\"configId\":1234404090746120,\"configType\":1,\"extendData\":\"{\\\"guessAskList\\\"" +
                ":[\\\"感冒可以吃吗？\\\",\\\"测试测试\\\"]}\",\"material\":\"3142374\",\"relativeMaterial\":\"感冒可以吃吗？\",\"role\":-1},{\"configId\":1234404090746120,\"configType\":1,\"extendData\":\"{\\\"guessAskList\\\":[\\\"感冒可以吃吗？\\\",\\\"测试测试\\\"]}\",\"material\":\"3142374\",\"relativeMaterial\":\"测试测试\",\"role\":-1}],\"payType\":1,\"preGuideTitleBarColor\"" +
                ":\"#FF0222\",\"serviceSku\":9708677,\"startTime\":1692201600000,\"useStatus\":1}";
        AdviceAssociateDTO adviceAssociateDTO = JsonUtil.parseObject(json,AdviceAssociateDTO.class);
        contextParam.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        // 准备测试数据
        PreDiagGuideBaseParam preDiagGuideContext = PreDiagGuideBaseParam.builder().contextParam(contextParam).build();
        // 设置mock对象的行为
        // 执行测试
        Binding binding = new Binding();
        binding.setVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY, preDiagGuideContext);

        Object result = script.run(binding);
        System.out.println(result);
        // 验证结果
        ConcurrentMap<String, Object> abilityMap = (ConcurrentMap<String, Object>) result;
        assertNotNull(abilityMap.get("process"));
        /**
         * 收费有recommendService,feiyiNoInquiry 步骤
         *
         */
        assertEquals(abilityMap.get("process"), Lists.newArrayList("consultSkuInfo",
                "consultDrugInfo",
                "guessAskProcess",
                "symptom",
                "protocolZhiqingSysMsg",
                "recommendService",
                "feiyiNoInquiry"));

        PreDiagGuideContext preDiagGuideContext1 = PreDiagGuideContext.builder().build();
        preDiagGuideContext1.putAllPreDiagGuideAbility(abilityMap);
    }

    /**
     * 免费
     */
    @Test
    public void testRunNoPay() {
        ConcurrentMap<String,Object> contextParam = Maps.newConcurrentMap();
        Map<String,Object> map = new HashMap<>();
        map.put("indications","解热镇痛。用于感冒引起的头痛，发热，鼻塞，流涕，咽痛。");

        map.put("dosageAdministration","开水冲服，一次10g（1袋），一日3次");

        contextParam.put(PreDiagGuideConstant.DRUG_INFO_MAP,map);
        /**
         * payType:0  免费
         */
        String json = "{\"channel\":13,\"configId\":1234404090746120,\"configLocation\":2,\"configName\":\"测试--药品咨询\",\"configType\":1,\"endTime\":1692806400000,\"experimentalScheme\":1,\"guessAskDataSource\":2,\"imGuideFastDiagTag\":\"0\",\"material\":\"3142374\",\"materialList\":[{\"configId\":1234404090746120,\"configType\":1,\"extendData\":\"{\\\"guessAskList\\\"" +
                ":[\\\"感冒可以吃吗？\\\",\\\"测试测试\\\"]}\",\"material\":\"3142374\",\"relativeMaterial\":\"感冒可以吃吗？\",\"role\":-1},{\"configId\":1234404090746120,\"configType\":1,\"extendData\":\"{\\\"guessAskList\\\":[\\\"感冒可以吃吗？\\\",\\\"测试测试\\\"]}\",\"material\":\"3142374\",\"relativeMaterial\":\"测试测试\",\"role\":-1}],\"payType\":0,\"preGuideTitleBarColor\"" +
                ":\"#FF0222\",\"serviceSku\":9708677,\"startTime\":1692201600000,\"useStatus\":1}";
        AdviceAssociateDTO adviceAssociateDTO = JsonUtil.parseObject(json,AdviceAssociateDTO.class);
        contextParam.put(PreDiagGuideConstant.CONTEXT_PARAM_ADVICE_ASSOCIATE,adviceAssociateDTO);
        // 准备测试数据
        PreDiagGuideBaseParam preDiagGuideContext = PreDiagGuideBaseParam.builder().contextParam(contextParam).build();
        // 设置mock对象的行为
        // 执行测试
        Binding binding = new Binding();
        binding.setVariable(PreDiagGuideConstant.FAAS_ABILITY_PARAM_KEY, preDiagGuideContext);

        Object result = script.run(binding);
        System.out.println(result);
        // 验证结果
        ConcurrentMap<String, Object> abilityMap = (ConcurrentMap<String, Object>) result;
        assertNotNull(abilityMap.get("process"));
        /**
         * 免费没有recommendService 步骤
         */
        assertEquals(abilityMap.get("process"), Lists.newArrayList("consultSkuInfo",
                "consultDrugInfo",
                "guessAskProcess",
                "symptom",
                "protocolZhiqingSysMsg",
                "feiyiLoadInquiry"));

        PreDiagGuideContext preDiagGuideContext1 = PreDiagGuideContext.builder().build();
        preDiagGuideContext1.putAllPreDiagGuideAbility(abilityMap);
    }
}

//package com.jd.newnethp.diag.front.center.test;
//
//import com.google.common.collect.Lists;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.newnethp.diag.front.center.script.FrontFassPreDiagPatientHistorySave;
//import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
//import groovy.lang.Binding;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.junit.MockitoJUnitRunner;
//
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//
//import static org.mockito.Mockito.when;
//
///**
// * 保存用户补充信息测试接口
// *
// * @author liushang16
// * @description
// * @date 2023/5/30 10:00
// */
//@RunWith(MockitoJUnitRunner.class)
//public class FrontFassPreDiagPatientHistorySaveTest {
//
//    /**
//     * mock依赖服务:患者健康史服务
//     */
//    @Mock
//    private JsfActuatorProxy jsfResourcePatientHistory;
//
//    /**
//     * mock依赖服务:患者监控数据服务
//     */
//    @Mock
//    private JsfActuatorProxy jsfResourcePatientMonitor;
//
//    /**
//     * 保存用户补充信息服务
//     */
//    @InjectMocks
//    private FrontFassPreDiagPatientHistorySave frontFassPreDiagPatientHistorySave;
//
//
//    /**
//     * 测试入口
//     */
//    @Test
//    public void save() {
//
//        //mock数据：健康史
//        when(jsfResourcePatientHistory.generalizationInvoke(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);
//
//        //mock数据：用户监控数据
//        when(jsfResourcePatientHistory.generalizationInvoke(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(null);
//
//        //请求入参
//        Map<String, Object> param = new HashMap<>();
//        param.put("pin", "jd_534879ab4a34f");
//        param.put("patientId", 1174344895610L);
//
//        List<FrontFassPreDiagPatientHistorySave.ConfigObject> configObjectList = new ArrayList<>();
//        FrontFassPreDiagPatientHistorySave.ConfigObject configObject1 = this.buildConfigObject("liverFunction", "肝功能");
//        configObjectList.add(configObject1);
//
//        FrontFassPreDiagPatientHistorySave.ConfigObject configObject2 = this.buildConfigObject("kidneyFunction", "肾功能");
//        configObjectList.add(configObject2);
//
//        FrontFassPreDiagPatientHistorySave.ConfigObject configObject3 = this.buildConfigObject("allergyHistory", "过敏史");
//        configObjectList.add(configObject3);
//
//        FrontFassPreDiagPatientHistorySave.ConfigObject configObject4 = this.buildConfigObject("diseaseHistory", "既往史");
//        configObjectList.add(configObject4);
//        String cardInfoJson = JsonUtil.toJSONString(configObjectList);
//
//        param.put("cardInfo", cardInfoJson);
//        System.out.println(JsonUtil.toJSONString(param));
//
//        final Binding binding = new Binding(param);
//        Object run = frontFassPreDiagPatientHistorySave.run(binding);
//        System.out.println("保存用户补充信息成功");
//    }
//
//    /**
//     * 封装方法:组装用户补充信息
//     */
//    private FrontFassPreDiagPatientHistorySave.ConfigObject buildConfigObject(String code, String name) {
//
//        FrontFassPreDiagPatientHistorySave.ConfigObject configObject = new FrontFassPreDiagPatientHistorySave.ConfigObject();
//        configObject.setCode(code);
//        configObject.setName(name);
//        configObject.setSelectedOptions(Lists.newArrayList("1"));
//        FrontFassPreDiagPatientHistorySave.DictionaryObject dictionaryObject = new FrontFassPreDiagPatientHistorySave.DictionaryObject();
//        configObject.setSelectedSubOptions(Lists.newArrayList(dictionaryObject));
//        return configObject;
//    }
//}

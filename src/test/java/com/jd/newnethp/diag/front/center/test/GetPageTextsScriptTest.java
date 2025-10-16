package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.vega.script.GetPageTextsScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;
import java.util.Map;

/**
 * 脚本：GetPageTextsScript 测试类
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class GetPageTextsScriptTest {

    @Mock
    DoctorSearchRpc doctorSearchRpc;

    @InjectMocks
    GetPageTextsScript script;

    @Test
    public void testNEWNETHP_hospitalHomeFloatingButton() {
        Binding binding = new Binding();
        binding.setVariable("pageKey", "NEWNETHP_hospitalHomeFloatingButton");
        Object obj = script.run(binding);
        String expected = "{\"inquiry\":{\"copywrite\":\"我的问诊\",\"url\":\"https://m.healthjd.com/s/my/inquiry\"},\"my\":{\"copywrite\":\"个人中心\",\"url\":\"https://m.healthjd.com/s/my\"},\"home\":{\"copywrite\":\"互联网医院\",\"url\":\"https://m.healthjd.com\"}}";
        Assert.assertEquals(expected, JsonUtil.toJSONString(obj));
    }
    @Test
    public void faasTest() {
        // 正常值
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfoByDocId(Mockito.any(), Mockito.any())).thenReturn(this.getDoctor("药师"));
        Binding binding = this.createBinding(1l, "NEWNETHP_prelnquiry");
        Object obj = script.run(binding);
        System.out.println("-----------------------------");
        System.out.println(JsonUtil.toJSONString(obj));
        // 没有传值
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfoByDocId(Mockito.any(), Mockito.any())).thenReturn(this.getDoctor("药师"));
        binding = this.createBinding(null, null);
        obj = script.run(binding);
        System.out.println("没有穿值-----------------------------");
        System.out.println(JsonUtil.toJSONString(obj));

        // 没有医生信息
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfoByDocId(Mockito.any(), Mockito.any())).thenReturn(this.getDoctor(null));
        binding = this.createBinding(1l, "NEWNETHP_prelnquiry");
        obj = script.run(binding);
        System.out.println("没有医生信息-----------------------------");
        System.out.println(JsonUtil.toJSONString(obj));

        // 其他pageKey
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfoByDocId(Mockito.any(), Mockito.any())).thenReturn(this.getDoctor("test"));
        binding = this.createBinding(1l, "xxx");
        obj = script.run(binding);
        System.out.println("其他pageKey-----------------------------");
        System.out.println(JsonUtil.toJSONString(obj));

        // 其他pageKey
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfoByDocId(Mockito.any(), Mockito.any())).thenReturn(this.getDoctor("心理咨询师"));
        binding = this.createBinding(1l, "NEWNETHP_prelnquiryNotDoctor");
        obj = script.run(binding);
        System.out.println("其他pageKey---NEWNETHP_prelnquiryNotDoctor--------------------------");
        System.out.println(JsonUtil.toJSONString(obj));

    }

    private Binding createBinding(Long doctorId, String pageKey) {
        Map<String, Object> param = new HashMap<>();
        Binding binding = new Binding();
        binding.setVariable("doctorId", doctorId);
        binding.setVariable("pageKey", pageKey);
        return binding;
    }

    private DoctorBaseInfoClientDTO getDoctor(String str) {
        if (str == null) {
            return null;
        }
        DoctorBaseInfoClientDTO doctor = new DoctorBaseInfoClientDTO();
        doctor.setProfessionTypeName(str);
        return doctor;
    }

}

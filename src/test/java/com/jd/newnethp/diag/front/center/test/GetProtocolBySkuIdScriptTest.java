package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.vega.script.GetProtocolBySkuIdScript;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
import org.junit.Test;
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
 * @author lijingyi30
 * @date 2023-08-04 18:27
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class GetProtocolBySkuIdScriptTest {
    @InjectMocks
    private GetProtocolBySkuIdScript getProtocolBySkuIdScript;
    @Mock
    private DoctorSearchRpc doctorSearchRpc;
    @Test
    public void runTest(){
        Binding binding = new Binding();
        JSONObject param = new JSONObject();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("skuId",123L);
        param.put("jsonObject",jsonObject);
        binding.setVariable("param",param);
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = new DoctorInfoDetailClientDTO();
        doctorInfoDetailClientDTO.setTenantId("JD10000");
        PowerMockito.when(doctorSearchRpc.queryDoctorInfoBySkuId(Mockito.any())).thenReturn(doctorInfoDetailClientDTO);
        getProtocolBySkuIdScript.run(binding);
        System.out.println(jsonObject);
    }

}




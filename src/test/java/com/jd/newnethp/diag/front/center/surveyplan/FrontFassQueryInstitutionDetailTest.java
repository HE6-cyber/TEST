package com.jd.newnethp.diag.front.center.surveyplan;

import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import groovy.lang.Binding;
import org.junit.Assert;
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
 * @className: FrontFassQueryInstitutionDetail
 * @description: 查询非医机构信息
 * https://joyspace.jd.com/pages/6Iy3l91Ohcnm0s5MhsRI
 * @author: guoyi11
 * @date: 2023/6/12
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class FrontFassQueryInstitutionDetailTest  {
    /**
     * 生产上线需要换
     */
    @Mock
//    @JsfActuator(export = "com.jdh.nethp.doctor.base.client.service.standard.NonMedicalInstitutionExportClient", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy jsfActuatorProxy;

    public static String  queryMethodName= "queryNonMedicalInstitution";

    @InjectMocks
    private FrontFassQueryInstitutionDetail frontFassQueryInstitutionDetail;

    @Mock
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Test
    public void test() {
        Binding binding = new Binding();
        binding.setVariable("tenantId","JD1000");
        binding.setVariable("institutionId",132451254);
        binding.setVariable("pin",125236);
        PowerMockito.when(jsfActuatorProxy.generalizationInvoke(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(this.surveyItem());
        Assert.assertNotNull(frontFassQueryInstitutionDetail.run(binding));
    }

    @Test
    public void testPinIsNull() {
        Binding binding = new Binding();
        binding.setVariable("tenantId","JD1000");
        binding.setVariable("institutionId",132451254);
        PowerMockito.when(jsfActuatorProxy.generalizationInvoke(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(this.surveyItem());
        Assert.assertNotNull(frontFassQueryInstitutionDetail.run(binding));
    }
    @Test
    public void testTenantId() {
        Binding binding = new Binding();
        binding.setVariable("institutionId",132451254);
        binding.setVariable("pin",125236);
        PowerMockito.when(jsfActuatorProxy.generalizationInvoke(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(this.surveyItem());
        Assert.assertNotNull(frontFassQueryInstitutionDetail.run(binding));
    }

    private  Object  surveyItem() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code","0000");
        jsonObject.put("data","1524132462635http://");
        jsonObject.put("success",true);

        return jsonObject;
    }

    private Map buildClientInfo() {
        Map map = new HashMap();
        map.put("appCode", FrontConstant.APP_ID);
        map.put("appToken", "FrontFassQueryInstitutionDetail");
        map.put("clientIp", IpUtil.getInet4AddressNoException());
        return map;
    }

}

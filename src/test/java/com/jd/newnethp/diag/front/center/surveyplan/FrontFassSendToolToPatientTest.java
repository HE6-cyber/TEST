package com.jd.newnethp.diag.front.center.surveyplan;

import com.alibaba.csp.sentinel.util.AssertUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.base.common.exception.BusinessErrorCode;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.IpUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.errcode.RpcResultErrorCode;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.param.QueryEsListParam;
import com.jd.newnethp.vega.core.annotation.JsfActuator;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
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
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @className: FrontFassSendToolToPatient
 * @description: 发送随访量表给患者
 * https://cf.jd.com/pages/viewpage.action?pageId=407013381
 * @author: guoyi11
 * @date: 2023/6/12
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class FrontFassSendToolToPatientTest {
//    @JsfActuator(export = "com.jd.nethp.survey.plan.center.client.service.SurveyPlanSendExportClient", alias = "yanfa03_online", token = "authorization9527")

    @Mock
//    @JsfActuator(export = "com.jd.nethp.survey.plan.center.client.service.SurveyPlanSendExportClient", alias = "jdhyf", token = "123456")
    private JsfActuatorProxy jsfActuatorProxy;

    public static String surveyMethodName = "sendToolToPatient";

//    @Autowired
    @Mock
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @InjectMocks
    private FrontFassSendToolToPatient frontFassSendToolToPatient;


    @Test
    public void test() {
        Binding binding = new Binding();
        binding.setVariable("taskType", 1);
        binding.setVariable("toolId", 12415235);
        binding.setVariable("doctorPin","121521345");
        binding.setVariable("patientId", 13451345135L);
        binding.setVariable("inquireType", 1);
        binding.setVariable("scaleType", 1);
        binding.setVariable("tenantId", "JD1000");
        binding.setVariable("sendObjectType", 1);
        binding.setVariable("orgId", 1451325);
        binding.setVariable("orgName", "q5q234525");
        binding.setVariable("pin", 125236);

        PowerMockito.when(diagInfoQueryExportRpc.queryNethpDiagInfoList(Mockito.any())).thenReturn(this.queryNethpDiagInfoList());
        PowerMockito.when(jsfActuatorProxy.generalizationInvoke(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(this.surveyItem());

        Assert.assertNotNull( frontFassSendToolToPatient.run(binding));

    }

    @Test
    public void testParamIsNull() {
        Binding binding = new Binding();
        binding.setVariable("taskType", 1);
        binding.setVariable("toolId", 12415235);
//        binding.setVariable("doctorPin","121521345");
        binding.setVariable("patientId", 13451345135L);
        binding.setVariable("inquireType", 1);
        binding.setVariable("scaleType", 1);
        binding.setVariable("tenantId", "JD1000");
        binding.setVariable("sendObjectType", 1);
        binding.setVariable("orgId", 1451325);
        binding.setVariable("orgName", "q5q234525");
        binding.setVariable("pin", 125236);

        PowerMockito.when(diagInfoQueryExportRpc.queryNethpDiagInfoList(Mockito.any())).thenReturn(this.queryNethpDiagInfoList());
        PowerMockito.when(jsfActuatorProxy.generalizationInvoke(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(this.surveyItem());

        Assert.assertNotNull( frontFassSendToolToPatient.run(binding));

    }

    private  Object  surveyItem() {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("code","0000");
        jsonObject.put("data","1524132462635http://");
        return jsonObject;
    }

    private Map buildClientInfo() {
        Map map = new HashMap();
        map.put("appCode", FrontConstant.APP_ID);
        map.put("appToken", "QueryItemByItemIdFass");
        map.put("clientIp", IpUtil.getInet4AddressNoException());
        return map;
    }

    private Pagination<QueryDiagListDTO> queryNethpDiagInfoList() {
        Pagination<QueryDiagListDTO> pagination = new Pagination<QueryDiagListDTO>();

        QueryDiagListDTO queryDiagListDTO = new QueryDiagListDTO();
        InnerBusinessData innerBusinessData = new  InnerBusinessData();
        innerBusinessData.setSid("415431543161361345123541");
        queryDiagListDTO.setInnerBusinessDataInfo(innerBusinessData);
        pagination.setData(Arrays.asList(queryDiagListDTO));
        return pagination;
    }
}

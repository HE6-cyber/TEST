package com.jd.newnethp.diag.front.center.test;
import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FamilyCardOrderDetailDTO;
import com.jd.newnethp.diag.front.center.script.familyDoctorOrderDetail.FamilyDoctorOrderDetailContentVage;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.OrderDetailParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;


@RunWith(MockitoJUnitRunner.class)
public class FamilyDoctorOrderDetailContentVageTest {
    @InjectMocks
    private FamilyDoctorOrderDetailContentVage familyDoctorOrderDetailContentVage;

    @Test
    public void testServicePromise() {
        DiagInfoDTO diagInfoByOrderId = new DiagInfoDTO();
        diagInfoByOrderId.setVersion(12L);
        diagInfoByOrderId.setDiagType(40031);
        FamilyCardOrderDetailDTO familyCardOrderDetailDTO = new FamilyCardOrderDetailDTO();
        OrderDetailContextDTO orderDetailContextDTO = new OrderDetailContextDTO();

        OrderDetailParam orderDetailParam = new OrderDetailParam();
        orderDetailParam.setUserPin("userPin");
        orderDetailParam.setOrderId(123123123L);
        orderDetailContextDTO.setOrderDetailParam(orderDetailParam);
        //返回实体
        BeanUtil.copyProperties(diagInfoByOrderId,familyCardOrderDetailDTO);
        orderDetailContextDTO.setFamilyCardResult(familyCardOrderDetailDTO);
        NethpDiagInfo nethpDiagInfo = new NethpDiagInfo();
        BeanUtil.copyProperties(diagInfoByOrderId, nethpDiagInfo);
        orderDetailContextDTO.setNethpDiagInfo(nethpDiagInfo);
        Map<String, Object> param = new HashMap<>();
        Map<String, Object> param2 = new HashMap<>();
        param2.put("orderDetailContextDTO",orderDetailContextDTO);
        param.put("param", param2);

        final Binding binding = new Binding(param);
        final Object result = familyDoctorOrderDetailContentVage.run(binding);
        Assert.assertTrue(orderDetailContextDTO.getFamilyCardResult().getExtendMap().get("servicePromise").toString().contains("因个人心理特征复杂多样性"));
        Assert.assertTrue(orderDetailContextDTO.getFamilyCardResult().getServiceTypeString().toString().equals("量表测评"));
    }



}

package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.BeanUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.FamilyCardOrderDetailDTO;
import com.jd.newnethp.diag.front.center.script.familyDoctorOrderDetail.FamilyDoctorOrderDetailButtonVage;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.OrderDetailParam;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.concurrent.ExecutorService;


@RunWith(MockitoJUnitRunner.class)
public class FamilyDoctorOrderDetailButtonVageTest {
    @InjectMocks
    private FamilyDoctorOrderDetailButtonVage familyDoctorOrderDetailButtonVage;

    @Mock
    private ExecutorService orderDetailThreadPoolTaskExecutor;

    @Test
    public void testdel() {
        DiagInfoDTO diagInfoByOrderId = new DiagInfoDTO();
        diagInfoByOrderId.setVersion(12L);
        diagInfoByOrderId.setDiagType(40031);
        diagInfoByOrderId.setPayStatus(82);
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
//        DiagButtonDTO diagButtonDTO = familyDoctorOrderDetailButtonVage.buttonDel(orderDetailContextDTO);
//        DiagButtonDTO diagButtonDTO = familyDoctorOrderDetailButtonVage.buttonDel(orderDetailContextDTO);
//        Assert.assertTrue(diagButtonDTO.getButtonId().contains("order-buttonDel01"));
    }



}

package com.jd.newnethp.diag.front.center.service.patient.order.impl;

import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.errcode.AppBusinessErrorCode;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderSubmitDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.sendrule.ConvenientFollowUpMsgSendRule;
import com.jd.newnethp.diag.front.center.service.patient.order.OrderListService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import junit.framework.TestCase;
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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class DiagOrderServiceImplTest{

    @InjectMocks
    private DiagOrderServiceImpl diagOrderServiceImpl;

    @Mock
    private OrderListService orderListService;

    @Mock
    private DiagInfoQueryExportRpc diagInfoQueryExportRpc;

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Test
    public void convenienReview() throws InvocationTargetException, IllegalAccessException {
        DiagOrderParam diagOrderParam = JsonUtil.parseObject("{\"businessExtendData\":\"{\\\"userExperienceQuickDiag\\\":true,\\\"relateDiagId\\\":\\\"219033197335823\\\",\\\"parentDiagId\\\":219033197335823}\",\"businessScene\":\"359\",\"channel\":3,\"jdv\":\"98075014%7Cdirect%7C-%7Cnone%7C-%7C1660740898269\",\"paramExtendData\":\"{\\\"doctorId\\\":281811484823}\",\"patientId\":12411123198250,\"payType\":4,\"productId\":9772095,\"rxClientDTO\":{\"serverIp\":\"10.253.9.189\"},\"source\":1,\"userPin\":\"hyfront001035\"}",DiagOrderParam.class);
        Method convenienReview = PowerMockito.method(DiagOrderServiceImpl.class, "convenienReview");

        DiagOrderSubmitDTO diagOrderSubmitDTO = new DiagOrderSubmitDTO();

        // case B单没有 ,A单正常中
        PowerMockito.when(orderListService.queryValidDiagInfoByParentDiagId("hyfront001035", 219033197335823L)).thenReturn(null);
        PowerMockito.when(diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(219033197335823L,"hyfront001035")).thenReturn(getDiagInfoDTOANormal());
        Object invoke1 = convenienReview.invoke(diagOrderServiceImpl,diagOrderParam,diagOrderSubmitDTO);
        Assert.assertEquals(invoke1,Boolean.FALSE);

        // case B单有支付中
        PowerMockito.when(orderListService.queryValidDiagInfoByParentDiagId("hyfront001035", 219033197335823L)).thenReturn(getDiagInfoDTOB());
        PowerMockito.when(diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(219033197335823L,"hyfront001035")).thenReturn(getDiagInfoDTOANormal());
        Object invoke2 = convenienReview.invoke(diagOrderServiceImpl,diagOrderParam,diagOrderSubmitDTO);
        Assert.assertEquals(invoke2,Boolean.TRUE);

    }


    private DiagInfoDTO getDiagInfoDTOB(){
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setPayStatus(81);
        diagInfoDTO.setPlatformDiagId(219033197335823L);
        diagInfoDTO.setOrderId(11111L);
        return diagInfoDTO;
    }

    private DiagInfoDTO getDiagInfoDTOANormal(){
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setDiagnoseStatus(2);
        diagInfoDTO.setCancelStatus(0);
        return diagInfoDTO;
    }

    private DiagInfoDTO getDiagInfoDTOAFinish(Integer diagnoseStatus,Integer cancelStatus){
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setDiagnoseStatus(diagnoseStatus);
        diagInfoDTO.setCancelStatus(cancelStatus);
        return diagInfoDTO;
    }

}
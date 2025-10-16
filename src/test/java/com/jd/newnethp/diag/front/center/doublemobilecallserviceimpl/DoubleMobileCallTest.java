package com.jd.newnethp.diag.front.center.doublemobilecallserviceimpl;

import com.jd.nethp.export.dto.DoctorInfoDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorBaseRpc;
import com.jd.newnethp.diag.front.center.service.doublecall.impl.DoubleMobileCallServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doublecall.DoubleMobileCallRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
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
 * 方法
 * com.jd.newnethp.diag.front.center.service.doublecall.impl.DoubleMobileCallServiceImpl#doubleMobileCall(java.util.Map, java.lang.String)
 * 单测
 * @author chenweixu3
 * @date 2022/7/21 9:08 PM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class DoubleMobileCallTest {

    @InjectMocks
    private DoubleMobileCallServiceImpl doubleMobileCallServiceImpl;

    @Mock
    private OrderServiceRpc orderServiceRpc;

    @Mock
    private DoctorBaseRpc doctorBaseRpc;

    @Mock
    private DoubleMobileCallRpc doubleMobileCallRpc;

    @Mock
    private DuccUtil duccUtil;

    @Test
    public void doubleMobileCallTest(){
        // mock
        PowerMockito.when(orderServiceRpc.getNethpDiagDetailByDiagId(Mockito.any(), Mockito.any())).thenReturn(this.getNethpDiagInfoByDiagId());
        PowerMockito.when(doctorBaseRpc.getDoctorInfoByPin(Mockito.any())).thenReturn(this.getDoctorInfoByPin());
        PowerMockito.when(doubleMobileCallRpc.doubleMobileCall(Mockito.any())).thenReturn(this.doubleMobileCall());
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.getBooleanConfig());
        PowerMockito.when(duccUtil.hasUccConfigByValue(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.hasUccConfigByValue());
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(this.getStringConfig());
        // param
//        Map map = new HashMap<>();
        String userPin = "";
        // invoke
        Map<String, Object> map = new HashMap<>();
        map.put("body", "{\"diagId\":\"218822732185921\"}");
        Boolean executing = doubleMobileCallServiceImpl.doubleMobileCall(map, userPin);
        // assert
        Assert.assertNotNull(executing);
        // print
        System.out.println("doubleMobileCallTest -> " + executing);
    }

    private DiagDetailDTO  getNethpDiagInfoByDiagId() {
        DiagDetailDTO  diagDetailDTO = new DiagDetailDTO();
        com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO diagInfoDTO =new com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO();
        diagInfoDTO.setDiagnoseStatus(2);
        diagInfoDTO.setCancelStatus(0);
        diagInfoDTO.setUserPin("jd_43cf8518b7264");
        diagInfoDTO.setPlatformDiagId(218822732185921L);
        diagInfoDTO.setAppointmentPhone("18434367302");
        diagInfoDTO.setReceptionDoctorPin("jd_7ff3124a95ef6");
        diagInfoDTO.setInnerBusinessData("{\"autoReferral\":1,\"businessScene\":285,\"customerTags\":[],\"doctorAffiliationList\":[{\"affiliationName\":\"京东互医\",\"affiliation\":3,\"id\":1016597}],\"doctorPartnerData\":{},\"endOrgId\":\"750\",\"fastDiagOrderScene\":10,\"initialLimitTimes\":30,\"isTrade\":12,\"patientInitials\":\"Q\",\"patientPinyin\":\"QZX\",\"payTimeOut\":900,\"persistenceType\":\"1\",\"preTriageBusinessData\":{\"triageDepCode\":\"7300122\",\"triageUUID\":\"1487f3d0-4cd1-4f34-bf2d-05c2d8dcdc3c\"},\"productId\":9264870,\"realDoctorName\":\"测试zhangminglin5-2\",\"receptionPin\":\"u_539ffb122e42d\",\"sceneCode\":\"basic\",\"sid\":\"dyf2-270bc0eed5cb9ea4b54ff3d2f1baf8b2\",\"sidStyle\":2,\"submitOrgId\":\"0\"}");


        diagDetailDTO.setDiagInfoDTO(diagInfoDTO);
        return diagDetailDTO;
    }

    private com.jd.nethp.export.dto.DoctorInfoDTO getDoctorInfoByPin() {
        DoctorInfoDTO doctorInfoDTO = new DoctorInfoDTO();
        doctorInfoDTO.setPhone("18434367302");
        return doctorInfoDTO;
    }

    private Boolean doubleMobileCall() {
        return true;
    }

    private Boolean getBooleanConfig() {
        return true;
    }

    private Boolean hasUccConfigByValue() {
        return true;
    }

    private String getStringConfig() {
        return "{\n" +
                "    \"278\":\"15\",\n" +
                "    \"285\":\"14\",\n" +
                "    \"286\":\"14\"\n" +
                "}";
    }

}
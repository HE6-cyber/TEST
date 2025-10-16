//package com.jd.newnethp.diag.front.center.script;
//
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
//import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
//import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
//import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
//import groovy.lang.Binding;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.internal.util.MockUtil;
//import org.powermock.core.classloader.annotations.PowerMockIgnore;
//import org.powermock.core.classloader.annotations.PrepareForTest;
//import org.powermock.modules.junit4.PowerMockRunner;
//
//import java.util.HashMap;
//import java.util.Map;
//
//@RunWith(PowerMockRunner.class)
//@PrepareForTest({MockUtil.class})
//@PowerMockIgnore("javax.management.*")
//public class CustomerJsonDataBuildTest {
//
//    @InjectMocks
//    private CustomerJsonDataBuild customerJsonDataBuild;
//
//
//    @Test
//    public void customerJsonDataBuildTest() throws Throwable{
//
//        DiagInfoTransferDTO diagInfoDTO = new DiagInfoTransferDTO();
//        diagInfoDTO.setPlatformDiagId(0L);
//        diagInfoDTO.setDiagType(30000);
//        diagInfoDTO.setAppointmentTime(com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
//        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = new com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData();
//
//        innerBusinessData.setBusinessGraySign("000011");
//        innerBusinessData.setBusinessScene(68);
//        diagInfoDTO.setInnerBusinessData(JsonUtil.toJSONStringWithDateFormat(innerBusinessData));
//
//        Map<String, Object> customerJsonDataMap = new HashMap<>();
//
//        Map<String, Object> param = new HashMap<>();
//        param.put("diagInfoTransferDTO", diagInfoDTO);
//        param.put("customerJsonDataMap",customerJsonDataMap);
//        final Binding binding = new Binding(param);
//         customerJsonDataBuild.run(binding);
//        System.out.println(JsonUtil.toJSONString(customerJsonDataMap));
//        innerBusinessData.setBusinessGraySign("000011");
//        innerBusinessData.setBusinessScene(66);
//        customerJsonDataBuild.run(binding);
//        innerBusinessData.setBusinessGraySign(null);
//        innerBusinessData.setBusinessScene(68);
//        customerJsonDataBuild.run(binding);
//
//
//        innerBusinessData.setBusinessScene(483);
//        customerJsonDataBuild.run(binding);
//
//
//    }
//}

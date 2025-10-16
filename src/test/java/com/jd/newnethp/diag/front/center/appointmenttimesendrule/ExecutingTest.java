package com.jd.newnethp.diag.front.center.appointmenttimesendrule;

import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.sendrule.AppointmentTimeSendRule;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


/**
 * 方法
 * com.jd.newnethp.diag.front.center.service.messageframe.sendrule.AppointmentTimeSendRule#executing(com.jdh.nethp.message.frame.domain.MessageDataMap, com.jdh.nethp.message.frame.domain.SendMessageData, com.jdh.nethp.message.frame.domain.SendMsgConfig)
 * 单测
 * @author chenweixu3
 * @date 2022/7/21 9:09 PM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ExecutingTest {

    @InjectMocks
    private AppointmentTimeSendRule appointmentTimeSendRule;

    @Mock
    private OrderServiceRpc orderServiceRpc;

    @Test
    public void executing() throws ParseException {
        // mock
        PowerMockito.when(orderServiceRpc.getNethpDiagInfoByDiagId(Mockito.any(), Mockito.any())).thenReturn(this.getNethpDiagInfoByDiagId());
        // param
        MessageDataMap messageDataMap = new MessageDataMap();
        SendMessageData sendMessageData = new SendMessageData();
        SendMsgConfig sendMsgConfig = new SendMsgConfig();
        Map<String, Object> map = new HashMap<>();
        //sendMessageData
        map.put("diagId", 218822732185921L);
        sendMessageData.setParam(map);
        //messageDataMap
        DiagInfoTransferDTO diagInfoTransferDTO = new DiagInfoTransferDTO();
        diagInfoTransferDTO.setPlatformDiagId(218822732185921L);
        String s = "yyyy-MM-dd HH:mm:ss";
        String s1 = "2022-07-27 14:10:30";
        Date date = new SimpleDateFormat(s).parse(s1);
        diagInfoTransferDTO.setAppointmentTime(date);
        messageDataMap.put("diagInfo", diagInfoTransferDTO);
        // invoke
        Boolean executing = appointmentTimeSendRule.executing(messageDataMap, sendMessageData, sendMsgConfig);
        // assert
        Assert.assertNotNull(executing);
        // print
        System.out.println("executing -> " + executing);
    }

    private com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO getNethpDiagInfoByDiagId() throws ParseException {
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setDiagnoseStatus(2);
        diagInfoDTO.setCancelStatus(1);
        String s = "yyyy-MM-dd HH:mm:ss";
        String s1 = "2022-07-27 14:10:30";
        Date date = new SimpleDateFormat(s).parse(s1);
        diagInfoDTO.setAppointmentTime(date);
        return diagInfoDTO;
    }

}
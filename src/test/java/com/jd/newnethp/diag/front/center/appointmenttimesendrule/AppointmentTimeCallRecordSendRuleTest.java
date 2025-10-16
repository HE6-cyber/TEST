package com.jd.newnethp.diag.front.center.appointmenttimesendrule;

import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.sendrule.AppointmentTimeCallRecordSendRule;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.media.RecordExportRpc;
import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;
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
import java.util.*;


/**
* @ClassName : AppointmentTimeCallRecordSendRuleTest
* @Description :   com.jd.newnethp.diag.front.center.service.messageframe.sendrule.AppointmentTimeCallRecordSendRule#executing(com.jdh.nethp.message.frame.domain.MessageDataMap, com.jdh.nethp.message.frame.domain.SendMessageData, com.jdh.nethp.message.frame.domain.SendMsgConfig) * 单测
* @Author : ext.guoshuai5
* @Date: 2023/5/22 10:52
*/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class AppointmentTimeCallRecordSendRuleTest {

    @InjectMocks
    private AppointmentTimeCallRecordSendRule appointmentTimeCallRecordSendRule;

    @Mock
    private OrderServiceRpc orderServiceRpc;

    @Mock
    private RecordExportRpc recordExportRpc;

    @Test
    public void executing() throws ParseException {
        List<MeetingCallRecordSumDTO> meetingCallRecordSumDTOS = new ArrayList<>();
        MeetingCallRecordSumDTO meetingCallRecordSumDTO = new MeetingCallRecordSumDTO();
        meetingCallRecordSumDTO.setTalkedTime(10);
        meetingCallRecordSumDTOS.add(meetingCallRecordSumDTO);
        // mock
        PowerMockito.when(orderServiceRpc.getNethpDiagInfoByDiagId(Mockito.any(), Mockito.any())).thenReturn(this.getNethpDiagInfoByDiagId());
        PowerMockito.when(recordExportRpc.queryRecordSumByBusIdAndType(Mockito.any(), Mockito.any())).thenReturn(meetingCallRecordSumDTOS);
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
        String s1 = "2022-09-27 22:10:00";
        Date date = new SimpleDateFormat(s).parse(s1);
        diagInfoTransferDTO.setAppointmentTime(date);
        messageDataMap.put("diagInfo", diagInfoTransferDTO);
        // invoke
        Boolean executing = appointmentTimeCallRecordSendRule.executing(messageDataMap, sendMessageData, sendMsgConfig);
        // assert
        Assert.assertNotNull(executing);
        // print
        System.out.println("executing -> " + executing);
    }

    private DiagInfoDTO getNethpDiagInfoByDiagId() throws ParseException {
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setDiagnoseStatus(2);
        diagInfoDTO.setCancelStatus(1);
        String s = "yyyy-MM-dd HH:mm:ss";
        String s1 = "2022-09-27 22:10:00";
        Date date = new SimpleDateFormat(s).parse(s1);
        diagInfoDTO.setAppointmentTime(date);
        return diagInfoDTO;
    }

}
package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.message.center.export.DongDongMessageExport;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorReplyWhenUserOfflineOtherMessagePushSendRuleTest {

    @Mock
    private DiagInfoQueryExportRpc mockDiagInfoQueryExportRpc;
    @Mock
    private DongDongMessageExport mockDongDongMessageExport;
    @Mock
    private JimRedisService mockJimRedisService;

    @InjectMocks
    private DoctorReplyWhenUserOfflineOtherMessagePushSendRule doctorReplyWhenUserOfflineOtherMessagePushSendRuleUnderTest;

    @Test
    public void testExecuting() {
        // Setup
        MessageDataMap messageDataMap = new MessageDataMap(new HashMap<>());
        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("event");
        sendMessageData.setEventType("eventType");
        sendMessageData.setBusinessId("businessId");
        sendMessageData.setParam(new HashMap<>());

        SendMsgConfig sendMsgConfig = new SendMsgConfig();
        sendMsgConfig.setSendRule("sendRule");
        sendMsgConfig.setMsgType("msgType");
        sendMsgConfig.setMsgId("msgId");
        sendMsgConfig.setMsgIdRule("msgIdRule");
        sendMsgConfig.setExpireTimeRule("expireTimeRule");
        sendMsgConfig.setMsgDynamicConfig(new HashMap<>());
        sendMsgConfig.setExpireTimeRedis(0);
        sendMsgConfig.setSendRuleEl("sendRuleEl");
        sendMsgConfig.setCallBackSign("callBackSign");
        sendMsgConfig.setSendSyn("sendSyn");

        // Configure DiagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(...).
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setId(0L);
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setOrderId(0L);
        diagInfoDTO.setParentDiagid(0L);
        diagInfoDTO.setSubsystemDiagSource(0);
        diagInfoDTO.setSubsystemDiagId("subsystemDiagId");
        diagInfoDTO.setUserPin("userPin");
        diagInfoDTO.setUserPhone("userPhone");
        diagInfoDTO.setPatientId(0L);
        diagInfoDTO.setPatientName("patientName");
        diagInfoDTO.setPatientSex(0);
        diagInfoDTO.setPatientBirthday(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        diagInfoDTO.setPatientAgeString("patientAgeString");
        diagInfoDTO.setDiagnoseStatus(0);
        diagInfoDTO.setChannel(0);
        when(mockDiagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(0L, "userPin")).thenReturn(diagInfoDTO);

        when(mockDongDongMessageExport.whetherOnline(any(RxClientDTO.class), eq("userPin"), eq("PATIENT")))
                .thenReturn(null);
        when(mockJimRedisService.get("s")).thenReturn("o1");
        when(mockJimRedisService.setEx("s", "s1", 1L, TimeUnit.DAYS)).thenReturn(false);

        // Run the test
        final Boolean result = doctorReplyWhenUserOfflineOtherMessagePushSendRuleUnderTest.executing(messageDataMap,
                sendMessageData, sendMsgConfig);

        // Verify the results
        assertFalse(result);
        verify(mockJimRedisService).setEx("s", "s1", 1L, TimeUnit.DAYS);
    }
}

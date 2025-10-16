package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorReplyWhenUserOfflinePushMessgaeConverSendRuleTest {

    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private DiagInfoQueryExportRpc mockDiagInfoQueryExportRpc;

    @InjectMocks
    private DoctorReplyWhenUserOfflinePushMessgaeConverSendRule doctorReplyWhenUserOfflinePushMessgaeConverSendRuleUnderTest;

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

        when(mockDuccUtil.getBooleanConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "is_all_offline_message_send_push",
                false)).thenReturn(false);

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
        diagInfoDTO.setDoctorName("doctorName");
        diagInfoDTO.setDiagType(0);
        diagInfoDTO.setDiagnoseStatus(0);
        diagInfoDTO.setChannel(0);
        diagInfoDTO.setInnerBusinessData("innerBusinessData");
        diagInfoDTO.setVenderId(0L);
        diagInfoDTO.setTenantType("tenantType");
        when(mockDiagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(0L, "userPin")).thenReturn(diagInfoDTO);

        when(mockDuccUtil.getStringConfig(DuccResource.MESSAGE_SUPPORT_SYSTEM, "shieldingMessages_business",
                "defaultValue")).thenReturn("result");

        // Run the test
        Boolean result = doctorReplyWhenUserOfflinePushMessgaeConverSendRuleUnderTest.executing(messageDataMap,
                sendMessageData, sendMsgConfig);

        // Verify the results
        assertFalse(result);
    }
}

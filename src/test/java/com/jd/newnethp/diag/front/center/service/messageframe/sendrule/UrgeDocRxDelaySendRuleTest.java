package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.nethp.rx.doctor.export.param.QuerySaveRxParam;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UrgeDocRxDelaySendRuleTest {

    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private RxCenterDoctorExportServiceRpc mockRxCenterDoctorExportServiceRpc;

    @InjectMocks
    private UrgeDocRxDelaySendRule urgeDocRxDelaySendRuleUnderTest;

    @Test
    public void testExecuting() {
        // Setup
        final MessageDataMap messageDataMap = new MessageDataMap(new HashMap<>());
        final SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("event");
        sendMessageData.setEventType("eventType");
        sendMessageData.setBusinessId("businessId");
        sendMessageData.setParam(new HashMap<>());

        final SendMsgConfig sendMsgConfig = new SendMsgConfig();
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

        when(mockDuccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, "urge_doc_rx_delay_msg_scent_list",
                "value")).thenReturn(false);
        when(mockRxCenterDoctorExportServiceRpc.querySaveRxInfoByDiagId(any(QuerySaveRxParam.class))).thenReturn(false);

        // Run the test
        final Boolean result = urgeDocRxDelaySendRuleUnderTest.executing(messageDataMap, sendMessageData,
                sendMsgConfig);

        // Verify the results
        assertFalse(result);
    }
}

package com.jd.newnethp.diag.front.center.service.messageframe.checkfunction;

import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MsgDelayConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;

import static org.junit.Assert.assertFalse;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UrgeDocRxDelayCheckFunctionImplTest {

    @Mock
    private AutoUmpUtil mockAutoUmpUtil;
    @Mock
    private DuccUtil mockDuccUtil;

    @InjectMocks
    private UrgeDocRxDelayCheckFunctionImpl urgeDocRxDelayCheckFunctionImplUnderTest;

    @Test
    public void testExeCuteRule() {
        // Setup
        final SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("event");
        sendMessageData.setEventType("eventType");
        sendMessageData.setBusinessId("businessId");
        sendMessageData.setParam(new HashMap<>());

        final MessageConfig messageConfig = new MessageConfig();
        messageConfig.setInitKeyList(new HashSet<>(Arrays.asList("value")));
        messageConfig.setEvent("event");
        messageConfig.setEventType("eventType");
        messageConfig.setCheckFunction("checkFunction");
        final MsgDelayConfig delay = new MsgDelayConfig();
        delay.setDelayTime(0L);
        delay.setDelayTimeRule("delayTimeRule");
        delay.setDelayTimeEl("delayTimeEl");
        messageConfig.setDelay(delay);
        final SendMsgConfig sendMsgConfig = new SendMsgConfig();
        sendMsgConfig.setSendRule("sendRule");
        sendMsgConfig.setMsgType("msgType");
        sendMsgConfig.setMsgId("msgId");
        sendMsgConfig.setMsgIdRule("msgIdRule");
        sendMsgConfig.setExpireTimeRule("expireTimeRule");
        sendMsgConfig.setMsgDynamicConfig(new HashMap<>());
        messageConfig.setSendMsgConfig(Arrays.asList(sendMsgConfig));

        when(mockDuccUtil.hasUccConfigByValue(DuccResource.MESSAGE_SUPPORT_SYSTEM, "urge_doc_rx_delay_msg_scent_list",
                "value")).thenReturn(false);

        // Run the test
        final Boolean result = urgeDocRxDelayCheckFunctionImplUnderTest.exeCuteRule(sendMessageData, messageConfig);

        // Verify the results
        assertFalse(result);
    }
}

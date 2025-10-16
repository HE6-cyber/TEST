package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.b2c.base.export.domain.RxClientDTO;
import com.jd.newnethp.diag.message.center.export.DongDongMessageExport;
import com.jd.newnethp.order.center.query.export.DiagDetailInfoExport;
import com.jd.newnethp.order.center.query.export.param.QueryDiagDetailByDiagIdParam;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DiagCancelWhenUserOfflinePushMessageRuleTest {

    @Mock
    private DiagDetailInfoExport mockDiagDetailInfoExport;
    @Mock
    private DongDongMessageExport mockDongDongMessageExport;

    @InjectMocks
    private DiagCancelWhenUserOfflinePushMessageRule diagCancelWhenUserOfflinePushMessageRuleUnderTest;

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

        // Configure DiagDetailInfoExport.queryDiagDetailByDiagId(...).
        JsfResult<Map<String, Object>> mapJsfResult = new JsfResult<>();
        mapJsfResult.setCode("code");
        mapJsfResult.setMsg("msg");
        mapJsfResult.setData(new HashMap<>());
        when(mockDiagDetailInfoExport.queryDiagDetailByDiagId(any(QueryDiagDetailByDiagIdParam.class),
                any(NhpClientInfo.class))).thenReturn(mapJsfResult);

        when(mockDongDongMessageExport.whetherOnline(any(RxClientDTO.class), eq("userPin"), eq("PATIENT")))
                .thenReturn(null);

        // Run the test
        Boolean result = diagCancelWhenUserOfflinePushMessageRuleUnderTest.executing(messageDataMap,
                sendMessageData, sendMsgConfig);

        // Verify the results
        assertFalse(result);
    }

    @Test
    public void testExecuting_DongDongMessageExportReturnsNull() {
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

        // Configure DiagDetailInfoExport.queryDiagDetailByDiagId(...).
        JsfResult<Map<String, Object>> mapJsfResult = new JsfResult<>();
        mapJsfResult.setCode("code");
        mapJsfResult.setMsg("msg");
        mapJsfResult.setData(new HashMap<>());
        when(mockDiagDetailInfoExport.queryDiagDetailByDiagId(any(QueryDiagDetailByDiagIdParam.class),
                any(NhpClientInfo.class))).thenReturn(mapJsfResult);

        when(mockDongDongMessageExport.whetherOnline(any(RxClientDTO.class), eq("userPin"), eq("PATIENT")))
                .thenReturn(null);

        // Run the test
        Boolean result = diagCancelWhenUserOfflinePushMessageRuleUnderTest.executing(messageDataMap,
                sendMessageData, sendMsgConfig);

        // Verify the results
        assertFalse(result);
    }
}

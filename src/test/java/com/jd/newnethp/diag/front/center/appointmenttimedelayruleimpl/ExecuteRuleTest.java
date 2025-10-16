package com.jd.newnethp.diag.front.center.appointmenttimedelayruleimpl;

import com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule.AppointmentTimeDelayRuleImpl;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.media.RecordExportRpc;
import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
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
 * 方法
 * com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule.AppointmentTimeDelayRuleImpl#executeRule(com.jdh.nethp.message.frame.domain.SendMessageData, com.jdh.nethp.message.frame.domain.MessageConfig)
 * 单测
 * @author chenweixu3
 * @date 2022/7/21 9:08 PM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ExecuteRuleTest {

    @InjectMocks
    private AppointmentTimeDelayRuleImpl appointmentTimeDelayRuleImpl;

    @Mock
    private OrderServiceRpc orderServiceRpc;

    @Mock
    private RecordExportRpc recordExportRpc;

    @Test
    public void executeRule() throws ParseException {
        // mock
        PowerMockito.when(orderServiceRpc.getNethpDiagInfoByDiagId(Mockito.any(), Mockito.any())).thenReturn(this.getNethpDiagInfoByDiagId());
        PowerMockito.when(recordExportRpc.queryRecordSumByBusIdAndType(Mockito.any(), Mockito.any())).thenReturn(this.queryRecordSumByBusIdAndType());
        // param
        SendMessageData sendMessageData = new SendMessageData();
        MessageConfig messageConfig = new MessageConfig();
        Map<String, Object> map = new HashMap<>();
        map.put("diagId", 218812716006562L);
        sendMessageData.setParam(map);
        // invoke
        Long aLong = appointmentTimeDelayRuleImpl.executeRule(sendMessageData, messageConfig);
        // assert
        Assert.assertNotNull(aLong);
        // print
        System.out.println("executeRule -> " + aLong);
    }

    private com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO getNethpDiagInfoByDiagId() throws ParseException {
        com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setPlatformDiagId(218812716006562L);
        String s = "yyyy-MM-dd HH:mm:ss";
        String s1 = "2022-07-27 10:55:30";
        Date date = new SimpleDateFormat(s).parse(s1);
        diagInfoDTO.setAppointmentTime(date);
        return diagInfoDTO;
    }

    private List<MeetingCallRecordSumDTO> queryRecordSumByBusIdAndType() {
        List<MeetingCallRecordSumDTO> meetingCallRecordSumDTOS = new ArrayList<>();
        MeetingCallRecordSumDTO meetingCallRecordSumDTO = new MeetingCallRecordSumDTO();
        meetingCallRecordSumDTO.setTalkedTime(110);
        meetingCallRecordSumDTOS.add(meetingCallRecordSumDTO);
        return meetingCallRecordSumDTOS;
    }

}
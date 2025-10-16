package com.jd.newnethp.diag.front.center.nightfastdiagcommunicationinit;

import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate.NightFastDiagCommunicationInit;
import com.jd.newnethp.diag.front.center.service.rpc.media.RecordExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.media.diag.export.media.dto.MeetingCallRecordSumDTO;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MessageDataMap;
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
import java.util.ArrayList;
import java.util.List;

/**
 * 方法
 * com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate.NightFastDiagCommunicationInit#initData(com.jdh.nethp.message.frame.domain.MessageConfig, com.jdh.nethp.message.frame.domain.SendMessageData, com.jdh.nethp.message.frame.domain.MessageDataMap)
 * 单测
 * @author chenweixu3
 * @date 2022/7/21 9:09 PM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class InitDataTest {

    @InjectMocks
    private NightFastDiagCommunicationInit nightFastDiagCommunicationInit;

    @Mock
    private RecordExportRpc recordExportRpc;

    @Test
    public void initData() throws ParseException {
        // mock
        PowerMockito.when(recordExportRpc.queryRecordSumByBusIdAndType(Mockito.any(), Mockito.any())).thenReturn(this.queryRecordSumByBusIdAndType());
        // param
        MessageConfig messageConfig = new MessageConfig();
        SendMessageData sendMessageData = new SendMessageData();
        MessageDataMap messageDataMap = new MessageDataMap();
        //messageDataMap
        DiagInfoTransferDTO diagInfoTransferDTO = new DiagInfoTransferDTO();
        diagInfoTransferDTO.setPlatformDiagId(218822732185921L);
        diagInfoTransferDTO.setUserPin("jd_7ff3124a95ef6");
        InnerBusinessData innerBusinessDataObj = new InnerBusinessData();
        innerBusinessDataObj.setBusinessScene(278);
        diagInfoTransferDTO.setInnerBusinessDataObj(innerBusinessDataObj);
        messageDataMap.put("diagInfo", diagInfoTransferDTO);
        // invoke
        Object o = nightFastDiagCommunicationInit.initData(messageConfig, sendMessageData, messageDataMap);
        // assert
        Assert.assertNotNull(o);
        // print
        System.out.println("initData -> " + o);
    }

    private List<MeetingCallRecordSumDTO> queryRecordSumByBusIdAndType() {
        List<MeetingCallRecordSumDTO> list = new ArrayList<>();
        MeetingCallRecordSumDTO meetingCallRecordSumDTO = new MeetingCallRecordSumDTO();
        meetingCallRecordSumDTO.setMeetingStatus((byte) 2);
        meetingCallRecordSumDTO.setErrorPin("jd_7ff3124a95ef6");
        list.add(meetingCallRecordSumDTO);
        return list;
    }

}
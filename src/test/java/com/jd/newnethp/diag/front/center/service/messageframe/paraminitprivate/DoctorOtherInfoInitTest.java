package com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate;

import com.jd.nethp.data.extract.export.dto.DoctorSortScoreDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DoctorOtherInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.DoctorIndexQueryExportRpc;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorTagClientDTO;
import com.jdh.nethp.message.frame.domain.*;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorOtherInfoInitTest {

    @Mock
    private DoctorIndexQueryExportRpc mockDoctorIndexQueryExportRpc;
    @Mock
    private DoctorInfoSearchExportClientRpc mockDoctorInfoSearchExportClientRpc;
    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private AutoUmpUtil mockAutoUmpUtil;

    @InjectMocks
    private DoctorOtherInfoInit doctorOtherInfoInitUnderTest;

    //正常情况 医生好评率接单数都大于阈值
    @Test
    public void testInitData() {
        // Setup
        MessageConfig messageConfig = new MessageConfig();
        messageConfig.setInitKeyList(new HashSet<>(Arrays.asList("value")));
        messageConfig.setEvent("event");
        messageConfig.setEventType("eventType");
        messageConfig.setCheckFunction("checkFunction");
        MsgDelayConfig delay = new MsgDelayConfig();
        delay.setDelayTime(0L);
        delay.setDelayTimeRule("delayTimeRule");
        delay.setDelayTimeEl("delayTimeEl");
        messageConfig.setDelay(delay);
        SendMsgConfig sendMsgConfig = new SendMsgConfig();
        sendMsgConfig.setSendRule("sendRule");
        sendMsgConfig.setMsgType("msgType");
        sendMsgConfig.setMsgId("msgId");
        sendMsgConfig.setMsgIdRule("msgIdRule");
        sendMsgConfig.setExpireTimeRule("expireTimeRule");
        sendMsgConfig.setMsgDynamicConfig(new HashMap<>());
        messageConfig.setSendMsgConfig(Arrays.asList(sendMsgConfig));

        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("event");
        sendMessageData.setEventType("eventType");
        sendMessageData.setBusinessId("businessId");
        sendMessageData.setParam(new HashMap<>());

        MessageDataMap messageDataMap = new MessageDataMap(new HashMap<>());
        DiagInfoTransferDTO diagInfo = new DiagInfoTransferDTO();
        diagInfo.setDoctorId(311412132771L);
        messageDataMap.put("diagInfo",diagInfo);
        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_relay_card_config", ""))
                .thenReturn("{\"goodRatio\":0.9,\"orderReceiveNum\":20}");

        // Configure DoctorIndexQueryExportRpc.queryCommonDoctorIndex(...).
        DoctorSortScoreDTO doctorSortScoreDTO1 = new DoctorSortScoreDTO();
        doctorSortScoreDTO1.setDoctorId(311412132771L);
        doctorSortScoreDTO1.setScoreType(6);
        doctorSortScoreDTO1.setScore(1.0);
        doctorSortScoreDTO1.setCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        DoctorSortScoreDTO doctorSortScoreDTO2 = new DoctorSortScoreDTO();
        doctorSortScoreDTO2.setDoctorId(311412132771L);
        doctorSortScoreDTO2.setScoreType(7);
        doctorSortScoreDTO2.setScore(21.0);
        doctorSortScoreDTO2.setCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        List<DoctorSortScoreDTO> doctorSortScoreDTOS = Arrays.asList(doctorSortScoreDTO1,doctorSortScoreDTO2);
        when(mockDoctorIndexQueryExportRpc.queryCommonDoctorIndex(Mockito.any(), Mockito.any())).thenReturn(doctorSortScoreDTOS);

        // Configure DoctorInfoSearchExportClientRpc.queryDoctorInfoByDocId(...).
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = new DoctorInfoDetailClientDTO();
        HashMap<Integer, List<DoctorTagClientDTO>> map = new HashMap<>();
        DoctorTagClientDTO doctorTagClientDTO1 = new DoctorTagClientDTO();
        doctorTagClientDTO1.setDictionaryDesc("主任医师");

        DoctorTagClientDTO doctorTagClientDTO2 = new DoctorTagClientDTO();
        doctorTagClientDTO2.setDictionaryDesc("三级甲等");
        map.put(2,Arrays.asList(doctorTagClientDTO1,doctorTagClientDTO2));
        doctorInfoDetailClientDTO.setDoctorTagDTOMap(map);

        when(mockDoctorInfoSearchExportClientRpc.queryDoctorInfoByDocId(Mockito.any()))
                .thenReturn(doctorInfoDetailClientDTO);

        // Run the test
        DoctorOtherInfoDTO doctorOtherInfoDTO = (DoctorOtherInfoDTO) doctorOtherInfoInitUnderTest.initData(messageConfig, sendMessageData, messageDataMap);

        //  实际接单数/好评率大于阈值  期望显示实际值
        Assert.assertEquals(doctorOtherInfoDTO.getOrderReceiveNum(),"21");
        Assert.assertEquals(doctorOtherInfoDTO.getGoodRatio(),"1.0");

    }

    //非正常情况 医生好评率接单数并非大于阈值
    @Test
    public void testInitData2() {
        // Setup
        MessageConfig messageConfig = new MessageConfig();
        messageConfig.setInitKeyList(new HashSet<>(Arrays.asList("value")));
        messageConfig.setEvent("event");
        messageConfig.setEventType("eventType");
        messageConfig.setCheckFunction("checkFunction");
        MsgDelayConfig delay = new MsgDelayConfig();
        delay.setDelayTime(0L);
        delay.setDelayTimeRule("delayTimeRule");
        delay.setDelayTimeEl("delayTimeEl");
        messageConfig.setDelay(delay);
        SendMsgConfig sendMsgConfig = new SendMsgConfig();
        sendMsgConfig.setSendRule("sendRule");
        sendMsgConfig.setMsgType("msgType");
        sendMsgConfig.setMsgId("msgId");
        sendMsgConfig.setMsgIdRule("msgIdRule");
        sendMsgConfig.setExpireTimeRule("expireTimeRule");
        sendMsgConfig.setMsgDynamicConfig(new HashMap<>());
        messageConfig.setSendMsgConfig(Arrays.asList(sendMsgConfig));

        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("event");
        sendMessageData.setEventType("eventType");
        sendMessageData.setBusinessId("businessId");
        sendMessageData.setParam(new HashMap<>());

        MessageDataMap messageDataMap = new MessageDataMap(new HashMap<>());
        DiagInfoTransferDTO diagInfo = new DiagInfoTransferDTO();
        diagInfo.setDoctorId(311412132771L);
        messageDataMap.put("diagInfo",diagInfo);
        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "doctor_relay_card_config", ""))
                .thenReturn("{\"goodRatio\":0.9,\"orderReceiveNum\":20}");

        // Configure DoctorIndexQueryExportRpc.queryCommonDoctorIndex(...).
        DoctorSortScoreDTO doctorSortScoreDTO1 = new DoctorSortScoreDTO();
        doctorSortScoreDTO1.setDoctorId(311412132771L);
        doctorSortScoreDTO1.setScoreType(6);
        doctorSortScoreDTO1.setScore(1.0);
        doctorSortScoreDTO1.setCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        DoctorSortScoreDTO doctorSortScoreDTO2 = new DoctorSortScoreDTO();
        doctorSortScoreDTO2.setDoctorId(311412132771L);
        doctorSortScoreDTO2.setScoreType(7);
        doctorSortScoreDTO2.setScore(19.0);
        doctorSortScoreDTO2.setCreated(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());

        List<DoctorSortScoreDTO> doctorSortScoreDTOS = Arrays.asList(doctorSortScoreDTO1,doctorSortScoreDTO2);
        when(mockDoctorIndexQueryExportRpc.queryCommonDoctorIndex(Mockito.any(), Mockito.any())).thenReturn(doctorSortScoreDTOS);

        // Configure DoctorInfoSearchExportClientRpc.queryDoctorInfoByDocId(...).
        DoctorInfoDetailClientDTO doctorInfoDetailClientDTO = new DoctorInfoDetailClientDTO();
        HashMap<Integer, List<DoctorTagClientDTO>> map = new HashMap<>();
        DoctorTagClientDTO doctorTagClientDTO1 = new DoctorTagClientDTO();
        doctorTagClientDTO1.setDictionaryDesc("主任医师");

        DoctorTagClientDTO doctorTagClientDTO2 = new DoctorTagClientDTO();
        doctorTagClientDTO2.setDictionaryDesc("三级甲等");
        map.put(2,Arrays.asList(doctorTagClientDTO1,doctorTagClientDTO2));
        doctorInfoDetailClientDTO.setDoctorTagDTOMap(map);

        when(mockDoctorInfoSearchExportClientRpc.queryDoctorInfoByDocId(Mockito.any()))
                .thenReturn(doctorInfoDetailClientDTO);

        // Run the test
        DoctorOtherInfoDTO doctorOtherInfoDTO = (DoctorOtherInfoDTO) doctorOtherInfoInitUnderTest.initData(messageConfig, sendMessageData, messageDataMap);

        // 实际接单数19小于阈值  不设置所以期望null
        Assert.assertEquals(doctorOtherInfoDTO.getOrderReceiveNum(),null);


    }
}

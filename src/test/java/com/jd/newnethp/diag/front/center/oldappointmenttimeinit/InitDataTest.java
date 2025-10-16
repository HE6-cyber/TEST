package com.jd.newnethp.diag.front.center.oldappointmenttimeinit;

import com.jd.newnethp.diag.front.center.export.message.dto.NethpDiagEventParam;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate.OldAppointmentTimeInit;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.InDiagMobileExportRpc;
import com.jd.newnethp.diag.patient.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.in.diag.export.media.dto.AppointmentChangeRecordDTO;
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
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 方法
 * com.jd.newnethp.diag.front.center.service.messageframe.paraminitprivate.OldAppointmentTimeInit#initData(com.jdh.nethp.message.frame.domain.MessageConfig, com.jdh.nethp.message.frame.domain.SendMessageData, com.jdh.nethp.message.frame.domain.MessageDataMap)
 * 单测
 * @author chenweixu3
 * @date 2022/7/21 9:09 PM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class InitDataTest {

    @InjectMocks
    private OldAppointmentTimeInit oldAppointmentTimeInit;

    @Mock
    private InDiagMobileExportRpc inDiagMobileExportRpc;

    @Test
    public void initData() throws ParseException {
        // mock
        PowerMockito.when(inDiagMobileExportRpc.queryAppointTimeRecordList(Mockito.any())).thenReturn(this.queryAppointTimeRecordList());
        // param
        MessageConfig messageConfig = new MessageConfig();
        SendMessageData sendMessageData = new SendMessageData();
        //sendMessageData
        Map<String, Object> map = new HashMap<>();
        NethpDiagEventParam nethpDiagEventParam = new NethpDiagEventParam();
        nethpDiagEventParam.setPassParam("{\n" +
                "    \"oldAppointmentTime\":\"\",\n" +
                "}");
        map.put("diagEventParam", nethpDiagEventParam);
        sendMessageData.setParam(map);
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
        Object o = oldAppointmentTimeInit.initData(messageConfig, sendMessageData, messageDataMap);
        // assert
        Assert.assertNotNull(o);
        // print
        System.out.println("initData -> " + o);
    }

    private List<AppointmentChangeRecordDTO> queryAppointTimeRecordList() throws ParseException {
        String s = "yyyy-MM-dd HH:mm:ss";
        String s1 = "2022-07-27 14:10:30";
        String s2 = "2022-07-28 14:10:30";
        String s3 = "2022-07-29 14:10:30";
        List<AppointmentChangeRecordDTO> appointmentChangeRecordDTOS = new ArrayList<>();
        AppointmentChangeRecordDTO appointmentChangeRecordDTO = new AppointmentChangeRecordDTO();
        appointmentChangeRecordDTO.setCreated(new Date());
        appointmentChangeRecordDTO.setOldAppointmentTime(new SimpleDateFormat(s).parse(s2));
        AppointmentChangeRecordDTO appointmentChangeRecordDTO1 = new AppointmentChangeRecordDTO();
        appointmentChangeRecordDTO1.setOldAppointmentTime(new SimpleDateFormat(s).parse(s3));

        Date date = new SimpleDateFormat(s).parse(s1);
        appointmentChangeRecordDTO1.setCreated(date);
        appointmentChangeRecordDTOS.add(appointmentChangeRecordDTO);
        appointmentChangeRecordDTOS.add(appointmentChangeRecordDTO1);
        return appointmentChangeRecordDTOS;
    }

}
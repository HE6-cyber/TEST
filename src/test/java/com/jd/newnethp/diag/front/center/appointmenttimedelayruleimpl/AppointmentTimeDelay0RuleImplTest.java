package com.jd.newnethp.diag.front.center.appointmenttimedelayruleimpl;

import com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule.AppointmentTimeDelay0RuleImpl;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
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
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 方法
 * com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule.AppointmentTimeDelay0RuleImpl#executeRule(com.jdh.nethp.message.frame.domain.SendMessageData, com.jdh.nethp.message.frame.domain.MessageConfig)
 * 单测
 * @author guoshuai
 * @date 2022/7/21 9:08 PM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class AppointmentTimeDelay0RuleImplTest {

    @InjectMocks
    private AppointmentTimeDelay0RuleImpl appointmentTimeDelay0Rule;

    @Mock
    private OrderServiceRpc orderServiceRpc;

    @Test
    public void executeRule() throws ParseException {
        // mock
        PowerMockito.when(orderServiceRpc.getNethpDiagInfoByDiagId(Mockito.any(), Mockito.any())).thenReturn(this.getNethpDiagInfoByDiagId());
        // param
        SendMessageData sendMessageData = new SendMessageData();
        MessageConfig messageConfig = new MessageConfig();
        Map<String, Object> map = new HashMap<>();
        map.put("diagId", 218812716006562L);
        sendMessageData.setParam(map);
        // invoke
        Long aLong = appointmentTimeDelay0Rule.executeRule(sendMessageData, messageConfig);
        // assert
        Assert.assertNotNull(aLong);
        // print
        System.out.println("executeRule -> " + aLong);
    }

    private DiagInfoDTO getNethpDiagInfoByDiagId() throws ParseException {
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setPlatformDiagId(218812716006562L);
        String s = "yyyy-MM-dd HH:mm:ss";
        String s1 = "2022-09-27 23:55:00";
        Date date = new SimpleDateFormat(s).parse(s1);
        diagInfoDTO.setAppointmentTime(date);
        return diagInfoDTO;
    }


}
package com.jd.newnethp.diag.front.center.service.messageframe.sendrule;

import com.jd.medicine.base.common.util.DateUtil;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.dto.DiagInfoTransferDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jdh.nethp.doctor.base.client.dto.doctorservice.DoctorOpenServiceClientDTO;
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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ConvenientFollowUpMsgSendRuleTest{

    @InjectMocks
    private ConvenientFollowUpMsgSendRule convenientFollowUpMsgSendRule;

    @Mock
    private DuccUtil duccUtil;

    @Mock
    private DoctorSearchRpc doctorSearchRpc;

    @Test
    public void executeTest() throws InvocationTargetException, IllegalAccessException {
    }

    @Test
    public void timeCheckTest() throws InvocationTargetException, IllegalAccessException {
        // case 图文订单接诊时间是距离结束10分钟之前
        Method timeCheckMethod = PowerMockito.method(ConvenientFollowUpMsgSendRule.class, "timeCheck");
        PowerMockito.when(duccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CONVENIENT_FOLLOW_UP_SEND_TIME,"600")).thenReturn("600");
        Object invoke1 = timeCheckMethod.invoke(convenientFollowUpMsgSendRule,
                this.getDiagInfoTransferDTO(10000,1440, DateUtil.addMinutes(new Date(),-1429),null,null));
        Assert.assertEquals(invoke1,Boolean.TRUE);

        // case 图文订单接诊时间是距离结束10分钟之后
        Object invoke2 = timeCheckMethod.invoke(convenientFollowUpMsgSendRule,
                this.getDiagInfoTransferDTO(10000,1440, DateUtil.addMinutes(new Date(),-1431),null,null));
        Assert.assertEquals(invoke2,Boolean.FALSE);

        // case 视频订单没有预约时间
        Object invoke3 = timeCheckMethod.invoke(convenientFollowUpMsgSendRule,
                this.getDiagInfoTransferDTO(20000,1440, DateUtil.addMinutes(new Date(),-1429),null,null));
        Assert.assertEquals(invoke3,Boolean.FALSE);

        // case 视频订单有预约时间为现在
        Object invoke4 = timeCheckMethod.invoke(convenientFollowUpMsgSendRule,
                this.getDiagInfoTransferDTO(20000,1440, DateUtil.addMinutes(new Date(),-1429),new Date(),null));
        Assert.assertEquals(invoke4,Boolean.TRUE);

        // case 视频订单有预约时间为一天前
        Object invoke5 = timeCheckMethod.invoke(convenientFollowUpMsgSendRule,
                this.getDiagInfoTransferDTO(20000,1440, DateUtil.addMinutes(new Date(),-1429),DateUtil.addMinutes(new Date(),-1440),null));
        Assert.assertEquals(invoke5,Boolean.TRUE);

        // case 视频订单有预约时间为一天前
        Object invoke6 = timeCheckMethod.invoke(convenientFollowUpMsgSendRule,
                this.getDiagInfoTransferDTO(20000,1440, DateUtil.addMinutes(new Date(),-1431),DateUtil.addMinutes(new Date(),-1440),null));
        Assert.assertEquals(invoke6,Boolean.FALSE);

    }

    private DiagInfoTransferDTO getDiagInfoTransferDTO(Integer diagType, Integer diagLimitTimes, Date replyTime,Date appointTime,Long doctorId){
        DiagInfoTransferDTO diagInfoTransferDTO = new DiagInfoTransferDTO();
        diagInfoTransferDTO.setDiagLimitTimes(diagLimitTimes);
        diagInfoTransferDTO.setAppointmentTime(appointTime);
        diagInfoTransferDTO.setDiagnoseStartTime(replyTime);
        diagInfoTransferDTO.setDiagType(diagType);
        diagInfoTransferDTO.setDoctorId(doctorId);
        return diagInfoTransferDTO;
    }

}
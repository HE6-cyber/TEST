package com.jd.newnethp.diag.front.center.service.doctor.base.impl;

import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.DoctorInviteRpc;
import com.jd.newnethp.diag.front.center.service.doctor.base.rpc.MessageCenterExportRpc;
import com.jd.newnethp.diag.front.center.service.patient.lrj.rpc.LrjAuthRpc;
import com.jd.newnethp.diag.message.center.export.dto.msgcenter.StandardJdPushMessageDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * 测试com.jd.newnethp.diag.front.center.service.doctor.base.impl.DoctorInviteServiceImpl#sendMessage(java.lang.String, java.lang.String)
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class DoctorInviteServiceImplTest {

    @InjectMocks
    private DoctorInviteServiceImpl doctorInviteServiceImpl;

    @Mock
    private DoctorInviteRpc mockDoctorInviteRpc;
    @Mock
    private MessageCenterExportRpc mockMessageCenterExportRpc;
    @Mock
    private LrjAuthRpc mockLrjAuthRpc;

    @Test
    public void testSendMessage() {
        // Setup
        when(mockLrjAuthRpc.getPinByMobile("doctorPhone")).thenReturn("pinStr");
        when(mockDoctorInviteRpc.representInviteDoctorStatus("inviteCode", "pinStr")).thenReturn(true);
        when(mockMessageCenterExportRpc.sendJdPushMessage(any(StandardJdPushMessageDTO.class))).thenReturn(true);
        when(mockDoctorInviteRpc.inviteDoctorSuccess("inviteCode", "pinStr")).thenReturn(true);

        // Run the test
        final Boolean result = doctorInviteServiceImpl.sendMessage("doctorPhone", "inviteCode");

        // Verify the results
        assertFalse(result);
    }

}
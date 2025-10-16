package com.jd.newnethp.diag.front.center.service.message.impl;

import com.alibaba.fastjson.JSONObject;
import com.jd.jdh.doctor.message.export.param.TemplateMessageParam;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.nethp.rx.doctor.export.param.QuerySaveRxParam;
import com.jd.newnethp.diag.front.center.common.constants.RedisConstant;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.patient.agreeproto.rpc.PatientUserOperateMarkServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctormessage.DoctorCommonMessageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.order.DiagDetailInfoRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class MessageServiceImplTest {

    @Mock
    private RedisLock redisLock;
    @Mock
    private DiagDetailInfoRpc diagDetailInfoRpc;
    @Mock
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;
    @Mock
    private MessageFrameUtil messageFrameUtil;
    @Mock
    private PatientUserOperateMarkServiceRpc patientUserOperateMarkServiceRpc;
    @Mock
    private DoctorCommonMessageExportRpc doctorCommonMessageExportRpc;

    @InjectMocks
    private MessageServiceImpl messageServiceImpl;

    @Test
    public void testSendUrgeDocRxMessage_success() {
        // Setup
        String redisLockKey = String.format(RedisConstant.SEND_URGE_DOC_RX_MESSAGE_LOCK_KEY, "userPin");
        String requestId = UUID.randomUUID().toString();
        PowerMockito.when(redisLock.tryLock(redisLockKey, requestId, 10, TimeUnit.SECONDS)).thenReturn(true);
        PowerMockito.when(diagDetailInfoRpc.queryDiagInfoByDiagId("userPin", 0L)).thenReturn(getDiagInfo());
        PowerMockito.when(rxCenterDoctorExportServiceRpc.querySaveRxInfoByDiagId(any(QuerySaveRxParam.class))).thenReturn(false);
        PowerMockito.when(messageFrameUtil.sendMessageByEvent(any(SendMessageData.class))).thenReturn(new HashMap<>());
        PowerMockito.when(patientUserOperateMarkServiceRpc.isRead(any(UserOperateMarkDTO.class))).thenReturn(false);
        PowerMockito.when(doctorCommonMessageExportRpc.sendTemplateMessage(any(TemplateMessageParam.class))).thenReturn(true);
        PowerMockito.when(redisLock.unLock(redisLockKey, requestId)).thenReturn(0);

        final Boolean result = messageServiceImpl.sendUrgeDocRxMessage(0L, "userPin");

        // Verify the results
        assertNotNull(result);
        System.out.println(result);
    }

    @Test
    public void testSendUrgeDocRxMessage_FAILD() {
        // Setup
        String redisLockKey = String.format(RedisConstant.SEND_URGE_DOC_RX_MESSAGE_LOCK_KEY, "userPin");
        String requestId = UUID.randomUUID().toString();
        PowerMockito.when(redisLock.tryLock(redisLockKey, requestId, 10, TimeUnit.SECONDS)).thenReturn(true);
        PowerMockito.when(diagDetailInfoRpc.queryDiagInfoByDiagId("userPin", 0L)).thenReturn(getDiagInfo());
        PowerMockito.when(rxCenterDoctorExportServiceRpc.querySaveRxInfoByDiagId(any(QuerySaveRxParam.class))).thenReturn(false);
        PowerMockito.when(messageFrameUtil.sendMessageByEvent(any(SendMessageData.class))).thenReturn(new HashMap<>());
        PowerMockito.when(patientUserOperateMarkServiceRpc.isRead(any(UserOperateMarkDTO.class))).thenReturn(false);
        PowerMockito.when(doctorCommonMessageExportRpc.sendTemplateMessage(any(TemplateMessageParam.class))).thenReturn(false);
        PowerMockito.when(redisLock.unLock(redisLockKey, requestId)).thenReturn(0);

        final Boolean result = messageServiceImpl.sendUrgeDocRxMessage(0L, "userPin");

        // Verify the results
        assertNotNull(result);
        System.out.println(result);
    }

    private com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO getDiagInfo() {
        final com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO diagInfoDTO = new com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO();
        diagInfoDTO.setId(0L);
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setOrderId(0L);
        diagInfoDTO.setParentDiagid(0L);
        diagInfoDTO.setSubsystemDiagSource(0);
        diagInfoDTO.setSubsystemDiagId("subsystemDiagId");
        diagInfoDTO.setUserPin("userPin");
        diagInfoDTO.setUserPhone("userPhone");
        diagInfoDTO.setPatientId(0L);
        diagInfoDTO.setPatientName("patientName");
        diagInfoDTO.setDoctorPin("doctorPin");
        diagInfoDTO.setReceptionDoctorPin("receptionDoctorPin");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("1",1);
        diagInfoDTO.setInnerBusinessData(JsonUtil.toJSONString(jsonObject));
        diagInfoDTO.setSid("sid");
        diagInfoDTO.setGid("gid");
        return diagInfoDTO;
    }

}
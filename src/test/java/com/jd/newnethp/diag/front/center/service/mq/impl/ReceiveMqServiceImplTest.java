package com.jd.newnethp.diag.front.center.service.mq.impl;

import com.alibaba.fastjson.TypeReference;
import com.jd.fastjson.JSON;
import com.jd.health.management.platform.employee.export.dto.UserServiceInfoDTO;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.param.SelectSubsequentVisitDataParam;
import com.jd.newnethp.diag.front.center.export.message.dto.*;
import com.jd.newnethp.diag.front.center.export.mq.dto.ReplyDiagSessionDTO;
import com.jd.newnethp.diag.front.center.service.message.MessageService;
import com.jd.newnethp.diag.front.center.service.message.NethpDiagInfoExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DiagEventConversionUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.util.MedicineOpLogUtil;
import com.jd.newnethp.diag.front.center.service.mq.CouponByActivityService;
import com.jd.newnethp.diag.front.center.service.order.cache.DiagOrderCacheManager;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorInfoSearchExportClientRpc;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.hall.PatientHallHandler;
import com.jd.newnethp.diag.front.center.service.patient.healthmanagement.OrderFulfilApiServiceRpc;
import com.jd.newnethp.diag.front.center.service.patient.limiting.TokenLimitingManager;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.immeeting.ImMeetingServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.message.SessionMemberTenantExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientAuthorizeInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoCommandExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.RightsPackageExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserMessageStorage;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.tenantcommon.TenantCommon;
import com.jd.newnethp.diag.front.center.service.wechatmsg.MiniProgramMsgService;
import com.jd.newnethp.diag.patient.center.export.core.service.basediag.NethpDiagUpdateStatusExportService;
import com.jd.newnethp.diag.review.autoump.util.AutoUmpUtil;
import com.jd.newnethp.diag.review.center.export.dto.UserMessageStorageDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagDetailDTO;
import com.jd.newnethp.diag.patient.center.export.core.dto.DiagInfoDTO ;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jdh.nethp.message.frame.domain.MessageSendResultData;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.trade.person.biz.sdk.dto.im.UserInfo;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;

import java.util.*;

import static org.mockito.Mockito.*;

/**
 * 请填写类的描述
 *
 * @author chailin6
 * @date 2023-05-19 10:08
 */
public class ReceiveMqServiceImplTest {
    @Mock
    Logger logger;
    @Mock
    DuccUtil duccUtil;
    @Mock
    JimRedisService jimRedisService;
    @Mock
    MessageFrameUtil messageFrameUtil;
    @Mock
    MessageService messageService;
    @Mock
    DiagOrderCacheManager diagOrderCacheManager;
    @Mock
    NethpDiagUpdateStatusExportService nethpDiagUpdateStatusExportService;
    @Mock
    OrderServiceRpc orderServiceRpc;
    @Mock
    MiniProgramMsgService miniProgramMsgService;
    @Mock
    OrderFulfilApiServiceRpc orderFulfilApiServiceRpc;
    @Mock
    UserMessageStorage userMessageStorage;
    @Mock
    TenantCommon tenantCommon;
    @Mock
    MedicineOpLogUtil medicineOpLogUtil;
    @Mock
    DiagEventConversionUtil diagEventConversionUtil;
    @Mock
    PatientHallHandler patientHallHandler;
    @Mock
    CouponByActivityService couponByActivityService;
    @Mock
    UserOperateMarkExportRpc userOperateMarkExportRpc;
    @Mock
    TokenLimitingManager tokenLimitingManager;
    @Mock
    PatientDiagRecordInfoCommandExportServiceRpc patientDiagRecordInfoCommandExportServiceRpc;
    @Mock
    PatientAuthorizeInfoQueryExportServiceRpc patientAuthorizeInfoQueryExportServiceRpc;
    @Mock
    DoctorSearchRpc doctorSearchRpc;
    @Mock
    DiagInfoQueryExportRpc diagInfoQueryExportRpc;
    @Mock
    DoctorInfoSearchExportClientRpc doctorInfoSearchExportClientRpc;
    @Mock
    PatientDiagRecordInfoQueryExportServiceRpc patientDiagRecordInfoQueryExportServiceRpc;
    @Mock
    AutoUmpUtil autoUmpUtil;
    @Mock
    ImMeetingServiceRpc imMeetingServiceRpc;
    @Mock
    RightsPackageExportRpc rightsPackageExportRpc;
    @InjectMocks
    ReceiveMqServiceImpl receiveMqServiceImpl;
    @Mock
    NethpDiagInfoExportServiceRpc nethpDiagInfoExportServiceRpc;
    @Mock
    SessionMemberTenantExportRpc sessionMemberTenantExportRpc;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testNethpDiagStatusChangeEvent() throws Exception {
        when(duccUtil.getStringConfig(any(), anyString(), anyVararg())).thenReturn("getStringConfigResponse");
        when(duccUtil.hasUccConfigByValue(any(), anyString(), anyString())).thenReturn(Boolean.TRUE);
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});
        when(messageService.sendDoctorDongDongDefaultMsg(any())).thenReturn(Boolean.TRUE);
        when(diagOrderCacheManager.cacheOrderByBusinessScene(any(), anyInt())).thenReturn(Boolean.TRUE);
        when(diagOrderCacheManager.removeCacheOrderByBusinessScene(any(), anyString(), anyInt())).thenReturn(Boolean.TRUE);
        when(orderServiceRpc.getNethpDiagDetailByDiagId(anyLong(), anyString())).thenReturn(null);
        when(userMessageStorage.getListUserMessage(any())).thenReturn(Arrays.<UserMessageStorageDTO>asList(null));
        when(userMessageStorage.updateUserMessage(any())).thenReturn(Boolean.TRUE);
        when(patientHallHandler.handlerOrderCancel(any())).thenReturn(true);
        when(patientHallHandler.handlerOrderFinish(any())).thenReturn(true);
        when(patientHallHandler.cacheUserOrderScore(any())).thenReturn(true);
        when(couponByActivityService.sendCouponByActivityType(any())).thenReturn(Boolean.TRUE);
        when(userOperateMarkExportRpc.markRead(any())).thenReturn(Boolean.TRUE);
        when(userOperateMarkExportRpc.operateDetail(any())).thenReturn(null);
        when(rightsPackageExportRpc.delAppointFollowUpPackage(any())).thenReturn(Boolean.TRUE);

        Boolean result = receiveMqServiceImpl.nethpDiagStatusChangeEvent(new NethpDiagEventParam());
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testNethpDiagStatusChangeEventForMsg() throws Exception {
        when(duccUtil.hasUccConfigByValue(any(), anyString(), anyString())).thenReturn(Boolean.TRUE);
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});
        when(tenantCommon.enablePublicPrivateTenant()).thenReturn(Boolean.TRUE);
        when(diagEventConversionUtil.diagEventConversion(any(), any())).thenReturn("diagEventConversionResponse");

        Boolean result = receiveMqServiceImpl.nethpDiagStatusChangeEventForMsg(new NethpDiagEventParam());
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testDiagnoseEnd() throws Exception {
        when(orderServiceRpc.diagnoseEnd(any(), any())).thenReturn(Boolean.TRUE);

        Boolean result = receiveMqServiceImpl.diagnoseEnd(new DiagEndParam());
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testMiniProgramMsgProcessor() throws Exception {
        when(miniProgramMsgService.miniProgramMsgProcessor(any())).thenReturn(Boolean.TRUE);

        Boolean result = receiveMqServiceImpl.miniProgramMsgProcessor(null);
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testFulfilFinishEventProcessor() throws Exception {
        when(duccUtil.getBooleanConfig(any(), anyString(), anyVararg())).thenReturn(Boolean.TRUE);
        when(duccUtil.getStringConfig(any(), anyString(), anyVararg())).thenReturn("getStringConfigResponse");
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});
        when(orderServiceRpc.getNethpDiagInfoByOrderId(anyLong(), anyString())).thenReturn(null);
        when(orderFulfilApiServiceRpc.queryServiceListByOrder(anyString(), anyLong())).thenReturn(Arrays.<UserServiceInfoDTO>asList(null));

        Boolean result = receiveMqServiceImpl.fulfilFinishEventProcessor(null);
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testNethpReviewTopicForMsg() throws Exception {
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});

        Boolean result = receiveMqServiceImpl.nethpReviewTopicForMsg(new ReviewCallParam());
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testRemoveToken() throws Exception {
        receiveMqServiceImpl.removeToken(new NethpDiagEventParam());
    }

    @Test
    public void testButtonSynOperate() throws Exception {
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});

        Boolean result = receiveMqServiceImpl.buttonSynOperate(null);
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testOfflineMedicalStatus() throws Exception {
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});

        Boolean result = receiveMqServiceImpl.offlineMedicalStatus(null);
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testOfficialAccountChangeToSubscription() throws Exception {
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});

        Boolean result = receiveMqServiceImpl.officialAccountChangeToSubscription(null);
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testSubsequentVisitDataStatus() throws Exception {
        when(duccUtil.getBooleanConfig(any(), any(), any())).thenReturn(true);
        when(orderServiceRpc.getNethpDiagDetailByDiagId(any(), any())).thenReturn(getNethpDiagDetailByDiagId());
        when(sessionMemberTenantExportRpc.queryGroupMembers(any())).thenReturn(queryGroupMembers());
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{put("String", null);}});
        SubsequentVisitDataStatusEvent subsequentVisitDataStatusEvent = new SubsequentVisitDataStatusEvent();
        subsequentVisitDataStatusEvent.setDiagId(1L);
        subsequentVisitDataStatusEvent.setEventType(1);
        subsequentVisitDataStatusEvent.setUserPin("123");
        boolean result = receiveMqServiceImpl.subsequentVisitDataStatus(subsequentVisitDataStatusEvent);
        Assert.assertEquals(true, result);
    }

    private DiagDetailDTO getNethpDiagDetailByDiagId() {
        String s = "{\"diagInfoDTO\":{\"businessData\":\"{\\\"businessScene\\\":\\\"120\\\",\\\"graySign\\\":\\\"3\\\"}\",\"gid\":123,\"userPin\":\"123\"}}";
        return JsonUtil.parseObject(s, new TypeReference<DiagDetailDTO>(){});
    }

    private List<UserInfo> queryGroupMembers() {
        String s = "[{\"pin\":\"1\",\"bizRole\":\"3\",\"valid\":0},{\"pin\":\"2\",\"bizRole\":\"3\",\"valid\":0},{\"pin\":\"3\",\"bizRole\":\"3\",\"valid\":0}]";
        return JsonUtil.parseObject(s, new TypeReference<List<UserInfo>>(){});
    }

    @Test
    public void testSelectSubsequentVisitData() throws Exception {
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});

        Boolean result = receiveMqServiceImpl.selectSubsequentVisitData(new SelectSubsequentVisitDataParam());
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testDiagSynRecords() throws Exception {
        when(patientDiagRecordInfoCommandExportServiceRpc.addOrUpdatePatientDiagRecord(any())).thenReturn(Arrays.<PatientDiagRecordInfoDTO>asList(null));
        when(patientAuthorizeInfoQueryExportServiceRpc.addAuthorizeRelationInfo(any())).thenReturn(Boolean.TRUE);
        when(doctorSearchRpc.queryDoctorBaseInfoByDocId(any(), any())).thenReturn(null);
        when(diagInfoQueryExportRpc.getDiagInfoByDiagIdAndUserPin(anyLong(), anyString())).thenReturn(null);
        when(doctorInfoSearchExportClientRpc.queryDoctorBaseInfo(any())).thenReturn(null);
        when(patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfo(any())).thenReturn(Arrays.<PatientDiagRecordInfoDTO>asList(null));

        Boolean result = receiveMqServiceImpl.diagSynRecords(null);
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testDiagOutTimeRelyEvent() throws Exception {
        when(duccUtil.getStringConfig(any(), anyString(), anyVararg())).thenReturn("getStringConfigResponse");
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});
        when(orderServiceRpc.getNethpDiagDetailByDiagId(anyLong(), anyString())).thenReturn(null);

        Boolean result = receiveMqServiceImpl.diagOutTimeRelyEvent(new ContentChangeMsgParam());
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testReplyDiagSessionSendMsg() throws Exception {
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});

        Boolean result = receiveMqServiceImpl.replyDiagSessionSendMsg(new ReplyDiagSessionDTO());
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testRxReviewSubLayerEventSendMsg() throws Exception {
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});

        Boolean result = receiveMqServiceImpl.rxReviewSubLayerEventSendMsg("text");
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testDealHopenMeetingMsg() throws Exception {
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});
        when(imMeetingServiceRpc.queryInMeeting(anyLong())).thenReturn(null);
        when(imMeetingServiceRpc.endMeeting(anyLong())).thenReturn(Boolean.TRUE);

        Boolean result = receiveMqServiceImpl.dealHopenMeetingMsg("text");
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testDealSendPsyCaseRecordSendMsg() throws Exception {
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(new HashMap<String, MessageSendResultData>() {{
            put("String", null);
        }});
        when(orderServiceRpc.getNethpDiagDetailByDiagId(anyLong(), anyString())).thenReturn(null);

        Boolean result = receiveMqServiceImpl.dealSendPsyCaseRecordSendMsg(new PsyCaseRecord());
        Assert.assertEquals(Boolean.TRUE, result);
    }

    @Test
    public void testRightExpireEvent(){
        when(messageFrameUtil.sendMessageByEvent(any())).thenReturn(null);
        RightInfoParam rightInfoParam = new RightInfoParam();
        rightInfoParam.setRightProvider(10);
        rightInfoParam.setMessageType(56);
        rightInfoParam.setPackageId(11111L);
        rightInfoParam.setUserPin("pin");
        ServicePackageParam servicePackageParam = new ServicePackageParam();
        servicePackageParam.setServicePackageName("test package");
        servicePackageParam.setServiceEnd(new Date());
        servicePackageParam.setStatus(1);
        rightInfoParam.setEmployeeServicePackageRecordMqBO(servicePackageParam);
        Boolean result = receiveMqServiceImpl.rightExpireEvent(rightInfoParam);
        System.out.println("param:"+ JSON.toJSONString(rightInfoParam) + " result :" + result);
        Assert.assertEquals(Boolean.TRUE, result);
    }
    @Test
    public void testDealSendPsyCaseRecordSendMsg_withValidPsyCaseRecord_shouldReturnTrue() {
        // Arrange
        PsyCaseRecord psyCaseRecord = new PsyCaseRecord();
        psyCaseRecord.setRecordType(1);
        psyCaseRecord.setPsyCaseRecordId(1L);
        psyCaseRecord.setDiagId(2L);
        psyCaseRecord.setPatientName("John Doe");

        DiagDetailDTO diagDetailDTO = new DiagDetailDTO();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setUserPin("user1");
        diagInfoDTO.setDoctorName("Dr. Smith");
        diagDetailDTO.setDiagInfoDTO(diagInfoDTO);

        SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("PSY");
        sendMessageData.setEventType("SEND_PSY_CASE_RECORD");
        sendMessageData.setParam(null);

        Map<String, MessageSendResultData> sendResult = new HashMap<>();
        sendResult.put("test", new MessageSendResultData());

        when(orderServiceRpc.getNethpDiagDetailByDiagId(eq(2L), isNull())).thenReturn(diagDetailDTO);
        when(messageFrameUtil.sendMessageByEvent(any(SendMessageData.class))).thenReturn(sendResult);

        // 正常
        Boolean result = receiveMqServiceImpl.dealSendPsyCaseRecordSendMsg(psyCaseRecord);
        Assert.assertEquals(Boolean.TRUE, result);

        // 参数异常
        psyCaseRecord.setRecordType(null);
        result = receiveMqServiceImpl.dealSendPsyCaseRecordSendMsg(psyCaseRecord);
        Assert.assertEquals(Boolean.TRUE, result);

        // 查询问诊单为空
        psyCaseRecord.setRecordType(1);
        when(orderServiceRpc.getNethpDiagDetailByDiagId(eq(2L), isNull())).thenReturn(null);
        result = receiveMqServiceImpl.dealSendPsyCaseRecordSendMsg(psyCaseRecord);
        Assert.assertEquals(Boolean.TRUE, result);

        // 发消息异常
        when(orderServiceRpc.getNethpDiagDetailByDiagId(eq(2L), isNull())).thenReturn(diagDetailDTO);
        when(messageFrameUtil.sendMessageByEvent(any(SendMessageData.class))).thenThrow(new RuntimeException("no"));
        result = receiveMqServiceImpl.dealSendPsyCaseRecordSendMsg(psyCaseRecord);
        Assert.assertEquals(Boolean.FALSE, result);
    }
}

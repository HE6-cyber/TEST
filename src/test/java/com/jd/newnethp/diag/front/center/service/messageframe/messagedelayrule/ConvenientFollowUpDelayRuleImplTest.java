package com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule;

import com.jd.medicine.b2c.base.export.domain.NhpClientInfo;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.export.triage.dto.AssignControlDetailQueryResDTO;
import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.order.rpc.OrderServiceRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.trade.center.export.core.param.DiagQueryParam;
import com.jdh.nethp.message.frame.domain.MessageConfig;
import com.jdh.nethp.message.frame.domain.MsgDelayConfig;
import com.jdh.nethp.message.frame.domain.SendMessageData;
import com.jdh.nethp.message.frame.domain.SendMsgConfig;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ConvenientFollowUpDelayRuleImplTest {

    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private OrderServiceRpc mockOrderServiceRpc;

    @InjectMocks
    private ConvenientFollowUpDelayRuleImpl convenientFollowUpDelayRuleImplUnderTest;

    /**
     * 【注】设计文档：https://joyspace.jd.com/page/JwcyHFk2HXpOVcb8xGab
     *  sendHours:[8,9,13,14,15,20,21]
     *  订单接诊时间+10天后的小时数h，是否在上面数组中，不在的话，向后延时到数组里面的大于h的最小值
     */
    @Test
    public void testExecuteRule() {
        // Setup
        final SendMessageData sendMessageData = new SendMessageData();
        sendMessageData.setEvent("event");
        sendMessageData.setEventType("eventType");
        sendMessageData.setBusinessId("businessId");
        sendMessageData.setParam(new HashMap<>());

        final MessageConfig messageConfig = new MessageConfig();
        messageConfig.setInitKeyList(new HashSet<>(Arrays.asList("value")));
        messageConfig.setEvent("event");
        messageConfig.setEventType("eventType");
        messageConfig.setCheckFunction("checkFunction");
        final MsgDelayConfig delay = new MsgDelayConfig();
        delay.setDelayTime(0L);
        delay.setDelayTimeRule("delayTimeRule");
        delay.setDelayTimeEl("delayTimeEl");
        messageConfig.setDelay(delay);
        final SendMsgConfig sendMsgConfig = new SendMsgConfig();
        sendMsgConfig.setSendRule("sendRule");
        sendMsgConfig.setMsgType("msgType");
        sendMsgConfig.setMsgId("msgId");
        sendMsgConfig.setMsgIdRule("msgIdRule");
        sendMsgConfig.setExpireTimeRule("expireTimeRule");
        sendMsgConfig.setMsgDynamicConfig(new HashMap<>());
        messageConfig.setSendMsgConfig(Arrays.asList(sendMsgConfig));
        InnerBusinessData innerBusinessDataInfo = new InnerBusinessData();

        when(mockOrderServiceRpc.getNethpDiagInfoByDiagId(any(NhpClientInfo.class), any(DiagQueryParam.class))).thenReturn(this.getNethpDiagInfoByDiagId());
        when(mockDuccUtil.hasUccConfigByValue(Mockito.any(), Mockito.anyString(), Mockito.anyString())).thenReturn(true);
        when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, DuccConstant.CONVENIENT_FOLLOW_UP_SEND_SMS_HOURS, "")).thenReturn("{\n" +
                "\t\"sendHours\":[8,9,13,14,15,20,21],\n" +
                "\t\"delayHours\":240\n" +
                "}");

        // Run the test
        final Long result = convenientFollowUpDelayRuleImplUnderTest.executeRule(sendMessageData, messageConfig);

        // Verify the results
        System.out.println("delaySecond = " + result);
        System.out.println("realSendTime = " + new Date(1660719388000L + result * 1000L));
    }

    private com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO getNethpDiagInfoByDiagId() {
        String s = "{\n" +
                "    \"businessData\":\"{\\\"relateDiagId\\\":\\\"\\\",\\\"userExperienceQuickDiag\\\":true,\\\"rsTraceId\\\":\\\"\\\"}\",\n" +
                "    \"businessIdentification\":\"0000000000\",\n" +
                "    \"businessStatus\":0,\n" +
                "    \"businessType\":0,\n" +
                "    \"cancelCode\":0,\n" +
                "    \"cancelStatus\":0,\n" +
                "    \"channel\":2,\n" +
                "    \"created\":1660719375000,\n" +
                "    \"diagLimitTimes\":2880,\n" +
                "    \"diagType\":10000,\n" +
                "    \"diagnoseStartTime\":1660719388000,\n" +
                "    \"diagnoseStatus\":2,\n" +
                "    \"diseaseDesc\":\"感冒了啊啊 啊啊啊啊 啊啊\",\n" +
                "    \"doctorId\":280211423326,\n" +
                "    \"doctorName\":\"测试wanglixin29-2\",\n" +
                "    \"doctorPin\":\"jd_ubCdlIjgAEAL\",\n" +
                "    \"evaluated\":false,\n" +
                "    \"evaluatedInteger\":0,\n" +
                "    \"firstDepartmentCode\":69,\n" +
                "    \"firstDepartmentName\":\"精神心理科\",\n" +
                "    \"hasRx\":false,\n" +
                "    \"hasRxInteger\":0,\n" +
                "    \"hospitalCode\":15110079629,\n" +
                "    \"hospitalName\":\"首都医科大学附属北京同仁医院\",\n" +
                "    \"id\":205575445,\n" +
                "    \"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessScene\\\":67,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1000840}],\\\"doctorPartnerData\\\":{},\\\"initialLimitTimes\\\":2880,\\\"isTrade\\\":12,\\\"patientInitials\\\":\\\"S\\\",\\\"patientPinyin\\\":\\\"SZ\\\",\\\"payTimeOut\\\":86400,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9348233,\\\"realDoctorName\\\":\\\"测试wanglixin29-2\\\",\\\"receptionPin\\\":\\\"jd_ubCdlIjgAEAL\\\",\\\"sid\\\":\\\"dyf2-c4bdfe7a74cb7ab064fc71c27642bd81\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\n" +
                "    \"innerBusinessDataInfo\":{\n" +
                "        \"autoReferral\":1,\n" +
                "        \"businessScene\":67,\n" +
                "        \"customerTags\":[\n" +
                "            24\n" +
                "        ],\n" +
                "        \"doctorAffiliationList\":[\n" +
                "            {\n" +
                "                \"affiliationName\":\"京东互医\",\n" +
                "                \"affiliation\":3,\n" +
                "                \"id\":1000840\n" +
                "            }\n" +
                "        ],\n" +
                "        \"doctorPartnerData\":{\n" +
                "\n" +
                "        },\n" +
                "        \"initialLimitTimes\":2880,\n" +
                "        \"isTrade\":12,\n" +
                "        \"patientInitials\":\"S\",\n" +
                "        \"patientPinyin\":\"SZ\",\n" +
                "        \"payTimeOut\":86400,\n" +
                "        \"persistenceType\":\"1\",\n" +
                "        \"productId\":9348233,\n" +
                "        \"realDoctorName\":\"测试wanglixin29-2\",\n" +
                "        \"receptionPin\":\"jd_ubCdlIjgAEAL\",\n" +
                "        \"sid\":\"dyf2-c4bdfe7a74cb7ab064fc71c27642bd81\",\n" +
                "        \"sidStyle\":2,\n" +
                "        \"submitOrgId\":\"0\"\n" +
                "    },\n" +
                "    \"modified\":1660719388000,\n" +
                "    \"needRx\":false,\n" +
                "    \"needRxInteger\":0,\n" +
                "    \"operator\":false,\n" +
                "    \"orderDueSum\":0,\n" +
                "    \"orderId\":246526476378,\n" +
                "    \"orderSettlePrice\":0,\n" +
                "    \"orderSum\":0,\n" +
                "    \"orderTime\":1660719375000,\n" +
                "    \"orderType\":135,\n" +
                "    \"patientAgeString\":\"32岁\",\n" +
                "    \"patientBirthday\":636739200000,\n" +
                "    \"patientId\":59969601276929,\n" +
                "    \"patientName\":\"首诊\",\n" +
                "    \"patientPhone\":\"19000001111\",\n" +
                "    \"patientSex\":1,\n" +
                "    \"payStatus\":82,\n" +
                "    \"payTime\":1660719375000,\n" +
                "    \"payType\":4,\n" +
                "    \"paymentTimeoutCountdown\":86386,\n" +
                "    \"platformDiagId\":219033196605082,\n" +
                "    \"receptionDoctorId\":280211423326,\n" +
                "    \"receptionDoctorName\":\"测试wanglixin29-2\",\n" +
                "    \"receptionDoctorPin\":\"jd_ubCdlIjgAEAL\",\n" +
                "    \"receptionFirstDepartmentCode\":69,\n" +
                "    \"receptionFirstDepartmentName\":\"精神心理科\",\n" +
                "    \"receptionHospitalCode\":15110079629,\n" +
                "    \"receptionHospitalName\":\"首都医科大学附属北京同仁医院\",\n" +
                "    \"receptionSecondDepartmentCode\":7300088,\n" +
                "    \"receptionSecondDepartmentName\":\"临床心理科\",\n" +
                "    \"receptionSkuId\":9687809,\n" +
                "    \"rxStatus\":0,\n" +
                "    \"secondDepartmentCode\":7300088,\n" +
                "    \"secondDepartmentName\":\"临床心理科\",\n" +
                "    \"serviceType\":1,\n" +
                "    \"sid\":\"dyf2-c4bdfe7a74cb7ab064fc71c27642bd81\",\n" +
                "    \"skuId\":9348233,\n" +
                "    \"status\":1,\n" +
                "    \"subsystemDiagSource\":1,\n" +
                "    \"tenantType\":\"JD8888\",\n" +
                "    \"topicType\":2,\n" +
                "    \"userPin\":\"hyxinren175\",\n" +
                "    \"venderId\":8888,\n" +
                "    \"version\":4\n" +
                "}";
        return JsonUtil.parseObject(s, com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO.class);
    }

}
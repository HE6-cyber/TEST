package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.messagedelayrule.AddNumRemindDelayRuleImpl;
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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * addNumRemindDelayRule单测
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class AddNumRemindDelayRuleTest {

    @InjectMocks
    private AddNumRemindDelayRuleImpl addNumRemindDelayRuleImpl;
    @Mock
    private OrderServiceRpc orderServiceRpc;

    @Test
    public void executeRule(){
        PowerMockito.when(orderServiceRpc.getNethpDiagInfoByDiagId(Mockito.any(),Mockito.any())).thenReturn(this.getNethpDiagInfoByDiagId());

        SendMessageData sendMessageData = new SendMessageData();
        Map<String, Object> map = new HashMap<>();
        map.put("diagId", 111L);
        sendMessageData.setParam(map);
        Long aLong = addNumRemindDelayRuleImpl.executeRule(sendMessageData, new MessageConfig());

        System.out.println("delayTime=" + aLong);
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println("delayTime=" + simpleDateFormat.format(new Date(System.currentTimeMillis() + aLong*1000L)));
        Assert.assertNotNull(aLong);
    }

    public DiagInfoDTO getNethpDiagInfoByDiagId(){
        String diagStr = "{\n" +
                "            \"actionDesc\":\"接单\",\n" +
                "            \"appointmentTime\":1677145750000,\n" +
                "            \"appointmentTimeStr\":\"02-18 08:30\",\n" +
                "            \"baseAmPm\":\"上午\",\n" +
                "            \"baseCardHintContent\":\"互联网医院将保证您的隐私安全，请放心与医生问诊。\",\n" +
                "            \"baseDiagTypeDesc\":\"\",\n" +
                "            \"baseResetDoctorPin\":\"jd_qSGsSZSbAkaU\",\n" +
                "            \"baseSid\":\"dyf2-c2e331d4808e8748b186068d50af7141\",\n" +
                "            \"baseUserPhone\":\"13255587155\",\n" +
                "            \"businessData\":\"{\\\"timeEnd\\\":1676692800000,\\\"treatmentLocation\\\":\\\"临床心理科二病区\\\",\\\"timeStart\\\":1676680200000,\\\"phoneCountryCode\\\":\\\"86\\\",\\\"hospitalId\\\":15010080423,\\\"segment\\\":1,\\\"scheduleDay\\\":1676649600000,\\\"registerType\\\":1,\\\"hospitalName\\\":\\\"淄博市精神卫生中心\\\",\\\"scheduleId\\\":3817278407684}\",\n" +
                "            \"businessGraySign\":\"null\",\n" +
                "            \"businessType\":19,\n" +
                "            \"cancelCode\":11,\n" +
                "            \"cancelReason\":\"用户申请退款，已操作退款\",\n" +
                "            \"cancelReasonCode\":40,\n" +
                "            \"cancelStatus\":42,\n" +
                "            \"channel\":2,\n" +
                "            \"customerJsonData\":\"{\\\"cardHospitalIcon\\\":\\\"https://img12.360buyimg.com/imagetools/jfs/t1/141702/15/19526/3078/5fe1b3baE169478c4/5f8fa5754f42b720.png\\\"}\",\n" +
                "            \"diagTitle\":\"咨询\",\n" +
                "            \"diagType\":40019,\n" +
                "            \"diagnoseStartTime\":1676612604000,\n" +
                "            \"diagnoseStatus\":2,\n" +
                "            \"diseaseDesc\":\"幻听，妄想，有精神病史\",\n" +
                "            \"diseasePic\":\"\",\n" +
                "            \"doctorId\":273411278887,\n" +
                "            \"doctorName\":\"贾春廷\",\n" +
                "            \"doctorPin\":\"jd_qSGsSZSbAkaU\",\n" +
                "            \"evaluated\":false,\n" +
                "            \"eventTime\":1676612604000,\n" +
                "            \"eventType\":\"DIAG_REPLY\",\n" +
                "            \"firstDepartmentName\":\"精神心理科\",\n" +
                "            \"hospitalName\":\"淄博市精神卫生中心\",\n" +
                "            \"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessScene\\\":71,\\\"customerTags\\\":[],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1000223},{\\\"affiliationName\\\":\\\"名医汇\\\",\\\"affiliation\\\":28,\\\"id\\\":1014872},{\\\"affiliationName\\\":\\\"百度\\\",\\\"affiliation\\\":4,\\\"id\\\":1026896},{\\\"affiliation\\\":40,\\\"id\\\":1080642},{\\\"affiliation\\\":70,\\\"id\\\":1106570},{\\\"affiliation\\\":64,\\\"id\\\":1117996},{\\\"affiliation\\\":434,\\\"id\\\":1326813},{\\\"affiliation\\\":436,\\\"id\\\":1364177}],\\\"doctorPartnerData\\\":{},\\\"isTrade\\\":2,\\\"patientInitials\\\":\\\"Z\\\",\\\"patientPinyin\\\":\\\"ZSH\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9444788,\\\"realDoctorName\\\":\\\"贾春廷\\\",\\\"receptionPin\\\":\\\"jd_qSGsSZSbAkaU\\\",\\\"sid\\\":\\\"dyf2-c2e331d4808e8748b186068d50af7141\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\n" +
                "            \"innerBusinessDataObj\":{\n" +
                "                \"businessScene\":71,\n" +
                "                \"customerTags\":[\n" +
                "\n" +
                "                ],\n" +
                "                \"doctorAffiliationList\":[\n" +
                "                    {\n" +
                "                        \"affiliationName\":\"京东互医\",\n" +
                "                        \"affiliation\":3,\n" +
                "                        \"id\":1000223\n" +
                "                    },\n" +
                "                    {\n" +
                "                        \"affiliationName\":\"名医汇\",\n" +
                "                        \"affiliation\":28,\n" +
                "                        \"id\":1014872\n" +
                "                    },\n" +
                "                    {\n" +
                "                        \"affiliationName\":\"百度\",\n" +
                "                        \"affiliation\":4,\n" +
                "                        \"id\":1026896\n" +
                "                    },\n" +
                "                    {\n" +
                "                        \"affiliation\":40,\n" +
                "                        \"id\":1080642\n" +
                "                    },\n" +
                "                    {\n" +
                "                        \"affiliation\":70,\n" +
                "                        \"id\":1106570\n" +
                "                    },\n" +
                "                    {\n" +
                "                        \"affiliation\":64,\n" +
                "                        \"id\":1117996\n" +
                "                    },\n" +
                "                    {\n" +
                "                        \"affiliation\":434,\n" +
                "                        \"id\":1326813\n" +
                "                    },\n" +
                "                    {\n" +
                "                        \"affiliation\":436,\n" +
                "                        \"id\":1364177\n" +
                "                    }\n" +
                "                ],\n" +
                "                \"doctorPartnerData\":{\n" +
                "\n" +
                "                },\n" +
                "                \"isTrade\":2,\n" +
                "                \"patientInitials\":\"Z\",\n" +
                "                \"patientPinyin\":\"ZSH\",\n" +
                "                \"payTimeOut\":900,\n" +
                "                \"persistenceType\":\"1\",\n" +
                "                \"productId\":9444788,\n" +
                "                \"realDoctorName\":\"贾春廷\",\n" +
                "                \"receptionPin\":\"jd_qSGsSZSbAkaU\",\n" +
                "                \"sid\":\"dyf2-c2e331d4808e8748b186068d50af7141\",\n" +
                "                \"sidStyle\":2,\n" +
                "                \"submitOrgId\":\"0\"\n" +
                "            },\n" +
                "            \"locale\":\"zh_CN\",\n" +
                "            \"operateMan\":\"11.26.185.19\",\n" +
                "            \"operateSource\":\"DOCTOR\",\n" +
                "            \"orderId\":261228576969,\n" +
                "            \"orderSum\":0,\n" +
                "            \"orderTime\":1676612585000,\n" +
                "            \"patientAgeString\":\"64岁\",\n" +
                "            \"patientBirthday\":-353577600000,\n" +
                "            \"patientId\":108984847274,\n" +
                "            \"patientName\":\"赵守花\",\n" +
                "            \"patientPhone\":\"18953211985\",\n" +
                "            \"patientSex\":2,\n" +
                "            \"payStatu\":83,\n" +
                "            \"payTime\":1676612585000,\n" +
                "            \"platformDiagId\":220879904553687,\n" +
                "            \"professionTypeDesc\":\"医生\",\n" +
                "            \"receptionDocJobType\":1,\n" +
                "            \"receptionDoctorName\":\"贾春廷\",\n" +
                "            \"receptionDoctorPin\":\"jd_qSGsSZSbAkaU\",\n" +
                "            \"receptionFirstDepartmentCode\":69,\n" +
                "            \"receptionFirstDepartmentName\":\"精神心理科\",\n" +
                "            \"receptionHospitalName\":\"淄博市精神卫生中心\",\n" +
                "            \"receptionSecondDepartmentCode\":7300087,\n" +
                "            \"receptionSecondDepartmentName\":\"精神科\",\n" +
                "            \"secondDepartmentName\":\"精神科\",\n" +
                "            \"serviceType\":4,\n" +
                "            \"serviceTypeStr\":\"补充订单\",\n" +
                "            \"sid\":\"dyf2-c2e331d4808e8748b186068d50af7141\",\n" +
                "            \"sidStyle\":2,\n" +
                "            \"skuId\":9444788,\n" +
                "            \"subsystemDiagSource\":1,\n" +
                "            \"tenantType\":\"JD8888\",\n" +
                "            \"userPhone\":\"13255587155\",\n" +
                "            \"userPin\":\"chiliad\",\n" +
                "            \"venderId\":8888,\n" +
                "            \"venderName\":\"\"\n" +
                "        }";
        return JsonUtil.parseObject(diagStr, DiagInfoDTO.class);
    }

}
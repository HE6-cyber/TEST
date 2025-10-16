package com.jd.newnethp.diag.front.center.diaglist.checkrule;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl.DeleteButtonCheckRuleServiceImpl;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/8/1 17:38
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class DeleteButtonCheckRuleTest {
    @InjectMocks
    private DeleteButtonCheckRuleServiceImpl deleteButtonCheckRuleServiceImpl;
    @Test
    public void deleteButtonTest(){
        DiagOrderListItemResult diagOrderListItemResult = getDiagOrderListItemResult();
        QueryDiagListDTO queryDiagListDTO = getQueryDiagListDTO();
        /**
         * 模拟有删除按钮的场景
         */
        Boolean deleteButtonTrue = deleteButtonCheckRuleServiceImpl.checkRule(diagOrderListItemResult, queryDiagListDTO);
        System.out.println("deleteButtonTrue="+deleteButtonTrue);
        Assert.assertTrue(deleteButtonTrue);

        /**
         * 模拟无删除按钮的场景
         */
        DiagOrderListItemResult diagOrderListItemResultFalse = getDiagOrderListItemResultFalse();
        Boolean deleteButtonFalse = deleteButtonCheckRuleServiceImpl.checkRule(diagOrderListItemResultFalse, queryDiagListDTO);
        System.out.println("deleteButtonFalse="+deleteButtonFalse);
        Assert.assertFalse(deleteButtonFalse);

    }
    private DiagOrderListItemResult getDiagOrderListItemResultFalse(){
        String aa= "{\n" +
                "    \"businessData\":\"{\\\"phoneCountryCode\\\":\\\"86\\\"}\",\n" +
                "    \"businessScene\":67,\n" +
                "    \"businessStatus\":0,\n" +
                "    \"businessType\":0,\n" +
                "    \"buttonList\":[\n" +
                "        \"delete\",\n" +
                "        \"evaluate\",\n" +
                "        \"review\",\n" +
                "        \"visiable\"\n" +
                "    ],\n" +
                "    \"cancelCode\":0,\n" +
                "    \"cancelStatus\":0,\n" +
                "    \"checkInvoice\":true,\n" +
                "    \"diagId\":2224715843021886,\n" +
                "    \"diagLabelName\":\"图文问诊\",\n" +
                "    \"diagListButton\":[\n" +
                "        {\n" +
                "            \"buttonName\":\"删除订单\",\n" +
                "            \"code\":\"delete\",\n" +
                "            \"desc\":\"删除订单\",\n" +
                "            \"type\":3\n" +
                "        },\n" +
                "        {\n" +
                "            \"buttonName\":\"评价\",\n" +
                "            \"code\":\"evaluateUrl\",\n" +
                "            \"desc\":\"去评价\",\n" +
                "            \"jumpUrl\":\"https://m.healthjd.com/s/EvaluationManage/EvaluationDetail?orderId=275156960312\",\n" +
                "            \"type\":1\n" +
                "        }\n" +
                "    ],\n" +
                "    \"diagStatus\":11,\n" +
                "    \"diagType\":10000,\n" +
                "    \"diagnoseStatus\":11,\n" +
                "    \"diseaseDesc\":\"该部分不过分吧\",\n" +
                "    \"doctorHeadPortrait\":\"jfs/t1/126699/24/26074/90836/62456784E4d5e2f0c/df28b30883d7d600.jpg\",\n" +
                "    \"doctorId\":295811834465,\n" +
                "    \"doctorName\":\"测试xubin23-1\",\n" +
                "    \"extendInfo\":{\n" +
                "        \"evaluateUrl\":\"https://m.healthjd.com/s/EvaluationManage/EvaluationDetail?orderId=275156960312\",\n" +
                "        \"viewReportUrl\":\"https://m.healthjd.com/s/GradedConsultationSee?diagId=2224715843021886\",\n" +
                "        \"toPayBackUrl\":\"undefined\",\n" +
                "        \"askAgainUrl\":\"https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1\",\n" +
                "        \"evaluateDetailUrl\":\"https://m.healthjd.com/s/EvaluationManage/MyEvaluation?orderId=275156960312\",\n" +
                "        \"viewMedicationUrl\":\"https://m.healthjd.com/s/summary?orderId=275156960312\",\n" +
                "        \"toPayMiniBackUrl\":\"undefined\",\n" +
                "        \"afterPayUrl\":\"https://im.healthjd.com/im/?diagId=2224715843021886\"\n" +
                "    },\n" +
                "    \"firstDepartment\":\"内科\",\n" +
                "    \"keys\":[\n" +
                "        \"病情描述\",\n" +
                "        \"就诊人\",\n" +
                "        \"下单时间\"\n" +
                "    ],\n" +
                "    \"orderDueSum\":0,\n" +
                "    \"orderId\":275156960312,\n" +
                "    \"orderStatus\":\"indiag\",\n" +
                "    \"orderSum\":0,\n" +
                "    \"orderTime\":1690438265000,\n" +
                "    \"originalOrderTime\":\"2023-07-27 14:11:05\",\n" +
                "    \"patientAge\":\"30岁\",\n" +
                "    \"patientName\":\"法国热\",\n" +
                "    \"patientSex\":1,\n" +
                "    \"payStatus\":82,\n" +
                "    \"professionType\":6,\n" +
                "    \"professionTypeName\":\"心理咨询师\",\n" +
                "    \"secondDepartment\":\"呼吸内科\",\n" +
                "    \"serviceType\":1,\n" +
                "    \"showOrderTime\":\"2023.07.27 14:11\",\n" +
                "    \"source\":1,\n" +
                "    \"status\":1,\n" +
                "    \"styleList\":[\n" +
                "        \"finishStamp\"\n" +
                "    ],\n" +
                "    \"tenantType\":\"JD8888\",\n" +
                "    \"triageSchedule\":2,\n" +
                "    \"values\":[\n" +
                "        \"该部分不过分吧\",\n" +
                "        \"法国热 30岁 男\",\n" +
                "        \"2023.07.27 14:11\"\n" +
                "    ],\n" +
                "    \"venderId\":8888\n" +
                "}";
        DiagOrderListItemResult diagOrderListItemResult = JsonUtil.parseObject(aa, new TypeReference<DiagOrderListItemResult>() {});
        return diagOrderListItemResult;
    }
    private DiagOrderListItemResult getDiagOrderListItemResult(){
        String aa= "{\n" +
                "    \"businessData\":\"{\\\"timeEnd\\\":1691067600000,\\\"treatmentLocation\\\":\\\"感冒发烧门诊\\\",\\\"timeStart\\\":1691060400000,\\\"phoneCountryCode\\\":\\\"86\\\",\\\"hospitalId\\\":16510001203,\\\"segment\\\":3,\\\"scheduleDay\\\":1690992000000,\\\"registerType\\\":1,\\\"hospitalName\\\":\\\"测试医院0616\\\",\\\"scheduleId\\\":3996328354701}\",\n" +
                "    \"businessScene\":529,\n" +
                "    \"businessStatus\":0,\n" +
                "    \"businessType\":19,\n" +
                "    \"buttonList\":[\n" +
                "\n" +
                "    ],\n" +
                "    \"cancelCode\":10,\n" +
                "    \"cancelReason\":\"测试单要求取消\",\n" +
                "    \"cancelStatus\":42,\n" +
                "    \"checkInvoice\":true,\n" +
                "    \"diagId\":2225316033739645,\n" +
                "    \"diagLabelName\":\"预约加号\",\n" +
                "    \"diagListButton\":[\n" +
                "\n" +
                "    ],\n" +
                "    \"diagStatus\":1,\n" +
                "    \"diagType\":40019,\n" +
                "    \"diagnoseStatus\":1,\n" +
                "    \"diseaseDesc\":\"阿萨法哈佛手机哈登记上书法等级看哈\",\n" +
                "    \"doctorHeadPortrait\":\"jfs/t1/219227/8/28227/60973/6474403eF7f3ca996/effb90be865a2685.jpg\",\n" +
                "    \"doctorId\":370513662004,\n" +
                "    \"doctorName\":\"测试阿娜\",\n" +
                "    \"extendInfo\":{\n" +
                "        \"reviewServiceTypeUrl\":\"https://m.healthjd.com/s/addorderdetail?orderId=275316046963\",\n" +
                "        \"evaluateUrl\":\"https://hospital-yf.healthjd.com/smk/consult/reviewEvaluate?orderId=275316046963&doctorId=370513662004\",\n" +
                "        \"viewReportUrl\":\"https://m.healthjd.com/s/GradedConsultationSee?diagId=2225316033739645\",\n" +
                "        \"toPayBackUrl\":\"undefined\",\n" +
                "        \"askAgainUrl\":\"https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1\",\n" +
                "        \"evaluateDetailUrl\":\"https://hospital-yf.healthjd.com/smk/consult/assessdetail?diagOrderId=275316046963\",\n" +
                "        \"viewMedicationUrl\":\"https://m.healthjd.com/s/summary?orderId=275316046963\",\n" +
                "        \"toPayMiniBackUrl\":\"undefined\",\n" +
                "        \"afterPayUrl\":\"https://hospital.healthjd.com/smk-jd/inquiry/socket?diagId=2225316033739645\"\n" +
                "    },\n" +
                "    \"firstDepartment\":\"内科\",\n" +
                "    \"keys\":[\n" +
                "        \"病情描述\",\n" +
                "        \"就诊人\",\n" +
                "        \"下单时间\"\n" +
                "    ],\n" +
                "    \"orderDueSum\":0,\n" +
                "    \"orderId\":275316046963,\n" +
                "    \"orderStatus\":\"0\",\n" +
                "    \"orderSum\":0,\n" +
                "    \"orderTime\":1690969901000,\n" +
                "    \"originalAppointmentTime\":\"2023-08-03 19:00:00\",\n" +
                "    \"originalOrderTime\":\"2023-08-02 17:51:41\",\n" +
                "    \"patientAge\":\"15岁\",\n" +
                "    \"patientName\":\"*试一下\",\n" +
                "    \"patientSex\":2,\n" +
                "    \"payStatus\":83,\n" +
                "    \"professionType\":1,\n" +
                "    \"professionTypeName\":\"医生\",\n" +
                "    \"secondDepartment\":\"神经内科\",\n" +
                "    \"serviceType\":4,\n" +
                "    \"showAppointmentTime\":\"2023.08.03 (周四) 19:00\",\n" +
                "    \"showOrderTime\":\"2023.08.02 17:51\",\n" +
                "    \"source\":1,\n" +
                "    \"status\":1,\n" +
                "    \"styleList\":[\n" +
                "\n" +
                "    ],\n" +
                "    \"tenantType\":\"JD1000\",\n" +
                "    \"triageSchedule\":2,\n" +
                "    \"values\":[\n" +
                "        \"阿萨法哈佛手机哈登记上书法等级看哈\",\n" +
                "        \"*试一下 15岁 女\",\n" +
                "        \"2023.08.02 17:51\"\n" +
                "    ],\n" +
                "    \"venderId\":1000\n" +
                "}";
        DiagOrderListItemResult diagOrderListItemResult = JsonUtil.parseObject(aa, new TypeReference<DiagOrderListItemResult>() {});
        return diagOrderListItemResult;
    }
    private QueryDiagListDTO getQueryDiagListDTO(){
        String aa= "{\n" +
                "    \"appointmentTime\":\"2023-08-03 19:00:00\",\n" +
                "    \"businessData\":\"{\\\"timeEnd\\\":1691067600000,\\\"treatmentLocation\\\":\\\"感冒发烧门诊\\\",\\\"timeStart\\\":1691060400000,\\\"phoneCountryCode\\\":\\\"86\\\",\\\"hospitalId\\\":16510001203,\\\"segment\\\":3,\\\"scheduleDay\\\":1690992000000,\\\"registerType\\\":1,\\\"hospitalName\\\":\\\"测试医院0616\\\",\\\"scheduleId\\\":3996328354701}\",\n" +
                "    \"businessIdentification\":\"0000000000\",\n" +
                "    \"businessStatus\":0,\n" +
                "    \"businessType\":19,\n" +
                "    \"cancelCode\":10,\n" +
                "    \"cancelReason\":\"测试单要求取消\",\n" +
                "    \"cancelReasonCode\":26,\n" +
                "    \"cancelStatus\":42,\n" +
                "    \"cancelTime\":1690969951000,\n" +
                "    \"channel\":3,\n" +
                "    \"created\":1690969901000,\n" +
                "    \"diagType\":40019,\n" +
                "    \"diagnoseStatus\":1,\n" +
                "    \"diseaseDesc\":\"阿萨法哈佛手机哈登记上书法等级看哈\",\n" +
                "    \"diseasePic\":\"\",\n" +
                "    \"docPrice\":0,\n" +
                "    \"doctorId\":370513662004,\n" +
                "    \"doctorName\":\"测试阿娜\",\n" +
                "    \"doctorPin\":\"娜丽莎勒\",\n" +
                "    \"evaluated\":false,\n" +
                "    \"firstDepartmentCode\":33,\n" +
                "    \"firstDepartmentName\":\"内科\",\n" +
                "    \"hasRx\":false,\n" +
                "    \"hospitalCode\":16510001203,\n" +
                "    \"hospitalName\":\"测试医院0616\",\n" +
                "    \"id\":373748606,\n" +
                "    \"innerBusinessData\":\"{\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":100063022353,\\\"patientInitials\\\":\\\"C\\\",\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1468457}],\\\"doctorPartnerData\\\":{},\\\"submitOrgId\\\":\\\"0\\\",\\\"businessScene\\\":529,\\\"sceneCode\\\":\\\"basic\\\",\\\"businessGraySign\\\":\\\"00000000\\\",\\\"isTrade\\\":12,\\\"patientPinyin\\\":\\\"CSYX\\\",\\\"payTimeOut\\\":900,\\\"autoReferral\\\":1,\\\"customerTags\\\":[],\\\"mediaFlag\\\":{}}\",\n" +
                "    \"innerBusinessDataInfo\":{\n" +
                "        \"autoReferral\":1,\n" +
                "        \"businessGraySign\":\"00000000\",\n" +
                "        \"businessScene\":529,\n" +
                "        \"customerTags\":[\n" +
                "\n" +
                "        ],\n" +
                "        \"doctorAffiliationList\":[\n" +
                "            {\n" +
                "                \"affiliationName\":\"京东互医\",\n" +
                "                \"affiliation\":3,\n" +
                "                \"id\":1468457\n" +
                "            }\n" +
                "        ],\n" +
                "        \"doctorPartnerData\":{\n" +
                "\n" +
                "        },\n" +
                "        \"isTrade\":12,\n" +
                "        \"mediaFlag\":{\n" +
                "\n" +
                "        },\n" +
                "        \"patientInitials\":\"C\",\n" +
                "        \"patientPinyin\":\"CSYX\",\n" +
                "        \"payTimeOut\":900,\n" +
                "        \"persistenceType\":\"1\",\n" +
                "        \"productId\":100063022353,\n" +
                "        \"sceneCode\":\"basic\",\n" +
                "        \"submitOrgId\":\"0\"\n" +
                "    },\n" +
                "    \"modified\":1690969950000,\n" +
                "    \"needRx\":false,\n" +
                "    \"orderDueSum\":0,\n" +
                "    \"orderId\":275316046963,\n" +
                "    \"orderSettlePrice\":0,\n" +
                "    \"orderSum\":0,\n" +
                "    \"orderTime\":\"2023-08-02 17:51:41\",\n" +
                "    \"orderType\":135,\n" +
                "    \"patientAgeString\":\"15岁\",\n" +
                "    \"patientBirthday\":\"2008-05-09\",\n" +
                "    \"patientId\":12763167661621,\n" +
                "    \"patientName\":\"测试一下\",\n" +
                "    \"patientPhone\":\"18201205101\",\n" +
                "    \"patientSex\":2,\n" +
                "    \"payStatus\":83,\n" +
                "    \"payTime\":\"2023-08-02 17:51:42\",\n" +
                "    \"payType\":4,\n" +
                "    \"platformDiagId\":2225316033739645,\n" +
                "    \"rxStatus\":0,\n" +
                "    \"secondDepartmentCode\":7300074,\n" +
                "    \"secondDepartmentName\":\"神经内科\",\n" +
                "    \"serviceType\":4,\n" +
                "    \"skuId\":100063022353,\n" +
                "    \"status\":1,\n" +
                "    \"subsystemDiagSource\":1,\n" +
                "    \"tenantType\":\"JD1000\",\n" +
                "    \"topicType\":2,\n" +
                "    \"userPhone\":\"18201205101\",\n" +
                "    \"userPin\":\"jd_SIwHqHVHIuLe\",\n" +
                "    \"venderId\":1000\n" +
                "}";
        QueryDiagListDTO queryDiagListDTO = JsonUtil.parseObject(aa, new TypeReference<QueryDiagListDTO>() {});
        return queryDiagListDTO;
    }
}

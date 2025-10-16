package com.jd.newnethp.diag.front.center.diaglist.checkrule;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl.*;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import java.util.Map;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/7/28 15:15
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ShowRxButtonCheckRuleTest {
    @InjectMocks
    private ShowRxButtonCheckRuleServiceImpl showRxButtonCheckRuleServiceImpl;
    @Test
    public void showRxButtonTest(){
        DiagOrderListItemResult diagOrderListItemResult = getDiagOrderListItemResult();
        QueryDiagListDTO getQueryDiagListDTOShowRx = getQueryDiagListDTOShowRx();
        Map<Long, String> longStringMap = getorderInvoiceUrl();
        /**
         * 模拟有查看用药按钮的场景
         */
        Boolean showRxTrue = showRxButtonCheckRuleServiceImpl.checkRule(diagOrderListItemResult, getQueryDiagListDTOShowRx);
        System.out.println("showRxTrue="+showRxTrue);
        Assert.assertTrue(showRxTrue);

        /**
         * 模拟无查看用药按钮的场景
         */
        QueryDiagListDTO queryDiagListDTO = getQueryDiagListDTO();
        Boolean showRxFalse = showRxButtonCheckRuleServiceImpl.checkRule(diagOrderListItemResult, queryDiagListDTO);
        System.out.println("showRxFalse="+showRxFalse);
        Assert.assertFalse(showRxFalse);

    }

    private DiagOrderListItemResult getDiagOrderListItemResult(){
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
                "    \"orderStatus\":\"finishDiag\",\n" +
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



    private QueryDiagListDTO getQueryDiagListDTO(){
        String aa= "{\n" +
                "    \"businessData\":\"{\\\"phoneCountryCode\\\":\\\"86\\\"}\",\n" +
                "    \"businessIdentification\":\"0000000000\",\n" +
                "    \"businessStatus\":0,\n" +
                "    \"businessType\":0,\n" +
                "    \"cancelCode\":0,\n" +
                "    \"cancelStatus\":0,\n" +
                "    \"channel\":3,\n" +
                "    \"created\":1690438265000,\n" +
                "    \"diagLimitTimes\":30,\n" +
                "    \"diagType\":10000,\n" +
                "    \"diagnoseEndCode\":21,\n" +
                "    \"diagnoseEndReason\":\"完成诊断\",\n" +
                "    \"diagnoseEndTime\":1690438373000,\n" +
                "    \"diagnoseStartTime\":1690438265000,\n" +
                "    \"diagnoseStatus\":11,\n" +
                "    \"diseaseDesc\":\"该部分不过分吧\",\n" +
                "    \"diseasePic\":\"\",\n" +
                "    \"docPrice\":0,\n" +
                "    \"doctorId\":295811834465,\n" +
                "    \"doctorName\":\"测试xubin23-1\",\n" +
                "    \"doctorPin\":\"1234567890ace\",\n" +
                "    \"evaluated\":false,\n" +
                "    \"firstDepartmentCode\":33,\n" +
                "    \"firstDepartmentName\":\"内科\",\n" +
                "    \"hasRx\":false,\n" +
                "    \"hospitalCode\":15010071604,\n" +
                "    \"hospitalName\":\"中国医学科学院北京协和医院\",\n" +
                "    \"id\":371308303,\n" +
                "    \"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":67,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1078876},{\\\"affiliationName\\\":\\\"慧坤和\\\",\\\"affiliation\\\":63,\\\"id\\\":1119715},{\\\"affiliationName\\\":\\\"袋鼠健康\\\",\\\"affiliation\\\":64,\\\"id\\\":1228891},{\\\"affiliationName\\\":\\\"360健康\\\",\\\"affiliation\\\":70,\\\"id\\\":1228892},{\\\"affiliationName\\\":\\\"搜狗项目\\\",\\\"affiliation\\\":40,\\\"id\\\":1228894},{\\\"affiliationName\\\":\\\"名医汇\\\",\\\"affiliation\\\":28,\\\"id\\\":1228895},{\\\"affiliationName\\\":\\\"成都快购科技有限公司\\\",\\\"affiliation\\\":428,\\\"id\\\":1229003},{\\\"affiliationName\\\":\\\"不老一族网络科技有限公司\\\",\\\"affiliation\\\":417,\\\"id\\\":1229004},{\\\"affiliationName\\\":\\\"上海助医信息网络有限公司\\\",\\\"affiliation\\\":416,\\\"id\\\":1229005},{\\\"affiliationName\\\":\\\"灵锡互联网（无锡）有限公司\\\",\\\"affiliation\\\":415,\\\"id\\\":1229006},{\\\"affiliationName\\\":\\\"播种网\\\",\\\"affiliation\\\":405,\\\"id\\\":1229007},{\\\"affiliationName\\\":\\\"泰康\\\",\\\"affiliation\\\":249,\\\"id\\\":1229008},{\\\"affiliationName\\\":\\\"浙江健康导航\\\",\\\"affiliation\\\":248,\\\"id\\\":1229009},{\\\"affiliationName\\\":\\\"轻松健康\\\",\\\"affiliation\\\":58,\\\"id\\\":1229010},{\\\"affiliationName\\\":\\\"百度\\\",\\\"affiliation\\\":4,\\\"id\\\":1229011},{\\\"affiliationName\\\":\\\"人民日报\\\",\\\"affiliation\\\":2,\\\"id\\\":1229012},{\\\"affiliationName\\\":\\\"华为软件技术有限公司\\\",\\\"affiliation\\\":438,\\\"id\\\":1389713},{\\\"affiliationName\\\":\\\"南昌妙正信息技术有限公司（大众养生网）\\\",\\\"affiliation\\\":436,\\\"id\\\":1389714},{\\\"affiliationName\\\":\\\"武汉积缕科技有限公司（问大夫）\\\",\\\"affiliation\\\":434,\\\"id\\\":1389715},{\\\"affiliationName\\\":\\\"腾讯医疗健康(深圳)有限公司\\\",\\\"affiliation\\\":722,\\\"id\\\":1468269},{\\\"affiliationName\\\":\\\"北京如易行科技有限公司（亿通行）\\\",\\\"affiliation\\\":460,\\\"id\\\":1468524},{\\\"affiliationName\\\":\\\"深圳三代人科技有限公司（小豆苗）\\\",\\\"affiliation\\\":459,\\\"id\\\":1468525},{\\\"affiliationName\\\":\\\"四川名医\\\",\\\"affiliation\\\":450,\\\"id\\\":1468526},{\\\"affiliationName\\\":\\\"北京近颐科技有限公司\\\",\\\"affiliation\\\":743,\\\"id\\\":1474615},{\\\"affiliationName\\\":\\\"海南康普云科技有限公司\\\",\\\"affiliation\\\":742,\\\"id\\\":1474616},{\\\"affiliationName\\\":\\\"闻康集团股份有限公司\\\",\\\"affiliation\\\":741,\\\"id\\\":1474617},{\\\"affiliationName\\\":\\\"北京众鸣世纪科技有限公司\\\",\\\"affiliation\\\":728,\\\"id\\\":1474618}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"1952\\\",\\\"initialLimitTimes\\\":30,\\\"isTrade\\\":12,\\\"mediaFlag\\\":{},\\\"patientInitials\\\":\\\"F\\\",\\\"patientPinyin\\\":\\\"FGR\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":9623156,\\\"realDoctorName\\\":\\\"测试xubin23-1\\\",\\\"receptionPin\\\":\\\"1234567890ace\\\",\\\"sceneCode\\\":\\\"basic\\\",\\\"sid\\\":\\\"dyf2-4c1f524cfb5c1badc95d909c423a62ad\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\n" +
                "    \"innerBusinessDataInfo\":{\n" +
                "        \"autoReferral\":1,\n" +
                "        \"businessGraySign\":\"00000000\",\n" +
                "        \"businessScene\":67,\n" +
                "        \"customerTags\":[\n" +
                "            24\n" +
                "        ],\n" +
                "        \"doctorAffiliationList\":[\n" +
                "            {\n" +
                "                \"affiliationName\":\"京东互医\",\n" +
                "                \"affiliation\":3,\n" +
                "                \"id\":1078876\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"慧坤和\",\n" +
                "                \"affiliation\":63,\n" +
                "                \"id\":1119715\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"袋鼠健康\",\n" +
                "                \"affiliation\":64,\n" +
                "                \"id\":1228891\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"360健康\",\n" +
                "                \"affiliation\":70,\n" +
                "                \"id\":1228892\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"搜狗项目\",\n" +
                "                \"affiliation\":40,\n" +
                "                \"id\":1228894\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"名医汇\",\n" +
                "                \"affiliation\":28,\n" +
                "                \"id\":1228895\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"成都快购科技有限公司\",\n" +
                "                \"affiliation\":428,\n" +
                "                \"id\":1229003\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"不老一族网络科技有限公司\",\n" +
                "                \"affiliation\":417,\n" +
                "                \"id\":1229004\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"上海助医信息网络有限公司\",\n" +
                "                \"affiliation\":416,\n" +
                "                \"id\":1229005\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"灵锡互联网（无锡）有限公司\",\n" +
                "                \"affiliation\":415,\n" +
                "                \"id\":1229006\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"播种网\",\n" +
                "                \"affiliation\":405,\n" +
                "                \"id\":1229007\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"泰康\",\n" +
                "                \"affiliation\":249,\n" +
                "                \"id\":1229008\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"浙江健康导航\",\n" +
                "                \"affiliation\":248,\n" +
                "                \"id\":1229009\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"轻松健康\",\n" +
                "                \"affiliation\":58,\n" +
                "                \"id\":1229010\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"百度\",\n" +
                "                \"affiliation\":4,\n" +
                "                \"id\":1229011\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"人民日报\",\n" +
                "                \"affiliation\":2,\n" +
                "                \"id\":1229012\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"华为软件技术有限公司\",\n" +
                "                \"affiliation\":438,\n" +
                "                \"id\":1389713\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"南昌妙正信息技术有限公司（大众养生网）\",\n" +
                "                \"affiliation\":436,\n" +
                "                \"id\":1389714\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"武汉积缕科技有限公司（问大夫）\",\n" +
                "                \"affiliation\":434,\n" +
                "                \"id\":1389715\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"腾讯医疗健康(深圳)有限公司\",\n" +
                "                \"affiliation\":722,\n" +
                "                \"id\":1468269\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"北京如易行科技有限公司（亿通行）\",\n" +
                "                \"affiliation\":460,\n" +
                "                \"id\":1468524\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"深圳三代人科技有限公司（小豆苗）\",\n" +
                "                \"affiliation\":459,\n" +
                "                \"id\":1468525\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"四川名医\",\n" +
                "                \"affiliation\":450,\n" +
                "                \"id\":1468526\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"北京近颐科技有限公司\",\n" +
                "                \"affiliation\":743,\n" +
                "                \"id\":1474615\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"海南康普云科技有限公司\",\n" +
                "                \"affiliation\":742,\n" +
                "                \"id\":1474616\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"闻康集团股份有限公司\",\n" +
                "                \"affiliation\":741,\n" +
                "                \"id\":1474617\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"北京众鸣世纪科技有限公司\",\n" +
                "                \"affiliation\":728,\n" +
                "                \"id\":1474618\n" +
                "            }\n" +
                "        ],\n" +
                "        \"doctorPartnerData\":{\n" +
                "\n" +
                "        },\n" +
                "        \"endOrgId\":\"1952\",\n" +
                "        \"initialLimitTimes\":30,\n" +
                "        \"isTrade\":12,\n" +
                "        \"mediaFlag\":{\n" +
                "\n" +
                "        },\n" +
                "        \"patientInitials\":\"F\",\n" +
                "        \"patientPinyin\":\"FGR\",\n" +
                "        \"payTimeOut\":900,\n" +
                "        \"persistenceType\":\"1\",\n" +
                "        \"productId\":9623156,\n" +
                "        \"realDoctorName\":\"测试xubin23-1\",\n" +
                "        \"receptionPin\":\"1234567890ace\",\n" +
                "        \"sceneCode\":\"basic\",\n" +
                "        \"sid\":\"dyf2-4c1f524cfb5c1badc95d909c423a62ad\",\n" +
                "        \"sidStyle\":2,\n" +
                "        \"submitOrgId\":\"0\"\n" +
                "    },\n" +
                "    \"modified\":1690438372000,\n" +
                "    \"needRx\":false,\n" +
                "    \"orderDueSum\":0,\n" +
                "    \"orderId\":275156960312,\n" +
                "    \"orderSettlePrice\":0,\n" +
                "    \"orderSum\":0,\n" +
                "    \"orderTime\":\"2023-07-27 14:11:05\",\n" +
                "    \"orderType\":135,\n" +
                "    \"patientAgeString\":\"30岁\",\n" +
                "    \"patientBirthday\":\"1993-01-01\",\n" +
                "    \"patientId\":12764167659543,\n" +
                "    \"patientName\":\"法国热\",\n" +
                "    \"patientPhone\":\"15901035573\",\n" +
                "    \"patientSex\":1,\n" +
                "    \"payStatus\":82,\n" +
                "    \"payTime\":\"2023-07-27 14:11:05\",\n" +
                "    \"payType\":4,\n" +
                "    \"platformDiagId\":2224715843021886,\n" +
                "    \"receptionDoctorId\":295811834465,\n" +
                "    \"receptionDoctorName\":\"测试xubin23-1\",\n" +
                "    \"receptionDoctorPin\":\"1234567890ace\",\n" +
                "    \"receptionFirstDepartmentCode\":33,\n" +
                "    \"receptionFirstDepartmentName\":\"内科\",\n" +
                "    \"receptionHospitalCode\":15010071604,\n" +
                "    \"receptionHospitalName\":\"中国医学科学院北京协和医院\",\n" +
                "    \"receptionSecondDepartmentCode\":7300072,\n" +
                "    \"receptionSecondDepartmentName\":\"呼吸内科\",\n" +
                "    \"receptionSkuId\":9623156,\n" +
                "    \"rxStatus\":0,\n" +
                "    \"secondDepartmentCode\":7300072,\n" +
                "    \"secondDepartmentName\":\"呼吸内科\",\n" +
                "    \"serviceType\":1,\n" +
                "    \"skuId\":9623156,\n" +
                "    \"status\":1,\n" +
                "    \"subsystemDiagSource\":1,\n" +
                "    \"tenantType\":\"JD8888\",\n" +
                "    \"topicType\":2,\n" +
                "    \"userPhone\":\"15901035573\",\n" +
                "    \"userPin\":\"ZSDLC\",\n" +
                "    \"venderId\":8888\n" +
                "}";
        QueryDiagListDTO queryDiagListDTO = JsonUtil.parseObject(aa, new TypeReference<QueryDiagListDTO>() {});
        return queryDiagListDTO;
    }

    private QueryDiagListDTO getQueryDiagListDTOReedBack(){
        String aa= "{\n" +
                "    \"businessData\":\"{\\\"wxminiSource\\\":\\\"\\\",\\\"gdiagSid\\\":\\\"dyf2-f0d5a4e879ba96b8a09e9cd6542c6b58\\\",\\\"phoneCountryCode\\\":\\\"86\\\",\\\"templateId\\\":956767549342473}\",\n" +
                "    \"businessIdentification\":\"0000000000\",\n" +
                "    \"businessStatus\":0,\n" +
                "    \"businessType\":23,\n" +
                "    \"cancelCode\":0,\n" +
                "    \"cancelStatus\":0,\n" +
                "    \"channel\":3,\n" +
                "    \"created\":1690375363000,\n" +
                "    \"diagLimitTimes\":1637,\n" +
                "    \"diagType\":40023,\n" +
                "    \"diagnoseEndCode\":21,\n" +
                "    \"diagnoseEndReason\":\"完成诊断\",\n" +
                "    \"diagnoseEndTime\":1690375444000,\n" +
                "    \"diagnoseStartTime\":1690375378000,\n" +
                "    \"diagnoseStatus\":11,\n" +
                "    \"diseaseDesc\":\"全部可见0721\",\n" +
                "    \"docPrice\":0.01,\n" +
                "    \"doctorId\":295811834465,\n" +
                "    \"doctorName\":\"测试xubin23-1\",\n" +
                "    \"doctorPin\":\"1234567890ace\",\n" +
                "    \"evaluated\":false,\n" +
                "    \"firstDepartmentCode\":33,\n" +
                "    \"firstDepartmentName\":\"内科\",\n" +
                "    \"hasRx\":false,\n" +
                "    \"hospitalCode\":15010071604,\n" +
                "    \"hospitalName\":\"中国医学科学院北京协和医院\",\n" +
                "    \"id\":371041622,\n" +
                "    \"innerBusinessData\":\"{\\\"affiliationBelong\\\":706,\\\"affiliationSource\\\":3,\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":308,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1078876},{\\\"affiliationName\\\":\\\"慧坤和\\\",\\\"affiliation\\\":63,\\\"id\\\":1119715},{\\\"affiliationName\\\":\\\"袋鼠健康\\\",\\\"affiliation\\\":64,\\\"id\\\":1228891},{\\\"affiliationName\\\":\\\"360健康\\\",\\\"affiliation\\\":70,\\\"id\\\":1228892},{\\\"affiliationName\\\":\\\"搜狗项目\\\",\\\"affiliation\\\":40,\\\"id\\\":1228894},{\\\"affiliationName\\\":\\\"名医汇\\\",\\\"affiliation\\\":28,\\\"id\\\":1228895},{\\\"affiliationName\\\":\\\"成都快购科技有限公司\\\",\\\"affiliation\\\":428,\\\"id\\\":1229003},{\\\"affiliationName\\\":\\\"不老一族网络科技有限公司\\\",\\\"affiliation\\\":417,\\\"id\\\":1229004},{\\\"affiliationName\\\":\\\"上海助医信息网络有限公司\\\",\\\"affiliation\\\":416,\\\"id\\\":1229005},{\\\"affiliationName\\\":\\\"灵锡互联网（无锡）有限公司\\\",\\\"affiliation\\\":415,\\\"id\\\":1229006},{\\\"affiliationName\\\":\\\"播种网\\\",\\\"affiliation\\\":405,\\\"id\\\":1229007},{\\\"affiliationName\\\":\\\"泰康\\\",\\\"affiliation\\\":249,\\\"id\\\":1229008},{\\\"affiliationName\\\":\\\"浙江健康导航\\\",\\\"affiliation\\\":248,\\\"id\\\":1229009},{\\\"affiliationName\\\":\\\"轻松健康\\\",\\\"affiliation\\\":58,\\\"id\\\":1229010},{\\\"affiliationName\\\":\\\"百度\\\",\\\"affiliation\\\":4,\\\"id\\\":1229011},{\\\"affiliationName\\\":\\\"人民日报\\\",\\\"affiliation\\\":2,\\\"id\\\":1229012},{\\\"affiliationName\\\":\\\"华为软件技术有限公司\\\",\\\"affiliation\\\":438,\\\"id\\\":1389713},{\\\"affiliationName\\\":\\\"南昌妙正信息技术有限公司（大众养生网）\\\",\\\"affiliation\\\":436,\\\"id\\\":1389714},{\\\"affiliationName\\\":\\\"武汉积缕科技有限公司（问大夫）\\\",\\\"affiliation\\\":434,\\\"id\\\":1389715},{\\\"affiliationName\\\":\\\"腾讯医疗健康(深圳)有限公司\\\",\\\"affiliation\\\":722,\\\"id\\\":1468269},{\\\"affiliationName\\\":\\\"北京如易行科技有限公司（亿通行）\\\",\\\"affiliation\\\":460,\\\"id\\\":1468524},{\\\"affiliationName\\\":\\\"深圳三代人科技有限公司（小豆苗）\\\",\\\"affiliation\\\":459,\\\"id\\\":1468525},{\\\"affiliationName\\\":\\\"四川名医\\\",\\\"affiliation\\\":450,\\\"id\\\":1468526},{\\\"affiliationName\\\":\\\"北京近颐科技有限公司\\\",\\\"affiliation\\\":743,\\\"id\\\":1474615},{\\\"affiliationName\\\":\\\"海南康普云科技有限公司\\\",\\\"affiliation\\\":742,\\\"id\\\":1474616},{\\\"affiliationName\\\":\\\"闻康集团股份有限公司\\\",\\\"affiliation\\\":741,\\\"id\\\":1474617},{\\\"affiliationName\\\":\\\"北京众鸣世纪科技有限公司\\\",\\\"affiliation\\\":728,\\\"id\\\":1474618}],\\\"doctorPartnerData\\\":{},\\\"initialLimitTimes\\\":1637,\\\"isTrade\\\":12,\\\"mediaFlag\\\":{},\\\"patientInitials\\\":\\\"A\\\",\\\"patientPinyin\\\":\\\"ASCSD\\\",\\\"payTimeOut\\\":300,\\\"persistenceType\\\":\\\"1\\\",\\\"price\\\":0.01,\\\"productId\\\":9745491,\\\"realDoctorName\\\":\\\"测试xubin23-1\\\",\\\"receptionPin\\\":\\\"1234567890ace\\\",\\\"sceneCode\\\":\\\"surveyPlan02\\\",\\\"sid\\\":\\\"dyf2-f0d5a4e879ba96b8a09e9cd6542c6b58\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\",\\\"waitDiagTime\\\":1440}\",\n" +
                "    \"innerBusinessDataInfo\":{\n" +
                "        \"affiliationBelong\":706,\n" +
                "        \"affiliationSource\":3,\n" +
                "        \"autoReferral\":1,\n" +
                "        \"businessGraySign\":\"00000000\",\n" +
                "        \"businessScene\":308,\n" +
                "        \"customerTags\":[\n" +
                "            24\n" +
                "        ],\n" +
                "        \"doctorAffiliationList\":[\n" +
                "            {\n" +
                "                \"affiliationName\":\"京东互医\",\n" +
                "                \"affiliation\":3,\n" +
                "                \"id\":1078876\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"慧坤和\",\n" +
                "                \"affiliation\":63,\n" +
                "                \"id\":1119715\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"袋鼠健康\",\n" +
                "                \"affiliation\":64,\n" +
                "                \"id\":1228891\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"360健康\",\n" +
                "                \"affiliation\":70,\n" +
                "                \"id\":1228892\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"搜狗项目\",\n" +
                "                \"affiliation\":40,\n" +
                "                \"id\":1228894\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"名医汇\",\n" +
                "                \"affiliation\":28,\n" +
                "                \"id\":1228895\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"成都快购科技有限公司\",\n" +
                "                \"affiliation\":428,\n" +
                "                \"id\":1229003\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"不老一族网络科技有限公司\",\n" +
                "                \"affiliation\":417,\n" +
                "                \"id\":1229004\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"上海助医信息网络有限公司\",\n" +
                "                \"affiliation\":416,\n" +
                "                \"id\":1229005\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"灵锡互联网（无锡）有限公司\",\n" +
                "                \"affiliation\":415,\n" +
                "                \"id\":1229006\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"播种网\",\n" +
                "                \"affiliation\":405,\n" +
                "                \"id\":1229007\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"泰康\",\n" +
                "                \"affiliation\":249,\n" +
                "                \"id\":1229008\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"浙江健康导航\",\n" +
                "                \"affiliation\":248,\n" +
                "                \"id\":1229009\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"轻松健康\",\n" +
                "                \"affiliation\":58,\n" +
                "                \"id\":1229010\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"百度\",\n" +
                "                \"affiliation\":4,\n" +
                "                \"id\":1229011\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"人民日报\",\n" +
                "                \"affiliation\":2,\n" +
                "                \"id\":1229012\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"华为软件技术有限公司\",\n" +
                "                \"affiliation\":438,\n" +
                "                \"id\":1389713\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"南昌妙正信息技术有限公司（大众养生网）\",\n" +
                "                \"affiliation\":436,\n" +
                "                \"id\":1389714\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"武汉积缕科技有限公司（问大夫）\",\n" +
                "                \"affiliation\":434,\n" +
                "                \"id\":1389715\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"腾讯医疗健康(深圳)有限公司\",\n" +
                "                \"affiliation\":722,\n" +
                "                \"id\":1468269\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"北京如易行科技有限公司（亿通行）\",\n" +
                "                \"affiliation\":460,\n" +
                "                \"id\":1468524\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"深圳三代人科技有限公司（小豆苗）\",\n" +
                "                \"affiliation\":459,\n" +
                "                \"id\":1468525\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"四川名医\",\n" +
                "                \"affiliation\":450,\n" +
                "                \"id\":1468526\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"北京近颐科技有限公司\",\n" +
                "                \"affiliation\":743,\n" +
                "                \"id\":1474615\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"海南康普云科技有限公司\",\n" +
                "                \"affiliation\":742,\n" +
                "                \"id\":1474616\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"闻康集团股份有限公司\",\n" +
                "                \"affiliation\":741,\n" +
                "                \"id\":1474617\n" +
                "            },\n" +
                "            {\n" +
                "                \"affiliationName\":\"北京众鸣世纪科技有限公司\",\n" +
                "                \"affiliation\":728,\n" +
                "                \"id\":1474618\n" +
                "            }\n" +
                "        ],\n" +
                "        \"doctorPartnerData\":{\n" +
                "\n" +
                "        },\n" +
                "        \"initialLimitTimes\":1637,\n" +
                "        \"isTrade\":12,\n" +
                "        \"mediaFlag\":{\n" +
                "\n" +
                "        },\n" +
                "        \"patientInitials\":\"A\",\n" +
                "        \"patientPinyin\":\"ASCSD\",\n" +
                "        \"payTimeOut\":300,\n" +
                "        \"persistenceType\":\"1\",\n" +
                "        \"price\":0.01,\n" +
                "        \"productId\":9745491,\n" +
                "        \"realDoctorName\":\"测试xubin23-1\",\n" +
                "        \"receptionPin\":\"1234567890ace\",\n" +
                "        \"sceneCode\":\"surveyPlan02\",\n" +
                "        \"sid\":\"dyf2-f0d5a4e879ba96b8a09e9cd6542c6b58\",\n" +
                "        \"sidStyle\":2,\n" +
                "        \"submitOrgId\":\"0\",\n" +
                "        \"waitDiagTime\":1440\n" +
                "    },\n" +
                "    \"modified\":1690375444000,\n" +
                "    \"needRx\":false,\n" +
                "    \"orderDueSum\":0.01,\n" +
                "    \"orderId\":275015997141,\n" +
                "    \"orderSettlePrice\":0,\n" +
                "    \"orderSum\":0.01,\n" +
                "    \"orderTime\":\"2023-07-26 20:42:43\",\n" +
                "    \"orderType\":135,\n" +
                "    \"patientAgeString\":\"32岁\",\n" +
                "    \"patientBirthday\":\"1991-01-01\",\n" +
                "    \"patientId\":12754167094902,\n" +
                "    \"patientName\":\"啊所产生的\",\n" +
                "    \"patientPhone\":\"15901035573\",\n" +
                "    \"patientSex\":1,\n" +
                "    \"payStatus\":82,\n" +
                "    \"payTime\":\"2023-07-26 20:42:56\",\n" +
                "    \"payType\":4,\n" +
                "    \"platformDiagId\":2224615824541471,\n" +
                "    \"receptionDoctorId\":295811834465,\n" +
                "    \"receptionDoctorName\":\"测试xubin23-1\",\n" +
                "    \"receptionDoctorPin\":\"1234567890ace\",\n" +
                "    \"receptionFirstDepartmentCode\":33,\n" +
                "    \"receptionFirstDepartmentName\":\"内科\",\n" +
                "    \"receptionHospitalCode\":15010071604,\n" +
                "    \"receptionHospitalName\":\"中国医学科学院北京协和医院\",\n" +
                "    \"receptionSecondDepartmentCode\":7300072,\n" +
                "    \"receptionSecondDepartmentName\":\"呼吸内科\",\n" +
                "    \"receptionSkuId\":9745491,\n" +
                "    \"rxStatus\":0,\n" +
                "    \"secondDepartmentCode\":7300072,\n" +
                "    \"secondDepartmentName\":\"呼吸内科\",\n" +
                "    \"serviceType\":4,\n" +
                "    \"skuId\":9745491,\n" +
                "    \"status\":1,\n" +
                "    \"subsystemDiagSource\":1,\n" +
                "    \"tenantType\":\"JD8888\",\n" +
                "    \"topicType\":2,\n" +
                "    \"userPhone\":\"15901035573\",\n" +
                "    \"userPin\":\"ZSDLC\",\n" +
                "    \"venderId\":8888\n" +
                "}";
        QueryDiagListDTO queryDiagListDTO = JsonUtil.parseObject(aa, new TypeReference<QueryDiagListDTO>() {});
        return queryDiagListDTO;
    }

    private QueryDiagListDTO getQueryDiagListDTOShowRx(){
        String aa= "{\n" +
                "    \"businessData\":\"{\\\"phoneCountryCode\\\":\\\"86\\\",\\\"merchantId\\\":\\\"11124008\\\",\\\"businessB2cKey\\\":\\\"2043490680000544\\\",\\\"drugSkuInfos\\\":[{\\\"skuName\\\":\\\"其他  磷酸奥司他韦胶囊 75mg*8粒\\\",\\\"price\\\":118.00,\\\"num\\\":2,\\\"drugImgUrl\\\":\\\"jfs/t1/169047/9/35636/53301/6417d2aeFbe015320/18277d1a9147b4d8.png\\\",\\\"skuId\\\":10031096521212}],\\\"shopId\\\":\\\"24815283\\\",\\\"symptomInfo\\\":\\\"甲型流感\\\",\\\"popRxDrugParamList\\\":[{\\\"drugImgUrl\\\":\\\"jfs/t1/169047/9/35636/53301/6417d2aeFbe015320/18277d1a9147b4d8.png\\\",\\\"drugNum\\\":2,\\\"price\\\":118.00,\\\"shopId\\\":\\\"11124008\\\",\\\"shopType\\\":\\\"2\\\",\\\"skuId\\\":\\\"10031096521212\\\",\\\"skuName\\\":\\\"其他  磷酸奥司他韦胶囊 75mg*8粒\\\"}],\\\"dsCartSource\\\":\\\"StoreCart\\\"}\",\n" +
                "    \"businessId\":\"B2CXG_2043490680000544_2_7300072\",\n" +
                "    \"businessIdentification\":\"1113000000\",\n" +
                "    \"businessStatus\":0,\n" +
                "    \"businessType\":5,\n" +
                "    \"cancelCode\":0,\n" +
                "    \"cancelStatus\":0,\n" +
                "    \"channel\":2,\n" +
                "    \"created\":1679478669000,\n" +
                "    \"diagLimitTimes\":30,\n" +
                "    \"diagType\":10005,\n" +
                "    \"diagnoseEndCode\":60,\n" +
                "    \"diagnoseEndReason\":\"问诊已到期，系统为您自动结束问诊\",\n" +
                "    \"diagnoseEndTime\":1679480472000,\n" +
                "    \"diagnoseStartTime\":1679478670000,\n" +
                "    \"diagnoseStatus\":11,\n" +
                "    \"diseaseDesc\":\"甲型流感;需开药:磷酸奥司他韦胶囊75mg*8粒X2。我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\",\n" +
                "    \"diseasePic\":\"\",\n" +
                "    \"docPrice\":0,\n" +
                "    \"doctorId\":219310546403,\n" +
                "    \"doctorName\":\"购药开方服务\",\n" +
                "    \"evaluated\":true,\n" +
                "    \"hasRx\":true,\n" +
                "    \"hospitalCode\":15210153608,\n" +
                "    \"hospitalName\":\"银川京东互联网医院\",\n" +
                "    \"id\":316015993,\n" +
                "    \"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessScene\\\":204,\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":824814}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"750\\\",\\\"initialLimitTimes\\\":30,\\\"isTrade\\\":12,\\\"jmiPass\\\":0,\\\"patientInitials\\\":\\\"Z\\\",\\\"patientPinyin\\\":\\\"ZSD\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"preTriageBusinessData\\\":{\\\"aiTriage\\\":\\\"2\\\",\\\"triageDepCode\\\":\\\"7300072\\\"},\\\"realDoctorName\\\":\\\"惠亚芹\\\",\\\"receptionPin\\\":\\\"jd_ingnLJpesWDE\\\",\\\"sid\\\":\\\"dyf2-343f5335d201d5247d0d578666222522\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\n" +
                "    \"innerBusinessDataInfo\":{\n" +
                "        \"autoReferral\":1,\n" +
                "        \"businessScene\":204,\n" +
                "        \"doctorAffiliationList\":[\n" +
                "            {\n" +
                "                \"affiliationName\":\"京东互医\",\n" +
                "                \"affiliation\":3,\n" +
                "                \"id\":824814\n" +
                "            }\n" +
                "        ],\n" +
                "        \"doctorPartnerData\":{\n" +
                "\n" +
                "        },\n" +
                "        \"endOrgId\":\"750\",\n" +
                "        \"initialLimitTimes\":30,\n" +
                "        \"isTrade\":12,\n" +
                "        \"jmiPass\":0,\n" +
                "        \"mediaFlag\":{\n" +
                "\n" +
                "        },\n" +
                "        \"patientInitials\":\"Z\",\n" +
                "        \"patientPinyin\":\"ZSD\",\n" +
                "        \"payTimeOut\":900,\n" +
                "        \"persistenceType\":\"1\",\n" +
                "        \"preTriageBusinessData\":{\n" +
                "            \"aiTriage\":\"2\",\n" +
                "            \"triageDepCode\":\"7300072\"\n" +
                "        },\n" +
                "        \"realDoctorName\":\"惠亚芹\",\n" +
                "        \"receptionPin\":\"jd_ingnLJpesWDE\",\n" +
                "        \"sid\":\"dyf2-343f5335d201d5247d0d578666222522\",\n" +
                "        \"sidStyle\":2,\n" +
                "        \"submitOrgId\":\"0\"\n" +
                "    },\n" +
                "    \"modified\":1682072475000,\n" +
                "    \"needRx\":true,\n" +
                "    \"orderDueSum\":0,\n" +
                "    \"orderId\":262260626524,\n" +
                "    \"orderSettlePrice\":0,\n" +
                "    \"orderSum\":0,\n" +
                "    \"orderTime\":\"2023-03-22 17:51:09\",\n" +
                "    \"orderType\":135,\n" +
                "    \"patientAgeString\":\"34岁\",\n" +
                "    \"patientBirthday\":\"1988-09-07\",\n" +
                "    \"patientId\":12604153498663,\n" +
                "    \"patientName\":\"张少笛\",\n" +
                "    \"patientPhone\":\"15901035573\",\n" +
                "    \"patientSex\":1,\n" +
                "    \"payStatus\":82,\n" +
                "    \"payTime\":\"2023-03-22 17:51:09\",\n" +
                "    \"payType\":4,\n" +
                "    \"platformDiagId\":22120421763718,\n" +
                "    \"receptionDoctorId\":279811414087,\n" +
                "    \"receptionDoctorName\":\"惠亚芹\",\n" +
                "    \"receptionDoctorPin\":\"jd_ingnLJpesWDE\",\n" +
                "    \"receptionFirstDepartmentCode\":33,\n" +
                "    \"receptionFirstDepartmentName\":\"内科\",\n" +
                "    \"receptionHospitalCode\":16011386412,\n" +
                "    \"receptionHospitalName\":\"大连金普新区惠亚芹诊所\",\n" +
                "    \"receptionSecondDepartmentCode\":7300072,\n" +
                "    \"receptionSecondDepartmentName\":\"呼吸内科\",\n" +
                "    \"receptionSkuId\":9369831,\n" +
                "    \"rxStatus\":3,\n" +
                "    \"secondDepartmentCode\":7300072,\n" +
                "    \"secondDepartmentName\":\"呼吸内科\",\n" +
                "    \"serviceType\":1,\n" +
                "    \"skuId\":9065379,\n" +
                "    \"status\":1,\n" +
                "    \"subsystemDiagSource\":13,\n" +
                "    \"tenantType\":\"JD8888\",\n" +
                "    \"topicType\":1,\n" +
                "    \"userPhone\":\"15901035573\",\n" +
                "    \"userPin\":\"ZSDLC\",\n" +
                "    \"venderId\":8888\n" +
                "}";
        QueryDiagListDTO queryDiagListDTO = JsonUtil.parseObject(aa, new TypeReference<QueryDiagListDTO>() {});
        return queryDiagListDTO;
    }

    private Map<Long, String> getorderInvoiceUrl(){
        String aa= "{275015997141:\"//myivc.jd.com/appFpzz/appIvcLand.action?orderId=275015997141&tagStr=zKDE3MjA5NiMxOTUyIzEzNSMxIzUjNSMzIzE2OTAzNzUzNjMwMDAjMCkoMDAwMCMwIzMjMCMwIzApKDApKDIp\"}";
        Map<Long, String> orderInvoiceUrl = JsonUtil.parseObject(aa, new TypeReference<Map<Long, String>>() {});
        return orderInvoiceUrl;
    }



}

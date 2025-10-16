package com.jd.newnethp.diag.front.center.diaglist.checkrule;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.util.ListDuccConfigManager;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buttoncheckimpl.ReviewButtonCheckRuleServiceImpl;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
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

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/8/1 17:31
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ReviewButtonCheckRuleTest {
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private ListDuccConfigManager listDuccConfigManager;

    @InjectMocks
    private ReviewButtonCheckRuleServiceImpl reviewButtonCheckRuleServiceImpl;
    @Test
    public void reviewButtonTest(){
        DiagOrderListItemResult diagOrderListItemResult = getDiagOrderListItemResult();
        QueryDiagListDTO queryDiagListDTO = getQueryDiagListDTO();
        PowerMockito.when(duccUtil.hasUccConfigByValue(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn("true");
        PowerMockito.when(listDuccConfigManager.getButtonShieldConfigs()).thenReturn(null);

        /**
         * 模拟有复诊按钮的场景
         */
        Boolean reviewButtonTrue = reviewButtonCheckRuleServiceImpl.checkRule(diagOrderListItemResult, queryDiagListDTO);
        System.out.println("reviewButtonTrue="+reviewButtonTrue);
        Assert.assertTrue(reviewButtonTrue);

        /**
         * 模拟无复诊按钮的场景
         */
        QueryDiagListDTO queryDiagListDTOFalse = getQueryDiagListDTOFalse();
        Boolean reviewButtonTrueFalse = reviewButtonCheckRuleServiceImpl.checkRule(diagOrderListItemResult, queryDiagListDTOFalse);
        System.out.println("reviewButtonTrueFalse="+reviewButtonTrueFalse);
        Assert.assertFalse(reviewButtonTrueFalse);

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
    private QueryDiagListDTO getQueryDiagListDTOFalse(){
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
                "    \"diagType\":40019,\n" +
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
}

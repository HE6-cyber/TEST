package com.jd.newnethp.diag.front.center.diaglist;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl.AddAgainButtonServiceImpl;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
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

import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2023/7/31 15:13
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class AddAgainButtonTest {
    @Mock
    private DuccUtil duccUtil;
    @InjectMocks
    private AddAgainButtonServiceImpl addAgainButtonServiceImpl;
    @Test
    public void addAgainButtonTest(){
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        BuildButtonParam buildButtonParam = new BuildButtonParam();

        DiagOrderListItemResult diagOrderListItemResult = getDiagOrderListItemResultFeedBack();
        buildButtonParam.setDiagOrderListItemResult(diagOrderListItemResult);
        buildButtonParam.setButtonBaseConfig(getButtonBaseConfigAddAgain());
        buildButtonParam.setJumpUrlConfigJson(getjumpUrlConfigJson());
        buildButtonParam.setParamJsonObj(getparamJsonObjAddAgin());
        addAgainButtonServiceImpl.buildButton(buildButtonParam);
        List<DiagListButtonDTO> diagListButton = diagOrderListItemResult.getDiagListButton();
        Boolean haveEvaluate = false;
        for(DiagListButtonDTO diagListButtonDTO : diagListButton){
            if("再次加入".equals(diagListButtonDTO.getButtonName())){
                haveEvaluate = true;
                break;
            }
        }
        Assert.assertTrue(haveEvaluate);
    }
    public ButtonBaseConfig getButtonBaseConfigAddAgain(){
        String aa = "{\n" +
                "    \"type\": 1,\n" +
                "    \"code\": \"addAgain\",\n" +
                "    \"desc\": \"再次加入\",\n" +
                "    \"beanName\": \"addAgainButtonService\"\n" +
                "  }";
        ButtonBaseConfig diagOrderListItemResult = JsonUtil.parseObject(aa, new TypeReference<ButtonBaseConfig>() {});
        return diagOrderListItemResult;
    }
    public JSONObject getjumpUrlConfigJson(){
        String aa = "{\n" +
                "    \"evaluateUrl\":\"https://m.healthjd.com/s/EvaluationManage/EvaluationDetail?orderId=${diagOrderListItemResult.orderId}\",\n" +
                "    \"imageTextExpertConsultationToPayBackUrl\":\"https://m.healthjd.com/s/gradedConsultation?diagId=${diagOrderListItemResult.diagId}\",\n" +
                "    \"askAgainUrl\":\"https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1\",\n" +
                "    \"careToPayBackUrl\":\"https://m.healthjd.com/s/paysuccess?diagId=${GATE_SonDiagId}\",\n" +
                "    \"quickTriageScheduleUrl\":\"https://m.healthjd.com/s/quickinquirybeforeaccept?orderId=${diagOrderListItemResult.orderId}\",\n" +
                "    \"fzAfterPayUrl\":\"https://im.healthjd.com/im/?diagId=${diagOrderListItemResult.diagId}\",\n" +
                "    \"askAgainUrl_ybdw\":\"https://laputa.healthjd.com/netph/questionAndanswer/index\",\n" +
                "    \"addAgainUrl\":\"https://m.healthjd.com/jdhHealthjd/surveyServiceDetail/followup?doctorId=${diagOrderListItemResult.doctorId}&templateId=${businessData.templateId}&skuId=${queryDiagListDTO.skuId}\",\n" +
                "    \"noWcFzAfterPayUrl\":\"https://im.healthjd.com/im/?diagId=${diagOrderListItemResult.diagId}\",\n" +
                "    \"drugTriageScheduleUrl\":\"https://m.healthjd.com/inquiry/drugInquiry?diagId=${diagOrderListItemResult.diagId}\",\n" +
                "    \"wcAfterPayUrl\":\"https://hospital.healthjd.com/smk-jd/inquiry/socket?diagId=${diagOrderListItemResult.diagId}\",\n" +
                "    \"viewMedicationNewUrl\":\"https://m.healthjd.com/s/summary?diagId=${diagOrderListItemResult.diagId}\",\n" +
                "    \"enterServiceUrl\":\"https://m.healthjd.com/s/followup/taskDetail?diagId=${queryDiagListDTO.platformDiagId}&taskGroupId=${businessData.taskGroupId}&channel=\",\n" +
                "    \"evaluateDetailUrl\":\"https://m.healthjd.com/s/EvaluationManage/MyEvaluation?orderId=${diagOrderListItemResult.orderId}\",\n" +
                "    \"reviewDiagTypeUrl\":\"https://m.healthjd.com/s/gradedConsultation?orderId=${diagOrderListItemResult.orderId}&diagId=${diagOrderListItemResult.diagId}\",\n" +
                "    \"answerDetailUrl\":\"https://laputa.healthjd.com/content/article/qadetail?diagId=#TernaryExpression{'${queryDiagListDTO.parentDiagid}'==''?'${queryDiagListDTO.platformDiagId}':'${queryDiagListDTO.parentDiagid}'}&orderId=#TernaryExpression{'${innerBusinessData.parentOrderId}'==''?'${queryDiagListDTO.orderId}':'${innerBusinessData.parentOrderId}'}\",\n" +
                "    \"privateDoctorToPayBackUrl\":\"https://m.healthjd.com/s/paysuccess?diagId=${diagOrderListItemResult.diagId}&orderId=${diagOrderListItemResult.orderId}\",\n" +
                "    \"doctorEvaluateUrl\":\"https://hospital-yf.healthjd.com/smk/consult/reviewEvaluate?orderId=${diagOrderListItemResult.orderId}&doctorId=${diagOrderListItemResult.doctorId}\",\n" +
                "    \"doctorEvaluateDetailUrl\":\"https://hospital-yf.healthjd.com/smk/consult/assessdetail?diagOrderId=${diagOrderListItemResult.orderId}\",\n" +
                "    \"viewMedicationUrl\":\"https://m.healthjd.com/s/summary?orderId=${diagOrderListItemResult.orderId}\",\n" +
                "    \"feedbackUrl\":\"https://pro.m.jd.com/mall/active/3PowYUJwLkBhLhg6WvNpyXWh6iTQ/index.html?babelChannel=ttt1&showhead=no\",\n" +
                "    \"nightFastDiagTriageScheduleUrl\":\"https://m.healthjd.com/s/wait-for-diagnosis?orderId=${diagOrderListItemResult.orderId}\",\n" +
                "    \"reviewServiceTypeUrl\":\"https://m.healthjd.com/s/addorderdetail?orderId=${diagOrderListItemResult.orderId}\",\n" +
                "    \"viewReportUrl\":\"https://m.healthjd.com/s/GradedConsultationSee?diagId=${diagOrderListItemResult.diagId}\",\n" +
                "    \"financialMemberAskAgainUrl\":\"https://m.healthjd.com/s/homedoc\",\n" +
                "    \"afterPayUrl\":\"https://m.healthjd.com/s/preInquiry?inquiryType=private_doctor&diagId=${diagOrderListItemResult.diagId}\"\n" +
                "}";
        JSONObject jumpUrlConfigJson = JsonUtil.parseObject(aa, new TypeReference<JSONObject>() {});
        return jumpUrlConfigJson;
    }
    public DiagOrderListItemResult getDiagOrderListItemResultFeedBack(){
        String aa = "{\n" +
                "    \"businessData\":\"{\\\"wxminiSource\\\":\\\"\\\",\\\"gdiagSid\\\":\\\"dyf2-f0d5a4e879ba96b8a09e9cd6542c6b58\\\",\\\"phoneCountryCode\\\":\\\"86\\\",\\\"templateId\\\":956767549342473}\",\n" +
                "    \"businessScene\":308,\n" +
                "    \"businessStatus\":0,\n" +
                "    \"businessType\":23,\n" +
                "    \"buttonList\":[\n" +
                "        \"feedback\",\n" +
                "        \"addAgain\"\n" +
                "    ],\n" +
                "    \"cancelCode\":0,\n" +
                "    \"cancelStatus\":0,\n" +
                "    \"checkInvoice\":true,\n" +
                "    \"diagId\":2224615824541471,\n" +
                "    \"diagLabelName\":\"随访服务\",\n" +
                "    \"diagListButton\":[\n" +
                "\n" +
                "    ],\n" +
                "    \"diagStatus\":11,\n" +
                "    \"diagType\":40023,\n" +
                "    \"diagnoseStatus\":11,\n" +
                "    \"diseaseDesc\":\"全部可见0721\",\n" +
                "    \"doctorHeadPortrait\":\"jfs/t1/126699/24/26074/90836/62456784E4d5e2f0c/df28b30883d7d600.jpg\",\n" +
                "    \"doctorId\":295811834465,\n" +
                "    \"doctorName\":\"测试xubin23-1\",\n" +
                "    \"extendInfo\":{\n" +
                "        \"feedbackUrl\":\"https://pro.m.jd.com/mall/active/3PowYUJwLkBhLhg6WvNpyXWh6iTQ/index.html?babelChannel=ttt1&showhead=no\",\n" +
                "        \"addAgainUrl\":\"https://m.healthjd.com/jdhHealthjd/surveyServiceDetail/followup?doctorId=295811834465&templateId=956767549342473&skuId=9745491\",\n" +
                "        \"reviewServiceTypeUrl\":\"https://m.healthjd.com/s/addorderdetail?orderId=275015997141\",\n" +
                "        \"evaluateUrl\":\"https://m.healthjd.com/s/EvaluationManage/EvaluationDetail?orderId=275015997141\",\n" +
                "        \"viewReportUrl\":\"https://m.healthjd.com/s/GradedConsultationSee?diagId=2224615824541471\",\n" +
                "        \"toPayBackUrl\":\"undefined\",\n" +
                "        \"askAgainUrl\":\"https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1\",\n" +
                "        \"enterServiceUrl\":\"https://m.healthjd.com/s/followup/taskDetail?diagId=2224615824541471&taskGroupId=&channel=\",\n" +
                "        \"evaluateDetailUrl\":\"https://m.healthjd.com/s/EvaluationManage/MyEvaluation?orderId=275015997141\",\n" +
                "        \"viewMedicationUrl\":\"https://m.healthjd.com/s/summary?orderId=275015997141\",\n" +
                "        \"toPayMiniBackUrl\":\"undefined\",\n" +
                "        \"afterPayUrl\":\"https://im.healthjd.com/im/?diagId=2224615824541471\"\n" +
                "    },\n" +
                "    \"firstDepartment\":\"内科\",\n" +
                "    \"keys\":[\n" +
                "        \"病情描述\",\n" +
                "        \"就诊人\",\n" +
                "        \"下单时间\"\n" +
                "    ],\n" +
                "    \"orderDueSum\":0.01,\n" +
                "    \"orderId\":275015997141,\n" +
                "    \"orderStatus\":\"finishDiag\",\n" +
                "    \"orderSum\":0.01,\n" +
                "    \"orderTime\":1690375363000,\n" +
                "    \"originalOrderTime\":\"2023-07-26 20:42:43\",\n" +
                "    \"patientAge\":\"32岁\",\n" +
                "    \"patientName\":\"啊所产生的\",\n" +
                "    \"patientSex\":1,\n" +
                "    \"payStatus\":82,\n" +
                "    \"professionType\":6,\n" +
                "    \"professionTypeName\":\"心理咨询师\",\n" +
                "    \"secondDepartment\":\"呼吸内科\",\n" +
                "    \"serviceType\":4,\n" +
                "    \"showOrderTime\":\"2023.07.26 20:42\",\n" +
                "    \"source\":1,\n" +
                "    \"status\":1,\n" +
                "    \"styleList\":[\n" +
                "        \"finishStamp\"\n" +
                "    ],\n" +
                "    \"tenantType\":\"JD8888\",\n" +
                "    \"triageSchedule\":2,\n" +
                "    \"values\":[\n" +
                "        \"全部可见0721\",\n" +
                "        \"啊所产生的 32岁 男\",\n" +
                "        \"2023.07.26 20:42\"\n" +
                "    ],\n" +
                "    \"venderId\":8888\n" +
                "}";
        DiagOrderListItemResult diagOrderListItemResult = JsonUtil.parseObject(aa, new TypeReference<DiagOrderListItemResult>() {});
        return diagOrderListItemResult;

    }
    public JSONObject getparamJsonObjAddAgin(){
        String aa = "{\n" +
                "    \"businessData\":{\n" +
                "        \"wxminiSource\":\"\",\n" +
                "        \"gdiagSid\":\"dyf2-f0d5a4e879ba96b8a09e9cd6542c6b58\",\n" +
                "        \"phoneCountryCode\":\"86\",\n" +
                "        \"templateId\":956767549342473\n" +
                "    },\n" +
                "    \"innerBusinessData\":{\n" +
                "        \"sidStyle\":2,\n" +
                "        \"affiliationSource\":3,\n" +
                "        \"realDoctorName\":\"测试xubin23-1\",\n" +
                "        \"persistenceType\":\"1\",\n" +
                "        \"productId\":9745491,\n" +
                "        \"patientInitials\":\"A\",\n" +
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
                "        \"receptionPin\":\"1234567890ace\",\n" +
                "        \"submitOrgId\":\"0\",\n" +
                "        \"sid\":\"dyf2-f0d5a4e879ba96b8a09e9cd6542c6b58\",\n" +
                "        \"businessScene\":308,\n" +
                "        \"sceneCode\":\"surveyPlan02\",\n" +
                "        \"price\":0.01,\n" +
                "        \"businessGraySign\":\"00000000\",\n" +
                "        \"waitDiagTime\":1440,\n" +
                "        \"affiliationBelong\":706,\n" +
                "        \"isTrade\":12,\n" +
                "        \"patientPinyin\":\"ASCSD\",\n" +
                "        \"payTimeOut\":300,\n" +
                "        \"autoReferral\":1,\n" +
                "        \"customerTags\":[\n" +
                "            24\n" +
                "        ],\n" +
                "        \"mediaFlag\":{\n" +
                "\n" +
                "        },\n" +
                "        \"initialLimitTimes\":1637\n" +
                "    },\n" +
                "    \"diagOrderListItemResult\":{\n" +
                "        \"businessData\":\"{\\\"wxminiSource\\\":\\\"\\\",\\\"gdiagSid\\\":\\\"dyf2-f0d5a4e879ba96b8a09e9cd6542c6b58\\\",\\\"phoneCountryCode\\\":\\\"86\\\",\\\"templateId\\\":956767549342473}\",\n" +
                "        \"businessScene\":308,\n" +
                "        \"businessStatus\":0,\n" +
                "        \"businessType\":23,\n" +
                "        \"buttonList\":[\n" +
                "            \"feedback\",\n" +
                "            \"addAgain\"\n" +
                "        ],\n" +
                "        \"cancelCode\":0,\n" +
                "        \"cancelStatus\":0,\n" +
                "        \"checkInvoice\":true,\n" +
                "        \"diagId\":2224615824541471,\n" +
                "        \"diagLabelName\":\"随访服务\",\n" +
                "        \"diagListButton\":[\n" +
                "\n" +
                "        ],\n" +
                "        \"diagStatus\":11,\n" +
                "        \"diagType\":40023,\n" +
                "        \"diagnoseStatus\":11,\n" +
                "        \"diseaseDesc\":\"全部可见0721\",\n" +
                "        \"doctorHeadPortrait\":\"jfs/t1/126699/24/26074/90836/62456784E4d5e2f0c/df28b30883d7d600.jpg\",\n" +
                "        \"doctorId\":295811834465,\n" +
                "        \"doctorName\":\"测试xubin23-1\",\n" +
                "        \"extendInfo\":{\n" +
                "            \"feedbackUrl\":\"https://pro.m.jd.com/mall/active/3PowYUJwLkBhLhg6WvNpyXWh6iTQ/index.html?babelChannel=ttt1&showhead=no\",\n" +
                "            \"addAgainUrl\":\"https://m.healthjd.com/jdhHealthjd/surveyServiceDetail/followup?doctorId=295811834465&templateId=956767549342473&skuId=9745491\",\n" +
                "            \"reviewServiceTypeUrl\":\"https://m.healthjd.com/s/addorderdetail?orderId=275015997141\",\n" +
                "            \"evaluateUrl\":\"https://m.healthjd.com/s/EvaluationManage/EvaluationDetail?orderId=275015997141\",\n" +
                "            \"viewReportUrl\":\"https://m.healthjd.com/s/GradedConsultationSee?diagId=2224615824541471\",\n" +
                "            \"toPayBackUrl\":\"undefined\",\n" +
                "            \"askAgainUrl\":\"https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1\",\n" +
                "            \"enterServiceUrl\":\"https://m.healthjd.com/s/followup/taskDetail?diagId=2224615824541471&taskGroupId=&channel=\",\n" +
                "            \"evaluateDetailUrl\":\"https://m.healthjd.com/s/EvaluationManage/MyEvaluation?orderId=275015997141\",\n" +
                "            \"viewMedicationUrl\":\"https://m.healthjd.com/s/summary?orderId=275015997141\",\n" +
                "            \"toPayMiniBackUrl\":\"undefined\",\n" +
                "            \"afterPayUrl\":\"https://im.healthjd.com/im/?diagId=2224615824541471\"\n" +
                "        },\n" +
                "        \"firstDepartment\":\"内科\",\n" +
                "        \"keys\":[\n" +
                "            \"病情描述\",\n" +
                "            \"就诊人\",\n" +
                "            \"下单时间\"\n" +
                "        ],\n" +
                "        \"orderDueSum\":0.01,\n" +
                "        \"orderId\":275015997141,\n" +
                "        \"orderStatus\":\"finishDiag\",\n" +
                "        \"orderSum\":0.01,\n" +
                "        \"orderTime\":1690375363000,\n" +
                "        \"originalOrderTime\":\"2023-07-26 20:42:43\",\n" +
                "        \"patientAge\":\"32岁\",\n" +
                "        \"patientName\":\"啊所产生的\",\n" +
                "        \"patientSex\":1,\n" +
                "        \"payStatus\":82,\n" +
                "        \"professionType\":6,\n" +
                "        \"professionTypeName\":\"心理咨询师\",\n" +
                "        \"secondDepartment\":\"呼吸内科\",\n" +
                "        \"serviceType\":4,\n" +
                "        \"showOrderTime\":\"2023.07.26 20:42\",\n" +
                "        \"source\":1,\n" +
                "        \"status\":1,\n" +
                "        \"styleList\":[\n" +
                "            \"finishStamp\"\n" +
                "        ],\n" +
                "        \"tenantType\":\"JD8888\",\n" +
                "        \"triageSchedule\":2,\n" +
                "        \"values\":[\n" +
                "            \"全部可见0721\",\n" +
                "            \"啊所产生的 32岁 男\",\n" +
                "            \"2023.07.26 20:42\"\n" +
                "        ],\n" +
                "        \"venderId\":8888\n" +
                "    },\n" +
                "    \"queryDiagListDTO\":{\n" +
                "        \"businessData\":\"{\\\"wxminiSource\\\":\\\"\\\",\\\"gdiagSid\\\":\\\"dyf2-f0d5a4e879ba96b8a09e9cd6542c6b58\\\",\\\"phoneCountryCode\\\":\\\"86\\\",\\\"templateId\\\":956767549342473}\",\n" +
                "        \"businessIdentification\":\"0000000000\",\n" +
                "        \"businessStatus\":0,\n" +
                "        \"businessType\":23,\n" +
                "        \"cancelCode\":0,\n" +
                "        \"cancelStatus\":0,\n" +
                "        \"channel\":3,\n" +
                "        \"created\":1690375363000,\n" +
                "        \"diagLimitTimes\":1637,\n" +
                "        \"diagType\":40023,\n" +
                "        \"diagnoseEndCode\":21,\n" +
                "        \"diagnoseEndReason\":\"完成诊断\",\n" +
                "        \"diagnoseEndTime\":1690375444000,\n" +
                "        \"diagnoseStartTime\":1690375378000,\n" +
                "        \"diagnoseStatus\":11,\n" +
                "        \"diseaseDesc\":\"全部可见0721\",\n" +
                "        \"docPrice\":0.01,\n" +
                "        \"doctorId\":295811834465,\n" +
                "        \"doctorName\":\"测试xubin23-1\",\n" +
                "        \"doctorPin\":\"1234567890ace\",\n" +
                "        \"evaluated\":false,\n" +
                "        \"firstDepartmentCode\":33,\n" +
                "        \"firstDepartmentName\":\"内科\",\n" +
                "        \"hasRx\":false,\n" +
                "        \"hospitalCode\":15010071604,\n" +
                "        \"hospitalName\":\"中国医学科学院北京协和医院\",\n" +
                "        \"id\":371041622,\n" +
                "        \"innerBusinessData\":\"{\\\"affiliationBelong\\\":706,\\\"affiliationSource\\\":3,\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":308,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1078876},{\\\"affiliationName\\\":\\\"慧坤和\\\",\\\"affiliation\\\":63,\\\"id\\\":1119715},{\\\"affiliationName\\\":\\\"袋鼠健康\\\",\\\"affiliation\\\":64,\\\"id\\\":1228891},{\\\"affiliationName\\\":\\\"360健康\\\",\\\"affiliation\\\":70,\\\"id\\\":1228892},{\\\"affiliationName\\\":\\\"搜狗项目\\\",\\\"affiliation\\\":40,\\\"id\\\":1228894},{\\\"affiliationName\\\":\\\"名医汇\\\",\\\"affiliation\\\":28,\\\"id\\\":1228895},{\\\"affiliationName\\\":\\\"成都快购科技有限公司\\\",\\\"affiliation\\\":428,\\\"id\\\":1229003},{\\\"affiliationName\\\":\\\"不老一族网络科技有限公司\\\",\\\"affiliation\\\":417,\\\"id\\\":1229004},{\\\"affiliationName\\\":\\\"上海助医信息网络有限公司\\\",\\\"affiliation\\\":416,\\\"id\\\":1229005},{\\\"affiliationName\\\":\\\"灵锡互联网（无锡）有限公司\\\",\\\"affiliation\\\":415,\\\"id\\\":1229006},{\\\"affiliationName\\\":\\\"播种网\\\",\\\"affiliation\\\":405,\\\"id\\\":1229007},{\\\"affiliationName\\\":\\\"泰康\\\",\\\"affiliation\\\":249,\\\"id\\\":1229008},{\\\"affiliationName\\\":\\\"浙江健康导航\\\",\\\"affiliation\\\":248,\\\"id\\\":1229009},{\\\"affiliationName\\\":\\\"轻松健康\\\",\\\"affiliation\\\":58,\\\"id\\\":1229010},{\\\"affiliationName\\\":\\\"百度\\\",\\\"affiliation\\\":4,\\\"id\\\":1229011},{\\\"affiliationName\\\":\\\"人民日报\\\",\\\"affiliation\\\":2,\\\"id\\\":1229012},{\\\"affiliationName\\\":\\\"华为软件技术有限公司\\\",\\\"affiliation\\\":438,\\\"id\\\":1389713},{\\\"affiliationName\\\":\\\"南昌妙正信息技术有限公司（大众养生网）\\\",\\\"affiliation\\\":436,\\\"id\\\":1389714},{\\\"affiliationName\\\":\\\"武汉积缕科技有限公司（问大夫）\\\",\\\"affiliation\\\":434,\\\"id\\\":1389715},{\\\"affiliationName\\\":\\\"腾讯医疗健康(深圳)有限公司\\\",\\\"affiliation\\\":722,\\\"id\\\":1468269},{\\\"affiliationName\\\":\\\"北京如易行科技有限公司（亿通行）\\\",\\\"affiliation\\\":460,\\\"id\\\":1468524},{\\\"affiliationName\\\":\\\"深圳三代人科技有限公司（小豆苗）\\\",\\\"affiliation\\\":459,\\\"id\\\":1468525},{\\\"affiliationName\\\":\\\"四川名医\\\",\\\"affiliation\\\":450,\\\"id\\\":1468526},{\\\"affiliationName\\\":\\\"北京近颐科技有限公司\\\",\\\"affiliation\\\":743,\\\"id\\\":1474615},{\\\"affiliationName\\\":\\\"海南康普云科技有限公司\\\",\\\"affiliation\\\":742,\\\"id\\\":1474616},{\\\"affiliationName\\\":\\\"闻康集团股份有限公司\\\",\\\"affiliation\\\":741,\\\"id\\\":1474617},{\\\"affiliationName\\\":\\\"北京众鸣世纪科技有限公司\\\",\\\"affiliation\\\":728,\\\"id\\\":1474618}],\\\"doctorPartnerData\\\":{},\\\"initialLimitTimes\\\":1637,\\\"isTrade\\\":12,\\\"mediaFlag\\\":{},\\\"patientInitials\\\":\\\"A\\\",\\\"patientPinyin\\\":\\\"ASCSD\\\",\\\"payTimeOut\\\":300,\\\"persistenceType\\\":\\\"1\\\",\\\"price\\\":0.01,\\\"productId\\\":9745491,\\\"realDoctorName\\\":\\\"测试xubin23-1\\\",\\\"receptionPin\\\":\\\"1234567890ace\\\",\\\"sceneCode\\\":\\\"surveyPlan02\\\",\\\"sid\\\":\\\"dyf2-f0d5a4e879ba96b8a09e9cd6542c6b58\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\",\\\"waitDiagTime\\\":1440}\",\n" +
                "        \"innerBusinessDataInfo\":{\n" +
                "            \"affiliationBelong\":706,\n" +
                "            \"affiliationSource\":3,\n" +
                "            \"autoReferral\":1,\n" +
                "            \"businessGraySign\":\"00000000\",\n" +
                "            \"businessScene\":308,\n" +
                "            \"customerTags\":[\n" +
                "                24\n" +
                "            ],\n" +
                "            \"doctorAffiliationList\":[\n" +
                "                {\n" +
                "                    \"affiliationName\":\"京东互医\",\n" +
                "                    \"affiliation\":3,\n" +
                "                    \"id\":1078876\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"慧坤和\",\n" +
                "                    \"affiliation\":63,\n" +
                "                    \"id\":1119715\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"袋鼠健康\",\n" +
                "                    \"affiliation\":64,\n" +
                "                    \"id\":1228891\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"360健康\",\n" +
                "                    \"affiliation\":70,\n" +
                "                    \"id\":1228892\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"搜狗项目\",\n" +
                "                    \"affiliation\":40,\n" +
                "                    \"id\":1228894\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"名医汇\",\n" +
                "                    \"affiliation\":28,\n" +
                "                    \"id\":1228895\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"成都快购科技有限公司\",\n" +
                "                    \"affiliation\":428,\n" +
                "                    \"id\":1229003\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"不老一族网络科技有限公司\",\n" +
                "                    \"affiliation\":417,\n" +
                "                    \"id\":1229004\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"上海助医信息网络有限公司\",\n" +
                "                    \"affiliation\":416,\n" +
                "                    \"id\":1229005\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"灵锡互联网（无锡）有限公司\",\n" +
                "                    \"affiliation\":415,\n" +
                "                    \"id\":1229006\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"播种网\",\n" +
                "                    \"affiliation\":405,\n" +
                "                    \"id\":1229007\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"泰康\",\n" +
                "                    \"affiliation\":249,\n" +
                "                    \"id\":1229008\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"浙江健康导航\",\n" +
                "                    \"affiliation\":248,\n" +
                "                    \"id\":1229009\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"轻松健康\",\n" +
                "                    \"affiliation\":58,\n" +
                "                    \"id\":1229010\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"百度\",\n" +
                "                    \"affiliation\":4,\n" +
                "                    \"id\":1229011\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"人民日报\",\n" +
                "                    \"affiliation\":2,\n" +
                "                    \"id\":1229012\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"华为软件技术有限公司\",\n" +
                "                    \"affiliation\":438,\n" +
                "                    \"id\":1389713\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"南昌妙正信息技术有限公司（大众养生网）\",\n" +
                "                    \"affiliation\":436,\n" +
                "                    \"id\":1389714\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"武汉积缕科技有限公司（问大夫）\",\n" +
                "                    \"affiliation\":434,\n" +
                "                    \"id\":1389715\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"腾讯医疗健康(深圳)有限公司\",\n" +
                "                    \"affiliation\":722,\n" +
                "                    \"id\":1468269\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"北京如易行科技有限公司（亿通行）\",\n" +
                "                    \"affiliation\":460,\n" +
                "                    \"id\":1468524\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"深圳三代人科技有限公司（小豆苗）\",\n" +
                "                    \"affiliation\":459,\n" +
                "                    \"id\":1468525\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"四川名医\",\n" +
                "                    \"affiliation\":450,\n" +
                "                    \"id\":1468526\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"北京近颐科技有限公司\",\n" +
                "                    \"affiliation\":743,\n" +
                "                    \"id\":1474615\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"海南康普云科技有限公司\",\n" +
                "                    \"affiliation\":742,\n" +
                "                    \"id\":1474616\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"闻康集团股份有限公司\",\n" +
                "                    \"affiliation\":741,\n" +
                "                    \"id\":1474617\n" +
                "                },\n" +
                "                {\n" +
                "                    \"affiliationName\":\"北京众鸣世纪科技有限公司\",\n" +
                "                    \"affiliation\":728,\n" +
                "                    \"id\":1474618\n" +
                "                }\n" +
                "            ],\n" +
                "            \"doctorPartnerData\":{\n" +
                "\n" +
                "            },\n" +
                "            \"initialLimitTimes\":1637,\n" +
                "            \"isTrade\":12,\n" +
                "            \"mediaFlag\":{\n" +
                "\n" +
                "            },\n" +
                "            \"patientInitials\":\"A\",\n" +
                "            \"patientPinyin\":\"ASCSD\",\n" +
                "            \"payTimeOut\":300,\n" +
                "            \"persistenceType\":\"1\",\n" +
                "            \"price\":0.01,\n" +
                "            \"productId\":9745491,\n" +
                "            \"realDoctorName\":\"测试xubin23-1\",\n" +
                "            \"receptionPin\":\"1234567890ace\",\n" +
                "            \"sceneCode\":\"surveyPlan02\",\n" +
                "            \"sid\":\"dyf2-f0d5a4e879ba96b8a09e9cd6542c6b58\",\n" +
                "            \"sidStyle\":2,\n" +
                "            \"submitOrgId\":\"0\",\n" +
                "            \"waitDiagTime\":1440\n" +
                "        },\n" +
                "        \"modified\":1690375444000,\n" +
                "        \"needRx\":false,\n" +
                "        \"orderDueSum\":0.01,\n" +
                "        \"orderId\":275015997141,\n" +
                "        \"orderSettlePrice\":0,\n" +
                "        \"orderSum\":0.01,\n" +
                "        \"orderTime\":\"2023-07-26 20:42:43\",\n" +
                "        \"orderType\":135,\n" +
                "        \"patientAgeString\":\"32岁\",\n" +
                "        \"patientBirthday\":\"1991-01-01\",\n" +
                "        \"patientId\":12754167094902,\n" +
                "        \"patientName\":\"啊所产生的\",\n" +
                "        \"patientPhone\":\"15901035573\",\n" +
                "        \"patientSex\":1,\n" +
                "        \"payStatus\":82,\n" +
                "        \"payTime\":\"2023-07-26 20:42:56\",\n" +
                "        \"payType\":4,\n" +
                "        \"platformDiagId\":2224615824541471,\n" +
                "        \"receptionDoctorId\":295811834465,\n" +
                "        \"receptionDoctorName\":\"测试xubin23-1\",\n" +
                "        \"receptionDoctorPin\":\"1234567890ace\",\n" +
                "        \"receptionFirstDepartmentCode\":33,\n" +
                "        \"receptionFirstDepartmentName\":\"内科\",\n" +
                "        \"receptionHospitalCode\":15010071604,\n" +
                "        \"receptionHospitalName\":\"中国医学科学院北京协和医院\",\n" +
                "        \"receptionSecondDepartmentCode\":7300072,\n" +
                "        \"receptionSecondDepartmentName\":\"呼吸内科\",\n" +
                "        \"receptionSkuId\":9745491,\n" +
                "        \"rxStatus\":0,\n" +
                "        \"secondDepartmentCode\":7300072,\n" +
                "        \"secondDepartmentName\":\"呼吸内科\",\n" +
                "        \"serviceType\":4,\n" +
                "        \"skuId\":9745491,\n" +
                "        \"status\":1,\n" +
                "        \"subsystemDiagSource\":1,\n" +
                "        \"tenantType\":\"JD8888\",\n" +
                "        \"topicType\":2,\n" +
                "        \"userPhone\":\"15901035573\",\n" +
                "        \"userPin\":\"ZSDLC\",\n" +
                "        \"venderId\":8888\n" +
                "    }\n" +
                "}";
        JSONObject paramJsonObj = JsonUtil.parseObject(aa, new TypeReference<JSONObject>() {});
        return paramJsonObj;
    }


}

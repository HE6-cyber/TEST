package com.jd.newnethp.diag.front.center.diaglist;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagListButtonDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiagOrderListItemResult;
import com.jd.newnethp.diag.front.center.service.commonlist.dto.coreconfig.ButtonBaseConfig;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl.ReviewButtonServiceImpl;
import com.jd.newnethp.diag.front.center.service.diaglist.buildbutton.buildbuttonimpl.ShowRxButtonServiceImpl;
import com.jd.newnethp.diag.front.center.service.diaglist.dto.BuildButtonParam;
import com.jd.newnethp.diag.front.center.service.rpc.rxcenter.impl.RxCenterPatientExportServiceRpcImpl;
import com.jd.pop.nethp.auditrx.export.dto.DiagListQueryDrugDTO;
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
 * @date 2023/8/1 18:25
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class ShowRxButtonTest {
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private RxCenterPatientExportServiceRpcImpl rxCenterPatientExportServiceRpcImpl;
    @InjectMocks
    private ShowRxButtonServiceImpl showRxButtonServiceImpl;
    @Test
    public void enterDiagButtonTest(){
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        PowerMockito.when(rxCenterPatientExportServiceRpcImpl.queryDrugDTOByTenantType(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(getDiagListQueryDrugDTO());
        BuildButtonParam buildButtonParam = new BuildButtonParam();
        DiagOrderListItemResult diagOrderListItemResult = getDiagOrderListItemResult();
        buildButtonParam.setDiagOrderListItemResult(diagOrderListItemResult);
        buildButtonParam.setButtonBaseConfig(getButtonBaseConfigReview());
        buildButtonParam.setJumpUrlConfigJson(getjumpUrlConfigJson());
        buildButtonParam.setParamJsonObj(getparamJsonObj());

        showRxButtonServiceImpl.buildButton(buildButtonParam);
        List<DiagListButtonDTO> diagListButton = diagOrderListItemResult.getDiagListButton();
        System.out.println(JsonUtil.toJSONString(diagListButton));
        Boolean haveEvaluate = false;
        for(DiagListButtonDTO diagListButtonDTO : diagListButton){
            if("查看用药".equals(diagListButtonDTO.getButtonName())){
                haveEvaluate = true;
                break;
            }
        }
        Assert.assertTrue(haveEvaluate);
    }

    public DiagListQueryDrugDTO getDiagListQueryDrugDTO(){
        DiagListQueryDrugDTO jumpUrlConfigJson = new DiagListQueryDrugDTO();
        jumpUrlConfigJson.setTenantType("JD8888");
        jumpUrlConfigJson.setUrl("https://m.healthjd.com/s/my/prescribe/detail?diagId=80383399693622");
        return jumpUrlConfigJson;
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
    public ButtonBaseConfig getButtonBaseConfigReview(){
        String aa = "{\n" +
                "    \"sort\": 7,\n" +
                "    \"code\": \"showRx\",\n" +
                "    \"checkRule\": [\n" +
                "      \"showRxButtonCheckRule\"\n" +
                "    ],\n" +
                "    \"desc\": \"查看用药\",\n" +
                "    \"beanName\": \"showRxButtonService\"\n" +
                "  }";
        ButtonBaseConfig diagOrderListItemResult = JsonUtil.parseObject(aa, new TypeReference<ButtonBaseConfig>() {});
        return diagOrderListItemResult;
    }
    public DiagOrderListItemResult getDiagOrderListItemResult(){
        String aa = "{\n" +
                "    \"businessData\":\"{\\\"phoneCountryCode\\\":\\\"86\\\",\\\"merchantId\\\":\\\"12541224\\\",\\\"businessB2cKey\\\":\\\"2040527250000217\\\",\\\"drugSkuInfos\\\":[{\\\"skuName\\\":\\\"石药 琦昕 磷酸奥司他韦胶囊 75mg*10粒/盒 成人和1岁及1岁以上儿童的甲型和乙型流感治疗 2盒\\\",\\\"price\\\":236.00,\\\"num\\\":1,\\\"drugImgUrl\\\":\\\"jfs/t1/97092/5/38225/118452/64141695F7923a5e9/c9a1c630d6053872.jpg\\\",\\\"skuId\\\":10069817369429}],\\\"symptomInfo\\\":\\\"甲型流感\\\",\\\"popRxDrugParamList\\\":[{\\\"drugImgUrl\\\":\\\"jfs/t1/97092/5/38225/118452/64141695F7923a5e9/c9a1c630d6053872.jpg\\\",\\\"drugNum\\\":2,\\\"price\\\":236.00,\\\"shopId\\\":\\\"12541224\\\",\\\"shopType\\\":\\\"2\\\",\\\"skuId\\\":\\\"10069817369429\\\",\\\"skuName\\\":\\\"石药 琦昕 磷酸奥司他韦胶囊 75mg*10粒/盒 成人和1岁及1岁以上儿童的甲型和乙型流感治疗 2盒\\\",\\\"specialMark\\\":\\\"{\\\\\\\"buyNum\\\\\\\":1,\\\\\\\"suitNum\\\\\\\":2}\\\"}]}\",\n" +
                "    \"businessScene\":203,\n" +
                "    \"businessStatus\":0,\n" +
                "    \"businessType\":4,\n" +
                "    \"buttonList\":[\n" +
                "        \"delete\",\n" +
                "        \"showRx\",\n" +
                "        \"evaluateDetail\",\n" +
                "        \"review\",\n" +
                "        \"visiable\"\n" +
                "    ],\n" +
                "    \"cancelCode\":0,\n" +
                "    \"cancelStatus\":0,\n" +
                "    \"checkInvoice\":true,\n" +
                "    \"diagId\":80383399693622,\n" +
                "    \"diagLabelName\":\"图文问诊\",\n" +
                "    \"diagListButton\":[\n" +
                "        {\n" +
                "            \"buttonName\":\"删除订单\",\n" +
                "            \"code\":\"delete\",\n" +
                "            \"desc\":\"删除订单\",\n" +
                "            \"sort\":8,\n" +
                "            \"type\":3\n" +
                "        },\n" +
                "        {\n" +
                "            \"buttonName\":\"评价详情\",\n" +
                "            \"code\":\"evaluateDetailUrl\",\n" +
                "            \"desc\":\"查看评价详情\",\n" +
                "            \"jumpUrl\":\"https://m.healthjd.com/s/EvaluationManage/MyEvaluation?orderId=263671703139\",\n" +
                "            \"sort\":5,\n" +
                "            \"type\":1\n" +
                "        }\n" +
                "    ],\n" +
                "    \"diagStatus\":11,\n" +
                "    \"diagType\":10004,\n" +
                "    \"diagnoseStatus\":11,\n" +
                "    \"diseaseDesc\":\"甲型流感;需开药:磷酸奥司他韦胶囊75mg*10粒X1。我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\",\n" +
                "    \"doctorHeadPortrait\":\"jfs/t1/92218/40/32963/29130/63722c10E09e6a087/36ef1aee7a0df27e.jpg\",\n" +
                "    \"doctorId\":351012764734,\n" +
                "    \"doctorName\":\"邵庆华\",\n" +
                "    \"extendInfo\":{\n" +
                "        \"evaluateUrl\":\"https://m.healthjd.com/s/EvaluationManage/EvaluationDetail?orderId=263671703139\",\n" +
                "        \"viewReportUrl\":\"https://m.healthjd.com/s/GradedConsultationSee?diagId=80383399693622\",\n" +
                "        \"toPayBackUrl\":\"undefined\",\n" +
                "        \"askAgainUrl\":\"https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1\",\n" +
                "        \"evaluateDetailUrl\":\"https://m.healthjd.com/s/EvaluationManage/MyEvaluation?orderId=263671703139\",\n" +
                "        \"viewMedicationUrl\":\"https://m.healthjd.com/s/summary?orderId=263671703139\",\n" +
                "        \"toPayMiniBackUrl\":\"undefined\",\n" +
                "        \"afterPayUrl\":\"https://im.healthjd.com/im/?diagId=80383399693622\"\n" +
                "    },\n" +
                "    \"firstDepartment\":\"全科\",\n" +
                "    \"keys\":[\n" +
                "        \"病情描述\",\n" +
                "        \"就诊人\",\n" +
                "        \"下单时间\"\n" +
                "    ],\n" +
                "    \"orderDueSum\":0,\n" +
                "    \"orderId\":263671703139,\n" +
                "    \"orderStatus\":\"finishDiag\",\n" +
                "    \"orderSum\":0,\n" +
                "    \"orderTime\":1679182326000,\n" +
                "    \"originalOrderTime\":\"2023-03-19 07:32:06\",\n" +
                "    \"patientAge\":\"34岁\",\n" +
                "    \"patientName\":\"张少笛\",\n" +
                "    \"patientSex\":1,\n" +
                "    \"payStatus\":82,\n" +
                "    \"professionType\":1,\n" +
                "    \"professionTypeName\":\"医生\",\n" +
                "    \"secondDepartment\":\"全科\",\n" +
                "    \"serviceType\":1,\n" +
                "    \"showOrderTime\":\"2023.03.19 07:32\",\n" +
                "    \"source\":11,\n" +
                "    \"status\":1,\n" +
                "    \"styleList\":[\n" +
                "        \"finishStamp\"\n" +
                "    ],\n" +
                "    \"tenantType\":\"JD8888\",\n" +
                "    \"triageSchedule\":2,\n" +
                "    \"values\":[\n" +
                "        \"甲型流感;需开药:磷酸奥司他韦胶囊75mg*10粒X1。我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\",\n" +
                "        \"张少笛 34岁 男\",\n" +
                "        \"2023.03.19 07:32\"\n" +
                "    ],\n" +
                "    \"venderId\":8888\n" +
                "}";
        DiagOrderListItemResult diagOrderListItemResult = JsonUtil.parseObject(aa, new TypeReference<DiagOrderListItemResult>() {});
        return diagOrderListItemResult;

    }

    public JSONObject getparamJsonObj(){
        String aa = "{\n" +
                "    \"businessData\":{\n" +
                "        \"phoneCountryCode\":\"86\",\n" +
                "        \"merchantId\":\"12541224\",\n" +
                "        \"businessB2cKey\":\"2040527250000217\",\n" +
                "        \"drugSkuInfos\":[\n" +
                "            {\n" +
                "                \"skuName\":\"石药 琦昕 磷酸奥司他韦胶囊 75mg*10粒/盒 成人和1岁及1岁以上儿童的甲型和乙型流感治疗 2盒\",\n" +
                "                \"price\":236,\n" +
                "                \"num\":1,\n" +
                "                \"drugImgUrl\":\"jfs/t1/97092/5/38225/118452/64141695F7923a5e9/c9a1c630d6053872.jpg\",\n" +
                "                \"skuId\":10069817369429\n" +
                "            }\n" +
                "        ],\n" +
                "        \"symptomInfo\":\"甲型流感\",\n" +
                "        \"popRxDrugParamList\":[\n" +
                "            {\n" +
                "                \"skuName\":\"石药 琦昕 磷酸奥司他韦胶囊 75mg*10粒/盒 成人和1岁及1岁以上儿童的甲型和乙型流感治疗 2盒\",\n" +
                "                \"price\":236,\n" +
                "                \"drugImgUrl\":\"jfs/t1/97092/5/38225/118452/64141695F7923a5e9/c9a1c630d6053872.jpg\",\n" +
                "                \"specialMark\":\"{\\\"buyNum\\\":1,\\\"suitNum\\\":2}\",\n" +
                "                \"shopId\":\"12541224\",\n" +
                "                \"shopType\":\"2\",\n" +
                "                \"drugNum\":2,\n" +
                "                \"skuId\":\"10069817369429\"\n" +
                "            }\n" +
                "        ]\n" +
                "    },\n" +
                "    \"innerBusinessData\":{\n" +
                "        \"sidStyle\":2,\n" +
                "        \"realDoctorName\":\"邵庆华\",\n" +
                "        \"persistenceType\":\"3\",\n" +
                "        \"productId\":9056619,\n" +
                "        \"patientInitials\":\"Z\",\n" +
                "        \"doctorAffiliationList\":[\n" +
                "            {\n" +
                "                \"affiliationName\":\"京东互医\",\n" +
                "                \"affiliation\":3,\n" +
                "                \"id\":20738\n" +
                "            }\n" +
                "        ],\n" +
                "        \"doctorPartnerData\":{\n" +
                "\n" +
                "        },\n" +
                "        \"preTriageBusinessData\":{\n" +
                "            \"aiTriage\":\"2\",\n" +
                "            \"triageDepCode\":\"7300072\"\n" +
                "        },\n" +
                "        \"receptionPin\":\"jd_ciRKGFxffbCu\",\n" +
                "        \"submitOrgId\":\"0\",\n" +
                "        \"sid\":\"dyf2-4a9eca7f4f11113372b1db3a2b75e84a\",\n" +
                "        \"businessScene\":203,\n" +
                "        \"endOrgId\":\"750\",\n" +
                "        \"jmiPass\":0,\n" +
                "        \"sceneCode\":\"basic\",\n" +
                "        \"businessGraySign\":\"00000000\",\n" +
                "        \"isTrade\":12,\n" +
                "        \"patientPinyin\":\"ZSD\",\n" +
                "        \"payTimeOut\":900,\n" +
                "        \"autoReferral\":1,\n" +
                "        \"customerTags\":[\n" +
                "\n" +
                "        ],\n" +
                "        \"initialLimitTimes\":30\n" +
                "    },\n" +
                "    \"diagOrderListItemResult\":{\n" +
                "        \"businessData\":\"{\\\"phoneCountryCode\\\":\\\"86\\\",\\\"merchantId\\\":\\\"12541224\\\",\\\"businessB2cKey\\\":\\\"2040527250000217\\\",\\\"drugSkuInfos\\\":[{\\\"skuName\\\":\\\"石药 琦昕 磷酸奥司他韦胶囊 75mg*10粒/盒 成人和1岁及1岁以上儿童的甲型和乙型流感治疗 2盒\\\",\\\"price\\\":236.00,\\\"num\\\":1,\\\"drugImgUrl\\\":\\\"jfs/t1/97092/5/38225/118452/64141695F7923a5e9/c9a1c630d6053872.jpg\\\",\\\"skuId\\\":10069817369429}],\\\"symptomInfo\\\":\\\"甲型流感\\\",\\\"popRxDrugParamList\\\":[{\\\"drugImgUrl\\\":\\\"jfs/t1/97092/5/38225/118452/64141695F7923a5e9/c9a1c630d6053872.jpg\\\",\\\"drugNum\\\":2,\\\"price\\\":236.00,\\\"shopId\\\":\\\"12541224\\\",\\\"shopType\\\":\\\"2\\\",\\\"skuId\\\":\\\"10069817369429\\\",\\\"skuName\\\":\\\"石药 琦昕 磷酸奥司他韦胶囊 75mg*10粒/盒 成人和1岁及1岁以上儿童的甲型和乙型流感治疗 2盒\\\",\\\"specialMark\\\":\\\"{\\\\\\\"buyNum\\\\\\\":1,\\\\\\\"suitNum\\\\\\\":2}\\\"}]}\",\n" +
                "        \"businessScene\":203,\n" +
                "        \"businessStatus\":0,\n" +
                "        \"businessType\":4,\n" +
                "        \"buttonList\":[\n" +
                "            \"delete\",\n" +
                "            \"showRx\",\n" +
                "            \"evaluateDetail\",\n" +
                "            \"review\",\n" +
                "            \"visiable\"\n" +
                "        ],\n" +
                "        \"cancelCode\":0,\n" +
                "        \"cancelStatus\":0,\n" +
                "        \"checkInvoice\":true,\n" +
                "        \"diagId\":80383399693622,\n" +
                "        \"diagLabelName\":\"图文问诊\",\n" +
                "        \"diagListButton\":[\n" +
                "            {\n" +
                "                \"buttonName\":\"删除订单\",\n" +
                "                \"code\":\"delete\",\n" +
                "                \"desc\":\"删除订单\",\n" +
                "                \"sort\":8,\n" +
                "                \"type\":3\n" +
                "            },\n" +
                "            {\n" +
                "                \"buttonName\":\"评价详情\",\n" +
                "                \"code\":\"evaluateDetailUrl\",\n" +
                "                \"desc\":\"查看评价详情\",\n" +
                "                \"jumpUrl\":\"https://m.healthjd.com/s/EvaluationManage/MyEvaluation?orderId=263671703139\",\n" +
                "                \"sort\":5,\n" +
                "                \"type\":1\n" +
                "            }\n" +
                "        ],\n" +
                "        \"diagStatus\":11,\n" +
                "        \"diagType\":10004,\n" +
                "        \"diagnoseStatus\":11,\n" +
                "        \"diseaseDesc\":\"甲型流感;需开药:磷酸奥司他韦胶囊75mg*10粒X1。我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\",\n" +
                "        \"doctorHeadPortrait\":\"jfs/t1/92218/40/32963/29130/63722c10E09e6a087/36ef1aee7a0df27e.jpg\",\n" +
                "        \"doctorId\":351012764734,\n" +
                "        \"doctorName\":\"邵庆华\",\n" +
                "        \"extendInfo\":{\n" +
                "            \"evaluateUrl\":\"https://m.healthjd.com/s/EvaluationManage/EvaluationDetail?orderId=263671703139\",\n" +
                "            \"viewReportUrl\":\"https://m.healthjd.com/s/GradedConsultationSee?diagId=80383399693622\",\n" +
                "            \"toPayBackUrl\":\"undefined\",\n" +
                "            \"askAgainUrl\":\"https://m.healthjd.com/s/preInquiry?quickAnswer=true&sourceId=1\",\n" +
                "            \"evaluateDetailUrl\":\"https://m.healthjd.com/s/EvaluationManage/MyEvaluation?orderId=263671703139\",\n" +
                "            \"viewMedicationUrl\":\"https://m.healthjd.com/s/summary?orderId=263671703139\",\n" +
                "            \"toPayMiniBackUrl\":\"undefined\",\n" +
                "            \"afterPayUrl\":\"https://im.healthjd.com/im/?diagId=80383399693622\"\n" +
                "        },\n" +
                "        \"firstDepartment\":\"全科\",\n" +
                "        \"keys\":[\n" +
                "            \"病情描述\",\n" +
                "            \"就诊人\",\n" +
                "            \"下单时间\"\n" +
                "        ],\n" +
                "        \"orderDueSum\":0,\n" +
                "        \"orderId\":263671703139,\n" +
                "        \"orderStatus\":\"finishDiag\",\n" +
                "        \"orderSum\":0,\n" +
                "        \"orderTime\":1679182326000,\n" +
                "        \"originalOrderTime\":\"2023-03-19 07:32:06\",\n" +
                "        \"patientAge\":\"34岁\",\n" +
                "        \"patientName\":\"张少笛\",\n" +
                "        \"patientSex\":1,\n" +
                "        \"payStatus\":82,\n" +
                "        \"professionType\":1,\n" +
                "        \"professionTypeName\":\"医生\",\n" +
                "        \"secondDepartment\":\"全科\",\n" +
                "        \"serviceType\":1,\n" +
                "        \"showOrderTime\":\"2023.03.19 07:32\",\n" +
                "        \"source\":11,\n" +
                "        \"status\":1,\n" +
                "        \"styleList\":[\n" +
                "            \"finishStamp\"\n" +
                "        ],\n" +
                "        \"tenantType\":\"JD8888\",\n" +
                "        \"triageSchedule\":2,\n" +
                "        \"values\":[\n" +
                "            \"甲型流感;需开药:磷酸奥司他韦胶囊75mg*10粒X1。我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\",\n" +
                "            \"张少笛 34岁 男\",\n" +
                "            \"2023.03.19 07:32\"\n" +
                "        ],\n" +
                "        \"venderId\":8888\n" +
                "    },\n" +
                "    \"queryDiagListDTO\":{\n" +
                "        \"businessData\":\"{\\\"phoneCountryCode\\\":\\\"86\\\",\\\"merchantId\\\":\\\"12541224\\\",\\\"businessB2cKey\\\":\\\"2040527250000217\\\",\\\"drugSkuInfos\\\":[{\\\"skuName\\\":\\\"石药 琦昕 磷酸奥司他韦胶囊 75mg*10粒/盒 成人和1岁及1岁以上儿童的甲型和乙型流感治疗 2盒\\\",\\\"price\\\":236.00,\\\"num\\\":1,\\\"drugImgUrl\\\":\\\"jfs/t1/97092/5/38225/118452/64141695F7923a5e9/c9a1c630d6053872.jpg\\\",\\\"skuId\\\":10069817369429}],\\\"symptomInfo\\\":\\\"甲型流感\\\",\\\"popRxDrugParamList\\\":[{\\\"drugImgUrl\\\":\\\"jfs/t1/97092/5/38225/118452/64141695F7923a5e9/c9a1c630d6053872.jpg\\\",\\\"drugNum\\\":2,\\\"price\\\":236.00,\\\"shopId\\\":\\\"12541224\\\",\\\"shopType\\\":\\\"2\\\",\\\"skuId\\\":\\\"10069817369429\\\",\\\"skuName\\\":\\\"石药 琦昕 磷酸奥司他韦胶囊 75mg*10粒/盒 成人和1岁及1岁以上儿童的甲型和乙型流感治疗 2盒\\\",\\\"specialMark\\\":\\\"{\\\\\\\"buyNum\\\\\\\":1,\\\\\\\"suitNum\\\\\\\":2}\\\"}]}\",\n" +
                "        \"businessId\":\"B2CXG_2040527250000217_2_7300072\",\n" +
                "        \"businessIdentification\":\"1113000000\",\n" +
                "        \"businessStatus\":0,\n" +
                "        \"businessType\":4,\n" +
                "        \"cancelCode\":0,\n" +
                "        \"cancelStatus\":0,\n" +
                "        \"channel\":2,\n" +
                "        \"created\":1679182326000,\n" +
                "        \"diagLimitTimes\":30,\n" +
                "        \"diagType\":10004,\n" +
                "        \"diagnoseEndCode\":60,\n" +
                "        \"diagnoseEndReason\":\"问诊已到期，系统为您自动结束问诊\",\n" +
                "        \"diagnoseEndTime\":1679184130000,\n" +
                "        \"diagnoseStartTime\":1679182327000,\n" +
                "        \"diagnoseStatus\":11,\n" +
                "        \"diseaseDesc\":\"甲型流感;需开药:磷酸奥司他韦胶囊75mg*10粒X1。我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\",\n" +
                "        \"diseasePic\":\"\",\n" +
                "        \"docPrice\":0,\n" +
                "        \"doctorId\":202110328004,\n" +
                "        \"doctorName\":\"购药开方服务\",\n" +
                "        \"evaluated\":true,\n" +
                "        \"hasRx\":true,\n" +
                "        \"hospitalCode\":15210153608,\n" +
                "        \"hospitalName\":\"银川京东互联网医院\",\n" +
                "        \"id\":190833743,\n" +
                "        \"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":203,\\\"customerTags\\\":[],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":20738}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"750\\\",\\\"initialLimitTimes\\\":30,\\\"isTrade\\\":12,\\\"jmiPass\\\":0,\\\"patientInitials\\\":\\\"Z\\\",\\\"patientPinyin\\\":\\\"ZSD\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"3\\\",\\\"preTriageBusinessData\\\":{\\\"aiTriage\\\":\\\"2\\\",\\\"triageDepCode\\\":\\\"7300072\\\"},\\\"productId\\\":9056619,\\\"realDoctorName\\\":\\\"邵庆华\\\",\\\"receptionPin\\\":\\\"jd_ciRKGFxffbCu\\\",\\\"sceneCode\\\":\\\"basic\\\",\\\"sid\\\":\\\"dyf2-4a9eca7f4f11113372b1db3a2b75e84a\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\n" +
                "        \"innerBusinessDataInfo\":{\n" +
                "            \"autoReferral\":1,\n" +
                "            \"businessGraySign\":\"00000000\",\n" +
                "            \"businessScene\":203,\n" +
                "            \"customerTags\":[\n" +
                "\n" +
                "            ],\n" +
                "            \"doctorAffiliationList\":[\n" +
                "                {\n" +
                "                    \"affiliationName\":\"京东互医\",\n" +
                "                    \"affiliation\":3,\n" +
                "                    \"id\":20738\n" +
                "                }\n" +
                "            ],\n" +
                "            \"doctorPartnerData\":{\n" +
                "\n" +
                "            },\n" +
                "            \"endOrgId\":\"750\",\n" +
                "            \"initialLimitTimes\":30,\n" +
                "            \"isTrade\":12,\n" +
                "            \"jmiPass\":0,\n" +
                "            \"mediaFlag\":{\n" +
                "\n" +
                "            },\n" +
                "            \"patientInitials\":\"Z\",\n" +
                "            \"patientPinyin\":\"ZSD\",\n" +
                "            \"payTimeOut\":900,\n" +
                "            \"persistenceType\":\"3\",\n" +
                "            \"preTriageBusinessData\":{\n" +
                "                \"aiTriage\":\"2\",\n" +
                "                \"triageDepCode\":\"7300072\"\n" +
                "            },\n" +
                "            \"productId\":9056619,\n" +
                "            \"realDoctorName\":\"邵庆华\",\n" +
                "            \"receptionPin\":\"jd_ciRKGFxffbCu\",\n" +
                "            \"sceneCode\":\"basic\",\n" +
                "            \"sid\":\"dyf2-4a9eca7f4f11113372b1db3a2b75e84a\",\n" +
                "            \"sidStyle\":2,\n" +
                "            \"submitOrgId\":\"0\"\n" +
                "        },\n" +
                "        \"modified\":1681776131000,\n" +
                "        \"needRx\":true,\n" +
                "        \"orderDueSum\":0,\n" +
                "        \"orderId\":263671703139,\n" +
                "        \"orderSettlePrice\":3,\n" +
                "        \"orderSum\":0,\n" +
                "        \"orderTime\":\"2023-03-19 07:32:06\",\n" +
                "        \"orderType\":135,\n" +
                "        \"patientAgeString\":\"34岁\",\n" +
                "        \"patientBirthday\":\"1988-09-07\",\n" +
                "        \"patientId\":12604153498663,\n" +
                "        \"patientName\":\"张少笛\",\n" +
                "        \"patientPhone\":\"15901035573\",\n" +
                "        \"patientSex\":1,\n" +
                "        \"payStatus\":82,\n" +
                "        \"payTime\":\"2023-03-19 07:32:06\",\n" +
                "        \"payType\":4,\n" +
                "        \"platformDiagId\":80383399693622,\n" +
                "        \"receptionDoctorId\":351012764734,\n" +
                "        \"receptionDoctorName\":\"邵庆华\",\n" +
                "        \"receptionDoctorPin\":\"jd_ciRKGFxffbCu\",\n" +
                "        \"receptionFirstDepartmentCode\":85,\n" +
                "        \"receptionFirstDepartmentName\":\"全科\",\n" +
                "        \"receptionHospitalCode\":16011476029,\n" +
                "        \"receptionHospitalName\":\"钟祥市冷水镇卫生院\",\n" +
                "        \"receptionSecondDepartmentCode\":7300230,\n" +
                "        \"receptionSecondDepartmentName\":\"全科\",\n" +
                "        \"receptionSkuId\":100048932239,\n" +
                "        \"rxStatus\":3,\n" +
                "        \"secondDepartmentCode\":7300072,\n" +
                "        \"secondDepartmentName\":\"呼吸内科\",\n" +
                "        \"serviceType\":1,\n" +
                "        \"skuId\":9056619,\n" +
                "        \"status\":1,\n" +
                "        \"subsystemDiagSource\":11,\n" +
                "        \"tenantType\":\"JD8888\",\n" +
                "        \"topicType\":1,\n" +
                "        \"userPhone\":\"15901035573\",\n" +
                "        \"userPin\":\"ZSDLC\",\n" +
                "        \"venderId\":8888\n" +
                "    }\n" +
                "}";
        JSONObject paramJsonObj = JsonUtil.parseObject(aa, new TypeReference<JSONObject>() {});
        return paramJsonObj;
    }
}

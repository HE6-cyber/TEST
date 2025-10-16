package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.jd.health.management.platform.employee.export.dto.UserRightItemAllFieldDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageAllFieldDTO;
import com.jd.health.management.platform.employee.export.param.UserOwnerServicePackageParam;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.base.common.util.StringUtil;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.rightspackage.RightsPackageService;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.userBeneficial.UserBeneficialExportServiceRpc;
import com.jd.newnethp.diag.review.center.export.dto.MemberInfoDTO;
import com.jd.newnethp.vega.engine.groovy.script.SingletonScript;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 主站订单详情页-fass组件-订单权益信息
 * @author chenweixu3
 * @date 2023/5/6 3:24 PM
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ MockUtil.class})
@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
public class OrderDetailBeneficialInfoFassTest extends SingletonScript {

    @Test
    public void test(){
        Map<String, Object> param = new HashMap<>();
        Map<String, Object> paramA = new HashMap<>();
        OrderDetailContextDTO orderDetailContextDTO = JsonUtil.parseObject("{\n" +
                        "        \"logId\":\"0b74d814lhzwkj2i-22960\",\n" +
                        "        \"nethpDiagExtendsInfo\":{\n" +
                        "            \"cancelOperator\":\"ORERATE\",\n" +
                        "            \"couponDetail\":\"[]\",\n" +
                        "            \"couponSum\":0,\n" +
                        "            \"created\":1684745865000,\n" +
                        "            \"diagId\":2218113563786064,\n" +
                        "            \"diseasePic\":\"\",\n" +
                        "            \"docFamous\":0,\n" +
                        "            \"docIdcode\":\"243353454645675676\",\n" +
                        "            \"docJobType\":1,\n" +
                        "            \"docPrice\":0.1,\n" +
                        "            \"docSex\":1,\n" +
                        "            \"docTitle\":1,\n" +
                        "            \"drugAllergy\":\"\",\n" +
                        "            \"familyIllHistory\":\"\",\n" +
                        "            \"foodAllergy\":\"\",\n" +
                        "            \"habit\":\"\",\n" +
                        "            \"id\":342509250,\n" +
                        "            \"modified\":1684842361000,\n" +
                        "            \"orderId\":271637906586,\n" +
                        "            \"ownIllHistory\":\"\",\n" +
                        "            \"patientData\":\"{}\",\n" +
                        "            \"receptionDocFamous\":0,\n" +
                        "            \"receptionDocIdcode\":\"243353454645675676\",\n" +
                        "            \"receptionDocJobType\":1,\n" +
                        "            \"receptionDocPrice\":0.1,\n" +
                        "            \"receptionDocSex\":1,\n" +
                        "            \"receptionDocTitle\":1,\n" +
                        "            \"receptionThirdDoctorId\":\"334813316620\",\n" +
                        "            \"status\":1,\n" +
                        "            \"thirdDoctorId\":\"334813316620\",\n" +
                        "            \"userIp\":\"11.64.9.44\",\n" +
                        "            \"venderId\":8888\n" +
                        "        },\n" +
                        "        \"nethpDiagInfo\":{\n" +
                        "            \"businessData\":\"{\\\"departmentName\\\":\\\"全科\\\",\\\"patientName\\\":\\\"*试随访\\\",\\\"diseaseQuestion\\\":\\\"需解答的问题：1\\\\n用药：2\\\\n症状及时长：3\\\",\\\"phoneCountryCode\\\":\\\"86\\\",\\\"departmentCode\\\":7300230,\\\"serviceTemplateId\\\":\\\"138650283671553\\\",\\\"triageId\\\":\\\"zha3ADWPYIuaAoXG2035K\\\",\\\"submitSkuNum\\\":1,\\\"beneficialPackageId\\\":138781300097745}\",\n" +
                        "            \"businessIdentification\":\"0000000000\",\n" +
                        "            \"businessStatus\":0,\n" +
                        "            \"businessType\":30,\n" +
                        "            \"cancelCode\":10,\n" +
                        "            \"cancelReason\":\"用户要求取消\",\n" +
                        "            \"cancelReasonCode\":26,\n" +
                        "            \"cancelStatus\":42,\n" +
                        "            \"cancelTime\":1684842362000,\n" +
                        "            \"channel\":3,\n" +
                        "            \"created\":1684745865000,\n" +
                        "            \"diagLimitTimes\":0,\n" +
                        "            \"diagType\":10030,\n" +
                        "            \"diagnoseEndCode\":21,\n" +
                        "            \"diagnoseEndReason\":\"完成诊断\",\n" +
                        "            \"diagnoseEndTime\":1684745924000,\n" +
                        "            \"diagnoseStartTime\":1684745923000,\n" +
                        "            \"diagnoseStatus\":11,\n" +
                        "            \"diseaseDesc\":\"需解答的问题：1\\n用药：2\\n症状及时长：3\",\n" +
                        "            \"doctorId\":337612568032,\n" +
                        "            \"doctorName\":\"测试liuyangzhi6\",\n" +
                        "            \"doctorPin\":\"13522505057_p\",\n" +
                        "            \"evaluated\":false,\n" +
                        "            \"evaluatedInteger\":0,\n" +
                        "            \"firstDepartmentCode\":33,\n" +
                        "            \"firstDepartmentName\":\"内科\",\n" +
                        "            \"hasRx\":false,\n" +
                        "            \"hasRxInteger\":0,\n" +
                        "            \"hospitalCode\":15010071604,\n" +
                        "            \"hospitalName\":\"中国医学科学院北京协和医院\",\n" +
                        "            \"id\":342993436,\n" +
                        "            \"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":496,\\\"customerTags\\\":[],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1200679}],\\\"doctorPartnerData\\\":{},\\\"endOrgId\\\":\\\"1251\\\",\\\"initialLimitTimes\\\":0,\\\"isTrade\\\":12,\\\"patientInitials\\\":\\\"C\\\",\\\"patientPinyin\\\":\\\"CSSF\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"preTriageBusinessData\\\":{\\\"triageDepCode\\\":\\\"7300230\\\"},\\\"price\\\":0.10,\\\"productId\\\":100059228599,\\\"realDoctorName\\\":\\\"测试liuyangzhi6\\\",\\\"receptionPin\\\":\\\"13522505057_p\\\",\\\"sceneCode\\\":\\\"privateDoctorNew1\\\",\\\"sid\\\":\\\"dyf2-3815a43429f55904a084d33c4b7427f0\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\n" +
                        "            \"innerBusinessDataInfo\":{\n" +
                        "                \"autoReferral\":1,\n" +
                        "                \"businessGraySign\":\"00000000\",\n" +
                        "                \"businessScene\":496,\n" +
                        "                \"customerTags\":[\n" +
                        "\n" +
                        "                ],\n" +
                        "                \"doctorAffiliationList\":[\n" +
                        "                    {\n" +
                        "                        \"affiliationName\":\"京东互医\",\n" +
                        "                        \"affiliation\":3,\n" +
                        "                        \"id\":1200679\n" +
                        "                    }\n" +
                        "                ],\n" +
                        "                \"doctorPartnerData\":{\n" +
                        "\n" +
                        "                },\n" +
                        "                \"endOrgId\":\"1251\",\n" +
                        "                \"initialLimitTimes\":0,\n" +
                        "                \"isTrade\":12,\n" +
                        "                \"mediaFlag\":{\n" +
                        "\n" +
                        "                },\n" +
                        "                \"patientInitials\":\"C\",\n" +
                        "                \"patientPinyin\":\"CSSF\",\n" +
                        "                \"payTimeOut\":900,\n" +
                        "                \"persistenceType\":\"1\",\n" +
                        "                \"preTriageBusinessData\":{\n" +
                        "                    \"triageDepCode\":\"7300230\"\n" +
                        "                },\n" +
                        "                \"price\":0.1,\n" +
                        "                \"productId\":100059228599,\n" +
                        "                \"realDoctorName\":\"测试liuyangzhi6\",\n" +
                        "                \"receptionPin\":\"13522505057_p\",\n" +
                        "                \"sceneCode\":\"privateDoctorNew1\",\n" +
                        "                \"sid\":\"dyf2-3815a43429f55904a084d33c4b7427f0\",\n" +
                        "                \"sidStyle\":2,\n" +
                        "                \"submitOrgId\":\"0\"\n" +
                        "            },\n" +
                        "            \"modified\":1684842361000,\n" +
                        "            \"needRx\":false,\n" +
                        "            \"needRxInteger\":0,\n" +
                        "            \"operator\":false,\n" +
                        "            \"orderDueSum\":0.1,\n" +
                        "            \"orderId\":271637906586,\n" +
                        "            \"orderSettlePrice\":0,\n" +
                        "            \"orderSum\":0.1,\n" +
                        "            \"orderTime\":1684745865000,\n" +
                        "            \"orderType\":135,\n" +
                        "            \"patientAgeString\":\"32岁\",\n" +
                        "            \"patientBirthday\":662659200000,\n" +
                        "            \"patientId\":12691162418349,\n" +
                        "            \"patientName\":\"测试随访\",\n" +
                        "            \"patientPhone\":\"15829607648\",\n" +
                        "            \"patientSex\":2,\n" +
                        "            \"payStatus\":83,\n" +
                        "            \"payTime\":1684745883000,\n" +
                        "            \"payType\":4,\n" +
                        "            \"platformDiagId\":2218113563786064,\n" +
                        "            \"receptionDoctorId\":337612568032,\n" +
                        "            \"receptionDoctorName\":\"测试liuyangzhi6\",\n" +
                        "            \"receptionDoctorPin\":\"13522505057_p\",\n" +
                        "            \"receptionFirstDepartmentCode\":33,\n" +
                        "            \"receptionFirstDepartmentName\":\"内科\",\n" +
                        "            \"receptionHospitalCode\":15010071604,\n" +
                        "            \"receptionHospitalName\":\"中国医学科学院北京协和医院\",\n" +
                        "            \"receptionSecondDepartmentCode\":7300073,\n" +
                        "            \"receptionSecondDepartmentName\":\"心血管内科\",\n" +
                        "            \"receptionSkuId\":100059228599,\n" +
                        "            \"rxStatus\":0,\n" +
                        "            \"secondDepartmentCode\":7300073,\n" +
                        "            \"secondDepartmentName\":\"心血管内科\",\n" +
                        "            \"serviceType\":1,\n" +
                        "            \"sid\":\"dyf2-3815a43429f55904a084d33c4b7427f0\",\n" +
                        "            \"skuId\":100059228599,\n" +
                        "            \"status\":1,\n" +
                        "            \"subsystemDiagSource\":1,\n" +
                        "            \"tenantType\":\"JD8888\",\n" +
                        "            \"topicType\":2,\n" +
                        "            \"userPin\":\"hyxinren214\",\n" +
                        "            \"venderId\":8888,\n" +
                        "            \"version\":7\n" +
                        "        },\n" +
                        "        \"orderDetailModuleDTO\":{\n" +
                        "            \"orderDetailConfig\":{\n" +
                        "                \"orderDetailFloor\":[\n" +
                        "                    \"orderDetailOrderInfo\",\n" +
                        "                    \"orderDetailDoctorInfo\",\n" +
                        "                    \"orderDetailButtonFass\",\n" +
                        "                    \"orderDetailSetRxIdFass\",\n" +
                        "                    \"OrderDetailBeneficialInfoFass\",\n" +
                        "                    \"OrderDetailContentScript\",\n" +
                        "                    \"OrderRecommendDoctorFlagScript\"\n" +
                        "                ],\n" +
                        "                \"recommendQuickConsultation\":{\n" +
                        "                    \"doctorPic\":\"\",\n" +
                        "                    \"buttonName\":\"咨询专业医生\",\n" +
                        "                    \"content2\":\"智能匹配，妙计节奏，权威解答\",\n" +
                        "                    \"defaultTitle\":\"在线咨询\",\n" +
                        "                    \"title\":\"在线咨询{diagResult}相关问题\",\n" +
                        "                    \"content\":\"快速问医生\"\n" +
                        "                }\n" +
                        "            },\n" +
                        "            \"orderDetailModuleList\":[\n" +
                        "                \"orderDetailOrderInfo\",\n" +
                        "                \"orderDetailDoctorInfo\",\n" +
                        "                \"orderDetailButtonFass\",\n" +
                        "                \"orderDetailSetRxIdFass\",\n" +
                        "                \"OrderDetailBeneficialInfoFass\",\n" +
                        "                \"OrderDetailContentScript\",\n" +
                        "                \"OrderRecommendDoctorFlagScript\"\n" +
                        "            ],\n" +
                        "            \"pin\":\"hyxinren214\"\n" +
                        "        },\n" +
                        "        \"orderDetailParam\":{\n" +
                        "            \"orderId\":271637906586,\n" +
                        "            \"userPin\":\"hyxinren214\"\n" +
                        "        },\n" +
                        "        \"result\":{\n" +
                        "            \"businessType\":30,\n" +
                        "            \"cancelCode\":10,\n" +
                        "            \"cancelReason\":\"用户要求取消\",\n" +
                        "            \"cancelReasonCode\":26,\n" +
                        "            \"cancelStatus\":42,\n" +
                        "            \"diagType\":10030,\n" +
                        "            \"diagnoseEndCode\":21,\n" +
                        "            \"diagnoseStatus\":11,\n" +
                        "            \"diseaseDesc\":\"需解答的问题：1\\n用药：2\\n症状及时长：3\",\n" +
                        "            \"doctorId\":337612568032,\n" +
                        "            \"doctorName\":\"测试liuyangzhi6\",\n" +
                        "            \"doctorPin\":\"13522505057_p\",\n" +
                        "            \"evaluated\":false,\n" +
                        "            \"extendMap\":{\n" +
                        "\n" +
                        "            },\n" +
                        "            \"hasDiagRecord\":false,\n" +
                        "            \"hospitalName\":\"中国医学科学院北京协和医院\",\n" +
                        "            \"orderId\":271637906586,\n" +
                        "            \"orderSum\":0.1,\n" +
                        "            \"patientName\":\"测试随访\",\n" +
                        "            \"patientSex\":2,\n" +
                        "            \"payStatus\":83,\n" +
                        "            \"receptionDoctorId\":337612568032,\n" +
                        "            \"secondDepartmentCode\":7300073,\n" +
                        "            \"serviceType\":1,\n" +
                        "            \"status\":1,\n" +
                        "            \"tenantType\":\"JD8888\"\n" +
                        "        }\n" +
                        "    }", new TypeReference<OrderDetailContextDTO>(){});
        paramA.put("orderDetailContextDTO", orderDetailContextDTO);
        param.put("param", paramA);
        final Binding binding = new Binding(param);
        run(binding);
        System.out.println(JsonUtil.toJSONString(paramA.get("orderDetailContextDTO")));
    }

    private UserServicePackageAllFieldDTO queryUserServicePackageDetail() {
        String s = "{\"accountFlag\":1,\"beneficialType\":-1,\"bindStatus\":0,\"businessFlag\":2,\"channel\":0,\"channelSet\":\"1,4\",\"channelUrlSet\":\"[{\\\"type\\\":1,\\\"url\\\":\\\"https://myhealth.jd.com/jkgl/servicelanding?servicePackageRecordId=138781300097745\\\"},{\\\"type\\\":4,\\\"url\\\":\\\"https://myhealth.jd.com/jkgl/list?source=130661545934858&businessChannel=10\\\"}]\",\"createTime\":1684745923000,\"creator\":\"hyxinren214\",\"dataVersion\":1,\"description\":\"私人医生属于定制化服务，一旦开始非平台原因不能退款，敬请谅解;医生来自线下实体医院，日常工作繁忙，我们会尽快提醒医生24小时内给您回复，请耐心等待，如有紧急情况可联系京东客服协助处理;本服务具体内容以实际服务为准\",\"extendsInfo\":\"{\\\"reverseCode\\\":4,\\\"reverseDate\\\":1684842693412,\\\"reverseReason\\\":\\\"功能测试\\\"}\",\"fulfilType\":2,\"fulfillStatus\":1,\"isUseStatus\":2,\"isVoidStatus\":2,\"orderId\":271637906586,\"orderSource\":-1,\"pageOffset\":0,\"pageSize\":10,\"recordId\":138781300097745,\"remainingNum\":5,\"rightItems\":[{\"advantageDescription\":\"普通图文%s\",\"avgPrice\":0.00,\"beneficialType\":-1,\"businessFlag\":2,\"businessRightItemId\":138650284195969,\"businessType\":488,\"businessUserRightItemId\":138781300098193,\"category\":2,\"categoryType\":4,\"createTime\":1684745923000,\"creator\":\"hyxinren214\",\"dataVersion\":2,\"extend\":\"{\\\"beneficialAttribute\\\":488,\\\"beneficialCategory\\\":4,\\\"beneficialCategoryName\\\":\\\"问诊\\\",\\\"businessCategoryId\\\":138650284195969,\\\"periodDayNum\\\":30,\\\"periodNum\\\":1,\\\"periodUnit\\\":\\\"月\\\",\\\"providerId\\\":208,\\\"relationId\\\":337612568032,\\\"userCount\\\":1}\",\"groupConfigId\":138650284720753,\"groupRecordId\":138781300097761,\"hmpRightItemExtends\":{\"businessRightItemId\":138650284195969,\"createTime\":1684745923000,\"creator\":\"hyxinren214\",\"diagBusinessScene\":497,\"diagDuration\":2880,\"id\":379470,\"orderId\":271637906586,\"ruleMatchType\":5,\"skuId\":100059228599,\"updateTime\":1684745923000,\"updater\":\"hyxinren214\",\"userPin\":\"hyxinren214\",\"yn\":1},\"increaseFlag\":1,\"increaseNum\":0,\"isUseStatus\":2,\"jdPrice\":0.00,\"orderId\":271637906586,\"periodRemainingNum\":4,\"periodTotalNum\":5,\"price\":0.00,\"providerId\":208,\"recordId\":138781300097809,\"remainingNum\":4,\"remainingSum\":0.00,\"rightGroup\":{\"category\":2,\"configId\":138650284720753,\"createTime\":1684745923000,\"creator\":\"hyxinren214\",\"flag\":1,\"groupDescription\":\"普通图文\",\"groupName\":\"普通图文\",\"groupShortDescription\":\"普通图文\",\"groupSlogon\":\"普通图文\",\"groupType\":1,\"iconUrlJson\":\"[{\\\"name\\\":\\\"服务首页图标\\\",\\\"id\\\":1,\\\"url\\\":\\\"//img30.360buyimg.com/medicalbeauty/jfs/t1/144108/31/37726/5787/64674037Fbdcd3ce0/29126fe4e9b10ea8.png\\\"}]\",\"increaseFlag\":1,\"increaseNum\":0,\"recordId\":138781300097761,\"remainingNum\":4,\"servicePackageRecordId\":138781300097745,\"skipUrl\":\"{\\\"id\\\":1,\\\"name\\\":\\\"普通图文\\\",\\\"url\\\":\\\"https://laputa-yf.healthjd.com/privateDoctor/inquiry/equityDeduction?beneficialId=138781300098193&id=337612568032\\\"}\",\"skipUrlType\":2,\"sort\":1,\"totalNum\":5,\"type\":4,\"typeName\":\"问诊\",\"updateTime\":1684749577000,\"updater\":\"hyxinren214\",\"usedNum\":1,\"userPin\":\"hyxinren214\",\"virtualRight\":0,\"yn\":1},\"rightItemBegin\":1684745923000,\"rightItemConfigId\":138650284196817,\"rightItemDescription\":\"哈哈哈哈普通图文\",\"rightItemEnd\":1687363200000,\"rightItemName\":\"哈哈哈哈普通图文\",\"rightPackageRecordId\":138781300097745,\"servicePackageRecordId\":138781300097745,\"servicePackageType\":8,\"servicePackageTypeVersion\":0,\"skuId\":100059228599,\"status\":3,\"totalNum\":5,\"twoLevelCategory\":8002,\"updateTime\":1684842693000,\"updater\":\"hyxinren214\",\"userPin\":\"hyxinren214\",\"userType\":1,\"vicePin\":\"12691162418349\",\"yn\":1},{\"advantageDescription\":\"普通电话%s\",\"avgPrice\":0.00,\"beneficialType\":-1,\"businessFlag\":2,\"businessRightItemId\":138650284196129,\"businessType\":490,\"businessUserRightItemId\":138781300098209,\"category\":2,\"categoryType\":4,\"createTime\":1684745923000,\"creator\":\"hyxinren214\",\"dataVersion\":7,\"extend\":\"{\\\"beneficialAttribute\\\":490,\\\"beneficialCategory\\\":4,\\\"beneficialCategoryName\\\":\\\"问诊\\\",\\\"businessCategoryId\\\":138650284196129,\\\"periodDayNum\\\":30,\\\"periodNum\\\":1,\\\"periodUnit\\\":\\\"月\\\",\\\"providerId\\\":208,\\\"relationId\\\":337612568032,\\\"userCount\\\":2}\",\"groupConfigId\":138650284721089,\"groupRecordId\":138781300097777,\"hmpRightItemExtends\":{\"businessRightItemId\":138650284196129,\"createTime\":1684745923000,\"creator\":\"hyxinren214\",\"diagBusinessScene\":498,\"diagDuration\":15,\"id\":379471,\"orderId\":271637906586,\"ruleMatchType\":5,\"skuId\":100059228599,\"updateTime\":1684745923000,\"updater\":\"hyxinren214\",\"userPin\":\"hyxinren214\",\"yn\":1},\"increaseFlag\":1,\"increaseNum\":0,\"isUseStatus\":2,\"jdPrice\":0.00,\"orderId\":271637906586,\"periodRemainingNum\":0,\"periodTotalNum\":2,\"price\":0.00,\"providerId\":208,\"recordId\":138781300097825,\"remainingNum\":0,\"remainingSum\":0.00,\"rightGroup\":{\"category\":2,\"configId\":138650284721089,\"createTime\":1684745923000,\"creator\":\"hyxinren214\",\"flag\":1,\"groupDescription\":\"普通电话\",\"groupName\":\"普通电话\",\"groupShortDescription\":\"普通电话\",\"groupSlogon\":\"普通电话\",\"groupType\":1,\"iconUrlJson\":\"[{\\\"name\\\":\\\"服务首页图标\\\",\\\"id\\\":1,\\\"url\\\":\\\"//img30.360buyimg.com/medicalbeauty/jfs/t1/211652/22/32592/5382/64674037F2031b6df/2a0e3241ef021be8.png\\\"}]\",\"increaseFlag\":1,\"increaseNum\":0,\"recordId\":138781300097777,\"remainingNum\":0,\"servicePackageRecordId\":138781300097745,\"skipUrl\":\"{\\\"id\\\":1,\\\"name\\\":\\\"普通电话\\\",\\\"url\\\":\\\"https://m.healthjd.com/s/videoInquiryNew?id=337612568032&serviceTypeId=3&beneficialId=138781300098209&businessType=1&newbusinessScene=1\\\"}\",\"skipUrlType\":2,\"sort\":2,\"totalNum\":2,\"type\":4,\"typeName\":\"问诊\",\"updateTime\":1684836883000,\"updater\":\"hyxinren214\",\"usedNum\":2,\"userPin\":\"hyxinren214\",\"virtualRight\":0,\"yn\":1},\"rightItemBegin\":1684745923000,\"rightItemConfigId\":138650284196929,\"rightItemDescription\":\"普通电话\",\"rightItemEnd\":1687363200000,\"rightItemName\":\"普通电话\",\"rightPackageRecordId\":138781300097745,\"servicePackageRecordId\":138781300097745,\"servicePackageType\":8,\"servicePackageTypeVersion\":0,\"skuId\":100059228599,\"status\":3,\"totalNum\":2,\"twoLevelCategory\":8002,\"updateTime\":1684842693000,\"updater\":\"hyxinren214\",\"userPin\":\"hyxinren214\",\"userType\":1,\"vicePin\":\"12691162418349\",\"yn\":1},{\"advantageDescription\":\"普通视频%s\",\"avgPrice\":0.00,\"beneficialType\":-1,\"businessFlag\":2,\"businessRightItemId\":138650284196545,\"businessType\":489,\"businessUserRightItemId\":138781300098225,\"category\":2,\"categoryType\":4,\"createTime\":1684745923000,\"creator\":\"hyxinren214\",\"dataVersion\":2,\"extend\":\"{\\\"beneficialAttribute\\\":489,\\\"beneficialCategory\\\":4,\\\"beneficialCategoryName\\\":\\\"问诊\\\",\\\"businessCategoryId\\\":138650284196545,\\\"periodDayNum\\\":30,\\\"periodNum\\\":1,\\\"periodUnit\\\":\\\"月\\\",\\\"providerId\\\":208,\\\"relationId\\\":337612568032,\\\"userCount\\\":1}\",\"groupConfigId\":138650284721105,\"groupRecordId\":138781300097793,\"hmpRightItemExtends\":{\"businessRightItemId\":138650284196545,\"createTime\":1684745923000,\"creator\":\"hyxinren214\",\"diagBusinessScene\":499,\"diagDuration\":15,\"id\":379472,\"orderId\":271637906586,\"ruleMatchType\":5,\"skuId\":100059228599,\"updateTime\":1684745923000,\"updater\":\"hyxinren214\",\"userPin\":\"hyxinren214\",\"yn\":1},\"increaseFlag\":1,\"increaseNum\":0,\"isUseStatus\":2,\"jdPrice\":0.00,\"orderId\":271637906586,\"periodRemainingNum\":1,\"periodTotalNum\":2,\"price\":0.00,\"providerId\":208,\"recordId\":138781300097841,\"remainingNum\":1,\"remainingSum\":0.00,\"rightGroup\":{\"category\":2,\"configId\":138650284721105,\"createTime\":1684745923000,\"creator\":\"hyxinren214\",\"flag\":1,\"groupDescription\":\"普通视频\",\"groupName\":\"普通视频\",\"groupShortDescription\":\"普通视频\",\"groupSlogon\":\"普通视频\",\"groupType\":1,\"iconUrlJson\":\"[{\\\"name\\\":\\\"服务首页图标\\\",\\\"id\\\":1,\\\"url\\\":\\\"//img30.360buyimg.com/medicalbeauty/jfs/t1/117652/14/36191/5605/64674037F078e24ab/433b1a23779383ba.png\\\"}]\",\"increaseFlag\":1,\"increaseNum\":0,\"recordId\":138781300097793,\"remainingNum\":1,\"servicePackageRecordId\":138781300097745,\"skipUrl\":\"{\\\"id\\\":1,\\\"name\\\":\\\"普通视频\\\",\\\"url\\\":\\\"https://m.healthjd.com/s/videoInquiryNew?id=337612568032&serviceTypeId=2&beneficialId=138781300098225&businessType=1&newbusinessScene=1\\\"}\",\"skipUrlType\":2,\"sort\":3,\"totalNum\":2,\"type\":4,\"typeName\":\"问诊\",\"updateTime\":1684838378000,\"updater\":\"hyxinren214\",\"usedNum\":1,\"userPin\":\"hyxinren214\",\"virtualRight\":0,\"yn\":1},\"rightItemBegin\":1684745923000,\"rightItemConfigId\":138650284197041,\"rightItemDescription\":\"普通视频\",\"rightItemEnd\":1687363200000,\"rightItemName\":\"普通视频\",\"rightPackageRecordId\":138781300097745,\"servicePackageRecordId\":138781300097745,\"servicePackageType\":8,\"servicePackageTypeVersion\":0,\"skuId\":100059228599,\"status\":3,\"totalNum\":2,\"twoLevelCategory\":8002,\"updateTime\":1684842693000,\"updater\":\"hyxinren214\",\"userPin\":\"hyxinren214\",\"userType\":1,\"vicePin\":\"12691162418349\",\"yn\":1}],\"rightProvider\":208,\"serviceBegin\":1684745923000,\"serviceEnd\":1687363200000,\"servicePackageConfigId\":138650283671553,\"servicePackageName\":\"私人医生\",\"servicePackageType\":8,\"servicePackageTypeVersion\":0,\"showValidityPeriod\":1,\"showValidityType\":3,\"skuNo\":100059228599,\"status\":3,\"totalNum\":9,\"twoLevelCategory\":8002,\"updateTime\":1684842693000,\"updater\":\"hyxinren214\",\"usedNum\":4,\"userPin\":\"hyxinren214\",\"vicePin\":\"12691162418349\",\"yn\":1}";
        return JsonUtil.parseObject(s, new TypeReference<UserServicePackageAllFieldDTO>(){});
    }

    private MemberInfoDTO queryByPatientPinAndDiagIdAndType() {
        String s = "{\"createdTime\":1682342641000,\"diagId\":2218113563786064,\"doctorId\":337612568032,\"doctorPin\":\"13522505057_p\",\"id\":16900,\"index\":1,\"memberEndTime\":1690118641000,\"memberStartTime\":1682342641000,\"memberType\":2,\"offset\":0,\"page\":1,\"pageSize\":10,\"patientId\":12610154070901,\"patientPin\":\"hyxinren211\",\"startRow\":0,\"status\":1}";
        return JsonUtil.parseObject(s, new TypeReference<MemberInfoDTO>(){});
    }

    private PatientBaseInfoDTO queryPatientInfo() {
        String s = "{\"age\":\"32岁\",\"birthday\":\"1991-01-01\",\"channel\":3,\"created\":1684151521000,\"id\":26914347,\"patientId\":12610154070901,\"patientName\":\"测试随访\",\"patientNameMask\":\"*试随访\",\"phone\":\"182****3484\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9Th2N4xZ8nRH7e0POl+edCv8ww9/E=\",\"phoneMask\":\"182****3484\",\"sex\":2,\"userPin\":\"hyxinren214\",\"verifyStatus\":1,\"verifyType\":0}";
        return JsonUtil.parseObject(s, new TypeReference<PatientBaseInfoDTO>(){});
    }

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Mock
    private UserBeneficialExportServiceRpc userBeneficialExportServiceRpc;
    @Mock
    private RightsPackageService rightsPackageService;
    @Mock
    private PatientInfoQueryExportServiceRpc patientInfoQueryExportServiceRpc;

    @Override
    public Object run(Binding binding) {
        PowerMockito.when(userBeneficialExportServiceRpc.queryUserServicePackageDetail(Mockito.any())).thenReturn(queryUserServicePackageDetail());
        PowerMockito.when(rightsPackageService.queryByPatientPinAndDiagIdAndType(Mockito.any())).thenReturn(queryByPatientPinAndDiagIdAndType());
        PowerMockito.when(patientInfoQueryExportServiceRpc.queryPatientInfo(Mockito.any(), Mockito.any())).thenReturn(queryPatientInfo());
        Map<String, Object> param = (HashMap<String, Object>) binding.getVariable("param");
        if (MapUtils.isEmpty(param)) {
            logger.info("OrderDetailBeneficialInfoFass#run -> 组件缺少上下文信息param");
            return null;
        }
        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO) param.get("orderDetailContextDTO");
        if (Objects.isNull(orderDetailContextDTO)
                || Objects.isNull(orderDetailContextDTO.getNethpDiagInfo())
                || Objects.isNull(orderDetailContextDTO.getResult())
                || Objects.isNull(orderDetailContextDTO.getOrderDetailParam())
        ) {
            logger.info("OrderDetailBeneficialInfoFass#run -> 组件缺少上下文信息orderDetailContextDTO");
            return null;
        }

        String userPin = orderDetailContextDTO.getOrderDetailParam().getUserPin();
        Long servicePackageRecordId = null;
        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
        String businessDataStr = nethpDiagInfo.getBusinessData();
        if (Objects.nonNull(businessDataStr)) {
            JSONObject businessDataJson = JsonUtil.parseObject(businessDataStr);
            if (Objects.nonNull(businessDataJson) && Objects.nonNull(businessDataJson.getLong("beneficialPackageId"))) {
                servicePackageRecordId = businessDataJson.getLong("beneficialPackageId");
            }
        }
        if (StringUtil.isEmpty(userPin) || Objects.isNull(servicePackageRecordId)) {
            logger.info("OrderDetailBeneficialInfoFass#run -> 缺少查询用户服务包必要参数");
            return null;
        }

        UserOwnerServicePackageParam userOwnerServicePackageParam = new UserOwnerServicePackageParam();
        userOwnerServicePackageParam.setUserPin(userPin);
        userOwnerServicePackageParam.setServicePackageRecordId(servicePackageRecordId);
        UserServicePackageAllFieldDTO userServicePackageAllFieldDTO = userBeneficialExportServiceRpc.queryUserServicePackageDetail(userOwnerServicePackageParam);
        if (Objects.isNull(userServicePackageAllFieldDTO)) {
            logger.info("OrderDetailBeneficialInfoFass#run -> 用户服务包查询为空");
            return null;
        }
        MainOrderDetailDTO result = orderDetailContextDTO.getResult();
        Map<String, Object> extendMap = result.getExtendMap();
        if (Objects.isNull(extendMap)) {
            extendMap = new ConcurrentHashMap<>();
            result.setExtendMap(extendMap);
        }
        buildBeneficialInfo(extendMap, nethpDiagInfo, userServicePackageAllFieldDTO);
        return null;
    }

    /*
    beneficialInfo:{
        "beneficialCardInfo":{
            "beneficialName":"李小婉的私人医生",
            "beneficialItem":[
                {
                    "rightItemIcon":"",
                    "rightItemName":"权益细项名称",
                    "rightItemDescription":"权益细项描述",
                    "totalNum":"权益细项享有总次数",
                    "remainingNum":"权益细项剩余总次数"
                },
                {
                    "rightItemIcon":"",
                    "rightItemName":"权益细项名称",
                    "rightItemDescription":"权益细项描述",
                    "totalNum":"权益细项享有总次数",
                    "remainingNum":"权益细项剩余总次数"
                },
                {
                    "rightItemIcon":"",
                    "rightItemName":"权益细项名称",
                    "rightItemDescription":"权益细项描述",
                    "totalNum":"权益细项享有总次数",
                    "remainingNum":"权益细项剩余总次数"
                }
            ],
            "totalNum":"总次数",
            "remainingNum":"剩余总次数",
            "serviceEnd":"有效期至2023-12-31",
            "buttonList":[
                {
                    "buttonName":"",
                    "buttonUrl":""
                }
            ]
        },
        "beneficialDescription":{
            "title":"服务说明",
            "desc":["私人医生属于定制化服务，一旦开始非平台原因不能退款，敬请理解。","购买后每30天发放月度权益，若有效期内权益未使用将会到期失效。","医生来自线下实体医院，日常工作繁忙，我们会尽快提醒医生24h内给予您回复，请耐心等待。如紧急情况可联系京东客服协助处理。"]
        }
    }
     */
    private void buildBeneficialInfo(Map<String, Object> extendMap, NethpDiagInfo nethpDiagInfo, UserServicePackageAllFieldDTO userServicePackageAllFieldDTO) {
        Map<String, Object> beneficialInfo = new HashMap<>();
        Map<String, Object> beneficialCardInfo = new HashMap<>();
        Map<String, Object> beneficialDescription = new HashMap<>();
        beneficialInfo.put("beneficialCardInfo", beneficialCardInfo);
        beneficialInfo.put("beneficialDescription", beneficialDescription);

        // 【权益卡片】
        // 服务包名称
        beneficialCardInfo.put("beneficialName", userServicePackageAllFieldDTO.getServicePackageName());
        // 服务包权益项
        List<Map<String, Object>> beneficialItemList = new ArrayList<>();
        // 真实权益
        List<UserRightItemAllFieldDTO> rightItemAllFieldDTOList = userServicePackageAllFieldDTO.getRightItems();
        if (CollectionUtil.isNotEmpty(rightItemAllFieldDTOList)) {
            for (UserRightItemAllFieldDTO item : rightItemAllFieldDTOList) {
                Map<String, Object> beneficialItem = new HashMap<>();
                beneficialItem.put("rightItemIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/101992/14/40294/656/6459be18F8d6256f6/b324dddba3799ac0.png");
                beneficialItem.put("rightItemName", getItemName(item));
                beneficialItem.put("rightItemDescription", item.getRightItemDescription());
                beneficialItem.put("totalNum", item.getTotalNum());
                beneficialItem.put("remainingNum", item.getRemainingNum());
                beneficialItemList.add(beneficialItem);
            }
        }
        // 虚拟权益
        Map<String, Object> virtuallyBeneficialA = new HashMap<>();
        virtuallyBeneficialA.put("rightItemIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/101992/14/40294/656/6459be18F8d6256f6/b324dddba3799ac0.png");
        virtuallyBeneficialA.put("rightItemName", "线下面诊指导和帮助");
        beneficialItemList.add(virtuallyBeneficialA);
        Map<String, Object> virtuallyBeneficialB = new HashMap<>();
        virtuallyBeneficialB.put("rightItemIcon", "https://img10.360buyimg.com/imagetools/jfs/t1/101992/14/40294/656/6459be18F8d6256f6/b324dddba3799ac0.png");
        virtuallyBeneficialB.put("rightItemName", "会员专属标识");
        beneficialItemList.add(virtuallyBeneficialB);
        beneficialCardInfo.put("beneficialItemList", beneficialItemList);
        // 使用情况
        beneficialCardInfo.put("totalNum", userServicePackageAllFieldDTO.getTotalNum());
        beneficialCardInfo.put("remainingNum", userServicePackageAllFieldDTO.getRemainingNum());
        // 有效期
        Date serviceEndDate = userServicePackageAllFieldDTO.getServiceEnd();
        if (Objects.nonNull(serviceEndDate)) {
            String serviceEndStr = DateUtil.formatDate(serviceEndDate, "yyyy-MM-dd");
            beneficialCardInfo.put("serviceEnd", "有效期至" + serviceEndStr);
        }
        // 按钮-立即使用，当前会员在有效期内则展示
        MemberInfoDTO query = new MemberInfoDTO();
        query.setPatientPin(nethpDiagInfo.getUserPin());
        query.setDiagId(nethpDiagInfo.getPlatformDiagId());
        query.setMemberType(4);
        MemberInfoDTO memberInfoDTO = rightsPackageService.queryByPatientPinAndDiagIdAndType(query);
        if (Objects.nonNull(memberInfoDTO)) {
            Date now = new Date();
            if (now.after(memberInfoDTO.getMemberStartTime()) && now.before(memberInfoDTO.getMemberEndTime())) {
                // 查询会员上的pid是否被删除，被删除不展示使用按钮
                PatientBaseInfoDTO patientBaseInfoDTO = patientInfoQueryExportServiceRpc.queryPatientInfo(memberInfoDTO.getPatientPin(), memberInfoDTO.getPatientId());
                if (Objects.nonNull(patientBaseInfoDTO)) {
                    List<Map<String, Object>> buttonList = new ArrayList<>();
                    beneficialCardInfo.put("buttonList", buttonList);
                    Map<String, Object> goToUseButton = new HashMap<>();
                    goToUseButton.put("buttonName", "立即使用");
                    goToUseButton.put("buttonUrl", "https://myhealth.jd.com/jkgl/servicelanding?servicePackageRecordId=" + userServicePackageAllFieldDTO.getRecordId());
                    buttonList.add(goToUseButton);
                }
            }
        }

        // 【服务介绍】
        beneficialDescription.put("title", "服务介绍");
        String description = userServicePackageAllFieldDTO.getDescription();
        List<String> descriptionList = new ArrayList<>();
        if (StringUtil.isNotBlank(description)) {
            String[] descriptionArr = description.split(";");
            descriptionList.addAll(Arrays.asList(descriptionArr));
        }
        beneficialDescription.put("description", descriptionList);

        extendMap.put("beneficialInfo", beneficialInfo);
    }

    private static String getItemName(UserRightItemAllFieldDTO userRightItemAllFieldDTO) {
        if (Objects.isNull(userRightItemAllFieldDTO)) {
            return null;
        }
        StringBuilder itemName = new StringBuilder();
        itemName
            .append(userRightItemAllFieldDTO.getRightItemName())
            .append(" ")
            .append(Objects.equals(-1, userRightItemAllFieldDTO.getTotalNum()) ? "不限次 / " : userRightItemAllFieldDTO.getPeriodTotalNum() + "次 / ");
        String extend = userRightItemAllFieldDTO.getExtend();
        if (StringUtil.isNotBlank(extend)) {
            JSONObject extendJson = JsonUtil.parseObject(extend);
            if (Objects.nonNull(extendJson)) {
                Integer periodNum = extendJson.getInteger("periodNum");
                String periodUnit = extendJson.getString("periodUnit");
                if (Objects.nonNull(periodNum) && StringUtil.isNotBlank(periodUnit)) {
                    itemName.append(periodNum).append(periodUnit);
                }
            }
        }
        return itemName.toString();
    }

}
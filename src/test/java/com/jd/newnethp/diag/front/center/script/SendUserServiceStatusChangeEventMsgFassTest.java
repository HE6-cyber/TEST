package com.jd.newnethp.diag.front.center.script;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.spring.util.RedisLock;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.service.messageframe.MessageFrameUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagDetailExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagDetailDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
import groovy.lang.Binding;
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

import java.util.HashMap;
import java.util.Map;

/**
 * 健管服务包变更事件（私人医生到期提醒）
 * @author chenweixu3
 * @date 2023/5/13 4:06 PM
 **/
@RunWith(PowerMockRunner.class)
@PrepareForTest({ MockUtil.class})
@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
public class SendUserServiceStatusChangeEventMsgFassTest {

    @InjectMocks
    private SendUserServiceStatusChangeEventMsgFass sendUserServiceStatusChangeEventMsgFass;
    @Mock
    private JimRedisService jimRedisService;
    @Mock
    private RedisLock redisLock;
    @Mock
    private DiagDetailExportRpc diagDetailExportRpc;
    @Mock
    private DoctorSearchRpc doctorSearchRpc;
    @Mock
    private MessageFrameUtil messageFrameUtil;

    @Test
    public void test(){
        PowerMockito.when(jimRedisService.exsits(Mockito.anyString())).thenReturn(false);
        PowerMockito.when(jimRedisService.setEx(Mockito.anyString(), Mockito.anyString(), Mockito.anyLong(), Mockito.any())).thenReturn(true);
        PowerMockito.when(redisLock.tryLock(Mockito.anyString(), Mockito.anyString(), Mockito.anyLong(), Mockito.any())).thenReturn(true);
        PowerMockito.when(redisLock.unLock(Mockito.anyString(), Mockito.anyString())).thenReturn(1);
        PowerMockito.when(diagDetailExportRpc.getNethpDiagDetailByOrderId(Mockito.anyLong(), Mockito.anyString())).thenReturn(this.getNethpDiagDetailByOrderId());
        PowerMockito.when(doctorSearchRpc.queryDoctorInfoByDocPin(Mockito.any())).thenReturn(this.queryDoctorInfoByDocPin());
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfo(Mockito.any())).thenReturn(this.queryDoctorBaseInfo());
        PowerMockito.when(messageFrameUtil.sendMessageByEvent(Mockito.any())).thenReturn(null);
        Map<String, Object> param = new HashMap<>();
        param.put("text", "{\"beneficialId\":138813769253313,\"businessFlag\":2,\"employeeRightItemRecordMqBO\":{\"advantageDescription\":\"普通图文%s\",\"avgPrice\":0.00,\"beneficialType\":-1,\"businessFlag\":2,\"businessRightItemId\":138813399105665,\"businessType\":488,\"businessUserRightItemId\":138813769253313,\"category\":2,\"categoryType\":4,\"createTime\":1684807853000,\"creator\":\"lbcs010\",\"dataVersion\":1,\"extend\":\"{\\\"beneficialAttribute\\\":488,\\\"beneficialCategory\\\":4,\\\"beneficialCategoryName\\\":\\\"问诊\\\",\\\"businessCategoryId\\\":138813399105665,\\\"periodDayNum\\\":1,\\\"periodNum\\\":1,\\\"periodUnit\\\":\\\"天\\\",\\\"providerId\\\":208,\\\"relationId\\\":292811731,\\\"userCount\\\":3}\",\"increaseFlag\":1,\"increaseNum\":0,\"isUseStatus\":2,\"jdPrice\":0.00,\"orderId\":123456795011,\"periodRemainingNum\":0,\"periodTotalNum\":3,\"price\":0.00,\"providerId\":208,\"recordId\":138813769252929,\"remainingNum\":0,\"remainingSum\":0.00,\"rightItemBegin\":1684807853000,\"rightItemConfigId\":138813399629953,\"rightItemDescription\":\"普通图文488\",\"rightItemEnd\":1684944000000,\"rightItemName\":\"普通图文488\",\"rightItemPeriodBegin\":1684857600000,\"rightItemPeriodEnd\":1684944000000,\"rightPackageRecordId\":138813769252865,\"servicePackageRecordId\":138813769252865,\"skuId\":10105889,\"status\":5,\"totalNum\":3,\"updateTime\":1684857600123,\"updater\":\"lbcs010\",\"userPin\":\"lbcs010\",\"userType\":1,\"vicePin\":\"zlbcs010\",\"yn\":1},\"eventType\":2,\"flag\":1,\"messageType\":2,\"orderId\":123456795011,\"packageId\":138813769252865,\"rightProvider\":208,\"servicePackageType\":8,\"skuId\":10105889,\"userPin\":\"lbcs010\"}");
//        param.put("text", "{\"beneficialId\":138813769253313,\"businessFlag\":2,\"employeeRightItemRecordMqBO\":{\"advantageDescription\":\"普通图文%s\",\"avgPrice\":0.00,\"beneficialType\":-1,\"businessFlag\":2,\"businessRightItemId\":138813399105665,\"businessType\":488,\"businessUserRightItemId\":138813769253313,\"category\":2,\"categoryType\":4,\"createTime\":1684807853000,\"creator\":\"lbcs010\",\"dataVersion\":1,\"extend\":\"{\\\"beneficialAttribute\\\":488,\\\"beneficialCategory\\\":4,\\\"beneficialCategoryName\\\":\\\"问诊\\\",\\\"businessCategoryId\\\":138813399105665,\\\"periodDayNum\\\":1,\\\"periodNum\\\":1,\\\"periodUnit\\\":\\\"天\\\",\\\"providerId\\\":208,\\\"relationId\\\":292811731,\\\"userCount\\\":3}\",\"increaseFlag\":1,\"increaseNum\":0,\"isUseStatus\":2,\"jdPrice\":0.00,\"orderId\":123456795011,\"periodRemainingNum\":0,\"periodTotalNum\":3,\"price\":0.00,\"providerId\":208,\"recordId\":138813769252929,\"remainingNum\":0,\"remainingSum\":0.00,\"rightItemBegin\":1684807853000,\"rightItemConfigId\":138813399629953,\"rightItemDescription\":\"普通图文488\",\"rightItemEnd\":1684944000000,\"rightItemName\":\"普通图文488\",\"rightItemPeriodBegin\":1684857600000,\"rightItemPeriodEnd\":1684944000000,\"rightPackageRecordId\":138813769252865,\"servicePackageRecordId\":138813769252865,\"skuId\":10105889,\"status\":5,\"totalNum\":3,\"updateTime\":1684857600123,\"updater\":\"lbcs010\",\"userPin\":\"lbcs010\",\"userType\":1,\"vicePin\":\"zlbcs010\",\"yn\":1},\"eventType\":2,\"flag\":1,\"messageType\":2,\"orderId\":123456795011,\"packageId\":138813769252865,\"rightProvider\":208,\"servicePackageType\":8,\"skuId\":10105889,\"userPin\":\"lbcs010\"}");
        final Binding binding = new Binding(param);
        Assert.assertNotNull(sendUserServiceStatusChangeEventMsgFass.run(binding));
    }

    private DiagDetailDTO getNethpDiagDetailByOrderId() {
        String s = "{\"diagExtendsInfoDTO\":{\"created\":1689320635000,\"diagId\":2223415435755652,\"diseasePic\":\"\",\"docFamous\":0,\"docIdcode\":\"12312512352321\",\"docJobType\":1,\"docPrice\":0.000000,\"docSex\":1,\"docTitle\":1,\"drugAllergy\":\"\",\"familyIllHistory\":\"\",\"foodAllergy\":\"\",\"habit\":\"\",\"id\":365557871,\"modified\":1689320634000,\"orderId\":274843032435,\"ownIllHistory\":\"\",\"patientData\":\"{}\",\"patientRelation\":\"1\",\"status\":1,\"thirdDoctorId\":\"314213066341\",\"userIp\":\"11.25.249.30\",\"venderId\":8888},\"diagInfoDTO\":{\"businessData\":\"{\\\"relateDiagId\\\":\\\"2223015318667032\\\",\\\"phoneCountryCode\\\":\\\"86\\\",\\\"userExperienceQuickDiag\\\":true}\",\"businessIdentification\":\"0000000000\",\"businessStatus\":0,\"businessType\":0,\"cancelCode\":0,\"cancelStatus\":0,\"channel\":3,\"created\":1689320635000,\"diagLimitTimes\":2880,\"diagType\":10000,\"diagnoseStatus\":1,\"diseaseDesc\":\"111111111111111111\",\"doctorId\":368413602425,\"doctorName\":\"测试卜明辉\",\"doctorPin\":\"jd_UJvmdYhQykzg\",\"evaluated\":false,\"evaluatedInteger\":0,\"firstDepartmentCode\":85,\"firstDepartmentName\":\"全科\",\"hasRx\":false,\"hasRxInteger\":0,\"hospitalCode\":15210153608,\"hospitalName\":\"银川京东互联网医院\",\"id\":366155754,\"innerBusinessData\":\"{\\\"sidStyle\\\":2,\\\"persistenceType\\\":\\\"1\\\",\\\"productId\\\":100058327427,\\\"patientInitials\\\":\\\"C\\\",\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":1458075}],\\\"doctorPartnerData\\\":{},\\\"submitOrgId\\\":\\\"0\\\",\\\"sid\\\":\\\"dyf2-c6c67d186128b5f5c161736818dbf459\\\",\\\"businessScene\\\":67,\\\"sceneCode\\\":\\\"basic\\\",\\\"businessGraySign\\\":\\\"00000000\\\",\\\"isTrade\\\":12,\\\"patientPinyin\\\":\\\"CL\\\",\\\"payTimeOut\\\":86400,\\\"autoReferral\\\":1,\\\"customerTags\\\":[24],\\\"mediaFlag\\\":{},\\\"initialLimitTimes\\\":2880}\",\"innerBusinessDataInfo\":{\"autoReferral\":1,\"businessGraySign\":\"00000000\",\"businessScene\":67,\"customerTags\":[24],\"doctorAffiliationList\":[{\"affiliationName\":\"京东互医\",\"affiliation\":3,\"id\":1458075}],\"doctorPartnerData\":{},\"initialLimitTimes\":2880,\"isTrade\":12,\"mediaFlag\":{},\"patientInitials\":\"C\",\"patientPinyin\":\"CL\",\"payTimeOut\":86400,\"persistenceType\":\"1\",\"productId\":100058327427,\"sceneCode\":\"basic\",\"sid\":\"dyf2-c6c67d186128b5f5c161736818dbf459\",\"sidStyle\":2,\"submitOrgId\":\"0\"},\"modified\":1689320634000,\"needRx\":false,\"needRxInteger\":0,\"operator\":false,\"orderDueSum\":0.000000,\"orderId\":274843032435,\"orderSettlePrice\":0.000000,\"orderSum\":0.000000,\"orderTime\":1689320635000,\"orderType\":135,\"patientAgeString\":\"24岁\",\"patientBirthday\":921686400000,\"patientId\":12597152938627,\"patientName\":\"柴林\",\"patientPhone\":\"15130236789\",\"patientSex\":1,\"payStatus\":82,\"payTime\":1689320635000,\"payType\":4,\"paymentTimeoutCountdown\":86156,\"platformDiagId\":2223415435755652,\"rxStatus\":0,\"secondDepartmentCode\":7300230,\"secondDepartmentName\":\"全科\",\"serviceType\":1,\"sid\":\"dyf2-c6c67d186128b5f5c161736818dbf459\",\"skuId\":100058327427,\"status\":1,\"subsystemDiagSource\":1,\"tenantType\":\"JD8888\",\"topicType\":2,\"userPhone\":\"15130236789\",\"userPin\":\"此森\",\"venderId\":8888,\"version\":3}}";
        return JsonUtil.parseObject(s, new TypeReference<DiagDetailDTO>(){});
    }

    private DoctorBaseInfoClientDTO queryDoctorBaseInfo() {
        String s = "{\"affiliationBelong\":435,\"affiliationSource\":173,\"city\":\"东城区\",\"cityId\":2802,\"commonName\":\"协和医院,北京协和,北京协和医院\",\"created\":1621921525000,\"departId\":13,\"departName\":\"中医科\",\"docGoodAt\":\"阳痿，早泄，射精过快，器官敏感，尿频，尿急，勃起不坚，中途疲软射精无力，肾虚，阴虚火旺，脾肾阳虚，肝气郁结，气滞血瘀，湿热下注，下焦湿热，中气不足，湿气重，痰湿，补气养血，祛湿排毒，疏肝，降火，脾虚，舌诊，虚汗，肝胆湿热，心脾两虚，便秘，咳嗽、肺炎、慢性支气管炎、阻塞性肺炎；冠心病、心功能不全、高血压、高脂血症、脑梗塞、脑供血不足、耳呜耳聋、头痛、眩晕、失眠；胃脘痛、腹泻、慢性胃炎、胃溃疡、慢性结肠炎；风湿类风湿性关节炎、干燥综合症、糖尿病；乳腺肿瘤、乳癌增生；带状疱疹、黄褐斑、痤疮、银屑病、湿疹；痛经、月经失调、男性前列腺炎、前列腺增生等。\",\"docIdCode\":\"141110000003067\",\"docIntro\":\"女，副主任医师，副教授。从事中医临床工作30余年，并致力于中医临床教学及临床科研工作。在临床中对常见病、疑难病的诊治，积累了丰富经验，深受患者欢迎。\",\"docName\":\"杨瑞平\",\"doctorHeadPic\":\"jfs/t1/196470/19/39729/37483/649e5923F47b69d9b/5c2dbe994a9ac117.jpg\",\"doctorId\":297111874444,\"doctorSex\":2,\"doctorTitleId\":2,\"doctorTitleName\":\"副主任医师\",\"doctorType\":1,\"famous\":true,\"fullRecommend\":0,\"hospitalGrade\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010071604,\"hospitalName\":\"中国医学科学院北京协和医院\",\"isFreeClinic\":0,\"isOverload\":0,\"jobType\":1,\"modified\":1688099112000,\"operationalOpenRxStatus\":1,\"orgUnit\":\"750\",\"pin\":\"YRP1988928\",\"professionType\":1,\"professionTypeName\":\"医生\",\"province\":\"北京\",\"provinceId\":1,\"region\":\"\",\"secondDepartId\":7300224,\"secondDepartName\":\"中医男科\",\"status\":1,\"tenantId\":\"JD8888\",\"testFlag\":0,\"visibleStatus\":1}";
        return JsonUtil.parseObject(s, new TypeReference<DoctorBaseInfoClientDTO>(){});
    }

    private DoctorInfoDetailClientDTO queryDoctorInfoByDocPin() {
        String s = "{\"affiliationBelong\":125,\"affiliationBelongName\":\"上海银发通互联网医院\",\"affiliationList\":[{\"affiliation\":3,\"affiliationName\":\"京东互医\",\"id\":1456726}],\"affiliationSource\":125,\"canOpenRx\":1,\"canOpenTcmRx\":0,\"city\":\"营口市\",\"cityId\":609,\"createdTime\":1681797102000,\"departmentId\":85,\"departmentName\":\"全科\",\"docIdCode\":\"110210803000052\",\"doctorGoodAt\":\"内科基础疾病\",\"doctorHeadPic\":\"jfs/t1/167558/27/36709/1963/643e2e14Fff95e291/f8a16df9f0280709.jpg\",\"doctorId\":366413596600,\"doctorIntro\":\"西市王殿馥西医内科诊所\",\"doctorName\":\"王殿馥\",\"doctorPin\":\"jd_nBmQmELrmjtK\",\"doctorServiceInfoClientDTO\":[{\"businessTypeId\":1,\"canOpenRx\":true,\"created\":1681797102000,\"doctorId\":366413596600,\"jdPrice\":0.000000,\"onSellStatus\":8,\"originDocId\":\"366413782859\",\"originPrice\":0.000000,\"sceneCode\":\"basic\",\"sceneCodeName\":\"基本场景\",\"serviceGroupId\":1011,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":100050086506,\"skuImg\":\"jfs/t1/116255/29/38455/83176/64996930F259f090a/33cf53ff7b68f013.png\",\"skuName\":\"王殿馥 全科 主治医师 西市王殿馥西医内科诊所\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD1000\"},{\"businessTypeId\":0,\"canOpenRx\":true,\"created\":1681797129000,\"doctorId\":366413596600,\"jdPrice\":30.000000,\"onSellStatus\":8,\"originDocId\":\"366413782859\",\"originPrice\":30.000000,\"originProductId\":\"366413756509\",\"sceneCode\":\"basic\",\"sceneCodeName\":\"基本场景\",\"serviceGroupDescClientDTO\":{\"descDetailList\":[\"医生接诊后48小时内可不限次交流\",\"医生未回复退款\"],\"serviceGroupId\":1,\"title\":\"通过文字、图片与医生线上进行沟通\"},\"serviceGroupId\":1,\"serviceLength\":172800,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":100057205457,\"skuImg\":\"jfs/t1/85708/16/38958/83176/64996930F9ea20804/defeb9a832e07b03.png\",\"skuName\":\"王殿馥 全科 主治医师 西市王殿馥西医内科诊所\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD1000\"},{\"businessTypeId\":4,\"canOpenRx\":true,\"created\":1681800066000,\"doctorId\":366413596600,\"jdPrice\":0.000000,\"onSellStatus\":8,\"originDocId\":\"366413782859\",\"originPrice\":0.000000,\"sceneCode\":\"basic\",\"sceneCodeName\":\"基本场景\",\"serviceGroupId\":1015,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":100057209103,\"skuImg\":\"jfs/t1/200582/22/38172/83176/64996930Ffb1bf689/bc500d7fee8da3ac.png\",\"skuName\":\"王殿馥 全科 主治医师 西市王殿馥西医内科诊所\",\"sourceId\":1,\"sourceName\":\"京东\",\"tenantId\":\"JD1000\"}],\"doctorSexId\":2,\"doctorTitleId\":3,\"doctorTitleName\":\"主治医师\",\"doctorType\":1,\"famous\":false,\"fastRx\":true,\"fullRecommend\":0,\"hospitalGradeId\":1,\"hospitalGradeName\":\"一级医院\",\"hospitalId\":16512550435,\"hospitalName\":\"西市王殿馥西医内科诊所\",\"isFreeClinic\":0,\"isFullRecommend\":0,\"isOverload\":0,\"jobType\":1,\"operationalOpenRxStatus\":1,\"orgUnit\":\"1466\",\"originDocId\":\"366413782859\",\"phone\":\"19975988806\",\"practiceTime\":1487606400000,\"practiceUrl\":\"jfs/t1/105122/36/29730/19657/6499692eF6ad3ee74/8fc41b57b9eb9c0a.jpg,jfs/t1/88982/28/29689/38138/6499692eFf19140c8/abe54db34b84be14.jpg,jfs/t1/96865/10/39012/26084/6499692eFa204bdb0/5841fb51ba189cc7.jpg,jfs/t1/200355/39/38145/42553/6499692eFfba06306/3f347d3e37388fc3.jpg,jfs/t1/216995/23/27546/38436/6499692fFfde9f903/6524021d1a9c6497.jpg\",\"professionInfoList\":[{\"professionName\":\"医生\",\"professionType\":1}],\"province\":\"辽宁\",\"provinceId\":8,\"secondDepartId\":7300230,\"secondDepartName\":\"全科\",\"status\":1,\"tenantId\":\"JD1000\",\"testFlag\":0,\"visibleStatus\":1}";
        return JsonUtil.parseObject(s, new TypeReference<DoctorInfoDetailClientDTO>(){});
    }

}
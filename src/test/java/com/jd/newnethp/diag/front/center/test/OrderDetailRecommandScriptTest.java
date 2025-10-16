//package com.jd.newnethp.diag.front.center;
//
//import com.google.common.collect.Lists;
//import com.jd.medicine.b2c.base.export.domain.JsfResult;
//import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.nethp.rx.doctor.export.dto.RxInfoDTO;
//import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
//import com.jd.newnethp.diag.front.center.export.grayscale.dto.BusinessTouchstoneResult;
//import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
//import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListResultDTO;
//import com.jd.newnethp.diag.front.center.export.patient.gw.dto.MainOrderDetailDTO;
//import com.jd.newnethp.diag.front.center.service.doctor.dto.OrderDetailContextDTO;
//import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
//import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBaseInfoService;
//import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
//import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
//import com.jd.newnethp.diag.front.center.service.vega.script.OrderDetailContentScript;
//import com.jd.newnethp.diag.front.center.service.vega.script.OrderRecommendDoctorFlagScript;
//import com.jdh.nethp.doctor.base.client.dto.depart.TenantLineDepartClientDTO;
//import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
//import com.jdh.nethp.doctor.base.client.service.department.DepartmentInfoSearchExportClient;
//import com.kvn.mockj.reflection.MockR;
//import com.kvn.mockj.reflection.TypeReference;
//import groovy.lang.Binding;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.Mockito;
//import org.mockito.internal.util.MockUtil;
//import org.powermock.api.mockito.PowerMockito;
//import org.powermock.core.classloader.annotations.PowerMockIgnore;
//import org.powermock.core.classloader.annotations.PrepareForTest;
//import org.powermock.modules.junit4.PowerMockRunner;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.util.HashMap;
//import java.util.List;
//
///**
// * @author zhangjunyi7
// * @version 1.0
// * @date 2023/5/14 13:45
// */
//@RunWith(PowerMockRunner.class)
//@PrepareForTest({MockUtil.class})
//@PowerMockIgnore("javax.management.*")
//public class OrderDetailRecommandScriptTest {
//
//    @Mock
//    DoctorSearchRpc doctorSearchRpc;
//
//    @Mock
//    GrayscaleService grayscaleService;
//
//    @Mock
//    DoctorBaseInfoService doctorBaseInfoService;
//
//    @Mock
//    RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;
//
//    @Mock
//    DepartmentInfoSearchExportClient departmentInfoSearchExportClient;
//
//    @InjectMocks
//    OrderDetailContentScript orderDetailContentScript;
//
//    @InjectMocks
//    OrderRecommendDoctorFlagScript orderRecommendDoctorFlagScript;
//
//    @Test
//    public void recommand() {
//        PowerMockito.when(grayscaleService.getBusinessTouchstoneResult(Mockito.any())).thenReturn(this.stone());
//        PowerMockito.when(doctorBaseInfoService.queryDoctorList(Mockito.any(), Mockito.any())).thenReturn(this.getDoctor());
//        PowerMockito.when(rxCenterDoctorExportServiceRpc.findRxInfoListByDiagId(Mockito.any(), Mockito.any())).thenReturn(this.getRxInfo());
//        PowerMockito.when(departmentInfoSearchExportClient.queryDepartByParam(Mockito.any(), Mockito.any())).thenReturn(this.getDept());
//        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfoByDocId(Mockito.any(), Mockito.any())).thenReturn(this.getOneDoctor());
//        Binding binding = this.getBinding();
//        orderDetailContentScript.run(binding);
//        orderRecommendDoctorFlagScript.run(binding);
//        MainOrderDetailDTO result = this.getResult(binding);
//        String s = JsonUtil.toJSONString(result);
//        System.out.println("-------------------");
//        System.out.println(s);
//    }
//
//    private DoctorBaseInfoClientDTO getOneDoctor() {
//        DoctorBaseInfoClientDTO random1 = MockR.random(new TypeReference<DoctorBaseInfoClientDTO>() {});
//        random1.setProfessionType(2);
//        return random1;
//    }
//
//    private JsfResult<TenantLineDepartClientDTO> getDept() {
//        TenantLineDepartClientDTO departClientDTO = new TenantLineDepartClientDTO();
//        departClientDTO.setDepartName("部门1");
//        departClientDTO.setDiseaseDesc("lala");
//
//        JsfResult jsfResult = JsfResultUtil.buildSuccessJsfResult(departClientDTO);
//        return jsfResult;
//    }
//
//    private List<com.jd.nethp.rx.doctor.export.dto.RxInfoDTO> getRxInfo() {
//
//        String json = "[{\"ageString\":\"\",\"businessMark\":\"11\",\"checkedTime\":1684320162000,\"checkerName\":\"迎检平台\",\"checkerPin\":\"huangchunyan8\",\"checkerSignature\":\"jfs/t1/188837/38/19962/874/612447b9Edabe1821/147c21357373deba.png\",\"created\":\"2023-05-17 18:42:07\",\"customDiagResult\":\"感冒 \",\"deleteRx\":false,\"departmentCode\":\"7300230\",\"departmentName\":\"全科\",\"diagId\":2217613393656098,\"diagResult\":\"感冒 \",\"doctorName\":\"测试老王\",\"doctorPhone\":\"18604405221\",\"doctorPin\":\"jd_7bcff2f106055\",\"doctorSignature\":\"jfs/t1/27521/30/17116/870/62a7ea25E2a6b77b8/5443a5b915b01934.png\",\"doctorTitle\":\"主任医师\",\"hospitalCode\":\"15710708402\",\"hospitalName\":\"中国医学科学院北京协和医院西院\",\"hospitalVenderId\":8888,\"imLongRx\":false,\"innerBusinessData\":\"{\\\"businessScene\\\":204,\\\"orgUnit\\\":\\\"1251\\\",\\\"drugMenuFlag\\\":0,\\\"businessB2cKey\\\":\\\"1922272630000163\\\",\\\"receptionFirstDepartmentCode\\\":\\\"85\\\",\\\"receptionFirstDepartmentName\\\":\\\"全科\\\",\\\"diagOrderId\\\":\\\"271198194874\\\",\\\"sid\\\":\\\"dyf2-457664008dc610cf0d1852b1478df611\\\"}\",\"noticeInfo\":\"\",\"orgUnit\":\"1251\",\"originAuditorName\":\"迎检平台\",\"originDiagId\":\"2217613393656098\",\"patientAge\":0,\"patientName\":\"王飞\",\"patientPhone\":\"14747430693\",\"patientSex\":2,\"rxCreateTime\":\"2023-05-17 18:42:42\",\"rxExpiry\":\"2023-05-20 18:42:42\",\"rxId\":12176756445219,\"rxStatus\":9,\"rxStatusShowEnum\":\"USED\",\"rxType\":1,\"source\":13,\"storeId\":23827790,\"usable\":1,\"userPin\":\"jd_szSfhLxzlpxP\",\"venderId\":10264488}]";
//        List<com.jd.nethp.rx.doctor.export.dto.RxInfoDTO> list = JsonUtil.parseObject(json, new com.alibaba.fastjson.TypeReference<List<com.jd.nethp.rx.doctor.export.dto.RxInfoDTO>>(){});
////        RxInfoDTO random1 = MockR.random(new TypeReference<RxInfoDTO>() {});
////        random1.setId(1L);
////        random1.setRxStatus(3);
////        random1.setRxCreateTime("2023-05-11 00:00:01");
////        RxInfoDTO random2 = MockR.random(new TypeReference<RxInfoDTO>() {});
////        random2.setId(2L);
////        random2.setRxStatus(3);
////        random2.setRxCreateTime("2023-05-11 00:00:02");
////        RxInfoDTO random3 = MockR.random(new TypeReference<RxInfoDTO>() {});
////        random3.setRxCreateTime("2023-05-12 00:00:02");
////        List<RxInfoDTO> list = Lists.newArrayList();
////        list.add(random1);
////        list.add(random2);
////        list.add(random3);
//        return list;
//    }
//
//    private DoctorListResultDTO getDoctor() {
//        DoctorListResultDTO random = MockR.random(new TypeReference<DoctorListResultDTO>() {});
//        List<DoctorListItemDTO> doctorList = random.getDoctorList();
//        DoctorListItemDTO random1 = MockR.random(new TypeReference<DoctorListItemDTO>() {});
//        DoctorListItemDTO random2 = MockR.random(new TypeReference<DoctorListItemDTO>() {});
//        DoctorListItemDTO random3 = MockR.random(new TypeReference<DoctorListItemDTO>() {});
//        DoctorListItemDTO random4 = MockR.random(new TypeReference<DoctorListItemDTO>() {});
//        DoctorListItemDTO random5 = MockR.random(new TypeReference<DoctorListItemDTO>() {});
//        doctorList.add(random1);
//        doctorList.add(random2);
//        doctorList.add(random3);
//        doctorList.add(random4);
//        doctorList.add(random5);
//        return random;
//    }
//
//    private MainOrderDetailDTO getResult( Binding binding) {
//        Object paramObj = binding.getVariable("param");
//        HashMap<String,Object> mapOrderDetailContextDTO = (HashMap<String,Object>)paramObj;
//        OrderDetailContextDTO orderDetailContextDTO = (OrderDetailContextDTO)mapOrderDetailContextDTO.get("orderDetailContextDTO");
//        MainOrderDetailDTO result = orderDetailContextDTO.getResult();
//        return result;
//    }
//
//    private BusinessTouchstoneResult stone() {
//        BusinessTouchstoneResult businessTouchstoneResult = MockR.random(new TypeReference<BusinessTouchstoneResult>(){});
//        businessTouchstoneResult.setGrayscaleResult("recommand");
//        return businessTouchstoneResult;
//    }
//
//
//    private Binding getBinding() {
//        OrderDetailContextDTO orderDetailContextDTO = this.getOrderDetailContextDTO();
//        Binding binding = new Binding();
//        HashMap<String,Object> mapOrderDetailContextDTO = new HashMap<>();
//        binding.setVariable("param", mapOrderDetailContextDTO);
//        mapOrderDetailContextDTO.put("orderDetailContextDTO", orderDetailContextDTO);
//        return binding;
//    }
//
//    private OrderDetailContextDTO getOrderDetailContextDTO(){
//        String qq = "{\"logId\":\"0b435d09lfq6yr0r-14416\",\"nethpDiagExtendsInfo\":{\"cancelOperator\":\"SYSTEM\",\"cancelOperatorDetail\":\"系统\",\"couponSum\":0.000000,\"created\":1679642695000,\"diagId\":22122431334620,\"docFamous\":0,\"docJobType\":1,\"docPrice\":0.000000,\"docSex\":2,\"docTitle\":1,\"drugAllergy\":\"\",\"familyIllHistory\":\"\",\"foodAllergy\":\"\",\"habit\":\"\",\"id\":316539730,\"modified\":1679729711000,\"orderId\":262634072146,\"ownIllHistory\":\"\",\"patientData\":\"{}\",\"picInfos\":[],\"status\":1,\"thirdDoctorId\":\"202110328004\",\"userIp\":\"11.40.73.27\",\"venderId\":8888},\"nethpDiagInfo\":{\"businessData\":\"{\\\"medicineInfo\\\":\\\"散风通窍滴丸100丸X1\\\",\\\"phoneCountryCode\\\":\\\"86\\\",\\\"merchantId\\\":\\\"12505136\\\",\\\"businessB2cKey\\\":\\\"1916411250000355\\\",\\\"drugSkuInfos\\\":[{\\\"skuName\\\":\\\"扬子江龙凤堂散风通窍滴丸100丸 10盒\\\",\\\"price\\\":140.00,\\\"num\\\":1,\\\"drugImgUrl\\\":\\\"jfs/t1/223234/11/15454/81035/63097549E2a3db07d/2f99351abadd122a.png\\\",\\\"skuId\\\":10059155418363}],\\\"symptomInfo\\\":\\\"鼻炎,鼻塞\\\",\\\"popRxDrugParamList\\\":[{\\\"skuName\\\":\\\"扬子江龙凤堂散风通窍滴丸100丸 10盒\\\",\\\"price\\\":140,\\\"drugImgUrl\\\":\\\"jfs/t1/223234/11/15454/81035/63097549E2a3db07d/2f99351abadd122a.png\\\",\\\"specialMark\\\":\\\"{\\\\\\\"buyNum\\\\\\\":1,\\\\\\\"suitNum\\\\\\\":10}\\\",\\\"shopId\\\":\\\"12505136\\\",\\\"shopType\\\":\\\"2\\\",\\\"drugNum\\\":10,\\\"skuId\\\":\\\"10059155418363\\\"}],\\\"diseaseInfo\\\":\\\"鼻炎、鼻塞;我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\\\"}\",\"businessId\":\"0b72b94c-fcf0-4dc3-a098-aaa2ccfdbc4f\",\"businessIdentification\":\"0100000000\",\"businessStatus\":0,\"businessType\":4,\"cancelCode\":12,\"cancelReason\":\"24小时未接诊，系统自动拒诊\",\"cancelReasonCode\":35,\"cancelStatus\":42,\"cancelTime\":1679729711000,\"channel\":2,\"created\":1679642695000,\"diagLimitTimes\":30,\"diagType\":10004,\"diagnoseStatus\":1,\"diseaseDesc\":\"鼻炎、鼻塞;需开药:散风通窍滴丸100丸X1。我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\",\"doctorId\":202110328004,\"doctorName\":\"购药开方服务\",\"evaluated\":false,\"evaluatedInteger\":0,\"hasRx\":false,\"hasRxInteger\":0,\"hospitalCode\":15210153608,\"hospitalName\":\"银川京东互联网医院\",\"id\":316939424,\"innerBusinessData\":\"{\\\"autoReferral\\\":1,\\\"businessGraySign\\\":\\\"00000000\\\",\\\"businessScene\\\":203,\\\"customerTags\\\":[24],\\\"doctorAffiliationList\\\":[{\\\"affiliationName\\\":\\\"京东互医\\\",\\\"affiliation\\\":3,\\\"id\\\":20738}],\\\"initialLimitTimes\\\":30,\\\"interrogationReferralCount\\\":1,\\\"isTrade\\\":12,\\\"jmiPass\\\":0,\\\"patientInitials\\\":\\\"W\\\",\\\"patientPinyin\\\":\\\"WZL\\\",\\\"payTimeOut\\\":900,\\\"persistenceType\\\":\\\"1\\\",\\\"preTriageBusinessData\\\":{\\\"aiTriage\\\":\\\"2\\\",\\\"triageDepCode\\\":\\\"7300085\\\"},\\\"productId\\\":9056619,\\\"realDoctorName\\\":\\\"测试caiyaling3\\\",\\\"referralSid\\\":\\\"dyf2-3510cca55e1203c1b8bad2b2f0d7fd1b\\\",\\\"sceneCode\\\":\\\"basic\\\",\\\"sidStyle\\\":2,\\\"submitOrgId\\\":\\\"0\\\"}\",\"innerBusinessDataInfo\":{\"autoReferral\":1,\"businessGraySign\":\"00000000\",\"businessScene\":203,\"customerTags\":[24],\"doctorAffiliationList\":[{\"affiliationName\":\"京东互医\",\"affiliation\":3,\"id\":20738}],\"initialLimitTimes\":30,\"interrogationReferralCount\":1,\"isTrade\":12,\"jmiPass\":0,\"patientInitials\":\"W\",\"patientPinyin\":\"WZL\",\"payTimeOut\":900,\"persistenceType\":\"1\",\"preTriageBusinessData\":{\"aiTriage\":\"2\",\"triageDepCode\":\"7300085\"},\"productId\":9056619,\"realDoctorName\":\"测试caiyaling3\",\"referralSid\":\"dyf2-3510cca55e1203c1b8bad2b2f0d7fd1b\",\"sceneCode\":\"basic\",\"sidStyle\":2,\"submitOrgId\":\"0\"},\"modified\":1679729711000,\"needRx\":true,\"needRxInteger\":1,\"operator\":false,\"orderDueSum\":0.000000,\"orderId\":262634072146,\"orderSettlePrice\":3.000000,\"orderSum\":0.000000,\"orderTime\":1679642695000,\"orderType\":135,\"patientAgeString\":\"32岁\",\"patientBirthday\":662659200000,\"patientId\":12637157787727,\"patientName\":\"文字链\",\"patientPhone\":\"18514662866\",\"patientSex\":1,\"payStatus\":83,\"payTime\":1679642695000,\"payType\":4,\"platformDiagId\":22122431334620,\"rxStatus\":0,\"secondDepartmentCode\":7300085,\"secondDepartmentName\":\"产科\",\"serviceType\":1,\"skuId\":9056619,\"status\":1,\"subsystemDiagSource\":11,\"tenantType\":\"JD8888\",\"topicType\":2,\"userPhone\":\"18514662866\",\"userPin\":\"13522505057_p\",\"venderId\":8888,\"version\":307},\"orderDetailModuleDTO\":{\"orderDetailConfig\":{\"orderDetailFloor\":[\"orderDetailOrderInfo\",\"orderDetailDoctorInfo\",\"orderDetailButtonFass\",\"OrderDetailRecommendQuickConsultation\"],\"recommendQuickConsultation\":{\"doctorPic\":\"\",\"buttonName\":\"咨询专业医生\",\"content2\":\"智能匹配，妙计节奏，权威解答\",\"defaultTitle\":\"在线咨询\",\"title\":\"在线咨询{diagResult}相关问题\",\"content\":\"快速问医生\"}},\"orderDetailModuleList\":[\"orderDetailOrderInfo\",\"orderDetailDoctorInfo\",\"orderDetailButtonFass\",\"OrderDetailRecommendQuickConsultation\"],\"pin\":\"13522505057_p\"},\"orderDetailParam\":{\"orderId\":262634072146,\"userPin\":\"13522505057_p\"},\"result\":{\"businessType\":4,\"cancelCode\":12,\"cancelReason\":\"24小时未接诊，系统自动拒诊\",\"cancelReasonCode\":35,\"cancelStatus\":42,\"diagType\":10004,\"diagnoseStatus\":1,\"diseaseDesc\":\"鼻炎、鼻塞;需开药:散风通窍滴丸100丸X1。我确认线下已确诊此疾病并使用过该药，且无过敏史、无相关禁忌症和不良反应。\",\"doctorId\":202110328004,\"doctorName\":\"购药开方服务\",\"evaluated\":false,\"hasDiagRecord\":false,\"hospitalName\":\"银川京东互联网医院\",\"orderId\":262634072146,\"orderSum\":0.000000,\"patientName\":\"文字链\",\"patientSex\":1,\"payStatus\":83,\"secondDepartmentCode\":7300085,\"serviceType\":1,\"status\":1,\"tenantType\":\"JD8888\"}}";
//        OrderDetailContextDTO orderDetailContextDTO = JsonUtil.parseObject(qq, new com.alibaba.fastjson.TypeReference<OrderDetailContextDTO>() {});
//
//        NethpDiagInfo nethpDiagInfo = orderDetailContextDTO.getNethpDiagInfo();
//        nethpDiagInfo.setDoctorPin("zjy");
//        return orderDetailContextDTO;
//    }
//}

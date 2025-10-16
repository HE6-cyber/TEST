package com.jd.newnethp.diag.front.center.pagesupport;
import java.text.ParseException;
import java.util.*;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.googlecode.aviator.AviatorEvaluator;
import com.jd.medicine.base.common.util.DateUtil;
import com.jd.health.management.platform.employee.export.dto.AppOrderDetailDTO;
import com.jd.health.management.platform.employee.export.dto.CouponDetailDTO;
import com.jd.health.management.platform.employee.export.dto.PackageCouponDTO;
import com.jd.health.management.platform.employee.export.dto.UserServicePackageDTO;
import com.jd.medicine.base.common.spring.service.JimRedisService;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.inventory.export.dto.ActivityInfoDTO;
import com.jd.medicine.inventory.export.dto.CouponTemplateDTO;
import com.jd.medicine.settlement.purse.export.dto.PlusBeneficialRemainDTO;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.constants.PageSupportConstant;
import com.jd.newnethp.diag.front.center.common.domain.PageSupportContext;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.EnvUtil;
import com.jd.newnethp.diag.front.center.common.utils.FrontParseParamterUtil;
import com.jd.newnethp.diag.front.center.common.utils.JSLTUtil;
import com.jd.newnethp.diag.front.center.export.dto.diagorder.InnerBusinessData;
import com.jd.newnethp.diag.front.center.export.grayscale.dto.PageTouchstoneResult;
import com.jd.newnethp.diag.front.center.script.PageSupportAppointmentColumnInit;
import com.jd.newnethp.diag.front.center.script.PageSupportHeadTips01Init;
import com.jd.newnethp.diag.front.center.script.PageSupportHeadTips02Init;
import com.jd.newnethp.diag.front.center.script.pagesupport.*;
import com.jd.newnethp.diag.front.center.service.grayscale.GrayscaleService;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.domain.PageSupportStudioInfo;
import com.jd.newnethp.diag.front.center.service.pagesupport.impl.initdata.*;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.patient.im.ImService;
import com.jd.newnethp.diag.front.center.service.patient.submitorderscard.dto.SubmitOrderCardContext;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.ImDiagQueryExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.doctor.RxCenterDoctorExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientAuthorizeInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.patient.PatientDiagRecordInfoQueryExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.MessageSendExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.usersdk.UserInfoSDKService;
import com.jd.newnethp.diag.front.center.service.vega.VegaService;
import com.jd.newnethp.in.diag.export.im.dto.CurrentContentDTO;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.pop.patient.client.domain.authorize.PatientAuthorizeInfoClientDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoDTO;
import com.jd.pop.patient.client.domain.diagrecord.PatientDiagRecordInfoParam;
import com.jd.user.sdk.export.domain.UserBasicInfoVo;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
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

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PageSupportTest {

    @InjectMocks
    private PageSupportPatientRecordInfoInitServiceImpl pageSupportPatientRecordInfoInitServiceImpl;

    @InjectMocks
    private PageSupportRxPageSupportInitServiceImpl pageSupportRxPageSupportInitService;

    @InjectMocks
    private PageSupportPatientAuthorizeInitServiceImpl pageSupportPatientAuthorizeInitServiceImpl;

    @InjectMocks
    private PageSupportDoctorInfoForAppInitServiceImpl pageSupportDoctorInfoForAppInitService;

    @InjectMocks
    private PageSupportImMessageInitServiceImpl pageSupportImMessageInitService;

    @InjectMocks
    private PageSupportMarkPatientReadInitServiceImpl pageSupportMarkPatientReadInitService;

    @InjectMocks
    private PageSupportCycleInitServiceImpl pageSupportCycleInitService;

    @Mock
    private PatientDiagRecordInfoQueryExportServiceRpc patientDiagRecordInfoQueryExportServiceRpc;

    @Mock
    private RxCenterDoctorExportServiceRpc rxCenterDoctorExportServiceRpc;

    @Mock
    private PatientAuthorizeInfoQueryExportServiceRpc patientAuthorizeInfoQueryExportServiceRpc;


    @Mock
    private DoctorSearchRpc doctorSearchRpc;


    @InjectMocks
    private PageSupportUserInfoInitServiceImpl pageSupportUserInfoInitService;

    @Mock
    private UserInfoSDKService userInfoSDKService;

    @Mock
    private ImDiagQueryExportRpc imDiagQueryExportRpc;

    @Mock
    private ImService imService;


    @Mock
    private JimRedisService jimRedisService;

    @InjectMocks
    private PageSupportAppointmentColumnInit pageSupportAppointmentColumnInit;


    @InjectMocks
    private PageSupportHeadTips01Init pageSupportHeadTips01Init;


    @InjectMocks
    private PageSupportHeadTips02Init pageSupportHeadTips02Init;

    @InjectMocks
    private PageSupportRxButtonInit pageSupportRxButtonInit;

    @InjectMocks
    private PageSupportHealthRecordButtonInit pageSupportHealthRecordButtonInit;

    @InjectMocks
    private PageSupportGrayScaleInit pageSupportGrayScaleInit;

    @InjectMocks
    private PageSupportSupplementButtonSentTimeInit pageSupportSupplementButtonSentTimeInit;
    @Mock
    private EnvUtil envUtil;


    @Mock
    private MessageSendExportRpc messageSendExportRpc;

    @Mock
    private GrayscaleService grayscaleService;

    @InjectMocks
    private PageSupportChangeAppointmentInit pageSupportChangeAppointmentInit;

    @InjectMocks
    private PageSupportChangePhoneInit pageSupportChangePhoneInit;


    @Mock
    private VegaService vegaService;

    @Test
    public void pageSupportHeadTips02Init() throws Throwable{
        PageSupportContext pageSupportContext = new PageSupportContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = new com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData();
        Map mediaFlag = new HashMap();
        mediaFlag.put("appointTimeChange",1);
        mediaFlag.put("mediaStatus",2);
        innerBusinessData.setMediaFlag(mediaFlag);
        innerBusinessData.setBusinessGraySign("000011");
        innerBusinessData.setTelephoneServiceLength(100000);
        diagInfoDTO.setInnerBusinessData(JsonUtil.toJSONStringWithDateFormat(innerBusinessData));
        contextParam.put("diagInfo", diagInfoDTO);
        Map<String, Object> param = new HashMap<>();
        param.put("param", pageSupportContext);
        final Binding binding = new Binding(param);
        final Object result = pageSupportHeadTips02Init.run(binding);
        System.out.println(JsonUtil.toJSONString(result));
    }

    @Test
    public void pageSupportHeadTips01Init() throws Throwable{
        PageSupportContext pageSupportContext = new PageSupportContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = new com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData();
        Map mediaFlag = new HashMap();
        mediaFlag.put("appointTimeChange",1);
        mediaFlag.put("mediaStatus",2);
        innerBusinessData.setMediaFlag(mediaFlag);
        innerBusinessData.setBusinessGraySign("000011");
        innerBusinessData.setTelephoneServiceLength(100000);
        diagInfoDTO.setInnerBusinessData(JsonUtil.toJSONStringWithDateFormat(innerBusinessData));
        contextParam.put("diagInfo", diagInfoDTO);
        Map<String, Object> param = new HashMap<>();
        param.put("param", pageSupportContext);
        final Binding binding = new Binding(param);
        final Object result = pageSupportHeadTips01Init.run(binding);
        System.out.println(JsonUtil.toJSONString(result));
    }

    @Test
    public void nhfEnterDiagOpenInputBox() throws Throwable{
        PageSupportContext pageSupportContext = new PageSupportContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = new com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData();
        Map mediaFlag = new HashMap();
        mediaFlag.put("appointTimeChange",1);
        mediaFlag.put("mediaStatus",2);
        innerBusinessData.setMediaFlag(mediaFlag);
        innerBusinessData.setBusinessGraySign("000011");
        diagInfoDTO.setInnerBusinessData(JsonUtil.toJSONStringWithDateFormat(innerBusinessData));
        contextParam.put("diagInfo", diagInfoDTO);
        Map<String, Object> param = new HashMap<>();
        param.put("param", pageSupportContext);

        Map ret = new HashMap();
        ret.put("code",1);
        ret.put("msg","问诊中");
        PowerMockito.when(vegaService.executeScript(Mockito.any(), Mockito.any())).thenReturn(ret);

        final Binding binding = new Binding(param);
        final Object result = pageSupportAppointmentColumnInit.run(binding);
        System.out.println(JsonUtil.toJSONString(result));
    }

    @Test
    public void testELTime(){
        NethpDiagInfo diagInfo = new NethpDiagInfo();
        diagInfo.setAppointmentTime(new Date());
        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = new com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData();
        innerBusinessData.setTelephoneServiceLength(20);
        diagInfo.setInnerBusinessData(JsonUtil.toJSONString(innerBusinessData));
        String ruleEl = "diagInfo.appointmentTime.time <= now() && diagInfo.appointmentTime.time + innerBusinessData.telephoneServiceLength * 1000 >= now()";
        Map<String, Object> map  = new HashMap();
        map.put("diagInfo", diagInfo);
        map.put("innerBusinessData", innerBusinessData);
        Boolean elResult = (Boolean) AviatorEvaluator.execute(ruleEl, map, true);
        System.err.println(elResult);
    }

    @Test
    public void testEL(){
//        String ruleEl = "test.a==str(test.f)";
//        Map<String, Object> map  = new HashMap();
//        Object o = JsonUtil.parseObject("{\"a\":1}", Object.class);
//        map.put("test", o);
//        Boolean elResult = (Boolean) AviatorEvaluator.execute(ruleEl, map, true);
//        System.err.println(elResult);


        PageSupportStudioInfo pageSupportStudioInfo = new PageSupportStudioInfo();
        pageSupportStudioInfo.setDiagType("10001");
        pageSupportStudioInfo.setBusinessScene("11111,11");
//        pageSupportStudioInfo.setNotBusinessScene("11111");
//        pageSupportStudioInfo.setPayStatusList();
//        pageSupportStudioInfo.setDiagnoseStatusList();
//        pageSupportStudioInfo.setCancelStatusList();
//        pageSupportStudioInfo.setJumpUrl();
//        pageSupportStudioInfo.setIconUrl();

        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setDiagType(10001);
        diagInfoDTO.setPayStatus(81);
        diagInfoDTO.setDiagnoseStatus(11);
        diagInfoDTO.setCancelStatus(41);
        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = new com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData();
        innerBusinessData.setBusinessScene(11111);
        diagInfoDTO.setInnerBusinessDataInfo(innerBusinessData);
        //String ruleEl = "!include(string.split(studio.notBusinessScene,','), str(businessScene))";

        String ruleEl = "(studio.diagType == nil || studio.diagType == str(diagInfo.diagType)) " +
                "&& (studio.businessScene == nil || include(string.split(studio.businessScene,','), str(businessScene))) " +
                "&& (studio.notBusinessScene == nil || !include(string.split(studio.notBusinessScene,','), str(businessScene))) " +
                "&& (studio.payStatusList == nil || include(studio.payStatusList, str(diagInfo.payStatus)))" +
                "&& (studio.diagnoseStatusList == nil || include(studio.diagnoseStatusList, str(diagInfo.diagnoseStatus))) " +
                "&& (studio.cancelStatusList == nil || include(studio.cancelStatusList, str(diagInfo.cancelStatus)))";
        Map<String, Object> map  = new HashMap();
        map.put("diagInfo", diagInfoDTO);
        map.put("studio", pageSupportStudioInfo);
        map.put("businessScene", diagInfoDTO.getInnerBusinessDataInfo().getBusinessScene());
        Boolean elResult = (Boolean) AviatorEvaluator.execute(ruleEl, map, true);
        System.err.println(elResult);
    }

    @Test
    public void testIfEL(){
        Map<String, Object> mapa = new HashMap<>();

        Map<String, Object> map = new HashMap<>();
        List<Map> list = new ArrayList<>();

        Map<String, Object> map2 = new HashMap<>();
        map2.put("link","aaaaaa");
        //map2.put("pictureUrl","aaaaaa");
        list.add(map2);
        map.put("list", list);
        mapa.put("AdvertGroupResult_06850103", map);
        //String ruleEl = "if(map == nil){return false;} if(map.a == nil){return false;} mm = map.a[0]; return mm.b;";
        String ruleEl = "if(AdvertGroupResult_06850103 == nil || AdvertGroupResult_06850103.list == nil || count(AdvertGroupResult_06850103.list) <=0){return false;} advertInfo = AdvertGroupResult_06850103.list[0] if(advertInfo.link != nil && advertInfo.pictureUrl != nil){return true;} return false;";

        //String ruleEl = "map.a != nil && count(map.a) >0 && map.a[0] != nil && map.a[0].b";
        Object elResult = AviatorEvaluator.execute(ruleEl, mapa, true);
        System.err.println(elResult);
    }

    @Test
    public void testJSTL(){
        String jslt = "{\"data\":{\"data\":if(.list != null) 2 }}";
        List<String> list = new ArrayList<>();
        list.add("list1");
        list.add("list2");
        Map map = new HashMap();
        map.put("list", list);
        map.put("a", "a");
        map.put("b", 1);
        String result = JSLTUtil.jsonAdapt(jslt, jslt, JsonUtil.toJSONString(map));
        System.err.println(result);
    }

    @Test
    public void testJslt(){
        String jslt = "let rd = round(random()*10) if(.rd==1){\\\"popContent\\\":[{\\\"text\\\":\\\"点错了，现在不需要了\\\",\\\"type\\\":0},{\\\"text\\\":\\\"操作麻烦/不会操作\\\",\\\"type\\\":0},{\\\"text\\\":\\\"没有我想要的服务\\\",\\\"type\\\":1},{\\\"text\\\":\\\"不信赖在线问诊效果\\\",\\\"type\\\":0},{\\\"text\\\":\\\"觉得服务不够专业\\\",\\\"type\\\":0},{\\\"text\\\":\\\"其他\\\",\\\"type\\\":1}]}else if(.rd==2){\\\"popContent\\\":[{\\\"text\\\":\\\"操作麻烦/不会操作\\\",\\\"type\\\":0},{\\\"text\\\":\\\"没有我想要的服务\\\",\\\"type\\\":1},{\\\"text\\\":\\\"点错了，现在不需要了\\\",\\\"type\\\":0},{\\\"text\\\":\\\"觉得服务不够专业\\\",\\\"type\\\":0},{\\\"text\\\":\\\"不信赖在线问诊效果\\\",\\\"type\\\":0},{\\\"text\\\":\\\"其他\\\",\\\"type\\\":1}]}else if(.rd==3){\\\"popContent\\\":[{\\\"text\\\":\\\"没有我想要的服务\\\",\\\"type\\\":1},{\\\"text\\\":\\\"不信赖在线问诊效果\\\",\\\"type\\\":0},{\\\"text\\\":\\\"觉得服务不够专业\\\",\\\"type\\\":0},{\\\"text\\\":\\\"点错了，现在不需要了\\\",\\\"type\\\":0},{\\\"text\\\":\\\"操作麻烦/不会操作\\\",\\\"type\\\":0},{\\\"text\\\":\\\"其他\\\",\\\"type\\\":1}]}else if(.rd==4){\\\"popContent\\\":[{\\\"text\\\":\\\"不信赖在线问诊效果\\\",\\\"type\\\":0},{\\\"text\\\":\\\"觉得服务不够专业\\\",\\\"type\\\":0},{\\\"text\\\":\\\"操作麻烦/不会操作\\\",\\\"type\\\":0},{\\\"text\\\":\\\"点错了，现在不需要了\\\",\\\"type\\\":0},{\\\"text\\\":\\\"没有我想要的服务\\\",\\\"type\\\":1},{\\\"text\\\":\\\"其他\\\",\\\"type\\\":1}]}else if(.rd==5){\\\"popContent\\\":[{\\\"text\\\":\\\"觉得服务不够专业\\\",\\\"type\\\":0},{\\\"text\\\":\\\"点错了，现在不需要了\\\",\\\"type\\\":0},{\\\"text\\\":\\\"没有我想要的服务\\\",\\\"type\\\":1},{\\\"text\\\":\\\"不信赖在线问诊效果\\\",\\\"type\\\":0},{\\\"text\\\":\\\"操作麻烦/不会操作\\\",\\\"type\\\":0},{\\\"text\\\":\\\"其他\\\",\\\"type\\\":1}]}else if(.rd==6){\\\"popContent\\\":[{\\\"text\\\":\\\"点错了，现在不需要了\\\",\\\"type\\\":0},{\\\"text\\\":\\\"没有我想要的服务\\\",\\\"type\\\":1},{\\\"text\\\":\\\"觉得服务不够专业\\\",\\\"type\\\":0},{\\\"text\\\":\\\"不信赖在线问诊效果\\\",\\\"type\\\":0},{\\\"text\\\":\\\"操作麻烦/不会操作\\\",\\\"type\\\":0},{\\\"text\\\":\\\"其他\\\",\\\"type\\\":1}]}else if(.rd==7){\\\"popContent\\\":[{\\\"text\\\":\\\"没有我想要的服务\\\",\\\"type\\\":1},{\\\"text\\\":\\\"操作麻烦/不会操作\\\",\\\"type\\\":0},{\\\"text\\\":\\\"不信赖在线问诊效果\\\",\\\"type\\\":0},{\\\"text\\\":\\\"点错了，现在不需要了\\\",\\\"type\\\":0},{\\\"text\\\":\\\"觉得服务不够专业\\\",\\\"type\\\":0},{\\\"text\\\":\\\"其他\\\",\\\"type\\\":1}]}else if(.rd==8){\\\"popContent\\\":[{\\\"text\\\":\\\"不信赖在线问诊效果\\\",\\\"type\\\":0},{\\\"text\\\":\\\"点错了，现在不需要了\\\",\\\"type\\\":0},{\\\"text\\\":\\\"觉得服务不够专业\\\",\\\"type\\\":0},{\\\"text\\\":\\\"操作麻烦/不会操作\\\",\\\"type\\\":0},{\\\"text\\\":\\\"没有我想要的服务\\\",\\\"type\\\":1},{\\\"text\\\":\\\"其他\\\",\\\"type\\\":1}]}else if(.rd==9){\\\"popContent\\\":[{\\\"text\\\":\\\"觉得服务不够专业\\\",\\\"type\\\":0},{\\\"text\\\":\\\"不信赖在线问诊效果\\\",\\\"type\\\":0},{\\\"text\\\":\\\"点错了，现在不需要了\\\",\\\"type\\\":0},{\\\"text\\\":\\\"操作麻烦/不会操作\\\",\\\"type\\\":0},{\\\"text\\\":\\\"没有我想要的服务\\\",\\\"type\\\":1},{\\\"text\\\":\\\"其他\\\",\\\"type\\\":1}]}else{\\\"popContent\\\":[{\\\"text\\\":\\\"不信赖在线问诊效果\\\",\\\"type\\\":0},{\\\"text\\\":\\\"没有我想要的服务\\\",\\\"type\\\":1},{\\\"text\\\":\\\"觉得服务不够专业\\\",\\\"type\\\":0},{\\\"text\\\":\\\"操作麻烦/不会操作\\\",\\\"type\\\":0},{\\\"text\\\":\\\"点错了，现在不需要了\\\",\\\"type\\\":0},{\\\"text\\\":\\\"其他\\\",\\\"type\\\":1}]}";
        Map<String, Object> map  = new HashMap();
        String result = JSLTUtil.jsonAdapt(jslt, jslt, JsonUtil.toJSONString(map));
        System.err.println(result);
    }

    @Test
    public void test1JSTL(){
        String jslt = "{\"aa\":.a,\"data\":.submitOrderCardContext.plusUserBeneficial.beneficialId}";
        SubmitOrderCardContext submitOrderCardContext = new SubmitOrderCardContext();
        UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
        userBeneficialDTO.setBeneficialId(1231L);
        submitOrderCardContext.setPlusUserBeneficial(userBeneficialDTO);
        Map map = new HashMap();
        map.put("submitOrderCardContext",submitOrderCardContext);
        map.put("userBeneficialDTO",userBeneficialDTO);
        map.put("a", "a");;
        String result = JSLTUtil.jsonAdapt(jslt, jslt, JsonUtil.toJSONString(map));
        System.err.println(result);
    }

    @Test
    public void test2JSTL(){

        String jslt = "let businessScene =.innerBusinessData.businessScene let scenelist=[393] {\"url\": if(contains($businessScene, $scenelist)) \"m.healthjd.com\"+.diagInfo.orderId}";
        List<String> list = new ArrayList<>();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setOrderId(123123131L);
        InnerBusinessData innerBusinessData = new InnerBusinessData();
        innerBusinessData.setBusinessScene(393);
        list.add("1");
        list.add("2");
        Map map = new HashMap();
        map.put("list", list);
        map.put("a", "a");;
        map.put("diagInfo", diagInfoDTO);;
        map.put("innerBusinessData", innerBusinessData);;
        String result = JSLTUtil.jsonAdapt(jslt, jslt, JsonUtil.toJSONString(map));
        System.err.println(result);
    }

    @Test
    public void test3JSTL(){

//        String jslt = "let sum1 =if(is-array(.innerBusinessData.userServicePackageDTOList)) size(.innerBusinessData.userServicePackageDTOList) else 0  let sum2=if(is-array(.innerBusinessData.couponDetailDTOList)) size(.innerBusinessData.couponDetailDTOList) else 0 let sum3=if(is-array(.innerBusinessData.packageCouponDTOS)) size(.innerBusinessData.packageCouponDTOS) else 0 let sum99=sum([$sum1,$sum2,$sum3]) {\"data\":{\"data\": \"asdasd----\"+$sum1+$sum2+$sum3+$sum99+is-array(.innerBusinessData.userServicePackageDTOList)+is-array(.innerBusinessData.couponDetailDTOList)+is-array(.innerBusinessData.packageCouponDTOS)}}";
//        String jslt = "let sum1 = number(join([for(.innerBusinessData.userServicePackageDTOList) if(.type) .userPin],\"\"),null)  {\"data\":{\"data\": \"asdasd----\"+$sum1+contains($sum1, [1,222])}}";
        String jslt = "let sum1 = .innerBusinessData.userServicePackageDTOList[0].type  {\"data\":{\"data\": \"asdasd----\"+$sum1+contains($sum1, [1,222])}}";
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setOrderId(123123131L);
        AppOrderDetailDTO innerBusinessData = new AppOrderDetailDTO();
        List<UserServicePackageDTO> userServicePackageDTOList = new ArrayList<>();
        UserServicePackageDTO userServicePackageDTO = new UserServicePackageDTO();
        userServicePackageDTO.setType(1);
        userServicePackageDTO.setUserPin("asasd");
        userServicePackageDTOList.add(userServicePackageDTO);
        List<CouponDetailDTO> couponDetailDTOS = new ArrayList<>();
        couponDetailDTOS.add(new CouponDetailDTO());
        List<PackageCouponDTO> packageCouponDTOS = new ArrayList<>();
        packageCouponDTOS.add(new PackageCouponDTO());
        innerBusinessData.setUserServicePackageDTOList(userServicePackageDTOList);
        innerBusinessData.setCouponDetailDTOList(couponDetailDTOS);
//        innerBusinessData.setPackageCouponDTOS(packageCouponDTOS);
        Map map = new HashMap();
        map.put("innerBusinessData", innerBusinessData);

        String result = JSLTUtil.jsonAdapt(jslt, jslt, JsonUtil.toJSONString(map));
        System.err.println(result);
    }
    @Test
    public void  test(){

        String a ="{\"button\":{\"head\":[{\"businessId\":\"button-10021\",\"text\":\"联系客服\",\"jumpUrl\":\"https://chat.jd.com/chat/index.action?venderId=1&appId=jd.waiter&customerAppId=im.customer&entry=jd_m_internethospital_patient&orderId=256625762343\"}],\"bottom\":[{\"businessId\":\"button-10004\",\"operateType\":7,\"text\":\"上传图片\",\"iconUrl\":\"https://img13.360buyimg.com/imagetools/jfs/t1/140759/23/29872/16839/6347db29E8dab176f/3790723edc5143df.png\"}]},\"recommendServeIsShow\":false,\"sign\":{},\"message\":[{\"unReadNum\":\"0\",\"firstUnreadMid\":\"0\",\"businessId\":\"message-10001\",\"mid\":\"279417874\",\"text\":\"咚咚消息\",\"firstUnRead\":\"0\",\"diagnoseStatus\":\"2\"}]}";
        Object o = JsonUtil.parseObject(a, Object.class);
        JSONObject result = JsonUtil.parseObject(o.toString());
        List<PageSupportStudioInfo> pageSupportStudioInfos = new ArrayList<>();
        PageSupportStudioInfo pageSupportStudioInfo1 = new PageSupportStudioInfo();
        pageSupportStudioInfo1.setText("1");
        pageSupportStudioInfo1.setBusinessId("1");
        pageSupportStudioInfo1.setName("1");
        pageSupportStudioInfo1.setDiagType("1");
        pageSupportStudioInfo1.setBusinessScene("1");
        pageSupportStudioInfo1.setNotBusinessScene("1");
        pageSupportStudioInfo1.setJumpUrl("1");
        pageSupportStudioInfo1.setIconUrl("1");

        PageSupportStudioInfo pageSupportStudioInfo2 = new PageSupportStudioInfo();
        pageSupportStudioInfo2.setText("11");
        pageSupportStudioInfo2.setBusinessId("11");
        pageSupportStudioInfo2.setName("11");
        pageSupportStudioInfo2.setDiagType("11");
        pageSupportStudioInfo2.setBusinessScene("11");
        pageSupportStudioInfo2.setNotBusinessScene("11");
        pageSupportStudioInfo2.setJumpUrl("11");
        pageSupportStudioInfo2.setIconUrl("11");
        pageSupportStudioInfos.add(pageSupportStudioInfo1);
        pageSupportStudioInfos.add(pageSupportStudioInfo2);
        for (PageSupportStudioInfo pageSupportStudioInfo : pageSupportStudioInfos) {
            if(true){
                JSONObject button = result.getJSONObject("button");
                JSONArray bottom = button.getJSONArray("bottom");
                bottom.add(pageSupportStudioInfo);
                System.err.println(button);
            }
        }
        System.err.println(o);
    }

    @Test
    public void pageSupportCycleInit(){
        PageSupportContext pageSupportContext = new PageSupportContext();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setUserPin("JD账号096");
        diagInfoDTO.setPatientId(12334116934152L);
        pageSupportContext.setPageId("index");
        String pageSupportComponentConfig ="{\n" +
                "  \"bubble-10001\": {\n" +
                "    \"initBeans\": [\n" +
                "      {\n" +
                "        \"initBean\": \"pageSupportCycleInit\",\n" +
                "        \"ruleEl\": \"true || cycle_bubble-10001\"\n" +
                "      }\n" +
                "    ],\n" +
                "    \"id\": \"bubble-10001\",\n" +
                "    \"businessId\": \"bubble-10001\",\n" +
                "    \"name\": \"互医小程序，引导收藏小程序\",\n" +
                "    \"text\": \"添加小程序，接收医生消息\",\n" +
                "    \"iconUrl\": \"\",\n" +
                "    \"ruleEl\": \"true\",\n" +
                "    \"ruleBean\": \"\"\n" +
                "  }\n" +
                "}";
        String pageSupportCoreConfig ="{\n" +
                "  \"initBeansDependency\": [\n" +
                "    [\n" +
                "      \"pageSupportCycleInit\"\n" +
                "    ]\n" +
                "  ],\n" +
                "  \"componentIds\": [\n" +
                "    \"bubble-10001\"\n" +
                "  ],\n" +
                "  \"resultFormat\": {\n" +
                "    \"bubble\": [\n" +
                "      \"$@{bubble-10001}\"\n" +
                "    ]\n" +
                "  },\n" +
                "  \"resultType\": \"map\"\n" +
                "}";
        pageSupportContext.setPageSupportComponentConfig(JsonUtil.parseObject(pageSupportComponentConfig));
        pageSupportContext.setPageSupportCoreConfig(JsonUtil.parseObject(pageSupportCoreConfig));
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO,diagInfoDTO);
        PowerMockito.when(jimRedisService.get(Mockito.any())).thenReturn("1");
        pageSupportCycleInitService.initData(pageSupportContext);
        Assert.assertNotNull(pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_CYCLE+ "bubble-10001",Object.class));
    }


    @Test
    public void pageSupportRxPageSupportInit(){
        PageSupportContext pageSupportContext = new PageSupportContext();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setUserPin("JD账号096");
        diagInfoDTO.setPatientId(12334116934152L);
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO,diagInfoDTO);
        PowerMockito.when(rxCenterDoctorExportServiceRpc.pageSupport(Mockito.any())).thenReturn(this.getPatientRecordList());
        pageSupportRxPageSupportInitService.initData(pageSupportContext);
        Assert.assertNotNull(pageSupportContext.find(PageSupportConstant.RX_PAGE_SUPPORT_PAGE_IM_RESULT,Object.class));
    }

    @Test
    public void pageSupportIMarkPatientReadInit(){
        PageSupportContext pageSupportContext = new PageSupportContext();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setUserPin("JD账号096");
        diagInfoDTO.setPatientId(12334116934152L);
        diagInfoDTO.setSid("111111");
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO,diagInfoDTO);
        PowerMockito.when(imService.markPatientRead(Mockito.any(), Mockito.any())).thenReturn(true);
        pageSupportMarkPatientReadInitService.initData(pageSupportContext);
    }

    @Test
    public void pageSupportImMessageInit(){
        PageSupportContext pageSupportContext = new PageSupportContext();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setUserPin("JD账号096");
        diagInfoDTO.setPatientId(12334116934152L);
        diagInfoDTO.setSid("111111");
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO,diagInfoDTO);
        PowerMockito.when(imDiagQueryExportRpc.queryPatientNewMessage(Mockito.any(), Mockito.any())).thenReturn(this.bulidCurrentContentDTOList());
        pageSupportImMessageInitService.initData(pageSupportContext);
    }

    private List<CurrentContentDTO> bulidCurrentContentDTOList(){
        List<CurrentContentDTO> currentContentDTOS = new ArrayList<>();
        CurrentContentDTO currentContentDTO = new CurrentContentDTO();
        currentContentDTO.setFirstUnreadMid(0L);
        currentContentDTO.setUnReadNum(0L);
        currentContentDTOS.add(currentContentDTO);
        return currentContentDTOS;
    }

    @Test
    public void pageSupportPatientRecordInfoInit(){
        PageSupportContext pageSupportContext = new PageSupportContext();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setUserPin("JD账号096");
        diagInfoDTO.setPatientId(12334116934152L);
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO,diagInfoDTO);
        PowerMockito.when(patientDiagRecordInfoQueryExportServiceRpc.queryPatientDiagRecordInfoList(Mockito.any(PatientDiagRecordInfoParam.class))).thenReturn(this.getPatientRecordList());
        pageSupportPatientRecordInfoInitServiceImpl.initData(pageSupportContext);
        Assert.assertNotNull(pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_PATIENT_DIAG_RECORD_INFO_DTOS,Object.class));
    }

    @Test
    public void pageSupportPatientAuthorizeInit(){
        PageSupportContext pageSupportContext = new PageSupportContext();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setUserPin("JD账号096");
        diagInfoDTO.setPatientId(12334116934152L);
        diagInfoDTO.setReceptionDoctorId(311412132771L);
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO,diagInfoDTO);
        PowerMockito.when(patientAuthorizeInfoQueryExportServiceRpc.queryAuthorizeRelation(Mockito.any(PatientAuthorizeInfoClientDTO.class))).thenReturn(true);
        pageSupportPatientAuthorizeInitServiceImpl.initData(pageSupportContext);
        Assert.assertNotNull(pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_PATIENT_AUTHORIZE,Boolean.class));
    }

    @Test
    public void pageSupportDoctorInfoForAppInit(){
        PageSupportContext pageSupportContext = new PageSupportContext();
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setUserPin("JD账号096");
        diagInfoDTO.setPatientId(12334116934152L);
        diagInfoDTO.setReceptionDoctorId(311412132771L);
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        pageSupportContext.setParamMap(Maps.newConcurrentMap());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO,diagInfoDTO);
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfo(Mockito.any())).thenReturn(buildDoctorBaseInfoClientDTO());
        pageSupportDoctorInfoForAppInitService.initData(pageSupportContext);
        Assert.assertNotNull(pageSupportContext.find(PageSupportConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO_CLIENT,DoctorBaseInfoClientDTO.class));
    }

    private DoctorBaseInfoClientDTO buildDoctorBaseInfoClientDTO(){
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = new DoctorBaseInfoClientDTO();
        doctorBaseInfoClientDTO.setStatus(1);
        return doctorBaseInfoClientDTO;
    }

    private List<PatientDiagRecordInfoDTO> getPatientRecordList() {
        List<PatientDiagRecordInfoDTO> patientDiagRecordInfoDTOList = new ArrayList<>();
        PatientDiagRecordInfoDTO patientDiagRecordInfoDTO = new PatientDiagRecordInfoDTO();
        patientDiagRecordInfoDTO.setDiagRecordId(0L);
        patientDiagRecordInfoDTO.setPatientId(1111L);
        patientDiagRecordInfoDTO.setPatientPin("");
        patientDiagRecordInfoDTO.setDataSource(0);
        patientDiagRecordInfoDTO.setDiseaseId(0L);
        patientDiagRecordInfoDTO.setDiseaseName("");
        patientDiagRecordInfoDTO.setSecondDepartId(0L);
        patientDiagRecordInfoDTO.setHospitalId(0L);
        patientDiagRecordInfoDTO.setHospitalName("");
        patientDiagRecordInfoDTO.setImg("");
        patientDiagRecordInfoDTO.setAuditStatus(0);
        patientDiagRecordInfoDTO.setAuditReason("");
        patientDiagRecordInfoDTO.setDiagTime(new Date());
        patientDiagRecordInfoDTO.setSubmitTime(new Date());
        patientDiagRecordInfoDTO.setCreateTime(new Date());
        patientDiagRecordInfoDTO.setUpdateTime(new Date());
        patientDiagRecordInfoDTO.setCreateUser("");
        patientDiagRecordInfoDTO.setUpdateUser("");
        patientDiagRecordInfoDTO.setRelationType(0);
        patientDiagRecordInfoDTO.setRelationId(0L);
        patientDiagRecordInfoDTOList.add(patientDiagRecordInfoDTO);
        return patientDiagRecordInfoDTOList;
    }

    @Test
    public void pageSupportUserInfoInitServiceImpl(){
        PageSupportContext pageSupportContext = new PageSupportContext();
        pageSupportContext.setUserPin("test");
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        PowerMockito.when(userInfoSDKService.getUserBasicInfoByPin(Mockito.any(), Mockito.any())).thenReturn(this.buildUserBasicInfoVo());
        pageSupportUserInfoInitService.initData(pageSupportContext);
        Assert.assertNotNull(pageSupportContext.find(PageSupportConstant.USER_BASIC_INFO,Object.class));
    }

    private UserBasicInfoVo buildUserBasicInfoVo(){
        UserBasicInfoVo userBasicInfoVo = new UserBasicInfoVo();
        userBasicInfoVo.setUserId(0L);
        userBasicInfoVo.setPin("test");
        userBasicInfoVo.setRealname("test");
        userBasicInfoVo.setNickname("test");
        return userBasicInfoVo;
    }

    /**
     * "{\"a\":\"openApp.jdMobile://virtual?params={\\\"category\\\":\\\"jump\\\",\\\"des\\\":\\\"orderInfoView\\\",\\\"wareId\\\":\\\"10059155418363\\\",\\\"wareNum\\\":\\\"10\\\",\\\"skuSource\\\":41,\\\"sourceType\\\":7,\\\"authKey\\\":\\\"729430f1-58c8-4359-ad6f-3f0cf1f500a8\\\",\\\"openAppSkuInfo\\\":\\\"[{\\\\\\\"skuId\\\\\\\":\\\\\\\"10059155418363\\\\\\\",\\\\\\\"skuNum\\\\\\\":\\\\\\\"10\\\\\\\"}]\\\",\\\"extFlag\\\":\\\"{\\\\\\\"prescriptId\\\\\\\":\\\\\\\"12198781395106\\\\\\\"}\\\"}\"}"
     */
    @Test
    public void testaaaa(){
        String b = "{\n" +
                "        \"rxLayer-30001\":{\n" +
                "            \"buttonName\":\"立即购药\",\n" +
                "            \"rxExpiryRxId\":\"12198781395106\",\n" +
                "            \"rxExpiry\":\"249766\",\n" +
                "            \"businessId\":\"rxLayer-30001\",\n" +
                "            \"text\":\"医生已为您开具处方，请在06月11日 14:56:16前凭处方购药（有效期剩余rxExpiry），处方失效后需重新问诊开方。\",\n" +
                "            \"addCardType\":\"1\",\n" +
                "            \"category\":2,\n" +
                "            \"jumpUrl\":\"openApp.jdMobile://virtual?params={\\\"category\\\":\\\"jump\\\",\\\"des\\\":\\\"orderInfoView\\\",\\\"wareId\\\":\\\"10059155418363\\\",\\\"wareNum\\\":\\\"10\\\",\\\"skuSource\\\":41,\\\"sourceType\\\":7,\\\"authKey\\\":\\\"729430f1-58c8-4359-ad6f-3f0cf1f500a8\\\",\\\"openAppSkuInfo\\\":\\\"[{\\\\\\\"skuId\\\\\\\":\\\\\\\"10059155418363\\\\\\\",\\\\\\\"skuNum\\\\\\\":\\\\\\\"10\\\\\\\"}]\\\",\\\"extFlag\\\":\\\"{\\\\\\\"prescriptId\\\\\\\":\\\\\\\"12198781395106\\\\\\\"}\\\"}\"\n" +
                "        }\n" +
                "    }";
        String f = "{\"a\":\"$TWOCAP{rxLayer-30001.jumpUrl}\"}";
        String finalComponentStr = FrontParseParamterUtil.findParamAndReplace(JsonUtil.toJSONStringWithDateFormat(f), b);
        System.err.println(finalComponentStr);

        String ff = "{\"a\":\"${a}\"}";
        String finalComponentStr2 = FrontParseParamterUtil.findParamAndReplace(JsonUtil.toJSONStringWithDateFormat(ff), finalComponentStr);

        System.err.println(finalComponentStr2);
    }


    @Test
    public void pageSupportButton10053Init(){
        PageSupportContext pageSupportContext = new PageSupportContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(123L);
        diagInfoDTO.setDiagType(10000);
        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = new com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData();
        innerBusinessData.setBusinessScene(49);
        diagInfoDTO.setInnerBusinessData(JsonUtil.toJSONStringWithDateFormat(innerBusinessData));
        diagInfoDTO.setPatientId(111L);
        contextParam.put("diagInfo", diagInfoDTO);
        contextParam.put("havePatientInfo", false);
        Map<String, Object> param = new HashMap<>();
        param.put("param", pageSupportContext);
        final Binding binding = new Binding(param);
        PowerMockito.when(envUtil.isYfb()).thenReturn(false);
        Object run = pageSupportHealthRecordButtonInit.run(binding);
        System.err.println(JsonUtil.toJSONString(run));
        Assert.assertNotNull(run);
    }


    @Test
    public void pageSupportRxButtonInit(){
        PageSupportContext pageSupportContext = new PageSupportContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        String rxPageSupportImResult = "{\n" +
                "    \"button\":[\n" +
                "        {\n" +
                "            \"addCartChannel\":\"1\",\n" +
                "            \"rxExpiryRxId\":\"12203786944048\",\n" +
                "            \"rxExpiry\":\"259192\",\n" +
                "            \"businessId\":\"button-1010\",\n" +
                "            \"text\":\"去购物车\",\n" +
                "            \"skuId\":\"10059155418363\",\n" +
                "            \"jumpUrl\":\"openApp.jdMobile://virtual?params={\\\"category\\\":\\\"jump\\\",\\\"des\\\":\\\"cartB\\\",\\\"sourceValue\\\":\\\"prescription\\\",\\\"sourceType\\\":\\\"h5\\\"}\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"rxExpiryRxId\":\"12203786944048\",\n" +
                "            \"rxExpiry\":\"259192\",\n" +
                "            \"businessId\":\"button-1020\",\n" +
                "            \"text\":\"立即购买\",\n" +
                "            \"addCardType\":\"1\",\n" +
                "            \"skuId\":\"10059155418363\",\n" +
                "            \"jumpUrl\":\"openApp.jdMobile://virtual?params={\\\"category\\\":\\\"jump\\\",\\\"des\\\":\\\"orderInfoView\\\",\\\"wareId\\\":\\\"10059155418363\\\",\\\"wareNum\\\":\\\"10\\\",\\\"skuSource\\\":41,\\\"sourceType\\\":7,\\\"authKey\\\":\\\"729430f1-58c8-4359-ad6f-3f0cf1f500a8\\\",\\\"openAppSkuInfo\\\":\\\"[{\\\\\\\"skuId\\\\\\\":\\\\\\\"10059155418363\\\\\\\",\\\\\\\"skuNum\\\\\\\":\\\\\\\"10\\\\\\\"}]\\\",\\\"extFlag\\\":\\\"{\\\\\\\"prescriptId\\\\\\\":\\\\\\\"12203786944048\\\\\\\"}\\\"}\"\n" +
                "        },\n" +
                "        {\n" +
                "            \"rxExpiryRxId\":\"12203786944048\",\n" +
                "            \"rxExpiry\":\"259192\",\n" +
                "            \"businessId\":\"button-1030\",\n" +
                "            \"text\":\"查看购药详情\",\n" +
                "            \"addCardType\":\"1\",\n" +
                "            \"skuId\":\"10059155418363\",\n" +
                "            \"jumpUrl\":\"openApp.jdMobile://virtual?params={\\\"category\\\":\\\"jump\\\",\\\"des\\\":\\\"orderInfoView\\\",\\\"wareId\\\":\\\"10059155418363\\\",\\\"wareNum\\\":\\\"10\\\",\\\"skuSource\\\":41,\\\"sourceType\\\":7,\\\"authKey\\\":\\\"729430f1-58c8-4359-ad6f-3f0cf1f500a8\\\",\\\"openAppSkuInfo\\\":\\\"[{\\\\\\\"skuId\\\\\\\":\\\\\\\"10059155418363\\\\\\\",\\\\\\\"skuNum\\\\\\\":\\\\\\\"10\\\\\\\"}]\\\",\\\"extFlag\\\":\\\"{\\\\\\\"prescriptId\\\\\\\":\\\\\\\"12203786944048\\\\\\\"}\\\"}\"\n" +
                "        }\n" +
                "    ]\n" +
                "}";
        contextParam.put("rxPageSupportImResult", JsonUtil.parseObject(rxPageSupportImResult));
        Map<String, Object> param = new HashMap<>();
        param.put("param", pageSupportContext);
        final Binding binding = new Binding(param);
        Object run = pageSupportRxButtonInit.run(binding);
        System.err.println(JsonUtil.toJSONString(run));
        Assert.assertNotNull(run);
    }


    @Test
    public void pageSupportGrayScaleInit() throws Exception{
        PageSupportContext pageSupportContext = new PageSupportContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        pageSupportContext.setUserPin("JD账号096");
        Map<String, Object> param = new HashMap<>();
        param.put("param", pageSupportContext);
        final Binding binding = new Binding(param);
        PowerMockito.when(grayscaleService.pageTouchstone(Mockito.any())).thenReturn(buildPageTouchstoneResult());
        Object run = pageSupportGrayScaleInit.run(binding);
        System.err.println(JsonUtil.toJSONString(run));
        Assert.assertNotNull(run);
    }

    @Test
    public void pageSupportSupplementButtonSentTimeInit() throws Exception{
        PageSupportContext pageSupportContext = new PageSupportContext();
        Map<String,Object> contextParam = new HashMap<>();
        pageSupportContext.setContextParam(contextParam);
        pageSupportContext.setUserPin("JD账号096");
        Map<String, Object> param = new HashMap<>();
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(123L);
        contextParam.put("diagInfo", diagInfoDTO);
        param.put("param", pageSupportContext);
        final Binding binding = new Binding(param);
        PowerMockito.when(messageSendExportRpc.getSupplementButtonSentTime(Mockito.any())).thenReturn(System.currentTimeMillis()-100);
        Object run = pageSupportSupplementButtonSentTimeInit.run(binding);
        System.err.println(JsonUtil.toJSONString(run));
        Assert.assertNotNull(run);
    }

    private PageTouchstoneResult buildPageTouchstoneResult(){
        PageTouchstoneResult pageTouchstoneResult = new PageTouchstoneResult();
        pageTouchstoneResult.setGrayscaleResultBool(true);
        return pageTouchstoneResult;
    }

    /**
     * PLUS权益中心页
     */
    @Test
    public void pageSupportPlusBeneficialInit() throws ParseException {
        PageSupportContext pageSupportContext = new PageSupportContext();
        PlusBeneficialRemainDTO plusBeneficialRemainDTO = new PlusBeneficialRemainDTO();
        plusBeneficialRemainDTO.setCount(2);
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        List<ActivityInfoDTO> list = new ArrayList<>();
        ActivityInfoDTO activityInfoDTO = new ActivityInfoDTO();
        activityInfoDTO.setActivityId(941224541948933L);
        List<CouponTemplateDTO> couponTemplateDTOS = new ArrayList<>();
        CouponTemplateDTO couponTemplateDTO = new CouponTemplateDTO();
        couponTemplateDTO.setActivityKey("FP_zvpeiwg");
        couponTemplateDTO.setBatchId(882538253L);
        couponTemplateDTO.setCouponKind(1);
        couponTemplateDTO.setCouponStyle(0);
        String d = "2022-08-05 23:59:59";
        Date date = DateUtil.parseDate(d,"yyyy-MM-dd HH:mm:ss");
        couponTemplateDTO.setAbsValidityEndTime(date);
        couponTemplateDTO.setQuota(39d);
        couponTemplateDTO.setEffectiveDays(7);
        couponTemplateDTO.setCouponTitle("6.14-7.29夜间速诊满39减2优惠券40张（测试）");
        String s = "2022-06-14 00:00:00";
        Date start = DateUtil.parseDate(s,"yyyy-MM-dd HH:mm:ss");
        couponTemplateDTO.setAbsValidityStartTime(start);
        couponTemplateDTOS.add(couponTemplateDTO);
        activityInfoDTO.setCouponTemplates(couponTemplateDTOS);
        list.add(activityInfoDTO);
        System.out.println(JSON.toJSONString(list));
        pageSupportContext.put(PageSupportConstant.PLUS_BENEFICIAL_REMAIN,plusBeneficialRemainDTO);
        pageSupportContext.put(PageSupportConstant.EFFECTIVE_ACTIVITY,list);
        Assert.assertNotNull(pageSupportContext.find(PageSupportConstant.PLUS_BENEFICIAL_REMAIN,Object.class));
        Assert.assertNotNull(pageSupportContext.find(PageSupportConstant.EFFECTIVE_ACTIVITY,Object.class));

        plusBeneficialRemainDTO.setCount(null);
        pageSupportContext.put(PageSupportConstant.PLUS_BENEFICIAL_REMAIN,plusBeneficialRemainDTO);


        String ruleEl = "plusBeneficialRemain.count > 0";
        Boolean elResult = (Boolean) AviatorEvaluator.execute(ruleEl, pageSupportContext.getContextParam(), true);
        System.out.println(elResult);


    }

    @Test
    public void pageSupportChangeAppointmentInit() throws Exception{
        PageSupportContext pageSupportContext = new PageSupportContext();
        pageSupportContext.setUserPin("JD账号096");
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setUserPin("JD账号096");
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = new com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData();
        Map mediaFlag = new HashMap();
        mediaFlag.put("appointTimeChange",1);
        mediaFlag.put("mediaStatus",2);
        innerBusinessData.setMediaFlag(mediaFlag);
        innerBusinessData.setBusinessGraySign("000011");
        innerBusinessData.setTelephoneServiceLength(100000);
        diagInfoDTO.setInnerBusinessData(JsonUtil.toJSONStringWithDateFormat(innerBusinessData));
        diagInfoDTO.setInnerBusinessDataInfo(innerBusinessData);
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO,diagInfoDTO);
        JSONObject queryResidueTimesResult = new JSONObject();
        queryResidueTimesResult.put("residueTimes", 0);
        PowerMockito.when(vegaService.executeScript(Mockito.any(), Mockito.any())).thenReturn(queryResidueTimesResult);
        Map<String, Object> param = new HashMap<>();
        param.put("param", pageSupportContext);
        final Binding binding = new Binding(param);
        Object run = pageSupportChangeAppointmentInit.run(binding);
        System.err.println(JsonUtil.toJSONString(run));
    }


    @Test
    public void pageSupportChangePhoneInit() throws Exception{
        PageSupportContext pageSupportContext = new PageSupportContext();
        pageSupportContext.setUserPin("JD账号096");
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setUserPin("JD账号096");
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData innerBusinessData = new com.jd.newnethp.trade.center.export.core.dto.diagorder.InnerBusinessData();
        Map mediaFlag = new HashMap();
        mediaFlag.put("appointTimeChange",1);
        mediaFlag.put("mediaStatus",2);
        innerBusinessData.setMediaFlag(mediaFlag);
        innerBusinessData.setBusinessGraySign("000011");
        innerBusinessData.setTelephoneServiceLength(100000);
        diagInfoDTO.setInnerBusinessData(JsonUtil.toJSONStringWithDateFormat(innerBusinessData));
        diagInfoDTO.setInnerBusinessDataInfo(innerBusinessData);
        pageSupportContext.setContextParam(Maps.newConcurrentMap());
        pageSupportContext.put(PageSupportConstant.CONTEXT_PARAM_DIAG_INFO,diagInfoDTO);
        JSONObject queryResidueTimesResult = new JSONObject();
        queryResidueTimesResult.put("residueTimes", 0);
        PowerMockito.when(vegaService.executeScript(Mockito.any(), Mockito.any())).thenReturn(queryResidueTimesResult);
        Map<String, Object> param = new HashMap<>();
        param.put("param", pageSupportContext);
        final Binding binding = new Binding(param);
        Object run = pageSupportChangePhoneInit.run(binding);
        System.err.println(JsonUtil.toJSONString(run));
    }

}

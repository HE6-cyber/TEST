//package com.jd.newnethp.diag.front.center.test;
//
//import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
//import com.jd.medicine.base.common.util.JsonUtil;
//import com.jd.newnethp.diag.front.center.common.constants.DuccConstant;
//import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
//import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
//import com.jd.newnethp.diag.front.center.service.ducc.DuccConfigExportImpl;
//import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
//import com.jd.newnethp.diag.front.center.service.patient.ducc.DuccConfigService;
//import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
//import com.jdh.trade.basis.base.ResultBuilder;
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
//
//import javax.annotation.Resource;
//import java.util.HashMap;
//import java.util.Map;
//import com.google.gson.Gson;
//import java.lang.reflect.Type;
//
///**
// * @author lijingyi30
// * @date 2023-07-11 10:59
// */
//@RunWith(PowerMockRunner.class)
//@PrepareForTest({MockUtil.class})
//@PowerMockIgnore("javax.management.*")
//public class DuccConfigExportImplTest {
//    @InjectMocks
//    DuccConfigExportImpl duccConfigExport;
//    @Mock
//    DoctorSearchRpc doctorSearchRpc;
//    @Mock
//    private DuccConfigService duccConfigService;
//    @Mock
//    private DuccUtil duccUtil;
//    @Test
//    public void test(){
//        DoctorInfoDetailClientDTO dto = new DoctorInfoDetailClientDTO();
//        dto.setTenantId("JD1000");
//        PowerMockito.when(doctorSearchRpc.queryDoctorInfoBySkuId(Mockito.any())).thenReturn(dto);
//        PowerMockito.when(duccConfigService.getDuccConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(JsfResultUtil.buildSuccessJsfResult("{\n" +
//                "  \"link\": {\n" +
//                "    \"userProtocol\": \"https://cont.jd.com/content/11642646?source=proxy\",\n" +
//                "    \"informedConsent\": \"https://cont.jd.com/content/11647630?source=proxy\",\n" +
//                "    \"privacyPolicy\": \"https://cont.jd.com/content/11653475?source=proxy\",\n" +
//                "    \"serviceAgreement\": \"https://cont.jd.com/content/11639625?source=proxy\",\n" +
//                "    \"oldUserProtocol\": \"https://cont.jd.com/content/11635622?source=proxy\",\n" +
//                "    \"userAuth\": \"https://cont.jd.com/content/11635621?source=proxy\",\n" +
//                "    \"credential\": \"https://pro.m.jd.com/mall/active/2KTWvNfEa521pE4kRygWiT1NHvVT/index.html?showhead=no&source=proxy\"\n" +
//                "  }\n" +
//                "}"));
//        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
//        System.out.println(JsonUtil.toJSONString(duccConfigExport.getDuccConfig(mapBuild())));
//    }
//    @Test
//    public void test2(){
//        DoctorInfoDetailClientDTO dto = new DoctorInfoDetailClientDTO();
//        dto.setTenantId("JD1000");
//        PowerMockito.when(doctorSearchRpc.queryDoctorInfoBySkuId(Mockito.any())).thenReturn(dto);
//        PowerMockito.when(duccConfigService.getDuccConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(JsfResultUtil.buildSuccessJsfResult("{\n" +
//                "  \"link\": {\n" +
//                "    \"userProtocol\": \"https://cont.jd.com/content/11642646?source=proxy\",\n" +
//                "    \"informedConsent\": \"https://cont.jd.com/content/11647630?source=proxy\",\n" +
//                "    \"privacyPolicy\": \"https://cont.jd.com/content/11653475?source=proxy\",\n" +
//                "    \"serviceAgreement\": \"https://cont.jd.com/content/11639625?source=proxy\",\n" +
//                "    \"oldUserProtocol\": \"https://cont.jd.com/content/11635622?source=proxy\",\n" +
//                "    \"userAuth\": \"https://cont.jd.com/content/11635621?source=proxy\",\n" +
//                "    \"credential\": \"https://pro.m.jd.com/mall/active/2KTWvNfEa521pE4kRygWiT1NHvVT/index.html?showhead=no&source=proxy\"\n" +
//                "  }\n" +
//                "}"));
//        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
//        System.out.println(JsonUtil.toJSONString(duccConfigExport.getDuccConfig(mapBuild2())));
//    }
//    @Test
//    public void test3(){
//        DoctorInfoDetailClientDTO dto = new DoctorInfoDetailClientDTO();
//        PowerMockito.when(doctorSearchRpc.queryDoctorInfoBySkuId(Mockito.any())).thenReturn(dto);
//        PowerMockito.when(duccConfigService.getDuccConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(JsfResultUtil.buildSuccessJsfResult("{\n" +
//                "  \"link\": {\n" +
//                "    \"userProtocol\": \"https://cont.jd.com/content/11642646?source=proxy\",\n" +
//                "    \"informedConsent\": \"https://cont.jd.com/content/11647630?source=proxy\",\n" +
//                "    \"privacyPolicy\": \"https://cont.jd.com/content/11653475?source=proxy\",\n" +
//                "    \"serviceAgreement\": \"https://cont.jd.com/content/11639625?source=proxy\",\n" +
//                "    \"oldUserProtocol\": \"https://cont.jd.com/content/11635622?source=proxy\",\n" +
//                "    \"userAuth\": \"https://cont.jd.com/content/11635621?source=proxy\",\n" +
//                "    \"credential\": \"https://pro.m.jd.com/mall/active/2KTWvNfEa521pE4kRygWiT1NHvVT/index.html?showhead=no&source=proxy\"\n" +
//                "  }\n" +
//                "}"));
//        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
//        System.out.println(JsonUtil.toJSONString(duccConfigExport.getDuccConfig(mapBuild())));
//    }
//    private Map mapBuild(){
//        String jsonString = "{\"referer\":\"https://m.healthjd.com/\",\"eid\":\"XYFQEBVN6C2UUWTQFFNLOUSBNITSKYDK6YMYUTJSUFVKEQC5ODTKKQHPDSYZW2TXEO5E2PBJPBEZSBGNWCJSBBLEC4\",\"agent\":\"Mozilla/5.0 (iPhone; CPU iPhone OS 13_2_3 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/13.0.3 Mobile/15E148 Safari/604.1 Edg/114.0.0.0\",\"cookie\":\"loginWQBiz=nethp-diag; 3AB9D23F7A4B3C9B=XYFQEBVN6C2UUWTQFFNLOUSBNITSKYDK6YMYUTJSUFVKEQC5ODTKKQHPDSYZW2TXEO5E2PBJPBEZSBGNWCJSBBLEC4; __jdv=98075014%7Cdirect%7C-%7Cnone%7C-%7C1689046501719; __jdc=98075014; mba_muid=16890465017181791515451; pt_key=AAJkrM4OADAZVu3XRRSdsfKVKFvrIXoTOqURxVM3yYnQDLZ8uQ4DUkuNME2tj8NBDNZRfdK08u0; pt_pin=jd_UlIOaXXioJAh; pt_token=os9vrr9g; pwdt_id=jd_UlIOaXXioJAh; sfstoken=tk01mc8831c78a8sMiszKzI4bnU3jkEXrvd1XtNvR/ObZ3EQ7/ywuJLGwNIhMOFFAhF8uJewUZ0fdV8t5lcb3+f7ZutV; 3AB9D23F7A4B3CSS=jdd03XYFQEBVN6C2UUWTQFFNLOUSBNITSKYDK6YMYUTJSUFVKEQC5ODTKKQHPDSYZW2TXEO5E2PBJPBEZSBGNWCJSBBLEC4AAAAMJIOLVRBYAAAAACHB6KHTMJYSJMEX; _gia_d=1; __jda=98075014.16890465017181791515451.1689046501.1689046501.1689056139.2; __jdb=98075014.1.16890465017181791515451|2.1689056139; limitToken=1689056160716; mba_sid=16890561399123204823863230024.4; __jd_ref_cls=MInternetHospital_Assistant_InquiryCardExpo\",\"ip\":\"10.253.15.50\",\"gfid\":\"NHPFCore_GetDuccConfig\",\"urg\":\"-99999999\",\"clientVersion\":\"\",\"body\":\"{\\\"duccKey\\\":\\\"preDiagGuidePageDoctorListNumber\\\",\\\"skuId\\\":\\\"12345\\\"}\",\"upg\":\"000\",\"umg\":\"50\",\"wsm\":\"0\",\"functionId\":\"NHPFCore_GetDuccConfig\",\"pin\":\"jd_UlIOaXXioJAh\",\"port\":\"64345\",\"appid\":\"jd_nethp_patient_h5\",\"clusterName\":\"api.m.jd.care\",\"alias\":\"jdhyf\",\"client\":\"\",\"X-API-Request-Id\":\"10190835604-155301-1689056144121\",\"location\":\"局域网_*_*_*\"}";
//        Gson gson = new Gson();
//        Type type = new HashMap<String, Object>() {}.getClass().getGenericSuperclass();
//        Map<String, Object> map = gson.fromJson(jsonString, type);
//        return map;
//    }
//    private Map mapBuild2(){
//        String jsonString = "{\"referer\":\"https://m.healthjd.com/\",\"eid\":\"XYFQEBVN6C2UUWTQFFNLOUSBNITSKYDK6YMYUTJSUFVKEQC5ODTKKQHPDSYZW2TXEO5E2PBJPBEZSBGNWCJSBBLEC4\",\"agent\":\"Mozilla/5.0 (iPhone; CPU iPhone OS 13_2_3 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/13.0.3 Mobile/15E148 Safari/604.1 Edg/114.0.0.0\",\"cookie\":\"loginWQBiz=nethp-diag; 3AB9D23F7A4B3C9B=XYFQEBVN6C2UUWTQFFNLOUSBNITSKYDK6YMYUTJSUFVKEQC5ODTKKQHPDSYZW2TXEO5E2PBJPBEZSBGNWCJSBBLEC4; __jdv=98075014%7Cdirect%7C-%7Cnone%7C-%7C1689046501719; __jdc=98075014; mba_muid=16890465017181791515451; pt_key=AAJkrM4OADAZVu3XRRSdsfKVKFvrIXoTOqURxVM3yYnQDLZ8uQ4DUkuNME2tj8NBDNZRfdK08u0; pt_pin=jd_UlIOaXXioJAh; pt_token=os9vrr9g; pwdt_id=jd_UlIOaXXioJAh; sfstoken=tk01mc8831c78a8sMiszKzI4bnU3jkEXrvd1XtNvR/ObZ3EQ7/ywuJLGwNIhMOFFAhF8uJewUZ0fdV8t5lcb3+f7ZutV; 3AB9D23F7A4B3CSS=jdd03XYFQEBVN6C2UUWTQFFNLOUSBNITSKYDK6YMYUTJSUFVKEQC5ODTKKQHPDSYZW2TXEO5E2PBJPBEZSBGNWCJSBBLEC4AAAAMJIOLVRBYAAAAACHB6KHTMJYSJMEX; _gia_d=1; __jda=98075014.16890465017181791515451.1689046501.1689046501.1689056139.2; __jdb=98075014.1.16890465017181791515451|2.1689056139; limitToken=1689056160716; mba_sid=16890561399123204823863230024.4; __jd_ref_cls=MInternetHospital_Assistant_InquiryCardExpo\",\"ip\":\"10.253.15.50\",\"gfid\":\"NHPFCore_GetDuccConfig\",\"urg\":\"-99999999\",\"clientVersion\":\"\",\"body\":\"{\\\"duccKey\\\":\\\"preDiagGuidePageDoctorListNumber\\\"}\",\"upg\":\"000\",\"umg\":\"50\",\"wsm\":\"0\",\"functionId\":\"NHPFCore_GetDuccConfig\",\"pin\":\"jd_UlIOaXXioJAh\",\"port\":\"64345\",\"appid\":\"jd_nethp_patient_h5\",\"clusterName\":\"api.m.jd.care\",\"alias\":\"jdhyf\",\"client\":\"\",\"X-API-Request-Id\":\"10190835604-155301-1689056144121\",\"location\":\"局域网_*_*_*\"}";
//        Gson gson = new Gson();
//        Type type = new HashMap<String, Object>() {}.getClass().getGenericSuperclass();
//        Map<String, Object> map = gson.fromJson(jsonString, type);
//        return map;
//    }
//}

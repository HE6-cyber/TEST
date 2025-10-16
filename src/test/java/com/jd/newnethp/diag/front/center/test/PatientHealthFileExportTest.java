package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.dto.healthrecord.PatientInfoDetailDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.submitorder.DiagOrderParam;
import com.jd.newnethp.diag.front.center.service.doctor.diag.rpc.impl.NethpDiagInfoRpcImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.DoctorSearchRpcImpl;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.impl.PatientHealthFileServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.order.impl.DiagOrderServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl.PatientInfoCommandExportServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.impl.PatientInfoQueryExportServiceRpcImpl;
import com.jd.newnethp.diag.front.center.service.rpc.review.impl.UserPrivacyExportRpcImpl;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoDTO;
import com.jd.pop.patient.client.domain.patient.dto.PatientBaseInfoParam;
import com.jd.pop.patient.client.service.patient.PatientInfoCommandExportService;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorInfoDetailClientDTO;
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
import java.text.ParseException;
import java.util.List;

/**
 * 描述
 * author zhangshaodi
 *
 * @date 2022/12/6 14:23
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PatientHealthFileExportTest {
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private NethpDiagInfoRpcImpl nethpDiagInfoRpcImpl;
    @Mock
    private PatientInfoCommandExportService patientInfoCommandExportService;
    @Mock
    private UserPrivacyExportRpcImpl userPrivacyExportRpcImpl;
    @Mock
    private PatientInfoQueryExportServiceRpcImpl patientInfoQueryExportServiceRpcImpl;
    @Mock
    private DoctorSearchRpcImpl doctorSearchRpcImpl;



    @InjectMocks
    private PatientHealthFileServiceImpl patientHealthFileServiceImpl;
    @InjectMocks
    private PatientInfoCommandExportServiceRpcImpl patientInfoCommandExportServiceRpcImpl1;
    @InjectMocks
    private DiagOrderServiceImpl diagOrderServiceImpl;

    @Test
    public void addPatientInfo() throws ParseException {

        PowerMockito.when(doctorSearchRpcImpl.queryDoctorInfoBySkuId(Mockito.any())).thenReturn(this.returnDoctorInfoDetailClientDTO());
        diagOrderServiceImpl.isOverSeaMobile(buildDiagOrderParam());
    }


    @Test
    public void queryPatientInfo1() throws ParseException {
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        PowerMockito.when(userPrivacyExportRpcImpl.getUserPrivacy(Mockito.any())).thenReturn(false);
        PowerMockito.when(patientInfoQueryExportServiceRpcImpl.queryPatientInfo(Mockito.any(),Mockito.any())).thenReturn(this.returnpatientBaseInfoDTO());
        PatientInfoDetailDTO patientInfoDetailDTO = patientHealthFileServiceImpl.queryPatientInfo(0L, "", "");
        Assert.assertTrue(patientInfoDetailDTO != null);
        System.out.println("result="+JsonUtil.toJSONString(patientInfoDetailDTO));
    }

    @Test
    public void queryPatientInfo() throws ParseException {
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        PowerMockito.when(userPrivacyExportRpcImpl.getUserPrivacy(Mockito.any())).thenReturn(false);
        PowerMockito.when(patientInfoQueryExportServiceRpcImpl.queryPatientInfo(Mockito.any(),Mockito.any())).thenReturn(this.returnpatientBaseInfoDTO());
        PatientInfoDetailDTO patientInfoDetailDTO = patientHealthFileServiceImpl.queryPatientInfo(0L, "", "");
        Assert.assertTrue(patientInfoDetailDTO != null);
        System.out.println("result="+JsonUtil.toJSONString(patientInfoDetailDTO));
    }
    @Test
    public void queryPatientInfoList() throws ParseException {
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);
        PowerMockito.when(userPrivacyExportRpcImpl.getUserPrivacy(Mockito.any())).thenReturn(false);
        PowerMockito.when(patientInfoQueryExportServiceRpcImpl.queryPatientInfoList(Mockito.any())).thenReturn(this.returnQueryPatientInfoList());
        List<PatientInfoDetailDTO> patientInfoDetailDTOS = patientHealthFileServiceImpl.queryPatientInfoList("0L", "");
        Assert.assertTrue(patientInfoDetailDTOS.size()>0);
    }


    public DiagOrderParam buildDiagOrderParam(){
        String aa = "{\"beneficialId\":\"\",\"businessExtendData\":\"{\\\"patient_lng\\\":null,\\\"patient_lat\\\":null}\",\"businessScene\":\"67\",\"channel\":3,\"diseaseDesc\":\"唯粉丰富峰\",\"diseasePic\":\"\",\"jdv\":\"98075014%7Cdirect%7C-%7Cnone%7C-%7C1670305204434\",\"paramExtendData\":\"{\\\"patientName\\\":\\\"*gagreg\\\",\\\"picInfo\\\":[],\\\"cityCode\\\":\\\"\\\",\\\"serviceSwitch\\\":1,\\\"drugSkuId\\\":\\\"\\\",\\\"skuId\\\":9075791,\\\"businessExtendData\\\":{\\\"phoneCountryCode\\\":\\\"1\\\"}}\",\"patientId\":12530132099820,\"payType\":4,\"picInfo\":\"[]\",\"productId\":9075791,\"rxClientDTO\":{\"serverIp\":\"100.123.109.90\"},\"source\":1,\"userPin\":\"铸剑书生\"}";
        DiagOrderParam patientBaseInfoDTO = JsonUtil.parseObject(aa, new TypeReference<DiagOrderParam>() {});
        return patientBaseInfoDTO;
    }


    /**
     * 构建参数
     * @return
     */
    public DoctorInfoDetailClientDTO returnDoctorInfoDetailClientDTO(){
        String aa = "{\"affiliationBelong\":3,\"affiliationBelongName\":\"京东互医\",\"affiliationList\":[{\"affiliation\":3,\"affiliationName\":\"京东互医\",\"id\":24296}],\"affiliationSource\":3,\"city\":\"西城区\",\"cityId\":2801,\"createdTime\":1566982483000,\"departmentId\":13,\"departmentName\":\"中医科\",\"docIdCode\":\"12575380224538\",\"doctorGoodAt\":\"接骨疗伤，针灸，推拿\",\"doctorHeadPic\":\"jfs/t1/200293/27/25103/92553/62b94e9eE5ddff663/bb624d8255f6e6c3.jpg\",\"doctorId\":233510625748,\"doctorIntro\":\"接诊过多位病患，经验丰富\",\"doctorName\":\"测试caiyaling3\",\"doctorPin\":\"973364812_m\",\"doctorServiceInfoClientDTO\":[{\"businessTypeId\":0,\"canOpenRx\":true,\"created\":1578038903000,\"doctorId\":233510625748,\"extAttr\":\"{\\\"threshold\\\":100}\",\"jdPrice\":12.000000,\"onSellStatus\":8,\"originDocId\":\"233512279204\",\"originPrice\":12.000000,\"originProductId\":\"245312320822\",\"sceneCode\":\"basic\",\"sceneCodeName\":\"基本场景\",\"serviceLength\":172800,\"serviceType\":1,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9075791,\"skuImg\":\"jfs/t1/171480/22/31161/34020/634f9f9aEe5b56bd3/8994a7586061248a.png\",\"skuName\":\"测试caiyaling3 中医内科 副主任医师 北京积水潭医院\",\"sourceId\":1,\"sourceName\":\"京东\"}],\"doctorSexId\":2,\"doctorTitleId\":2,\"doctorTitleName\":\"副主任医师\",\"doctorType\":1,\"famous\":false,\"fastRx\":true,\"fullRecommend\":0,\"hospitalGradeId\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010075205,\"hospitalName\":\"北京积水潭医院\",\"isFreeClinic\":0,\"isFullRecommend\":0,\"isOverload\":0,\"jobType\":1,\"operationalOpenRxStatus\":1,\"orgUnit\":\"750\",\"originDocId\":\"233512279204\",\"originalHospitalGrade\":4,\"originalHospitalId\":16011394006,\"professionInfoList\":[{\"professionName\":\"医生\",\"professionType\":1}],\"province\":\"北京\",\"provinceId\":1,\"secondDepartId\":7300037,\"secondDepartName\":\"中医内科\",\"status\":1,\"tenantId\":\"JD8888\",\"testFlag\":1,\"visibleStatus\":2}";
        DoctorInfoDetailClientDTO patientBaseInfoDTO = JsonUtil.parseObject(aa, new TypeReference<DoctorInfoDetailClientDTO>() {});
        return patientBaseInfoDTO;
    }

    /**
     * 构建查询患者档案参数
     * @return
     */
    public PatientBaseInfoDTO returnpatientBaseInfoDTO(){
        String aa = "{\"age\":\"34岁\",\"birthday\":\"1988-09-08\",\"channel\":1,\"created\":1670340320000,\"id\":19697359,\"patientCertList\":[{\"certNum\":\"130***********3315\",\"certNumEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9Td1YxqRKRhcIO/obmVU1iV+kS/3OmweVfrxO10ENyKsA7FHJX\",\"certNumMask\":\"130***********3315\",\"certType\":1}],\"patientId\":12531132589705,\"patientName\":\"李四\",\"patientNameMask\":\"*四\",\"phone\":\"159****5573\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9T7MTyzk4AWGO1WBw3nO9giVJw2rc=\",\"phoneMask\":\"159****5573\",\"relation\":4,\"sex\":1,\"userPin\":\"ZSDLC\",\"verifyStatus\":2,\"verifyType\":0}";
        PatientBaseInfoDTO patientBaseInfoDTO = JsonUtil.parseObject(aa, new TypeReference<PatientBaseInfoDTO>() {});
        return patientBaseInfoDTO;
    }

    /**
     * 构建批量查询患者档案参数
     * @return
     */
    public List<PatientBaseInfoDTO> returnQueryPatientInfoList(){
        String aa = "[{\"age\":\"29岁\",\"birthday\":\"1993-10-23\",\"channel\":1,\"created\":1670212218000,\"id\":19376686,\"patientId\":12530132099820,\"patientName\":\"dgagreg\",\"patientNameMask\":\"*gagreg\",\"phone\":\"1*********3\",\"phoneCountryCode\":\"1\",\"phoneCountryMappingCode\":\"+1\",\"phoneCountryName\":\"美国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9T87R3g2Ed60HgwYfxFEsdfdASnzs=\",\"phoneMask\":\"1*********3\",\"relation\":3,\"sex\":1,\"userPin\":\"铸剑书生\",\"verifyStatus\":2,\"verifyType\":0},{\"age\":\"29岁\",\"birthday\":\"1993-10-23\",\"channel\":1,\"created\":1670211758000,\"id\":19376365,\"patientId\":12530132099819,\"patientName\":\"王啊擦\",\"patientNameMask\":\"*啊擦\",\"phone\":\"1*****4\",\"phoneCountryCode\":\"63\",\"phoneCountryMappingCode\":\"+63\",\"phoneCountryName\":\"菲律宾\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TZQP19sHwPRQ2srDkDXRrdaWysWA=\",\"phoneMask\":\"1*****4\",\"relation\":1,\"sex\":1,\"userPin\":\"铸剑书生\",\"verifyStatus\":2,\"verifyType\":0},{\"age\":\"29岁\",\"birthday\":\"1993-10-23\",\"channel\":1,\"created\":1670207559000,\"id\":19373051,\"patientId\":12530132099817,\"patientName\":\"二哥哥\",\"patientNameMask\":\"*哥哥\",\"phone\":\"1*********3\",\"phoneCountryCode\":\"64\",\"phoneCountryMappingCode\":\"+64\",\"phoneCountryName\":\"新西兰\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TZXthC/mbN/cb8oDqbRTojnym9to=\",\"phoneMask\":\"1*********3\",\"relation\":2,\"sex\":1,\"userPin\":\"铸剑书生\",\"verifyStatus\":2,\"verifyType\":0},{\"age\":\"24岁\",\"birthday\":\"1998-10-18\",\"channel\":1,\"created\":1670128137000,\"height\":\"\",\"id\":19346987,\"patientId\":12529132265037,\"patientName\":\"苏俊杰\",\"patientNameMask\":\"*俊杰\",\"phone\":\"155****2287\",\"phoneCountryCode\":\"86\",\"phoneCountryMappingCode\":\"+86\",\"phoneCountryName\":\"中国\",\"phoneEncrypted\":\"AATzsWuBI1TBEGaz8xunzr9TJHsKA4rT7dErbQWZYpjDCeFNxxI=\",\"phoneMask\":\"155****2287\",\"relation\":1,\"sex\":2,\"userPin\":\"铸剑书生\",\"verifyStatus\":3,\"verifyType\":1,\"weight\":\"\"}]\n";
        List<PatientBaseInfoDTO> patientBaseInfoDTO = JsonUtil.parseObject(aa, new TypeReference<List<PatientBaseInfoDTO>>() {});
        return patientBaseInfoDTO;
    }

    /**
     * 构建添加患者档案参数
     * @return
     */
    public PatientBaseInfoParam buildPatientBaseInfoParam(){
        String aa= "{\"birthday\":\"1988-09-08\",\"channel\":3,\"forceIdentify\":false,\"patientCertList\":[{\"certNum\":\"130525198809083315\",\"certNumEncrypted\":\"cawJDl7hzCNCN6OTqyyYdSYETbooZtMVGUmJosXFouX0JeNSiTtTQ6CgknALT04jGIGrrc2EkdQX+TYATT05pkciz/df3V953TAWLJ0Kf3MwXUWJJd45oA+ul6hv9gNgH/qKAn9SLtsHOuFvyxTWXBDWbNQ/yU2wY3YWJNP/yhE=\",\"certType\":1,\"createUser\":\"ZSDLC\",\"updateUser\":\"ZSDLC\"}],\"patientName\":\"李四\",\"phoneCountryCode\":\"86\",\"phoneEncrypted\":\"TrKlTS78+RIjCFnpOLLklRaIa6oaDcvw4mUw+TGxwZO12/ZMYcpIPV3It7kXAwVdYLff8yO/MyFiBht4BPvtORFrniwc6xrAtoJ/uCfdzNddT4CaPN1DRUnRrI1ospFmcRmm2r6PWp8cNiMu1MCyYG2Q98mSorgzJbBn/dx5+JI=\",\"relation\":4,\"sex\":1,\"userPin\":\"ZSDLC\"}";
        PatientBaseInfoParam patientBaseInfoParam = JsonUtil.parseObject(aa, new TypeReference<PatientBaseInfoParam>() {});
        return patientBaseInfoParam;
    }

    /**
     * 构建健康档案测返回的参数
     * @return
     */
    public JsfResult<PatientBaseInfoDTO> returnPatientBaseInfoDTO(){
        String aa= "{\"code\":\"0000\",\"data\":{\"birthday\":\"1993-10-23\",\"channel\":3,\"height\":\"188\",\"id\":19397928,\"patientId\":12530132099825,\"patientName\":\"王铁啦\",\"phone\":\"77777777\",\"phoneCountryCode\":\"65\",\"phoneEncrypted\":\"BQLv74wKdLBCs6zEXePitjCfs1qYnvDxeXEg5jxgK4HW2Mp6HYwQmqTbfGXyyd7ww7iU68qf+qptHMqJv5H/EBaJE0FVHfK1133Gi5ayVlaq4I47RHZSeKKY+q3NfYUQS+03cQzmfkCH7F8wcbD03Mhbk4QKzYrPXfX/jluLwS4=\",\"relation\":1,\"sex\":1,\"userPin\":\"hyxinren040\",\"verifyStatus\":2},\"msg\":\"OK\",\"success\":true}";
        JsfResult<PatientBaseInfoDTO> list = JsonUtil.parseObject(aa, new TypeReference<JsfResult<PatientBaseInfoDTO>>() {});
        return list;
    }

    public String qqaa(){
        String aa= "{\"token\":\"eyJzaWciOiJoR0RkbmRFZjNaMjVXN0YzL3BCSTJMS2NsOGg0MzBSME5BYkxTV0FaOVF5S2tHOTlCcTBxQUFheG1rRmxiUy82a0VUci9Ea0UzV0tDMitUZzB5a3RET2VKWUsyeTdwRytSSjZFdTR2OE5sSmovdlQvanBkdWt0TjZvajI4NlRmcXdvRGJYRll6WStOTm9nelZJOXdyTHlTWGVtY0VRMDVsVVI4d3FBR3dDVDkvWURDYXNTQzdJaHhmbEg3SFZnRVlxOEdaOG50WUFMQWVyZWxmZXBONUFMd25acjFyY0g1c1FtbWlQaGR0K3hYcTh3Rk5LQitOQkxOYktKa1Zldml6Y3lxdVFYWlBDQVR0WTliMXBLNFdSRTROcXdZUFRtSkc2ZmpjYzlFME1wblVZWUdMSCtlMHpTMkJweEhEQ0VqczZwM0NQbDlCcitqeHBwcTAwV2V1NlE9PSIsImRhdGEiOnsiYWN0IjoiY3JlYXRlIiwiZWZmZWN0aXZlIjoxNjQyNTIxNjAwMDAwLCJleHBpcmVkIjoxNzA1NTkzNjAwMDAwLCJpZCI6Ik1HTTFNek16WTJNdE0ySTFNaTAwWVdRekxUbGpNVGd0T0RsbE1EWXdZbVF6T1dFMCIsImtleSI6IlF6bDhTNkN6V2JuVU9zVy8vczFkdUYrM1JBRi9XWlREK25JU09yVTVOVFE9Iiwic2VydmljZSI6Im5ld25ldGhwZnJvbnRfN1p4TTljZ1YiLCJzdHlwZSI6MX0sImV4dGVybmFsRGF0YSI6eyJ6b25lIjoiQ04tMCJ9fQ==\"}";


        return aa;
    }


}

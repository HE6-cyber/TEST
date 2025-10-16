package com.jd.newnethp.diag.front.center.test;

import com.alibaba.fastjson.TypeReference;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.DoctorSearchRpcImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.impl.PatientHealthRecordRpcImpl;
import com.jd.newnethp.diag.front.center.service.patient.healthfile.impl.PatientHealthFileServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.diagin.impl.ImMessageExportRpcImpl;
import com.jd.newnethp.in.diag.export.im.dto.PatientRelationBaseDTO;
import com.jd.newnethp.in.diag.export.im.dto.PidDpinNewDTO;
import com.jd.pop.patient.client.domain.IntHosPatientInfoDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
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
 * @date 2023/7/10 19:42
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class, DuccUtil.class})
@PowerMockIgnore("javax.management.*")
public class QueryLatestSessionPatientIdtest {

    @Mock
    private PatientHealthRecordRpcImpl patientHealthRecordRpcImpl;
    @Mock
    private DoctorSearchRpcImpl doctorSearchRpcImpl;
    @Mock
    private ImMessageExportRpcImpl imMessageExportRpcImpl;
    @InjectMocks
    private PatientHealthFileServiceImpl PatientHealthFileServiceImpl;
    @Test
    public void patientHealthFileServiceImplTest() {
        PowerMockito.when(patientHealthRecordRpcImpl.getPatientInfoList(Mockito.any())).thenReturn(this.getPatientInfoList());
        PowerMockito.when(doctorSearchRpcImpl.queryDoctorBaseInfoByDocId(Mockito.any(),Mockito.any())).thenReturn(this.getDoctorBaseInfoClientDTO());

        Long doctorId = 2434322340L;
        String userPin = "zhangsan";
        /**
         * mock有会话的场景
         */
        PowerMockito.when(imMessageExportRpcImpl.getBatchRelation(Mockito.any())).thenReturn(this.getPatientRelationBaseDTOList());
        PidDpinNewDTO pidDpinNewDTO = PatientHealthFileServiceImpl.queryLatestSession(doctorId, userPin);
        System.out.println(pidDpinNewDTO);
        Assert.assertNotNull(pidDpinNewDTO);

        /**
         * mock无会话的场景
         */
        PowerMockito.when(imMessageExportRpcImpl.getBatchRelation(Mockito.any())).thenReturn(this.getPatientRelationBaseDTOListNull());
        PidDpinNewDTO pidDpinNewDTO1 = PatientHealthFileServiceImpl.queryLatestSession(doctorId, userPin);
        Assert.assertNull(pidDpinNewDTO1);
    }

    /**
     * 患者档案列表
     * @return
     */
    List<IntHosPatientInfoDTO> getPatientInfoList(){
        String intHosPatientInfoDTO = "[{\"age\":\"32岁\",\"birthday\":\"1991-1-1\",\"channel\":3,\"created\":1689130682000,\"id\":28219301,\"maskPhone\":\"159****5573\",\"modified\":1689130682000,\"orderAge\":32,\"patientId\":12749166687829,\"patientName\":\"ceshi\",\"phone\":\"15901035573\",\"phoneCountryCode\":\"86\",\"sex\":1,\"status\":1,\"userPin\":\"ZSDLC\",\"verifyStatus\":1,\"verifyType\":0},{\"age\":\"32岁\",\"birthday\":\"1991-1-1\",\"channel\":3,\"created\":1689081051000,\"id\":28211868,\"maskPhone\":\"159****5573\",\"modified\":1689081051000,\"orderAge\":32,\"patientId\":12748166687823,\"patientName\":\"发不发给\",\"phone\":\"15901035573\",\"phoneCountryCode\":\"86\",\"sex\":1,\"status\":1,\"userPin\":\"ZSDLC\",\"verifyStatus\":1,\"verifyType\":0}]";
        List<IntHosPatientInfoDTO> intHosPatientInfoDTOS = JsonUtil.parseObject(intHosPatientInfoDTO, new TypeReference<List<IntHosPatientInfoDTO>>() {});
        return intHosPatientInfoDTOS;
    }

    /**
     * 医生信息
     * @return
     */
    DoctorBaseInfoClientDTO getDoctorBaseInfoClientDTO(){
        String doctorBaseInfoClientDTOString = "{\"affiliationBelong\":706,\"affiliationSource\":3,\"city\":\"东城区\",\"cityId\":2802,\"commonName\":\"北京中医医院,北京中医院\",\"created\":1620784017000,\"departId\":33,\"departName\":\"内科\",\"docGoodAt\":\"啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥啥都会啥都会啥都会啥\",\"docIdCode\":\"1009029206332\",\"docIntro\":\"说的测试医生测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下\\n测试医生\\n测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下测试医生测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下\\n测试医生\\n测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下测试医生测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下\\n测试医生\\n测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下测试医生测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下\\n测试医生\\n测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下测试医生测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下\\n测试医生\\n测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下测试医生测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下\\n测试医生\\n测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下测试医生测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下\\n测试医生\\n测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下测试医生测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下\\n测试医生\\n测试医生\\n测试医生\\n请勿下单\\n下单不退\\n大家注意一下\",\"docName\":\"测试xubin23-1\",\"docVedioPic\":\"\",\"docVedioUrl\":\"https://haokan.baidu.com/v?pd=wisenatural&vid=4687069533070977125\",\"doctorHeadPic\":\"jfs/t1/126699/24/26074/90836/62456784E4d5e2f0c/df28b30883d7d600.jpg\",\"doctorId\":295811834465,\"doctorSex\":1,\"doctorTitleId\":1,\"doctorTitleName\":\"主任医师\",\"doctorType\":1,\"famous\":false,\"fullRecommend\":0,\"hospitalGrade\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010074590,\"hospitalName\":\"首都医科大学附属北京中医医院\",\"isFreeClinic\":1,\"isOverload\":0,\"jobType\":1,\"landline\":\"\",\"modified\":1688990300000,\"onSellStatus\":2,\"operationalOpenRxStatus\":1,\"orgUnit\":\"1952\",\"originalHospitalGrade\":1,\"originalHospitalId\":15210153608,\"originalHospitalName\":\"银川京东互联网医院\",\"pin\":\"1234567890ace\",\"professionType\":1,\"professionTypeName\":\"医生\",\"province\":\"北京\",\"provinceId\":1,\"region\":\"\",\"secondDepartId\":7300072,\"secondDepartName\":\"呼吸内科\",\"status\":1,\"tenantId\":\"JD8888\",\"testFlag\":1,\"visibleStatus\":1}";
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = JsonUtil.parseObject(doctorBaseInfoClientDTOString, new TypeReference<DoctorBaseInfoClientDTO>() {});
        return doctorBaseInfoClientDTO;
    }

    /**
     * 有会话信息
     * @return
     */
    List<PatientRelationBaseDTO> getPatientRelationBaseDTOList(){
        String patientRelationBaseDTOString = "[{\"businessFlag\":0,\"created\":1689081056000,\"delpStatus\":1,\"diagId\":2223115348668127,\"doctorPin\":\"1234567890ace\",\"innerBusinessData\":\"{\\\"busScene\\\":67,\\\"diagType\\\":10000,\\\"jdhLabelName\\\":\\\"京东医生\\\",\\\"sidStyle\\\":10}\",\"modified\":1689081056000,\"patientId\":12748166687823,\"platformDoctorId\":295811834465,\"relationId\":51453783620135,\"sidStyle\":10,\"tenantType\":\"JD8888\",\"textDiagId\":2223115348668127,\"userPin\":\"ZSDLC\"},{\"businessFlag\":0,\"created\":1689130687000,\"delpStatus\":1,\"diagId\":2223215367172810,\"doctorPin\":\"1234567890ace\",\"innerBusinessData\":\"{\\\"busScene\\\":67,\\\"diagType\\\":10000,\\\"jdhLabelName\\\":\\\"京东医生\\\",\\\"sidStyle\\\":10}\",\"modified\":1689130687000,\"patientId\":12749166687829,\"platformDoctorId\":295811834465,\"relationId\":51454783423352,\"sidStyle\":10,\"tenantType\":\"JD8888\",\"textDiagId\":2223215367172810,\"userPin\":\"ZSDLC\"}]";
        List<PatientRelationBaseDTO> patientRelationBaseDTOs = JsonUtil.parseObject(patientRelationBaseDTOString, new TypeReference<List<PatientRelationBaseDTO>>() {});
        return patientRelationBaseDTOs;
    }

    /**
     * 无会话信息
     * @return
     */
    List<PatientRelationBaseDTO> getPatientRelationBaseDTOListNull(){
        return null;
    }

}

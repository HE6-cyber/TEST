package com.jd.newnethp.diag.front.center.script.doctorlist;

import com.alibaba.fastjson.JSONObject;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.PrivateDoctorInfoDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.HospitalBaseInfoService;
import com.jd.pop.nethp.base.export.JsfResult;
import com.jd.pop.nethp.base.export.dto.DoctorDiagDTO;
import com.jd.pop.nethp.base.export.service.DoctorInfoForDiagExportService;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.HashMap;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * @className: FrontFassQueryPrivateDoctorInfoTest
 * @description: TODO 类描述
 * @author: guoyi11
 * @date: 2023/9/12
 **/
@RunWith(MockitoJUnitRunner.class)
public class FrontFassQueryPrivateDoctorInfoTest {

    @Mock
    private DoctorInfoForDiagExportService doctorInfoForDiagExportService;
    @Mock
    private HospitalBaseInfoService hospitalBaseInfoService;

    @InjectMocks
    private FrontFassQueryPrivateDoctorInfo  frontFassQueryPrivateDoctorInfo;

    @Test
    public void testRun () {
        final Binding binding = new Binding(new HashMap<>());
        binding.setVariable("pin", "123567");
        binding.setVariable("doctorId", 14125L);

        when(doctorInfoForDiagExportService.queryDoctorInfoByDocIdAndType(any(),any(),any())).thenReturn(buildPrivateDoctorInfoDTO());
//        when(hospitalBaseInfoService.replaceHospital(any(),any(),any(),any())).getMock();

        Assert.assertNotNull(frontFassQueryPrivateDoctorInfo.run(binding));

    }


    private JsfResult<DoctorDiagDTO> buildPrivateDoctorInfoDTO() {
        String a = "{\"code\":\"0000\",\"data\":{\"affiliationBelong\":3,\"affiliationSource\":3,\"departmentId\":33,\"departmentName\":\"内科\",\"docIdCode\":\"110120000020136\",\"docSex\":2,\"doctorAffiliationList\":[{\"affiliation\":3,\"affiliationName\":\"京东互医\",\"id\":1292574},{\"affiliation\":28,\"affiliationName\":\"名医汇\",\"id\":1312347},{\"affiliation\":70,\"id\":1312903},{\"affiliation\":434,\"id\":1350242},{\"affiliation\":436,\"id\":1387608},{\"affiliation\":40,\"id\":1411634},{\"affiliation\":722,\"id\":1514088}],\"doctorGoodAt\":\"擅长糖尿病  甲状腺结节  甲亢  甲减  甲状腺炎  骨质疏松  性腺疾病  垂体肾上腺疾病   身材矮小等内分泌代谢病诊治\",\"doctorHeadPic\":\"jfs/t1/113674/21/28011/20663/630c1e20E7b6308fc/c773af08b5e72588.jpg\",\"doctorId\":343212607710,\"doctorIntro\":\" 贾红蔚，博士，副主任医师，天津医科大学总医院内分泌代谢科，从事内分泌临床工作二十余年，参与多项国家级和市级课题。 \\n             现任中华医学会骨质疏松学会青年委员，中华医学会内分泌学会神经内分泌学组组员，天津市骨质疏松与骨矿盐疾病学会委员，天津市中西医结合 内分泌学会委员，天津医师协会内分泌代谢病分会委员。擅长骨质疏松症、糖尿病、甲状腺疾病、痛风等内分泌代谢病的诊治。\",\"doctorName\":\"贾红蔚\",\"doctorTitleId\":2,\"doctorTitleName\":\"副主任医师\",\"famous\":true,\"fastRx\":true,\"hospitalGradeId\":3,\"hospitalGradeName\":\"三级甲等\",\"hospitalId\":15010074698,\"hospitalName\":\"天津医科大学总医院\",\"jobType\":1,\"orgUnit\":\"1952\",\"originDocId\":\"343213400535\",\"pin\":\"jd_614f04dc58ef4\",\"professionInfoList\":[{\"professionName\":\"医生\",\"professionType\":1}],\"secondDepartId\":7300078,\"secondDepartName\":\"内分泌科\",\"skus\":[{\"businessType\":8,\"canOpenRx\":true,\"onSellStatus\":8,\"originPrice\":299.000000,\"originProductId\":\"343213392876\",\"sceneCode\":\"privateDoctor\",\"serviceLength\":43200,\"serviceTypeId\":1,\"serviceTypeName\":\"图文问诊\",\"skuId\":9907019,\"skuImg\":\"jfs/t1/44977/10/21820/15433/630c2135E57797751/0ac5c38b808390ec.png\",\"skuName\":\"贾红蔚 内分泌科 副主任医师 天津医科大学总医院\",\"sourceId\":1,\"sourceName\":\"京东\"}],\"source\":1,\"sourceDesc\":\"京东\",\"tenantId\":\"JD8888\",\"testFlag\":0},\"msg\":\"OK\",\"success\":true}";
        return new JsfResult<DoctorDiagDTO>().setData(JSONObject.parseObject(a,DoctorDiagDTO.class));
    }

}

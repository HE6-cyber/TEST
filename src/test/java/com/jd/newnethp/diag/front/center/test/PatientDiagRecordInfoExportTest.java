package com.jd.newnethp.diag.front.center.test;

import com.google.common.collect.Sets;
import com.jd.health.patient.dto.PatientInfoDTO;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.subsequentvisitdata.JudgeDiseaseHighRiskDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.subsequentvisitdata.JudgePatientDiagRecordUploadDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DepartmentRpc;
import com.jd.newnethp.diag.front.center.service.patient.subsequentvisitdata.impl.PatientDiagRecordInfoServiceImpl;
import com.jd.newnethp.diag.front.center.service.rpc.patienthealth.PatientInfoExportServiceRpc;
import com.jdh.nethp.doctor.base.client.dto.depart.TenantDepartDiseaseClientDTO;
import com.jdh.nethp.doctor.base.client.param.depart.TenantDepartDiseaseQueryParam;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
@PowerMockIgnore("javax.management.*")
public class PatientDiagRecordInfoExportTest {

    @Mock
    private DuccUtil duccUtil;
    @Mock
    private DepartmentRpc departmentRpc;
    @Mock
    private PatientInfoExportServiceRpc patientInfoExportServiceRpc;
    @InjectMocks
    private PatientDiagRecordInfoServiceImpl patientDiagRecordInfoServiceImpl;

    /**
     * 判断患者年龄
     */
    @Test
    public void judgePatientAgeTest () {
        PowerMockito.when(duccUtil.getIntegerConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(6);
        PowerMockito.when(patientInfoExportServiceRpc.queryPatientInfo(Mockito.any())).thenReturn(this.getPatientInfo());
        JudgePatientDiagRecordUploadDTO param = new JudgePatientDiagRecordUploadDTO();
        param.setPatientId(123L);
        param.setUserPin("张三");
        param.setTenantId("8888");
        Boolean result = patientDiagRecordInfoServiceImpl.judgePatientAge(param);
        System.out.println("judgePatientAgeTest->result:"+result);
        Assert.assertFalse(result);
    }

    /**
     * 判断是否为高风险疾病
     */
    @Test
    public void judgeDiseaseHighRiskTest () {
        PowerMockito.when(departmentRpc.queryTenantLineDepartDiseaseByDiseaseParam(Mockito.any())).thenReturn(this.getDiseaseInfo());
        JudgeDiseaseHighRiskDTO param = new JudgeDiseaseHighRiskDTO();
        param.setDiseaseId(123L);
        param.setUserPin("李四");
        param.setTenantCode("JD8888");
        Boolean result = patientDiagRecordInfoServiceImpl.judgeDiseaseHighRisk(param);
        System.out.println("judgeDiseaseHighRiskTest->result:"+result);
        Assert.assertTrue(result);
    }

    @Test
    public void setTest () {
        List<Long> diseaseIds = new ArrayList<>();
        diseaseIds.add(1L);
        diseaseIds.add(3L);
        TenantDepartDiseaseQueryParam queryParam = new TenantDepartDiseaseQueryParam();
        //queryParam.setDiseaseIds((Set<Long>) diseaseIds);
        queryParam.setDiseaseIds(Sets.newHashSet(diseaseIds));
        System.out.println("queryParam="+JsonUtil.toJSONString(queryParam));
    }

    /**
     * 获取疾病科室信息
     * @return
     */
    private List<TenantDepartDiseaseClientDTO> getDiseaseInfo() {
        String s = "[{\"departId\":69,\"departLevel\":1,\"departName\":\"精神心理科\",\"diseaseId\":106162,\"diseaseName\":\"焦虑症\"},{\"departId\":7300074,\"departLevel\":2,\"departName\":\"神经内科\",\"diseaseId\":106162,\"diseaseName\":\"焦虑症\"},{\"departId\":7300087,\"departLevel\":2,\"departName\":\"精神科\",\"diseaseId\":106162,\"diseaseName\":\"焦虑症\"},{\"departId\":7300138,\"departLevel\":2,\"departName\":\"睡眠医学科\",\"diseaseId\":106162,\"diseaseName\":\"焦虑症\"}]";
        return JsonUtil.parseObject(s, List.class);
    }

    /**
     * 构建患者信息
     * @return
     */
    private PatientInfoDTO getPatientInfo() {
        String s = "{\"age\":\"31岁\",\"birthday\":662659200000,\"channel\":3,\"createTime\":1669295074000,\"createUser\":\"jd_UlIOaXXioJAh\",\"patientCerts\":[],\"patientContactses\":[],\"patientGuardians\":[],\"patientId\":12519131277608,\"patientName\":\"许彬\",\"patientNameMask\":\"许*\",\"phone\":\"157****9907\",\"phoneEncrypt\":\"AATzsWuBI1TBEGaz8xunzr9TpR82n85uAgjpQWbZA/GWj9mixoc=\",\"phoneMask\":\"157****9907\",\"sex\":1,\"tenantId\":\"8888\",\"updateTime\":1669295074000,\"updateUser\":\"jd_UlIOaXXioJAh\",\"userPin\":\"jd_UlIOaXXioJAh\",\"verifyStatus\":1}";
        return JsonUtil.parseObject(s, PatientInfoDTO.class);
    }
}

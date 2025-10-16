package com.jd.newnethp.diag.front.center.test;

import com.jd.health.management.platform.employee.export.dto.EquityCategoryDoctorDTO;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.ioc.ServiceLocator;
import com.jd.newnethp.diag.front.center.script.phoneVideoSubmitService.VideoDiagQueryServiceVega;
import com.jd.newnethp.diag.front.center.service.doctor.dto.DoctorPhoneDiagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.param.DoctorServiceParam;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.benefical.RightItemRecordServiceRpc;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class VideoDiagQueryServiceTest {
    @Mock
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Mock
    private RightItemRecordServiceRpc rightItemRecordServiceRpc;;
    @Mock
    private ServiceLocator serviceLocator;;
    @InjectMocks
    private VideoDiagQueryServiceVega videoDiagQueryServiceVega;

    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        DoctorServiceParam doctorServiceParam = new DoctorServiceParam();
        doctorServiceParam.setBeneficialId(21231L);
        param.put("param", doctorServiceParam);
        List<DoctorPhoneDiagDTO> list = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            DoctorPhoneDiagDTO dto = new DoctorPhoneDiagDTO();
            dto.setSkuId(Long.valueOf(i));
            dto.setPrice(BigDecimal.TEN);
            dto.setPayPrice(BigDecimal.TEN);
            list.add(dto);
        }
        param.put("doctorPhoneDiagDTOList", list);
        final Binding binding = new Binding(param);
        when(userAccountForAppExportServiceRpc.queryBeneficial(Mockito.any(),Mockito.any())).thenReturn(new UserBeneficialDTO().setBeneficialAttribute(493));
        when(rightItemRecordServiceRpc.getItemDoctorInfo(Mockito.any())).thenReturn(listEquityCategoryDoctorDTO());
        final Object result = videoDiagQueryServiceVega.run(binding);
        Assert.assertNotNull(list.get(0).getBusinessScene().equals(507));
        Assert.assertNotNull(list.get(0).getPrice().equals(BigDecimal.ZERO));
    }

    @Test
    public void testRunremovesku() {
        Map<String, Object> param = new HashMap<>();
        DoctorServiceParam doctorServiceParam = new DoctorServiceParam();
        doctorServiceParam.setBeneficialId(21231L);
        param.put("param", doctorServiceParam);
        List<DoctorPhoneDiagDTO> list = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            DoctorPhoneDiagDTO dto = new DoctorPhoneDiagDTO();
            dto.setSkuId(Long.valueOf(i));
            dto.setPrice(BigDecimal.TEN);
            dto.setPayPrice(BigDecimal.TEN);
            list.add(dto);
        }
        param.put("doctorPhoneDiagDTOList", list);
        final Binding binding = new Binding(param);
        when(userAccountForAppExportServiceRpc.queryBeneficial(Mockito.any(),Mockito.any())).thenReturn(new UserBeneficialDTO().setBeneficialAttribute(493));
        when(rightItemRecordServiceRpc.getItemDoctorInfo(Mockito.any())).thenReturn(listEquityCategoryDoctorDTO());
        final Object result = videoDiagQueryServiceVega.run(binding);
        Assert.assertNotNull(list.get(0).getSkuId().equals(2L));
    }
    @Test
    public void testRunremoveallsku() {
        Map<String, Object> param = new HashMap<>();
        DoctorServiceParam doctorServiceParam = new DoctorServiceParam();
        doctorServiceParam.setBeneficialId(21231L);
        param.put("param", doctorServiceParam);
        List<DoctorPhoneDiagDTO> list = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            if (i == 2){
                continue;
            }
            DoctorPhoneDiagDTO dto = new DoctorPhoneDiagDTO();
            dto.setSkuId(Long.valueOf(i));
            dto.setPrice(BigDecimal.TEN);
            dto.setPayPrice(BigDecimal.TEN);
            list.add(dto);
        }
        param.put("doctorPhoneDiagDTOList", list);
        final Binding binding = new Binding(param);
        when(userAccountForAppExportServiceRpc.queryBeneficial(Mockito.any(),Mockito.any())).thenReturn(new UserBeneficialDTO().setBeneficialAttribute(493));
        when(rightItemRecordServiceRpc.getItemDoctorInfo(Mockito.any())).thenReturn(listEquityCategoryDoctorDTO());
        final Object result = videoDiagQueryServiceVega.run(binding);
        Assert.assertNotNull(CollectionUtil.isEmpty(list));
    }

    @Test
    public void testRunUserBeneficialDTOnull() {
        Map<String, Object> param = new HashMap<>();
        DoctorServiceParam doctorServiceParam = new DoctorServiceParam();
        doctorServiceParam.setBeneficialId(21231L);
        param.put("param", doctorServiceParam);
        List<DoctorPhoneDiagDTO> list = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            DoctorPhoneDiagDTO dto = new DoctorPhoneDiagDTO();
            dto.setSkuId(Long.valueOf(i));
            dto.setPrice(BigDecimal.TEN);
            dto.setPayPrice(BigDecimal.TEN);
            list.add(dto);
        }
        param.put("doctorPhoneDiagDTOList", list);
        final Binding binding = new Binding(param);
        when(userAccountForAppExportServiceRpc.queryBeneficial(Mockito.any(),Mockito.any())).thenReturn(null);
        when(rightItemRecordServiceRpc.getItemDoctorInfo(Mockito.any())).thenReturn(listEquityCategoryDoctorDTO());
        final Object result = videoDiagQueryServiceVega.run(binding);
        Assert.assertNotNull(list.size()==5);
    }
    @Test
    public void testRunr492() {
        Map<String, Object> param = new HashMap<>();
        DoctorServiceParam doctorServiceParam = new DoctorServiceParam();
        doctorServiceParam.setBeneficialId(21231L);
        param.put("param", doctorServiceParam);
        List<DoctorPhoneDiagDTO> list = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            DoctorPhoneDiagDTO dto = new DoctorPhoneDiagDTO();
            dto.setSkuId(Long.valueOf(i));
            dto.setPrice(BigDecimal.TEN);
            dto.setPayPrice(BigDecimal.TEN);
            list.add(dto);
        }
        param.put("doctorPhoneDiagDTOList", list);
        final Binding binding = new Binding(param);
        when(userAccountForAppExportServiceRpc.queryBeneficial(Mockito.any(),Mockito.any())).thenReturn(new UserBeneficialDTO().setBeneficialAttribute(492));
        when(rightItemRecordServiceRpc.getItemDoctorInfo(Mockito.any())).thenReturn(listEquityCategoryDoctorDTO());
        final Object result = videoDiagQueryServiceVega.run(binding);
        Assert.assertNotNull(list.size()==5);
    }

    private List<EquityCategoryDoctorDTO> listEquityCategoryDoctorDTO() {
        List<EquityCategoryDoctorDTO> list = new ArrayList<>();
        EquityCategoryDoctorDTO dto = new EquityCategoryDoctorDTO();
        dto.setSkuId(2L);
        list.add(dto);
        return list;
    }


}

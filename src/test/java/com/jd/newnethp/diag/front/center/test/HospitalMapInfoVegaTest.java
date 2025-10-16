package com.jd.newnethp.diag.front.center.test;
import com.jd.medicine.b2c.base.export.domain.JsfResult;
import com.jd.medicine.b2c.base.export.util.JsfResultUtil;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.script.hospital.HospitalMapInfoVega;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.vega.core.annotation.JsfActuatorProxy;
import com.jdh.nethp.doctor.base.client.dto.baseinfo.NethpBaseDictClientDTO;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class HospitalMapInfoVegaTest {

    @InjectMocks
    private HospitalMapInfoVega hospitalMapInfoVega;

    @Mock
    private JsfActuatorProxy jsfBaseDictionarySearchExportClient;
    @Mock
    private DuccUtil duccUtil;


    @Test
    public void hospitalMapInfoVegatest() throws Throwable{
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        Map<String, Object> param = new HashMap<>();
        param.put("tenantId", 11111L);
        param.put("mapId", "JD账号");
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        when(jsfBaseDictionarySearchExportClient.generalizationInvoke(Mockito.any(),Mockito.any(), Mockito.any())).thenReturn(buildDiagDetailDTO());
        final Binding binding = new Binding(param);
        final Object result = hospitalMapInfoVega.run(binding);
        Assert.assertNotNull(result);
    }
    @Test
    public void hospitalMapInfotenantIdnull() throws Throwable{
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        Map<String, Object> param = new HashMap<>();
        param.put("mapId", "JD账号");
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
//        when(jsfBaseDictionarySearchExportClient.generalizationInvoke(Mockito.any(),Mockito.any(), Mockito.any())).thenReturn(buildDiagDetailDTO());
        final Binding binding = new Binding(param);
        final Object result;
        try {
            result = hospitalMapInfoVega.run(binding);
        } catch (BusinessException e) {
            Assert.assertTrue("0001".equals(e.getErrorCode().getCode()));
            return;
        }
        Assert.assertNotNull(result);
    }
    @Test
    public void hospitalMapInfoVegatesterror() throws Throwable{
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        Map<String, Object> param = new HashMap<>();
        param.put("tenantId", 11111L);
        param.put("mapId", "JD账号");
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
//        when(jsfBaseDictionarySearchExportClient.generalizationInvoke(Mockito.any(),Mockito.any(), Mockito.any())).thenReturn(JsfResultUtil.buildJsfFaultResult() );
        final Binding binding = new Binding(param);
        final Object result = hospitalMapInfoVega.run(binding);
        Assert.assertNull(result);
    }

    private JsfResult<NethpBaseDictClientDTO> buildDiagDetailDTO(){
        NethpBaseDictClientDTO dto = new NethpBaseDictClientDTO();
        dto.setId(0L);
        dto.setType("1");
        dto.setDesc("2");
        dto.setCode("3");
        dto.setName("4");
        dto.setDict("5");
        dto.setTenantCode("6");
        dto.setStatus("7");
        dto.setCreateUser("8");
        dto.setCreateTime(new Date());
        dto.setModifyUser("9");
        dto.setModifyTime(new Date());
        JsfResult<NethpBaseDictClientDTO> result1 = JsfResultUtil.buildSuccessJsfResult(dto);
        return result1;
    }
}

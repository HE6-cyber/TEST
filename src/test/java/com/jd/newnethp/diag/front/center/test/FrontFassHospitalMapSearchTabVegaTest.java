package com.jd.newnethp.diag.front.center.test;
import com.jd.medicine.base.common.exception.BusinessException;
import com.jd.medicine.base.common.util.CollectionUtil;
import com.jd.newnethp.diag.front.center.common.constants.FrontConstant;
import com.jd.newnethp.diag.front.center.common.param.NethpDiagInfo;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.script.hospital.FrontFassHospitalMapSearchTabVega;
import com.jd.newnethp.diag.front.center.service.messageframe.util.DateUtil;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataConfigClientDTO;
import com.jdh.nethp.doctor.base.client.dto.mapdata.MapDataConfigValueClientDTO;
import groovy.lang.Binding;
import org.apache.commons.collections.MapUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.*;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FrontFassHospitalMapSearchTabVegaTest {

    @InjectMocks
    private FrontFassHospitalMapSearchTabVega hospitalMapSearchTabVega;

    @Mock
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;
    @Mock
    private DuccUtil duccUtil;


    @Test
    public void hospitalMapSearchTabVegarun() throws Throwable{
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        Map<String, Object> param = new HashMap<>();
        param.put("url", "https://laputa.jd.com/yft-c/inquiry/map?mapid=2&tenantid=JD1000");
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        when(hospitalBaseSearchGWExportRpc.queryMapDataConfigInfo(Mockito.any())).thenReturn(buildmapDataConfigClientDTOS());
        final Binding binding = new Binding(param);
        final Object result = hospitalMapSearchTabVega.run(binding);
        Map result1 = (Map) result;
        Assert.assertTrue(CollectionUtil.isNotEmpty((Collection) result1.get("searchTabList")));
    }
    @Test
    public void hospitalMapSearchTabVega_rui_null() throws Throwable{
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        Map<String, Object> param = new HashMap<>();
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
//        when(jsfBaseDictionarySearchExportClient.generalizationInvoke(Mockito.any(),Mockito.any(), Mockito.any())).thenReturn(buildDiagDetailDTO());
        final Binding binding = new Binding(param);
        final Object result;
        try {
            result = hospitalMapSearchTabVega.run(binding);
        } catch (BusinessException e) {
            Assert.assertTrue("0001".equals(e.getErrorCode().getCode()));
            return;
        }
        Assert.assertTrue(false);
    }
    @Test
    public void hospitalMapSearchTabVega_rpc_null() throws Throwable{
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        Map<String, Object> param = new HashMap<>();
        param.put("url", "https://laputa.jd.com/yft-c/inquiry/map?mapid=2&tenantid=JD1000");
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        when(hospitalBaseSearchGWExportRpc.queryMapDataConfigInfo(Mockito.any())).thenReturn(null);
        final Binding binding = new Binding(param);
        final Object result = hospitalMapSearchTabVega.run(binding);
        Map result1 = (Map) result;
        Assert.assertTrue(MapUtils.isEmpty(result1));
    }
    @Test
    public void hospitalMapSearchTabVega_ducc_false() throws Throwable{
        final NethpDiagInfo diagInfoDTO = new NethpDiagInfo();
        diagInfoDTO.setPlatformDiagId(0L);
        diagInfoDTO.setDiagType(30000);
        diagInfoDTO.setAppointmentTime(DateUtil.parseDate("2023-05-09 09:23:30", FrontConstant.DATE_TIME_FORMAT));
        Map<String, Object> param = new HashMap<>();
        param.put("url", "https://laputa.jd.com/yft-c/inquiry/map?mapid=2&tenantid=JD1000");
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(false);
        when(hospitalBaseSearchGWExportRpc.queryMapDataConfigInfo(Mockito.any())).thenReturn(null);
        final Binding binding = new Binding(param);
        final Object result = hospitalMapSearchTabVega.run(binding);
        Map result1 = (Map) result;
        Assert.assertTrue(MapUtils.isEmpty(result1));
    }

    private List<MapDataConfigClientDTO> buildmapDataConfigClientDTOS(){
        MapDataConfigClientDTO dto = new MapDataConfigClientDTO();
        dto.setType("");
        dto.setTypeName("");
        dto.setSelectType(0);
        MapDataConfigValueClientDTO dto1 = new MapDataConfigValueClientDTO();
        dto1.setCode("");
        dto1.setName("");
        dto1.setSort(2);
        MapDataConfigValueClientDTO dto2 = new MapDataConfigValueClientDTO();
        dto2.setCode("");
        dto2.setName("");
        dto2.setSort(1);

        dto.setConfigValue(Arrays.asList(dto1,dto2));
        dto.setSort(0);

        return Arrays.asList(dto);
    }
}

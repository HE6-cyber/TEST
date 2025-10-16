package com.jd.newnethp.diag.front.center.test;

import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.IpServiceRequest;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.filterbar.DoctorFilterBarDTO;
import com.jd.newnethp.diag.front.center.script.doctorfilterbar.DoctorFilterBarGpsCity;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import groovy.lang.Binding;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorFilterBarGpsCityTest {

    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private LbsServiceRpc mockLbsServiceRpc;

    @InjectMocks
    private DoctorFilterBarGpsCity doctorFilterBarGpsCityUnderTest;

    @Test
    public void testRun() {
        Map<String, Object> param = new HashMap<>();
        DoctorFilterBarDTO doctorFilterBarDTO = new DoctorFilterBarDTO();
        param.put("doctorFilterBarDTO", doctorFilterBarDTO);
        param.put("gis", "北京市");
        final Binding binding = new Binding(param);
        when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "gps_service_switch", false)).thenReturn(false);

        final Division division = new Division("region", "regionId", "province", "provinceId", "city", "cityId",
                "district", "districtId", "town", "townId");
        when(mockLbsServiceRpc.getDivisionByP2p(new P2pServiceRequest(0.0, 0.0, LbsTypeEnum.JD_TYPE, false,
                new IpServiceRequest("ip", false, LbsTypeEnum.JD_TYPE)))).thenReturn(division);

        final Object result = doctorFilterBarGpsCityUnderTest.run(binding);

        Assert.assertNotNull(result);

    }
}

package com.jd.newnethp.diag.front.center.service.prediagguide.init;
import com.google.common.collect.Maps;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.DoctorSearchRpc;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagComponentEnum;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideBaseParam;
import com.jd.newnethp.diag.front.center.service.prediagguide.domain.PreDiagGuideConstant;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.DoctorBaseInfoClientDTO;
import com.jdh.nethp.doctor.base.client.dto.doctorinfo.query.DoctorDetailClientParam;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentMap;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
@RunWith(PowerMockRunner.class)
@PrepareForTest({PreDiagDoctorBaseInfoInit.class})
public class PreDiagDoctorBaseInfoInitTest {
    @Mock
    private DoctorSearchRpc doctorSearchRpc;
    @InjectMocks
    private PreDiagDoctorBaseInfoInit preDiagDoctorBaseInfoInit;
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }
    @Test
    public void testGetPreDiagExecuteInitData() throws Exception {
        Map<String,Object> param = Maps.newHashMap();
        param.put("doctorId",123L);
        // Prepare test data
        PreDiagGuideBaseParam preDiagGuideBaseParam = PreDiagGuideBaseParam.builder().paramMap(param).build();
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(123L);
        doctorDetailClientParam.setTenantId("JD8888");
        DoctorBaseInfoClientDTO doctorBaseInfoClientDTO = new DoctorBaseInfoClientDTO();
        // Mock dependencies
        PowerMockito.whenNew(DoctorDetailClientParam.class).withNoArguments().thenReturn(doctorDetailClientParam);
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfo(doctorDetailClientParam)).thenReturn(doctorBaseInfoClientDTO);
        // Invoke method under test
        ConcurrentMap<String, Object> result = preDiagDoctorBaseInfoInit.getPreDiagExecuteInitData(preDiagGuideBaseParam);
        // Verify the result
        assertEquals(doctorBaseInfoClientDTO, result.get(PreDiagGuideConstant.CONTEXT_PARAM_DOCTOR_BASE_INFO));
    }
    @Test
    public void testGetPreDiagExecuteInitData_NullDoctorId() {
        Map<String,Object> param = Maps.newHashMap();
        // Prepare test data
        PreDiagGuideBaseParam preDiagGuideBaseParam = PreDiagGuideBaseParam.builder().paramMap(param).build();
        // Invoke method under test
        ConcurrentMap<String, Object> result = preDiagDoctorBaseInfoInit.getPreDiagExecuteInitData(preDiagGuideBaseParam);
        // Verify the result
        assertNull(result);
    }
    @Test
    public void testGetPreDiagExecuteInitData_NullDoctorBaseInfo() throws Exception {
        // Prepare test data
        Map<String,Object> param = Maps.newHashMap();
        param.put("doctorId",123L);
        // Prepare test data
        PreDiagGuideBaseParam preDiagGuideBaseParam = PreDiagGuideBaseParam.builder().paramMap(param).build();
        DoctorDetailClientParam doctorDetailClientParam = new DoctorDetailClientParam();
        doctorDetailClientParam.setDoctorId(123L);
        doctorDetailClientParam.setTenantId("JD8888");
        // Mock dependencies
        PowerMockito.whenNew(DoctorDetailClientParam.class).withNoArguments().thenReturn(doctorDetailClientParam);
        PowerMockito.when(doctorSearchRpc.queryDoctorBaseInfo(doctorDetailClientParam)).thenReturn(null);
        // Invoke method under test
        ConcurrentMap<String, Object> result = preDiagDoctorBaseInfoInit.getPreDiagExecuteInitData(preDiagGuideBaseParam);
        // Verify the result
        assertNull(result);
    }
}
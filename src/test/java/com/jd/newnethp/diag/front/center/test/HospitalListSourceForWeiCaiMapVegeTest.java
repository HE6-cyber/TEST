package com.jd.newnethp.diag.front.center.test;

import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.HospitalListResultDTO;
import com.jd.newnethp.diag.front.center.script.hospital.HospitalListSourceForWeiCaiMapVege;
import com.jd.newnethp.diag.front.center.service.fass.FassExecuteService;
import com.jd.newnethp.diag.front.center.service.patient.base.param.HospitalListParam;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import groovy.lang.Binding;
import junit.framework.TestCase;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.when;

/**
 * @Classname HospitalListSourceForWeiCaiMapVegeTest
 * @Description 单测
 * @Date 2023/6/9 4:38 下午
 * @Created by xuheng
 */
@RunWith(MockitoJUnitRunner.class)
public class HospitalListSourceForWeiCaiMapVegeTest extends TestCase {
    @InjectMocks
    private HospitalListSourceForWeiCaiMapVege hospitalListSourceForWeiCaiMapVege;
    @Mock
    private HospitalBaseSearchGWExportRpc hospitalBaseSearchGWExportRpc;
    @Mock
    DuccUtil duccUtil;
    @Mock
    FassExecuteService fassExecuteService;

    @Test
    public void testHospitalListResultDTO() {
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
        when(hospitalBaseSearchGWExportRpc.queryMapDataRelationInfoList(Mockito.any())).thenReturn(this.getHospitalListResultDTO());
        when(fassExecuteService.executeFaasScriptList(Mockito.any(),Mockito.anyList())).thenReturn(null);
        HospitalListParam hospitalListParam = new HospitalListParam();
        hospitalListParam.setMapId("12313");
        hospitalListParam.setTenantId("JD1000");
        Map<String, Object> param = new HashMap<>();
        param.put("param", hospitalListParam);

        final Binding binding = new Binding(param);
        final Object result = hospitalListSourceForWeiCaiMapVege.run(binding);
        System.out.println(result);
        Map map = (Map) result;
        HospitalListResultDTO resultDTO = (HospitalListResultDTO) map.get("result");
        Assert.assertTrue(resultDTO != null);
    }

    private HospitalListResultDTO getHospitalListResultDTO() {
        HospitalListResultDTO resultDTO = new HospitalListResultDTO();
        return resultDTO;
    }

    @Test
    public void testparamisnull() {
        PowerMockito.when(duccUtil.getBooleanConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(true);
//        when(hospitalBaseSearchGWExportRpc.queryMapDataRelationInfoList(Mockito.any())).thenReturn(this.getHospitalListResultDTO());
        HospitalListParam hospitalListParam = new HospitalListParam();
        hospitalListParam.setMapId("12313");
        hospitalListParam.setTenantId("JD1000");
        Map<String, Object> param = new HashMap<>();
//        param.put("param", hospitalListParam);

        final Binding binding = new Binding(param);
        final Object result = hospitalListSourceForWeiCaiMapVege.run(binding);
        System.out.println(result);
        Map map = (Map) result;
        HospitalListResultDTO resultDTO = (HospitalListResultDTO) map.get("result");
        Assert.assertTrue(resultDTO == null);
    }

}
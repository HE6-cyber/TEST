package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.b2c.base.export.domain.Pagination;
import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.common.exchange.rpc.impl.DiagMultipleQueryRpcImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorListTopSort.DoctorListTopByBusinessScene;
import com.jd.newnethp.diag.front.center.service.rpc.trade.DiagInfoQueryExportRpc;
import com.jd.newnethp.trade.center.export.core.dto.DiagInfoDTO;
import com.jd.newnethp.trade.center.export.core.dto.QueryDiagListDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author lijingyi30
 * @date 2023-05-11 15:29
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorListTopByBusinessSceneTest {
    @InjectMocks
    private DoctorListTopByBusinessScene doctorListTopByBusinessScene;
    @Mock
    private DiagMultipleQueryRpcImpl diagInfoQueryExportRpc;

    @Test
    public void sort(){
        UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
        userBeneficialDTO.setDiagType(2);
        userBeneficialDTO.setBeneficialType(1234);
        userBeneficialDTO.setSkuId(111L);
        userBeneficialDTO.setServicePackageRecordId(2222L);
        List<Long> doctorIds = new ArrayList<>(Arrays.asList(2L, 3L, 4L, 1L));
        DiagInfoDTO diagInfoDTO = new DiagInfoDTO();
        diagInfoDTO.setDoctorId(1L);
        RightPropsRelationDTO rightPropsRelationDTO = new RightPropsRelationDTO();
        rightPropsRelationDTO.setPropId(1662269514905L);
        rightPropsRelationDTO.setPropvalueName("20000");
        userBeneficialDTO.setRightProps(new ArrayList<>(Arrays.asList(rightPropsRelationDTO)));
        PowerMockito.when(diagInfoQueryExportRpc.getNewDiagInfo(Mockito.any(),Mockito.any())).thenReturn(diagInfoDTO);
        doctorIds = doctorListTopByBusinessScene.topDoctor(doctorIds,"abc",userBeneficialDTO);
        System.out.println(doctorIds);
    }
}

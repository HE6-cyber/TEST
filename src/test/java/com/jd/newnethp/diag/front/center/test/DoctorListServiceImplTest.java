package com.jd.newnethp.diag.front.center.test;

import com.jd.medicine.settlement.purse.export.dto.RightPropsRelationDTO;
import com.jd.medicine.settlement.purse.export.dto.UserBeneficialDTO;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.service.docotrlist.impl.DoctorListServiceImpl;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorListSortRuleUnit;
import com.jd.newnethp.diag.front.center.service.patient.plus.rpc.UserAccountForAppExportServiceRpc;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.internal.util.MockUtil;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.*;

/**
 * @author lijingyi30
 * @date 2023-05-10 16:58
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorListServiceImplTest {
    @InjectMocks
    private DoctorListServiceImpl doctorListService;
    @Mock
    private DuccUtil duccUtil;
    @Mock
    private UserAccountForAppExportServiceRpc userAccountForAppExportServiceRpc;
    @Mock
    private DoctorListSortRuleUnit doctorListSortRuleUnit;


    @Test
    public void sortDoctorList(){
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("queryMark", "rightItem");
        paramMap.put("beneficialId", "496");
        List<Long> doctorIds = new ArrayList<>(Arrays.asList(2L, 3L, 1L, 4L));
        String pin = "testPin";
        DoctorListItemDTO doctor1 = new DoctorListItemDTO();
        doctor1.setDoctorId(1L);
        DoctorListItemDTO doctor2 = new DoctorListItemDTO();;
        doctor2.setDoctorId(2L);
        DoctorListItemDTO doctor3 = new DoctorListItemDTO();
        doctor3.setDoctorId(3L);
        DoctorListItemDTO doctor4 = new DoctorListItemDTO();
        doctor4.setDoctorId(4L);
        List<DoctorListItemDTO> doctorListItemDTOS = new ArrayList<>(Arrays.asList(doctor1, doctor2, doctor3, doctor4));
        PowerMockito.when(doctorListSortRuleUnit.doctorSort(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.anyList())).thenReturn(Arrays.asList(2L, 1L, 3L, 4L));
        PowerMockito.when(duccUtil.getStringConfig(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(getDuccConfig());
        UserBeneficialDTO userBeneficialDTO = new UserBeneficialDTO();
        userBeneficialDTO.setDiagType(2);
        userBeneficialDTO.setBeneficialType(1234);
        userBeneficialDTO.setSkuId(111L);
        userBeneficialDTO.setServicePackageRecordId(2222L);
        userBeneficialDTO.setBeneficialAttribute(493);
        RightPropsRelationDTO rightPropsRelationDTO = new RightPropsRelationDTO();
        rightPropsRelationDTO.setPropId(138608536715265L);
        rightPropsRelationDTO.setPropvalueName("20000");
        userBeneficialDTO.setRightProps(new ArrayList<>(Arrays.asList(rightPropsRelationDTO)));
        PowerMockito.when(userAccountForAppExportServiceRpc.queryBeneficial(Mockito.any(),Mockito.any())).thenReturn(userBeneficialDTO);
        doctorListService.sortDoctorList(paramMap,doctorIds,pin,doctorListItemDTOS);
        System.out.println(doctorListItemDTOS);
    }


    private String getDuccConfig(){
        String config = "{\n" +
                "  \"493\": {\n" +
                "    \"sortRule\": \"doctorListSortByPaiBan\",\n" +
                "    \"topRule\": \"doctorListTopByBusinessScene\"\n" +
                "  },\n" +
                "  \"494\": {\n" +
                "    \"sortRule\": \"doctorListSortByPaiBan\",\n" +
                "    \"topRule\": \"doctorListTopByBusinessScene\"\n" +
                "  },\n" +
                "  \"495\": {\n" +
                "    \"sortRule\": \"doctorListSortByNature\",\n" +
                "    \"topRule\": \"doctorListTopByBusinessScene\"\n" +
                "  },\n" +
                "  \"496\": {\n" +
                "    \"sortRule\": \"doctorListSortByNature\",\n" +
                "    \"topRule\": \"doctorListTopByBusinessScene\"\n" +
                "  }\n" +
                "}";
        return config;
    }



}

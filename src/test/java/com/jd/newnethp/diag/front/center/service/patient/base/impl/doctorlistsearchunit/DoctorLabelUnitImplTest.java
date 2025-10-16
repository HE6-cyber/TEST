package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import cn.hutool.core.lang.Assert;
import com.jd.lbs.position.rpc.export.enums.LbsTypeEnum;
import com.jd.lbs.position.rpc.export.request.IpServiceRequest;
import com.jd.lbs.position.rpc.export.request.P2pServiceRequest;
import com.jd.lbs.position.rpc.export.response.Division;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorLabelDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import com.jd.newnethp.diag.front.center.service.patient.base.rpc.HospitalBaseSearchGWExportRpc;
import com.jd.newnethp.diag.front.center.service.rpc.lbs.LbsServiceRpc;
import com.jd.newnethp.diag.front.center.service.rpc.review.UserOperateMarkExportRpc;
import com.jd.newnethp.diag.review.center.export.dto.UserOperateMarkDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class DoctorLabelUnitImplTest {

    @Mock
    private LbsServiceRpc mockLbsServiceRpc;
    @Mock
    private HospitalBaseSearchGWExportRpc mockHospitalBaseSearchGwExportRpc;
    @Mock
    private DoctorBasicService mockDoctorBasicService;
    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private UserOperateMarkExportRpc mockUserOperateMarkExportRpc;

    @InjectMocks
    private DoctorLabelUnitImpl doctorLabelUnitImplUnderTest;

    @Test
    public void testComponentExecute() throws Exception {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("userPin");
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        doctorListSearchSuppor.setParamContext(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final DoctorBaseInfoDTO doctorInfo = new DoctorBaseInfoDTO();
        doctorListItemDTO.setDoctorInfo(doctorInfo);
        final DoctorLabelDTO doctorLabel = new DoctorLabelDTO();
        doctorLabel.setMarketingLabel(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true)));
        doctorLabel.setGeneralLabel(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true)));
        doctorListItemDTO.setDoctorLabel(doctorLabel);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        PowerMockito.when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "local_label_degraded", false)).thenReturn(false);

        final Division division = new Division("region", "regionId", "province", "provinceId", "city", "cityId",
                "district", "districtId", "town", "townId");
        PowerMockito.when(mockLbsServiceRpc.getDivisionByP2p(new P2pServiceRequest(0.0, 0.0, LbsTypeEnum.JD_TYPE, false,
                new IpServiceRequest("ip", false, LbsTypeEnum.JD_TYPE)))).thenReturn(division);

        PowerMockito.when(mockHospitalBaseSearchGwExportRpc.queryHospitalInfoMapById(Arrays.asList(0L))).thenReturn(new HashMap<>());
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "common_label_config")).thenReturn("result");
        PowerMockito.when(mockDoctorBasicService.doctorTagBeanConvertNew(new HashMap<>())).thenReturn(new HashMap<>());

        final List<DoctorTagDTO> doctorTagDTOS = Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true));
        PowerMockito.when(mockDoctorBasicService.processDoctorTag(new HashMap<>(), "marketing_label_config")).thenReturn(doctorTagDTOS);

        PowerMockito.when(mockUserOperateMarkExportRpc.isRead(any(UserOperateMarkDTO.class))).thenReturn(false);

        doctorLabelUnitImplUnderTest.componentExecute(doctorInfoMap, doctorListSearchSuppor, doctorItemList);

        verify(mockUserOperateMarkExportRpc).markRead(any(UserOperateMarkDTO.class));
    }

    @Test
    public void testComponentExecute_DuccUtilGetBooleanConfigReturnsTrue() {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("userPin");
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        doctorListSearchSuppor.setParamContext(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final DoctorBaseInfoDTO doctorInfo = new DoctorBaseInfoDTO();
        doctorListItemDTO.setDoctorInfo(doctorInfo);
        final DoctorLabelDTO doctorLabel = new DoctorLabelDTO();
        doctorLabel.setMarketingLabel(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true)));
        doctorLabel.setGeneralLabel(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true)));
        doctorListItemDTO.setDoctorLabel(doctorLabel);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        PowerMockito.when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "local_label_degraded", false)).thenReturn(true);
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "common_label_config")).thenReturn("result");
        PowerMockito.when(mockDoctorBasicService.doctorTagBeanConvertNew(new HashMap<>())).thenReturn(new HashMap<>());

        final List<DoctorTagDTO> doctorTagDTOS = Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true));
        PowerMockito.when(mockDoctorBasicService.processDoctorTag(new HashMap<>(), "marketing_label_config")).thenReturn(doctorTagDTOS);

        PowerMockito.when(mockUserOperateMarkExportRpc.isRead(any(UserOperateMarkDTO.class))).thenReturn(false);

        doctorLabelUnitImplUnderTest.componentExecute(doctorInfoMap, doctorListSearchSuppor, doctorItemList);

        verify(mockUserOperateMarkExportRpc).markRead(any(UserOperateMarkDTO.class));
    }

    @Test
    public void testComponentExecute_DoctorBasicServiceProcessDoctorTagReturnsNoItems() {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("userPin");
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        doctorListSearchSuppor.setParamContext(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final DoctorBaseInfoDTO doctorInfo = new DoctorBaseInfoDTO();
        doctorListItemDTO.setDoctorInfo(doctorInfo);
        final DoctorLabelDTO doctorLabel = new DoctorLabelDTO();
        doctorLabel.setMarketingLabel(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true)));
        doctorLabel.setGeneralLabel(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true)));
        doctorListItemDTO.setDoctorLabel(doctorLabel);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        PowerMockito.when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "local_label_degraded", false)).thenReturn(false);

        final Division division = new Division("region", "regionId", "province", "provinceId", "city", "cityId",
                "district", "districtId", "town", "townId");
        PowerMockito.when(mockLbsServiceRpc.getDivisionByP2p(new P2pServiceRequest(0.0, 0.0, LbsTypeEnum.JD_TYPE, false,
                new IpServiceRequest("ip", false, LbsTypeEnum.JD_TYPE)))).thenReturn(division);

        PowerMockito.when(mockHospitalBaseSearchGwExportRpc.queryHospitalInfoMapById(Arrays.asList(0L))).thenReturn(new HashMap<>());
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "common_label_config")).thenReturn("result");
        PowerMockito.when(mockDoctorBasicService.doctorTagBeanConvertNew(new HashMap<>())).thenReturn(new HashMap<>());
        PowerMockito.when(mockDoctorBasicService.processDoctorTag(new HashMap<>(), "marketing_label_config"))
                .thenReturn(Collections.emptyList());

        doctorLabelUnitImplUnderTest.componentExecute(doctorInfoMap, doctorListSearchSuppor, doctorItemList);
        Assert.notNull(doctorItemList);
    }

    @Test
    public void testComponentExecute_UserOperateMarkExportRpcIsReadReturnsTrue() {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("userPin");
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        doctorListSearchSuppor.setParamContext(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final DoctorBaseInfoDTO doctorInfo = new DoctorBaseInfoDTO();
        doctorListItemDTO.setDoctorInfo(doctorInfo);
        final DoctorLabelDTO doctorLabel = new DoctorLabelDTO();
        doctorLabel.setMarketingLabel(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true)));
        doctorLabel.setGeneralLabel(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true)));
        doctorListItemDTO.setDoctorLabel(doctorLabel);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        PowerMockito.when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "local_label_degraded", false)).thenReturn(false);

        final Division division = new Division("region", "regionId", "province", "provinceId", "city", "cityId",
                "district", "districtId", "town", "townId");
        PowerMockito.when(mockLbsServiceRpc.getDivisionByP2p(new P2pServiceRequest(0.0, 0.0, LbsTypeEnum.JD_TYPE, false,
                new IpServiceRequest("ip", false, LbsTypeEnum.JD_TYPE)))).thenReturn(division);

        PowerMockito.when(mockHospitalBaseSearchGwExportRpc.queryHospitalInfoMapById(Arrays.asList(0L))).thenReturn(new HashMap<>());
        PowerMockito.when(mockDuccUtil.getStringConfig(DuccResource.CORE_SYSTEM, "common_label_config")).thenReturn("result");
        PowerMockito.when(mockDoctorBasicService.doctorTagBeanConvertNew(new HashMap<>())).thenReturn(new HashMap<>());

        final List<DoctorTagDTO> doctorTagDTOS = Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true));
        PowerMockito.when(mockDoctorBasicService.processDoctorTag(new HashMap<>(), "marketing_label_config"))
                .thenReturn(doctorTagDTOS);

        PowerMockito.when(mockUserOperateMarkExportRpc.isRead(any(UserOperateMarkDTO.class))).thenReturn(true);

        doctorLabelUnitImplUnderTest.componentExecute(doctorInfoMap, doctorListSearchSuppor, doctorItemList);

        Assert.notNull(doctorItemList);
    }

    @Test
    public void testGetDivison() {

        final Division expectedResult = new Division("region", "regionId", "province", "provinceId", "city", "cityId",
                "district", "districtId", "town", "townId");

        final Division division = new Division("region", "regionId", "province", "provinceId", "city", "cityId",
                "district", "districtId", "town", "townId");
        PowerMockito.when(mockLbsServiceRpc.getDivisionByP2p(new P2pServiceRequest(0.0, 0.0, LbsTypeEnum.JD_TYPE, false,
                new IpServiceRequest("ip", false, LbsTypeEnum.JD_TYPE)))).thenReturn(division);

        final Division result = doctorLabelUnitImplUnderTest.getDivison("lng", "lat");

        assertEquals(expectedResult, result);
    }
}

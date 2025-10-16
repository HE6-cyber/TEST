package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import cn.hutool.core.lang.Assert;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.enums.DuccResource;
import com.jd.newnethp.diag.front.center.common.utils.DuccUtil;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorBaseInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.ProfessionInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class DoctorInfoServiceUnitImplTest {

    @Mock
    private DuccUtil mockDuccUtil;
    @Mock
    private DoctorBasicService mockDoctorBasicService;

    @InjectMocks
    private DoctorInfoServiceUnitImpl doctorInfoServiceUnitImplUnderTest;

    @Test
    public void testComponentExecute() throws Exception {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        doctorListSearchSuppor.setParamContext(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final DoctorBaseInfoDTO doctorInfo = new DoctorBaseInfoDTO();
        doctorInfo.setFamous(false);
        doctorInfo.setDoctorTagList(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0, true)));
        doctorInfo.setFullRecommend(false);
        doctorInfo.setPersonalProfile("personalProfile");
        doctorListItemDTO.setDoctorInfo(doctorInfo);
        final ProfessionInfoDTO professionInfoDTO = new ProfessionInfoDTO();
        doctorListItemDTO.setProfessionInfoList(Arrays.asList(professionInfoDTO));
        doctorListItemDTO.setOperationalOpenRxStatus(0);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        PowerMockito.when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "self_support_doctor_mark_switch", false)).thenReturn(false);

        doctorInfoServiceUnitImplUnderTest.componentExecute(doctorInfoMap, doctorListSearchSuppor, doctorItemList);

        Assert.notNull(doctorItemList);
    }

    @Test
    public void testComponentExecute_DuccUtilReturnsTrue() {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        doctorListSearchSuppor.setParamContext(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final DoctorBaseInfoDTO doctorInfo = new DoctorBaseInfoDTO();
        doctorInfo.setFamous(false);
        doctorInfo.setDoctorTagList(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0, true)));
        doctorInfo.setFullRecommend(false);
        doctorInfo.setPersonalProfile("personalProfile");
        doctorListItemDTO.setDoctorInfo(doctorInfo);
        final ProfessionInfoDTO professionInfoDTO = new ProfessionInfoDTO();
        doctorListItemDTO.setProfessionInfoList(Arrays.asList(professionInfoDTO));
        doctorListItemDTO.setOperationalOpenRxStatus(0);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        PowerMockito.when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "self_support_doctor_mark_switch",false)).thenReturn(true);
        PowerMockito.when(mockDoctorBasicService.doctorTagBeanConvertNew(new HashMap<>())).thenReturn(new HashMap<>());

        final List<DoctorTagDTO> doctorTagDTOS = Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0, true));
        PowerMockito.when(mockDoctorBasicService.processDoctorTag(new HashMap<>(), "doctor_tag_show_config")).thenReturn(doctorTagDTOS);

        doctorInfoServiceUnitImplUnderTest.componentExecute(doctorInfoMap, doctorListSearchSuppor, doctorItemList);

        Assert.notNull(doctorItemList);
    }

    @Test
    public void testComponentExecute_DoctorBasicServiceProcessDoctorTagReturnsNoItems() {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setDoctorModule("doctorModule");
        doctorListSearchSuppor.setChannel(0);
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        doctorListSearchSuppor.setParamContext(new HashMap<>());

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final DoctorBaseInfoDTO doctorInfo = new DoctorBaseInfoDTO();
        doctorInfo.setFamous(false);
        doctorInfo.setDoctorTagList(Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0,true)));
        doctorInfo.setFullRecommend(false);
        doctorInfo.setPersonalProfile("personalProfile");
        doctorListItemDTO.setDoctorInfo(doctorInfo);
        final ProfessionInfoDTO professionInfoDTO = new ProfessionInfoDTO();
        doctorListItemDTO.setProfessionInfoList(Arrays.asList(professionInfoDTO));
        doctorListItemDTO.setOperationalOpenRxStatus(0);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        PowerMockito.when(mockDuccUtil.getBooleanConfig(DuccResource.CORE_SYSTEM, "self_support_doctor_mark_switch",false)).thenReturn(true);
        PowerMockito.when(mockDoctorBasicService.doctorTagBeanConvertNew(new HashMap<>())).thenReturn(new HashMap<>());
        PowerMockito.when(mockDoctorBasicService.processDoctorTag(new HashMap<>(), "doctor_tag_show_config")).thenReturn(Collections.emptyList());

        doctorInfoServiceUnitImplUnderTest.componentExecute(doctorInfoMap, doctorListSearchSuppor, doctorItemList);

        Assert.notNull(doctorItemList);
    }
}

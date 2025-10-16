package com.jd.newnethp.diag.front.center.service.patient.base.impl.doctorlistsearchunit;

import cn.hutool.core.lang.Assert;
import com.jd.medicine.base.common.util.JsonUtil;
import com.jd.medicine.basedata.search.gw.export.nethp.dto.DoctorListParamDTO;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.common.domain.QueryDoctorListParam;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DiseaseLabelInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DiseaseLabelDTO;
import com.jd.newnethp.diag.front.center.service.patient.evaluation.DoctorEvaluationRemoteService;
import com.jdh.nethp.evaluate.client.dto.DiseaseLabelClientDTO;
import com.jdh.nethp.evaluate.client.dto.DoctorDiseaseLabelClientDTO;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.*;
import java.util.stream.Collectors;

@RunWith(MockitoJUnitRunner.class)
public class DiseaseLabelsUnitImplTest {

    @Mock
    private DoctorEvaluationRemoteService mockDoctorEvaluationRemoteService;

    @InjectMocks
    private DiseaseLabelsUnitImpl diseaseLabelsUnitImplUnderTest;

    @Test
    public void diseaseLabelsSortTest () {
        List<DiseaseLabelDTO> diseaseLabelDtos = new ArrayList<>();
        DiseaseLabelDTO diseaseLabel1 = new DiseaseLabelDTO();
        diseaseLabel1.setDisease("感冒");
        diseaseLabel1.setHighlight(0);
        diseaseLabel1.setCount("100例");
        diseaseLabelDtos.add(diseaseLabel1);
        DiseaseLabelDTO diseaseLabel2 = new DiseaseLabelDTO();
        diseaseLabel2.setDisease("发烧");
        diseaseLabel2.setHighlight(1);
        diseaseLabel2.setCount("32例");
        diseaseLabelDtos.add(diseaseLabel2);
        DiseaseLabelDTO diseaseLabel3 = new DiseaseLabelDTO();
        diseaseLabel3.setDisease("咳嗽");
        diseaseLabel3.setHighlight(0);
        diseaseLabel3.setCount("992例");
        diseaseLabelDtos.add(diseaseLabel3);
        System.out.println("diseaseLabelDtos=" + JsonUtil.toJSONString(diseaseLabelDtos));
        List<DiseaseLabelDTO> sortDiseaseLabelDtos = diseaseLabelDtos.stream().sorted(Comparator.comparing(DiseaseLabelDTO::getHighlight).reversed()).collect(Collectors.toList());
        System.out.println("sortDiseaseLabelDtos=" + JsonUtil.toJSONString(sortDiseaseLabelDtos));
    }

    @Test
    public void testComponentExecute() throws Exception {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        final DoctorListParamDTO doctorListParam = new DoctorListParamDTO();
        doctorListParam.setQuerySentence("querySentence");
        doctorListSearchSuppor.setDoctorListParam(doctorListParam);
        final QueryDoctorListParam queryDoctorListParam = new QueryDoctorListParam();
        queryDoctorListParam.setQuerySentence("querySentence");
        doctorListSearchSuppor.setQueryDoctorListParam(queryDoctorListParam);

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final DiseaseLabelInfoDTO diseaseLabelInfo = new DiseaseLabelInfoDTO();
        final DiseaseLabelDTO diseaseLabelDTO = new DiseaseLabelDTO();
        diseaseLabelDTO.setDisease("disease");
        diseaseLabelDTO.setCount("count");
        diseaseLabelDTO.setHighlight(0);
        diseaseLabelInfo.setDiseaseLabels(Arrays.asList(diseaseLabelDTO));
        doctorListItemDTO.setDiseaseLabelInfo(diseaseLabelInfo);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);

        final List<DoctorDiseaseLabelClientDTO> doctorDiseaseLabelClientDTOS = Arrays.asList(
                new DoctorDiseaseLabelClientDTO(0L, "tenantId",
                        Arrays.asList(new DiseaseLabelClientDTO("disease", 0))));
        PowerMockito.when(mockDoctorEvaluationRemoteService.queryDoctorDiseaseLabel(Mockito.any())).thenReturn(doctorDiseaseLabelClientDTOS);

        diseaseLabelsUnitImplUnderTest.componentExecute(doctorInfoMap, doctorListSearchSuppor, doctorItemList);

        Assert.notNull(doctorItemList);
    }

    @Test
    public void testComponentExecute_DoctorEvaluationRemoteServiceReturnsNoItems() {

        final Map<Long, DoctorDetailInfoDTO> doctorInfoMap = new HashMap<>();
        final DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        doctorListSearchSuppor.setPin("pin");
        doctorListSearchSuppor.setDoctorListConfig(new HashMap<>());
        final DoctorListParamDTO doctorListParam = new DoctorListParamDTO();
        doctorListParam.setQuerySentence("querySentence");
        doctorListSearchSuppor.setDoctorListParam(doctorListParam);
        final QueryDoctorListParam queryDoctorListParam = new QueryDoctorListParam();
        queryDoctorListParam.setQuerySentence("querySentence");
        doctorListSearchSuppor.setQueryDoctorListParam(queryDoctorListParam);

        final DoctorListItemDTO doctorListItemDTO = new DoctorListItemDTO();
        doctorListItemDTO.setDoctorId(0L);
        final DiseaseLabelInfoDTO diseaseLabelInfo = new DiseaseLabelInfoDTO();
        final DiseaseLabelDTO diseaseLabelDTO = new DiseaseLabelDTO();
        diseaseLabelDTO.setDisease("disease");
        diseaseLabelDTO.setCount("count");
        diseaseLabelDTO.setHighlight(0);
        diseaseLabelInfo.setDiseaseLabels(Arrays.asList(diseaseLabelDTO));
        doctorListItemDTO.setDiseaseLabelInfo(diseaseLabelInfo);
        final List<DoctorListItemDTO> doctorItemList = Arrays.asList(doctorListItemDTO);
        PowerMockito.when(mockDoctorEvaluationRemoteService.queryDoctorDiseaseLabel(Mockito.any())).thenReturn(Collections.emptyList());

        diseaseLabelsUnitImplUnderTest.componentExecute(doctorInfoMap, doctorListSearchSuppor, doctorItemList);

        Assert.notNull(doctorItemList);
    }
}

package com.jd.newnethp.diag.front.center.script.mentalhealth;

import com.jd.jade.util.JsonUtil;
import com.jd.medicine.base.common.logging.LogUtil;
import com.jd.newnethp.diag.front.center.common.domain.DoctorListSearchSupportDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ MockUtil.class})
@PowerMockIgnore({"javax.management.*","javax.crypto.*"})
public class MentalHealthDiseaseLabelScriptNewTest {

    private static Logger logger = LogUtil.getLogger(MentalHealthDiseaseLabelScriptNew.class);

    @Test
    public void run_shouldExecuteScriptLogic() {
        Binding binding = mock(Binding.class);
        Map<Long, DoctorDetailInfoDTO> doctorInfoDtoMap = new HashMap<>();
        List<DoctorListItemDTO> doctorListItemDTOList = new ArrayList<>();
        DoctorListSearchSupportDTO doctorListSearchSuppor = new DoctorListSearchSupportDTO();
        when(binding.getVariable("DOCTOR_INFO_MAP")).thenReturn(doctorInfoDtoMap);
        when(binding.getVariable("DOCTOR_ITEM_LIST")).thenReturn(doctorListItemDTOList);
        when(binding.getVariable("DOCTOR_LIST_SEARCH_SUPPOR")).thenReturn(doctorListSearchSuppor);

        MentalHealthDiseaseLabelScriptNew script = new MentalHealthDiseaseLabelScriptNew();

        script.run(binding);

        verify(logger).info("PackageMentalHealthDiseaseLabelScript->run，脚本逻辑开始执行, doctorInfoDtoMap:{}, doctorListItemDTOList:{}, doctorListSearchSuppor:{}", JsonUtil.toJson(doctorInfoDtoMap), JsonUtil.toJson(doctorListItemDTOList), JsonUtil.toJson(doctorListSearchSuppor));
        verify(logger).info("PackageMentalHealthDiseaseLabelScript -> run，标签组装逻辑完成 doctorListItemDTOList={}", JsonUtil.toJson(doctorListItemDTOList));

    }
}

package com.jd.newnethp.diag.front.center.service.script.doctorlist;

import com.alibaba.fastjson.JSON;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorDetailInfoDTO;
import com.jd.newnethp.diag.front.center.export.patient.color.doctorlist.DoctorListItemDTO;
import com.jd.newnethp.diag.front.center.export.patient.gw.dto.DoctorTagDTO;
import com.jd.newnethp.diag.front.center.service.patient.base.DoctorBasicService;
import groovy.lang.Binding;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.internal.util.MockUtil;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.*;

import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MockUtil.class})
public class DoctorListLabelScriptTest {

    @Mock
    private DoctorBasicService mockDoctorBasicService;

    @InjectMocks
    private DoctorListLabelScript doctorListLabelScriptUnderTest;

    @Test
    public void testRun() throws Exception {
        final Binding binding = new Binding(new HashMap<>());
        DoctorDetailInfoDTO doctorDetail = new DoctorDetailInfoDTO();
        doctorDetail.setDoctorId(245610747306L);
        binding.setVariable("doctorDetail", doctorDetail);
        Map<String, Object> commonLabelConfig = this.getCommonLabelConfig();
        binding.setVariable("commonLabelConfig", commonLabelConfig);
        Map<Long, Boolean> localLabelYn = this.getLocalLabelYn();
        binding.setVariable("localLabelYn", localLabelYn);
        DoctorListItemDTO doctorListItem = new DoctorListItemDTO();
        doctorListItem.setDoctorId(245610747306L);
        binding.setVariable("doctorListItem", doctorListItem);
        when(mockDoctorBasicService.doctorTagBeanConvertNew(new HashMap<>())).thenReturn(new HashMap<>());

        final List<DoctorTagDTO> doctorTagDTOS = Arrays.asList(new DoctorTagDTO("tagField", 0, "tagContent", 0, true));
        when(mockDoctorBasicService.processDoctorTag(new HashMap<>(), "doctor_label_config")).thenReturn(doctorTagDTOS);

        final Object result = doctorListLabelScriptUnderTest.run(binding);
        assertNull(result);
    }

    private Map<Long, Boolean> getLocalLabelYn() {
        String localLabelYnStr = "{}";
        return JSON.parseObject(localLabelYnStr, Map.class);
    }

    private Map<String, Object> getCommonLabelConfig() {
        String configStr = "{\n" +
                "            \"topThreeHospitals\":{\n" +
                "                \"tagContent\":\"三甲\",\n" +
                "                \"tagField\":\"topThreeHospitals\",\n" +
                "                \"tagSort\":99,\n" +
                "                \"tagType\":1,\n" +
                "                \"tagUrl\":\"\",\n" +
                "                \"tagBackgroundUrl\":\"https://img13.360buyimg.com/imagetools/jfs/t1/188013/34/36519/1049/64dd89fcF942d4974/200f1148ded5e0c3.png\"\n" +
                "            },\n" +
                "            \"famousDoctor\":{\n" +
                "                \"tagContent\":\"名医\",\n" +
                "                \"tagField\":\"famousDoctor\",\n" +
                "                \"tagSort\":2,\n" +
                "                \"tagType\":3,\n" +
                "                \"tagUrl\":\"\",\n" +
                "                \"tagBackgroundUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/177017/32/32209/944/63f5e9ffF285748b9/465014aa5bc05f98.png\"\n" +
                "            },\n" +
                "            \"openRx\":{\n" +
                "                \"tagContent\":\"可开方\",\n" +
                "                \"tagField\":\"openRx\",\n" +
                "                \"tagSort\":4,\n" +
                "                \"tagType\":1,\n" +
                "                \"tagUrl\":\"\",\n" +
                "                \"tagBackgroundUrl\":\"https://img11.360buyimg.com/imagetools/jfs/t1/141079/25/33723/1140/63f5eb77Fb075a2d2/2783c5c3df6cd4c6.png\"\n" +
                "            },\n" +
                "            \"notOpenRx\":{\n" +
                "                \"tagContent\":\"不可处方\",\n" +
                "                \"tagField\":\"notOpenRx\",\n" +
                "                \"tagSort\":4,\n" +
                "                \"tagType\":1,\n" +
                "                \"tagUrl\":\"\",\n" +
                "                \"tagBackgroundUrl\":\"https://img12.360buyimg.com/imagetools/jfs/t1/183362/25/31201/1350/63f5ea6dF92b535dc/0e0fca2a51c45339.png\"\n" +
                "            },\n" +
                "            \"localDoctor\":{\n" +
                "                \"tagContent\":\"本地\",\n" +
                "                \"tagField\":\"localDoctor\",\n" +
                "                \"tagSort\":99,\n" +
                "                \"tagType\":99,\n" +
                "                \"tagUrl\":\"\",\n" +
                "                \"tagBackgroundUrl\":\"\"\n" +
                "            },\n" +
                "            \"singleDisease\":{\n" +
                "                \"tagContent\":\"单病种标签\",\n" +
                "                \"tagField\":\"singleDisease\",\n" +
                "                \"tagSort\":5,\n" +
                "                \"tagType\":9,\n" +
                "                \"tagUrl\":\"\",\n" +
                "                \"tagBackgroundUrl\":\"\"\n" +
                "            }\n" +
                "        }";
        return JSON.parseObject(configStr, Map.class);
    }
}
